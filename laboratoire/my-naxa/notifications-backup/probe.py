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
    tree=ET.fromstring(raw)
    settings=[n for n in tree.iter("node") if n.get("package")=="com.android.settings"]
    switches=[n for n in settings if n.get("class")=="android.widget.Switch" and n.get("checked")=="true" and n.get("enabled")=="true"]
    expected=targets[name][0].casefold()
    labels=[n.get("text","").strip().casefold() for n in settings]
    demand(any(expected in label for label in labels),"channel_target_"+name)
    # Oreo Settings contains separate switches for the badge and other preferences.
    # Accept only the master SwitchBar or a unique enabled On row above Importance.
    def top(n):
        return int(re.findall(r"\d+",n.get("bounds"))[1])
    master=set()
    header=set()
    for row in settings:
        group=[s for s in row.iter("node") if s in switches]
        if len(group)!=1: continue
        rid=row.get("resource-id","").split("/")[-1]
        words=[s.get("text","").strip().casefold() for s in row.iter("node")]
        if rid in ("switch_bar","switch_bar_container","switchbar","master_switch"):
            header.add(group[0])
        if "on" in words or "on"==group[0].get("text","").strip().casefold():
            master.add(group[0])
    above=[top(n) for n in settings if n.get("text","").strip().casefold() in ("importance","sound","vibrate","show notification dot","advanced","behaviour","behavior")]
    # Several switches say ON. The channel master is above the Importance preference.
    # Prefer the SettingsLib SwitchBar. Never toggle a secondary preference.
    importance=[top(n) for n in settings if n.get("text","").strip().casefold()=="importance"]
    cutoff=min(importance or above or [0])
    upper={s for s in switches if top(s)<cutoff}
    if len(header)==1:
        chosen=header
    elif len(upper)==1:
        chosen=upper
    else:
        chosen=upper.intersection(master)
    print("MN_SETTINGS",name,len(switches),len(header),len(upper),len(chosen),
          sorted(top(s) for s in switches),cutoff,flush=True)
    # AOSP 26 exposes the entire switch preference and its inner switch as
    # checked Android Switch nodes. Their top edges differ; the rows overlap.
    # Only accept one On control above Importance, in the first row. Require
    # the tap point's vertical coordinate to lie within all copies of the row.
    def bounds(node):
        return tuple(map(int,re.findall(r"\d+",node.get("bounds"))))
    print("MN_CHANNEL_ROW",name,sorted(bounds(s) for s in upper),flush=True)
    demand(len(chosen)==1 and chosen.issubset(upper),"channel_settings_"+name)
    x,y,w,h=bounds(next(iter(chosen)))
    cy=(y+h)//2
    demand(all(bounds(s)[1]<=cy<bounds(s)[3] for s in upper) and cy<cutoff,"ambiguous_channel_"+name)
    adb("input","tap",str((x+w)//2),str((y+h)//2))
    time.sleep(.6)
    adb("input","keyevent","BACK")
    time.sleep(.4)

for name,(_,icon,_) in targets.items():
    command(name,"start","permission_denied" if int(api)>=33 else "posted_"+icon)
if api=="26":
    for name in targets: tap(name)
    if sys.argv[2:]!=["channel-only"]:
        for name in targets:
            for op,out in [("replay","reject_replay"),("switch","reject_account")]:
                command(name,op,out)
    for name in targets:
        block_channel(name)
        command(name,"blocked","channel_denied")
print("MN_MOBILE_OK",api)
