"""Post-run verification on a fresh Jobly runner. No OIDC authority. No signing material."""
import os,base64,io,zipfile,urllib.request,urllib.parse,urllib.error
from pathlib import Path
from trust import parse,sha,need,canonical,equal,detached,Reject
from collector import GitHub
from proof import REPO,BRANCH,PIN,completed,archive
pin=parse(Path('broker.json').read_bytes())
need('ACTIONS_ID_TOKEN_REQUEST_TOKEN' not in os.environ,'no-mint')
need(pin==PIN,'pin')
need(pin['run']!=int(os.environ['GITHUB_RUN_ID']),'separation')
api=GitHub(REPO,os.environ.pop('GH_TOKEN'))
url='/actions/runs/'+str(pin['run'])
r=api.get(url)
jobs=api.pages(url+'/attempts/1/jobs','jobs')
art=api.pages(url+'/artifacts','artifacts')
completed(r,jobs,art)
print('LAB_BROKER_COMPLETED',len(jobs),len(jobs[0]['steps']))
for a in art: archive(a,api.download(a['id']))
print('LAB_BROKER_ARCHIVE',len(art))
wf=api.get('/contents/'+pin['path'],ref=pin['head'])
raw=base64.b64decode(wf['content'])
equal(sha(raw),pin['workflow_sha256'],'workflow')
need(raw.count(('CHECKSUM: '+pin['bundle']).encode())==1,'checksum')
print('LAB_CONTROL_BYTES_AND_INPUT')
# The signed digest and key were pinned by the independent control plane before this job.
lab=pin['receipt']
pub,d,sig=[bytes.fromhex(lab[k]) for k in ('public','digest','signature')]
equal(len(d),32,'digest')
domain=b'GrillaD:no-release:lab-receipt:v1\0'
detached(pub,domain+d,sig)
tests=[(bytes(32),domain+d,sig),(pub,domain+bytes(32),sig),(pub,domain+d,bytes(64)),(pub,b'release'+d,sig)]
for v in tests:
    try: detached(*v)
    except Reject as e: equal(str(e),'detached-signature','reject')
    else: raise RuntimeError('unverified')
print('LAB_INDEPENDENT_RECEIPT',len(tests))
proof=parse(Path('upstream.json').read_bytes())
need(proof['run']!=pin['run'] and proof['head']!=pin['head'],'distinct')
record={'schema':'grillad.lab.external-checkpoint/1','commercial':False,'proof':proof,'broker':pin}
print('LAB_CHECKPOINT',sha(canonical(record)).upper())
print('LAB_FINISHED')
