from fixtures import fixture, lab, Clock
from hub import Refused,registry,canonical
from dataclasses import replace
from pathlib import Path
import uuid
p,ch=fixture("widemeet")
assert p.package=="invalid.lab.widemeet" and p.environment=="lab" and not p.drive_scope
assert ch=="widemeet-notices" and p.brand=="WideMeet" and p.icon=="ic_dialog_info"
def denied(fn):
    try: fn()
    except Refused: return
    raise AssertionError("missing denial")
denied(lambda:registry([replace(p,package="cm.naxa.widemeet")]))
def setup():
    clock=Clock()
    h,a,t=lab(p,clock,":memory:")
    return clock,h,a,t
def issue(h,a):
    i=a.issue()
    assert h.submit(a.staff_ticket,i)=="queued"
    return i
def post(h,a,i):
    assert h.dispatch(a.worker_ticket,i)=="accepted"
    assert h.dispatch(a.worker_ticket,i)=="accepted"
out=[]
for generation in (1,2,3):
    clock,h,a,t=setup()
    a.version=generation
    i=issue(h,a)
    clock.value+=5
    post(h,a,i)
    assert len(t.sent)==1
    project,package,data=t.sent[0]
    assert project==p.project and package==p.package and data==dict(app_id=p.app,notification_id=i)
    assert h.open_notice(a.client_ticket,i)==(p.package,p.brand,p.icon,"inbox")
    denied(lambda:h.open_notice(a.client_ticket,i))
    # Only the reference travels; the product key remains local to an authenticated inbox lookup.
    out.append(dict(delivery=i,kind="minutes_published",key="minutes:"+str(uuid.uuid4()),ttl=a.event(i).expires-clock(),generation=generation,route="inbox"))
    h.close()
for case in ("reassigned","optout","rights","expire","actor","other","unbound"):
    for before in (True,False):
        clock,h,a,t=setup()
        i=issue(h,a)
        if not before:post(h,a,i)
        if case=="reassigned":a.version+=1
        if case=="optout":a.consent=False
        if case=="rights":a.blocked.add(a.client)
        if case=="expire":clock.value+=115
        if case=="actor":a.blocked.add(a.staff)
        if case=="other":a.grants.pop(i)
        if case=="unbound":a.bound=lambda *_:False
        if before:
            try: assert h.dispatch(a.worker_ticket,i)=="closed"
            except Refused:pass
            assert not t.sent
        else:
            denied(lambda:h.open_notice(a.client_ticket,i))
            assert len(t.sent)==1
        h.close()
clock,h,a,t=setup()
i=issue(h,a)
assert h.withdraw(a.staff_ticket,i)
assert h.dispatch(a.worker_ticket,i)=="cancelled" and not t.sent
h.close()
Path("issued.json").write_bytes(canonical(out))
print("WM_HUB_ISSUED 3 REPLAY_DENIED 3 PRE_POST_REFUSALS 14 WITHDRAWN 1")
