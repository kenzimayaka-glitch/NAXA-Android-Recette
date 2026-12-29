import re,subprocess,time,xml.etree.ElementTree as ET
def sh(*args):
 return subprocess.run(['adb','-s','emulator-5554','shell',*args],capture_output=True,timeout=15).stdout.decode(errors="ignore").strip()
pkg='cm.naxa.widemeet'
assert sh('getprop','ro.kernel.qemu')=='1'
sh('input','keyevent','3')
time.sleep(2)
if sh('pidof',pkg):
 sh('am','kill',pkg)
 time.sleep(2)
assert not sh('pidof',pkg)
print('WM_COLD NO_PID',flush=True)
sh('cmd','statusbar','expand-notifications')
time.sleep(2)
for i in range(4):
 if sh('pidof',pkg): raise ValueError('premature')
 raw=sh('uiautomator','dump','/dev/tty')
 if '<hierarchy' not in raw:continue
 doc=ET.fromstring(raw[raw.index('<hierarchy'):raw.index('</hierarchy>')+12])
 labels=[n for n in doc.iter('node') if n.get('package')=='com.android.systemui' and 'Nouvelle notification' in n.get('text','')]
 if labels:break
 time.sleep(1)
else:raise ValueError("missing")
assert len(labels)==1 and "PRIVATE-LAB" not in raw
x,y,r,b=map(int,re.findall(r'\d+',labels[0].get('bounds')))
assert x<r and y<b and not sh('pidof',pkg)
print('WM_COLD REDACTED',flush=True)
sh('input','tap',str((x+r)//2),str((y+b)//2))
for i in range(40):
 if sh('pidof',pkg) and any(('mResumedActivity' in l or 'topResumedActivity' in l) and pkg+'/.MainActivity' in l for l in sh('dumpsys','activity','activities').splitlines()):break
 time.sleep(.4)
else:raise ValueError('launch')
time.sleep(3)
assert sh('pidof',pkg)
print('WM_COLD PROCESS_AND_ACTIVITY',flush=True)
