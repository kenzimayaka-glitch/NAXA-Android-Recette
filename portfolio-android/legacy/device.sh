#!/usr/bin/env bash
set -euo pipefail
failure=0
for trial in 26:fresh 26:upgrade 35:fresh 35:upgrade; do
  target=${trial%:*}
  mode=${trial#*:}
set +e
(
set +x
exec 3>&1 >/dev/null 2>&1
set -eu -o pipefail
umask 077
export LC_ALL=C
shopt -s nullglob
root=${RUNNER_TEMP:?}
input="$root/verified"
[[ -d $input && ! -L $input ]]
files=("$input"/*.apk)
(("${#files[@]}" > 0)) || exit 2
for file in "${files[@]}"; do
  [[ -f $file && ! -L $file && ${file##*/} =~ ^[a-z][a-z0-9-]{0,63}\.apk$ ]] || exit 2
done
work=$(mktemp -d "$root/smoke.XXXXXXXX")
cd "$work"
mkdir home avds
stage=SDK
finish() {
  rc=$?
  trap - EXIT
  set +e
  errors=0
  if ((rc != 0)); then errors=1; fi
  for file in "${files[@]}"; do
    slug=${file##*/}; slug=${slug%.apk}
    state=$stage
    if [[ -f "$work/$slug.status" ]]; then read -r state <"$work/$slug.status"; fi
    case "$state" in OK) ;; SDK|KVM|OFFLINE|BOOT|SIGNATURE|PACKAGE|INSTALL|LAUNCHER|START|PROCESS|CRASH|UNINSTALL|CHECK|TIMEOUT) errors=1;; *) state=CHECK; errors=1;; esac
    printf 'CODE %s %s API%s %s\n' "$slug" "$state" "$target" "$mode" >&3
  done
  if [[ -f markers ]]; then grep -Ex '[A-Za-z0-9_.]{3,55}' markers >&3; fi
  if [[ -f tags ]]; then grep -Ex '[a-z_]{2,38}' tags >&3; fi
  cd "$root"
  rm -rf -- "$work"
  exit "$errors"
}
trap finish EXIT
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
[[ -d $sdk && $sdk == /* ]]
export HOME="$work/home" ANDROID_USER_HOME="$work/home/.android" ANDROID_AVD_HOME="$work/avds"
export ANDROID_SDK_ROOT="$sdk" ANDROID_HOME="$sdk"
mkdir -p "$ANDROID_USER_HOME"
sdkbin="$sdk/cmdline-tools/latest/bin"
image=''
for level in "$target"; do
  for type in default google_apis; do
    if [[ -f "$sdk/system-images/android-$level/$type/x86_64/system.img" ]]; then
      image="system-images;android-$level;$type;x86_64"
      break 2
    fi
  done
done
need=()
if [[ -z $image ]]; then image="system-images;android-$target;google_apis;x86_64"; need+=("$image"); fi
[[ -x "$sdk/emulator/emulator" ]] || need+=(emulator)
[[ -x "$sdk/platform-tools/adb" ]] || need+=(platform-tools)
if (("${#need[@]}")); then
  timeout -k 10s 6m "$sdkbin/sdkmanager" --sdk_root="$sdk" "${need[@]}" </dev/null
fi
tools=$(find "$sdk/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
[[ -x $tools/apksigner && -x $tools/aapt ]]
timeout 90 "$sdkbin/avdmanager" create avd -n smoketest -k "$image" -p "$work/avds/smoketest.avd" <<<no
stage=KVM
[[ -c /dev/kvm && $EUID -ne 0 ]]
groups=$(id -G | tr ' ' ',')
if [[ ! -r /dev/kvm || ! -w /dev/kvm ]]; then
  [[ $(stat -c %G /dev/kvm) == kvm ]]
  groups="$groups,$(stat -c %g /dev/kvm)"
fi
device() { timeout -k 3s 70s "$sdk/platform-tools/adb" -s emulator-5554 "$@"; }
ready() {
  local serial
  serial=$(device shell getprop sys.boot_completed | tr -d '\r') || return 1
  [[ "$serial" == 1 ]]
}
run_one() {
  local apk=$1 slug=$2 pkg code before after prior meta
  pkg=$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" <("$tools/aapt" dump badging "$apk"))
  [[ "$pkg" =~ ^[a-zA-Z][a-zA-Z0-9_.]+$ ]]
  ! device shell pm path "$pkg" | grep -q '^package:' || return 1
  launch() {
    device shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p "$pkg" >start
    grep -q '^Status: ok' start
    sleep 4
    device shell pidof "$pkg" | grep -q '[0-9]'
    device logcat -d -b crash -b events -s am_anr:I am_crash:I AndroidRuntime:E >events
    if grep -Fq "$pkg" events; then return 1; fi
  }
  prior="$(dirname "$input")/prior.apk"
  if [[ $MODE == upgrade ]]; then
    device install --no-streaming "$prior" | grep -q '^Success'
    launch
    device shell dumpsys package "$pkg" >previous
    grep -m1 firstInstallTime= previous >before
    grep -m1 userId= previous >>before
    device install --no-streaming -r "$apk" | grep -q '^Success'
    device shell dumpsys package "$pkg" >current
    grep -m1 firstInstallTime= current >after
    grep -m1 userId= current >>after
    cmp before after
  else
    device install --no-streaming "$apk" | grep -q '^Success'
  fi
  code=$("$tools/aapt" dump badging "$apk" | sed -n "s/^package: .*versionCode='\([0-9]*\)'.*/\1/p")
  [[ $code =~ ^[0-9]+$ ]]
  device shell dumpsys package "$pkg" >meta
  grep -Eq "versionCode=$code([[:space:]]|$)" meta
  launch
  echo OK >"$slug.status"
}
offline() {
  set -eu -o pipefail
  umask 077
  local input=$1 tools=$2 target=$3 file slug actual
  sdk=$ANDROID_HOME
  [[ $(id -u) != 0 && $(ip -o link show | wc -l) == 1 ]]
  [[ -z $(ip route) && -z $(ip -6 route show default) ]]
  "$sdk/platform-tools/adb" start-server
  "$sdk/emulator/emulator" -avd smoketest -port 5554 -accel on -no-window -no-snapshot -no-boot-anim -noaudio -gpu swiftshader_indirect -camera-back none -camera-front none -cores 2 -memory 3072 </dev/null &
  child=$!
  trap 'device emu kill || :; kill "$child" || :; "$ANDROID_HOME/platform-tools/adb" kill-server || :' EXIT
  timeout 180 "$sdk/platform-tools/adb" -s emulator-5554 wait-for-device
  for ((n=0;n<90;n++)); do kill -0 "$child"; if ready; then break; fi; sleep 3; done
  ready
  actual=$(device shell getprop ro.build.version.sdk | tr -d '\r')
  [[ $actual == "$target" ]]
  if [[ $target == 26 ]]; then
    echo BOOT_CONFIG >diag
    device shell settings put global airplane_mode_on 1
    device shell settings put global wifi_on 0
    device shell settings put global mobile_data 0
    previous=$(device shell settings get global boot_count | tr -d '\r')
    [[ $previous =~ ^[0-9]+$ ]]
    echo BOOT_RESTART >diag
    device reboot
    sleep 10
    timeout 180 "$sdk/platform-tools/adb" -s emulator-5554 wait-for-device
    for ((n=0;n<90;n++)); do kill -0 "$child"; if ready; then break; fi; sleep 3; done
    ready
    [[ $(device shell getprop ro.kernel.qemu | tr -d '\r') == 1 ]]
    [[ $(device shell getprop ro.build.version.sdk | tr -d '\r') == 26 ]]
    current=$(device shell settings get global boot_count | tr -d '\r')
    [[ $current =~ ^[0-9]+$ && $current -gt $previous ]]
    echo BOOT_WAKE >diag
    device shell input keyevent KEYCODE_WAKEUP
    device shell input keyevent 82
    device shell settings put system screen_off_timeout 1800000
    device emu gsm data off
    sleep 8
    echo BOOT_NETWORK >diag
    [[ $(device shell settings get global wifi_on | tr -d '\r') == 0 ]]
    [[ $(device shell settings get global mobile_data | tr -d '\r') == 0 ]]
    device shell dumpsys connectivity | tr -d '\r' | awk '/Active default network:/{a++; if($NF!="none")bad++} /state: CONNECTED/{bad++} END{exit(a!=1||bad>0)}'
    for fam in -4 -6; do
      device shell ip "$fam" route show table main | tr -d '\r' | awk '$1=="default"||$1=="Error:"||$1=="RTNETLINK"{bad++} END{exit(bad>0)}'
    done
  else
    device shell cmd connectivity airplane-mode enable
    device shell svc wifi disable
    device shell svc data disable
    device shell svc power stayon true
    device shell wm dismiss-keyguard
  fi
  [[ $(device shell settings get global airplane_mode_on | tr -d '\r') == 1 ]]
  for file in "$input"/*.apk; do
    slug=${file##*/}; slug=${slug%.apk}
    printf 'TIMEOUT\n' >"$slug.status"
    run_one "$file" "$slug"
  done
}
declare -f device ready run_one offline >worker
printf '%s\n' 'MODE=$4; offline "$@"' >>worker
stage=OFFLINE
# Only loopback exists inside the isolated network namespace. Drop privileges before starting ADB.
sudo -n /usr/bin/unshare --net -- /usr/sbin/ip link set lo up
stage=BOOT
sudo -n /usr/bin/unshare --net -- /usr/bin/env -i PATH=/usr/sbin:/usr/bin:/sbin:/bin /bin/bash -c '
  set -eu
  /usr/sbin/ip link set lo up
  exec /usr/bin/setpriv --reuid="$1" --regid="$2" --groups="$3" --no-new-privs /usr/bin/env -i PATH="$4" HOME="$5" ANDROID_HOME="$6" ANDROID_SDK_ROOT="$6" ANDROID_AVD_HOME="$7" ANDROID_USER_HOME="$8" JAVA_HOME="$9" LC_ALL=C /usr/bin/timeout -k 20s 25m /bin/bash ./worker "${10}" "${11}" "${12}" "${13}"
' _ "$(id -u)" "$(id -g)" "$groups" "$PATH" "$HOME" "$sdk" "$ANDROID_AVD_HOME" "$ANDROID_USER_HOME" "${JAVA_HOME:-}" "$input" "$tools" "$target" "$mode" 3>&-
)
rc=$?
set -e
if [[ $rc != 0 ]]; then failure=1; fi
done
exit "$failure"
