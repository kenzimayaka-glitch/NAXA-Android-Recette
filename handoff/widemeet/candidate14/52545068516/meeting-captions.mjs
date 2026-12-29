// Disposable Jobly only. Synthetic room state and audio. No physical devices or production credentials.
import assert from 'node:assert/strict'
import {createHash,randomUUID,randomBytes} from 'node:crypto'
import {readFileSync,writeFileSync,mkdirSync,existsSync,statSync,rmSync} from 'node:fs'
import {createServer} from 'node:http'
import {execFileSync,spawn} from 'node:child_process'
import {setTimeout as wait} from 'node:timers/promises'
import {RoomServiceClient} from 'livekit-server-sdk'
import pg from 'pg'
import {composeWideMeetRelay} from '../../private-relay.mjs'
import {createLiveCaptions} from '../../../../packages/media-core/widemeet-live-captions.mjs'
const dir=process.env.RUNNER_TEMP,file=n=>dir+'/speech-'+n
assert(process.env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA'&&process.env.PGDATABASE==='wm_disposable'&&dir)
process.umask(0o077)
const db=new pg.Client()
await db.connect()
const q=async(sql,args)=>(await db.query(sql,args)).rows
const scalar=async(sql,args)=>(await q(sql,args))[0].result
assert.equal(await scalar('select current_database() as result'),'wm_disposable')
await db.query(`
create table wm_rooms(id uuid primary key, state jsonb);
create table actors(token_hash text primary key, account_id uuid);
create table wm_recording_runs(id uuid primary key, room_id uuid, phase text,disposition text,request_id uuid);
create table wm_live_captions(room_id uuid primary key,recording_id uuid,offset_ms bigint,end_ms bigint,language text,original_text text,english_text text,uncertain boolean,expires_at timestamptz);
create table approval(room_id uuid,permitted boolean,request_id uuid);
create function wm_room_actor_for(text,uuid) returns table(account_id uuid) language sql as $$select account_id from actors where token_hash=$1$$;
create function wm_room_read(text,uuid) returns jsonb language sql as $$select state from wm_rooms where id=$2$$;
create function wm_recording_policy(uuid) returns jsonb language sql as $$select to_jsonb(a) from approval a where room_id=$1$$;`)
for(const name of ['read','write']){
 const sql=readFileSync('scripts/widemeet/host/lab/live-'+name+'.sql','utf8')
 assert(sql.startsWith('CREATE OR REPLACE FUNCTION public.wm_live_caption_'+name+'('))
 await db.query(sql)
}
const random=()=>randomBytes(32).toString('hex'),hash=s=>createHash('sha256').update(s).digest('hex')
const {key,secret}=JSON.parse(readFileSync(file('credentials')))
const serviceKey=random(),sessions=[random(),random(),random()],ids=[randomUUID(),randomUUID()],workspaceId=randomUUID(),room=randomUUID()
const parts=ids.map((memberId,i)=>({memberId,mic:i===0,screen:false,consent:true,response:'accepted',excluded:false,lobbyStatus:i?'waiting':'admitted'}))
const state={id:room,status:'open',hostId:ids[0],endMs:Date.now()+230000,lobbyRequired:true,workspaceId,participants:parts}
const id=randomUUID(),row={id,room_id:room,request_id:randomUUID(),object_name:id+'.ogg',provider_id:'EG_SYNTHETIC01',started_at:new Date().toISOString()}
for(let i=0;i<2;i++)await q('insert into actors values($1,$2)',[hash(sessions[i]),ids[i]])
await q('insert into wm_rooms values($1,$2)',[room,state])
await q("insert into wm_recording_runs values($1,$2,'active','retain',$3)",[id,room,row.request_id])
await q('insert into approval values($1,true,$2)',[room,row.request_id])
let checks=0,withdrawAt=0,missing=false,writes=0
const rpc=createServer(async(req,res)=>{
 const send=value=>{res.writeHead(200,{'content-type':'application/json'});res.end(JSON.stringify(value))}
 try{
  assert.equal(req.headers.authorization,'Bearer '+serviceKey)
  if(req.url.startsWith('/rest/v1/wm_recording_runs?'))return send([missing?{...row,request_id:null}:row])
  if(req.url.startsWith('/rest/v1/wm_live_captions?'))return send([])
  let raw='';for await(const c of req)raw+=c
  const b=JSON.parse(raw),i=sessions.findIndex(s=>hash(s)===b.p_hash)
  assert.equal(b.p_room,room)
  switch(req.url){
   case '/rest/v1/rpc/wm_room_actor_for':return send(i>=0&&i<2?[{account_id:ids[i],workspace_id:workspaceId,role:i?'staff':'owner',plan:'premium',entitlement_end_ms:state.endMs}]:[])
   case '/rest/v1/rpc/wm_room_read':return send(state)
   case '/rest/v1/rpc/wm_recording_policy':return send({permitted:++checks!==withdrawAt,request_id:missing?null:row.request_id})
   case '/rest/v1/rpc/wm_live_caption_write':
    writes++
    assert.equal(b.p_recording,id)
    return send(await scalar('select wm_live_caption_write($1,$2,$3,$4,$5,$6,$7,$8) as result',[room,id,b.p_offset,b.p_end,b.p_language,b.p_original,b.p_english,b.p_uncertain]))
   case '/rest/v1/rpc/wm_live_caption_read':return send(await scalar('select wm_live_caption_read($1,$2,$3) as result',[b.p_hash,room,b.p_language]))
   default:throw Error('unexpected')
  }
 }catch{res.writeHead(500);res.end()}
})
await new Promise(r=>rpc.listen(54321,'127.0.0.1',r))
const supabaseUrl='http://127.0.0.1:54321',url='wss://127.0.0.1:8443'
const env={SUPABASE_URL:supabaseUrl,SUPABASE_SERVICE_ROLE_KEY:serviceKey,WM_ROOM_QUALIFIED:'true',WM_LIVE_CAPTIONS_QUALIFIED:'true',WM_MEDIA_QUALIFIED:'true',WM_LIVEKIT_URL:url,WM_LIVEKIT_API_KEY:key,WM_LIVEKIT_API_SECRET:secret}
let handle
globalThis.Deno={env:{get:k=>env[k]},serve:f=>handle=f}
await import('../../../../docs/widemeet/hosted-edge/v29/widemeet-room/index.ts')
async function api(i,status,language){
 const request=language?{action:'live-captions',data:{room_id:room,language}}:{room_id:room}
 const r=await handle(new Request('https://fixture.invalid/'+(language?'transcription':'media-grant'),{method:'POST',headers:{authorization:'Bearer '+sessions[i]},body:JSON.stringify({app_id:'WIDEMEET',...request})}))
 assert.equal(r.status,status)
 return r.json()
}
await api(1,403)
await api(2,403)
parts[1].lobbyStatus='admitted'
const sync=()=>q('update wm_rooms set state=$1',[state])
await sync()
import {dispatchPush,encryptToken,FIREBASE_PROJECT_ID as project} from '../../../../packages/widemeet-domain/push-delivery.mjs'
let packet
const targetKey=random(),target=await encryptToken(random(),targetKey)
const subject={room,person:ids[1],session:hash(sessions[1])}
async function notice(revoked){
 const delivery=randomUUID(),claim=randomUUID()
 let reads=0,finish=0,projected=0,consumed=false
 const rpc=async(op,p)=>{
  if(op==='wm_push_claim'){
   if(consumed)return {items:[]}
   consumed=true
   return {items:[{id:delivery,claim_token:claim}]}
  }
  assert(p.p_id===delivery&&p.p_claim===claim)
  if(op==='wm_push_target'){
   reads++
   const current=await scalar("select state as result from wm_rooms where id=$1",[subject.room])
   const actor=await scalar("select account_id as result from actors where token_hash=$1",[subject.session])
   const part=current.participants.find(x=>x.memberId===actor)
   return actor===subject.person&&part&&!part.excluded&&part.lobbyStatus==='admitted'?target:null
  }
  assert.equal(op,'wm_push_finish')
  assert.equal(p.p_status,revoked?'cancelled':'accepted')
  finish++
  return true
 }
 const fetcher=async(_,options)=>{
  const m=JSON.parse(options.body).message
  assert.deepEqual(m.data,{app_id:'WIDEMEET',notification_id:delivery})
  assert.deepEqual(m.android,{ttl:'120s'})
  assert(!m.notification&&!JSON.stringify(m).includes(room))
  packet={envelope:{data:m.data,ttl:parseInt(m.android.ttl)},workspace:workspaceId,member:subject.person}
  projected++
  return Response.json({name:'projects/'+project+'/messages/fixture'})
 }
 const run=()=>dispatchPush({rpc,encryptionKey:targetKey,project,access:'fixture',fetcher,limit:1})
 await run();await run()
 assert.equal(projected,revoked?0:1)
 assert.equal(finish,1)
 assert.equal(reads,revoked?1:2)
 console.log(revoked?'WM_NOTICE_EXCLUDED_ZERO':'WM_NOTICE_SESSION_DATA_ONLY_LAB')
}
await notice(false)
const control=dir+'/clean'
mkdirSync(control)
execFileSync('ffmpeg',['-v','error','-f','s16le','-ar','48000','-ac','1','-i',file('fixture.pcm'),'-af','adelay=1000,apad','-t','8','-ar','16000',control+'/window.wav'])
const clean=JSON.parse(execFileSync(process.env.PY,['scripts/widemeet/local-asr.py',process.env.MODEL,control+'/window.wav'],{encoding:'utf8'}))
console.log('WM_ASR_SOURCE',...score(clean.segments.map(x=>x.text).join(' ')))
rmSync(control,{recursive:true})
const relay=composeWideMeetRelay({supabaseUrl,serviceKey,key,secret,allowedOrigins:new Set(['https://fixture.invalid']),nativeSessions:true,roomLimit:2})
await relay.listen()
const grants=[]
for(let i=0;i<2;i++){
 const grant=await api(i,200)
 assert.equal(grant.url,url)
 const v=JSON.parse(Buffer.from(grant.token.split('.')[1],'base64url')).video
 assert.equal(v.room,'wm-'+room)
 assert.equal(v.roomRecord,false)
 assert(v.canPublishSources.includes('camera'))
 assert.equal(v.canPublishSources.includes('microphone'),i===0)
 grants.push(grant.token)
}
console.log('WM_MEETING_LOBBY_SCOPE_AUDIO_RIGHTS_OK')
writeFileSync(file('users'),JSON.stringify({grants,ids}),{flag:'wx'})
const until=async(fn,ms=24000)=>{const end=Date.now()+ms;while(Date.now()<end){if(await fn())return;await wait(100)}throw Error('timeout')}
const child=spawn(process.env.PY,['scripts/widemeet/host/lab/meeting-captions.py'],{stdio:'inherit'})
const complete=new Promise(r=>child.once('exit',r))
await until(()=>existsSync(file('received'))||child.exitCode!==null,42000)
assert(existsSync(file('received')))
const admin=new RoomServiceClient('http://127.0.0.1:7880',key,secret)
const list=()=>admin.listParticipants('wm-'+room)
assert.equal((await list()).length,2)
const active=dir+'/'+row.provider_id
mkdirSync(active)
execFileSync('ffmpeg',['-v','error','-i',file('peer.wav'),'-c:a','libopus',active+'/'+row.object_name])
const tick=async(factory,missingId,at)=>{
 checks=0;writes=0;missing=missingId;withdrawAt=at
 return factory({supabaseUrl,serviceKey,activeDirectory:dir,python:process.env.PY,modelDir:process.env.MODEL}).tick()
}
assert.equal(await tick(createLiveCaptions,true,0),0)
assert.equal(writes,0)
assert.equal(await tick(createLiveCaptions,false,3),0)
assert.equal(checks,3)
assert.equal(writes,0)
assert.equal((await api(1,200,'en')).status,'waiting')
console.log('WM_MISSING_CONSENT_ID_AND_WITHDRAWAL_NO_WRITE')
const start=performance.now()
assert.equal(await tick(createLiveCaptions,false,0),1)
assert.equal(writes,1)
const en=await api(1,200,'en'),fr=await api(1,200,'fr')
function score(s){
 const tokens=s.toLowerCase().normalize('NFC').match(/[a-zà-ÿ]+/gu)??[]
 const keys=['bonjour','nous','parlons','du','projet','la','réunion','commence','maintenant']
 return [tokens.length,keys.filter(k=>tokens.includes(k)).length,Number(/projet|réunion/i.test(s))]
}
console.log('WM_ASR_RECEIVER',...score(fr.text),Number(/meeting|project/i.test(en.text)),Number(en.uncertain))
assert.equal(en.status,'ready')
assert.equal(en.source_language,'fr')
assert(!en.fallback && en.language==='en' && /meeting|project/i.test(en.text))
assert(fr.language==='fr' && /projet|réunion/i.test(fr.text))
assert(en.ttl_ms>0&&en.ttl_ms<=15000)
assert.equal((await api(1,200,'it')).fallback,true)
await api(2,403,'en')
console.log('WM_PEER_SQL_FR_EN_FALLBACK_OK',Math.round(performance.now()-start),'MS','UNCERTAIN',Number(en.uncertain))
if(en.uncertain===false){
 execFileSync('espeak-ng',['-v','en','-w',file('out.wav'),'--',en.text])
 assert(statSync(file('out.wav')).size>44100)
 console.log('WM_PEER_LOCAL_TTS_OK')
}
parts[1].consent=false
await sync()
await api(1,403,'en')
await q('update approval set permitted=false')
assert.equal((await api(0,200,'en')).status,'unavailable')
assert.equal(await scalar("select wm_live_caption_write($1,$2,8000,13000,'fr','x',null,true) as result",[room,id]),false)
parts[1].excluded=true
await sync()
await notice(true)
await api(1,403)
await until(async()=>!(await list()).some(p=>p.identity===ids[1]))
const token=await fetch('https://127.0.0.1:8443/rtc/validate',{headers:{Authorization:'Bearer '+grants[1]}})
assert.equal(token.status,403)
writeFileSync(file('revoked'),'1')
assert.equal(await complete,0)
relay.beginDrain()
await until(async()=>(await list()).length===0)
await until(async()=>{try{await relay.closeAfterDrain();return true}catch(e){if(e.message!=='drain_pending')throw e;return false}})
const assets="apps/android/widemeet/src/debug/assets"
mkdirSync(assets,{recursive:true})
assert.equal(en.original,fr.text)
packet.cue={status:en.status,text:en.text,original:en.original,source_language:en.source_language,language:en.language,ttl_ms:en.ttl_ms,uncertain:en.uncertain,fallback:en.fallback}
packet.revoked=parts[1].excluded
writeFileSync(assets+"/receipts.json",JSON.stringify([packet]),{flag:"wx",mode:0o600})
console.log("WM_SYNTHETIC_HANDOFF")
rpc.close()
await db.end()
rmSync(active,{recursive:true})
console.log('WM_MEETING_READ_REVOKED_WRITE_BLOCKED_SFU_EVICTED_TOKEN_DENIED_DRAINED')
