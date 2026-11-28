# Store reviewer packet

Two read-only reviewers will audit the app before submission. This packet is
the shared context so they review the product, not intentional scope decisions.

## Build

- Code: `2a2b906` (all parity batches merged; unit suites green;
  `make compliance` green against the fresh target-37 APK).
- iOS: current `ios/kmp` device build with ML Kit (`BIHUA_MLKIT=1`) for model
  download/recognition; simulator for the rest.
- Android: current `ios/kmp` debug APK, target API 37, installed on phone,
  tablet, and fold AVDs.
- Unit suites: Android + iOS green at this commit.

## Devices

| Reviewer | Devices |
|---|---|
| App Store | iPhone 17 Pro `D24CCEA9-1F9A-4CDB-84B6-F2E334D3A436`; iPad Pro 13-inch `145CA6E1-0ED8-4180-9BEA-B2F81177F89C` |
| Google Play | `voxbloom` emulator-5554, `bihua_tablet` emulator-5556, `bihua_fold` emulator-5558 |

The fresh APK is installed on all three Android emulators. The signed iOS
device build is installed on both real devices; unlock the iPad before launch.
Reviewers must not boot extra devices or run two heavy builds at once.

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
