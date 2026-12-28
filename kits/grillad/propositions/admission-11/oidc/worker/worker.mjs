// Receiver for evidence only. No release authority, user records, telemetry or arbitrary URLs.
import P from './policy.mjs'
const GH='https://token.actions.githubusercontent.com'
const enc=new TextEncoder(), bytes=x=>enc.encode(x), text=x=>new TextDecoder('utf-8',{fatal:true}).decode(x)
const hex=x=>Array.from(new Uint8Array(x),v=>v.toString(16).padStart(2,'0')).join('')
const sha=async x=>hex(await crypto.subtle.digest('SHA-256',bytes(x)))
const check=x=>{if(!x)throw Error('denied')}
const same=(a,b)=>check(JSON.stringify(a)===JSON.stringify(b))
const now=()=>Math.floor(Date.now()/1000)
const b64=x=>btoa(String.fromCharCode(...new Uint8Array(x))).replace(/\+/g,'-').replace(/\//g,'_').replace(/=+$/,'')
function decode(x){
  check(typeof x==='string' && /^[A-Za-z0-9_-]+$/.test(x))
  const a=Uint8Array.from(atob(x.replace(/-/g,'+').replace(/_/g,'/')),s=>s.charCodeAt(0))
  check(b64(a)===x)
  return a
}
function jwtFields(x){
  const raw=text(decode(x)),o=JSON.parse(raw)
  check(o && Object.getPrototypeOf(o)===Object.prototype)
  // Accept flat JOSE objects only. Count member names before JSON.parse can hide duplicates.
  const keys=[...raw.matchAll(/"(?:[^"\\]|\\.)*"\s*:/g)].map(m=>JSON.parse(m[0].slice(0,-1)))
  check(keys.length===Object.keys(o).length && new Set(keys).size===keys.length)
  return o
}
async function verify(pin,data,sig){
  const key=await crypto.subtle.importKey('raw',decode(pin),'Ed25519',false,['verify'])
  check(await crypto.subtle.verify('Ed25519',key,decode(sig),bytes(data)))
}
async function bounded(body,limit){
  check(body)
  const reader=body.getReader(), parts=[]
  let n=0
  try{
    while(true){
      const {done,value}=await reader.read()
      if(done)break
      n+=value.length
      check(n<=limit && parts.length<512)
      parts.push(value)
    }
  }finally{await reader.cancel()}
  const out=new Uint8Array(n)
  let i=0
  for(const part of parts){out.set(part,i);i+=part.length}
  return text(out)
}
function transport(env){
  let calls=0
  const start=now()
  async function get(url,token){
    check(++calls<=32 && now()-start<40)
    const headers={'User-Agent':'grillad-proof-review','Accept-Encoding':'identity'}
    if(token){
      check(url.startsWith('https://api.github.com/repos/') && typeof token==='string' && token.length>=16)
      headers.Authorization='Bearer '+token
      headers['X-GitHub-Api-Version']='2022-11-28'
      headers.Accept='application/vnd.github+json'
    }
    const r=await fetch(url,{headers,redirect:'manual',cache:'no-store',signal:AbortSignal.timeout(12000)})
    check(!r.redirected && !r.headers.has('link') && !r.headers.has('retry-after'))
    return r
  }
  async function json(url,token){
    const r=await get(url,token)
    check(r.status===200 && r.headers.get('content-type')?.includes('json'))
    return JSON.parse(await bounded(r.body,262144))
  }
  function api(repo,path=''){
    check((repo===P.source||repo===P.exec) && !path.includes('..'+'/') && !/[#%\\]/.test(path))
    return json('https://api.github.com/repos/'+repo.name+path,repo===P.source?env.AUDREY_READ:env.JOBLY_READ)
  }
  async function archive(a){
    const r=await get('https://api.github.com/repos/'+P.exec.name+'/actions/artifacts/'+a.id+'/zip',env.JOBLY_READ)
    check(r.status===302)
    const u=new URL(r.headers.get('location'))
    await r.body?.cancel()
    check(u.protocol==='https:' && !u.username && !u.password && !u.port && !u.hash &&
          (u.hostname.endsWith('.blob.core.windows.net')||u.hostname.endsWith('.actions.githubusercontent.com')))
    const z=await get(u.href)
    check(z.status===200 && z.body && (!z.headers.has('content-length')||z.headers.get('content-length')===String(a.size)))
    const stream=new crypto.DigestStream('SHA-256')
    const writer=stream.getWriter(), reader=z.body.getReader({mode:"byob"})
    let total=0,chunks=0
    try{
      for(;;){
        const {done,value}=await reader.readAtLeast(16384,new Uint8Array(32768))
        if(done)break
        total+=value.byteLength
        check(total<=a.size && ++chunks<=256 && now()-start<40)
        await writer.write(value)
      }
      await writer.close()
      check(total===a.size && hex(await stream.digest)===a.sha256)
    }finally{await reader.cancel()}
  }
  return {api,json,archive}
}
async function oidc(raw,aud,born,net){
  check(typeof raw==='string' && raw.length<=16384)
  const [h,p,s,...rest]=raw.split('.')
  check(!rest.length)
  const hdr=jwtFields(h)
  check(hdr.typ==='JWT' && hdr.alg==='RS256' && typeof hdr.kid==='string' &&
    Object.keys(hdr).every(k=>['typ','alg','kid','x5t'].includes(k)))
  const cfg=await net.json(GH+'/.well-known/openid-configuration')
  check(cfg.issuer===GH && cfg.jwks_uri===GH+'/.well-known/jwks' && cfg.id_token_signing_alg_values_supported.includes('RS256'))
  const matches=(await net.json(cfg.jwks_uri)).keys.filter(k=>k.kid===hdr.kid)
  check(matches.length===1)
  const k=matches[0]
  check(k.kty==='RSA' && (k.use??'sig')==='sig' && (k.alg??'RS256')==='RS256')
  const key=await crypto.subtle.importKey('jwk',{kty:k.kty,n:k.n,e:k.e},{name:'RSASSA-PKCS1-v1_5',hash:'SHA-256'},false,['verify'])
  check(key.algorithm.modulusLength>=2048 && await crypto.subtle.verify('RSASSA-PKCS1-v1_5',key,decode(s),bytes(h+'.'+p)))
  const c=jwtFields(p),e=P.exec,b=P.broker,ref='refs/heads/'+e.branch
  const expect={iss:GH,aud,repository:e.name,repository_id:String(e.id),repository_owner:e.name.split('/')[0],
    repository_owner_id:String(e.owner),repository_visibility:'private',ref,ref_type:'branch',
    event_name:'workflow_dispatch',workflow_ref:e.name+'/'+b.path+'@'+ref,workflow_sha:e.sha,sha:e.sha,
    run_id:String(b.run),run_attempt:'1',runner_environment:'github-hosted',sub:P.subject}
  for(const [k,v] of Object.entries(expect))check(c[k]===v)
  if('job_workflow_ref' in c)check(c.job_workflow_ref===expect.workflow_ref)
  if('job_workflow_sha' in c)check(c.job_workflow_sha===e.sha)
  check(!('environment' in c) && typeof c.jti==='string' && c.jti.length>=8 && c.jti.length<=256)
  check([c.nbf,c.iat,c.exp].every(Number.isSafeInteger) && c.nbf<=c.iat && born<=c.iat &&
        c.iat<=now() && now()<c.exp && c.exp-c.iat<=600 && now()<born+90)
  return {id:await sha(GH+'|'+c.jti),exp:c.exp}
}
async function origin(net,r){
  const repo=await net.api(r)
  same([repo.id,repo.owner.id,repo.full_name,repo.private,repo.fork,repo.archived,repo.disabled],
       [r.id,r.owner,r.name,true,false,false,false])
  const branch=await net.api(r,'/branches/'+r.branch)
  same([branch.protected,branch.name,branch.commit.sha],[true,r.branch,r.sha])
  const commit=await net.api(r,'/git/commits/'+r.sha)
  same([commit.sha,commit.tree.sha],[r.sha,r.tree])
}
async function run(net,w,finished){
  const e=P.exec,path='/actions/runs/'+w.run
  const r=await net.api(e,path)
  same([r.id,r.workflow_id,r.repository.id,r.head_repository.id,r.path,r.head_sha,r.head_branch,r.event,r.run_attempt,r.status,r.conclusion],
    [w.run,w.workflow,e.id,e.id,w.path,e.sha,e.branch,'workflow_dispatch',1,finished?'completed':'in_progress',finished?'success':null])
  const page=await net.api(e,path+'/attempts/1/jobs?per_page=100')
  same([page.total_count,page.jobs.length],[w.jobs.length,w.jobs.length])
  const seen=new Set()
  for(const j of page.jobs){
    const pin=w.jobs.find(x=>x.id===j.id)
    check(pin && !seen.has(j.id))
    seen.add(j.id)
    same([j.name,j.run_id,j.run_attempt,j.head_sha,j.status,j.conclusion],
      [pin.name,w.run,1,e.sha,finished?'completed':'in_progress',finished?'success':null])
    if(finished)same(j.steps.map(s=>[s.number,s.name,s.status,s.conclusion]),
      pin.steps.map(([n,name])=>[n,name,'completed','success']))
  }
}
async function evidence(net,phase){
  if(phase==='source')return origin(net,P.source)
  if(phase==='execution')return origin(net,P.exec)
  if(phase==='ancestry'){
    for(const base of P.parents){
      const cmp=await net.api(P.source,'/compare/'+base+'...'+P.source.sha+'?per_page=100')
      same([cmp.merge_base_commit.sha,cmp.base_commit.sha,cmp.status,cmp.behind_by],[base,base,'ahead',0])
      check(cmp.ahead_by>0)
    }
    return
  }
  if(phase==='suite')return run(net,P.suite,true)
  if(phase==='broker')return run(net,P.broker,true)
  check(phase==='archive')
  const a=P.artifact,e=P.exec
  const page=await net.api(e,'/actions/runs/'+P.suite.run+'/artifacts?per_page=100')
  check(page.total_count===1 && page.artifacts.length===1)
  const z=page.artifacts[0],w=z.workflow_run
  same([z.expired,z.id,z.name,z.size_in_bytes,z.digest,w.id,w.repository_id,w.head_repository_id,w.head_sha,w.head_branch],
    [false,a.id,a.name,a.size,'sha256:'+a.sha256,P.suite.run,e.id,e.id,e.sha,e.branch])
  await net.archive(a)
}
function valid(){
  check(P && P.scope==='review-only' && P.exec.id!==P.source.id &&
        P.exec.owner===287622093 && P.source.owner===337470304 &&
        ![1403444880,1514636164].includes(P.exec.id) && P.source.id!==1457255045)
  for(const r of [P.exec,P.source]){
    check(Number.isSafeInteger(r.id) && r.id>0 && /^[\w-]+\/[\w.-]+$/.test(r.name) &&
      /^[\w/-]+$/.test(r.branch) && /^[a-f0-9]{40}$/.test(r.sha) && /^[a-f0-9]{40}$/.test(r.tree))
  }
  check(P.source.sha!==P.exec.sha && P.suite.run!==P.broker.run && P.broker.jobs.length===1)
  for(const w of [P.suite,P.broker]){
    check(/^\.github\/workflows\/[\w-]+\.yml$/.test(w.path) && w.jobs.length>=1 && w.jobs.length<=42 &&
      [w.run,w.workflow,...w.jobs.map(j=>j.id)].every(n=>Number.isSafeInteger(n)&&n>0) &&
      w.jobs.every(j=>j.steps.length>0))
  }
  check(P.parents.length===2 && new Set(P.parents).size===2 &&
    P.parents.includes('07ef9155253043d908ece59845ca51f31da2e33e') && P.parents.every(x=>/^[a-f0-9]{40}$/.test(x)))
  check(P.subject==='repo:'+P.exec.name.replace('/','@'+P.exec.owner+'/')+'@'+P.exec.id+':ref:refs/heads/'+P.exec.branch)
  check([P.recipe,P.manifest,P.artifact.sha256,P.previous].every(x=>/^[0-9a-f]{64}$/.test(x)) &&
    Number.isSafeInteger(P.artifact.size) && P.artifact.size>0 && P.artifact.size<=1048576 &&
    Number.isSafeInteger(P.artifact.id) && P.artifact.id>0 && Number.isSafeInteger(P.seq) && P.seq>0 &&
    P.requestPin!==P.receiptPin && decode(P.receiptPin).length===32 && decode(P.requestPin).length===32)
}
function reply(data,status=200){
  return Response.json(data,{status,headers:{'Cache-Control':'no-store','X-Content-Type-Options':'nosniff'}})
}
async function handle(req,env){
  valid()
  const u=new URL(req.url),path=u.pathname,db=env.REGISTRY
  check(u.protocol==='https:' && u.origin===P.origin && !u.search && !u.hash &&
        req.method==='POST' && ['/challenge','/prove','/source','/ancestry','/execution','/suite','/broker','/archive','/close'].includes(path) &&
        req.headers.get('Content-Type')==='application/json' && !req.headers.has('Content-Encoding'))
  const raw=await bounded(req.body,path==='/prove'?18000:128)
  const stamp=req.headers.get('X-Time'),id=req.headers.get('X-Request')
  check(/^[a-f0-9]{64}$/.test(id) && /^\d{10}$/.test(stamp) && Math.abs(now()-Number(stamp))<=20)
  await verify(P.requestPin,JSON.stringify(['grillad.lab.request.1',u.origin,path,stamp,id,await sha(raw)]),req.headers.get('X-Signature'))
  const data=JSON.parse(raw)
  check(JSON.stringify(data)===raw && Array.isArray(data))
  const signedId=await sha(id)
  // This table stores no JWT, JWT-derived request hash or request signature.
  const q=await db.batch([
    db.prepare('DELETE FROM requests WHERE at<=unixepoch()-60'),
    db.prepare('INSERT INTO requests VALUES(?,unixepoch())').bind(signedId)])
  check(q.every(r=>r.success) && q[1].meta.changes===1)
  const dossier=await sha(JSON.stringify(P))
  const audience=n=>'urn:grillad:review-only:v1:'+n+':'+dossier
  if(path==='/challenge'){
    same(data,[])
    const nonce=hex(crypto.getRandomValues(new Uint8Array(32)))
    const c=await db.batch([
      db.prepare('DELETE FROM challenges WHERE born<=unixepoch()-90 AND NOT EXISTS (SELECT 1 FROM proofs WHERE proofs.nonce=challenges.nonce)'),
      db.prepare('INSERT INTO challenges VALUES(?,?,unixepoch())').bind(await sha(nonce),dossier)])
    check(c.every(r=>r.success) && c[1].meta.changes===1)
    return reply({nonce,audience:audience(nonce),expiresIn:90})
  }
  const net=transport(env),e=P.exec,b=P.broker
  if(path==='/prove'){
    check(data.length===2 && typeof data[0]==='string' && /^[0-9a-f]{64}$/.test(data[0]))
    const h=await sha(data[0])
    const row=await db.prepare('SELECT born FROM challenges WHERE nonce=? AND dossier=?').bind(h,dossier).first()
    check(row && row.born<=now() && row.born+90>now())
    const token=await oidc(data[1],audience(data[0]),row.born,net)
    await run(net,b,false)
    check(now()<token.exp)
    const j=await sha(JSON.stringify([e.id,P.suite.run,P.suite.jobs.map(x=>x.id)]))
    const broker=await sha(JSON.stringify([e.id,b.run,b.jobs[0].id]))
    const r=await db.prepare('INSERT INTO proofs SELECT ?,?,?,?,?,?,unixepoch() WHERE unixepoch()<?')
      .bind(h,dossier,token.id,broker,j,P.artifact.sha256,token.exp).run()
    check(r.success && r.meta.changes===1)
    return reply({pending:true},202)
  }
  same(data,[])
  check(await db.prepare('SELECT 1 FROM proofs WHERE dossier=? AND born>unixepoch()-900').bind(dossier).first())
  if(path!=='/close'){
    const phase=path.slice(1)
    await evidence(net,phase)
    const v=await db.prepare('INSERT INTO checks VALUES(?,?,unixepoch()) ON CONFLICT(dossier,phase) DO UPDATE SET verified=unixepoch()')
      .bind(dossier,phase).run()
    check(v.success && v.meta.changes===1)
    return reply({checked:phase})
  }
  const ok=await db.prepare('SELECT count(*) n FROM checks WHERE dossier=? AND verified>unixepoch()-90 AND verified<=unixepoch()').bind(dossier).first()
  check(ok?.n===6)
  for(const w of [P.suite,P.broker]){
    const r=await net.api(e,'/actions/runs/'+w.run)
    same([r.id,r.head_sha,r.run_attempt,r.status,r.conclusion],[w.run,e.sha,1,'completed','success'])
  }
  const payload=JSON.stringify({context:'grillad.proof.review-only.1',commercial:false,
    dossier,previous:P.previous,seq:P.seq,issued:now(),tree:P.source.tree,source:P.source.sha,
    jobly:e.sha,run:P.suite.run,artifact:P.artifact.sha256,recipe:P.recipe,manifest:P.manifest})
  const key=await crypto.subtle.importKey('pkcs8',decode(env.RECEIPT_KEY),'Ed25519',false,['sign'])
  const signature=b64(await crypto.subtle.sign('Ed25519',key,bytes(payload)))
  await verify(P.receiptPin,payload,signature)
  const head=await sha(JSON.stringify([payload,signature]))
  const r=await db.prepare('INSERT INTO receipts VALUES(?,?,?,?,?,?)')
    .bind(P.seq,dossier,P.previous,head,payload,signature).run()
  check(r.success && r.meta.changes===1)
  return reply({payload,signature,head})
}
export default {async fetch(req,env){
  try{return await handle(req,env)}
  catch{return reply({denied:true},403)}
}}
