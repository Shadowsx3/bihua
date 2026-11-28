# App Store screenshots

Local, gitignored output lives in `.qa/ios/store/<device-slug>/`. Nothing here
is uploaded automatically.

## Capture

```sh
scripts/ios.sh build
scripts/ios-store-screens.sh "iPhone 17 Pro Max"
SEED_FROM="iPhone 17 Pro Max" scripts/ios-store-screens.sh "iPad Pro 13-inch (M5)"
swift tools/flatten-png.swift .qa/ios/store/*/*.png
scripts/verify-store-assets.sh
```

The script launches each screen with `-skip-onboarding -dismiss-tour`, an
explicit `-theme-light`/`-theme-dark`, and a real dictionary search
(`-dictionary-query love`). Both are needed: the simulator can keep an older
stored theme, and an empty Dictionary suggestion state is not a useful gallery
image.

## Set

- iPhone 6.9-inch: 1320×2868, 7 screens.
- iPad 13-inch: 2064×2752, the same 7 screens.
- Screens: Home, Characters, character detail, Dictionary, Practice, Progress,
  Settings.
- Each is a captioned card rendered from the real capture with
  `store/marketing/cards-store.html` into
  `store/appstore-assets/final-1.0/`. The App Store upload record is
  `docs/appstore-connect-assets.md`.

1320×2868 is the large-iPhone slot App Store Connect requires (the API calls
it `APP_IPHONE_67`); the 6.5-inch “medium” slot is optional and this project
does not need a second capture.

## Gate

`scripts/verify-store-assets.sh` checks:

- both device sizes exist, with all seven screens in both appearances;
- exact pixel dimensions;
- **no alpha channel** (App Store Connect refuses screenshots with alpha);
- Play phone/tablet counts and the three foldable shapes.

The capture is taken from the same source revision as the TestFlight build. If
app code changes after capture, re-run the whole flow — do not edit a PNG.
