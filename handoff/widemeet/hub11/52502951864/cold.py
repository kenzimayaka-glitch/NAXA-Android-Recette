import re,subprocess,time,xml.etree.ElementTree as ET
def sh(*args):
 return subprocess.run(['adb','-s','emulator-5554','shell',*args],capture_output=True,timeout=15).stdout.decode(errors="ignore").strip()
pkg='cm.naxa.widemeet'
assert sh('getprop','ro.kernel.qemu')=='1'
api=int(sh("getprop","ro.build.version.sdk"))
assert api in (26,35)
def visible():
 if api>=33:return pkg in sh("cmd","notification","list")
 return any('NotificationRecord(' in l and 'pkg='+pkg+' ' in l and 'id=1 ' in l for l in sh("dumpsys","notification").split('Notification Archive')[0].splitlines())
if api>=33:sh('pm','grant',pkg,'android.permission.POST_NOTIFICATIONS')
sh('am','start','-W','-n',pkg+'/.ColdSeed')
time.sleep(3)
assert visible()
print('WM_COLD_'+str(api)+' IN_SYSTEM',flush=True)
sh('input','keyevent','3')
time.sleep(2)
sh('am','kill',pkg)
time.sleep(3)
assert visible()
for _ in range(12):
 if not sh('pidof',pkg+':noticeLab'):break
 time.sleep(.5)
assert not sh('pidof',pkg+':noticeLab')
print('WM_COLD_'+str(api)+' SEED_EXITED',flush=True)
assert not sh('pidof',pkg)
print('WM_COLD_'+str(api)+' NO_PID',flush=True)
sh('cmd','statusbar','expand-notifications')
time.sleep(2)
for i in range(4):
 if sh('pidof',pkg): raise ValueError('premature')
 sh('uiautomator','dump','/data/local/tmp/wm-shade.xml')
 raw=sh('cat','/data/local/tmp/wm-shade.xml')
 sh('rm','-f','/data/local/tmp/wm-shade.xml')
 if '<hierarchy' not in raw:continue
 doc=ET.fromstring(raw[raw.index('<hierarchy'):raw.index('</hierarchy>')+12])
 labels=[n for n in doc.iter('node') if n.get('package')=='com.android.systemui' and 'Nouvelle notification' in n.get('text','')]
 if not labels:
  labels=[n for n in doc.iter('node') if n.get('package')=='com.android.systemui' and n.get('text')=='WideMeet']
 print('WM_COLD_'+str(api)+' TREE',len(list(doc.iter('node'))),len(labels),flush=True)
 if labels:break
 time.sleep(1)
else:raise ValueError("missing")
assert len(labels)>=1 and "PRIVATE-LAB" not in raw
x,y,r,b=map(int,re.findall(r'\d+',labels[0].get('bounds')))
assert x<r and y<b and not sh('pidof',pkg)
print('WM_COLD_'+str(api)+' REDACTED',flush=True)
sh('input','tap',str((x+r)//2),str((y+b)//2))
for i in range(40):
 if sh('pidof',pkg) and any(('mResumedActivity' in l or 'topResumedActivity' in l) and pkg+'/.HubGateActivity' in l for l in sh('dumpsys','activity','activities').splitlines()):break
 time.sleep(.4)
else:raise ValueError('launch')
time.sleep(3)
assert sh('pidof',pkg)
assert not visible()
for _ in range(16):
 data=sh("run-as",pkg,"cat","shared_prefs/test-hub-grant.xml")
 if 'name="listed"' in data and 'name="opened" value="1"' in data and 'name="handle"' not in data:break
 time.sleep(.4)
else:raise ValueError('no scoped receipt')
print('WM_COLD_'+str(api)+' SCOPED_INBOX',flush=True)
