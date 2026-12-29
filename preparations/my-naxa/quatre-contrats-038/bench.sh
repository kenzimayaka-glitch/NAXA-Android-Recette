set -euo pipefail
test "$RUNNER_ENVIRONMENT" = github-hosted
export ANDROID_SERIAL=emulator-5554
test "$1" = 35
sleep 7
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
test "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" = 35
adb shell settings put global airplane_mode_on 1
adb shell svc wifi disable
adb shell svc data disable
test "$(adb shell settings get global airplane_mode_on | tr -d '\r')" = 1
echo MN_PROFILE_OK 35
adb install -t -r android/build/outputs/apk/debug/*.apk
adb install -t -r android/build/outputs/apk/androidTest/debug/*.apk
adb reverse tcp:18642 tcp:18642
f="$RUNNER_TEMP/test-four.txt"
server="$RUNNER_TEMP/test-authority.txt"
/usr/bin/python3 -B hub.py >"$server" 2>&1 &
pid=$!
trap 'adb reverse --remove tcp:18642; kill "$pid" 2>/dev/null || true' EXIT
sleep 1
app=cm.naxa.mynaxa.nativeqa
adb shell am instrument -w -r -e class cm.naxa.mynaxa.HubFour#admissionAndWithdrawal "$app.test/androidx.test.runner.AndroidJUnitRunner" >"$f" 2>&1 || true
if ! grep -Fq 'OK (1 test)' "$f" || ! wait "$pid"; then
  echo MN_FAIL
  grep -hEo '[[:alnum:]]+(Exception|Error)|[[:alnum:]]+\.kt:[0-9]+|line [0-9]+|INSTRUMENTATION_FAILED|Process crashed' "$f" "$server" | head -24 || true
  exit 1
fi
echo MN_PASS 35 admissionAndWithdrawal
