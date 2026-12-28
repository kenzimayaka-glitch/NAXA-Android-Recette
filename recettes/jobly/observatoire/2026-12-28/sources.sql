with x as (
select case when "sourceKey" ~ '^[a-z0-9_-]{1,90}$' then "sourceKey" else 'other' end as src,
"discoveredAt" as seen,"processedAt" as done, status,attempts,"lastError" ilike '%MAX_PROCESS_ATTEMPTS%' as exhausted,
"jobId" is not null linked, "publishedAt" is not null dates, nullif(trim(location),'') is not null located,
"applicationProfile"->>'publicationDateEstimated'='true' estimated,
"updatedAt" as updated from public."JobHarvestCapture"
)
select src,count(*) total,max(seen)::date as latest,max(done)::date as treated,
 count(*) filter(where seen>=now()-interval '7 days') seven,
 count(*) filter(where seen>=now()-interval '7 days' and status='QUARANTINED' and exhausted) retry7,
 count(*) filter(where seen>=now()-interval '7 days' and status='PROCESSED') ok7,
 count(*) filter(where seen>=now()-interval '7 days' and status='QUARANTINED' and linked and exhausted) linked7,
 count(*) filter(where seen>=now()-interval '7 days' and located) located7,
 count(*) filter(where seen>=now()-interval '7 days' and (not dates or estimated)) uncertain7,
 count(*) filter(where seen>=now()-interval '7 days' and status='QUARANTINED' and coalesce(exhausted,false)=false) other7
 from x group by 1 order by seven desc,src;
