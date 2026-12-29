-- Synthetic account fixtures. All IDs are local to the disposable cluster.
insert into auth.users select lab.id(i),now(),'{"app_code":"naxa-control","control_password_managed":"true"}' from generate_series(1,6)i;
insert into auth.users values(lab.id(401),now(),'{}'),(lab.id(411),now(),'{}');
insert into naxa_control_private.operators select lab.id(i),true,r,now(),null from
 unnest(array['administrator','finance','technical','support','commercial','brand_ambassador']) with ordinality t(r,i64)
 cross join lateral (select i64::int i)z;
insert into auth.sessions select lab.id(i+20),lab.id(i),'aal2',now(),now()+interval '10 minutes' from generate_series(1,6)i;
insert into auth.mfa_amr_claims select id,'password',now() from auth.sessions;
insert into naxa_control_private.password_lifecycle select user_id,'ready' from naxa_control_private.operators;
insert into naxa_control_private.operator_app_scopes select user_id,lab.id(100),null from naxa_control_private.operators;
insert into naxa_control_private.operator_territories select user_id,'ALL',null from naxa_control_private.operators;
insert into famille_core.applications values(lab.id(100),'naxa_finance','planned','NAXA Finance'),(lab.id(101),'other','active','other');
insert into famille_core.organizations values(lab.id(110),'active',null);
insert into famille_core.organization_apps values(lab.id(110),lab.id(100),'active');
insert into famille_core.memberships values(lab.id(120),lab.id(401),lab.id(110),lab.id(100),'active');
insert into famille_core.client_app_access(user_id,app_id,status) values(lab.id(401),lab.id(100),'pending');
insert into famille_core.role_assignments values(lab.id(120),lab.id(100),lab.id(110),lab.id(402),'owner','active',now(),now()+interval '1 hour');
insert into famille_private.account_app_access values(lab.id(401),'naxa_finance',lab.id(110),lab.id(402),'owner','active',now(),now()+interval '1 hour');
insert into famille_core.plans values(lab.id(130),lab.id(100),'ACCESS',7500,'monthly','active'),(lab.id(131),lab.id(101),'OTHER',100,'monthly','active');
insert into famille_core.subscriptions values(lab.id(140),lab.id(110),lab.id(100),lab.id(130),'active',now(),now()+interval '2 hours',now());
insert into private.finance_access values(lab.id(401),lab.id(402),now()+interval '1 hour',false);
insert into private.finance_terms values(lab.id(401),lab.id(402),'finance-org-20261225.1');
insert into private.finance_postings values(lab.id(402),'LAB-SEALED');
insert into private.finance_status_reading values(lab.id(402),23,'ACTIVE',now(),now()+interval '1 hour','ACCESS',7500,2,37,1,0,24,19,8);
insert into private.finance_control_order values(lab.id(150),lab.id(100),lab.id(110),lab.id(402),lab.id(401),lab.id(140),lab.id(2),now()+interval '15 minutes',true,23,'pending');
insert into private.finance_control_viewers select lab.id(150),user_id,role_code,now()+interval '15 minutes',null from naxa_control_private.operators where role_code not in ('commercial','brand_ambassador');
-- Access to test functions only. No direct privileges on any business table.
revoke all on all functions in schema naxa_control_private from public,anon,authenticated;
grant usage on schema private to lab_staff,lab_reader;
grant execute on function private.finance_control_staff(uuid,text,integer) to lab_staff;
grant execute on function private.finance_control_read(uuid,text) to lab_reader;
create function lab.staff(i int,op text,n int default 23,dossier int default 150) returns jsonb language plpgsql as $$
declare result jsonb;
begin
 perform set_config('lab.actor',lab.id(i)::text,true);
 perform set_config('lab.claims',jsonb_build_object('session_id',lab.id(i+20),'aal','aal2')::text,true);
 execute 'set local role lab_staff';
 result:=private.finance_control_staff(('52ca5589-6bd6-4e28-a785-'||lpad(dossier::text,12,'0'))::uuid,op,n);
 execute 'reset role';
 return result;
end $$;
create function lab.check_it(ok boolean) returns void language plpgsql as $$begin if ok is distinct from true then raise exception 'assertion';end if;end$$;
create function lab.read_denied() returns boolean language plpgsql as $$
begin
 perform set_config('finance.actor',lab.id(401)::text,true);
 perform private.finance_control_read(lab.id(402),'plan');
 return false;
exception when insufficient_privilege then return true;
end $$;
select lab.check_it(lab.staff(1,'activate')='{"ok":false}');
update famille_core.applications set status='active' where id=lab.id(100);
select lab.check_it(lab.staff(1,'activate',22)='{"ok":false}');
select lab.check_it(lab.staff(1,'activate',23,151)='{"ok":false}');
update famille_core.plans set amount_fcfa=5000 where id=lab.id(130);
select lab.check_it(lab.staff(1,'activate')='{"ok":false}');
update famille_core.plans set amount_fcfa=7500 where id=lab.id(130);
update famille_core.role_assignments set location_id=lab.id(403);
select lab.check_it(lab.staff(1,'activate')='{"ok":false}');
update famille_core.role_assignments set location_id=lab.id(402);
update auth.sessions set not_after=now()-interval '1 minute' where user_id=lab.id(1);
select lab.check_it(lab.staff(1,'activate')='{"ok":false}');
update auth.sessions set not_after=now()+interval '10 minutes' where user_id=lab.id(1);
select lab.check_it(lab.staff(i,'activate')='{"ok":false}') from generate_series(2,6)i;
select lab.check_it(not exists(select from naxa_control_private.account_decisions) and not exists(select from private.finance_status_rights));
select lab.check_it(not has_table_privilege(r,'private.finance_postings','select') and not has_table_privilege(r,'private.finance_access','update')
 and not has_function_privilege(r,'public.finance_scope(uuid,text)','execute')) from unnest(array['lab_staff','lab_reader','authenticated','anon'])r;
select lab.check_it(not has_function_privilege('lab_reader','private.finance_control_staff(uuid,text,integer)','execute'));
select lab.check_it(not has_function_privilege('lab_staff','private.finance_control_read(uuid,text)','execute'));
-- Test-only attachment. No migration or change to the central application.
alter table famille_core.organizations add column legal_name text default 'Synthetic lab';
create trigger lab_only_finance after insert on naxa_control_private.account_decisions
 for each row execute function private.finance_after_decision();
grant usage on schema naxa_control_private to lab_staff;
grant execute on function naxa_control_private.account_decide(uuid,uuid,text,text),naxa_control_private.staff_dashboard(uuid) to lab_staff;
revoke all on function public.naxa_control_account_decide(uuid,uuid,text,text),public.naxa_control_dashboard(uuid) from public;
grant execute on function public.naxa_control_account_decide(uuid,uuid,text,text),public.naxa_control_dashboard(uuid) to lab_staff;
-- Feed the same parameters as the existing decision panel, with scoped readback.
create function lab.command(i integer,decision text) returns boolean language plpgsql as $$
declare u uuid:=lab.id(401); app uuid:=lab.id(100); pre jsonb; post jsonb; success boolean;
begin
 perform set_config('lab.actor',lab.id(i)::text,true);
 perform set_config('lab.claims',jsonb_build_object('session_id',lab.id(i+20),'aal','aal2')::text,true);
 execute 'set local role lab_staff';
 pre:=public.naxa_control_dashboard(p_app=>app);
 success:=public.naxa_control_account_decide(p_user=>u,p_app=>app,p_decision=>decision,p_reason=>'Finance qualification');
 post:=public.naxa_control_dashboard(p_app=>app);
 execute 'reset role';
 if not (success and (pre->'accounts'->0->>'status')='pending' and jsonb_array_length(pre->'decisions')=0
   and post->'accounts'->0->>'status'=decision and post->'accounts'->0->>'user_id'=u::text
   and post->'decisions'->0->>'actor'=lab.id(i)::text and post->'decisions'->0->>'decision'=decision
   and post->'decisions'->0->>'app_id'=app::text and jsonb_array_length(post->'decisions')=1) is true
 then raise exception 'readback mismatch';end if;
 return true;
exception when insufficient_privilege or serialization_failure then return false;
end $$;
select lab.check_it(not lab.command(2,'granted'));
update private.finance_control_order set approved_by=lab.id(1);
select lab.check_it(not lab.command(1,'granted'));
update private.finance_control_order set approved_by=lab.id(2);
select lab.check_it((select status='pending' from famille_core.client_app_access) and not exists(select from naxa_control_private.account_decisions)
 and not exists(select from private.finance_status_rights) and not exists(select from naxa_control_private.action_log where reason='allowed'));
savepoint rejected;
select lab.check_it(lab.command(1,'revoked'));
select lab.check_it((select state='revoked' from private.finance_control_order) and not exists(select from private.finance_status_rights));
rollback to rejected;
commit;
