"""Collect APK inspection on the isolated Jobly runner. No signing material."""
import argparse, hashlib, os, pathlib, re, subprocess, zipfile

parser=argparse.ArgumentParser()
parser.add_argument("package",type=pathlib.Path)
parser.add_argument("--expect-unsigned",action="store_true")
parser.add_argument("--expected-sha256")
args=parser.parse_args()
apk=args.package
if not apk.is_file() or apk.is_symlink() or apk.suffix!=".apk":
    raise SystemExit("Collect package missing")
digest=hashlib.sha256(apk.read_bytes()).hexdigest()
if not args.expect_unsigned and digest!=args.expected_sha256:
    raise SystemExit("Collect signed digest mismatch")

sdk=pathlib.Path(os.environ["ANDROID_HOME"])
bins=max((x for x in (sdk/"build-tools").iterdir() if re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+",x.name)),
         key=lambda x:tuple(map(int,x.name.split("."))))
def tool(name,*arguments):
    result=subprocess.run([str(bins/name),*arguments,str(apk)],capture_output=True,timeout=120)
    if result.returncode:raise SystemExit("Collect inspection failed on "+name)
    return result.stdout.decode("utf-8",errors="replace")

tool("zipalign","-c","4")
info=tool("aapt","dump","badging")
if not re.search(r"package: name='cm\.naxa\.collect' versionCode='27' versionName='0\.27'",info):
    raise SystemExit("Collect version mismatch")
if not all(value in info for value in ["sdkVersion:'26'","targetSdkVersion:'36'","launchable-activity: name='cm.naxa.collect.MainActivity'"]):
    raise SystemExit("Collect SDK or launcher mismatch")
if "application-debuggable" in info or "application-testOnly" in info:
    raise SystemExit("Collect test package refused")
permissions=set(re.findall(r"uses-permission(?:-sdk-\d+)?: name='([^']+)'",info))
if "android.permission.INTERNET" not in permissions or any(p.startswith("android.permission.") and p.split(".")[-1] in {
    "SEND_SMS","RECEIVE_SMS","READ_SMS","ACCESS_COARSE_LOCATION","ACCESS_BACKGROUND_LOCATION","ACCESS_FINE_LOCATION","READ_CONTACTS","READ_CALL_LOG","RECORD_AUDIO"
} for p in permissions):raise SystemExit("Collect permission mismatch")
if not {"android.permission.POST_NOTIFICATIONS","android.permission.REQUEST_INSTALL_PACKAGES"} <= permissions:
    raise SystemExit("Collect Android consent path missing")
if "android.permission.INSTALL_PACKAGES" in permissions:
    raise SystemExit("Collect privileged installation forbidden")
with zipfile.ZipFile(apk) as package:
    names=package.namelist()
    if len(set(names))!=len(names) or package.testzip() or not all(k in names for k in ["AndroidManifest.xml","classes.dex","resources.arsc"]):
        raise SystemExit("Collect invalid archive")
    for item in names:
        path=pathlib.PurePosixPath(item)
        if path.is_absolute() or ".." in path.parts or path.name in ("fixture.json","runner.json","local.env","collect.key") or path.suffix.lower() in (".keystore",".p12",".jks",".pem",".sql",".kt"):
            raise SystemExit("Collect private payload refused")
if args.expect_unsigned:
    result=subprocess.run([str(bins/"apksigner"),"verify",str(apk)],capture_output=True,timeout=120)
    no_sig=re.search(rb"No (?:JAR )?signatures|Missing META-INF/MANIFEST.MF|No JAR entries",result.stderr+result.stdout,re.I)
    if result.returncode==0 or not no_sig or any(re.fullmatch(r"META-INF/[^/]+\.(RSA|DSA|EC|SF)",k,re.I) for k in names) or b"APK Sig Block 42" in apk.read_bytes():
        raise SystemExit("Collect unexpected signing status")
    print("Collect unsigned release inspected",digest,apk.stat().st_size)
else:
    certificates=tool("apksigner","verify","--verbose","--print-certs")
    signers=re.findall(r"Signer #[0-9]+ certificate SHA-256 digest: ([a-fA-F0-9]{64})",certificates)
    if len(signers)!=1 or signers[0].lower()!="edd24d6f2d638d471cfee2d303810985ee42581c2c7996307940a766850a1f9b":
        raise SystemExit("Collect certificate mismatch")
    if not re.search(r"Verified using v[23] scheme [^\n]*: true",certificates):
        raise SystemExit("Collect signature scheme refused")
    print("Collect signed package verified",digest,apk.stat().st_size)
