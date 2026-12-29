"""Fail-closed precondition to each gate. No identity or archive adapter is provided."""
import re
from gate import authorize, canonical, need, verify_copy_meta, sha, valid_payload, hmac

FIELDS = frozenset('domain issuer subject audience repository repoId ref source workflow workflowSha base environment event buildJob signJob installJob run attempt package version code workflowBlob protected issuerVerified upstream manifest unsigned oldSha cert sha size owner name visibility shared sender receiver ticket issued deadline challenge installProof'.split())
INTS = frozenset('buildJob signJob installJob run attempt code size issued deadline'.split())
FLAGS = frozenset(('protected','issuerVerified'))
HASHES = frozenset('manifest unsigned oldSha cert sha sender receiver installProof'.split())
GIT = frozenset('source workflowSha workflowBlob base'.split())

def strict(p, observed, t, now):
    # 'observed' comes exclusively from a separately authenticated control channel.
    need(set(p)==set(observed)==FIELDS and len(t['delivery']['runtimeBindings'])==42 and
         set(t['delivery']['runtimeBindings'])==FIELDS,'schema')
    for k in FIELDS:
        v=p[k]
        if k in INTS:
            need(type(v) is int and v>0,'integer')
        elif k in FLAGS or k=='shared':
            need(type(v) is bool,'boolean')
        else:
            need(type(v) is str and 0<len(v)<=1024 and v==v.strip()
                 and v.isprintable(),'text')
            n=64 if k in HASHES or k=='challenge' else 40 if k in GIT else 32 if k=='ticket' else 0
            if n: need(re.fullmatch('[0-9a-f]{%d}'%n,v) is not None,'format')
    authorize(p,observed,now)
    a,d,s,x=t['admission']['atRuntime'],t['delivery'],t['source'],t['product']
    need(t['status']=='INACTIVE_REVIEW_ONLY' and t['executable'] is False and
         t['on'] is None and t['realDelivery'] is False,'inert')
    expected=dict(domain=d['domain'],repository=a['repo'],repoId=a['repoId'],ref=a['ref'],
         event=a['event'],workflow=a['workflow'],environment=a['environment'],attempt=a['attempt'],
         source=s['ref'],manifest=s['manifestSHA256'],package=x['applicationId'],
         code=x['versionCode'],version=x['versionName'],cert=x['certificateDER_SHA256'],
         oldSha=x['from']['sha256'],name=d['name'],visibility=d['visibility'],shared=d['shared'])
    need(all(canonical(p[k])==canonical(v) for k,v in expected.items()),'pinned')
    need(p['unsigned']!=s['prohibitedControlDigest'] and
         len({p['sha'],p['unsigned'],p['oldSha']})==3,'candidate')
    need(p['workflowSha']!=p['base'],'parent')

def independent_readback(p, created, independently_observed, fresh, installed):
    # Never take the expected locator from the encrypted response itself.
    verify_copy_meta(p,created)
    verify_copy_meta(p,independently_observed)
    need(canonical(created)==canonical(independently_observed),'locator-changed')
    valid_payload(p,installed)
    valid_payload(p,fresh)
    need(hmac.compare_digest(fresh,installed),'independent-copy')
    return dict(independently_observed)
