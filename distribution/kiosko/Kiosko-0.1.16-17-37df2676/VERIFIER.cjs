'use strict'
const fs=require('fs'),crypto=require('crypto'),path=require('path')
const read=p=>fs.readFileSync(path.join(__dirname,p))
const hash=data=>crypto.createHash('sha256').update(data).digest('hex')
const check=(condition,label)=>{if(!condition)throw new Error(label)}
const m=JSON.parse(read('payload/manifest.json').toString().replace(/^\uFEFF/,''))
check(m.source==='37df267621064d5e1765018cd44a97174fa494d9'&&m.sha256==='4c0ee05a8a6bdb875ca03269892e773c1edfe1299e2a4ee7dbad67ba2c891036'&&m.certificateSha256==='ae528795d08e6615fa1f48bf341c75afbcc107f683ada0b66fdbea38a02648de'&&m.package==='cm.naxa.kiosko'&&m.versionCode===17&&m.parts.length===29,'manifest')
const apk=Buffer.concat(m.parts.map((part,i)=>{
 check(part.file==='part'+String(i).padStart(2,'0')+'.bin','part sequence')
 const data=read('payload/'+part.file)
 check(hash(data)===part.sha256&&data.length===part.size,'part '+i)
 return data
}))
check(hash(apk)===m.sha256&&apk.length===15195824,'apk')
const target=path.join(__dirname,'Kiosko-0.1.16-17.apk')
if(!fs.existsSync(target))fs.writeFileSync(target,apk,{flag:'wx'})
check(hash(fs.readFileSync(target))===m.sha256,'existing file')
console.log('APK_VERIFIED',m.sha256)
