import assert from 'node:assert/strict'
import {quoteWideMeet as quote} from './packages/widemeet-domain/pricing.mjs'
import {execFileSync} from 'node:child_process'
import {readFileSync} from 'node:fs'
assert.equal(process.env.GITHUB_REPOSITORY,'kenzimayaka-glitch/NAXA')
assert.ok(process.env.PGHOST.startsWith('/')||process.env.PGHOST==='localhost')
function sql(q){return execFileSync('psql',['-XAtq','-v','ON_ERROR_STOP=1'],{input:q,encoding:'utf8',stdio:['pipe','pipe','pipe']}).trim()}
sql('create role anon;create role authenticated;create role service_role;'+readFileSync('origin.sql','utf8'))
assert.equal(sql("select wm_quote('enterprise','premium','month',50)"),'10000')
const delta=readFileSync('docs/widemeet/hosted-migrations/widemeet_monthly_premium_20261229.sql','utf8')
sql('begin;'+delta+'commit;')
assert.throws(()=>sql('begin;'+delta+'commit;'))
assert.equal(sql("select has_function_privilege('anon','public.wm_quote(text,text,text,integer)','execute'),has_function_privilege('authenticated','public.wm_quote(text,text,text,integer)','execute'),has_function_privilege('service_role','public.wm_quote(text,text,text,integer)','execute')"),'f|f|t')
const cases=[]
for(let n=1;n<=101;n++){
 for(let plan of ['access','premium'])for(let period of ['monthly','annual']){
  let cap=plan==='access'?20:50
  const got=quote({kind:'enterprise',plan,capacity:n,period})
  if(n>cap){assert.equal(got.amountFcfa,null);assert.equal(got.status,cap===20?'upgrade_required':'manual_quote_required');if(cap===50)assert.equal(got.monthlyCeilingFcfa,20000)}
  else {assert.equal(got.capacityLimit,cap);assert.equal(got.amountFcfa,period==='annual'?(cap===20?50000:100000):(cap===20?5000:20000))}
  cases.push(["enterprise",plan,period==='monthly'?'month':'year',n<=cap?cap:n,got.amountFcfa])
 }
 const got=quote({kind:'individual',period:'pass',capacity:n})
 assert.equal(got.amountFcfa,n<=20?1000:n<=50?3000:n<=100?5000:null)
 cases.push(["individual","pass","once",got.capacityLimit??n,got.amountFcfa])
}
const result=sql('select count(*),count(*) filter(where wm_quote(k,o,p,c) is distinct from expected) from (values '+cases.map(([k,o,p,c,v])=>"('"+k+"','"+o+"','"+p+"',"+c+","+(v??'null')+")").join(',')+') v(k,o,p,c,expected)')
assert.equal(result,'505|0')
console.log('WM_QUOTES_OK 505 ACCESS 5000 PREMIUM 20000 YEARS 50000 100000 ACL_OK DRIFT_REFUSED')
