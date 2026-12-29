import {readFileSync} from "node:fs"
import {createInterface} from "node:readline"
import {strict as assert} from "node:assert"
import join from "./join.mjs"
import notice from "./notice.mjs"
const c=JSON.parse(readFileSync("case.json","utf8")), tls={certPresented:"1",certVerified:"SUCCESS",certRevoked:"0",certFingerprintSHA256:"a".repeat(64)}
const replies=createInterface({input:process.stdin})[Symbol.asyncIterator]()
globalThis.FixedLengthStream=class extends TransformStream {
  constructor(length){
    let sent=0
    super({transform(b,c){sent+=b.length;assert.ok(sent<=length);c.enqueue(b)},flush(){assert.equal(sent,length)}})
  }
}
globalThis.fetch=()=>{throw Error("no egress")}
let active=true, epoch=2, changed=false, stale=false, revoked=false, identity="ok", wrong=false, noticeCalls=0, chunks=0
const jobs=[], ctx={waitUntil(x){jobs.push(x)}}
const registry={async resolve(scope){
  return {...scope,subject:c.subject,installation:c.installation,session:c.session,active,enrolled:identity!=="lost",
    role:identity==="other"?"OTHER":scope.role,epoch,untilMs:identity==="expired"?1:deadline}
}}
const deadline=Date.now()+60000
const provider={
  async membership(x,b){
    assert.equal(x.peer,tls.certFingerprintSHA256)
    const pair=c.messages.find(y=>y[0]===b)
    if(changed)epoch++
    return stale?c.messages[0][1]:pair[1]
  },
  async notice(x,n){
    noticeCalls++
    if(stale)return c.notice
    console.log(n)
    return JSON.parse((await replies.next()).value)
  },
  async chunk(x,{offset,length,digest}){
    chunks++
    if(revoked&&offset>0)active=false
    return {offset,digest:wrong?"0".repeat(64):digest,data:new Uint8Array(length).fill(81)}
  }
}
const N="NOTICE",J="JOIN", file="36.apk", path="notice?challenge="+c.challenge
function invoke(role,p,{body,t=tls,headers={},env={},host,method}={}){
  const config=c.config[role], h=host||config.HOST
  const r=new Request("https://"+h+"/collect/v1/"+p,{method:method||(body?"POST":"GET"),body,
    headers:{host:h,...(body?{"content-type":"text/plain; charset=utf-8","content-length":String(body.length)}:{}),...headers}})
  if(t)Object.defineProperty(r,"cf",{value:{tlsClientAuth:t}})
  return (role===J?join:notice).fetch(r,{...config,REGISTRY:registry,PROVIDER:provider,...env},ctx)
}
let refused=0
async function no(...args){
  const r=await invoke(...args)
  assert.equal(r.status,403)
  assert.equal(r.headers.has("X-Collect-Signature"),false)
  assert.equal((await r.arrayBuffer()).byteLength,0)
  refused++
}
for(const [i,[body,item]] of c.messages.entries()){
  let r=await invoke(J,"membership",{body})
  assert.equal(r.status,200)
  assert.equal(await r.text(),item.body)
  assert.equal(r.headers.get("X-Collect-Signature"),item.signature)
  assert.equal(item.body.slice(body.length+1).split("\n")[0],["PENDING","APPROVED","REVOKED"][i])
}
const body=c.messages[1][0]
for(const t of [null,{...tls,certPresented:"0"},{...tls,certVerified:"FAILED"},{...tls,certRevoked:"1"}])await no(J,"membership",{body,t})
for(const h of ["CF-Access-Jwt-Assertion","X-Collect-Subject","X-Forwarded-Client-Cert","Authorization","Cookie"])await no(N,path,{headers:{[h]:"spoof"}})
for(const v of ["lost","other","expired"]){identity=v;await no(N,path)}
identity="ok"
await no(J,"membership",{body,env:{EXPIRES_MS:"1"}})
await no(J,"membership",{body,host:c.config.NOTICE.HOST})
await no(N,"membership",{body})
await no(J,file)
await no(J,"membership",{body:body+"\n"})
await no(J,"membership",{body,env:{VERIFIER_SPKI:c.config.NOTICE.VERIFIER_SPKI}})
await no(N,path,{env:{VERIFIER_SPKI:c.config.JOIN.VERIFIER_SPKI}})
changed=true
await no(J,"membership",{body})
changed=false
stale=true
await no(J,"membership",{body})
await no(N,"notice?challenge="+crypto.randomUUID())
stale=false
const n=await invoke(N,path)
assert.equal(n.status,200)
assert.equal(await n.text(),c.notice.body)
assert.equal(n.headers.get("X-Collect-Signature"),c.notice.signature)
const read=async (offset)=>{
  const r=await invoke(N,file,offset?{headers:{Range:"bytes="+offset+"-"}}:{})
  assert.equal(r.status,offset?206:200)
  if(offset)assert.equal(r.headers.get("Content-Range"),"bytes 512-1048597/1048598")
  const b=new Uint8Array(await r.arrayBuffer())
  assert.equal(b.length,1048598-offset)
  assert.ok(b.every(x=>x===81))
}
await read(0)
await read(512)
for(const Range of ["bytes=0-1","bytes=-1","bytes=12-13,15-","bytes=1048598-"])await no(N,file,{headers:{Range}})
await no(N,"35.apk")
wrong=true
await no(N,file)
wrong=false
revoked=true
const r=await invoke(N,file)
assert.equal(r.status,200)
const stream=r.body.getReader()
assert.equal((await stream.read()).value.length,1048576)
await assert.rejects(stream.read())
await no(N,file,{headers:{Range:"bytes=1048576-"}})
await no(N,path)
await Promise.all(jobs)
assert.equal(refused,30)
assert.ok(chunks>=6)
assert.ok(noticeCalls>=9)
process.stdin.destroy()
