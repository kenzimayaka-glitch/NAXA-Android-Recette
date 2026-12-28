"""Offline validation only. No device, credentials, network or signing operations."""
import argparse
import hashlib
import json
import re
import subprocess
from pathlib import Path

CERT="294d42e850badb2e6c3bac77daafe6ff12ab4999d5e75eb9ee50b0e05e852ce7"
PACKAGE="cm.naxa.kultiva"
PIN=Path(__file__).with_name("candidate.json")
HEX=re.compile(r"[0-9a-f]{64}")

def require(value):
    if not value:
        raise ValueError("Contrôle de distribution refusé")

def provenance(meta):
    require(meta["package"]==PACKAGE and meta["certificate"]==CERT)
    require(meta["name"]=="0.2.4" and meta["code"]==8)
    require(meta["source"]=="5778879fbb9aa1cd0f09d97e4d1766e59b9f77f3" and meta["unsigned"]=="8efa90d0f62f94410a9114291c6756937efdf89dd008bc13907c70a002134328")
    require(meta["physical_activation"] is False)
    digest=meta.get("signed")
    require(isinstance(digest,str) and HEX.fullmatch(digest))
    require(digest not in (meta["unsigned"],"b63a13bdda39c2d35cbc88d39442ca4dfb9f2eec4172e599eee7c9dc351dea25","d9f855f763ed03bc97bbedecc56cb4f099be2bd9114d0289b0eed2ac1dbd1ab7"))
    require(type(meta["bytes"]) is int and 0<meta["bytes"]<=300000000)
    require(type(meta["jobly_run"]) is int and meta["jobly_run"]>0)

def inspect(meta,badge,proof):
    provenance(meta)
    attrs=dict(re.findall(r"([a-zA-Z]+)='([^']*)'",badge.splitlines()[0]))
    require(attrs.get("name")==PACKAGE and attrs.get("versionCode")==str(meta["code"]))
    require(attrs.get("versionName")==meta["name"])
    require("application-debuggable" not in badge and "application-testOnly" not in badge)
    require("sdkVersion:'24'" in badge and "targetSdkVersion:'36'" in badge)
    require(re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([0-9a-f]+)$",proof,re.M)==[CERT])
    require(re.search(r"^Verified using v[23] scheme .*: true$",proof,re.M))

def verify(path,base):
    meta=json.loads(PIN.read_text(encoding="utf-8"))
    provenance(meta)
    require(not path.is_symlink() and path.is_file() and path.suffix==".apk")
    path=path.resolve(strict=True)
    def digest():
        require(path.stat().st_size==meta["bytes"])
        require(hashlib.sha256(path.read_bytes()).hexdigest()==meta["signed"])
    def run(name,*args):
        tool=(base/name).resolve(strict=True)
        require(tool.parent==base.resolve(strict=True))
        return subprocess.run([str(tool),*args,str(path)],check=True,text=True,capture_output=True,timeout=90).stdout
    digest()
    proof=run("apksigner","verify","--verbose","--print-certs")
    inspect(meta,run("aapt","dump","badging"),proof)
    run("zipalign","-c","-P","16","4")
    digest()
    print("APK vérifié hors ligne",meta["signed"],meta["bytes"])

if __name__=="__main__":
    cli=argparse.ArgumentParser()
    cli.add_argument("apk",type=Path)
    cli.add_argument("build_tools",type=Path)
    parsed=cli.parse_args()
    verify(parsed.apk,parsed.build_tools)
