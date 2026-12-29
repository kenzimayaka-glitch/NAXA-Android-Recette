import { readFileSync } from "node:fs";
import { stripTypeScriptTypes } from "node:module";
import assert from "node:assert/strict";
const file=k=>readFileSync(k,"utf8");
const report={};
const clock=performance.now();
process.on("exit",()=>console.log("STEP_COUNT",JSON.stringify(report),Math.round(performance.now()-clock),"ms"));
let area="setup",network=0;
globalThis.fetch=()=>{network++;throw Error("no network")};
function load(path,keys,bind={},append=""){
  const src=file(path).replace(/^import [\s\S]*? from "[^"]+";?[ \t]*$/gm,"").replace(/^export /gm,"");
  let js;try{js=stripTypeScriptTypes(src+"\n"+append)}catch(e){console.log("LOAD_ERROR",keys.split(",")[0]);throw e}
  return Function(...Object.keys(bind),js+"\n return {"+keys+"}")( ...Object.values(bind));
}
const ok=(condition)=>{if(!condition)console.log("STEP_COUNT",area,report[area]||0);assert.ok(condition);report[area]=(report[area]||0)+1};
const eq=(a,b)=>{try{assert.deepEqual(a,b);ok(true)}catch(e){console.log("STEP_COUNT",area,report[area]||0);throw e}};
const time=Date.now(),iso=t=>new Date(time+t).toISOString();
for(const k of ["supabase/functions/discover-jobs/index.ts","supabase/functions/job-harvest-process/harvest-core.ts"])stripTypeScriptTypes(file(k));
const fresh=load("supabase/functions/_shared/job-freshness.ts","resolveEffectivePublicationDate")
const isoCodes=load("lib/countries/africa.ts","getAfricaCountry,resolveAfricaCountryCode")
const entitled=load("lib/talentMarketEntitlements.ts","normalizeTargetCountryCodes,evaluateTalentMarketAction")
let profile="CM",role="TALENT",plan="FREE",signed=true,remote=0;
const tidy=s=>String(s||"").trim(), normalize=s=>tidy(s).toLowerCase();
const record=(cc,i)=>({id:cc+String(i).padStart(4,"0"),title:i===500?"Gestion des stocks":"Opérations",countryCode:cc,
  sourceUrl:"https://example.org/jobs/"+cc+i,companyId:null,isActive:true,location:cc==="CM"?"Douala":"Dakar",contractType:i===500?"CDI":"CDD",remoteMode:"NO",description:"Mission de contrôle",language:"fr",opportunityType:"EMPLOI",createdAt:iso(cc==="CM"?-9000000:-600000),sourcePublishedAt:iso(-360000),applicationReady:false,applicationProfile:{},deadline:null});
const jobs=[...Array.from({length:601},(_,i)=>record("SN",i)),...Array.from({length:501},(_,i)=>record("CM",i)),
  {...record("CM",601),deadline:iso(-1000)},{...record("CM",602),isActive:false},{...record("CM",603),opportunityType:"STAGE"}];
let pages=[];
function dbFor(tables,events={}){
  return {from(table){
    if(!tables[table])throw Error("wrong table");
    let limit=Infinity,off=0,filters=[],patch,insert,upsert,scope,cols,sorts=[];
    const q={
      select(s){cols=s;return q},
      eq(k,v){filters.push(r=>r[k]===v);return q},
      lt(k,v){filters.push(r=>r[k]<v);return q},
      gte(k,v){filters.push(r=>r[k]>=v);return q},
      ilike(k,v){return q.eq(k,v)},
      in(k,l){if(k==="countryCode")scope=l;filters.push(r=>l.includes(r[k]));return q},
      or(s){let t=[...s.matchAll(/updatedAt.lte.([^)]*)/g)].map(m=>m[1]);assert.equal(t.length,2);
        filters.push(r=>r.status==="PENDING"||r.status==="FAILED"&&(r.attempts===0||r.attempts>=3||r.updatedAt<=t[r.attempts-1]));return q},
      order(k,o={}){sorts.push([k,o.ascending===false?-1:1]);return q},
      range(a,b){off=a;limit=b-a+1;return q},
      limit(n){limit=n;return q},
      update(v){patch=v;return q},insert(v){insert=v;return q},upsert(v){upsert=v;return q},
      single(){return q.exec(true)},maybeSingle(){return q.exec(true)},then(a,b){return q.exec(false).then(a,b)},
      async exec(single){
        events.before?.({table,patch,insert,upsert,cols});
        if(events.reject?.({table,patch,insert,upsert}))return {data:null,error:{message:events.message||"statement timeout"}};
        if(table==="Job" && tables.Job===jobs)pages.push([scope?.join(","),off,limit]);
        let a=tables[table].filter(r=>filters.every(f=>f(r)));
        if(sorts.length)a.sort((r,s)=>{for(const [k,d] of sorts){if(r[k]<s[k])return -d;if(r[k]>s[k])return d}return 0});
        a=a.slice(off,off+limit);
        if(patch)for(const r of a)Object.assign(r,patch);
        if(insert){const r={...insert,id:"qa"+tables[table].length};tables[table].push(r);a=[r]}
        if(upsert){let r=tables[table].find(r=>r.jobId===upsert.jobId);if(!r)tables[table].push(upsert);else Object.assign(r,upsert)}
        if(single&&a.length>1)return {data:null,error:{message:"collision"}};
        return {error:null,data:structuredClone(single?a[0]||null:a)};
      }
    };return q
  }};
}
const GET=load("app/api/jobs/route.ts","GET",{...isoCodes,...entitled,...fresh,normalize,
  NextResponse:{json:(body,o={})=>({body,status:o.status||200})},getAuthUser:async()=>signed?{id:"u"}:null,
  enforceApiRateLimit:async()=>null,adminClient:()=>dbFor({User:[{id:"u",authUserId:"u",country:profile,role}],Profile:[],Skill:[],Education:[],Company:[],Experience:[],RecruiterJob:[],Job:jobs,JobHarvestCapture:[]}),
  getActivePlanCode:async()=>plan,normalizeJobLanguage:tidy,computeYearsExperience:()=>0,cleanJobDescription:tidy,cleanJobTitle:tidy,
  cleanCompanyName:tidy,extractCompanyNameFromDescription:()=>null,resolveApplicationContact:()=>({}),
  adaptiveMatch:()=>({matchPercent:12,confidence:1,breakdown:[]}),readRemoteCM:async()=>{remote++;return null}
}).GET;
const get=async(params="",status=200)=>{pages=[];const reply=await GET({url:"https://example.org/api/jobs?"+params});eq(reply.status,status);return reply.body};
area="market";console.log("AREA",area);
eq(jobs.filter(r=>r.isActive).slice(0,600).filter(r=>r.countryCode==="CM").length,0);
for(profile of ["CM","Cameroun","Cameroon"]){
 let m=await get("limit=20&page=26");eq(pages,[["CM",0,500],["CM",500,500]]);eq(m.totalAvailable,501);eq(m.jobs.length,1);
 eq(m.jobs[0].id,"CM0500");eq(m.matchingCount,0);eq(m.jobs[0].applicationReady,false);
}
profile="CM";eq((await get("contractType=UNAVAILABLE")).totalAvailable,0);eq((await get("scope=africa")).totalAvailable,601);
await get("localCountry=SN",409);await get("scope=countries&targetCountryCodes=CM,SN",403);
plan="START";eq((await get("scope=countries&targetCountryCodes=CM,SN")).totalAvailable,1102);
plan="FREE";profile="FR";eq((await get()).totalAvailable,0);eq(pages,[["FR",0,500]]);
for(profile of [null,"","ZZ","unknown"]){
 let r=await get();eq(r.code,"LOCAL_COUNTRY_REQUIRED");eq(pages.length,0);eq(r.jobs.length,0);
 eq((await get("localCountry=CM&remoteCard=af1")).totalAvailable,501);eq(remote,0);
 let m=await get("localCountry=CM&contractType=CDI&city=Douala&q=stocks");
 eq(m.totalAvailable,1);eq(m.jobs[0].id,"CM0500");eq(m.market.userCountryCode,null);eq(m.market.countryCode,"CM");
 eq(m.market.selectedForSearch,true);eq(remote,0);
}
await get("localCountry=ZZ",400);await get("localCountry=CM&localCountry=SN",400);await get("scope=africa&localCountry=CM",400);
role="RECRUITER";await get("localCountry=CM",403);eq((await get()).market.canSelect,false);
signed=false;await get("localCountry=CM",401);signed=true;

area="window";console.log("AREA",area);
let reads=0;
const src={key:"fixture_cm",url:"https://example.org/feed",countries:["CM"],status:"active",captureMode:"rss",enabled:true};
const rows=Array.from({length:7},(_,i)=>({url:src.url+"/"+i,title:"Agent "+i,description:"Description du poste de logistique."}));
const win=load("supabase/functions/discover-jobs/discovery-window.ts","claimDiscovery,finishDiscovery,discoverSlice",{
  parser:{canonical:v=>v},fetchStructuredSource:async()=>{reads++;return [rows[0],...rows]}});
let checkpoint={},activeToken=null,serial=0,allowed=true;
const rpc={async rpc(op,p){
  if(op==="jobly_discovery_take"){
    if(!allowed||activeToken||!p.p_keys.includes(src.key))return {data:[]};
    activeToken="qa"+ ++serial;
    return {data:[{k:src.key,state:checkpoint,cap:6,token:activeToken}]};
  }
  if(activeToken!==p.p_token || !allowed)return {data:false};
  if(p.p_status!=="RETRY")checkpoint=p.p_next;
  activeToken=null;return {data:true}
}};
const take=async()=>win.claimDiscovery(rpc,"CM",[src],1,false);
let [slot]=await take();eq(await take(),[]);
const slice=(slot,end=time+120000)=>win.discoverSlice(src,"CM",slot,end);
const first=await slice(slot);eq(first.items.length,2);eq(await win.finishDiscovery(rpc,"CM",slot),"RETRY");
await assert.rejects(()=>win.finishDiscovery(rpc,"CM",slot,first));ok(true);
const accepted=[];
do{
  const [next]=await take();const out=await slice(next);
  if(!accepted.length)eq(out.items,first.items);
  ok(out.items.length<=2);accepted.push(...out.items.map(i=>i.url));await win.finishDiscovery(rpc,"CM",next,out);
}while(Object.keys(checkpoint).length&&accepted.length<20);
eq(accepted,rows.map(i=>i.url));eq(reads,5);allowed=false;eq(await take(),[]);
await assert.rejects(()=>slice(slot,0),/SOURCE_TIMEOUT/);
await assert.rejects(()=>win.discoverSlice(src,"SN",slot,time+120000),/SOURCE_SCOPE/);
eq(reads,5);
const overlyLarge=load("supabase/functions/discover-jobs/discovery-window.ts","discoverSlice",{parser:{canonical:v=>v},fetchStructuredSource:async()=>Array(257).fill(rows[0])});
await assert.rejects(()=>overlyLarge.discoverSlice(src,"CM",slot,time+120000),/SOURCE_FORMAT/);ok(true)
area="html";console.log("AREA",area);
let status=200,htmlCalls=0;
const htmlSource={...src,key:"fne",captureMode:"http",url:"https://example.org/list"};
const lease={k:"fne",cap:6,state:{},token:"test"};
const fneLoad=load("supabase/functions/discover-jobs/discovery-window.ts","discoverSlice",{
  fetch:async u=>{htmlCalls++;assert.equal(new URL(u).origin,"https://example.org");
    return new Response("synthetic",{status:u===htmlSource.url?200:status})},
  fneLink:(u,kind)=>u.includes(kind==="listing"?"/list":"/jobs/")?u:null,
  robotsPolicy:async()=>true,permitsAudit:()=>true,publicHeaders:{},
  boundedText:async (response,max)=>{ok([160000,240000].includes(max));return response.text()},
  parser:{canonical:u=>u,links:()=>["https://elsewhere.example.org/jobs/wrong","https://example.org/jobs/cm-qa","https://example.org/jobs/cm-2"].map(url=>({url})),
    extractHtmlItem:()=>({title:"Contrôle des stocks",company:"Atelier QA",location:"Douala",
      opportunityType:"EMPLOI",description:"Suivi des opérations de transport et des stocks. ".repeat(4),published:iso(-86400000),deadline:null})}
});
const one=await fneLoad.discoverSlice(htmlSource,"CM",lease,time+90000);
eq(one.items.length,0);eq(one.review.length,1);eq(one.stats.detailPages,1);eq(htmlCalls,2);
eq(one.next.after,"https://example.org/jobs/cm-qa");eq(one.review[0].deadline,null);
status=429;await assert.rejects(()=>fneLoad.discoverSlice(htmlSource,"CM",{...lease,state:one.next},time+90000),/RATE_LIMIT/);eq(htmlCalls,4);
status=410;const removal=await fneLoad.discoverSlice(htmlSource,"CM",{...lease,state:one.next},time+90000);
eq(removal.items.length+removal.review.length,0);eq(removal.stats.skipped,1);eq(htmlCalls,6);
area="queue";console.log("AREA",area);
const worker=load("supabase/functions/job-harvest-process/harvest-core.ts","runHarvestProcessorBatch,persistCaptureState",{
 ...fresh,...load("supabase/functions/job-harvest-process/processor-logic.ts","decodeHtmlEntities,isGenericRecruitmentTitle,mapOpportunityType,normalizeLanguage,normalizeRemoteMode,normalizePipelineCaptureMode,resolveCountryCode,safeHttpUrl,safeInteger,vacancyLocality"),
 ...load("supabase/functions/_shared/application-contact.ts","extractApplicationContact,resolveSourceDisplayModel"),
 ...load("supabase/functions/_shared/application-readiness.ts","resolveApplicationReadiness")
});
const make=i=>({id:"cap"+i,status:"PENDING",attempts:0,updatedAt:iso(-9000),sourceKey:src.key,sourceUrl:"https://example.org/openings/"+i,
  externalId:"req"+i,title:"Responsable logistique",company:"Atelier QA",location:"Douala, Cameroun",
  description:"Gérer les stocks de produits et organiser les opérations de transport pour les agences régionales.",
  payload:{countryCode:"CM",opportunityType:"EMPLOI"},applicationProfile:{},captureMode:"http",publishedAt:iso(-43200000),discoveredAt:iso(-400000),deadline:iso(43200000)});
const tables=(n=1)=>({JobHarvestCapture:Array.from({length:n},(_,i)=>make(i)),Job:[],JobOfferPipeline:[],Company:[]});
const batch=async(b,opt={},options={})=>{const reply=await worker.runHarvestProcessorBatch(dbFor(b,opt),{limit:40,sourceKeys:[src.key],...options});return reply.json()};
let b=tables(6);let log=await batch(b);eq(log.selected,4);eq(log.processed,4);eq(log.created,4);
eq((await batch(b)).processed,2);eq((await batch(b)).selected,0);eq(b.Job.length,6);eq(b.JobOfferPipeline.length,6);
ok(b.Job.every(j=>j.isActive===true&&j.countryCode==="CM"&&!j.applicationReady));
let saved=jobs.splice(0,jobs.length,...b.Job);profile="CM";role="TALENT";let shown=await get("contractType=");eq(shown.totalAvailable,6);ok(shown.jobs.every(j=>!j.applicationReady&&j.source==="discovery"));
jobs.splice(0,jobs.length,...saved);
const before=structuredClone(b.Job[0]);
Object.assign(b.JobHarvestCapture[0],{status:"PENDING",attempts:0});b.Job[0].isActive=false;
eq((await batch(b)).quarantined,1);eq(b.Job[0],{...before,isActive:false});
b.JobHarvestCapture[1].status="PENDING";b.JobHarvestCapture[1].deadline=iso(88000000);
eq((await batch(b)).quarantined,1);eq(b.Job[1].deadline,iso(43200000));
b=tables();let c=b.JobHarvestCapture[0];let err={reject:o=>o.table==="JobOfferPipeline"};
eq((await batch(b,err)).failed,1);eq(c.status,"FAILED");eq(c.attempts,1);eq((await batch(b,err)).selected,0);
c.updatedAt=iso(-901000);eq((await batch(b)).processed,1);eq(c.attempts,2);eq(b.Job.length,1);eq(b.JobOfferPipeline.length,1);
b=tables();c=b.JobHarvestCapture[0];
for(const seconds of [0,905,3605]){
 c.updatedAt=iso(-seconds*1000);
 const delta=await batch(b,err);eq(delta.ok,false);
}
eq(c.attempts,3);eq(c.status,"QUARANTINED");ok(c.lastError.includes("PIPELINE_UPSERT_TIMEOUT"));
eq(b.Job.length,1);eq((await batch(b)).selected,0);
b=tables();c=b.JobHarvestCapture[0];Object.assign(c,{attempts:3,lastError:"PREVIOUS_STAGE",jobId:"protected"});
eq((await batch(b)).quarantined,1);eq(c.lastError,"PREVIOUS_STAGE");eq(c.attempts,3);eq(b.Job.length,0);
const stale=structuredClone(c);c.updatedAt=iso(90000);
await assert.rejects(()=>worker.persistCaptureState(dbFor(b),stale,"FAILED","stale","lease"),/LEASE_LOST/);eq(c.lastError,"PREVIOUS_STAGE");
b=tables();c=b.JobHarvestCapture[0];log=await batch(b,{reject:o=>o.table==="Job"&&!!o.insert,message:"duplicate key violates unique constraint"});
eq(log.quarantined,1);eq(c.attempts,1);ok(c.lastError.includes("JOB_INSERT_CONFLICT"));
b=tables();c=b.JobHarvestCapture[0];c.deadline=iso(-1);eq((await batch(b)).expired,1);eq(b.Job.length,0);
const recap=load("supabase/functions/job-harvest-ingest/recapture.mjs","recaptureDecision");
const done={...make(1),status:"PROCESSED",attempts:1};
eq(recap.recaptureDecision(done,{...done,deadline:iso(9000)}),"review");
eq(recap.recaptureDecision(done,{...done,publishedAt:iso(-1000)}),"review");
eq(recap.recaptureDecision(done,{...done}),"same");
eq(recap.recaptureDecision(done,{...done,externalId:"other"}),"review");
const estimated={...done,applicationProfile:{publicationDateEstimated:true}};
eq(recap.recaptureDecision(estimated,done),"review");
const storeCapture=load("supabase/functions/job-harvest-ingest/recapture.mjs","storeCapture").storeCapture;
const bound=structuredClone(estimated);
eq(await storeCapture(dbFor({JobHarvestCapture:[bound]}),{...estimated,title:"Comptabilité",publishedAt:iso(0),discoveredAt:iso(0)}),"change");
eq(bound.publishedAt,estimated.publishedAt);eq(bound.discoveredAt,estimated.discoveredAt);
area="hybrid";console.log("AREA",area);
const {classify,snapshot,makeCache,receiptProjection}=await import("../../lib/jobly/verified-index.mjs");
const all="DZ AO BJ BW BF BI CV CM CF TD KM CG CD CI DJ EG GQ ER SZ ET GA GM GH GN GW KE LS LR LY MG MW ML MR MU MA MZ NA NE NG RW ST SN SC SL SO ZA SS SD TZ TG TN UG ZM ZW".split(" ");
eq(new Set(all).size,54);
const p={source:"fixture",approval:"approved-test",origin:"https://example.org",path:"/jobs/",markets:all,
  validFrom:iso(-9000000),validTo:iso(90000000),index:true,detail:false,issuer:"AUTHORIZED_FEED",hours:6};
const registries=new Map([[p.source,p]]);
const url=p.origin+"/jobs/cm-qa";
const row={key:"req006",title:"Contrôle des stocks",employer:"Atelier QA",location:"Douala",countryCode:"CM",mode:"LOCAL",
  source:p.source,url,kind:"EMPLOI",status:"OPEN",authentic:true,locationVerified:true,retired:false,
  sourcePublishedAt:null,deadline:null,sourceOpenVerifiedAt:iso(-3600000),openEvidenceId:"proof-qa",openEvidenceUrl:url};
const checkIndex=(v={},policy=p)=>classify({...row,...v},policy,time);
const missing=checkIndex();
eq(missing.visible,true);eq(missing.eligible30,false);eq(missing.card.deadline,null);
eq(missing.card.publicationDateStatus,"NOT_PROVIDED");eq(missing.card.sourcePublishedAt,null);
eq(checkIndex({...row,url:one.review[0].url,sourcePublishedAt:one.review[0].published,originalDateConfirmed:true}).visible,true);
const orig={...row,sourcePublishedAt:iso(-86400000),originalDateConfirmed:true,knownBeforeWindow:false,isOriginal:true};
eq(checkIndex(orig).eligible30,true);eq(checkIndex({...orig,isOriginal:false}).eligible30,false);
eq(checkIndex({...orig,sourcePublishedAt:iso(-31*86400000)}).eligible30,false);
eq(checkIndex({...orig,knownBeforeWindow:true}).eligible30,false);
for(const patch of [{status:"WITHDRAWN"},{status:"CLOSED"},{retired:true},{deadline:iso(0)},{deadline:"bad"},
  {sourceOpenVerifiedAt:iso(-21600000)},{sourceOpenVerifiedAt:iso(1000)},{sourcePublishedAt:iso(500)},
  {status:"UNKNOWN"},{openEvidenceId:null},{openEvidenceUrl:"https://example.org/"},{employer:""},{location:""},
  {countryCode:null},{locationVerified:false},{mode:"REMOTE"},{mode:"REMOTE",remoteMarkets:["SN"]},
  {source:"inactive"},{url:"https://example.org/jobs/"},{url:"https://other.example.org/jobs/x"},
  {kind:"STAGE"},{authentic:false},{sourcePublishedAt:"2026-02-30T00:00:00Z",originalDateConfirmed:true}])
  eq(checkIndex(patch).visible,false);
for(const policy of [{approval:null},{index:false},{markets:["SN"]},{validTo:iso(0)},{hours:25},{hours:0}])
  eq(checkIndex({},{...p,...policy}).visible,false);
eq(checkIndex({sourceOpenVerifiedAt:iso(-86400000)},{...p,validFrom:iso(-3*86400000),issuer:"EMPLOYER",hours:48}).visible,true);
const rich=Array.from({length:307},(_,i)=>({...row,key:"archive-"+i,retired:true,openEvidenceId:null}));
eq(snapshot(rich,registries,time).values.length,0);
const pilot=rich.map((r,i)=>({...r,retired:false,openEvidenceId:"proof-"+i,url:url+i,openEvidenceUrl:url+i}));
const available=snapshot(pilot,registries,time);eq(available.values.length,307);eq(available.continentalNew,0);
eq(snapshot(pilot,registries,time+6*3600000).values.length,0);
eq(snapshot([orig,orig,{...orig,status:"WITHDRAWN"}],registries,time).values.length,0);
eq(snapshot([orig,{...orig,knownBeforeWindow:true}],registries,time).continentalNew,0);
eq(snapshot([orig,{...orig,sourcePublishedAt:iso(-32*86400000)}],registries,time).continentalNew,0);
const global=all.map(countryCode=>({...orig,countryCode,location:"Télétravail",mode:"REMOTE",remoteMarkets:all}));
const wide=snapshot([...global,...global],registries,time);
eq(wide.values.length,54);eq(wide.continentalNew,1);
const mem=makeCache(2);let accesses=0;
const read=()=>{accesses++;return "Court texte autorisé de test"};
eq(mem.detail(orig,p,time,read),null);eq(accesses,0);
const contract={...p,detail:true,cacheSeconds:5,maxChars:60};
ok(mem.detail(orig,contract,time,read));ok(mem.detail(orig,contract,time+1000,read));eq(accesses,1);
ok(mem.detail(orig,contract,time+5000,read));eq(accesses,2);
eq(mem.detail({...orig,status:"CLOSED"},contract,time+6000,read),null);eq(mem.size(),0);
eq(mem.detail(orig,{...contract,maxChars:3},time,read),null);eq(mem.size(),0);
ok(mem.detail(orig,contract,time,read));eq(mem.detail(orig,{...contract,index:false},time,read),null);eq(mem.size(),0);
ok(mem.detail(orig,{...contract,cacheSeconds:0},time,read));eq(mem.size(),0);
for(const key of ["a","b","c"])ok(mem.detail({...orig,key},contract,time,read));
eq(mem.size(),2);mem.purge(time+5000);eq(mem.size(),0);
ok(!("description" in missing.card)&&!("cv" in missing.card)&&!("email" in missing.card));

const receipt={id:"receipt",jobKey:orig.key,status:"RECEIVED",receivedAt:iso(-1500)};
const received={...receipt,owner:"test",cv:"fixture",description:"test-only"};
eq(receiptProjection(received,"test"),receipt);eq(receiptProjection(received,"other"),null);
eq(receiptProjection({...received,status:"REDIRECTED"},"test"),null);
eq(network,0);
console.log("JOBLY_CHECK",JSON.stringify(report),"network=0");
