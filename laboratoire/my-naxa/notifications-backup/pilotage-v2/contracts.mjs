import assert from 'node:assert/strict'
import { readFileSync,writeFileSync,mkdirSync } from 'node:fs'
import { randomUUID } from 'node:crypto'
import { sendPush,archiveBase,archiveV2,archiveV3,encryptArchive,verifyPrevious,validateArchiveScope } from './native.mjs'

globalThis.fetch=async()=>{throw Error("network disabled")}
const out=[]
for(const x of JSON.parse(readFileSync("issued.json","utf8"))){
    let count=0, msg
    const project="fixture-lab-widemeet-project"
    const fetcher=async(url,options)=>{
        count++
        assert.equal(url,"https://fcm.googleapis.com/v1/projects/"+project+"/messages:send")
        msg=JSON.parse(options.body).message
        return {ok:true,json:async()=>({name:"projects/"+project+"/messages/"+randomUUID()})}
    }
    const input={id:x.id,access:"offline",token:randomUUID(),project:x.project,sessionBound:true,fetcher}
    await assert.rejects(sendPush({...input,project:"other"}))
    assert.equal((await sendPush(input)).status,"accepted")
    assert.equal(count,1)
    assert.deepEqual(msg.data,{app_id:"WIDEMEET",notification_id:x.id})
    assert.deepEqual(msg.android,{ttl:"120s"})
    assert.equal(msg.notification,undefined)
    out.push({actor:x.actor,data:msg.data,project,package:x.pkg,ttl:120})
}
assert.equal(out.length,2)
const folder="mobile/src/main/assets"
mkdirSync(folder,{recursive:true})
writeFileSync(folder+"/notices.json",JSON.stringify(out))
console.log("MN_CONTRACT delivery_data_only_120s")
if(!process.argv.includes("--route-only")){
const authority={org:"lab-org",site:"lab-site",actor:"lab-owner"}
for(const [version,names] of [[1,archiveBase],[2,archiveV2],[3,archiveV3]]){
    const tables=Object.fromEntries(names.map(x=>[x,[]]))
    tables.items.push({org:authority.org,site:authority.site,name:"fixture"})
    if(version===3)tables.backup_preferences.push({...authority})
    const archive={org:authority.org,site:authority.site,format:"grillad-business-export-v"+version,tables}
    assert(validateArchiveScope(archive,authority))
    assert.throws(()=>validateArchiveScope(archive,{...authority,org:"foreign"}))
    assert.throws(()=>validateArchiveScope(archive,{...authority,site:"foreign"}))
    if(version===3)assert.throws(()=>validateArchiveScope(archive,{...authority,actor:"foreign"}))
    const password=randomUUID()
    const protectedData=await encryptArchive(archive,password)
    await verifyPrevious(JSON.stringify(protectedData),password,authority)
    await assert.rejects(verifyPrevious(JSON.stringify({...protectedData,format:"other"}),password,authority))
    protectedData.ciphertext=(protectedData.ciphertext[0]==="A"?"B":"A")+protectedData.ciphertext.slice(1)
    await assert.rejects(verifyPrevious(JSON.stringify(protectedData),password,authority))
    console.log("MN_DRIVE verified_grillad_v"+version,names.length)
}

}
