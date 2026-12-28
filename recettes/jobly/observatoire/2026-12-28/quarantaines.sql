-- Read-only snapshot, no raw listings or account data.
with bounds as (select timestamptz '2026-12-28 19:53:00Z' t),
rows as (
select h."sourceKey" k, h."lastError" ilike '%MAX_PROCESS_ATTEMPTS%' exhausted,
 h."applicationProfile"->>'publicationDateEstimated'='true' est,
 h."deadline"<=t or h."publishedAt">t or case when h."applicationProfile"->>'publicationDateEstimated'='true' then coalesce(j."createdAt",h."discoveredAt")+interval '30 days'<=t else h."publishedAt"+interval '2 months'<=t end stale,
 h."publishedAt"<>j."sourcePublishedAt" different, h."publishedAt">j."sourcePublishedAt" later,
 j.id is not null linked, j."isActive" active,
 nullif(trim(h.location),'') is null no_place,
 h.description ~* '(^|[[:space:]])(lieu (du poste|de travail)|localisation|duty station|job location|location)[[:space:]]*[:–-][[:space:]]*[[:alpha:]]{3}' label,
 h."contentHash" is not null and j."contentHash"=h."contentHash" same_hash,
 h."sourceUrl"=j."sourceUrl" same_url,
 count(*) over (partition by regexp_replace(lower(split_part(h."sourceUrl",'?',1)),'/$',''))>1 url_collision,
 count(*) over (partition by h."sourceKey",lower(trim(h.title)),lower(trim(coalesce(h.company,''))))>1 related,
 h.id::text rid
 from public."JobHarvestCapture" h cross join bounds left join public."Job" j on j.id::text=h."jobId"
 where h."discoveredAt">t-interval '7 days' and h."discoveredAt"<=t and h.status='QUARANTINED'
), sample as (
 select *,row_number() over(partition by k, coalesce(stale,false),coalesce(est,false),coalesce(different,false) order by md5(rid)) seq from rows
), groups as (
 select 'full' as scope,* from sample union all select 'sample' as scope,* from sample where seq<=3
)
select scope,k,count(*) n,count(*)filter(where exhausted) exhausted,count(*)filter(where est) estimated,count(*)filter(where stale) stale,
 count(*)filter(where different) drift,count(*)filter(where later) later,count(*)filter(where linked) linked,count(*)filter(where active) active,
 count(*)filter(where no_place) missing_place,count(*)filter(where label) label,count(*)filter(where same_hash) same_hash,
 count(*)filter(where same_url) same_url,count(*)filter(where url_collision) url_collision,count(*)filter(where related) repeat_key
 from groups group by 1,2 order by 1,2