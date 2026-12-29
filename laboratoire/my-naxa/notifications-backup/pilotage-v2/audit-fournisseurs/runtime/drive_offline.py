"""Restauration simulée du pointeur d'une version dans l'espace d'origine.
Aucun contenu utilisateur. Aucun appel OAuth, chiffrement, déchiffrement ou fichier Drive.
Le résultat du lecteur de format et du contrôle cryptographique est une entrée fictive.
"""
import hashlib, json, pathlib, sys, types
from dataclasses import replace
from unittest.mock import patch

parts = json.load(sys.stdin)
assert set(parts) == {"registre.json", "preflight.py"}
def block(event, args):
    if event.startswith(("socket.", "subprocess.", "os.system", "os.exec", "os.spawn")):
        raise RuntimeError("external access disabled")
sys.addaudithook(block)
def read_registry(path, encoding=None, errors=None):
    assert str(path) == "/offline/registre.json" and encoding == "utf-8" and errors is None
    return parts["registre.json"]

m = types.ModuleType("preflight")
m.__file__="/offline/preflight.py"
sys.modules["preflight"]=m
exec(compile(parts["preflight.py"], m.__file__, "exec"), m.__dict__)
def run_cases():
    apps={k for k,v in m.load_metadata().items() if v["drive"]}
    assert apps == {"Kiosko","GrillaD","Loyable","NAXA+"}
    evidence=[]
    for app in sorted(apps):
        # Le faux port local fournit seulement des références historiques.
        old=m.ArchiveBinding(app, "org","site","owner","profile","google-user",
              app+"-oauth",1,app+"-legacy-folder",app+"-archive","v1",app+"-domain")
        newer=replace(old,version="v2")
        ledger={old:"fixture-v1-"+app, newer:"fixture-v2-"+app}
        original=ledger.copy()
        # Réinstallation. Nouvelle décision de consentement locale et même propriétaire.
        approved=replace(old,consent_generation=2)
        permitted=dict(scopes=frozenset({m.DRIVE}), consent=True, owner_authorized=True,
                       format_verified=True,authenticated_encryption=True)
        target=[]
        def stage(latest, confirmed=True, **kwargs):
            limits={**permitted,**kwargs}
            assert m.drive_review(approved,latest,operation="restore",confirmed=confirmed,**limits)=="review_only"
            target.append(ledger[old])
        assert m.drive_review(approved,approved,operation="preview",**permitted)=="review_only"
        denied=0
        for changed,options in [
            (old,{}), (replace(approved,google_account="other"),{}),
            (replace(approved,oauth_client="foreign-client"),{}),
            (replace(approved,folder="appDataFolder"),{}),
            (replace(approved,site="other-site"),{}), (replace(approved,version="v2"),{}),
            (replace(approved,app=next(x for x in sorted(apps) if x!=app)),{}),
            (approved,{"scopes":frozenset({"https://www.googleapis.com/auth/drive.appdata"})}),
            (approved,{"consent":False}), (approved,{"confirmed":False}),
            (approved,{"authenticated_encryption":False})]:
            try:
                stage(changed,**options)
            except m.Closed:
                denied+=1
            else:
                raise AssertionError("fail closed")
        assert not target
        stage(replace(approved))
        assert target==[original[old]] and ledger==original and len(ledger)==2
        evidence.append(dict(app=app,selected="v1",previous_versions_unchanged=True,
                             local_pointer_copies=len(target),refusals=denied))
    return evidence

with patch.object(pathlib.Path,"read_text",read_registry):
    records=run_cases()
print(json.dumps(dict(python=sys.version.split()[0],sources={k:hashlib.sha256(v.encode()).hexdigest()
        for k,v in parts.items()},cases=records,oauth=False,drive_writes=0,provider="simulated reference ledger",
        native_reader_executed=False,cryptographic_verification_executed=False), ensure_ascii=False))
