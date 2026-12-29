"""Jobly-only admission rehearsal on private, synthetic inputs; not a service."""
import os, json
from pathlib import Path
from dataclasses import replace
from cryptography.hazmat.primitives import serialization as ser
from bench import Directory, Sign, Repo, uid, request, reject
from authority import Authority, PATH, MIME, PRODUCT
from admission import (Boundary, TransportProof, Endorsement, FIELDS, EMPTY,
                       check_profile, readiness, fingerprint, Refused, b64encode)

assert os.environ.get("GITHUB_REPOSITORY")=="kenzimayaka-glitch/NAXA"
record=json.loads(Path("inventory.json").read_text())
current=readiness(record)
assert not current["activation"] and set(current["missing"])==set(FIELDS)|{
    "JOIN_AUTHORITY","PRIVATE_NOTICE","AUTHORITY_APPROVAL","TRANSPORT_APPROVAL",
    "PROFILE_APPROVAL","SCHEMA_044_046","INSTITUTIONAL_RPC","BUILD_INPUTS"}
assert record["hosted"]["catalog"]["present"]==8 and len(record["hosted"]["catalog"]["missing"])==11
assert all(a==b for name,a,b in record["checkout"]["clientObjects"] if name!="FirstJoin.kt")
assert all(v=="success" for v in record["checkout"]["prior"].values())
print("MC35_INACTIVE_4_NULL_8_OF_19")
clock=[100]
def now():return clock[0]
join,notice=Sign(),Sign()
def encode(s):
    return b64encode(s.key.public_key().public_bytes(ser.Encoding.DER,ser.PublicFormat.SubjectPublicKeyInfo)).decode()
test={k:"" for k in EMPTY}
proofs=[]
for role,s in (("JOIN",join),("NOTICE",notice)):
    host=role.lower()+".lab.invalid"
    key=encode(s)
    test["NAXA_COLLECT_"+role+"_HOST"]=host
    test["NAXA_COLLECT_"+role+"_SPKI"]=key
    proofs.append(Endorsement(role,host,fingerprint(key),record["source"],record["androidTree"],200,True,True))
def check(config=test,trust=proofs):
    return check_profile(record,config,trust,now())
assert check()=="FORMAT_ONLY"
reject(lambda:check(dict(test,**record["parameters"])))
for k in FIELDS:
    reject(lambda:check({**test,k:""}))
for k in EMPTY:
    reject(lambda:check({**test,k:"fixture"}))
for wrong in ("https://join.lab.invalid","join.lab.invalid:443","join.lab.invalid/collect",
              "127.0.0.1","*.lab.invalid","JOIN.lab.invalid","unapproved.lab.invalid"):
    reject(lambda:check({**test,FIELDS[0]:wrong}))
for k in (FIELDS[1],FIELDS[3]):
    reject(lambda:check({**test,k:test[k]+"\n"}))
    reject(lambda:check({**test,k:"A"*392}))
reject(lambda:check(trust=proofs[::-1]))
reject(lambda:check({**test,FIELDS[3]:test[FIELDS[1]]},[proofs[0],replace(proofs[1],pin=proofs[0].pin)]))
for kw in (dict(source="0"*40),dict(tree="0"*40),dict(until=now()),
           dict(withdrawal_enforced=False),dict(individually_authenticated=False)):
    reject(lambda:check(trust=[replace(proofs[0],**kw),proofs[1]]))
print("MC35_PROFILE_PURPOSE_PIN_SOURCE_EXPIRY_EMPTY_TENANT")
db=Repo(":memory:")
d=Directory()
a=Authority(db,d,join)
ctx=d.transport
reader=object()
j,n=proofs[0].host,proofs[1].host
lookup={ctx:TransportProof(d.subject,"JOIN",j,uid(),uid(),140),reader:TransportProof(d.subject,"NOTICE",n,uid(),uid(),150)}
boundary=Boundary(lookup.get,now)
ref=uid()
def ask(who=ctx,op="REQUEST"):
    return boundary.check_join(a,who,j,("POST",PATH,MIME,request(ref,op)))[0]
reject(lambda:ask(reader))
reject(lambda:ask(object()))
lookup[d.foreign]=replace(lookup[ctx])
reject(lambda:ask(d.foreign))
assert db.read(ref) is None
assert ask().endswith(b"\nPENDING")
scope=d.bind(ref)
def approval(grant):
    return a.decide(d.staff,ref,"APPROVE",uid(),grant)
reject(lambda:approval(d.permit(ref,"APPROVE",scope.stamp(),mfa=False)))
for attr in ("organisation","site","actor","binding"):
    other=replace(scope,**{attr:uid()})
    reject(lambda:approval(d.permit(ref,"APPROVE",other.stamp())))
assert approval(d.permit(ref,"APPROVE",scope.stamp()))=="APPROVED"
assert b"\nAPPROVED\nLOGIN\n120\n" in ask(ctx,"STATUS")
print("MC35_JOIN_SUBJECT_STAFF_ORG_SITE_ACTOR")
# A session ceases to be authenticated during the signing operation.
original=join.sign
def suspended(raw):
    result=original(raw)
    lookup[ctx]=replace(lookup[ctx],session=uid())
    return result
join.sign=suspended
reject(lambda:ask(ctx,"STATUS"))
join.sign=original
clock[0]=140
reject(lambda:ask(ctx,"STATUS"))
d.ready=False
assert a.decide(d.staff,ref,"WITHDRAW",uid(),d.permit(ref,"WITHDRAW",scope.stamp()))=="REVOCATION_PENDING"
assert db.read(ref).outstanding
d.ready=True
assert a.drain(ref)=="REVOKED" and not d.live and not db.read(ref).outstanding
lookup[ctx]=replace(lookup[ctx],until=170)
assert ask(ctx,"STATUS").endswith(b"\nREVOKED")
print("MC35_SESSION_ROTATION_IN_FLIGHT_WITHDRAWAL_PENDING_CLOSED")
# Opaque blocks and challenge only. No public file, package, real notice or URL.
path="/collect/v1/notice?challenge="+uid()
apk="/collect/v1/35.apk"
def fetch(who,route):
    return boundary.check_notice(who,n,route,35,lambda:iter((b"one",b"two")))
reject(lambda:list(fetch(ctx,path)))
reject(lambda:list(fetch(object(),apk)))
trusted=lookup[reader]
for args in (dict(product="other"),dict(permitted=False),dict(until=now())):
    lookup[reader]=replace(trusted,**args)
    reject(lambda:list(fetch(reader,path)))
lookup[reader]=trusted
stream=fetch(reader,apk)
assert next(stream)==b"one"
lookup[reader]=replace(trusted,device=uid())
reject(lambda:next(stream))
reject(lambda:list(fetch(reader,apk+"?version=34")))
reject(lambda:list(fetch(reader,"/collect/v1/34.apk")))
assert list(fetch(reader,path))==[b"one",b"two"]
stream=fetch(reader,apk)
assert next(stream)==b"one"
lookup[reader]=replace(lookup[reader],subject=d.other,session=uid())
reject(lambda:next(stream))
stream=fetch(reader,apk)
assert next(stream)==b"one"
del lookup[reader]
reject(lambda:next(stream))
reject(lambda:list(fetch(reader,apk)))
reject(lambda:list(fetch(reader,path)))
print("MC35_NOTICE_PRIVATE_RECIPIENT_ROTATION_REVOKE_STREAM_RESUME")
db.conn.close()
print("MC35_OK_SYNTHETIC_ONLY")
