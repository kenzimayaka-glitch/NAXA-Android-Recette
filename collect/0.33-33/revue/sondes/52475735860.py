import sys,os,hashlib,zipfile,io,re,json,subprocess,pathlib,xml.etree.ElementTree as X
from cryptography.hazmat.primitives.asymmetric.x25519 import X25519PrivateKey,X25519PublicKey
from cryptography.hazmat.primitives.kdf.hkdf import HKDF
from cryptography.hazmat.primitives import hashes,serialization as s
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
P=pathlib.Path
target=P("app/build/outputs/apk/release")
apk,=target.glob("*.apk")
assert apk.name=="app-release-unsigned.apk"
payload=apk.read_bytes()
def sha(data):return hashlib.sha256(data).hexdigest()
def run(argv):
 r=subprocess.run(argv,capture_output=True,timeout=150)
 if r.returncode:
  print("Release rejected",argv[0].split("/")[-1],flush=True)
  for reason in ["manifest","laboratory","mismatch","signing status","inspection","payload","privileged","consent","package missing","test package"]:
   if reason in r.stderr.decode(errors="ignore"):print("Boundary",reason)
  raise SystemExit(1)
 return r.stdout
run(["python3","tests/check_distribution.py",str(apk),"--expect-unsigned"])
print("Unsigned checked",sha(payload),len(payload),flush=True)
config,=list(P("app/build/generated/source/buildConfig/release").rglob("BuildConfig.java"))
fields=re.findall(r'public static final String ((?:ORG|PILOT|NOTICE)_[A-Z_]+) = "";',config.read_text())
assert len(fields)==8
print("Unconfigured fields",len(fields))
sdk=P(os.environ["ANDROID_HOME"])
aapt=max([p for p in (sdk/"build-tools").glob("*/aapt") if re.fullmatch("[0-9]+[.][0-9]+[.][0-9]+",p.parent.name)],key=lambda x:tuple(map(int,x.parent.name.split("."))))
raw=run([str(aapt),"dump","xmltree",str(apk),"AndroidManifest.xml"])
with zipfile.ZipFile(apk) as archive:
 manifest=archive.read("AndroidManifest.xml")
 assert not any(n.endswith((".mp4",".mov",".mp3",".wav",".webm",".m4a")) or n.startswith("assets/runner") for n in archive.namelist())
 assert all(any(n.endswith("/collect_start_"+tag+".webp") for n in archive.namelist()) for tag in ("family","jour","nuit"))
 assert not any(b"127.0.0.1:54321" in archive.read(n) for n in archive.namelist() if n.endswith(".dex"))
meta=(target/"output-metadata.json").read_bytes()
record=json.loads(meta)
assert record["applicationId"]=="cm.naxa.collect" and record["variantName"]=="release"
assert record["elements"][0]["versionCode"]==33 and record["elements"][0]["versionName"]=="0.33"
rid=os.environ["GITHUB_RUN_ID"]
m={"applicationId":record["applicationId"],"versionCode":33,"versionName":"0.33","minSdk":26,"targetSdk":36,"source":"9001011be90eedae65e0feb31532b08b3703d987","tree":"ba80a97002eb41a2ac7a7d0999ea7fc46236fded","ci":os.environ["GITHUB_SHA"],"jobly":rid,"sha256":sha(payload),"length":len(payload),"manifestSha256":sha(manifest),"name":"Collect-0.33-33-unsigned.apk","unsigned":True,"officialProfileInjected":False,"inactive":True,"distributable":False,"parametersEmpty":sorted(fields)}
bundle=io.BytesIO()
with zipfile.ZipFile(bundle,"w",compression=zipfile.ZIP_DEFLATED,compresslevel=3) as output:
 for name,body in [(m["name"],payload),("manifest.json",json.dumps(m,sort_keys=True,indent=2).encode()),("AndroidManifest.xml",manifest),("aapt-xmltree.txt",raw),("output-metadata.json",meta)]:output.writestr(name,body)
key=X25519PrivateKey.generate()
pub=X25519PublicKey.from_public_bytes(bytes.fromhex("d5227419a5f2611c8cca8cc261a0e617c1236fafe7da92e687afef13e85b1869"))
aes=HKDF(algorithm=hashes.SHA256(),length=32,salt=None,info=b"collect-unsigned-review").derive(key.exchange(pub))
iv=os.urandom(12)
blob=key.public_key().public_bytes(s.Encoding.Raw,s.PublicFormat.Raw)+iv+AESGCM(aes).encrypt(iv,bundle.getvalue(),rid.encode())
(P(os.environ["RUNNER_TEMP"])/"collect-review.enc").write_bytes(blob)
print("Manifest checked",sha(manifest))
print("Envelope verified",sha(blob),len(blob))
