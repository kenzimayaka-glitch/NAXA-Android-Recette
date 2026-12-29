// Only run against the isolated database initialized by the WideMeet Jobly job.
import {test} from "node:test";
import {execFileSync} from "node:child_process";
import {randomUUID,randomBytes} from "node:crypto";
import assert from "node:assert/strict";
import {dispatchPush,encryptToken,FIREBASE_PROJECT_ID as project} from "./push-delivery.mjs";
const sql=q=>execFileSync("psql",["-XqAt","-v","ON_ERROR_STOP=1"],{input:q,encoding:"utf8",stdio:["pipe","pipe","pipe"]}).trim();
test("WideMeet session target and actual dispatcher in a disposable cluster",{skip:process.env.WM_LEASE_LAB!=="yes"},async t=>{
 assert.ok(["kenzimayaka-glitch/NAXA","kenzimayaka-glitch/NAXA-Android-Recette"].includes(process.env.GITHUB_REPOSITORY));
 assert.equal(process.env.PGDATABASE,"wm_lease_local");
 assert.ok(process.env.PGHOST.startsWith(process.env.RUNNER_TEMP+"/"));
 for(const mode of ["ok","shortSession","lateClaim","nearExpiry","revoke","read","reset","changedScope","wrongClaim","missing","malformed","secondShort","firstShort","delay","rollback","exact","fraction"])await t.test(mode,async()=>{
  const id=randomUUID(),claim=randomUUID(),session=randomUUID(),account=randomUUID(),space=randomUUID(),installation=randomUUID();
  const encryptionKey=randomBytes(32).toString("hex"),token=randomBytes(64).toString("hex");
  const device=await encryptToken(token,encryptionKey);
  sql(`truncate wm_push_deliveries,wm_push_devices,wm_device_sessions;
   update fixture set unread=true,reset=false;
   insert into wm_device_sessions values('${session}',null,clock_timestamp()+interval '${mode==="shortSession"?119:240} seconds','synthetic');
   insert into wm_push_devices values('${session}','${device.ciphertext}','${device.iv}','${device.fingerprint}',null,'${account}','${space}','${installation}');
   insert into wm_push_deliveries values('${id}','${claim}','claimed','${session}',clock_timestamp()-interval '${mode==="lateClaim"?181:0} seconds','${account}','${space}','${installation}','task:synthetic');`);
  let n=0,finished=0,calls=0;
  let tick=0;
  const clock=()=>[0,1,3,mode==="rollback"?2:mode==="delay"?120001:mode==="fraction"?4.01:4][tick++];
  const changes={nearExpiry:"update wm_device_sessions set expires_at=clock_timestamp()+interval '119 seconds'",revoke:"update wm_push_devices set revoked_at=clock_timestamp()",read:"update fixture set unread=false",reset:"update fixture set reset=true",changedScope:"update wm_push_devices set workspace_id=gen_random_uuid()"};
  const rpc=async(name,p)=>{
   if(name==="wm_push_claim")return {items:[{id,claim_token:claim}]};
   assert.equal(p.p_id,id);assert.equal(p.p_claim,claim);
   if(name==="wm_push_finish"){finished++;assert.equal(p.p_status,["ok","exact"].includes(mode)?"accepted":"cancelled");return true}
   assert.equal(name,"wm_push_target");n++;
   if(n===2&&changes[mode])sql(changes[mode]+";");
   const raw=sql(`set role service_role;select public.wm_push_target('${id}','${mode==="wrongClaim"?randomUUID():claim}');`);
   if(!raw){assert.ok(["shortSession","lateClaim","wrongClaim"].includes(mode)||n===2&&changes[mode]);return null}
   const out=JSON.parse(raw);
   assert.deepEqual(Object.keys(out).sort(),["ciphertext","fingerprint","iv","remaining_ms"]);
   assert.ok(out.remaining_ms>=120000&&out.remaining_ms<=240000);
   if(mode==="missing")delete out.remaining_ms;
   if(mode==="malformed")out.remaining_ms="300000";
   if(mode==="firstShort"&&n===1)out.remaining_ms=120003;
   if(mode==="secondShort"&&n===2)out.remaining_ms=119999;
   if(["exact","fraction"].includes(mode))out.remaining_ms=n===1?120004:120001;
   return out;
  };
  let payload;
  const fetcher=async(_,o)=>{calls++;payload=JSON.parse(o.body).message;return Response.json({name:"projects/"+project+"/messages/local"})};
  const outcome=await dispatchPush({rpc,encryptionKey,project,access:"synthetic",fetcher,clock});
  const ok=Number(["ok","exact"].includes(mode));
  assert.equal(finished,1);assert.equal(calls,ok);
  assert.equal(n,["shortSession","lateClaim","wrongClaim","missing","malformed"].includes(mode)?1:2);
  assert.deepEqual(outcome,{accepted:ok,cancelled:1-ok,uncertain:0,rejected:0});
  if(ok){assert.deepEqual(payload.android,{ttl:"120s"});assert.deepEqual(payload.data,{app_id:"WIDEMEET",notification_id:id});assert.equal(payload.notification,undefined)}
 });
});
