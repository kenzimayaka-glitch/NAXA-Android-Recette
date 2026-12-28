"""Prepare REST bodies offline. Reads NO token, makes NO network call.
Run in the private checkout at the pinned commit. Do not feed API credentials.
"""
import argparse, base64, hashlib, json, re, uuid
from pathlib import Path

here = Path(__file__).resolve().parent
src = here.parent
pins = {
    "worker.mjs": "9ab0e11419b0ada206ac75b1790bda26d6d622dd0d900b1436bab5bd5d36b200",
    "policy.mjs": "4cd1d0ee8950adfb24b93cf8d5ad77cb3da8e58da1adaa7ec7b7e95cb641b1ca",
    "wrangler.json": "c56ca2566bcde0e9f9aa49ceebcfaaed30f2798c6103ccca92950b2834ad02cc",
    "schema.sql": "797c21ff1d9abdc65c1a2b5ebe0bdeef4ee95a447c3145bed02369b08e9b73be"
}
NAME = 'grillad-provenance-lab'


def require(ok):
    if not ok:
        raise SystemExit("Stopped: input, visibility, identity or binding mismatch")


def read_json(path):
    def unique(pairs):
        require(len({key for key, _ in pairs}) == len(pairs))
        return dict(pairs)
    return json.loads(Path(path).read_bytes(), object_pairs_hook=unique)


def checked_sources():
    raw = {name: (src / name).read_bytes() for name in pins}
    require(all(hashlib.sha256(data).hexdigest() == pins[name] for name, data in raw.items()))
    create = read_json(here / 'create-private.json')
    require(set(create) == {'name', 'subdomain', 'logpush', 'observability'})
    require(create['name'] == NAME and create['logpush'] is False)
    require(create['subdomain'].get('enabled') is False and create['subdomain'].get('previews_enabled') is False)
    require(create['observability'].get('enabled') is False)
    return raw


def api_result(path):
    response = read_json(path)
    require(response.get('success') is True and response.get('errors') == [])
    return response['result']


def private_worker(result, worker_id):
    require(result['name'] == NAME and result['id'] == worker_id)
    require(result['subdomain']['enabled'] is False and result['subdomain']['previews_enabled'] is False)
    require(result['observability']['enabled'] is False and result['logpush'] is False)


def nonzero_uuid(value):
    require(str(uuid.UUID(value)) == value and uuid.UUID(value).int != 0)


def payload(raw, db):
    nonzero_uuid(db)
    return dict(main_module='worker.mjs', compatibility_date='2025-10-01',
                bindings=[dict(type='d1',name='REGISTRY',id=db)],
                modules=[dict(name=n,content_type='application/javascript+module',
                         content_base64=base64.b64encode(raw[n]).decode('ascii'))
                         for n in ['worker.mjs', 'policy.mjs']])


def deploy(version, expected, version_id):
    nonzero_uuid(version_id)
    require(version['id'] == version_id)
    require(version['main_module'] == expected['main_module'] and
            version['compatibility_date'] == expected['compatibility_date'])
    require(len(version['bindings']) == 1)
    b = version['bindings'][0]
    require(b['name'] == 'REGISTRY' and b['type'] == 'd1')
    ids = {b[k] for k in ('id','database_id') if b.get(k)}
    require(ids == {expected['bindings'][0]['id']})
    require(len(version['modules']) == 2)
    expected_files = {x['name']:x['content_base64'] for x in expected['modules']}
    require({x['name']:x['content_base64'] for x in version['modules']} == expected_files)
    require(all(x['content_type']=='application/javascript+module' for x in version['modules']))
    return dict(strategy='percentage',versions=[dict(version_id=version_id,percentage=100)])


if __name__ == '__main__':
    p = argparse.ArgumentParser()
    p.add_argument('action', choices=['verify','version','deployment'])
    for name in ('state','worker','database','version','version_id'):
        p.add_argument('--'+name)
    a = p.parse_args()
    raw = checked_sources()
    if a.action == 'verify':
        print('Inputs verified. No deployment performed.')
    else:
        require(a.worker and re.fullmatch('[0-9a-f]{32}', a.worker))
        private_worker(api_result(a.state), a.worker)
        v = payload(raw, a.database)
        if a.action == 'deployment':
            v = deploy(api_result(a.version), v, a.version_id)
        print(json.dumps(v, separators=(',',':')))
