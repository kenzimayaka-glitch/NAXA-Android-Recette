#!/bin/bash
set -euo pipefail
umask 077
[[ "$GITHUB_REPOSITORY" = kenzimayaka-glitch/NAXA && "$GITHUB_ACTIONS" = true && "$RUNNER_ENVIRONMENT" = github-hosted ]]
lab=scripts/widemeet/host/lab
d="$RUNNER_TEMP"
if [[ "${1:-}" = db ]];then
  [[ "$PGHOST" == localhost || "$PGHOST" == /tmp/* || "$PGHOST" == /var/run/postgresql ]]
  createdb wm_disposable
  export PGDATABASE=wm_disposable
  timeout 155 node --experimental-strip-types "$lab/meeting-captions.mjs"
  exit
fi
trap 'docker rm -f wm-av >/dev/null 2>&1 || true; if [[ -f "$d/nginx.pid" ]];then kill "$(cat "$d/nginx.pid")" || true;fi; rm -rf "$d"/model "$d"/rtc "$d"/EG_SYNTHETIC01 "$d"/speech-* "$d/privkey.pem" "$d/sql.out"' EXIT
echo WM_DEPS
npm install --ignore-scripts --no-audit --no-fund ws@8.18.3 livekit-server-sdk@2.13.3 pg@8.16.3
python3 -m venv "$d/rtc"
source "$d/rtc/bin/activate"
sudo apt-get update -qq
sudo apt-get install -qq -y espeak-ng ffmpeg
pip install -r scripts/widemeet/asr-requirements.txt livekit==1.0.17
export HF_HUB_OFFLINE=1 TRANSFORMERS_OFFLINE=1
export PY="$d/rtc/bin/python" MODEL="$d/model"
mkdir "$MODEL"
for file in config.json model.bin tokenizer.json vocabulary.txt; do
 curl --retry 2 -fsSL "https://huggingface.co/Systran/faster-whisper-tiny/resolve/d90ca5fe260221311c53c58e660288d3deb8d356/$file" -o "$MODEL/$file"
done
espeak-ng -v fr -s 145 -w "$d/speech-source.wav" 'Bonjour. Nous parlons du projet. La réunion commence maintenant. Merci de votre participation à cette réunion.'
ffmpeg -v error -i "$d/speech-source.wav" -ar 48000 -ac 1 -f s16le "$d/speech-fixture.pcm"

echo WM_RELAY
node "$lab/voice.mjs" prepare
docker run --name wm-av --network host -d -v "$d/speech-lab.yaml:/etc/livekit.yaml:ro" livekit/livekit-server:v1.8.4 --config /etc/livekit.yaml
for n in {1..30};do curl -sf http://127.0.0.1:7880/ && break || sleep 1;done
curl -sf http://127.0.0.1:7880/ >/dev/null
echo WM_TLS
openssl req -x509 -newkey rsa:2048 -nodes -days 1 -keyout "$d/speech-root.key" -out "$d/speech-root.pem" -subj '/CN=Ephemeral WM CA' -addext 'basicConstraints=critical,CA:TRUE' -addext 'keyUsage=critical,keyCertSign,cRLSign'
openssl req -new -newkey rsa:2048 -nodes -keyout "$d/privkey.pem" -out "$d/speech.csr" -subj '/CN=127.0.0.1'
printf '%s\n' 'subjectAltName=IP:127.0.0.1,DNS:localhost' 'basicConstraints=critical,CA:FALSE' 'extendedKeyUsage=serverAuth' > "$d/speech-cert.conf"
openssl x509 -req -in "$d/speech.csr" -CA "$d/speech-root.pem" -CAkey "$d/speech-root.key" -days 1 -out "$d/fullchain.pem" -extfile "$d/speech-cert.conf"
rm "$d/speech-root.key"
export SSL_CERT_FILE="$d/speech-root.pem" NODE_EXTRA_CA_CERTS="$d/speech-root.pem"
python - <<'PY'
import os,pathlib
d=pathlib.Path(os.environ["RUNNER_TEMP"])
template=pathlib.Path("scripts/widemeet/host/prepare.py").read_text().split("signal.conf').write_text(f\"\"\"")[1].split('"""')[0]
config=template.format(host='127.0.0.1').replace('listen 443','listen 127.0.0.1:8443').replace('/etc/widemeet',str(d))
(d/'nginx.conf').write_text('pid '+str(d)+'/nginx.pid; error_log /dev/null; events {} http { '+config+' }')
PY
if ! command -v nginx >/dev/null;then
  (cd "$d";apt-get download nginx || (sudo apt-get update -qq && apt-get download nginx);dpkg-deb -x nginx*.deb bin)
  export PATH="$d/bin/usr/sbin:$PATH"
fi
nginx -p "$d" -c "$d/nginx.conf" -e /dev/null
[[ "$(curl --cacert "$SSL_CERT_FILE" -s -o /dev/null -w '%{http_code}' https://127.0.0.1:8443/)" = 404 ]]
echo WM_TLS_READY
pg_virtualenv bash "$0" db
