"""Capacity witness, no microphone, model, network, credentials, storage or real room."""
import sys, math, json
from pathlib import Path
def simulate(elapsed,streams,rounds=32):
    assert 0 < streams < 20 and elapsed>0
    # Optimistic serial tick. No page boundary, network retry or warm-up.
    ready=0
    worst=[]
    for i in range(1,rounds+1):
        available=8000*i
        start=max(ready,available)
        finished=start+streams*elapsed
        worst.append(finished-available)
        ready=finished+2000
    return dict(streams=streams, service_ms=elapsed, cycle_ms=elapsed*streams+2000,
        drift_ms=max(0,elapsed*streams+2000-8000), lag32_ms=worst[-1],
        stable=ready-finished==2000 and worst[-1]==worst[0],
        max_service_ms=6000//streams, target_ms=(6000-2000)//streams)
if __name__=="__main__":
    if len(sys.argv)>1:
        print(json.dumps(simulate(int(sys.argv[1]),int(sys.argv[2]))))
        sys.exit()
    if Path("worker.mjs").exists():
        assert "sleep(2000," in Path("worker.mjs").read_text()
        engine=Path("engine.mjs").read_text()
        assert "for(const row of rows)" in engine and "await one(row)" in engine
        assert '"-t","8"' in engine and 'limit=20' in engine
    assert simulate(6000,1)['stable'] and not simulate(6001,1)['stable']
    assert simulate(3000,2)['stable'] and not simulate(3001,2)['stable']
    assert simulate(1000,4)['cycle_ms']==6000 and simulate(4000,1)['stable']
    for ms,streams in [(16237,1),(18622,1),(4000,1),(2000,2),(1000,4)]:
        v=simulate(ms,streams)
        assert v['lag32_ms']==ms*streams+31*v['drift_ms']
        print("WM_CAPACITY",ms,streams,v["cycle_ms"],v["drift_ms"],v["lag32_ms"])
    print("WM_CAPACITY_OK")
