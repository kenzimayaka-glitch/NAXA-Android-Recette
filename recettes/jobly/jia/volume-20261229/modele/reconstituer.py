"""Reassemble the private binary without any network connection or extra dependency."""
import base64,zlib,hashlib
from pathlib import Path
root=Path(__file__).resolve().parent
raw=zlib.decompress(base64.b64decode(''.join((root/f'c01.glb.z.{i:02d}').read_text().strip() for i in range(8)),validate=True))
assert len(raw)==7509408
assert hashlib.sha256(raw).hexdigest()=='8e28e5f4a7b37eeaf9e141773fb1e0316539465ae1ca3e5cbff5e7d60b2b3aad'
with (root/'JIA-C01-etude.glb').open('xb') as f:
    f.write(raw)
