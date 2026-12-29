set -eu
device() { adb -s emulator-5554 "$@"; }
umask 077
test "$(device shell getprop ro.build.version.sdk | tr -d '\r')" = "$1"
test "$(device shell getprop ro.kernel.qemu | tr -d '\r')" = 1
echo VIGIL_LOCAL_WAIT_PM
for i in $(seq 1 40); do
  if device shell pm path android | grep -q '^package:' && device shell getprop init.svc.bootanim | grep -q stopped; then break; fi
  sleep 2
done
device shell pm path android | grep -q '^package:'
"$ANDROID_HOME/build-tools/35.0.0/aapt" dump permissions apps/android/naxa-security/build/outputs/apk/debug/*.apk > "$RUNNER_TEMP/appPerms"
grep -Fq 'cm.naxa.naxasecurity' "$RUNNER_TEMP/appPerms"
if grep -q 'android.permission.INTERNET' "$RUNNER_TEMP/appPerms"; then exit 1; fi
echo VIGIL_LOCAL_NO_INTERNET
echo VIGIL_LOCAL_INSTALL
device install -t -r apps/android/naxa-security/build/outputs/apk/debug/*.apk
device install -t -r apps/android/naxa-security/build/outputs/apk/androidTest/debug/*.apk
trap 'device uninstall cm.naxa.naxasecurity.test >/dev/null || :; device uninstall cm.naxa.naxasecurity >/dev/null || :' EXIT
device shell dumpsys package cm.naxa.naxasecurity > "$RUNNER_TEMP/appPerms"
grep -Fq 'cm.naxa.naxasecurity' "$RUNNER_TEMP/appPerms"
if grep -q 'android.permission.INTERNET' "$RUNNER_TEMP/appPerms"; then exit 1; fi
echo VIGIL_LOCAL_INSTALLED_OFFLINE
device shell am instrument -w -r -e class cm.naxa.naxasecurity.VigilArchiveScopeTest,cm.naxa.naxasecurity.VigilInstitutionalSafTest cm.naxa.naxasecurity.test/androidx.test.runner.AndroidJUnitRunner >"$RUNNER_TEMP/check"
grep -E '^(OK \(|Tests run:|INSTRUMENTATION_STATUS: test=|[[:space:]]*at cm.naxa.naxasecurity.Vigil(ArchiveScope|InstitutionalSaf)Test)' "$RUNNER_TEMP/check" | cut -c1-156 | head -30 || :
sed -nE 's/^INSTRUMENTATION_STATUS: stack=([A-Za-z.0-9_$]+).*/ERROR \1/p' "$RUNNER_TEMP/check"
grep -Fq "OK (9 tests)" "$RUNNER_TEMP/check"
echo "VIGIL_LOCAL_ARCHIVE_API$1 OK 9"
