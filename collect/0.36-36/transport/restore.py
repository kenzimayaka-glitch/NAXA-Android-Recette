"""Reconstruct an isolated worktree on an authorized Jobly runner. No network, no signing."""
import base64, hashlib, json, os, subprocess, tempfile, zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
PREFIX="apps/android/naxa-collect/"
TREE="4b7b67191f1fc98ebaeb14d8b74098d0d5a6dd65"
ARCHIVE="a6fdcfc94841f63ecf2c3231a4afab5a772aa93083c75d2abe22a1f2998fdfb2"
DELTA="6b850027582084c3cee056976351df936b50a112831de8bfbc24d5e8eaddc33b"

def require(ok):
    if not ok: raise ValueError("CLOSED")
def blob(data):
    return hashlib.sha1(b"blob "+str(len(data)).encode()+bytes(1)+data).hexdigest()
def restore():
    require(os.getenv("GITHUB_REPOSITORY")=="kenzimayaka-glitch/NAXA")
    require(os.getenv("RUNNER_ENVIRONMENT")=="github-hosted" and os.getenv("GITHUB_REF")=="refs/heads/ci/naxa-collect-036-transport-1defba49")
    archive=HERE.parents[1]/"0.35-35/revue/Collect-0.35-35-sources.zip"
    require(hashlib.sha256(archive.read_bytes()).hexdigest()==ARCHIVE)
    delta=(HERE/"delta-source.json").read_bytes()
    require(hashlib.sha256(delta).hexdigest()==DELTA)
    with zipfile.ZipFile(archive) as z:
        base=json.loads(z.read("sources-review.json"))
    require(base["candidate"]=="3bf6ac6bc239b16e3ea9bcac0d0145edb697b03c")
    files=base["files"]
    files.update(json.loads(delta))
    index=json.loads((HERE/"android-index.json").read_bytes())
    require(len(files)==len(index)==378 and set(files)==set(index))
    dest=Path(os.environ["RUNNER_TEMP"])/"collect-transport-src"
    dest.mkdir(mode=0o700,exist_ok=False)
    for path,(mode,sha,v) in files.items():
        require(path.startswith(PREFIX) and index[path]==[mode,sha] and mode in ("100644","100755"))
        parts=path[len(PREFIX):].split("/")
        require(all(p not in (".","", "..", ".git") and chr(92) not in p for p in parts))
        p=dest.joinpath(*parts)
        if v is None:
            require(p.suffix in (".png",".webp") and len(sha)==40 and all(c in "0123456789abcdef" for c in sha))
            data=(HERE/"assets"/sha).read_bytes()
        else:
            data=v.encode()
            if blob(data)!=sha: data=base64.b64decode(v,validate=True)
        require(blob(data)==sha)
        p.parent.mkdir(parents=True,exist_ok=True)
        with p.open("xb") as out: out.write(data)
        p.chmod(int(mode[-3:],8))
    def git(*args):
        return subprocess.check_output(["git",*args],cwd=dest,stderr=subprocess.DEVNULL,
            env={"PATH":os.environ["PATH"],"HOME":str(dest),"GIT_CONFIG_NOSYSTEM":"1"}).decode().strip()
    git("init","-q")
    git("-c","core.autocrlf=false","add","-f","--",".")
    require(git("write-tree")==TREE)
if __name__=="__main__":
    try: restore()
    except Exception: raise SystemExit("CLOSED") from None
    print("SOURCE_TREE_MATCH",TREE)
