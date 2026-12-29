import { readFileSync, writeFileSync } from "node:fs";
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

area="contract";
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
let calls=[],documents=0;
const db={...dbFor(tables),storage:{getBucket:async()=>({data:{public:false}}),from:bucket=>({
  async download(path){eq(bucket,"talent-cvs");eq(path,user.cvOriginalStoragePath);documents++;
    return {data:new Blob(["%PDF-TEST-NO-DOCUMENT"])}}
})},rpc:async(name,x)=>{
  eq(name,"jobly_android_offer");eq(x.actor,"actor");eq(x.operation,"apply");
  calls.push(x.offer_id);const id="test-"+x.offer_id;
  tables.Application.push({id,userId:x.actor,recruiterJobId:x.offer_id,submittedAt:iso(0)});
  tables.jobly_direct_receipts.push({application:id,candidate_account:x.actor,recruiter:"company",sent_at:iso(0)});
  return {data:{state:"RECEIVED",reference:id,submittedAt:iso(0)}}
}};
const deps={...isoCodes,...entitled,...fresh,...clean,...identity,...contact,normalize,
 NextResponse:{json:(body,o={})=>({body,status:o.status||200})},getAuthUser:async()=>({id:"qa"}),
 adminClient:()=>db,ensureUser:async()=>user,enforceApiRateLimit:async()=>null,
 getActivePlanCode:async()=>"START",normalizeJobLanguage:tidy,computeYearsExperience:()=>0,
 adaptiveMatch:()=>({matchPercent:28,confidence:1,breakdown:[]}),readRemoteCM:async()=>{throw Error("partner")},
 checkBulkApplicationLimit:async()=>({allowed:true,limit:3}),checkWeeklyApplicationQuota:async()=>({allowed:true,used:0,limit:5}),
 getEntitlements:()=>({applicationsPerWeek:5,bulkApplicationLimit:3}),isTestUnlimited:()=>false,newId:()=>"fixture",
 process:{env:{JOBLY_ANDROID_OFFER_QA:"enabled",NEXT_PUBLIC_SUPABASE_URL:"https://ofqqrryamslxoqkklraw.supabase.co"}}};
const list=load("app/api/jobs/route.ts","GET",deps);
const details=load("app/api/jobs/[id]/route.ts","GET,POST",deps);
const quota=load("app/api/applications/bulk-check/route.ts","POST",deps);
const argsFor=id=>({params:Promise.resolve({id})});
const path="/jobs?page=1&limit=20&localCountry=CM&marketProtocol=local-v2";
const res=await list.GET({url:"https://example.org/api"+path});eq(res.status,200);eq(res.body.totalAvailable,3);
eq(res.body.marketProtocol,"local-v2");
eq((await list.GET({url:"https://example.org/api"+path.split("&marketProtocol")[0]})).status,409);
eq((await list.GET({url:"https://example.org/api"+path+"&marketProtocol=local-v2"})).status,400);
eq((await list.GET({url:"https://example.org/api"+path.replace("local-v2","other")})).status,400);
const output={[path]:res.body};
for(const row of res.body.jobs){
 const url="/jobs/"+row.id+"?source="+row.source;
 const r=await details.GET({url:"https://example.org/api"+url},argsFor(row.id));
 eq(r.status,200);eq(r.body.job.id,row.id);eq(r.body.source,row.source);eq(row.applicationReady,r.body.job.applicationReady);
 eq(row.applicationReady,row.source==="recruiter");eq(row.countryCode,"CM");
 if(row.source==="discovery"){
   eq(row.publicationDateEstimated,true);eq(r.body.job.publicationDateEstimated,true);
   eq(r.body.job.deadline,null);eq(r.body.job.detailSections.missions.length,2);
 }
 output[url]=r.body;
}
const submit=(id,action,body={})=>details.POST({json:async()=>({owner:"qa",source:"recruiter",action,...body})},argsFor(id));
const q=await quota.POST({json:async()=>({selectedCount:2})});eq(q.status,200);eq(q.body.selectedCount,2);
output["/applications/bulk-check"]=q.body;
for(const {id} of owned){
 const r=await submit(id,"prepare");eq(r.status,200);eq(r.body.state,"READY");output["/jobs/"+id+"/prepare"]=r.body;
 const body={revision:r.body.revision,version:r.body.version,bulkCount:2};
 eq((await submit(id,"apply",body)).status,409);
 const receipt=await submit(id,"apply",{...body,consent:true});eq(receipt.status,200);eq(receipt.body.state,"RECEIVED");
 output["/jobs/"+id+"/apply"]=receipt.body;
 eq((await submit(id,"prepare")).body.reference,receipt.body.reference);
}
eq(calls,["north","south"]);eq(documents,2);
eq(tables.jobly_direct_receipts.length,2);eq(network,0);
{
area="photo";
const privacy=load("lib/profile-photo-privacy.ts","ownerPhotoUrls,photoLocation,PHOTO_HEADERS");
const owned="00000000-0000-4000-8000-000000000001";
const original=owned+"/"+owned+".png";
let specimen,storageMode,attempts;
const dbPhoto={
  from(){return {select(){return this},eq(){return this},order(){return {data:[]}},maybeSingle(){return {data:null}}}},
  storage:{
    getBucket:async()=>({data:{public:storageMode==="public"}}),
    from(){return {async createSignedUrl(path,seconds){
      attempts++;
      eq(seconds,60);
      if(storageMode==="fail" || (storageMode==="optional" && path.endsWith(".hero.png")))throw Error("offline");
      if(storageMode==="missing")return {error:true,data:null};
      return {data:{signedUrl:path.endsWith(".hero.png")?"hero":"owner"}}
    }}}
  }
};
const account=load("app/api/profile/route.ts","GET",{...privacy,NextResponse:{json:(body,o={})=>({body,status:o.status||200,headers:o.headers})},
   getAuthUser:async()=>({id:owned}),adminClient:()=>dbPhoto,ensureUser:async()=>specimen});
for(const [path,mode,failed,legacy,url,hero,n] of [
  [null,"ok",false,false,null,null,0],["unowned/file.png","ok",true,false,null,null,0],
  [original,"public",true,false,null,null,0],[original,"fail",true,false,null,null,1],
  [original,"missing",true,false,null,null,1],[original,"optional",false,false,"owner",null,2],
  [original,"ok",false,false,"owner","hero",2],["legacy:"+original,"ok",false,true,"owner",null,1]
]){
  attempts=0;storageMode=mode;specimen={id:"qa",authUserId:owned,profilePhotoVisibility:"PRIVATE",profilePhotoStoragePath:path};
  const response=await account.GET({});
  eq(response.status,200);eq(response.headers["Cache-Control"],"private, no-store");
  const u=response.body.user;
  eq([u.profilePhotoUnavailable,u.profilePhotoLegacy,u.profilePhotoUrl,u.heroPhotoUrl,attempts],[failed,legacy,url,hero,n]);
  ok(!("profilePhotoStoragePath" in u));eq(network,0);
}
}
writeFileSync(process.argv[1],JSON.stringify(output));
console.log("JOBLY_CHECK",JSON.stringify(report),"sourceOnly=1","internal=2","rpcDouble=2","network=0");
