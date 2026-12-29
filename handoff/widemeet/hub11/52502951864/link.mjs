import {sendPush,FIREBASE_PROJECT_ID} from './delivery.mjs'
import {readFileSync,writeFileSync,mkdirSync} from 'node:fs'
import assert from 'node:assert/strict'
globalThis.fetch=()=>{throw Error("network disabled")}
const issued=JSON.parse(readFileSync('issued.json'))
const list=[],seen=new Set()
for(const {delivery,kind,key,ttl,generation,route} of issued){
 assert.equal(route,'inbox')
 assert.equal(kind,'minutes_published')
 assert.notEqual(key,delivery)
 assert.equal(ttl,110)
 let count=0
 let removed=false
 const capture=async (_,o)=>{
  const {message:m}=JSON.parse(o.body)
  assert.deepEqual(m.data,{notification_id:delivery,app_id:'WIDEMEET'})
  assert(!m.notification&&!m.android.notification)
  assert.equal(m.android.ttl,'120s')
  assert(!seen.has(delivery))
  // Restrict only the Android sandbox envelope to the remaining lifetime.
  const envelope={data:m.data,ttl:Math.min(ttl,parseInt(m.android.ttl,10))}
  assert.equal(envelope.ttl,110)
  list.push({envelope,kind,key,generation,route})
  seen.add(delivery);count++
  return {ok:true,json:async()=>({name:'projects/'+FIREBASE_PROJECT_ID+'/messages/mock'})}
 }
 const fake={project:FIREBASE_PROJECT_ID,access:'offline',token:'q'.repeat(44),id:delivery,sessionBound:true,fetcher:capture}
 assert.equal((await sendPush(fake)).status,'accepted')
 const result=await sendPush({...fake,id:'f24815a3-b1a0-4ca4-8464-0dbdc5713226',token:'s'.repeat(44),fetcher:async()=>({ok:false,json:async()=>({error:{status:'UNREGISTERED'}})})})
 assert(result.revoke && result.status==='rejected')
 const vault=new Map([[generation,'s'.repeat(44)],[generation+1,fake.token]])
 if(result.revoke&&vault.get(generation)==='s'.repeat(44))removed=vault.delete(generation)
 assert(removed&&!vault.has(generation)&&vault.get(generation+1)===fake.token&&count===1)
}
assert.equal(list.length,3)
const dir='../apps/android/widemeet/src/debug/assets'
mkdirSync(dir,{recursive:true})
writeFileSync(dir+'/receipts.json',JSON.stringify(list))
console.log('WM_HUB_DATA 3 TTL_SOURCE 120 TTL_LAB 110 UNREGISTERED 3')
