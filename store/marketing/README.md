# Bihua 1.1.2 marketing sources (local only)

These are local review sources for the current store set. They are not part of
the app build.

## Sources

- `cards.html` — phone cards, 1080 × 1920. Use `?card=1` … `?card=8`.
- `cards-tablet.html` — tablet cards, 2560 × 1440. Use
  `?card=home|practice|characters|spell|progress|report`.
- `cards-fold.html` — fold cards, 2208 × 2208. Use
  `?card=home|practice|spell|progress|report|4x3|10x16`.
- `widget-card.html` — the real Today, Week ahead, and Word of the Day widget
  layouts, 1080 × 1920.
- `feature-graphic.html` — 1024 × 500 Play feature graphic.
- `mascot.png` — transparent pet art.

## Render

```sh
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

"$CHROME" --headless=new --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=1080,1920 \
  --screenshot=store/marketing/shot-1.png \
  "file://$PWD/store/marketing/cards.html?card=1"

"$CHROME" --headless=new --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=2560,1440 \
  --screenshot=store/marketing/tablet-shot.png \
  "file://$PWD/store/marketing/cards-tablet.html?card=home"

"$CHROME" --headless=new --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=2208,2208 \
  --screenshot=store/marketing/fold-shot.png \
  "file://$PWD/store/marketing/cards-fold.html?card=home"

"$CHROME" --headless=new --disable-gpu --hide-scrollbars \
  --force-device-scale-factor=1 --window-size=1080,1920 \
  --screenshot=store/marketing/widget-card.png \
  "file://$PWD/store/marketing/widget-card.html"
```

Copy the reviewed renders into `store/play-assets/` and then into
`store/play-assets/final-1.1.2/`. The Mnemonic palace is intentionally not
shown in any store image.
