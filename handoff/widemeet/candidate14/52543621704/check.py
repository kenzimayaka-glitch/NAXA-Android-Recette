import os,zipfile,hashlib,subprocess,re
from pathlib import Path
sdk=Path(os.environ['ANDROID_HOME'])/'build-tools'
tools=next(t for t in sorted(sdk.iterdir(),reverse=True) if (t/'apksigner').exists() and (t/'aapt').exists())
apk,=Path('../build/outputs/apk/release').glob('*-unsigned.apk')
with zipfile.ZipFile(apk) as z:
    entries=z.namelist()
    endpoint=os.environ['ORG_GRADLE_PROJECT_WM_AUTH_FUNCTION_URL'].encode()
    assert any(endpoint in z.read(n) for n in entries if n.endswith('.dex'))
    print('WM_ENDPOINT_IN_DEX')
    assert len(entries)==len(set(entries))
    assert {'AndroidManifest.xml','classes.dex'}<=set(entries)
    assert not any(re.search(r'(?i)(^META-INF/[^/]+\.(SF|RSA|DSA|EC)$|\.(jks|keystore|p12|pfx|pem|key)$|(^|/)(\.env|google-services\.json|service-account\.json|key\.properties)$)',name) for name in entries)
info=subprocess.check_output([tools/'aapt','dump','badging',apk],stderr=subprocess.DEVNULL).decode()
assert "package: name='cm.naxa.widemeet' versionCode='14' versionName='0.1.13'" in info
assert "sdkVersion:'26'" in info and "targetSdkVersion:'35'" in info
assert "launchable-activity: name='cm.naxa.widemeet.MainActivity'" in info
assert 'application-debuggable' not in info and 'application-testOnly' not in info
for abi in ['arm64-v8a','armeabi-v7a']: assert any(l.startswith('native-code:') and "'"+abi+"'" in l for l in info.splitlines())
p=subprocess.run([tools/'apksigner','verify',apk],capture_output=True)
assert p.returncode==1 and b'DOES NOT VERIFY' in p.stdout+p.stderr
print("WM_UNSIGNED_ONLY 0.1.13 code=14 min=26 target=35 ABI=2 bytes="+str(apk.stat().st_size)+" sha256="+hashlib.sha256(apk.read_bytes()).hexdigest())

import json,struct
assert hashlib.sha256(endpoint).hexdigest()=='3664603c0bd78e42c18c29fe05102c780f36ed0108f02bf229356481804dbb22'
assert b'APK Sig Block 42' not in apk.read_bytes()
subprocess.run([tools/'zipalign','-c','4',apk],capture_output=True,check=True)
manifest=subprocess.check_output([tools/'aapt','dump','xmltree',apk,'AndroidManifest.xml'],stderr=subprocess.DEVNULL).decode()
assert 'android.test.runner' not in manifest and 'E: instrumentation' not in manifest
assert not re.search(r'android:(?:debuggable|testOnly|usesCleartextTraffic|allowBackup)\(.*?\).*?0xffffffff',manifest)
alias=next(a for a in manifest.split("E: activity-alias")[1:] if "cm.naxa.widemeet.NoticeEntry" in a.split("E: ",1)[0])
part=alias.split("E: ",1)[0]
assert 'android:targetActivity' in part and 'cm.naxa.widemeet.MainActivity' in part
assert re.search(r'android:exported[^\n]*?0x0(?:\s|$)',part)
assert "android.permission.POST_NOTIFICATIONS" in manifest
print("WM_ALIAS_PRIVATE")
# Parse DEX class definitions, not strings referencing dependencies.
def classes(data):
    assert data[:4]==b'dex\n'
    u=lambda pos:struct.unpack_from('<I',data,pos)[0]
    def val(i):
        pos=u(u(60)+i*4)
        while data[pos]>=128:pos+=1
        return data[pos+1:data.index(b'\x00',pos+1)].decode('utf-8','replace')
    for i in range(u(96)):
        yield val(u(u(68)+4*u(u(100)+i*32)))
app=Path('..')
tests=set(["FeedReplayTest","PreviousFeed","b2-synthetic-silence.","ArabicEntryTest","B2CommunicationInstrumentedTest","B6SecureWindowTest","EntryProfileTest","FixedEntryTest","FoundationInstrumentedTest","GestureChecksTest","InternalMailComposeTest","LegacyPanelsTest","LegacyTwoBrands","LiquidAccessTest","LiveFcmInstrumentedTest","MeetingFiltersComposeTest","MeetingMotionTest","NoticeScopeComposeTest","PrivatePushLeaseTest","PublicSystemBackNavigationTest","RoomRecoveryComposeTest","SessionClockDeltaTest","SharedDocumentsComposeTest","SignupTermsTest","TwoBrandsTest","WideMeetAdaptiveTest","WideMeetCaptionBridgeTest","WideMeetCommerceTest","WideMeetCredentialDeltaTest","WideMeetDeltaTest","WideMeetDeviceTest","WideMeetDiscoveryTest","WideMeetEdgeTest","WideMeetGalleryTest","WideMeetImeTest","WideMeetLocalMediaTest","WideMeetMeetingReviewTest","WideMeetPeerTest","WideMeetPrivacyTest","WideMeetProjectionTest","WideMeetSpeechTest","WideMeetTabsTest","WideMeetVisualTest"])
tests.update(['Probe','LabSpeech','Wake','FamilyStartTest','ReaderWideTest','StartSlotTest','LegacyTwoBrands','MotionRoomTest'])
with zipfile.ZipFile(apk) as z:
    desc=set()
    for n in entries:
        if n.endswith('.dex'):
            b=z.read(n)
            desc.update(classes(b))
            assert b'https://127.0.0.1:1/functions/v1/widemeet-auth' not in b
            assert b'http://localhost/' + b'functions/v1/widemeet-auth' not in b
    wm={s[len('Lcm/naxa/widemeet/'):-1].split('/')[-1].split('$')[0] for s in desc if s.startswith('Lcm/naxa/widemeet/')}
    for c in ('WideMeetIntroKt','StartTicket','MainActivity','MeetingCaptionLineKt','NativeMediaPanelKt','BuildConfig'):assert c in wm,c
    assert "CompanyFeedKt" in wm and "WideMeetQuoteKt" in wm
    assert not any(c.endswith('Test') or c.removesuffix('Kt') in tests for c in wm)
    assert not any(s.startswith(('Landroidx/test/runner/','Lorg/junit/','Lcm/naxa/probe/','Landroidx/compose/ui/test/junit4/')) for s in desc)
    assert not any(re.search('synthetic-silence|androidTest|wm-photos/.*[.]mp4',s) for s in entries)
    for p in (app/'src/main/assets').rglob('*'):
        if p.is_file():assert z.read('assets/'+str(p.relative_to(app/'src/main/assets')))==p.read_bytes()
    print("WM_R14_STATIC",len(desc),len(wm),len(tests),len(entries))
# Package only the original release bytecode, without changing or signing the release.
kt=app/'build/tmp/kotlin-classes/release'
bc,=list((app/'build/intermediates/javac/release').rglob('cm/naxa/widemeet/BuildConfig.class'))
paths={p.relative_to(kt).as_posix():p for p in kt.rglob('*.class')}
paths['cm/naxa/widemeet/BuildConfig.class']=bc
assert 'cm/naxa/widemeet/MainActivity.class' in paths
assert endpoint in bc.read_bytes()
assert all('/test/' not in x and not x.endswith('Test.class') for x in paths)
files={p:hashlib.sha256(b.read_bytes()).hexdigest() for p,b in sorted(paths.items())}
digest=hashlib.sha256(json.dumps(files,separators=(',',':')).encode()).hexdigest()
print("WM_CLASSES",len(files),digest)
assert 'WideMeetMessagingService' in wm and 'LanguageCenterKt' in wm and 'LiveListeningKt' in wm
with zipfile.ZipFile(apk) as z:
    listing={}
    for n in sorted(entries):
        body=z.read(n)
        listing[n]=hashlib.sha256(body).hexdigest()
        if n.endswith(('.dex','.xml','.arsc')) or n.startswith('assets/'):
            for marker in (b'HubGateActivity',b'HubBoundaryTest',b'LabReceipt',b'ColdSeed',b'noticeLab',b'PRIVATE-LAB',b'lab.invalid',b'wm_lab',b'Synthetic sample',b'BEGIN PRIVATE KEY',b'BEGIN RSA PRIVATE KEY',b'BEGIN OPENSSH PRIVATE KEY',b'localhost:7880',b'ProbeActivity'):
                assert marker not in body
    print("WM_BINARY_MANIFEST",listing['AndroidManifest.xml'])
    print("WM_ENTRIES",len(listing),hashlib.sha256(json.dumps(listing,separators=(',',':')).encode()).hexdigest())
    print("WM_DEX_COUNT",sum(n.endswith('.dex') for n in entries))
    print("WM_ASSET_COUNT",sum(n.startswith('assets/') for n in entries))
    print("WM_CHECKS_PASS")
