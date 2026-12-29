-- Finance R10. Private candidate, not a migration. No installation grants.
-- The issuer supplies approved metadata. No creation of subscriptions, staff or ledger rights.
create table private.finance_control_order(
 id uuid primary key, app uuid not null, org uuid not null, site uuid not null unique,
 client uuid not null, subscription uuid not null unique, approved_by uuid not null,
 valid_until timestamptz not null, purpose_health boolean not null,
 revision integer not null check(revision>0), state text not null default 'pending'
 check(state in ('pending','active','revoked')),
 unique(client,app),foreign key(client,site) references private.finance_access(actor,site)
);
create table private.finance_control_viewers(
 ref uuid references private.finance_control_order, staff uuid not null, duty text not null,
 expires timestamptz not null, revoked timestamptz, primary key(ref,staff),
 check(duty in ('administrator','finance','technical','support'))
);
alter table private.finance_control_order enable row level security;
alter table private.finance_control_viewers enable row level security;
revoke all on private.finance_control_order,private.finance_control_viewers from public,anon,authenticated;

-- Conditions common to activation, subsequent supervision and every client read.
create function private.finance_control_ready(o private.finance_control_order)
returns boolean language sql volatile set search_path=pg_catalog as $$
 select o.valid_until>clock_timestamp() and exists(
 select 1 from famille_core.applications a
 join famille_core.subscriptions b on b.app_id=a.id and b.id=o.subscription and b.organization_id=o.org
 join famille_core.plans p on p.app_id=a.id and p.id=b.plan_id
 join famille_core.memberships m on m.user_id=o.client and m.app_id=a.id and m.organization_id=o.org
 join famille_core.organizations g on g.id=m.organization_id
 join famille_core.organization_apps oa on oa.app_id=a.id and oa.organization_id=o.org
 join famille_core.role_assignments ra on ra.membership_id=m.id and ra.app_id=a.id and ra.organization_id=o.org
 join famille_private.account_app_access ac on ac.user_id=o.client and ac.organization_id=o.org
    and ac.app_code=a.code and ac.role_code=ra.role_code and ac.location_id=o.site
 join private.finance_access x on x.actor=o.client and x.site=o.site
 join private.finance_terms t on t.actor=x.actor and t.site=x.site
 join private.finance_status_reading h on h.site=o.site and h.revision=o.revision
 where a.id=o.app and a.code='naxa_finance' and a.status='active'
 and m.status='active' and g.status='active' and g.deleted_at is null and oa.status='active'
 and ra.status='active' and ra.location_id=o.site and ra.starts_at<=clock_timestamp() and (ra.expires_at is null or ra.expires_at>clock_timestamp())
 and ac.status='active' and ac.starts_at<=clock_timestamp() and (ac.ends_at is null or ac.ends_at>clock_timestamp())
 and b.status='active' and b.starts_at<=clock_timestamp() and b.ends_at>clock_timestamp()
 and p.status='active' and p.billing_period='monthly' and p.name=h.plan and p.amount_fcfa=h.base
 and (h.plan,h.base,h.allowance) in (('ACCESS',7500,2),('PREMIUM',15000,5),('CABINET',35000,5))
 and h.state='ACTIVE' and h.valid_from<=clock_timestamp() and h.valid_until>clock_timestamp()
 and not exists(select 1 from private.finance_status_reading n where n.site=o.site and n.revision>o.revision and n.valid_from<=clock_timestamp())
 and t.edition='finance-org-20261225.1' and x.valid_until>clock_timestamp()
 for share of a,b,p,m,g,oa,ra,ac,x,t,h)
$$;

create function private.finance_control_staff(ref uuid,op text,expected integer)
returns jsonb language plpgsql security definer set search_path=pg_catalog as $$
declare o private.finance_control_order; actor_id uuid:=auth.uid();
 duty_name text:=naxa_control_private.operator_role(); ok boolean:=false; data jsonb; h private.finance_status_reading;
begin
 if actor_id is null or duty_name is null or op is null or op not in ('activate','withdraw','plan','health','support') then
  return '{"ok":false}'::jsonb;
 end if;
 select * into o from private.finance_control_order where id=ref for update;
 if found and expected=o.revision and actor_id<>o.client and exists(
  select 1 from private.finance_control_viewers v
  join naxa_control_private.operator_app_scopes s on s.user_id=v.staff and s.app_id=o.app
  join naxa_control_private.operator_territories t on t.user_id=v.staff
  where v.ref=o.id and v.staff=actor_id and v.revoked is null and v.duty=duty_name
    and v.expires>clock_timestamp() and s.revoked_at is null and t.region_code='ALL' and t.territory is null
    and not exists(select from naxa_control_private.operator_territories u where u.user_id=v.staff and
        (u.region_code is distinct from 'ALL' or u.territory is not null)) for share of v,s,t) then
  if op in ('activate','withdraw') and duty_name='administrator'
    and actor_id<>o.approved_by and naxa_control_private.native_client_admin(actor_id,(auth.jwt()->>'session_id')::uuid) then
   if op='activate' and o.state='pending' and private.finance_control_ready(o) then
    if exists(select from naxa_control_private.account_decisions d join famille_core.client_app_access c using(user_id,app_id)
      where d.user_id=o.client and d.app_id=o.app and d.decision='granted' and d.actor=actor_id
        and c.status='granted' and c.granted_by=actor_id and c.revoked_at is null for share of d,c) then
     insert into private.finance_status_rights(site,actor,purpose,start_at,ends_at)
     select o.site,o.client,k,clock_timestamp(),o.valid_until from unnest(array['plan','health']) k
     where k='plan' or o.purpose_health;
     update private.finance_control_order set state='active' where id=o.id;
     ok:=true;
    end if;
   elsif op='withdraw' and o.state='active' then
    update private.finance_status_rights set revoked=clock_timestamp()
     where site=o.site and actor=o.client and purpose in ('plan','health') and revoked is null;
    update private.finance_control_order set state='revoked' where id=o.id;
    ok:=true;
   end if;
  elsif o.state='active' and private.finance_control_ready(o) and exists(
    select from famille_core.client_app_access where user_id=o.client and app_id=o.app and status='granted' and revoked_at is null for share)
    and exists(select from private.finance_status_rights r where r.actor=o.client and r.site=o.site and r.revoked is null
    and r.start_at<=clock_timestamp() and r.ends_at>clock_timestamp()
    and r.purpose=case when op='health' then 'health' else 'plan' end for share) then
   select * into strict h from private.finance_status_reading where site=o.site and revision=o.revision;
   if op='plan' and duty_name='finance' and naxa_control_private.scoped_active_app(o.app) then
    data:=jsonb_build_object('plan',h.plan,'allowance',h.allowance,'monthly_base_xaf',h.base);ok:=true;
   elsif op='health' and duty_name='technical' and o.purpose_health and h.candidate>0
     and h.capacity>0 and h.consumed between 0 and h.capacity and h.incidents>=0 and h.failures>=0 and h.queued>=0 then
    data:=jsonb_build_object('candidate',h.candidate,'free',h.capacity-h.consumed,'queued',h.queued,
      'excess',greatest(0,h.queued-h.capacity+h.consumed),'incidents',h.incidents,'failures',h.failures);ok:=true;
   elsif op='support' and duty_name='support' and naxa_control_private.scoped_active_app(o.app) then
    data:=jsonb_build_object('state',h.state);ok:=true;
   end if;
  end if;
 end if;
 insert into naxa_control_private.action_log(actor,action_code,target,reason)
 values(actor_id,'finance.'||op,ref,case when ok then 'allowed' else 'denied' end);
 if not ok then return '{"ok":false}'::jsonb;end if;
 return jsonb_build_object('ok',true,'revision',o.revision)||coalesce(data,'{}'::jsonb);
end $$;

-- Restricted service entry. The relay supplies the authenticated principal, never a caller-supplied actor.
create function private.finance_control_read(s uuid,kind text)
returns jsonb language plpgsql security definer set search_path=pg_catalog as $$
declare o private.finance_control_order; a uuid:=private.naxa_six_actor(); result jsonb; stop_at timestamptz; ttl integer;
begin
 select * into o from private.finance_control_order where site=s and client=a and state='active' for share;
 if not found or kind not in ('plan','health') or (kind='health' and not o.purpose_health)
   or not private.finance_control_ready(o) or not exists(
    select from famille_core.client_app_access where user_id=a and app_id=o.app and status='granted' and revoked_at is null for share)
 then raise insufficient_privilege;end if;
 result:=public.finance_scope(s,kind);
 if (result->>'revision')::int is distinct from o.revision then raise insufficient_privilege;end if;
 -- A cached metadata response must not extend beyond the shortest related grant.
 select min(least(o.valid_until,b.ends_at,ra.expires_at,g.ends_at)) into stop_at
 from famille_core.subscriptions b
 join famille_core.memberships m on m.organization_id=o.org and m.app_id=o.app and m.user_id=a and m.status='active'
 join famille_core.role_assignments ra on ra.membership_id=m.id and ra.organization_id=o.org and ra.app_id=o.app and ra.location_id=s
 join famille_private.account_app_access g on g.user_id=a and g.app_code='naxa_finance' and g.organization_id=o.org
  and g.location_id=s and g.role_code=ra.role_code
 where b.id=o.subscription and b.app_id=o.app and b.organization_id=o.org
 and ra.status='active' and g.status='active' and ra.starts_at<=clock_timestamp() and g.starts_at<=clock_timestamp()
 and (ra.expires_at is null or ra.expires_at>clock_timestamp()) and (g.ends_at is null or g.ends_at>clock_timestamp());
 if stop_at is null or stop_at<=clock_timestamp() then raise insufficient_privilege;end if;
 ttl:=least((result->>'ttl_ms')::integer,floor(extract(epoch from stop_at-clock_timestamp())*1000));
 if ttl<1 then raise insufficient_privilege;end if;
 result:=jsonb_set(result,'{ttl_ms}',to_jsonb(ttl));
 insert into naxa_control_private.action_log(actor,action_code,target,reason) values(a,'finance.read.'||kind,o.id,'allowed');
 return result;
end $$;
revoke all on function private.finance_control_ready(private.finance_control_order),private.finance_control_staff(uuid,text,integer),
 private.finance_control_read(uuid,text) from public,anon,authenticated;

-- Observe the existing decision in the same transaction. Never create an approval from Finance.
create function private.finance_after_decision() returns trigger language plpgsql security definer set search_path=pg_catalog as $$
declare o private.finance_control_order;
begin
 if tg_table_schema<>'naxa_control_private' or tg_table_name<>'account_decisions' or tg_op<>'INSERT' then raise insufficient_privilege;end if;
 select * into o from private.finance_control_order where app=new.app_id and client=new.user_id for update;
 if not found then return new;end if;
 if new.actor is distinct from auth.uid() then raise insufficient_privilege;end if;
 if new.decision='granted' then
  if private.finance_control_staff(o.id,'activate',o.revision)->>'ok' is distinct from 'true' then
   raise insufficient_privilege;
  end if;
 elsif new.decision='revoked' and o.state='pending' then
  update private.finance_control_order set state='revoked' where id=o.id;
  insert into naxa_control_private.action_log(actor,action_code,target,reason) values(new.actor,'finance.decline',o.id,'allowed');
 end if;
 return new;
end $$;
revoke all on function private.finance_after_decision() from public,anon,authenticated;
