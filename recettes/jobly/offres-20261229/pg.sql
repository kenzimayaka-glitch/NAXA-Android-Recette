-- Synthetic tables only. Use a dedicated, temporary Unix socket with no network listener.
\set ON_ERROR_STOP on
set timezone='UTC';
create role anon nologin;
create role authenticated nologin;
create role service_role nologin bypassrls;
create schema storage;
create table storage.buckets(id text primary key, public boolean);
insert into storage.buckets values('talent-cvs',false);
create table public."User"(id text primary key, role text, "cvOriginalStoragePath" text);
create table public."RecruiterJob"(id uuid primary key,"recruiterUserId" uuid,status text,"createdAt" timestamp,
 "updatedAt" timestamp,"applicationReady" boolean,"applicationProfile" jsonb);
create table public."Application"(id uuid primary key,"userId" uuid,"recruiterJobId" uuid,"jobId" uuid,status text,
 "createdAt" timestamp,"submittedAt" timestamp, unique("userId","recruiterJobId"));
grant select,update on public."User",public."RecruiterJob" to service_role;
grant select,insert,update on public."Application" to service_role;
\i supabase/20260918204700_application_quota_atomic.sql
\i supabase/release/jobly-native-offers.sql
insert into public."User" values(md5('actor')::uuid::text,'TALENT','synthetic/cv'),(md5('hr')::uuid::text,'RECRUITER',null);
insert into public."RecruiterJob"
select md5('job'||n::text)::uuid,md5('hr')::uuid,'published',now()-interval '1 day','2026-01-02',true,
'{"channel":"JOBLY","adapterKey":"JOBLY_ATS_CV_ONLY"}'::jsonb from generate_series(1,7) n;
create function public.synthetic_send(n int, quota int) returns jsonb language sql security invoker as $$
 select public.jobly_android_offer(md5('actor')::uuid,md5('job'||n::text)::uuid,'apply','2026-01-02','synthetic/cv',
 encode(convert_to('%PDF-1.4 synthetic','UTF8'),'base64'),quota,gen_random_uuid())
$$;
revoke all on function public.synthetic_send(int,int) from public;
grant execute on function public.synthetic_send(int,int) to service_role;
do $$
begin
 assert not has_table_privilege('authenticated','public.jobly_direct_receipts','SELECT');
 assert not has_table_privilege('anon','public.jobly_direct_receipts','SELECT');
 assert not has_function_privilege('authenticated','public.jobly_android_offer(uuid,uuid,text,text,text,text,integer,uuid)','EXECUTE');
 assert not has_function_privilege('anon','public.jobly_android_offer(uuid,uuid,text,text,text,text,integer,uuid)','EXECUTE');
 assert (select relrowsecurity from pg_class where oid='public.jobly_direct_receipts'::regclass);
end$$;
set role service_role;
do $$
declare a jsonb; b jsonb; c jsonb;
begin
 a=public.synthetic_send(1,10);
 assert a->>'state'='RECEIVED' and a->>'submittedAt' is not null;
 assert a=public.synthetic_send(1,10);
 b=public.synthetic_send(2,10);
 c=public.synthetic_send(3,10);
 update public."RecruiterJob" set status='closed' where id=md5('job4')::uuid;
 assert public.synthetic_send(4,10)->>'state'='STALE';
 assert public.synthetic_send(2,10)=b and public.synthetic_send(3,10)=c;
 assert (select count(*) from public."Application")=3;
 assert (select count(*) from public.jobly_direct_receipts r join public."Application" a1 on r.application=a1.id
   where a1."userId"=md5('actor')::uuid and a1.status='SUBMITTED' and a1."submittedAt"=r.sent_at and
   r.recruiter=md5('hr')::uuid and r.version='synthetic/cv')=3;
 begin
   perform public.synthetic_send(5,3);
   raise exception 'MISSING_LIMIT';
 exception when others then
   if sqlerrm <> 'APPLICATION_QUOTA_EXCEEDED' then raise;end if;
 end;
 update public."User" set role='RECRUITER' where id=md5('actor')::uuid::text;
 assert public.synthetic_send(5,10)->>'state'='FORBIDDEN';
 update public."User" set role='TALENT',"cvOriginalStoragePath"='other' where id=md5('actor')::uuid::text;
 assert public.synthetic_send(5,10)->>'state'='INELIGIBLE';
 update public."User" set "cvOriginalStoragePath"='synthetic/cv' where id=md5('actor')::uuid::text;
 assert (select count(*) from public.jobly_direct_receipts)=3;
end $$;
