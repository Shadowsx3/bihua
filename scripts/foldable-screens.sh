#!/usr/bin/env bash
# Capture Play-ready foldable screenshots on the bihua_fold AVD.
# Produces 1:1 and 4:3 inner shots plus a 10:16 folded outer shot.
#
#   scripts/foldable-screens.sh [flutter|debug apk path]
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT/scripts/env.sh"
cd "$ROOT"

APK="${1:-composeApp/build/outputs/apk/debug/composeApp-debug.apk}"
OUT="$ROOT/store/play-assets/foldable"
mkdir -p "$OUT"

DEVICE=""
for serial in $(adb devices | awk 'NR>1 && $2=="device" {print $1}'); do
  name=$(adb -s "$serial" emu avd name 2>/dev/null | head -1 | tr -d '\r')
  case "$name" in
    *fold*) DEVICE="$serial"; break ;;
  esac
done
if [ -z "$DEVICE" ]; then
  echo "Starting bihua_fold..."
  "$ANDROID_HOME/emulator/emulator" -avd bihua_fold -no-snapshot-save -no-boot-anim >/tmp/bihua-fold.log 2>&1 &
  for _ in $(seq 1 120); do
    DEVICE=$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')
    [ -n "$DEVICE" ] && break
    sleep 2
  done
fi
[ -n "$DEVICE" ] || { echo "No foldable emulator available." >&2; exit 1; }

run() { adb -s "$DEVICE" "$@"; }
ui() { run shell uiautomator dump /sdcard/fold-ui.xml >/dev/null 2>&1; run shell cat /sdcard/fold-ui.xml; }
tap_text() {
  local text="$1"
  local xml bounds
  xml=$(ui)
  bounds=$(printf '%s' "$xml" | tr '>' '\n' | grep "text=\"$text\"" | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  [ -n "$bounds" ] || return 1
  set -- $bounds
  run shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  sleep 1
}

echo "Device: $DEVICE ($(run emu avd name | head -1))"
run install -r "$APK" >/dev/null
run shell am force-stop com.bassmd.bihua
run shell am start -n com.bassmd.bihua/.MainActivity >/dev/null
sleep 6
tap_text "Skip setup" || true
tap_text "Later" || true
tap_text "Home" || true

shoot() {
  local name="$1"
  sleep 1
  run exec-out screencap -p > "$OUT/$name.png"
  echo "  $name.png"
}

reset_size() { run shell wm size reset >/dev/null 2>&1 || true; }

# Unfolded: the true foldable inner display.
run emu unfold >/dev/null 2>&1 || true
reset_size
sleep 2
tap_text "Home" || true
shoot "fold-inner-home"

# 1:1 inner display.
run shell wm size 1840x1840
sleep 2
tap_text "Home" || true
shoot "fold-inner-1x1-home"

# 4:3 inner display.
run shell wm size 2208x1656
sleep 2
tap_text "Characters" || true
shoot "fold-inner-4x3-characters"

# Folded outer display, 10:16.
reset_size
run emu fold >/dev/null 2>&1 || true
sleep 2
tap_text "Home" || true
run shell wm size 1080x1728
sleep 2
tap_text "Home" || true
shoot "fold-outer-10x16-home"

# Restore the emulator.
reset_size
run emu unfold >/dev/null 2>&1 || true
echo "Wrote $OUT"
for f in "$OUT"/*.png; do sips -g pixelWidth -g pixelHeight "$f" 2>/dev/null | tail -2 | tr '\n' ' '; echo " $f"; done
