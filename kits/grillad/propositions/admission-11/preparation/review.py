"""Private staging only. There is no release command, signer or key-loading path."""
import os, re, sqlite3, stat, subprocess, tempfile, time
from pathlib import Path
from urllib.parse import quote
from trust import canonical, equal, detached, need, sha, Reject
from collector import identity, origin, collect, check_objects, check_pr

BASE='07ef9155253043d908ece59845ca51f31da2e33e'
HISTORY='cb85d9435aa19f8c6deaa187a69218d04396d390'
AUDREY='audreymendomo23-netizen/FAMILLE-NAXA'
BRANCH='work/grillad-foundation-20261127'
DENIED=('kenzimayaka-glitch/NAXA','kenzimayaka-glitch/NAXA-Android-Recette')

def policy_checks(policy,lock):
    # Pins must be provided through the independently reviewed policy, never a run input.
    need(policy['activation'] is False and policy['release_authorized'] is False,'staging-only')
    ex=policy['execution']
    need(all(ex[n] is not None for n in ('approved_repo_id','approved_control_sha',
         'approved_owner_id','approved_cert_sha256')),'unbound')
    need(lock['policy_digest']==sha(canonical(policy)),'policy')
    need(lock['anchor']==BASE and lock['prior']==HISTORY and lock['S']!=BASE,'lineage')
    source=lock['source']
    from staging import binding
    binding(policy,lock)
    e=lock['executor']
    need(e['name'] not in DENIED and
         e['id'] not in (1403444880,1514636164,1362240027) and e['name']==ex['approved_repo_name'],'dedicated')
    equal(e,dict(name=ex['approved_repo_name'],id=ex['approved_repo_id'],owner=ex['owner_id'],
                 branch='main',tip=ex['approved_control_sha'],private=True),'executor')
    need(e['tip']==lock['J'] and lock['S']!=lock['J'],'control')
    for k in ('S','T','J'):
        need(bool(re.fullmatch('[a-f0-9]{40}',lock[k])),'oid')
    for k in ('M','campaign','capsule','certificate_sha256','policy_digest'):
        need(bool(re.fullmatch('[a-f0-9]{64}',lock[k])),'digest')
    need(lock['package']=='cm.naxa.grillad' and type(lock['code']) is int and lock['code']>11 and
         bool(re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+',lock['version'])),'version')
    need(lock['certificate_sha256']==ex['approved_cert_sha256'] and lock['owner']==ex['approved_owner_id']
         and lock['owner']!=lock['dispatcher'],'role')
    required={k:v['jobs'] for k,v in policy['gates'].items()}
    need(len(required)==7 and sum(map(len,required.values()))==42,'baseline')
    required.update({'hosted-contract':['hosted-contract'],'signing-readiness':['signing-readiness']})
    need(set(required)==set(lock['procedures']),'nine')
    seen={lock['release_run']}
    for name,cells in required.items():
        pin=lock['procedures'][name]
        base=policy['gates'].get(name,policy['official_controller'])
        need(pin['path'].startswith('.github/workflows/') and pin['path']!='.github/workflows/audrey-grillad-proprietaire.yml','owner-only')
        need(pin['baseline']==base['blob'] and pin['run'] not in seen and
             type(pin['run']) is int and pin['run']>0,'binding')
        seen.add(pin['run'])
        need(set(cells)==set(pin['steps'])==set(pin['results']),'matrix')
        for cell in cells:
            steps=pin['steps'][cell]
            need(len(steps)>0 and len({s[0] for s in steps})==len(steps) and
                 all(s[2] in ('success','skipped') for s in steps) and any(s[2]=='success' for s in steps),
                 'steps')
            need(pin['results'][cell]['conclusion']=='success' and pin['results'][cell]['assertions']>0,'assertions')
        # Independently approved static plan, including conditional skips and all assertion counts.
        equal({k:v for k,v in pin.items() if k!='run'},policy['approved_plans'][name],'plan')

def check_git(bare,lock):
    bare=Path(bare).resolve(strict=True)
    need(not (bare/'objects/info/alternates').exists() and not (bare/'info/grafts').exists(),'alternates')
    def git(*args):
        r=subprocess.run(['/usr/bin/git','--no-replace-objects','--git-dir='+str(bare),*args],
                         timeout=300,capture_output=True,env={'PATH':'/usr/bin:/bin','HOME':'/nonexistent',
                         'GIT_CONFIG_NOSYSTEM':'1','GIT_NO_LAZY_FETCH':'1','GIT_ALLOW_PROTOCOL':''})
        need(r.returncode==0,'git')
        return r.stdout.strip().decode()
    need(git('rev-parse','--is-shallow-repository')=='false','shallow')
    need(git('rev-parse','HEAD')==lock['S'] and git('rev-parse','HEAD^{tree}')==lock['T'],'git-tip')
    git('fsck','--full','--strict','--no-dangling')
    for parent in (BASE,HISTORY):
        git('merge-base','--is-ancestor',parent,lock['S'])

def check_approval(history,lock):
    # Exact owner and environment, with a separate signature over all evidence.
    need(len(history)==1,'approvals')
    h=history[0]
    equal([h['state'],h['user']['id'],[(x['id'],x['name']) for x in h['environments']]],
          ['approved',lock['owner'],[(lock['environment_id'],'grillad-signing')]],'approval')
    need(lock['owner']!=lock['dispatcher'],'self-review')

def collect_dossier(policy,lock,source,executor,bare,directory,tools):
    policy_checks(policy,lock)
    need(source.repo==lock['source']['name'] and executor.repo==lock['executor']['name'],'api-binding')
    need(lock['start']<=time.time()<lock['expires'],'expiry')
    origin(source,lock)
    identity(executor,lock['executor'])
    check_pr(source,lock['pr'],lock['source'],policy['reviewers'],lock['review_base'])
    check_git(bare,lock)
    need(check_objects(source,lock['T'],directory)==lock['M'],'manifest')
    rows={}
    for name,pin in sorted(lock['procedures'].items()):
        path=name if name in policy['gates'] else policy['official_controller']['path']
        blob=source.get('/contents/'+path,ref=lock['S'])
        need(blob['sha']==pin['source_blob'] and blob['type']=='file','source-definition')
        rows[name]=collect(executor,lock,name,tools)
    need(len({x['artifact_id'] for x in rows.values()})==9,'duplicate-evidence')
    ids=[i for x in rows.values() for i in x['jobs']]
    need(len(ids)==44 and len(set(ids))==44,'jobs')
    route='/actions/runs/'+str(lock['release_run'])
    release=executor.get(route)
    equal([release[k] for k in ('id','path','workflow_id','head_sha','head_branch','event','run_attempt',
          'status')],[lock['release_run'],policy['release_path'],policy['release_id'],lock['J'],'main',
          'workflow_dispatch',1,'in_progress'],'release')
    need(release['repository']['id']==release['head_repository']['id']==lock['executor']['id'] and
         release['actor']['id']==release['triggering_actor']['id']==lock['dispatcher'],'initiator')
    check_approval(executor.get(route+'/approvals'),lock)
    origin(source,lock)
    identity(executor,lock['executor'])
    need(time.time()<lock['expires'],'expired')
    return {'scope':'grillad-review-only-v1','lock':lock,'evidence':rows}

def review(policy,lock,review_key,lock_sig,owner_key,owner_sig,**inputs):
    need(review_key!=owner_key and sha(review_key)==policy['review_key_pin']
         and sha(owner_key)==policy['owner_key_pin'],'independent-keys')
    detached(review_key,b'GRILLAD-LOCK-V1\0'+canonical(lock),lock_sig)
    dossier=collect_dossier(policy,lock,**inputs)
    detached(owner_key,b'GRILLAD-REVIEW-V1\0'+canonical(dossier),owner_sig)
    return {'decision':'review_only','digest':sha(canonical(dossier)),'release_authorized':False}

# Single trusted host only. A fresh runner-local DB is never an admission registry.
# Provision on an independent persistent service before considering any activation.
SCHEMA="""CREATE TABLE used(
 campaign TEXT PRIMARY KEY, run INTEGER UNIQUE NOT NULL,
 dossier TEXT UNIQUE NOT NULL, app TEXT NOT NULL, version INTEGER NOT NULL,
 UNIQUE(app,version)
) STRICT;"""
def reserve_once(db,lock,digest):
    path=Path(db)
    info=path.lstat()
    need(stat.S_ISREG(info.st_mode) and info.st_nlink==1 and info.st_uid==os.getuid()
         and not info.st_mode&0o077 and not path.parent.stat().st_mode&0o022,'registry')
    need(bool(re.fullmatch('[0-9a-f]{64}',digest)),'dossier-digest')
    con=sqlite3.connect('file:'+quote(str(path.resolve(strict=True)))+'?mode=rw',uri=True,isolation_level=None,timeout=10)
    try:
        con.execute('pragma synchronous=FULL')
        con.execute('begin immediate')
        need(lock['start']<=time.time()<lock['expires'],'expired')
        need(con.execute("select sql from sqlite_master where type='table' and name='used'").fetchone()==
             (SCHEMA.rstrip(';'),),'schema')
        prev=con.execute('select max(version) from used where app=?',(lock['package'],)).fetchone()[0]
        need(prev is None or lock['code']>prev,'downgrade')
        con.execute('insert into used values(?,?,?,?,?)',(lock['campaign'],lock['release_run'],digest,
                                                        lock['package'],lock['code']))
        con.commit()
    except sqlite3.IntegrityError:
        raise Reject('replay') from None
    finally:
        con.close()

def signer_boundary(directory):
    # No signer linkage. Inspection of the input allowlist is the only operation.
    p=Path(directory)
    need(not p.is_symlink() and {x.name for x in p.iterdir()}=={'review.json','source.cms'},'isolation')
    for item in p.iterdir():
        need(not item.is_symlink() and item.is_file() and item.stat().st_nlink==1,'special-file')
    raise Reject('signer-disabled')
