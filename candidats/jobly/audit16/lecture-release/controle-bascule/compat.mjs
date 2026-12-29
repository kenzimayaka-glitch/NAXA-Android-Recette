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
let profile="CM",role="TALENT",plan="FREE",signed=true,remote=0;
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

area="compare";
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
const bind={...deps,readMarkets,readRemoteCM};
const old=load(process.argv[2],"GET",bind).GET;
const corrected=load("app/api/jobs/route.ts","GET",bind).GET;
const detail=load("app/api/jobs/[id]/route.ts","GET",bind).GET;
const endpoint=async(handler,params)=>handler({url:"https://example.org/api/jobs?"+params});
const read=async(handler,params)=>{const r=await endpoint(handler,params);eq(r.status,200);return r.body}
const android="page=1&limit=20", web="limit=200&page=1&scope=local&targetCountryCodes=";
const ids=data=>data.jobs.map(x=>x.id);
const local=android+"&localCountry=CM";
for(let i=0;i<600;i++)jobs.push({...record("SN",i+1),title:"Comparateur "+i,createdAt:iso(-20000-i)});
for(let i=0;i<21;i++)jobs.push({...record("CM",i+1),title:"Offre locale "+i,createdAt:iso(-200000-i)});
jobs.push({...record("CM",82),isActive:false},{...record("CM",84),deadline:iso(-1000)});
const noSession=load("app/api/jobs/route.ts","GET",{...bind,getAuthUser:async()=>null}).GET;
eq((await endpoint(noSession,local)).status,401);
for(const query of [android,web]){
 user.country=null;
 const oldList=await read(old,query);
 const current=await read(corrected,query);
 ok(oldList.jobs.some(j=>j.countryCode==="SN"));
 eq(current.jobs,[]);eq(current.market.selectionRequired,true);eq(current.market.canSelect,true);
 eq(current.totalAvailable,0);
 console.log("AREA",query===android?"legacy15":"web","old="+oldList.totalAvailable,"new="+current.totalAvailable,"selectionRequired=true");
 user.country="CM";
 const recognized=await read(old,query),fixed=await read(corrected,query);
 eq(ids(recognized),ids(fixed));eq(fixed.totalAvailable,24);eq(fixed.market.countryCode,"CM");
 ok(fixed.jobs.every(j=>j.countryCode==="CM"));
}
area="selection";
user.country=null;
const first=await read(corrected,local),next=await read(corrected,local.replace("page=1","page=2"));
eq(first.totalAvailable,24);eq(first.count,20);eq(next.count,4);eq(next.hasMore,false);
eq(new Set([...ids(first),...ids(next)]).size,24);
eq(first.partnerOffers,undefined);eq(next.remoteCM,undefined);
const rows=[...first.jobs,...next.jobs];
ok(rows.every(j=>j.countryCode==="CM"));
eq(rows.find(x=>x.id==="local-test").applicationReady,false);
eq(rows.find(x=>x.id==="north").applicationReady,true);
ok(rows.some(x=>x.id==="local-test" && x.description && x.normalizedContent));
const form=await detail({url:"https://example.org/api/jobs/local-test?source=discovery"},{params:Promise.resolve({id:"local-test"})});
eq(form.status,200);eq(form.body.job.applicationReady,false);eq(form.body.job.deadline,null);
eq((await endpoint(corrected,local+"&localCountry=CM")).status,400);
eq((await endpoint(corrected,android+"&localCountry=XX")).status,400);
user.role="RECRUITER";eq((await endpoint(corrected,local)).status,403);user.role="TALENT";
user.country="SN";eq((await endpoint(corrected,local)).status,409);
area="cards";
user.country="CM";
const a=await read(old,android+"&remoteCard=af2"),b=await read(corrected,android+"&remoteCard=af2");
eq(ids(a),ids(b));eq(a.remoteCM,b.remoteCM);eq(b.remoteCM.sourcePlatform,"Himalayas");eq(b.partnerOffers[0].sourcePlatform,"RemoWork");
eq(a.partnerOffers[0].sourceUrl,b.partnerOffers[0].sourceUrl);eq(b.partnerOffers[0].description.length,300);
eq((await read(corrected,"page=2&limit=20&remoteCard=af2")).partnerOffers,undefined);
eq(network,0);
console.log("JOBLY_CHECK",JSON.stringify(report),"recognized=same-ids","unknown=selection-required","local=20+4","no-network");