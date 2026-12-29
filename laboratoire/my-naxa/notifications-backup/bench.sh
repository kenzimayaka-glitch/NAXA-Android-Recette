set -eu
for app in kiosko widemeet; do
  apk=$(find app/mobile/build/outputs/apk/"$app"/debug -name '*.apk' | head -1)
  echo MN_APK "$1" "$app" "$(sha256sum "$apk" | cut -d' ' -f1)"
  adb install -r "$apk" | grep -q Success
done
python3 -B app/probe.py "$1"
