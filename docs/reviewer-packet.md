# Store reviewer packet

Two read-only reviewers will audit the app before submission. This packet is
the shared context so they review the product, not intentional scope decisions.

## Build

- Code: `328fc4f` (all store-pass fixes merged; TestFlight build 5 and the
  target-37 AAB are cut from this tree).
- iOS: version 1.0 build 5, submitted for App Review on 28 November 2026
  (`WAITING_FOR_REVIEW`, manual release); it links ML Kit. The simulator build
  has no ink engine.
- Android: target API 37 release candidates; debug APK installed on the phone,
  tablet, and fold AVDs.
- Unit suites: Android + iOS green; `make compliance` and `play-audit` green.
- Screenshots and the product-page header/search assets are uploaded and
  processed.

## Devices

| Reviewer | Devices |
|---|---|
| App Store | iPhone 17 Pro `D24CCEA9-1F9A-4CDB-84B6-F2E334D3A436`; iPad Pro 13-inch `145CA6E1-0ED8-4180-9BEA-B2F81177F89C` |
| Google Play | `voxbloom` emulator-5554, `bihua_tablet` emulator-5556, `bihua_fold` emulator-5558 |

The APK is installed on the Android emulators. TestFlight build 3 is available
for both real devices; unlock the iPad before launch. Reviewers must not boot
extra devices or run two heavy builds at once.

## App state

- First run: complete onboarding, then review Home, a lesson, Practice, word
  practice, Characters, dictionary, Compare, Progress, Settings, quest.
- Populated state: grade a few cards, add a study list, export a backup, make a
  report draft, then relaunch.
- Reset: Settings → Data → Start over, or uninstall the app.

## Intentional scope (not defects)

- No widgets, sync, accounts, cloud, analytics, ads, IAP, or auto-backup.
- Rate row is absent until an App Store record exists.
- iOS progress/worksheet PDFs are simpler than Android’s rich report.
- iPad Characters uses a pushed detail, not a two-pane grid.
- iOS onboarding has welcome/loop/course/pet/backup; pace/brush/recall pages are
  deferred.
- Quest ambient soundscape and Apple Pencil pressure are deferred.
- XP is global across scripts, matching Android.
- Mature dictionary entries are off by default and gated.
- The handwriting check is evidence only; the learner grades.

## Known open evidence

- Full AX5/VoiceOver/TalkBack pass is not recorded.
- Android fold/tablet journeys and the iPad UI suite were interrupted.
- Fold/multi-window continuity and foldable Play screenshots are pending.
- Archive privacy report and ML Kit manifest/signature check are pending.

## App Store Connect

- App Privacy answered (ML Kit diagnostics/identifiers/usage, not linked,
  not tracking).
- Age rating 13+ answered.
- DSA trader status and EU contact answered.
- Remaining: screenshots, archive/upload, final review notes.

## Reviewer output

Write `docs/appstore-review-findings.md` or `docs/play-review-findings.md`:

- severity P0/P1/P2
- guideline/policy reference
- screen + device + build
- reproduction and expected vs actual
- evidence path under `.qa/review-ios/` or `.qa/review-android/`

Do not edit app code. Do not archive, upload, or change store metadata.
