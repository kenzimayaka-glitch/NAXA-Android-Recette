import test from "node:test";
import assert from "node:assert/strict";
import {randomUUID,randomBytes} from "node:crypto";
import {dispatchPush,encryptToken,FIREBASE_PROJECT_ID as project} from "./push-delivery.mjs";

// Exercise the scheduler's actual dispatcher with a disposable encrypted registration.
// All network requests are intercepted by the explicit fetcher.
async function dispatch(mode) {
 const id=randomUUID(),claim=randomUUID();
 const token=randomBytes(64).toString('hex'),encryptionKey=randomBytes(32).toString('hex');
 const target={...await encryptToken(token,encryptionKey),remaining_ms:240000};
 let calls=0,reads=0,finish,wire;
 const rpc=async(name,arg)=>{
  if(name==="wm_push_claim")return {items:[{id,claim_token:claim}]};
  assert.equal(arg.p_id,id);assert.equal(arg.p_claim,claim);
  if(name==="wm_push_target"){
   reads++;
   if(mode==="revoke"&&reads===2)return null;
   if(mode==="moved"&&reads===2)return {...target,fingerprint:"00".repeat(32)};
   return target;
  }
  assert.equal(name,"wm_push_finish");finish=arg;return true;
 };
 const fetcher=async(url,options)=>{
  calls++;
  wire={url,options,message:JSON.parse(options.body).message};
  if(mode==="timeout")throw Error("fixture lost response");
  if(mode==="unregistered")return Response.json({error:{details:[{errorCode:"UNREGISTERED"}]}},{status:404});
  return Response.json({name:"projects/"+project+"/messages/fixture"});
 };
 const result=await dispatchPush({rpc,encryptionKey,project,access:"synthetic",fetcher});
 assert.equal(reads,2);
 assert.equal(calls,["revoke","moved"].includes(mode)?0:1);
 assert.ok(finish);
 return {result,wire,id,finish,token};
}
test("Android requires local display authorization, browser alert stays generic",async()=>{
 const {result,wire,id,finish,token}=await dispatch("ok");
 assert.deepEqual(result,{accepted:1,rejected:0,uncertain:0,cancelled:0});
 assert.equal(finish.p_status,"accepted");
 assert.equal(wire.url,"https://fcm.googleapis.com/v1/projects/"+project+"/messages:send");
 assert.equal(wire.options.redirect,"error");
 const m=wire.message;
 assert.equal(m.token,token);
 assert.equal(Object.hasOwn(m,"notification"),false);
 assert.deepEqual(m.android,{ttl:"120s"});
 assert.deepEqual(m.data,{app_id:"WIDEMEET",notification_id:id});
 assert.deepEqual(m.webpush,{headers:{TTL:"120"},notification:{title:"WideMeet",body:"Nouvelle notification / New notification",tag:id}});
 assert.deepEqual(Object.keys(m).sort(),["android","data","token","webpush"]);
});
for(const mode of ["revoke","moved"])test("pre-send cancellation on "+mode,async()=>{
 const {result,finish}=await dispatch(mode);
 assert.equal(result.cancelled,1);assert.equal(finish.p_status,"cancelled");
});
test("revoked token is rejected",async()=>{
 const {result,finish}=await dispatch("unregistered");
 assert.equal(result.rejected,1);assert.equal(finish.p_revoke,true);
});
test("missing acknowledgement is never treated as delivery",async()=>{
 const {result,finish}=await dispatch("timeout");
 assert.equal(result.uncertain,1);assert.equal(finish.p_revoke,false);
});
