import os,sys,subprocess,json
from urllib.parse import urlparse
from adapter import adapt
from pathlib import Path
db=os.environ["DB_URL"]
u=urlparse(db)
assert not sys.flags.optimize and os.environ["GITHUB_REPOSITORY"]=="kenzimayaka-glitch/NAXA"
assert os.environ["RUNNER_ENVIRONMENT"]=="github-hosted" and u.hostname=="127.0.0.1" and u.port==54322 and u.path=="/postgres" and not u.query
def run(q):
    p=subprocess.run(["psql",db,"-XqAt","-v","ON_ERROR_STOP=1","-v","VERBOSITY=verbose"],input=q,text=True,capture_output=True,timeout=60)
    if p.returncode:
        import re
        for state in re.findall(r'ERROR: +([A-Z0-9]{5}):',p.stderr):print("SQLSTATE",state)
        raise RuntimeError()
    return p.stdout.strip()
read=lambda p:Path(p).read_text()
contract,desk=adapt()
delta=contract+desk+'\n'+read('database/045_collect_retained_records.sql')+'\n'+read('database/046_collect_channel_evidence.sql')
old=read("tests/catalogue_029.sql").strip().rstrip(";")
alt=old.replace("'028','prérequis','table','private.collect_lab_finance','site uuid,expires timestamptz','',''", "'revue','prérequis','table','private.collect_desk_mandates','site uuid,branch text,till text,ref text,actor uuid,issuer uuid,member_role text,evidence_ref text,may_ack bool,valid_from timestamptz,valid_until timestamptz,withdrawn_at timestamptz','site,branch,till,ref,actor',''")
assert 'collect_lab_finance' not in alt and 'collect_desk_mandates' in alt
def catalogue(q):
    return 'select json_agg(t) from (\n'+q+'\n) t;'
before=run(catalogue(old))
assert sum(x['present'] for x in json.loads(before))==19
assert run("select to_regclass('private.collect_desk_mandates') is null and not exists(select 1 from private.collect_lab_finance)")=='t'
guards="""
do $test$
declare rec record; r text; dest oid;
begin
 if exists(select from private.collect_desk_mandates) or exists(select from private.collect_lab_finance) then raise exception 'not empty'; end if;
 for rec in select * from review_inventory loop
   if rec.nature='table' then
     dest=to_regclass(rec.objet);
     if not exists(select from pg_class where oid=dest and relowner=current_user::regrole and relrowsecurity) then raise exception 'owner';end if;
   elsif rec.nature='fonction' and rec.objet<>'auth.uid()' then
     dest=to_regprocedure(rec.objet);
     if not exists(select from pg_proc where oid=dest and proowner=current_user::regrole) then raise exception 'owner';end if;
     if rec.usage_objet='création' then
       foreach r in array array['anon','authenticated','service_role'] loop
          if has_function_privilege(r,dest,'EXECUTE') then raise exception 'acl';end if;
       end loop;
     end if;
   elsif rec.nature='déclencheur' then
     if not exists(select from pg_trigger where tgrelid=to_regclass(split_part(rec.objet,'.',1)||'.'||split_part(rec.objet,'.',2)) and tgname=split_part(rec.objet,'.',3) and tgenabled in ('A','O')) then raise exception 'trigger';end if;
   end if;
 end loop;
 if auth.uid() is not null then raise exception 'identity';end if;
 foreach r in array array['READ','ACK'] loop
   begin
     perform public.collect_desk(null,r,'{}'::jsonb);
     raise exception 'unexpected access';
   exception when insufficient_privilege then null;
   end;
 end loop;
end
$test$;
"""
result=run("begin;set local lock_timeout='2s';\n"+delta+"\ncreate temporary table review_inventory as\n"+alt+";\n"+guards+"\nselect json_agg(t) from review_inventory t;rollback;")
rows=json.loads(result)
assert len(rows)==48 and all(x['present'] for x in rows)
assert all(x['rls'] and x['sans_acces_direct'] and x['forme'] for x in rows if x['nature']=='table')
assert all(x['forme'] and not x['execution_anon'] for x in rows if x['nature']=='fonction')
assert sum(x["nature"]=="déclencheur" for x in rows)==14
assert run(catalogue(old))==before
assert run("select to_regclass('private.collect_desk_mandates') is null and not exists(select 1 from private.collect_lab_finance)")=='t'
print("Collect isolated adapter 48 owner RLS ACL 14 triggers 2 denials rollback")
