"""Local in-memory sender. Supply only the verified Jobly run, its public key, and a base64 JSON map on stdin."""
import os,sys,re,base64,zlib,json
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey,X25519PublicKey
from cryptography.hazmat.primitives import serialization,hashes
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.hkdf import HKDF
def seal(run,pub,raw,private):
    assert re.fullmatch("[0-9]+",run) and re.fullmatch("[0-9a-f]{64}",pub)
    sender=private.public_key().public_bytes(serialization.Encoding.Raw,serialization.PublicFormat.Raw)
    iv=os.urandom(12)
    context=("mn-pages-360-"+run).encode()
    key=HKDF(hashes.SHA256(),32,None,context).derive(private.exchange(X25519PublicKey.from_public_bytes(bytes.fromhex(pub))))
    out=sender+iv+AESGCM(key).encrypt(iv,zlib.compress(raw),context)
    assert len(out)<1000000
    return out
if __name__=="__main__":
    private=X25519PrivateKey.generate()
    print(private.public_key().public_bytes(serialization.Encoding.Raw,serialization.PublicFormat.Raw).hex(),flush=True)
    run,pub=sys.stdin.buffer.readline().decode("ascii").split()
    raw=sys.stdin.buffer.read(int(sys.stdin.buffer.readline()))
    data=json.loads(raw)
    assert set(data) in ({"360.sha256"},{"360.zip","360.sha256","staff.json"})
    sys.stdout.buffer.write(seal(run,pub,raw,private))