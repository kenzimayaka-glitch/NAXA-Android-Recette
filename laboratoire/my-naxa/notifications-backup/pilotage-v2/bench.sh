set -eu
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1 || test "$(adb shell getprop ro.boot.qemu | tr -d '\r')" = 1
apk=$(find app/mobile/build/outputs/apk/debug -name '*.apk' | head -1)
echo MN_APK "$1" widemeet-pilot "$(sha256sum "$apk" | cut -d' ' -f1)"
adb install "$apk" | grep -q Success
python3 -B app/probe.py "$1"
