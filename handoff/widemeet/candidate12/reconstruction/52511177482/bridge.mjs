import assert from "node:assert/strict"
import {randomBytes,randomUUID,createHash} from "node:crypto"
import {mkdirSync,writeFileSync} from "node:fs"
import {verifyJoinToken,allowedJoin} from "./packages/media-core/signaling-policy.mjs"
import {createWideMeetAdmission} from "./packages/media-core/widemeet-admission.mjs"
import {createRoom,applyRoom} from "./packages/widemeet-domain/room-policy.mjs"
const root='https://backend.invalid'
const env={SUPABASE_URL:root,SUPABASE_SERVICE_ROLE_KEY:'test',WM_ROOM_QUALIFIED:'true',WM_WORKSPACE_CENTERS_QUALIFIED:'true',WM_DIRECT_CALL_SIGNAL_QUALIFIED:'true',WM_LIVEKIT_API_KEY:'isolated_lab',WM_LIVEKIT_API_SECRET:randomBytes(32).toString("hex"),WM_LIVEKIT_URL:'wss://media.invalid'}
const pair={key:env.WM_LIVEKIT_API_KEY,secret:env.WM_LIVEKIT_API_SECRET}
const session=randomBytes(32).toString("hex"),hash=createHash("sha256").update(session).digest("hex")
const member=randomUUID(),workspace=randomUUID(),host=randomUUID(),roomId=randomUUID(),callId=randomUUID()
const epoch=1700000000000
let now=epoch,handler,enabled=true,kind="audio",room
Date.now=()=>now
globalThis.Deno={env:{get:n=>env[n]},serve:fn=>{handler=fn}}
const authority={account_id:member,workspace_id:workspace,role:"staff",plan:"premium",entitlement_end_ms:now+7200000}
const person={memberId:member,workspaceId:workspace,enabled:true,passwordChangeRequired:false,role:"staff",plan:"premium",entitlementEndMs:authority.entitlement_end_ms}
const owner={...person,memberId:host,role:"promoteur"}
const rpc=async(url,opts)=>{
 const u=new URL(url)
 assert.equal(u.origin,root)
 assert.equal(opts.method,"POST");assert.equal(opts.redirect,"error")
 const body=JSON.parse(opts.body)
 const ok=enabled&&body.p_hash===hash
 if(u.pathname.endsWith("/wm_direct_media_admission")){
   assert.equal(body.p_call,callId)
   return Response.json(ok?{room:"wm-direct-"+callId,identity:member,peer:host,kind,endMs:now+120000}:null)
 }
 assert.equal(body.p_room,roomId)
 if(u.pathname.endsWith("/wm_room_actor_for"))return Response.json(ok?[authority]:[])
 if(u.pathname.endsWith("/wm_room_read"))return Response.json(ok?room:null)
 throw Error("unplanned request")
}
globalThis.fetch=rpc
const admission=createWideMeetAdmission({supabaseUrl:root,serviceKey:'test',fetcher:rpc})
function cmd(actor,action,value,target){
 room=applyRoom(room,actor,{roomId,action,value,target,requestId:randomUUID(),expectedRevision:room.revision},now).room
}
let phase=0
async function route(action,expected,token=session,app='WIDEMEET'){
 phase++
 const payload=action==="direct-media-grant"?{call_id:callId}:{room_id:roomId}
 const response=await handler(new Request("https://gateway.invalid/functions/v1/widemeet-room/"+action,{method:"POST",headers:{authorization:"Bearer "+token},body:JSON.stringify({...payload,app_id:app})}))
 if(response.status!==expected){console.log("WM_ROUTE_MISMATCH",phase,expected,response.status);throw Error("status")}
 assert.equal(response.headers.get('cache-control'),'no-store')
 const value=await response.json()
 if(expected!==200)assert(!value.token&&!value.url)
 return value
}
async function grant(names,direct=false){
 const data=await route(direct?"direct-media-grant":"media-grant",200)
 const g=verifyJoinToken(data.token,{...pair,now})
 assert(g&&g.identity===member&&g.sessionHash===hash&&g.expiresAt===data.expires_at)
 assert.equal(data.url,"wss://media.invalid")
 assert.deepEqual(g.sources,names)
 assert(allowedJoin(g,await admission(g),now))
 assert(!verifyJoinToken(data.token,{...pair,now:data.expires_at}))
 return {data,g}
}
async function trial(path,idx){
 now=epoch;enabled=true;kind='audio';phase=0
 delete env.WM_MEDIA_QUALIFIED;delete env.WM_DIRECT_CALL_MEDIA_QUALIFIED
 await import(path)
 assert.equal(typeof handler,"function")
 room=createRoom(owner,{id:roomId,title:"Orbite",description:"",startMs:now,durationMinutes:25,hardEndMs:owner.entitlementEndMs,invitees:[member]})
 cmd(owner,"lobby_config",true)
 cmd(person,"respond","accepted")
 cmd(owner,"start")
 await route("media-grant",401,"x")
 await route("media-grant",403,session,"INVALID")
 await route("media-grant",403)
 cmd(person,"lobby_request")
 const waiting=await route("read",200)
 assert.equal(waiting.lobbyStatus,"waiting");assert.equal(waiting.participants.length,0)
 cmd(owner,"lobby_reject",null,member)
 cmd(owner,"lock_admission",true)
 const blocked=await route("read",200)
 assert(blocked.admissionLocked&&blocked.lobbyStatus==="rejected"&&blocked.participants.length===0)
 await route("media-grant",403)
 cmd(owner,"lock_admission",false);cmd(person,"lobby_request");cmd(owner,"lobby_admit",null,member)
 const open=await route("read",200)
 assert(open.lobbyStatus==="admitted"&&open.participants.length===2)
 await route("media-grant",409)
 await route("direct-media-grant",503)
 env.WM_MEDIA_QUALIFIED="true"
 await route("direct-media-grant",503)
 env.WM_DIRECT_CALL_MEDIA_QUALIFIED="true"
 const audio=await grant(["microphone"],true)
 kind="video";const video=await grant(["camera","microphone"],true)
 kind="audio";assert(!allowedJoin(video.g,await admission(video.g),now))
 enabled=false;assert(!allowedJoin(audio.g,await admission(audio.g),now))
 enabled=true
 const first=await grant(["camera","microphone"])
 cmd(owner,"mute",null,member)
 assert(!allowedJoin(first.g,await admission(first.g),now))
 now+=1200
 const reduced=await grant(["camera"])
 cmd(owner,"pause")
 const paused=await route("read",200)
 assert.equal(paused.status,"paused")
 assert(!allowedJoin(reduced.g,await admission(reduced.g),now))
 await route("media-grant",403)
 cmd(owner,"resume")
 enabled=false
 await route("media-grant",403)
 assert(!allowedJoin(reduced.g,await admission(reduced.g),now))
 enabled=true
 now+=2400
 cmd(owner,"allow_mic",null,member);cmd(owner,"screen",true,member)
 const share=await grant(["camera","microphone","screen_share","screen_share_audio"])
 cmd(owner,"screen",false,member)
 assert(!allowedJoin(share.g,await admission(share.g),now))
 cmd(owner,"exclude",null,member)
 await route("media-grant",403)
 assert(!allowedJoin(first.g,await admission(first.g),now))
 env.WM_ROOM_QUALIFIED='false';await route("media-grant",503);env.WM_ROOM_QUALIFIED='true'
 console.log("WM_GATEWAY",idx,phase,waiting.revision,blocked.revision,open.revision,paused.revision)
 return {epoch,member,workspace,roomId,waiting,blocked,open,paused,first:first.data,reduced:reduced.data,share:share.data}
}
try{
 const a=await trial('./supabase/functions/widemeet-room/index.ts',1)
 const b=await trial('./docs/widemeet/hosted-edge/v29/widemeet-room/index.ts',2)
 for(const k of ['first','reduced','share'])assert.deepEqual(a[k],b[k])
 for(const k of ['waiting','blocked','open','paused']){
  for(const key of ['id','revision','status','lobbyStatus','admissionLocked','participants'])assert.deepEqual(a[k][key],b[k][key])
 }
 const dest="apps/android/widemeet/src/debug/assets"
 mkdirSync(dest,{recursive:true})
 writeFileSync(dest+"/local_admission.json",JSON.stringify(b),{mode:0o600})
 console.log("WM_PARITY_OK 3 4")
}catch(e){console.log("WM_CONTRACT_FAILED",phase,Number((e.stack||'').match(/bridge\.mjs:(\d+)/)?.[1]||0));process.exitCode=1}
