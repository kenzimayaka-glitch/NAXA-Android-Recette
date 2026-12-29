# Isolated loopback harness. The client never sends a control command or a staff credential.
import re,http.server,json,subprocess,os,pathlib
db=os.environ['DB']
def sql(script):
 r=subprocess.run(['psql','-U','runner','-h',db,'-XqAt','-v','VERBOSITY=verbose','-v','ON_ERROR_STOP=1','-d','postgres'],
     input=script,text=True,capture_output=True,timeout=8)
 if r.returncode:
  if '42501:' in r.stderr and 'finance_control_read' in r.stderr: return None
  for n in re.findall(r'ERROR:  ([0-9A-Z]{5}):|line ([0-9]{1,4})',r.stderr)[:4]:print('Gate SQL',''.join(n),flush=True)
  raise RuntimeError('database refusal')
 return r.stdout.strip()
def stage(filename):
 r=subprocess.run(['psql','-U','runner','-h',db,'-XqAt','-v','VERBOSITY=verbose','-v','ON_ERROR_STOP=1','-d','postgres','-f',filename],text=True,capture_output=True,timeout=8)
 if r.returncode:
  for n in re.findall(r'ERROR:  ([0-9A-Z]{5}):|line ([0-9]{1,4})|sql:([0-9]{1,4}):',r.stderr)[:6]:print('Gate SQL',''.join(n),flush=True)
  raise RuntimeError('stage')
 pathlib.Path(db,filename+'.ok').touch()
class Relay(http.server.BaseHTTPRequestHandler):
 idx=0
 def log_message(self,*args):pass
 def do_POST(self):
  code=500;raw=b'{}'
  try:
   assert self.path=='/rest/v1/rpc/finance_scope'
   assert self.headers.get('Authorization')=='Bearer QA' and self.headers.get('apikey')=='QA'
   size=int(self.headers.get('Content-Length',0))
   assert 0<size<512
   data=json.loads(self.rfile.read(size))
   site,kind,allowed=[(402,'plan',False),(402,'plan',True),(402,'health',True),(403,'plan',False),(402,'health',False),(402,'plan',False)][Relay.idx]
   assert data==dict(s='52ca5589-6bd6-4e28-a785-'+str(site).zfill(12),kind=kind)
   value=sql("begin;set local finance.actor='52ca5589-6bd6-4e28-a785-000000000401';set local role lab_reader;select private.finance_control_read('"+data['s']+"','"+kind+"');commit;")
   assert (value is not None)==allowed
   if Relay.idx==0:stage('active.sql')
   if Relay.idx==3:stage('revoke.sql')
   Relay.idx+=1
   if Relay.idx==6:pathlib.Path(db,'roundtrip.ok').touch()
   if allowed:raw=value.encode();code=200
   else:code=403
  except Exception:
   pathlib.Path(db,'failure-'+str(Relay.idx)).touch()
  self.send_response(code)
  self.send_header('Content-Type','application/json')
  self.send_header('Content-Length',str(len(raw)))
  self.end_headers()
  self.wfile.write(raw)
http.server.HTTPServer(('127.0.0.1',54321),Relay).serve_forever()
