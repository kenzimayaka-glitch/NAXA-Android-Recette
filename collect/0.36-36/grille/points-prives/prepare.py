"""Offline only. No token, URL discovery, key creation, deployment, or implicit approval."""
import sys, json, time, re, os, hashlib, base64, shutil
from pathlib import Path
from admission import Endorsement, check_profile, EMPTY, fingerprint
from authority import require, PRODUCT
from raccord import parameters
from cryptography.hazmat.primitives.serialization import load_der_public_key, Encoding, PublicFormat

SOURCE="1defba4955d7f4b41c3544c8b66a6dcb4905e8ee"
TREE="4562f9dc3a3a3150cc91c5745981e8229a66c577"
ROLES=("JOIN","NOTICE")
def digest(s):return hashlib.sha256(s).hexdigest()
def name(v):return isinstance(v,str) and bool(re.fullmatch(r"[a-z][a-z0-9-]{1,60}[a-z0-9]",v))
def sha(v):return isinstance(v,str) and bool(re.fullmatch(r"[a-f0-9]{64}",v))
def materialize(root,pinned,now):
    raw=(root/"review.json").read_bytes()
    require(sha(pinned) and digest(raw)==pinned)
    x=json.loads(raw)
    require(set(x)=={"product","source","androidTree","code","status","evidence","forbiddenPins","registry","roles","workerFiles"})
    require((x["product"],x["code"],x["source"],x["androidTree"],x["status"])==(PRODUCT,36,SOURCE,TREE,"INACTIVE_REVIEW"))
    proof=x["evidence"]
    require(set(proof)==set("freeExistingInfrastructure networkIsolation denyByDefault deviceEnrollment privateRevocation nonExportableVault noNewIAM rollback noPublicIngress originControl".split()))
    require(all(sha(v) for v in proof.values()))
    for tag,h in proof.items():
        require(digest((root/(tag+".evidence")).read_bytes())==h)
    require(name(x["registry"]) and set(x["roles"])==set(ROLES))
    excluded=x["forbiddenPins"]
    require(set(excluded)=={"apkPublicKey","tlsJoin","tlsNotice"} and all(sha(v) for v in excluded.values()))
    require(set(x["workerFiles"])=={"edge.mjs","join.mjs","notice.mjs"})
    for n,h in x["workerFiles"].items():
        require(sha(h) and digest(Path(__file__).with_name(n).read_bytes())==h)
    trust=[]; keyring={}; expected={}; configs={}; names={x["registry"]}; refs=set()
    for role in ROLES:
        item=x["roles"][role]
        require(set(item)=={"host","keyVersion","pin","until","provider","worker","evidence","deployment"})
        require(sha(item["evidence"]) and item["deployment"]=="NO_ROUTE")
        require(digest((root/(role+".evidence")).read_bytes())==item["evidence"])
        until=item["until"]
        require(type(until) is int and now<until<2**40)
        require(item["worker"].startswith("naxa-collect-"+role.lower()+"-"))
        for k in ("worker","provider"):
            require(name(item[k]) and item[k] not in names)
            names.add(item[k])
        host,version,pin=item["host"],item["keyVersion"],item["pin"]
        require(sha(pin) and re.fullmatch("[A-Za-z0-9._-]{1,128}",version) and version not in refs)
        refs.add(version)
        rawkey=(root/(role+".spki.der")).read_bytes()
        pub=load_der_public_key(rawkey)
        require(rawkey==pub.public_bytes(Encoding.DER,PublicFormat.SubjectPublicKeyInfo))
        keyring[(PRODUCT,role,version)]=pub
        expected[role]=(host,version,pin)
        trust.append(Endorsement(role,host,pin,SOURCE,TREE,until,True,True))
    props=parameters(expected,lambda *args:keyring[args],list(excluded.values()))
    cfg={**props,**{k:"" for k in EMPTY}}
    require(check_profile(x,cfg,trust,now)=="FORMAT_ONLY")
    for role in ROLES:
        rec=x["roles"][role]; other="NOTICE" if role=="JOIN" else "JOIN"
        configs[role]={"name":rec["worker"],"main":role.lower()+".mjs","compatibility_date":"2025-04-01",
          "workers_dev":False,"preview_urls":False,"routes":[],"observability":{"enabled":False},
          "services":[{"binding":"REGISTRY","service":x["registry"]},{"binding":"PROVIDER","service":rec["provider"]}],
          "vars":{"ROLE":role,"PRODUCT":PRODUCT,"HOST":rec["host"],"OTHER_HOST":x["roles"][other]["host"],
                  "VERIFIER_SPKI":props["NAXA_COLLECT_"+role+"_SPKI"],"EXPIRES_MS":str(rec["until"]*1000),
                  "REVIEW_SHA256":pinned}}
    return configs,{"source":SOURCE,"androidTree":TREE,"profileReview":pinned,"properties":cfg,
        "activation":False,"dispatch":False,"signing":False,"firstJoin":True}
def main(root,dest,review_digest):
    configs,profile=materialize(root,review_digest,int(time.time()))
    os.umask(0o077)
    dest.mkdir(mode=0o700,exist_ok=False)
    try:
        for n in ("edge.mjs","join.mjs","notice.mjs"):
            shutil.copyfile(Path(__file__).with_name(n),dest/n)
        for role,c in configs.items():
            (dest/("wrangler."+role.lower()+".json")).write_text(json.dumps(c,sort_keys=True))
        (dest/"profile.inactive.json").write_text(json.dumps(profile,sort_keys=True))
    except Exception:
        shutil.rmtree(dest)
        raise
if __name__=="__main__":
    try:
        require(len(sys.argv)==4)
        main(Path(sys.argv[1]),Path(sys.argv[2]),sys.argv[3])
    except Exception:
        raise SystemExit("CLOSED: no verified offline review or invalid destination") from None
    print("OFFLINE_FORMAT_ONLY_NO_ROUTE")
