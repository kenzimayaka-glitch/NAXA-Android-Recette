// Prototype only. There is no live permission record here. Do not deploy the empty ACL.
type Permit={id:string,source:string,country:string,url:string,proof:string,until:number,mode:"FULL"|"FACTS",checked:number,validUntil:number,open:boolean,attribution:string};
type Input={id:string,sourceKey?:string|null,countryCode?:string|null,sourceUrl?:string|null};
export const grants:ReadonlyMap<string,Permit>=new Map();
function allows(row:Input,g:Permit|undefined,mode:Permit["mode"],now:number){
  if(!g || !Number.isFinite(now)||!g.open||!g.proof.trim()||!g.attribution.trim()||g.mode!==mode||
    g.id!==row.id||!g.id||g.source!==row.sourceKey||!g.source||g.country!==row.countryCode||!/^[A-Z]{2}$/.test(g.country)||
    !Number.isFinite(g.checked)||!Number.isFinite(g.until)||!Number.isFinite(g.validUntil)||
    g.checked>now||now>=g.until||now>=g.validUntil||g.url!==row.sourceUrl)return false;
  try{
    const url=new URL(g.url);
    return url.protocol==="https:" && !url.username && !url.password && !url.port && !url.hash &&
      url.pathname.split("/").filter(Boolean).length>=2 && url.href===g.url;
  }catch{return false}
}
export function mayPresent(row:Input,now:number){
  return allows(row,grants.get(row.id),"FULL",now);
}
// A separate, non-persistent source-link shelf. Never return source text to
// search, AI, native application or generic job detail. Refresh rights on read.
type Fact=Input & {title:string,employer:string,place:string,kind:"LOCAL"|"REMOTE",eligible?:string[],
  published:number|null,deadline:number|null,open:boolean};
export function shelf(permits:ReadonlyMap<string,Permit>,clock:()=>number){
  const rows=new Map<string,{card:Fact,end:number,proof:string,checked:number}>();
  const withdrawn=new Set<string>();
  let last=clock();
  const now=()=>{const n=clock();if(!Number.isFinite(n)||n<last){rows.clear();return NaN}last=n;return n};
  function remove(id:string){rows.delete(id)}
  function withdraw(id:string){withdrawn.add(id);remove(id)}
  function lookup(id:string,country:string){
    const item=rows.get(id),t=now(),g=permits.get(id);
    if(!item)return null;
    if(!g || g.proof!==item.proof || item.checked!==g.checked || !(item.end>t) ||
       !allows(item.card,g,"FACTS",t)){remove(id);return null}
    const x=item.card;
    if(country!==x.countryCode)return null;
    return {title:x.title,employer:x.employer,place:x.place,locationKind:x.kind,
      countryCode:country,publishedAt:x.published,deadline:x.deadline,verifiedAt:g.checked,
      attribution:g.attribution,sourceUrl:g.url,action:"OPEN_SOURCE",applicationReady:false};
  }
  function put(x:Fact,ttl:number){
    const t=now(),g=permits.get(x.id);
    remove(x.id);
    if(x.open!==true){withdraw(x.id);return false}
    if(withdrawn.has(x.id)||!g||!allows(x,g,"FACTS",t)||!Number.isFinite(ttl)||ttl<=0||
      !Number.isFinite(t)||!x.title?.trim()||!x.employer?.trim()||!x.place?.trim()||
      (x.kind!=="LOCAL"&&x.kind!=="REMOTE")||
      (x.kind==="REMOTE"&&!x.eligible?.includes(g.country))||
      (x.published!==null&&(!Number.isFinite(x.published)||x.published>t))||
      (x.deadline!==null&&(!Number.isFinite(x.deadline)||x.deadline<=t)))return false;
    for(const key of rows.keys())if(lookup(key,g.country)?.sourceUrl===g.url)return false;
    const card:Fact={id:x.id,sourceKey:g.source,countryCode:g.country,sourceUrl:g.url,
      title:x.title,employer:x.employer,place:x.place,kind:x.kind,published:x.published,deadline:x.deadline,open:true};
    rows.set(x.id,{card,end:Math.min(t+ttl,g.until,g.validUntil,x.deadline??Infinity),proof:g.proof,checked:g.checked});
    return true;
  }
  return {put,lookup,withdraw,purge(){for(const [k,x] of rows)lookup(k,x.card.countryCode!);return rows.size}};
}
