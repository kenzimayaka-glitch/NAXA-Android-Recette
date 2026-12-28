"""GitHub OIDC lab. No credential returned by the verifier. No storage of JWTs."""
import base64,re,time,urllib.request,urllib.parse,os,secrets
from cryptography.hazmat.primitives.asymmetric import rsa,padding
from cryptography.hazmat.primitives import hashes
from cryptography.exceptions import InvalidSignature
from collector import StopRedirect,read_limited
from trust import need,equal,sha,canonical,parse,Reject
from proof import OWNER,REPO,RID,REF,BRANCH
ISS='https://token.actions.githubusercontent.com'
JWKS=ISS+'/.well-known/jwks'

def read(url,headers=None):
    op=urllib.request.build_opener(urllib.request.ProxyHandler({}),StopRedirect())
    with op.open(urllib.request.Request(url,headers=headers or {}),timeout=10) as r:
        need(r.status==200 and r.url==url,'endpoint')
        return parse(read_limited(r,262144))

def keys():
    conf=read(ISS+'/.well-known/openid-configuration')
    equal([conf['issuer'],conf['jwks_uri']],[ISS,JWKS],'discovery')
    need('RS256' in conf['id_token_signing_alg_values_supported'],'algorithm')
    return read(JWKS)['keys']

def issue(aud):
    url=os.environ['ACTIONS_ID_TOKEN_REQUEST_URL']
    u=urllib.parse.urlsplit(url)
    need(u.scheme=='https' and u.hostname.endswith('.actions.githubusercontent.com') and
         not u.fragment and u.username is None and u.password is None and u.port in (None,443)
         and 'audience' not in urllib.parse.parse_qs(u.query,keep_blank_values=True),'issuer-url')
    target=url+('&' if u.query else '?')+urllib.parse.urlencode({'audience':aud})
    return read(target,{'Authorization':'Bearer '+os.environ['ACTIONS_ID_TOKEN_REQUEST_TOKEN']})['value']

def dec(s):
    need(bool(re.fullmatch('[A-Za-z0-9_-]+',s)),'encoding')
    b=base64.urlsafe_b64decode(s+'='*(-len(s)%4))
    equal(base64.urlsafe_b64encode(b).decode().rstrip('='),s,'canonical')
    return b

def signed(raw,jwks):
    need(100<len(raw)<32768 and raw.count('.')==2,'jwt')
    h,p,s=raw.split('.')
    hdr=parse(dec(h))
    need(hdr['alg']=='RS256' and hdr['typ']=='JWT' and set(hdr)<=set(('alg','kid','typ','x5t')),'header')
    chosen=[k for k in jwks if k['kid']==hdr['kid']]
    need(len(chosen)==1,'kid')
    k=chosen[0]
    need(k['kty']=='RSA' and k.get('use','sig')=='sig' and k.get('alg','RS256')=='RS256','key')
    key=rsa.RSAPublicNumbers(int.from_bytes(dec(k['e']),'big'),int.from_bytes(dec(k['n']),'big')).public_key()
    need(key.key_size>=2048,'strength')
    try:
        key.verify(dec(s),(h+'.'+p).encode('ascii'),padding.PKCS1v15(),hashes.SHA256())
    except InvalidSignature:
        raise Reject('signature') from None
    return parse(dec(p))

def audience(nonce,body):
    return 'urn:grillad:lab-only:v1:'+sha(canonical([nonce,body]))

def validate(c,binding,aud,start,now):
    equal(c['iss'],ISS,'iss')
    equal(c['aud'],aud,'aud')
    need(type(c['jti']) is str and 8<=len(c['jti'])<=256,'jti')
    need(all(type(c[k]) is int for k in ['iat','exp','nbf']) and
         c['nbf']<=c['iat']<=now<c['exp'] and c['exp']-c['iat']<=600 and
         start<=c['iat'] and now-start<90,'time')
    expected=dict(repository=REPO,repository_id=str(RID),repository_owner_id=str(OWNER),
                  repository_owner=REPO.split('/')[0],repository_visibility='public',ref=REF,ref_type='branch',
                  workflow_ref=REPO+'/'+binding['path']+'@'+REF,workflow_sha=binding['sha'],sha=binding['sha'],
                  run_id=str(binding['id']),run_attempt='1',event_name='push',runner_environment='github-hosted')
    for k,v in expected.items(): equal(c.get(k),v,'claim-'+k)
    if 'job_workflow_ref' in c: equal(c['job_workflow_ref'],expected['workflow_ref'],'called-ref')
    if 'job_workflow_sha' in c: equal(c['job_workflow_sha'],binding['sha'],'called-sha')
    fixed=REPO.replace('/','@'+str(OWNER)+'/')+'@'+str(RID)
    need(c['sub'] in ['repo:'+r+':ref:'+REF for r in (REPO,fixed)] and 'environment' not in c,'subject')
    return sha(canonical([ISS,c['jti']]))
