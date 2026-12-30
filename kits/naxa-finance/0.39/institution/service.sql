set local lock_timeout='4s';
create table private.finance_joined_receipts(
 receipt uuid primary key references private.finance_extract_receipts(receipt),
 site uuid not null, actor uuid not null, digest text not null check(length(digest)=64), count_files int not null);
alter table private.finance_joined_receipts enable row level security;
revoke all on private.finance_joined_receipts from public,anon,authenticated;
create trigger finance_joined_no_edit before update or delete or truncate on private.finance_joined_receipts
 for each statement execute function private.finance_no_history_edit();
create trigger finance_capture_change after insert on private.finance_joined_receipts
 for each row execute function private.finance_record_change();

create function private.finance_join_sources(s uuid, first_date date, archive_id uuid, raw_snapshot bytea, documents jsonb)
returns text language plpgsql security invoker set search_path='' as $$
declare
 rec jsonb; snapshot jsonb; row_data jsonb; ident uuid; key_name text; body bytea;
 actor_id uuid:=private.naxa_six_actor(); fingerprint text; items jsonb:='{}'; total int:=0; payload int:=0;
begin
 rec:=public.finance_extract(s,first_date,'verify','account-vault',archive_id);
 if rec->>'line_items' is distinct from 'true' or rec->>'digest' is distinct from encode(sha256(raw_snapshot),'hex')
    or (rec->>'size_bytes')::int is distinct from octet_length(raw_snapshot)
    or jsonb_typeof(documents) is distinct from 'object' then raise insufficient_privilege;end if;
 snapshot:=convert_from(raw_snapshot,'UTF8')::jsonb;
 if snapshot->>'version' is distinct from '3' or jsonb_typeof(snapshot->'sourceItems') is distinct from 'array'
    or snapshot->>'site' is distinct from s::text or snapshot->>'since' is distinct from first_date::text then raise insufficient_privilege; end if;
 for row_data in select value from jsonb_array_elements(snapshot->'sourceItems') loop
  ident:=(row_data->>4)::uuid;key_name:=ident::text;
  if items ? key_name or jsonb_typeof(documents->key_name) is distinct from 'string' then raise insufficient_privilege; end if;
  perform 1 from private.finance_source_files f
   join private.finance_source_grants g on f.site=g.site and f.id=g.file_id
   join private.finance_source_reviews r on f.site=r.site and f.id=r.file_id
   where f.id=ident and f.site=s and g.actor=actor_id and g.revoked is null and g.starts<=clock_timestamp()
   and least(f.valid_until,g.ends)>clock_timestamp() and f.checked_at<=clock_timestamp()
   and r.reviewer<>f.checked_by and r.proof=f.evidence and f.digest=row_data->>5 and f.evidence::text=row_data->>6
   and f.family=row_data->>0 and f.as_of::text=row_data->>1 and f.currency=row_data->>2 and f.amount::text=row_data->>3
   for share of f,g,r;
  if not found then raise insufficient_privilege;end if;
  body:=decode(documents->>key_name,'base64');
  payload:=payload+octet_length(body);
  if octet_length(body)=0 or encode(sha256(body),'hex') is distinct from row_data->>5 then raise insufficient_privilege;end if;
  total:=total+1;
  items:=items||jsonb_build_object(key_name,jsonb_build_array(row_data->>5,octet_length(body),row_data->>6));
 end loop;
 if documents - array(select jsonb_object_keys(items)) <> '{}'::jsonb then raise insufficient_privilege;end if;
 fingerprint:=encode(sha256(convert_to(jsonb_build_array('SOURCE-V1',s,actor_id,first_date,archive_id,rec->>'digest',items,payload)::text,'UTF8')),'hex');
 insert into private.finance_joined_receipts values(archive_id,s,actor_id,fingerprint,total) on conflict do nothing;
 if not exists(select from private.finance_joined_receipts where receipt=archive_id and site=s and actor=actor_id and digest=fingerprint and count_files=total)
    or exists(select from private.finance_source_grants g join private.finance_source_files f on f.site=g.site and f.id=g.file_id
       where g.actor=actor_id and g.site=s and items ? g.file_id::text and least(g.ends,f.valid_until)<=clock_timestamp()) then raise insufficient_privilege;end if;
 perform public.finance_extract(s,first_date,'verify','account-vault',archive_id);
 return fingerprint;
end $$;
revoke all on function private.finance_join_sources(uuid,date,uuid,bytea,jsonb) from public,anon,authenticated;
create table private.finance_packages(
 receipt uuid primary key references private.finance_joined_receipts(receipt), original_sha text not null,
 payload text not null, grant_until timestamptz not null, revoked timestamptz,
 check(octet_length(payload) between 1 and 12582912), check(original_sha ~ '^[0-9a-f]{64}$'));
create table private.finance_package_history(
 receipt uuid not null references private.finance_packages(receipt), actor uuid not null, site uuid not null,
 sheet_digest text not null, package_digest text not null, recorded_at timestamptz not null default clock_timestamp(),
 primary key(receipt,sheet_digest));
create trigger finance_history_keep before update or delete or truncate on private.finance_package_history
 for each statement execute function private.finance_no_history_edit();
create trigger finance_capture_change after insert on private.finance_package_history
 for each row execute function private.finance_record_change();
create table private.finance_status_rights(
 site uuid,actor uuid,purpose text,start_at timestamptz not null,ends_at timestamptz not null,revoked timestamptz,
 primary key(site,actor,purpose),foreign key(actor,site) references private.finance_access(actor,site),
 check(purpose in ('plan','health') and start_at<ends_at));
create table private.finance_status_reading(
 site uuid,revision integer check(revision>0), state text not null check(state in ('ACTIVE','EXPIRED','SUSPENDED')),
 valid_from timestamptz not null, valid_until timestamptz not null, plan text, base integer, allowance integer,
 candidate integer, incidents integer, failures integer, capacity integer, consumed integer, queued integer,
 primary key(site,revision), check(valid_from<valid_until));
alter table private.finance_packages enable row level security;
alter table private.finance_package_history enable row level security;
alter table private.finance_status_reading enable row level security;
alter table private.finance_status_rights enable row level security;
revoke all on private.finance_packages,private.finance_package_history,private.finance_status_reading,private.finance_status_rights from public,anon,authenticated;

create table private.finance_institution_bindings(
 site uuid not null, actor uuid not null, org uuid not null, app uuid not null,
 subscription uuid not null, decision_at timestamptz not null, approved_by uuid not null,
 revision integer not null check(revision>0), valid_until timestamptz not null,
 revoked timestamptz, primary key(site,actor),
 foreign key(actor,site) references private.finance_access(actor,site),
 check(approved_by<>actor));
alter table private.finance_institution_bindings enable row level security;
revoke all on private.finance_institution_bindings from public,anon,authenticated,service_role;
create function private.finance_institution_until(s uuid,who uuid,purpose text)
returns timestamptz language plpgsql security invoker set search_path='' as $$
declare cutoff timestamptz;
begin
 if who is null or who is distinct from private.naxa_six_actor() or purpose is null or purpose not in ('health','plan','dossier') then raise insufficient_privilege;end if;
 select least(o.valid_until,b.ends_at,ra.expires_at,ac.ends_at,x.valid_until,h.valid_until)
 into cutoff from private.finance_institution_bindings o
 join famille_core.applications a on a.id=o.app and a.code='naxa_finance' and a.status='active'
 join famille_core.organizations g on g.id=o.org and g.status='active' and g.deleted_at is null
 join famille_core.organization_apps oa on oa.app_id=a.id and oa.organization_id=o.org and oa.status='active'
 join famille_core.locations loc on loc.id=o.site and loc.organization_id=o.org and loc.status='active' and loc.deleted_at is null
 join famille_core.client_app_access c on c.app_id=a.id and c.user_id=o.actor and c.status='granted' and c.revoked_at is null
 join naxa_control_private.account_decisions d on d.user_id=o.actor and d.app_id=a.id and d.actor=c.granted_by and d.decision='granted' and d.decided_at=o.decision_at
 join famille_core.memberships m on m.user_id=o.actor and m.app_id=a.id and m.organization_id=o.org and m.status='active'
 join famille_core.role_assignments ra on ra.membership_id=m.id and ra.app_id=a.id and ra.organization_id=o.org and ra.location_id=o.site
 join famille_private.account_app_access ac on ac.user_id=o.actor and ac.organization_id=o.org and ac.app_code=a.code and ac.role_code=ra.role_code and ac.location_id=o.site
 join famille_core.subscriptions b on b.id=o.subscription and b.app_id=a.id and b.organization_id=o.org
 join famille_core.plans p on p.app_id=a.id and p.id=b.plan_id
 join private.finance_access x on x.actor=o.actor and x.site=o.site
 join private.finance_terms t on t.actor=o.actor and t.site=o.site and t.edition='finance-org-20261225.1'
 join private.finance_status_reading h on h.site=o.site and h.revision=o.revision
 where o.site=s and o.actor=who and o.revoked is null and o.approved_by<>d.actor and d.actor<>who
 and not exists(select from naxa_control_private.account_decisions newer where newer.app_id=o.app and newer.user_id=o.actor and newer.decided_at>=d.decided_at and (newer.decision is distinct from 'granted' or newer.decided_at>d.decided_at))
 and ra.status='active' and ra.revoked_at is null and ra.starts_at<=clock_timestamp()
 and ac.status='active' and ac.starts_at<=clock_timestamp()
 and b.status='active' and b.starts_at<=clock_timestamp() and b.ends_at is not null
 and p.status='active' and p.billing_period='monthly' and p.name=h.plan and p.amount_fcfa=h.base
 and (h.plan,h.base,h.allowance) in (('ACCESS',7500,2),('PREMIUM',15000,5),('CABINET',35000,5))
 and h.state='ACTIVE' and h.valid_from<=clock_timestamp()
 and not exists(select from private.finance_status_reading n where n.site=s and n.revision>h.revision and n.valid_from<=clock_timestamp())
 and (purpose<>'dossier' or (x.can_write and h.plan in ('PREMIUM','CABINET')))
 for share of o,a,g,oa,loc,c,d,m,ra,ac,b,p,x,t,h;
 if cutoff is null or cutoff<=clock_timestamp() then raise insufficient_privilege;end if;
 return cutoff;
end $$;
revoke all on function private.finance_institution_until(uuid,uuid,text) from public,anon,authenticated,service_role;
create function public.finance_dossier(s uuid,op text,ref uuid,ledger text,sheet text,stamp text)
returns jsonb language plpgsql security definer set search_path='' set lock_timeout='4s' as $$
declare a uuid:=private.naxa_six_actor(); data private.finance_packages%rowtype; bytes_digest text;
 info jsonb; item record; filecount integer; day0 date; proof jsonb; source_map jsonb:='{}'; actual text;
begin
 if a is null or s is null or ref is null or op is null or op not in ('read','verify')
    or sheet is null or sheet !~ '^[a-f0-9]{64}$' or stamp is null then raise insufficient_privilege;end if;
 perform private.finance_institution_until(s,a,'dossier');
 select r.since,j.count_files,j.digest into day0,filecount,actual
 from private.finance_extract_receipts r join private.finance_joined_receipts j using(receipt,site,actor)
 where r.receipt=ref and r.site=s and r.actor=a and r.line_items and r.digest=ledger for share of r,j;
 if not found then raise insufficient_privilege;end if;
 proof:=public.finance_extract(s,day0,'verify','account-vault',ref);
 select * into data from private.finance_packages where receipt=ref and revoked is null and grant_until>clock_timestamp() for share;
 if not found then raise insufficient_privilege;end if;
 bytes_digest:=encode(sha256(convert_to(data.payload,'UTF8')),'hex');
 if stamp is distinct from (case when op='read' then '' else bytes_digest end) then raise insufficient_privilege;end if;
 info:=data.payload::jsonb;
 if info->>'digest' is distinct from data.original_sha or encode(sha256(decode(info->>'original','base64')),'hex') is distinct from data.original_sha
    or jsonb_typeof(info->'sources') is distinct from 'object' or jsonb_typeof(info->'mapping') is distinct from 'object'
    or not coalesce((info->'annexes') ?& array['R1','R2','R3'],false)
    or info-array['template','reference','original','digest','mapping','annexes','sources']<>'{}'::jsonb
    then raise insufficient_privilege;end if;
 for item in select key,value from jsonb_each_text(info->'sources') loop
    perform 1 from private.finance_source_grants g join private.finance_source_files f on f.id=g.file_id and f.site=g.site
    where g.site=s and g.actor=a and g.file_id=item.key::uuid and g.revoked is null and g.starts<=clock_timestamp()
    and least(g.ends,f.valid_until)>clock_timestamp() and f.digest=encode(sha256(decode(item.value,'base64')),'hex')
    for share of g,f;
    if not found then raise insufficient_privilege;end if;
    select source_map||jsonb_build_object(item.key,jsonb_build_array(f.digest,octet_length(decode(item.value,'base64')),f.evidence::text))
       into source_map from private.finance_source_files f where f.id=item.key::uuid and f.site=s;
 end loop;
 if (select count(*) from jsonb_object_keys(source_map))<>filecount or actual is distinct from
   encode(sha256(convert_to(jsonb_build_array('SOURCE-V1',s,a,day0,ref,ledger,source_map,
   (select coalesce(sum((value->>1)::int),0) from jsonb_each(source_map)))::text,'UTF8')),'hex') then raise insufficient_privilege;end if;
 if op='verify' then
    insert into private.finance_package_history(receipt,actor,site,sheet_digest,package_digest) values(ref,a,s,sheet,bytes_digest) on conflict do nothing;
    if not exists(select from private.finance_package_history where receipt=ref and actor=a and site=s and sheet_digest=sheet and package_digest=bytes_digest) then raise insufficient_privilege;end if;
 end if;
 perform public.finance_extract(s,day0,'verify','account-vault',ref);
 if data.grant_until<=clock_timestamp() or exists(select from private.finance_source_grants g join private.finance_source_files f on f.site=g.site and f.id=g.file_id
 where g.site=s and g.actor=a and source_map ? g.file_id::text and least(g.ends,f.valid_until)<=clock_timestamp()) then raise insufficient_privilege;end if;
 perform private.finance_institution_until(s,a,'dossier');
 return jsonb_build_object('actor',a,'site',s,'ref',ref,'op',op,'sheet',sheet,'ledger',ledger,'stamp',bytes_digest,
    'payload',case when op='read' then data.payload end);
end $$;
revoke all on function public.finance_dossier(uuid,text,uuid,text,text,text) from public,anon,authenticated;

create function public.finance_scope(s uuid,kind text) returns jsonb language plpgsql security definer set search_path='' set lock_timeout='4s' as $$
declare a uuid:=private.naxa_six_actor(); r private.finance_status_reading%rowtype; cutoff timestamptz; fields jsonb; remaining int;
begin
 select least(g.ends_at,x.valid_until,private.finance_institution_until(s,a,kind)) into cutoff from private.finance_status_rights g join private.finance_access x using(site,actor)
 join private.finance_terms t using(site,actor) where g.site=s and g.actor=a and g.purpose=kind and g.revoked is null
 and g.start_at<=clock_timestamp() and t.edition='finance-org-20261225.1' for share of x,t,g;
 if not found or cutoff<=clock_timestamp() then raise insufficient_privilege;end if;
 select * into r from private.finance_status_reading where site=s and valid_from<=clock_timestamp() order by revision desc limit 1 for share;
 if not found then raise insufficient_privilege;end if;
 cutoff:=least(cutoff,private.finance_institution_until(s,a,kind));
 remaining:=least(60000,floor(extract(epoch from least(r.valid_until,cutoff)-clock_timestamp())*1000));
 if remaining<1 then raise insufficient_privilege;end if;
 if kind='plan' then
   if not coalesce((r.plan,r.base,r.allowance) in (('ACCESS',7500,2),('PREMIUM',15000,5),('CABINET',35000,5)),false) then raise insufficient_privilege;end if;
   fields:=jsonb_build_object('plan',r.plan,'monthly_base_xaf',r.base,'allowance',r.allowance,
    'unit',case when r.plan='CABINET' then 'independent_files' else 'users_per_file' end,'starting_price',r.plan='CABINET');
 elsif kind='health' then
   if not coalesce(r.candidate>0 and r.capacity>0 and r.consumed between 0 and r.capacity and r.queued>=0 and r.incidents>=0 and r.failures>=0,false) then raise insufficient_privilege;end if;
   fields:=jsonb_build_object('candidate',r.candidate,'incidents',r.incidents,'failures',r.failures,'capacity',r.capacity,
      'free',r.capacity-r.consumed,'queued',r.queued,'excess',greatest(0,r.queued-(r.capacity-r.consumed)));
 else raise insufficient_privilege; end if;
 return fields||jsonb_build_object('actor',a,'site',s,'kind',kind,'revision',r.revision,'state',r.state,'ttl_ms',remaining);
end $$;
revoke all on function public.finance_scope(uuid,text) from public,anon,authenticated;
revoke all on private.finance_joined_receipts,private.finance_packages,private.finance_package_history,private.finance_status_reading,private.finance_status_rights from service_role;
revoke all on function private.finance_join_sources(uuid,date,uuid,bytea,jsonb),public.finance_scope(uuid,text),public.finance_dossier(uuid,text,uuid,text,text,text) from service_role;
grant execute on function public.finance_scope(uuid,text),public.finance_dossier(uuid,text,uuid,text,text,text) to authenticated;
notify pgrst,'reload schema';
