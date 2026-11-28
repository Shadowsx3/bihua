# Overnight status — 28 Nov 2026

No uploads or submissions. This is the working log for the morning hand-off.

## Store reviews

- App Store: 3 P0 / 4 P1 / 9 P2. Live privacy/support pages fixed and deployed;
  app privacy manifest now declares the four ML Kit rows; ASC privacy, age 13+,
  and DSA trader entered by the owner.
- Google Play: 1 P0 / 2 P1 / 8 P2. P0 word-practice selector fixed; search
  rotation, screenshots, Pinyin, touch target, reminders, deletion wording, sync
  error, lesson check, onboarding footer fixed and merged.

## Fixed overnight

- iOS “today” new-character count now honors the 4am day boundary.
- Android character-grid reset no longer scrolls before first layout.
- iOS AX5 layout, search/report accessible names, 44pt Dictionary target, and
  duplicate backup confirmation (`f92c398`).
- Google Play findings batch (`790764d`): word-practice selector, search
  rotation, Pinyin, touch target, reminders, sync error, lesson check,
  onboarding footer, Play screenshots.
- Bidirectional backup: Android imports a real iOS backup (settings, profile,
  lists, cards, history, notes, quest, mnemonics, palace, word practice,
  confusions, XP) and iOS imports the Android round-trip (`ec31386`).
- iOS character detail redesign (`b67b2e0`): one primary Practice, 2×2 tools,
  Manage list, Details rows; iPad two-pane preserved.
- Play screenshot set copied to `store/play-assets/upload-1.1.2/`.
- App Store/Play screenshot capture scripts added.
- Play upload hold and first-submission gate documented.

## Running

- Full Android release QA: smoke, full phone/tablet/fold journeys, widgets,
  sync, offline, notifications, model, compliance.
- Full iOS UI suite on iPhone + iPad.

## Still queued

- iOS character-detail redesign (one primary, tools grid, Manage list).
- Final iOS screenshots (6.9″ + 13″), archive/privacy report.
- Second App Store + Play reviewer pass on the final build.
- Android widgets/sync smoke; iOS 18 / Android 17 evidence if runtimes exist.
- Final AAB + archive prepared, not uploaded.

## iOS signing blocker

`scripts/ios-archive.sh` built the Release archive but export failed:

```
error: exportArchive No Accounts
error: exportArchive No signing certificate "iOS Distribution" found
```

A valid Team Store provisioning profile for `com.bassmd.bihua` exists in Xcode,
but its distribution private key is not in this keychain. An archive/IPA cannot
be exported until the developer signs into Xcode with the distribution identity
or supplies the App Store Connect issuer ID for the existing API key.

## TestFlight upload — 28 Nov 08:08

The distribution certificate and App Store profile were created through the
App Store Connect API (admin key `HM4T2LU99K`, issuer
`d9189924-bbf1-4751-8303-c35ef0040af1`), then the Release archive exported and
uploaded:

- IPA: `/tmp/bihua-asc-archive/export/Bihua.ipa` (55 MB)
- Delivery UUID: `150b8498-d248-41ab-9f31-742b8f01c5a5`
- `altool`: **UPLOAD SUCCEEDED**
- No App Store review submission was made.

Wait for processing, then install via TestFlight/internal testers and keep the
version in the “Ready to Submit” state until the developer approves submission.

## Second store passes and final polish — 28 Nov, afternoon

### Reviewers

- App Store pass 2: 2 P0 / 2 P1 / 10 P2 (`docs/appstore-review-findings-pass2.md`).
  Closed: Release archive/IPA, screenshot alpha, iPad detail error, privacy
  evidence. Design P2s (Characters chrome, AX5 chips, iPad Settings, iPad Home)
  fixed in `feat/ipad-design` and merged.
- Play pass 2: 0 P0 / 2 P1 (release collateral) / 2 P2
  (`docs/play-review-findings-pass2.md`). Closed both P1s: target-37 AAB rebuilt
  and staged in `store/play-assets/final-1.1.2/`, runbook and screenshots pointed
  at the final set with refreshed hashes.

### App fixes after the passes

- Android: window follows the current paper, so a theme-changing backup import
  no longer leaves white bar icons on cream (`0c238ef`). Spell-quest night strip
  painted behind the system bars; the light-theme quest no longer shows a cream
  band with white icons (`f17644c`).
- iOS spell quest: a grimoire gift starts drawing at once. The faint full
  character flash and the pre-roll scan/veil are gone; the circle stays empty
  until the first stroke (`76cc41a`). iPadOS 26 glass tab platter is hidden with
  the tab bar so it cannot linger over the quest intro.
- iOS: design pass — Characters root owns its title and a 44pt Dictionary,
  AX5 chips never collide with Filters, iPad sidebar keeps all five
  destinations visible at 810pt, iPad Home fills the canvas (`04a6a9f`).

### Evidence

- iPhone 17 Pro full UI suite on `e150f25`: 73 passed, 0 failed, 4 skipped
  (all 77 executed).
- iPad full suite on the suite build: 78 executed, 76 passed, 2 failed. Both
  re-ran green on the final build after the tab-chrome and gift fixes
  (`testCharacterDetailBottomClearsTheFloatingTabBar`,
  `testGiftFinishesDrawingItsGuide`).
- Android + iOS unit suites green; `make play-audit` target 37 green;
  `scripts/verify-store-assets.sh` green.
- App Store gallery replaced with 7 captioned cards per size, all `COMPLETE`
  (`docs/appstore-connect-assets.md`).
- Play: 7 captioned phone cards, 5 captioned tablet cards, 3 fold captures,
  refreshed 1024×500 feature graphic and 512 icon.

### Artifacts

- TestFlight build 1.0 (1): `150b8498-d248-41ab-9f31-742b8f01c5a5`, valid.
- Build 2 (1.0 (2)): TestFlight, delivery
  `549b85f8-ca56-4046-af36-c27ffe0f0a25`.
- Build 3 (1.0 (3)): TestFlight, delivery
  `5c982ae0-2d46-4290-83c3-d57cb9460a19`; attached to version 1.0. Adds the
  one-back-per-page navigation, full-width iPad lesson, and stable quest gate.
- Play AAB `5d44979b…`, versionCode 23, target 37, signed; re-cut after the
  status-bar, quest-strip, and gift fixes. Landing APK `02853317…`.
- No App Store review submission and no Play review submission.


## Navigation, iPad layout, and metadata — 28 Nov, evening

- One back control per page on iOS. Paper check, word practice, drawing drill,
  and the mnemonic studio hide the native bar and use their own back/close.
  Compare now draws its own back and close; the native bar is hidden. Practice
  keeps the native back but drops the duplicated title. Report keeps the native
  title and back plus its own Cancel.
- The lesson/review route is no longer capped at 900dp, so the iPad spread fills
  the canvas instead of leaving a hard paper edge inside the decorated
  background.
- The quest gate copy no longer changes when the ink-model check resolves; the
  intro renders once and stays put.
- App Store Connect: copyright set to “© 2026 Jose Manuel Buslon”, release type
  set to manual, build 1.0 (2) attached, and both creative assets uploaded —
  product page header 3840×1646 and search results 2880×1920, placed `ACTIVE`.

## Quest chrome — device-confirmed

- On the real iPhone (iOS 27) the floating glass tab platter lingered as a
  blurred bubble for about a second after tapping Spell quest. The simulator's
  iOS 26.5 shell does not draw the same platter, so it never reproduced there.
- `applyChrome` now hides every chrome ancestor of the tab bar below the
  controller's own view while an immersive screen is open, and restores them on
  return.
- Installed on the real iPhone and confirmed fixed by the owner.
- Build 4 carries the fix for TestFlight and App Review: delivery
  `bf9395bf-eb0d-455c-a658-d461d2d75495`, VALID, attached to version 1.0.

## Paper check back arrow — real bug found by the suite

- After the native bar was hidden on Paper check, its in-content back arrow was
  wired to the default no-op on iOS; only the X closed the page. The two suite
  failures led back to this.
- `IosShell` now passes `onBackToCharacter = { onPop() }` for both `paper/` and
  `paper-list/`.
- The family `Compare both` test now waits for the scroll to settle before the
  tap, and retries once.
- Both tests re-ran green on iPhone 17 Pro and iPad Pro 13. TestFlight build 5
  carries the fix.

- Build 5 (`f7e0b627-d36e-4066-b497-7f06983072be`) is VALID and attached to
  version 1.0; it includes the Paper check back-arrow fix.

## App Store submission — 28 Nov 19:13 UTC

- Version 1.0, build 5 (`f7e0b627-d36e-4066-b497-7f06983072be`), manual release.
- Review submission `641800e4-28f5-40e6-859b-6fff8e4f9cf5`, state
  **WAITING_FOR_REVIEW**.
- Before submitting: name/SKU, Education category, 12+/13+ rating, third-party
  content rights, privacy policy URL, privacy choices URL (added), support and
  marketing URLs, 14 screenshots, product-page header, search-results asset,
  review notes, no sign-in, and build 5 valid.
- The app will not go live on approval because the release is manual.

## Post-submission fixes — queued for 1.0.1

App Store 1.0 (build 5) is frozen in review. These fixes are for the next
update, not a new submission:

- **Spell quest Cast** now enters the busy state before the recognition
  coroutine starts, disables Cast and Undo/Clear, and shows a spinner plus
  “Reading your ink…”. A second tap cannot start a second cast.
- **Lesson “Next”** has the same 350 ms guard as the grade row, so a double tap
  cannot skip the trace step.
- **All iOS back/close buttons** share a 400 ms pop guard, so a double tap
  cannot pop the page underneath.
- **iOS native chrome** (tab bar, navigation bars, iPad sidebar, back chevrons)
  now resolves its tint against the chosen app theme rather than the system
  trait, verified with app-light/system-dark and app-dark/system-light.
- Audited other async actions: word-practice check, quest Walk on, and lesson
  grades already had guards; Android bottom bar icons were verified in dark.
