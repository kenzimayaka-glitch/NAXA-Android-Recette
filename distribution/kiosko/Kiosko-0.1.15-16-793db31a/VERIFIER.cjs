'use strict'
const fs=require('fs'),crypto=require('crypto'),path=require('path')
const read=p=>fs.readFileSync(path.join(__dirname,p))
const hash=data=>crypto.createHash('sha256').update(data).digest('hex')
const check=(condition,label)=>{if(!condition)throw new Error(label)}
const m=JSON.parse(read('payload/manifest.json').toString().replace(/^\uFEFF/,''))
check(m.source==='793db31af2d2d1e8ba0c580184c9902dc3fe4941'&&m.sha256==='eda0138b0517834f90f873877832e0e7e81cd5e280de2cec9ea6224791a8c6ac'&&m.certificateSha256==='ae528795d08e6615fa1f48bf341c75afbcc107f683ada0b66fdbea38a02648de'&&m.package==='cm.naxa.kiosko'&&m.versionCode===16&&m.parts.length===29,'manifest')
const apk=Buffer.concat(m.parts.map((part,i)=>{
 check(part.file==='part'+String(i).padStart(2,'0')+'.bin','part sequence')
 const data=read('payload/'+part.file)
 check(hash(data)===part.sha256&&data.length===part.size,'part '+i)
 return data
}))
check(hash(apk)===m.sha256&&apk.length===15195824,'apk')
const target=path.join(__dirname,'Kiosko-0.1.15-16.apk')
if(!fs.existsSync(target))fs.writeFileSync(target,apk,{flag:'wx'})
check(hash(fs.readFileSync(target))===m.sha256,'existing file')
console.log('APK_VERIFIED',m.sha256)
