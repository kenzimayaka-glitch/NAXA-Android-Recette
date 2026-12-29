// Offline pilot only. Inputs must come from a reviewed source adapter and an
// independent rights register, never from query parameters or partner payloads.
// A visibility lease is neither a job deadline nor a publication timestamp.
const hour=3600000, day=24*hour;
function instant(s){
  if(typeof s!=="string"||!/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,3})?Z$/.test(s))return NaN;
  const ms=Date.parse(s);
  return Number.isFinite(ms)&&new Date(ms).toISOString().slice(0,19)===s.slice(0,19)?ms:NaN;
}
const clean=(s,n)=>typeof s==="string"&&!!s.trim()&&s.length<=n&&!/[\u0000-\u001f<>]/.test(s);
const ref=x=>clean(x,120)&&/^[a-zA-Z0-9_.:-]+$/.test(x);
function safeSource(link,p){
  try {
    const u=new URL(link);
    return u.href===link&&link.length<=1024&&u.protocol==="https:"&&!u.username&&!u.password&&!u.search&&!u.hash&&
      u.origin===p.origin&&p.path.startsWith("/")&&p.path.endsWith("/")&&u.pathname.startsWith(p.path)&&
      /^[a-z0-9_-]+$/i.test(u.pathname.slice(p.path.length));
  }catch{return false}
}
const reject=state=>({state,visible:false,eligible30:false});
export function classify(r,p,now){
  if(!Number.isFinite(now)||!r||!p||typeof p.path!=="string"||!ref(p.approval)||!ref(p.source)||p.source!==r.source||
     !Array.isArray(p.markets)||!p.markets.includes(r.countryCode)||p.index!==true||
     !(instant(p.validTo)>now)||!(instant(p.validFrom)<=now))return reject("RIGHTS");
  if(r.status==="CLOSED"||r.status==="WITHDRAWN")return reject("CLOSED");
  if(r.retired===true)return reject("HOLD");
  if(!ref(r.key)||!safeSource(r.url,p)||r.authentic!==true||r.kind!=="EMPLOI"||
     !clean(r.title,180)||!clean(r.employer,160)||!clean(r.location,120)||
     !/^[A-Z]{2}$/.test(r.countryCode)||r.locationVerified!==true||
     !(r.mode==="LOCAL"||r.mode==="REMOTE"&&Array.isArray(r.remoteMarkets)&&r.remoteMarkets.includes(r.countryCode)))
     return reject("UNVERIFIED");
  const published=r.sourcePublishedAt==null?null:instant(r.sourcePublishedAt);
  const end=r.deadline==null?null:instant(r.deadline);
  if(end!==null && end<=now)return reject("EXPIRED");
  if(published!==null&&(!Number.isFinite(published)||published>now||r.originalDateConfirmed!==true)||
     end!==null&&!Number.isFinite(end))return reject("DATE_REVIEW");
  const checked=instant(r.sourceOpenVerifiedAt);
  if(r.status!=="OPEN"||r.openEvidenceUrl!==r.url||!ref(r.openEvidenceId)||!(checked<=now)||
     published!==null&&checked<published)return reject("REVERIFY");
  // Proposed ceilings only. Contract can always require a shorter interval.
  const ceiling=p.issuer==="EMPLOYER"?72:p.issuer==="AUTHORIZED_FEED"?24:0;
  if(!(Number.isFinite(p.hours)&&p.hours>0&&p.hours<=ceiling))return reject("POLICY");
  if(checked<instant(p.validFrom))return reject("RIGHTS");
  const until=Math.min(checked+p.hours*hour,end??Infinity,instant(p.validTo));
  if(until<=now)return reject("REVERIFY");
  const eligible30=published!==null&&published>now-30*day&&r.isOriginal===true&&r.knownBeforeWindow===false;
  return {state:"OPEN",visible:true,eligible30,card:{
    key:r.key,title:r.title,companyName:r.employer,location:r.location,countryCode:r.countryCode,mode:r.mode,
    sourcePlatform:p.source,sourceUrl:r.url,approval:p.approval,applicationReady:false,
    sourcePublishedAt:r.sourcePublishedAt??null,publicationDateStatus:published===null?"NOT_PROVIDED":"ORIGINAL",
    deadline:r.deadline??null,sourceOpenVerifiedAt:r.sourceOpenVerifiedAt,validUntil:new Date(until).toISOString()
  }};
}
// Canonical requisition keys and withdrawal tombstones are maintained by the
// trusted resolver. Re-listing does not renew the original publication date.
export function snapshot(rows,policies,now){
  const byMarket=new Map(), closed=new Set(), known=new Set(), original=new Map();
  for(const r of rows){
    const p=policies.get(r.source);
    if(!p||p.source!==r.source||r.authentic!==true||!ref(r.key))continue;
    if(r.retired||r.status==="CLOSED"||r.status==="WITHDRAWN"||instant(r.deadline)<=now)closed.add(r.key);
    if(r.knownBeforeWindow===true)known.add(r.key);
    if(r.originalDateConfirmed===true&&Number.isFinite(instant(r.sourcePublishedAt)))
      original.set(r.key,Math.min(instant(r.sourcePublishedAt),original.get(r.key)??Infinity));
  }
  for(const r of rows){
    if(closed.has(r.key))continue;
    const v=classify(r,policies.get(r.source),now);
    if(!v.visible)continue;
    const k=r.countryCode+":"+r.key;
    v.eligible30=v.eligible30&&!known.has(r.key)&&instant(r.sourcePublishedAt)===original.get(r.key);
    const prior=byMarket.get(k);
    if(!prior||v.eligible30&&!prior.eligible30||prior.eligible30===v.eligible30&&instant(v.card.sourceOpenVerifiedAt)>instant(prior.card.sourceOpenVerifiedAt))byMarket.set(k,v);
  }
  const values=[...byMarket.values()];
  return {values,continentalNew:new Set(values.filter(v=>v.eligible30).map(v=>v.card.key)).size};
}
// Only explicitly licensed text may enter the short-lived memory cache.
// No network adapter or persistent job/application storage in this module.
export function makeCache(max=32){
  const entries=new Map();
  const purge=now=>{for(const [key,v] of entries)if(!(now<v.until))entries.delete(key)};
  const revoke=key=>{for(const [k,v] of entries)if(v.key===key)entries.delete(k)};
  function detail(r,p,now,readAllowedText){
    purge(now);
    const v=classify(r,p,now);
    if(!v.visible||p.detail!==true||!Number.isSafeInteger(p.maxChars)||p.maxChars<1||p.maxChars>5000){
      revoke(r.key);return null;
    }
    const k=JSON.stringify([p.approval,r.key,r.countryCode,r.url,r.sourceOpenVerifiedAt,p.maxChars,p.cacheSeconds]);
    if(entries.has(k))return entries.get(k).value;
    const value=readAllowedText(v.card.sourceUrl);
    if(!clean(value,p.maxChars))return null;
    if(Number.isSafeInteger(p.cacheSeconds)&&p.cacheSeconds>0&&max>0){
      if(entries.size>=Math.min(max,64))entries.delete(entries.keys().next().value);
      entries.set(k,{value,key:r.key,until:Math.min(instant(v.card.validUntil),now+Math.min(3600,p.cacheSeconds)*1000)});
    }
    return value;
  }
  return {detail,purge,revoke,size:()=>entries.size,clear:()=>entries.clear()};
}

// Separate projection only after the existing server has checked ownership.
// Survives catalogue eviction. Never infer a receipt from a redirect, save or click.
export function receiptProjection(receipt,authorizedTalent){
  if(!receipt||!authorizedTalent||authorizedTalent!==receipt.owner||receipt.status!=="RECEIVED"||
     !ref(receipt.id)||!ref(receipt.jobKey)||!Number.isFinite(instant(receipt.receivedAt)))return null;
  return {id:receipt.id,jobKey:receipt.jobKey,status:"RECEIVED",receivedAt:receipt.receivedAt};
}
