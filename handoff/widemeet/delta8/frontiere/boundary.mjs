// Supplemental signal-boundary experiment. No ASR, no service, no final write.
import {execFileSync as exec} from "node:child_process"
import {mkdtempSync,rmSync,readFileSync} from "node:fs"
import assert from "node:assert/strict"
const env=process.env
assert(env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA'&&env.GITHUB_ACTIONS==='true')
process.umask(0o077)
const folder=mkdtempSync(env.RUNNER_TEMP+'/boundary-')
try {
 const fixture=index=>{
 const wav=folder+'/'+index+'.wav'
 const second=index===1
exec('espeak-ng',['-v',second?'fr+f3':'fr','-s',second?'150':'138','-w',wav,second?'Notre prochaine réunion concerne le calendrier des travaux du mois de septembre.':'La réunion de vendredi est terminée, merci pour votre participation.'])
const pcm=exec('ffmpeg',['-v','error','-i',wav,'-af','apad=whole_dur=8','-t','8','-ar','16000','-ac','1','-f','s16le','pipe:1'])
assert.equal(pcm.length,256000)

 return pcm
 }
 const signals=[fixture(0),fixture(1)]
 function ogg(samples,name) {
  const file=folder+'/'+name+'.ogg'
  exec("ffmpeg",['-v','error','-f','s16le','-ar','16000','-ac','1','-i','pipe:0','-c:a','libopus',file],{input:samples})
  const decoded=exec("ffmpeg",['-nostdin','-v','error','-i',file,'-ss','0','-t','8','-vn','-ac','1','-ar','16000','-c:a','pcm_s16le','-f','s16le','pipe:1'])
  assert.equal(decoded.length,samples.length)
  return decoded
 }
 // Causal detector, 20 ms blocks, 500 ms consecutive silence, no change to minimum duration.
 function analyze(pcm){
  let active=[],last=0,cut=null
  for(let i=0;i<pcm.length;i+=640){
   const time=(i+640)/32
   let voiced=false
   for(let j=i;j<i+640;j+=2)if(Math.abs(pcm.readInt16LE(j))>=328){voiced=true;break}
   if(voiced){active.push(time);last=time}
   if(cut===null&&last>0&&time>=5000&&time-last>=500)cut=time
  }
  const ms=cut??8000
  const prefix=pcm.subarray(0,ms*32),rest=pcm.subarray(ms*32)
  assert(prefix.length>=160000 && prefix.length<=256000)
  assert(Buffer.concat([prefix,rest]).equals(pcm))
  const zero=Buffer.alloc(256000);prefix.copy(zero)
  return [last,ms,8000-ms,active.filter(x=>x>ms).length,Number(pcm.equals(zero))]
 }
 for(let i=0;i<2;i++){
  const x=signals[i],d=ogg(x,i)
  const a=analyze(x),b=analyze(d)
  console.log("WM_BOUNDARY",i,...a,...b)
  assert(b[1]>=5000&&b[1]<=8000&&b[3]===0)
 }
 const resumed=Buffer.from(signals[0])
 signals[1].copy(resumed,5360*32,0,2640*32)
 const b=analyze(ogg(resumed,'resume'))
 console.log("WM_PAUSE",...b)
 assert(b[3]>0&&b[4]===0)
 const silent=analyze(ogg(Buffer.alloc(256000),'silent'))
 assert(silent[0]===0&&silent[1]===8000)
 const stream=Buffer.concat([signals[0],signals[1]]).subarray(0,256000)
 signals[1].copy(stream,4400*32,0,3600*32)
 const t=analyze(ogg(stream,'continuous'))
 console.log("WM_CONTINUOUS",...t)
 assert(t[1]===8000)
 console.log('WM_BOUNDARY_GUARDS',1,1)
} finally {rmSync(folder,{recursive:true,force:true})}
