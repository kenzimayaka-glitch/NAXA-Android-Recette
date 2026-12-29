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
fields=re.findall(r'public static final String ((?:ORG|PILOT|NOTICE|JOIN)_[A-Z_]+) = "";',config.read_text())
assert len(fields)==10
assert "boolean FIRST_JOIN = true;" in config.read_text()
print("First join checked")
print("Unconfigured fields",len(fields))
sdk=P(os.environ["ANDROID_HOME"])
aapt=max([p for p in (sdk/"build-tools").glob("*/aapt") if re.fullmatch("[0-9]+[.][0-9]+[.][0-9]+",p.parent.name)],key=lambda x:tuple(map(int,x.parent.name.split("."))))
raw=run([str(aapt),"dump","xmltree",str(apk),"AndroidManifest.xml"])
with zipfile.ZipFile(apk) as archive:
 manifest=archive.read("AndroidManifest.xml")
 assert not any(n.endswith((".mp4",".mov",".mp3",".wav",".webm",".m4a")) or n.startswith("assets/runner") for n in archive.namelist())
 expected={"family":"6e2ff4460c6a2eafed53f1b12eda2470597f8149d5c626726c8727c7d6a8167c","jour":"eef83c2248fc9f3d4e0bff58a9b1db8d0ddcbcdd90096875b06611f11f01b24f","nuit":"887f927267295dd30e1044eab91507a591c73ef95371805c443b4a6ab8312657"}
 resources=run([str(aapt),"dump","resources",str(apk)]).decode("utf8",errors="replace")
 for tag in expected:assert "drawable/collect_start_"+tag in resources
 binary_tags={sha(archive.read(n)) for n in archive.namelist() if n.startswith("res/") and archive.getinfo(n).file_size in (400314,12320,13244)}
 assert set(expected.values())<=binary_tags
 print("Start resources verified",len(expected))
 assert not any(b"127.0.0.1:54321" in archive.read(n) for n in archive.namelist() if n.endswith(".dex"))
meta=(target/"output-metadata.json").read_bytes()
record=json.loads(meta)
assert record["applicationId"]=="cm.naxa.collect" and record["variantName"]=="release"
assert record["elements"][0]["versionCode"]==34 and record["elements"][0]["versionName"]=="0.34"
rid=os.environ["GITHUB_RUN_ID"]
m={"launchAssets":expected,"applicationId":record["applicationId"],"versionCode":34,"versionName":"0.34","minSdk":26,"targetSdk":36,"source":"08f718f4d85093141798f268440ba2ef03475b91","tree":"dc6759aca8499be87c2fdd2dbb26441904c750ed","ci":os.environ["GITHUB_SHA"],"jobly":rid,"sha256":sha(payload),"length":len(payload),"manifestSha256":sha(manifest),"name":"Collect-0.34-34-unsigned.apk","firstJoin":True,"unsigned":True,"officialProfileInjected":False,"inactive":True,"distributable":False,"parametersEmpty":sorted(fields)}
bundle=io.BytesIO()
with zipfile.ZipFile(bundle,"w",compression=zipfile.ZIP_DEFLATED,compresslevel=3) as output:
 for name,body in [(m["name"],payload),("manifest.json",json.dumps(m,sort_keys=True,indent=2).encode()),("AndroidManifest.xml",manifest),("aapt-xmltree.txt",raw),("output-metadata.json",meta)]:output.writestr(name,body)
key=X25519PrivateKey.generate()
pub=X25519PublicKey.from_public_bytes(bytes.fromhex("89cca717815775e8d301fa510d45208acefb515a0471d190b88b74626a3ccc10"))
aes=HKDF(algorithm=hashes.SHA256(),length=32,salt=None,info=b"collect-unsigned-review").derive(key.exchange(pub))
iv=os.urandom(12)
blob=key.public_key().public_bytes(s.Encoding.Raw,s.PublicFormat.Raw)+iv+AESGCM(aes).encrypt(iv,bundle.getvalue(),rid.encode())
(P(os.environ["RUNNER_TEMP"])/"collect-review.enc").write_bytes(blob)
print("Manifest checked",sha(manifest))
print("Envelope verified",sha(blob),len(blob))
