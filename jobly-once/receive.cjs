'use strict';
const fs=require('node:fs'), c=require('node:crypto'),assert=require('node:assert/strict');
const {verify,manifest,description,sha}=require('../recettes/jobly/0.1.12-13/check.cjs');
const env=process.env,branch='jobly/payload-013-552e6fb0',dir='recettes/jobly/0.1.12-13/payload/';
const repo='kenzimayaka-glitch/NAXA-Android-Recette',run=env.GITHUB_RUN_ID, keyFile='jobly-once/key.json', messageFile='jobly-once/sealed.json';
let stage='guard';
async function api(p,data,method=data?'POST':'GET',absent=false) {
  const r=await fetch('https://api.github.com/repos/'+repo+'/'+p,{method,redirect:'error',
    headers:{Authorization:'Bearer '+env.JOBLY_REPO_TOKEN,'Content-Type':'application/json','User-Agent':'jobly-archive'},
    body:data?JSON.stringify(data):undefined,signal:AbortSignal.timeout(35000)});
  if(absent&&r.status===404)return null;
  if(!r.ok){console.error('API status='+r.status);throw Error();}
  return r.json();
}
async function go(){
  const evt=JSON.parse(fs.readFileSync(env.GITHUB_EVENT_PATH));
  assert(evt.repository.private===true&&evt.repository.id===1514636164&&env.GITHUB_REPOSITORY===repo&&
    env.GITHUB_EVENT_NAME==='push'&&env.GITHUB_ACTOR==='kenzimayaka-glitch'&&env.GITHUB_RUN_ATTEMPT==='1'&&
    env.GITHUB_REF==='refs/heads/'+branch && env.RUNNER_OS==='Windows'&&env.RUNNER_ARCH==='X64'&&/^[0-9]+$/.test(run));
  const {publicKey,privateKey}=c.generateKeyPairSync('x25519');
  const pub=publicKey.export({type:'spki',format:'der'}).toString('base64');
  stage='one-time public key';
  const receipt=await api('contents/'+keyFile,{branch,message:'Jobly • clef publique de transport à usage unique [skip ci]',
    content:Buffer.from(JSON.stringify({run,pub})).toString('base64')},'PUT');
  stage='sealed message';
  let msg;
  for(let i=0;i<100&&!msg;i++){
    await new Promise(r=>setTimeout(r,5000));
    const res=await api('contents/'+messageFile+'?ref='+encodeURIComponent(branch),null,'GET',true);
    if(res)msg=JSON.parse(Buffer.from(res.content,'base64'));
  }
  assert(msg&&msg.run===run);
  stage='authenticate';
  const bin=x=>Buffer.from(x,'base64');
  const shared=c.diffieHellman({privateKey,publicKey:c.createPublicKey({key:bin(msg.key),type:'spki',format:'der'})});
  const aad=Buffer.from('Jobly-958929810-'+run);
  const k=c.hkdfSync('sha256',shared,bin(msg.salt),aad,32);
  const dec=c.createDecipheriv('aes-256-gcm',k,bin(msg.iv));dec.setAAD(aad);dec.setAuthTag(bin(msg.tag));
  const url=new URL(Buffer.concat([dec.update(bin(msg.ct)),dec.final()]).toString());
  assert(url.origin==='https://release-assets.githubusercontent.com'&&!url.username&&!url.password&&url.pathname.startsWith('/github-production-release-asset/1362240027/'));
  stage='temporary single asset';
  const res=await fetch(url,{redirect:'error',signal:AbortSignal.timeout(90000)});
  assert(res.ok&&res.headers.get('content-length')==='18998546');
  const apk=Buffer.from(await res.arrayBuffer());
  stage='APK digest and certificates';verify(apk,13);
  stage='APK binary manifest';manifest(apk);
  console.log('APPROVED bytes='+apk.length+' sha256='+sha(apk));
  const parts=[],tree=[];
  for(let off=0;off<apk.length;off+=524288){
    const b=apk.subarray(off,off+524288), file=String(parts.length).padStart(3,'0')+'.bin';
    stage='private blob '+file;
    const blob=await api('git/blobs',{content:b.toString('base64'),encoding:'base64'});
    assert(blob.sha===c.createHash('sha1').update('blob '+b.length+'\0').update(b).digest('hex'));
    tree.push({path:dir+file,mode:'100644',type:'blob',sha:blob.sha});
    parts.push({file,size:b.length,sha256:sha(b)});
    await new Promise(r=>setTimeout(r,1050));
  }
  stage='atomic private commit';
  const parent=await api('commits/'+branch);
  assert(parent.parents[0].sha===receipt.commit.sha);
  tree.push({path:dir+'manifest.json',mode:'100644',type:'blob',content:description(parts)});
  const t=await api('git/trees',{base_tree:parent.commit.tree.sha,tree});
  const commit=await api('git/commits',{tree:t.sha,parents:[parent.sha],message:'Jobly Public 13 • 37 fragments et manifeste déterministe [skip ci]'});
  await api('git/refs/heads/'+branch,{sha:commit.sha,force:false},'PATCH');
  console.log('PAYLOAD_COMMIT='+commit.sha);
  fs.appendFileSync(env.GITHUB_OUTPUT,'commit='+commit.sha+'\n');
}
go().catch(()=>{console.error('STOP '+stage);process.exitCode=1;});
