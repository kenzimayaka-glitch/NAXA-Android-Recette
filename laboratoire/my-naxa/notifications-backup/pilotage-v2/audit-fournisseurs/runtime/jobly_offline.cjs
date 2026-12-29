// Banc hors ligne. Exécuter sur les deux fichiers épinglés, par entrée standard JSON.
// Node 24 --experimental-vm-modules --no-warnings, sans variables d'environnement métier.
const assert = require('node:assert/strict')
const vm = require('node:vm')
const {stripTypeScriptTypes} = require('node:module')
const {createHash, timingSafeEqual} = require('node:crypto')
const input = JSON.parse(require('node:fs').readFileSync(0,'utf8'))
const src = input['lib/jobly-fcm-wif.ts']
const route = input['app/api/cron/jobly-notifications/validate/route.ts']
const hash = data => createHash('sha256').update(data).digest('hex')
const val = name => src.match(new RegExp('const '+name+' = "([^"]+)"'))[1]
const team = val('team'), project = val('project')
const env = {VERCEL:'1', VERCEL_ENV:'production', VERCEL_TARGET_ENV:'production',
 VERCEL_PROJECT_ID:val('projectId'), VERCEL_PROJECT_NAME:project,
 VERCEL_DEPLOYMENT_ID:'dpl_offlineFixture', JOBLY_FCM_AUTH_MODE:'vercel-wif',
 JOBLY_FCM_WIF_PROJECT_ID:'jobly-276db',JOBLY_FCM_WIF_PROJECT_NUMBER:'158734275847',
 JOBLY_NOTIFICATIONS_ENABLED:'false',JOBLY_FCM_VALIDATION_SECRET:'offline_'.repeat(5)}
const now=Math.floor(Date.now()/1000)
const encode=x=>Buffer.from(JSON.stringify(x)).toString('base64url')
function fixture(change) {
 const claims={iss:'https://oidc.vercel.com/'+team,aud:'https://vercel.com/'+team,
  owner_id:val('teamId'),owner:team,project_id:val('projectId'),project,
  deployment_id:env.VERCEL_DEPLOYMENT_ID,environment:'production',
  sub:'owner:'+team+':project:'+project+':environment:production',
  iat:now-1,nbf:now-1,exp:now+120,...change}
 return encode({alg:'RS256',kid:'not-a-key'})+'.'+encode(claims)+'.invalid'
}
const seen=[], records=[]
let simulate='ok'
const send = async (url,opts)=>{
 const b=JSON.parse(opts.body)
 const reply = x=>({ok:true,json:async()=>x})
 if(url==='https://sts.googleapis.com/v1/token'){
  seen.push('sts')
  assert.equal(b.audience,'//iam.googleapis.com/projects/158734275847/locations/global/workloadIdentityPools/jobly-fcm-prod/providers/vercel-jobly')
  assert.equal(b.scope,'https://www.googleapis.com/auth/iam')
  if(simulate==='deny')return {ok:false}
  return reply({access_token:'offline-sts', token_type:'Bearer',issued_token_type:b.requestedTokenType,expires_in:300})
 }
 if(url==='https://iamcredentials.googleapis.com/v1/projects/-/serviceAccounts/jobly-fcm-sender@jobly-276db.iam.gserviceaccount.com:generateAccessToken'){
  seen.push('iam')
  assert.deepEqual(b,{scope:['https://www.googleapis.com/auth/firebase.messaging'],lifetime:'600s'})
  return reply({accessToken:'offline-fcm',expireTime:new Date(Date.now()+600000).toISOString()})
 }
 if(url==='https://fcm.googleapis.com/v1/projects/jobly-276db/messages:send'){
  seen.push('validate_only')
  assert.equal(b.validate_only,true)
  assert.deepEqual(Object.keys(b.message).sort(),['data','topic'])
  assert.equal(b.message.topic,'jobly-ci-offline')
  assert.deepEqual(b.message.data,{probe:'validation'})
  return reply({name:simulate==='other'?'projects/foreign/messages/fake':'projects/jobly-276db/messages/fake'})
 }
 seen.push('forbidden')
 throw Error('network not allowed')
}
async function run(){
 const ctx=vm.createContext({process:{env},Buffer, URL,Response,AbortSignal,crypto:{randomUUID:()=> 'offline'},fetch:send},
                            {codeGeneration:{strings:false,wasm:false}})
 const mod=s=>new vm.SourceTextModule(stripTypeScriptTypes(s),{context:ctx})
 const m=mod(src), r=mod(route)
 const cryptoShim=new vm.SyntheticModule(['timingSafeEqual'],function(){this.setExport('timingSafeEqual',timingSafeEqual)},{context:ctx})
 await r.link(key=>{
  if(key==='node:crypto')return cryptoShim
  if(key==='../../../../../lib/jobly-fcm-wif')return m
  throw Error('unexpected dependency')
 })
 await r.evaluate()
 const full='sts,iam,validate_only'
 const check=async (name,status,trace='',claims={},query='')=>{
  seen.length=0
  const headers=new Headers({authorization:'Bearer '+env.JOBLY_FCM_VALIDATION_SECRET,'x-vercel-oidc-token':fixture(claims)})
  const result=await r.namespace.POST(new Request('https://example.invalid/validate'+query,{method:'POST',headers}))
  assert.equal(result.status,status,name)
  assert.equal(await result.text(),'')
  assert.equal(seen.join(','),trace,name)
  records.push({name,status,stub_calls:seen.length})
 }
 await check('no_window',404)
 env.JOBLY_FCM_VALIDATION_STARTED_AT=new Date(Date.now()-3601000).toISOString()
 await check('expired_window',404)
 env.JOBLY_FCM_VALIDATION_STARTED_AT=new Date().toISOString()
 await check('unexpected_query',400,'',{},'?fixture=1')
 await check('github_ci',503,'',{iss:'https://token.actions.githubusercontent.com'})
 await check('preview',503,'',{environment:'preview'})
 await check('other_deploy',503,'',{deployment_id:'dpl_fixtureB'})
 await check('other_project',503,'',{project_id:'prj_fixtureB'})
 await check('other_owner',503,'',{owner_id:'team_fixtureB'})
 await check('expired_identity',503,'',{exp:now-2})
 env.JOBLY_NOTIFICATIONS_ENABLED='true'
 await check('broadcast_mode_not_permitted',503)
 env.JOBLY_NOTIFICATIONS_ENABLED='false'
 env.JOBLY_FCM_WIF_PROJECT_ID='fixture-other'
 await check('other_google_host',503)
 env.JOBLY_FCM_WIF_PROJECT_ID='jobly-276db'
 simulate='deny'
 await check('simulated_sts_rejection',503,'sts')
 simulate='other'
 await check('simulated_receipt_mismatch',503,full)
 simulate='ok'
 await check('simulated_validate_only',204,full)
 console.log(JSON.stringify({node:process.version,source_sha256:hash(src),route_sha256:hash(route),
   verified:records.length,records,provider:'memory stub only',real_network:false,real_oidc:false}))
}
run().catch(e=>{console.error(e.name,e.message.slice(0,80));process.exitCode=1})
