"""Restituer seulement le paquet de contrôle, sans installation ni opération réseau."""
from pathlib import Path
import hashlib
import json

root = Path(__file__).resolve().parent
m = json.loads((root / "releve.json").read_text(encoding="utf-8"))
dest = root / "NAXA-Logistics-0.41-41-qa-unsigned.apk"
def check(data, item):
    if len(data) != item["size"] or hashlib.sha256(data).hexdigest() != item["sha256"]:
        raise ValueError("Intégrité du lot non confirmée")

if m["name"] != dest.name or m["sha256"] != "d29aac0cf633d6a856574fa4cb3bf9822e78df79b77166790ac95204fe9ff2dc":
    raise ValueError("Référence inattendue")
chunks = []
for index, record in enumerate(m["parts"], 1):
    chunk = (root / f"paquet.{index:03d}").read_bytes()
    check(chunk, record)
    chunks.append(chunk)
data = b"".join(chunks)
check(data, m)
if not dest.exists():
    with dest.open("xb") as out:
        out.write(data)
check(dest.read_bytes(), m)
print(dest.name, m["size"], m["sha256"])
