"""Offline Collect 36 contract checks only. No listening socket, assignment or secret.
The admission record is untrusted. The two endorsements are independent inputs
from the lab reviewer; the lab never issues release authorization.
"""
from dataclasses import dataclass
from hashlib import sha256
from base64 import b64decode, b64encode
import re
from cryptography.hazmat.primitives import serialization as ser
from cryptography.hazmat.primitives.asymmetric import rsa
from authority import PRODUCT, Refused, require, identifier

FIELDS = tuple("NAXA_COLLECT_"+role+"_"+key for role in ("JOIN","NOTICE") for key in ("HOST","SPKI"))
EMPTY = tuple("NAXA_COLLECT_"+group+"_"+suffix for group in ("ORG","PILOT")
              for suffix in ("PROJECT","PUBLISHABLE_KEY","SITE"))
NAME = re.compile(r"(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}")


def fingerprint(value):
    require(isinstance(value,str) and re.fullmatch(r"[A-Za-z0-9+/]{350,1024}={0,2}",value))
    try:
        raw=b64decode(value,validate=True)
        key=ser.load_der_public_key(raw)
        canonical=key.public_bytes(ser.Encoding.DER,ser.PublicFormat.SubjectPublicKeyInfo)
    except Exception:
        raise Refused() from None
    require(isinstance(key,rsa.RSAPublicKey) and key.key_size>=2048)
    require(canonical==raw and b64encode(raw).decode("ascii")==value)
    return sha256(raw).hexdigest()


@dataclass(frozen=True)
class Endorsement:
    role: str
    host: str
    pin: str
    source: str
    tree: str
    until: int
    individually_authenticated: bool
    withdrawal_enforced: bool


def check_profile(record,config,endorsements,now):
    # Called only with synthetic evidence in the lab. This is a consistency
    # check, never an approval. No DNS, service creation or credential lookup.
    require(record["product"]==PRODUCT and record["code"]==36 and record["status"]=="INACTIVE_REVIEW")
    require(set(config)==set(FIELDS+EMPTY) and all(config[k]=="" for k in EMPTY))
    require(len(endorsements)==2)
    pins=set()
    for i,role in enumerate(("JOIN","NOTICE")):
        host,spki=(config[k] for k in FIELDS[2*i:2*i+2])
        require(isinstance(host,str) and len(host)<=253 and NAME.fullmatch(host))
        pin=fingerprint(spki)
        trusted=endorsements[i]
        require(isinstance(trusted,Endorsement) and (role,host,pin)==(trusted.role,trusted.host,trusted.pin))
        require(trusted.individually_authenticated is True and trusted.withdrawal_enforced is True)
        require(trusted.source==record["source"] and trusted.tree==record["androidTree"] and now<trusted.until)
        require(pin not in pins)
        pins.add(pin)
    return "FORMAT_ONLY"


def readiness(record):
    """Inventory of missing evidence. This function cannot publish or admit."""
    missing=[k for k in FIELDS if not record["parameters"].get(k)]
    host=record["hosted"]
    if not host["approvedJoinOrigin"]:missing.append("JOIN_AUTHORITY")
    if not host["approvedNoticeOrigin"]:missing.append("PRIVATE_NOTICE")
    if not record["control"]["authorityApproved"]:missing.append("AUTHORITY_APPROVAL")
    if not record["control"]["privateNetworkApproved"]:missing.append("TRANSPORT_APPROVAL")
    if not record["control"]["profileDigest"]:missing.append("PROFILE_APPROVAL")
    if host["catalog"]["missing"]:missing.append("SCHEMA_044_046")
    if not {"collect_institution","collect_device","collect_desk"}.issubset(
        {v["fn"] for v in host["routines"] if v["ns"]=="public"}):
        missing.append("INSTITUTIONAL_RPC")
    if not all(flag for _,flag in record["checkout"]["signingPathSnapshot"]["names"]):
        missing.append("BUILD_INPUTS")
    return {"activation":False,"missing":missing}


@dataclass(frozen=True)
class TransportProof:
    # Minted by the lab directory, never deserialized from an HTTP request.
    subject: str
    role: str
    host: str
    session: str
    device: str
    until: int
    product: str = PRODUCT
    permitted: bool = True


class Boundary:
    """No new protocol fields. Recheck principal and intended usage at handoff.
    Notice recipients may be authorized before a site login. No public fallback.
    The registrar owns serialization of checks with invalidation in a real port.
    """
    def __init__(self,lookup,now):
        self.lookup,self.now=lookup,now

    def verify(self,context,role,host,prior=None):
        p=self.lookup(context)
        require(isinstance(p,TransportProof) and identifier(p.subject) and identifier(p.session))
        require(p.product==PRODUCT and p.permitted is True and identifier(p.device))
        require((p.role,p.host)==(role,host) and self.now()<p.until)
        require(prior is None or p==prior)
        return p

    def check_join(self,authority,context,host,request):
        principal=self.verify(context,"JOIN",host)
        require(authority.port.authenticate(context,PRODUCT)==principal.subject)
        response=authority.exchange(context,*request)
        self.verify(context,"JOIN",host,principal)
        return response

    def check_notice(self,context,host,path,published,read):
        # The publisher has independently bound its signed manifest and artifact.
        # Each range and every streamed block require the same active recipient.
        principal=self.verify(context,"NOTICE",host)
        challenge=path.removeprefix("/collect/v1/notice?challenge=")
        require((challenge!=path and identifier(challenge,True)) or
                (type(published) is int and published>0 and path==f"/collect/v1/{published}.apk"))
        stream=iter(read())
        while True:
            self.verify(context,"NOTICE",host,principal)
            try:block=next(stream)
            except StopIteration:return
            self.verify(context,"NOTICE",host,principal)
            yield block
