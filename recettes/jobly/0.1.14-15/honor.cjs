'use strict';
// Action locale sans workflow. Seul le pilote central attribue le verrou de la flotte.
// Aucun module téléchargé, aucun shell hôte, aucune commande ADB hors de la cible.
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const {spawnSync} = require('node:child_process');
const pkg = 'com.jobly.android';
const component = pkg + '/.JoblyDeskActivity';
const cert = '0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a';
const publicBuilds = new Map([
  [7, ['0.1.6',16843266,'3264a8a73e27d204355c68b74e2315d10f3afe92ab82b618c79b464453be4962']],
  [8, ['0.1.7',18940474,'10936a3c2a7add7bf88349ff2d465239d15a8c70e5acd088c7487689f363bb46']],
  [9, ['0.1.8',18940474,'24e21db3a5d958f0031d95b59c0cdda8639444e56c0ffd80e20b4742d5eceda5']],
  [10, ['0.1.9',18940474,'fb6cba2a4f44b72ad31d37b1dba305890fe6024a662e82bf1b6dcddd2eb5d590']],
  [11, ['0.1.10',18956858,'a60b6d47f6bb1c41525a993cf52cc33e2c299af9acb0255ef6f036e5a012a5c0']],
  [12, ['0.1.11',18998546,'97a7329700499338f9508231ca5c8be19f3e6b279a1b8a0bc22ac444d5128fe9']],
  [13, ['0.1.12',18998546,'043141b789e5de1c0618105fba20487557d6d9a5fa6545c85af0f6d97e137725']],
  [15, ['0.1.14',18998546,'5e154d087355bbb8f96b5922df356278e957d145f48cf11ab3ac9826650a2abd']]
]);
const env = process.env;
const sha = data => crypto.createHash('sha256').update(data).digest('hex');
const wait = ms => new Promise(done => setTimeout(done, ms));
let stage = 'autorisation centrale', installStarted = false, verified = false;
function requireTrue(value) { if (!value) throw Error('stop'); }

function authorize() {
  requireTrue(process.platform === 'win32' && process.arch === 'x64' &&
    env.RUNNER_OS === 'Windows' && env.RUNNER_ARCH === 'X64' &&
    env.RUNNER_ENVIRONMENT === 'self-hosted' && env.GITHUB_ACTIONS === 'true' &&
    env.GITHUB_REPOSITORY === 'kenzimayaka-glitch/NAXA-Android-Recette' &&
    env.GITHUB_REF === 'refs/heads/main' && env.GITHUB_EVENT_NAME === 'push' && env.GITHUB_REPOSITORY_ID === '1514636164' &&
    env.GITHUB_ACTOR === 'kenzimayaka-glitch' && env.GITHUB_RUN_ATTEMPT === '1' && /^[0-9]+$/.test(env.GITHUB_RUN_ID));
  const event=JSON.parse(fs.readFileSync(env.GITHUB_EVENT_PATH,'utf8'));
  requireTrue(event.repository?.private===true && event.repository.full_name===env.GITHUB_REPOSITORY);
  // Second verrou logique. Le workflow privé doit détenir android-physique AVANT cette étape.
  requireTrue(env.JOBLY_PILOT_SLOT === 'BND-L21/jobly/15/' + env.GITHUB_RUN_ID);
  requireTrue(env.JOBLY_REVIEWED_SHA256 === sha(fs.readFileSync(__filename)));
  requireTrue(String(event.repository.id)==='1514636164' && event.ref==='refs/heads/main' && event.after===env.GITHUB_SHA);
  requireTrue(['0','60','120','180'].includes(env.JOBLY_OBSERVE_SECONDS || '0'));
  requireTrue(env.RUNNER_TEMP && env.USERPROFILE && path.isAbsolute(env.RUNNER_TEMP));
}

// Le SHA-256 intégral lie le manifeste et la signature au fichier déjà validé par apksigner.
// Lecture du certificat embarqué en supplément. Ce lecteur ne remplace pas la validation Android.
function verify(bytes, code) {
  const build=publicBuilds.get(code);
  requireTrue(build && bytes.length===build[1] && sha(bytes)===build[2]);
  let e=bytes.length-22;
  while(e>=bytes.length-65557 && !(bytes.readUInt32LE(e)===0x06054b50 &&
      e+22+bytes.readUInt16LE(e+20)===bytes.length)) e--;
  requireTrue(e>=bytes.length-65557);
  const end=bytes.readUInt32LE(e+16);
  requireTrue(end>=32 && end<=e && bytes.subarray(end-16,end).toString('ascii')==='APK Sig Block 42');
  const size=Number(bytes.readBigUInt64LE(end-24));
  requireTrue(Number.isSafeInteger(size) && size>=24 && size<=end-8);
  let pos=end-size-8;
  requireTrue(Number(bytes.readBigUInt64LE(pos))===size);
  pos+=8;
  const seen=new Set();
  function field(b,off=0) {
    const last=off+4+b.readUInt32LE(off);
    requireTrue(last<=b.length);
    return b.subarray(off+4,last);
  }
  while(pos<end-24) {
    const len=Number(bytes.readBigUInt64LE(pos));
    pos+=8;
    requireTrue(Number.isSafeInteger(len) && len>=4 && pos+len<=end-24);
    const id=bytes.readUInt32LE(pos);
    if (id===0x7109871a || id===0xf05368c0) {
      requireTrue(!seen.has(id));
      seen.add(id);
      const v=bytes.subarray(pos+4,pos+len);
      const signers=field(v), signer=field(signers);
      requireTrue(v.length===signers.length+4 && signers.length===signer.length+4);
      const data=field(signer);
      const chain=field(data,4+field(data).length);
      const leaf=field(chain);
      requireTrue(sha(new crypto.X509Certificate(leaf).raw)===cert);
    }
    pos+=len;
  }
  requireTrue(pos===end-24 && seen.has(0x7109871a) && (code<9 || seen.has(0xf05368c0)));
}

let adb, device;
function run(args, allowed=[0], timeout=15000) {
  const r=spawnSync(adb,args,{shell:false,windowsHide:true,encoding:'utf8',timeout,
    maxBuffer:2*1024*1024,stdio:['ignore','pipe','pipe']});
  requireTrue(!r.error && !r.signal && allowed.includes(r.status));
  // Ne jamais transférer stdout, stderr ou la commande brute aux logs.
  return {out:r.stdout.trim(),err:r.stderr.trim(),rc:r.status};
}
function target(args, allowed, timeout) {
  requireTrue(device);
  return run(['-s',device,...args],allowed,timeout);
}
function shell(...parts) { return target(['shell',...parts]).out; }
function identify() {
  requireTrue(!env.ADB_SERVER_SOCKET && !env.ANDROID_ADB_SERVER_ADDRESS && !env.ANDROID_ADB_SERVER_PORT);
  const lines=run(['devices']).out.split(/\r?\n/).map(s=>s.trim()).filter(Boolean);
  requireTrue(lines.length===2 && lines[0]==='List of devices attached');
  const match=/^([A-Za-z0-9._-]+)\s+device$/.exec(lines[1]);
  requireTrue(match && (!device || device===match[1]));
  device=match[1];
  requireTrue(target(['get-state']).out==='device');
  requireTrue(shell('getprop','ro.product.model')==='BND-L21' &&
    shell('getprop','ro.build.version.sdk')==='26' &&
    shell('getprop','ro.build.version.release').startsWith('8.') &&
    shell('am','get-current-user')==='0');
}

function one(text,re) {
  const found=Array.from(text.matchAll(re));
  requireTrue(found.length===1);
  return found[0][1];
}
function inspect(destination, mayBeAbsent) {
  const location=target(['shell','pm','path',pkg],[0,1]);
  const info=shell('dumpsys','package',pkg);
  if (mayBeAbsent && !location.err && !location.out && !/Package \[com\.jobly\.android\]/.test(info)){
    const list=target(['shell','pm','list','packages','--user','0',pkg]);
    requireTrue(!list.out && !list.err && (!info.trim() || /Unable to find package:\s*com\.jobly\.android\s*$/im.test(info)));
    return null;
  }
  requireTrue(location.rc===0 && !location.err);
  const base=/^package:(\/data\/app\/com\.jobly\.android-[a-zA-Z0-9_+=-]+\/base\.apk)$/.exec(location.out);
  requireTrue(base && /Package \[com\.jobly\.android\]/.test(info));
  const code=Number(one(info,/^\s*versionCode=(\d+)\s/gm));
  const uid=one(info,/^\s*userId=(\d+)\b/gm);
  const name=one(info,/^\s*versionName=([^\s]+)/gm);
  requireTrue(publicBuilds.has(code) && publicBuilds.get(code)[0]===name);
  requireTrue(!/android\.permission\.(?:SEND_SMS|RECEIVE_SMS|READ_SMS)\b/.test(info));
  if (code>=9) requireTrue(info.includes('versionCode='+code+' minSdk=24 targetSdk=36') &&
    /\bversionCode=(9|10|11|12|13|15) minSdk=24 targetSdk=36\b/.test(info));
  target(['pull',base[1],destination],[0],45000);
  verify(fs.readFileSync(destination),code);
  return {uid,code,info};
}

function processId() {
  const id=shell('pidof',pkg);
  requireTrue(/^[0-9]+$/.test(id));
  return id;
}
function frames() {
  const text=target(['shell','dumpsys','gfxinfo',pkg,'framestats'],[0,1]).out;
  const samples=new Map();
  for(const group of text.split('---PROFILEDATA---')) {
    const lines=group.trim().split(/\r?\n/);
    const headers=lines.shift().trim().split(',');
    const start=headers.indexOf('IntendedVsync'), finish=headers.indexOf('FrameCompleted');
    if(headers[0]!=='Flags'||start<0||finish<0) continue;
    for(const line of lines) {
      const a=line.trim().split(',');
      const t=Number(a[start]), end=Number(a[finish]);
      if(a[0]==='0' && Number.isSafeInteger(t) && Number.isSafeInteger(end) && t>0 && end>t)
        samples.set(a[start],(end-t)/1e6);
    }
  }
  return samples;
}
function metrics(before,after) {
  const values=Array.from(after).filter(([key])=>!before.has(key)).map(([,v])=>v).sort((a,b)=>a-b);
  if(!values.length) return console.log('Trames Jobly : non mesurées');
  console.log('Trames Jobly observées='+values.length+' p50_ms='+values[Math.ceil(values.length*.5)-1].toFixed(1)+
    ' p95_ms='+values[Math.ceil(values.length*.95)-1].toFixed(1)+' plus_700ms='+values.filter(v=>v>700).length);
}


// Resolve only the authorized APK. No enumeration of user folders or credential stores.
function manifest(bytes) {
  const zlib=require('node:zlib');
  const e=bytes.length-22;
  requireTrue(bytes.readUInt32LE(e)===0x06054b50);
  let p=bytes.readUInt32LE(e+16),xml=null;
  for(let i=0;i<bytes.readUInt16LE(e+10);i++){
    requireTrue(bytes.readUInt32LE(p)===0x02014b50);
    const n=bytes.readUInt16LE(p+28);
    if(bytes.subarray(p+46,p+46+n).toString()==='AndroidManifest.xml'){
      requireTrue(!xml);
      const local=bytes.readUInt32LE(p+42);
      const start=local+30+bytes.readUInt16LE(local+26)+bytes.readUInt16LE(local+28);
      const raw=bytes.subarray(start,start+bytes.readUInt32LE(p+20));
      xml=bytes.readUInt16LE(p+10)===8?zlib.inflateRawSync(raw,{maxOutputLength:1048576}):raw;
    }
    p+=46+n+bytes.readUInt16LE(p+30)+bytes.readUInt16LE(p+32);
  }
  requireTrue(xml && xml.readUInt16LE(0)===3);
  const u=i=>xml.readUInt32LE(i),h=i=>xml.readUInt16LE(i);
  let str,root,sdk;
  for(let i=h(2);i<xml.length;){
    const len=u(i+4);
    requireTrue(len>=8 && i+len<=xml.length);
    if(h(i)===1){
      const pool=i,utf8=!!(u(pool+16)&256);
      str=index=>{
        requireTrue(index<u(pool+8));
        let q=pool+u(pool+20)+u(pool+h(pool+2)+index*4);
        if(utf8){
          const length=()=>{let a=xml[q++];return a&128?((a&127)<<8)|xml[q++]:a};
          length();const n=length();return xml.toString('utf8',q,q+n);
        }
        let count=h(q);q+=2;
        if(count&32768){count=((count&32767)<<16)|h(q);q+=2;}
        return xml.toString('utf16le',q,q+count*2);
      };
    }
    if(h(i)===0x102){
      const ext=i+h(i+2),tag=str(u(ext+4)),attrs=Object.create(null);
      for(let j=0;j<h(ext+12);j++){
        const a=ext+h(ext+8)+j*h(ext+10);
        attrs[str(u(a+4))]=xml[a+15]===3?str(u(a+16)):u(a+16);
      }
      if(tag==='manifest')root=attrs;
      if(tag==='uses-sdk')sdk=attrs;
    }
    i+=len;
  }
  requireTrue(root.package===pkg && root.versionCode===15 && root.versionName==='0.1.14' && sdk.minSdkVersion===24 && sdk.targetSdkVersion===36);
  console.log('MANIFEST com.jobly.android 0.1.14 code=15 min=24 target=36');
}
function ready(){
  identify();
  requireTrue(shell('getprop','ro.kernel.qemu')!=='1');
  const awake=target(['shell',"dumpsys power | grep -E 'mWakefulness=Awake'"],[0,1]).out.includes('mWakefulness=Awake');
  const pol=target(['shell',"dumpsys window policy | grep -E 'showing=|inputRestricted=|mShowingLockscreen='"],[0,1]).out;
  const unlocked=/(?:showing|inputRestricted|mShowingLockscreen)=false\b/.test(pol) && !/(?:showing|inputRestricted|mShowingLockscreen)=true\b/.test(pol);
  console.log('SCREEN awake='+awake+' unlockedConfirmed='+unlocked);
  return awake && unlocked;
}
function activeWindow(){
  identify();
  return target(['shell',"dumpsys window windows | grep 'mCurrentFocus=' | grep -F 'com.jobly.android/'"],[0,1]).out.includes('com.jobly.android/');
}

async function check() {
  authorize();
  adb=path.join(env.USERPROFILE,'NAXA-ADB','platform-tools','adb.exe');
  stage='outillage existant';
  requireTrue(fs.statSync(adb).isFile());
  const dir=fs.mkdtempSync(path.join(env.RUNNER_TEMP,'jobly15-'));
  try {
    stage='contrôle USB BND-L21 et version précédente';
    identify();
    requireTrue(shell('getprop','ro.kernel.qemu')!=='1');
    console.log('USB=unique Honor BND-L21 Android 8 API26 user0');
    stage='identité Jobly précédente en lecture seule';
    const old=inspect(path.join(dir,'previous.apk'),true);
    console.log('BEFORE='+(old?old.code:'absent'));
    const screen=ready();
    stage='reconstitution hors ligne contrôlée';
    const src=path.join(__dirname,'check.cjs');
    requireTrue(sha(fs.readFileSync(src))==='2891a8b9fa4a27d3734d3cfffe39e94bd96dfd1a517dd7f6154b5bfaf2615293');
    const data=require(src).read();
    stage='vérification du paquet, de la signature et du manifeste';
    verify(data,15);
    manifest(data);
    const candidate=path.join(dir,'approved.apk');
    fs.writeFileSync(candidate,data,{flag:'wx'});
    console.log('APK Public 0.1.14 code 15 | 18998546 octets | SHA256 '+sha(data)+' | certificat '+cert);
    stage='cible unique USB Honor';
    identify();
    requireTrue(shell('getprop','ro.kernel.qemu')!=='1');
    console.log('Cible unique BND-L21 | Android 8 | API 26');
    stage='contrôle écran et exclusivité';
    requireTrue(screen && ready());
    const operation=!old?'première installation':old.code===15?'déjà conforme':'mise à jour';
    console.log('Jobly Public avant='+ (old?old.code:'absent')+' | '+operation);
    if(!old || old.code!==15) {
      stage='dernière vérification avant installation';
      requireTrue(ready());
      const current=inspect(path.join(dir,'current.apk'),true);
      requireTrue((!old && !current) || (old && current && old.uid===current.uid && current.code===old.code && old.code<15));
      verify(fs.readFileSync(candidate),15);
      const args=old?['install','-r','--user','0',candidate]:['install','--user','0',candidate];
      stage='installation unique, contrôler l’état avant toute reprise';
      installStarted=true;
      const answer=target(args,[0],120000);
      requireTrue(/^Success\s*$/m.test(answer.out));
    }
    stage='contrôle du paquet installé';
    identify();
    const active=inspect(path.join(dir,'installed.apk'),false);
    requireTrue(active.code===15 && (!old || old.uid===active.uid));
    requireTrue(fs.readFileSync(path.join(dir,'installed.apk')).equals(data));
    verified=true;
    console.log('Jobly Public 15 installé identique | minSdk 24 | cible 36 | SMS absent | UID '+
      (old?'conservé':'initial'));
    for(const p of ['ACCESS_COARSE_LOCATION','ACCESS_FINE_LOCATION']) {
      const state=active.info.match(new RegExp('android\\.permission\\.'+p+': granted=(true|false)'));
      console.log(p+'='+ (state?state[1]:'indéterminé'));
    }
    console.log('API 26 : accord applicatif et canal de notification à observer séparément.');
    stage='ouverture de Jobly';
    requireTrue(ready());
    const launch=shell('am','start','-W','--user','0','-a','android.intent.action.MAIN','-c',
      'android.intent.category.LAUNCHER','-n',component);
    requireTrue(/^Status:\s*ok\s*$/mi.test(launch));
    const activity=launch.match(/^Activity:\s*(\S+)/m);
    if(activity) requireTrue([component,pkg+'/'+pkg+'.JoblyDeskActivity'].includes(activity[1]));
    const ms=launch.match(/^TotalTime:\s*(\d+)/m);
    await wait(3000);
    const initial=processId();
    console.log('Ouverture Jobly confirmée | TotalTime_ms='+ (ms?ms[1]:'non fourni'));
    stage='fenêtre de mesure Jobly';
    const seconds=Number(env.JOBLY_OBSERVE_SECONDS||0);
    const started=frames();
    if(seconds)console.log('Observation accompagnée pendant '+seconds+' s. Aucun geste injecté.');
    await wait(seconds?seconds*1000:5000);
    identify();
    const same=processId()===initial;
    console.log('Processus Jobly identique aux deux relevés='+same);
    console.log('JOBLY_FOCUSED='+activeWindow());
    if(same)metrics(started,frames());
    else console.log('Processus renouvelé. Reprise à vérifier, trames non comparables.');
    console.log('Contrôles automatiques terminés. Parcours accompagnés à documenter séparément.');
  } finally {
    fs.rmSync(dir,{recursive:true,force:true});
  }
}
check().catch(()=>{
  console.error('ARRÊT Jobly | '+stage+' | installation demandée='+installStarted+
    ' | copie installée vérifiée='+verified+' | aucun nouvel essai automatique');
  process.exitCode=1;
});
