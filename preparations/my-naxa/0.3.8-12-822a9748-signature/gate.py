"""Offline read-only comparison. No signing, installation, publication or network.
Input is a private checkout (0.3.8-12-822a9748), plus optional signed and previous APK.
Only use the gate from its independently reviewed commit.
"""
import hashlib, io, json, re, subprocess, sys, zipfile
from pathlib import Path

def require(ok, stage):
    if not ok:
        raise SystemExit("STOP " + stage)

def digest(data):
    return hashlib.sha256(data).hexdigest()

def load_candidate(folder, plan):
    rows = plan["parts"]
    expected = ["payload/part%02d.bin" % i for i in range(22)]
    require([r["path"] for r in rows] == expected, "parts-order")
    require(not (folder/"payload").is_symlink(), "directory")
    names = [p.name for p in (folder/"payload").iterdir() if p.name != ".gitattributes"]
    require(sorted(names) == [Path(p).name for p in expected], "inventory")
    blocks = []
    for row in rows:
        p = folder / row["path"]
        require(p.is_file() and not p.is_symlink() and p.stat().st_size == row["size"], "part-size")
        data = p.read_bytes()
        obj = b"blob " + str(len(data)).encode() + bytes([0]) + data
        require(hashlib.sha1(obj).hexdigest() == row["sha"], "part-id")
        blocks.append(data)
    apk = b"".join(blocks)
    require(len(apk) == 10999351 == plan["bytes"], "size")
    require(digest(apk) == plan["sha256"] == "6fd5901d14faef830c8ef514abac498f12c237f05f917e7f37d002cd95bb59b6", "unsigned")
    return apk

def payload(data):
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        names = z.namelist()
        require(len(names) == len(set(names)) and z.testzip() is None, "zip")
        require(all(not n.startswith("/") and ".." not in n.split("/") for n in names), "zip-path")
        # Historical signing profile v2 only. No extra JAR files accepted.
        return {n: digest(z.read(n)) for n in names}

def verify(path, cert):
    p = subprocess.run(["apksigner","verify","--verbose","--print-certs",str(path)],
                       stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    require(p.returncode == 0, "signature")
    found = re.findall(r"^Signer #\d+ certificate SHA-256 digest: ([a-fA-F0-9]+)$", p.stdout, re.M)
    require([h.lower() for h in found] == [cert], "signer")
    require(re.search(r"^Verified using v2 scheme .*: true$",p.stdout,re.M), "v2")
    require(subprocess.run(["zipalign","-c","4",str(path)],capture_output=True).returncode == 0, "alignment")

def main():
    require(len(sys.argv) in (2,4), "usage: gate.py unsigned-folder [signed12.apk official11.apk]")
    plan = json.loads(Path(__file__).with_name("signing-plan.json").read_text())
    require(plan["state"] == "HOLD" and not plan["maySign"] and not plan["mayDistribute"], "scope")
    u = plan["candidate"]
    require(u["source"] == "822a974882206e15978826c429d381135eaf1305" and u["run"] == 52520362985, "source")
    require(u["versionCode"] == 12 and u["packageId"] == "cm.naxa.mynaxa.nativeqa", "app-id")
    require(json.loads(Path(sys.argv[1],"unsigned.json").read_text()) == u, "dossier")
    original = payload(load_candidate(Path(sys.argv[1]),u))
    require(original["AndroidManifest.xml"] == u["androidManifestSha256"], "manifest")
    print("INPUT_MATCH_ONLY")
    if len(sys.argv) == 4:
        current, previous = map(Path,sys.argv[2:])
        cert = u["requiredCertificateSha256"]
        require(cert == plan["prior"]["certificate_sha256"] == "efab8f4986bb36824b4f45679ef995bdf01aa7c618e0c0ba4e960213de9206d6", "pin")
        require(digest(previous.read_bytes()) == plan["prior"]["apk_sha256"], "baseline")
        verify(previous,cert)
        verify(current,cert)
        data = current.read_bytes()
        require(payload(data) == original, "contents")
        print("POSTSIGN_MATCH_ONLY", digest(data), len(data))
    print("HOLD: separate emulator evidence and owner release required")

if __name__ == "__main__":
    main()
