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
      repository='mock/repo',repoId='mock-id',ref='refs/heads/lab',source=sha(b'mock-source'),
      workflow='fixture.yml',workflowSha=sha(b'fixture-workflow'),base=sha(b'fixture-base'),
      environment='isolation',event='push',buildJob=11,signJob=12,installJob=13,run=14,attempt=1,
      package='invalid.lab',version='0.1.4',code=5,workflowBlob=sha(b'fixture-blob'),protected=True,issuerVerified=True,upstream='success',manifest=sha(b'fixture-manifest'),
      unsigned=sha(b'fixture-input'),oldSha=old,cert=cert,sha=sha(content),size=len(content),
      owner='fixture-owner',name='sample.bin',visibility='personal-private',shared=False,
      sender=fp(a.public_key()),receiver=fp(b.public_key()),ticket=os.urandom(16).hex(),
      issued=1000,deadline=1900,challenge=os.urandom(32).hex(),installProof=sha(canonical(proof)))
    t=[1001];clock=lambda:t[0]
    arc=LabOnly(path/'private.bin');arc.time=t
    send=Journal(path/'sender.db');recv=Journal(path/'receiver.db')
    def out(pr=proof,data=content,obs=None):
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
def lab(root):
    p,t,arc,proof,blob,out,take,finish,a,b=setup(root)
    for k in p:
        reject('BIND_'+k,lambda:take(obs={**p,k:'other'}),'binding')
    for field,val,why in [('attempt',2,'attempt'),('protected',False,'provenance'),('issuerVerified',False,'provenance'),
            ('upstream','skipped','provenance'),('deadline',1901,'window'),('installJob',11,'separation'),
            ('shared',True,'privacy'),('receiver',p['sender'],'parties'),('code',4,'version'),('size',0,'size')]:
        policy={**p,field:val}
        reject('POLICY_'+field,lambda:authorize(policy,policy,1001),why)
    for field in ['api','isolated','debuggable','package','cert','oldCert','oldCode','newCode','oldBase','cleanBase','upgradedBase','freshLaunch','upgradeLaunch','noUninstallDuringUpgrade','uid','firstInstallTime','preferences']:
        why=('apis' if field=='api' else 'isolation' if field in ('isolated','debuggable') else 'identity' if field in ('package','cert','oldCert') else 'previous' if field in ('oldCode','newCode','oldBase') else 'installed' if field in ('cleanBase','upgradedBase') else 'launch' if field in ('freshLaunch','upgradeLaunch','noUninstallDuringUpgrade') else 'retention')
        bad=proof[0].copy();v=bad[field]
        bad[field]=[1,2] if type(v)==list else not v if type(v)==bool else 98
        reject('INSTALL_'+field,lambda:out([bad,proof[1]]),why)
    reject('MISSING_API',lambda:out(proof[:1]),'apis')
    reject('PROOF_DRIFT',lambda:out(proof[::-1]),'proof')
    reject('DUPLICATE_ISSUE',out,'replay')
    reject('SENDER_KEY',lambda:take(origin=fresh().public_key()),'peer')
    reject('RECIPIENT_KEY',lambda:take(receiver=fresh()),'peer')
    reject('WRONG_DIRECTION',lambda:unseal(a,b.public_key(),p,'readback',blob),'authentication')
    reject('TRUNCATED',lambda:take(blob[:-1]),'authentication')
    reject('TOO_SHORT',lambda:take(blob[:6]),'framing')
    reject('TAMPER',lambda:take(blob[:-1]+bytes([blob[-1]^1])),'authentication')
    reject('BAD_BYTES',lambda:take(seal(a,b.public_key(),p,'file',b'wrong')),'bytes')
    reject('AAD_SWAP',lambda:take(seal(a,b.public_key(),{**p,'run':22},'file',b'wrong')),'authentication')
    for stamp in [999,1900]:
        t[0]=stamp;reject('TIME_'+str(stamp),take,'window')
    t[0]=1001
    assert arc.reads==arc.writes==0
    barrier=threading.Barrier(8)
    def attempt(i):
        barrier.wait(timeout=10)
        try:return take()
        except Refused as e:assert str(e)=='replay';return None
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        wins=[r for r in pool.map(attempt,range(8)) if r]
    assert len(wins)==1 and arc.writes==arc.reads==1
    passed('PARALLEL_EIGHT_ONE_READBACK')
    reply=wins[0]
    reject('REPEATED_DOWNLOAD',take,'replay')
    reject('REPLY_TRUNCATED',lambda:finish(reply[:-2]),'authentication')
    reject('REPLY_WRONG_VERSION',lambda:finish(reply,{**arc.meta,'versionId':'different'}),'confirmation')
    reject('REPLY_WRONG_OWNER',lambda:finish(reply,{**arc.meta,'owner':'other'}),'destination')
    forged=json.loads(unseal(a,b.public_key(),p,'readback',reply))
    for k in ('kind','scope','digest','challengeDigest'):
        wrong=seal(b,a.public_key(),p,'readback',canonical({**forged,k:'other'}))
        reject('REPLY_'+k,lambda:finish(wrong),'confirmation')
    finish(reply);passed('MATCHED_PRIVATE_SYNTHETIC_READBACK')
    reject('REPLY_REPLAY',lambda:finish(reply),'replay')
    t[0]=1900;reject('LATE_CONFIRMATION',lambda:finish(reply),'window')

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
for fault,why in dict(wrongOwner='owner',public='destination',write='write',read='read',missingId='locator',collision='collision',
     truncate='bytes',changed='bytes',expire='window',fileId='version',libraryId='version',versionId='version',owner='version',
     name='version',size='version',visibility='version').items():
    with tempfile.TemporaryDirectory(dir='.') as tmp:
        p,t,arc,proof,blob,out,take,finish,a,b=setup(pathlib.Path(tmp))
        arc.fault=fault
        if fault=='collision':arc.path.write_bytes(b'preexisting')
        reject('ARCHIVE_'+fault,take,why)
        if fault=='collision':assert arc.path.read_bytes()==b'preexisting'
        if fault!='wrongOwner':
            arc.fault=None;t[0]=1002
            reject('BLOCK_RETRY_'+fault,take,'replay')
assert not any(x.is_dir() for x in pathlib.Path('.').iterdir())
print('CHECK LAB_CLEAN_NO_RECEIPT')
