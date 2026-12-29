// Jobly only. Silence provides a valid container, no inference or real speech.
import test from 'node:test'
import assert from 'node:assert/strict'
import {mkdtemp,mkdir,rm} from 'node:fs/promises'
import {execFileSync} from 'node:child_process'
import {tmpdir} from 'node:os'
import {join} from 'node:path'
import {randomUUID} from 'node:crypto'
import {createLiveCaptions} from './widemeet-live-captions.mjs'

const cases=[
 ['same',[[0,2000]],[[0,2000]],true],
 ['merge',[[0,900],[1200,2000]],[[0,2000]],true],
 ['split',[[100,2000]],[[0,900],[1200,2100]],true],
 ['touch',[[0,2000]],[[2000,3000]],false],
 ['gap',[[0,1000]],[[3000,4200]],false],
 ['extra',[[0,500]],[[0,900],[1400,2300]],false],
 ['missing',[[0,500],[1900,2500]],[[0,900]],false],
 ['uncertain',[[0,2000]],[[0,2000]],true],
 ['withdraw',[[0,2000]],[[0,2000]],false]
]
test('translation intervals in the live worker',{skip:process.env.WM_CUE_LAB!=='yes'},async t=>{
 const root=await mkdtemp(join(tmpdir(),'wm-overlap-'))
 try{
  const id=randomUUID(),room_id=randomUUID(),request_id=randomUUID(),provider_id='EG_Synthetic01'
  const row={id,room_id,request_id,provider_id,object_name:id+'.ogg',started_at:new Date(Date.now()-12000).toISOString()}
  await mkdir(join(root,provider_id))
  execFileSync('ffmpeg',['-v','error','-nostdin','-f','lavfi','-i','anullsrc=r=16000:cl=mono','-t','8','-c:a','libvorbis',join(root,provider_id,row.object_name)])
  for(const [mode,fr,en,allow] of cases)await t.test(mode,async()=>{
   let active=true,closed=false,write=null,translated=0
   const fetcher=async(url,options)=>{
    const path=url.pathname.split('/').pop()
    if(path==='wm_recording_runs')return Response.json([row])
    if(path==='wm_live_captions')return Response.json([])
    if(path==='wm_recording_policy')return Response.json({permitted:active,request_id})
    if(path==='wm_live_caption_write'){assert.ok(active);assert.equal(write,null);write=JSON.parse(options.body);return Response.json(true)}
    throw Error('unexpected path')
   }
   const cue=(spans,text)=>({duration_ms:8000,language:'fr',segments:spans.map(([start_ms,end_ms])=>({start_ms,end_ms,text,uncertain:mode==='uncertain'&&text==='Hello'}))})
   const openWindow=()=>({source:async()=>cue(fr,'Bonjour'),translate:async()=>{translated++;if(mode==='withdraw')active=false;return cue(en,'Hello')},close:()=>{closed=true}})
   const w=createLiveCaptions({activeDirectory:root,supabaseUrl:'http://127.0.0.1',serviceKey:'fixture',python:'unused',modelDir:'unused',openWindow,fetcher})
   assert.equal(await w.tick(),Number(active))
   assert.equal(translated,1);assert.ok(closed)
   if(!active){assert.equal(write,null);return}
   assert.equal(write.p_original,fr.map(()=>'Bonjour').join(' '))
   assert.equal(write.p_english,allow?en.map(()=>'Hello').join(' '):null)
   assert.equal(write.p_uncertain,!allow||mode==='uncertain')
  })
 }finally{await rm(root,{recursive:true,force:true})}
})
