"""Disposable Android contract service. Loopback only. No providers or equipment."""
import hashlib, hmac, json, os, secrets, socket, sqlite3, sys, time, uuid
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from urllib.parse import urlsplit, parse_qs
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

os.umask(0o077)
ROOT = Path(os.environ['RUNNER_TEMP']) / 'vigil-disposable'
ROOT.mkdir(exist_ok=True,mode=0o700)
DB = ROOT / 'site.db'
ORG, NORTH, SOUTH = [str(uuid.UUID(int=i)) for i in (901,902,903)]
LANGS = ('fr',)
OFFERS={'Essentiel':[5000,60000],'Business':[20000,200000],'Professional':[50000,500000]}
ROLES = ('supervisor','operator','observer')
def uid(): return str(uuid.uuid4())
def token(): return secrets.token_urlsafe(32)
def digest(value): return hashlib.sha256(value.encode()).hexdigest()
def encode(value): return json.dumps(value,sort_keys=True,separators=(',',':'))
def passwd(value,salt): return hashlib.scrypt(value.encode(),salt=salt,n=16384,r=8,p=1)
def connect():
    db=sqlite3.connect(DB)
    db.row_factory=sqlite3.Row
    db.execute('pragma synchronous=FULL')
    return db

def initialize():
    global cipher, bootstrap
    cipher=AESGCM(AESGCM.generate_key(bit_length=256))
    bootstrap={}
    with connect() as db:
        db.executescript("""
        create table accounts(id text primary key, email text unique, salt blob, secret blob, locale text);
        create table access(actor text, site text, role text, primary key(actor,site));
        create table tokens(hash text primary key, actor text, purpose text, expiry int);
        create table sessions(hash text primary key, actor text, expiry int, scope text);
        create table journal(seq integer primary key, actor text, site text, locale text, role text, operation text, outcome text, event text);
        create table rehearsal(actor text, site text, medium text, state text, digest text, primary key(actor,site,medium));
        create table receipts(event text primary key,actor text,site text,request text,response text);
        create table signals(id text primary key,site text,kind text,synthetic int,delivered int);
        create table escalations(id text primary key,site text,signal text,state text);
        create table backups(id text primary key,site text,nonce blob,ciphertext blob);
        create table restored(id text primary key,site text,source text,rows text);
        create table agreements(actor text,site text,version text,accepted int,primary key(actor,site,version));
        create table allocations(seq integer primary key, event text unique, org text, target text unique, actor text, request text, value text);
        create table inventory(id text primary key,site text,kind text,actor text,linked integer check(linked=0));
        create table estimates(id text primary key,site text,actor text,plan text,total int,charged int check(charged=0));
        create table permissions(id text primary key,site text,viewer text,active int);
        create table incidents(id text primary key,site text,owner text,locale text,state text);
        create table tickets(id text primary key,site text,owner text,incident text unique,state text,created int,due int);
        create table dossier(id text primary key,site text,locale text,kind text,state text);
        create table exercises(id text primary key,site text,agent text,state text);
        create table panels(id text primary key,site text,locale text,kind text,state text,
            agent text,reviewer text,unique(site,locale,kind));
        """)
        for lang in LANGS:
            values={}
            for role in ROLES:
                actor=uid()
                email=role+'-'+lang.lower()+'@example.invalid'
                value=token()
                salt=os.urandom(16)
                db.execute('insert into accounts values (?,?,?,?,?)',(actor,email,salt,passwd(value,salt),lang))
                for site in ([NORTH,SOUTH] if role!='observer' else [NORTH]):
                    db.execute('insert into access values (?,?,?)',(actor,site,role))
                values[role]=dict(email=email,password=value,id=actor)
                if role=='operator':
                    patrol=uid()
                    db.execute('insert into exercises values (?,?,?,?)',(patrol,NORTH,actor,'planned'))
                    values['patrol']=patrol
            for kind,state in [('sec_incidents','new'),('sec_support_cases','open')]:
                target=uid()
                db.execute('insert into dossier values(?,?,?,?,?)',(target,NORTH,lang,kind,state))
                values[kind]=target
            # Separate rows for tests invoking the actual Compose panels.
            for kind,state in [('sec_incidents','resolved'),('sec_support_cases','assigned'),('sec_patrols','running')]:
                panel=uid()
                account='supervisor' if kind=='sec_support_cases' else 'operator'
                db.execute('insert into panels values(?,?,?,?,?,?,NULL)',
                    (panel,NORTH,lang,kind,state,values[account]['id']))
                values['panel_'+kind]=panel
            bootstrap[lang]=values

def require(ok,status=403):
    if not ok: raise PermissionError(status)
def audit(db,c,outcome):
    db.execute('insert into journal(actor,site,locale,role,operation,outcome,event) values(?,?,?,?,?,?,?)',
        (c['actor'],c['site'],c['locale'],c['role'],c['op'],outcome,c['event']))
def issue(db,actor,kind):
    raw=token()
    db.execute('delete from tokens where actor=? and purpose=?',(actor,kind))
    db.execute('insert into tokens values(?,?,?,?)',(digest(raw),actor,kind,time.time()+120))
    return raw
def session(db,actor,scope):
    raw=token()
    db.execute('insert into sessions values(?,?,?,?)',(digest(raw),actor,time.time()+1800,scope))
    return dict(access_token=raw,expires_in=1800,user=dict(id=actor))
def handle(db,c,path,q,p,auth,method):
    lang=p.get('locale','fr')
    if path=='/lab/inspection':
        require(lang in LANGS and p['role'] in ROLES)
        return bootstrap[lang][p['role']]
    if path=='/lab/start':
        require(lang in LANGS and lang not in started)
        started.add(lang)
        return bootstrap[lang]
    if path=='/lab/invitation':
        require(lang in LANGS and lang in started)
        actor=uid()
        email='invited-'+lang.lower()+'@example.invalid'
        db.execute('insert into accounts values (?,?,null,null,?)',(actor,email,lang))
        db.execute('insert into access values (?,?,?)',(actor,NORTH,'observer'))
        return dict(email=email,code=issue(db,actor,'invite'))
    if path=='/lab/mailbox':
        return dict(code=mail.pop(p['email']))
    if path=='/auth/v1/recover':
        user=db.execute('select * from accounts where email=?',(p['email'],)).fetchone()
        if user:
            c.update(actor=user['id'],locale=user['locale'])
            mail[p['email']]=issue(db,user['id'],'recovery')
        return {}
    if path=='/auth/v1/verify':
        key=digest(p['token_hash'])
        rec=db.execute('select * from tokens where hash=? and purpose=? and expiry>?',(key,p['type'],time.time())).fetchone()
        require(rec,401)
        c['actor']=rec['actor']
        db.execute('delete from tokens where hash=?',(key,))
        return session(db,c['actor'],'change')
    if path=='/auth/v1/token':
        user=db.execute('select * from accounts where email=?',(p['email'],)).fetchone()
        require(user and user['secret'] and hmac.compare_digest(user['secret'],passwd(p['password'],user['salt'])),401)
        c.update(actor=user['id'],locale=user['locale'])
        return session(db,user['id'],'full')
    key=digest(auth)
    current=db.execute('select * from sessions where hash=? and expiry>?',(key,time.time())).fetchone()
    require(current,401)
    actor=current['actor']
    c['actor']=actor
    c['locale']=db.execute('select locale from accounts where id=?',(actor,)).fetchone()[0]
    if path=='/auth/v1/logout':
        db.execute('delete from sessions where hash=?',(key,))
        return {}
    if path=='/auth/v1/user':
        require(method=='PUT' and current['scope']=='change' and len(p['password'])>=12)
        salt=os.urandom(16)
        db.execute('update accounts set salt=?,secret=? where id=?',(salt,passwd(p['password'],salt),actor))
        db.execute('delete from sessions where actor=?',(actor,))
        db.execute('delete from tokens where actor=?',(actor,))
        return dict(id=actor)
    require(current['scope']=='full')
    if path=='/rest/v1/sec_sites':
        return [dict(id=r[0],organization_id=ORG,name='Nord' if r[0]==NORTH else 'Sud') for r in db.execute('select site from access where actor=? order by site',(actor,))]
    site=p.get('p_site',q.get('site_id',[''])[0].removeprefix('eq.'))
    org=p.get('p_org',q.get('organization_id',[''])[0].removeprefix('eq.'))
    op=p.get('p_operation',path.split('/')[-1])
    event=p.get('p_event','')
    c.update(op=op,site=site,event=event)
    if path in ('/rest/v1/sec_memberships','/rest/v1/sec_site_memberships'):
        scoped=path.endswith('/sec_site_memberships')
        fields='organization_id,user_id,active,'+('site_id' if scoped else 'role')
        require(method=='GET' and org==ORG and q.get('user_id')==['eq.'+actor] and
                q.get('active')==['eq.true'] and q.get('limit')==['2'] and q.get('select')==[fields])
        if scoped:
            require(site and q['site_id']==['eq.'+site])
            if not db.execute('select 1 from access where actor=? and site=?',(actor,site)).fetchone():return []
            return [dict(user_id=actor,organization_id=org,site_id=site,active=True)]
        require(not site)
        roles={'supervisor':'manager','operator':'agent','observer':'viewer'}
        rows=db.execute('select distinct role from access where actor=?',(actor,)).fetchall()
        return [dict(user_id=actor,organization_id=org,role=roles[row[0]],active=True) for row in rows]
    access=db.execute('select role from access where actor=? and site=?',(actor,site)).fetchone()
    require(access and org==ORG)
    role=access[0]
    c['role']=role
    if path=='/rest/v1/rpc/sec_billing_status':
        require(method=='POST' and set(p)=={'p_site','p_org'} and role=='supervisor')
        rows=[json.loads(r[0]) for r in db.execute('select value from allocations where org=? order by seq',(org,))]
        return dict(organization_id=org,site_id=site,actor_id=actor,local_protection_unchanged=True,
            history=rows,can_allocate=True,status='active' if rows else 'inactive',
            current_plan=rows[0]['plan'] if rows else '',next_plan=rows[1]['plan'] if len(rows)>1 else '',
            erp_entitled=bool(rows and rows[0]['plan']=='Professional'),multisite_entitled=bool(rows and rows[0]['plan']!='Essentiel'))
    if path=='/rest/v1/rpc/sec_service_action':
        require(role=='supervisor' and p['p_operation']=='subscription' and method=='POST')
        target,event=p['p_target'],p['p_event']
        c.update(op='allocation',site=site,event=event)
        d=p['p_detail']
        request=digest(encode(p))
        prev=db.execute('select * from allocations where event=?',(event,)).fetchone()
        if prev:
            require(prev['request']==request and prev['actor']==actor)
            c['outcome']='replay'
            return json.loads(prev['value'])
        # Synthetic confirmed references. No call to a payment provider.
        r=int(uuid.UUID(target))
        require(r in (1,2,3,4,5,6,7) and site==NORTH)
        plan='Professional' if r==2 else 'Business'
        require(d==dict(plan=plan,period='annual') and r!=3)
        require(not db.execute('select 1 from allocations where target=?',(target,)).fetchone())
        count=db.execute('select count(*) from allocations').fetchone()[0]
        def when(year):return str(year)+'-01-01T00:00:00Z'
        v=dict(organization_id=org,site_id=site,actor_id=actor,event_id=event,target_id=target,
            operation='subscription',state='allocated',plan=plan,period='annual',amount_fcfa=OFFERS[plan][1],
            starts_at=when(2026+count),ends_at=when(2027+count))
        if r==4:
            v['period']='monthly'
            return v
        if r==5:
            del v['period']
            return v
        if r==6:
            v['site_id']=SOUTH
            return v
        if r==7:
            v['ends_at']=v['starts_at']
            return v
        db.execute('insert into allocations(event,org,target,actor,request,value) values (?,?,?,?,?,?)',
                   (event,org,target,actor,request,encode(v)))
        if r==1:c['disconnect']=True
        return v
    if path=='/rest/v1/rpc/sec_device_provision':
        require(method=='POST' and role=='supervisor' and p['p_op']=='register')
        detail=p['p_detail']
        require(set(detail)=={'kind','reference','manufacturer','firmware','label','model'} and detail['kind']=='camera')
        db.execute("insert into inventory values (?,?,?,?,0)",(p['p_event'],site,detail['kind'],actor))
        return dict(organization_id=ORG,site_id=site,actor_id=actor,physical_action=False,
            operation='register',event_id=p['p_event'],device_id=p['p_event'],kind=detail['kind'],state='registered',
            compatibility_verified=False,transport_configured=False)
    if path=='/rest/v1/rpc/sec_site_report':
        require(method=='POST' and role=='supervisor' and set(p)=={'p_site','p_org','p_start','p_end'})
        return dict(organization_id=ORG,site_id=site,generated_at='2026-12-27T10:00:00Z',incidents=3,patrols=7)
    if path=='/rest/v1/rpc/sec_site_members':
        require(method=='POST' and role=='supervisor' and set(p)=={'p_site','p_org'})
        roles={'supervisor':'manager','operator':'agent','observer':'viewer'}
        return [dict(user_id=r['actor'],role=roles[r['role']],site_active=True)
                for r in db.execute('select actor,role from access join accounts on access.actor=accounts.id where site=? and locale=?',(site,c['locale']))]
    resource=path.split('/')[-1]
    if path in ('/rest/v1/sec_incident_notes','/rest/v1/sec_support_messages'):
        require(method=='GET' and role in ('supervisor','operator') and q.get('select')==['*'])
        return []
    if path in ('/rest/v1/sec_incidents','/rest/v1/sec_support_cases','/rest/v1/sec_patrols'):
        exact=q.get('id',[''])[0].removeprefix('eq.')
        scoped=db.execute('select * from panels where site=? and locale=? and kind=?',
            (site,c['locale'],resource)).fetchone()
        if 'id' not in q or (scoped and exact==scoped['id']):
            require(method=='GET' and role in ('supervisor','operator'))
            if not scoped: return []
            require('id' in q or (q.get('select')==['*'] and q.get('limit')==['100']))
            return [dict(id=scoped['id'],organization_id=ORG,site_id=site,state=scoped['state'],
                subject='Incident QA',priority='P2',agent_id=scoped['agent'],category='Ticket QA',
                label='Ronde QA',reviewed_by=scoped['reviewer'])]
    if path in ('/rest/v1/sec_incidents','/rest/v1/sec_support_cases'):
        require(method=='GET' and role in ('supervisor','operator'))
        target=q['id'][0].removeprefix('eq.')
        return [dict(id=row['id'],organization_id=ORG,site_id=site,state=row['state'])
            for row in db.execute('select * from dossier where id=? and site=? and locale=? and kind=?',(target,site,c['locale'],path.split('/')[-1]))]
    if path=='/rest/v1/sec_patrols':
        require(method=='GET')
        target=q['id'][0].removeprefix('eq.')
        return [dict(id=r['id'],agent_id=r['agent'],state=r['state'],site_id=site,organization_id=ORG)
            for r in db.execute('select * from exercises where id=? and site=? and agent=?',(target,site,actor))]
    require(method=='POST' and path in ('/rest/v1/rpc/sec_field_action','/rest/v1/rpc/sec_vigil_transaction','/rest/v1/rpc/sec_case_action','/rest/v1/rpc/sec_support_action'))
    require(str(uuid.UUID(event))==event)
    panel=None
    if path.endswith(('/sec_case_action','/sec_support_action','/sec_field_action')):
        panel=db.execute('select * from panels where id=? and site=? and locale=?',
            (p.get('p_case') or p.get('p_target'),site,c['locale'])).fetchone()
        if panel:
            c['op']='panel_'+op
            require((role=='operator' and op=='patrol_submit' and actor==panel['agent']) or
                (role=='supervisor' and op in ('patrol_review','sec_case_action','sec_support_action')))
    fingerprint=digest(path+encode(p))
    prev=db.execute('select * from receipts where event=?',(event,)).fetchone()
    if prev:
        require(op not in ('media_read','members','ticket_status','case_status','private_export','consent_status','offers'),409)
        require(prev['actor']==actor and prev['site']==site and prev['request']==fingerprint,409)
        c['outcome']='replay'
        return json.loads(prev['response'])
    out=dict(actor_id=actor,site_id=site,organization_id=ORG,event_id=event,operation=op,physical_action=False,
        external_delivery=False,locale=c['locale'],role=role)
    if panel:
        target=panel['id']
        kind=panel['kind']
        detail=p['p_detail']
        reviewer=None
        if kind=='sec_incidents':
            require(path.endswith('/sec_case_action') and p['p_case']==target and p['p_op']=='transition')
            require(detail['next']=='closed' and detail['note'].strip())
            prior,final='resolved','closed'
            out.update(case_id=target,operation=p['p_op'])
        elif kind=='sec_support_cases':
            require(path.endswith('/sec_support_action') and p['p_case']==target and p['p_op']=='resolve')
            require(actor==panel['agent'] and detail=={})
            prior,final='assigned','resolved'
            out.update(case_id=target,operation=p['p_op'])
        else:
            require(path.endswith('/sec_field_action') and p['p_target']==target and detail['reason'].strip())
            if op=='patrol_submit':
                require(role=='operator' and actor==panel['agent'])
                prior,final='running','submitted'
            else:
                require(op=='patrol_review' and role=='supervisor' and actor!=panel['agent'])
                prior,final='submitted','reviewed'
                reviewer=actor
            out.update(target_id=target)
        require(db.execute('update panels set state=?,reviewer=? where id=? and state=?',
            (final,reviewer,target,prior)).rowcount==1,409)
        out.update(state=final)
        c['disconnect']=True
    elif path in ('/rest/v1/rpc/sec_case_action','/rest/v1/rpc/sec_support_action'):
        require(role=='supervisor')
        incident=path.endswith('sec_case_action')
        kind,prior,final=('sec_incidents','new','review') if incident else ('sec_support_cases','open','assigned')
        target=p['p_case']
        require(p['p_op']==('transition' if incident else 'claim'))
        if incident:
            require(p['p_detail']['next']=='review' and p['p_detail']['note'].strip())
        require(db.execute('update dossier set state=? where id=? and kind=? and site=? and locale=? and state=?',(final,target,kind,site,c['locale'],prior)).rowcount==1)
        out.update(case_id=target,state=final,operation=p['p_op'])
        c['disconnect']=True
    elif path.endswith('sec_field_action'):
        require(role=='operator' and op=='patrol_start' and p['p_detail']['reason'].strip())
        changed=db.execute("update exercises set state='running' where id=? and site=? and agent=? and state='planned'",(p['p_target'],site,actor))
        require(changed.rowcount==1,409)
        out.update(target_id=p['p_target'],state='running')
        c['disconnect']=True
    else:
        require(p['p_locale']==c['locale'])
        ref=p['p_subject']
        def member(target):
            row=db.execute('select role from access join accounts on access.actor=accounts.id where actor=? and site=? and locale=?',(target,site,c['locale'])).fetchone()
            require(row and target!=actor and row['role']!='supervisor')
            return row['role']
        if op in ('exercise_write','exercise_read'):
            require(role=='supervisor')
            parts=ref.split('/')
            require(len(parts)==3)
            medium,action,mark=parts
            require(medium in ('clip','zone','plan','voice','video','screen'))
            params=(actor,site,medium)
            old=db.execute('select state,digest from rehearsal where actor=? and site=? and medium=?',params).fetchone()
            if op=='exercise_write':
                if medium=='clip':
                    require(action in ('trim','export') and len(mark)==64 and all(x in '0123456789abcdef' for x in mark))
                    if action=='export': require(old and old['state']=='trim' and old['digest']==mark)
                elif medium in ('zone','plan'):
                    require(action in ('A','B') and mark=='QA1')
                else:
                    require(mark=='explicit')
                    require((action=='connect' and (not old or old['state']=='ended')) or
                            (old and (old['state'],action) in (('connect','paused'),('paused','connect'),('connect','ended'),('paused','ended'))))
                db.execute('insert or replace into rehearsal values(?,?,?,?,?)',params+(action,mark))
            else:
                require(action=='status' and mark=='read' and old)
                action,mark=old['state'],old['digest']
            out.update(synthetic=True,medium=medium,state=action,mark=mark,recording=False,delivered=False)
        elif op=='members':
            require(role=='supervisor')
            out['rows']=[dict(x) for x in db.execute('select actor,role from access join accounts on access.actor=accounts.id where site=? and locale=? order by actor',(site,c['locale']))]
        elif op in ('role_change','session_end'):
            require(role=='supervisor')
            old=member(ref)
            if op=='role_change':
                require(old=='observer')
                db.execute("update access set role='operator' where actor=? and site=?",(ref,site))
                out['state']='operator'
            else:
                out['state']='terminated'
            out['ended']=db.execute('delete from sessions where actor=?',(ref,)).rowcount
        elif op=='offers':
            out['plans']=OFFERS
            out['currency']='XAF'
        elif op=='estimate':
            plan,period,n=ref.split('/')
            require(role=='supervisor' and plan in OFFERS and period in ('monthly','annual') and int(n)>0)
            require(plan!='Essentiel' or int(n)==1)
            amount=OFFERS[plan][int(period=='annual')]
            db.execute('insert into estimates values(?,?,?,?,?,0)',(event,site,actor,ref,amount))
            out.update(plan=ref,total=amount,currency='XAF',charged=False)
        elif op=='accept_terms':
            require(ref=='LAB-1/yes')
            db.execute('insert into agreements values(?,?,?,?)',(actor,site,'LAB-1',int(time.time())))
            out['state']='accepted'
        elif op=='consent_status':
            row=db.execute('select version,accepted from agreements where actor=? and site=?',(actor,site)).fetchone()
            out['version']=row['version'] if row else ''
        elif op=='media_allow':
            require(role=='supervisor')
            member(ref)
            db.execute('insert into permissions values(?,?,?,1)',(event,site,ref))
            out['state']='enabled'
        elif op=='media_remove':
            require(role=='supervisor')
            require(db.execute('update permissions set active=0 where id=? and site=? and active=1',(ref,site)).rowcount==1)
            out['state']='removed'
        elif op=='media_read':
            require(db.execute('select 1 from permissions where id=? and site=? and viewer=? and active=1',(ref,site,actor)).fetchone())
            import base64, struct, zlib
            def chunk(tag,b):
                return struct.pack('>I',len(b))+tag+b+struct.pack('>I',zlib.crc32(tag+b))
            raw=b''.join(bytes([0])+b''.join(bytes((x*4,y*4,96)) for x in range(64)) for y in range(64))
            png=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',64,64,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(raw))+chunk(b'IEND',b'')
            out.update(png=base64.b64encode(png).decode(),synthetic=True)
        elif op=='incident_receive':
            require(role=='operator' and ref=='EXERCISE')
            db.execute("insert into incidents values(?,?,?,?,'received')",(event,site,actor,c['locale']))
            out.update(state='received',synthetic=True)
        elif op in ('incident_ack','incident_close','case_status','report_ticket'):
            row=db.execute('select * from incidents where id=? and site=? and locale=?',(ref,site,c['locale'])).fetchone()
            require(row and (row['owner']==actor or role=='supervisor'))
            if op=='case_status':
                out.update(state=row['state'],synthetic=True)
            elif op=='report_ticket':
                require(role=='operator' and row['state']=='closed')
                now=int(time.time())
                db.execute("insert into tickets values(?,?,?,?,'open',?,?)",(event,site,actor,ref,now,now+3600))
                out.update(state='open',due=now+3600)
                c['disconnect']=True
            else:
                if op=='incident_ack':
                    require(role=='operator' and row['state']=='received')
                    state='acknowledged'
                else:
                    require(role=='supervisor' and row['state']=='acknowledged')
                    state='closed'
                db.execute('update incidents set state=? where id=?',(state,ref))
                out['state']=state
        elif op in ('ticket_status','ticket_resolve','private_export'):
            row=db.execute('select * from tickets where id=? and site=?',(ref,site)).fetchone()
            require(row and (row['owner']==actor or role=='supervisor'))
            if op=='ticket_resolve':
                require(role=='supervisor' and row['state']=='open')
                db.execute("update tickets set state='resolved' where id=?",(ref,))
                out['state']='resolved'
            elif op=='private_export':
                require(role=='supervisor' and row['state']=='resolved')
                out['report']=dict(ticket=ref,incident=row['incident'],state=row['state'],due=row['due'],synthetic=True)
            else:
                out.update(state=row['state'],due=row['due'],created=row['created'])
        elif op in ('signal_camera','signal_alarm','signal_safety'):
            require(role=='operator')
            db.execute('insert into signals values (?,?,?,1,0)',(event,site,op))
            out.update(synthetic=True,state='recorded')
        elif op=='escalate_internal':
            require(role=='supervisor')
            require(db.execute('select 1 from signals where site=? and id=?',(site,ref)).fetchone())
            db.execute("insert into escalations values (?,?,?,'held')",(event,site,ref))
            out.update(state='held')
        elif op=='backup':
            require(role=='supervisor')
            entries=[dict(row) for row in db.execute('select * from signals where site=? order by id',(site,))]
            nonce=os.urandom(12)
            encrypted=cipher.encrypt(nonce,encode(entries).encode(),(ORG+site+event).encode())
            db.execute('insert into backups values (?,?,?,?)',(event,site,nonce,encrypted))
            out.update(state='encrypted',count=len(entries))
        elif op=='restore_isolated':
            require(role=='supervisor')
            archive=db.execute('select * from backups where id=? and site=?',(ref,site)).fetchone()
            require(archive)
            plain=cipher.decrypt(archive['nonce'],archive['ciphertext'],(ORG+site+ref).encode())
            entries=json.loads(plain)
            require(all(x['site']==site and x['synthetic']==1 and x['delivered']==0 for x in entries))
            db.execute('insert into restored values (?,?,?,?)',(event,site,ref,encode(entries)))
            out.update(state='isolated',count=len(entries))
        elif op=='restored_status':
            require(role=='supervisor')
            row=db.execute('select rows from restored where id=? and site=?',(ref,site)).fetchone()
            require(row)
            entries=json.loads(row[0])
            out.update(state='isolated',ids=[x['id'] for x in entries])
        elif op=='audit':
            require(role=='supervisor')
            out['entries']=[dict(x) for x in db.execute('select operation,outcome,event from journal where site=? and locale=? order by seq',(site,c['locale']))]
        elif op=='revoke':
            require(role=='supervisor' and ref!=actor)
            require(db.execute('delete from access where site=? and actor=?',(site,ref)).rowcount==1)
            out['state']='revoked'
        else: require(False)
    db.execute('insert into receipts values(?,?,?,?,?)',(event,actor,site,fingerprint,encode(out)))
    return out

started=set()
mail={}
class Handler(BaseHTTPRequestHandler):
    def log_message(self,*args): pass
    def serve(self):
        parsed=urlsplit(self.path)
        c=dict(actor='',site='',locale='',role='',op=parsed.path.split('/')[-1],event='',outcome='ok')
        code=200
        db=connect()
        try:
            db.execute('begin immediate')
            length=int(self.headers.get('Content-Length','0'))
            require(0<=length<=65536,400)
            data=json.loads(self.rfile.read(length)) if length else {}
            auth=self.headers.get('Authorization','').removeprefix('Bearer ')
            result=handle(db,c,parsed.path,parse_qs(parsed.query),data,auth,self.command)
            audit(db,c,c['outcome'])
            db.commit()
        except Exception as ex:
            db.rollback()
            code=ex.args[0] if isinstance(ex,PermissionError) else 400
            audit(db,c,'denied')
            db.commit()
            result={'status':'denied'}
        finally:
            db.close()
        if code==200 and c.get('disconnect'):
            self.close_connection=True
            self.connection.shutdown(socket.SHUT_RDWR)
            return
        raw=encode(result).encode()
        self.send_response(code)
        # HTTP/1.0 ends each normal reply. Do not pool that socket on Android
        # between the intentional post-commit disconnect and its retry.
        self.send_header('Connection','close')
        self.send_header('Content-Type','application/json')
        self.send_header('Content-Length',str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)
    do_GET=serve
    do_PUT=serve
    do_POST=serve

def verify():
    with connect() as db:
        assert db.execute('pragma integrity_check').fetchone()[0]=='ok'
        rows=[json.loads(row[0]) for row in db.execute('select value from allocations order by seq')]
        assert [v['plan'] for v in rows]==['Business','Professional']
        assert [v['amount_fcfa'] for v in rows]==[200000,500000]
        assert rows[0]['ends_at']==rows[1]['starts_at']
        assert all(v['period']=='annual' and v['site_id']==NORTH for v in rows)
        def n(outcome):return db.execute('select count(*) from journal where outcome=?',(outcome,)).fetchone()[0]
        assert n('replay')==1 and n('denied')>=5
        print('CHECK RENEWAL_SQL',len(rows),n('replay'),n('denied'))
if __name__=='__main__':
    if sys.argv[1]=='verify': verify()
    else:
        initialize()
        HTTPServer(('127.0.0.1',18763),Handler).serve_forever()
