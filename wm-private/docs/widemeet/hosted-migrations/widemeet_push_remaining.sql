-- Apply transactionally before the WideMeet scheduler update. No provider calls.
set local lock_timeout='3s';
do $guard$
begin
 perform pg_advisory_xact_lock(hashtextextended('wm-push-claim-v1',0));
 if (select md5(prosrc) from pg_proc where oid='public.wm_push_target(uuid,uuid)'::regprocedure)
     is distinct from 'b9c21e201ff68ed80e1c60f465b6ebb6' then raise exception 'Review projection drift';end if;
 if exists(select from public.wm_push_deliveries where status='claimed') then raise exception 'Wait for active reservations';end if;
end $guard$;
CREATE OR REPLACE FUNCTION public.wm_push_target(p_id uuid, p_claim uuid)
 RETURNS jsonb
 LANGUAGE plpgsql
 SET search_path TO 'pg_catalog', 'public'
AS $function$
declare d record; remaining_ms bigint;
begin
 select p.*,t.ciphertext,t.iv,t.fingerprint,s.token_hash,s.expires_at as session_end into d
 from public.wm_push_deliveries p join public.wm_push_devices t on t.session_id=p.session_id and t.revoked_at is null
 join public.wm_device_sessions s on s.id=t.session_id and s.revoked_at is null and s.expires_at>clock_timestamp()
 where p.id=p_id and p.claim_token=p_claim and p.status='claimed' and p.claimed_at>clock_timestamp()-interval '5 minutes'
 and p.account_id=t.account_id and p.workspace_id=t.workspace_id and p.installation_id=t.installation_id
 and exists(select 1 from public.wm_session_context(s.token_hash) a where not a.password_change_required);
 if not found or not exists(select 1 from jsonb_array_elements(coalesce(public.wm_notices_v2(d.token_hash)->'items','[]'::jsonb)) x where x->>'k'=d.notice_key and x->>'read_at' is null) then return null;end if;
 -- No absolute device timestamp, persistent identifier or session hash goes to the worker.
 remaining_ms:=floor(extract(epoch from (least(d.session_end,d.claimed_at+interval '5 minutes')-clock_timestamp()))*1000);
 if remaining_ms is null or remaining_ms not between 120000 and 300000 then return null;end if;
 return jsonb_build_object('ciphertext',d.ciphertext,'iv',d.iv,'fingerprint',d.fingerprint,'remaining_ms',remaining_ms);
end $function$
;
do $verify$
begin
 if exists(select 1 from pg_proc p where p.pronamespace='public'::regnamespace and p.proname in ('wm_push_target')
 and (p.prosecdef or has_function_privilege('anon',p.oid,'EXECUTE') or has_function_privilege('authenticated',p.oid,'EXECUTE') or not has_function_privilege('service_role',p.oid,'EXECUTE')))
 then raise exception 'WideMeet notice service permissions';end if;
end $verify$;
