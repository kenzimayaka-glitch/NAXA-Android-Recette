"""Inert reference model. No network, token, workflow dispatch, key or signing.
The trusted collector described in README is deliberately absent. A projection
is not cryptographic proof. Even a consistent set can only be reviewed.
"""
from hashlib import sha256
import json
import re

class Deny(Exception):
    pass

def check(value, reason):
    if value is not True:
        raise Deny(reason)

def digest(data):
    return sha256(data).hexdigest()

def same(a,b):
    return json.dumps(a,sort_keys=True,allow_nan=False) == json.dumps(b,sort_keys=True,allow_nan=False)

def decide(policy, lock, api):
    try:
        verify(policy, lock, api)
        return 'review_only'
    except (Deny, KeyError, ValueError, TypeError, AttributeError, IndexError):
        return 'reject'

def verify(policy, lock, api):
    # Production must not accept a caller-supplied lock or API responses.
    check(policy['activation'] is False and policy['release_authorized'] is False,'inactive')
    source=policy['source']
    ex=policy['execution']
    check(same(source,api['repository']) and source['private'] is True,'source repo')
    check(ex['approved_repo_id'] is not None and ex['approved_owner_id'] is not None,'unbound')
    check(ex['approved_control_sha']==lock['control'] and ex['approved_cert_sha256']==lock['cert'],'pins')
    check(lock['executor'].startswith(ex['owner']+'/') and lock['executor'] not in ex['blocked_repositories'],'scope')
    check(same(api['executor'],dict(repo=lock['executor'],id=ex['approved_repo_id'],owner_id=ex['owner_id'],private=True,ref=ex['ref'],head=lock['control'],protected=True)),'executor')
    for key in ('sha','tree','control'):
        check(bool(re.fullmatch('[0-9a-f]{40}',lock[key])),key)
    for key in ('manifest','cert','campaign','capsule','policy_digest'):
        check(bool(re.fullmatch('[0-9a-f]{64}',lock[key])),key)
    check(lock['policy_digest']==digest(json.dumps(policy,sort_keys=True).encode()),'policy')
    check(lock['sha']!=lock['control'] and lock['sha']!=policy['anchor']['sha'],'new revision')
    check(same(api['commit'],dict(sha=lock['sha'],tree=lock['tree'],manifest=lock['manifest'],verified_objects=True)),'commit')
    check(same(api['history'],dict(tip=lock['sha'],ref=source['branch'],protected=True,anchor=policy['anchor']['sha'],prior=policy['anchor']['tip'],ancestor=True,non_forced=True,reviewed=True)),'history')
    check(api['complete'] is True and api['current'] is True and api['campaign_used'] is False,'snapshot')
    expected={k:v['jobs'] for k,v in policy['gates'].items()}
    check(len(expected)==7 and sum(map(len,expected.values()))==42,'matrix')
    for item in policy['official_controller']['required']:
        expected[item]=[item]
    check(set(expected)==set(lock['procedures'])==set(api['records']),'all gates')
    seen_runs=set()
    seen_artifacts=set()
    subjects={}
    seen_jobs=set()
    for name,jobs in expected.items():
        record=api['records'][name]
        pin=lock['procedures'][name]
        run=record['run']
        rid=run['id']
        check(type(rid) is int and rid>0 and rid not in seen_runs,'run identity')
        seen_runs.add(rid)
        check(same(run,dict(id=rid,workflow_id=pin['workflow_id'],path=pin['path'],head_sha=lock['control'],
            head_branch=ex['ref'][11:],repository_id=ex['approved_repo_id'],head_repository_id=ex['approved_repo_id'],
            event='workflow_dispatch',run_attempt=1,status='completed',conclusion='success')),'run API')
        check(record['source_blob']==pin['source_blob'] and record['latest_run']==rid and record['campaign_run']==rid and record['workflow_blob']==pin['workflow_blob'],'latest pinned')
        results=record['jobs']
        check(len(results)==len(jobs) and sorted(job['name'] for job in results)==sorted(jobs),'jobs')
        for job in results:
            check(type(job['id']) is int and job['id']>0 and job['id'] not in seen_jobs,'job id')
            seen_jobs.add(job['id'])
            check(job['run_id']==rid and job['attempt']==1 and job['conclusion']=='success' and job['steps_verified'] is True,'job')
        artifact=record['artifact']
        aid=artifact['id']
        check(type(aid) is int and aid>0 and aid not in seen_artifacts,'reuse')
        seen_artifacts.add(aid)
        raw=record['download']
        check(type(raw) is bytes and 0<len(raw)<=16777216,'size')
        checksum=digest(raw)
        subjects[str(aid)]=checksum
        check(same(artifact,dict(id=aid,name='grillad-'+lock['campaign']+'-'+str(rid),run_id=rid,
            head_sha=lock['control'],size_in_bytes=len(raw),expired=False,digest='sha256:'+checksum)),'artifact API')
        expected_claim=dict(source=source,sha=lock['sha'],tree=lock['tree'],manifest=lock['manifest'],
            campaign=lock['campaign'],capsule=lock['capsule'],control=lock['control'],policy_digest=lock['policy_digest'],
            suite=name,baseline=policy['gates'].get(name,policy['official_controller'])['blob'],
            jobs=sorted(j['id'] for j in results),run=rid,attempt=1,workflow=pin,executor=api['executor'],
            artifact_id=aid,subject=checksum,stage='fixture' if name in policy['gates'] else name)
        if name=='signing-readiness':
            expected_claim['cert']=lock['cert']
        # Verified projections only. The model does not verify Sigstore signatures.
        check(record['attestation_verified'] is True and same(expected_claim,record['verified_claim']),'claim')
    check(same(api['approval'],dict(environment=policy['official_controller']['environment'],
        actor=ex['approved_owner_id'],reviewed=True,self_approved=False,campaign=lock['campaign'],
        sha=lock['sha'],control=lock['control'],manifest=lock['manifest'],cert=lock['cert'],
        package=lock['package'],version=lock['version'],code=lock['code'],runs=sorted(seen_runs),
        artifacts=subjects,release_run=lock['release_run'])),'approval')
    check(type(lock['release_run']) is int and lock['release_run']>0 and bool(re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+',lock['version'])),'release pin')
    check(lock['release_run'] not in seen_runs and lock['package']==policy['anchor']['package'] and
          type(lock['code']) is int and lock['code']>policy['anchor']['version_code'],'release identity')
