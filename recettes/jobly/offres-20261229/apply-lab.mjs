// Private CI fixture. Node 24. Does not start Next, read .env or contact any provider.
// JOBLY_ROOT is the pinned Jobly source tree. The only listener is IPv4 loopback.
import assert from 'node:assert/strict'
import {DatabaseSync} from 'node:sqlite'
import {stripTypeScriptTypes as strip} from 'node:module'
import {readFileSync} from 'node:fs'
import {resolve} from 'node:path'
import {createServer} from 'node:http'
import {randomUUID,createHash} from 'node:crypto'
import {spawnSync} from 'node:child_process'

const root = process.env.JOBLY_ROOT || process.cwd()
const source = name => readFileSync(resolve(root,name),'utf8').replace(/\r\n/g,'\n')
function replaceOnce(str,a,b) {
  assert.equal(str.split(a).length,2,'Unexpected Jobly source revision')
  return str.replace(a,b)
}
const jobs='app/api/jobs/[id]/route.ts', bulk='app/api/applications/bulk-check/route.ts'
const patch={}
patch[jobs]=replaceOnce(source(jobs),'import { getActivePlanCode, isTestUnlimited }','import { checkBulkApplicationLimit, getActivePlanCode, isTestUnlimited }')
patch[jobs]=replaceOnce(patch[jobs],'      const bucket=await db.storage.getBucket("talent-cvs");',
'      // Check the current plan again after consent, even if the mobile preflight passed.\n'+
'      // Receipts have already been replayed above. The RPC checks weekly quota atomically.\n'+
'      if (body.bulkCount !== undefined) {\n'+
'        if (!Number.isSafeInteger(body.bulkCount) || body.bulkCount < 1 || body.bulkCount > 10) return reply("INVALID",400);\n'+
'        const limit = await checkBulkApplicationLimit(db,actor,body.bulkCount);\n'+
'        if (!limit.allowed) return reply("QUOTA",429);\n'+
'      }\n'+
'      const bucket=await db.storage.getBucket("talent-cvs");')
patch[bulk]=replaceOnce(source(bulk),'    const selectedCount = Math.max(0, Math.min(10, Number(body.selectedCount || 0)));',
'    if (user.role !== "TALENT") return NextResponse.json({ code: "FORBIDDEN" }, { status: 403 });\n'+
'    const selectedCount = body?.selectedCount;\n'+
'    if (!Number.isSafeInteger(selectedCount) || selectedCount < 1 || selectedCount > 10) {\n'+
'      return NextResponse.json({ code: "INVALID_COUNT" }, { status: 400 });\n'+
'    }')
if(process.argv[2]==='--patch'){
  for(const [path,input] of Object.entries(patch)){
    const p=spawnSync('diff',['-u','--label','a/'+path,'--label','b/'+path,resolve(root,path),'-'],{input})
    assert.equal(p.status,1); process.stdout.write(p.stdout)
  }
  process.exit(0)
}
const now=()=>new Date().toISOString()
const db = new DatabaseSync(':memory:')
db.exec('PRAGMA foreign_keys=ON;'+
'CREATE TABLE User(id TEXT PRIMARY KEY,authUserId TEXT UNIQUE,role TEXT,cvOriginalStoragePath TEXT,cvOriginalUploadedAt TEXT,cvOriginalFileName TEXT,displayName TEXT,plan TEXT);'+
'CREATE TABLE RecruiterJob(id TEXT PRIMARY KEY,recruiterUserId TEXT REFERENCES User,title TEXT,companyName TEXT,location TEXT,contract TEXT,remoteMode TEXT,applicationReady INTEGER,applicationProfile TEXT,createdAt TEXT,updatedAt TEXT,status TEXT);'+
'CREATE TABLE Application(id TEXT PRIMARY KEY,userId TEXT REFERENCES User,jobId TEXT,recruiterJobId TEXT REFERENCES RecruiterJob,status TEXT,statusSource TEXT,sourceType TEXT,submittedAt TEXT,viewedAt TEXT,createdAt TEXT,updatedAt TEXT,UNIQUE(userId,recruiterJobId));'+
'CREATE TABLE jobly_direct_receipts(application TEXT PRIMARY KEY REFERENCES Application,recruiter TEXT REFERENCES User,candidate_account TEXT REFERENCES User,version TEXT,document TEXT NOT NULL,sent_at TEXT NOT NULL);'+
'CREATE TABLE views(offer TEXT,viewer TEXT,bucket INTEGER,PRIMARY KEY(offer,viewer,bucket));')
const run=(sql,...args)=>db.prepare(sql).run(...args)
const one=(sql,...args)=>db.prepare(sql).get(...args)
const all=(sql,...args)=>db.prepare(sql).all(...args)
const cv='u1/aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee.pdf', pdf=Buffer.from('%PDF-1.4\n%synthetic\n%%EOF\n')
const profile=JSON.stringify({channel:'JOBLY',adapterKey:'JOBLY_ATS_CV_ONLY'})
const actor=id=>one('SELECT * FROM User WHERE id=?',id)
const offer=id=>one('SELECT * FROM RecruiterJob WHERE id=?',id)
const own=(u,j)=>one('SELECT * FROM Application WHERE userId=? AND recruiterJobId=?',u,j)
function seed(){
  db.exec('DELETE FROM views;DELETE FROM jobly_direct_receipts;DELETE FROM Application;DELETE FROM RecruiterJob;DELETE FROM User;')
  const stamp=now()
  run("INSERT INTO User VALUES('t','u1','TALENT',?,?,'CV-test.pdf','Talent test','PREMIUM')",cv,stamp)
  run("INSERT INTO User VALUES('r','u2','RECRUITER',NULL,NULL,NULL,'Employer test','FREE'),('x','u3','RECRUITER',NULL,NULL,NULL,'Other','FREE')")
  for(const id of ['solo','first','second','third','retry','rights','classic','closed','collision','denied','stale']){
    run('INSERT INTO RecruiterJob VALUES(?,?,?,?,?,?,?,?,?,?,?,?)',id,'r','Offre '+id,'Atelier test','Douala','CDI','ONSITE',1,
      id==='classic'?JSON.stringify({...JSON.parse(profile),letterRequired:true}):profile,stamp,stamp,id==='closed'?'closed':'published')
  }
}
seed()

// A small, parameterized Supabase query adapter. Only the tables and predicates used
// by the pinned TypeScript handlers are allowed. No user-controlled SQL identifiers.
function from(table){
  assert(['User','Application','RecruiterJob','jobly_direct_receipts'].includes(table))
  const where=[],args=[]
  let order='',update,head=false
  const col=k=>{assert(/^[a-zA-Z_]+$/.test(k));return '"'+k+'"'}
  const predicate=(s,...values)=>{where.push(s);args.push(...values);return q}
  function execute(single=false){
    const filter=where.length?' WHERE '+where.join(' AND '):''
    let rows
    if(update){
      assert.equal(table,'Application')
      assert.deepEqual(Object.keys(update).sort(),['status','updatedAt','viewedAt'])
      rows=all('UPDATE Application SET status=?,updatedAt=?,viewedAt=?'+filter+' RETURNING *',update.status,update.updatedAt,update.viewedAt,...args)
    }else rows=all('SELECT * FROM '+table+filter+order,...args)
    if(table==='RecruiterJob')for(const row of rows)row.applicationProfile=JSON.parse(row.applicationProfile)
    if(single && rows.length>1) throw Error('query cardinality')
    return {data:head?null:single?(rows[0]??null):rows,error:null,count:rows.length}
  }
  const q={
    select:(_,opts)=>{head=!!opts?.head;return q},update:values=>{update=values;return q},
    eq:(k,v)=>predicate(col(k)+'=?',v),is:(k,v)=>predicate(col(k)+' IS ?',v),
    neq:(k,v)=>predicate(col(k)+'<>?',v),gte:(k,v)=>predicate(col(k)+'>=?',v),
    in:(k,a)=>predicate(col(k)+' IN ('+a.map(()=>'?').join(',')+')',...a),
    order:(k,o)=>{order=' ORDER BY '+col(k)+(o.ascending?' ASC':' DESC');return q},
    single:()=>execute(true),maybeSingle:()=>execute(true),then:(yes,no)=>Promise.resolve().then(()=>execute()).then(yes,no)
  }
  return q
}
// SQLite equivalent of the jobly_android_offer transaction. Not an execution of PL/pgSQL.
function transaction({operation,actor:id,offer_id:jobId,revision,weekly,pdf:data,cv_path:path,candidate_id:ref}){
  const user=actor(id), job=offer(jobId)
  if(user?.role!=='TALENT'||!job||job.recruiterUserId===id)return {state:'FORBIDDEN'}
  const owner=job.recruiterUserId
  const prior=own(id,jobId)
  if(operation==='apply' && prior){
    const receipt=one('SELECT sent_at FROM jobly_direct_receipts WHERE application=? AND recruiter=? AND candidate_account=?',prior.id,owner,id)
    return receipt?.sent_at?{state:'RECEIVED',reference:prior.id,submittedAt:receipt.sent_at}:{state:'EXISTING'}
  }
  const age=Date.now()-Date.parse(job.createdAt)
  if(job.status!=='published'||age<0||age>60*86400000||revision!==job.updatedAt)return {state:'STALE'}
  if(operation==='render'){
    run('INSERT OR IGNORE INTO views VALUES(?,?,?)',jobId,id,Math.floor(Date.now()/1800000))
    return {state:'RECORDED'}
  }
  if(operation!=='apply'||!job.applicationReady||job.applicationProfile!==profile||!path||path!==user.cvOriginalStoragePath||
    weekly<1||!data?.startsWith('JVBERi'))return {state:'INELIGIBLE'}
  const used=one("SELECT COUNT(*) n FROM Application WHERE userId=? AND status<>'DISCOVERED' AND submittedAt>=?",id,new Date(Date.now()-7*86400000).toISOString()).n
  if(used>=weekly)throw Error('QUOTA_EXCEEDED')
  const stamp=now()
  run("INSERT INTO Application VALUES(?,?,NULL,?,'SUBMITTED','CANDIDATE','JOBLY',?,NULL,?,?)",ref,id,jobId,stamp,stamp,stamp)
  run('INSERT INTO jobly_direct_receipts VALUES(?,?,?,?,?,?)',ref,owner,id,path,'\\x'+Buffer.from(data,'base64').toString('hex'),stamp)
  return {state:'RECEIVED',reference:ref,submittedAt:stamp}
}
const adapter={
  from,
  rpc(name,params){
    assert.equal(name,'jobly_android_offer')
    db.exec('BEGIN IMMEDIATE')
    try{ const data=transaction(params);db.exec('COMMIT');return {data,error:null} }
    catch(e){db.exec('ROLLBACK');return {error:{message:e.message}}}
  },
  storage:{
    getBucket:k=>({data:k==='talent-cvs'?{public:false}:null}),
    from:k=>({download:path=>({data:k==='talent-cvs'&&path===cv?new Blob([pdf]):null})})
  }
}

// Compile just the checkout's handlers and pure functions. Stub auth/storage only at
// the trusted boundary. The literal QA URL is compared as text and never contacted.
const getAuthUser=req=>{
  const id=new Map([['Bearer test','u1'],['Bearer employer','u2'],['Bearer other','u3']]).get(req.headers.get('authorization'))
  return id?{id}:null
}
const deps={
  NextResponse:Response, adminClient:()=>adapter, getAuthUser, newId:randomUUID,
  ensureUser:(_,auth)=>one('SELECT * FROM User WHERE authUserId=?',auth.id),
  getActivePlanCode:(_,id)=>actor(id).plan, isTestUnlimited:()=>false,
  enforceApiRateLimit:()=>null,
  process:{env:{VERCEL_ENV:'test',JOBLY_ANDROID_OFFER_QA:'enabled',
    NEXT_PUBLIC_SUPABASE_URL:'https://ofqqrryamslxoqkklraw.supabase.co'}},
  fetch:()=>{throw Error('No outbound requests in lab')}
}
const digest=createHash('sha256')
function bind(ts,names){
  assert(ts && !ts.match(/^\s*import /m))
  digest.update(ts)
  const js=strip(ts.replace(/^export /gm,''))
  return Function(...Object.keys(deps),'"use strict";\n'+js+'\nreturn {'+names+'};')(...Object.values(deps))
}
Object.assign(deps,bind(source('lib/billingCatalog.ts'),'getPlan,getEntitlements'))
Object.assign(deps,bind(source('supabase/functions/_shared/job-freshness.ts'),'resolveEffectivePublicationDate'))
const ent=source('lib/entitlements.ts')
Object.assign(deps,bind(ent.slice(ent.indexOf('export async function checkWeeklyApplicationQuota')),'checkWeeklyApplicationQuota,checkBulkApplicationLimit'))
function handler(src,name){
  const i=src.indexOf('export async function '+name+'(')
  assert(i>=0)
  return bind(src.slice(i),name)[name]
}
const post=handler(patch[jobs],'POST'),preflight=handler(patch[bulk],'POST')
const historySrc=source('app/api/applications/route.ts')
const history=bind(historySrc.slice(historySrc.indexOf('function statusLabel'),historySrc.indexOf('export async function POST')),'GET').GET
const inbox=handler(source('app/api/recruiter/applications/route.ts'),'GET')
const sha256=digest.digest('hex')
const base='http://127.0.0.1:8787'
const json=(body,status=200)=>Response.json(body,{status,headers:{'Cache-Control':'no-store'}})
const available=['solo','first','second','third','retry','rights','classic','external']
function summary(id){
  if(id==='external')return {id,source:'discovery',title:'Offre externe',companyName:'Externe test',location:'Douala',
    sourceUrl:'https://example.invalid/offres/external',applicationReady:false}
  const j=offer(id)
  if(!j||j.status!=='published')return null
  return {id,title:j.title,displayTitle:j.title,source:'recruiter',companyName:j.companyName,displayCompanyName:j.companyName,
    location:j.location,remoteMode:j.remoteMode,contract:j.contract,contractType:j.contract,createdAt:j.createdAt,
    description:'Poste de test à Douala.',applicationProfile:JSON.parse(j.applicationProfile),applicationReady:!!j.applicationReady}
}
async function route(req){
  const p=new URL(req.url).pathname, isPost=req.method==='POST'
  if(p==='/health')return json({ok:true,sha256})
  if(isPost && p==='/api/reset'){seed();return json({ok:true})}
  if(!getAuthUser(req))return json({state:'SESSION'},401)
  if(isPost && p==='/api/applications/bulk-check')return preflight(req)
  if(!isPost && p==='/api/applications')return history(req)
  if(!isPost && p==='/api/recruiter/applications')return inbox(req)
  if(!isPost && p==='/api/jobs'){
    const list=available.map(summary).filter(Boolean)
    return json({jobs:list,count:list.length,totalAvailable:list.length})
  }
  const id=/^\/api\/jobs\/([A-Za-z0-9_-]+)$/.exec(p)?.[1]
  if(!id)return json({state:'NOT_FOUND'},404)
  if(!isPost){
    const job=summary(id)
    return job?json({source:job.source,job}):json({state:'CLOSED'},404)
  }
  const data=await req.clone().json().catch(()=>null)
  // Mutate the synthetic records between prepare and apply, never the responses.
  const applying=data?.action==='apply' && getAuthUser(req)?.id==='u1'
  if(applying && id==='third')run("UPDATE RecruiterJob SET status='closed' WHERE id='third'")
  const lost=applying && id==='rights'
  if(lost)run("UPDATE User SET role='RECRUITER' WHERE id='t'")
  try{return await post(req,{params:Promise.resolve({id})})}
  finally{ if(lost)run("UPDATE User SET role='TALENT' WHERE id='t'") }
}

const server=createServer(async(req,res)=>{
  try{
    if(!['POST','GET'].includes(req.method)||!/^\/(api\/|health)/.test(req.url)||req.headers.origin){
      res.writeHead(403);res.end();return
    }
    let raw=''
    for await(const chunk of req){raw+=chunk;if(raw.length>8192)throw Error('size')}
    const request=new Request(base+req.url,{method:req.method,headers:{authorization:req.headers.authorization||'',
      'content-type':'application/json'},body:raw||undefined})
    const out=await route(request)
    if(req.headers['x-fixture-drop']==='after-commit' && req.url==='/api/jobs/retry' && req.method==='POST' &&
      JSON.parse(raw)?.action==='apply' && out.status===200 && own('t','retry')){res.destroy();return}
    res.writeHead(out.status,{'Content-Type':out.headers.get('content-type')||'application/json','Cache-Control':'no-store'})
    res.end(Buffer.from(await out.arrayBuffer()))
  }catch{
    res.writeHead(400);res.end()
  }
})
await new Promise((yes,no)=>server.once('error',no).listen(8787,'127.0.0.1',yes))
if(process.argv[2]==='--serve'){
  console.log(JSON.stringify({lab:'sqlite',bound:base,sha256}))
}else{
  try{ await test() }finally{server.close();server.closeAllConnections()}
}

async function test(){
  const request=(path,body,token='test',extra={})=>fetch(base+'/api/'+path,{
    method:body?'POST':'GET',body:body?JSON.stringify(body):undefined,redirect:'error',
    headers:{Authorization:'Bearer '+token,'Content-Type':'application/json',...extra}
  })
  const call=async(path,body,status=200,token)=>{
    const res=await request(path,body,token)
    assert.equal(res.status,status,path+' '+(body?.action||'')+' HTTP '+res.status+' expected '+status)
    return await res.json()
  }
  const args=(action,other={})=>({source:'recruiter',owner:'u1',action,...other})
  const prep=async(id,status=200)=>call('jobs/'+id,args('prepare'),status)
  const payload=(ready,extra={})=>args('apply',{consent:true,revision:ready.revision,version:ready.version,...extra})
  const submit=(id,ready,status=200,extra={})=>call('jobs/'+id,payload(ready,extra),status)
  const count=()=>one('SELECT COUNT(*) n FROM Application').n
  const receipts=()=>one('SELECT COUNT(*) n FROM jobly_direct_receipts').n
  function verified(id,res){
    assert.equal(res.state,'RECEIVED')
    assert.equal(own('t',id).id,res.reference)
    assert.equal(own('t',id).submittedAt,res.submittedAt)
    assert.equal(one('SELECT sent_at FROM jobly_direct_receipts WHERE application=? AND candidate_account=? AND recruiter=?',res.reference,'t','r').sent_at,res.submittedAt)
  }
  const check=(n,status=200,token)=>call('applications/bulk-check',{selectedCount:n},status,token)
  const talent=async()=> (await call('applications')).applications
  const recruiter=async(token='employer',mark=0)=> (await call('recruiter/applications?markViewed='+mark,null,200,token)).applications
  const refs=rows=>rows.map(a=>a.id).sort()
  const results=[]
  await call('reset',{})
  assert.equal(count(),0)
  const solo=await prep('solo')
  assert.equal(solo.state,'READY')
  assert.equal(solo.file,'CV-test.pdf')
  assert.equal((await submit('solo',solo,409,{consent:false})).state,'STALE')
  assert.equal((await submit('solo',solo,409,{version:'previous'})).state,'STALE')
  assert.equal((await submit('solo',solo,409,{revision:'previous'})).state,'STALE')
  assert.equal((await submit('solo',solo,401,{owner:'u2'})).state,'SESSION')
  assert.equal((await submit('solo',solo,400,{bulkCount:11})).state,'INVALID')
  assert.equal(count(),0)
  const single=await submit('solo',solo)
  verified('solo',single);assert.equal((await prep('solo')).reference,single.reference)
  assert.equal((await submit('solo',solo)).reference,single.reference)
  assert.deepEqual(refs(await talent()),[single.reference])
  assert.deepEqual(refs(await recruiter()),[single.reference])
  assert.equal((await recruiter())[0].directCvAvailable,true)
  assert.equal((await recruiter('other')).length,0)
  const doc=args('document',{owner:'u2',reference:single.reference})
  const download=await request('jobs/solo',doc,'employer')
  assert.equal(download.status,200)
  assert.deepEqual(Buffer.from(await download.arrayBuffer()),pdf)
  await call('jobs/solo',{...doc,owner:'u3'},403,'other')
  results.push('consent-version-owner','single-receipt','private-cv','scoped-inbox')
  for(const n of [0,-1,11,2.5,'3',null])assert.equal((await check(n,400)).code,'INVALID_COUNT')
  assert.equal((await check(3,403,'employer')).code,'FORBIDDEN')
  assert.equal((await check(3)).ok,true)
  const trio=['first','second','third'],ready=await Promise.all(trio.map(id=>prep(id)))
  assert(ready.every(item=>item.state==='READY'))
  run("UPDATE User SET plan='FREE' WHERE id='t'")
  assert.equal((await check(3,403)).code,'BULK_LIMIT_EXCEEDED')
  assert.equal((await submit('first',ready[0],429,{bulkCount:3})).state,'QUOTA')
  assert.equal(count(),1)
  run("UPDATE User SET plan='PREMIUM' WHERE id='t'")
  const batch=()=>Promise.all(trio.map((id,i)=>submit(id,ready[i],i===2?410:200,{bulkCount:3})))
  const outcome=await batch()
  assert.deepEqual(outcome.map(r=>r.state),['RECEIVED','RECEIVED','CLOSED'])
  verified('first',outcome[0]);verified('second',outcome[1])
  assert.equal(own('t','third'),undefined)
  const replay=await batch()
  assert.deepEqual(replay.map(r=>r.reference),outcome.map(r=>r.reference))
  assert.deepEqual(replay.map(r=>r.state),outcome.map(r=>r.state))
  assert.equal(count(),3);assert.equal(receipts(),3)
  results.push('preflight-limits','downgrade','batch-two-of-three','close-after-prepare','replay')
  assert.equal((await prep('classic',422)).state,'CLASSIC')
  assert.equal((await prep('closed',410)).state,'CLOSED')
  const external=await call('jobs/external?source=discovery')
  assert.equal(external.job.applicationReady,false)
  assert.equal((await call('jobs/external',args('apply',{source:'discovery'}),400)).state,'INVALID')
  assert.equal((await prep('external',404)).state,'UNAVAILABLE')
  assert.equal((await submit('rights',await prep('rights'),403)).state,'FORBIDDEN')
  run("UPDATE User SET cvOriginalStoragePath=NULL WHERE id='t'")
  assert.equal((await prep('denied',422)).state,'CV_REQUIRED')
  run("UPDATE User SET cvOriginalStoragePath=? WHERE id='t'",cv)
  assert.equal(count(),3)
  results.push('extra-docs-and-closed','external-no-submit','role-loss','missing-cv')
  const retry=await prep('retry')
  await assert.rejects(request('jobs/retry',payload(retry),'test',{'X-Fixture-Drop':'after-commit'}),e=>e instanceof TypeError)
  const committed=own('t','retry').id
  assert.equal((await prep('retry')).reference,committed)
  const recovered=await submit('retry',retry)
  verified('retry',recovered);assert.equal(recovered.reference,committed)
  const same=await prep('collision')
  const race=await Promise.all(Array.from({length:4},()=>submit('collision',same)))
  assert.equal(new Set(race.map(r=>r.reference)).size,1)
  verified('collision',race[0])
  assert.equal(count(),5);assert.equal(receipts(),5)
  results.push('transport-loss-after-commit','four-parallel-requests')
  db.exec("CREATE TRIGGER fault BEFORE INSERT ON jobly_direct_receipts BEGIN SELECT RAISE(ABORT,'forced failure');END")
  const denied=await prep('denied')
  assert.equal((await submit('denied',denied,503)).state,'UNCONFIRMED')
  db.exec("DROP TRIGGER fault")
  assert.equal(count(),5);assert.equal(receipts(),5)
  assert.equal(own('t','denied'),undefined)
  verified('denied',await submit('denied',denied))
  results.push('rollback-and-retry')
  const history=await talent(),mailbox=await recruiter()
  assert.equal(history.length,6);assert.equal(mailbox.length,6);assert.equal(receipts(),6)
  assert.deepEqual(refs(mailbox),refs(history))
  assert(mailbox.every(a=>a.status==='SUBMITTED' && a.directCvAvailable && a.submittedAt))
  assert(history.every(a=>a.status==='SUBMITTED' && a.submittedAt))
  assert((await recruiter('employer',1)).every(a=>a.status==='ACKNOWLEDGED' && a.viewedAt))
  assert((await talent()).every(a=>a.status==='ACKNOWLEDGED' && a.viewedAt))
  assert.equal((await recruiter('other')).length,0)
  results.push('receipt-reconciliation','viewed-roundtrip')
  assert.equal(one('PRAGMA integrity_check').integrity_check,'ok')
  assert.deepEqual(all('PRAGMA foreign_key_check'),[])
  console.log(JSON.stringify({lab:'node-sqlite',sha256,passed:results.length,checks:results,
    batch:{selected:3,created:2,closed:1,duplicates:0},applications:count(),receipts:receipts(),
    talent:history.length,recruiter:mailbox.length,db:'ok',postgres:false,external:false}))
}
