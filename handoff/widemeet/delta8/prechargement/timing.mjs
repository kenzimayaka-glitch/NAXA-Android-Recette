// Synthetic, paced 20 ms chunks. Recorder and network are never accessed.
import {createLiveCaptions} from '../../../../packages/media-core/widemeet-live-captions.mjs'
import {captionModel} from '../../live-caption-model.mjs'
import {execFileSync as exec,spawn} from 'node:child_process'
import {mkdtempSync,rmSync,mkdirSync,writeFileSync,readFileSync} from 'node:fs'
import {randomUUID} from 'node:crypto'
import {setTimeout as wait} from 'node:timers/promises'
import {createInterface} from 'node:readline'
import {once} from 'node:events'
import assert from 'node:assert/strict'
const env=process.env
assert(env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA' && env.GITHUB_ACTIONS==='true')
process.umask(0o077)
const modelDir=await captionModel(env)
const root=mkdtempSync(env.RUNNER_TEMP+'/pace-'),now=()=>Math.round(performance.now())
try{
const provider_id='EG_PACED001',id=randomUUID(),folder=root+'/'+provider_id
const row={id,provider_id,request_id:randomUUID(),room_id:randomUUID(),object_name:id+'.ogg'}
mkdirSync(folder)
const file=folder+'/'+row.object_name,wav=folder+'/phrase.wav'
const second=process.argv[2]==='alternate'
exec('espeak-ng',['-v',second?'fr+f3':'fr','-s',second?'150':'138','-w',wav,second?'Notre prochaine réunion concerne le calendrier des travaux du mois de septembre.':'La réunion de vendredi est terminée, merci pour votre participation.'])
const pcm=exec('ffmpeg',['-v','error','-i',wav,'-af','apad=whole_dur=8','-t','8','-ar','16000','-ac','1','-f','s16le','pipe:1'])
assert.equal(pcm.length,256000)
const wrapper=root+'/clock'
writeFileSync(wrapper,'#!'+env.PY+'\n'+`import sys,time,runpy
start=time.monotonic_ns()
from faster_whisper import WhisperModel
def mark(s):
    with open(__file__+'.ms','a') as f:f.write(s+' '+str((time.monotonic_ns()-start)//1000000)+'\\n')
mark('import')
init=WhisperModel.__init__
def timed(self,*a,**kw):
    mark('load')
    init(self,*a,**kw)
    mark('ready')
    print("READY",flush=True)
    from pathlib import Path
    import shutil
    p=Path(sys.stdin.readline().strip()).resolve(strict=True)
    assert p.name=="window.wav" and p.parent.name.startswith("wm-live-cues-") and p.stat().st_size<270000
    shutil.copyfile(p,sys.argv[2])
WhisperModel.__init__=timed
sys.argv=sys.argv[1:]
runpy.run_path(sys.argv[0],run_name="__main__")
`,{mode:0o700})
// One isolated preloaded process per synthetic window. No acoustic history.
writeFileSync(root+'/window.wav','')
const child=spawn(wrapper,['scripts/widemeet/local-asr.py',modelDir,root+'/window.wav','cue'],{env:{PATH:env.PATH,HOME:root,HF_HOME:root+'/hf',HF_HUB_OFFLINE:'1',TRANSFORMERS_OFFLINE:'1',PYTHONUTF8:'1',PYTHONNOUSERSITE:'1',OMP_NUM_THREADS:'4',TOKENIZERS_PARALLELISM:'false'},stdio:['pipe','pipe','ignore']})
child.stdin.on('error',()=>child.kill())
const lines=createInterface({input:child.stdout})[Symbol.asyncIterator]()
async function line(ms){
 const ctl=new AbortController()
 try{
  const x=await Promise.race([lines.next(),wait(ms,null,{signal:ctl.signal})])
  if(!x||x.done){child.kill();throw Error("missing result")}
  return x.value
 }finally{ctl.abort()}
}
assert.equal(await line(15000),"READY")
let times=[],write,origin,asrEnd
function openWindow({path,timeout}){
 assert.equal(timeout,15000)
 return {async source(){
  origin=now()
  child.stdin.write(path+'\n')
  const r=JSON.parse(await line(timeout))
  asrEnd=now()
  console.log('WM_SOURCE',r.duration_ms,Number(r.language==='fr'),r.segments.length,asrEnd-origin)
  return r
 },async translate(){
  child.stdin.end('translate\n')
  return JSON.parse(await line(timeout))
 },close(){child.kill()}}
}
const w=createLiveCaptions({openWindow,onDiagnostic:({stage})=>{console.log('WM_STAGE',["stat","cursor","decode","asr","write"].indexOf(stage))},modelDir,python:wrapper,activeDirectory:root,supabaseUrl:'http://127.0.0.1',serviceKey:'synthetic',fetcher:async (url,options)=>{
 const key=url.pathname.split('/').pop()
 assert.equal(url.hostname,'127.0.0.1')
 if(key==='wm_recording_runs')return Response.json([row])
 if(key==='wm_live_captions')return Response.json([])
 if(key==='wm_recording_policy'){times.push(now());return Response.json({permitted:true,request_id:row.request_id})}
 assert.equal(key,'wm_live_caption_write')
 const b=JSON.parse(options.body)
 console.log('WM_FIELDS',b.p_offset,b.p_end,Number(!!b.p_original),Number(b.p_language==='fr'),Number(b.p_uncertain),Number(!!b.p_english))
 assert(b.p_offset===0&&b.p_end===8000&&b.p_original&&b.p_language==='fr')
 write=now()
 return Response.json(true)
}})
const enc=spawn("ffmpeg",['-v','error','-f','s16le','-ar','16000','-ac','1','-i','pipe:0','-c:a','libopus',file],{stdio:['pipe','ignore','ignore']})
const done=once(enc,'close')
row.started_at=new Date().toISOString()
let t0=now(),last,max=0,tail
for(let i=0;i<400;i++){
 await wait(Math.max(0,t0+20*(i+1)-now()))
 const chunk=pcm.subarray(i*640,(i+1)*640)
 if(!enc.stdin.write(chunk))await once(enc.stdin,'drain')
 tail=now()
 max=Math.max(max,tail-(t0+20*(i+1)))
 for(let j=0;j<640;j+=2)if(Math.abs(chunk.readInt16LE(j))>=328){last=tail;break}
}
enc.stdin.end()
assert.equal((await done)[0],0)
assert(last>t0+1000 && last<tail && max<300)
const tick=now()
const n=await w.tick()
console.log('WM_ELAPSED',now()-tick,origin?now()-origin:0);child.kill()
const stamps=Object.fromEntries(readFileSync(wrapper+'.ms','utf8').trim().split('\n').map(x=>x.split(' ')))
console.log('WM_CLOCK',n,times.length,stamps.import,stamps.load,stamps.ready)
console.log('WM_TIMES',tail-t0,max,last-t0,tick-last,...times.map(t=>t-last))
assert(n===1&&times.length===4&&stamps.ready>0&&write>last)
console.log('WM_WARM_MS',tail-t0,max,last-t0,tick-last,times[1]-tick,stamps.import,stamps.ready-stamps.load,times[2]-times[1],times[3]-times[2],write-times[3],times[2]-last,write-last)
}finally{rmSync(root,{recursive:true,force:true})}
