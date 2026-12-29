"""Produce inert review files on stdout. No Git push, credentials, or dispatch."""
from pathlib import Path
import copy, sys, yaml, base64, subprocess
from policy import *

ROOT=Path(__file__).resolve().parent
def read(path):
    return (ROOT/path).read_text()

CAT=parse(read('catalog.json'))
KEYS={k:{field:v[field] for field in ('keystore','password')} for k,v in CAT.items()}
UPLOAD='actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02'
GUARD="github.repository == '"+REPO+"' && github.ref == 'refs/heads/main' && github.event_name == 'workflow_dispatch' && github.run_attempt == 1"
TOKEN='$'+'{{ github.token }}'
def expr(key):return '$'+'{{ '+key+' }}'
def bash(name,cmd,**env):
    return dict(name=name,shell='bash',run=cmd,env=env)
def upload(name,path):
    return {'uses':UPLOAD,'with':{'name':name+'-'+expr('github.run_id'),'path':expr('runner.temp')+'/'+path,
       'if-no-files-found':'error','retention-days':1,'compression-level':0,'overwrite':False}}
def common(mode):
    env={'MODE':mode,'LOCK':expr('inputs.digest'),'BUNDLE':expr('inputs.capsule'),
         'RESUME':expr('inputs.verify_only'),'GH_TOKEN':TOKEN,
         'TRANSPORT_CERT':expr('secrets.ANDROID_TRANSPORT_CERT_B64'),
         'TRANSPORT_KEY':expr('secrets.ANDROID_TRANSPORT_KEY_B64')}
    if mode!='select': env.update(APP=expr('matrix.app'),PINS=expr('secrets.ANDROID_RELEASE_PINS_B64'))
    text=read('policy.py')+'\nCATALOG='+repr(KEYS)+'\n'+read('worker.py')
    return {'id':'policy','name':'Contrôler les preuves et la provenance','shell':'python','env':env,'run':text}
def clean():
    return {'if':'always()','shell':'bash','run':'cd "$RUNNER_TEMP" && rm -rf -- verified sealed cert transport prior.apk recipient.pem receipt.json delivery.cms input'}
def workflow():
    need(len(set(v['keystore'] for v in KEYS.values()))==len(KEYS),'key separation')
    need(len(set(v['password'] for v in KEYS.values()))==len(KEYS),'password separation')
    for a,v in KEYS.items():
        need(re.fullmatch('[a-z0-9-]+',a) and all(re.fullmatch('[A-Z][A-Z0-9_]+',s) for s in v.values()),'catalog')
    baseline={'if':GUARD,'runs-on':'ubuntu-24.04','environment':'production','timeout-minutes':5}
    matrix={'fail-fast':False,'matrix':expr('fromJSON(needs.admission.outputs.matrix)')}
    select=dict(baseline,outputs={'matrix':expr('steps.policy.outputs.matrix')},steps=[common('select'),clean()])
    steps=yaml.safe_load(read('legacy/sign.yml.in'))['steps']
    need(len(steps)==2 and 'KS64' in steps[1]['env'],'legacy steps')
    anchor="details=call('aapt','dump','badging','in.apk')"
    need(steps[0]['run'].count(anchor)==1,'legacy drift')
    checks="""
    import hashlib
    row=json.loads(pathlib.Path('row').read_bytes())
    meta=re.search(rb"(?m)^package: name='([^']+)' versionCode='([0-9]+)' versionName='([^']*)'",details.stdout)
    if not meta or meta[1].decode()!=row['package'] or int(meta[2])!=row['code'] or meta[3].decode()!=row['version']: sys.exit('RELEASE_VERSION')
    if hashlib.sha256(pathlib.Path('in.apk').read_bytes()).hexdigest()!=row['unsigned']:sys.exit('RELEASE_HASH')
    if pin['cert256']!=row['cert']:sys.exit('CERT_DRIFT')
"""
    steps[0]['run']=steps[0]['run'].replace(anchor,anchor+checks)
    sign=dict(baseline,name='Sign / '+expr('matrix.app'),needs='admission',strategy=matrix,
              steps=[common('sign'),*steps,upload('protected-'+expr('matrix.app'),'sealed/release.cms'),clean()])
    sign.update({'if':GUARD+" && inputs.verify_only == ''",'timeout-minutes':15})
    verify=dict(baseline,name='Verify / '+expr('matrix.app'),needs=['admission','sign'],strategy=copy.deepcopy(matrix))
    verify.update({'if':"always() && !cancelled() && needs.admission.result == 'success' && "+GUARD,
                   'timeout-minutes':145})
    verify['steps']=[common('verify'),bash('API 26 + 35 · fresh & upgrade',read('legacy/device.sh')),
        bash('Remise privée après vérification',read('deliver.sh')),
        upload('delivery-'+expr('matrix.app'),'delivery.cms'),clean()]
    fields={k:{'type':'string','required':k!='verify_only','description':desc} for k,desc in
          [('digest','SHA-256 CMS approuvé sur main'),('capsule','CMS chiffré Base64'),
           ('verify_only','Reprise installation uniquement, identifiant du run signé')]}
    return {'name':'Android portfolio','run-name':expr("inputs.verify_only && 'verify' || 'sign'")+'-'+expr('inputs.digest'),
       'on':{'workflow_dispatch':{'inputs':fields}},'permissions':{'contents':'read','actions':'read'},
       'concurrency':{'group':'android-portfolio-protected','cancel-in-progress':False},
       'jobs':{'admission':select,'sign':sign,'verify':verify}}

def recipe(app,source,cert,prior,tests):
    """Reviewed Jobly tree only; no credential or private input on QA refs."""
    hexid(source,40)
    need(app in CAT and app!='naxa-btp','dedicated recipe')
    need(re.fullmatch(r'[A-Za-z0-9+/]+={0,2}',cert),'public transport certificate only')
    need(tests and all(re.fullmatch(r'(?::[a-zA-Z0-9_-]+)*:test[A-Za-z0-9_]*UnitTest',t) for t in tests),'tests')
    need(set(prior)=={'run','artifact','zip'},'prior')
    positive(prior['run'])
    positive(prior['artifact'])
    hexid(prior['zip'])
    steps=yaml.safe_load(read('legacy/build.yml.in'))['steps']
    row=dict(app=app,sha=source,**CAT[app]['build'])
    steps.insert(-1,{'name':'Delta unitaire obligatoire','working-directory':expr('matrix.root'),
       'shell':'bash','run':'set -eu\numask 077\ntouch "$RUNNER_TEMP/unit.start"\ngradle --no-daemon --no-build-cache '+
       ' '.join(tests)+' >"$RUNNER_TEMP/tests.log" 2>&1\n'+
       'python3 -I - <<\'PY\'\nimport pathlib,xml.etree.ElementTree as E\n'+
       'reports=list(pathlib.Path.cwd().parent.rglob("build/test-results/*/TEST-*.xml"))\n'+
       'import os\nstamp=(pathlib.Path(os.environ["RUNNER_TEMP"])/"unit.start").stat().st_mtime_ns\n'+
       'results=[E.parse(p).getroot() for p in reports if p.stat().st_mtime_ns >= stamp]\n'+
       'if not any(int(r.get("tests"))>int(r.get("skipped",0)) for r in results) or any(int(r.get(k,0)) for r in results for k in ("errors","failures")):raise SystemExit(1)\nPY'})
    # Read only a sealed previous release, not its plaintext or any transport key.
    fetch=read('fetch_previous.py')
    steps.extend([{'name':'Récupérer le précédent chiffré','shell':'python','env':{'GH_TOKEN':TOKEN},
                   'run':read('policy.py')+'\nprior='+repr(prior)+'\n'+fetch},
       bash('Sceller la compilation',"""set -eu
umask 077
cd "$RUNNER_TEMP/input"
test -s previous.cms
printf %s "$PUBLIC_CERT" | base64 -d > ../recipient.pem
openssl x509 -in ../recipient.pem -checkend 0 -noout >/dev/null
sha256sum unsigned.apk
openssl cms -encrypt -binary -aes-256-gcm -in unsigned.apk -outform DER -out unsigned.cms ../recipient.pem
rm -f unsigned.apk
""",PUBLIC_CERT=cert),
       upload('input-'+app,'input/*.cms'),clean()])
    branch='qa/android/'+app+'/'+source
    return {'name':'Android QA '+app,'on':{'push':{'branches':[branch]}},
       'permissions':{'contents':'read','actions':'read'},'concurrency':{'group':'qa-android-'+app,'cancel-in-progress':False},
       'jobs':{'qualify':{'if':"github.repository == '"+REPO+"' && github.run_attempt == 1",
         'runs-on':'ubuntu-24.04','timeout-minutes':60,'strategy':{'matrix':{'include':[row]}},'steps':steps}}}

if __name__=='__main__':
    if sys.argv[1:]==['controller']: w=workflow()
    else:
        need(len(sys.argv)>6 and sys.argv[1]=='qa','usage: generate.py qa app sha transport.pem prior.json :testReleaseUnitTest')
        _,_,app,source,cert,prior,*tests=sys.argv
        der=subprocess.run(['openssl','x509','-in',cert,'-outform','PEM'],check=True,capture_output=True).stdout
        w=recipe(app,source,base64.b64encode(der).decode(),parse(Path(prior).read_bytes()),tests)
    print(yaml.safe_dump(w,allow_unicode=True,sort_keys=False,width=120))
