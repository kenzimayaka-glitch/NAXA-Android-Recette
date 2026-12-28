"""Invented offline API projections. Never attestations or production approvals."""
from copy import deepcopy
import json
from pathlib import Path
from policy_model import decide, digest

policy=json.loads(Path('policy.json').read_text())
observed=json.loads(Path('observed.json').read_text())
assert not observed['private'] and observed['source_run_count']==0
assert observed['sha']==policy['anchor']['sha'] and observed['tree']==policy['anchor']['tree']
assert observed['tip']!=observed['sha'] and observed['compare']['ahead']==185
assert policy['activation'] is False and policy['release_authorized'] is False
p=deepcopy(policy)
e=p['execution']
e.update(approved_repo_id=8000000001,approved_owner_id=8000000002,approved_control_sha='c'*40,approved_cert_sha256='d'*64)
lock=dict(control='c'*40,sha='a'*40,tree='b'*40,cert='d'*64,manifest='1'*64,campaign='2'*64,capsule='3'*64,
    executor=e['owner']+'/synthetic-only',package='cm.naxa.grillad',version='1.0.4',code=12,release_run=999,
    policy_digest=digest(json.dumps(p,sort_keys=True).encode()),procedures={})
api=dict(repository=deepcopy(p['source']),commit=dict(sha='a'*40,tree='b'*40,manifest='1'*64,verified_objects=True),
    executor=dict(repo=lock['executor'],id=8000000001,owner_id=e['owner_id'],private=True,ref='refs/heads/main',head='c'*40,protected=True),
    history=dict(tip='a'*40,ref=p['source']['branch'],protected=True,anchor=p['anchor']['sha'],prior=p['anchor']['tip'],ancestor=True,non_forced=True,reviewed=True),
    campaign_used=False,complete=True,current=True,records={})
items=list(p['gates'])+p['official_controller']['required']
subjects={}
runs=[]
for i,name in enumerate(items):
    rid=100+i
    runs.append(rid)
    aid=200+i
    pin=dict(workflow_id=300+i,path='.github/workflows/example-'+str(i)+'.yml',
             workflow_blob=str(i)*40,source_blob='e'*40)
    lock['procedures'][name]=pin
    run=dict(id=rid,workflow_id=300+i,path=pin['path'],head_sha='c'*40,head_branch='main',repository_id=8000000001,
             head_repository_id=8000000001,event='workflow_dispatch',run_attempt=1,status='completed',conclusion='success')
    jobs=[dict(id=1000+100*i+j,name=label,run_id=rid,attempt=1,conclusion='success',steps_verified=True)
          for j,label in enumerate(p['gates'].get(name,dict(jobs=[name]))['jobs'])]
    raw=('SYNTHETIC-'+str(i)).encode()
    subjects[str(aid)]=digest(raw)
    artifact=dict(id=aid,name='grillad-'+'2'*64+'-'+str(rid),run_id=rid,head_sha='c'*40,
                  size_in_bytes=len(raw),expired=False,digest='sha256:'+digest(raw))
    claim=dict(source=deepcopy(p['source']),sha='a'*40,tree='b'*40,manifest='1'*64,campaign='2'*64,capsule='3'*64,
        control='c'*40,policy_digest=lock['policy_digest'],suite=name,baseline=p['gates'].get(name,p['official_controller'])['blob'],
        jobs=[j['id'] for j in jobs],run=rid,attempt=1,workflow=deepcopy(pin),executor=deepcopy(api['executor']),
        artifact_id=aid,subject=digest(raw),stage='fixture' if i<7 else name)
    if name=='signing-readiness': claim['cert']='d'*64
    api['records'][name]=dict(run=run,latest_run=rid,campaign_run=rid,workflow_blob=pin['workflow_blob'],
        source_blob=pin['source_blob'],jobs=jobs,artifact=artifact,download=raw,attestation_verified=True,verified_claim=claim)
api['approval']=dict(environment='grillad-signing',actor=8000000002,reviewed=True,self_approved=False,
    campaign='2'*64,sha='a'*40,control='c'*40,manifest='1'*64,cert='d'*64,package='cm.naxa.grillad',
    version='1.0.4',code=12,runs=runs,artifacts=subjects,release_run=999)
assert decide(p,lock,api)=='review_only'
assert decide(policy,lock,api)=='reject'
print('DORMANT_POLICY_REJECTS_UNBOUND 1','SYNTHETIC_CONTROL_REVIEW_ONLY 1')
def deny(path, value):
    bad=deepcopy(api)
    target=bad
    for k in path[:-1]: target=target[k]
    if value is None: del target[path[-1]]
    else: target[path[-1]]=value
    if decide(p,lock,bad)!='reject': raise RuntimeError(str(path))
common=[
 ('repository.repo','other/repo'),('repository.id',999),('repository.owner_id',1),('repository.private',False),
 ('repository.branch','refs/heads/main'),('executor.id',1),('executor.repo','other/NAXA'),('executor.private',False),
 ('executor.protected',False),('executor.ref','refs/heads/fork'),('executor.head','a'*40),
 ('commit.sha','c'*40),('commit.tree','0'*40),('commit.manifest','0'*64),('commit.verified_objects',False),
 ('history.tip',observed['tip']),('history.reviewed',False),('history.ancestor',False),('history.non_forced',False),
 ('history.protected',False),('history.ref','refs/heads/qa'),('campaign_used',True),('complete',False),('current',False),
 ('approval.actor',3),('approval.self_approved',True),('approval.reviewed',False),('approval.environment','fixture'),
 ('approval.release_run',4),('approval.code',11),('approval.cert','a'*64),('approval.artifacts',{}),('approval.runs',[]),
 ('approval',None)]
for key,value in common: deny(key.split('.'),value)
each=[
 ('run.head_sha','a'*40),('run.head_branch','other'),('run.workflow_id',5),('run.path','owner.yml'),
 ('run.head_repository_id',1),('run.repository_id',1),('run.run_attempt',2),('run.event','pull_request_target'),
 ('run.conclusion','failure'),('run.status','in_progress'),('latest_run',888),('campaign_run',888),
 ('workflow_blob','f'*40),('source_blob','f'*40),('download',b'changed'),('artifact.digest','sha256:'+'f'*64),
 ('artifact.expired',True),('artifact.name','other'),('artifact.head_sha','a'*40),('artifact.run_id',555),
 ('artifact.size_in_bytes',0),('artifact.id',9999),('attestation_verified',False),('verified_claim',None),
 ('verified_claim.sha','0'*40),('verified_claim.tree','0'*40),('verified_claim.baseline','0'*40),
 ('verified_claim.manifest','f'*64),('verified_claim.subject','f'*64),('verified_claim.capsule','a'*64),
 ('verified_claim.campaign','a'*64),('verified_claim.run',4),('verified_claim.attempt',2),('verified_claim.stage','release')]
for name in items:
    deny(['records',name],None)
    for key,value in each: deny(['records',name]+key.split('.'),value)
    for j in range(len(api['records'][name]['jobs'])):
        deny(['records',name,'jobs',j],None)
        deny(['records',name,'jobs',j,'conclusion'],'skipped')
        deny(['records',name,'jobs',j,'steps_verified'],False)
deny(['records','signing-readiness','verified_claim','cert'],'f'*64)
deny(['records',items[1],'artifact','id'],200)
deny(['records',items[1],'run','id'],100)
deny(['records',items[1],'jobs',0,'id'],1000)
deny(['records',items[5],'jobs',1,'name'],api['records'][items[5]]['jobs'][0]['name'])
jobs=sum(len(x['jobs']) for x in api['records'].values())
assert jobs==44 and len(items)==9
print('SYNTHETIC_REJECTIONS',len(common),len(items)*(len(each)+1),3*jobs,5,'TOTAL',len(common)+len(items)*(len(each)+1)+3*jobs+5)
print('MATRIX 7 SUITES 42 CELLS 2 EXTRA CONTROLS OFFICIAL_RUNS 0 SIGNATURES 0')
