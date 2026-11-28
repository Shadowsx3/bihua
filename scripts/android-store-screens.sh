#!/usr/bin/env bash
# Capture Google Play phone/tablet screenshots from an installed build.
#
#   BIHUA_DEVICE=emulator-5554 scripts/android-store-screens.sh phone
#
# Writes to .qa/android/store/<profile>/.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT/scripts/env.sh"
cd "$ROOT"
PROFILE="${1:-phone}"
DEVICE="${BIHUA_DEVICE:-$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')}"
[ -n "$DEVICE" ] || { echo "No device." >&2; exit 1; }
OUT=".qa/android/store/$PROFILE"
mkdir -p "$OUT"
run() { adb -s "$DEVICE" "$@"; }
ui() { run shell uiautomator dump /sdcard/store-ui.xml >/dev/null 2>&1; run shell cat /sdcard/store-ui.xml; }
tap_text() {
  local xml bounds
  xml=$(ui)
  bounds=$(printf '%s' "$xml" | tr '>' '\n' | grep -F "text=\"$1\"" | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  [ -n "$bounds" ] || return 1
  set -- $bounds
  run shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  sleep 1
}
shoot() { sleep 1; run exec-out screencap -p > "$OUT/$1.png"; echo "  $1.png"; }

run shell am force-stop com.bassmd.bihua
run shell am start -n com.bassmd.bihua/.MainActivity >/dev/null
sleep 7
tap_text "Skip setup" || true
tap_text "Later" || true

tap_text "Home" || true
shoot "home"
tap_text "Characters" || true
shoot "characters"
tap_text "Practice" || true
shoot "practice"
tap_text "Progress" || true
shoot "progress"
tap_text "Settings" || true
shoot "settings"
tap_text "Home" || true
tap_text "Extra practice · Spell quest" || true
sleep 2
shoot "quest"
run shell input keyevent KEYCODE_BACK || true
sleep 1
tap_text "Characters" || true
# First character tile: open the first single-character grid label.
tap_text "爱" || true
sleep 2
shoot "character-detail"

echo "Wrote $OUT"
for f in "$OUT"/*.png; do sips -g pixelWidth -g pixelHeight "$f" 2>/dev/null | tail -2 | tr '\n' ' '; echo " $f"; done
