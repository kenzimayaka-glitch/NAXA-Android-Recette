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
        record=dict(product=PRODUCT,source=SOURCE,androidTree=TREE,code=36,status="INACTIVE_REVIEW",roles=roles,
             evidence=evidence,forbiddenPins={k:digest(os.urandom(32)) for k in ["apkPublicKey","tlsJoin","tlsNotice"]},
             registry="test-directory",workerFiles={n:digest(Path(n).read_bytes()) for n in ("edge.mjs","join.mjs","notice.mjs")})
        def save():
            raw=json.dumps(record).encode()
            (root/"review.json").write_bytes(raw)
            return digest(raw)
        for field,outsider in [("source","1defba4955d7f4b41c3544c8b66a6dcb4905e8ee"),("androidTree","4562f9dc3a3a3150cc91c5745981e8229a66c577"),("source","26fe887030739f3cf627a293cd83ad3e9b16adc8"),("androidTree","a040a4b416aa18bb3be88792cf9763b8c362e0a2"),("code",35),("source","3bf6ac6bc239b16e3ea9bcac0d0145edb697b03c"),("androidTree","7675b07161f8ba1f4c974b4f7a73648cc9d0444f")]:
            saved=record[field]
            record[field]=outsider
            no(lambda:materialize(root,save(),now))
            record[field]=saved
        print("OLD_PROFILE_REFUSED",flush=True)
        print("BEFORE_PRICE_GRID_REFUSED",flush=True)
        pin=save()
        (root/"anchor").write_text(pin)
        import subprocess
        subprocess.run(["bash","wrangler-owner.sh",str(root),str(root/"anchor")],check=True)
        dst=root/"out"
        main(root,dst,pin)
        p=json.loads((dst/"profile.inactive.json").read_text())
        assert not p["activation"] and not p["dispatch"] and not p["signing"] and len([x for x in p["properties"].values() if x])==4
        conf={}
        for role in roles:
            x=json.loads((dst/("wrangler."+role.lower()+".json")).read_text())
            assert not x["routes"] and not x["workers_dev"] and not x["preview_urls"] and not x["observability"]["enabled"]
            conf[role]=x["vars"]
check()
