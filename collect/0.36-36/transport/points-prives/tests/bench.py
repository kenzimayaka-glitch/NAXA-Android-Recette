"""Local-only conformance harness. No persistent authority or external API."""
import os, ssl, base64, subprocess, sqlite3, tempfile, threading, datetime, time, concurrent.futures
from pathlib import Path
from types import SimpleNamespace as Obj
from contextlib import contextmanager
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from dataclasses import replace
from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization as ser
from cryptography.hazmat.primitives.asymmetric import padding, rsa
from authority import *


def uid():
    return str(uuid.uuid4())


def log(label):
    print('MC_' + label, flush=True)


class Repo:
    def __init__(self, path):
        self.conn = sqlite3.connect(path, isolation_level=None, check_same_thread=False)
        self.mutex = threading.Lock()
        self.conn.executescript("""
          create table if not exists requests(ref primary key,subject,phase,stamp,outstanding);
          create table if not exists seen(id primary key);
          create table if not exists decisions(id primary key,proof unique);
          create table if not exists events(ref,action,operator,id);
          create table if not exists budget(subject primary key,started,used);
        """)

    def run(self, sql, *args):
        try:
            return self.conn.execute(sql, args)
        except sqlite3.IntegrityError:
            raise Refused() from None

    @contextmanager
    def locked(self):
        with self.mutex:
            self.conn.execute('BEGIN IMMEDIATE')
            try:
                yield self
                self.conn.commit()
            except BaseException:
                self.conn.rollback()
                raise

    def throttle(self, subject):
        # Lab thresholds, not institutional policy.
        with self.locked():
            now = int(time.time())
            self.run('insert or ignore into budget values(?,?,0)', subject, now)
            self.run('update budget set used=0,started=? where subject=? and started<=?', now, subject, now-60)
            require(self.run('update budget set used=used+1 where subject=? and used<40', subject).rowcount == 1)

    def read(self, ref):
        r = self.run('select subject,phase,stamp,outstanding from requests where ref=?', ref).fetchone()
        return Obj(subject=r[0], phase=r[1], stamp=r[2], outstanding=r[3]) if r else None

    def create(self, ref, subject):
        self.run("insert into requests values(?,?,'PENDING',null,0)", ref, subject)

    def consume_nonce(self, nonce):
        self.run('insert into seen values(?)', nonce)

    def consume_decision(self, key, proof):
        self.run('insert into decisions values(?,?)', key, proof)

    def approve(self, ref, stamp):
        require(self.run("update requests set phase='APPROVED',stamp=? where ref=? and phase='PENDING'", stamp, ref).rowcount == 1)

    def retire(self, ref, outstanding):
        require(self.run("update requests set phase='REVOKED',outstanding=? where ref=? and phase!='REVOKED'", outstanding, ref).rowcount == 1)

    def confirm(self, ref):
        self.run("update requests set outstanding=0 where ref=? and phase='REVOKED'", ref)

    def audit(self, *args):
        self.run('insert into events values(?,?,?,?)', *args)


class Sign:
    purpose, algorithm, bits = 'collect-join', 'SHA256withRSA', 2048
    def __init__(self):
        self.key = rsa.generate_private_key(public_exponent=65537, key_size=self.bits)
    def sign(self, data):
        return self.key.sign(data, padding.PKCS1v15(), hashes.SHA256())


class Directory:
    def __init__(self):
        self.subject, self.other, self.admin = uid(), uid(), uid()
        self.sessions = {object():self.subject, object():self.other}
        self.transport, self.foreign = self.sessions
        self.staff = object()
        self.grants, self.mapping, self.live = {}, {}, set()
        self.ready = True

    def authenticate(self, ctx, product):
        return self.sessions.get(ctx) if product == PRODUCT else None

    def bind(self, ref):
        self.mapping[ref] = Scope(self.subject,uid(),uid(),uid(),uuid.uuid4().hex[:20],
                                  'sb_publishable_'+uuid.uuid4().hex,uid())
        self.live.add((ref,self.mapping[ref].stamp()))
        return self.mapping[ref]

    def assignment(self, sub, ref):
        return self.mapping.get(ref) if sub == self.subject else None

    def permitted(self, product, ref, target):
        return product == PRODUCT and (ref,target.stamp()) in self.live

    def permit(self, ref, action, stamp=None, **changes):
        ev = uid()
        grant = Obj(current=True,mfa=True,authorized=True,product=PRODUCT,operator=self.admin,
                    subject=self.subject,request=ref,action=action,stamp=stamp,evidence=ev)
        vars(grant).update(changes)
        self.grants[ev] = grant
        return ev

    def review(self, ctx, product, action, ref, sub, evidence):
        return self.grants.get(evidence) if ctx is self.staff else None

    def invalidate_and_verify(self, product, ref, subject, stamp):
        if not self.ready:
            return False
        assert product == PRODUCT and subject == self.subject
        self.live.discard((ref,stamp))
        return (ref,stamp) not in self.live


def reject(fn):
    try: fn()
    except Refused: return
    raise AssertionError('unexpected acceptance')


def request(ref, op='REQUEST'):
    return '\n'.join(('collect-membership-v1',PRODUCT,op,ref,uid())).encode()


def send(data,ctx=None,method='POST',path=PATH):
    body,headers = hub.exchange(ctx or directory.transport,method,path,MIME,data)
    assert int(headers['Content-Length']) == len(body) <= 3072 and headers['Cache-Control']=='no-store'
    signer.key.public_key().verify(base64.b64decode(headers['X-Collect-Signature']),body,padding.PKCS1v15(),hashes.SHA256())
    assert body.startswith(data+b'\n')
    return body[len(data)+1:].decode().split('\n')


def decide(ref, action, stamp=None):
    return hub.decide(directory.staff,ref,action,uid(),directory.permit(ref,action,stamp))


def checks(path):
    global db, hub
    r = uid()
    msg = request(r)
    for broken in (msg+b'\n',msg.replace(b'\n',b'\r\n'),msg+b'\xff',msg.upper(),request(uid(),'CREATE'),
                   request('bad'),request(str(uuid.UUID(int=0))),msg.replace(PRODUCT.encode(),b'other')):
        reject(lambda:send(broken))
    reject(lambda:send(msg,method='GET'))
    reject(lambda:send(msg,path=PATH+'?x=1'))
    reject(lambda:send(msg,ctx=object()))
    reject(lambda:send(request(r,'STATUS')))
    assert not db.read(r)
    assert send(msg)==['PENDING']
    reject(lambda:send(msg))
    reject(lambda:send(request(r,'STATUS'),ctx=directory.foreign))
    reject(lambda:send(request(r),ctx=directory.foreign))
    with concurrent.futures.ThreadPoolExecutor(4) as pool:
        assert list(pool.map(lambda _: send(request(r)),range(4)))==[['PENDING']]*4
    assert db.run('select count(*) from events').fetchone()[0]==1
    log('REFERENCE_SCOPE_NONCE_CONCURRENCY')
    reject(lambda:decide(r,'APPROVE'))
    target=directory.bind(r)
    for change in [dict(current=False),dict(mfa=False),dict(authorized=False),dict(product='other'),
                   dict(subject=uid()),dict(request=uid()),dict(operator=directory.subject)]:
        ev=directory.permit(r,'APPROVE',target.stamp(),**change)
        reject(lambda:hub.decide(directory.staff,r,'APPROVE',uid(),ev))
    ev=directory.permit(r,'APPROVE',target.stamp())
    reject(lambda:hub.decide(directory.transport,r,'APPROVE',uid(),ev))
    for field in ('organisation','site','actor','binding','project','publishable'):
        altered=replace(target,**{field:uid() if field not in ('project','publishable') else
                        ('p'*20 if field=='project' else 'sb_publishable_'+uuid.uuid4().hex)})
        reject(lambda:decide(r,'APPROVE',altered.stamp()))
    assert db.read(r).phase=='PENDING'
    decision=uid()
    assert hub.decide(directory.staff,r,'APPROVE',decision,ev)=='APPROVED'
    reject(lambda:hub.decide(directory.staff,r,'APPROVE',decision,ev))
    assert send(request(r,'STATUS'))==['APPROVED','LOGIN','120',target.organisation,target.site,
                                       target.actor,target.project,target.publishable]
    log('STAFF_SCOPE_MFA_DECISION')
    denied=uid()
    assert send(request(denied))==['PENDING']
    reject(lambda:hub.decide(directory.staff,denied,'DENY',decision,directory.permit(denied,'DENY')))
    assert decide(denied,'DENY')=='REVOKED'
    assert send(request(denied))==['REVOKED']
    directory.ready=False
    assert decide(r,'WITHDRAW',target.stamp())=='REVOCATION_PENDING'
    assert send(request(r))==['REVOKED']
    db.conn.close()
    db=Repo(path)
    hub=Authority(db,directory,signer)
    assert db.read(r).outstanding
    directory.ready=True
    assert hub.drain(r)=='REVOKED'
    assert not directory.permitted(PRODUCT,r,target)
    assert send(request(r,'STATUS'))==['REVOKED']
    reject(lambda:decide(r,'APPROVE',target.stamp()))
    reject(lambda:send(msg))
    log('DENIAL_REVOKE_RESTART_NO_REPLAY')
    for mode in ('site','permitted'):
        new=uid()
        send(request(new))
        active=directory.bind(new)
        decide(new,'APPROVE',active.stamp())
        if mode=='site':directory.mapping[new]=replace(active,site=uid())
        else:directory.live.discard((new,active.stamp()))
        assert send(request(new,'STATUS'))==['REVOKED']
        assert not directory.permitted(PRODUCT,new,active)
    db.run('update budget set used=40 where subject=?',directory.other)
    reject(lambda:send(request(uid()),ctx=directory.foreign))
    log('DRIFT_LOSS_RATE_LIMIT')

def cert(directory_path, name, ca=None):
    key=rsa.generate_private_key(public_exponent=65537,key_size=2048)
    subject=x509.Name([x509.NameAttribute(x509.NameOID.COMMON_NAME,name)])
    now=datetime.datetime.now(datetime.timezone.utc)
    c=(x509.CertificateBuilder().subject_name(subject).issuer_name(ca[1].subject if ca else subject).public_key(key.public_key())
       .serial_number(x509.random_serial_number()).not_valid_before(now-datetime.timedelta(minutes=1))
       .not_valid_after(now+datetime.timedelta(minutes=15))
       .add_extension(x509.SubjectAlternativeName([x509.DNSName('localhost')]),critical=False)
       .add_extension(x509.BasicConstraints(ca=ca is None,path_length=None),critical=True)
       .add_extension(x509.SubjectKeyIdentifier.from_public_key(key.public_key()),critical=False)
       .add_extension(x509.AuthorityKeyIdentifier.from_issuer_public_key((ca[0] if ca else key).public_key()),critical=False)
       .sign(ca[0] if ca else key,hashes.SHA256()))
    path=directory_path/(name+'.crt')
    path.write_bytes(c.public_bytes(ser.Encoding.PEM))
    return key,c,path


def cross(tmp):
    from cryptography.hazmat.primitives.serialization.pkcs12 import serialize_key_and_certificates
    ca=cert(tmp,'ca')
    server_key,_,server_file=cert(tmp,'server',ca)
    client_key,client,client_file=cert(tmp,'client',ca)
    phrase=os.urandom(24).hex().encode()
    (tmp/'transient').write_bytes(phrase)
    (tmp/'client.p12').write_bytes(serialize_key_and_certificates(b'lab',client_key,client,[ca[1]],ser.BestAvailableEncryption(phrase)))
    (tmp/'server.pem').write_bytes(server_key.private_bytes(ser.Encoding.PEM,ser.PrivateFormat.PKCS8,ser.NoEncryption()))
    (tmp/'authority.der').write_bytes(signer.key.public_key().public_bytes(ser.Encoding.DER,ser.PublicFormat.SubjectPublicKeyInfo))
    tls=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain(str(server_file),str(tmp/'server.pem'))
    tls.load_verify_locations(str(ca[2]))
    tls.verify_mode=ssl.CERT_REQUIRED
    state=Obj(ref=None,mode='normal',last=None,count=0)
    class Gate(BaseHTTPRequestHandler):
        def log_message(self,*args): pass
        def do_POST(self):
            try:
                require(self.connection.getpeercert(binary_form=True)==client.public_bytes(ser.Encoding.DER))
                n=int(self.headers.get('Content-Length','0'))
                require(0<n<=160 and not self.headers.get('Transfer-Encoding'))
                data=self.rfile.read(n)
                _,ref,_=parse(data)
                require(not state.ref or state.ref==ref)
                state.ref=ref
                raw,headers=hub.exchange(directory.transport,self.command,self.path,self.headers.get('Content-Type',''),data)
                if state.mode=='tamper':raw=raw[:-1]+b'!'
                elif state.mode=='replay':raw,headers=state.last
                else:state.last=(raw,headers)
                state.count+=1
                self.send_response(200)
                for k,v in headers.items():self.send_header(k,v)
                self.end_headers()
                self.wfile.write(raw)
            except Exception:
                self.send_error(403)
    class LocalOnly(ThreadingHTTPServer):
        def get_request(self):
            try: return super().get_request()
            except ssl.SSLError as e:
                if e.reason and re.fullmatch('[A-Z_0-9]+',e.reason):log('TLS_'+e.reason)
                raise
    server=LocalOnly(('127.0.0.1',0),Gate)
    server.socket=tls.wrap_socket(server.socket,server_side=True)
    threading.Thread(target=server.serve_forever,daemon=True).start()
    proc=subprocess.Popen(['java','-Djava.net.preferIPv4Stack=true','-jar','cross.jar',str(tmp),
                           str(server.server_port)],stdout=subprocess.PIPE,stdin=subprocess.PIPE,text=True)
    def sync(expected,action=None):
        assert proc.stdout.readline().strip()==expected
        if action: action()
        proc.stdin.write('go\n')
        proc.stdin.flush()
    try:
        sync('UNCONFIGURED')
        def accept():
            assert db.read(state.ref).phase=='PENDING'
            state.target=directory.bind(state.ref)
            assert decide(state.ref,'APPROVE',state.target.stamp())=='APPROVED'
        sync('PENDING',accept)
        sync('LOGIN',lambda:setattr(state,'mode','replay'))
        sync('STALE',lambda:setattr(state,'mode','tamper'))
        sync('ALTERED',lambda:setattr(state,'mode','normal'))
        def retire():
            assert decide(state.ref,'WITHDRAW',state.target.stamp())=='REVOKED'
            assert not directory.permitted(PRODUCT,state.ref,state.target)
        sync('FRESH',retire)
        sync('WITHDRAWN')
        assert proc.wait(timeout=15)==0 and state.count==7
        log('COLLECT34_KOTLIN_MTLS_RSA_PENDING_LOGIN_REPLAY_TAMPER_REFRESH_WITHDRAWN')
    finally:
        if proc.poll() is None:proc.kill()
        server.shutdown()
        server.server_close()


if __name__=='__main__':
    assert os.environ.get('GITHUB_REPOSITORY')=='kenzimayaka-glitch/NAXA'
    os.umask(0o077)
    with tempfile.TemporaryDirectory(dir='/dev/shm') as root:
        tmp=Path(root)
        db=Repo(tmp/'isolated.sqlite')
        signer=Sign()
        directory=Directory()
        hub=Authority(db,directory,signer)
        checks(tmp/'isolated.sqlite')
        cross(tmp)
        assert not db.run('select 1 from requests where phase!="REVOKED" or outstanding').fetchall()
        assert not directory.live
        db.conn.close()
    log('DISPOSED')
