#!/usr/bin/env bash
# Capture App Store screenshots from the current simulator build.
#
#   scripts/ios-store-screens.sh "iPhone 17 Pro Max"
#   scripts/ios-store-screens.sh "iPad Pro 13-inch (M5)"
#
# Writes to .qa/ios/store/<device-slug>/. Uses the installed state; pass
# SEED_FROM=<simulator name> to copy its app data first.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
. scripts/env.sh

DEVICE="${1:-iPhone 17 Pro Max}"
UDID=$(xcrun simctl list -j devices available | python3 -c '
import json,sys
name=sys.argv[1]
data=json.load(sys.stdin)["devices"]
for run,devices in data.items():
    for d in devices:
        if d["name"]==name and d["isAvailable"]:
            print(d["udid"]); raise SystemExit
raise SystemExit("no device "+name)
' "$DEVICE")
SLUG=$(printf '%s' "$DEVICE" | tr ' ()' '---' | tr -s '-' | sed 's/-*$//')
OUT=".qa/ios/store/$SLUG"
mkdir -p "$OUT"
APP="iosApp/DerivedData/Build/Products/Debug-iphonesimulator/Bihua.app"
[ -d "$APP" ] || { echo "Missing $APP; build first." >&2; exit 1; }

xcrun simctl boot "$UDID" 2>/dev/null || true
xcrun simctl bootstatus "$UDID" -b >/dev/null
xcrun simctl install "$UDID" "$APP"

if [ -n "${SEED_FROM:-}" ]; then
  SRC_UDID=$(xcrun simctl list -j devices available | python3 -c '
import json,sys
name=sys.argv[1]
data=json.load(sys.stdin)["devices"]
for run,devices in data.items():
    for d in devices:
        if d["name"]==name and d["isAvailable"]:
            print(d["udid"]); raise SystemExit
raise SystemExit(1)
' "$SEED_FROM")
  SRC=$(xcrun simctl get_app_container "$SRC_UDID" com.bassmd.bihua data 2>/dev/null || true)
  DST=$(xcrun simctl get_app_container "$UDID" com.bassmd.bihua data 2>/dev/null || true)
  if [ -n "$SRC" ] && [ -n "$DST" ]; then
    mkdir -p "$DST/Library/Application Support"
    cp -f "$SRC/Library/Application Support/"*.json "$DST/Library/Application Support/" 2>/dev/null || true
    echo "Seeded app data from $SEED_FROM"
  fi
fi

shoot() { # $1 name, $2 tab, $3 route
  local name="$1" tab="${2:-}" route="${3:-}"
  local MODE="${name%%-*}"
  xcrun simctl terminate "$UDID" com.bassmd.bihua 2>/dev/null || true
  local args=(-skip-onboarding -dismiss-tour -theme-"$MODE")
  [ -n "$tab" ] && args+=(-tab "$tab")
  [ -n "$route" ] && args+=(-push "$route")
  case "$name" in
    *-dictionary) args+=(-dictionary-query "${DICTIONARY_QUERY:-love}") ;;
  esac
  xcrun simctl launch "$UDID" com.bassmd.bihua "${args[@]}" >/dev/null
  sleep 8
  xcrun simctl io "$UDID" screenshot "$OUT/$name.png" >/dev/null 2>&1
  echo "  $name.png"
}

for mode in light dark; do
  xcrun simctl ui "$UDID" appearance "$mode"
  shoot "$mode-home" 0
  shoot "$mode-characters" 1
  shoot "$mode-practice" 2
  shoot "$mode-progress" 3
  shoot "$mode-settings" 4
  shoot "$mode-detail" "" "character/SIMPLIFIED:U+7231"
  shoot "$mode-dictionary" "" "dictionary"
done

echo "Wrote $OUT"
for f in "$OUT"/*.png; do sips -g pixelWidth -g pixelHeight "$f" 2>/dev/null | tail -2 | tr '\n' ' '; echo " $f"; done
