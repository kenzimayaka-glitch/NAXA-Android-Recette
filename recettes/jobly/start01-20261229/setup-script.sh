          lab="$RUNNER_TEMP/isolated"
          git apply "$lab/start.diff" 2>>"$lab/build.log"
          cp "$lab/JoblyFamilyLaunch.kt" apps/android/app/src/main/java/com/jobly/android/
          cp "$lab/JoblyStartTest.kt" apps/android/app/src/androidTest/java/com/jobly/android/
          cp "$lab/JiaStage.kt" "$lab/JiaPresence.kt" apps/android/app/src/main/java/com/jobly/android/
          dir=apps/android/app/src/main/res/drawable-nodpi
          for blob in jobly_start_family jobly_start_jour jobly_start_nuit; do
            base64 -d "$lab/$blob.b64" > "$dir/$blob.webp"
          done
          sha256sum "$dir"/jobly_start*.webp
          python "$lab/geometry.py" "$lab/JoblyFamilyLaunch.kt" "$dir/jobly_start_family.webp" 2>>"$lab/build.log"
          grep -q 'android:name=".JoblyDeskActivity"' apps/android/app/src/publicRc/AndroidManifest.xml
          grep -q FLAG_SECURE apps/android/app/src/main/java/com/jobly/android/JoblyDeskActivity.kt
          # The existing debug-only trampoline forwards MAIN. Release manifests and security flags stay untouched.
          sed -i 's/JoblyDeskActivity::class.java))/JoblyDeskActivity::class.java).setAction(android.content.Intent.ACTION_MAIN))/' apps/android/app/src/debug/java/com/jobly/android/NativeQaEntryActivity.kt
          grep -q ACTION_MAIN apps/android/app/src/debug/java/com/jobly/android/NativeQaEntryActivity.kt
          export OPENBLAS_NUM_THREADS=1
          lab="$RUNNER_TEMP/isolated"
          python -m pip install --only-binary=:all: --disable-pip-version-check 'numpy==2.3.5' 'scipy==1.17.0' 'Pillow==13.0.0' cryptography -q
          python "$lab/study.py" "$PWD" "$RUNNER_TEMP/bench.glb" > "$lab/scene.log" 2>&1 || { grep -Eo 'line [0-9]+|[a-zA-Z]+Error:' "$lab/scene.log" | head -12; exit 1; }
          grep -E '^STUDY [0-9]+ [0-9a-f]{64} [0-9 ]+$' "$lab/scene.log"
          echo "f9b669ecb1442fbccdc9f6f9c02a5d522b0dd17f928ce5a1bf10b5425d1c8958  $RUNNER_TEMP/bench.glb" | sha256sum -c -
          cp "$lab/C01StudioTest.kt" "$lab/OfferLabTest.kt" apps/android/app/src/androidTest/java/com/jobly/android/
          sed -i 's#<application #<uses-permission xmlns:tools="http://schemas.android.com/tools" android:name="android.permission.INTERNET" tools:node="remove"/><application #' apps/android/app/src/debug/AndroidManifest.xml
          python - <<'PY'
          from pathlib import Path
          base=Path("apps/android/app/src")
          s=(base/"main/java/com/jobly/android/TalentOfferContent.kt").read_text()
          idx=s.index("private val breaks")
          (base/"androidTest/java/com/jobly/android/Legacy.kt").write_text(s[:idx]+"internal object Legacy {\n"+s[idx:]+"\n}\n")
          PY