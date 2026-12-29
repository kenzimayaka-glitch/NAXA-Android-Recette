// Supplemental bench for code 8. Real local decode, no microphones, fake policy/storage only.
import {createLiveCaptions} from '../../../../packages/media-core/widemeet-live-captions.mjs'
import {captionModel} from '../../live-caption-model.mjs'
import {execFileSync as exec} from 'node:child_process'
import {mkdtempSync,rmSync,mkdirSync} from 'node:fs'
import {randomUUID} from 'node:crypto'
import {setTimeout as wait} from 'node:timers/promises'
import assert from 'node:assert/strict'
const env=process.env
assert(env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA' && env.GITHUB_ACTIONS==='true')
process.umask(0o077)
const modelDir=await captionModel(env)
const root=mkdtempSync(env.RUNNER_TEMP+'/latency-'),now=()=>Math.round(performance.now())
try{
const provider_id='EG_LATENCY01',id=randomUUID(),folder=root+'/'+provider_id
const row={id,provider_id,request_id:randomUUID(),room_id:randomUUID(),object_name:id+'.ogg'}
mkdirSync(folder)
const file=folder+'/'+row.object_name,wav=folder+'/phrase.wav'
exec('espeak-ng',['-v','fr+f3','-s','150','-w',wav,'Notre prochaine réunion concerne le calendrier des travaux du mois de septembre.'])
exec('ffmpeg',['-v','error','-i',wav,'-af','apad=whole_dur=8','-t','8','-c:a','libopus',file])
const pcm=exec('ffmpeg',['-v','error','-i',file,'-ar','16000','-ac','1','-f','s16le','pipe:1'])
let last=pcm.length/2-1
while(last>=0&&Math.abs(pcm.readInt16LE(2*last))<328)last--
const end=Math.round(1000*(last+1)/16000)
assert(end>1000 && end<7950)
let phase,checks,writes,cursor=0,times,lastText,elapsed,allowed=true,cost=0,dropped=false,muted=false
const opts={modelDir,python:env.PY,activeDirectory:root,supabaseUrl:'http://127.0.0.1',serviceKey:'synthetic',fetcher:async (url,options)=>{
 const key=url.pathname.split('/').pop()
 assert.equal(url.hostname,'127.0.0.1')
 if(key==='wm_recording_policy'){
  checks++;times.push(now())
  if(phase===2 && checks===3)allowed=false
 }
 if(cost)await wait(cost,undefined,{signal:options.signal})
 if(key==='wm_recording_runs')return Response.json([row])
 if(key==='wm_live_captions')return Response.json(cursor?[{end_ms:cursor}]:[])
 if(key==='wm_recording_policy')return Response.json({permitted:allowed,request_id:row.request_id})
 assert.equal(key,'wm_live_caption_write')
 const b=JSON.parse(options.body)
 assert(allowed&&b.p_offset===cursor&&b.p_end===8000)
 assert.equal(Boolean(b.p_original),!muted)
 if(!muted)assert.equal(b.p_language,'fr')
 if(muted)assert(!b.p_english && b.p_uncertain)
 lastText=b.p_original
 writes++
 cursor=b.p_end
 if(phase===3){dropped=true;throw Error('lost acknowledgement')}
 return Response.json(true)
}}
for(phase=0;phase<5;phase++){
 const worker=createLiveCaptions(opts)
 cost=phase===1?280:0
 checks=0;writes=0;times=[];cursor=0;allowed=true;lastText=null;muted=phase===4
 row.request_id=randomUUID()
 if(muted)exec('ffmpeg',['-y','-v','error','-f','lavfi','-i','anullsrc=r=16000:cl=mono','-t','8','-c:a','libopus',file])
 row.started_at=new Date(Date.now()-8000).toISOString()
 const start=now()
 const n=await worker.tick()
 const done=now()
 console.log('WM_PHASE',phase,n,checks,writes,done-start)
 if(phase<2){
  assert(n===1&&checks===4&&writes===1&&lastText)
  const [before,decode,source,translation]=times
  console.log('WM_LATENCY_MS',phase,end,8000-end,cost,decode+cost-start,source-decode-cost,translation-source-cost,done-translation,done-start,source-start+8000-end,done-start+8000-end)
 }else if(phase===2){
  assert(n===0&&checks===3&&!allowed&&!writes&&!cursor)
  assert.equal(await worker.tick(),0)
  assert(!writes&&checks===4)
  console.log('WM_WITHDRAW_THEN_BLOCK')
 }else if(phase===3){
  assert(dropped&&writes===1&&n===0&&cursor===8000)
  assert.equal(await createLiveCaptions(opts).tick(),0)
  assert.equal(writes,1)
  console.log('WM_RESUME_NO_DUPLICATE')
 }else{
  assert(n===1&&writes===1&&!lastText)
  console.log('WM_MUTED_NO_TEXT')
 }
}
}finally{rmSync(root,{recursive:true,force:true})}
