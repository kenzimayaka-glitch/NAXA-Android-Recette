"""Vigil 0.1.2 (3). Offline preflight only. No installation or device connection."""
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys

PRODUCT = "cm.naxa.naxasecurity"
CERT = "364970e2214382222f03dd71d32ecb86fdb104c836b31b35554edce9235a0f6c"

def require(ok, label):
    if not ok:
        raise SystemExit("REFUSED " + label)

def verify(meta, data, badging, proof):
    require(meta.get("state") == "signed-verified" and meta.get("joblyRun") and meta["joblyRun"] > 0, "NO_SIGNED_DELIVERY")
    require(meta.get("source") == "4860e2fad71e8beee112f91a4d8fa34ba2b255cb", "SOURCE")
    require(meta.get("bytes") == len(data) and meta.get("sha256") == hashlib.sha256(data).hexdigest(), "DIGEST")
    require(meta.get("certificate") == CERT and meta.get("versionCode") == 3 and meta.get("versionName") == "0.1.2", "METADATA")
    require("application-debuggable" not in badging and "application-testOnly" not in badging, "DEBUG")
    require(re.findall(r"(?m)^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'",badging)==[(PRODUCT,"3","0.1.2")], "PACKAGE")
    require("sdkVersion:'26'" in badging and "targetSdkVersion:'35'" in badging, "SDK")
    require(re.findall(r"(?im)^Signer #\d+ certificate SHA-256 digest: ([0-9a-f]+)\s*$",proof.lower(),flags=0)==[CERT], "SIGNER")
    require(re.search(r"(?m)^Verified using v2 scheme .*: true\s*$",proof), "V2")

def selftest():
    data=b"synthetic"
    good=dict(state="signed-verified",joblyRun=1,source="4860e2fad71e8beee112f91a4d8fa34ba2b255cb",bytes=len(data),
        sha256=hashlib.sha256(data).hexdigest(),certificate=CERT,versionCode=3,versionName="0.1.2")
    info="package: name='"+PRODUCT+"' versionCode='3' versionName='0.1.2'\nsdkVersion:'26'\ntargetSdkVersion:'35'"
    proof="Signer #1 certificate SHA-256 digest: "+CERT+"\nVerified using v2 scheme (APK Signature Scheme v2): true"
    verify(good,data,info,proof)
    cases=[(dict(good,state="awaiting-signature"),data,info,proof),(dict(good,source="x"),data,info,proof),
       (good,b"changed",info,proof),(good,data,info.replace("Code='3'","Code='2'"),proof),
       (good,data,info+"\napplication-debuggable",proof),(good,data,info,proof.replace(CERT,"0"*64)),
       (good,data,info,proof+"\n"+proof),(good,data,info,proof.replace("true","false")),
       (good,data,info.replace("sdkVersion:'26'","sdkVersion:'28'"),proof),(good,data,info.replace(PRODUCT,"other"),proof)]
    for case in cases:
        try:
            verify(*case)
        except SystemExit:
            continue
        raise SystemExit("SELFTEST_REFUSAL_MISSING")
    print("KIT_OK synthetic=1 refusals="+str(len(cases)))

if __name__=="__main__":
    if sys.argv[1:]==["--self-test"]:
        selftest()
    else:
        meta=json.loads(Path(__file__).with_name("receipt.json").read_text(encoding="utf-8"))
        require(meta.get("state")=="signed-verified","NO_SIGNED_DELIVERY")
        require(len(sys.argv)==3,"APK_AND_BUILD_TOOLS_REQUIRED")
        apk=Path(sys.argv[1]).resolve(strict=True)
        sdk=Path(sys.argv[2]).resolve(strict=True)
        exe="aapt.exe" if sys.platform=="win32" else "aapt"
        def run(args):
            proc=subprocess.run(args,capture_output=True,timeout=90,check=False)
            require(proc.returncode==0,"ANDROID_TOOLS")
            return proc.stdout.decode("utf8","replace")
        initial=apk.read_bytes()
        info=run([sdk/exe,"dump","badging",apk])
        proof=run(["java","-jar",sdk/"lib/apksigner.jar","verify","--verbose","--print-certs",apk])
        require(initial==apk.read_bytes(),"REPLACED")
        verify(meta,initial,info,proof)
        print("OFFLINE_CHECK_PASSED")
