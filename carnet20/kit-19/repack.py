"""Prepare the exact protected input in memory. No network, no logging of payloads."""
import hashlib, base64, json, re, subprocess, zipfile, zlib
from pathlib import Path

root = Path(__file__).resolve().parent
def digest(data):
    return hashlib.sha256(data).hexdigest()
def insist(ok):
    if not ok:
        raise ValueError("Source, release profile or historical input mismatch")

def pack(repo, official16):
    spec = json.loads((root / "pins.json").read_bytes())
    def git(*args):
        return subprocess.run(["git", "--no-replace-objects", "-C", str(repo), *args],
            capture_output=True, check=True).stdout
    target = spec["source"] + ":apps/android/naxa360"
    insist(git("rev-parse",target).decode().strip()==spec["tree"])
    entries={}
    for line in git("ls-tree","-rz",target).split(b"\0"):
        if not line:continue
        meta,path=line.split(b"\t",1)
        mode,kind,h=meta.split()
        insist(kind==b"blob" and mode in [b"100644",b"100755"])
        entries[path.decode()]=(int(mode[-3:],8),h.decode())
    order=(root / "order.txt").read_text().splitlines()
    insist(len(order)==len(set(order))==len(entries)==279 and set(order)==set(entries))
    rows=[]
    for path in order:
        mode,h=entries[path]
        raw=git("cat-file","blob",h)
        insist(hashlib.sha1(b"blob "+str(len(raw)).encode()+b"\0"+raw).hexdigest()==h)
        rows.append([path,mode,base64.b64encode(raw).decode()])
    insist(digest(Path(official16).read_bytes())==spec["official16"])
    with zipfile.ZipFile(official16) as z:
        dex=b"".join(z.read(n) for n in z.namelist() if n.endswith(".dex"))
    refs=set(re.findall(rb"\x14([a-z0-9]{20})\x00",dex))
    pubs=set(re.findall(rb"(sb_publishable_[A-Za-z0-9_-]+)\x00",dex))
    insist(len(refs)==len(pubs)==1)
    profile={"NAXA360_ORG_PROJECT":refs.pop().decode(),"NAXA360_ORG_PUBLIC":pubs.pop().decode()}
    payload=zlib.compress(json.dumps([rows,profile,{}],separators=(",",":")).encode(),9)
    insist(len(payload)==spec["inputSize"] and digest(payload)==spec["inputSha256"])
    return payload
