# Bihua — Google Play first-submission review findings

Review date: 27–28 November 2026  
Build: Bihua 1.1.2 (versionCode 23), debug APK, `targetSdk`/`compileSdk` 37,
`minSdk` 29, native ABI `arm64-v8a`  
Reviewer role: adversarial Play-readiness review; read-only on app, tests,
build files, and store metadata.

## Devices and scope

| Device | AVD / serial | Display | Notes |
|---|---|---|---|
| Phone | `voxbloom` emulator-5554 | 1080 × 2400, 420 dpi, API 35 | fresh install, portrait and landscape |
| Tablet | `bihua_tablet` emulator-5556 | 2560 × 1600, 320 dpi, API 35 | landscape, portrait, 600 dp and 4:3 resize |
| Fold | `bihua_fold` emulator-5558 | inner 2208 × 1840; outer 1080 × 2092, 420 dpi | opened, folded, 1:1, 4:3, unfolded-state pass |

Reviewed: onboarding and tour; Home; lesson meet/trace/write/check/grade;
session complete; Characters and detail; Dictionary and word practice; Practice;
Compare; Progress; Settings; reminders; Data/export/import/reset; Sync; About;
report composer; worksheet PDF; progress PDF; reminder permission; offline and
model-unavailable fallback.

The installed APK is debuggable and contains the debug-only QA bridge and
`qa_crash` hook. Neither is treated as a release defect. True split-screen could
not be entered with the available `am`/`wm` commands; resizing was exercised
with display overrides (600 × 800 dp, 1:1, and 4:3 windows). These limits are
called out where relevant.

## Counts

| Severity | Count |
|---|---:|
| P0 | 1 |
| P1 | 2 |
| P2 | 8 |

## Top blockers

1. **PLAY-01 (P0)** — Word practice is unusable once the handwriting model is
   ready: the whole screen becomes the “Whole word / One by one” selector and
   the writing canvas and primary action disappear.
2. **PLAY-02 (P1)** — The staged Play screenshots are not the current build:
   the bottom-bar/rail order is reversed and the tablet Home is an older
   single-card layout. This is a misleading-listing risk for a first upload.
3. **PLAY-03 (P1)** — Typed text in Characters search is discarded on rotation,
   contrary to the Tier 3 “preserve text input” requirement.

## Findings

### PLAY-01 — Word practice collapses into a full-screen mode selector

- **Severity:** P0
- **Category:** bug / completeness / adaptive
- **Policy or quality reference:** Play listing claim in
  `store/play-assets/full-description.txt` line 23 (“Word practice hides a
  word's characters…”); Play Console quality/UX expectations; `docs/adaptive-quality.md`
  Tier 3 (usable resizable layout); `docs/first-submission-gate.md` A
  (“word practice… work”).
- **Devices/screens:** `emulator-5554` phone portrait (1080 × 2400) and
  `emulator-5556` tablet landscape (2560 × 1600). Same non-short layout is used
  on fold inner and any window taller than 600 dp.
- **Repro:**
  1. Complete onboarding and one writing lesson so ML Kit reports ready (or open
     word practice after the model has downloaded).
  2. Characters → Dictionary → search `xue2xi2` → open `学习` → **Practise writing**.
  3. Observe the screen; try to find the canvas or Show answer/Finish.
- **Expected:** A compact ~48 dp segmented control, a writing canvas, and a
  visible Show answer / Check / Finish action.
- **Actual:** The `Whole word` / `One by one` control expands to fill the
  remaining height as one giant rounded pill. There is no writing canvas. The
  Show answer/Finish button is laid out under the pill and under the system
  navigation bar. Tapping the thin visible bottom edge changes the button label
  from Show answer to Finish, but the canvas never appears; the flow is a
  dead-end except Back.
- **Evidence:**
  - `.qa/review-android/phone/41-word-practice.png`
  - `.qa/review-android/phone/42-word-practice-tap.png`
  - `.qa/review-android/phone/43-word-practice-tap2.png`
  - `.qa/review-android/tablet/17-word-practice.png`
  - `.qa/review-android/phone/40-word-detail.png` (entry point)
- **First-submission impact:** **Yes.** This is an advertised feature and a
  named review flow; it is completely broken on the phone and tablet once the
  model is ready. The reviewer packet tells the reviewer to test word practice.

### PLAY-02 — Play screenshots do not match the installed build

- **Severity:** P1
- **Category:** listing / policy
- **Policy or quality reference:** Google Play screenshot accuracy; Play policy
  “Screenshots must accurately represent the app”; `docs/first-submission-gate.md`
  C (“Foldable screenshots… phone/tablet set”; “No broken store listing claims”).
- **Devices/screens:** Store assets vs `emulator-5554`, `emulator-5556`,
  `emulator-5558`.
- **Repro:** Open each staged image in
  `store/play-assets/upload-1.1.2/` and compare with the live app.
- **Expected:** The screenshot app UI, navigation order, and large-screen layout
  match version 1.1.2.
- **Actual:**
  - Phone `bihua-1.1.2-phone-01-home.png` shows bottom navigation in the order
    **Home, Characters, Progress, Practice, Settings**. The installed app is
    **Home, Characters, Practice, Progress, Settings** (`Tab` enum and
    `.qa/review-android/phone/11-home-top.png`).
  - Tablet `bihua-1.1.2-tablet-10-home.png` shows the rail in the same reversed
    order and a single wide “Today” card with stats below. The installed tablet
    Home is a two-column layout (Today card left; stats/calendar right) and the
    rail is Home, Characters, Practice, Progress, Settings
    (`.qa/review-android/tablet/03-home-2.png`).
  - Fold `bihua-1.1.2-fold-1x1-home.png` and `bihua-1.1.2-fold-4x3.png` also
    show the reversed order; the installed fold uses Practice before Progress
    (`.qa/review-android/fold/03-home-1x1.png`,
    `.qa/review-android/fold/04-home-4x3.png`).
  - The 4:3 fold card is a 2400 × 1800 captioned marketing composition with a
    framed app mock-up, not a raw 4:3 capture. Captions are allowed, but the app
    UI inside is still not the current build.
- **Evidence:**
  - `store/play-assets/upload-1.1.2/bihua-1.1.2-phone-01-home.png`
  - `store/play-assets/upload-1.1.2/bihua-1.1.2-tablet-10-home.png`
  - `store/play-assets/upload-1.1.2/bihua-1.1.2-fold-1x1-home.png`
  - `store/play-assets/upload-1.1.2/bihua-1.1.2-fold-4x3.png`
  - `.qa/review-android/phone/11-home-top.png`
  - `.qa/review-android/tablet/03-home-2.png`
  - `.qa/review-android/fold/03-home-1x1.png`
  - `.qa/review-android/fold/04-home-4x3.png`
- **First-submission impact:** **Yes, until regenerated.** Play may not reject
  every stale screenshot, but this fails the app’s own first-submission gate and
  is a clear misleading-listing risk.

### PLAY-03 — Characters search text is lost on rotation

- **Severity:** P1
- **Category:** adaptive / state
- **Policy or quality reference:** `docs/adaptive-quality.md` Tier 3:
  “Preserve state (scroll, text input, media) through rotation, folding and
  resizing”; API 37 large-screen quality.
- **Device/screen:** `emulator-5554` phone, Characters list.
- **Repro:**
  1. Open Characters (Simplified or Japanese).
  2. Tap the search field and type `xue`; confirm the field contains `xue` and
     the list filters.
  3. Rotate to landscape.
- **Expected:** The query and filtered state remain.
- **Actual:** The field is empty and the list is back to `All 3.1k`; the query
  is discarded. Repeating the test reproduces it.
- **Evidence:**
  - `.qa/review-android/phone/82-search-before-rotation.png`
  - `.qa/review-android/phone/83-search-after-rotation.png`
- **First-submission impact:** **Plausibly, under the Tier 3 gate.** It is a
  transient text loss, not persisted data loss, but it is exactly the state-loss
  case the adaptive-quality requirements call out.

### PLAY-04 — Compact large-screen windows hide Home content behind the floating nav bar

- **Severity:** P2
- **Category:** adaptive / inset
- **Policy or quality reference:** `docs/adaptive-quality.md` Tier 3 (fill the
  display; usable resizable layout); edge-to-edge inset handling.
- **Device/screen:** `emulator-5558` fold, opened; window forced to 1840 × 1380
  (4:3, 701 × 526 dp) and 1840 × 1840 (1:1).
- **Repro:**
  1. On `bihua_fold`, set the inner window to 1840 × 1380, open Home.
  2. Observe the primary Today card without scrolling.
  3. Scroll the left page and observe recovery.
- **Expected:** The primary `Learn 5 new` action and secondary links sit above
  the system navigation bar.
- **Actual:** The floating bottom navigation bar covers the `Learn 5 new`
  button and the `Extra practice · Spell quest` link on first paint. Scrolling
  the left page moves them above the bar. At 1:1, the `More on this course`
  card is partly under the bar.
- **Evidence:**
  - `.qa/review-android/fold/04-home-4x3.png`
  - `.qa/review-android/fold/07-home-4x3-scrolled.png`
  - `.qa/review-android/fold/03-home-1x1.png`
  - `.qa/review-android/fold/08-home-4x3-2400.png` and
    `.qa/review-android/fold/09-home-4x3-top.png` show the 2400 × 1800 4:3
    shape is fine; the issue is the compact/split-like window.
- **First-submission impact:** No on its own; it is a compact-window/split-screen
  inset defect. The required 2400 × 1800 4:3 shape is usable.

### PLAY-05 — Dictionary placeholder `xuexi` returns no words

- **Severity:** P2
- **Category:** bug / completeness
- **Policy or quality reference:** Play listing claim “Search words by word,
  reading, or meaning”; in-app placeholder `学习, xuexi, or study`.
- **Device/screen:** `emulator-5554` phone, Dictionary sheet.
- **Repro:** Characters → Dictionary → type `xuexi`.
- **Expected:** `学习` appears, matching the placeholder.
- **Actual:** `No words found`. `study` returns 23 words and `xue2xi2` returns
  `学习`, so only toneless multi-syllable pinyin is broken.
- **Evidence:**
  - `.qa/review-android/phone/39-dictionary-search.png`
  - `.qa/review-android/phone/40-word-detail.png` (toned query works)
- **First-submission impact:** No; a real but secondary search bug.

### PLAY-06 — “Manage study tools” is a 19.8 dp touch target

- **Severity:** P2
- **Category:** accessibility
- **Policy or quality reference:** Android/Material 48 dp minimum touch target;
  Play accessibility quality.
- **Device/screen:** `emulator-5554` phone, Home → Study tools.
- **Repro:** Open Home, scroll to Study tools, inspect the `Manage` action or
  the accessibility hierarchy.
- **Expected:** At least 48 × 48 dp.
- **Actual:** `android.widget.Button [784,2164][980,2216]` = 74.7 × 19.8 dp.
  The label is present, but the tappable height is far below 48 dp.
- **Evidence:**
  - `.qa/review-android/phone/home-a11y.xml`
  - `.qa/review-android/phone/12-home-bottom.png`
- **First-submission impact:** No; P2 accessibility defect.

### PLAY-07 — Reminder screen shows “On” after notification permission is revoked

- **Severity:** P2
- **Category:** bug / completeness / accessibility
- **Policy or quality reference:** POST_NOTIFICATIONS contextual permission;
  no dead controls; notification settings should reflect system state.
- **Device/screen:** `emulator-5554` phone, Settings → Reminders.
- **Repro:**
  1. Enable reminders and grant notifications.
  2. Revoke POST_NOTIFICATIONS in Android Settings.
  3. Return to Bihua → Settings → Reminders.
  4. Notice `On at 20:00` and no warning; tap `Send a test notification`.
  5. Toggle off/on and deny the prompt to see the correct blocked state.
- **Expected:** The screen detects notifications disabled and either turns the
  switch off or shows a persistent “Notifications are blocked” warning; the test
  button is disabled.
- **Actual:** It continues to say `On at 20:00` with no warning. The test action
  is still enabled but does nothing. After a fresh toggle and denial, the app
  correctly shows `Off. Nothing is scheduled.` and `Notifications are blocked.
  Allow them in Android Settings.`
- **Evidence:**
  - `.qa/review-android/phone/70-reminder-revoked.png`
  - `.qa/review-android/phone/72-reminder-permission-again.png`
  - `.qa/review-android/phone/73-reminder-denied-state.png`
- **First-submission impact:** No; the permission prompt itself is correctly
  contextual and the denial state is handled. This is a stale-state edge case.

### PLAY-08 — Data-deletion answer and age copy are broader than the app behaviour

- **Severity:** P2
- **Category:** policy / listing
- **Policy or quality reference:** Play Data safety deletion accuracy;
  `store/PLAY-CONSOLE-POLICY.md` lines 48–49 and 71–75;
  `docs/privacy.html` lines 138 and 158.
- **Device/screen:** `emulator-5554` phone, Settings → Data → Reset; privacy
  policy and Play answer sheet.
- **Repro:** Open Settings → Data → Start over and read the confirmation; read
  the declared deletion answer and privacy age section.
- **Expected:** The declared in-app deletion path covers the data it claims to
  delete, and the target audience/privacy age agree.
- **Actual:**
  - The answer sheet says “Data deletion: Yes. Settings → Data → Start over, or
    uninstall.” The app’s own confirmation says Start over deletes cards,
    reviews, XP, word-practice entries, and confusion records but **keeps notes,
    study lists, and settings**. The privacy policy also names Start over as a
    way to clear local data.
  - The answer sheet recommends target age **16+** and says not to add 13–15;
    `docs/privacy.html` says the app is intended for **13 and over** and not
    directed to under-13. Mature dictionary content is gated, but the age story
    is inconsistent.
- **Evidence:**
  - `.qa/review-android/phone/67-reset-confirm.png`
  - `.qa/review-android/phone/68-after-reset.png`
  - `store/PLAY-CONSOLE-POLICY.md`
  - `docs/privacy.html`
- **First-submission impact:** Not a hard app-behaviour failure (uninstall and
  clearing app storage remove everything, and there is no account). It is a
  policy/listing accuracy issue that should be corrected before upload.

### PLAY-09 — Sync “Start sharing” never shows a pairing code on a no-Wi-Fi emulator

- **Severity:** P2
- **Category:** completeness
- **Policy or quality reference:** No dead controls / advertised in-app feature;
  local sync is covered by the privacy and permission copy.
- **Device/screen:** `emulator-5554` phone, Settings → Sync → Start sharing.
- **Repro:** Open Sync, leave the default “Everything”, tap **Start sharing**.
  Observe the screen and logcat. The emulator has cellular only, no Wi-Fi.
- **Expected:** A pairing code appears, or a clear “Connect to Wi-Fi” error.
- **Actual:** The button appears to do nothing. Logcat shows the TLS server is
  listening (`listening on 38983 with code P3S2AR65HV`) and mDNS advertises
  `_bihua-sync._tcp` with `network: null`, but no code is shown and no error is
  shown. The service is later removed. The screen remains on “Start sharing”.
- **Evidence:**
  - `.qa/review-android/phone/76-sync-sharing.png`
  - `.qa/review-android/phone/sync-log.txt`
- **First-submission impact:** No for the core Play listing (sync is not in the
  store description). Retest on a Wi-Fi device; the missing feedback/error is a
  real UX gap.

### PLAY-10 — Lesson feedback clips the handwriting-check result behind the answer sheet

- **Severity:** P2
- **Category:** bug / visual
- **Policy or quality reference:** Product completeness / no clipped primary
  feedback.
- **Device/screen:** `emulator-5554` phone, Lesson 5 → Write → Check & grade.
- **Repro:** In a lesson, draw a wrong shape (for example a horizontal line for
  `人`), tap Check & grade. Observe the feedback area.
- **Expected:** The “Check” row with the recognized candidate and the
  same/different result stays visible above the answer/grade sheet.
- **Actual:** The “Check” row is clipped/hidden behind the answer sheet; only
  `Suggested: Again` and the grade buttons are visible. The recognized `一` is
  present in the hierarchy but not readable in the UI.
- **Evidence:**
  - `.qa/review-android/phone/32-lesson5-feedback.png`
  - `.qa/review-android/phone/29-lesson-feedback.png` (successful match, row
    visible)
- **First-submission impact:** No; the learner can still grade.

### PLAY-11 — Onboarding footer is visually disconnected on tablet/fold

- **Severity:** P2
- **Category:** adaptive / polish
- **Policy or quality reference:** Adaptive quality / no stretched or
  unbalanced large-screen UI.
- **Device/screen:** `emulator-5556` tablet 2560 × 1600 and `emulator-5558`
  fold inner 2208 × 1840, first launch.
- **Repro:** Launch fresh on tablet or fold; stay on/advance the onboarding
  pages.
- **Expected:** The content, Continue, Skip setup, and Restore a backup share a
  clear alignment.
- **Actual:** The content column is centered/max-width, but Continue is anchored
  at the far right edge of the 720 dp column while Skip setup and Restore a
  backup are centered lower, leaving a large empty area. It is functional but
  looks unpolished and makes a weak first impression.
- **Evidence:**
  - `.qa/review-android/tablet/01-first-launch.png`
  - `.qa/review-android/fold/01-first-launch.png`
- **First-submission impact:** No; cosmetic.

## What matched

### Data safety, SDKs, and local data

- The manifest requests only `INTERNET`, `ACCESS_NETWORK_STATE`,
  `POST_NOTIFICATIONS`, and WorkManager transitives
  (`WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`) plus the app’s
  own dynamic-receiver permission. No location, camera, microphone, contacts,
  storage, advertising-ID, or billing permission.
- The APK contains ML Kit Digital Ink and Firebase datatransport components used
  by ML Kit. No ads, billing, Crashlytics, or separate analytics SDK was found.
  Observed on-device artifacts (`mlkit_digital_ink_recognition/…`,
  `com.google.android.datatransport.events`) are consistent with the declared
  ML Kit diagnostics/identifiers/usage.
- `allowBackup=false`, `fullBackupContent=false`, and
  `dataExtractionRules` exclude all domains; the exported backup and the app’s
  own import are the only transfer paths. This matches the policy statement.
- No `usesCleartextTraffic`; local sync source uses TLS. The observed Sync
  screen says “Encrypted with the pairing code. Nothing leaves your network.”
- Export produced a 3.5 kB zip with `backup.json` and `progress.db`; a corrupt
  zip was rejected with “This file is not a Bihua backup.” A valid backup import
  offered per-scope restore, applied, and kept the app usable. No data loss.
- No evidence of ink, notes, or review history being uploaded. The declaration
  should still be corrected for the partial “Start over” deletion scope
  (PLAY-08).

### Permissions and declarations

- POST_NOTIFICATIONS is requested only after the learner turns on Daily reminder;
  a fresh install has it denied. The denial path shows a clear blocked message.
  The stale-On edge case is PLAY-07.
- WorkManager transitives are present as declared; no foreground service is
  started by the app.
- No sensitive permission, no advertising ID, no billing.

### Target API, ABI, resizability, orientation, edge-to-edge

- `aapt2` badging: versionCode 23, versionName 1.1.2, targetSdk 37,
  compileSdk 37, native-code `arm64-v8a` only. 64-bit requirement is met.
- Manifest: `resizeableActivity=true`, no `screenOrientation`, no
  `usesCleartextTraffic`. `configChanges` covers orientation/screen size.
- Programmatic orientation lock is restricted to `screenWidthDp < 600`; tablet
  and fold rotate and resize freely. Verified tablet portrait/landscape and
  fold open/closed.
- No letterboxing or compatibility-mode bars were observed on tablet or fold;
  the app fills each window. The compact-window bottom inset issue is PLAY-04.

### Adaptive and state

- Tablet: two-pane Home and Characters, rail navigation, full-width Practice,
  Progress, Settings; no letterboxing.
- Fold: 1:1, 1.2:1 inner, 4:3, and folded outer all fill the display; tab and
  Characters scroll position survived fold/unfold (`.qa/review-android/fold/06-characters-unfolded.png`).
- Phone landscape: Home, Characters, Practice, Progress, Settings all render
  with a left rail and no letterboxing.
- Typed search state is not preserved on rotation (PLAY-03).
- A 600 × 800 dp resize on tablet rendered Home normally
  (`.qa/review-android/tablet/13-resized-600dp.png`).
- True split-screen was not exercised; the 1840 × 1380 and 1:1 windows are the
  closest available proxy (PLAY-04).

### Accessibility

- Home has no unlabeled clickable nodes in the uiautomator hierarchy; icon-only
  controls generally carry child content descriptions. Main tab labels are
  present.
- 1.5× font scale on phone Home did not clip the primary action
  (`.qa/review-android/phone/74-home-font150.png`).
- One concrete 48 dp failure: PLAY-06. A full TalkBack pass was not performed,
  consistent with the reviewer packet’s open evidence.

### Stability, backup, model, reports, PDFs

- No normal crash or ANR was observed on the three emulators. The only crash
  buffer entries are the debug-only `qa_crash` hook (not reachable in release).
- Offline first-run/lesson works; with the Japanese model unavailable, the
  handwriting check shows “The handwriting check is unavailable. You still
  choose the grade.” and the learner can grade. The Simplified/Japanese models
  later downloaded on-device; no crash.
- Report composer preview includes version, build type, OS/SDK, device, course,
  locale, timestamp, and the user’s words; nothing is sent automatically.
- Worksheet PDF: 3 pages, 208 kB, rendered correctly (A4, name line, numbered
  guide, character list). Progress PDF: 3 pages, 90 kB, rendered correctly.
- Backup/import round-trip and malformed-file rejection both work.

## Device verdict

**Phone:** Core learning, dictionary, lesson writing, progress, settings,
reports, worksheet/progress PDFs, and offline fallback work. Word practice is
broken (P0) and search text is lost on rotation (P1), so the phone is not
approvable as-is.

**Tablet:** The adaptive shell is substantially good: full display use, no
letterboxing, two-pane Characters, rail navigation, and readable large-screen
Home. It is still blocked by the same word-practice P0, the screenshot mismatch,
and the search-state P1. `Manage study tools` is also below 48 dp.

**Foldable:** 1:1 inner, 1.2:1 inner, 4:3, and folded outer fill the screen and
survive fold/unfold. The required 2400 × 1800 4:3 shape is usable. The compact
1840 × 1380 4:3/split-like window hides the Home CTA until scroll, and word
practice is broken on the same non-short layout. Not ready for first submission.

## Evidence limits

- Installed build is debug. The release AAB must be checked separately for the
  debug QA bridge/hook and for the same adaptive layout.
- The AVDs run API 35 (Android 15), not API 37. The APK targets/compiles 37,
  and Android 15 enforces edge-to-edge for this target, but any API 37-only
  runtime change was not exercised.
- No network packet capture; data-safety conclusions are based on manifest, APK
  contents, on-device ML Kit/datatransport artifacts, and observed UI.
- True multi-window split-screen was not entered; display-size overrides were
  used for resize checks.
- Store assets were audited read-only; no metadata was changed.
- The repo HEAD is `398a128` (docs), while the reviewer packet names `2a2b906`.
  Confirm the uploaded AAB was built from the same tree as the installed APK.
