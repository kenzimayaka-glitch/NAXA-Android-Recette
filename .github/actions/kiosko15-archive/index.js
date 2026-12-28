process.chdir(require('path').join(process.env.GITHUB_WORKSPACE,'kiosko15-package'))
const cp=require('child_process')
const command=(exe,...args)=>cp.execFileSync(exe,args,{encoding:'utf8',stdio:['ignore','pipe','pipe']}).trim()
const git=(...args)=>command('git',...args)
const p='distribution/kiosko/Kiosko-0.1.14-15-7557e314', exe=p+'/Kiosko-0.1.14-15.apk', kit=p+'/Kiosko-0.1.14-15-kit-inactif.zip'
if(git('rev-parse','HEAD')!==process.env.GITHUB_SHA)throw Error('head')
require(require('path').resolve(p,'VERIFIER.cjs'))
if(git('hash-object',exe)!=='e446ad95bd9614072f0ca70739ce0f8875770440')throw Error('object')
const fs=require('fs'),crypto=require('crypto')
const hash=bytes=>crypto.createHash('sha256').update(bytes).digest('hex')
const entries=['LIRE.txt','VERIFIER.cjs','VERIFIER.ps1','payload/manifest.json',...Array.from({length:29},(_,i)=>'payload/part'+String(i).padStart(2,'0')+'.bin')]
const hdr=[],dir=[]
let len=0
function crc(data){let num=-1; for(const byte of data){num^=byte;for(let j=0;j<8;j++)num=(num>>>1)^((num&1)?0xedb88320:0)}return (~num)>>>0}
function record(...values){return Buffer.concat(values.map(v=>{if(Buffer.isBuffer(v))return v; const b=Buffer.alloc(Array.isArray(v)?4:2); if(b.length===4)b.writeUInt32LE(v[0]);else b.writeUInt16LE(v);return b}))}
for(const name of entries){
 const data=fs.readFileSync(p+'/'+name),tag=Buffer.from(name),fields=record(20,0,0,0,23964,[crc(data)],[data.length],[data.length],tag.length,0)
 const head=record([0x04034b50],fields,tag)
 hdr.push(head,data);dir.push(record([0x02014b50],20,fields,0,0,0,[0],[len],tag));len+=head.length+data.length
}
const cd=Buffer.concat(dir),zip=Buffer.concat([...hdr,cd,record([0x06054b50],0,0,entries.length,entries.length,[cd.length],[len],0)])
fs.writeFileSync(kit,zip,{flag:'wx'})
if(hash(fs.readFileSync(kit))!==hash(zip))throw Error('zip')
console.log('KIT_VERIFIED',hash(zip))
git('add','-f','--',exe,kit)
git('-c','user.name=github-actions[bot]','-c','user.email=41898282+github-actions[bot]@users.noreply.github.com','commit','-m','Kiosko 15 - archive privee et kit verifie [skip ci]','--',exe,kit)
git('push','origin','HEAD:refs/heads/archive/kiosko-15-prive-7557e314')
