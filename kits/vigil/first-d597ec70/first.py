"""Review module for the first distribution only. No activation or key discovery."""
from pathlib import Path
from dataclasses import dataclass
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PublicKey
from cryptography.exceptions import InvalidSignature
import gate, candidate, strict
from gate import need, sha, canonical, Refused
MODE='VIGIL-FIRST-DISTRIBUTION-5/1'
CERT=candidate.CERT

def evidence_rows(directory, signed_apk):
    data=[]
    digest=sha(signed_apk)
    for api in (26,35):
        path=Path(directory)/('fresh-%d.result'%api)
        need(path.is_file() and not path.is_symlink() and
             path.read_bytes()==('%d %s\n'%(api,digest)).encode(),'fresh-output')
        data.append(dict(api=api, mode=MODE, package='cm.naxa.naxasecurity',
            version='0.1.4',code=5,cert=CERT,cleanBase=digest,
            blankDevice=True,isolated=True,debuggable=False,freshLaunch=True,
            processStable=True,crashFree=True,upgrade='deferred-unverified'))
    return data

def validate_fresh(p,rows):
    need(p['source']==candidate.SOURCE and p['code']==5 and p['version']=='0.1.4'
         and p['package']=='cm.naxa.naxasecurity' and p['cert']==CERT
         and p['oldSha']==candidate.OLD and p['unsigned']==candidate.UNSIGNED,'first-only')
    need(type(rows) is list and len(rows)==2,'two-apis')
    for api,r in zip((26,35),rows):
        expected=dict(api=api,mode=MODE,package=p['package'],version=p['version'],
            code=5,cert=CERT,cleanBase=p['sha'],blankDevice=True,isolated=True,
            debuggable=False,freshLaunch=True,processStable=True,crashFree=True,
            upgrade='deferred-unverified')
        need(canonical(r)==canonical(expected),'fresh-only')
    need(sha(canonical(rows))==p['installProof'],'install-proof')

@dataclass(frozen=True)
class Authority:
    # Deployment must pin these outside all incoming messages on an authenticated channel.
    public_key: bytes
    controller: str
    historical_owner: str
    issuer: str
    subject: str
    audience: str
    def attributes(self, p):
        need(all(type(x) is str and x.strip() for x in (self.controller,self.historical_owner,
            self.issuer,self.subject,self.audience)),'unbound-authority')
        need(type(self.public_key) is bytes and len(self.public_key)==32,'no-authority')
        need(sha(self.public_key) not in (p['sender'],p['receiver']),'peer-not-controller')
        need((p['owner'],p['issuer'],p['subject'],p['audience'])==
            (self.historical_owner,self.issuer,self.subject,self.audience),'authority')
    def verify(self,p,phase,sig,copy=None,reply=None):
        self.attributes(p)
        body=authority_message(p,self.controller,phase,copy,reply)
        try:
            Ed25519PublicKey.from_public_bytes(self.public_key).verify(sig,body)
        except (InvalidSignature,TypeError,ValueError):
            raise Refused('untrusted-controller') from None

def authority_message(p,controller,phase,copy=None,reply=None):
    need(phase in ('reserve','confirmed'),'phase')
    need((phase=='reserve' and copy is None and reply is None) or
         (phase=='confirmed' and type(copy) is dict and type(reply) is bytes),'claim')
    return canonical(dict(domain=MODE,phase=phase,scope=sha(canonical(p)),controller=controller,
        immutableCopy=copy,receiptDigest=sha(reply) if reply is not None else None,
        ownerVerified=True,privateNotShared=True,exclusive=True,oneUse=True))

def issue_first(p,observed,t,m,rows,clock,sender,receiver_public,payload,ledger,authority,reservation):
    candidate.check_binding(p,observed,t,m,clock())
    validate_fresh(p,rows)
    gate.valid_payload(p,payload)
    authority.verify(p,'reserve',reservation)
    envelope=gate.seal(sender,receiver_public,p,'file',payload)
    candidate.check_binding(p,observed,t,m,clock())
    need(ledger.issue(p,clock()),'already-issued')
    return envelope

def receive_first(p,observed,t,m,clock,receiver,sender_public,envelope,archive,ledger,authority,reservation):
    candidate.check_binding(p,observed,t,m,clock())
    authority.verify(p,'reserve',reservation)
    return gate.receive(p,observed,clock,receiver,sender_public,envelope,archive,ledger)

def confirm_first(p,observed,t,m,clock,sender,receiver_public,reply,created,
                  independent_copy,fresh,installed,ledger,authority,confirmation):
    candidate.check_binding(p,observed,t,m,clock())
    authority.verify(p,'confirmed',confirmation,independent_copy,reply)
    expected=strict.independent_readback(p,created,independent_copy,fresh,installed)
    candidate.check_binding(p,observed,t,m,clock())
    gate.accept(p,observed,clock,sender,receiver_public,reply,expected,installed,ledger)
