#!/usr/bin/env python3
"""Offline preparation only. No deployment, signing, networking, identity data or key material."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile

def require(value, label):
    if not value:
        raise SystemExit("Refus de préparation — " + label)

def run(*argv):
    env = dict(os.environ, GIT_NO_LAZY_FETCH="1", GIT_NO_REPLACE_OBJECTS="1", GIT_TERMINAL_PROMPT="0")
    proc = subprocess.run(argv, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE,
                          stderr=subprocess.PIPE, env=env, check=False)
    require(proc.returncode == 0, "lecture ou vérification locale impossible")
    return proc.stdout

def render(text, marker, replacement):
    require(text.count(marker) == 1, "ancre modifiée")
    return text.replace(marker, replacement)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", type=Path, required=True)
    ap.add_argument("--apk", type=Path)
    ap.add_argument("--sha256", help="Empreinte indépendante de la pièce officielle signée")
    ap.add_argument("--out", type=Path)
    ap.add_argument("--apksigner", default="apksigner")
    ap.add_argument("--aapt", default="aapt")
    args = ap.parse_args()
    lock = json.loads(Path(__file__).with_name("lock.json").read_text("utf8"))
    revision = lock["source"]
    require(re.fullmatch(r"[0-9a-f]{40}",revision), "source")
    templates = {}
    for path, blob in lock["files"].items():
        obj = revision + ":" + path
        data = run("git", "-C", args.repo, "cat-file", "blob", obj)
        require(hashlib.sha1(b"blob "+str(len(data)).encode()+b"\0"+data).hexdigest()==blob,
                "source modifiée")
        templates[Path(path).name] = data.decode("utf-8")
    print("Sources de déploiement vérifiées",revision,len(templates))
    if args.apk is None:
        require(args.sha256 is None and args.out is None,"APK manquant")
        return
    require(args.out and not args.out.exists() and args.sha256 and
            re.fullmatch(r"[0-9a-f]{64}",args.sha256) and len(set(args.sha256)) > 1,"lot ou empreinte")
    require(not args.apk.is_symlink() and args.apk.is_file(), "fichier")
    def checksum():
        return hashlib.sha256(args.apk.read_bytes()).hexdigest()
    require(checksum()==args.sha256,"SHA-256 différent")
    signature = run(args.apksigner, "verify", "--verbose", "--print-certs", "--min-sdk-version",
                    "26", args.apk).decode("utf8")
    certs = re.findall(r"(?m)^Signer #\d+ certificate SHA-256 digest:\s*([0-9a-fA-F]{64})\s*$",signature)
    require([v.lower() for v in certs]==[lock["certificate_sha256"]] and
            re.search(r"(?m)^Number of signers: 1\s*$",signature), "signataire")
    require(re.search(r"(?m)^Verified using v2 scheme .*: true\s*$",signature), "signature Android 8")
    info = run(args.aapt,"dump","badging",args.apk).decode("utf8")
    require(re.search(r"(?m)^package: name='cm\.naxa\.kiosko' versionCode='20' versionName='0\.1\.19'(?: |$)",info),
            "package ou version")
    require("application-debuggable" not in info and "application-testOnly" not in info
            and "sdkVersion:'26'" in info and "targetSdkVersion:'35'" in info,"profil Android")
    require(checksum()==args.sha256,"APK remplacé")
    outputs={}
    for name, text in templates.items():
        if name=="release-gate.mjs":
            text=render(text,"const release20Digest = null;","const release20Digest = '"+args.sha256+"';")
        if name in {"admission20.sql.in","contain20.sql.in"}:
            text=render(text,"__VERIFIED_SIGNED_APK20_SHA256__",args.sha256)
        outputs[name.removesuffix(".in")]=text.encode("utf8")
    report={"source":revision,"apk_sha256":args.sha256,"bytes":args.apk.stat().st_size,
            "certificate_sha256":certs[0].lower(),"versionCode":20,"versionName":"0.1.19",
            "activated":False,"sha256":{p:hashlib.sha256(b).hexdigest() for p,b in outputs.items()}}
    os.umask(0o077)
    with tempfile.TemporaryDirectory(dir=args.out.parent) as private:
        draft=Path(private)/"review"
        draft.mkdir(mode=0o700)
        for name,data in outputs.items():
            (draft/name).write_bytes(data)
        (draft/"report.json").write_text(json.dumps(report,indent=2)+"\n",encoding="utf8")
        require(not args.out.exists(),"répertoire déjà présent")
        draft.rename(args.out)
    print("Dossier local préparé pour revue. Aucune activation.")

if __name__=="__main__":
    main()
