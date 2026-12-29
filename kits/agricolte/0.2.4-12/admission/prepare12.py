"""Offline review only. Produces inert bytes in memory. No network, signing or Git writes."""
from pathlib import Path
import io, zipfile, base64, hashlib, json, subprocess, sys, zlib

SOURCE = "7a528ccd72aa4ebfc3adddf034cd8bbbcc02bec7"
OLD = "2fb7ac794561a564264c2f4780ab648d208abf167dbe4510b62780cd588d2827"
PACK = "ea7116676d808bf025bf8bbb758e732968c87e1c28e87593194b8da1bd1d96b8"
PIN = "5a5312dc9794ed80fef6d7aa93f119b3f1bf7a0f34926ff5f1993442ba35b6f1"
MANIFEST = "5b0347b77db30d9e5bfbbd2c8f130232e85467a565c8da5f154c7302e6fc255a"
UNSIGNED = "c5968b6f531bd51ed107454e256ecde6a3d412714018fef547fffd8210c706e6"
CERT = "294d42e850badb2e6c3bac77daafe6ff12ab4999d5e75eb9ee50b0e05e852ce7"
ROOT = "apps/android/kultiva/"
def sha(data):
    return hashlib.sha256(data).hexdigest()

def need(ok):
    if not ok:
        raise ValueError("Input not admitted")

def encode(x):
    return json.dumps(x,separators=(",",":")).encode()

def verify_tree(repository):
    def git(*args):
        return subprocess.check_output(["git","--no-replace-objects",*args],cwd=repository)
    tree=git("ls-tree","-rz",SOURCE,"--",ROOT).rstrip(b"\0")
    entries={}
    for row in tree.split(b"\0"):
        info,name=row.decode().split("\t",1)
        if name==ROOT+"README.md":continue
        mode,kind,digest=info.split()
        need((mode,kind)==("100644","blob") and name.startswith(ROOT))
        entries[name]=digest
    entries=dict(sorted(entries.items()))
    need(len(entries)==334 and sha(encode(entries))==MANIFEST)
    result=dict(ref=SOURCE,manifest={},files={})
    for name,digest in entries.items():
        data=git("cat-file","blob",digest)
        need(hashlib.sha1(b"blob %d\0"%len(data)+data).hexdigest()==digest)
        result["manifest"][name]=["100644",digest,len(data)]
        result["files"][name]=base64.b64encode(data).decode()
    packed=zlib.compress(encode(result),9)
    need(len(packed)==1253324 and sha(packed)==PACK)
    return packed

def prepare(repository,unsigned_apk):
    obj=json.loads(zlib.decompress(verify_tree(repository)))
    raw=Path(unsigned_apk).read_bytes()
    need(hashlib.sha256(raw).hexdigest()=="31d6c3ec65c9884bc91d603f4ef73467fa74926764a848f1d89f08f98801b83a")
    assets={"assets/agricolte_hero.jpg":"d9582448ee1909fb85ddd0f67edf7351662334656081d3041f19125fffa21234","assets/field-fonts/inter-OFL.txt":"5b9321a4298cfeb6b34354164a1c3afc3db114569984c502b9b35d988fd58c57","assets/field-fonts/inter.ttf":"29160a80ff49ddcab2c97711247e08b1fab27a484a329ce8b813d820dc559031","assets/field-fonts/plus-jakarta-sans-OFL.txt":"995c7199cab65954f545996326755daee7b63cc6b42b06c13da1f9502ab08a99","assets/field-fonts/plus-jakarta-sans.ttf":"89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8"}
    with zipfile.ZipFile(io.BytesIO(raw)) as apk:
        for name,digest in assets.items():
            data=apk.read(name)
            need(hashlib.sha256(data).hexdigest()==digest)
            path="apps/android/kultiva/src/main/"+name
            need(path not in obj["files"])
            obj["manifest"][path]=["100644",hashlib.sha1(b'blob %d\0'%len(data)+data).hexdigest(),len(data)]
            obj["files"][path]=base64.b64encode(data).decode()
    data=zlib.compress(json.dumps(obj,separators=(",",":")).encode(),9)
    need(hashlib.sha256(data).hexdigest()==PIN)
    return data

def render(previous):
    need(len(previous)==63697 and sha(previous)==OLD)
    w=previous.decode()
    for old,new,count in [
      ("5778879fbb9aa1cd0f09d97e4d1766e59b9f77f3",SOURCE,1),
      ("c5bc57d76de4a23c815ca9b2075f0284c269d863f30eb6e4fecbf15c7e6cfbe6",PIN,1),
      ("len(pkg['manifest'])==321","len(pkg['manifest'])==339",1),
      ("versionCode='8'","versionCode='12'",3),
      ('"code",8)','"code",12)',1),
      ("apk.stat().st_size==16851228","apk.stat().st_size==19019446",1),
      ("8efa90d0f62f94410a9114291c6756937efdf89dd008bc13907c70a002134328",UNSIGNED,2),
    ]:
        need(w.count(old)==count)
        w=w.replace(old,new)
    previous_assets="      - name: Incorporer la photographie historique et contrôler son empreinte\n        run: |\n          bash apps/android/kultiva/prepare-hero.sh\n          bash apps/android/kultiva/prepare-fonts.sh\n"
    need(w.count(previous_assets)==1)
    w=w.replace(previous_assets,"      - name: Vérifier les cinq ressources originales du kit privé\n        run: |\n          set -eu\n          echo \"d9582448ee1909fb85ddd0f67edf7351662334656081d3041f19125fffa21234  apps/android/kultiva/src/main/assets/agricolte_hero.jpg\" | sha256sum -c -\n          echo \"5b9321a4298cfeb6b34354164a1c3afc3db114569984c502b9b35d988fd58c57  apps/android/kultiva/src/main/assets/field-fonts/inter-OFL.txt\" | sha256sum -c -\n          echo \"29160a80ff49ddcab2c97711247e08b1fab27a484a329ce8b813d820dc559031  apps/android/kultiva/src/main/assets/field-fonts/inter.ttf\" | sha256sum -c -\n          echo \"995c7199cab65954f545996326755daee7b63cc6b42b06c13da1f9502ab08a99  apps/android/kultiva/src/main/assets/field-fonts/plus-jakarta-sans-OFL.txt\" | sha256sum -c -\n          echo \"89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8  apps/android/kultiva/src/main/assets/field-fonts/plus-jakarta-sans.ttf\" | sha256sum -c -\n")
    for guard in ("github.actor == github.repository_owner","github.run_attempt == 1",
                  "inputs.approved_sha == github.sha","environment: production"):
        need(w.count(guard)==3)
    need(CERT in w and w.count("cmp -s before after")==2)
    need(w.count("device install --no-streaming -r")==2)
    need(w.count("for old in v5 v6; do")==4 and w.count('upgrade_one "$input/../previous/$old.apk"')==2)
    return w.encode()

if __name__=="__main__":
    model,repository,old_kit,draft=sys.argv[1:]
    candidate=render(Path(model).read_bytes())
    package=prepare(repository,old_kit)
    need(Path(draft).suffix==".in")
    with open(draft,"xb") as stream:
        stream.write(candidate)
    print("INACTIVE",len(candidate),sha(candidate),len(package),sha(package))
