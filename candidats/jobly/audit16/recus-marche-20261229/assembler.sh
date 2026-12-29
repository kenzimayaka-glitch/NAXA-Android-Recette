#!/usr/bin/env bash
set -euo pipefail
test "$GITHUB_ACTIONS" = true
test "$GITHUB_REPOSITORY_ID" = 1514636164
test "$GITHUB_REPOSITORY" = 'kenzimayaka-glitch/NAXA-Android-Recette'
test "$GITHUB_REF" = 'refs/heads/jobly/cumulatif-native-20261229'
test "$GITHUB_RUN_ATTEMPT" = 1
test "$RUNNER_OS" = Linux
test "$RUNNER_ENVIRONMENT" = github-hosted
test "$(git -C source rev-parse HEAD)" = '8b74848d6eb534ce4114050b724341b18d778c75'
test "$(git -C jobly rev-parse HEAD)" = '2fe020b17c219b71614be083064020414c8f6d7b'
export CI=true
unset NODE_OPTIONS
lab="$RUNNER_TEMP/jobly-revue"
mkdir -m 700 "$lab"
trap 'echo "Étape $LINENO en échec"; if test -f "$lab/build.log"; then grep -Eo "[a-zA-Z0-9]+[.]kt:[0-9]+:[0-9]+|[a-zA-Z]+Exception" "$lab/build.log" | head -20 || true; fi' ERR
python3 - <<'PY'
import hashlib, json, pathlib, shutil
src=pathlib.Path("source/candidats/jobly")
dest=pathlib.Path("jobly").resolve()
def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()
assert digest(src/"manifest.json")=="bf9b7bd2ddfdf327d631637abf137dfc1c7744333a90a68c9182ba99dc213b90"
manifest=json.loads((src/"manifest.json").read_text())
assert len(manifest)==53
for name,want in manifest.items():
    path=src/name
    out=dest/name
    assert path.resolve().is_relative_to(src.resolve()) and out.resolve().is_relative_to(dest)
    assert path.is_file() and not path.is_symlink() and not out.is_symlink() and digest(path)==want
    if name.startswith("qa/") and name!="qa/jobly/paired-contract.mjs": continue
    assert name.split('/')[0] in ('app','apps','lib','supabase','qa')
    out.parent.mkdir(exist_ok=True,parents=True)
    shutil.copyfile(path,out)
    assert digest(out)==want
print("Jobly 8b74848d6eb534ce4114050b724341b18d778c75 manifest 53/53")
PY
cd jobly
for runtime in "$RUNNER_TOOL_CACHE"/node/24.*/x64/bin/node; do
  if test -x "$runtime"; then export PATH="$(dirname "$runtime"):$PATH"; break; fi
done
node -e 'if(!require("node:module").stripTypeScriptTypes)process.exit(1)'
node --no-warnings qa/jobly/paired-contract.mjs "$lab/not-used" --receipt-delta > "$lab/offline" 2>&1 || {
  grep -E '^(STEP_COUNT|LOAD_ERROR)' "$lab/offline" | cut -c1-170 || true
  exit 1
}
grep -E '^JOBLY_DELTA .*network=0' "$lab/offline"
grep -q FLAG_SECURE apps/android/app/src/main/java/com/jobly/android/JoblyDeskActivity.kt
p=$PWD
gradle -p "$p/apps/android" --max-workers=2 -PjoblyPublicDistribution=true :app:assembleRelease > "$lab/build.log" 2>&1
python3 - <<'PY'
from pathlib import Path
import hashlib,zipfile,os,subprocess
root=Path("apps/android/app/build/outputs/apk")
aapt=sorted((Path(os.environ["ANDROID_HOME"])/'build-tools').glob('*/aapt'))[-1]
for kind in ('release',):
    apk,=(root/kind).glob('*-unsigned.apk')
    badging=subprocess.check_output([str(aapt),'dump','badging',str(apk)],stderr=subprocess.DEVNULL).decode()
    assert "package: name='com.jobly.android' versionCode='16' versionName='0.1.15'" in badging
    assert "launchable-activity: name='com.jobly.android.JoblyDeskActivity'" in badging
    assert "sdkVersion:'24'" in badging and "targetSdkVersion:'36'" in badging and 'application-debuggable' not in badging
    assert 'android.permission.INTERNET' in badging
    assert not Path("apps/android/app/google-services.json").exists()
    assert 'JOBLY_GOOGLE_SERVICES_JSON_B64' not in os.environ
    print("RELEASE_CHECK package OK min24 target36 deskLauncher internet noDebug noFcmInput")
    with zipfile.ZipFile(apk) as z:
        assert z.testzip() is None and b'APK Sig Block 42' not in apk.read_bytes()[-2000000:]
        assert not any(n.endswith(('.glb','.RSA','.DSA','.EC')) or 'fixture' in n.lower() for n in z.namelist())
        content=b''.join(z.read(n) for n in z.namelist() if n.endswith(('.dex','.arsc','.xml')) or n.startswith('assets/'))
        for q in ('https://jobly.test','http://127.0.0.1','http://localhost','paired.json','Dossier-test.pdf','local-test','Variants16Test','DirectJoblyTest','JoblyTwoRoleCycleTest','QA.pdf','C01StudioTest','OfferLabTest','Focus16Test','Atelier test','bench.glb','voice.json'):
            if q.encode() in content or q.encode("utf-16le") in content: raise RuntimeError("forbidden marker "+q)
        assert b'https://jobly-c0651.vercel.app' in content
        print("RELEASE",kind,apk.stat().st_size,hashlib.sha256(apk.read_bytes()).hexdigest(),"version16 unsigned originOK noLab")
PY
sed -i 's#<application #<uses-permission xmlns:tools="http://schemas.android.com/tools" android:name="android.permission.INTERNET" tools:node="remove"/><application #' apps/android/app/src/debug/AndroidManifest.xml
gradle -p "$p/apps/android" --max-workers=2 -PjoblyBaseUrl=https://jobly.test :app:assembleDebug :app:assembleDebugAndroidTest > "$lab/build.log" 2>&1
cp apps/android/app/build/outputs/apk/debug/app-debug.apk "$lab/debug.apk"
cp apps/android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk "$lab/tests.apk"
aapt=$(find "$ANDROID_HOME/build-tools" -type f -name aapt | sort -V | tail -1)
"$aapt" dump permissions "$lab/debug.apk" >"$lab/permissions"
if grep -q 'android.permission.INTERNET' "$lab/permissions"; then exit 1; fi
sha256sum "$lab/debug.apk" "$lab/tests.apk" > "$lab/apks.sha256"
cat "$lab/apks.sha256"
