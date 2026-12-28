'use strict';
// Action locale sans workflow. Seul le pilote central attribue le verrou de la flotte.
// Aucun module téléchargé, aucun shell hôte, aucune commande ADB hors de la cible.
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');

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

function description(parts) {
  return JSON.stringify({format:1, file:'Jobly-0.1.14-15-Public.apk',package:pkg,versionName:'0.1.14',
    versionCode:15,minSdk:24,targetSdk:36,size:18998546,sha256:publicBuilds.get(15)[2],
    signerSha256:cert,source:'70da9f4e3c94ba5f26eead9f9cc36a6d0a75923f',signatureRun:52345650207,
    asset:959830059,chunkSize:524288,parts},null,2)+'\n';
}
function read() {
  const folder=path.join(__dirname,'payload');
  requireTrue(!fs.lstatSync(folder).isSymbolicLink());
  function bytes(name,n) {
    const p=path.join(folder,name),stat=fs.lstatSync(p);
    requireTrue(stat.isFile()&&!stat.isSymbolicLink()&&stat.size===n);
    return fs.readFileSync(p);
  }
  const parts=[],blocks=[];
  requireTrue(fs.readdirSync(folder).length===38);
  for(let i=0;i<37;i++){
    const file=String(i).padStart(3,'0')+'.bin',size=Math.min(524288,18998546-i*524288);
    const b=bytes(file,size);
    parts.push({file,size,sha256:sha(b)});
    blocks.push(b);
  }
  const expected=Buffer.from(description(parts));
  requireTrue(bytes('manifest.json',expected.length).equals(expected));
  const data=Buffer.concat(blocks);
  verify(data,15);manifest(data);
  console.log('REASSEMBLED parts=37/37 bytes='+data.length+' sha256='+sha(data)+' cert-v2-v3='+cert+' manifest='+sha(expected));
  return data;
}
module.exports={read,description,verify,manifest,sha};
if(require.main===module)read();
