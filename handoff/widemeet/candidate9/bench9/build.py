import shutil,os,re
from pathlib import Path
dest=Path('probe/apps/android/widemeet')
src=Path('apps/android/widemeet')
shutil.copytree('packages/core-android','probe/packages/core-android',ignore=shutil.ignore_patterns('build','.gradle'))
shutil.copytree(src/'standalone',dest/'standalone',ignore=shutil.ignore_patterns('build','.gradle','.kotlin'))
shutil.copytree(src/'src/main',dest/'src/main',ignore=shutil.ignore_patterns('java','kotlin'))
p=dest/'src/main/java/cm/naxa/probe'
p.mkdir(parents=True)
shutil.copy('bench9/Probe.kt',p)
shutil.copy(Path(os.environ['RUNNER_TEMP'])/'wm-release-classes.jar',dest/'wm-release-classes.jar')
mf=dest/'src/main/AndroidManifest.xml'
t=mf.read_text().replace('<manifest ','<manifest xmlns:tools="http://schemas.android.com/tools" ',1)
t=t.replace('<uses-permission android:name="android.permission.INTERNET"/>','')
t=t.replace('<application ','<uses-permission android:name="android.permission.INTERNET" tools:node="remove"/><application android:testOnly="true" android:name="cm.naxa.probe.Probe" ',1)
t=t.replace('</application>','<provider android:name="com.google.firebase.provider.FirebaseInitProvider" tools:node="remove"/></application>')
t=t.replace('android:name=".MainActivity"','android:name="cm.naxa.widemeet.MainActivity"')
mf.write_text(t)
s=(src/'build.gradle.kts').read_text()
s=s[:s.index('android {')] + '''
android {
 namespace="cm.naxa.widemeet"
 compileSdk=36
 defaultConfig { applicationId="cm.naxa.widemeet.measure"; minSdk=26; targetSdk=35; versionCode=9; versionName="0.1.8-bench" }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
 buildFeatures { compose=true; buildConfig=false }
 buildTypes { getByName("debug") { isDebuggable=false } }
}
dependencies {
 implementation(files("wm-release-classes.jar"))
''' + s.split('dependencies {',1)[1]
s=re.sub('(?:androidTestImplementation|debugImplementation)\\([^;\\n]+','',s)
s=s.split('testImplementation(',1)[0]+'\n}\n'
(dest/'build.gradle.kts').write_text(s)
assert len(list((dest/'src').rglob('*.kt')))==1
