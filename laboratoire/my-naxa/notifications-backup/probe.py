import subprocess as sp
import sys, time, re, xml.etree.ElementTree as ET

def adb(*args):
    return sp.check_output(["adb","shell",*args],stderr=sp.DEVNULL,timeout=20,text=True).strip()

def demand(test,reason):
    if not test:
        raise SystemExit("MN_STOP "+reason)

api=sys.argv[1]
demand(adb("getprop","ro.build.version.sdk")==api,"api")
targets={"kiosko":("Kiosko","stat_notify_more","workspace"),"widemeet":("WideMeet","ic_dialog_info","inbox")}

def result(name,expected):
    actual=""
    for _ in range(50):
        try: actual=adb("run-as","invalid.lab."+name,"cat","files/result")
        except sp.CalledProcessError: actual=""
        if expected==actual: break
        if re.fullmatch(r"fail[0-9]+",actual): break
        time.sleep(.15)
    if not re.fullmatch("fail[0-9]+|pending|opened_workspace|opened_inbox|reject_account|reject_replay",actual): actual="unexpected" if actual!=expected else actual
    demand(actual==expected,name+" "+expected+" "+actual)
    print("MN_ANDROID",api,name,expected,flush=True)

def command(name,op,expected):
    adb("am","start","-W","-f","0x10008000","-a","lab."+op,"-n","invalid.lab."+name+"/invalid.lab.hub.Lab","--es","mode",op)
    result(name,expected)

def tap(name):
    # Only synthetic notification titles on a disposable, unlocked emulator.
    label,_,route=targets[name]
    adb("cmd","statusbar","expand-notifications")
    for _ in range(3):
        time.sleep(.7)
        adb("uiautomator","dump","/data/local/tmp/qa-hub-window.xml")
        raw=adb("cat","/data/local/tmp/qa-hub-window.xml")
        adb("rm","-f","/data/local/tmp/qa-hub-window.xml")
        nodes=[node.attrib for node in ET.fromstring(raw).iter("node")]
        hits=[a for a in nodes if a.get("text")==label and a["resource-id"].endswith(":id/title")]
        if hits: break
    demand(len(hits)==1,"notification_title_"+name)
    x,y,w,h=map(int,re.findall(r"\d+",hits[0]["bounds"]))
    adb("input","tap",str((x+w)//2),str((y+h)//2))
    result(name,"opened_"+route)
    focus=adb("dumpsys","activity","activities")
    demand(any("ResumedActivity" in l and "invalid.lab."+name+"/cm.naxa."+name+".MainActivity" in l for l in focus.splitlines()),"destination_"+name)

for name,(_,icon,_) in targets.items():
    command(name,"start","permission_denied" if int(api)>=33 else "posted_"+icon)
if api=="26":
    for name in targets: tap(name)
    for name in targets:
        for op,out in [("replay","reject_replay"),("switch","reject_account"),("blocked","channel_denied")]:
            command(name,op,out)
print("MN_MOBILE_OK",api)
