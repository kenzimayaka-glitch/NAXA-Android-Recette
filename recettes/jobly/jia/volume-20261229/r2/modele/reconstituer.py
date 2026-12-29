"""Reassemble the private binary without any network connection or extra dependency."""
import base64,zlib,hashlib
from pathlib import Path
root=Path(__file__).resolve().parent
raw=zlib.decompress(base64.b64decode(''.join((root/f'c01.glb.z.{i:02d}').read_text().strip() for i in range(8)),validate=True))
assert len(raw)==4587888
assert hashlib.sha256(raw).hexdigest()=='f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958'
with (root/'JIA-C01-etude.glb').open('xb') as f:
    f.write(raw)
