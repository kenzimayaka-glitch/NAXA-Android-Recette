'use strict';
// Private local action. No workflow or trigger is provided by this kit.
// Only the central controller may schedule it. Do not expose the slot to dispatch inputs.
const fs=require('node:fs');
const path=require('node:path');
const {spawnSync}=require('node:child_process');
const {release:R,hash,signedByRH,distribution}=require('./verify.cjs');
const env=process.env;
const pkg=R.package;
let stage='pilot-gate', temp, adb, serial, uncertain=false;
const wait=ms=>Atomics.wait(new Int32Array(new SharedArrayBuffer(4)),0,0,ms);
function requireOK(value) {if(!value)throw Error('stop');}
function report(event,values={}) {
  // These are constants, booleans, bounded numbers or selected enums only.
  console.log('RH9 '+JSON.stringify({event,...values}));
}
function gate(){
  requireOK(process.platform==='win32' && process.arch==='x64');
  requireOK(env.GITHUB_ACTIONS==='true' && env.GITHUB_EVENT_NAME==='workflow_dispatch' &&
    env.GITHUB_REPOSITORY==='kenzimayaka-glitch/NAXA-Android-Recette' &&
    env.GITHUB_REF==='refs/heads/main' && env.RUNNER_OS==='Windows' &&
    env.RUNNER_ARCH==='X64' && env.RH_HOST==='self-hosted' &&
    env.GITHUB_RUN_ATTEMPT==='1' && /^[1-9][0-9]+$/.test(env.GITHUB_RUN_ID));
  requireOK(['install','observe'].includes(env.RH_PHASE));
  // Binding, not a substitute for the central access decision, private checkout and concurrency gate.
  requireOK(env.RH_SLOT==='android-physique:cm.naxa.rh:'+env.GITHUB_RUN_ID+':'+env.RH_PHASE);
  requireOK(!env.ADB_SERVER_SOCKET && !env.ANDROID_ADB_SERVER_ADDRESS &&
    !env.ANDROID_ADB_SERVER_PORT && !env.ANDROID_SERIAL && !env.ADB_VENDOR_KEYS);
  adb=path.join(env.USERPROFILE,'NAXA-ADB','platform-tools','adb.exe');
  requireOK(path.isAbsolute(adb) && fs.statSync(adb).isFile());
}
function command(args,{codes=[0],timeout=20000,binary=false}={}){
  const res=spawnSync(adb,args,{shell:false,windowsHide:true,timeout,
    maxBuffer:binary?67108864:2097152,stdio:['ignore','pipe','pipe']});
  requireOK(!res.error && !res.signal && codes.includes(res.status));
  if(binary)return res.stdout;
  return {code:res.status,text:res.stdout.toString('utf8').trim()};
}
function call(args,opt){return command(['-s',serial,...args],opt);}
function shell(...args){return call(['shell',...args]).text;}
function identity(){
  const lines=command(['devices','-l']).text.split(/\r?\n/).map(l=>l.trim()).filter(Boolean);
  requireOK(lines.length===2 && lines[0]==='List of devices attached');
  const m=lines[1].match(/^([A-Za-z0-9_-]+)\s+device(?:\s|$)/);
  requireOK(m && !m[1].startsWith('emulator-') && (!serial||serial===m[1]));
  serial=m[1];
  requireOK(shell('getprop','ro.product.model')==='BND-L21');
  requireOK(shell('getprop','ro.build.version.sdk')==='26');
  requireOK(shell('getprop','ro.kernel.qemu')!=='1');
  requireOK(shell('am','get-current-user')==='0');
  requireOK(shell('getprop','ro.product.cpu.abilist').split(',').some(a=>['arm64-v8a','armeabi-v7a'].includes(a)));
}
function state(){
  // Both queries address the exact RH package. Never enumerate apps or users.
  const paths=call(['shell','pm','path','--user','0',pkg],{codes:[0,1]});
  const dump=shell('dumpsys','package',pkg);
  if(!paths.text && /^Unable to find package:\s*cm\.naxa\.rh\s*$/im.test(dump) &&
     !/Package \[cm\.naxa\.rh\]/.test(dump))return null;
  const match=paths.text.match(/^package:(\/data\/app\/cm\.naxa\.rh-[A-Za-z0-9_+=-]+\/base\.apk)$/);
  requireOK(paths.code===0 && match);
  const split=dump.split(/Package \[cm\.naxa\.rh\] \([0-9a-fA-F]+\):/);
  requireOK(split.length===2);
  const section=split[1];
  const uid=section.match(/^\s*userId=(\d+)\b/m);
  const code=section.match(/\bversionCode=(\d+)\b/);
  const version=section.match(/\bversionName=([^\s]+)/);
  const user=section.match(/^\s*User 0:.*\binstalled=true\b.*$/m);
  requireOK(uid && code && version && user && !/hidden=true|suspended=true/.test(user[0]));
  const bytes=call(['exec-out','cat',match[1]],{binary:true,timeout:60000});
  signedByRH(bytes);
  const exact=hash(bytes)===R.sha;
  const number=Number(code[1]);
  requireOK(Number.isSafeInteger(number) && number>0 && number<=R.code);
  if(number===R.code || exact)requireOK(exact && number===R.code && version[1]===R.name);
  const grants=section.slice(user.index).split(/\n\s*User \d+:/)[0];
  function permission(name){
    const line=grants.match(new RegExp('android\\.permission\\.'+name+': granted=(true|false)'));
    return line?(line[1]==='true'?'granted':'denied'):'unreported';
  }
  return {exact,number,uid:uid[1],camera:permission('CAMERA'),coarse:permission('ACCESS_COARSE_LOCATION')};
}
function running(){
  const p=call(['shell','pidof',pkg],{codes:[0,1]});
  if(p.code===1 && !p.text)return null;
  requireOK(p.code===0 && /^\d+$/.test(p.text));
  return p.text;
}
function frames(){
  const m=shell('dumpsys','gfxinfo',pkg);
  const total=m.match(/Total frames rendered:\s*(\d+)/);
  const jank=m.match(/Janky frames:\s*(\d+)/);
  if(!total || !jank || +total[1]<+jank[1])return null;
  return {frames:Number(total[1]),janky:Number(jank[1])};
}
function features(){
  const data=shell('pm','list','features').split(/\r?\n/);
  requireOK(data.some(l=>l.startsWith('feature:android.')));
  const has=name=>data.includes('feature:android.hardware.'+name);
  return {camera:has('camera.any')||has('camera'),nfc:has('nfc'),wifi:has('wifi')};
}
function main(){
  gate();
  stage='assemble';
  const blocks=[];
  for(let i=0;i<18;i++){
    const name=path.join(__dirname,'payload','part'+String(i).padStart(2,'0')+'.bin');
    const stat=fs.lstatSync(name);
    requireOK(stat.isFile() && stat.size===(i===17?443535:500000));
    blocks.push(fs.readFileSync(name));
  }
  const bytes=Buffer.concat(blocks);
  distribution(bytes);
  report('verified',{package:pkg,code:R.code,sha256:R.sha,cert:R.cert});
  stage='unique-honor-api26';
  identity();
  stage='baseline';
  const old=state();
  if(env.RH_PHASE==='observe'){
    requireOK(old && old.exact);
    stage='observe-rh-only';
    const initial=running();
    requireOK(initial);
    const before=frames();
    report('window-open',{seconds:45});
    wait(45000);
    identity();
    const after=frames();
    const current=state();
    requireOK(current && current.exact && old.uid===current.uid);
    const stable=running()===initial;
    const valid=stable && before && after && after.frames>before.frames &&
      after.janky>=before.janky && after.janky-before.janky<=after.frames-before.frames;
    report('observation',{sameProcess:stable,camera:current.camera,coarse:current.coarse,
      data:valid?{frames:after.frames-before.frames,janky:after.janky-before.janky}:'not-measurable'});
    requireOK(stable);
    return;
  }
  let mode='unchanged';
  if(!old || !old.exact){
    mode=old?'upgrade':'initial';
    stage='pre-install';
    temp=fs.mkdtempSync(path.join(env.RUNNER_TEMP,'rh9-'));
    const file=path.join(temp,'rh.apk');
    fs.writeFileSync(file,bytes,{flag:'wx'});
    distribution(fs.readFileSync(file));
    identity();
    const check=state();
    requireOK((!old && !check) || (old && check && old.uid===check.uid && old.number===check.number && !check.exact));
    if(old)requireOK(running()===null);
    stage='install-check-device-before-any-retry';
    uncertain=true;
    const result=call(['install',old?'-r':'-R','--user','0',file],{timeout:150000});
    requireOK(/^Success\s*$/m.test(result.text));
  }
  stage='installed-identity';
  const current=state();
  requireOK(current && current.exact && (!old || current.uid===old.uid));
  uncertain=false;
  report('installed',{mode,uidPreserved:old?true:null,code:R.code,byteMatch:true});
  stage='features';
  report('availability',{...features(),cameraPermission:current.camera,coarsePermission:current.coarse});
  stage='launch';
  const started=call(['shell','am','start','-W','--user','0','-n',pkg+'/.MainActivity'],{timeout:45000}).text;
  requireOK(/^Status:\s*ok\s*$/mi.test(started) && !/Error:|Exception|timeout/i.test(started));
  const ms=started.match(/^TotalTime:\s*(\d+)\s*$/m);
  const pid=running();
  requireOK(pid);
  wait(7000);
  requireOK(running()===pid);
  report('launch',{totalMs:ms?Number(ms[1]):null,stableSeconds:7,gfxinfo:frames()});
}
try {
  main();
  report('automatic-phase-complete',{phase:env.RH_PHASE,manualScenarios:'pending'});
} catch {
  report('stopped',{stage,verifyInstalledStateBeforeRetry:uncertain});
  process.exitCode=1;
} finally {
  if(temp){
    try{fs.rmSync(temp,{recursive:true,force:true});}
    catch{report('local-cleanup-required');process.exitCode=1;}
  }
}
