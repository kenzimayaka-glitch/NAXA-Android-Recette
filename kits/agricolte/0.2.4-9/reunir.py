#!/usr/bin/env python3
"""Vérifier et réunir les fragments de la recette privée Agricolte. Aucun accès réseau."""
import hashlib, json, pathlib, sys, zipfile, io

def assemble(spec, get):
    buf = io.BytesIO()
    for part in spec["parts"]:
        payload = get(part["path"])
        identity = hashlib.sha1(b"blob %d\0" % len(payload) + payload).hexdigest()
        if len(payload) != part["length"] or identity != part["sha"]:
            raise ValueError("Fragment inattendu " + part["path"])
        buf.write(payload)
    result = buf.getvalue()
    if len(result) != spec["sz"] or hashlib.sha256(result).hexdigest() != spec["d"]:
        raise ValueError("Empreinte globale incorrecte")
    with zipfile.ZipFile(io.BytesIO(result)) as archive:
        if archive.testzip():
            raise ValueError("Archive endommagée")
        names = set(archive.namelist())
        if spec["kind"] == "apk":
            if not {"AndroidManifest.xml", "classes.dex", "resources.arsc"} <= names:
                raise ValueError("Structure APK inattendue")
        else:
            for api in ("api26", "api35"):
                for file in ("navigation.mp4", "start-day.mp4", "start-night.mp4", "home.png", "doctor-menu.png"):
                    if api + "/" + file not in names:
                        raise ValueError("Preuve manquante")
            if sum(n.endswith(".jpg") for n in names) != 318 or sum("/start01/" in n and n.endswith(".png") for n in names) != 40:
                raise ValueError("Inventaire incomplet")
    return result

def main():
    root = pathlib.Path(__file__).resolve().parent
    specs = json.loads((root / "manifest.json").read_text("utf-8"))
    for item in specs:
        name = pathlib.Path(item["base"]).name
        data = assemble(item, lambda p: (root / "fragments" / pathlib.Path(p).name).read_bytes())
        out = root / name
        if not out.exists():
            with out.open("xb") as target:
                target.write(data)
        if hashlib.sha256(out.read_bytes()).hexdigest() != item["d"]:
            raise ValueError("Un fichier différent existe déjà " + name)
        print(name, len(data), item["d"])

if __name__ == "__main__":
    main()
