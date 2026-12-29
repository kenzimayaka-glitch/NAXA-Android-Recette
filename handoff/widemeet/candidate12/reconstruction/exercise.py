from export import export, SOURCE, HERE
import json, hashlib, tempfile
from pathlib import Path

with tempfile.TemporaryDirectory() as td:
    root=Path(td)
    src=Path.cwd()
    data=json.loads((HERE.parent/"manifest.json").read_text())["production"]
    dst=root/"verified"
    count=export(src,dst)
    actual={str(p.relative_to(dst)):p for p in dst.rglob("*") if p.is_file()}
    assert count==92 and actual.keys()==data.keys()
    for name,p in actual.items():
        assert p.read_bytes()==(src/name).read_bytes()
    print("WM_EXPORT_POSITIVE", SOURCE, count)
    def reject(source,err):
        try:
            export(source,root/"incomplete")
        except err:
            assert not (root/"incomplete").exists()
            return
        raise RuntimeError("unexpected acceptance")
    file=dst/sorted(data)[-1]
    body=file.read_bytes()
    file.write_bytes(body+b"x")
    reject(dst,ValueError)
    file.unlink()
    reject(dst,FileNotFoundError)
    file.symlink_to(src/file.relative_to(dst))
    reject(dst,ValueError)
    assert list(root.iterdir())==[dst]
    print("WM_EXPORT_REJECT altered missing symlink")
    print("WM_EXPORT_CLEAN 3")
