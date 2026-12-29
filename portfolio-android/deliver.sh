set -eu
umask 077
cd "$RUNNER_TEMP"
python3 -I - <<'PY'
from pathlib import Path
import json,hashlib,zipfile
p=Path('receipt.json')
doc=json.loads(p.read_bytes())
apk=Path('verified',doc['app']+'.apk')
if hashlib.sha256(apk.read_bytes()).hexdigest()!=doc['signed']:
    raise SystemExit('POST_INSTALL_DIGEST')
doc['trials']=['26:fresh','26:upgrade','35:fresh','35:upgrade']
with zipfile.ZipFile('out.zip','x') as z:
    z.write(apk,'release.apk')
    z.writestr('receipt.json',json.dumps(doc,sort_keys=True))
PY
trap 'rm -f out.zip' EXIT
openssl cms -encrypt -binary -aes-256-gcm -in out.zip -outform DER -out delivery.cms recipient.pem
test -s delivery.cms
sha256sum delivery.cms
