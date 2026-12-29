-- Disposable PostgreSQL on Jobly only. Model the dependencies, use the actual target body.
\set ON_ERROR_STOP on
create role anon; create role authenticated; create role service_role;
create table public.wm_push_deliveries(id uuid,claim_token uuid,status text,session_id uuid,claimed_at timestamptz,account_id uuid,workspace_id uuid,installation_id uuid,notice_key text);
create table public.wm_push_devices(session_id uuid,ciphertext text,iv text,fingerprint text,revoked_at timestamptz,account_id uuid,workspace_id uuid,installation_id uuid);
create table public.wm_device_sessions(id uuid,revoked_at timestamptz,expires_at timestamptz,token_hash text);
create table public.fixture(unread boolean,reset boolean);
insert into public.fixture values(true,false);
create function public.wm_session_context(text) returns table(password_change_required boolean) language sql as $$select reset from public.fixture where $1='synthetic'$$;
create function public.wm_notices_v2(text) returns jsonb language sql as $$select case when unread then '{"items":[{"k":"task:synthetic"}]}'::jsonb else '{"items":[]}'::jsonb end from public.fixture where $1='synthetic'$$;
CREATE OR REPLACE FUNCTION public.wm_push_target(p_id uuid, p_claim uuid)
 RETURNS jsonb
 LANGUAGE plpgsql
 SET search_path TO 'pg_catalog', 'public'
AS $function$
declare d record;
begin
 select p.*,t.ciphertext,t.iv,t.fingerprint,s.token_hash into d
 from public.wm_push_deliveries p join public.wm_push_devices t on t.session_id=p.session_id and t.revoked_at is null
 join public.wm_device_sessions s on s.id=t.session_id and s.revoked_at is null and s.expires_at>clock_timestamp()
 where p.id=p_id and p.claim_token=p_claim and p.status='claimed' and p.claimed_at>clock_timestamp()-interval '5 minutes'
 and p.account_id=t.account_id and p.workspace_id=t.workspace_id and p.installation_id=t.installation_id
 and exists(select 1 from public.wm_session_context(s.token_hash) a where not a.password_change_required);
 if not found or not exists(select 1 from jsonb_array_elements(coalesce(public.wm_notices_v2(d.token_hash)->'items','[]'::jsonb)) x where x->>'k'=d.notice_key and x->>'read_at' is null) then return null;end if;
 return jsonb_build_object('ciphertext',d.ciphertext,'iv',d.iv,'fingerprint',d.fingerprint);
end $function$
;
revoke execute on function public.wm_push_target(uuid,uuid) from public;
grant execute on function public.wm_push_target(uuid,uuid) to service_role;
grant select on all tables in schema public to service_role;
