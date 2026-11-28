#!/usr/bin/env bash
# Verify the App Store and Play screenshot sets before upload.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

fail=0
ok() { printf '  ok:   %s\n' "$1"; }
bad() { printf '  FAIL: %s\n' "$1"; fail=$((fail+1)); }
dims() { sips -g pixelWidth -g pixelHeight "$1" 2>/dev/null | awk '/pixelWidth/{w=$2}/pixelHeight/{h=$2}END{print w"x"h}'; }

echo "store asset check"

# iOS: 6.9-inch iPhone and 13-inch iPad.
IPHONE_DIR=".qa/ios/store/iPhone-17-Pro-Max"
IPAD_DIR=".qa/ios/store/iPad-Pro-13-inch-M5"
for dir in "$IPHONE_DIR" "$IPAD_DIR"; do
  if [ -d "$dir" ]; then
    count=$(find "$dir" -name '*.png' | wc -l | tr -d ' ')
    [ "$count" -ge 3 ] && ok "$dir has $count screenshots" || bad "$dir has only $count screenshots"
  else
    bad "missing $dir"
  fi
done

if [ -d "$IPHONE_DIR" ]; then
  for f in "$IPHONE_DIR"/*.png; do
    d=$(dims "$f")
    alpha=$(sips -g hasAlpha "$f" 2>/dev/null | awk '/hasAlpha/{print $2}')
    [ "$alpha" = "no" ] || bad "iPhone screenshot has alpha: $(basename "$f")"
    case "$d" in
      1320x2868|1290x2796|1284x2778) ok "iPhone 6.9 $d $(basename "$f")" ;;
      *) bad "iPhone screenshot $d $(basename "$f")" ;;
    esac
  done
fi
if [ -d "$IPAD_DIR" ]; then
  for f in "$IPAD_DIR"/*.png; do
    d=$(dims "$f")
    alpha=$(sips -g hasAlpha "$f" 2>/dev/null | awk '/hasAlpha/{print $2}')
    [ "$alpha" = "no" ] || bad "iPad screenshot has alpha: $(basename "$f")"
    case "$d" in
      2064x2752|2048x2732) ok "iPad 13 $d $(basename "$f")" ;;
      *) bad "iPad screenshot $d $(basename "$f")" ;;
    esac
  done
fi

# Play: phone, tablet, fold 1:1/4:3/10:16.
PLAY="store/play-assets/final-1.1.2"
if [ -d "$PLAY" ]; then
  phone=$(find "$PLAY" -name 'bihua-*-phone-*.png' | wc -l | tr -d ' ')
  tablet=$(find "$PLAY" -name 'bihua-*-tablet-*.png' | wc -l | tr -d ' ')
  [ "$phone" -ge 2 ] && ok "Play phone screenshots: $phone" || bad "Play phone screenshots: $phone"
  [ "$tablet" -ge 1 ] && ok "Play tablet screenshots: $tablet" || bad "Play tablet screenshots: $tablet"
  for f in "$PLAY"/bihua-*-fold-*.png; do
    [ -e "$f" ] || continue
    d=$(dims "$f")
    case "$d" in
      2208x2208|2400x1800|1080x1728|1200x1920|2160x2160|2048x1536) ok "fold $d $(basename "$f")" ;;
      *) bad "fold dimensions $d $(basename "$f")" ;;
    esac
  done
  one=$(find "$PLAY" -name '*fold*1x1*' | wc -l | tr -d ' ')
  fourthree=$(find "$PLAY" -name '*fold*4x3*' | wc -l | tr -d ' ')
  outer=$(find "$PLAY" \( -name '*fold*outer*' -o -name '*fold*10x16*' \) | wc -l | tr -d ' ')
  [ "$one" -ge 1 ] && ok "fold 1:1 present" || bad "fold 1:1 missing"
  [ "$fourthree" -ge 1 ] && ok "fold 4:3 present" || bad "fold 4:3 missing"
  [ "$outer" -ge 1 ] && ok "fold outer 10:16 present" || bad "fold outer 10:16 missing"
else
  bad "missing $PLAY"
fi


# Ready-to-upload Play folders: numbered filenames define the gallery order,
# and every asset must be flat RGB (Play rejects alpha like the App Store).
READY="store/play-assets/ready-1.1.2"
if [ -d "$READY" ]; then
  expect() { # $1 folder, $2 count
    n=$(find "$READY/$1" -maxdepth 1 -name '*.png' | wc -l | tr -d ' ')
    [ "$n" -eq "$2" ] && ok "ready $1: $n images" || bad "ready $1: $n images, expected $2"
  }
  expect 1-phone 7
  expect 2-tablet-10-inch 5
  expect 3-tablet-7-inch 5
  expect 4-foldable 3
  expect 5-graphics 2
  for f in "$READY"/*/*.png; do
    [ -e "$f" ] || continue
    alpha=$(sips -g hasAlpha "$f" 2>/dev/null | awk '/hasAlpha/{print $2}')
    [ "$alpha" = "no" ] || bad "ready asset has alpha: ${f#$READY/}"
  done
fi

[ "$fail" -eq 0 ] && echo "store assets ok" || { echo "$fail problem(s)"; exit 1; }
