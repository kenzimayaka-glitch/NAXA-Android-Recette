set -eu
api="$1"
test "$(adb shell getprop ro.build.version.sdk | tr -d '\r')" = "$api"
app=$(find app/build/outputs/apk/debug -name '*.apk' | head -1)
suite=$(find app/build/outputs/apk/androidTest/debug -name '*.apk' | head -1)
echo MN_INPUT "$api" "$(sha256sum "$app" | cut -d' ' -f1)" "$(sha256sum "$suite" | cut -d' ' -f1)"
for apk in "$app" "$suite"; do adb install -r "$apk" | grep -q Success; done
out="$RUNNER_TEMP/test-$api.txt"
adb shell am instrument -w -r -e class cm.naxa.mynaxa.HandoverDeltaTest cm.naxa.mynaxa.nativeqa.test/androidx.test.runner.AndroidJUnitRunner >"$out" 2>&1
python3 - "$out" "$api" <<'PY'
import re,sys
s=open(sys.argv[1]).read()
api=sys.argv[2]
expected={'servicesEnglishLight','servicesLostResponseIsReviewOnly','twoSitesArabicRtlDark'}
passed=set()
for section,code in re.findall(r'(.*?)INSTRUMENTATION_STATUS_CODE: (-?\d+)',s,re.S):
    match=re.search(r'INSTRUMENTATION_STATUS: test=(\w+)',section)
    if match and match.group(1) in expected and code!='1':
        name=match.group(1)
        print('MN_CASE',api,name,code)
        if code=='0':passed.add(name)
        else:
            print('MN_FAIL',api,re.findall(r'(?:\b\w+(?:Exception|Error)\b|[A-Za-z]+\.kt:\d+|Failed to perform|does not exist|not displayed|Cannot find)',section)[:16])
if passed != expected or 'OK (3 tests)' not in s:
    print('MN_COUNT',api,len(passed),'crash' if 'crashed' in s else 'check')
    sys.exit(1)
print('MN_PASS',api,3)
PY
