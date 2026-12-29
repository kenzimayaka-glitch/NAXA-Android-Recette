set -eu
device() { adb -s emulator-5554 "$@"; }
umask 077
test "$(device shell getprop ro.build.version.sdk | tr -d '\r')" = "$1"
test "$(device shell getprop ro.kernel.qemu | tr -d '\r')" = 1
device shell settings put global airplane_mode_on 1
device shell svc wifi disable
device shell svc data disable
device install -t -r apps/android/naxa-security/build/outputs/apk/debug/*.apk
device install -t -r apps/android/naxa-security/build/outputs/apk/androidTest/debug/*.apk
trap 'device uninstall cm.naxa.naxasecurity.test >/dev/null || :; device uninstall cm.naxa.naxasecurity >/dev/null || :' EXIT
device shell am instrument -w -r -e class cm.naxa.naxasecurity.VigilArchiveScopeTest,cm.naxa.naxasecurity.VigilInstitutionalSafTest cm.naxa.naxasecurity.test/androidx.test.runner.AndroidJUnitRunner >"$RUNNER_TEMP/check"
grep -E '^(OK \(|Tests run:|INSTRUMENTATION_STATUS: test=|[[:space:]]*at cm.naxa.naxasecurity.Vigil(ArchiveScope|InstitutionalSaf)Test)' "$RUNNER_TEMP/check" | cut -c1-156 | head -30 || :
sed -nE 's/^INSTRUMENTATION_STATUS: stack=([A-Za-z.0-9_$]+).*/ERROR \1/p' "$RUNNER_TEMP/check"
grep -Fq "OK (9 tests)" "$RUNNER_TEMP/check"
echo "VIGIL_LOCAL_ARCHIVE_API$1 OK 9"
