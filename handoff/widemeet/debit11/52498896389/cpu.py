import os, time, subprocess, resource, statistics, math, pathlib, hashlib, wave, json
from pathlib import Path
def metrics(tag,values):
    x=sorted(values)
    print('WM_'+tag,len(x),round(statistics.median(x)),round(x[math.ceil(.95*len(x))-1]),round(x[-1]),flush=True)
def cpu():
    u=resource.getrusage(resource.RUSAGE_CHILDREN)
    return u.ru_utime+u.ru_stime
def ff(*args):
    c=cpu()
    s=time.monotonic_ns()
    subprocess.run(['ffmpeg','-nostdin','-v','error','-y',*args],timeout=20,check=True,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
    return [(time.monotonic_ns()-s)//1000,round(1e6*(cpu()-c))]
print('WM_CPU',len(os.sched_getaffinity(0)),int(Path('/sys/fs/cgroup/cpu.max').exists()),flush=True)
if Path('/sys/fs/cgroup/cpu.max').exists():
    print('WM_QUOTA',Path('/sys/fs/cgroup/cpu.max').read_text().strip().replace('max','0'),flush=True)
print('WM_TOOLS',subprocess.check_output(['ffmpeg','-version']).decode().split()[2].split('-')[0],flush=True)
print('WM_PIN_AVAILABLE',int(all(os.environ.get("WM_LIVE_ASR_MODEL") and (Path(os.environ["WM_LIVE_ASR_MODEL"])/n).is_file() for n in ['model.bin','vocabulary.txt','config.json','tokenizer.json'])),flush=True)
N=32
for seconds in (5,8):
    s=str(seconds)
    tone="aevalsrc=0.1*sin(2*PI*(317*t+0.83*t*t))*if(lt(mod(t\\,4.43)\\,3.2)\\,1\\,0):s=48000:d="+str(seconds*N)
    enc=ff('-f','lavfi','-i',tone,'-ac','1','-c:a','libopus','-b:a','32k','-frame_duration','20','tone.ogg')
    print('WM_OPUS_'+s,*enc,os.stat('tone.ogg').st_size,flush=True)
    profile=[[],[]]
    same=0
    for i in range(N):
        digests=[]
        for mode in (i%2,1-i%2):
            a=['-i','tone.ogg']
            b=['-ss',str(i*seconds)]
            elapsed=ff(*(a+b if mode==0 else b+a),'-t',s,'-vn','-ac','1','-ar','16000','-c:a','pcm_s16le','window.wav')
            with wave.open('window.wav','rb') as w:
                n=w.getnframes()
                assert w.getframerate()==16000 and n==16000*seconds
                digests.append(hashlib.sha256(w.readframes(n)).digest())
            profile[mode].append(elapsed)
        same+=int(digests[0]==digests[1])
    print('WM_PCM_EQUAL_'+s,same,N,flush=True)
    for idx,label in enumerate(('CURRENT','SEEK')):
        items=profile[idx]
        for j,unit in enumerate(('WALL','CPU')):
            metrics(label+'_'+s+'_'+unit,[v[j] for v in items])
        metrics(label+'_'+s+'_FIRST',[v[0] for v in items[:8]])
        metrics(label+'_'+s+'_LAST',[v[0] for v in items[-8:]])
        metrics(label+'_'+s+'_JITTER',[abs(items[i][0]-items[i-1][0]) for i in range(1,N)])
    Path('profile'+s+'.json').write_text(json.dumps(profile[0]))
Path('window.wav').unlink()
