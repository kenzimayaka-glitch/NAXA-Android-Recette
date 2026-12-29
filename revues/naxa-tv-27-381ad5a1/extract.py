"""Unpack only TV inputs from this private Jobly kit. No provider configuration."""
from pathlib import Path
import os, base64, hashlib, json, zlib

def require(ok):
    if not ok: raise SystemExit("TV27 dossier non conforme")

require(os.getenv("GITHUB_REPOSITORY")=="kenzimayaka-glitch/NAXA-Android-Recette")
require(os.getenv("GITHUB_REF")=="refs/heads/work/naxa-tv")
require(os.getenv("RUNNER_ENVIRONMENT")=="github-hosted")
root=Path(__file__).resolve().parent
parts=sorted((root/"payload").glob("*.b64"))
require([p.name for p in parts]==[f"{i:02d}.b64" for i in range(5)])
blob=base64.b64decode("".join(p.read_text().strip() for p in parts),validate=True)
require(hashlib.sha256(blob).hexdigest()=="71fb350158fd21f67e65c10abc0df13c2d967625104bfe824b19f1b4d6f4490e")
record=json.loads(zlib.decompress(blob))
def git(data):
    return hashlib.sha1(b'blob %d\0'%len(data)+data).hexdigest()
require(git(record["inputs"].encode())=="d0a30a9e2f423a1caf0051e1453138c4095cfe1b")
require(git(record["manifest"].encode())=="059dce72d542ee54c0768878efb8c3f6ca5ef45e")
index=json.loads(record["manifest"])
require(index["revision"]=="381ad5a1d528cfd6f0ba4a3d6096a5edabbb892d")
files=record["files"]
require(len(index["files"])==len(files)==148)
require(set(files)=={x["path"] for x in index["files"]})
tv=Path("tv")
tv.mkdir()
for item in index["files"]:
    key=item["path"]
    require(key.startswith(("apps/naxa-tv/","docs/apps/naxa-tv/recensement/")))
    path=tv/key.removeprefix("apps/naxa-tv/")
    require(path.resolve().is_relative_to(tv.resolve()) and not path.exists())
    data=files[key]
    binary=key.startswith("docs/") or key.endswith((".png",".jpg",".webp"))
    b=base64.b64decode(data,validate=True) if binary else data.encode()
    require(git(b)==item["blob"])
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_bytes(b)
(tv/"tests/immersive26/inputs.json").write_text(record["inputs"])
print("TV27_INPUTS_OK",index["revision"],len(files))
