with bounds as (
 select timestamptz '2026-12-28 19:53:00Z' as t,timestamptz '2026-12-28 19:53:00Z'-interval '30 days' as m
), hist as (
 select "jobId"::text as job, min("discoveredAt") first_at, max("discoveredAt") latest,
 count(*) filter(where "discoveredAt">m and "discoveredAt"<=t) captures,
 count(*) filter(where status='QUARANTINED' and "discoveredAt">m and "discoveredAt"<=t) held
 from public."JobHarvestCapture",bounds group by 1
), offers as (
 select "countryCode" cc, j.id as job_id, j."remoteMode" mode, j."sourceKey" src, j."externalId" req, j."createdAt" created,j."sourcePublishedAt" published, "isActive" active, first_at, latest,captures,held,
 nullif(btrim(location),'') is not null as located, "sourceUrl" ~ '^https?://' and nullif(trim(title),'') is not null as traceable,
 lower(regexp_replace(split_part(split_part("sourceUrl",'?',1),'#',1),'/$','')) origin,
 lower(regexp_replace(concat_ws('|',j."companyId",title,location),'[[:space:]]+',' ','g')) posting,
 "contentHash" fingerprint, j."normalizedContent" is not null normalized,
 "applicationReady" ready,m,t,
 coalesce(j."sourcePublishedAt",first_at,j."createdAt") <= t and ("deadline" is null or "deadline">t) and
 case when j."sourcePublishedAt" is not null then j."sourcePublishedAt"+interval '2 months'>t else coalesce(first_at,j."createdAt")+interval '30 days'>t end fresh
 from public."Job" j cross join bounds left join hist h on h.job=j.id::text
 where coalesce("opportunityType",'EMPLOI')='EMPLOI'
), checks as (
 select *, active and fresh visible,
 active and fresh and published>m and created>m and created<=t and traceable and normalized eligible
 from offers
), distinct_jobs as (
 select cc, count(*) distinct_count, count(*) filter(where located) located_count from
 (select *,row_number() over(partition by origin order by created,job_id) a,
 row_number() over(partition by posting order by created,job_id) b,
 row_number() over(partition by coalesce(nullif(fingerprint,''),origin) order by created,job_id) d,
 row_number() over(partition by src,coalesce(nullif(req,''),origin) order by created,job_id) e
 from checks) ranked
 where eligible and a=1 and b=1 and d=1 and e=1 group by cc
)
select c.code,coalesce(sum(captures),0) cap,coalesce(sum(held),0) quarantine,
 count(*) filter(where created>m and created<=t) added,
 count(*) filter(where visible) stock,count(*) filter(where visible and ready) applicable,
 count(*) filter(where visible and published>m) dated,
 count(*) filter(where eligible and located) with_location,
 count(*) filter(where visible and mode='YES') remote_stock,
 count(*) filter(where eligible and mode='YES') remote_candidates,
 count(*) filter(where eligible and mode='NO') onsite_candidates,
 count(*) filter(where eligible) candidates,coalesce(max(distinct_count),0) dedup,coalesce(max(located_count),0) distinct_located,
 max(latest)::date last_capture,max(published) filter(where visible)::date last_publication
 from public."JoblyCountry" c left join checks on checks.cc=c.code left join distinct_jobs d on d.cc=c.code
 where c.enabled group by c.code order by c.code;
