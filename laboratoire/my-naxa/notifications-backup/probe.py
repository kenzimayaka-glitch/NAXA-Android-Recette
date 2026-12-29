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

def block_channel(name):
    pkg="invalid.lab."+name
    channel={"kiosko":"kiosko_attention","widemeet":"widemeet-notices"}[name]
    command(name,"rebind","ready_channel")
    adb("am","start","-W","-a","android.settings.CHANNEL_NOTIFICATION_SETTINGS",
        "--es","android.provider.extra.APP_PACKAGE",pkg,"--es","android.provider.extra.CHANNEL_ID",channel)
    time.sleep(1)
    path="/data/local/tmp/qa-hub-channel.xml"
    adb("uiautomator","dump",path)
    raw=adb("cat",path)
    adb("rm","-f",path)
    nodes=[n.attrib for n in ET.fromstring(raw).iter("node")]
    settings=[n for n in nodes if n.get("package")=="com.android.settings"]
    switches=[n for n in settings if n.get("class")=="android.widget.Switch" and n.get("checked")=="true" and n.get("enabled")=="true"]
    primary=[n for n in switches if n.get("resource-id","").startswith("com.android.settings:id/")]
    if len(primary)==1: switches=primary
    expected=targets[name][0].casefold()
    labels=[n.get("text","").casefold() for n in settings]
    print("MN_SETTINGS",name,len(settings),len(switches),any(expected in label for label in labels),flush=True)
    demand(len(switches)==1 and any(expected in label for label in labels),"channel_settings_"+name)
    x,y,w,h=map(int,re.findall(r"\d+",switches[0]["bounds"]))
    adb("input","tap",str((x+w)//2),str((y+h)//2))
    time.sleep(.6)
    adb("input","keyevent","BACK")
    time.sleep(.4)

for name,(_,icon,_) in targets.items():
    command(name,"start","permission_denied" if int(api)>=33 else "posted_"+icon)
if api=="26":
    for name in targets: tap(name)
    for name in targets:
        for op,out in [("replay","reject_replay"),("switch","reject_account")]:
            command(name,op,out)
    for name in targets:
        block_channel(name)
        command(name,"blocked","channel_denied")
print("MN_MOBILE_OK",api)
