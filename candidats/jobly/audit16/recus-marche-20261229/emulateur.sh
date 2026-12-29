#!/usr/bin/env bash
set -euo pipefail
test "$GITHUB_ACTIONS" = true
test "$GITHUB_REPOSITORY_ID" = 1514636164
test "$RUNNER_ENVIRONMENT" = github-hosted
test "$GITHUB_RUN_ATTEMPT" = 1
[[ "$1" == 26 || "$1" == 35 ]]
[[ "$(adb devices | awk 'NR>1&&NF{print $1}')" =~ ^emulator-[0-9]+$ ]]
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
test "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" = "$1"
lab="$RUNNER_TEMP/jobly-revue"
sha256sum -c "$lab/apks.sha256"
adb install -t "$lab/debug.apk"
adb install -t "$lab/tests.apk"
pkg=com.jobly.android
failed=0
for name in profileHeadroom noUnverifiedJia partialDenial unconfirmedRetryOnly undisclosedMode partnerExpiryAndSections passiveRecruiter; do
  echo "Jobly API$1 $name"
  report="$lab/$1-$name"
  timeout --kill-after=7s 130 adb shell am instrument -w -r -e class "$pkg.Variants16Test#$name" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" > "$report" 2>&1 || failed=1
  grep -Eo '^OK [(]1 tests?[)]|Variants16Test.kt:[0-9]+|[a-zA-Z]+Exception|[a-zA-Z]+Error' "$report" | head -10 || true
  grep -Eq '^OK \(1 tests?\)' "$report" || failed=1
done
exit "$failed"
