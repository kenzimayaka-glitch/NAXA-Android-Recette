"""Vigil 4. Owner workstation only. No privileges, dispatch, upload or installation."""
import argparse, hashlib, io, json, os, pathlib, re, stat, subprocess, sys, zipfile

REPO = 'kenzimayaka-glitch/NAXA'
RELEASE, ASSET = 501061728, 959228955
NAME = 'Vigil-by-Naxa-0.1.3-4.apk'
SIZE = 11512657
SHA = '1a3f79c5c5488b2c7986e2cfaf6d53435f3c6c0bde7ae4b5d8fb9c469a2e0781'
CERT = '364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c'
ROOT = pathlib.Path(__file__).resolve().parent

def require(ok, label):
    if not ok:
        raise SystemExit('REFUSED ' + label)

def historical():
    receipt = json.loads((ROOT / 'receipt.json').read_bytes())
    require(receipt == dict(state='signed-verified',source='7434f200052654d1f6b1befca057e7e1424212fd',
                joblyRun=52321057394,sha256=SHA,bytes=SIZE,certificate=CERT,versionCode=4,versionName='0.1.3'),
            'receipt')

def read_asset_meta(meta):
    require(meta['id']==RELEASE and meta['draft'] is True and
        meta['url']==f'https://api.github.com/repos/{REPO}/releases/{RELEASE}', 'draft')
    hits=[a for a in meta['assets'] if a['id']==ASSET or a['name']==NAME]
    require(len(hits)==1,'ambiguous')
    asset=hits[0]
    require(asset['id']==ASSET and asset['state']=='uploaded' and asset['name']==NAME and
        asset['size']==SIZE and asset['digest']=='sha256:'+SHA and
        asset['url']==f'https://api.github.com/repos/{REPO}/releases/assets/{ASSET}', 'asset')
    return asset['updated_at']

def exact(data):
    require(len(data)==SIZE and hashlib.sha256(data).hexdigest()==SHA,'bytes')
    with zipfile.ZipFile(io.BytesIO(data)) as apk:
        require(apk.testzip() is None and apk.namelist().count('AndroidManifest.xml')==1,'zip')

def owner_read(path, mime='application/vnd.github+json'):
    # Only an existing interactive owner's github.com session. Never use a workflow credential.
    require(not any(os.environ.get(k) for k in ('CI','GITHUB_ACTIONS','GH_TOKEN','GITHUB_TOKEN','GH_DEBUG')), 'owner-workstation')
    cmd=['gh','api','--hostname','github.com','--method','GET','-H','Accept: '+mime,path]
    r=subprocess.run(cmd,stdin=subprocess.DEVNULL,stdout=subprocess.PIPE,stderr=subprocess.DEVNULL,
        timeout=150,env=dict(os.environ,GH_PROMPT_DISABLED='1'))
    require(r.returncode==0,'authenticated-read')
    return r.stdout

def acquire():
    require(json.loads(owner_read('user'))['login']=='kenzimayaka-glitch','owner')
    url=f'repos/{REPO}/releases/'
    first=read_asset_meta(json.loads(owner_read(url+str(RELEASE))))
    data=owner_read(url+'assets/'+str(ASSET),'application/octet-stream')
    exact(data)
    require(first==read_asset_meta(json.loads(owner_read(url+str(RELEASE)))),'changed')
    return data

def write_exclusive(folder, data):
    folder=folder.resolve(strict=True)
    require(folder.is_dir() and not any((p/'.git').exists() for p in [folder,*folder.parents]),'private-non-git-folder')
    require(os.name=='nt' or (folder.stat().st_mode & 0o077)==0,'private-folder')
    out=folder/NAME
    fd=os.open(out,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
    try:
        with os.fdopen(fd,'wb') as s:
            s.write(data)
            s.flush()
            os.fsync(s.fileno())
        exact(out.read_bytes())
    except BaseException:
        out.unlink(missing_ok=True)
        raise
    return out

def verify_android(apk, tools):
    # The historical verifier remains unchanged. DER verification is a second signer check.
    tools=tools.resolve(strict=True)
    exact(apk.read_bytes())
    r=subprocess.run([sys.executable,'-I',str(ROOT/'verify.py'),str(apk),str(tools)],
        capture_output=True,timeout=210)
    require(r.returncode==0 and b'OFFLINE_CHECK_PASSED' in r.stdout,'historical-android')
    r=subprocess.run(['java','-jar',str(tools/'lib/apksigner.jar'),'verify','--print-certs-pem',str(apk)],
        capture_output=True,timeout=90)
    import ssl
    certs=re.findall(r'-----BEGIN CERTIFICATE-----.*?-----END CERTIFICATE-----',r.stdout.decode('utf-8'),re.S)
    require(r.returncode==0 and len(certs)==1 and
        hashlib.sha256(ssl.PEM_cert_to_DER_cert(certs[0])).hexdigest()==CERT,'der')
    exact(apk.read_bytes())

def main():
    parser=argparse.ArgumentParser()
    options=parser.add_mutually_exclusive_group(required=True)
    options.add_argument('--owner-download',type=pathlib.Path,metavar='EXISTING_PRIVATE_DIRECTORY')
    options.add_argument('--check',type=pathlib.Path,metavar='APK')
    parser.add_argument('--build-tools',type=pathlib.Path)
    args=parser.parse_args()
    historical()
    if args.owner_download is not None:
        apk=write_exclusive(args.owner_download,acquire())
    else:
        apk=args.check
    require(not apk.is_symlink() and stat.S_ISREG(apk.stat().st_mode) and apk.stat().st_size==SIZE,'file')
    exact(apk.read_bytes())
    if args.build_tools:
        verify_android(apk,args.build_tools)
        print('CODE4_BYTES_AND_ANDROID_OK')
    else:
        print('CODE4_BYTES_ONLY_ANDROID_PENDING')
if __name__=='__main__':
    try:
        main()
    except Exception as e:
        raise SystemExit('REFUSED '+type(e).__name__) from None
