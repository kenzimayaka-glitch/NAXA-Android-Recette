"""Read-only, no network. Match a managed policy to a separately pinned review.
Never read a key, sign, publish, change policy or grant access.
Input directory remains in owner custody, outside source control.
"""
import hashlib, json, re, sys, time
from pathlib import Path
from cryptography import x509
from cryptography.hazmat.primitives.serialization import Encoding
from cryptography.x509.oid import ExtendedKeyUsageOID
from datetime import datetime, timezone
from prepare import materialize, sha, require, SOURCE, TREE

def unique(pairs):
    result={}
    for key,value in pairs:
        require(key not in result)
        result[key]=value
    return result

def read(root,name):
    f=root/name
    require(f.is_file() and not f.is_symlink() and 0<f.stat().st_size<=65536)
    return f.read_bytes()

def verify(root,review_pin,enrollment_pin):
    now=int(time.time())
    require(sha(review_pin) and sha(enrollment_pin))
    _,profile=materialize(root,review_pin,now)
    require(profile["activation"] is False and profile["dispatch"] is False and profile["signing"] is False)
    require(profile["source"]==SOURCE and profile["androidTree"]==TREE and profile["profileReview"]==review_pin)
    evidence=read(root,"deviceEnrollment.evidence")
    require(hashlib.sha256(evidence).hexdigest()==enrollment_pin)
    status=json.loads(evidence,object_pairs_hook=unique)
    require(set(status)=={"product","source","tree","policySHA256","leafSHA256","expires","revocable","enrolled"})
    require((status["product"],status["source"],status["tree"])==("cm.naxa.collect",SOURCE,TREE))
    require(status["enrolled"] is True and status["revocable"] is True)
    require(type(status["expires"]) is int and status["expires"]>now)
    raw=read(root,"managed-policy.json")
    require(hashlib.sha256(raw).hexdigest()==status["policySHA256"])
    policy=json.loads(raw,object_pairs_hook=unique)
    require(set(policy)=={"collect_identity_alias","collect_identity_sha256","collect_membership_origin","collect_updates_origin"})
    alias=policy["collect_identity_alias"]
    require(isinstance(alias,str) and alias.strip() and len(alias.encode("utf-16-le"))<=512)
    require(not re.search(r"[\x00-\x1f\x7f-\x9f]",alias))
    cfg=profile["properties"]
    for role,key in [("JOIN","collect_membership_origin"),("NOTICE","collect_updates_origin")]:
        require(policy[key]=="https://"+cfg["NAXA_COLLECT_"+role+"_HOST"])
    require(policy["collect_membership_origin"]!=policy["collect_updates_origin"])
    der=read(root,"device-leaf.der")
    require(hashlib.sha256(der).hexdigest()==status["leafSHA256"]==policy["collect_identity_sha256"])
    leaf=x509.load_der_x509_certificate(der)
    require(leaf.public_bytes(Encoding.DER)==der)
    require(leaf.not_valid_before_utc<=datetime.now(timezone.utc)<leaf.not_valid_after_utc)
    for kind,accept in [(x509.BasicConstraints,lambda e:not e.ca),
                        (x509.KeyUsage,lambda e:e.digital_signature),
                        (x509.ExtendedKeyUsage,lambda e:ExtendedKeyUsageOID.CLIENT_AUTH in e)]:
        try: value=leaf.extensions.get_extension_for_class(kind).value
        except x509.ExtensionNotFound: continue
        require(accept(value))

if __name__=="__main__":
    try:
        require(len(sys.argv)==4)
        verify(Path(sys.argv[1]),sys.argv[2],sys.argv[3])
    except Exception:
        raise SystemExit("CLOSED") from None
    print("BINDING_FORMAT_ONLY_NO_AUTHORIZATION")
