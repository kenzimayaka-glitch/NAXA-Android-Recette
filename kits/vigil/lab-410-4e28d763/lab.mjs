import {DatabaseSync} from 'node:sqlite'
import {createHash} from 'node:crypto'
import {readFileSync,writeFileSync,mkdtempSync,rmSync,readdirSync} from 'node:fs'
import {Worker,isMainThread,parentPort,workerData} from 'node:worker_threads'
import {strict as assert} from 'node:assert'
import {handle} from './gate.mjs'
const bytes=Buffer.from('FAKE-FIXTURE-VIGIL-NEVER-AN-APK'.repeat(127))
const sum=b=>createHash('sha256').update(b).digest('hex')
const origin='https://fixture.invalid/functions/v1/vigil-private-return'
const policy=Object.freeze({
  mode:'LAB_ONLY',labOnly:true,issuer:'mock-issuer',subject:'mock-verifier',audience:'mock-return',
  product:'vigil-fixture',version:'fixture-5',run:'fixture-001',attempt:1,source:'fixture-source',
  destination:'private-scratch',reservation:'fixture-single-record',sha:sum(bytes),size:bytes.length,
  open:1000,close:901000
})
const fixture={...policy,verified:true,bound:true,expiry:policy.close}
function post(o={}) {
  return new Request(o.url||origin,{method:'POST',body:o.body??bytes,headers:{
    'content-type':'application/vnd.android.package-archive',
    'content-length':String(bytes.length),'x-vigil-checksum':policy.sha,...o.headers}})
}
function open(path,initial=false,mode='normal') {
  const db=new DatabaseSync(path+'/ledger.sqlite')
  db.exec('PRAGMA busy_timeout=9000; PRAGMA synchronous=FULL;')
  if(initial) {
    db.exec('CREATE TABLE ticket (id INTEGER PRIMARY KEY CHECK (id=1), config TEXT NOT NULL, status TEXT NOT NULL, enabled INTEGER, start INTEGER, end INTEGER, serverTime INTEGER, writes INTEGER, reads INTEGER)')
    db.prepare("INSERT INTO ticket VALUES(1,?,'fresh',0,?,?,2000,0,0)").run(JSON.stringify(policy),policy.open,policy.close)
  }
  const row=()=>db.prepare("SELECT * FROM ticket WHERE id=1").get()
  const target=path+'/object.bin'
  function update(from,to,p,until) {
    return db.prepare("UPDATE ticket SET status=? WHERE id=1 AND config=? AND status=? AND enabled=1 AND start<=serverTime AND serverTime<end AND serverTime<?")
      .run(to,JSON.stringify(p),from,until).changes===1
  }
  return {
    db,target,row,policy:()=>JSON.parse(row().config),now:()=>row().serverTime,
    enable:()=>db.exec('UPDATE ticket SET enabled=1'),
    close:()=>db.exec('UPDATE ticket SET enabled=0'),
    clock:n=>db.prepare('UPDATE ticket SET serverTime=?').run(n),
    isOpen:()=>{const x=row();return x.enabled===1&&x.start<=x.serverTime&&x.serverTime<x.end},
    claim:(p,until)=>update('fresh','claimed',p,until),
    finish:(p,until)=>update('claimed','confirmed',p,until),
    quarantine:()=>db.exec("UPDATE ticket SET status='quarantined' WHERE status='claimed'"),
    async createOnly(input) {
      if(mode==='writeDenied') throw Error('write')
      writeFileSync(target,input,{flag:'wx',mode:0o600,flush:true})
      db.exec('UPDATE ticket SET writes=writes+1')
      if(mode==='closeInFlight') this.close()
      if(mode==='expiresInFlight') this.clock(policy.close)
      if(mode==='corrupt') writeFileSync(target,Buffer.alloc(input.length),{flag:'r+'})
    },
    async readBack() {
      if(mode==='readDenied') throw Error('read')
      const copy=readFileSync(target)
      db.exec('UPDATE ticket SET reads=reads+1')
      return copy
    }
  }
}
async function invoke(s,o={}) {
  const r=await handle(post(o),async()=>o.absent?null:{...fixture,...o.claims},s)
  const body=await r.text()
  if(r.status===200)assert.deepEqual(JSON.parse(body),{labOnly:true,readBack:true,bytes:bytes.length})
  else assert.equal(body,'')
  return r.status
}
const lab=async (label,fn,mode='normal')=>{
  const path=mkdtempSync('./local-')
  const s=open(path,true,mode)
  try{ await fn(s,path) }
  finally{s.db.close();rmSync(path,{recursive:true,force:true})}
  console.log('CASE_OK',label)
}
if(!isMainThread) {
  const {path,barrier}=workerData,gate=new Int32Array(barrier),s=open(path)
  Atomics.add(gate,0,1)
  Atomics.notify(gate,0)
  if(Atomics.wait(gate,1,0,20000)==='timed-out') throw Error('timeout')
  try{parentPort.postMessage(await invoke(s))}finally{s.db.close()}
} else {
  assert.deepEqual(readFileSync('/proc/net/dev','utf8').trim().split('\n').slice(2).map(l=>l.split(':')[0].trim()),['lo'])
  assert.equal(process.getuid()===0,false)
  assert.equal(readFileSync('/proc/net/route','utf8').trim().split('\n').length,1)
  assert.deepEqual(Object.keys(process.env).sort(),['HOME','PATH'])
  console.log('CHECK NETWORK_NAMESPACE_LOOPBACK_ONLY')
  const wrong=key=>({claims:{[key]:'other-fixture'}})
  for (const [label,opts,status] of [
    ['NO_IDENTITY',{absent:true},401],['UNVERIFIED',{claims:{verified:false}},401],
    ['UNBOUND',{claims:{bound:false}},401],['EXPIRED_IDENTITY',{claims:{expiry:2000}},401],
    ...['subject','issuer','audience','product','version','source','run','attempt','destination','reservation','sha']
       .map(k=>['WRONG_'+k.toUpperCase(),wrong(k),403]),
    ['DESTINATION_OVERRIDE',{headers:{'x-destination':'other'}},400],
    ['HEADER_IDENTITY',{headers:{'x-subject':'mock-verifier'}},400],
    ['QUERY_DESTINATION',{url:origin+'?destination=other'},404],
    ['WRONG_MIME',{headers:{'content-type':'text/plain'}},415],
    ['BAD_DIGEST_HEADER',{headers:{'x-vigil-checksum':'0'.repeat(64)}},422],
    ['DIFFERENT_CONTENT',{body:Buffer.alloc(bytes.length)},422],
    ['LENGTH_MISMATCH',{headers:{'content-length':String(bytes.length-1)}},400],
    ['TRUNCATED',{body:bytes.subarray(0,-1)},422],
    ['OVERSIZE',{body:Buffer.concat([bytes,bytes])},422]
  ]) await lab(label,async s=>{
    s.enable()
    assert.equal(await invoke(s,opts),status)
    assert.equal(s.row().status,'fresh');assert.equal(s.row().writes,0);assert.equal(s.row().reads,0)
  })
  await lab('CLOSED_OPEN_REREAD_REPLAY_CLOSED',async(s,path)=>{
    assert.equal(await invoke(s),410)
    s.enable();s.clock(policy.open-1);assert.equal(await invoke(s),410)
    s.clock(policy.open);assert.equal(await invoke(s),200)
    assert.equal(s.row().writes,1);assert.equal(s.row().reads,1)
    const independent=open(path)
    try {
      assert.equal(independent.row().status,'confirmed')
      assert.equal(sum(readFileSync(independent.target)),policy.sha)
      assert.equal(await invoke(independent),409)
      independent.close()
    } finally {independent.db.close()}
    assert.equal(await invoke(s),410)
    assert.equal(await invoke(s,{absent:true}),410)
    assert.equal(s.row().writes,1)
    console.log('CHECK LAB_ONLY 410 410 200 409 410 410')
  })
  await lab('DEADLINE_INCLUSIVE_DENY',async s=>{
    s.enable();s.clock(policy.close);assert.equal(await invoke(s),410);assert.equal(s.row().writes,0)
  })
  await lab('NO_OVERWRITE',async s=>{
    s.enable();writeFileSync(s.target,'already-present',{flag:'wx'})
    assert.equal(await invoke(s),503)
    assert.equal(readFileSync(s.target,'utf8'),'already-present')
    assert.equal(s.row().status,'quarantined');assert.equal(s.row().writes,0)
  })
  for(const mode of ['writeDenied','readDenied','corrupt','closeInFlight','expiresInFlight'])
    await lab(mode,async s=>{
      s.enable()
      const expected=mode.endsWith('InFlight')?410:503
      assert.equal(await invoke(s),expected)
      assert.equal(s.row().status,'quarantined')
      assert.equal(await invoke(s),expected===410?410:409)
      assert.equal(s.row().writes,mode==='writeDenied'?0:1)
    },mode)
  await lab('SIMULTANEOUS_REPLAY',async (s,path)=>{
    s.enable()
    const n=8,barrier=new SharedArrayBuffer(8),gate=new Int32Array(barrier)
    const tasks=Array.from({length:n},()=>new Promise((resolve,reject)=>{
      const w=new Worker(new URL(import.meta.url),{workerData:{path,barrier}})
      let result
      w.once('message',v=>{result=v})
      w.once('error',reject)
      w.once('exit',code=>code===0?resolve(result):reject(Error('worker')))
    }))
    const stop=Date.now()+15000
    while(Atomics.load(gate,0)!==n && Date.now()<stop)await new Promise(r=>setTimeout(r,10))
    assert.equal(Atomics.load(gate,0),n)
    Atomics.store(gate,1,1);Atomics.notify(gate,1)
    const actual=(await Promise.all(tasks)).sort()
    assert.deepEqual(actual,[200,409,409,409,409,409,409,409])
    assert.equal(s.row().writes,1);assert.equal(s.row().reads,1)
    assert.equal(sum(readFileSync(s.target)),policy.sha);assert.equal(s.row().status,'confirmed')
    console.log('CHECK PARALLEL 8 CONFIRMED 1 CONFLICT 7 WRITES 1 READS 1')
    s.close();assert.equal(await invoke(s),410)
  })
  assert.equal(readdirSync('.').some(n=>n.startsWith('local-')),false)
  console.log('CHECK LAB_CLEAN_NO_RECEIPT')
}
