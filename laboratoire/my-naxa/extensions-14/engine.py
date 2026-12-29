"""NAXA 14. Private domain adapter. No credentials, provider network or account provisioning."""
import json, sqlite3, secrets, hashlib, re, time
from pathlib import Path
from dataclasses import dataclass
from contextlib import contextmanager

PRODUCTS=frozenset('agricolte cotiz my-naxa naxa360 btp collect edu finance logistics rh tv suite vigil zipple'.split())
BOOK=json.loads(Path(__file__).with_name("registry.json").read_text())
if set(BOOK)!=PRODUCTS or any(v["active"] or v["project"] is not None for v in BOOK.values()):
    raise RuntimeError("closed registry")
class Denied(Exception): pass
def require(ok):
    if not ok: raise Denied("not admissible")

def plan(rows):
    """Compare non-secret metadata, never create or grant anything. Reject ambiguous project matches."""
    required={"package","project","registered","sender_bound","send_allowed","sha_verified","platform"}
    packages={v['package'] for v in BOOK.values()}
    require(all(set(row)==required and row["package"] in packages and row['platform']=='ANDROID'
                and re.fullmatch('[a-z][a-z0-9-]{4,28}[a-z0-9]',row['project']) for row in rows))
    out={}
    for app,v in BOOK.items():
        same=[r for r in rows if r["package"]==v["package"]]
        if not same:state="INVENTORY_REQUIRED"
        elif len(same)!=1 or sum(r["project"]==same[0]["project"] for r in rows)!=1:state="AMBIGUOUS"
        elif not all(same[0][k] is True for k in required-{"project","package","platform"}):state="INCOMPLETE"
        else:state="REVIEW_ONLY"
        out[app]=state
    return out

@dataclass(frozen=True)
class Scope:
    app:str
    org:str
    site:str
    principal:str
    installation:str
    epoch:int

@dataclass(frozen=True)
class Fact:
    code:str
    revision:int
    occurred:int
    source:str
    confirmed:bool
    evidence:str
    published:bool=False
    recipient_verified:bool=False
    signature_verified:bool=False

@dataclass(frozen=True)
class Grant:
    linked:bool
    allowed:bool
    permitted:bool
    channel:bool
    visible_profile:bool
    category_opt_in:bool
    audience:str
    object_allowed:bool
    until:int

def tag(*values):
    return hashlib.sha256(json.dumps(values,separators=(',',':')).encode()).hexdigest()

class Engine:
    """authority reads a committed event and object-specific grants, never a client payload.
    outbox holds only random references and irreversible scope fingerprints.
    """
    def __init__(self,path,authority,clock=time.time,limit=30):
        self.authority=authority
        self.clock=clock
        self.limit=limit
        self.db=sqlite3.connect(path,isolation_level=None)
        self.db.executescript("""
          create table if not exists queue(
            handle text primary key,dedupe text unique,ref text,scope text,device text,
            deadline int, state text, attempts int, next int, opened int default 0);
          create index if not exists queue_pending on queue(device,state,next);
          create table if not exists budget(device text,slot int,n int,primary key(device,slot));
          create table if not exists displayed(handle text primary key);
          create table if not exists retired(scope text primary key);
        """)
        self.db.row_factory=sqlite3.Row
    @contextmanager
    def lock(self):
        self.db.execute('begin immediate')
        try:yield
        except BaseException:
            self.db.rollback()
            raise
        else:self.db.commit()

    def check(self,s,ref):
        require(s.app in PRODUCTS and type(s.epoch)==int and s.epoch>0 and
                all(isinstance(v,str) and re.fullmatch('[A-Za-z0-9_-]{1,96}',v) for v in (s.org,s.site,s.principal,s.installation)))
        require(re.fullmatch('[0-9a-f]{32}',ref) and not self.db.execute(
            'select 1 from retired where scope=?',(tag(s.__dict__),)).fetchone())
        # Resolve again at enqueue, send, display and tap. A user-provided route is never accepted.
        now=int(self.clock())
        fact=self.authority.fact(s.app,s.org,s.site,ref)
        require(isinstance(fact,Fact) and fact.confirmed is True and fact.source=="committed"
                and fact.revision>0 and fact.occurred<=now)
        code=fact.code
        rule=BOOK[s.app]['rules'].get(code)
        require(rule and fact.evidence==rule['evidence'] and now<fact.occurred+rule['ttl'])
        grant=self.authority.right(s,ref,rule['category'])
        require(isinstance(grant,Grant) and grant.until>now and grant.audience==rule['audience'] and
                all(v is True for v in (grant.linked,grant.allowed,grant.permitted,grant.channel,
                     grant.visible_profile,grant.category_opt_in,grant.object_allowed)))
        if s.app=='edu':
            if rule['screen']=='resultats' or 'publi' in code:require(fact.published is True)
            if code.startswith('remise_') and code.endswith('_confirmee'):require(fact.recipient_verified is True)
        if s.app=='collect' and rule['screen']=='adhesion':require(fact.signature_verified is True)
        return rule,tag(s.__dict__,ref,code,fact.revision),min(grant.until,fact.occurred+rule['ttl'])
    def enqueue(self,s,ref):
        with self.lock():
            rule,key,deadline=self.check(s,ref)
            self.db.execute("insert or ignore into queue(handle,dedupe,ref,scope,device,deadline,state,attempts,next) values(?,?,?,?,?,?,'pending',0,0)",
                (secrets.token_hex(16),key,ref,tag(s.__dict__),tag(s.app,s.installation),deadline))
            return self.db.execute("select handle from queue where dedupe=?",(key,)).fetchone()[0]
    def _read(self,s,h,states):
        row=self.db.execute("select * from queue where handle=? and scope=?",(h,tag(s.__dict__))).fetchone()
        require(row and row['state'] in states and self.clock()<row['deadline'])
        rule,key,deadline=self.check(s,row['ref'])
        require(key==row['dedupe'])
        return row,rule,min(row['deadline'],deadline)
    def deliver(self,s,h,adapter):
        # Reserve once, recover a broken lease with the same handle. No device token here.
        with self.lock():
            row,rule,deadline=self._read(s,h,('pending','lease'))
            now=int(self.clock())
            require(row['next']<=now and row['attempts']<5)
            require(adapter.binding()==('laboratory',s.app,BOOK[s.app]['package'],'fake-'+s.app))
            self.db.execute("delete from budget where slot<?",(now//60-1,))
            self.db.execute("insert into budget values(?,?,1) on conflict(device,slot) do update set n=n+1",(row['device'],now//60))
            require(self.db.execute('select n from budget where device=? and slot=?',(row['device'],now//60)).fetchone()[0]<=self.limit)
            attempt=row['attempts']+1
            self.db.execute("update queue set state='lease',attempts=?,next=? where handle=?",(attempt,now+60,h))
        # Data-only; display is conditional upon online verification at the application.
        message={'data':{'v':'1','notice':h},'android':{'restricted_package_name':BOOK[s.app]['package'],
                 'priority':rule['priority'],'ttl':str(deadline-now)+'s'}}
        try:
            self._read(s,h,('lease',))
            outcome=adapter.submit(s.installation,message)
        except (ConnectionError,TimeoutError):outcome='unknown'
        if outcome=='accepted':state='sent'
        elif outcome in ('offline','unknown','quota') and attempt<5:state='pending'
        else:state='dead'
        delay=max(60 if outcome=='quota' else 10,2**attempt*5)
        with self.lock():
            self.db.execute("update queue set state=?,next=? where handle=? and state='lease' and attempts=?",
                            (state,now+delay,h,attempt))
        return state
    def resume(self,s):
        now=int(self.clock())
        return [r[0] for r in self.db.execute("select handle from queue where scope=? and state in ('pending','lease') and attempts<5 and next<=? and deadline>?",(tag(s.__dict__),now,now))]
    def resolve(self,s,h,tap=False):
        with self.lock():
            row,rule,_=self._read(s,h,('sent','lease','pending'))
            require(row['attempts']>0)
            if tap:
                require(not row['opened'] and self.db.execute('select 1 from displayed where handle=?',(h,)).fetchone())
                self.db.execute('update queue set opened=1 where handle=?',(h,))
                return rule['screen'],row['ref']
            # One display claim across repeated pushes. No resource or role in public text.
            require(not row['opened'])
            require(self.db.execute("insert or ignore into displayed values(?)",(h,)).rowcount==1)
            return BOOK[s.app]['name'],rule['category']
    def revoke(self,s):
        with self.lock():
            self.db.execute('insert or ignore into retired values(?)',(tag(s.__dict__),))
            self.db.execute("update queue set state='revoked' where scope=?",(tag(s.__dict__),))
    def purge(self):
        with self.lock():
            self.db.execute("delete from displayed where handle in (select handle from queue where deadline<=?)",(int(self.clock()),))
            self.db.execute("delete from queue where deadline<=?",(int(self.clock()),))
