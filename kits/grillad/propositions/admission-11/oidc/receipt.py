"""Single ephemeral receipt key, no Android material, no inputs from a checkout."""
import sys,os
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey
from cryptography.hazmat.primitives.serialization import Encoding,PublicFormat
if set(os.environ)-{'PATH','LC_CTYPE'}: sys.exit(2)
key=Ed25519PrivateKey.generate()
print(key.public_key().public_bytes(Encoding.Raw,PublicFormat.Raw).hex(),flush=True)
d=bytes.fromhex(sys.stdin.readline(66).strip())
if len(d)!=32: sys.exit(3)
print(key.sign(b'GrillaD:no-release:lab-receipt:v1\0'+d).hex())
