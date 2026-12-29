import sys,os,pathlib,re,json,io,tempfile,time,zipfile,contextlib,traceback,socket
from unittest.mock import patch
import gate as g
from gate import BASE,OLD,NEW,BRANCH,DOMAIN,PORT,ORIGIN,Stop,MANIFEST
from pathlib import Path
from types import SimpleNamespace as NS
uid="71af89ff-551d-4143-9d93-665fbfad6abb"
index=Path("360.sha256").read_bytes()
archive=Path("360.zip").read_bytes()
wf=Path("deploy.yml.in").read_text()
n=0
def ok(case):
    global n
    n+=1
    print("MN_PASS",case)
def refuse(fn,code):
    try:fn()
    except Stop as e:
        assert str(e)==code
    else:raise AssertionError
def row(i=BASE,sha=OLD,status="success",ref=BRANCH):
    return dict(id=i,environment='production',latest_stage=dict(status=status),deployment_trigger=dict(metadata=dict(commit_hash=sha,branch=ref,commit_message="confirmed")))
def target():return row(uid,NEW)
class Factory:
    def __init__(self):
        self.current=row()
        self.rows=[row("10000000-0000-4000-8000-%012d"%i,"d"*40) for i in range(33)]+[self.current]
        self.reads=0
        self.upload=0
        self.rollbacks=0
        self.verify=[]
        self.stage=lambda:None
    def read(self,path):
        if path=="":
            self.reads+=1
            return {"result":dict(name="naxa-control",production_branch=BRANCH,subdomain=DOMAIN,canonical_deployment=self.current)}
        p=int(re.search(r"page=(\d+)",path)[1])
        return {"result":self.rows[(p-1)*25:p*25],"result_info":{"page":p,"total_count":len(self.rows)}}
    def publish(self):
        self.upload+=1
        self.current=target()
        self.rows.insert(0,self.current)
        return uid
    def restore(self):
        self.rollbacks+=1
        self.current=row()
    def execute(self,action='publish-360',expected=BASE,verify=None,publisher=None):
        g.flow(action,expected,self.read,self.stage,publisher or self.publish,self.restore,index,
            verify or (lambda k,m:self.verify.append((k,len(m)))),lambda:None)
def check_all():
    assert "    environment: production" in wf and "workflow_dispatch:" in wf and "cancel-in-progress: false" in wf
    assert "actions/checkout" not in wf and "pull_request" not in wf and "write-all" not in wf
    assert "github.run_attempt == '1'" in wf and "github.sha == inputs.revision" in wf
    assert "github.event.before == '__EXPECTED_MAIN_SHA__'" in wf and 'refs/heads/main' in wf
    assert "permissions:\n  contents: read" in wf and "group: my-naxa-web-production" in wf
    assert not any(s in wf for s in ["id-token: write","CLOUDFLARE_EMAIL","SUPABASE_PAT","SERVICE_ROLE","android-protected-sign"])
    src=Path('gate.py').read_text().strip()
    assert '\n'.join('          '+l for l in src.splitlines()) in wf
    ok("workflow_contract_and_source")
    with tempfile.TemporaryDirectory() as p:
        idx=g.unpack(archive,index,Path(p))
        assert len(idx)==35
        assert any(b'data-control360' in (Path(p)/x).read_bytes() for x in idx if x.startswith("assets/Control360Panel-"))
        assert json.loads((Path(p)/MANIFEST).read_text())["commit"]==NEW
        ok("approved_360_archive_35")
        refuse(lambda:g.unpack(archive[:-1]+bytes([archive[-1]^1]),index,Path(p)),"ARCHIVE")
        refuse(lambda:g.files(index+b"x"),"INDEX")
        ok("archive_index_integrity")
        seen=[]
        def fixture(host,method,path,headers):
            assert method=="GET" and "Authorization" not in headers
            seen.append((host,path))
            return 200,{"cache-control":"no-cache, must-revalidate"},(Path(p)/(path[1:] or "index.html")).read_bytes()
        with patch.object(g,"http",fixture):
            g.static(uid,idx)
            assert len(seen)==68 and len(set(seen))==68
        ok("both_domains_34_each")
        with patch.object(g,"http",lambda *a:(302,{},b"")):
            refuse(lambda:g.static(uid,idx),"STATIC")
        with patch.object(g,"http",lambda *a:(200,{},(Path(p)/MANIFEST).read_bytes())):
            refuse(lambda:g.static(uid,idx),"CACHE")
        ok("redirect_and_stale_cache")
    a=Factory();a.execute("inspect")
    assert not a.upload and not a.rollbacks and not a.verify
    ok("p0_read_only_paginated_rollback")
    a=Factory();a.rows[30]["latest_stage"]["status"]="active"
    refuse(a.execute,"BUSY");assert not a.upload
    ok("busy_page_two")
    a=Factory();a.rows.pop()
    refuse(a.execute,"RESTORE")
    ok("no_baseline")
    a=Factory();a.current=row(uid,"c"*40)
    refuse(a.execute,"DRIFT")
    a=Factory();a.current=row(BASE,OLD,ref="main")
    refuse(a.execute,"CANONICAL")
    ok("wrong_commit_or_branch")
    a=Factory();a.rows[26]=target()
    refuse(a.execute,"PRIOR_TARGET");assert not a.upload
    ok("previous_target_stops")
    a=Factory();a.stage=lambda:a.rows.append(row(uid,"c"*40))
    refuse(a.execute,"STALE_AFTER_STAGE");assert not a.upload
    ok("stage_race")
    a=Factory();refuse(lambda:a.execute(expected=uid),"STALE")
    refuse(lambda:a.execute("services"),"MODE")
    refuse(lambda:a.execute("receive"),"NOT_DEPLOYED")
    assert not a.upload
    ok("scope_and_expected_id")
    a=Factory();a.execute()
    assert a.upload==1 and not a.rollbacks and a.verify==[(BASE,5),(uid,35)]
    a.execute(expected=uid)
    assert a.upload==1
    ok("publish_once_and_receive")
    a=Factory()
    def lost():
        a.publish()
        raise TimeoutError()
    refuse(lambda:a.execute(publisher=lost),"WRITE_UNCERTAIN_INSPECT_ONLY")
    a.execute("inspect")
    assert a.upload==1 and not a.rollbacks
    ok("lost_ack_no_repeat")
    a=Factory()
    def corrupt(i,idx):
        if i==uid:raise Stop("STATIC")
        assert idx==g.PRIOR
    refuse(lambda:a.execute(verify=corrupt),"VERIFICATION_FAILED_RESTORED")
    assert a.upload==a.rollbacks==1 and a.current["id"]==BASE
    ok("rollback_after_corrupt_response")
    a=Factory()
    def changed(i,idx):
        if i==uid:
            a.current=row()
            raise Stop("STATIC")
    refuse(lambda:a.execute(verify=changed),"RESTORE_RACE")
    assert not a.rollbacks
    ok("no_rollback_of_other_release")
    a=Factory();a.publish();a.execute("restore-360",uid)
    assert a.rollbacks==1 and a.verify==[(BASE,5)]
    ok("manual_rollback_fixed_destination")
    a=Factory();a.rows[28]=a.rows[0]
    refuse(a.execute,"PAGE_DRIFT")
    ok("unstable_pagination")
    def edge(host,m,path,h):
        assert host==PORT and path=="/functions/v1/naxa-control-360" and "Authorization" not in h
        if m=="OPTIONS":
            return (204,{"vary":"Origin","access-control-allow-origin":ORIGIN},b"") if h["Origin"]==ORIGIN else (403,{},b"")
        return (401,{"access-control-allow-origin":"*"},b"")
    with patch.object(g,"http",edge):g.staff()
    ok("staff_signed_out_web_native")
    for change,why in (("origin","STAFF_ORIGIN"),("cors","STAFF_FOREIGN"),("anon","STAFF_ANON")):
        def unsafe(host,m,path,h):
            if change=="origin":return 204,{"access-control-allow-origin":"*"},b""
            if change=="cors" and h.get("Origin")!=ORIGIN:return 403,{"access-control-allow-origin":"*"},b""
            if change=="anon" and m=="POST":return 200,{},b""
            return edge(host,m,path,h)
        with patch.object(g,"http",unsafe):refuse(g.staff,why)
    ok("reject_cors_or_jwt_regression")
    record=dict(version=5,sha256=g.STAFF_SHA,jwt=True,open_orders=0,windows=0,project=PORT,observed=int(time.time()),run=os.environ["GITHUB_RUN_ID"],preview=g.STATIC,rollback=BASE,reviewed=True)
    g.check_staff_receipt(record)
    for field,val in dict(jwt=False,windows=1,run="other",open_orders=1,project="other",observed=0,version=2,reviewed=False,sha256="old",preview="old",rollback=uid).items():
        refuse(lambda:g.check_staff_receipt(dict(record,**{field:val})),"STAFF_RECEIPT")
    ok("staff_receipt_11_drift_guards")
    calls=[]
    def api(host,method,path,headers):
        assert host=="api.cloudflare.com" and path.startswith("/client/v4/accounts/"+"1"*32+"/pages/projects/naxa-control")
        calls.append(method)
        return 200,{},b'{"success":true,"result":{}}'
    with patch.object(g,"http",api):
        g.api_call("1"*32,"dummy","")
        g.api_call("1"*32,"dummy","/deployments/"+BASE+"/rollback","POST")
        refuse(lambda:g.api_call("1"*32,"dummy","/deployments/"+uid+"/rollback","POST"),"NOT_ALLOWED")
        refuse(lambda:g.api_call("1"*32,"dummy","/../../accounts"),"NOT_ALLOWED")
    assert calls==["GET","POST"]
    ok("pinned_api_target")
    def cli(args,**kw):
        assert "--project-name=naxa-control" in args and "--branch="+BRANCH in args and "--commit-hash="+NEW in args
        assert "GH_TOKEN" not in kw["env"] and kw['stdout']==kw['stderr']==g.subprocess.DEVNULL
        return NS(returncode=0)
    a=Factory();a.publish()
    with patch.object(g.subprocess,"run",cli):
        assert g.wrangler("dummy","/tmp","1"*32,"dummy","confirmed",a.read)==uid
    ok("wrangler_args_and_correlation")

try:
    with patch.object(socket,"create_connection",side_effect=AssertionError("offline")),contextlib.redirect_stdout(io.StringIO()) as out:
        check_all()
    for line in out.getvalue().splitlines():
        if re.fullmatch(r"MN_PASS [a-z0-9_]+",line):print(line)
    print("MN_TESTS_OK",n)
except Exception as exc:
    print("MN_TEST_FAILURE",n,type(exc).__name__)
    for line in traceback.extract_tb(exc.__traceback__):
        if Path(line.filename).name in ("test_gate.py","gate.py"): print("MN_LINE",Path(line.filename).name,line.lineno)
    sys.exit(1)
