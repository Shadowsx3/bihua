# Pre-launch report settings

## Test account credentials

Choose **Don't provide credentials**.

Bihua has no account or login. Every feature is available on first launch, and
the Robo script starts from a fresh install.

## Choose where pre-launch report starts

Leave **Deep link 1–3 blank**.

The Android app declares no deep-link intent filters. Adding a made-up link
would fail before the crawl starts. The main launcher entry point is already
crawled.

## Test your app in specific languages

Select **English (United States)** only.

The UI ships in English; the four courses are content, not translated
interfaces. Selecting Chinese/Japanese/Korean would run an English UI under a
different system locale and can produce localization noise rather than useful
crash coverage. Add languages only when the UI is actually translated.

## Control how pre-launch report explores your app

Upload:

```text
docs/prelaunch-bihua-robo.json
```

(or `store/robo/bihua-preflight.json`).

The script dismisses onboarding, opens Characters → Dictionary, opens
Characters → 爱 → Practice, opens Progress, then switches to Japanese and Korean
from Settings and opens Practice/Characters. Every action is optional, so a
changed label falls back to the normal crawl.

The JSON contains no screen coordinates. Actions match `contentDescription`,
`text`, or a regex, so the same script works on whatever devices Google picks.
It was rehearsed end to end with 19 taps and 0 skipped actions on:

| Device class | Rehearsal |
| --- | --- |
| Oldest supported Android | API 29, 1080×2400 |
| Entry 720p, 2 GB, 1.3× font | API 30, 720×1600 |
| Foldable | API 35, 2208×1840, folded and unfolded |
| Mainstream | API 35, 1080×2400 |

**Do not add a game loop.** Bihua is not a game and has no frame-driven loop.
