"""Transform the pinned lab source in memory. No access provisioning, grants or publisher."""
import hashlib,re,pathlib
def adapt():
    src=pathlib.Path('database/044_collect_desk.sql').read_bytes()
    assert hashlib.sha1(b'blob '+str(len(src)).encode()+b'\0'+src).hexdigest()=='1b62107f81dbedbc5905633b67d5d0fc2e4ebab9'
    sql=src.decode()
    def sub(a,b):
        nonlocal sql
        assert sql.count(a)==1
        sql=sql.replace(a,b)
    sub("or not exists(select 1 from private.collect_lab_finance lab where lab.site=s and lab.expires>clock_timestamp()) ","")
    sub("tm.edition='collect-lab-20261225.1'","tm.edition='collect-org-20261225.1'")
    sub("select least(c.expires,x.valid_until) into until_at","select least(c.expires,x.valid_until,mandate.valid_until) into until_at")
    sub(" where m.site=s and m.actor=a", """
 join private.collect_desk_mandates mandate on
   (mandate.site,mandate.branch,mandate.till,mandate.ref,mandate.actor,mandate.member_role)
   =(c.site,c.branch,c.till,c.ref,a,m.role)
   and mandate.issuer<>a and mandate.withdrawn_at is null
   and mandate.valid_from<=clock_timestamp() and mandate.valid_until>clock_timestamp()
   and (op='READ' or mandate.may_ack)
 where m.site=s and m.actor=a""")
    sub('for share of x,m,t,b,r,tm;', 'for share of x,m,t,b,r,tm,mandate;')
    for condition in ('least(until_at,p.valid_until)<=clock_timestamp()', "until_at-atime<interval '1 second'"):
        sub('if '+condition+' then','if private.collect_allowed(s) is not true or private.collect_reserved(s) is not false or '+condition+' then')
    for schema in ('private','public'):
        sub('grant execute on function '+schema+'.collect_desk(uuid,text,jsonb) to authenticated;',
            'revoke all on function '+schema+'.collect_desk(uuid,text,jsonb) from authenticated,service_role;')
    contract="""
create table private.collect_desk_mandates(
 site uuid not null, branch text not null, till text not null, ref text not null,
 actor uuid not null, issuer uuid not null, member_role text not null,
 evidence_ref text not null check(evidence_ref ~ '^[A-Z0-9_-]{3,40}$'),
 may_ack boolean not null default false,
 valid_from timestamptz not null,valid_until timestamptz not null,withdrawn_at timestamptz,
 primary key(site,branch,till,ref,actor),unique(site,evidence_ref),
 foreign key(site,branch) references private.collect_branches(site,code),
 foreign key(site,till) references private.collect_tills(site,code),
 foreign key(site,actor) references private.collect_members(site,actor),
 check(isfinite(valid_from) and isfinite(valid_until) and valid_from<valid_until),
 check(issuer<>actor and member_role in ('ADMIN','AGENT')),
 check(withdrawn_at is null or isfinite(withdrawn_at))
);
alter table private.collect_desk_mandates enable row level security;
revoke all on private.collect_desk_mandates from public,anon,authenticated,service_role;
"""
    assert 'collect_lab_finance' not in sql and 'collect-lab-' not in sql
    assert not re.search(r'(?im)^\s*grant\s',sql)
    return contract,sql
