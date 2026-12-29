// Only private Service Bindings are used. Neither HTTP headers nor client JSON establish identity.
const product = "cm.naxa.collect", prefix = "/collect/v1/", block = 2 ** 20
const signer = "edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b"
const uuid = /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/
const dns = /^(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/
const encoder = new TextEncoder()
const encode = s => encoder.encode(s)
const decode = b => new TextDecoder("utf-8",{fatal:true,ignoreBOM:true}).decode(b)
const common = {"Cache-Control":"private, no-store, no-transform","X-Content-Type-Options":"nosniff"}
function reject(){return new Response(null,{status:403,headers:common})}
function need(b){if(!b)throw Error("unavailable")}
function integer(s){
  need(/^[1-9][0-9]{0,9}$/.test(s)&&Number(s)<=2147483647)
  return Number(s)
}
function bytes(s){
  need(typeof s==="string" && s.length<=1024)
  const decoded=atob(s)
  need(btoa(decoded)===s)
  return Uint8Array.from(decoded,c=>c.charCodeAt(0))
}
function peer(r,role,e){
  const t=r.cf?.tlsClientAuth, u=new URL(r.url)
  need(e.ROLE===role && e.PRODUCT===product && e.HOST!==e.OTHER_HOST && dns.test(e.HOST) && dns.test(e.OTHER_HOST))
  need(u.origin==="https://"+e.HOST && r.headers.get("host")===e.HOST && !u.username && !u.password && !u.hash)
  need(e.EXPIRES_MS>Date.now() && /^[0-9a-f]{64}$/.test(e.REVIEW_SHA256))
  need(t?.certPresented==="1" && t.certVerified==="SUCCESS" && t.certRevoked==="0")
  const fp=t.certFingerprintSHA256
  need(typeof fp==="string" && /^[0-9a-f]{64}$/i.test(fp))
  for(const h of r.headers.keys())
    need(!/^(?:cookie$|authorization$|proxy-authorization$|forwarded$|x-forwarded-client-cert|x-client-cert|cf-access-|x-collect-|x-subject|x-device|x-identity|x-user|content-encoding$|transfer-encoding$)/i.test(h))
  return {product,role,host:e.HOST,peer:fp.toLowerCase(),review:e.REVIEW_SHA256}
}
async function lease(e,scope,prior){
  const x=await e.REGISTRY.resolve({...scope})
  need(Number.isSafeInteger(Number(e.EXPIRES_MS)) && Number(e.EXPIRES_MS)>Date.now() && e.REVIEW_SHA256===scope.review)
  need(x?.active===true && x.product===product && x.role===scope.role && x.host===scope.host &&
    x.peer===scope.peer && x.review===scope.review && x.enrolled===true && x.untilMs>Date.now() &&
    Number.isSafeInteger(x.untilMs) && Number.isSafeInteger(x.epoch) && x.epoch>=1)
  for(const k of ["subject","installation","session"]) need(typeof x[k]==="string" && uuid.test(x[k]))
  const v={...scope,subject:x.subject,installation:x.installation,session:x.session,epoch:x.epoch,untilMs:x.untilMs}
  if(prior)need(Object.keys(v).every(k=>prior[k]===v[k]))
  return v
}
async function verify(e,obj,limit){
  need(typeof obj?.body==="string" && obj.body.length<=limit && obj.signature?.length>=256)
  const body=encode(obj.body)
  need(body.length>0 && body.length<=limit && decode(body)===obj.body && !/[\r\0]/.test(obj.body) && !obj.body.endsWith("\n"))
  const key=await crypto.subtle.importKey("spki",bytes(e.VERIFIER_SPKI),{name:"RSASSA-PKCS1-v1_5",hash:"SHA-256"},false,["verify"])
  need(key.algorithm.modulusLength>=2048 && await crypto.subtle.verify(key.algorithm.name,key,bytes(obj.signature),body))
  return body
}
function receipt(body,signature){
  return new Response(body,{headers:{...common,"Content-Type":"text/plain; charset=utf-8",
    "Content-Length":String(body.length),"X-Collect-Signature":signature}})
}
async function membership(r,e,s){
  need(r.method==="POST" && r.url==="https://"+s.host+prefix+"membership" && !r.headers.has("range"))
  need(r.headers.get("content-type")?.toLowerCase()==="text/plain; charset=utf-8")
  const size=integer(r.headers.get("content-length"))
  need(size<=160)
  const raw=new Uint8Array(await r.arrayBuffer())
  need(raw.length===size)
  const request=decode(raw), p=request.split("\n")
  need(p.length===5 && p[0]==="collect-membership-v1" && p[1]===product &&
    ["REQUEST","STATUS"].includes(p[2]) && uuid.test(p[3]) && uuid.test(p[4]) && p[3]!==p[4])
  const principal=await lease(e,s), result=await e.PROVIDER.membership({...principal},request)
  const body=await verify(e,result,3072)
  need(result.body.startsWith(request+"\n"))
  const f=result.body.slice(request.length+1).split("\n")
  if(f.length===1)need(f[0]==="PENDING"||f[0]==="REVOKED")
  else need(f.length===8&&f[0]==="APPROVED"&&f[1]==="LOGIN"&&f[2]==="120"&&
    f.slice(3,6).every(v=>/^[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}$/.test(v))&&
    /^[a-z0-9]{20}$/.test(f[6])&&/^sb_publishable_[a-zA-Z0-9_-]{16,160}$/.test(f[7]))
  await lease(e,s,principal)
  return receipt(body,result.signature)
}
async function manifest(e,principal,nonce){
  const obj=await e.PROVIDER.notice({...principal},nonce), body=await verify(e,obj,16384)
  const f=obj.body.split("\n")
  need(f.length===18 && f[0]==="collect-release-v1" && f[1]===product && f[2]==="commercial" &&
    f[3]==="published" && f[4]===nonce && /^[0-9]{1,8}(?:\.[0-9]{1,8}){1,3}$/.test(f[6]))
  const size=integer(f[8]),code=integer(f[5])
  need(integer(f[7])>0 && size<=536870912 && /^[a-f0-9]{64}$/.test(f[9]) && f[10]===signer &&
    /^[a-f0-9]{40}$/.test(f[11]) && /^[a-zA-Z0-9_.-]{3,100}$/.test(f[12]) &&
    integer(f[13])===integer(f[14]) && f[13]===f[15])
  need(f.slice(16).every(x=>x.length<=1800 && x.trim() && !/[\p{Cc}\p{Cf}]/u.test(x)))
  return {body,signature:obj.signature,size,code,digest:f[9],source:f[11]}
}
async function notices(r,e,s,ctx){
  need(r.method==="GET"&&!r.body)
  const target=r.url.slice(("https://"+s.host+prefix).length)
  need(r.url==="https://"+s.host+prefix+target)
  const isNotice=target.startsWith("notice?challenge=")
  const nonce=isNotice?target.slice("notice?challenge=".length):crypto.randomUUID()
  need(uuid.test(nonce))
  if(isNotice)need(!r.headers.has("range"))
  else need(/^[1-9][0-9]{0,9}\.apk$/.test(target))
  const principal=await lease(e,s), note=await manifest(e,principal,nonce)
  await lease(e,s,principal)
  if(isNotice)return receipt(note.body,note.signature)
  need(target===note.code+".apk" && !r.headers.has("if-range"))
  const range=r.headers.get("range")
  if(range!==null)need(/^bytes=[1-9][0-9]{0,9}-$/.test(range))
  const start=range===null?0:integer(range.slice(6,-1)), size=note.size, count=size-start
  // Three initial calls, then at most two binding calls per 1 MiB block plus margin.
  need(count>0 && Math.ceil(size/block)<=20)
  const fetchPart=async offset=>{
    const length=Math.min(block,size-offset)
    const part=await e.PROVIDER.chunk({...principal},{offset,length,size,digest:note.digest,code:note.code,source:note.source})
    need(part?.offset===offset && part.digest===note.digest && part.data instanceof Uint8Array && part.data.length===length)
    await lease(e,s,principal)
    return part.data
  }
  const first=await fetchPart(start)
  const stream=new FixedLengthStream(count)
  const w=stream.writable.getWriter()
  ctx.waitUntil((async()=>{
    try{
      await w.write(first)
      for(let pos=start+first.length;pos<size;pos+=block)await w.write(await fetchPart(pos))
      await w.close()
    } catch {await w.abort(Error("closed")).catch(()=>{})}
  })())
  const headers={...common,"Content-Type":"application/vnd.android.package-archive","Content-Length":String(count),"Accept-Ranges":"bytes"}
  if(start)headers["Content-Range"]="bytes "+start+"-"+(size-1)+"/"+size
  return new Response(stream.readable,{status:start?206:200,headers})
}
export function handler(role){
  return {async fetch(r,e,ctx){
    try{
      need(role==="JOIN"||role==="NOTICE")
      const s=peer(r,role,e)
      return await (role==="JOIN"?membership(r,e,s):notices(r,e,s,ctx))
    }catch{return reject()}
  }}
}
