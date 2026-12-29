"""Check source and consent pins offline. No key, archive, delivery, account, token or APK."""
import copy
from candidate import *
from gate import Refused
base=Path(__file__).parent
t=json.loads((base/'handoff.inactive.json').read_text())
m=json.loads((base/'manifest.json').read_text())
a=t['admission']['atRuntime']
p=dict(domain=t['delivery']['domain'],issuer='lab.invalid',subject='review',audience='lab',
    repository=a['repo'],repoId=a['repoId'],ref=a['ref'],source=SOURCE,workflow=a['workflow'],
    workflowSha='a'*40,base='b'*40,environment='production',event='push',buildJob=1,signJob=2,installJob=3,
    run=10,attempt=1,package=m['package'],version='0.1.4',code=5,workflowBlob='c'*40,protected=True,
    issuerVerified=True,upstream='success',manifest=MANIFEST,unsigned=UNSIGNED,oldSha=OLD,cert=CERT,
    sha='e'*64,size=1,owner='lab.invalid',name=t['delivery']['name'],visibility='personal-private',
    shared=False,sender='1'*64,receiver='2'*64,ticket='3'*32,issued=10,deadline=20,
    challenge='4'*64,installProof='5'*64)

from first import *
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey
from cryptography.hazmat.primitives.serialization import Encoding,PublicFormat
import tempfile,sqlite3,os
# These are disposable lab identities, never trusted in delivery.
signer=Ed25519PrivateKey.generate()
other=Ed25519PrivateKey.generate()
sender=gate.fresh()
receiver=gate.fresh()
auth=Authority(signer.public_key().public_bytes(Encoding.Raw,PublicFormat.Raw),
   'controller.invalid','lab.invalid','lab.invalid','review','lab')
payload=b'not-an-android-package:synthetic-check-only'
p.update(sha=sha(payload),size=len(payload),sender=gate.fp(sender.public_key()),
    receiver=gate.fp(receiver.public_key()))
now=lambda:12
rejections=[]
def refuse(label,fn):
    try: fn()
    except Refused: rejections.append(label); return
    raise RuntimeError('MISSING_REFUSAL '+label)

with tempfile.TemporaryDirectory() as d:
    for api in (26,35):
        (Path(d)/('fresh-%d.result'%api)).write_text('%d %s\n'%(api,p['sha']))
    rows=evidence_rows(d,payload)
    (Path(d)/'fresh-26.result').write_text('35 '+p['sha']+'\n')
    refuse('wrong-api-file',lambda:evidence_rows(d,payload))
    p['installProof']=sha(canonical(rows))
    check_binding(p,dict(p),t,m,12)
    validate_fresh(p,rows)
    for k,v in [('blankDevice',False),('isolated',False),('debuggable',True),('cert','a'*64),
            ('cleanBase','b'*64),('freshLaunch',False),('processStable',False),
            ('crashFree',False),('api',26),('code',4),('mode','upgrade'),('upgrade','passed')]:
        bad=[rows[0],dict(rows[1],**{k:v})]
        refuse(k,lambda:validate_fresh(dict(p,installProof=sha(canonical(bad))),bad))
    refuse('missing35',lambda:validate_fresh(p,rows[:1]))
    refuse('original-upgrade-gate-stays-closed',lambda:gate.install_gate(p,[]))
    class CAS:
        def __init__(self):
            self.db=sqlite3.connect(str(Path(d)/'demo.db'))
            self.db.execute('CREATE TABLE IF NOT EXISTS use_once(ticket TEXT PRIMARY KEY,phase TEXT,reply TEXT)')
        def issue(self,p,ts):
            with self.db:
                return self.db.execute('INSERT OR IGNORE INTO use_once VALUES(?,?,?)',(p['ticket'],'reserved','')).rowcount==1
        def claim(self,p,ts):
            with self.db:
                return self.db.execute("UPDATE use_once SET phase='creating' WHERE ticket=? AND phase='reserved'",(p['ticket'],)).rowcount==1
        def record(self,p,digest,ts):
            with self.db:
                return self.db.execute("UPDATE use_once SET phase='stored',reply=? WHERE ticket=? AND phase='creating'",(digest,p['ticket'])).rowcount==1
        def consume(self,p,digest,ts):
            with self.db:
                return self.db.execute("UPDATE use_once SET phase='consumed' WHERE ticket=? AND phase='stored' AND reply=?",(p['ticket'],digest)).rowcount==1
        def quarantine(self,p):
            with self.db:
                self.db.execute("UPDATE use_once SET phase='quarantine' WHERE ticket=?",(p['ticket'],))
    class Fixture:
        def assert_private_target(self,p):
            need(p['owner']=='lab.invalid' and p['shared'] is False,'test')
        def create_exclusive(self,p,b):
            with (Path(d)/'fixture').open('xb') as out:out.write(b)
            self.copy={k:p[k] for k in ('owner','visibility','shared','name','size')}
            self.copy.update(libraryId='synthetic-library',fileId='synthetic-file',versionId='synthetic-v1')
            return dict(self.copy)
        def download_version(self,v):
            need(self.copy==v,'wrong-copy')
            return dict(v),(Path(d)/'fixture').read_bytes()
    ledger=CAS()
    archive=Fixture()
    rbody=authority_message(p,auth.controller,'reserve')
    r=signer.sign(rbody)
    def issue(sig):
        return issue_first(p,dict(p),t,m,rows,now,sender,receiver.public_key(),payload,ledger,auth,sig)
    refuse('wrong-reserving-identity',lambda:issue(other.sign(rbody)))
    for attr,value in [('ticket','7'*32),('run',55),('sender','e'*64),('challenge','0'*64),
            ('sha','9'*64),('installProof','c'*64),('owner','another.invalid')]:
        refuse('rebound-'+attr,lambda:auth.verify(dict(p,**{attr:value}),'reserve',r))
    envelope=issue(r)
    refuse('issue-twice',lambda:issue(r))
    def write_once():
        return receive_first(p,dict(p),t,m,now,receiver,sender.public_key(),envelope,archive,ledger,auth,r)
    reply=write_once()
    refuse('exclusive-create',write_once)
    created=archive.copy
    b=authority_message(p,auth.controller,'confirmed',created,reply)
    sig=signer.sign(b)
    def accept(sig=sig,locator=created,fresh=payload,packet=reply,tick=now):
        confirm_first(p,dict(p),t,m,tick,sender,receiver.public_key(),packet,created,
            locator,fresh,payload,CAS(),auth,sig)
    refuse('wrong-confirming-identity',lambda:accept(other.sign(b)))
    refuse('phase-swap',lambda:accept(r))
    refuse('truncated-response',lambda:accept(packet=reply[:-1]))
    refuse('wrong-independent-copy',lambda:accept(fresh=payload[:-1]))
    refuse('locator-swap',lambda:accept(locator=dict(created,versionId='synthetic-v2')))
    refuse('expired',lambda:accept(tick=lambda:20))
    accept(fresh=(Path(d)/'fixture').read_bytes())
    refuse('consume-twice',accept)
    refuse('cannot-activate',lambda:candidate.require_activation(t))
    print('FIRST_SYNTHETIC_OK refusals='+str(len(rejections))+' signedAPK=0 privateReceipt=0')
