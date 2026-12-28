import {Miniflare,Log,LogLevel} from 'miniflare'
import {readFileSync,readdirSync,writeFileSync} from 'node:fs'
import {generateKeyPairSync,createHash,sign,verify,randomBytes} from 'node:crypto'
import assert from 'node:assert/strict'
import {performance} from 'node:perf_hooks'
const rsa=generateKeyPairSync('rsa',{modulusLength:2048})
const sender=generateKeyPairSync('ed25519'), signer=generateKeyPairSync('ed25519')
const signing=k=>k.privateKey.export({format:'der',type:'pkcs8'}).toString('base64url')
const pin=k=>k.publicKey.export({format:'jwk'}).x
const sha=x=>createHash('sha256').update(x).digest('hex')
const b64=x=>Buffer.from(JSON.stringify(x)).toString('base64url')
const rand=()=>randomBytes(32).toString('hex')
const at=()=>Math.floor(Date.now()/1000)
const origin='https://lab.invalid',issuer='https://token.actions.githubusercontent.com'
const E={id:222,owner:287622093,name:'lab/execution',branch:'review',sha:'2'.repeat(40),tree:'a'.repeat(40)}
const S={id:111,owner:337470304,name:'lab/source',branch:'review',sha:'1'.repeat(40),tree:'b'.repeat(40)}
const cfg={scope:'review-only',origin,exec:E,source:S,parents:['07ef9155253043d908ece59845ca51f31da2e33e','3'.repeat(40)],
  requestPin:pin(sender),receiptPin:pin(signer),recipe:rand(),manifest:rand(),seq:1,previous:'0'.repeat(64),
  subject:'repo:lab@287622093/execution@222:ref:refs/heads/review'}
function suite(run,n){
  return {run,workflow:run+100,path:'.github/workflows/test'+run+'.yml',
    jobs:Array.from({length:n},(_,i)=>({id:run*100+i,name:'job'+i,steps:Array.from({length:8},(_,j)=>[j+1,'stage '+j])}))}
}
let P,bytes,active=true,fault='',calls=0,mf,db,failures=0
function init(id,n,size){
  bytes=randomBytes(size)
  P={...cfg,broker:suite(id+1,1),suite:suite(id,n),artifact:{name:'report',id:id+500,size,sha256:sha(bytes)}}
}
const json=o=>Response.json(o)
async function mock(req){
  calls++
  const u=new URL(req.url)
  if(u.origin===issuer){
    assert(!req.headers.has('authorization'))
    if(u.pathname.endsWith('openid-configuration'))return json({issuer,jwks_uri:issuer+'/.well-known/jwks',id_token_signing_alg_values_supported:['RS256']})
    return json({keys:[{...rsa.publicKey.export({format:'jwk'}),kid:'test',alg:'RS256',use:'sig'}]})
  }
  if(u.hostname==='unit.blob.core.windows.net'){
    assert(!req.headers.has('authorization'))
    if(fault==='bytes')return new Response(Buffer.alloc(bytes.length))
    if(fault==='oversized')return new Response(Buffer.alloc(bytes.length+1))
    return new Response(Buffer.from(bytes))
  }
  assert.equal(u.hostname,'api.github.com')
  const r=u.pathname.startsWith('/repos/'+E.name)?E:S
  assert.equal(req.headers.get('authorization'),'Bearer '+(r===E?'e':'s').repeat(24))
  const path=u.pathname.slice(('/repos/'+r.name).length)
  if(!path)return json({id:r.id,owner:{id:r.owner},full_name:r.name,private:fault!=='public',fork:false,archived:false,disabled:false})
  if(path==='/branches/review')return json({name:r.branch,protected:fault!=='branch',commit:{sha:r.sha}})
  if(path==='/git/commits/'+r.sha)return json({sha:r.sha,tree:{sha:fault==='tree'?'0'.repeat(40):r.tree}})
  if(path.startsWith('/compare/')){
    const sha=path.slice(9,49)
    return json({merge_base_commit:{sha},base_commit:{sha},status:'ahead',ahead_by:1,behind_by:fault==='history'?1:0})
  }
  for(const w of [P.broker,P.suite]){
    const prefix='/actions/runs/'+w.run
    const done=w!==P.broker||!active
    const info={head_sha:E.sha,run_attempt:fault==='attempt'?2:1,status:done?'completed':'in_progress',conclusion:done?'success':null}
    if(path===prefix)return json({...info,id:w.run,workflow_id:w.workflow,repository:{id:E.id},head_repository:{id:E.id},
      path:w.path,head_branch:E.branch,event:'workflow_dispatch'})
    if(path===prefix+'/attempts/1/jobs'){
      const jobs=w.jobs.map(j=>({...info,id:j.id,name:j.name,run_id:w.run,steps:j.steps.map(([number,name])=>({
         number,name,status:'completed',conclusion:fault==='skipped'?'skipped':'success'}))}))
      const response=json({jobs,total_count:jobs.length+(fault==='count'?1:0)})
      if(fault==='page')response.headers.set('Link','<https://example.invalid>; rel="next"')
      return response
    }
    if(path===prefix+'/artifacts'){
      const a=P.artifact
      return json({total_count:1,artifacts:[{id:a.id,name:a.name,size_in_bytes:a.size,digest:'sha256:'+a.sha256,expired:fault==='expired',
        workflow_run:{id:w.run,repository_id:E.id,head_repository_id:E.id,head_sha:E.sha,head_branch:E.branch}}]})
    }
  }
  if(path==='/actions/artifacts/'+P.artifact.id+'/zip')return new Response(null,{status:302,headers:{Location:fault==='redirect'?'https://untrusted.invalid':'https://unit.blob.core.windows.net/a'}})
  return new Response(null,{status:404})
}
function cpu(){
  let sum=0
  for(const pid of readdirSync('/proc').filter(x=>/^\d+$/.test(x))){
    try{
      if(readFileSync('/proc/'+pid+'/comm','utf8').trim()!=='workerd')continue
      for(const t of readdirSync('/proc/'+pid+'/task')){
        const info=readFileSync('/proc/'+pid+'/task/'+t+'/schedstat','utf8')
        sum+=Number(info.split(' ')[0])
      }
    }catch{}
  }
  return sum/1e6
}
async function start(dir,bad=false,disabled=false){
  active=true
  const script=readFileSync('worker.mjs','utf8')
  const policy=disabled?readFileSync('policy.mjs','utf8'):'export default '+JSON.stringify(P)
  mf=new Miniflare({modules:[{type:'ESModule',path:'worker.mjs',contents:script},{type:'ESModule',path:'policy.mjs',contents:policy}],
    log:new Log(LogLevel.NONE),compatibilityDate:'2025-10-01',host:'127.0.0.1',outboundService:mock,
    d1Databases:{REGISTRY:'unit'},d1Persist:'./'+dir,
    bindings:{RECEIPT_KEY:signing(bad?sender:signer),JOBLY_READ:'e'.repeat(24),AUDREY_READ:'s'.repeat(24)}})
  await mf.ready
  db=await mf.getD1Database('REGISTRY')
  if(!await db.prepare("SELECT name FROM sqlite_master WHERE name='requests'").first())
    await db.exec(readFileSync('schema.sql','utf8').split('\n').filter(l=>l&&!l.startsWith('--')).join('\n'))
}
function jwt(aud,change={}){
  const t=at(),b=P.broker,ref='refs/heads/'+E.branch
  const claims={aud,iss:issuer,sub:P.subject,jti:rand(),exp:t+300,iat:t,nbf:t-5,
    repository:E.name,repository_id:String(E.id),repository_owner_id:String(E.owner),repository_owner:'lab',
    repository_visibility:'private',run_id:String(b.run),run_attempt:'1',ref,ref_type:'branch',event_name:'workflow_dispatch',
    sha:E.sha,workflow_sha:E.sha,workflow_ref:E.name+'/'+b.path+'@'+ref,runner_environment:'github-hosted',...change}
  const body=b64({alg:'RS256',kid:'test',typ:'JWT'})+'.'+b64(claims)
  return body+'.'+sign('sha256',Buffer.from(body),rsa.privateKey).toString('base64url')
}

// Measure the simulator's natural network framing separately. Never make an external call.
async function framing(){
  const sample=randomBytes(1048576)
  const unit=new Miniflare({modules:true,compatibilityDate:'2025-10-01',host:'127.0.0.1',
    outboundService:()=>new Response(Buffer.from(sample)),script:`export default {async fetch(){
      const response=await fetch('https://unit.invalid/data')
      const reader=response.body.getReader()
      let count=0,total=0
      while(true){const {done,value}=await reader.read();if(done)break;count++;total+=value.length}
      return Response.json([count,total])
    }}`})
  const [chunks,n]=await (await unit.dispatchFetch(origin)).json()
  assert.equal(n,sample.length)
  console.log('LAB_FRAMES',chunks,'BYTES',n)
  await unit.dispose()
}
function signed(path,data,id=rand(),stamp=String(at())){
  const body=JSON.stringify(data)
  const msg=JSON.stringify(['grillad.lab.request.1',origin,path,stamp,id,sha(body)])
  return {method:'POST',body,headers:{'Content-Type':'application/json','X-Request':id,'X-Time':stamp,
    'X-Signature':sign(null,Buffer.from(msg),sender.privateKey).toString('base64url')}}
}
async function send(path,opt,metric){
  const before=cpu(),clock=performance.now(),prior=calls
  const res=await mf.dispatchFetch(origin+path,opt)
  const data=await res.json()
  const cost=cpu()-before
  if(metric)console.log('LAB_'+metric,'CPU_US',Math.round(cost*1000),'WALL_US',Math.round((performance.now()-clock)*1000),'FETCH',calls-prior,'HTTP',res.status)
  return [res.status,data]
}
async function reject(p){
  const [status,data]=await p
  assert.equal(status,403)
  assert.deepEqual(data,{denied:true})
  failures++
}
const post=(p,d=[],metric)=>send(p,signed(p,d),metric)
async function challenge(m){
  const [code,c]=await post('/challenge',[],m)
  assert.equal(code,200)
  return c
}
const prove=(c,token=jwt(c.audience),m)=>post('/prove',[c.nonce,token],m)
const close=m=>post('/close',[],m)
async function receipt(m){
  const [code,r]=await close(m)
  assert.equal(code,200)
  assert(verify(null,Buffer.from(r.payload),signer.publicKey,Buffer.from(r.signature,'base64url')))
  assert.equal(JSON.parse(r.payload).commercial,false)
  assert.equal(JSON.parse(r.payload).artifact,P.artifact.sha256)
  assert.equal(r.head,sha(JSON.stringify([r.payload,r.signature])))
  return r
}
const phases=['source','ancestry','execution','archive','suite','broker']
async function stage(k,measure){
  const [code,data]=await post('/'+k,[],measure?k.toUpperCase():undefined)
  assert.equal(code,200)
  assert.equal(data.checked,k)
}
async function complete(measure=false){
  for(const k of phases)await stage(k,measure)
}
async function test(){
  await framing()
  init(100,1,8192)
  await start('off',false,true)
  await reject(post('/challenge'))
  assert.equal(calls,0)
  await mf.dispose()
  console.log('LAB_DISABLED')
  await start('small')
  const bad=signed('/challenge',[])
  bad.headers['X-Signature']='broken'
  await reject(send('/challenge',bad))
  await reject(send('/challenge',signed('/challenge',[],rand(),String(at()-30))))
  const once=signed('/challenge',[])
  assert.equal((await send('/challenge',once))[0],200)
  await reject(send('/challenge',once))
  await reject(close())
  const c=await challenge('CHALLENGE')
  for(const delta of [{aud:'wrong'},{iss:'wrong'},{exp:at()-1},{repository_id:'123'},{repository_visibility:'public'},
    {workflow_sha:rand()},{ref:'refs/heads/other'},{run_attempt:'2'},{run_id:'0'},{event_name:'push'}])
    await reject(prove(c,jwt(c.audience,delta)))
  await mf.dispose()
  init(110,1,8192)
  await start('race')
  const c2=await challenge()
  const valid=jwt(c2.audience)
  await reject(prove(c2,valid.split('.').slice(0,2).join('.')+'.AAAA'))
  const race=await Promise.all([prove(c2,valid,'RACE'),prove(c2,valid)])
  assert.deepEqual(race.map(z=>z[0]).sort(),[202,403])
  assert.equal((await db.prepare('SELECT count(*) n FROM proofs').first()).n,1)
  failures++
  await reject(prove(c2,valid))
  await reject(close())
  console.log('LAB_ATOMIC_ONE_WINNER')
  await mf.dispose()
  await start('race',true)
  await reject(prove(c2,valid))
  active=false
  await complete()
  await reject(close())
  assert.equal((await db.prepare('SELECT count(*) n FROM receipts').first()).n,0)
  await mf.dispose()
  await start('race')
  active=false
  await receipt('SMALL')
  await reject(close())
  await assert.rejects(db.prepare('DELETE FROM receipts').run())
  await assert.rejects(db.prepare("UPDATE receipts SET signature='x'").run())
  const snapshot=JSON.stringify(await db.prepare('SELECT * FROM receipts').all())
  assert(!snapshot.includes(valid) && !snapshot.includes(signing(signer)) && !snapshot.includes(c.nonce))
  console.log('LAB_RESTART_RECEIPT_AND_TAMPER')
  await mf.dispose()
  init(200,20,1048576)
  await start('large')
  const d=await challenge()
  assert.equal((await prove(d,jwt(d.audience),'PROVE'))[0],202)
  active=false
  const negatives={source:['public','branch','tree'],ancestry:['history'],suite:['attempt','skipped','count','page'],archive:['expired','redirect','bytes','oversized']}
  for(const [name,errors] of Object.entries(negatives))for(const err of errors){
    fault=err
    await reject(post('/'+name))
  }
  fault=''
  await reject(close())
  await complete(true)
  await receipt('LARGE')
  console.log('LAB_REFUSALS',failures)
  assert.equal((await db.prepare('SELECT count(*) n FROM receipts').first()).n,1)
  await mf.dispose()
  init(300,1,1048577)
  await start('cap')
  await reject(post('/challenge'))
  await mf.dispose()
  init(400,1,8192)
  await start('quota')
  for(let n=0;n<24;n++)await challenge()
  await reject(post('/challenge'))
  console.log('LAB_QUOTA_AND_SIZE',failures)
  await mf.dispose()
  for(let n=1;n<=3;n++){
    init(500+n*10,20,65536)
    await start('measure'+n)
    const d=await challenge('BEGIN')
    assert.equal((await prove(d,jwt(d.audience),'OIDC'))[0],202)
    active=false
    await complete(true)
    await receipt('SEAL')
    await mf.dispose()
  }
  console.log('LAB_FINISHED')
}
try{await test()}catch(e){
  console.log('LAB_ERROR',String(e.name).toUpperCase().replace(/[^A-Z]/g,''),...Array.from(String(e.stack).matchAll(/test\.mjs:(\d+)/g),m=>m[1]).slice(0,5))
  try{await mf?.dispose()}catch{}
  process.exitCode=1
}
