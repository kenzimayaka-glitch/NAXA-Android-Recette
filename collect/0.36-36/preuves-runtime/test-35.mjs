import join from "./join.mjs"
import notice from "./notice.mjs"
const ok=(value,label)=>{if(!value)throw Error(label)}
const b64=ab=>btoa(String.fromCharCode(...new Uint8Array(ab)))
const enc=s=>new TextEncoder().encode(s)
export default {async fetch(input,env,ctx){
 const t=JSON.parse(env.FIXTURE)
 const alg={name:"RSASSA-PKCS1-v1_5",modulusLength:2048,publicExponent:new Uint8Array([1,0,1]),hash:"SHA-256"}
 const pair=await crypto.subtle.generateKey(alg,false,["sign","verify"])
 const noticeKey=b64(await crypto.subtle.exportKey("spki",pair.publicKey))
 const peer={certPresented:"1",certVerified:"SUCCESS",certRevoked:"0",certFingerprintSHA256:"b".repeat(64)}
 const untilMs=Date.now()+120000
 let active=true,phase="normal",joinStep=0
 const registry={async resolve(scope){return {...scope,active,enrolled:true,subject:t.subject,installation:t.installation,session:t.session,untilMs,epoch:1}}}
 const common={...t.config.NOTICE,REGISTRY:registry,VERIFIER_SPKI:noticeKey}
 const m={...t.config.JOIN,REGISTRY:registry,PROVIDER:{async membership(p,x){
   const [request,receipt]=t.messages[joinStep++]
   ok(request===x,"request")
   return receipt
 }}}
 const originalExpiry=common.EXPIRES_MS
 common.PROVIDER={
   async notice(p,nonce){
     const body=t.notice.body.replace(t.challenge,nonce)
     return {body,signature:b64(await crypto.subtle.sign(alg.name,pair.privateKey,enc(body)))}
   },
   async chunk(p,q){
     if(phase==="expired"&&q.offset>0)common.EXPIRES_MS="1"
     if(phase==="lost"&&q.offset>0)active=false
     return {digest:q.digest,offset:q.offset,data:new Uint8Array(q.length).fill(81)}
   }
 }
 function invoke(role,path,body=null,range=null,cert=true){
   const e=role==="JOIN"?m:common
   const headers={host:e.HOST}
   if(range)headers.Range=range
   if(body){headers["Content-Type"]="text/plain; charset=utf-8";headers["Content-Length"]=String(enc(body).length)}
   const r=new Request("https://"+e.HOST+"/collect/v1/"+path,{method:body?"POST":"GET",body,headers,cf:cert?{tlsClientAuth:peer}:{}})
   return (role==="JOIN"?join:notice).fetch(r,e,ctx)
 }
 for(const [request,receipt] of t.messages){
   const r=await invoke("JOIN","membership",request)
   ok(r.status===200 && (await r.text())===receipt.body && r.headers.get("X-Collect-Signature")===receipt.signature,"join")
 }
 ok((await invoke("NOTICE","36.apk",null,null,false)).status===403,"nopeer")
 const n=await invoke("NOTICE","notice?challenge="+t.challenge)
 ok(n.status===200 && await n.text()===t.notice.body,"signed")
 for(const off of [0,512]){
   const r=await invoke("NOTICE","36.apk",null,off?"bytes=512-":null)
   ok(r.status===(off?206:200),"status")
   if(off)ok(r.headers.get("Content-Range")==="bytes 512-1048597/1048598","range")
   const data=new Uint8Array(await r.arrayBuffer())
   ok(data.length===1048598-off && data.every(x=>x===81),"payload")
 }
 for(const kind of ["expired","lost"]){
   phase=kind
   const r=await invoke("NOTICE","36.apk")
   ok(r.status===200,"first")
   let n=0,closed=false
   const reader=r.body.getReader()
   try{while(true){const x=await reader.read();if(x.done)break;n+=x.value.length}}catch{closed=true}
   ok(closed && n<=1048576,kind)
   ok((await invoke("NOTICE","36.apk",null,"bytes=1048576-")).status===403,"retry")
   common.EXPIRES_MS=originalExpiry
   active=true
 }
 return new Response("OK")
}}
