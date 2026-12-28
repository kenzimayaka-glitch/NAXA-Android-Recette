'use strict';
// Action locale sans workflow. Seul le pilote central attribue le verrou de la flotte.
// Aucun module téléchargé, aucun shell hôte, aucune commande ADB hors de la cible.
const fs = require('node:fs');
const path = require('node:path');
const https = require('node:https');
const crypto = require('node:crypto');
const {spawnSync} = require('node:child_process');
const pkg = 'com.jobly.android';
const component = pkg + '/.JoblyDeskActivity';
const origin = 'https://github.com/kenzimayaka-glitch/Jobly/releases/download/jobly-android-v0.1.8-9/Jobly-0.1.8-9-Public.apk';
const cert = '0314e54e8688ea8739bad754ab26b9b10524177c623e166b57cedc1b27d19c9a';
const publicBuilds = new Map([
  [7, ['0.1.6',16843266,'3264a8a73e27d204355c68b74e2315d10f3afe92ab82b618c79b464453be4962']],
  [8, ['0.1.7',18940474,'10936a3c2a7add7bf88349ff2d465239d15a8c70e5acd088c7487689f363bb46']],
  [9, ['0.1.8',18940474,'24e21db3a5d958f0031d95b59c0cdda8639444e56c0ffd80e20b4742d5eceda5']]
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
    env.GITHUB_REF === 'refs/heads/main' && env.GITHUB_EVENT_NAME === 'workflow_dispatch' &&
    env.GITHUB_RUN_ATTEMPT === '1' && /^[0-9]+$/.test(env.GITHUB_RUN_ID));
  const event=JSON.parse(fs.readFileSync(env.GITHUB_EVENT_PATH,'utf8'));
  requireTrue(event.repository?.private===true && event.repository.full_name===env.GITHUB_REPOSITORY);
  // Second verrou logique. Le workflow privé doit détenir android-physique AVANT cette étape.
  requireTrue(env.JOBLY_PILOT_SLOT === 'BND-L21/jobly/9/' + env.GITHUB_RUN_ID);
  requireTrue(env.JOBLY_REVIEWED_SHA256 === sha(fs.readFileSync(__filename)));
  requireTrue(env.JOBLY_SCREEN_READY === 'unlocked-and-reserved');
  requireTrue(['0','60','120','180'].includes(env.JOBLY_OBSERVE_SECONDS || '0'));
  requireTrue(env.RUNNER_TEMP && env.USERPROFILE && path.isAbsolute(env.RUNNER_TEMP));
}

// Uniquement le binaire public épinglé. Ni en-tête d'authentification ni URL de redirection dans les sorties.
async function retrieve() {
  let u = new URL(origin);
  for (let n=0;n<4;n++) {
    requireTrue(u.protocol==='https:' && !u.port && !u.username && !u.password &&
      ['github.com','release-assets.githubusercontent.com','objects.githubusercontent.com'].includes(u.hostname));
    const res = await new Promise((resolve, reject) => {
      const req = https.get(u,{headers:{'User-Agent':'Jobly-Physical-Check/9','Accept-Encoding':'identity'}},resolve);
      req.setTimeout(30000,()=>req.destroy(Error('timeout')));
      req.on('error',reject);
    });
    if ([301,302,303,307,308].includes(res.statusCode)) {
      res.resume();
      requireTrue(res.headers.location);
      u = new URL(res.headers.location,u);
      continue;
    }
    requireTrue(res.statusCode===200);
    const chunks = [];
    let total=0;
    for await (const chunk of res) {
      total+=chunk.length;
      requireTrue(total<=publicBuilds.get(9)[1]);
      chunks.push(chunk);
    }
    return Buffer.concat(chunks);
  }
  throw Error('redirect');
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
  requireTrue(pos===end-24 && seen.has(0x7109871a) && (code!==9 || seen.has(0xf05368c0)));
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
  if (mayBeAbsent && location.rc===1 && !location.err && !location.out &&
      /Unable to find package:\s*com\.jobly\.android\s*$/im.test(info) &&
      !/Package \[com\.jobly\.android\]/.test(info)) return null;
  requireTrue(location.rc===0 && !location.err);
  const base=/^package:(\/data\/app\/com\.jobly\.android-[a-zA-Z0-9_+=-]+\/base\.apk)$/.exec(location.out);
  requireTrue(base && /Package \[com\.jobly\.android\]/.test(info));
  const code=Number(one(info,/^\s*versionCode=(\d+)\s/gm));
  const uid=one(info,/^\s*userId=(\d+)\b/gm);
  const name=one(info,/^\s*versionName=([^\s]+)/gm);
  requireTrue(publicBuilds.has(code) && publicBuilds.get(code)[0]===name);
  requireTrue(!/android\.permission\.(?:SEND_SMS|RECEIVE_SMS|READ_SMS)\b/.test(info));
  if (code===9) requireTrue(/\bversionCode=9 minSdk=24 targetSdk=36\b/.test(info));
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

async function check() {
  authorize();
  adb=path.join(env.USERPROFILE,'NAXA-ADB','platform-tools','adb.exe');
  stage='outillage existant';
  requireTrue(fs.statSync(adb).isFile());
  const dir=fs.mkdtempSync(path.join(env.RUNNER_TEMP,'jobly9-'));
  try {
    stage='téléchargement et identité du paquet';
    // Option hors ligne du pilote : fichier déjà fourni dans le répertoire temporaire.
    const staged=path.join(env.RUNNER_TEMP,'Jobly-0.1.8-9-Public.apk');
    const data=fs.existsSync(staged)?fs.readFileSync(staged):await retrieve();
    verify(data,9);
    const candidate=path.join(dir,'approved.apk');
    fs.writeFileSync(candidate,data,{flag:'wx'});
    console.log('APK Public 0.1.8 code 9 | 18940474 octets | SHA256 '+sha(data)+' | certificat '+cert);
    stage='cible unique USB Honor';
    identify();
    requireTrue(shell('getprop','ro.kernel.qemu')!=='1');
    console.log('Cible unique BND-L21 | Android 8 | API 26');
    stage='identité de la version précédente';
    const old=inspect(path.join(dir,'previous.apk'),true);
    const operation=!old?'première installation':old.code===9?'déjà conforme':'mise à jour';
    console.log('Jobly Public avant='+ (old?old.code:'absent')+' | '+operation);
    if(!old || old.code!==9) {
      stage='dernière vérification avant installation';
      identify();
      verify(fs.readFileSync(candidate),9);
      const args=old?['install','-r','--user','0',candidate]:['install','--user','0',candidate];
      stage='installation unique, contrôler l’état avant toute reprise';
      installStarted=true;
      const answer=target(args,[0],120000);
      requireTrue(/^Success\s*$/m.test(answer.out));
    }
    stage='contrôle du paquet installé';
    identify();
    const active=inspect(path.join(dir,'installed.apk'),false);
    requireTrue(active.code===9 && (!old || old.uid===active.uid));
    requireTrue(fs.readFileSync(path.join(dir,'installed.apk')).equals(data));
    verified=true;
    console.log('Jobly Public 9 installé identique | minSdk 24 | cible 36 | SMS absent | UID '+
      (old?'conservé':'initial'));
    for(const p of ['ACCESS_COARSE_LOCATION','ACCESS_FINE_LOCATION']) {
      const state=active.info.match(new RegExp('android\\.permission\\.'+p+': granted=(true|false)'));
      console.log(p+'='+ (state?state[1]:'indéterminé'));
    }
    console.log('API 26 : accord applicatif et canal de notification à observer séparément.');
    stage='ouverture de Jobly';
    identify();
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
