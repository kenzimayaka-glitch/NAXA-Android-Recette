'use strict';
// Offline only. Uses the RSA PKCS#1 SHA-256 v2 signing profile of the RH release.
const {createHash, X509Certificate, verify, constants} = require('node:crypto');
const digest = b => createHash('sha256').update(b).digest();
const hash = b => digest(b).toString('hex');
const release = Object.freeze({
  package: 'cm.naxa.rh', code: 15, name: '0.9.6', bytes: 9205736, min: 26, target: 35,
  sha: '4994cde4b8ddae88e16aa469178611b23d0e6ea30115e07d14ce2532cfed70b8',
  cert: 'bee82674983e2b0e35aec0e86353cb5bb927602cf84f34bae5b303f1aaab0b51'
});
function must(ok) { if (!ok) throw Error('integrity'); }
function le(x) { const b=Buffer.alloc(4); b.writeUInt32LE(x); return b; }
function field(buf) {
  const n=buf.readUInt32LE();
  must(n<=buf.length-4);
  return [buf.subarray(4,4+n),buf.subarray(4+n)];
}
function one(b) { const [v,r]=field(b); must(!r.length); return v; }
function signedByRH(b) {
  must(b.length>100 && b.length<67108864);
  const end=b.lastIndexOf(Buffer.from('504b0506','hex'));
  must(end>0 && end+22+b.readUInt16LE(end+20)===b.length);
  const cd=b.readUInt32LE(end+16);
  must(cd>32 && cd+b.readUInt32LE(end+12)===end);
  const size=Number(b.readBigUInt64LE(cd-24));
  const start=cd-size-8;
  must(start>0 && size>=24 && Number(b.readBigUInt64LE(start))===size);
  must(b.subarray(cd-16,cd).equals(Buffer.from('APK Sig Block 42')));
  let v2;
  for(let i=start+8;i<cd-24;) {
    const n=Number(b.readBigUInt64LE(i));
    must(n>=4 && i+8+n<=cd-24);
    if (b.readUInt32LE(i+8)===0x7109871a) {
      must(!v2);
      v2=b.subarray(i+12,i+8+n);
    }
    i+=8+n;
  }
  must(v2);
  const [signed,tail]=field(one(one(v2)));
  const [records,spki]=field(tail);
  const sig=one(records);
  const [digests,certTail]=field(signed);
  const expected=one(digests);
  must(sig.readUInt32LE()===0x0103 && expected.readUInt32LE()===0x0103);
  const cert=one(field(certTail)[0]);
  must(hash(cert)===release.cert);
  const publicKey=new X509Certificate(cert).publicKey;
  must(publicKey.asymmetricKeyType==='rsa');
  must(publicKey.export({type:'spki',format:'der'}).equals(one(spki)));
  must(verify('sha256',signed,{key:publicKey,padding:constants.RSA_PKCS1_PADDING},one(sig.subarray(4))));
  const eocd=Buffer.from(b.subarray(end));
  eocd.writeUInt32LE(start,16);
  const parts=[];
  for(const section of [b.subarray(0,start),b.subarray(cd,end),eocd]) {
    for(let i=0;i<section.length;i+=1048576) {
      const block=section.subarray(i,i+1048576);
      parts.push(digest(Buffer.concat([Buffer.from([0xa5]),le(block.length),block])));
    }
  }
  const actual=digest(Buffer.concat([Buffer.from([0x5a]),le(parts.length),...parts]));
  must(actual.equals(one(expected.subarray(4))));
}
function distribution(data) {
  must(data.length===release.bytes && hash(data)===release.sha);
  signedByRH(data);
}
module.exports={hash,release,signedByRH,distribution};
