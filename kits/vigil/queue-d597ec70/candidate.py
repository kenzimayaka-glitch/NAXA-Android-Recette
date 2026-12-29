"""Offline guard for this immutable build. Not an identity issuer or signing workflow."""
import json
from pathlib import Path
from gate import need, sha, canonical, hmac
from strict import strict

SOURCE = 'd597ec70da3360d1711aac2a41fab30d4d35ef96'
MANIFEST = '1080f0c4b555f4ce1cdbe9c586d28b70409945c6e94e60a52e0dd1d042cfc61c'
UNSIGNED = '6598b00d825483200f90c15991d32fe7309201f9e086bf140b7687a4a7f607e9'
LENGTH = 12158914
INPUTS = 105
BYTES = 1580100
RECIPE = '4ea397a2d5f9d1ff00612d2f256802cdd23a0672'
CONTROL = 52543183398
OLD = '1a3f79c5c5488b2c7986e2cfaf6d53435f3c6c0bde7ae4b5d8fb9c469a2e0781'
CERT = '364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c'

def validate_manifest(m,t):
    s,x=m['source'],t['source']
    actual=s['manifest']
    need(s['ref']==x['ref']==SOURCE,'source')
    need(sha(canonical(actual))==x['manifestSHA256']==s['manifestSHA256']==MANIFEST,'manifest')
    need(len(actual)==s['count']==x['count']==INPUTS and
         sum(f[2] for f in actual.values())==s['totalBytes']==x['totalBytes']==BYTES,'inputs')
    need(s['configurationIncluded'] is False and x['configurationIncluded'] is False,'config')
    need(x['configuredUnsignedDigest']==UNSIGNED and x['configuredUnsignedByteCount']==LENGTH,'release')
    need(UNSIGNED not in x['supersededUnsigned'] and x['prohibitedControlDigest']!=UNSIGNED,'superseded')
    need(x['manifestCommit']=='ddb862d68e1acfcd789c9666b6dc44326052a881' and x['manifestPath']=='kits/vigil/queue-d597ec70/manifest.json','manifest-location')
    need(t['historical']['blob']==m['signature']['referenceWorkflowBlob']=='cb095921f1db9e7365ca4355734a611d438619bb','workflow')
    recipe=t['jobs']['build']['configurationRecipe']
    need(recipe['workflowBlob']==RECIPE and recipe['controlRun']==CONTROL,'recipe')
    product=t['product']
    need(product['certificateDER_SHA256']==m['signature']['certificateSHA256']==CERT,'certificate')
    need(product['from']['sha256']==m['signature']['upgradeFrom']['sha256']==OLD,'predecessor')
    need(product['applicationId']==m['package']=='cm.naxa.naxasecurity' and
         product['versionCode']==m['versionCode']==5 and product['versionName']==m['versionName']=='0.1.4','version')
    need(t['historical']['stageOrder']==['build','sign','install'] and
         all(t['jobs'][j]['environment']=='production' for j in t['historical']['stageOrder']),'protected-jobs')

def check_unsigned(blob):
    need(type(blob) is bytes and len(blob)==LENGTH and hmac.compare_digest(sha(blob),UNSIGNED),'unsigned-bytes')

def check_binding(p,observed,t,m,now):
    validate_manifest(m,t)
    strict(p,observed,t,now)
    need(p['unsigned']==UNSIGNED,'exact-unsigned')

def require_activation(t):
    need(t['admission']['identityDecision']!='HOLD' and t['delivery']['adapterReady'] is True,'no-adapter')
    # Never activate a handoff from this standalone review package.
    need(False,'review-only')
