// Server-only caption worker. Reuses the *already active* consented Egress file;
// never requests a microphone, creates a recording, or transmits raw audio.
import {spawn} from 'node:child_process'
import {fileURLToPath} from 'node:url'
import {execFile} from "node:child_process";
import {promisify} from "node:util";
import {mkdtemp,rm,stat,realpath,lstat} from "node:fs/promises";
import {resolve,join} from "node:path";
import {tmpdir} from "node:os";
import {runLocalAsr} from "./widemeet-transcription.mjs";
const exec=promisify(execFile),uuid=/^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$/;
import {createInterface} from 'node:readline'
import {setTimeout as delay} from 'node:timers/promises'
import assert from 'node:assert/strict'

const script=fileURLToPath(new URL('../../scripts/widemeet/local-asr.py',import.meta.url))
function openLocalCue({python,modelDir,path,home,timeout}){
 const child=spawn(resolve(python),[script,resolve(modelDir),resolve(path),'cue'],{
  env:{PATH:process.env.PATH,HOME:home,HF_HOME:home+'/hf',HF_HUB_OFFLINE:'1',TRANSFORMERS_OFFLINE:'1',
   PYTHONUTF8:'1',PYTHONNOUSERSITE:'1',OMP_NUM_THREADS:'4',TOKENIZERS_PARALLELISM:'false'},
  stdio:['pipe','pipe','ignore']
 })
 child.stdin.on('error',()=>child.kill())
 child.on('error',()=>child.stdout.destroy())
 const lines=createInterface({input:child.stdout})[Symbol.asyncIterator]()
 let state='source'
 function close(){
  state='closed'
  child.stdin.end()
  if(child.exitCode===null)child.kill()
 }
 async function next(step){
  assert.equal(state,step)
  state='waiting'
  if(step==='translate')child.stdin.end('translate\n')
  const abort=new AbortController()
  try{
   const row=await Promise.race([lines.next(),delay(timeout,null,{signal:abort.signal})])
   assert(row&&!row.done&&row.value.length<=1048576)
   const value=JSON.parse(row.value)
   state=step==='source'?'translate':'done'
   return value
  }finally{abort.abort()}
 }
 return {source:()=>next('source'),translate:()=>next('translate'),close}
}

// Reject invalid timing, missing confidence and unrelated translation windows.
function cueText(cue){
 if(typeof cue?.language!=="string"||!/^[a-z]{2,3}$/.test(cue.language)||
    !Number.isSafeInteger(cue.duration_ms)||cue.duration_ms<5000||cue.duration_ms>8100||
    !Array.isArray(cue.segments)||cue.segments.length>1000)throw Error("invalid cue")
 let previous=-1
 for(const segment of cue.segments){
  if(typeof segment?.text!=="string"||!segment.text.trim()||segment.text.length>2000||
     typeof segment.uncertain!=="boolean"||!Number.isSafeInteger(segment.start_ms)||
     !Number.isSafeInteger(segment.end_ms)||segment.start_ms<0||segment.start_ms<previous||
     segment.end_ms<=segment.start_ms||segment.end_ms>cue.duration_ms)throw Error("invalid segment")
  previous=segment.start_ms
 }
 const text=cue.segments.map(x=>x.text.trim()).join(" ")
 if(text.length>4000)throw Error("caption too long")
 return text
}

// Segmentation can split or merge phrases. Every voiced span still needs a
// positive temporal intersection in both directions within the decoded window.
function coincides(left,right) {
 let i=0;
 for(const span of left) {
  while(i<right.length&&right[i].end_ms<=span.start_ms)i++;
  if(i===right.length||right[i].start_ms>=span.end_ms)return false;
 }
 return true;
}

export function createLiveCaptions({supabaseUrl,serviceKey,activeDirectory,python,modelDir,fetcher=fetch,onDiagnostic=()=>{},openWindow=null}){
 const base=new URL(supabaseUrl),root=resolve(activeDirectory),offsets=new Map(),locks=new Set();
 if(!(base.protocol==="https:"||base.protocol==="http:"&&["127.0.0.1","[::1]","localhost"].includes(base.hostname))||base.username||base.password||base.pathname!=="/"||base.search||base.hash||!serviceKey||!python||!modelDir)throw Error("invalid captions configuration");
 const headers={apikey:serviceKey,Authorization:"Bearer "+serviceKey,"Content-Type":"application/json"};
 async function db(path,body){const r=await fetcher(new URL("/rest/v1/"+path,base),{method:body===undefined?"GET":"POST",headers,body:body===undefined?undefined:JSON.stringify(body),redirect:"error",cache:"no-store",signal:AbortSignal.timeout(5000)});if(!r.ok)throw Error("caption backend");return r.json()}
 async function permitted(row){const p=await db("rpc/wm_recording_policy",{p_room:row.room_id});return uuid.test(row.request_id)&&p?.permitted===true&&p.request_id===row.request_id}
 async function one(row){
  if(!uuid.test(row.id)||!uuid.test(row.room_id)||row.object_name!==row.id+".ogg"||!/^EG_[A-Za-z0-9]{8,64}$/.test(row.provider_id??"")||locks.has(row.id)||!(await permitted(row)))return false;
  locks.add(row.id);let dir,window,stage="stat";
  const note=(reason)=>{try{onDiagnostic({stage,reason})}catch{}};
  try{
   // LiveKit v1.14.1 writes active data under TmpDir/EgressId/basename, then uploads to final storage.
   const rootPath=await realpath(root),directory=resolve(rootPath,row.provider_id),file=resolve(directory,row.object_name);
   if(await realpath(directory)!==directory||await realpath(file)!==file||!(await lstat(file)).isFile()){note("invalid_active_path");return false;}
   if((await stat(file)).size<1000){note("buffer_not_ready");return false;}
   stage="cursor";
   const previous=(await db("wm_live_captions?recording_id=eq."+row.id+"&select=end_ms"))[0];
   const elapsed=Math.max(0,Date.now()-Date.parse(row.started_at));
   // Never advance an unconfirmed cursor solely from wall time: Egress may buffer output.
   const offset=Math.max(offsets.get(row.id)??0,previous?.end_ms??0);
   if(offset>elapsed){note("cursor_ahead_of_elapsed");return false;}
   dir=await mkdtemp(join(tmpdir(),"wm-live-cues-"));const wav=join(dir,"window.wav");
   // Read only a bounded 8 s window; tolerate the not-yet-finalized Ogg stream.
   stage="decode";
   await exec("ffmpeg",["-nostdin","-v","error","-y","-i",file,"-ss",String(offset/1000),"-t","8","-vn","-ac","1","-ar","16000","-c:a","pcm_s16le",wav],{timeout:12000,maxBuffer:65536,env:{PATH:process.env.PATH??"/usr/bin:/bin",HOME:dir}});
   if((await stat(wav)).size<160000){note("window_not_ready");return false;}
   if(!(await permitted(row)))return false;
   stage="asr";
   const input={python,modelDir,path:wav,home:dir,timeout:15000};
   window=(openWindow ?? openLocalCue)(input);
   const source=window?await window.source():await runLocalAsr(input);
   if(source.duration_ms<5000||source.duration_ms>8100){note("window_duration");return false;}
   const original=cueText(source)
   let english=source.language==="en"&&original?original:null
   let uncertain=!original||source.segments.some(x=>x.uncertain)
   // Actual Whisper speech translation to English; no fabricated support for other targets.
   if(source.language==="fr"&&original){
    if(!(await permitted(row)))return false;
    try{
     const translated=window?await window.translate():await runLocalAsr({...input,translate:true})
     const text=cueText(translated)
     if(!text||translated.duration_ms!==source.duration_ms||translated.language!==source.language||
        !coincides(source.segments,translated.segments)||!coincides(translated.segments,source.segments))
      throw Error("translation not confirmed")
     english=text
     uncertain||=translated.segments.some(x=>x.uncertain)
    }catch{uncertain=true;english=null}
   }
   if(!(await permitted(row)))return false;
   const end=offset+source.duration_ms;
   stage="write";
   const ok=await db("rpc/wm_live_caption_write",{p_room:row.room_id,p_recording:row.id,p_offset:offset,p_end:end,p_language:source.language,p_original:original,p_english:english,p_uncertain:uncertain});
   if(ok===true)offsets.set(row.id,end);else note("policy_or_cursor_rejected");return ok===true;
  }catch{note("stage_failed");return false}finally{window?.close();locks.delete(row.id);if(dir)await rm(dir,{recursive:true,force:true})}
 }
 // Traverse active recordings in bounded pages. A long recording must not
 // permanently block a later one, even when its policy endpoint is unavailable.
 let after=null,busy=false;
 const seen=new Set();
 return {async tick(){
  if(busy)return 0;
  busy=true;
  try{
   const rows=await db("wm_recording_runs?phase=eq.active&disposition=eq.retain&select=id,room_id,request_id,object_name,provider_id,started_at&order=id.asc&limit=20"+(after?"&id=gt."+after:""));
   if(!Array.isArray(rows)||rows.length>20||rows.some((r,i)=>!uuid.test(r?.id)||r.id<=(i?rows[i-1].id:after??"")))throw Error("invalid caption page");
   let published=0;
   for(const row of rows){
    seen.add(row.id);
    try{if(await one(row))published++}
    catch{try{onDiagnostic({stage:"recording",reason:"stage_failed"})}catch{}}
   }
   if(rows.length===20)after=rows.at(-1).id;
   else{
    after=null;
    for(const id of offsets.keys())if(!seen.has(id))offsets.delete(id);
    seen.clear();
   }
   return published;
  }finally{busy=false}
 }};
}
