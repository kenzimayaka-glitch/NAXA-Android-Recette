'use strict';
// Reviewed payload only. No external packages. No automatic execution or dispatch.
const fs = require('node:fs');
const path = require('node:path');
const { createHash, X509Certificate } = require('node:crypto');
const { spawnSync } = require('node:child_process');
const env = process.env;
const app = 'cm.naxa.cotiz';
const activity = app + '/.MainActivity';
const expected = '8e06db0c8f94d77447f71e3617b50150c0c3f2ea123d6a3ef164da07b36b6b25';
const previous = 'aef07cae3a8fba390f39fa9b20483776bffec4c0779fd687d9d65cb073c03a88';
const certificate = '0e1865f3d17fa93d3126b1a383278aa9a96feb9870e9c6f97e89f2bc36b583a9';
const digest = b => createHash('sha256').update(b).digest('hex');
const check = (ok, code) => { if (!ok) throw new Error('COTIZ_' + code); };
const report = {product:app, release:'0.1.6', versionCode:7, sdk:26, apk:expected, certificate};
const mode = process.argv[2] || 'verify';
let tmp;
const marks = ['install','launch','resume','measure','opted-in','opted-out'];
function run(exe, args, codes=[0], timeout=30000) {
  const r=spawnSync(exe,args,{shell:false,windowsHide:true,timeout,maxBuffer:4*1024*1024,
    env:{SystemRoot:env.SystemRoot,USERPROFILE:env.USERPROFILE,PATH:env.PATH,TEMP:env.TEMP,TMP:env.TMP,LOCALAPPDATA:env.LOCALAPPDATA,APPDATA:env.APPDATA},
    stdio:['ignore','pipe','pipe'],encoding:'utf8'});
  check(!r.error && !r.signal && codes.includes(r.status),'COMMAND');
  return {out:r.stdout.trim(),err:r.stderr.trim(),status:r.status};
}
function block(buf,i) {
  const n=buf.readUInt32LE(i);
  check(n>0 && i+4+n<=buf.length,'SIGNING_LENGTH');
  return buf.subarray(i+4,i+4+n);
}
// Exact APK hashes pin the entire previously verified files, including manifest and signatures.
// Independently compare the sole v2 signer's DER certificate. No acceptance by name or key alias.
function identify(b, allowPrevious=false) {
  const sha=digest(b);
  const current=sha===expected && b.length===10917643;
  check(current || (allowPrevious && ((sha==='02384e7a36ac450bcdcf534f2f3a411ed183848caa5846bf90800fa1021dd41f' && b.length===10901259) || (sha===previous && b.length===10852107) || (sha==='210014ac60cd03f7aef7a2242e66e418a5f3e72095b7e12f1c6a1eedcba0f31c' && b.length===10884875) || (sha==='662481af430803c56445e79e08724e98538b00ea5242dda3efbba03312f6da34' && b.length===10901259))),'APK_NOT_PINNED');
  const e=b.lastIndexOf(Buffer.from('504b0506','hex'));
  check(e>=0 && e+22+b.readUInt16LE(e+20)===b.length,'ZIP');
  const cd=b.readUInt32LE(e+16);
  check(b.subarray(cd-16,cd).toString()==='APK Sig Block 42','APK_SIGNATURE');
  const size=Number(b.readBigUInt64LE(cd-24));
  let p=cd-size, count=0;
  check(p>8 && b.readBigUInt64LE(p-8)===BigInt(size),'APK_BLOCK');
  while(p<cd-24){
    const n=Number(b.readBigUInt64LE(p));
    check(n>=4 && p+8+n<=cd-24,'BLOCK_SIZE');
    if(b.readUInt32LE(p+8)===0x7109871a){
      const signers=block(b.subarray(p+12,p+8+n),0);
      const signer=block(signers,0);
      check(signer.length+4===signers.length,'MULTIPLE_SIGNERS');
      const signed=block(signer,0);
      const certs=block(signed,4+block(signed,0).length);
      check(digest(new X509Certificate(block(certs,0)).raw)===certificate,'CERTIFICATE');
      count++;
    }
    p+=8+n;
  }
  check(count===1 && p===cd-24,'V2');
  return current;
}
function payload(){
  const m=JSON.parse(fs.readFileSync(path.join(__dirname,'manifest.json'),'utf8'));
  check(m.package===app && m.sha256===expected && m.versionName==='0.1.6' && m.versionCode===7 &&
    m.minSdkVersion===26 && m.targetSdkVersion===35 && m.signers.v2===certificate &&
    m.sourceCommit==='e279a63da2645d7a0ac9a32b9001a9866097b212' && m.parts.length===16,'MANIFEST');
  const parts=m.parts.map((part,i)=>{
    const name='part'+String(i).padStart(2,'0')+'.bin';
    check(part.file===name,'PART_NAME');
    const b=fs.readFileSync(path.join(__dirname,'payload',name));
    check(b.length===part.count && digest(b)===part.sha256,'PART_HASH');
    return b;
  });
  const b=Buffer.concat(parts);
  identify(b);
  return b;
}
function guard(){
  check(marks.includes(mode),'MODE');
  check(process.platform==='win32' && process.arch==='x64' && env.RUNNER_OS==='Windows' &&
    env.RUNNER_ARCH==='X64' && env.GITHUB_ACTIONS==='true' &&
    env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA-Android-Recette' &&
    env.GITHUB_EVENT_NAME==='workflow_dispatch' && env.GITHUB_REF==='refs/heads/main','RUNNER');
  check(/^[0-9]+$/.test(env.GITHUB_RUN_ID||'') && env.GITHUB_RUN_ATTEMPT==='1' &&
    env.COTIZ_SLOT_RUN===env.GITHUB_RUN_ID && env.COTIZ_SLOT_PHASE===mode,'CENTRAL_SLOT');
  check(/^[a-f0-9]{40}$/.test(env.COTIZ_APPROVED_SHA||'') &&
    run('git.exe',['-C',__dirname,'rev-parse','HEAD']).out===env.COTIZ_APPROVED_SHA,'PAYLOAD_REF');
  check(env.RUNNER_TEMP && env.USERPROFILE,'RUNNER_PATHS');
  check(!env.ADB_SERVER_SOCKET && !env.ANDROID_ADB_SERVER_ADDRESS && !env.ANDROID_ADB_SERVER_PORT && !env.ANDROID_SERIAL,'ADB_REDIRECTION');
}
function physical(b){
  guard(); // The private controller grants the slot, binds its phase and holds the exclusive lock.
  const adb=path.join(env.USERPROFILE,'NAXA-ADB','platform-tools','adb.exe');
  check(fs.statSync(adb).isFile(),'ADB_TOOL');
  function unique(){
    const rows=run(adb,['devices']).out.split(/\r?\n/).map(s=>s.trim()).filter(Boolean);
    check(rows.length===2 && rows[0]==='List of devices attached','UNIQUE_DEVICE');
    const m=/^([a-zA-Z0-9_-]+)\s+device$/.exec(rows[1]);
    check(m && !/^emulator-/i.test(m[1]),'USB_AUTHORIZATION');
    return m[1];
  }
  const serial=unique();
  const dev=(args,codes,timeout)=>run(adb,['-s',serial,...args],codes,timeout);
  const shell=(...args)=>dev(['shell',...args]).out;
  function target(){
    check(unique()===serial && shell('getprop','ro.product.model')==='BND-L21' &&
      shell('getprop','ro.build.version.sdk')==='26' &&
      shell('getprop','ro.kernel.qemu')!=='1' && shell('am','get-current-user')==='0','WRONG_DEVICE');
    check(shell('getprop','ro.product.cpu.abilist').split(',').some(v=>['arm64-v8a','armeabi-v7a'].includes(v)),'ABI');
  }
  target();
  tmp=fs.mkdtempSync(path.join(env.RUNNER_TEMP,'cotiz-physical-'));
  const local=path.join(tmp,'cotiz.apk');
  const known=path.join(tmp,'device-base.apk');
  function installed(){
    const q=dev(['shell','pm','path',app],[0,1]);
    if(q.status===1 && !q.out && !q.err) return 'absent';
    if(q.status===0 && !q.out && !q.err) return 'absent';
    const m=/^package:(\/data\/app\/(?:~~[a-zA-Z0-9_+=-]+\/)?cm\.naxa\.cotiz-[a-zA-Z0-9_+=-]+\/base\.apk)$/.exec(q.out);
    check(q.status===0 && m && !q.err,'UNEXPECTED_PACKAGE_LAYOUT');
    dev(['pull',m[1],known], [0],90000);
    const isCurrent=identify(fs.readFileSync(known),true);
    fs.unlinkSync(known);
    return isCurrent?'exact':'approved-previous';
  }
  const state=installed();
  report.before=state;
  if(mode==='install' && state!=='exact'){
    fs.writeFileSync(local,b,{flag:'wx'});
    identify(fs.readFileSync(local));
    target();
    check(installed()===state,'STATE_CHANGED');
    const args=state==='absent'?['install',local]:['install','-r',local];
    const result=dev(args,[0],180000);
    check(/(^|\n)Success\s*$/m.test(result.out),'INSTALL_UNCONFIRMED');
    report.operation=state==='absent'?'initial':'update';
  }else{
    check(state==='exact','INSTALL_REQUIRED');
    report.operation='unchanged';
  }
  target();
  check(installed()==='exact','POSTINSTALL_HASH');
  const pkg=shell('dumpsys','package',app);
  check(pkg.includes('Package ['+app+']') && /\bversionCode=7\b/.test(pkg) &&
    /\bversionName=0\.1\.6\b/.test(pkg),'INSTALLED_IDENTITY');
  const sms=/android\.permission\.READ_SMS:\s*granted=(true|false)/.exec(pkg);
  report.smsPermission=sms?sms[1]:'unreported';
  if(mode==='install')return; // No launch, prompts or permission grants during installation.
  check(env.COTIZ_SYNTHETIC_ONLY==='confirmed' && report.smsPermission==='false','TEST_PROFILE');
  if(mode==='launch' || mode==='resume'){
    target();
    const r=shell('am','start','-W','-n',activity);
    check(/^Status:\s*ok\s*$/mi.test(r),'ACTIVITY');
    const ms=/^TotalTime:\s*(\d+)/m.exec(r);
    report.totalTimeMs=ms?Number(ms[1]):null;
  }
  const pid=shell('pidof',app);
  check(/^\d+$/.test(pid),'PROCESS');
  const activityState=shell('dumpsys','activity',activity);
  check(activityState.includes(app) && /\bmResumed=true\b/.test(activityState),'NOT_RESUMED');
  report.resumed=true;
  if(mode==='measure' || mode==='resume'){
    const frames=shell('dumpsys','gfxinfo',app);
    const total=/Total frames rendered:\s*(\d+)/i.exec(frames);
    const slow=/Janky frames:\s*(\d+)/i.exec(frames);
    check(total && slow && Number(total[1])>0,'NO_FRAME_SAMPLE');
    report.frames=Number(total[1]);
    report.jankyFrames=Number(slow[1]);
    const p95=/95th percentile:\s*(\d+)ms/i.exec(frames);
    report.p95Ms=p95?Number(p95[1]):null;
  }
  if(mode==='opted-in' || mode==='opted-out'){
    const q=dev(['shell','cmd','jobscheduler','get-job-state',app,'20841'],[0,1,23,254,-1001]);
    const stateText=q.out+'\n'+q.err;
    const scheduled=q.status===0 && /\b(pending|active|ready|waiting)\b/i.test(stateText);
    const missing=/could not find job\s+20841\b|no such job\s+20841\b|job\s+20841\s+not found/i.test(stateText);
    check(mode==='opted-in'?scheduled&&!missing:missing&&!scheduled,'JOB_UNPROVEN');
    report.job20841=scheduled?'scheduled':'absent';
  }
}
try{
  check(process.argv.length<=3 && (mode==='verify' || marks.includes(mode)),'MODE');
  const b=payload();
  if(mode!=='verify')physical(b);
  report.phase=mode;report.status='measured';
}catch(e){
  report.status='stopped';
  report.reason=/^COTIZ_[A-Z0-9_]+$/.test(e.message||'')?e.message:'COTIZ_CHECK_UNAVAILABLE';
  process.exitCode=1;
}finally{
  if(tmp)try{fs.rmSync(tmp,{recursive:true,force:true})}catch{report.status='cleanup-required';process.exitCode=1}
  console.log(JSON.stringify(report));
}
