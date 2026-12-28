"""Isolated negative and reference tests. Requires only public, existing evidence."""
from pathlib import Path
import base64, concurrent.futures, copy, io, json, os, shutil, sqlite3, subprocess, tempfile, time, urllib.error, zipfile
from collector import GitHub,check_run,check_objects,report,identity
from trust import sha,parse,need,Reject,verify_bundle,detached,canonical
from review import policy_checks,signer_boundary,reserve_once,SCHEMA,check_approval,check_git,AUDREY

def blocked(label,call):
    try: call()
    except Reject as e:
        if str(e)!=label:
            print('UNEXPECTED '+str(e).upper().replace('-','_'))
            raise
        return 1
    raise RuntimeError(label)

def attest():
    ext=parse(Path("external.json").read_bytes())
    root=ext['root'].encode()
    bundle=parse(ext['bundle'])
    data=base64.b64decode(ext['artifact'],validate=True)
    need(sha(data)=='49a3aa6075e0f49f82843e74b5baa614ad2a588e6675612bf108a0a008c5ac25','fixture')
    need(sha(ext['bundle'].encode())=='88e35c3496fc9b9bd29629b69271bd32738e170f0d85a12d67da0c72c743f3bd','fixture')
    cli='/usr/bin/gh'
    if not Path(cli).is_file(): cli='/usr/local/bin/gh'
    pin=sha(Path(cli).read_bytes())
    print('CLI_SHA256 '+pin.upper())
    ctx=dict(repo='malancas/attest-demo',repo_id=804070735,owner_id=16248153,visibility='public',
        control='95baf27389e83e6a5c48f42e190d48d7abcea19e',signer='09b495c3f12c7881b3cc17209a327792065c1a1d',
        san='https://github.com/github/artifact-attestations-workflows/.github/workflows/attest.yml@09b495c3f12c7881b3cc17209a327792065c1a1d',
        workflow='.github/workflows/shared.yml',run=9228858953,name='github_provenance_demo-0.0.0-py3-none-any.whl',
        type='https://slsa.dev/provenance/v1')
    def verify(b=bundle,raw=data,params=ctx,trust=root):
        return verify_bundle(cli,pin,trust,'455b3fe53e2678889f093d66ebbfda5f12ebb9d682b146c3535fa04e97689787',raw,b,params)
    need(isinstance(verify(),dict),'slsa')
    print('EXTERNAL_SIGSTORE_REFERENCE_VERIFIED 1')
    altered=copy.deepcopy(bundle)
    sig=bytearray(base64.b64decode(altered['dsseEnvelope']['signatures'][0]['sig']))
    sig[-1]^=1
    altered['dsseEnvelope']['signatures'][0]['sig']=base64.b64encode(sig).decode()
    blocked('sigstore',lambda:verify(b=altered))
    blocked('sigstore',lambda:verify(raw=data+b'changed'))
    blocked('sigstore',lambda:verify(params=dict(ctx,control='0'*40)))
    blocked('sigstore',lambda:verify(params=dict(ctx,san=ctx['san']+'-other')))
    blocked('fulcio-21',lambda:verify(params=dict(ctx,run=9228858954)))
    blocked('fulcio-15',lambda:verify(params=dict(ctx,repo_id=1)))
    blocked('trust-root',lambda:verify(trust=root+b' '))
    blocked('sigstore',lambda:verify(params=dict(ctx,visibility='private')))
    print('SIGSTORE_REJECTED 8')
    # Existing Ed25519 RFC 8032 §7.1 test 1. No private key and no signing operation.
    pub=bytes.fromhex('d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a')
    signature=bytes.fromhex('e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e06522490155'
                            '5fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b')
    detached(pub,b'',signature)
    blocked('detached-signature',lambda:detached(pub,b'GRILLAD-REVIEW-V1\0',signature))
    print('DETACHED_REFERENCE 1 UNRELATED_REVIEW_DENIED 1')

def controls():
    policy=parse(Path('policy.json').read_bytes())
    blocked('unbound',lambda:policy_checks(policy,{}))
    blocked('duplicate',lambda:parse('{"a":1,"a":2}'))
    snap=parse(Path('snapshot.json').read_bytes())
    class Recorded:
        def get(self,path=''):
            return snap['repository'] if not path else snap['trees'][path.split('/')[-1]]
    src=dict(name=AUDREY,id=1457255045,owner=337470304,branch='work/grillad-foundation-20261127')
    blocked('repository-identity',lambda:identity(Recorded(),src))
    print('GITHUB_SNAPSHOT_PUBLIC_AUDREY_DENIED 1')
    try:
        blocked('repository-identity',lambda:identity(GitHub(AUDREY),src))
        print('GITHUB_LIVE_PUBLIC_AUDREY_DENIED 1')
    except (urllib.error.URLError,TimeoutError,OSError):
        print('GITHUB_LIVE_UNAVAILABLE 1')
    run=snap['run']
    lock=dict(executor={'id':run['repository']['id']},J=run['head_sha'],dispatcher=run['actor']['id'])
    blocked('run',lambda:check_run(run,lock,dict(run=run['id'],workflow_id=run['workflow_id'],path=run['path'])))
    print('ACTUAL_NON_RELEASE_RUN_DENIED 1')
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp)
        for row in snap['trees'][snap['root']]['tree']:
            p=d/row['path']
            p.write_bytes(base64.b64decode(snap['blobs'][row['path']]))
            p.chmod(0o755 if row['mode']=='100755' else 0o644)
        h=check_objects(Recorded(),snap['root'],d)
        print('GIT_KIT_TREE_VERIFIED 3 MANIFEST '+h.upper())
        extra=d/'extra'
        extra.write_bytes(b'other')
        blocked('extra',lambda:check_objects(Recorded(),snap['root'],d))
        extra.unlink()
        p.write_bytes(p.read_bytes()+b' ')
        blocked('blob',lambda:check_objects(Recorded(),snap['root'],d))
        p.unlink()
        p.symlink_to(d)
        blocked('path',lambda:check_objects(Recorded(),snap['root'],d))
        print('GIT_OBJECTS_DENIED 3')
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp)
        (d/'unexpected').touch()
        blocked('isolation',lambda:signer_boundary(d))
        (d/'unexpected').unlink()
        (d/'review.json').touch()
        (d/'source.cms').touch()
        blocked('signer-disabled',lambda:signer_boundary(d))
        (d/'source.cms').unlink()
        (d/'source.cms').symlink_to(d/'review.json')
        blocked('special-file',lambda:signer_boundary(d))
        print('SIGNER_BOUNDARY_DENIED 3')
    lock=dict(owner=10,dispatcher=9,environment_id=4)
    blocked('approvals',lambda:check_approval([],lock))
    blocked('approval',lambda:check_approval([dict(state='approved',user={'id':9},environments=[])],lock))
    print('APPROVAL_DENIED 2')
    for name in ('../report.json','other.txt'):
        out=io.BytesIO()
        with zipfile.ZipFile(out,'w') as z:z.writestr(name,b'{}')
        blocked('report-file',lambda:report(out.getvalue()))
    print('ARCHIVE_DENIED 2')

def replay():
    with tempfile.TemporaryDirectory() as tmp:
        db=Path(tmp)/'review.sqlite'
        db.touch(mode=0o600)
        con=sqlite3.connect(db)
        con.execute(SCHEMA)
        con.commit()
        con.close()
        lock=dict(campaign='a'*64,release_run=123,package='cm.naxa.grillad',code=12,start=time.time()-1,expires=time.time()+60)
        def reserve(_):
            try: reserve_once(db,lock,'b'*64)
            except Reject: return 0
            return 1
        with concurrent.futures.ThreadPoolExecutor(8) as pool:
            winners=sum(pool.map(reserve,range(16)))
        need(winners==1,'race')
        for field in ('campaign','release_run','digest'):
            new=dict(lock,code=13,campaign='c'*64,release_run=124)
            if field!='digest': new[field]=lock[field]
            blocked('replay',lambda:reserve_once(db,new,('b' if field=='digest' else 'd')*64))
        blocked('expired',lambda:reserve_once(db,dict(lock,expires=time.time()-1),'c'*64))
        blocked('downgrade',lambda:reserve_once(db,dict(lock,code=11),'c'*64))
        print('REGISTRY_CONCURRENT 16 WINNERS 1 REPLAY_DENIED 3 STALE_DENIED 2')
def scoped_run():
    live=parse(Path('own-run.json').read_bytes())
    need(live['event']=='push' and live['repository']['id']==1403444880,'physical-boundary')
    blocked('run',lambda:check_run(live,dict(executor={'id':1403444880},J=live['head_sha'],dispatcher=live['actor']['id']),
            dict(run=live['id'],workflow_id=live['workflow_id'],path=live['path'])))
    print('JOBLY_LIVE_PUSH_DENIED 1')

def migration():
    from staging import chain,resources,controls,stage
    hist=Path('ancestry.tsv').read_bytes()
    print('ANCESTRY 185 '+chain(hist).upper())
    rows=hist.splitlines(True)
    blocked('history-count',lambda:chain(b''.join(rows[:-1])))
    blocked('history-link',lambda:chain(b''.join(rows[:25]+[rows[26],rows[25]]+rows[27:])))
    snap=parse(Path('resources.json').read_bytes())
    src,shared,physical=snap
    blocked('private-successor',lambda:resources(src,physical))
    proposed=dict(name='audreymendomo23-netizen/synthetic-only',id=100,private=True,owner=337470304)
    blocked('dedicated-executor',lambda:resources(proposed,shared))
    blocked('dedicated-executor',lambda:resources(proposed,physical))
    blocked('enterprise-organization-required',lambda:resources(proposed,dict(physical,id=222,name='user/example')))
    class Projection:
        def __init__(self):
            self.rules=[dict(type=k) for k in ['deletion','non_fast_forward','required_signatures']]
            self.rules.append(dict(type='pull_request',parameters=dict(required_approving_review_count=1,
                dismiss_stale_reviews_on_push=True,require_last_push_approval=True)))
            self.env=dict(id=32,name='grillad-signing',can_admins_bypass=False,
                deployment_branch_policy=dict(protected_branches=True),protection_rules=[dict(type='required_reviewers',
                prevent_self_review=True,reviewers=[dict(type='User',reviewer={'id':11})])])
        def get(self,path):
            return self.env if path.startswith('/environments/') else self.rules
    def check(x):controls(x,dict(branch='main'),dict(owner=11,environment_id=32),True)
    f=Projection()
    check(f)
    f.env['can_admins_bypass']=True
    blocked('environment',lambda:check(f))
    f=Projection()
    f.env['protection_rules'][0]['prevent_self_review']=False
    blocked('reviewer-rules',lambda:check(f))
    f=Projection()
    f.env['protection_rules'][0]['reviewers'][0]['reviewer']['id']=99
    blocked('reviewer-pin',lambda:check(f))
    f=Projection()
    f.rules.pop(1)
    blocked('missing-rules',lambda:check(f))
    blocked('unapproved-policy',lambda:stage(b'{}','0'*64,{}, {},hist,{},None,None))
    print('ANCESTRY_DENIED 2 REPOSITORY_DENIED 4 RULES_DENIED 4 POLICY_DENIED 1')
import sys
if 'migration' in sys.argv:
    migration()
elif 'attestation' in sys.argv:
    scoped_run()
    attest()
else:
    controls()
    replay()
    scoped_run()
    attest()
print('NO_RELEASE NO_SIGNING NO_DEPLOYMENT')
