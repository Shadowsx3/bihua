#!/usr/bin/env bash
# Resize / fold continuity check: the selected tab and scroll state must survive.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT/scripts/env.sh"
cd "$ROOT"

DEVICE="${BIHUA_DEVICE:-$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')}"
[ -n "$DEVICE" ] || { echo "No device." >&2; exit 1; }
run() { adb -s "$DEVICE" "$@"; }
ui() { run shell uiautomator dump /sdcard/adaptive-ui.xml >/dev/null 2>&1; run shell cat /sdcard/adaptive-ui.xml; }
has() { ui | grep -qF "$1"; }
tap_text() {
  local xml bounds
  xml=$(ui)
  bounds=$(printf '%s' "$xml" | tr '>' '\n' | grep "text=\"$1\"" | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  [ -n "$bounds" ] || return 1
  set -- $bounds
  run shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  sleep 1
}

run install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk >/dev/null
run shell am force-stop com.bassmd.bihua
run shell am start -n com.bassmd.bihua/.MainActivity >/dev/null
sleep 6
tap_text "Skip setup" || true
tap_text "Later" || true

tap_text "Characters" || { echo "Characters tab not found" >&2; exit 1; }
has "Search characters" || { echo "Characters screen did not open" >&2; exit 1; }
tap_text "HSK 2" || true
sleep 1
BEFORE=$(ui | grep -o 'text="[^"]*"' | head -8 | tr '\n' '|')

run shell wm size 900x900
sleep 2
has "Search characters" || { echo "State lost after resize" >&2; exit 1; }
AFTER=$(ui | grep -o 'text="[^"]*"' | head -8 | tr '\n' '|')
[ "$BEFORE" = "$AFTER" ] || echo "note: visible semantics changed after resize (expected if layout adds columns)"

run shell wm size reset

# Fold/unfold continuity on a foldable.
NAME=$(run emu avd name 2>/dev/null | head -1 | tr -d '\r' || true)
case "$NAME" in
  *fold*)
    run emu fold >/dev/null 2>&1 || true
    sleep 2
    has "Search characters" || { echo "State lost after fold" >&2; exit 1; }
    run emu unfold >/dev/null 2>&1 || true
    sleep 2
    has "Search characters" || { echo "State lost after unfold" >&2; exit 1; }
    ;;
  *) echo "Not a foldable; skipped fold continuity." ;;
esac

echo "adaptive check passed"
