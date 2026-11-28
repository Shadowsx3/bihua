# Bihua — Google Play review fixes

Date: 28 November 2026  
Branch: `feat/play-fixes` (base `c28280c`)  
Build checked: Bihua 1.1.2 (versionCode 23), debug APK  
Devices: `voxbloom` (phone, 1080 × 2400, API 35), `bihua_tablet`
(2560 × 1600), `bihua_fold` (2208 × 1840 inner)

No release bundle, archive, or upload was produced. Store screenshots are new
raw captures from this debug build; they still need to be copied into the
gitignored `store/play-assets/` staging folder in the main checkout before the
next upload.

## Result

| Finding | Severity | Status | What changed |
|---|---|---|---|
| PLAY-01 — Word practice full-screen mode selector | P0 | **Fixed** | The segmented control keeps its 48 dp row; canvas and action stay visible. Re-verified on phone portrait and tablet landscape. |
| PLAY-02 — Play screenshots stale | P1 | **Fixed** | New phone/tablet/fold captures from this build. Nav is Home, Characters, Practice, Progress, Settings; tablet Home is the current two-column layout. |
| PLAY-03 — Search lost on rotation | P1 | **Fixed** | Characters query, filters, selection, and grid position are hoisted above the phone/wide shell swap. New `characters-search-rotation` journey passes. |
| PLAY-05 — `xuexi` returns no dictionary words | P2 | **Fixed** | Toneless multi-syllable search compares plain readings, so `xuexi`, `xue2xi2`, `xué xí`, and `xuéxí` all find `学习`. Unit + content-database tests added. |
| PLAY-06 — “Manage study tools” target | P2 | **Fixed** | `heightIn(min = 48.dp)` on the action; the measured node is 126 px = 48 dp when fully visible. The earlier 19.8 dp reading was a viewport-clipped node. |
| PLAY-07 — Reminders still “On” after revoke | P2 | **Fixed** | Permission is re-read on every resume. A revoked state shows “Notifications are blocked”, a persistent warning, and disables the test action. |
| PLAY-08 — Data deletion wording | P2 | **Fixed** | Privacy policy, `PRIVACY.md`, and Play answer notes now state exactly what Start over keeps and that uninstall/clear storage removes everything. Age remains 13+. |
| PLAY-09 — Sync silent on no Wi-Fi | P2 | **Fixed** | Same-Wi-Fi check before starting the TLS/mDNS server, plus a 12 s “could not advertise” fallback. The cellular-only emulator now shows a clear error instead of a silent screen. |
| PLAY-10 — Lesson check result behind grade bar | P2 | **Fixed** | The compact grade bar carries the Check summary (target, recognized glyph, same/another reading) above the answer and grade row. |
| PLAY-11 — Onboarding footer alignment | P2 | **Fixed** | First page uses a full-width Continue with Skip setup and Restore a backup centred beneath it. Tablet and fold footers share one centre line. |
| PLAY-04 — Compact-window Home inset | P2 | **Not in this batch** | Out of the requested scope. The required 2400 × 1800 4:3 shape is usable; only compact split-like windows clip the CTA until scroll. |

## Details and evidence

### PLAY-01 — Word practice

The fix from `33d0492` is confirmed in this tree. To prove before/after, the
one-line `height(48.dp)` was temporarily reverted, rebuilt, and captured, then
restored and rebuilt.

- Before (reverted build): `.qa/review-android/evidence/play-01-word-practice-before.png`
  — the pill fills the page and the canvas/action disappear.
- After (final build): `.qa/review-android/evidence/play-01-word-practice-after.png`
  — 48 dp segmented row, full writing page, Show answer visible.
- Tablet landscape: `.qa/review-android/evidence/play-01-word-practice-after-tablet.png`
  — same compact row, canvas and Show answer visible.
- One-by-one mode also works: `.qa/review-android/evidence/51-word-practice-whole-phone.png`,
  `.qa/review-android/evidence/52-word-practice-one-by-one-phone.png`.

### PLAY-02 — Store screenshots

Captured from the current build at Play-safe shapes. Every image was read back
for nav order, clipping, and current layout.

- Phone 1080 × 1920, 16:9: Home, Characters, Practice, Progress, Settings.
- Tablet 2560 × 1600, 16:10: current two-column Home, plus Characters, Practice,
  Progress, Settings with the left rail in the correct order.
- Fold 1:1 (2208 × 2208) and 4:3 (2400 × 1800) Home.

Final files under `.qa/review-android/final/`:

```
bihua-1.1.2-phone-01-home.png        1080 × 1920
bihua-1.1.2-phone-02-characters.png  1080 × 1920
bihua-1.1.2-phone-03-practice.png    1080 × 1920
bihua-1.1.2-phone-04-progress.png    1080 × 1920
bihua-1.1.2-phone-05-settings.png    1080 × 1920
bihua-1.1.2-tablet-10-home.png       2560 × 1600
bihua-1.1.2-tablet-10-characters.png 2560 × 1600
bihua-1.1.2-tablet-10-practice.png   2560 × 1600
bihua-1.1.2-tablet-10-progress.png   2560 × 1600
bihua-1.1.2-tablet-10-settings.png   2560 × 1600
bihua-1.1.2-fold-1x1-home.png        2208 × 2208
bihua-1.1.2-fold-4x3.png             2400 × 1800
```

These are raw app captures, not the captioned marketing cards. If the main
checkout keeps the card pipeline, use these files as the current app-screen
source and re-render the cards.

### PLAY-03 — Search survives rotation

The phone and wide shells are separate composition branches. A phone turning
landscape crosses the 820 dp breakpoint and replaced the branch, dropping
`rememberSaveable` inside `CharactersScreen`.

- New `CharactersBrowseState` in
  `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/CharactersBrowseState.kt`
  holds query, filters, selection, detail-pushed flag, and `LazyGridState`.
  It is remembered in `BihuaApp`, above the shell branch.
- `CharactersScreen` reads and writes that state. The wide pane can auto-select
  a character without pushing the compact detail page, so turning back from
  landscape keeps the filtered grid and its search text.
- Tapping the active Characters tab still resets the tab to its root
  (`tabReset.key(Tab.CHARACTERS)` triggers the reset).

Evidence:

- `.qa/review-android/evidence/82-search-before-rotation-fixed.png`
- `.qa/review-android/evidence/83-search-after-rotation-fixed.png` (landscape,
  `xue` still in the field)
- QA journey: `scripts/journey.sh --scenario characters-search-rotation --profile phone`
  → 3 steps passed. The older `characters-rotation` journey also passes, so the
  open character page survives the same shell swap.

### PLAY-05 — Dictionary toneless multi-syllable pinyin

`ContentRepository.searchWords` keeps the existing marked/word/meaning query,
then, when it finds nothing and the query is plain pinyin, scans the mode’s
readings and keeps those whose tone-mark-free form contains the query.
`Pinyin.readingContains` also honours explicit tones for queries such as
`xue3` while ignoring syllable spaces for `xuexi`.

Evidence: `.qa/review-android/evidence/` includes the live result
(`学习`, `学校`, `血型` for `xuexi`); the exact screenshot is also the re-used
dictionary capture in the search flow.

Tests:

- `PinyinTest.tonelessMultiSyllableReadingsMatch`
- `ContentRepositorySearchTest.tonelessMultiSyllablePinyinFindsTheWord`
  (opens the shipped 30 MB content database through Robolectric)

### PLAY-06 — Manage study tools touch target

`TextButton` now uses `Modifier.heightIn(min = 48.dp)` before its semantics
wrapper. With the Study tools card fully scrolled into view, uiautomator reports
`bounds="[784,1421][980,1547]"` = 126 px at 420 dpi = 48 dp. The 19.8 dp figure
in the review was the visible slice while the card was clipped by the floating
bar.

### PLAY-07 — Reminders after POST_NOTIFICATIONS revoke

`SettingsScreen` now observes `ON_RESUME` and refreshes
`ReminderNotifications.canNotify(context)`.

- Revoked while enabled: subtitle becomes “Scheduled for 20:00, every day.
  Notifications are blocked.”, a red persistent warning appears, and the
  “Send a test notification” button node is `enabled="false"`.
- Enabling reminders with the permission missing still requests it; if Android
  reports notifications disabled for another reason, it shows the Settings
  instruction instead of scheduling silently.

Evidence: `.qa/review-android/evidence/71-reminder-revoked-rebuilt.png`

### PLAY-08 — Data deletion wording

Start over and uninstall are now described separately everywhere:

- `docs/privacy.html` and `PRIVACY.md`: Start over clears cards, reviews, XP,
  word-practice entries, and confusion records; it keeps notes, study lists,
  hooks, reasons, and settings, and does not remove models/backups/crash files.
  Uninstall or clear storage removes the whole local database, models, and
  crash files.
- `docs/compliance.md` and `docs/play-store-submission.md` carry the same
  deletion answer.
- The stray “under 16” sentence was removed from the California section. The
  age answer remains **13+**, matching the App Store decision and the privacy
  page. Mature dictionary entries stay off by default and gated, which the
  content-rating questionnaire should continue to describe honestly.

### PLAY-09 — Sync on a no-Wi-Fi device

`SyncServer.start` now checks for an active Wi-Fi or Ethernet transport before
creating the TLS socket or mDNS advertisement. A cellular-only device gets:

> Connect both devices to the same Wi-Fi network, then start sharing again.

The UI also has a 12 s fallback if mDNS never calls back, so “Start sharing” can
never look like a no-op. No pairing code or success state is fabricated.

Evidence: `.qa/review-android/evidence/76-sync-no-wifi-rebuilt.png`

### PLAY-10 — Lesson feedback visibility

On compact screens the post-check `WritingFeedback` scrolls out of view behind
the sticky grade bar. The compact `StickyGradeBar` now renders the
`RecognitionResultView` summary at its top while the grade is showing, and the
duplicate in-scroll copy is hidden once revealed. The Check row sits directly
above the Answer row and grade choices.

Evidence: `.qa/review-android/evidence/32-lesson-feedback-rebuilt.png` — `一 →
丨 · another reading · Hint only` is visible above `Answer` and the grades.

### PLAY-11 — Onboarding footer

On step 0 there is no Back button, so Continue was right-aligned at the edge of
the 720 dp column while Skip setup and Restore a backup were stacked and
centred. Continue is now full-width, with Skip setup and Restore a backup in one
centred row beneath it. Steps with Back keep the Back/Continue row.

Evidence:

- Tablet: `.qa/review-android/evidence/tablet-onboarding-footer.png`
- Fold inner: `.qa/review-android/evidence/fold-onboarding-footer.png`

## Verification run

- Android compile: `:composeApp:compileDebugKotlinAndroid` — passed.
- iOS compile: `:composeApp:compileKotlinIosSimulatorArm64` — passed.
- Xcode Debug build: `BIHUA_IOS_DEVICE="iPhone 17 Pro" scripts/ios.sh build` — `** BUILD SUCCEEDED **`.
- Unit tests: `PinyinTest`, `ContentRepositorySearchTest`,
  `ScreensSmokeTest`, `LayoutInvariantTest` — passed.
- Phone journeys: `characters-search-rotation` (3 steps) and
  `characters-rotation` (3 steps) — passed.
- Installed and exercised on `voxbloom`, `bihua_tablet`, and `bihua_fold`.
- No release/archive/upload command was run.

## Remaining P2

**PLAY-04 — compact large-screen Home inset.** Still open by scope. On a fold
window forced to 1840 × 1380 or 1:1, the floating bottom bar can cover the first
paint of `Learn`/`Extra practice` until the left page scrolls. The required
2400 × 1800 4:3 store shape is usable and was re-captured. This is a separate
inset/layout change and was not included in the Play-review fix batch.
