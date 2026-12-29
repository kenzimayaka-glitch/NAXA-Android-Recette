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
check_binding(p,dict(p),t,m,12)
print('CHECK REVIEW_BINDINGS')
def reject(action,why):
    try: action()
    except Refused as ex:
        assert str(ex)==why
        return
    raise AssertionError(why)
cases=0
for digest in t['source']['supersededUnsigned']+['f'*64]:
    q=dict(p,unsigned=digest)
    reject(lambda:check_binding(q,dict(q),t,m,12),'exact-unsigned')
    cases+=1
for field,value,why in [
    ('source.configuredUnsignedDigest','0'*64,'release'),
    ('source.configuredUnsignedByteCount',LENGTH+1,'release'),
    ('source.manifestCommit','1'*40,'manifest-location'),
    ('jobs.build.configurationRecipe.workflowBlob','d'*40,'recipe'),
    ('jobs.build.configurationRecipe.controlRun',1,'recipe'),
    ('product.from.sha256','a'*64,'predecessor'),
    ('product.certificateDER_SHA256','a'*64,'certificate'),
    ('jobs.install.environment','staging','protected-jobs')]:
    changed=copy.deepcopy(t)
    target=changed
    keys=field.split('.')
    for k in keys[:-1]:target=target[k]
    target[keys[-1]]=value
    reject(lambda:check_binding(p,dict(p),changed,m,12),why)
    cases+=1
broken=copy.deepcopy(m)
broken['source']['manifest'].popitem()
reject(lambda:validate_manifest(broken,t),'manifest')
reject(lambda:check_unsigned(b''),'unsigned-bytes')
reject(lambda:check_unsigned(bytes(LENGTH)),'unsigned-bytes')
reject(lambda:require_activation(t),'no-adapter')
print('CHECK CONFIG_REFUSALS',cases+4)
print('CHECK NO_REAL_RECEIPT')
