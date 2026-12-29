"""Offline helper only. No dispatch, upload, private key storage or signing."""
import json, hashlib, os, re
from pathlib import Path
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey, X25519PublicKey
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.kdf.hkdf import HKDF
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

spec=json.loads(Path(__file__).with_name("pins.json").read_text())
def ensure(condition):
    if not condition:
        raise ValueError("Version, input or proof mismatch")
def sha(value):
    return hashlib.sha256(value).hexdigest()
def render(api,signed_hash):
    ensure(type(api)==int and api in (26,35))
    ensure(re.fullmatch(r"[0-9a-f]{64}",signed_hash))
    ensure(signed_hash not in (spec['unsignedSha256'],spec['official16']))
    source=Path(__file__).with_name("device-"+spec["version"].replace(".","")+"-"+str(api)+".yml.in").read_bytes()
    ensure(sha(source)==spec["device"][str(api)])
    ensure(source.count(b"@SIGNED_SHA256@")==1)
    return source.replace(b"@SIGNED_SHA256@",signed_hash.encode())
def capsule(old,new,signed_hash,run_id,head,receiver):
    # Caller must first verify the Jobly run, launcher SHA and public receiver
    # artifact identity on the protected connection. Inputs are in memory only.
    ensure(len(old)==9919620 and sha(old)==spec["official16"])
    ensure(sha(new)==signed_hash and signed_hash not in (spec['official16'],spec['unsignedSha256']))
    ensure(re.fullmatch("[0-9a-f]{40}",head) and re.fullmatch("[1-9][0-9]*",str(run_id)))
    ensure(re.fullmatch("[0-9a-f]{64}",receiver))
    aad=f"n360-{spec['code']}/{run_id}/{head}/{signed_hash}".encode()
    send=X25519PrivateKey.generate()
    shared=send.exchange(X25519PublicKey.from_public_bytes(bytes.fromhex(receiver)))
    k=HKDF(algorithm=hashes.SHA256(),length=32,salt=None,info=aad).derive(shared)
    iv=os.urandom(12)
    raw=send.public_key().public_bytes_raw()+iv+AESGCM(k).encrypt(iv,new+old,aad)
    parts=[raw[i:i+960000] for i in range(0,len(raw),960000)]
    ensure(len(parts)==21)
    return parts
