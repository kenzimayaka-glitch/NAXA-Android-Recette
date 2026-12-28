"""Read-only bench. Public Jobly identity is explicitly ineligible for release."""
import io,zipfile,os
from pathlib import Path
from trust import equal,need,sha,parse,canonical
from collector import GitHub
from source import source

REPO='kenzimayaka-glitch/NAXA'
RID=1403444880
OWNER=287622093
PIN=parse(Path('pin.json').read_bytes())
BRANCH='ci/grillad-oidc-qa-20261228'
REF='refs/heads/'+BRANCH

def completed(r,jobs,artifacts):
    p=PIN
    equal([r['id'],r['head_sha'],r['workflow_id'],r['path'],r['head_branch'],r['run_attempt'],
           r['event'],r['status'],r['conclusion'],r['repository']['id'],r['head_repository']['id'],
           r['repository']['full_name'],r['repository']['owner']['id'],r['repository']['private']],
          [p['run'],p['head'],p['workflow'],p['path'],BRANCH,1,'push','completed','success',RID,RID,REPO,OWNER,False],'run')
    equal(len(jobs),1,'job-count')
    j=jobs[0]
    equal([j['id'],j['name'],j['head_sha'],j['run_attempt'],j['run_id'],j['status'],j['conclusion']],
          [p['job'],p['name'],p['head'],1,p['run'],'completed','success'],'job')
    equal([[s['number'],s['name'],s['status'],s['conclusion']] for s in j['steps']],
          [[n,name,'completed','success'] for n,name in p['steps']],'steps')
    equal(sorted([[a['id'],a['name'],a['digest'],a['size_in_bytes']] for a in artifacts]),p['artifacts'],'inventory')
    for a in artifacts:
        w=a['workflow_run']
        equal([a['expired'],w['id'],w['repository_id'],w['head_repository_id'],w['head_branch'],w['head_sha']],
              [False,p['run'],RID,RID,BRANCH,p['head']],'artifact-run')

def archive(a,b):
    equal([len(b),'sha256:'+sha(b)],[a['size_in_bytes'],a['digest']],'zip')
    if a['name']=='grillad-provenance-bench':
        expected='fingerprint.txt',PIN['report']
    else:
        expected='recipient.txt',a['name'].split('-')[-1]
    with zipfile.ZipFile(io.BytesIO(b)) as z:
        equal(z.namelist(),[expected[0]],'zip-entries')
        equal(z.infolist()[0].file_size,64,'size')
        equal(z.read(expected[0]).decode('ascii'),expected[1],'member')

def collect(key,deny):
    src=source()
    # Pinned by the control plane via the distinct Audrey connector. No foreign credential on Actions.
    observed=parse(Path('audrey.json').read_bytes())
    equal(observed['identity'],[src['repo_id'],337470304,src['repo'],False,False],'public-history-only')
    equal(observed['revision'],[src['source'],src['tree']],'tree')
    equal(observed['leaf'],src['blob'],'leaf')
    report=dict(src,run=PIN['run'],control=PIN['head'])
    equal(sha(canonical(report)).upper(),PIN['report'],'source-recipe')
    print('LAB_AUDREY_TREE_BLOB_RECIPE')
    api=GitHub(REPO,key)
    path='/actions/runs/'+str(PIN['run'])
    r=api.get(path)
    jobs=api.pages(path+'/attempts/1/jobs','jobs')
    arts=api.pages(path+'/artifacts','artifacts')
    completed(r,jobs,arts)
    print('LAB_COMPLETED_RUN',len(jobs),len(jobs[0]['steps']))
    j=jobs[0]
    deny('run',completed,dict(r,run_attempt=2),jobs,arts)
    deny('run',completed,dict(r,head_sha='0'*40),jobs,arts)
    deny('run',completed,dict(r,head_repository={'id':7}),jobs,arts)
    deny('job-count',completed,r,jobs*2,arts)
    deny('job',completed,r,[dict(j,conclusion='failure')],arts)
    deny('steps',completed,r,[dict(j,steps=j['steps'][:-1])],arts)
    deny('steps',completed,r,[dict(j,steps=[dict(s,conclusion='skipped') for s in j['steps']])],arts)
    deny('inventory',completed,r,jobs,arts[1:])
    deny('artifact-run',completed,r,jobs,[dict(a,expired=True) for a in arts])
    for a in arts:
        b=api.download(a['id'])
        archive(a,b)
        deny('zip',archive,a,b[:-1]+bytes([b[-1]^1]))
    completed(api.get(path),api.pages(path+'/attempts/1/jobs','jobs'),api.pages(path+'/artifacts','artifacts'))
    print('LAB_ARCHIVES_API_BYTES',len(arts))
    return dict(origin=src,execution=PIN,commercial=False)
