# App Store review findings — pass 2 (Bihua 1.0 (1))

Audit date: 28 November 2026. Second-pass adversarial review of the final signed
Debug device build (commit `c2e2388`, ML Kit enabled), read-only against the tree
and the installed apps. The repo HEAD moved to `493f5bf` during the audit; that
commit changes only `scripts/verify-store-assets.sh`, so the app source reviewed
is still `c2e2388`.

**Verdict: not ready for submission.** The product itself is substantially
better than the first pass — the live privacy/support pages, field labels, the
44 pt Dictionary target, the backup confirmation, and the character-detail
redesign all landed, and the final build passed eleven targeted
iPhone-simulator UI tests.
Submission is still blocked by release assets: there is no Release archive/IPA
(P0), all 28 App Store screenshots have an alpha channel and will be refused by
App Store Connect (P0), one iPad gallery image is an error state (P1), and
the ML Kit privacy report still cannot be produced from an archive (P1).

## Build and devices

| Item | Value |
|---|---|
| Binary | Bihua 1.0 (1), `com.bassmd.bihua`, iOS 18.0+, iPhone/iPad |
| Installed build | Signed **Debug** device build with ML Kit (`BIHUA_MLKIT=1`), app code at `c2e2388`; `iosApp/DerivedData/Build/Products/Debug-iphoneos/Bihua.app` is dated 28 Nov 07:39 |
| Real iPhone | iPhone 17e, iOS 27.2, `00008150-00013D8E1453401C` |
| Real iPad | iPad (9th generation), iOS 27.2, `00008030-000318521413C02E`, unlocked, left on Home |
| Simulators | iPhone 17 Pro `D24CCEA9-1F9A-4CDB-84B6-F2E334D3A436` (booted for this pass, stopped afterwards); iPad Pro 13-inch `145CA6E1-0ED8-4180-9BEA-B2F81177F89C` (was already booted) |
| Evidence | `.qa/review-ios-pass2/` |

The real devices cannot be driven by XCUITest or a HID bridge in this
environment: the device test runner still fails with “Timed out while enabling
automation mode,” and `devicectl` has no touch injection. Interactive AX/UI work
was therefore done on the matching simulator build; real-device captures are
used for the iPad layout, ML Kit model state, and the installed app. The shared
Compose UI is the same; the simulator build has no ML Kit engine.

## Counts

| Severity | Count | IDs |
|---|---:|---|
| P0 | 2 | P2-01, P2-02 |
| P1 | 2 | P2-03, P2-04 |
| P2 | 10 | P2-05 … P2-14 |
| **Total** | **14** | |

Five P2 items (P2-10 … P2-14) are verification/release-proof gaps rather than
confirmed product defects; they are counted because the first-submission gate
still depends on them.

## First-pass status

| First pass | Status in pass 2 |
|---|---|
| iOS-01 live privacy/support describe a pre-ML-Kit build | **Fixed.** Live pages deployed and iOS-aware. |
| iOS-02 no App Store screenshots | **Replaced by a worse asset problem.** Assets now exist in both required sizes, but all have alpha and one iPad image is an error state. |
| iOS-03 no Release archive/IPA; Debug only | **Still open (P0).** |
| iOS-04 AX5 Home/Settings/Characters/lesson | **Fixed for Home, Settings, and the lesson.** Characters retains one layout defect at AX5 (P2-07). |
| iOS-05 ML Kit privacy manifest / App Privacy evidence | **Partially fixed.** The app manifest now declares all four rows. The ML Kit frameworks still ship no manifest and no archive privacy report exists (P2-04). |
| iOS-06 ASC App Privacy/age/DSA/review notes | **Reported entered by the owner** in `docs/night-status.md`; not independently verifiable from the tree (P2-14). |
| iOS-07 unlabeled search/report fields | **Fixed.** |
| iOS-08 Dictionary toolbar 36×36 pt | **Fixed.** |
| iOS-09 character-detail pill wall | **Fixed.** |
| iOS-10 duplicate backup message | **Fixed in source**; the Data section no longer renders the page banner. |
| iOS-11 copyright mismatch | **Fixed.** |
| iOS-12 iPad Settings behind overflow | **Still open, confirmed on the real iPad** (P2-05). |
| iOS-13 ML Kit recognition/offline | **Partially fixed** — model state is proven; recognition and offline first run are not (P2-11). |
| iOS-14 backup round-trip/malformed file | **Partially fixed** — export/import/PDF flows pass; round-trip and malformed rejection are not executed (P2-12). |
| iOS-15 residual controls | **Closed on iPhone** by the targeted tests and the 73/77 full-suite record; iPad full-suite state is still not green (P2-10). |
| iOS-16 VoiceOver/contrast/multitasking evidence | **Still open** (P2-13). |

## Findings

### P2-01 — No Release archive or IPA; the installed build is Debug

- **Severity:** P0
- **Category:** release
- **Guideline:** ARC 2.1, 2.5.1; R-1/R-2/R-3
- **Device/build:** installed iPhone/iPad build, signed Debug with ML Kit.
- **Reproduce:**
  ```
  test -d build/ios            # absent
  find . -name '*.xcarchive'   # none
  find . -name '*.ipa'         # none
  ```
  The installed container is a Debug build (`Bihua.debug.dylib`); the local
  `Debug-iphoneos` product is not an App Store archive.
- **Expected:** a Release archive built from `c2e2388`, signed with an App Store
  distribution profile, exported and uploaded.
- **Actual:** only a Debug device build exists. `docs/night-status.md` records
  the export failure (`No Accounts` / no distribution private key). No archive
  means no combined privacy report and no submittable build.
- **Why it blocks:** App Review cannot receive a Debug build; this is the hard
  first-submission gate.
- **Evidence:** `.qa/review-ios-pass2/evidence-summary.txt`,
  `docs/night-status.md`, `docs/apple-guidelines.md` R-1/R-2.
- **Fix:** install the distribution identity, archive Release with
  `BIHUA_MLKIT=1`, run the privacy report, upload, TestFlight, then submit.

### P2-02 — Every App Store screenshot has an alpha channel

- **Severity:** P0
- **Category:** metadata / release
- **Guideline:** App Store screenshot specifications (“Images can’t include
  alpha channels or transparencies”); ARC 2.3.3; M-5/M-6
- **Device/screens:** `.qa/ios/store/iPhone-17-Pro-Max/` and
  `.qa/ios/store/iPad-Pro-13-inch-M5/`.
- **Reproduce:**
  ```
  for f in .qa/ios/store/*/*.png; do sips -g hasAlpha "$f"; done
  ```
- **Expected:** flat RGB/JPEG assets with no alpha channel.
- **Actual:** **28 of 28 PNGs report `hasAlpha: yes`**. They look opaque, but
  the alpha channel is present in the file. App Store Connect refuses such
  uploads with “Images can’t include alpha channels or transparencies.”
- **Why it blocks:** the screenshot slots cannot be filled, so the version
  cannot be submitted even after the archive is fixed.
- **Evidence:** `.qa/review-ios-pass2/alpha-check.txt`.
- **Fix:** flatten every selected image (JPEG, or PNG with alpha removed) and
  re-run the upload check. Add an alpha assertion to
  `scripts/verify-store-assets.sh`.

### P2-03 — iPad “detail” store screenshots show an error state

- **Severity:** P1
- **Category:** metadata / screenshots
- **Guideline:** ARC 2.3.3 (accurate metadata); M-6 (screenshots show the app in
  use)
- **Device/screens:** iPad Pro 13-inch store set, `light-detail.png` and
  `dark-detail.png`.
- **Reproduce:** open `.qa/ios/store/iPad-Pro-13-inch-M5/light-detail.png` (or
  the dark file).
- **Expected:** a real character detail, ideally the two-pane selection used on
  iPad.
- **Actual:** both images show a pushed “Details” page with the message
  **“That character is not in this course.”** The capture script hard-codes
  `character/SIMPLIFIED:U+7231`, but the iPad was seeded with the Japanese
  course, so the route resolves to nothing. The light and dark iPad detail
  assets are unusable.
- **Why it matters:** this is a visible App Store gallery image that advertises
  an error, and it proves the screenshot set was not checked before hand-off.
  It is a release-asset failure, not an app crash.
- **Evidence:** `.qa/ios/store/iPad-Pro-13-inch-M5/light-detail.png`,
  `dark-detail.png`, `scripts/ios-store-screens.sh:68-77`.
- **Fix:** seed the course used by the route, or derive the character id from the
  active course; recapture both appearances and inspect every image for
  “not in this course,” empty states, and loading spinners.

### P2-04 — ML Kit privacy manifest/archive report still incomplete

- **Severity:** P1
- **Category:** privacy / release
- **Guideline:** L-9/R-8 (third-party SDK manifests and archive privacy report);
  App Privacy details
- **Device:** built device app with ML Kit.
- **Reproduce:**
  ```
  /usr/libexec/PlistBuddy -c 'Print :NSPrivacyCollectedDataTypes' \
    iosApp/DerivedData/Build/Products/Debug-iphoneos/Bihua.app/PrivacyInfo.xcprivacy
  find iosApp/DerivedData/Build/Products/Debug-iphoneos/Bihua.app -name '*.xcprivacy'
  ```
- **Expected:** the archive privacy report covers the four declared rows, and
  any ML Kit SDK on Apple’s required list has its own manifest/signature.
- **Actual:** the **app** manifest now correctly declares all four rows:
  Other Diagnostic Data, Device ID, Product Interaction, Other Usage Data
  (not linked, not tracking, App Functionality + Analytics). That part of the
  first-pass finding is fixed. However, the ML Kit framework bundles still
  contain **no** `PrivacyInfo.xcprivacy`; the only third-party data declaration
  remains GoogleDataTransport’s “Other Diagnostic Data.” There is still no
  archive, therefore no combined privacy report and no ITMS-91053/91056 check.
- **Why it matters:** upload processing can still reject or warn on a missing
  SDK manifest, and the four App Privacy rows are not evidenced by an archive
  report.
- **Evidence:** `iosApp/Bihua/PrivacyInfo.xcprivacy`,
  `iosApp/DerivedData/Build/Products/Debug-iphoneos/Bihua.app`,
  `.qa/review-ios-pass2/evidence-summary.txt`.
- **Fix:** after P2-01, run the Xcode privacy report, confirm the ML Kit SDK
  version’s manifest/signature, and resolve any ITMS warning before upload.

### P2-05 — iPad 9th gen hides Settings behind the tab overflow

- **Severity:** P2
- **Category:** design / discoverability
- **Guideline:** HIG Tab bars; D-1/D-11; ARC 2.1
- **Device/screen:** real iPad 9th generation (810 pt portrait), Home and
  Settings; also the 13-inch simulator for comparison.
- **Reproduce:** launch Bihua on the real iPad in portrait. The top tab bar shows
  **Home, Characters, Practice, Progress, then a chevron**; Settings is not a
  visible tab. Launch directly to Settings: the page opens, but the tab bar still
  shows the same four tabs and no selected item.
- **Expected:** every top-level destination is visible, or Settings is clearly
  signposted and the current destination is indicated.
- **Actual:** Settings — the only route to Data/backup, Writing/model status,
  and About — is hidden behind the system chevron at 810 pt. On the 13-inch
  (1032 pt) all five tabs fit. The chevron is the native overflow affordance,
  so Settings is reachable, but the screen gives no “Settings” label and no
  selected-tab state while Settings is open.
- **Why it matters:** a reviewer or learner can reasonably conclude Settings is
  missing. This is the same first-pass iOS-12, now confirmed on the real device.
- **Evidence:** `.qa/review-ios-pass2/ipad-real-home-portrait.png`,
  `ipad-real-settings-portrait.png`, `ipad-real-characters-portrait.png`;
  `.qa/ios/store/iPad-Pro-13-inch-M5/light-home.png` (13-inch all five visible).
- **Fix:** use a sidebar or a compact layout that keeps all five destinations
  visible at 810 pt; alternatively, move Settings to a clearly labelled
  navigation-bar item. Re-test the chevron menu contents on a real iPad once
  automation is available.

### P2-06 — iPad Home leaves a large empty lower area

- **Severity:** P2
- **Category:** design / first impression
- **Guideline:** HIG Layout; D-10/D-11
- **Device/screen:** real iPad 9th gen portrait Home (empty/new state) and iPad
  Pro 13-inch store `light-home.png`.
- **Reproduce:** launch on the real iPad (a resume card is present) or inspect
  the 13-inch store capture (no resume card). The two-column cards stop around
  62% of the real iPad screen, or the top ~37% of the 13-inch store capture,
  leaving the lower third/half as background.
- **Expected:** the available iPad space is used for the dashboard, or the
  content is deliberately centered/scaled for the larger canvas.
- **Actual:** content is top-aligned and ends early; the 13-inch capture is
  mostly empty background. This is not a broken flow, but it hurts the first
  impression and makes the store screenshot look unfinished.
- **Evidence:** `.qa/review-ios-pass2/ipad-real-home-portrait.png`;
  `.qa/ios/store/iPad-Pro-13-inch-M5/light-home.png`.
- **Fix:** use a three-column/denser dashboard at ≥1000 pt, or a vertically
  balanced layout that fills the iPad canvas.

### P2-07 — AX5 Characters: “Learning” chip overlaps the Filters button

- **Severity:** P2
- **Category:** accessibility / layout
- **Guideline:** HIG Accessibility; A-1/A-3
- **Device/screen:** iPhone 17 Pro simulator, Characters, AX5
  (`-font-scale 3.12`).
- **Reproduce:**
  ```
  xcrun simctl launch <udid> com.bassmd.bihua \
    -skip-onboarding -dismiss-tour -theme-light -font-scale 3.12 -tab 1
  ```
  Dump the AX tree and inspect the chip row.
- **Expected:** the status chips scroll within their own viewport and never
  overlap the Filters control; the filter button remains a separate 44 pt
  target.
- **Actual:** the AX frame of “Learning” is `x=218.7, width=127.3` (maxX 346);
  the “Filters” button is `x=330, width=52` — a **16 pt overlap**. Visually
  “Learning” is cut to “Learni” at the right edge and sits under the filter
  circle. The row is horizontally scrollable, but there is no edge fade or
  affordance, and the two controls share a hit region.
- **Why it matters:** the first-pass fix removed the three-row wrap, but the
  replacement row still clips a primary filter at the largest supported size.
- **Evidence:** `.qa/review-ios-pass2/ax5-characters.png`,
  `ax-ax5-characters.txt`; compare `ax5-home.png`, `ax5-settings.png`, and
  `ax5-review.png`, which are now clean.
- **Fix:** give the scroll row end padding equal to the filter button plus gap,
  or place the filter button on its own row at AX sizes; re-check A-3.

### P2-08 — Store screenshot set does not match the listing and shows clipped/empty states

- **Severity:** P2
- **Category:** metadata / screenshots
- **Guideline:** ARC 2.3.3; M-2/M-6
- **Device/screens:** `.qa/ios/store/` both sets; `store/ios-listing.md`
  “Screenshots” and “What’s new.”
- **Reproduce:** compare the listing text with the files.
- **Expected:** the listing’s promised “Home, review, dictionary, characters,
  practice, stroke order, Progress” set, captured from the final build, with
  populated states.
- **Actual:**
  - The set has Home, Characters, Detail, Practice, Progress, Settings, and
    Dictionary. It has **no review and no stroke-order screenshot**; the listing
    promises both.
  - `light-dictionary.png` is an empty search state (suggestions only), not a
    dictionary result.
  - Several images end with a row clipped by the floating tab bar (Home’s
    Study tools, Detail’s “Skip today,” Progress’s HSK 5/6 rings).
  - The iPhone set was captured at 07:22, before the final app-code commit
    `e150f25` (07:25) and the final simulator build (07:28). The only shared-UI
    change after capture is dialog pluralization, so the screens are visually
    current, but they are not literally from the frozen build. The iPad set was
    captured at 07:33–07:36 after the final commit.
  - The iPhone set is 6.9-inch large-display (1320×2868); the current Apple help
    page names the iPhone with Dynamic Island **medium** display
    (1206×2622/1179×2556) as the required slot. Confirm App Store Connect
    accepts and scales the large set, or add a medium capture.
- **Why it matters:** the gallery should show the app at its best and match the
  submitted metadata; two of these defects are already release blockers
  (P2-02/P2-03), and the rest are fix-before-submission polish.
- **Evidence:** the two store directories, `store/ios-listing.md:106-114`, and
  the file timestamps in `.qa/review-ios-pass2/evidence-summary.txt`.
- **Fix:** recapture from the final build after flattening; use a populated
  dictionary search and a populated Progress/Home; include review and stroke
  order or update the listing to match the actual set.

### P2-09 — Live support page says “Start over” clears notes; the app keeps them

- **Severity:** P2
- **Category:** support / privacy accuracy
- **Guideline:** ARC 1.5/L-3 (support must be current); L-12
- **Device/screen:** public `https://shadowsx3.github.io/bihua/support.html`,
  linked from Settings → About → Support.
- **Reproduce:** open the live support page, “Start over” section; compare with
  Settings → Data → Start over and with `IosProgressStore.resetLearning()`.
- **Expected:** the public support text describes the shipped behavior.
- **Actual:** the live page says Start over “clears reviews, notes, and the
  schedule.” The app’s confirmation dialog says notes, study lists, and settings
  are kept, and `resetLearning()` preserves `file.notes`, mnemonics, palace,
  quest state, and settings while clearing cards/reviews/XP. The live page
  understates the app and contradicts the in-app dialog.
- **Why it matters:** a public support page that misdescribes data deletion is a
  trust/support accuracy issue, though not a privacy rejection on its own.
- **Evidence:** `.qa/review-ios-pass2/support-live.html`;
  `composeApp/src/iosMain/kotlin/com/bassmd/bihua/progress/IosProgressStore.kt:540-550`;
  `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/SettingsScreen.kt:635-650`.
- **Fix:** update the support page to say Start over clears cards, reviews, XP,
  word-practice entries, and confusion records but keeps notes, study lists,
  hooks, reasons, settings, and downloaded models; uninstall removes everything.

### P2-10 — iPad full suite is not green; two targeted geometry tests fail on stale selectors

- **Severity:** P2 (verification gap)
- **Category:** test evidence
- **Guideline:** P-1; first-submission gate A/D
- **Device/screen:** iPad Pro 13-inch simulator, final sim build.
- **Reproduce:** run the existing XCTest bundle with
  `-only-testing` for the four iPad tests (see `uitest-ipad.log`).
- **Expected:** the iPad suite passes end to end on the final build.
- **Actual:** two-pane selection and rotation **passed (2/2)**. The Settings and
  Progress bottom-chrome tests **failed (2/2)**. The failure frame shows the
  About row and the Progress PDF card well above the bottom edge, so the app’s
  safe area is intact; the assertions are looking for the old labels
  (“Export progress PDF”) or a bottom `UITabBar` that iPadOS 26 does not draw.
  The docs already flag this geometry helper as an iPad test issue. The
  68-journey iPad suite has still not been re-run on the final build.
- **Why it matters:** the iPad release proof is incomplete; do not treat the
  iPad suite as green.
- **Evidence:** `.qa/review-ios-pass2/uitest-ipad.log`,
  `ipad-test-summary.txt`, `ipad-settings-failure-frame.png`,
  `ipad-progress-failure-frame.png`; `docs/ios-qa-findings.md:177-191`.
- **Fix:** update the test helper for iPad’s top tab bar and the new PDF label,
  then run all 77 tests on iPad; do not change the app to satisfy a stale
  selector.

### P2-11 — ML Kit recognition and offline first run still not executed

- **Severity:** P2 (verification gap)
- **Category:** completeness
- **Guideline:** P-1/P-6; R-5
- **Device/screen:** real iPad 9th gen, Settings → Writing; device data
  container.
- **What is proven:** the real iPad shows “Simplified handwriting — Ready on
  this device and works offline,” and the ML Kit cache contains the downloaded
  zh-Hani model (`7.4 MB` unzipped plus the 5 MB download). The simulator
  correctly degrades when no engine is present.
- **Not verified:** an actual recognition result on device, the failed-download/
  retry branch, and a clean first run with no network. The `ink-check-*.json`
  files in the container are **request** payloads (strokes), not results; no
  “Reads as” capture exists in this pass. The previous XCUITest runner still
  cannot enable automation mode, so the real-device stroke test remains
  unexecuted.
- **Why it matters:** the review notes promise the optional model and offline
  use; the model state is honest, but the end-to-end claim is still evidence-
  only.
- **Evidence:** `.qa/review-ios-pass2/ipad-real-writing.png`,
  `ipad-mlkit-files.txt`, `ipad-container/ink-check-*.json`,
  `docs/ios-qa-findings.md` (device runner failure).
- **Fix:** on the final Release/TestFlight build, draw one real character,
  confirm “Reads as …,” turn off Wi-Fi and retry the model download, then do the
  clean first-run journey offline.

### P2-12 — Backup export and import pass, but round-trip and malformed-file rejection are unverified

- **Severity:** P2 (verification gap)
- **Category:** completeness
- **Guideline:** P-1; first-submission gate A
- **Device/screen:** iPhone 17 Pro simulator, Settings → Data.
- **What is proven (this pass):** four targeted XCTest cases passed:
  `testBackupExportOpensTheShareSheet`, `testBackupImportOpensTheFilePicker`,
  `testProgressPdfOpensTheShareSheet`, and `testWordOfTheDayOpensWordPractice`.
  The worksheet screen also renders a real 12-character/3-page sheet. The
  duplicate “Backup ready” message is removed at the source: the page banner is
  suppressed on the Data section and only the Data card renders the message.
- **Not verified:** importing a real exported backup on a second install and
  comparing progress/settings/lists, and feeding a truncated/malformed backup to
  confirm it is rejected without data loss. The new round-trip unit tests are in
  the tree but were not executed in this read-only pass.
- **Evidence:** `.qa/review-ios-pass2/uitest-run.log`,
  `uitest-summary.txt`, `p2-worksheet.png`; `SettingsScreen.kt:1091`.
- **Fix:** run the export → reinstall → import round-trip and a malformed-file
  rejection on the final build; keep the JSON artifacts.

### P2-13 — VoiceOver, Increase Contrast/Bold Text, and Split View/Stage Manager are still unrecorded

- **Severity:** P2 (verification gap)
- **Category:** accessibility / iPad
- **Guideline:** A-1–A-6; D-10/D-11; HIG Accessibility
- **What is proven:** all four primary text fields now expose names
  (“Search settings,” “Search characters,” “Search dictionary,” “Your words”);
  the Dictionary toolbar target is 44×44; AX5 Home/Settings/lesson no longer
  split words or hide the primary action; light/dark captures are legible;
  iPad two-pane and rotation work.
- **Not verified:** a real VoiceOver walkthrough (rotor, custom actions, focus
  order, sheets), Increase Contrast/Bold Text/Button Shapes, and Split View/
  Stage Manager resizing. The iPad 9th gen does not support Stage Manager; the
  simulator has no input path for creating a Split View in this environment.
- **Why it matters:** no Accessibility Nutrition Label should be claimed until
  these pass, and the first-submission gate still lists them.
- **Evidence:** `.qa/review-ios-pass2/ax-*.txt`, `ax5-*.png`,
  `.qa/ios/store/*/dark-*.png`,
  `.qa/review-ios-pass2/device-xctest-error.txt`.
- **Fix:** record the full pass on the final build and attach it to the gate.

### P2-14 — App Store Connect declarations are reported, not evidenced in the tree

- **Severity:** P2 (verification gap)
- **Category:** metadata / release
- **Guideline:** L-5/L-13/M-4/M-9; first-submission gate B/D
- **What the tree says:** `docs/night-status.md` says the owner entered App
  Privacy, age 13+, and DSA trader; `store/ios-listing.md` has the matching
  answers; `docs/apple-guidelines.md` still marks App Privacy/age/DSA as
  **Verify**.
- **Not verified:** the actual App Store Connect record (four App Privacy rows,
  13+ with Infrequent/Mild Sexual Content and Nudity, Shared Location/Dating
  No, trader status/EU contact, review notes). No screenshot or export of the
  submitted answers is in the tree.
- **Why it matters:** these declarations are required before submission and are
  not provable from the binary.
- **Evidence:** `docs/night-status.md`, `store/ios-listing.md:79-104`,
  `docs/apple-guidelines.md` L-5/M-4/L-13/M-9.
- **Fix:** capture the submitted ASC answers and attach them to the release
  evidence before upload.

## What passed in this pass

### Targeted XCTest (installed simulator build)

Eleven iPhone 17 Pro tests passed with 0 failures
(`.qa/review-ios-pass2/uitest-run.log`, `uitest-run2.log`, `uitest-run3.log`):

- `testFirstRunOnboardingReachesHome`
- `testHomeStartsAReviewAndGradesIt` (lesson, grade, relaunch/resume)
- `testHomeVacationPausesAndEndingItRestoresTheQueue` (Settings → Study,
  Home vacation state, end-vacation confirmation, queue restored)
- `testCharactersSearchFiltersTheGrid`
- `testQuestHidesTabChromeAndRestoresIt`
- `testDictionarySearchesTheOfflineWords`
- `testReviewGradeUndoRestoresTheCard`
- `testWordOfTheDayOpensWordPractice`
- `testBackupExportOpensTheShareSheet`
- `testBackupImportOpensTheFilePicker`
- `testProgressPdfOpensTheShareSheet`

iPad Pro 13-inch: two-pane selection and rotation passed
(`testIpadCharactersTwoPaneSelectsInPlace`,
`testIpadCharactersTwoPaneRotatesToLandscape`). The two bottom-chrome tests
failed on stale selectors, not on a visible safe-area defect (see P2-10).

### Interactive/screenshot checks

- **Onboarding:** fresh install, all eight pages rendered (welcome, loop,
  course, pace, brush, recall, pet, backup); Skip/Later/Open Data settings
  present; the packet’s “five pages, pace/brush/recall deferred” is stale.
- **Home/resume/vacation:** “Continue your lesson” with Resume/Discard; at AX5
  the heading wraps at word boundaries, the card is not clipped, and
  Resume/Discard remain above the floating tab bar. Vacation was toggled through
  Settings → Study, Home showed “Reviews are paused” / “Vacation,” and ending
  it restored the queue and “Learn 5 new” (test passed).
- **Lesson:** Meet/Trace/Write, grade buttons, “Next: trace”; at AX5 the close
  button and “Lesson 1 of 5” do not overlap and the primary action is visible.
- **Practice / word practice:** canvas, guide/order, sheet/change; word
  practice opens from Word of the Day (test) and the direct route is not a real
  entry point.
- **Characters:** grid, search, filters, grouped levels, two-pane on iPad,
  detail with one primary Practice, 2×2 tools, Manage list, Details rows.
- **Dictionary:** offline search for “love” passed (test); the field is labelled
  “Search dictionary” and the suggestion state renders.
- **Compare:** 爱 page with trace playback and “Add a character to compare.”
- **Quest:** full-screen gate/card and tab-chrome restore (test).
- **Progress/PDF:** cards and PDF export share sheet (test).
- **Settings/report:** all sections render; report composer fields; search
  labels; model status on the real iPad.
- **Worksheet:** real 12-character/3-page sheet with Share/Save to Files.
- **Light/dark:** store dark set and light captures; contrast is legible.
- **Localization/first impression:** no Android/Play copy in the iOS UI or
  captured screens; no mature glosses visible.

### iPad-specific

- Two-pane Characters on the real iPad 9th gen portrait; selection and detail
  visible.
- 13-inch landscape: all five tabs visible, grid + detail preserved.
- Safe areas: real iPad status bar/top tab bar clear the content; Settings
  “About” row and Progress PDF card sit well above the bottom edge (failure
  frames confirm).
- The 9th-gen iPad’s 810 pt width hides Settings behind the native chevron
  (P2-05); the 13-inch 1032 pt width does not.
- Multitasking: Split View/Stage Manager not verified in this environment.

## Metadata and asset check

- **Live URLs:** privacy, support, and terms return 200. The deployed privacy
  and support pages now describe ML Kit, the optional ~20 MB model, and both
  platforms (first-pass iOS-01 fixed). The support page still has the Start over
  wording defect (P2-09).
- **Privacy manifest:** the built device app’s `PrivacyInfo.xcprivacy` declares
  the four ML Kit rows, not linked/not tracking, App Functionality + Analytics;
  `NSPrivacyTracking` false and no tracking domains. Third-party ML Kit
  manifests and the archive report remain open (P2-04).
- **Binary metadata:** 1.0 (1), iOS 18.0+, iPhone/iPad, `© 2026 Jose Manuel
  Buslon`, `ITSAppUsesNonExemptEncryption=false`, no camera/mic/location/photo
  permission strings; only notifications. The 1024 icon is opaque.
- **Store screenshots:** 1320×2868 iPhone (6.9-inch) and 2064×2752 iPad
  (13-inch), 14 per device (light/dark). They show the iOS app, the final
  character-detail design, and no Android/Play imagery or mature glosses. They
  are not submittable as-is: alpha channel (all), iPad detail error (2), and
  quality/list mismatches (P2-08).
- **Copyright:** listing and `Info.plist` now both say “© 2026 Jose Manuel
  Buslon” (first-pass iOS-11 fixed).
- **App Privacy/age/DSA:** local documents consistent; ASC entry reported but
  not independently verified (P2-14).

## Context notes (not defects)

- The reviewer packet’s “iPad Characters uses a pushed detail” is stale; the
  installed build has a real two-pane grid + detail at ≥700×600.
- The packet’s “iOS onboarding has five pages” is stale; the build has eight.
- No widgets, sync, accounts, cloud, ads, IAP, auto-backup, or rate row is
  intentional scope. This pass did not count their absence as a defect.
- The iPad 9th gen is a 10.2-inch device; it cannot supply the 13-inch
  screenshot slot. The store set correctly used the iPad Pro 13-inch simulator.
- Real-device XCUITest still cannot enable automation mode; that is an
  environment limitation, not an app crash. It is why the real device was used
  for static captures and the simulator for interaction.
- The repo HEAD moved to `493f5bf` during the audit; it changes only the store
  asset script, not app code.

## Verdict

**Not ready for submission.** The final app is stable and the first-pass
product defects are largely fixed, but four release gates remain:

1. **P0 —** no Release archive/IPA; the installed build is Debug.
2. **P0 —** all 28 App Store screenshots have an alpha channel and will be
   refused by App Store Connect.
3. **P1 —** the iPad detail gallery image shows “That character is not in this
   course.”
4. **P1 —** no archive privacy report / ML Kit manifest evidence.

After those, fix the iPad Settings discoverability and Home empty-space issues,
the AX5 Characters chip overlap, the support-page reset wording, and finish the
iPad full suite, ML Kit/offline recognition, backup round-trip, and
VoiceOver/contrast evidence. Then recapture the gallery from the final Release
build and submit.
