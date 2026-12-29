"""Jobly isolé. Aucun appel sortant. Les modèles de réponse ne sont pas des données d’exploitation."""
import os, tempfile, traceback, sys, json, socket, io, contextlib, urllib.parse, subprocess, datetime, hashlib
from pathlib import Path
from unittest.mock import patch
import naxa14 as n

def expect_stop(fn,*args):
    try:fn(*args)
    except n.Stop:return
    raise AssertionError()

def project(name,pid):
    return dict(displayName=name,projectId=pid,state='ACTIVE',projectNumber='12345',resources={'unused':'PRIVATE_FIXTURE'})

def application(app):
    return dict(appId='1:12345:android:ab1234',state='ACTIVE',packageName=n.TARGETS[app][0],apiKeyId='PRIVATE_FIXTURE')

def catalog(host,path,fields,params=None):
    if path==n.ROOT:return {'results':[project(n.LABELS[k][0],'lab-'+k) for k in n.TARGETS]}
    if host==n.CRM:return {'permissions':list(n.PERMS)+['not.requested']}
    if host==n.USAGE:return {'state':'ENABLED'}
    app=path.split('/')[3][4:]
    if path.endswith('/androidApps'):return {'apps':[application(app)]}
    pin=n.TARGETS[app][1]
    return {'certificates':[{'shaHash':':'.join(pin[i:i+2].upper() for i in range(0,64,2)),'certType':'SHA_256'}]}

class Fixture:
    def __init__(self):self.calls=[]
    def __call__(self,host,path,fields,params=None):
        self.calls.append((host,path))
        if path==n.ROOT:
            if not params.get('pageToken'):
                names=['Jobly','WideMeet','BootiK','GrillaD','Loyable','Kiosko','NAXA+','NAXA Services','Other','ZippLe sandbox']
                return {'results':[project(x,'excluded-'+str(i)) for i,x in enumerate(names)],'nextPageToken':'PRIVATE_FIXTURE'}
            return {'results':[project('ZippLe','lab-zipple'),project('NAXA Edu','lab-edu'),project('NAXA BTP','lab-btp'),project('NAXA TV','lab-tv')]}
        if path.endswith('/androidApps'):
            if 'lab-edu' in path:raise n.Stop('REFUSED')
            if 'lab-btp' in path:return {'apps':[application('btp'),dict(packageName='foreign')]}
            if 'lab-tv' in path:return {'apps':[dict(application('tv'),appId='1:99:android:ab')]}
            if not params.get('pageToken'):return {'nextPageToken':'PRIVATE_FIXTURE'}
        if host==n.CRM:raise n.Stop('REFUSED')
        return catalog(host,path,fields,params)

def exercise():
    out=[]
    complete=n.collect(catalog)
    rows=n.rows_for_plan(complete)
    assert len(rows)==14 and all(r['sha_verified'] for r in rows)
    assert all(not r['sender_bound'] and not r['send_allowed'] for r in rows)
    assert set(n.import_plan(complete).values())=={'INCOMPLETE'}
    out.append("package14_pins14_import_closed")
    source=Fixture()
    report=n.collect(source)
    assert len(source.calls)==10, len(source.calls)
    assert not any('excluded' in path for _,path in source.calls)
    clean=json.dumps(report)
    assert not any(x in clean for x in ('PRIVATE_FIXTURE','excluded','foreign','1:12345','apiKey','credential','Jobly'))
    assert [report['products'][k][0]['status'] for k in ('edu','btp','tv')]==['REFUSED','MIXED_OR_OTHER','UNCONFIRMED']
    item=report['products']['zipple'][0]
    assert item['operator']=={'status':'REFUSED'} and len(n.rows_for_plan(report))==1
    assert n.import_plan(report)['btp']=='INVENTORY_REQUIRED'
    out.append('paging8_independent_foreign_mixed_redaction')
    item['certificates']={'status':'UNAVAILABLE'}
    assert not n.rows_for_plan(report)[0]['sha_verified']
    item['certificates']={'status':'READ','hashes':['e'*64]}
    assert not n.rows_for_plan(report)[0]['sha_verified']
    item['sha_verified']=True;item['send_allowed']=True;item['sender_bound']=True
    assert n.import_plan(report)['zipple']=='INCOMPLETE'
    report['products']['zipple'].append(dict(item,project='another-project'))
    assert n.import_plan(report)['zipple']=='AMBIGUOUS'
    item['package']='other'
    expect_stop(n.rows_for_plan,report)
    expect_stop(n.collect,lambda *a:{'nextPageToken':'again'})
    out.append('unknown_pin_ambiguity_and_untrusted_flags')
    assert not n.identify(project('ZippLe','jobly-other'))
    assert not n.identify(project('Naxa plus','naxa-plus'))
    assert not n.identify(project('NAXA Edu','invalid/../id'))
    assert not n.identify(dict(project('NAXA Edu','edu-active'),state='DELETED'))
    with patch.object(n,'cli',return_value='wrong@invalid') as q:
        expect_stop(n.credential)
        assert q.call_count==1
    with patch.object(n,'cli',side_effect=['test@invalid','impersonation']),patch.object(n,'ACCOUNT_SHA256',hashlib.sha256(b'test@invalid').hexdigest()):
        expect_stop(n.credential)
    out.append('account_guard_impersonation_denied')
    g=n.Google('PRIVATE_FIXTURE')
    expect_stop(n.NoRedirect().redirect_request,None)
    expect_stop(g,'foreign.invalid',n.ROOT,'results')
    expect_stop(g,n.FIRE,n.ROOT+'/lab-zipple/androidApps/1:12345:android:ab/config','fields')
    expect_stop(g,n.CRM,'/v1/projects/lab-zipple:setIamPolicy','fields')
    expect_stop(g,'fcm.googleapis.com','/v1/projects/lab-zipple/messages:send','fields')
    class Response(io.BytesIO):
        status=200
        def geturl(self):return self.url
    methods=[]
    def fake_http(req,timeout):
        assert req.get_header('Authorization')=='Bearer PRIVATE_FIXTURE'
        assert 'PRIVATE_FIXTURE' not in req.full_url
        u=urllib.parse.urlsplit(req.full_url)
        assert u.scheme=='https' and u.hostname in (n.FIRE,n.USAGE,n.CRM)
        methods.append(req.get_method())
        if u.hostname==n.CRM:
            assert u.path.endswith(':testIamPermissions') and set(json.loads(req.data)['permissions'])==set(n.PERMS)
        else:assert req.get_method()=='GET'
        answer=Response(json.dumps(catalog(u.hostname,u.path,None)).encode())
        answer.url=req.full_url
        return answer
    with patch.object(g._open,'open',side_effect=fake_http):
        assert n.collect(g)['products']==complete['products']
    assert methods.count('GET')==43 and methods.count('POST')==14
    out.append('http43_get14_testiam_no_write_no_redirect')
    with tempfile.TemporaryDirectory() as d,contextlib.chdir(d),contextlib.redirect_stdout(io.StringIO()) as log:
        with patch.object(n,'Google',return_value=Fixture()),patch.object(n,'credential',return_value='PRIVATE_FIXTURE'):
            n.run(['--audrey'])
        f,=Path('.').glob('naxa14-*.json')
        assert (f.stat().st_mode&0o777)==0o600
        assert not any(t in f.read_text() for t in ('PRIVATE_FIXTURE','foreign','1:12345'))
        with patch.object(n,'credential',side_effect=AssertionError()):n.run(['--import-report',str(f)])
        assert 'PRIVATE_FIXTURE' not in log.getvalue() and 'INCOMPLETE' in log.getvalue()
    out.append('cli_private_file_offline_import')
    return out
def check_entry():
    with tempfile.TemporaryDirectory() as d:
        fake=Path(d)/'gcloud'
        fake.write_text('#!/bin/sh\nprintf "%s\\n" "wrong@invalid"\n')
        fake.chmod(0o700)
        raw=Path(n.__file__).read_text()
        body="python3 -IB - --audrey <<'NAXA14_END'\n"+raw+"NAXA14_END\n"
        run=subprocess.run(['/bin/bash'],input=body.encode(),env={'PATH':d+':/usr/bin:/bin'},cwd=d,capture_output=True,timeout=15)
        assert run.returncode==2 and run.stdout==b'STOP WRONG_ACCOUNT\n' and not run.stderr
        print('MN_PASS cloud_shell_wrapper_wrong_account')
if __name__=='__main__':
    try:
        check_entry()
        with patch.object(socket.socket,'connect',side_effect=AssertionError('offline')),patch.object(subprocess,'run',side_effect=AssertionError('offline')):
            for result in exercise():print('MN_PASS',result)
    except Exception as exc:
        print('MN_FAIL',type(exc).__name__,[x.lineno for x in traceback.extract_tb(exc.__traceback__)])
        raise SystemExit(1)
