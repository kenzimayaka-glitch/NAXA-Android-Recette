-- Private, aggregate only. One row per completed observation window and changed market.
-- Never call a collector or print command, auth headers, content, URL, title or company.
with bounds as (
  select t, t+interval '9 minutes' as until_at from
   (values ('2026-12-29T00:15:00Z'::timestamptz), ('2026-12-29T06:15:00Z'::timestamptz)) q(t)
  where statement_timestamp()>=t+interval '9 minutes'
), runs as (
 select t,count(*) executions,count(*) filter(where d.status='succeeded') cron_ok
 from bounds b join cron.job_run_details d on d.start_time>=b.t and d.start_time<b.until_at
 join cron.job j on d.jobid=j.jobid and j.command ilike '%discover-jobs%'
 group by 1
), reply as (
 select t,status_code,case when pg_input_is_valid(content,'jsonb') then content::jsonb end as payload
 from bounds b join net._http_response n on n.created>=b.t and n.created<b.until_at
 where n.content like '%"sourceWindow"%' and n.content like '%"GEMINI_ASYNC_QUEUE"%'
), results as (
 select t,count(*) responses, count(*) filter(where status_code=200 and payload->>'ok'='true') http_ok,
 sum((payload->>'discovered')::integer) found, sum((payload->>'inserted')::integer) inserted,
 sum((payload->>'updated')::integer) refreshed,sum((payload->>'expired')::integer) expired,
 sum(jsonb_array_length(jsonb_path_query_array(payload,'$.sources[*] ? (@.error != null)'))) errors
 from reply where payload->>'mode'='LIVE' and payload->>'publication'='true' group by 1
), first_seen as (
 select "jobId",min("discoveredAt") first_at from public."JobHarvestCapture" group by 1
), observed as (
 select b.t,b.until_at,j."countryCode" cc, j."createdAt">=b.t and j."createdAt"<b.until_at fresh_row,
 j."updatedAt">=b.t and j."updatedAt"<b.until_at edited, j."isActive" active, j."normalizedContent" is not null normalized,
 j."sourcePublishedAt">=b.t and j."sourcePublishedAt"<b.until_at dated_in_window,
 j."sourcePublishedAt" is not null and j."sourcePublishedAt"<=b.until_at and j."sourcePublishedAt"+interval '2 months'>b.until_at source_fresh,
 nullif(trim(j.location),'') is not null as located, j."sourceUrl" ~ '^https://' traceable,
 (j."deadline" is null or j."deadline">b.until_at) valid,
 coalesce(j."sourcePublishedAt",h.first_at,j."createdAt")<=b.until_at and
 (case when j."sourcePublishedAt" is null then coalesce(h.first_at,j."createdAt")+interval '30 days'
 else j."sourcePublishedAt"+interval '2 months' end)>b.until_at temporal
 from bounds b join public."Job" j on ((j."createdAt">=b.t and j."createdAt"<b.until_at) or
 (j."updatedAt">=b.t and j."updatedAt"<b.until_at)) left join first_seen h on h."jobId"::text=j.id::text
 where coalesce(j."opportunityType",'EMPLOI')='EMPLOI'
), aggregate_rows as (
 select t,coalesce(cc,'??') cc,count(*) filter(where fresh_row) as created,
 count(*) filter(where edited and not fresh_row) as older_touched,
 count(*) filter(where edited and not active) inactive_after_touch,
 count(*) filter(where fresh_row and normalized) as new_normalized,
 count(*) filter(where fresh_row and valid and active and temporal) as new_within_age,
 count(*) filter(where fresh_row and dated_in_window) as dated_within_window,
 count(*) filter(where fresh_row and active and normalized and valid and located and source_fresh and traceable) as for_review
 from observed group by 1,2
)
select b.t,b.until_at,r.executions,r.cron_ok,x.responses,x.http_ok,x.found,x.inserted,x.refreshed,x.expired,x.errors,
 a.cc,a.created,a.older_touched,a.inactive_after_touch,a.new_normalized,a.new_within_age,a.dated_within_window,a.for_review
 from bounds b left join runs r using(t) left join results x using(t) left join aggregate_rows a using(t)
 order by b.t,a.cc;