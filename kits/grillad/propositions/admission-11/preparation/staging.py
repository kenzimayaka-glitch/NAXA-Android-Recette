"""Provisioning review only. No credentials in records. No signing interface."""
from pathlib import Path
import re, time
from trust import need, equal, canonical, parse, sha, detached, Reject
from review import BASE,HISTORY,AUDREY,BRANCH,DENIED,review,reserve_once
from collector import identity

TREE='85b08a3803026f14ea65c77d6ef01b201077060d'
ORIGINAL=dict(name=AUDREY,id=1457255045,owner=337470304,anchor=BASE,tree=TREE,prior=HISTORY)

def chain(raw):
    # GitHub comparison record, independent of the mandatory full Git fsck.
    rows=raw.decode('ascii').splitlines()
    need(len(rows)==186 and rows[0]=='commit\ttree\tparent','history-count')
    previous=HISTORY
    visited={previous}
    for row in rows[1:]:
        commit,tree,parent=row.split('\t')
        need(bool(re.fullmatch('[a-f0-9]{40}',commit)) and bool(re.fullmatch('[a-f0-9]{40}',tree))
             and parent==previous and commit not in visited,'history-link')
        visited.add(commit)
        previous=commit
    need(previous==BASE and tree==TREE,'history-terminal')
    return sha(raw)

def resources(source,executor):
    need(source['private'] is True and source['owner']==337470304 and source['id']!=ORIGINAL['id']
         and source['name'].startswith('audreymendomo23-netizen/') and source['name']!=AUDREY,
         'private-successor')
    need(executor['private'] is True and executor['id'] not in (1403444880,1514636164,1362240027,source['id'])
         and executor['name'] not in DENIED and executor['owner']!=source['owner'],'dedicated-executor')
    for item in (source,executor):
        need(type(item['id']) is int and item['id']>0 and type(item['owner']) is int and item['owner']>0
             and bool(re.fullmatch(r'[A-Za-z0-9-]+/[A-Za-z0-9_.-]+',item['name'])),'repo-name')
    need(executor['owner']!=287622093,'enterprise-organization-required')

def binding(policy,lock):
    b=policy['binding']
    equal(b['archive'],ORIGINAL,'original')
    resources(b['source'],b['executor'])
    need(b['jobly_sponsor']==287622093 and b['attestation_entitlement']=='private-ghe-cloud'
         and b['dedicated'] is True and b['no_new_cost'] is True,'capability')
    for key,branch,tip in [('source',BRANCH,lock['S']),('executor','main',lock['J'])]:
        equal(lock[key],dict(b[key],branch=branch,tip=tip),'delegated-identity')
    equal(policy['execution']['owner_id'],b['executor']['owner'],'organization')
    equal(policy['execution']['approved_repo_id'],b['executor']['id'],'repository')

def controls(api,repo,lock,production):
    rules=api.get('/rules/branches/'+repo['branch'])
    kinds={r['type'] for r in rules}
    need({'deletion','non_fast_forward','pull_request','required_signatures'}<=kinds,'missing-rules')
    pr=[x['parameters'] for x in rules if x['type']=='pull_request']
    need(any(x.get('required_approving_review_count',0)>=1 and x.get('dismiss_stale_reviews_on_push') is True
             and x.get('require_last_push_approval') is True for x in pr),'review-rules')
    if not production:
        return
    target=api.get('/environments/grillad-signing')
    need(target['id']==lock['environment_id'] and target['name']=='grillad-signing' and
         target['can_admins_bypass'] is False and
         target['deployment_branch_policy']['protected_branches'] is True,'environment')
    reviewers=[x for x in target['protection_rules'] if x['type']=='required_reviewers']
    need(len(reviewers)==1 and reviewers[0]['prevent_self_review'] is True,'reviewer-rules')
    equal([(entry['type'],entry['reviewer']['id']) for entry in reviewers[0]['reviewers']],
          [('User',lock['owner'])],'reviewer-pin')

def stage(policy_bytes,expected_policy_sha,signatures,authority_keys,ancestry,lock,registry,tools,**inputs):
    # expected_policy_sha and the public keys are independent protected inputs
    # from a supervisor outside this checkout. No caller or ledger configured here.
    need(sha(policy_bytes)==expected_policy_sha,'unapproved-policy')
    policy=parse(policy_bytes)
    need(policy['activation'] is False and policy['release_authorized'] is False,'inert')
    need(set(authority_keys)=={'audrey','jobly','reviewer','owner'} and len(set(authority_keys.values()))==4,
         'distinct-authorities')
    for role in ('audrey','jobly'):
        detached(authority_keys[role],b'GRILLAD-BINDING-V1\0'+policy_bytes,signatures[role])
    binding(policy,lock)
    need(policy['binding']['ancestry_sha256']==chain(ancestry),'ancestry-record')
    need(policy['verifier_sha256']==tools[1] and policy['trust_root_sha256']==tools[3],'tools')
    need(lock['expires']-lock['start']<=policy['max_seconds'] and lock['start']<=time.time()<lock['expires'],'window')
    for key in ('source','executor'):
        api=inputs[key]
        identity(api,lock[key])
        controls(api,lock[key],lock,key=='executor')
    result=review(policy,lock,authority_keys['reviewer'],signatures['lock'],authority_keys['owner'],
                  signatures['approval'],tools=tools,**inputs)
    need(result['decision']=='review_only' and result['release_authorized'] is False,'review-only')
    # Consume a staging dossier only. A later production service must own its own state.
    reserve_once(registry,lock,result['digest'])
    return result
