import time,subprocess,os,json,sys,re,statistics,pathlib
adb=['adb','-s','emulator-5554']
def get(*args,timeout=45):
 return subprocess.run(adb+list(args),check=True,capture_output=True,timeout=timeout).stdout.decode('utf8','replace').strip()
pkg='cm.naxa.widemeet.measure'
api=int(sys.argv[1])
assert get('shell','getprop','ro.kernel.qemu')=='1'
assert int(get('shell','getprop','ro.build.version.sdk'))==api
assert get('shell','getprop','ro.hardware') in ('ranchu','goldfish')
if api==35:
 get('shell','svc','data','disable')
 get('shell','svc','wifi','disable')
get('shell','wm','dismiss-keyguard')
apk,=pathlib.Path("probe/apps/android/widemeet/build/outputs/apk/debug").glob("*.apk")
assert 'Success' in get('install','-t',str(apk),timeout=120)
rows=[]
for i in range(7):
 get('shell','am','force-stop',pkg)
 time.sleep(.7)
 res=get('shell','am','start','-W','-a','android.intent.action.MAIN','-c','android.intent.category.LAUNCHER','-n',pkg+'/cm.naxa.widemeet.MainActivity')
 assert 'Status: ok' in res
 if api>=35:assert 'LaunchState: COLD' in res
 timing={k:int(v) for k,v in re.findall(r'(TotalTime|WaitTime): (\d+)',res)}
 assert len(timing)==2
 for j in range(35):
  time.sleep(.35)
  pid=subprocess.run(adb+['shell','pidof',pkg],capture_output=True).stdout.decode().strip()
  logs=get('logcat','-d','-v','raw','-s','WmCold:I')
  rec={tag:[int(n) for n in nums.split()] for proc,tag,nums in re.findall(r'^WM9 (\d+) ([ADRF]) ([0-9 -]+)$',logs,re.M) if proc==pid}
  if len(rec)==4:break
 if len(rec)!=4:
  crash=get('logcat','-d','-v','raw','-b','crash')
  print("WM_MISSING",api,i,list(rec),re.findall(r'\b[A-Za-z]{2,40}(?:Exception|Error)\b|Probe.kt:\d+',crash)[:9],flush=True)
  sys.exit(1)
 assert len(rec['D'])==9 and len(rec['F'])==10
 row={**rec,**timing}
 rows.append(row)
 print('WM_COLD9',api,i,json.dumps(row,separators=(',',':')),flush=True)
 assert rec['R'][1]==15 and rec['D'][:5]==sorted(rec['D'][:5])
pathlib.Path(os.environ['RUNNER_TEMP'],f'wm9-{api}.json').write_text(json.dumps(rows))
print('WM_PASS9',api,len(rows),flush=True)
