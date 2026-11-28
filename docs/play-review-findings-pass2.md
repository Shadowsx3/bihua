# Bihua — Google Play second-pass review findings

Review date: 28 November 2026  
Reviewer role: second-pass adversarial Play-readiness reviewer; read-only on app,
tests, build files, and store metadata. Evidence written only under
`.qa/review-android-pass2/`.

Reviewed build: debug APK installed from the `c2e2388` tree
(`versionCode 23`, `versionName 1.1.2`, `targetSdk`/`compileSdk` 37,
`minSdk` 29, `arm64-v8a` only, installed 28 Nov 07:37). APK pulled from the
device and checked directly; no rebuild performed.

| Device | AVD / serial | Display | API | Notes |
|---|---|---|---|---|
| Phone | `voxbloom` emulator-5554 | 1080 × 2400, 420 dpi | 35 | portrait + landscape, fresh onboarding, review/lesson, import/export, sync |
| Tablet | `bihua_tablet` emulator-5556 | 2560 × 1600, 320 dpi | 35 | landscape, onboarding, resize to 800 × 500 dp |
| Fold | `bihua_fold` emulator-5554 (port reused) | inner 2208 × 1840; outer 1080 × 2092, 420 dpi | 35 | 1:1 2208 × 2208, 4:3 2400 × 1800, folded outer 10:16 |
| API 37 | `bihua_api37` emulator-5554 (port reused) | 1080 × 2400, 420 dpi | 37 | launch/onboarding/Home smoke only |

Emulators were run one at a time for all non-launch checks; extra AVDs were
stopped after use.

## Counts

| Severity | Count | Items |
|---|---:|---|
| P0 | 0 | — |
| P1 | 2 | Staged AAB is not the reviewed target-37 build; documented Play screenshot set is still the stale/mixed one |
| P2 | 2 | Dark status bar unreadable after a theme-changing backup import; PLAY-04 compact-window inset (known, accepted scope) |

First pass was P0 1 / P1 2 / P2 8. Nine of the eleven first-pass findings are
fixed in the installed build. PLAY-02 is fixed only in the new
`final-1.1.2/` set, not in the upload path; PLAY-04 remains open by scope.

## First-pass findings — second-pass status

| Finding | Status | Evidence |
|---|---|---|
| PLAY-01 word practice full-screen selector (P0) | **Fixed** | `.qa/review-android-pass2/phone/07-word-practice.png`, `.../tablet/07-word-practice.png` |
| PLAY-02 Play screenshots stale (P1) | **Not closed in the upload path** | `store/play-assets/final-1.1.2/` is current; `store/play-assets/upload-1.1.2/` + `store/PLAY-UPLOAD.md` still mix old captures. See **PLAY2-02**. |
| PLAY-03 Characters search lost on rotation (P1) | **Fixed** | `.qa/review-android-pass2/phone/03-search-before.png`, `04-search-after-rotation.png` |
| PLAY-04 compact-window Home inset (P2) | **Still open (accepted scope)** | Fold outer/1:1/4:3 usable; compact 1600 × 1000 tablet and fold outer still draw content under the floating bar. See **PLAY2-04**. |
| PLAY-05 `xuexi` returns no words (P2) | **Fixed** | `.qa/review-android-pass2/phone/05-dictionary-xuexi.png` (3 words, 学习/学校/血型) |
| PLAY-06 `Manage study tools` 19.8 dp (P2) | **Fixed** | node `[784,1432][980,1558]` = 196 × 126 px = 74.7 × 48 dp (`.qa/review-android-pass2/phone/09-home-bottom.xml`) |
| PLAY-07 reminders “On” after revoke (P2) | **Fixed** | `.qa/review-android-pass2/phone/12-reminder-revoked.png` — blocked subtitle, persistent warning, test action not clickable |
| PLAY-08 deletion wording / age copy (P2) | **Fixed** | `.qa/review-android-pass2/phone/62-reset-dialog.png`; `docs/privacy.html` lines 138/162; 13+ consistent |
| PLAY-09 sync silent with no Wi-Fi (P2) | **Fixed** | `.qa/review-android-pass2/phone/54-sync-no-wifi.png` — “Connect both devices to the same Wi-Fi network…” |
| PLAY-10 lesson check row clipped (P2) | **Fixed** | `.qa/review-android-pass2/phone/29-lesson-feedback.png`, `.../tablet/18-lesson-answer.png` |
| PLAY-11 onboarding footer (P2) | **Fixed** | `.qa/review-android-pass2/tablet/08-onboarding-1.png`, `.../tablet/10-onboarding-7.png` |

Details for each fixed item follow in “Verified fixes”.

## New findings

### PLAY2-01 — The staged AAB is not the reviewed build (P1)

- **Severity:** P1 — submission artifact
- **Category:** release / policy accuracy / first-submission gate
- **Policy or quality reference:** `docs/first-submission-gate.md` C (“Target API
  37, AAB, 64-bit”); Play “upload must represent the reviewed app”; the staged
  AAB is also older than the P0 fix.
- **Device/screen:** Artifact check, no device.
- **Repro:**
  1. Read `store/PLAY-UPLOAD.md` — it names
     `store/play-assets/upload-1.1.2/bihua-1.1.2.aab` as the artifact and says
     “target 36”.
  2. Inspect the AAB manifest.
  3. Compare its timestamp with the fix commit and the reviewed APK.
- **Expected:** The upload slot contains an AAB cut from the reviewed tree
  (`c2e2388`), `targetSdk`/`compileSdk` 37, with the PLAY-01 fix.
- **Actual:**
  - AAB: 24,641,363 bytes, 27 Nov 05:53, `versionCode 23`,
    `compileSdkVersion 36`, `targetSdkVersion 36`, platform build 36
    (“Android 16”).
  - Reviewed APK: 28 Nov 07:37, `targetSdk` 37, platform build 37.
  - The PLAY-01 fix `33d0492` is committed 27 Nov 23:55 — **18 hours after**
    the AAB was built — so the staged binary cannot be assumed to contain the
    word-practice fix. It also predates `c2e2388` (28 Nov 07:33) and targets 36,
    not 37.
  - Hashes are inconsistent: `store/PLAY-UPLOAD.md` records AAB
    `b7ecbc…26ae` (matches the file) but `store/play-assets/README.md` records
    `b255ae…11bc` (does not match). The documented test-APK hash
    `7e3bea…dfd4` does not match `docs/download/bihua-1.1.2.apk`
    (`1bcc53…1d94`, also target 36).
  - `docs/compliance.md` line 43 and `store/PLAY-UPLOAD.md` line 5 still say
    target 36.
- **Evidence:**
  - `.qa/review-android-pass2/evidence/aab-manifest.txt` (aapt2 xmltree of the
    AAB manifest)
  - `.qa/review-android-pass2/evidence/installed-phone.apk` (reviewed build)
  - `store/play-assets/upload-1.1.2/bihua-1.1.2.aab`
  - `store/PLAY-UPLOAD.md`, `store/play-assets/README.md`, `docs/compliance.md`
- **Impact:** Uploading this slot ships a binary that predates the word-practice
  fix and fails the project’s own target-37 gate.

### PLAY2-02 — The documented Play screenshot set is still stale/mixed (P1)

- **Severity:** P1 — listing accuracy (the original PLAY-02 risk remains in the
  upload path)
- **Category:** listing / policy
- **Policy or quality reference:** Play screenshot accuracy (“must accurately
  represent the app”); `docs/first-submission-gate.md` C (“Foldable screenshots
  … phone/tablet set”, “No broken store listing claims”).
- **Device/screen:** Store assets vs installed phone/tablet/fold.
- **Repro:**
  1. Follow `store/PLAY-UPLOAD.md` “Upload order” and
     `store/play-assets/README.md` “Upload record 1.1.2”; both name
     `store/play-assets/upload-1.1.2/`.
  2. Open `bihua-1.1.2-phone-07-progress.png` and
     `bihua-1.1.2-phone-06-spell-quest.png` from that folder.
- **Expected:** The set named by the runbook is the current 1.1.2 UI with
  navigation **Home, Characters, Practice, Progress, Settings**.
- **Actual:**
  - `upload-1.1.2/` is a mix of new Home captures (28 Nov 00:55) and old
    content captures (25–26 Nov). The old Progress card shows
    **Home, Characters, Progress, Practice, Settings** — the reversed order that
    PLAY-02 flagged.
  - The runbook lists 8 phone, 6 tablet-at-two-sizes, and 7 fold images;
    `final-1.1.2/` has 5 phone, 5 tablet, 3 fold. The runbook is not the set
    that was reviewed.
  - `store/play-assets/README.md` claims “No screenshot shows … an older
    build”, which is not true for `upload-1.1.2/`.
  - `store/PLAY-CONSOLE-POLICY.md` lines 131–134 still point at
    `store/play-assets/fold/` (the 24–26 Nov set), not `final-1.1.2/`.
- **Evidence:**
  - `store/play-assets/upload-1.1.2/bihua-1.1.2-phone-07-progress.png` (reversed
    bar)
  - `store/play-assets/final-1.1.2/bihua-1.1.2-phone-01-home.png` (correct bar)
  - `store/PLAY-UPLOAD.md`, `store/play-assets/README.md`,
    `store/PLAY-CONSOLE-POLICY.md`
- **Impact:** Following the upload runbook re-introduces the P1 misleading-listing
  defect even though the replacement captures exist.

### PLAY2-03 — Status bar is unreadable after importing a dark-theme backup (P2)

- **Severity:** P2
- **Category:** visual / accessibility / dark theme / edge-to-edge insets
- **Policy or quality reference:** Android dark-theme contrast; edge-to-edge
  inset handling; Play accessibility quality (system chrome must stay legible).
- **Device/screen:** `voxbloom` phone, API 35, any screen after the import.
- **Repro:**
  1. Settings → Display → Theme **Light**.
  2. Settings → Data → Import a backup whose settings use `themeMode: DARK`
     (the iOS fixture used here also sets Japanese; an Android ZIP does the same).
  3. Restore selected (settings + progress).
  4. Observe the status bar; navigate Home/Characters/Settings.
- **Expected:** The status bar background follows the dark theme, or the system
  icons flip to dark, so time/battery stay readable.
- **Actual:** The app turns dark, but the status-bar strip stays the light
  cream window background while the icons turn white. The time and battery are
  nearly invisible. It persists across screens and only clears after
  force-stop/relaunch. A normal Light→Dark switch in Display started cleanly on
  the same device, so the trigger is the theme change during import/recreate.
- **Evidence:**
  - `.qa/review-android-pass2/phone/67-after-import-dark.png` (immediately after
    restore)
  - `.qa/review-android-pass2/phone/68-after-import-dark-late.png` (12 s later)
  - `.qa/review-android-pass2/phone/69-after-relaunch.png` (cleared after relaunch)
  - `.qa/review-android-pass2/phone/49-dark-again.png` (earlier reproduction)
- **Impact:** Cosmetic/accessibility, not a functional blocker. It affects an
  advertised flow (backup import) and is easy to miss because the app itself is
  correctly dark.

### PLAY2-04 — Compact/split window still paints content under the floating bar (P2, carry-over)

- **Severity:** P2 — unchanged from PLAY-04, accepted as out of scope
- **Category:** adaptive / inset
- **Reference:** `docs/adaptive-quality.md` Tier 3 (usable resizable window);
  first-pass PLAY-04.
- **Device/screen:** tablet resized to 1600 × 1000 (800 × 500 dp); fold outer
  1080 × 2092; fold inner 2208 × 1840 first paint.
- **Repro:** Resize the tablet window to 1600 × 1000 with Characters open, or
  launch Home on the fold outer/inner.
- **Expected:** Primary content sits above the floating navigation bar.
- **Actual:** The bottom bar overlays the last grid row / “Recent characters” /
  “Study tools” cards until the page scrolls. The primary `Learn`/`Practice`
  action is visible at 1:1 and 4:3, so the required Play shapes remain usable.
- **Evidence:** `.qa/review-android-pass2/tablet/35-resized-1600x1000.png`,
  `.qa/review-android-pass2/fold/01-outer.png`,
  `.qa/review-android-pass2/fold/00-launch.png`
- **Impact:** No blocker; explicitly not in the fix batch. Reported only so it
  is not mistaken for a regression.

## Verified fixes

### PLAY-01 — Word practice

- Phone: Characters → Dictionary → `xuexi` → 学习 → Practise writing. The
  `Whole word / One by one` control is a ~48 dp segmented row; the canvas,
  toolbar, and **Show answer** are all visible.
  `phone/07-word-practice.png`, `phone/08-word-practice-onebyone.png`,
  `phone/08c-word-practice-answer.png` (answer reveals 学 and the compare
  prompt).
- Tablet 2560 × 1600: same compact row, full canvas, **Show answer** visible.
  `tablet/07-word-practice.png`.

### PLAY-03 — Search survives rotation

- Typed `xue`, filtered to 6 results. Landscape (wide shell) kept `xue` and the
  filtered grid; selecting a result, returning to portrait, and resizing the
  tablet all kept the query.
  `phone/03-search-before.png`, `phone/04-search-after-rotation.png`,
  `tablet/34-before-resize.png`, `tablet/35-resized-1600x1000.png`.

### PLAY-05 — Toneless pinyin

- `xuexi` → 学习, 学校, 血型 (3 words) on phone and tablet; `xue2xi2` also
  resolves. `phone/05-dictionary-xuexi.png`, `tablet/06-dict-xuexi.png`.

### PLAY-06 — 48 dp target

- `content-desc="Manage study tools"` bounds `[784,1432][980,1558]` at 420 dpi
  = 196 × 126 px = 74.7 × 48 dp. The earlier 19.8 dp reading was the clipped
  slice. `phone/09-home-bottom.xml`.

### PLAY-07 — Revoked notification permission

- With POST_NOTIFICATIONS revoked and reminders enabled, returning to the screen
  shows “Scheduled for 20:00, every day. Notifications are blocked.”, the red
  persistent warning, and the test button greyed out (parent node not clickable).
  `phone/12-reminder-revoked.png`, `phone/12-reminder-revoked.xml`.

### PLAY-08 — Deletion wording and age

- Reset dialog: “Every card, review, XP level, word practice entry and confusion
  record is deleted for all four scripts. Notes, your study lists and settings
  are kept.” `phone/62-reset-dialog.png`.
- `docs/privacy.html` lines 138/162 and `PRIVACY.md` match; 13+ is consistent
  across `docs/privacy.html`, `docs/compliance.md`, and
  `store/PLAY-CONSOLE-POLICY.md`; the stray 16+ wording is gone.

### PLAY-09 — No-Wi-Fi sync

- Cellular-only phone: Start sharing immediately shows “Connect both devices to
  the same Wi-Fi network, then start sharing again.” No silent state.
  `phone/53-sync.png`, `phone/54-sync-no-wifi.png`.

### PLAY-10 — Lesson check row

- Phone lesson write: after Show answer, the Check row (`一 ✓ 一 same`, Hint
  only) is visible above Answer and the grade bar, not clipped.
  `phone/29-lesson-feedback.png`.
- Tablet review/lesson: `Check … another reading … Hint only` visible above
  Answer and grades. `tablet/18-lesson-answer.png`.

### PLAY-11 — Onboarding footer

- Tablet step 0: full-width Continue, `Skip setup` and `Restore a backup`
  centred on one line beneath; steps with Back use a Back/Continue row aligned
  to the content column. `tablet/08-onboarding-1.png`,
  `tablet/09-onboarding-5.png`, `tablet/10-onboarding-7.png`.
- API 37 phone shows the same full-width Continue footer.
  `phone/55-api37-launch.png`.

## Fresh regression pass

| Flow | Device | Result | Evidence |
|---|---|---|---|
| Fresh onboarding + tour | tablet | Pass: 7 pages, tour coachmarks 1/11, Skip clean | `tablet/08-onboarding-1.png` … `tablet/12-tour-4.png` |
| Home | phone, tablet, fold, API 37 | Pass: plans, stats, word of the day, study tools, no letterboxing | `phone/01-home.png`, `tablet/01-home.png`, `fold/00-launch.png`, `phone/57-api37-home.png` |
| Lesson meet/trace/write/grade | phone, tablet | Pass: trace 1/1, wrong/right check, grade, “Leave this session?” keeps progress | `phone/26b…29`, `tablet/14…19`, `phone/32-exit.png` |
| Review queue | phone | Pass: 20-card queue, drawing, Show answer, grades, next lesson injection | `phone/21-review.png`, `phone/22-review-feedback.png`, `phone/23-review-2.png` |
| Practice | tablet | Pass | `tablet/22-practice.png` |
| Word practice | phone, tablet | Pass (whole-word + one-by-one + answer) | `phone/07…08c`, `tablet/07` |
| Characters + detail | tablet, phone | Pass: search, filters, detail, synonyms, compare entry | `tablet/25b…27`, `phone/02` |
| Dictionary | phone, tablet | Pass: `xuexi`, `benkyou`, recent words, tone marks | `phone/05-dictionary-xuexi.png`, `phone/65-dict-ja.png` |
| Compare four | tablet | Pass: four glyphs, shared trace player | `tablet/28-compare.png` |
| Spell quest | tablet | Pass: gate, road, panel, grimoire entry, leave | `tablet/31-quest.png`, `tablet/32-quest-road.png` |
| Progress | tablet | Pass: ranges, momentum, level progress, quality | `tablet/23-progress.png` |
| Settings | phone, tablet | Pass: sections, theme, writing, reminders, data, sync, about | `tablet/29-settings.png`, `tablet/30-writing.png`, `phone/47-display.png` |
| Report composer | tablet | Pass: preview has version/build/SDK/device/course/locale/time | `tablet/40-report.png`, `tablet/41-report-preview.xml` |
| Android backup export | phone | Pass: ZIP with `backup.json` + `progress.db` | `phone/34-export-picker.png`, `evidence/bihua-backup-20261128.zip` |
| Android backup import | phone | Pass: per-scope dialog, settings (TRADITIONAL/DARK/goal 6/pet-scholar) applied | `phone/43-android-import-sheet.png`, `evidence/prefs-after-android-import.pb` |
| iOS backup import | phone | Pass: detected as “iOS backup”, 2 cards/5 reviews/54 XP, unsupported keys reported, settings applied, app restarted | `phone/38-ios-import-sheet.xml`, `evidence/ios-backup-1.1.2.json` |
| Malformed file | phone | Pass: “This file is not a Bihua backup.” | `phone/37-ios-import-preview.png` |
| Model download | tablet Writing | Pass: Simplified reader “Ready on this device and works offline.” | `tablet/30-writing.png` |
| Dark theme | phone, fold | Pass (content, sheets, contrast) except PLAY2-03 import case | `phone/60-dark-relaunch.png`, `fold/10-dark.png` |

## Adaptive quality

- **Phone:** portrait and landscape fill the display; left rail in landscape;
  no letterboxing. Search text survived rotation.
- **Tablet:** 2560 × 1600 two-column Home/Characters, rail navigation. Resize to
  1600 × 1000 (800 × 500 dp) recomposed without letterboxing; query, filters, and
  selected detail survived. PLAY2-04 inset issue remains at this compact size.
- **Fold:** inner 2208 × 1840 → 1:1 2208 × 2208 → 4:3 2400 × 1800 → folded outer
  1080 × 2092 all fill the display, nav order correct, no compatibility bars.
  `xue` and the selected shell state survived fold → unfold → fold
  (`fold/02…04`).
- **API 37:** onboarding and Home render edge-to-edge correctly with no
  letterboxing (`phone/55-api37-launch.png`, `phone/57-api37-home.png`).
- **Multi-window:** true split-screen was again not enterable with the available
  `am`/`wm` commands; display overrides are the proxy, as in the first pass.

## Data safety, permissions, API, ABI

Checked against the APK actually installed on the phone
(`evidence/installed-phone.apk`, 121,703,799 bytes):

- `versionCode 23`, `versionName 1.1.2`, `targetSdk 37`, `compileSdk 37`
  (platform build 37), `minSdk 29`.
- Native code: `arm64-v8a` only → 64-bit requirement met. No 32-bit libs.
- 16 KB page size: `zipalign -c -P 16 -v 4` → “Verification successful”; all
  `LOAD` segments in `libdigitalink.so`, `libandroidx.graphics.path.so`,
  `libdatastore_shared_counter.so` are aligned `0x4000`.
- Permissions: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`,
  `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, plus the app’s
  own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. No location, camera, mic,
  contacts, storage, exact-alarm, or AD_ID.
- Manifest: `allowBackup=false`, `fullBackupContent=false`,
  `dataExtractionRules` present, `resizeableActivity=true`, no
  `screenOrientation`, no `usesCleartextTraffic`.
- No ads, billing, Crashlytics, or separate analytics classes in the dex; only
  ML Kit Digital Ink and its Firebase datatransport baggage.
- No account/login, no IAP, no ads; 13+ audience consistent across the policy,
  compliance doc, and Play answer notes. Mature dictionary entries gated and
  off by default, which the content-rating notes already state.
- The debug APK contains the debug-only QA receiver; that is expected for this
  review build and is not counted as a release defect. The release AAB must be
  re-cut and checked separately (PLAY2-01).

## Play assets (`store/play-assets/final-1.1.2/`)

`scripts/verify-store-assets.sh` → **store assets ok** (iOS sets, 5 phone,
5 tablet, fold 1:1/4:3/outer dimensions, plus the fold-shape presence checks).

Visual read-back of the Play set:

- Phone 1080 × 1920: Home, Characters, Practice, Progress, Settings; bottom bar
  order is **Home, Characters, Practice, Progress, Settings** on all five.
- Tablet 2560 × 1600: current two-column Home, rail order correct; Characters,
  Practice, Progress, Settings match the installed layout.
- Fold 2208 × 2208 (1:1) and 2400 × 1800 (4:3): rail / floating-bar layouts with
  correct order; folded outer 1080 × 1728 (10:16) phone layout with correct
  order.
- Three fold shapes are present and are raw app captures of this build.

The set itself passes. The upload runbook does not point at it (PLAY2-02), and
the upload binary does not match it (PLAY2-01).

## Environment notes and evidence limits

- **Tablet ANR observed once.** During the first tablet dictionary search the
  app hit an input-dispatch ANR (`Waited 5003ms for KeyEvent X`) while three
  emulators were running, the host had ~143 MB free, and ML Kit was updating.
  The trace shows the main thread in Compose vector draw, not a lock or test
  hook (`.qa/review-android-pass2/evidence/tablet-anr-dropbox.txt`,
  `tablet/04-anr.png`). After stopping the extra AVDs the same search completed
  normally on tablet and phone, and no further ANR appeared. Not counted as a
  defect; re-run on a real tablet during release QA.
- **Dark status bar** (PLAY2-03) is reproducible on the API 35 phone; a clean
  Light→Dark switch on the same phone and on the fold rendered correctly, so it
  is tied to the import-triggered recreate rather than the theme itself.
- Installed build is debug. A release AAB was not available to test; the staged
  AAB is older than the reviewed build (PLAY2-01).
- The API 37 AVD was used for launch/onboarding/Home only, not the full suite.
- No network capture; data-safety conclusions come from the manifest, dex,
  permissions, on-device artifacts, and UI.
- `docs/reviewer-packet.md` still names `2a2b906`; actual reviewed HEAD is
  `c2e2388`. Update the packet before sign-off.
- The iOS import was exercised with the project’s shared `IOS_PROGRESS_JSON`
  fixture wrapped in a real `bihua-ios-backup` envelope with settings/profile;
  that drives the production `IosBackupCodec`/`IosProgressImporter`, but the file
  was not produced by an iOS device in this session. The Android import used a
  real app export with only the settings fields changed.
- The store folder `store/play-assets/upload-1.1.2/` and the `final-1.1.2/`
  folder both exist; only the latter was verified as current.
- The tree moved during the review: commit `0c238ef` (09:13) adds a
  window-background update intended to keep the system bars legible after a
  theme-changing import. It is **not** in the installed 07:37 APK reviewed here
  (HEAD at install time was `c2e2388`), so PLAY2-03 is reported against the
  reviewed build. Re-check that flow on the next build.

## Verdict

**Not ready for submission — release collateral only.**

The reviewed app build (`c2e2388`, target 37) passes the second pass: zero P0,
all first-pass P0/P1 app defects fixed, regressions clean on phone/tablet/fold,
adaptive shapes correct, and data-safety/permissions/ABI/16 KB clean.

Submission is blocked by two P1s outside the app code:

1. The only staged AAB is target 36 and predates the PLAY-01 fix; re-cut the AAB
   from `c2e2388` (and refresh the hashes in `PLAY-UPLOAD.md`/`README.md`).
2. The upload runbook and `upload-1.1.2/` still contain the reversed-nav
   screenshots; replace them with `final-1.1.2/` (or re-point the runbook) so the
   listing matches the build.

Once those are done, and PLAY2-03 is verified fixed on the next build (commit
`0c238ef` claims the fix but postdates the reviewed APK) or explicitly accepted,
the build is ready to submit. PLAY-04 remains an accepted P2.
