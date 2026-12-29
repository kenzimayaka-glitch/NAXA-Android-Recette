import {createHash} from "node:crypto";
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

const fresh=load("supabase/functions/_shared/job-freshness.ts","resolveEffectivePublicationDate")
const isoCodes=load("lib/countries/africa.ts","getAfricaCountry,resolveAfricaCountryCode")
const entitled=load("lib/talentMarketEntitlements.ts","normalizeTargetCountryCodes,evaluateTalentMarketAction")
let profile="CM",role="TALENT",plan="FREE",signed=true;
const tidy=s=>String(s||"").trim(), normalize=s=>tidy(s).toLowerCase();
const record=(cc,i)=>({id:cc+String(i).padStart(4,"0"),title:i===500?"Gestion des stocks":"Opérations",countryCode:cc,
  sourceUrl:"https://example.org/jobs/"+cc+i,companyId:null,isActive:true,location:cc==="CM"?"Douala":"Dakar",contractType:i===500?"CDI":"CDD",remoteMode:"NO",description:"Mission de contrôle",language:"fr",opportunityType:"EMPLOI",createdAt:iso(cc==="CM"?-9000000:-600000),sourcePublishedAt:iso(-360000),applicationReady:false,applicationProfile:{},deadline:null});
let pages=[];
function dbFor(tables,events={}){
  return {from(table){
    if(!tables[table])throw Error("wrong table");
    let limit=Infinity,off=0,filters=[],patch,insert,upsert,scope,cols,sorts=[];
    const q={
      select(s){cols=s;return q},
      eq(k,v){filters.push(r=>r[k]===v);return q},
      gt(k,v){filters.push(r=>r[k]>v);return q},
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

area="v2";
const clean=load("lib/jobContent.ts","cleanCompanyName,cleanJobDescription,cleanJobTitle,extractCompanyNameFromDescription,parseJobDetailSections")
const identity=load("lib/jobNormalizer.ts","normalizeJobIdentity,normalizeJobContent",{
 ...clean,...load("lib/semanticFieldValidator.ts","validateSemanticField")
});
const contact=load("lib/applicationEngine.ts","resolveApplicationContact",{
 ...identity,...load("lib/applicationSubject.ts","extractApplicationEmail,extractApplicationSubject")
});
const listing={...record("CM",99),id:"local-test",title:"Gestionnaire de stocks",source:"Banc CM",
  companyId:"org",company:{name:"Atelier Logistique",logoUrl:null,website:null},sourcePublishedAt:null,
  description:"Organiser les flux de marchandises et les inventaires à Douala.",
  normalizedContent:{title:"Gestionnaire de stocks",company:"Atelier Logistique",
    description:["Organiser les flux de marchandises et les inventaires à Douala."],
    missions:["Contrôler les entrées en magasin.","Tenir le registre des sorties."],
    profile:["Maîtrise des outils de gestion de stock."],benefits:["Transport assuré."]},
  applicationProfile:{applicationAvailability:"SOURCE_ONLY",applicationUrl:"https://example.org/jobs/"}};
const jobs=[listing];
const user={id:"actor",authUserId:"qa",country:null,role:"TALENT",cvOriginalStoragePath:"qa/"+"a".repeat(36)+".pdf",
 cvOriginalFileName:"Dossier-test.pdf",cvOriginalUploadedAt:iso(-88000)};
const owned=["north","south"].map((id,i)=>({id,countryCode:"CM",status:"published",createdAt:iso(-940000-i*12000),
 title:i?"Agent de quai":"Manutentionnaire",contract:"CDI",companyName:"Atelier Logistique",location:"Douala",
 description:"Préparer les expéditions et les bordereaux de livraison.",applicationReady:true,
 recruiterUserId:"company",updatedAt:iso(-760000),applicationProfile:{channel:"JOBLY",adapterKey:"JOBLY_ATS_CV_ONLY"}}));
const tables={User:[user],Profile:[],Experience:[],Skill:[],Education:[],Job:jobs,RecruiterJob:owned,
 JobHarvestCapture:[{jobId:listing.id,discoveredAt:iso(-43200000)}],Company:[{id:"org",...listing.company}],Application:[],jobly_direct_receipts:[]};
const db=dbFor(tables,{before:({patch,insert,upsert})=>{if(patch||insert||upsert)throw Error("unexpected write")}});
const deps={...isoCodes,...entitled,...fresh,...clean,...identity,...contact,normalize,
 NextResponse:{json:(body,o={})=>({body,status:o.status||200})},getAuthUser:async()=>({id:"qa"}),
 adminClient:()=>db,ensureUser:async()=>user,enforceApiRateLimit:async()=>null,
 getActivePlanCode:async()=>"START",...load('lib/jobLanguage.ts','normalizeJobLanguage'),computeYearsExperience:()=>0,
 adaptiveMatch:()=>({matchPercent:28,confidence:1,breakdown:[]}),readRemoteCM:async()=>{throw Error("partner")},
 checkBulkApplicationLimit:async()=>({allowed:true,limit:3}),checkWeeklyApplicationQuota:async()=>({allowed:true,used:0,limit:5}),
 getEntitlements:()=>({applicationsPerWeek:5,bulkApplicationLimit:3}),isTestUnlimited:()=>false,newId:()=>"fixture",
 process:{env:{}}};

const {readMarkets,routeKey}=load("lib/joblyPublisherFeed.ts","readMarkets,routeKey",{createHash});
const {readRemoteCM}=load("lib/joblyRemoteCM.ts","readRemoteCM",{createHash});
let ran=0;
const href="https://remowork.life/jobs/402031/test";
const sample={key:routeKey(href),sourceUrl:href,title:"Transport de marchandises",description:"é".repeat(370),
  eligible:["CM"],expires_at:iso(1200000),listedAt:iso(-890000)};
let feed=[sample,{...sample}, {...sample,key:"other",eligible:["GH"]}];
db.rpc=async(name,args)=>{eq(name,"jobly_publisher_market");eq(args.code,"CM");ran++;return {data:feed}};
const until=iso(600000);
tables.JoblyRemotePilotCM=[{id:1,until_at:until,state:"READY",item:{sourcePlatform:"Himalayas",countryCode:"CM",
   validUntil:until,deadline:iso(840000),applicationReady:false,eligibleCodes:["CM"],sourceUrl:"https://himalayas.app/companies/example/jobs/test"}}];
const {mayPresent,grants,shelf}=load("lib/joblyReadPolicy.ts","mayPresent,grants,shelf");
const bind={...deps,readMarkets,readRemoteCM,mayPresent};
const old=load(process.argv[2],"GET",bind).GET;
const corrected=load("app/api/jobs/route.ts","GET",bind).GET;
const detail=load("app/api/jobs/[id]/route.ts","GET",bind).GET;
const endpoint=async(handler,params)=>handler({url:"https://example.org/api/jobs?"+params});
const read=async(handler,params)=>{const r=await endpoint(handler,params);eq(r.status,200);return r.body}
const android="page=1&limit=20", web="limit=200&page=1&scope=local&targetCountryCodes=";
const ids=data=>data.jobs.map(x=>x.id);
const desk=file("apps/android/app/src/main/java/com/jobly/android/Desk.kt");
const view=file("components/JoblyOfferFeed.tsx");
const list=load("lib/countries/africa.ts","AFRICA_COUNTRIES");
const helper=view.slice(view.indexOf("function localParams("),view.indexOf("function validFeedCount("));
const {localParams,verifyLocal}=Function("AFRICA_COUNTRIES",stripTypeScriptTypes(helper)+";return {localParams,verifyLocal}")(list.AFRICA_COUNTRIES);
const cap=localParams("local",""),choice=localParams("local","CM");
eq(list.AFRICA_COUNTRIES.length,54);eq(cap,"&marketProtocol=local-v2");eq(choice,cap+"&localCountry=CM");
eq(localParams("africa","CM"),"");eq(localParams("countries","CM"),"");
assert.throws(()=>localParams("local","XX"));
ok(desk.includes('"&marketProtocol=local-v2"'));ok(desk.includes('data.optString("marketProtocol")!="local-v2"'));
ok(view.includes('onChange={event=>'));eq(view.split("localParams(marketScope,localChoice)").length,3);
eq(view.split("verifyLocal(marketScope,localChoice").length,3);
ok(!view.includes('market.countryName || "Cameroun"'));ok(!view.includes('countryCode: "CM", countryName: "Cameroun"'));
for(const q of [android,web]){
 user.country=null;
 const legacy=await endpoint(corrected,q);
 eq(legacy.status,409);eq(legacy.body.code,"MARKET_CLIENT_UPGRADE");eq(legacy.body.jobs,undefined);
 eq((await endpoint(corrected,q+"&localCountry=CM")).status,409);
 const sel=await read(corrected,q+cap);
 eq(sel.market.selectionRequired,true);eq(sel.market.countryCode,null);eq(sel.jobs,[]);verifyLocal("local","",sel);
 assert.throws(()=>verifyLocal("local","",{...sel,jobs:[listing]}));
 assert.throws(()=>verifyLocal("local","",{...sel,marketProtocol:undefined}));
 eq((await endpoint(corrected,q+cap+cap)).status,400);
 eq((await endpoint(corrected,q+cap+"&localCountry=QQ")).status,400);
 user.country="CM";const known=await read(corrected,q);
 eq(known.market.countryCode,"CM");eq(known.totalAvailable,2);
 eq(ids(known).sort(),["north","south"]);
 const aware=await read(corrected,q+cap);
 eq(ids(known),ids(aware));verifyLocal("local","",aware);
 eq((await endpoint(corrected,q+cap+"&localCountry=SN")).status,409)
}
const ask=id=>detail({url:"https://example.org/api/jobs/"+id+"?source=discovery"},{params:Promise.resolve({id})});
const denied=load("app/api/jobs/route.ts","GET",{...bind,getAuthUser:async()=>null}).GET;
eq((await endpoint(denied,android+choice)).status,401);
user.country=null;user.role="RECRUITER";eq((await endpoint(corrected,android+choice)).status,403);user.role="TALENT";
area="rights";
const permit=(x,mode="FULL")=>({source:x.sourceKey,id:x.id,url:x.sourceUrl,country:"CM",mode,open:true,
proof:"SYNTHETIC ONLY",attribution:"Example",checked:time-1000,validUntil:time+600000,until:time+600000});
for(const sourceKey of ["emplois_cameroun","jobinfocamer","africarrieres"]){
 listing.sourceKey=sourceKey;
 eq((await ask(listing.id)).status,404);
 const cleanList=await read(corrected,android+choice);
 eq(cleanList.totalAvailable,2);
 ok(!JSON.stringify(cleanList).includes("local-test"));
}
listing.sourceKey="publisher_fixture";
grants.set(listing.id,permit(listing,"FACTS"));
eq((await ask(listing.id)).status,404);
eq((await read(corrected,android+choice)).totalAvailable,2);
grants.set(listing.id,permit(listing));const open=await ask(listing.id);
eq(open.status,200);eq(open.body.job.sourceKey,undefined);
eq(open.body.job.applicationReady,false);eq(open.body.job.deadline,null);
for(const patch of [{country:"SN"},{url:"https://example.org/jobs/other"},{source:"wrong"},{until:time-1},{validUntil:time-2},{open:false},{proof:""}]){
 grants.set(listing.id,{...permit(listing),...patch});
 eq((await ask(listing.id)).status,404);
 eq((await read(corrected,android+choice)).totalAvailable,2);
}
area="paging";
grants.set(listing.id,permit(listing));
for(let i=0;i<21;i++){
 const r={...record("CM",i+1),sourceKey:"publisher_fixture",title:"Essai "+i};
 jobs.push(r);grants.set(r.id,permit(r));
}
const wrong={...record("SN",120),sourceKey:"publisher_fixture"};jobs.push(wrong);
grants.set(wrong.id,{...permit(wrong),country:"SN"});
const result=await read(corrected,android+choice),p2=await read(corrected,"page=2&limit=20"+choice);
eq(result.totalAvailable,24);eq(result.count,20);eq(p2.count,4);eq(new Set([...ids(result),...ids(p2)]).size,24);
verifyLocal("local","CM",result);verifyLocal("local","CM",p2);
assert.throws(()=>verifyLocal("local","SN",result));
assert.throws(()=>verifyLocal("local","CM",{...p2,jobs:[wrong]}));
const simple=await read(corrected,web+choice);
verifyLocal("local","CM",simple);eq(simple.totalAvailable,24);eq(simple.market.selectedForSearch,true);
eq(user.country,null);eq((await read(corrected,android+choice+"&remoteCard=af2")).partnerOffers,undefined);
user.country="CM";const supported=await read(corrected,android+cap+"&remoteCard=af2");
eq(supported.partnerOffers[0].description.length,300);eq(supported.remoteCM.sourcePlatform,"Himalayas");
eq(supported.totalAvailable,24);
for(const q of [web,android]){
 const original=await read(old,q);const after=await read(corrected,q);
 eq(ids(original),ids(after));eq(after.totalAvailable,24);
}
area="hybrid";
let instant=time;
const minimal={id:"demo",sourceKey:"publisher_fixture",countryCode:"CM",sourceUrl:"https://publisher.example/jobs/7",
 title:"Synthétique",employer:"Exemple",place:"Douala",kind:"LOCAL",published:null,deadline:null,open:true,
 description:"NOT_AUTHORIZED",phone:"NOT_AUTHORIZED",score:95,applicationReady:true};
const rules=new Map(),cache=shelf(rules,()=>instant);const admit=(x,more={})=>rules.set(x.id,{...permit(x,"FACTS"),...more});
eq(cache.put(minimal,1000),false);admit(minimal);eq(cache.put(minimal,1000),true);
eq(cache.lookup("demo","SN"),null);
const fact=cache.lookup("demo","CM");eq(fact.applicationReady,false);eq(fact.action,"OPEN_SOURCE");eq(fact.attribution,"Example");
eq(fact.deadline,null);eq(fact.publishedAt,null);eq(fact.sourceUrl,minimal.sourceUrl);
ok(!JSON.stringify(fact).includes("NOT_AUTHORIZED"));eq(fact.score,undefined);
const dup={...minimal,id:"duplicate"};admit(dup);eq(cache.put(dup,1000),false);
instant+=1000;eq(cache.lookup("demo","CM"),null);eq(cache.purge(),0);
eq(cache.put(minimal,1000),true);rules.delete(minimal.id);eq(cache.lookup("demo","CM"),null);
for(const p of [{deadline:instant},{published:instant+100},{kind:"REMOTE",eligible:["WORLD"]},{employer:""},{title:""}]){
 const x={...minimal,...p};admit(x);eq(cache.put(x,2000),false);
}
const remote={...minimal,kind:"REMOTE",eligible:["CM"]};admit(remote);eq(cache.put(remote,3000),true);
eq(cache.lookup(remote.id,"CM").locationKind,"REMOTE");
instant--;eq(cache.lookup(remote.id,"CM"),null);instant+=2;
eq(cache.put(remote,1000),true);cache.withdraw(remote.id);eq(cache.lookup(remote.id,"CM"),null);eq(cache.put(remote,1000),false);
eq(network,0);
console.log("JOBLY_CHECK",JSON.stringify(report),"v2=choice legacy=blocked known=same-ids rights=deny-default zero-fetch");
