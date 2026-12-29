'use strict'
const {resources,targets,receive}=require('./reception-access.cjs')
const assert=require('node:assert/strict')
const {readFileSync}=require('node:fs')
const index=readFileSync('360.sha256'), map=resources(index)
const old='e2362440-c5e8-4c81-9356-f3bcd98552d8',preview='c9af0bef-c5e8-4c81-9356-f3bcd98552d8'
let n=0
const ok=s=>{n++;console.log('MN_PASS '+s)}
async function test(){
  let calls=0,dispose=0
  const ctx=mode=>({request:{get:async(url,opts)=>{
    assert.equal(opts.maxRedirects,0)
    calls++
    const path=new URL(url).pathname.slice(1)||'index.html'
    return {status:()=> mode==='login'?302:200,url:()=>mode==='drift'?url+'/other':url,body:async()=>mode==='changed'?Buffer.from('different'):readFileSync('dist/'+path),headers:()=>({'cache-control':mode==='cached'?'public':'no-cache, must-revalidate'}),dispose:async()=>{dispose++}}
  }}})
  const before=targets(['--before'],map)
  assert.deepEqual(before.map(x=>Object.keys(x[1]).length),[5,5,34])
  const [host,set,commit]=before[2]
  const received=await receive(ctx('session'),host,set,commit)
  assert.equal(received.hashes,34);assert.equal(received.caches,4);ok('protected_static_34_cache4')
  for(const [label,pattern] of [['login',/ACCESS_OR_REDIRECT/],['drift',/ACCESS_OR_REDIRECT/],['cached',/CACHE/],['changed',/HASH/]]){
    const start=calls
    await assert.rejects(()=>receive(ctx(label),host,set,commit),pattern)
    assert.equal(calls-start,1);ok('stop_'+label)
  }
  assert.throws(()=>resources(Buffer.concat([index,Buffer.from('a')])),/INDEX/)
  for(let id of [old,preview,'https://example.invalid','']) assert.throws(()=>targets(['--after',id],map))
  ok('reject_wrong_stage_and_index')
  for(let row of targets(['--after','11223344-1111-2222-3333-444455556666'],map))assert.equal((await receive(ctx('ok'),...row)).hashes,34)
  assert.equal(calls,dispose);ok('both_targets_dispose')
  console.log('MN_TESTS_OK '+n)
}
test().catch(()=>{console.log('MN_TEST_FAILURE '+n);process.exitCode=1})
