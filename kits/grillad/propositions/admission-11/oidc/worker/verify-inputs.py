"""Check committed source bytes against the two successful encrypted inputs."""
from pathlib import Path
from hashlib import sha256
import json
root = Path(__file__).resolve().parent
record = json.loads((root / 'evidence.json').read_bytes())
for run, suite in zip(record['runs'][-2:], ['test.mjs','ledger-test.mjs']):
    payload = {k:(root / (suite if k=='test.mjs' else k)).read_bytes().decode('utf-8') for k in record['order']}
    raw = json.dumps(payload, ensure_ascii=False, separators=(',', ':')).encode()
    actual = sha256(raw).hexdigest()
    if actual != run['bench']:
        raise SystemExit('bundle mismatch')
    print(run['run'], actual)
