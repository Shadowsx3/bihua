# Tester device coverage

30 closed testers, 29 unique models (Infinix X6833B and Galaxy S938B each
appear twice).

## What the list contains

| Class | Models | Notes |
| --- | --- | --- |
| Foldable | Galaxy Z Fold5 (SM-F946B) | 2208×1840 unfolded |
| Oldest supported Android | Galaxy S9 (SM-G960U1) | Android 10 / API 29, 4 GB, 1440×2960 |
| Entry 720p | Gtel Infinity Alpha, Casper VIA M35, likely OPPO PKC110 | 720×1600, 4 GB, PowerVR-class GPU |
| Android 11 entry | Gtel Infinity Alpha, Infinix Note 12 (X663), Nokia XR20, Redmi Note 11 | API 30 at launch |
| Mainstream 64-bit | Pixel 7a, Galaxy S22/S23/S25/S26-class, Note 20, Z Fold5, moto g54/g64/edge 60 fusion, Nothing A142, POCO, OPPO, Redmi, Xiaomi, Infinix Note 30/40 | Android 13–16, 1080p+ |

No tablet is in the tester list.

## Classes rehearsed on the release APK

| Class | Rehearsal device | Result |
| --- | --- | --- |
| Oldest supported Android | API 29, 1080×2400 | Robo script 19/19 taps, 0 skipped |
| Entry 720p / 2 GB | API 30, 720×1600, 2 GB RAM | 19/19 taps, 0 skipped |
| Entry 720p / 2 GB / large text | Same, font scale 1.3× | 19/19 taps, 0 skipped |
| Foldable | API 35, 2208×1840 | 19/19 taps; fold/unfold kept the activity alive, no crash |
| Mainstream | API 35, 1080×2400 | 19/19 taps, 0 skipped |
| Newest API | API 37, wide/rotated layout | 19/19 taps, 0 skipped |
| API 36 | 1080×2400 | Release smoke passed earlier |

The Robo script uses only accessibility labels (`contentDescription`, `text`,
regex), never screen coordinates, so the same file is valid on every geometry
above.

## Residual risk

- **32-bit-only OS.** The Gtel Infinity Alpha has a 64-bit Helio A20, but some
  entry OEMs ship 32-bit userspace. The AAB is `arm64-v8a` only. Do not add
  `armeabi-v7a` from a model name alone. Check Play Console → device catalog,
  or have that tester report `Build.SUPPORTED_ABIS`. Only if it reports
  `armeabi-v7a` without `arm64-v8a`, build and test a v7a variant.
- **PowerVR GE8320.** Gtel and Casper use this GPU; it cannot be emulated on
  Apple Silicon. Compose rendering is exercised, but not this exact driver.
- **OEM firmware.** One UI, XOS, ColorOS, HyperOS, My UX, and Gtel/Nokia stock
  builds cannot be reproduced locally. Background/notification guards are in
  code, but real OEM killers need tester confirmation.
- **Physical hardware.** Stylus pressure, palm rejection, thermal throttling,
  and real battery behavior still need a hands-on pass.
