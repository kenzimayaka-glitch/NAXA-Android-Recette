import re
import subprocess as sp
import time
import sys
import xml.etree.ElementTree as ET

api=sys.argv[1]
pkg="invalid.lab.widemeet"
def adb(*args):
    return sp.check_output(["adb","shell",*args],stderr=sp.DEVNULL,timeout=25,text=True).strip()
def expect(condition,why):
    if not condition:
        raise SystemExit("MN_STOP "+api+" "+why)
expect(adb("getprop","ro.build.version.sdk")==api,"api")
expect(adb("getprop","ro.kernel.qemu")=="1" or adb("getprop","ro.boot.qemu")=="1","emulator")
def start(value):
    adb("am","start","-W","-n",pkg+"/cm.naxa.widemeet.Probe","--es","mode",value)
def states():
    try:r=adb("run-as",pkg,"cat","files/verdict").splitlines()
    except sp.CalledProcessError:return []
    for state in r:
        if re.fullmatch("failed_[A-Za-z0-9_.]+",state): raise SystemExit("MN_STOP "+api+" "+state)
    return r
def until(label):
    for _ in range(90):
        a=states()
        if label in a:
            print("MN_ANDROID",api,label,flush=True)
            return
        time.sleep(.2)
    print("MN_STATE",api,[s for s in states() if re.fullmatch("[a-z_]+",s)],flush=True)
    expect(False,"timeout_"+label)
def tap(label,predicate):
    path="/data/local/tmp/mn-synthetic.xml"
    for _ in range(5):
        time.sleep(.5)
        try:
            adb("uiautomator","dump",path)
            raw=adb("cat",path)
            items=[n.attrib for n in ET.fromstring(raw).iter("node")]
        except (sp.CalledProcessError,ET.ParseError):continue
        finally:adb("rm","-f",path)
        hits=[n for n in items if predicate(n)]
        if len(hits)==1:
            x,y,w,h=map(int,re.findall(r"\d+",hits[0]["bounds"]))
            adb("input","tap",str((x+w)//2),str((y+h)//2))
            return
    expect(False,label)
route_only=sys.argv[2:]==["route"]
start("route" if route_only else "start")
if int(api)>=33:
    # Only the permission prompt for this disposable package on a new emulator.
    tap("opt_in",lambda n:n.get("package") in ("com.android.permissioncontroller","com.google.android.permissioncontroller")
        and n["resource-id"].endswith(":id/permission_allow_button") and n["text"].lower()=="allow")
if not route_only:
    if api=="26":until("kiosko_ok")
    for test in ("plus_ok","generic_handle_reused"):until(test)
until("distinct_handles")
until("stale_refused")
prior=[s for s in states() if s in ("previous_action_dispatched","previous_action_cancelled")]
expect(len(prior)==1,"old_notification")
print("MN_ANDROID",api,prior[0],flush=True)
time.sleep(.5)
adb("cmd","statusbar","expand-notifications")
tap("wide_title",lambda n:n["text"]=="WideMeet" and n["resource-id"].endswith(":id/title"))
until("inbox_no_read")
tap("open_explicit",lambda n:n["package"]==pkg and n["text"]=="Open")
until("task_authorized")
tap("replay_explicit",lambda n:n["package"]==pkg and n["text"]=="Replay")
until("replay_dispatched")
until("replay_refused")
expect(states().count("task_authorized")==1 and states().count("inbox_no_read")==1,"repeat")
expect(states().count("waiting")==1 and states().count("distinct_handles")==1,"start_duplicate")
print("MN_PROBE",api,states().count("probe_recreated"),"recreations",flush=True)
print("MN_PILOT_OK",api)
