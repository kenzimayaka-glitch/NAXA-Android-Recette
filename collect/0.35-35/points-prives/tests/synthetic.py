import tempfile,sys,json,os,time,hashlib,base64,secrets
from pathlib import Path
from authority import Authority, PRODUCT, PATH, MIME
from admission import Boundary, TransportProof, FIELDS
from bench import Directory, Repo, Sign, uid
from raccord import SignPort,public
from prepare import main,materialize,digest,SOURCE,TREE

def no(fn):
    try:fn()
    except Exception:return
    raise AssertionError()
def check():
    with tempfile.TemporaryDirectory() as temp:
        root=Path(temp)
        def proof(name):
            raw=secrets.token_bytes(24)
            (root/(name+".evidence")).write_bytes(raw)
            return digest(raw)
        roles={}
        keys={}
        now=int(time.time())
        for role in ("JOIN","NOTICE"):
            key=Sign()
            keys[role]=SignPort(role,key.key.public_key(),key.sign)
            data=public(keys[role].key)
            (root/(role+".spki.der")).write_bytes(data)
            roles[role]=dict(host=role.lower()+".example.org",keyVersion=uid(),pin=digest(data),until=now+180,
                 provider=role.lower()+"-provider",worker="naxa-collect-"+role.lower()+"-fixture",evidence=proof(role),deployment="NO_ROUTE")
        evidence={tag:proof(tag) for tag in "freeExistingInfrastructure networkIsolation denyByDefault deviceEnrollment privateRevocation nonExportableVault noNewIAM rollback noPublicIngress originControl".split()}
        record=dict(product=PRODUCT,source=SOURCE,androidTree=TREE,code=35,status="INACTIVE_REVIEW",roles=roles,
             evidence=evidence,forbiddenPins={k:digest(os.urandom(32)) for k in ["apkPublicKey","tlsJoin","tlsNotice"]},
             registry="test-directory",workerFiles={n:digest(Path(n).read_bytes()) for n in ("edge.mjs","join.mjs","notice.mjs")})
        def save():
            raw=json.dumps(record).encode()
            (root/"review.json").write_bytes(raw)
            return digest(raw)
        pin=save()
        no(lambda:materialize(root,"0"*64,now))
        no(lambda:materialize(root,pin,now+180))
        for obj,k,v in [(roles["NOTICE"],"host",roles["JOIN"]["host"]),(record,"source","0"*40),
            (roles["NOTICE"],"pin",roles["JOIN"]["pin"]),(roles["JOIN"],"deployment","OPEN"),
            (evidence,"noNewIAM","0"*64),(record["forbiddenPins"],"tlsJoin",roles["JOIN"]["pin"]),
            (record["workerFiles"],"edge.mjs","0"*64),(roles["JOIN"],"provider",record["registry"])]:
            old=obj[k]; obj[k]=v
            no(lambda:materialize(root,save(),now))
            obj[k]=old
        assert pin==save()
        dst=root/"out"
        main(root,dst,pin)
        p=json.loads((dst/"profile.inactive.json").read_text())
        assert not p["activation"] and not p["dispatch"] and not p["signing"] and len([x for x in p["properties"].values() if x])==4
        conf={}
        for role in roles:
            x=json.loads((dst/("wrangler."+role.lower()+".json")).read_text())
            assert not x["routes"] and not x["workers_dev"] and not x["preview_urls"] and not x["observability"]["enabled"]
            conf[role]=x["vars"]
        d=Directory()
        db=Repo(":memory:")
        a=Authority(db,d,keys["JOIN"])
        ctx=d.transport
        src=TransportProof(d.subject,"JOIN",roles["JOIN"]["host"],uid(),uid(),now+180)
        boundary=Boundary({ctx:src}.get,time.time)
        ref=uid()
        messages=[]
        for i,op in enumerate(["REQUEST","STATUS","STATUS"]):
            if i==1:
                target=d.bind(ref)
                assert a.decide(d.staff,ref,"APPROVE",uid(),d.permit(ref,"APPROVE",target.stamp()))=="APPROVED"
            if i==2:assert a.decide(d.staff,ref,"WITHDRAW",uid(),d.permit(ref,"WITHDRAW",target.stamp()))=="REVOKED"
            req="\n".join(["collect-membership-v1",PRODUCT,op,ref,uid()])
            res,h=boundary.check_join(a,ctx,src.host,("POST",PATH,MIME,req.encode()))
            messages.append([req,dict(body=res.decode(),signature=h["X-Collect-Signature"])])
        db.conn.close()
        chal=uid()
        payload=b"Q"*(1024*1024+22)
        notice="\n".join(["collect-release-v1",PRODUCT,"commercial","published",chal,"36","0.36","26",str(len(payload)),digest(payload),
            "edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b",SOURCE,"LAB_ONLY","1","1","1","Banc","Bench"])
        signed=dict(body=notice,signature=base64.b64encode(keys["NOTICE"].sign(notice.encode())).decode())
        out=dict(config=conf,subject=d.subject,installation=src.device,session=src.session,messages=messages,challenge=chal,notice=signed)
        Path("case.json").write_text(json.dumps(out))
        print("FORMAT_ONLY_NO_ROUTE 10_REJECTIONS AUTHORITY_3",flush=True)
        import subprocess,uuid
        child=subprocess.Popen(["node","--experimental-global-webcrypto","probe.mjs"],stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
        for raw in child.stdout:
            nonce=raw.strip()
            assert len(nonce)==36 and str(uuid.UUID(nonce,version=4))==nonce
            m=notice.replace(chal,nonce)
            child.stdin.write(json.dumps(dict(body=m,signature=base64.b64encode(keys["NOTICE"].sign(m.encode())).decode()))+"\n")
            child.stdin.flush()
        assert child.wait(timeout=5)==0
        print("HANDLERS_PASS")
check()
