"""WideMeet 0.1.6/7. Run only by the releasing maintainer, in an isolated terminal.
No automatic merge, approval, signature or publication. No credentials on disk.
Requires a local Audrey git clone, Python 3.11+, cryptography, gh, OpenSSL 3 and apksigner.
"""
import base64, hashlib, io, json, os, pathlib, subprocess, sys, tempfile, time, zipfile, zlib
from datetime import datetime,timedelta,timezone
from cryptography import x509
from cryptography.hazmat.primitives import hashes,serialization
from cryptography.hazmat.primitives.asymmetric import rsa,x25519
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.hkdf import HKDF

REPO="kenzimayaka-glitch/NAXA"
SRC="dedafbf847d5fb51ab1824f061a068631c65a493"
BASE="8e544997df80518687dba30ddd285c3d0b494124"
WF=".github/workflows/audrey-famille-widemeet-prod7.yml"
WF_HASH="203dfa6e5e753bb00b57c91997758f4529462d5de5bf5617b998e12b13ecac52"
STAMP="de656c068ce50715416afb44f7e2fd786779dc436d3d806cb0a8617a15257106"
REVIEW="qa/widemeet-production-dedafbf8"
TRANSFER="qa/widemeet-delta-19895421"
MANIFEST="8614076aaa7e688576ebe3da48426e63c3f8e9a9709ce5ee2f36d0d4fb5acbf7"
CERT="cbdb4125a4d212c9395358eb0254c3692a7fac415b1e261bd5198d62072bd90c"
PUBLIC=".github/widemeet/transfer-7.json"
def require(value):
    if not value:raise SystemExit("Condition de provenance ou d’intégrité non remplie")
def digest(b):return hashlib.sha256(b).hexdigest()
def jsonbytes(x):return json.dumps(x,separators=(',',':'),sort_keys=True).encode()
def run(*args,data=None):
    r=subprocess.run(args,input=data,capture_output=True,timeout=120)
    require(r.returncode==0)
    return r.stdout
def gh(path,method="GET",payload=None,binary=False):
    args=['gh','api','--method',method,'repos/'+REPO+'/'+path]
    if payload is not None:args+=['--input','-']
    value=run(*args,data=jsonbytes(payload) if payload is not None else None)
    return value if binary else json.loads(value)
def readfile(path,ref):
    return base64.b64decode(gh('contents/'+path+'?ref='+ref)['content'])
def check_head(sha,public):
    require(digest(readfile(WF,sha))==WF_HASH)
    require(readfile(PUBLIC,sha)==public)
def run_info(number,sha,public):
    d=gh('actions/runs/'+number)
    require(d['event']=='push' and d['head_branch']=='main' and d['path']==WF and d['head_sha']==sha)
    require(d['head_repository']['full_name']==REPO and d['run_attempt']==1)
    check_head(sha,public)
    return d
def artifact(number,prefix,filename):
    a=gh('actions/runs/'+number+'/artifacts?per_page=100')['artifacts']
    matches=[x for x in a if x['name'].startswith(prefix) and not x['expired']]
    require(len(matches)==1)
    obj=matches[0]
    require(obj['size_in_bytes']<(8192 if prefix=='wm-receive-' else 100000000))
    raw=gh('actions/artifacts/'+str(obj['id'])+'/zip',binary=True)
    require('sha256:'+digest(raw)==obj['digest'])
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        require(z.namelist()==[filename] and z.getinfo(filename).file_size<100000000)
        return obj['name'],z.read(filename)
def main():
    require(len(sys.argv)==3 and os.name=='posix' and not os.environ.get('GITHUB_ACTIONS') and not os.environ.get('GH_DEBUG'))
    root=pathlib.Path(__file__).resolve().parent
    os.umask(0o077)
    manifest=json.loads((root/'sources.json').read_bytes())
    require(len(manifest)==128 and digest(jsonbytes(manifest))==MANIFEST)
    delta=json.loads((root/'delta86.json').read_bytes())
    require(len(delta)==86 and set(delta)<=set(manifest))
    endpoint=(root/'endpoint.txt').read_text().strip()
    def git(*a):return run('git','-C',sys.argv[1],*a)
    files={}
    for path,h in manifest.items():
        require(git('rev-parse',SRC+':'+path).decode().strip()==h)
        if path in delta:
            raw=git('cat-file','blob',h)
            files[path]=raw.decode('utf8')
    stamp={'ref':SRC,'manifest':manifest,'endpoint_sha256':digest(endpoint.encode()),'payload_sha256':{p:digest(s.encode()) for p,s in files.items()}}
    require(digest(jsonbytes(stamp))==STAMP)
    state=zlib.compress(jsonbytes(dict(ref=SRC,manifest=manifest,endpoint=endpoint,files=files)),9)
    key=x25519.X25519PrivateKey.generate()
    recipient=rsa.generate_private_key(public_exponent=65537,key_size=3072)
    cn=x509.Name([x509.NameAttribute(x509.NameOID.COMMON_NAME,'WideMeet 7 delivery')])
    now=datetime.now(timezone.utc)
    cert=(x509.CertificateBuilder().subject_name(cn).issuer_name(cn).public_key(recipient.public_key())
          .serial_number(x509.random_serial_number()).not_valid_before(now-timedelta(minutes=1))
          .not_valid_after(now+timedelta(hours=12)).sign(recipient,hashes.SHA256()))
    pem=cert.public_bytes(serialization.Encoding.PEM)
    sender=key.public_key().public_bytes(serialization.Encoding.Raw,serialization.PublicFormat.Raw)
    public=jsonbytes(dict(source=SRC,workflow_sha256=WF_HASH,sender=sender.hex(),delivery=base64.b64encode(pem).decode()))
    require(gh('git/ref/heads/'+REVIEW)['object']['sha']==BASE)
    require(digest(readfile(WF,BASE))==WF_HASH)
    require(input('Autorisation de préparer le transfert public sans secret, saisir PREPARER 7 : ')=='PREPARER 7')
    change=gh('contents/'+PUBLIC,'PUT',dict(branch=REVIEW,message='WideMeet · transport public éphémère du code 7',content=base64.b64encode(public).decode()))
    check_head(change['commit']['sha'],public)
    print('Examiner puis approuver le changement dédié selon les règles du dépôt. Ne pas inclure [skip ci] dans le commit de fusion.')
    print('https://github.com/'+REPO+'/compare/main...'+REVIEW)
    number=input('Numéro du nouveau run protégé après fusion : ').strip()
    require(number.isdigit())
    sha=gh('actions/runs/'+number)['head_sha']
    require(run_info(number,sha,public)['status'] in ('waiting','queued','in_progress','pending'))
    for _ in range(360):
        info=gh('actions/runs/'+number)
        require(info['status']!='completed' and info['run_attempt']==1)
        found=gh('actions/runs/'+number+'/artifacts?per_page=100')['artifacts']
        if any(x['name'].startswith('wm-receive-') for x in found):break
        time.sleep(10)
    else:raise SystemExit('Clé de réception non disponible')
    job=gh('actions/runs/'+number+'/jobs')['jobs']
    require(any(j['name']=='build' and j['status']=='in_progress' for j in job))
    name,rx=artifact(number,'wm-receive-','public.txt')
    require(name=='wm-receive-'+rx.decode() and len(rx)==64)
    shared=key.exchange(x25519.X25519PublicKey.from_public_bytes(bytes.fromhex(rx.decode())))
    aes=HKDF(algorithm=hashes.SHA256(),length=32,salt=None,info=b'wm-qa-v1').derive(shared)
    nonce=os.urandom(12)
    sealed=base64.b64encode(nonce+AESGCM(aes).encrypt(nonce,state,b'wm-qa-v1'))
    del aes,key,shared,state,files
    require(len(sealed)<1000000)
    path='contents/wm-release-'+number+'.capsule'
    send=gh(path,'PUT',dict(message='WideMeet · transfert temporaire [skip ci]',branch=TRANSFER,content=base64.b64encode(sealed).decode()))
    try:
        for _ in range(70):
            job=gh('actions/runs/'+number+'/jobs')['jobs']
            steps=[s for j in job if j['name']=='build' for s in j['steps'] if 'Vérifier la capsule' in s['name']]
            if steps and steps[0]['status']=='completed':
                require(steps[0]['conclusion']=='success')
                break
            time.sleep(8)
        else:raise SystemExit("Réception non établie")
    finally:
        gh(path,'DELETE',dict(message='WideMeet · retrait de la capsule [skip ci]',branch=TRANSFER,sha=send['content']['sha']))
    for _ in range(420):
        d=gh('actions/runs/'+number)
        if d['status']=='completed':break
        time.sleep(25)
    require(run_info(number,sha,public)['conclusion']=='success')
    name,cms=artifact(number,'delivery-widemeet','delivery.cms')
    require(name=='delivery-widemeet')
    destination=pathlib.Path(sys.argv[2]).resolve()
    require(destination.is_dir() and not (destination.stat().st_mode & 0o077))
    with tempfile.TemporaryDirectory(dir=destination) as tmp:
        p=pathlib.Path(tmp)
        (p/'dest.crt').write_bytes(pem)
        (p/'signed.cms').write_bytes(cms)
        private=recipient.private_bytes(serialization.Encoding.PEM,serialization.PrivateFormat.PKCS8,serialization.NoEncryption())
        raw=run('openssl','cms','-decrypt','-binary','-inform','DER','-in',p/'signed.cms','-recip',p/'dest.crt','-inkey','/dev/stdin',data=private)
        del recipient,private
        (p/'checked.apk').write_bytes(raw)
        proof=run("apksigner","verify","--print-certs",p/'checked.apk').decode().splitlines()
        require([line for line in proof if 'certificate SHA-256 digest:' in line]==['Signer #1 certificate SHA-256 digest: '+CERT])
        target=destination/('WideMeet-0.1.6-7-'+digest(raw)[:12]+'.apk')
        with target.open('xb') as file:file.write(raw)
        require(digest(target.read_bytes())==digest(raw))
        print("APK privé à vérifier avant diffusion",target.name,len(raw),digest(raw))
if __name__=='__main__':main()
