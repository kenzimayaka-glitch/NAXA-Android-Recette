#!/usr/bin/env bash
# Isolated emulator only. Expects the dedicated disposable restricted_site fixture already online.
set -euo pipefail
umask 077
test "$GITHUB_REPOSITORY" = kenzimayaka-glitch/NAXA
test "$GITHUB_REF" = refs/heads/ci/naxa-collect-036-p093-fcb07f31
test "$RUNNER_ENVIRONMENT" = github-hosted
[[ "$ANDROID_SERIAL" =~ ^emulator-[0-9]+$ ]]
test "$(adb -s "$ANDROID_SERIAL" shell getprop ro.kernel.qemu | tr -d '\r')" = 1
case "$(adb -s "$ANDROID_SERIAL" shell getprop ro.build.version.sdk | tr -d '\r')" in 26|35) ;; *) exit 2;; esac
test "$COLLECT_P093_DISPOSABLE" = "isolated-local-fixture-only"
base=$(cd "$(dirname "$0")" && pwd)
export COLLECT_BACKUP_COMMON="$base/common"
python3 -IB "$base/restore.py"
work="$RUNNER_TEMP/collect-p093-src"
cd "$work"
private=$(mktemp -d "$RUNNER_TEMP/collect-proof-XXXXXX")
cleanup(){
  adb -s "$ANDROID_SERIAL" reverse --remove tcp:54321 >/dev/null 2>&1 || true
  rm -rf -- "$private" "$work"
}
test -f "$RUNNER_TEMP/collect-p093-fixture/fixture.json"
# Do not reuse an existing emulator installation or a reverse binding belonging to another task.
existing=$(adb -s "$ANDROID_SERIAL" shell pm list packages cm.naxa.collect)
[[ -z "$existing" ]]
reverse=$(adb -s "$ANDROID_SERIAL" reverse --list)
[[ "$reverse" != *tcp:54321* ]]
adb -s "$ANDROID_SERIAL" reverse tcp:54321 tcp:54321 >/dev/null
trap cleanup EXIT
mkdir -p app/src/androidTest/assets
install -m 600 "$RUNNER_TEMP/collect-p093-fixture/fixture.json" app/src/androidTest/assets/fixture.json
gradle --no-daemon --quiet -PcollectInstitutionDrill=true :app:assembleDebug :app:assembleDebugAndroidTest >"$private/build" 2>&1
adb -s "$ANDROID_SERIAL" install -t app/build/outputs/apk/debug/app-debug.apk >"$private/install" 2>&1
adb -s "$ANDROID_SERIAL" install -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk >>"$private/install" 2>&1
adb -s "$ANDROID_SERIAL" shell am instrument -w -e class cm.naxa.collect.InstitutionDepositTest cm.naxa.collect.test/androidx.test.runner.AndroidJUnitRunner >"$private/result" 2>&1
grep -Eq '^OK \(1 test\)[[:space:]]*$' "$private/result"
printf '%s\n' 'Collect P093 isolated Android 1/1'
