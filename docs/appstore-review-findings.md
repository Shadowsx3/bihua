# App Store review findings — Bihua 1.0 (1)

Audit date: 28 November 2026. Reviewer: adversarial first-submission pass against
Apple's App Review Guidelines and the current HIG.

**Verdict: not ready for first submission.** The installed build is stable and
the core study loop works, but three hard submission gates are open (stale public
legal/support pages, no App Store screenshots, no Release archive) and the
Dynamic Type story collapses at AX5.

## Build and devices

| Item | Value |
|---|---|
| Binary | Bihua 1.0 (1), `com.bassmd.bihua`, iOS 18.0+, iPhone/iPad |
| Installed build | Signed **Debug** device build with ML Kit (`BIHUA_MLKIT=1`), commit `398a128`; the app bundle is dated 27 Nov 23:19 |
| Real iPhone | iPhone 17e, iOS 27.2, `00008150-00013D8E1453401C` |
| Real iPad | iPad (9th generation), iOS 27.2, `00008030-000318521413C02E` |
| Simulators used for input/AX | iPhone 17 Pro (26.5), iPad Pro 11-inch (26.5), iPad Pro 13-inch (26.5) |
| Evidence | `.qa/review-ios/` (gitignored) |

The real iPhone and iPad cannot be driven by idb (no accessibility service on
device), so every interactive reproduction below was run on the matching
simulator build; screenshots of the same screens were captured on the real
iPhone/iPad where the native build mattered (ML Kit readiness, iPad two-pane,
rotation). The simulator renders the same shared Compose UI; the material
difference is that the simulator build has no ML Kit engine.

The automated XCUITest pass (6/6) on iPhone 17 Pro simulator is separate evidence
and is consistent with this audit. It did not cover AX5, VoiceOver, iPad, or
metadata. This is **not** a claim that every visible control was tapped: the
residual set is listed in iOS-15, and the real-device first run and iPad UI suite
remain outstanding.

## Severity

- **P0** — plausibly blocks first submission or creates a privacy/metadata
  rejection. Fix before upload.
- **P1** — major guideline/usability failure or release/declaration gap. Fix
  before submission.
- **P2** — polish, accessibility hardening, or a verification gap. Fix or
  explicitly accept with a reason.

## Counts

| Severity | Count | IDs |
|---|---:|---|
| P0 | 3 | iOS-01, iOS-02, iOS-03 |
| P1 | 4 | iOS-04, iOS-05, iOS-06, iOS-07 |
| P2 | 9 | iOS-08 … iOS-16 |
| **Total** | **16** | |

## Top blockers

1. **iOS-01 (P0, privacy/metadata):** the live privacy policy and live support
   page both say the iOS build has no ML Kit and no handwriting-model download.
   The installed build contains ML Kit, downloads the model, and Settings →
   Writing says “Ready on this device and works offline.” This is the page the
   app links from About and the URL in the listing.
2. **iOS-02 (P0, metadata):** there are no App Store screenshots in the tree —
   no 6.9-inch iPhone, no 13-inch iPad, no light/dark set. The listing claims
   “Real captures from the frozen build,” but `.qa/ios/store/` does not exist.
3. **iOS-03 (P0, release):** no Release archive or IPA exists (`build/ios` is
   absent) and the installed build is a Debug build. It cannot be uploaded as
   submitted.
4. **iOS-05 (P1, privacy/release):** the ML Kit frameworks ship no
   `PrivacyInfo.xcprivacy`; the only bundled data declaration is
   GoogleDataTransport’s “Other Diagnostic Data.” The four App Privacy rows
   claimed in the listing are not represented beyond that one diagnostic row,
   and the archive privacy report is unavailable.
5. **iOS-04 (P1, accessibility):** at AX5 the Home greeting and Settings title
   split mid-word, the lesson Resume card is pushed below the fold, Discard sits
   under the floating tab bar, and Characters/Settings chrome consumes the
   screen. The primary actions are no longer comfortably reachable.

---

## Findings

### iOS-01 — Live privacy and support pages describe a pre-ML-Kit iOS build

- **Severity:** P0
- **Category:** privacy / metadata
- **Guideline:** ARC 5.1.1(i), 5.1.2, 2.3, 1.5; App Privacy details
- **Devices/screens:** iPhone 17e and iPad 9th gen: Settings → About → “Privacy
  policy” and “Send feedback”/Support; also the App Store Connect privacy and
  support URLs in `store/ios-listing.md`.
- **Build:** installed 1.0 (1), debug device build with ML Kit.
- **Reproduce:**
  1. Open <https://shadowsx3.github.io/bihua/privacy.html> (the URL the app
     opens from About).
  2. Read the lead and “Handwriting model download” section: “The first iOS build
     does not include ML Kit,” “The first iOS release does not link ML Kit,”
     “Handwriting model download, Android only.”
  3. Open <https://shadowsx3.github.io/bihua/support.html>: “There is no
     handwriting-model download in the first iOS build.”
  4. Compare with the binary: `Bihua.app` contains
     `MLKitDigitalInkRecognition_resource.bundle`; the device data container has
     `Library/Application Support/com.google.mlkit.vision.digitalinkrecognition`
     with downloaded Chinese models; Settings → Writing says “Simplified
     handwriting — Ready on this device and works offline”; About says
     “Handwriting runs on-device with ML Kit, which may send limited diagnostics
     and usage analytics.”
- **Expected:** the public privacy policy and support page describe the shipped
  iOS app, including ML Kit, the optional ~20 MB model download, and the
  diagnostics/identifiers/usage rows declared in App Privacy.
- **Actual:** both public pages describe an older iOS build without ML Kit. The
  local files `docs/privacy.html` and `docs/support.html` are already corrected
  (“both platforms”, “On Android and iOS, Bihua includes Google ML Kit”) but the
  deployed GitHub Pages copies are not. The local listing already flags “Deploy
  the iOS-aware privacy page” as open.
- **Why it blocks:** ARC 5.1.1 requires an accurate privacy policy; ARC 2.3
  requires metadata to match the binary. A reviewer reading the in-app policy
  will see a direct contradiction with About, the listing review notes, and App
  Privacy. This is a plausible privacy rejection and a trust failure.
- **Evidence:** `.qa/review-ios/privacy-live.html`,
  `.qa/review-ios/privacy-evidence.txt`, `.qa/review-ios/support-live.html`,
  `.qa/review-ios/support-evidence.txt`, `.qa/review-ios/mlkit-device.txt`,
  `.qa/review-ios/shots/iphone-tour-10.png`,
  `.qa/review-ios/shots/iphone-writing-light.png`,
  `.qa/review-ios/shots/ipad-settings-writing.png`.
- **Fix:** deploy the committed `docs/privacy.html` + `docs/support.html` and
  verify the live pages (cache-bust) before upload; then re-check the App Store
  Connect URLs. No app change.

### iOS-02 — No App Store screenshots for the required device slots

- **Severity:** P0
- **Category:** metadata / release
- **Guideline:** ARC 2.3.3; App Store screenshot specifications (M-5/M-6)
- **Devices/screens:** App Store Connect asset slots; iPhone 6.9-inch and iPad
  13-inch.
- **Reproduce:** `ls .qa/ios/store` → “No such file or directory”. The root
  `screenshots/` set is Android (1080×2400, 1080×2460, 2560×1600); no iOS slot
  sizes (1170×2532, 1206×2622, 1290×2796, 2048×2732, etc.). The listing at
  `store/ios-listing.md:106-114` claims “Real captures from the frozen build.”
- **Expected:** at least one 6.9-inch iPhone and one 13-inch iPad screenshot,
  showing the app in use (Home, review, dictionary, characters, practice, stroke
  order, Progress), light and dark, no splash/login/Android imagery.
- **Actual:** no final iOS screenshots exist. The iPad 9th gen is a 10.2-inch
  device and will not satisfy the 13-inch slot; use the iPad Pro 13-inch
  simulator. The iPhone 17e is 6.1-inch; use iPhone 17 Pro Max for 6.9-inch.
- **Why it blocks:** App Store Connect will not accept the first version without
  the required screenshot set. It also leaves the listing’s screenshot claims
  unproven.
- **Evidence:** `.qa/review-ios/release-evidence.txt`; the “Screenshots” section
  of `store/ios-listing.md`; `.qa/review-ios/shots/` (my review captures are not
  final store assets).
- **Fix:** capture the final set after the iOS-04/metadata fixes, from a Release
  build, on iPhone 17 Pro Max + iPad Pro 13-inch simulators; check every image
  for no Android/Play wording, no mature glosses, no splash.

### iOS-03 — No Release archive/IPA; installed build is Debug

- **Severity:** P0
- **Category:** release
- **Guideline:** ARC 2.1, 2.5.1; R-1/R-2/R-3
- **Reproduce:** `ls build/ios` → absent; `find build -name '*.xcarchive'` →
  none; the installed bundle contains `Bihua.debug.dylib` and is signed for
  development (team `DUST62RX27`). The docs record export failing with “No
  Accounts”/“No profiles for 'com.bassmd.bihua'.”
- **Expected:** a Release archive built from the final tree, signed with an App
  Store distribution profile, uploaded to App Store Connect.
- **Actual:** only a Debug device build exists. It is suitable for QA (and this
  audit) but cannot be submitted; the archive privacy report and ML Kit
  manifest/signature check also cannot be run yet.
- **Why it blocks:** no archive means no build to submit and no combined privacy
  report. The reviewer instruction was not to rebuild/archive, so this is
  reported rather than fixed.
- **Evidence:** `.qa/review-ios/release-evidence.txt`; `docs/apple-guidelines.md`
  R-1/R-2; `docs/ios-release.md:42-51`.
- **Fix:** after fixing iOS-01/iOS-04/iOS-05, create the distribution profile,
  archive Release with `BIHUA_MLKIT=1`, run the privacy report, upload build 1
  (or a new build number if 1 was used), and complete TestFlight/device smoke.

### iOS-04 — AX5 breaks Home, Settings, Characters, and the lesson card

- **Severity:** P1
- **Category:** accessibility / design
- **Guideline:** HIG Accessibility, HIG Typography; A-1
- **Devices/screens:** iPhone 17 Pro simulator (same layout on iPhone 17e);
  Home with an in-progress lesson, Settings root, Characters.
- **Build:** 1.0 (1), commit `398a128`.
- **Reproduce:**
  ```
  xcrun simctl ui <iphone-udid> content_size accessibility-extra-extra-extra-large
  xcrun simctl launch <iphone-udid> com.bassmd.bihua \
    -skip-onboarding -dismiss-tour -theme-light
  ```
  Also open Settings (tab 4) and Characters (tab 1), and a lesson via Home →
  Learn 5 new.
- **Expected:** Dynamic Type up to AX5 reflows without clipping; the primary
  action (Resume/Learn) stays reachable and above the floating tab bar; headings
  wrap at word boundaries.
- **Actual:**
  - Home: “Good evening” breaks across three lines as “Good / eveni / ng”, the
    pet avatar is crowded, the “Continue your lesson” card clips to
    “Conti / nue / your / lesso”, and “Discard” overlaps the tab bar; Resume is
    below the first screen.
  - Settings: the title becomes “Setting / s”; the search field fills most of
    the screen; every settings row (including Data/About) is below the fold.
  - Characters: “Search characters” truncates to “Search”, the five filter chips
    wrap into three rows, and only one character row is visible above the tab
    bar; the grid is effectively hidden until scrolling.
- **Why it matters:** the app already supports Dynamic Type (all 12 categories
  mapped) and the listing/accessibility posture implies it works. At the largest
  supported size the most important actions are not comfortably usable. This is
  not an App Review hard rejection, but it fails the first-submission gate’s
  A-1–A-6 expectation and should be fixed before claiming accessibility.
- **Evidence:** `.qa/review-ios/shots/ax5-home.png`,
  `.qa/review-ios/shots/ax5-settings.png`,
  `.qa/review-ios/shots/ax5-characters.png`,
  `.qa/review-ios/shots/ax5-progress.png`.
- **Fix:** cap display-style headings at a maximum scale, allow multi-line
  headings to break at word boundaries, reserve bottom clearance from the real
  tab-bar frame at AX sizes, and test Home/Settings/Characters/lesson at AX3 and
  AX5 on device.

### iOS-05 — ML Kit ships no privacy manifest; App Privacy rows are not evidenced

- **Severity:** P1
- **Category:** privacy / release
- **Guideline:** L-9/R-8 (third-party SDK manifests), App Privacy details
- **Device:** installed iPhone/iPad build with ML Kit.
- **Reproduce:** inspect the device app bundle:
  ```
  find Bihua.app -name '*.xcprivacy'
  ```
  The bundle contains manifests for FBLPromises, GTMSessionFetcher,
  GoogleDataTransport, GoogleToolboxForMac, GoogleUtilities, nanopb,
  SSZipArchive, and the app. The `MLKitCommon`, `MLKitDigitalInkRecognition`,
  `MLKitMDD`, and `GoogleMLKit` frameworks contain **zero** `*.xcprivacy`
  files. Only GoogleDataTransport declares collected data:
  `NSPrivacyCollectedDataTypeOtherDiagnosticData` (not linked, not tracking,
  Analytics). The app’s own manifest declares no collected data types.
- **Expected:** the archive privacy report covers the ML Kit SDK’s identifiers
  and usage data, matching the listing’s “Yes” rows (Diagnostics, Identifiers,
  Usage Data; not linked, not tracking; App Functionality + Analytics).
- **Actual:** the bundled manifests account only for GoogleDataTransport
  diagnostics. The App Privacy answers are broader than the manifest evidence.
  `docs/apple-guidelines.md` L-9 marks this as a Gap and the archive privacy
  report is not available because there is no archive.
- **Why it matters:** Apple may emit ITMS-91053/91056 for a listed SDK without a
  manifest/signature, and the reviewer cannot verify the four App Privacy rows.
  This can block upload processing even though the app itself is local-first.
- **Evidence:** `.qa/review-ios/mlkit-manifests.txt`; the ML Kit model cache in
  `.qa/review-ios/mlkit-device.txt`; `docs/apple-guidelines.md` L-5/L-9.
- **Fix:** confirm the ML Kit pod version’s manifest/signature, include it in the
  archive, run the Xcode privacy report, and either add the missing SDK
  declarations or narrow the App Privacy answers to the evidenced data.

### iOS-06 — App Privacy, age rating, DSA trader, and review notes are not recorded in App Store Connect

- **Severity:** P1
- **Category:** metadata / release
- **Guideline:** L-5, M-4, L-13, M-9; first-submission gate B/D
- **Reproduce:** compare `store/ios-listing.md` and `docs/apple-guidelines.md`
  with the App Store Connect record. The local docs mark App Privacy, age rating,
  DSA trader, name availability, and review notes as **Verify**, not Pass.
- **Expected:** the four ML Kit rows are entered as “Yes,” not linked/tracking,
  App Functionality + Analytics; age 13+ with Infrequent/Mild Sexual Content and
  Nudity, Shared Location No, Dating No; DSA trader “Yes” with EU contact and
  the terms URL; the listing’s review notes pasted into App Store Connect.
- **Actual:** these answers are decisions in the tree, not evidence of submission.
  A missing age rating or trader declaration blocks the first version; the
  review notes are required to explain the optional model download and self-
  grading.
- **Why it matters:** even with a perfect binary, the version cannot be submitted
  until these declarations exist.
- **Evidence:** `store/ios-listing.md:79-104`,
  `docs/apple-guidelines.md` L-5/M-4/L-13/M-9, `docs/dsa-trader.md`.
- **Fix:** enter and screenshot the submitted answers in App Store Connect before
  upload; re-check the age rating mapping (13+, not 16+) and the DSA trader
  details.

### iOS-07 — Search fields and the report text area have no accessible name

- **Severity:** P1
- **Category:** accessibility
- **Guideline:** HIG Accessibility; A-2/A-6
- **Devices/screens:** iPhone 17 Pro simulator (same Compose UI on device):
  Settings search, Characters search, Dictionary search, report composer.
- **Reproduce:** focus each field and dump the accessibility tree
  (`idb ui describe-all`). The field appears as `TextArea` with `AXValue` but
  `AXLabel` is null. When empty, the report field is absent from the tree
  entirely; the visual placeholder (“Your words”) is not exposed.
- **Expected:** each input exposes a spoken name (“Search settings”, “Search
  characters”, “Search dictionary”, “Your words”) and, where relevant, a hint.
- **Actual:** VoiceOver announces an unnamed text area; the user must infer the
  field from surrounding static text. The Dictionary/Characters/Settings search
  fields are the primary way into those screens, so this is a basic VoiceOver
  gap, not cosmetic.
- **Evidence:** `.qa/review-ios/ax-audit.txt` (UNLABELED TextArea on
  characters/settings/dictionary); `.qa/review-ios/shots/report-typed.png`
  shows the typed value but no label.
- **Fix:** add `Modifier.semantics { contentDescription = ... }` or a real label
  to the shared search/field composables, and re-run a VoiceOver pass.

### iOS-08 — Characters “Dictionary” toolbar button is 36×36 pt

- **Severity:** P2
- **Category:** accessibility
- **Guideline:** HIG Buttons (44×44 pt); A-3
- **Device/screen:** iPhone 17 Pro simulator, Characters root, top-right
  Dictionary/`A` button.
- **Reproduce:** `idb ui describe-all` on Characters; the “Dictionary” button
  frame is `36×36` at `x≈348, y≈62`. A VoiceOver user gets a smaller semantic
  target than the visual circle.
- **Expected:** at least 44×44 pt semantic and touch target.
- **Actual:** 36×36 in the accessibility tree (the visual circle is about 43 pt).
  The other tested buttons are 48 pt or larger; this one is the outlier.
- **Evidence:** `.qa/review-ios/ax-audit.txt`.
- **Fix:** wrap the icon in a 44/48 pt box and keep the content description.

### iOS-09 — Character detail is a wall of ten pills; iPad uses the same body

- **Severity:** P2
- **Category:** design
- **Guideline:** HIG Buttons, HIG Layout; D-7
- **Device/screens:** iPhone 17 Pro (pushed detail), iPad 9th gen two-pane
  detail.
- **Reproduce:** Characters → tap 爱. The action block is: Practice this
  character, Stroke order, Compare, Practice sheet, Character drill, Mark known,
  Add to list, Pin, Skip today, Suspend, Review this character — ten pill
  buttons of mixed widths, then note/details. The iPad two-pane repeats the same
  body in a narrower right pane.
- **Expected:** one primary Practice action and grouped secondary actions (or
  rows), so the hierarchy is legible at a glance.
- **Actual:** every action is a pill; the destructive/rare actions (Suspend,
  Skip today) have the same weight as Compare and Practice sheet. This is a
  usability/HIG issue, not a blocker. The developer has already queued a calmer
  redesign (one primary, 2×2 tools, Manage list, Details rows) for the
  post-review batch.
- **Evidence:** `.qa/review-ios/shots/char-detail.png`,
  `.qa/review-ios/shots/dark-detail2.png`,
  `.qa/review-ios/shots/ipad-characters-portrait.png`.
- **Fix:** ship the queued redesign; keep the iPad two-pane body in sync.

### iOS-10 — Data export shows the same “Backup ready” message twice

- **Severity:** P2
- **Category:** completeness / design
- **Guideline:** P-1 (no rough edges), HIG Layout
- **Device/screen:** iPhone 17 Pro simulator, Settings → Data after Export.
- **Reproduce:** Settings → Data → Export → dismiss the share sheet. The screen
  shows the banner “Backup ready. Choose where to save it in the share sheet.”
  at the top and the identical sentence inside the yellow card.
- **Expected:** one confirmation message.
- **Actual:** the same status is rendered in two places; it looks like a
  duplicated toast/state.
- **Evidence:** `.qa/review-ios/shots/data-2-export-sheet.png`.
- **Fix:** keep the banner and clear the inline message, or vice versa.

### iOS-11 — Copyright text differs between listing and binary

- **Severity:** P2
- **Category:** metadata
- **Guideline:** ARC 2.3.5; M-3
- **Reproduce:** `store/ios-listing.md:17` says “© 2026 Shadowsx3. All rights
  reserved.”; `iosApp/Bihua/Info.plist` says “© 2026 Jose Manuel Buslon. All
  rights reserved.”; About shows “© 2026 Jose Manuel Buslon” and “Made by
  Shadowsx3.”
- **Expected:** the App Store Connect copyright matches the app/legal owner and
  the About copy.
- **Actual:** two different copyright holders in the submission materials. Use
  the legal name (or a consistent entity) everywhere.
- **Evidence:** `store/ios-listing.md`, `iosApp/Bihua/Info.plist`,
  `.qa/review-ios/shots/iphone-tour-10.png`.
- **Fix:** decide the legal copyright string and update the listing and ASC
  field; no code change if Info.plist is correct.

### iOS-12 — iPad portrait hides Settings behind the system tab overflow

- **Severity:** P2
- **Category:** design / accessibility
- **Guideline:** HIG Tab bars; D-1/D-11
- **Device/screen:** iPad 9th gen (810 pt portrait), Characters root; iPad Pro
  11-inch simulator for comparison.
- **Reproduce:** launch on the real iPad in portrait. The top tab bar shows
  Home, Characters, Practice, Progress, then a chevron; Settings is not a
  visible tab. On iPad Pro 11-inch portrait (834 pt) all five tabs fit.
- **Expected:** every top-level destination is discoverable; if the system
  overflow is used, Settings is still clearly reachable.
- **Actual:** Settings requires the system chevron/overflow on the 810 pt iPad.
  This may be native iPadOS behavior, but a reviewer seeing only four tabs may
  think Settings is missing. Verify the chevron exposes Settings and consider a
  sidebar or a compact tab layout that keeps all five destinations visible.
- **Evidence:** `.qa/review-ios/shots/ipad-characters-portrait.png` vs
  `.qa/review-ios/shots/ipadsim-characters-portrait.png`.
- **Fix:** test the overflow on the real iPad; if Settings is not obvious, adjust
  the tab configuration for 810 pt.

### iOS-13 — ML Kit recognition, failure/retry/offline, and offline first run are unverified

- **Severity:** P2 (verification gap, not a confirmed defect)
- **Category:** completeness
- **Guideline:** P-1/P-6; first-submission gate A
- **Devices/screens:** real iPhone/iPad ML Kit card; simulator Practice/word
  practice.
- **Evidence of what works:** both real devices show “Simplified handwriting —
  Ready on this device and works offline”; the ML Kit cache is present (27 MB,
  Chinese model). The simulator correctly degrades: Practice says “Unavailable in
  this build: no on-device handwriting engine,” word practice says the same, and
  the quest gate offers the grimoire. This is a real error state, not fake
  success.
- **Not verified:** an actual recognition result on device (the XCUITest device
  runner failed to enable automation mode: “Timed out while enabling automation
  mode,” environment, not an app crash); the failed-download/retry/offline
  branches; and a clean offline first run. The review notes promise “fully
  offline”; content is bundled, so risk is low, but the evidence is missing.
- **Evidence:** `.qa/review-ios/shots/iphone-writing-light.png`,
  `.qa/review-ios/shots/ipad-settings-writing.png`,
  `.qa/review-ios/shots/word-practice.png`,
  `.qa/review-ios/xcresult/handwriting2.xcresult` (device runner failure).
- **Fix:** on the final Release build, run one real recognition, turn off
  network and retry the model download, and do the clean offline first-run
  journey from the review notes.

### iOS-14 — Backup round-trip and malformed-file rejection are unverified

- **Severity:** P2 (verification gap)
- **Category:** completeness
- **Guideline:** first-submission gate A; P-1
- **Device/screen:** iPhone 17 Pro simulator, Settings → Data.
- **What works:** Export opens the system share sheet with a valid
  `bihua-backup-*.json` (3 KB) and Copy/Save to Files; Import opens the system
  document picker; the JSON contains `format: bihua-ios-backup`, version 1,
  settings/profile/progress. Print practice sheet opens the real worksheet
  builder (12 characters/3 pages, Save to Files/Share); Export progress PDF
  produces a 3-page PDF and opens the share sheet.
- **Not verified:** importing a real exported file on a second install and
  confirming the round-trip, and feeding a malformed/truncated backup to confirm
  it is rejected without data loss. The code validates before writing, but this
  audit did not execute it end to end.
- **Evidence:** `.qa/review-ios/shots/data-2-export-sheet.png`,
  `.qa/review-ios/shots/data-4-import-picker.png`,
  `.qa/review-ios/shots/data-6-worksheet-sheet.png`,
  `.qa/review-ios/progress-sample.pdf`, `.qa/review-ios/progress-p1.png`.
- **Fix:** run the export → reinstall → import → compare round-trip and a
  truncated-file rejection on the final build; keep the JSON artifact as
  evidence.

### iOS-15 — Residual controls were not individually exercised

- **Severity:** P2 (verification gap)
- **Category:** completeness
- **Guideline:** P-1; first-submission gate A
- **What this audit did not tap:** Settings → Profile, Course, Display, Schedule,
  and CSV export; known-list import; Acknowledgements; Mnemonic Studio; the
  Study lists screen; character Copy; Add to list/Pin/Skip/Suspend; Practice
  Sheet/Change; the onboarding Skip; and the report composer preview. The
  10 XCUITests that were never run in the earlier pass cover some of these
  (`testSettingsShowsThePracticeControls`,
  `testKnownListImportPreviewsAndMarksCharacters`,
  `testCharacterCopyPutsTextOnTheClipboard`,
  `testAboutOpensAcknowledgementsAndReadsABundledLicence`,
  `testMnemonicStudioCreatesAPageAndAPalaceAnchor`).
- **Why P2:** no failure was observed; the screens and handlers exist, and the
  six-test simulator pass plus the 46/56 earlier pass cover adjacent paths. But
  “every visible control works” is not proven for the residual set, and the
  earlier iPad UI suite was interrupted.
- **Evidence:** `docs/ios-qa-findings.md` (10 not-run tests), the screen
  inventory, and the “What was exercised” list below.
- **Fix:** finish the unrun tests on the final build and tap the residual
  controls once on a real device; log any dead rows.

### iOS-16 — Full VoiceOver, Reduce Motion, Increase Contrast, Stage Manager, and real-device AX pass are not recorded

- **Severity:** P2 (verification gap)
- **Category:** accessibility
- **Guideline:** A-1–A-6; first-submission gate B
- **What this audit covered:** AX tree labels for the main screens, 44 pt target
  sampling, AX5 screenshots, dark/light screenshots, keyboard/safe-area checks,
  rotation, and iPad two-pane. Reduce Motion is implemented in shared code and
  unit-tested; the in-app toggle is present in Settings → Study.
- **Not covered:** a real VoiceOver walkthrough (rotor/custom actions/order), a
  real device at AX5, Increase Contrast/Bold Text, Stage Manager/Split View
  resize, and the iPad real-device UI suite (which was interrupted). The Stage
  Manager check is limited by the iPad 9th gen (no Stage Manager support); use
  the iPad Pro 11/13 simulator or borrow a supported iPad.
- **Why P2:** these are evidence gaps, not confirmed product failures; but the
  first-submission gate requires them and no Accessibility Nutrition Label should
  be claimed until they pass.
- **Evidence:** `.qa/review-ios/ax-audit.txt`, the `ax5-*`/`dark-*`/`ipad-*`
  screenshots, `docs/ios-qa-findings.md` (interrupted iPad suite).
- **Fix:** record the full pass on the final build and attach it to the gate.

---

## What was exercised and passed

These are not findings; they are the coverage behind the verdict.

- **Onboarding:** all eight pages render on the simulator (welcome, loop, course,
  pace, brush, recall, pet, backup); Continue advances through each, Later
  returns to Home, and “Open Data settings” opens Settings → Data (verified, not
  a dead control). Take the tour was exercised from Home. Skip was not tapped
  individually. The packet’s “five pages / pace, brush, recall deferred” is
  stale; the current build includes all three. The real devices were already
  onboarded and were not reset, so the clean first run is simulator-only
  evidence.
- **Home:** Learn 5 new, Resume/Discard card, Word of the Day speaker/Write,
  Practice days, Study tools, Spell quest, stat cards, tour invite; dark and
  light. The 10-stop guided tour was walked end to end (Characters, Practice,
  Help, About) and the final copy says “App Store,” not Google Play.
- **Lesson:** Meet → Trace (stroke accepted) → Write (draw + Check & grade) →
  four grade buttons → next card (“Lesson 2 of 5, 4 left”). No crash; grading
  advanced correctly.
- **Characters:** grid, search, filters, grouped levels, detail, copy, practice
  sheet/paper check, character drill, compare (add second character, Write both
  appears); mark known/add to list/pin/skip/suspend were present but not
  individually exercised; iPad two-pane landscape + portrait at 810/834 pt.
- **Dictionary:** search (“study” → 23 words) and result list; search field
  works. The book icon is decorative, not a dead button.
- **Practice:** canvas, guide/order, undo/redo/clear, Sheet, Change; “Draw first”
  disabled state is legitimate; simulator shows the explicit no-engine state.
- **Word practice:** opens from Word of the Day; queue, brush, add-to-list,
  canvas and the explicit degraded state render.
- **Compare:** 1→2 characters, Write both, play/step/number/replay.
- **Quest:** gate, “Start the road”, “Open the grimoire” (10 chapters, 12
  pages); simulator fallback is honest.
- **Progress:** range chips, custom range, Momentum, level progress, review
  quality, upcoming, memory, daily reviews, needs care, recently learned,
  Export progress PDF → share sheet; the PDF is a real 3-page report.
- **Settings:** search filters to Data; Practice, Study (mature gate), Writing
  (ML Kit Ready + brush controls), Reminders, Data (export/import pickers,
  worksheet, reset), Help/tour and About render. Profile, Course, Display,
  Schedule, CSV and known-list import were present but not individually
  exercised in this pass. The reminder toggle turns on and shows “20:00 every
  day.”
- **Report composer:** kinds, text area, Copy/Send disabled until content; no
  fake “sent.” Preview was not tapped.
- **Dark/light, rotation:** iPhone landscape and iPad landscape/portrait render;
  tab bar at top on iPad; tab bar hidden in immersive lesson/quest.
- **Privacy/security:** no account, no ads/IAP, no ATT, no tracking domains; no
  camera/mic/location/contacts/photo permission strings; only notification
  permission; ML Kit is the sole third-party processor; privacy/support/terms URLs
  return 200 (content caveat in iOS-01); 1024 icon with no alpha.

## Context notes (not defects)

- The reviewer packet says iOS onboarding has five pages and defers
  pace/brush/recall; `OnboardingScreen.kt` defines **eight** pages
  (`IOS_ONBOARDING_PAGES = 8`) and the installed build renders the pace, brush,
  and recall pages. Do not use the packet as the scope list for the next
  reviewer.
- The packet says iPad Characters uses a pushed detail; the installed build has a
  real two-pane grid + detail at ≥700×600, in both orientations. The packet is
  stale.
- The real iPad 9th gen is 10.2-inch; it cannot supply the 13-inch screenshot
  slot. Use the iPad Pro 13-inch simulator (or a 13-inch device).
- The device XCUITest run could not start automation mode on the physical
  iPhone (“Timed out while enabling automation mode”); this is an environment
  limitation, not an app crash. The simulator suite is 6/6 and the interactive
  flows above were run manually.
- The clean first run was exercised on the simulator after `-reset-settings
  -reset-progress`; the real iPhone/iPad were already onboarded and were not
  reset. Repeat the first-run journey on one real device before sign-off.
- The installed build is Debug; debug-only QA launch args (`-tab`, `-push`,
  `-settings-section`, `-reset-*`) and PDF/smoke hooks are not a release defect,
  but none of the evidence above should be captured from a Debug build for the
  App Store.
