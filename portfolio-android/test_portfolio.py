"""No app, credential, device, Internet, environment or GitHub writes required."""
from generate import *
import unittest, ast, io, contextlib, types
from unittest.mock import patch
from concurrent.futures import ThreadPoolExecutor

def fixture(app):
    h=lambda key:digest((app+key).encode())
    sha=h('src')[:40]
    baseline=dict(app=app,signed=h('prior'),cert=h('cert'),code=5,package='invalid.'+app.replace('-','_'),state='signed_install_verified')
    row=dict(app=app,source=sha,code=6,version='0.6',package=baseline['package'],cert=h('cert'),
        previous=h('prior'),previous_code=5,unsigned=h('apk'),profile=h('profile'),manifest=h('manifest'),
        gates={key:dict(source=sha,result='pass',proof=h(key)) for key in 'MUIP'},
        build=dict(run=21,sha=h('qa')[:40],event='push',branch='qa/android/'+app+'/'+sha,
                   path='.github/workflows/qa-'+app+'.yml',zip=h('zip')))
    return row,baseline

def doc(rows):
    return {'candidates':rows,'approval':{'pilot':'SYNTHETIC_TEST_ONLY','decision':'approve','sha256':digest(encode(rows))}}

class Portfolio(unittest.TestCase):
    def setUp(self):
        self.rows,history=zip(*(fixture(a) for a in ('kiosko','my-naxa')))
        self.rows=list(self.rows)
        self.history=list(history)
        self.r=self.rows[0]

    def test_batch(self):
        self.assertEqual(list(batch(doc(self.rows),KEYS,self.history)),['kiosko','my-naxa'])
        for field in ('cert','package'):
            rows=copy.deepcopy(self.rows)
            rows[1][field]=rows[0][field]
            with self.assertRaises(ValueError):batch(doc(rows),KEYS,self.history)
        for altered in ([],self.rows*2):
            with self.assertRaises(ValueError):batch(doc(altered),KEYS,self.history)

    def test_no_implicit_approval(self):
        target=doc(self.rows)
        for k,v in [('pilot',''),('decision','pending'),('sha256','f'*64)]:
            with self.assertRaises(ValueError):batch(dict(target,approval=dict(target['approval'],**{k:v})),KEYS,self.history)
        self.r['unsigned']='e'*64
        with self.assertRaises(ValueError):batch(target,KEYS,self.history)
        with self.assertRaises(ValueError):parse('{"app":"a","app":"b"}')

    def test_revision_and_gates(self):
        for g in 'MUIP':
            for change in [{'source':'d'*40},{'result':'blocked'},{'proof':'incomplete'}]:
                r=copy.deepcopy(self.r)
                r['gates'][g].update(change)
                with self.assertRaises(ValueError):qualify(r,KEYS,self.history)
        for key,value in [('profile',''),('manifest',''),('previous','a'*64),('previous_code',3),('cert','e'*64),
                          ('app','unknown'),('code',5),('package','wrong.id'),('code',True),('keystore','any')]:
            with self.assertRaises(ValueError):qualify(dict(self.r,**{key:value}),KEYS,self.history)

    def test_build(self):
        p=self.r['build']
        ref=dict(id=p['run'],run_attempt=1,path=p['path'],head_branch=p['branch'],head_sha=p['sha'],
                 event=p['event'],repository={'full_name':REPO},head_repository={'full_name':REPO},status='completed',conclusion='success')
        origin(ref,p)
        for k,v in [('id',0),('run_attempt',2),('head_sha','a'*40),('head_branch','main'),('event','pull_request'),
                    ('head_repository',{'full_name':'other/repo'}),('status','queued'),('conclusion','failure'),('path','other')]:
            with self.assertRaises(ValueError):origin(dict(ref,**{k:v}),p)

    def test_transfer(self):
        a=dict(id=9,name='input',expired=False,size_in_bytes=10,workflow_run={'id':21},digest='sha256:'+'a'*64)
        self.assertEqual(artifact([a],'input',21,'a'*64)[0],9)
        for items in [[],[a,a],[dict(a,expired=True)],[dict(a,size_in_bytes=400000001)],[dict(a,digest='sha256:'+'b'*64)]]:
            with self.assertRaises(ValueError):artifact(items,'input',21,'a'*64)

    def test_transition(self):
        from transition import patch_pair,LOCK
        before={PATH:None,LOCK:None}
        after={PATH:'reviewed\n',LOCK:'e'*64+'\n'}
        forward,back=patch_pair(before,after)
        self.assertEqual((back,forward),patch_pair(after,before))
        self.assertIn('--- /dev/null',forward)
        self.assertIn('+++ /dev/null',back)
        with self.assertRaises(ValueError):patch_pair(before,dict(after,extra='outside'))

    def test_private_reread(self):
        raw=b'non-apk-fixture'
        rec=dict(self.r,signed=digest(raw),trials=['26:fresh','26:upgrade','35:fresh','35:upgrade'])
        self.assertEqual(accept_archive(self.r,rec,raw,raw)['state'],'signed_install_verified')
        with self.assertRaises(ValueError):accept_archive(self.r,rec,raw,raw+b'x')
        with self.assertRaises(ValueError):accept_archive(self.r,dict(rec,trials=rec['trials'][:-1]),raw,raw)

    def test_partial_run_and_verify_only(self):
        from approve import attest
        lock='f'*64
        repo={'full_name':REPO}
        records={}
        for n,title,role in [(2,'sign-','Sign'),(3,'verify-','Verify')]:
            base='runs/'+str(n)
            records[base]=dict(id=n,event='workflow_dispatch',path=PATH,head_sha='d'*40,
              repository=repo,head_repository=repo,run_attempt=1,head_branch='main',status='completed',
              display_title=title+lock,conclusion='failure')
            records[base+'/jobs?per_page=100']=dict(total_count=1,jobs=[
                dict(name=role+' / kiosko',head_sha='d'*40,run_attempt=1,id=n*10,run_id=n,conclusion='success')])
        r=dict(sign_run=2,install_run=3,app='kiosko',lock=lock)
        self.assertEqual(attest(r,records.get)['install_job'],30)
        records['runs/3/jobs?per_page=100']['jobs'][0]['conclusion']='skipped'
        with self.assertRaises(ValueError):attest(r,records.get)

    def test_btp_real_facts(self):
        roster=[x.split('\t') for x in read('registre.tsv').splitlines()[1:]]
        self.assertEqual(len({x[0] for x in roster}),22)
        self.assertTrue(all(x[1]=='HORS_MATRICE_HISTORIQUE' or x[1] in KEYS for x in roster))
        self.assertEqual([x[-1] for x in roster if x[1]=='my-naxa'],['PERSONNEL_HABILITE'])
        [b]=parse(read('history.json'))
        original,install=parse(read('evidence/jobly.json'))
        for r in [original,install]:
            self.assertEqual((r['attempt'],r['repo'],r['branch']),(1,REPO,'main'))
            self.assertTrue(all(j['sha']==r['head_sha'] for j in r['jobs']))
        self.assertEqual((original['id'],original['conclusion'],original['head_sha']),(b['run'],'failure',b['workflow_sha']))
        self.assertEqual([(x['id'],x['conclusion']) for x in original['jobs'][:2]],[(b['build'],'success'),(b['sign'],'success')])
        self.assertEqual((install['id'],install['head_sha'],install['conclusion']),(b['install_run'],b['install_sha'],'success'))
        self.assertEqual(install['jobs'][0]['id'],b['install_job'])
        self.assertTrue(any('remplacement' in k and v=='success' for k,v in install['jobs'][0]['steps']))
        for k in ('cert','signed','unsigned','previous'):hexid(b[k])
        with self.assertRaises(ValueError):qualify(dict(self.r,app=b['app'],code=28),KEYS,[b])

    def syntax(self,w):
        rendered=yaml.safe_dump(w,sort_keys=False,width=120)
        self.assertEqual(yaml.safe_load(rendered),w)
        for j in w['jobs'].values():
            for step in j['steps']:
                if 'uses' in step:self.assertRegex(step['uses'],r'@[0-9a-f]{40}$')
                if step.get('shell')=='python':compile(step['run'],'inline','exec')
                if step.get('shell')=='bash':
                    self.assertEqual(subprocess.run(['bash','-n','-c',step['run']],capture_output=True).returncode,0)
        return rendered

    def test_permanent(self):
        w=workflow()
        text=self.syntax(w)
        self.assertEqual(list(w['on']),['workflow_dispatch'])
        self.assertFalse(w['jobs']['sign']['strategy']['fail-fast'])
        for name,j in w['jobs'].items():
            self.assertEqual(j['environment'],'production')
            self.assertIn(GUARD,j['if'])
            self.assertNotIn('actions/checkout',str(j))
            if name!='sign':self.assertNotIn('secrets[matrix.',str(j))
        for token in ['-r "$apk"','firstInstallTime','userId=', '26:fresh','35:upgrade','POST_INSTALL_DIGEST','RELEASE_VERSION','RELEASE_HASH']:
            self.assertIn(token,str(w))
        self.assertNotIn('device uninstall',text)
        self.assertNotIn('secrets: inherit',text)

    def test_recipes(self):
        def make(a):
            row=fixture(a)[0]
            w=recipe(a,row['source'],'UFVCTElD',{'run':1,'artifact':2,'zip':'d'*64},[':testReleaseUnitTest'])
            y=self.syntax(w)
            self.assertNotIn('secrets.',y)
            self.assertNotIn('environment:',y)
            self.assertNotIn('self-hosted',y)
            return w['concurrency']['group']
        apps=set(CAT)-{'naxa-btp'}
        with ThreadPoolExecutor(max_workers=4) as pool:
            self.assertEqual(len(set(pool.map(make,apps))),len(apps))
        with self.assertRaises(ValueError):recipe('kiosko','a'*40,'PUBLIC',{},[':test;id'])

    def test_seal_offline(self):
        # Public OS trust-store certificates only. No private material, no network.
        import ssl,zlib
        certs=ssl.create_default_context().get_ca_certs(binary_form=True)
        payload=zlib.compress(encode(doc(self.rows)),9)
        for cert in certs:
            pem=ssl.DER_cert_to_PEM_cert(cert).encode()
            with open('/dev/null','wb') as sink:
                # Use a public CA cert available by subject hash filename.
                h=subprocess.run(['openssl','x509','-noout','-hash'],input=pem,check=True,capture_output=True).stdout.strip().decode()
                path=Path('/etc/ssl/certs',h+'.0')
                if not path.exists():continue
                p=subprocess.run(['openssl','cms','-encrypt','-binary','-aes-256-gcm','-outform','DER',path],
                                 input=payload,capture_output=True)
            if p.returncode==0:
                self.assertNotIn(payload,p.stdout)
                desc=subprocess.run(['openssl','cms','-cmsout','-inform','DER','-print'],input=p.stdout,check=True,capture_output=True).stdout
                self.assertIn(b'aes-256-gcm',desc)
                return
        self.fail('system public certificate not available')

    def test_worker_selection_and_replay(self):
        # Execute the production selection logic with fixture transport/REST and no disk access.
        import zlib
        scope={'CATALOG':KEYS}
        import os
        here=os.getcwd()
        self.addCleanup(os.chdir,here)
        exec(read('policy.py'),scope)
        with patch.dict(os.environ,RUNNER_TEMP=here):
            exec(read('worker.py').split('\ntry:\n    main()')[0],scope)
        bundle=b'inert'
        lock=digest(bundle)
        env=dict(GITHUB_SHA='a'*40,GITHUB_REPOSITORY=REPO,GITHUB_REF='refs/heads/main',
                 GITHUB_EVENT_NAME='workflow_dispatch',GITHUB_RUN_ATTEMPT='1',GITHUB_RUN_ID='25',
                 LOCK=lock,BUNDLE=base64.b64encode(bundle).decode(),TRANSPORT_CERT='',TRANSPORT_KEY='',MODE='select')
        def api(path):
            if path.startswith('git/'):return encode(dict(object={'sha':env['GITHUB_SHA']}))
            if path.startswith('contents/'):return encode(dict(content=base64.b64encode(lock.encode()).decode()))
            raise AssertionError()
        output={}
        payload={'batch':doc(self.rows),'history':self.history}
        scope.update(api=api,unseal=lambda data:zlib.compress(encode(payload)),P=lambda x:io.BytesIO(),
                     output=lambda k,v:output.update({k:v}),pages=lambda *args:[])
        class Fake:
            def write_bytes(self,data):pass
        scope.update(P=lambda name:Fake())
        scope['env']=dict(env)
        scope['main']()
        self.assertEqual([r['app'] for r in parse(output['matrix'])['include']],['kiosko','my-naxa'])
        scope.update(env=dict(env),pages=lambda *args:[dict(id=23,display_title='sign-'+lock)])
        with self.assertRaises(ValueError):scope['main']()
        for k,v in [('GITHUB_RUN_ATTEMPT','2'),('GITHUB_REF','refs/heads/qa'),('BUNDLE','Yg==')]:
            scope.update(env=dict(env,**{k:v}),pages=lambda *args:[])
            with self.assertRaises(ValueError):scope['main']()

if __name__=='__main__':unittest.main(verbosity=2)
