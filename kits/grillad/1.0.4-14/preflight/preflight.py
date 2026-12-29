"""Additional GrillaD preflight only. No path to sign or deploy.
Consume independently verified receipts only after existing trust and environment checks.
Input equality is not authentication. This stage only rejects inconsistent evidence.
"""
from hashlib import sha256
import json
import re


def require(test, reason):
    if not test:
        raise ValueError(reason)


def canonical(v):
    return json.dumps(v, sort_keys=True, separators=(',', ':'), ensure_ascii=False, allow_nan=False).encode()


def digest(v):
    return sha256(canonical(v)).hexdigest()


def bind(plan, observations):
    require(plan['activated'] is False and plan['can_sign'] is False, 'inert')
    require(plan['package']=='cm.naxa.grillad' and plan['version']=='1.0.4' and plan['code']==14,'scope')
    require(len(plan['procedures'])==9 and sum(len(v['jobs']) for v in plan['procedures'].values())==44,'matrix')
    fingerprint=digest(plan)
    require(observations['policy']==fingerprint,'policy')
    require(observations['source_sha']==plan['source_sha'] and observations['tree']==plan['tree'],'source')
    require(observations['source_private'] is True and observations['executor_private'] is True,'visibility')
    for k in ['source_repo_id','executor_repo_id','executor_owner_id','controller','certificate','receiver_key','environment_id']:
        pin=plan['authority'][k]
        require(pin is not None and pin==observations[k] and type(pin)==type(observations[k]),'authority:'+k)
        if k.endswith('_id'):
            require(type(pin) is int and pin>0,'identity')
        else:
            require(isinstance(pin,str) and re.fullmatch('[0-9a-f]{40}' if k=='controller' else '[0-9a-f]{64}',pin),'pin')
    source=observations['source_repo_id']
    require(source!=1457255045 and observations['source_owner_id']==337470304 and observations['source_ref']=='refs/heads/work/grillad-foundation-20261127','successor')
    require(observations['executor_repo_id'] not in (source,1403444880,1514636164,1362240027) and observations['executor_owner_id']!=337470304,'dedicated')
    require(observations['executor_ref']=='refs/heads/main' and observations['attempt']==1,'control')
    require(observations['mode']=='verified-private-receipts' and observations['campaign_state']=='reserved','receipts')
    require(set(observations['evidence'])==set(plan['procedures']),'procedures')
    seen={k:set() for k in ('run','job','artifact','nonce','receipt')}
    for name,p in plan['procedures'].items():
        observed=observations['evidence'][name]
        require(observed['baseline']==p['blob'] and observed['attempt']==1 and observed['conclusion']=='success','procedure')
        require(observed['controller']==observations['controller'] and observed['policy']==fingerprint,'controller')
        require(observed['source_sha']==plan['source_sha'] and observed['tree']==plan['tree'],'source')
        require(observed['campaign']==observations['campaign'] and re.fullmatch('[a-f0-9]{64}',observed['campaign']),'campaign')
        require(observed['run'] not in seen['run'] and type(observed['run']) is int and observed['run']>0,'run')
        seen['run'].add(observed['run'])
        require(set(p['jobs'])==set(observed['jobs']) and len(p['jobs'])==len(observed['jobs']),'jobs')
        for field in ['artifact','nonce','receipt']:
            value=observed[field]
            require((type(value) is int and value>0) if field=='artifact' else bool(re.fullmatch('[0-9a-f]{64}',value)),'type')
            require(value not in seen[field], 'reused:'+field)
            seen[field].add(value)
        require(observed['api_digest']==observed['bytes_digest']==observed['receipt_digest'] and re.fullmatch('sha256:[0-9a-f]{64}',observed['api_digest']),'artifact')
        for label,j in observed['jobs'].items():
            require(type(j['job']) is int and j['job']>0 and j['job'] not in seen['job'],'job-id')
            seen['job'].add(j['job'])
            require(j['run']==observed['run'] and j['name']==label and j['conclusion']=='success','job')
            require(p['approved_steps'] is not None and canonical(p['approved_steps'][label])==canonical(j['steps']) and j['steps'],'steps')
            require(type(j['assertions']) is int and j['assertions']>0 and j['assertions']==p['assertions'][label],'assertions')
    return 'review_only'
