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
      lte(k,v){filters.push(r=>r[k]!=null && r[k]<=v);return q},is(k,v){return q.eq(k,v)},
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
        if(insert){const r={id:"qa"+tables[table].length,...insert};tables[table].push(r);a=[r]}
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
let calls=[],documents=0, sequence=0;
const db={...dbFor(tables),storage:{getBucket:async()=>({data:{public:false}}),from:bucket=>({
  async download(path){eq(bucket,"talent-cvs");eq(path,user.cvOriginalStoragePath);documents++;
    return {data:new Blob(["%PDF-TEST-NO-DOCUMENT"])}}
})},rpc:async(name,x)=>{
  eq(name,"jobly_android_offer");eq(x.actor,"actor");eq(x.operation,"apply");
  calls.push(x.offer_id);const id=x.candidate_id;
  tables.Application.push({id,userId:x.actor,recruiterJobId:x.offer_id,submittedAt:iso(0),status:"SUBMITTED",viewedAt:null,sourceType:"JOBLY",createdAt:iso(0),updatedAt:iso(0)});
  tables.jobly_direct_receipts.push({application:id,candidate_account:x.actor,recruiter:"company",sent_at:iso(0)});
  return {data:{state:"RECEIVED",reference:id,submittedAt:iso(0)}}
}};
const deps={...isoCodes,...entitled,...fresh,...clean,...identity,...contact,normalize,
 NextResponse:{json:(body,o={})=>({body,status:o.status||200})},getAuthUser:async()=>({id:"qa"}),
 adminClient:()=>db,ensureUser:async()=>user,enforceApiRateLimit:async()=>null,
 getActivePlanCode:async()=>"START",normalizeJobLanguage:tidy,computeYearsExperience:()=>0,
 adaptiveMatch:()=>({matchPercent:28,confidence:1,breakdown:[]}),readRemoteCM:async()=>{throw Error("partner")},
 checkBulkApplicationLimit:async()=>({allowed:true,limit:3}),checkWeeklyApplicationQuota:async()=>({allowed:true,used:0,limit:5}),
 getEntitlements:()=>({applicationsPerWeek:5,bulkApplicationLimit:3}),isTestUnlimited:()=>false,newId:()=>"00000000-0000-4000-8000-"+String(++sequence).padStart(12,"0"),
 process:{env:{JOBLY_ANDROID_OFFER_QA:"enabled",NEXT_PUBLIC_SUPABASE_URL:"https://ofqqrryamslxoqkklraw.supabase.co"}}};
const list=load("app/api/jobs/route.ts","GET",deps);
const details=load("app/api/jobs/[id]/route.ts","GET,POST",deps);
const quota=load("app/api/applications/bulk-check/route.ts","POST",deps);
const argsFor=id=>({params:Promise.resolve({id})});
if(process.argv[2]==="--receipt-delta"){
 area="post-lock";
 const send=(id,action,body={})=>details.POST({json:async()=>({owner:"qa",source:"recruiter",action,...body})},argsFor(id));
 const check=await send("north","prepare");eq(check.status,200);
 const body={consent:true,revision:check.body.revision,version:check.body.version};
 const original=db.rpc;
 // A denial after initial preflight must not be reported as a network issue.
 for(const [state,code,status] of [["FORBIDDEN","FORBIDDEN",403],["INELIGIBLE","STALE",409],["CLOSED","CLOSED",410],["QUOTA","QUOTA",429]]){
   db.rpc=async()=>({data:{state}});
   const denial=await send("north","apply",body);
   eq([denial.status,denial.body.state],[status,code]);eq(Object.keys(denial.body),["state"]);
 }
 for(const [reference,submittedAt] of [["",iso(0)],["valid","0"],["bad/ref",iso(0)],["valid",null]]){
   db.rpc=async()=>({data:{state:"RECEIVED",reference,submittedAt}});
   const r=await send("north","apply",body);eq([r.status,r.body.state],[503,"UNCONFIRMED"]);
 }
 eq(tables.Application.length,0);
 db.rpc=original;
 const firstAck=await send("north","apply",body);
 eq([firstAck.status,firstAck.body.replayed,firstAck.body.offerId],[200,false,"north"]);
 const again=await send("north","apply",body);
 eq([again.status,again.body.reference,again.body.replayed],[200,firstAck.body.reference,true]);
 area="race";
 // The other writer commits after preflight and before this transaction takes its lock.
 db.rpc=async(name,x)=>original(name,{...x,candidate_id:"00000000-0000-4000-8000-000000000777"});
 const south=await send("south","prepare");
 const other=await send("south","apply",{consent:true,revision:south.body.revision,version:south.body.version});
 eq([other.status,other.body.replayed,other.body.offerId],[200,true,"south"]);
 eq(other.body.reference,"00000000-0000-4000-8000-000000000777");
 eq(calls,["north","south"]);eq(tables.jobly_direct_receipts.length,2);
 const actor=load("app/api/applications/route.ts","GET",deps);
 const inbox=async id=>load("app/api/recruiter/applications/route.ts","GET",{...deps,ensureUser:async()=>({id,role:"RECRUITER"})})
   .GET({url:"https://example.org/api/recruiter/applications?markViewed=0"});
 for(const history of [await actor.GET({}),await inbox("company")]){
   eq(history.status,200);
   eq(history.body.applications.map(x=>x.id).sort(),[firstAck.body.reference,other.body.reference].sort());
   ok(history.body.applications.every(x=>x.viewedAt===null));
 }
 eq((await inbox("elsewhere")).body.applications,[]);
 tables.jobly_direct_receipts[0].sent_at="invalid";
 eq((await send("north","prepare")).status,503);
 area="location";
 const worker=load("supabase/functions/job-harvest-process/harvest-core.ts","confirmedVacancyPlace,declaredMode,runHarvestProcessorBatch",{
   ...fresh,...load("supabase/functions/job-harvest-process/processor-logic.ts","decodeHtmlEntities,isGenericRecruitmentTitle,mapOpportunityType,normalizeLanguage,normalizeRemoteMode,normalizePipelineCaptureMode,resolveCountryCode,safeHttpUrl,safeInteger,vacancyLocality"),
   ...load("supabase/functions/_shared/application-contact.ts","extractApplicationContact,resolveSourceDisplayModel"),
   ...load("supabase/functions/_shared/application-readiness.ts","resolveApplicationReadiness")
 });
 for(const text of ["À Douala","Adresse de la société : Douala","Ville : Douala","Job location: Dakar",
   "Previous job location: Douala","Lieu de travail : Douala et Yaoundé","Lieu de travail : Douala. Job location: Garoua",
   "Lieu du poste : Douala, Sénégal","Job location: Douala/Yaoundé","Lieu de mission : Douala à confirmer"]){
   eq(worker.confirmedVacancyPlace(text,"CM"),"");
 }
 eq(worker.confirmedVacancyPlace("Poste disponible. Lieu de travail : Douala Contrat : CDI","CM"),"Douala");
 eq(worker.confirmedVacancyPlace("Job location: Yaoundé\nSalary: undisclosed","CM"),"Yaoundé");
 eq(worker.confirmedVacancyPlace("Duty station: Lomé","TG"),"Lomé");
 eq([undefined,"","unknown","not remote","NO","YES","Hybrid"].map(worker.declaredMode),
    [null,null,null,null,"NO","YES","PARTIAL"]);
 const state={Job:[],JobOfferPipeline:[],Company:[],JobHarvestCapture:["A","B"].map((key,i)=>({
   id:"cap"+key,status:"PENDING",attempts:0,updatedAt:iso(-9000),sourceKey:"fixture_cm",
   sourceUrl:"https://example.org/openings/"+key,externalId:"req"+key,title:"Logistique "+key,
   company:"Atelier QA",location:null,remoteMode:i?"YES":null,
   description:"Gérer les stocks et les opérations de transport entre les différentes agences. Lieu du poste : Douala.",
   payload:{countryCode:"CM",opportunityType:"EMPLOI"},applicationProfile:{},captureMode:"http",
   publishedAt:iso(-43200000),discoveredAt:iso(-400000),deadline:iso(43200000)
 }))};
 const batch=async()=> (await worker.runHarvestProcessorBatch(dbFor(state),{limit:2,sourceKeys:["fixture_cm"]})).json();
 eq((await batch()).created,2);
 const onsite=state.Job.find(x=>x.externalId==="reqA");
 const remoteJob=state.Job.find(x=>x.externalId==="reqB");
 eq([onsite.location,onsite.normalizedContent.remoteModeConfirmed,onsite.applicationReady],["Douala",false,false]);
 eq([remoteJob.location,remoteJob.remoteMode,remoteJob.normalizedContent.remoteModeConfirmed],[null,"YES",true]);
 eq((await batch()).selected,0);eq(state.Job.length,2);
 area="cm-excerpt";
 const {createHash}=await import("node:crypto");
 const feed=load("lib/joblyPublisherFeed.ts","parseFeed,display,publisherExcerpt",{createHash});
 const long="é".repeat(299)+"🎯"+"X".repeat(25);
 eq(feed.publisherExcerpt(long),"é".repeat(299)+"🎯");
 const rss=(where,tail="")=>"<rss><channel><item><title>Maintenance terrain</title><link>https://remowork.life/jobs/12345</link><pubDate>"+iso(-3000)+"</pubDate><description><![CDATA[Where: "+where+"<br>"+long+tail+"]]></description></item></channel></rss>";
 const rows=feed.parseFeed(rss("Cameroon"),time).cards;
 eq(rows.length,1);eq(Array.from(rows[0].description).length,300);
 eq(feed.parseFeed(rss("Worldwide"),time).cards.length,0);
 eq(feed.parseFeed(rss("Cameroon"," qa@example.org"),time).cards.length,0);
 const legacy={...rows[0],description:long,expires_at:iso(5000)};
 const card=feed.display([legacy,legacy],"CM",time);eq(card.length,1);
 eq(card[0].description,"é".repeat(299)+"🎯");
 eq([card[0].sourceUrl,card[0].sourcePlatform,card[0].applicationReady],[legacy.sourceUrl,"RemoWork",false]);
 eq(feed.display([legacy],"SN",time),[]);eq(feed.display([legacy],"CM",time+5000),[]);
 eq(feed.display([{...legacy,expires_at:iso(86400001)}],"CM",time),[]);
 eq(network,0);
 console.log("JOBLY_DELTA",JSON.stringify(report),"network=0");
}else{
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

// Exercise the two histories using the application records written by the order fixture.
// Use passive reads so that an inbox check never acknowledges on behalf of the employer.
{
 area="histories";
 const candidate=load("app/api/applications/route.ts","GET",deps);
 const recruiter=(id)=>load("app/api/recruiter/applications/route.ts","GET",{...deps,ensureUser:async()=>({id,role:"RECRUITER"})});
 const inbox="/recruiter/applications?markViewed=0";
 const read=async id=>recruiter(id).GET({url:"https://example.org/api"+inbox});
 const talent=await candidate.GET({});
 eq(talent.status,200);
 const received=await read("company");
 eq(received.status,200);
 const refs=owned.map(r=>output["/jobs/"+r.id+"/apply"].reference).sort();
 for(const history of [talent,received]){
   eq(history.body.applications.map(a=>a.id).sort(),refs);
   ok(history.body.applications.every(a=>a.status==="SUBMITTED" && a.submittedAt && a.viewedAt===null));
 }
 eq(talent.body.counters.envoyees,2);eq(talent.body.counters.vues,0);
 ok(received.body.applications.every(a=>a.directCvAvailable===true));
 const foreign=await read("another");
 eq(foreign.status,200);eq(foreign.body.applications,[]);
 output["/applications"]=talent.body;output[inbox]=received.body;
}
{
 area="subscriptions";
 const catalog=load("lib/billingCatalog.ts","getPlan,getPrice,getEntitlements,getRecruiterPlan,getRecruiterPrice,getRecruiterEntitlements");
 const resolver=file("lib/server-auth.ts").split("export async function resolveBillingProductType")[1];
 const resolveBillingProductType=Function(stripTypeScriptTypes("async function resolveBillingProductType"+resolver)+"\nreturn resolveBillingProductType;")();
 const sql=file("supabase/migrations/20261201130000_b1_subscription_sms_finalizer.sql");
 ok(/'ANNUAL'\s+THEN p_now \+ interval '1 year'/i.test(sql));
 const web=file("app/abonnement/page.tsx");
 ok(web.includes('const quotedXaf = annual ? plan.annualPriceXaf : plan.monthlyPriceXaf;'));
 ok(web.includes('const body={plan:code,productType,quotedXaf,'));
 const grid={TALENT:{START:1000,PREMIUM:4000,PRO:5000},RECRUITER:{START:2000,PREMIUM:10000,PRO:15000}};
 for(const [product,prices] of Object.entries(grid)){
  const root="/subscription?productType="+product;
  const getReq={nextUrl:new URL("https://example.org/api"+root)};
  const auth="fixture-"+product;
  const rows={Subscription:[],Payment:[],PaymentSmsOrderConfig:[],RecruiterProfile:[]};
  const db=dbFor(rows);
  let enabled=true,existing=null,n=0;
  const service=load("app/api/subscription/route.ts","GET,POST",{
   ...deps,...catalog,crypto:{randomUUID:()=>"qa-id-"+(++n)},adminClient:()=>db,
   getAuthUser:async()=>({id:auth}),ensureUser:async()=>({id:"user-"+product,role:product}),
   resolveBillingProductType,resolveActiveEntitlements:async()=>({planCode:"FREE"}),
   normalizeMobileMoneyPhone:v=>v==="600000000"?v:null,
   getPaymentSmsCheckoutConfig:async(_,provider)=>{if(!enabled)throw Error("offline");return {provider,merchantCode:"lab",merchantAccount:"fixture"}},
   buildPaymentSmsUssd:(provider,amount)=>({provider,merchantAccount:"fixture",providerLabel:"Lab",paymentCode:"LAB-"+amount,ussdCode:"INERT"}),
   getIdempotentResult:async()=>({key:"offline",hash:"fixture",existing}),
   saveIdempotentResult:async(_u,_p,key,_h,statusCode,response)=>{existing={key,statusCode,response}}
  });
  if(product==="RECRUITER"){
    const denied=await service.GET(getReq);eq(denied.status,403);eq(denied.body.error,"RECRUITER_PROFILE_REQUIRED");
    rows.RecruiterProfile.push({id:"company",userId:auth});
  }
  const read=await service.GET(getReq);eq(read.status,200);
  eq(read.body.subscription.productType,product);eq(read.body.options.length,3);
  eq(read.body.prices.monthly,0);eq(read.body.prices.annual,0);
  output[root]=read.body;
  enabled=false;
  const offline=await service.GET(getReq);eq(offline.body.paymentProviders,[]);eq(offline.body.options,read.body.options);
  output[root+"/offline"]=offline.body;
  enabled=true;
  for(const option of read.body.options){
   const {code,monthly,annual,currency}=option;
   eq(currency,"XAF");eq(monthly,prices[code]);eq(annual,10*prices[code]);
   for(const interval of ["MONTHLY","ANNUAL"]){
    const price=interval==="MONTHLY"?monthly:annual;
    const post=quotedXaf=>service.POST({json:async()=>({productType:product,plan:code,interval,provider:"SMS_MTN",phone:"600000000",quotedXaf})});
    for(const table of ["Subscription","Payment","PaymentSmsOrderConfig"])rows[table].length=0;
    existing=null;
    const stale=await post(price+1);eq(stale.status,409);eq(stale.body.error,"PRICE_CHANGED");
    eq(rows.Subscription.length,0);eq(rows.Payment.length,0);
    const pending=await post(price);
    eq(pending.status,201);eq(pending.body.entitlementGranted,false);eq(pending.body.subscription.status,"PENDING");
    eq(pending.body.subscription.productType,product);eq(pending.body.checkout.amount,price);
    eq(rows.Subscription[0].priceAmount,price);eq(rows.Subscription[0].billingInterval,interval);
    eq(rows.Payment[0].amount,price);eq(rows.Payment[0].status,"PENDING");
    const repeat=await post(price);eq(repeat.status,201);eq(repeat.body.payment.id,pending.body.payment.id);
    eq(rows.Payment.length,1);eq(rows.Subscription.length,1);eq(rows.PaymentSmsOrderConfig.length,1);
    output[root+"/"+code+"/"+interval]=pending.body;
    rows.Payment[0].status="FAILED";eq((await post(price)).status,409);
    if(product==="RECRUITER"){
      existing=null;
      rows.RecruiterProfile.length=0;eq((await post(price)).status,403);
      rows.RecruiterProfile.push({id:"company",userId:auth});
    }
   }
  }
  rows.Subscription[0].priceAmount=product==="TALENT"?25800:100000;
  rows.Payment[0].amount=rows.Subscription[0].priceAmount;rows.Payment[0].status="PENDING";
  const historical=await service.GET(getReq);eq(historical.status,200);
  eq(historical.body.checkout.amount,rows.Subscription[0].priceAmount);
  output[root+"/historical"]=historical.body;
 }
 eq(network,0);
}
writeFileSync(process.argv[1],JSON.stringify(output));
console.log("JOBLY_CHECK",JSON.stringify(report),"network=0");
}
