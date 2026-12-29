import assert from 'node:assert/strict'
import {randomBytes,randomUUID} from 'node:crypto'
import {execFileSync} from 'node:child_process'
import {dispatchPush,encryptToken,FIREBASE_PROJECT_ID as project} from './push-delivery.mjs'
globalThis.fetch=()=>{throw Error('offline')}
const now=1000000, expires=1120000
function preview(rows){
 return JSON.parse(execFileSync("python3",["-B","projection.py"],{input:JSON.stringify(rows),encoding:"utf8"}))
}
const cases=[
 ["full",0,0,"accepted"],["margin",0,29999,"accepted",1150000],
 ["short",1,1,"cancelled"],["two",118000,118000,"cancelled"],["expired",120000,120000,"cancelled"],
 ["race",0,1,"uncertain"],["replaced",0,0,"cancelled"],
 ...["consent","permission","channel","authorized","unread","signed_in","pending","session_bound","generation","session","extension"].map(x=>[x,0,0,"cancelled"])
]
let observed=0,declined=0,raced=0
for(const [kind,check,depart,expected,limit=expires] of cases){
 const raw=randomBytes(32).toString("hex"),token=randomBytes(64).toString('hex')
 const target=await encryptToken(token,raw)
 const [reserved,atRead,atDepart]=preview([[now,limit,"",false],[now+check,limit,kind,false],[now+depart,limit,kind,false]])
 const id=reserved.data.notification_id,claim=randomUUID()
 const leases=new Map([[id+":"+claim,{atRead,atDepart}]])
 let reads=0,finishes=0,attempts=0,projections=0,reservation=true
 const rpc=async(op,p)=>{
  if(op==="wm_push_claim"){
   assert.deepEqual(p,{p_limit:1})
   if(!reservation)return {items:[]}
   reservation=false
   return {items:[{id,claim_token:claim}]}
  }
  const lease=leases.get(p.p_id+":"+p.p_claim)
  assert(lease)
  if(op==="wm_push_target"){
   assert.deepEqual(p,{p_id:id,p_claim:claim})
   if(++reads===1)return target
   if(!lease.atRead)return null
   return kind==="replaced"?{...target,fingerprint:"other"}:target
  }
  assert.equal(op,"wm_push_finish")
  assert.equal(p.p_status,expected)
  if(expected==="cancelled")assert.equal(p.p_error,"SCOPE_LOST")
  if(expected==="uncertain")assert.equal(p.p_error,"PROVIDER_UNCONFIRMED")
  assert.equal(p.p_revoke,false)
  finishes++;leases.delete(id+":"+claim);return true
 }
 const fetcher=async(_,opts)=>{
  attempts++
  const msg=JSON.parse(opts.body).message
  const current=leases.get(id+":"+claim)?.atDepart
  if(!current)throw Error("no lease")
  assert(!msg.notification)
  assert.deepEqual({android:msg.android,data:msg.data},current)
  assert.equal(msg.token,token)
  assert.equal(opts.redirect,"error")
  projections++
  return Response.json({name:"projects/"+project+"/messages/offline"})
 }
 const run=()=>dispatchPush({rpc,encryptionKey:raw,project,access:"fixture",fetcher,limit:1})
 const total={accepted:0,cancelled:0,uncertain:0,rejected:0}
 assert.deepEqual(await run(),{...total,[expected]:1})
 assert.deepEqual(await run(),total)
 assert.equal(reads,2);assert.equal(finishes,1);assert.equal(leases.size,0)
 assert.equal(attempts,expected==="cancelled"?0:1)
 assert.equal(projections,expected==="accepted"?1:0)
 if(expected==="accepted")observed++
 if(expected==="cancelled")declined++
 if(expected==="uncertain"){assert.equal(atDepart,null);raced++}
}
const remaining=preview([0,1,1000,118000,119000,119001,120000].map(t=>[now+t,expires,"",true]))
assert.deepEqual(remaining.map(x=>x?.android.ttl??null),["120s","119s","119s","2s","1s",null,null])
console.log("WM_FIXED_LAB",cases.length,observed,declined,raced)
console.log("WM_ONCE",cases.length)
console.log("WM_PROJECTED_ONLY",remaining.length)
