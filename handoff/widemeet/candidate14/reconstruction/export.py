"""Controlled export for the private WideMeet code 14 build. No Gradle, network or signing."""
import argparse, hashlib, json, os, shutil, subprocess, tempfile
from pathlib import Path

SOURCE = '5b8e79305128f7db7ecd2bcd423f9f080fc756f7'
MANIFEST = '11c9323784e2b546dc430de3300cd8e677ea08150f23d613f807e188e9ae0941'
HERE = Path(__file__).resolve().parent
def require(ok):
    if not ok:
        raise ValueError("inventory mismatch")

def export(origin, output, git=False):
    raw = (HERE.parent / "manifest.json").read_bytes()
    require(hashlib.sha256(raw).hexdigest() == MANIFEST)
    data = json.loads(raw)
    files = data["production"]
    require(data["source"] == SOURCE and len(files) == 92 and not output.exists() and not output.is_symlink())
    def read(*args):
        return subprocess.check_output(["git", "--no-replace-objects", "-C", str(origin), *args],
            stderr=subprocess.DEVNULL, env={**os.environ, "GIT_NO_LAZY_FETCH":"1", "GIT_TERMINAL_PROMPT":"0", "GIT_ALLOW_PROTOCOL":""})
    if git:
        require(read("rev-parse", "--verify", SOURCE + "^{commit}").decode().strip() == SOURCE)
    origin = origin.resolve(strict=True)
    tmp = Path(tempfile.mkdtemp(dir=output.parent))
    try:
        for rel, expected in sorted(files.items()):
            require(rel.startswith(("apps/android/widemeet/", "packages/core-android/")))
            require(".." not in Path(rel).parts and not set(Path(rel).parts).intersection(["androidTest","test","debug","build"]))
            if git:
                require(read("ls-tree", SOURCE, "--", rel).split()[:3] == [b"100644", b"blob", expected.encode()])
                body = read("cat-file", "blob", expected)
            else:
                path = origin / rel
                require(path.resolve(strict=True) == path and path.is_file())
                body = path.read_bytes()
            require(hashlib.sha1(b"blob %d\0" % len(body) + body).hexdigest() == expected)
            target = tmp / rel
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(body)
        require(not output.exists() and not output.is_symlink())
        tmp.rename(output)
    finally:
        if tmp.exists():
            shutil.rmtree(tmp)
    return len(files)

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("origin", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--git", action="store_true")
    args = parser.parse_args()
    print("WM_VERIFIED_EXPORT", SOURCE, export(args.origin, args.output, args.git))
