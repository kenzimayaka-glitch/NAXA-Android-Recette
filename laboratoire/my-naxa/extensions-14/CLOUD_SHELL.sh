python3 -IB - --audrey <<'NAXA14_END'
#!/usr/bin/env python3
"""NAXA Android, lecture groupée. Python 3.9+, Cloud Shell déjà autorisé.
Aucune commande d'authentification interactive, aucun déploiement ni envoi.
"""
import datetime, hashlib, importlib.util, json, os, re, subprocess, sys, tempfile
import urllib.error, urllib.parse, urllib.request
from pathlib import Path

TARGETS = {
 "agricolte": [
  "cm.naxa.kultiva",
  "294d42e850badb2e6c3bac77daafe6ff12ab4999d5e75eb9ee50b0e05e852ce7"
 ],
 "cotiz": [
  "cm.naxa.cotiz",
  "0e1865f3d17fa93d3126b1a383278aa9a96feb9870e9c6f97e89f2bc36b583a9"
 ],
 "my-naxa": [
  "cm.naxa.mynaxa.nativeqa",
  "efab8f4986bb36824b4f45679ef995bdf01aa7c618e0c0ba4e960213de9206d6"
 ],
 "naxa360": [
  "cm.naxa.naxa360.nativeqa",
  "a7a92a2de57224c395b611e82b073d040cec58d9ff96747e576935ac9697601e"
 ],
 "btp": [
  "cm.naxa.btp",
  "a56c862edd5ef41f7bfc5c47fc07e254072a932959fbef29c1f6d19c7605cf7d"
 ],
 "collect": [
  "cm.naxa.collect",
  "edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b"
 ],
 "edu": [
  "cm.naxa.campus237",
  "d3b48bd40262a915c23bd0a2e98df481a1b048000bdb16fae4a733602221dded"
 ],
 "finance": [
  "cm.naxa.finance",
  "bf466e564929e349de80e889dc774a18ca724d6b2da1866d16f2acf8d6ed0559"
 ],
 "logistics": [
  "cm.naxa.logistics",
  "0d0d2690f1d3f7ec393eaf0aa24cb35927aec8a84c99de9a8c41e648d7272384"
 ],
 "rh": [
  "cm.naxa.rh",
  "bee82674983e2b0e35aec0e86353cb5bb927602cf84f34bae5b303f1aaab0b51"
 ],
 "tv": [
  "cm.naxa.tv",
  "352173de3db099ef50c2d554b099a799ee20e0cf35dc332d60bbaa32bf69ff59"
 ],
 "suite": [
  "cm.naxa.naxahotel",
  "0d584d38e473fddef241344c215bab5bacf6e040d4c7206e2460b1d609ec2e8c"
 ],
 "vigil": [
  "cm.naxa.naxasecurity",
  "364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c"
 ],
 "zipple": [
  "cm.naxa.zipple",
  "aed43a5434a73007e326cd20376e3dd1c93627902365e29f91c7802693e25c48"
 ]
}
ACCOUNT_SHA256 = "4d8801981eb192a891d5a17d3bb6d7d82e6f3cb857b3a5c53e48dcb58fee279d"
# Noms de produits autorisés. Aucun rapprochement par sous-chaîne.
LABELS = {
    'agricolte':('agricolte','naxaagricolte'), 'cotiz':('cotiz','naxacotiz'),
    'my-naxa':('mynaxa',), 'naxa360':('naxa360',), 'btp':('naxabtp',),
    'collect':('naxacollect',), 'edu':('naxaedu','campus237'),
    'finance':('naxafinance',), 'logistics':('naxalogistics',), 'rh':('naxarh',),
    'tv':('naxatv',), 'suite':('suitebynaxa','naxasuite','naxahotel'),
    'vigil':('vigilbynaxa','naxavigil','naxasecurity'), 'zipple':('zipple','naxazipple')}
EXCLUDED=('jobly','widemeet','bootik','loyable','kiosko','kioskoerp','grillad','naxaservices','services','naxaplus')
PERMS=('firebase.projects.get','firebase.clients.list','firebase.clients.get',
       'serviceusage.services.get','cloudmessaging.messages.create')
PROJECT=re.compile(r'[a-z][a-z0-9-]{4,28}[a-z0-9]')
FIRE='firebase.googleapis.com'
CRM='cloudresourcemanager.googleapis.com'
USAGE='serviceusage.googleapis.com'
ROOT='/v1beta1/projects'
STATUS={'REFUSED','UNAVAILABLE','INVALID','LIMIT','AUTH_REQUIRED','INCOMPLETE'}
class Stop(Exception):
    pass
def need(ok,code='INVALID'):
    if not ok:raise Stop(code)

def cli(args):
    # Forbid credential/account overrides, impersonation and credential tracing.
    forbidden=('CLOUDSDK_AUTH_','CLOUDSDK_API_ENDPOINT_OVERRIDES_','CLOUDSDK_CORE_LOG_HTTP',
               'CLOUDSDK_CORE_ACCOUNT','CLOUDSDK_CORE_CREDENTIAL_FILE_OVERRIDE')
    need(not any(v and k.startswith(forbidden) for k,v in os.environ.items()),'SESSION_OVERRIDE')
    env=dict(os.environ,CLOUDSDK_CORE_DISABLE_PROMPTS='1',CLOUDSDK_CORE_DISABLE_FILE_LOGGING='1',
             CLOUDSDK_CORE_LOG_HTTP='false',CLOUDSDK_CORE_VERBOSITY='none',CLOUDSDK_CORE_DISABLE_USAGE_REPORTING='true')
    p=subprocess.run(['gcloud','--quiet','--verbosity=none',*args],env=env,timeout=25,
                     stdin=subprocess.DEVNULL,stdout=subprocess.PIPE,stderr=subprocess.DEVNULL,check=False)
    need(p.returncode==0,'AUTH_REQUIRED')
    return p.stdout.decode('utf8').strip()
def credential():
    account=cli(['auth','list','--filter=status:ACTIVE','--format=value(account)'])
    need(hashlib.sha256(account.lower().encode()).hexdigest()==ACCOUNT_SHA256,'WRONG_ACCOUNT')
    for prop in ('auth/impersonate_service_account','auth/access_token_file','auth/credential_file_override'):
        need(cli(['config','get-value',prop]) in ('','(unset)'),'SESSION_OVERRIDE')
    value=cli(['auth','print-access-token','--account='+account])
    need(re.fullmatch(r'[\x21-\x7e]{16,8192}',value),'AUTH_REQUIRED')
    return value

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args,**kwargs):raise Stop('REFUSED')

class Google:
    def __init__(self,token):
        self._auth='Bearer '+token
        self._open=urllib.request.build_opener(NoRedirect())
    def __call__(self,host,path,fields,params=None):
        # Whitelist only metadata reads plus the non-mutating IAM permission test.
        pid=r'[a-z][a-z0-9-]{4,28}[a-z0-9]'
        methods={FIRE:r'/v1beta1/projects(?:/'+pid+r'/androidApps(?:/1:[0-9]+:android:[a-fA-F0-9]+/sha)?)?',
                 CRM:r'/v1/projects/'+pid+r':testIamPermissions',
                 USAGE:r'/v1/projects/[0-9]+/services/fcm\.googleapis\.com'}
        need(host in methods and re.fullmatch(methods[host],path))
        query=dict(params or {})
        need(set(query)<= {'pageToken','pageSize'})
        query['fields']=fields
        url='https://'+host+path+'?'+urllib.parse.urlencode(query)
        body=json.dumps({'permissions':PERMS}).encode() if host==CRM else None
        req=urllib.request.Request(url,data=body,headers={'Authorization':self._auth,
            'Accept':'application/json','Content-Type':'application/json'})
        try:
            with self._open.open(req,timeout=15) as resp:
                need(resp.status==200 and resp.geturl()==url,'REFUSED')
                raw=resp.read(2_000_001)
                need(len(raw)<=2_000_000,'LIMIT')
                data=json.loads(raw)
                need(type(data) is dict and 'error' not in data)
                return data
        except urllib.error.HTTPError as e:
            raise Stop({401:'AUTH_REQUIRED',403:'REFUSED',429:'LIMIT'}.get(e.code,'UNAVAILABLE')) from None
        except (ValueError,OSError):raise Stop('UNAVAILABLE') from None

def pages(call,path,key,mask):
    results=[]; token=''; seen=set()
    for _ in range(50):
        params={'pageSize':100}
        if token:params['pageToken']=token
        data=call(FIRE,path,key+'('+mask+'),nextPageToken',params)
        rows=data.get(key,[])
        need(type(rows) is list and all(type(r) is dict for r in rows))
        results.extend(rows)
        token=data.get('nextPageToken','')
        if token=='':return results
        need(type(token) is str and 0<len(token)<=4096 and token not in seen,'INCOMPLETE')
        seen.add(token)
    raise Stop('LIMIT')

def normalize(name):
    return re.sub(r'[ _-]+','',name.lower().replace('+','plus')) if isinstance(name,str) else ''
def identify(p):
    name=normalize(p.get('displayName'))
    pid=p.get('projectId')
    if not isinstance(pid,str) or not PROJECT.fullmatch(pid):return
    if p.get('state')!='ACTIVE' or not name:return
    if any(key in normalize(pid) or key in name for key in EXCLUDED):return
    for app,names in LABELS.items():
        if name in names:return app

def attempt(fn):
    try:return fn()
    except Stop as e:
        if str(e) not in STATUS or str(e) in ('AUTH_REQUIRED','LIMIT'):raise
        return {'status':str(e)}
def fingerprints(call,path):
    certs=call(FIRE,path,'certificates(shaHash,certType)').get('certificates',[])
    need(isinstance(certs,list))
    safe=set()
    for cert in certs:
        need(type(cert) is dict)
        n={'SHA_256':64,'SHA_1':40}.get(cert.get('certType'))
        h=cert.get('shaHash')
        need(n and isinstance(h,str) and re.fullmatch(r'(?:[a-fA-F0-9]{2}:?)+',h))
        h=h.lower().replace(':','')
        need(len(h)==n)
        safe.add(h)
    return dict(status='READ' if safe else 'NOT_OBSERVED',hashes=sorted(safe))

def permissions(call,pid):
    actual=call(CRM,'/v1/projects/'+pid+':testIamPermissions','permissions').get('permissions',[])
    need(type(actual) is list)
    return dict(status='READ',observed=[v for v in PERMS if v in actual])
def fcm(call,num):
    need(re.fullmatch(r'[0-9]{1,24}',num))
    state=call(USAGE,'/v1/projects/'+num+'/services/fcm.googleapis.com','state').get('state')
    need(state in ('ENABLED','DISABLED'))
    return dict(status=state)
def collect(call):
    projects=pages(call,ROOT,'results','projectId,projectNumber,displayName,state')
    report={'format':'naxa14-v1','utc':datetime.datetime.now(datetime.timezone.utc).isoformat(),
            'visible_count':len(projects),'products':{k:[] for k in TARGETS}}
    matched={}
    for p in projects:
        key=identify(p)
        if not key:continue
        pid=p['projectId']
        need(pid not in matched,'INCOMPLETE')
        matched[pid]=(key,str(p.get('projectNumber','')))
    for pid,(key,num) in sorted(matched.items()):
        package,pin=TARGETS[key]
        entry=dict(project=pid,status='NOT_OBSERVED')
        report['products'][key].append(entry)
        path=ROOT+'/'+pid+'/androidApps'
        found=attempt(lambda:pages(call,path,'apps','appId,packageName,state'))
        if type(found) is dict:
            entry.update(found)
            continue
        # Do not probe a project that also hosts a non-target Android application.
        if any(a.get('packageName')!=package for a in found):
            entry['status']='MIXED_OR_OTHER'
            continue
        if not found:continue
        if len(found)!=1:
            entry['status']='AMBIGUOUS'
            continue
        app=found[0]
        aid=app.get('appId')
        if (app.get('state')!='ACTIVE' or not re.fullmatch('[0-9]{1,24}',num)
            or type(aid) is not str or not re.fullmatch('1:'+num+':android:[a-fA-F0-9]{1,128}',aid)):
            entry['status']='UNCONFIRMED'
            continue
        cert=attempt(lambda:fingerprints(call,path+'/'+aid+'/sha'))
        entry.update(status='REGISTERED',package=package,certificates=cert,
                     operator=attempt(lambda:permissions(call,pid)),
                     fcm=attempt(lambda:fcm(call,num)))
    return report

def rows_for_plan(report):
    need(report.get('format')=='naxa14-v1' and set(report['products'])==set(TARGETS))
    rows=[]
    for key,entries in report['products'].items():
        package,pin=TARGETS[key]
        need(isinstance(entries,list))
        for entry in entries:
            if entry.get('status')!='REGISTERED':continue
            pid=entry['project']
            need(type(pid) is str and PROJECT.fullmatch(pid) and entry['package']==package)
            cert=entry['certificates']
            hashes=cert.get('hashes',[])
            need(isinstance(hashes,list) and all(type(h) is str and re.fullmatch('[a-f0-9]{40}(?:[a-f0-9]{24})?',h) for h in hashes))
            # Operator permissions cannot attest a server workload or its sending right.
            rows.append(dict(package=package,project=pid,platform='ANDROID',registered=True,
                             sha_verified=bool(cert.get('status')=='READ' and pin in hashes),
                             sender_bound=False,send_allowed=False))
    return rows

def import_plan(report):
    root=Path(__file__).resolve().parent
    source=root/'engine.py'
    need(hashlib.sha256(source.read_bytes()).hexdigest()=='c7db21c27018940c9fee86e8fa50e83a51fc8ceb74824c84daeb25d620eebde9')
    need(hashlib.sha256((root/'registry.json').read_bytes()).hexdigest()=='d6759fc1412b67d24e02ccf9e2d166055029551206bc2a666530245911e1d254')
    spec=importlib.util.spec_from_file_location('engine',source)
    engine=importlib.util.module_from_spec(spec)
    sys.modules['engine']=engine
    spec.loader.exec_module(engine)
    need({k:v['package'] for k,v in engine.BOOK.items()}=={k:v[0] for k,v in TARGETS.items()})
    return engine.plan(rows_for_plan(report))

def run(args):
    if len(args)==2 and args[0]=='--import-report':
        path=Path(args[1])
        need(path.is_file() and path.stat().st_size<=1_000_000)
        print(json.dumps(import_plan(json.loads(path.read_text(encoding='utf-8'))),sort_keys=True))
        return
    need(args==['--audrey'],'USE_AUDREY')
    report=collect(Google(credential()))
    rows=rows_for_plan(report)
    for k,batch in report['products'].items():
        print(k,','.join(x['status'] for x in batch) or 'NOT_IDENTIFIED')
    data=json.dumps(report,ensure_ascii=True,indent=2,sort_keys=True)
    fd,name=tempfile.mkstemp(dir='.',prefix='naxa14-',suffix='.json')
    with os.fdopen(fd,'w',encoding='utf-8') as stream:stream.write(data+'\n')
    print('Rapport privé',Path(name).name,'| correspondances Android',len(rows),'| aucune activation')
if __name__=='__main__':
    try:run(sys.argv[1:])
    except Stop as e:
        print('STOP',str(e) if str(e) in STATUS|{'WRONG_ACCOUNT','SESSION_OVERRIDE','USE_AUDREY'} else 'UNAVAILABLE')
        sys.exit(2)
    except (Exception,KeyboardInterrupt):
        print('STOP UNAVAILABLE')
        sys.exit(2)
NAXA14_END
