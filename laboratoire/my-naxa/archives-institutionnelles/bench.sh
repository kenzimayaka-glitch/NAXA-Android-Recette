#!/bin/bash
set -euo pipefail
cd "$RUNNER_TEMP/mnstaff"
A=(adb -s emulator-5554)
test "$("${A[@]}" shell getprop ro.kernel.qemu | tr -d '\r')" = 1
test "$("${A[@]}" shell getprop ro.build.version.sdk | tr -d '\r')" = "$1"
app=cm.naxa.mynaxa.nativeqa
if "${A[@]}" shell pm path "$app" | grep -q package; then exit 1; fi
"${A[@]}" install -t "$(find android/build/outputs/apk/debug -name '*.apk' | head -1)" | grep -q Success
"${A[@]}" install -t "$(find android/build/outputs/apk/androidTest/debug -name '*.apk' | head -1)" | grep -q Success
"${A[@]}" shell am instrument -w -r -e class cm.naxa.mynaxa.ArchiveProbe "$app.test/androidx.test.runner.AndroidJUnitRunner" >"test-$1.txt" 2>&1
"${A[@]}" logcat -d -v raw StaffVaultTest:I '*:S' | tr -d '\r' | grep -E '^MN_(PASS|FAIL) [A-Za-z0-9,_]+$' >"marks-$1" || true
sed "s/^/MN_API$1 /" "marks-$1"
if ! grep -Fq 'OK (1 test)' "test-$1.txt" || ! grep -q 'lab_keys_removed' "marks-$1"; then
  grep -Eo '([a-zA-Z]+Exception|[a-zA-Z]+Error|ArchiveProbe.java:[0-9]+)' "test-$1.txt" | head -10 || true
  exit 1
fi
echo "MN_DEVICE_OK $1"
