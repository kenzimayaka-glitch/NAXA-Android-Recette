begin;
create role authenticated nologin;create role anon nologin;create role service_role nologin;
create schema private; create schema famille_core; create schema famille_private; create schema naxa_control_private;
create table famille_core.applications(id uuid primary key,code text,status text,display_name text);
create table famille_core.organizations(id uuid primary key,status text,deleted_at timestamptz);
create table famille_core.organization_apps(organization_id uuid,app_id uuid,status text);
create table famille_core.memberships(id uuid,user_id uuid,organization_id uuid,app_id uuid,status text);
create table famille_core.client_app_access(user_id uuid,app_id uuid,status text,granted_by uuid,granted_at timestamptz,revoked_at timestamptz,primary key(user_id,app_id));
create table famille_core.role_assignments(membership_id uuid,app_id uuid,organization_id uuid,location_id uuid,role_code text,status text,starts_at timestamptz,expires_at timestamptz);
create table famille_private.account_app_access(user_id uuid,app_code text,organization_id uuid,location_id uuid,role_code text,status text,starts_at timestamptz,ends_at timestamptz);
create table famille_core.plans(id uuid primary key,app_id uuid,name text,amount_fcfa integer,billing_period text,status text);
create table famille_core.subscriptions(id uuid primary key,organization_id uuid,app_id uuid,plan_id uuid,status text,starts_at timestamptz,ends_at timestamptz,created_at timestamptz);
alter table famille_core.role_assignments add column revoked_at timestamptz;
create table famille_core.locations(id uuid,organization_id uuid,status text,deleted_at timestamptz);
create table naxa_control_private.account_decisions(user_id uuid,app_id uuid,actor uuid,decision text,decided_at timestamptz);
create table private.finance_access(actor uuid,site uuid,can_write boolean,valid_until timestamptz,primary key(actor,site));
create table private.finance_terms(actor uuid,site uuid,edition text);
create table private.finance_extract_receipts(receipt uuid primary key,site uuid,actor uuid,since date,digest text,line_items boolean,size_bytes integer);
create table private.finance_source_grants(site uuid,actor uuid,file_id uuid,starts timestamptz,ends timestamptz,revoked timestamptz);
create table private.finance_source_files(id uuid,site uuid,family text,as_of date,currency text,amount bigint,evidence uuid,digest text,checked_at timestamptz,checked_by uuid,valid_until timestamptz);
create table private.finance_source_reviews(file_id uuid,site uuid,reviewer uuid,proof uuid);
create function private.naxa_six_actor() returns uuid language sql as $$select nullif(current_setting('fixture.subject',true),'')::uuid$$;
create function private.finance_no_history_edit() returns trigger language plpgsql as $$begin raise insufficient_privilege;end$$;
create function private.finance_record_change() returns trigger language plpgsql as $$begin return new;end$$;
create function public.finance_extract(s uuid,first_date date,op text,target text,ref uuid) returns jsonb language plpgsql as $$
declare j jsonb;begin
select to_jsonb(r) into j from private.finance_extract_receipts r where r.site=s and r.actor=private.naxa_six_actor() and r.receipt=ref and r.since=first_date and op='verify' and target='account-vault';
if not found then raise insufficient_privilege;end if;return j;end$$;
