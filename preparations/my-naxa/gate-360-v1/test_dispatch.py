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

from prepare import pack
import datetime as dt, base64, subprocess, hashlib
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey
from cryptography.hazmat.primitives import serialization as ser
def exercise(tmp):
    run=os.environ["GITHUB_RUN_ID"]
    revision="3"*40
    now=int(time.time())
    key=X25519PrivateKey.generate()
    pub=key.public_key().public_bytes(ser.Encoding.Raw,ser.PublicFormat.Raw).hex()
    receiver=dict(name="mn-receive-"+pub,expired=False,size_in_bytes=128,workflow_run=dict(id=int(run),head_sha=revision))
    job=dict(id=int(run),head_branch="main",run_attempt=1,
        path=".github/workflows/my-naxa-gate.yml",status="in_progress",event="workflow_dispatch",head_sha=revision,
        head_repository=dict(full_name="kenzimayaka-glitch/NAXA"),repository=dict(full_name="kenzimayaka-glitch/NAXA"))
    event=tmp/'event.json'
    event.write_text(json.dumps(dict(before="2"*40,after=revision,forced=False)))
    settings=dict(GITHUB_REPOSITORY="kenzimayaka-glitch/NAXA",GITHUB_REF="refs/heads/main",GITHUB_RUN_ATTEMPT="1",
       GITHUB_EVENT_NAME="push",GITHUB_EVENT_PATH=str(event),PARENT="2"*40,GITHUB_SHA=revision,
       RUNNER_TEMP=str(tmp),EXPECTED=BASE,OPERATION="inspect",CF_ACCOUNT="1"*32,CF_TOKEN="test-only")
    a=Factory()
    def cf(account,token,path,method="GET"):
        assert method=="GET"
        return a.read(path)
    with patch.dict(os.environ,settings),patch.object(g,'api_call',cf):
        g.runtime()
        assert a.reads==2 and a.upload==0 and a.rollbacks==0
        ok("actual_runtime_read_only")
        os.environ["GITHUB_RUN_ATTEMPT"]="2"
        refuse(g.runtime,"ORIGIN")
        os.environ["GITHUB_RUN_ATTEMPT"]="1"
        os.environ["OPERATION"]="publish-360"
        refuse(g.runtime,"PUSH")
        os.environ["OPERATION"]="inspect"
        os.environ["PARENT"]="0"*40
        refuse(g.runtime,"PUSH")
        ok("rerun_scope_parent")
    review=dict(head=revision,project=PORT,edge_observed=now,reviewed_at=now,preview_manifest=g.STATIC,
       preview_protected=True,no_pending=True,rollback_confirmed=True,operation="publish-360",deployment=BASE,
       audit=dict(observed=dt.datetime.now(dt.timezone.utc).isoformat(),events_since_approval=0,pending_material=0,
          requests=2,revoked=2,enabled=0,windows=0,synthetic_identities=0),
       edge=dict(slug='naxa-control-360',status="ACTIVE",version=5,verify_jwt=True,ezbr_sha256=g.STAFF_SHA))
    p=subprocess.Popen([sys.executable,"-BI","seal.py"],stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.DEVNULL)
    sender=p.stdout.readline().decode().strip()
    review['sender']=sender
    def package(doc=review,j=job,rc=receiver):
        return pack("publish-360",run,sender,rc,j,index,archive,doc)
    refuse(lambda:package(j=dict(job,head_branch="other")),"RUN")
    refuse(lambda:package(rc=dict(receiver,expired=True)),"RECEIVER")
    refuse(lambda:package(doc=dict(review,edge_observed=now-680)),"EXPIRED")
    refuse(lambda:package(doc=dict(review,audit=dict(review["audit"],pending_material=1))),"AUDIT")
    refuse(lambda:package(doc=dict(review,preview_protected=False)),"ADMISSION")
    refuse(lambda:package(doc=dict(review,edge=dict(review["edge"],verify_jwt=False))),"STAFF_RECEIPT")
    ok("prepare_provenance_and_staff_drift")
    receive=pack("receive",run,sender,receiver,job,index,review=dict(review,operation="receive"))
    assert set(json.loads(receive))=={"360.sha256"}
    ok("receive_omits_archive")
    body=package()
    wire,_=p.communicate((run+" "+pub+"\n"+str(len(body))+"\n").encode()+body,timeout=15)
    assert p.returncode==0 and len(wire)<1000000
    ok("sender_binary_framing")
    incoming=wf.split("          import sys, pathlib, os, time, urllib.request",1)[1].split("\n          PY\n",1)[0]
    import textwrap,urllib.request
    script=textwrap.dedent("          import sys, pathlib, os, time, urllib.request"+incoming)
    class Local:
        def open(self,req,timeout):
            assert req.full_url.startswith("https://api.github.com/repos/kenzimayaka-glitch/NAXA/contents/mn-"+run+".sealed?")
            return io.BytesIO(wire)
    def load_wire(expected):
        (tmp/'receiver.pem').write_bytes(key.private_bytes(ser.Encoding.PEM,ser.PrivateFormat.PKCS8,ser.NoEncryption()))
        with patch.dict(os.environ,dict(settings,OPERATION="publish-360",GH_TOKEN="test-only",AUTHORIZED_SENDER=expected)),patch.object(urllib.request,"build_opener",return_value=Local()):
            exec(compile(script,'receiver','exec'),{})
    try: load_wire('f'*64)
    except SystemExit as e:assert e.code==1
    else:raise AssertionError
    assert not (tmp/"360.zip").exists()
    ok("receiver_rejects_wrong_sender")
    load_wire(sender)
    assert (tmp/'360.zip').read_bytes()==archive and not (tmp/'receiver.pem').exists()
    ok("receiver_exact_bytes")
    settings.update(GITHUB_EVENT_NAME="workflow_dispatch",OPERATION="publish-360")
    def dispatch(rev):
        event.write_text(json.dumps(dict(inputs=dict(revision=rev,operation='publish-360',deployment=BASE))))
    dispatch("4"*40)
    with patch.dict(os.environ,settings):refuse(g.runtime,"DISPATCH")
    ok("dispatch_head_bound")
    dispatch(revision)
    def run_cli(args,**kw):
        assert len(list((Path(kw["cwd"])/"dist").rglob("*.*")))==34
        a.publish()
        a.current["deployment_trigger"]["metadata"]["commit_message"]="My NAXA 360 run "+run
        return NS(returncode=0)
    # Default parameters in flow retain original static and staff functions.
    saved=g.sha
    baseline={("/" if k=="index.html" else "/"+k):v for k,v in g.PRIOR.items()}
    def get(host,method,path,h):
        if host==PORT:
            if method=="POST":return 401,{},b""
            return (204,{"vary":"Origin","access-control-allow-origin":ORIGIN},b"") if h["Origin"]==ORIGIN else (403,{},b"")
        assert method=="GET" and host in (DOMAIN,BASE[:8]+"."+DOMAIN,uid[:8]+"."+DOMAIN)
        if not a.upload:
            data=json.dumps({"commit":OLD}).encode() if path=="/"+MANIFEST else ("fixture-"+path).encode()
            stubs[data]=baseline[path]
        else:
            with zipfile.ZipFile(io.BytesIO(archive)) as z:data=z.read(path[1:] or "index.html")
        return 200,{"cache-control":"no-cache, must-revalidate"},data
    stubs={}
    with patch.dict(os.environ,settings),patch.object(g,"api_call",cf),patch.object(g,"http",get),patch.object(g,"sha",lambda b:stubs.get(b,saved(b))),patch.object(g.subprocess,"run",run_cli):
        g.runtime()
    assert a.upload==1 and not a.rollbacks
    ok("dispatch_chain_to_verified_mock")
def check_all():
    with tempfile.TemporaryDirectory() as p:exercise(Path(p))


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
