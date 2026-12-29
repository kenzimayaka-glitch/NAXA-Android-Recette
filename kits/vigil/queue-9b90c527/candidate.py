"""Offline guard for this immutable build. Not an identity issuer or signing workflow."""
import json
from pathlib import Path
from gate import need, sha, canonical, hmac
from strict import strict

SOURCE = '9b90c527cca33b105b293f8eda826450424503e3'
MANIFEST = '187218460591b9f6538b82ad12db339a1e8e2e72e60a5de61addc18c3e0ce765'
UNSIGNED = '688a46d8c1214c05c77ef93a5dc594f788aa99c94b7da3b94480c34468a0781c'
LENGTH = 12158914
INPUTS = 105
BYTES = 1580042
RECIPE = '12db9c441e1f83be4232d2035b4eba7cbf5a1a1b'
CONTROL = 52540425030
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
    need(x['manifestCommit']=='6ab7f9a86a4a5b0df71b6c44f5ec0c1a7856a18d' and x['manifestPath']=='kits/vigil/queue-9b90c527/manifest.json','manifest-location')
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
