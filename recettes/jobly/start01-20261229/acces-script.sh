            run(){
              echo "BEGIN $1"
              timeout --kill-after=7s 195 adb shell am instrument -w -r -e edition "$kind" -e class "$pkg.${2:-JiaAccessTest}#$1" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" > "$RUNNER_TEMP/proof" || { echo "Instrumentation did not complete $1"; failed=1; }
              echo "CASE $kind $1"
              grep -Eo '^OK [(]1 tests?[)]|(C01StudioTest|OfferLabTest).kt:[0-9]+|[a-zA-Z]+Exception|[a-zA-Z]+Error' "$RUNNER_TEMP/proof" | head -10 || true
              adb logcat -d -s JiaQa:I | grep -E 'JU_|JIA_' | cut -c1-230 | tail -58 || true
              grep -Eq '^OK \(1 tests?\)' "$RUNNER_TEMP/proof" || failed=1
            }
            failed=${failed:-0}
            sleep 2
            if [[ "$1" == 26 ]]; then
            for file in bench.glb; do
              adb shell run-as "$pkg" mkdir -p files
              adb shell -T run-as "$pkg" sh -c "'cat > files/$file'" < "$RUNNER_TEMP/$file"
              adb shell run-as "$pkg" sha256sum "files/$file" | cut -d' ' -f1 | grep -F "$(sha256sum "$RUNNER_TEMP/$file"|cut -d' ' -f1)"
            done
            adb shell settings put global animator_duration_scale 1
              run c01 C01StudioTest
              tags='C01 light short rtl solo'
            else tags='before after short rtl solo'; fi
            adb shell settings put global animator_duration_scale 1
            run lab OfferLabTest
            for tag in $tags; do
              adb exec-out run-as "$pkg" cat "files/$tag.png" > "$RUNNER_TEMP/$tag-$1.png"
              [[ $(head -c8 "$RUNNER_TEMP/$tag-$1.png" | od -An -tx1 | tr -d ' ') == '89504e470d0a1a0a' ]] || { failed=1; rm -f "$RUNNER_TEMP/$tag-$1.png"; }
            done
            adb shell settings put global animator_duration_scale 1
            adb shell wm size 720x1440
            adb shell wm density 320
            sleep 3
            timeout --kill-after=7s 178 adb shell am instrument -w -r -e class "$pkg.JoblyStartTest" "$pkg.test/androidx.test.runner.AndroidJUnitRunner" > "$RUNNER_TEMP/startproof" || failed=1
            grep -Eo '^OK [(]7 tests[)]|[A-Za-z]+[.]kt:[0-9]+|[a-zA-Z]+Exception|[a-zA-Z]+Error|numtests=[0-9]+|test=[a-zA-Z]+' "$RUNNER_TEMP/startproof" | head -60 || true
            adb logcat -d -s StartQA:I | grep 'START01 ' | cut -c1-150 | tail -32 || true
            grep -Eq '^OK \(7 tests\)' "$RUNNER_TEMP/startproof" || failed=1
            for tag in fr0 fr1 fr2 fr3 fr4 ar0 ar1 ar2 ar3 ar4; do
              adb exec-out run-as "$pkg" cat "files/start-$tag.png" > "$RUNNER_TEMP/start-$tag-$1.png"
              [[ $(head -c8 "$RUNNER_TEMP/start-$tag-$1.png" | od -An -tx1 | tr -d ' ') == '89504e470d0a1a0a' ]] || { failed=1; rm -f "$RUNNER_TEMP/start-$tag-$1.png"; }
            done
            # Only the debug fixture is launched. No screenshots of the protected activity.
            adb shell am force-stop "$pkg"
            launch(){
              echo "START01_TIMING $1"
              adb shell am start -W -a android.intent.action.MAIN -n "$pkg/.NativeQaEntryActivity" > "$RUNNER_TEMP/launch"
              grep -E '^(Status:|LaunchState:|TotalTime:|WaitTime:|ThisTime:)' "$RUNNER_TEMP/launch"
              grep -q 'Status: ok' "$RUNNER_TEMP/launch" || failed=1
              sleep 3
              adb shell dumpsys activity activities > "$RUNNER_TEMP/activities"
              grep -E 'ResumedActivity|topResumedActivity' "$RUNNER_TEMP/activities" | grep -q 'com.jobly.android/.JoblyDeskActivity' || failed=1
              adb shell pidof "$pkg" | tr -d '\r' > "$RUNNER_TEMP/pid"
            }
            launch cold
            cp "$RUNNER_TEMP/pid" "$RUNNER_TEMP/coldpid"
            adb shell input keyevent KEYCODE_HOME
            sleep 2
            launch warm
            cmp "$RUNNER_TEMP/pid" "$RUNNER_TEMP/coldpid" && echo 'START01_PROCESS retained' || failed=1
            adb shell input keyevent KEYCODE_HOME
            sleep 1
            launch resume
            cmp "$RUNNER_TEMP/pid" "$RUNNER_TEMP/coldpid" && echo 'START01_RESUME retained' || failed=1