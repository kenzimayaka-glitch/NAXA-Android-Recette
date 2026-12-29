import assert from 'node:assert/strict'
import {readFile,mkdir,link,stat} from 'node:fs/promises'
import {setTimeout as sleep} from 'node:timers/promises'
import {performance} from 'node:perf_hooks'
import {createLiveCaptions} from './packages/media-core/widemeet-live-captions.mjs'
import {idle} from './pacing.mjs'
const now=()=>performance.now()
const engine=await readFile('scripts/widemeet/live-caption-worker.mjs','utf8')
assert(engine.includes('await sleep(2000,') && engine.includes('await worker.tick()'))
for(let input of [null,0,-1,NaN,undefined])assert.equal(idle(input,17000),2000)
assert.equal(idle(1,0),2000)
assert.equal(idle(1,10000),0)
assert.equal(idle(1,6500),1500)
const m=(tag,arr)=>{
 const x=arr.slice().sort((a,b)=>a-b)
 console.log('WM_'+tag,x.length,...[.5,.95,1].map(r=>Math.round(x[Math.ceil(r*x.length)-1])))
}
globalThis.fetch=()=>{throw Error('network disabled')}
const N=32
// Replay single historical observations as constants. These are *not* samples of the model.
for(const [name,service] of [['LOCAL',16237],['SLOW',18622],['SOURCE_ONLY',9541],['BOUND',6300]]){
 for(const fixed of [1,0]){
  let cursor=0,peak=0,wait=0
  for(let i=0;i<N;i++){
   wait=Math.max(0,cursor-i*8000);peak=Math.max(peak,wait)
   cursor=i*8000+wait+service+(fixed?2000:idle(1,service))
  }
  console.log('WM_REPLAY_'+name,fixed,service,wait,peak,wait+service)
 }
}
const row={id:'00000000-0000-4000-8000-000000000001',room_id:'00000000-0000-4000-8000-000000000002',request_id:'00000000-0000-4000-8000-000000000003',provider_id:'EG_0123456789',started_at:new Date(Date.now()-400000).toISOString()}
row.object_name=row.id+'.ogg'
await mkdir(row.provider_id)
await link('tone.ogg',row.provider_id+'/'+row.object_name)
function setup(variant){
 let end=0,valid=true,no=0,idx=0,dt=0,since=0,advanced=0,closed=0
 const costs=[],jit=[],timer=[],inflight=[],db=[],work=[],waits=[],backlog=[]
 let step=0
 function response(body){return {ok:true,json:async()=>body}}
 const worker=createLiveCaptions({supabaseUrl:'https://wm.invalid',serviceKey:'fixture',activeDirectory:'.',python:'disabled',modelDir:'disabled',fetcher:async(url,init)=>{
   const body=init.body?JSON.parse(init.body):{}
   const action=url.pathname.split('/').pop()
   if(action==='wm_recording_runs')return response([row])
   if(action==='wm_recording_policy'){
    no++
    return response({permitted:valid,request_id:row.request_id})
   }
   if(action==='wm_live_captions')return response(end?[{end_ms:end}]:[])
   if(action==='wm_live_caption_write'){
    assert(valid&&body.p_offset===end&&body.p_end===end+8000&&body.p_uncertain===true&&body.p_english===null&&body.p_original==='')
    assert.equal(no,3);end=body.p_end;advanced++;return response(true)
   }
   throw Error('unexpected')
 },openWindow:({path})=>{
   const entered=now()
   costs.push(entered-since)
   return {source:async()=>{
    assert((await stat(path)).size>=256000)
    if(variant==='REVOKE')valid=false
    else {
     const synthetic=6200+[0,200,75,250,100,50,175,25][idx%8]
     const a=now()
     await sleep(synthetic)
     timer.push(now()-a);jit.push(Math.abs(now()-a-synthetic))
    }
    return {language:'en',duration_ms:8000,segments:[]}
   },translate:async()=>{throw Error('unexpected')},close:()=>{closed++}}
 }})
 return async function run(origin){
  if(variant==='REVOKE'){
   assert.equal(await worker.tick(),0);assert.equal(closed,1);assert.equal(end,0)
   assert.equal(await worker.tick(),0);assert.equal(closed,1);assert.equal(advanced,0)
   console.log('WM_REVOKE_OK');return
  }
  let due=origin
  for(idx=0;idx<N;idx++){
   const ready=origin+idx*8000
   const startAt=Math.max(ready,due)
   while(now()<startAt)await sleep(Math.max(1,Math.ceil(startAt-now())))
   no=0;since=now()
   waits.push(since-ready)
   backlog.push(Math.min(N-idx-1,Math.floor((since-ready)/8000)))
   const ok=await worker.tick()
   assert.equal(ok,1);assert.equal(closed,idx+1);assert.equal(end,(idx+1)*8000)
   const finish=now()
   const ms=finish-since
   work.push(ms)
   inflight.push(finish-ready)
   due=finish+(variant==='FIXED'?2000:idle(ok,ms))
  }
  assert.equal(advanced,N)
  for(const [n,v] of Object.entries({OPEN:costs,WAIT:waits,SERVICE:work,LAG:inflight,BACKLOG:backlog,STUB:timer,JITTER:jit}))m(variant+'_'+n,v)
  console.log('WM_END_'+variant,advanced,end,Math.round(waits.at(-1)),Math.round(inflight.at(-1)),Math.max(...backlog),Math.round(waits.slice(-8).reduce((s,x)=>x+s,0)/8-waits.slice(0,8).reduce((s,x)=>x+s,0)/8))
 }
}
await setup('REVOKE')(0)
const start=now()+50
await Promise.all([setup('FIXED')(start),setup('BOUNDED')(start)])
console.log('WM_COMPARE_DONE')
