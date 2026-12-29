-- JOBLY-PROD · Lecture agrégée. La date fixe le calcul de fraîcheur, pas une restauration de la base.
-- Exécuter avec le rôle de lecture autorisé. Aucune commande de cron ni URL métier en sortie.
BEGIN TRANSACTION READ ONLY;
SET LOCAL TIME ZONE 'UTC';
-- time
select now() as observed,(select count(*) from public."Job") as all_types,(select count(*) from public."RecruiterJob" where status='published' and "applicationReady" and "createdAt">=now()-interval '62 days') as recent_recruiter;

-- funnel
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select coalesce(scope,'all') scope,
  count(*) raw,
  count(distinct id) ids,
  count(distinct tech) distinct_tech,
  count(distinct url) urls,
  count(*) filter(where active) active,
  count(*) filter(where not active) inactive,
  count(*) filter(where active and age='deadline') deadline,
  count(*) filter(where active and age='estimate_old') estimate_old,
  count(*) filter(where active and age='source_old') source_old,
  count(*) filter(where active and age in ('missing','future')) other,
  count(*) filter(where fresh) visible,
  count(distinct tech) filter(where fresh) visible_tech,
  count(distinct url) filter(where fresh) visible_urls,
  count(distinct cc) filter(where fresh) countries,
  count(*) filter(where fresh and norm) normalized,
  count(*) filter(where fresh and ready) ready,
  count(*) filter(where fresh and pub is not null) dated,
  count(*) filter(where fresh and pub>=atime-interval '720 hours') real30,
  count(*) filter(where fresh and born>=atime-interval '720 hours') created30,
  count(*) filter(where not active and age='within') inactive_window,
  count(*) filter(where not active and age='within' and pub is not null) inactive_source,max(born) last_created,max(pub) filter(where fresh) last_source from (select *,case when cc='CM' then 'CM' when cc is null then 'no_cc' else 'other' end scope from a) k group by grouping sets ((scope),());

-- cm
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when source_key ~ '^[a-zA-Z0-9_-]{1,64}$' then source_key else 'non_classe' end src,
  count(*) n,
  count(distinct url) urls,
  count(*) filter(where active) active,
  count(*) filter(where fresh) visible,
  count(*) filter(where fresh and ready) ready,
  count(*) filter(where not active and age='within') review,
  count(*) filter(where pub is not null) dated,max(pub) lastpub,max(seen) lastseen from a where cc='CM' group by 1 order by n desc;

-- period
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select date_trunc('month',pub) m,
  count(*) n,
  count(distinct url) urls,
  count(distinct tech) ids,
  count(*) filter(where active) active_now,
  count(*) filter(where fresh) visible_now from a where cc='CM' group by 1 order by 1 desc limit 15;

-- backup
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select count(*) total,
  count(*) filter(where b."isActive") then_active,
  count(distinct b."sourceUrl") urls,
  count(a.id) retained,
  count(*) filter(where a.cc='CM') current_cm,
  count(*) filter(where a.cc='CM' and b."isActive") was_active_current_cm,
  count(*) filter(where a.fresh) visible,
  count(*) filter(where a.fresh and a.cc='CM') visible_cm,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where j.id is null and b."sourceUrl" in (select url from a)) missing_url_matched,max(b."createdAt") last_record from public.jobs_backup_20260929 b left join a on b.id::text=a.id::text left join public."Job" j on j.id::text=b.id::text where b."opportunityType"='EMPLOI' or b."opportunityType" is null;

-- p1
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select 'JobP1ApplicationReadyCorrectionBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1ApplicationReadyCorrectionBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1AuditV6RemediationBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1AuditV6RemediationBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1AuditV7RemediationBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1AuditV7RemediationBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1DeadlinePrecisionBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1DeadlinePrecisionBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1QualityCorrectionsBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1QualityCorrectionsBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1QualityEvidenceBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1QualityEvidenceBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1QualityLiveIngestionBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1QualityLiveIngestionBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1QualityStatusBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1QualityStatusBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text union all select 'JobP1SourceGoneBackup' action,
  count(*) n,
  count(distinct b."jobId") ids,min(b."snapshotAt") first,max(b."snapshotAt") last_seen,
  count(*) filter(where j.id is null) missing,
  count(*) filter(where a.cc='CM') cm,
  count(*) filter(where a.cc='CM' and not a.active) inactive_cm,
  count(*) filter(where a.cc='CM' and not a.active and a.age='within') in_window_cm from public."JobP1SourceGoneBackup" b left join a on b."jobId"::text=a.id::text left join public."Job" j on b."jobId"::text=j.id::text;

-- src
select country,active,discoverystatus,adapterkey,
  count(*) total,max(lastqueuedat) queued,max(lastrunat) executed,max(lastsuccessat) success from public."JobSource" group by 1,2,3,4;

-- dis
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select count(*) n,max(createdat) last,
  count(*) filter(where createdat>atime-interval '7 days') week from public."DiscoveryRun" cross join t;

-- cap
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select status,
  count(*) n,
  count(*) filter(where "lastError" like '%MAX_PROCESS_ATTEMPTS%') exhausted,
  count(distinct "sourceKey") sources,max("discoveredAt") last from public."JobHarvestCapture" cross join t where "discoveredAt">atime-interval '7 days' group by 1;

-- pipe
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select status,
  count(*) n,max("updatedAt") last from public."JobOfferPipeline" cross join t where "updatedAt">atime-interval '7 days' group by 1;

-- cron
select j.schedule,j.active,
  count(r.runid) week,max(r.start_time) last,max(r.start_time) filter(where r.status='succeeded') last_cron_success from cron.job j left join cron.job_run_details r on r.jobid=j.jobid and r.start_time>now()-interval '7 days' where j.jobname ~* '(discover|harvest)' group by 1,2;

-- pilot
select state,
  count(*) n,max(until_at) until_at from public."JoblyRemotePilotCM" group by 1;

-- former
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select b.snapshot->>'isActive'='true' was_active, count(*) n,
  count(distinct a.url) urls,
  count(*) filter(where a.active) active_now,
  count(*) filter(where a.fresh) visible_now,
  count(*) filter(where b.snapshot->>'countryCode'='CM') cm_then,
  count(*) filter(where b.snapshot->>'opportunityType'='EMPLOI') emploi_then from public."JobP1QualityCorrectionsBackup" b join a on b."jobId"::text=a.id::text where a.cc='CM' group by 1;

-- cadence
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when source_key ~ '^[a-zA-Z0-9_-]{1,64}$' then source_key else 'non_classe' end src,
  count(distinct url) filter(where pub >= '2026-09-01' and pub<'2026-10-01') sep,
  count(distinct url) filter(where pub >= '2026-10-01' and pub<'2026-11-01') oct,
  count(distinct url) filter(where pub >= '2026-11-01' and pub<'2026-12-01') nov,
  count(distinct url) filter(where pub>=atime-interval '720 hours' and pub<=atime) last30,
  count(distinct url) filter(where pub is not null) dated from a where cc='CM' group by 1 order by oct desc;

-- dupes
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) ,
x as (select url,bool_or(fresh) live,
  count(*) n,
  count(distinct fingerprint) variants from a where cc='CM' and url is not null group by 1) select count(*) filter(where n>1) repeated,
  count(*) filter(where live and n>1) current_conflicts,
  count(*) filter(where variants>1) changed_hash,sum(n-1) extra from x;

-- why
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when b."reasonCodes"::text ~ '^[a-zA-Z0-9_,\[\]"{} -]{1,180}$' then b."reasonCodes"::text else 'other' end reasons,
  count(*) n,
  count(*) filter(where active) active_now,
  count(*) filter(where age='within') still_in_window from public."JobP1QualityCorrectionsBackup" b join a on b."jobId"::text=a.id::text where cc='CM' group by 1 order by n desc limit 12;

-- pending
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when b."reasonCodes"::text ~ '^[a-zA-Z0-9_,\[\]"{} -]{1,180}$' then b."reasonCodes"::text else 'other' end reasons,j."qualityStatus",a.pub,a.ends,
  count(*) n,bool_or(exists(select 1 from a x where x.fresh and x.url=a.url)) collision from a join public."Job" j on j.id=a.id left join public."JobP1QualityEvidenceBackup" b on b."jobId"::text=a.id::text where cc='CM' and not active and age='within' group by 1,2,3,4;

-- p1sources
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when source_key ~ '^[a-zA-Z0-9_-]{1,64}$' then source_key else 'nc' end src,
  count(*) n,
  count(*) filter(where active) active_now,
  count(distinct b.snapshot->>'sourceUrl') urls_then,
  count(*) filter(where pub is not null) dated_now,
  count(*) filter(where age='source_old') source_old,
  count(*) filter(where age='deadline') deadline,
  count(*) filter(where age='estimate_old') estimate_old from public."JobP1QualityCorrectionsBackup" b join a on b."jobId"::text=a.id::text where cc='CM' group by 1 order by n desc;

-- quality
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select j."qualityStatus",
  count(*) n,
  count(*) filter(where active) active,
  count(*) filter(where fresh) fresh,
  count(*) filter(where not active and age='deadline') inactive_deadline,
  count(*) filter(where not active and age='estimate_old') inactive_estimate,
  count(*) filter(where not active and age='source_old') inactive_source,
  count(*) filter(where not active and age='within') review from a join public."Job" j on j.id=a.id where cc='CM' group by 1;

-- capCM
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) select case when "sourceKey" ~ '^[a-zA-Z0-9_-]{1,64}$' then "sourceKey" else 'nc' end source,status,
  count(*) n,max("discoveredAt") last,
  count(*) filter(where "discoveredAt">=atime-interval '720 hours') last30 from public."JobHarvestCapture" cross join t where "sourceKey" in (select distinct source_key from a where cc='CM') or "sourceKey" ~* 'camer|(^|_)cm(_|$)' group by 1,2 order by n desc;

-- limit
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1),
j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null),
t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime),
d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t),
a as (select *,active and age='within' as fresh from d) ,
recent as (select id, "countryCode" cc,"createdAt" born from public."Job" where "isActive" order by "createdAt" desc limit 600) select count(*) n,
  count(*) filter(where r.cc='CM') cm,
  count(*) filter(where a.fresh and r.cc='CM') cm_fresh,
  count(*) filter(where a.fresh) all_fresh,min(r.born) boundary, (select max(born) from a where cc='CM') last_cm from recent r left join a on a.id=r.id;
-- remote
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1), j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null), t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime), d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t), a as (select *,active and age='within' as fresh from d) select case when j."remoteMode"::text ~ '^[a-zA-Z_ -]{1,40}
 then j."remoteMode"::text else 'non classe' end mode,count(*) n,count(*) filter(where fresh) visible,count(*) filter(where pub is not null) dated from a join public."Job" j on a.id=j.id where cc='CM' group by 1;
-- cmdup
with h as (select "jobId",min("discoveredAt") hd from public."JobHarvestCapture" where "jobId" is not null group by 1), j as (select "isActive" as active, "countryCode" as cc, "sourcePublishedAt" as pub, "createdAt" as born,"lastSeenAt" as seen, "deadline" as ends, "normalizedContent" is not null as norm, "applicationReady" as ready,"sourceKey" as source_key, coalesce("sourcePublishedAt",hd,"createdAt") dt,coalesce(nullif(lower(split_part(split_part(trim("sourceUrl"),'#',1),'?',1)),''),'id:'||id::text) as path_key, nullif(trim("sourceUrl"),'') as url, nullif("contentHash",'') as fingerprint, case when nullif("externalId",'') is not null and "sourceKey" is not null then 'ext:'||"sourceKey"||':'||"externalId" else coalesce(nullif(trim("sourceUrl"),''),'id:'||id::text) end as tech, id from public."Job" left join h on id::text=h."jobId"::text where "opportunityType"='EMPLOI' or "opportunityType" is null), t as (select '2026-12-29T10:11:10.04122Z'::timestamptz as atime), d as (select *,case when dt is null then 'missing' when ends<atime then 'deadline' when dt>atime then 'future' when pub is not null and ((pub at time zone 'UTC')+interval '2 months') at time zone 'UTC'<atime then 'source_old' when pub is null and dt+interval '720 hours'<atime then 'estimate_old' else 'within' end as age from j cross join t), a as (select *,active and age='within' as fresh from d) select count(fingerprint) hashed,count(distinct fingerprint) hashes,count(distinct fingerprint) filter(where fresh) visible_hashes,count(distinct j."companyId") filter(where fresh) companies,count(j."companyId") filter(where fresh) with_company,count(distinct (lower(trim(j.title)),j."companyId",lower(trim(j.location)))) filter(where fresh) as possible_groups from a join public."Job" j on a.id=j.id where cc='CM';
ROLLBACK;
