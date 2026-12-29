from engine import *
from dataclasses import replace
import tempfile,os,subprocess,shutil
import concurrent.futures as futures
import socket
from unittest.mock import patch

class Origin:
    def __init__(self,s,code):
        self.s=s
        r=BOOK[s.app]['rules'][code]
        self.event=Fact(code,1,100,'committed',True,r['evidence'],True,True,True)
        self.g=Grant(True,True,True,True,True,True,r['audience'],True,50000)
        self.route=r['screen']
    def fact(self,app,org,site,ref):
        if (app,org,site,ref)==(self.s.app,self.s.org,self.s.site,REF):return self.event
    def right(self,s,ref,category):
        if s==self.s and category==BOOK[s.app]['rules'][self.event.code]['category']:return self.g
class Sink:
    def __init__(self,s,reply='accepted'):
        self.s=s
        self.reply=reply
        self.calls=[]
    def binding(self):return ('laboratory',self.s.app,BOOK[self.s.app]['package'],'fake-'+self.s.app)
    def submit(self,device,msg):
        assert device==self.s.installation and set(msg)=={'android','data'} and set(msg['data'])=={'notice','v'} and re.fullmatch('[0-9a-f]{32}',msg['data']['notice'])
        assert msg['android']['restricted_package_name']==BOOK[self.s.app]['package']
        self.calls.append(msg)
        if self.reply=='lost':raise TimeoutError()
        return self.reply
def deny(fn,*args):
    try:fn(*args)
    except Denied:return
    raise AssertionError("guard")
def scope(app):return Scope(app,'org','site','principal','installation',2)
REF='e'*32
def run():
    now=[100]
    clock=lambda:now[0]
    total=0
    for app,item in BOOK.items():
        s=scope(app)
        assert not item['active'] and item['logo']
        for code,rule in item['rules'].items():
            a=Origin(s,code)
            e=Engine(':memory:',a,clock)
            h=e.enqueue(s,REF)
            assert e.enqueue(s,REF)==h
            for key,alt in dict(app='outside',org='o',site='s',principal='p',installation='other',epoch=3).items():
                deny(e.resolve,replace(s,**{key:alt}),h)
            sink=Sink(s)
            assert e.deliver(s,h,sink)=='sent'
            assert sink.calls[0]['android']['priority']==rule['priority']
            deny(e.deliver,s,h,sink)
            deny(e.resolve,s,h,True)
            assert e.resolve(s,h)==(item['name'],rule['category'])
            deny(e.resolve,s,h)
            assert e.resolve(s,h,True)==(a.route,REF)
            deny(e.resolve,s,h,True)
            e.db.close()
            total+=1
    assert total==399
    print('MN_PASS contracts',len(BOOK),total)
    for name in ['jobly','kiosko','widemeet','bootik','naxa-plus','loyable','grillad','services']:
        deny(Engine(':memory:',None,clock).enqueue,scope(name),REF)
    assert len(plan([]))==14
    metadata=[dict(package=x['package'],project='fake-'+k,registered=True,sender_bound=True,send_allowed=True,sha_verified=True,platform='ANDROID') for k,x in BOOK.items()]
    assert set(plan(metadata).values())=={'REVIEW_ONLY'}
    assert 'AMBIGUOUS' in plan(metadata+metadata[:1]).values()
    assert 'INCOMPLETE' in plan([dict(metadata[0],registered=False)]).values()
    deny(plan,[dict(metadata[0],package='outside')])
    deny(plan,[dict(metadata[0],token='synthetic')])
    print('MN_PASS independent8_preflight14')
    s=scope('edu')
    def fresh(code='arrivee_confirmee'):
        now[0]=100
        a=Origin(s,code)
        return a,Engine(':memory:',a,clock)
    for code,prop in [('note_publiee','published'),('remise_autorisee_confirmee','recipient_verified'),('remise_transport_confirmee','recipient_verified')]:
        a,e=fresh(code)
        a.event=replace(a.event,**{prop:False})
        deny(e.enqueue,s,REF)
    for code in ('arrivee_confirmee','absence_confirmee','sortie_confirmee','bus_proche_observe','descente_confirmee','remise_transport_confirmee'):
        for evidence in ['prediction','scan','observed_proximity','descente_confirmee','remise_transport_confirmee']:
            a,e=fresh(code)
            if evidence!=a.event.evidence:
                a.event=replace(a.event,evidence=evidence)
                deny(e.enqueue,s,REF)
    a,e=fresh('bus_proche_observe')
    h=e.enqueue(s,REF)
    now[0]=220
    deny(e.deliver,s,h,Sink(s))
    e.purge()
    assert not e.resume(s)
    print('MN_PASS edu_source_remise_publication_expiry')
    a,e=fresh()
    for attr in ['linked','allowed','permitted','channel','visible_profile','category_opt_in','object_allowed','audience']:
        saved=a.g
        a.g=replace(a.g,**{attr:False})
        deny(e.enqueue,s,REF)
        a.g=saved
    h=e.enqueue(s,REF)
    deny(e.deliver,s,h,Sink(scope('btp')))
    e.deliver(s,h,Sink(s))
    e.resolve(s,h)
    a.g=replace(a.g,linked=False)
    deny(e.resolve,s,h,True)
    e.revoke(s)
    a.g=replace(a.g,linked=True)
    deny(e.enqueue,s,REF)
    deny(e.resolve,s,h,True)
    a,e=fresh()
    h=e.enqueue(s,REF)
    a.event=replace(a.event,revision=2)
    deny(e.deliver,s,h,Sink(s))
    print('MN_PASS revoke_project_change_fresh_auth')
    s=scope("collect")
    a,e=fresh("decision_signee")
    a.event=replace(a.event,signature_verified=False)
    deny(e.enqueue,s,REF)
    s=scope('btp')
    a,e=fresh('incident_declare')
    with tempfile.TemporaryDirectory() as directory:
        path=directory+'/q'
        def insert(_):
            db=Engine(path,a,clock)
            try:return db.enqueue(s,REF)
            finally:db.db.close()
        h=insert(0)
        with futures.ThreadPoolExecutor(5) as pool:assert set(pool.map(insert,range(25)))=={h}
        db=Engine(path,a,clock,limit=1)
        sink=Sink(s,'offline')
        assert db.deliver(s,h,sink)=='pending'
        db.db.close()
        db=Engine(path,a,clock,limit=1)
        assert not db.resume(s)
        now[0]+=11
        deny(db.deliver,s,h,sink)
        now[0]+=10
        assert db.resume(s)==[h]
        for reply in ['quota','lost','accepted']:
            sink.reply=reply
            db.deliver(s,h,sink)
            now[0]+=61
        assert len(sink.calls)==4 and all(m['data']['notice']==h for m in sink.calls)
        assert not db.resume(s)
        db.revoke(s)
        deny(db.resolve,s,h)
        db.db.close()
    print('MN_PASS concurrency_25_offline_restart_quota_lost')
    sdk=Path(os.environ['ANDROID_HOME'])/'platforms/android-35/android.jar'
    with tempfile.TemporaryDirectory() as d:
        rc=subprocess.run(['javac','-proc:none','-cp',str(sdk),'-d',d,'PrivateNotice.java'],capture_output=True)
        assert rc.returncode==0 and list(Path(d).rglob('PrivateNotice.class'))
    print('MN_PASS android35_compile')
if __name__=='__main__':
    import traceback
    try:
        with patch.object(socket,'create_connection',side_effect=AssertionError()):run()
    except Exception as ex:
        print("MN_FAIL",type(ex).__name__,[f.lineno for f in traceback.extract_tb(ex.__traceback__)])
        raise SystemExit(1)
