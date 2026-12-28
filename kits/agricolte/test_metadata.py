"""Synthetic metadata only. Deliberately cannot issue or validate an actual APK."""
import json
from verify import inspect, provenance, PIN, CERT

p=json.loads(PIN.read_text(encoding="utf-8"))
def rejects(call):
    try: call()
    except ValueError:return
    raise AssertionError("Expected refusal")
rejects(lambda:provenance(p))
f=dict(p,signed="e"*64,jobly_run=1,bytes=99)
badge=f"""package: name='cm.naxa.kultiva' versionCode='{p["code"]}' versionName='{p["name"]}'
sdkVersion:'24'
targetSdkVersion:'36'
"""
proof=f"Verified using v2 scheme (APK Signature Scheme v2): true\nSigner #1 certificate SHA-256 digest: {CERT}\n"
inspect(f,badge,proof)
for k,v in (("physical_activation",True),("bytes",-1),("jobly_run",None),("signed",p["unsigned"]),("source","d"*40),("signed","d9f855f763ed03bc97bbedecc56cb4f099be2bd9114d0289b0eed2ac1dbd1ab7")):
    rejects(lambda:inspect(dict(f,**{k:v}),badge,proof))
for b in (badge+"application-testOnly",badge+"application-debuggable",badge.replace("kultiva","other"),badge.replace("versionCode='","versionCode='8"),badge.replace("sdkVersion:'24'","sdkVersion:'30'")):
    rejects(lambda:inspect(f,b,proof))
for cert in (proof.replace(CERT,"e"*64),proof+proof,proof.replace("true","false")):
    rejects(lambda:inspect(f,badge,cert))
print("AGRI_PRIVATE_KIT SYNTHETIC_METADATA 1 REJECTIONS 15")
