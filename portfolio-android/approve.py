"""Offline packaging by the central pilot, with public certificates only."""
from generate import *
import os, zlib

def check(doc,history,proofs):
    rows=batch(doc,KEYS,history)
    for row in rows.values():
        for gate in row['gates'].values():
            item=proofs/gate['proof']
            need(item.is_file() and not item.is_symlink() and item.stat().st_size and
                 digest(item.read_bytes())==item.name,'proof unavailable')
    return rows

def cert(path,expected):
    hexid(expected)
    der=subprocess.run(['openssl','x509','-in',path,'-outform','DER'],capture_output=True,check=True).stdout
    need(digest(der)==expected,'wrong recipient')
    subprocess.run(['openssl','x509','-in',path,'-noout','-checkend','0'],capture_output=True,check=True)
    return der

def seal(doc,history,proofs,transport,recipient,tsha,rsha):
    check(doc,history,proofs)
    need(tsha!=rsha,'recipient must be separate from transport')
    der=cert(recipient,rsha)
    tr=cert(transport,tsha)
    payload=encode(dict(batch=doc,history=history,recipient_sha256=rsha,recipient_der=base64.b64encode(der).decode()))
    # Convert the validated certificate to a standalone PEM, ignoring any other PEM blocks.
    pem=subprocess.run(['openssl','x509','-inform','DER'],input=tr,capture_output=True,check=True).stdout
    import tempfile
    with tempfile.NamedTemporaryFile() as f:
        f.write(pem)
        f.flush()
        blob=subprocess.run(['openssl','cms','-encrypt','-binary','-aes-256-gcm','-outform','DER',f.name],
                      input=zlib.compress(payload,9),capture_output=True,check=True).stdout
    encoded=base64.b64encode(blob)
    need(len(encoded)<65000,'dispatch capacity')
    return encoded,digest(blob)

if __name__=='__main__':
    os.umask(0o077)
    if sys.argv[1]=='digest':
        rows=parse(Path(sys.argv[2]).read_bytes())
        for r in rows: qualify(r,KEYS,parse(Path(sys.argv[3]).read_bytes()))
        print(digest(encode(rows)))
    elif sys.argv[1]=='seal':
        _,_,doc,history,proofs,transport,recipient,tsha,rsha=sys.argv
        payload,lock=seal(parse(Path(doc).read_bytes()),parse(Path(history).read_bytes()),Path(proofs),
                          transport,recipient,tsha,rsha)
        with open('capsule.b64','xb') as out:out.write(payload)
        with open('approved.sha256','x') as out:print(lock,file=out)
    elif sys.argv[1]=='archive':
        _,_,doc,history,app,receipt,apk,download,lock=sys.argv
        rows=batch(parse(Path(doc).read_bytes()),KEYS,parse(Path(history).read_bytes()))
        r=parse(Path(receipt).read_bytes())
        need(r['lock']==lock,'different batch')
        positive(r['sign_run'])
        positive(r['install_run'])
        record=accept_archive(rows[app],r,Path(apk).read_bytes(),Path(download).read_bytes())
        with open(app+'-'+str(record['code'])+'.json','xb') as out:out.write(encode(record))
    else:raise SystemExit('digest | seal | archive')
