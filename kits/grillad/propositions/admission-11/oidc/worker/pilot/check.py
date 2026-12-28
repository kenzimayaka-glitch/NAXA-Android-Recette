"""Offline negative controls. Run only on a temporary tree, with no credentials."""
import copy, json, sqlite3, subprocess, sys, tempfile, uuid
from pathlib import Path
here = Path(__file__).resolve().parent
base = here.parent
worker = 'a'*32
db = str(uuid.uuid4())
ver = str(uuid.uuid4())
blocked = 0

def request(cmd, args, success):
    global blocked
    p = subprocess.run([sys.executable,'-IB',str(here/'prepare.py'),cmd,*args],
                       stdout=subprocess.PIPE,stderr=subprocess.PIPE,timeout=8)
    if success:
        assert p.returncode == 0
        return json.loads(p.stdout) if cmd != 'verify' else None
    assert p.returncode != 0 and not p.stdout
    blocked += 1

def wrap(path, obj):
    path.write_text(json.dumps(dict(success=True,errors=[],result=obj)))

with tempfile.TemporaryDirectory() as td:
    root=Path(td)
    create=json.loads((here/'create-private.json').read_text())
    req=dict(create,id=worker)
    request('verify',[],True)
    state=root/'state.json'
    vp=root/'version.json'
    args=['--worker',worker,'--database',db,'--state',str(state)]
    for k in ('enabled','previews_enabled'):
        for flag in (True,None,0):
            bad=copy.deepcopy(req)
            bad['subdomain'][k]=flag
            wrap(state,bad)
            request('version',args,False)
    for patch in [dict(id='b'*32),dict(name='other'),dict(logpush=True),dict(observability={'enabled':True})]:
        wrap(state,dict(req,**patch))
        request('version',args,False)
    wrap(state,req)
    request('version',args+['--database',str(uuid.UUID(int=0))],False)
    v=request('version',args,True)
    assert v['bindings']==[dict(name='REGISTRY',type='d1',id=db)]
    args+=['--version',str(vp),'--version_id',ver]
    wrap(vp,dict(v,id=ver))
    assert request('deployment',args,True)==dict(strategy='percentage',versions=[dict(percentage=100,version_id=ver)])
    for patch in [dict(id=str(uuid.uuid4())),dict(main_module='other.mjs'),dict(compatibility_date='2000-01-01'),
                  dict(bindings=[]),dict(bindings=v['bindings']*2),dict(modules=v['modules'][:1]),
                  dict(bindings=[dict(v['bindings'][0],id=str(uuid.uuid4()))]),
                  dict(modules=[v['modules'][0],dict(v['modules'][1],content_base64='dHJ1ZQ==')])]:
        bad=dict(v,id=ver)
        bad.update(patch)
        wrap(vp,bad)
        request('deployment',args,False)
    print('LAB_BLOCKED',blocked)
    cx=sqlite3.connect(':memory:')
    cx.executescript((base/'schema.sql').read_text())
    audit=(here/'audit.sql').read_text()
    queries=[x for x in audit.split(';') if x.strip()]
    assert len(queries)==4
    objects=cx.execute(queries[0]).fetchall()
    expected={'table':set('requests challenges proofs receipts checks'.split()),
              'index':set('request_time challenge_time'.split()),
              'trigger':set('quota fresh append_chain no_edit no_delete no_rewrite no_reuse all_checked'.split())}
    assert {(kind,name) for kind,name,sql in objects} == {(k,n) for k,ns in expected.items() for n in ns}
    assert cx.execute(queries[1]).fetchall()==[(0,0,0,0,0)]
    assert not cx.execute(queries[2]).fetchall()
    assert cx.execute(queries[3]).fetchall()==[('ok',)]
    print('LAB_SCHEMA',len(objects),'EMPTY_TABLES',5)
    subprocess.run(['node','--check',str(here/'probe.mjs')],check=True)
    subprocess.run(['node','--input-type=module','-e',"""
      import assert from 'node:assert/strict'
      import {checkInertBinding} from './probe.mjs'
      const fixture = status => ({GRILLAD_REVIEW:{fetch: async request => {
        assert.equal(request.url, 'https://grillad-review.invalid/challenge')
        assert.equal(request.method, 'POST')
        assert.equal(await request.text(), '[]')
        return Response.json({denied:true},{status,headers:{'Cache-Control':'no-store'}})
      }}})
      assert.equal((await checkInertBinding(fixture(403))).admission,false)
      await assert.rejects(checkInertBinding(fixture(200)))
      await assert.rejects(checkInertBinding(fixture(302)))
      await assert.rejects(checkInertBinding({}))
    """],cwd=here,check=True)
    print('LAB_PRIVATE_BINDING_FIXTURE 1 REFUSALS 3')
    print('LAB_FINISHED')
