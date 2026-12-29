"""Loopback only. Fresh fixtures, no external calls or user input."""
import collections,hashlib,json,os,secrets,sqlite3,time,uuid,threading
from http.server import BaseHTTPRequestHandler,HTTPServer
def uid(): return str(uuid.uuid4())
def digest(s):return hashlib.sha256(s.encode()).hexdigest()
stats=collections.Counter()
grants={}
db=sqlite3.connect('lab17.sqlite')
db.executescript("""
create table receipts(ticket text primary key,record text unique not null,body text not null,receipt text unique not null,projection text not null);
create table nonce(n text primary key);
""")
def dispatch(tok,path,data):
 if path=='/lab/new' and tok=='lab-only':
  token=secrets.token_hex(24)
  org,site,supervisor,author,owner,grant=[uid() for i in range(6)]
  scope=dict(organization=org,site=site,actor=supervisor,subject='member',edition='naxa360-org-20261225.1')
  profile=dict(scope,id=grant,version=1,role='SUPERVISOR',
    modules={'fieldDelivery':{'version':1,'enabled':True}},
    field={'form':dict(author=author,authorMandate=owner,authorEpoch=1,export=True)})
  grants[token]=dict(profile=profile,scope=scope,mode=data['mode'],until=time.time()+600,seen=[],enabled=True)
  return 200,dict(profile=profile,token=token)
 g=grants.get(tok)
 if not g or not g['enabled'] or g['until']<=time.time():return 403,{}
 a=g['profile'];scope=g['scope'];form=a['field']['form']
 if path=='/lab/state':
  return 200,dict(events=g['seen'],count=db.execute("select count(*) from receipts where json_extract(body,'$.reviewer')=?",(a['actor'],)).fetchone()[0])
 if path=='/lab/revoke':
  g['enabled']=False
  return 200,{}
 if path!='/rest/v1/rpc/naxa360_field_delivery_v1':return 404,{}
 p=data['p'];q=p['request']
 expected=dict(scope=scope,id=a['id'],version=1)
 if set(p)!=set(expected)|{'request'} or not all(p[k]==v for k,v in expected.items()):return 403,{}
 org,site,actor=a['organization'],a['site'],a['actor']
 key='workspace.form.v1|'+org+'/'+site+'|'+form['author']+'|'+form['authorMandate']+'|1'
 record=str(uuid.UUID(hex=digest(key)[:32]))
 binding=dict(organization=org,site=site,reviewer=actor,mandate=a['id'],epoch=1,author=form['author'],
   owner=form['authorMandate'],authorEpoch=1,record=record,revision=1)
 if a['role']!='SUPERVISOR' or not form['export'] or actor==form['author'] or not all(q.get(k)==v for k,v in binding.items()):return 403,{}
 for field in ('ticket','activity','nonce'):
  assert str(uuid.UUID(q[field]))==q[field]
 op=q['action']
 assert op in ('STATUS','SUBMIT') and set(q)==set(binding)|{'nonce','ticket','activity','digest','action'}|({'tsv'} if op=='SUBMIT' else set())
 binding.update(ticket=q['ticket'],activity=q['activity'],digest=q['digest'])
 frozen=json.dumps(binding,sort_keys=True)
 g['seen'].append(op)
 mode=g['mode']
 with db:
  if not db.execute('insert or ignore into nonce values(?)',(q['nonce'],)).rowcount:return 409,{}
  before=db.execute('select body,receipt from receipts where ticket=? or record=?',(q['ticket'],record)).fetchall()
  if mode=='conflict' or len(before)>1 or (before and before[0][0]!=frozen):return 409,{}
  receipt=before[0][1] if before else None
  if op=='SUBMIT':
   tsv=q['tsv']
   assert digest(tsv)==q['digest']
   assert tsv.splitlines()==['record\trevision\ttemplate\tline\tproduct\tquantity\tunit_minor\ttotal_minor\timage_digest',
     record+'\t1\t1\t1\tunit34\t2\t5\t10\t']
   if not receipt:
    receipt=uid()
    db.execute('insert into receipts values(?,?,?,?,?)',(q['ticket'],record,frozen,receipt,tsv))
    stats['commits']+=1
 if mode=='lost' and op=='SUBMIT' and not before:
  stats['lost']+=1
  return None,None
 result=dict(binding,nonce=q['nonce'],state='ABSENT' if not receipt else 'RECEIVED')
 if receipt:result['receipt']=receipt
 if op=='SUBMIT' and mode in ('nonce','digest','ticket','reviewer','site','activity','receipt'):
  result[mode]=uid() if mode!='receipt' else 'not-a-receipt'
 if op=='SUBMIT' and mode=='scope':expected['scope']=dict(scope,site=uid())
 if op=='SUBMIT' and mode=='expired':g['enabled']=False;return 403,{}
 return 200,dict(expected,result=result)
class Handler(BaseHTTPRequestHandler):
 def log_message(self,*a):pass
 def do_POST(self):
  self.close_connection=True
  try:
   body=json.loads(self.rfile.read(int(self.headers['content-length'])))
   code,obj=dispatch(self.headers.get('Authorization','')[7:],self.path,body)
  except Exception:
   code,obj=422,{}
   stats['unexpected']+=1
  with open('counts17','w') as f:json.dump(stats,f)
  if code is None:return
  raw=json.dumps(obj).encode()
  self.send_response(code);self.send_header('Content-Type','application/json');self.send_header('Content-Length',str(len(raw)));self.end_headers();self.wfile.write(raw)
HTTPServer(('127.0.0.1',17863),Handler).serve_forever()
