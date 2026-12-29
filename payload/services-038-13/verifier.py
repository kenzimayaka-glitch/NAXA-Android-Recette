from pathlib import Path
from hashlib import sha256
root = Path(__file__).resolve().parent
apk = b''.join((root / f'payload.{part:03d}').read_bytes() for part in range(44))
if len(apk) != 34152433 or sha256(apk).hexdigest() != 'b2587de51e3cd94f3c40cb0d0678ec6f302cd46be0d07c1cca3b4892ef039545':
    raise SystemExit('Copie incomplète ou altérée')
with (root / 'NAXA-Services-0.3.8-13.apk').open('xb') as target:
    target.write(apk)
print('OK', sha256(apk).hexdigest())
