import os, sys, sqlite3, tempfile, pathlib, threading, concurrent.futures
from gate import *

# Synthetic receiver and sender use distinct databases. No access to external systems.
class Journal:
    def __init__(self,path):
        self.path=path
        self.tx('create table if not exists once(id text primary key, scope text, state text, proof text)')
    def tx(self,sql,args=()):
        db=sqlite3.connect(self.path,timeout=8)
        try:
            with db: return db.execute(sql,args).rowcount==1
        finally: db.close()
    def put(self,p,now,state):
        return now<p['deadline'] and self.tx('insert or ignore into once values (?,?,?,?)',
            (p['ticket'],sha(canonical(p)),state,''))
    def issue(self,p,now): return self.put(p,now,'issued')
    def claim(self,p,now): return self.put(p,now,'reserved')
    def advance(self,p,state,after,digest):
        return self.tx('update once set state=?,proof=? where id=? and scope=? and state=?',
            (after,digest,p['ticket'],sha(canonical(p)),state))
    def record(self,p,digest,now):
        return now<p['deadline'] and self.advance(p,'reserved','read-back',digest)
    def quarantine(self,p): self.advance(p,'reserved','hold','')
    def consume(self,p,digest,now):
        return now<p['deadline'] and self.advance(p,'issued','consumed',digest)

class LabOnly:
    def __init__(self,path):
        self.path=path;self.writes=self.reads=0;self.fault=None
    def assert_private_target(self,p):
        need(p['domain']=='SYNTHETIC_ONLY' and p['owner']=='fixture-owner' and
             p['name']=='sample.bin' and self.fault!='wrongOwner','owner')
    def create_exclusive(self,p,payload):
        if self.fault=='write': raise Refused('write')
        try:
            with self.path.open('xb') as out:
                out.write(payload);out.flush();os.fsync(out.fileno())
        except FileExistsError:raise Refused('collision')
        self.writes+=1
        self.meta={k:p[k] for k in ('owner','visibility','shared','name','size')}
        self.meta.update(libraryId='mockLibrary',fileId='mockFile',versionId='mockVersion')
        if self.fault=='public': self.meta['shared']=True
        if self.fault=='missingId': self.meta['fileId']=''
        return self.meta.copy()
    def download_version(self,locator):
        if self.fault=='read': raise Refused('read')
        need(locator==self.meta,'lookup')
        b=self.path.read_bytes();self.reads+=1
        m=self.meta.copy()
        if self.fault=='truncate': b=b[:-1]
        if self.fault=='changed': b=b'!'+b[1:]
        if self.fault in ('versionId','owner','libraryId','fileId','name','size','visibility'):
            m[self.fault]='other'
        if self.fault=='expire': self.time[0]=1900
        return m,b

def setup(path):
    a=fresh();b=fresh()
    content=b'not-an-apk\0'+os.urandom(7227)
    old=sha(b'old-fixture');cert=sha(b'not-a-real-certificate')
    proof=[dict(api=i,isolated=True,debuggable=False,package='invalid.lab',cert=cert,oldCert=cert,
          oldCode=4,newCode=5,oldBase=old,cleanBase=sha(content),upgradedBase=sha(content),
          freshLaunch=True,upgradeLaunch=True,noUninstallDuringUpgrade=True,uid=[80,80],
          firstInstallTime=[81,81],preferences=['fixture','fixture']) for i in (26,35)]
    p=dict(domain='SYNTHETIC_ONLY',issuer='fake-ci',subject='mock-origin',audience='mock-library',
      repository='mock/repo',repoId='mock-id',ref='refs/heads/lab',source=sha(b'mock-source')[:40],
      workflow='fixture.yml',workflowSha=sha(b'fixture-workflow')[:40],base=sha(b'fixture-base')[:40],
      environment='isolation',event='push',buildJob=11,signJob=12,installJob=13,run=14,attempt=1,
      package='invalid.lab',version='0.1.4',code=5,workflowBlob=sha(b'fixture-blob')[:40],protected=True,issuerVerified=True,upstream='success',manifest=sha(b'fixture-manifest'),
      unsigned=sha(b'fixture-input'),oldSha=old,cert=cert,sha=sha(content),size=len(content),
      owner='fixture-owner',name='sample.bin',visibility='personal-private',shared=False,
      sender=fp(a.public_key()),receiver=fp(b.public_key()),ticket=os.urandom(16).hex(),
      issued=1000,deadline=1900,challenge=os.urandom(32).hex(),installProof=sha(canonical(proof)))
    t=[1001];clock=lambda:t[0]
    arc=LabOnly(path/'private.bin');arc.time=t
    send=Journal(path/'sender.db');recv=Journal(path/'receiver.db')
    return p,proof,content,arc,send,recv,a,b
        return issue(p,obs or p,pr,clock,a,b.public_key(),data,send)
    blob=out()
    def take(packet=blob,obs=None,receiver=b,origin=a.public_key()):
        return receive(p,obs or p,clock,receiver,origin,packet,arc,recv)
    def finish(reply,copy=None):
        return accept(p,p,clock,a,b.public_key(),reply,copy or arc.meta,content,send)
    return p,t,arc,proof,blob,out,take,finish,a,b

count=0
def passed(label):
    global count
    count+=1; print('CASE_OK',label.upper())
def reject(name,fn,why):
    try:fn()
    except Refused as ex: assert str(ex)==why,(name,str(ex));passed(name);return
    raise AssertionError(name)
from strict import strict, independent_readback
def lab(root):
    p,proof,raw,arc,send,recv,a,b=setup(root)
    t=json.loads(pathlib.Path("handoff.inactive.json").read_text())
    def check(x):strict(x,dict(x),t,1001)
    reject('FOREIGN_FIXTURE_ON_REAL_PINS',lambda:check(p),'pinned')
    # Only mutate a private in-memory copy of the test template.
    t['admission']['atRuntime'].update(repo='mock/repo',repoId='mock-id',ref='refs/heads/lab',
          workflow='fixture.yml',environment='isolation')
    t['source'].update(ref=sha(b'mock-source')[:40],manifestSHA256=sha(b'fixture-manifest'))
    t['product'].update(applicationId='invalid.lab',certificateDER_SHA256=sha(b'not-a-real-certificate'))
    t['product']['from']['sha256']=sha(b'old-fixture')
    t['delivery'].update(domain='SYNTHETIC_ONLY',name='sample.bin')
    check(p)
    for k in p:
        reject('MISSING_BOTH_'+k,lambda:check({n:v for n,v in p.items() if n!=k}),'schema')
    reject('EXTRA',lambda:check({**p,'alt':True}),'schema')
    for k,v,reason in [('attempt',True,'integer'),('run',0,'integer'),('protected',1,'boolean'),
       ('shared',0,'boolean'),('owner',' ','text'),('challenge','abc','format'),('ticket','f'*30,'format'),
       ('workflowBlob','z'*40,'format'),('unsigned',t['source']['prohibitedControlDigest'],'candidate'),
       ('sha',p['oldSha'],'candidate'),('workflowSha',p['base'],'parent')]:
        reject('TYPE_OR_PIN_'+k,lambda:check({**p,k:v}),reason)
    for k in ('repository','repoId','ref','workflow','environment','source','manifest','package','cert','oldSha','name','domain'):
        v=sha(b'different') if k in ('manifest','cert','oldSha') else sha(b'different')[:40] if k=='source' else 'other'
        reject('BOTH_'+k,lambda:check({**p,k:v}),'pinned')
    t['executable']=True
    reject('NO_ACTIVATION',lambda:check(p),'inert')
    t['executable']=False
    now=lambda:1001
    check(p)
    packet=issue(p,dict(p),proof,now,a,b.public_key(),raw,send)
    check(p)
    reply=receive(p,dict(p),now,b,a.public_key(),packet,arc,recv)
    created=arc.meta.copy()
    observed,copy=arc.download_version(created)
    reject('SECOND_LOCATOR',lambda:independent_readback(p,created,{**observed,'versionId':'changed'},copy,raw),'locator-changed')
    reject('SECOND_TRUNCATED',lambda:independent_readback(p,created,observed,copy[:-1],raw),'bytes')
    reject('SECOND_WRONG_OWNER',lambda:independent_readback(p,created,{**observed,'owner':'other'},copy,raw),'destination')
    expected=independent_readback(p,created,observed,copy,raw)
    assert arc.writes==1 and arc.reads==2
    check(p)
    accept(p,dict(p),now,a,b.public_key(),reply,expected,raw,send)
    passed('SECOND_FULL_READBACK')
    # New connections to persisted lab databases after all handles have closed.
    reject('REOPEN_RECEIVER',lambda:receive(p,dict(p),now,b,a.public_key(),packet,arc,Journal(root/'receiver.db')),'replay')
    reject('REOPEN_SENDER',lambda:accept(p,dict(p),now,a,b.public_key(),reply,expected,raw,Journal(root/'sender.db')),'replay')
    assert arc.writes==1 and arc.reads==2

assert os.getuid()!=0 and set(os.environ)<=set(['PATH','HOME','LC_CTYPE'])
assert [l.split(':')[0].strip() for l in open('/proc/net/dev').read().splitlines()[2:]]==['lo']
import subprocess
# Validate route entries, independently of a procfs header or fixed-width padding.
routes=open('/proc/net/route','rb').read().split(b'\n')
rows=[row.split() for row in routes if row.strip()]
print('CHECK PROC_ROWS',len(rows))
assert not [r for r in rows if r[:2]!=[b'Iface',b'Destination']]
for family in ('-4','-6'):
    routes=json.loads(subprocess.check_output(['/usr/sbin/ip','-j',family,'route','show','table','all']))
    assert all(r.get('dev')=='lo' and r.get('type')=='local' for r in routes)
assert not os.path.exists('/sys/class/net/lo/device')
print('CHECK NETWORK_NAMESPACE_LOOPBACK_ONLY')
with tempfile.TemporaryDirectory(dir='.') as tmp:lab(pathlib.Path(tmp))
assert not any(x.is_dir() for x in pathlib.Path('.').iterdir())
print('CHECK LAB_CLEAN_NO_RECEIPT')
