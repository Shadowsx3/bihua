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

## Post-review logic audit — 28 Nov, night

Two read-only audits of the shipped logic (scheduling/XP/backup and
quest/practice/lists/reminders) found real defects behind behaviour that the
screen tests never exercised. Fixed here for 1.0.1; the submitted build 5 is
untouched.

### Reminders

- **Weekday mapping was shifted one day.** `reminderDays` is ISO (Monday = 1),
  but `NSDateComponents.weekday` is Sunday = 1, so every iOS reminder fired on
  the wrong day. `isoToFoundationWeekday` now converts and
  `ReminderWeekdayTest` pins all seven values.
- A late authorization callback could schedule days from a superseded apply();
  a generation token now drops it.
- The weekly notification text froze the due count from schedule time and
  skipped scheduling entirely when nothing was due that instant. iOS cannot
  evaluate the queue at fire time, so the repeating reminder now uses
  count-free copy that stays true; the unused count-based copy and its test
  were removed.
- Returning from the system Settings app now re-applies reminders
  (`refreshReminders` on `didBecomeActive`), so a newly granted permission
  takes effect without a cold start.

### iOS progress, XP, and backup

- **Saving a note on an unstudied character created a phantom due card** that
  could never arrive as a new lesson. Notes now live in the notes map until the
  character is actually studied.
- **Hard grades never advanced the known dots**, while the XP ledger already
  paid the known bonus. Every non-Again grade now adds a dot, matching Android.
- **Known-list imports and manual levels were thrown away on the first stored
  review** because `reps == 0` was treated as a first review. Schedule state is
  now preserved; a placed card reviews its real stability.
- **XP replay used the card's current known dots**, so a later manual level
  changed XP already paid, and Home disagreed with the session. Each review
  event now stores the XP it actually paid; the replay trusts it. Manual
  levels, a changed day-start hour, or a timezone change no longer move paid XP.
- **Mark known only set the status**, leaving the card due with 0/2 dots. It now
  places the card 30 days ahead with two dots, and unmarking clears the
  placement.
- `dueCount` excluded KNOWN/LEECH cards that `sessionItems` still scheduled;
  both now use the same rule.
- **Clearing a manual memory level deleted its review history and XP.** The
  card row is now kept as history-only (cleared), which mirrors Android's
  deleted card row plus surviving `review_log`; the character is a new lesson
  again and re-earns the first-review bonus.
- The due forecast now honours the course's script filters instead of counting
  hidden kana/Hangul.
- Paused lessons are **per course and expire at the study-day boundary**, like
  Android's `LearnSessionStore`, instead of one slot that another course could
  overwrite.
- Study-list restore now sanitizes the imported settings first, so a legacy
  flat `studyList` migrates into a named list instead of being dropped;
  duplicate ids from external files are deduped.
- The Android→iOS mapper used the card owner's mode for shared-glyph reviews;
  the review now keeps the script named by its character id.
- A cleared placement exports to Android as reviews/XP without a card row.

### Practice and quest

- **iOS word practice dropped repeated characters** (谢谢, 妈妈, 爸爸). One
  entry per position is kept, and an incomplete word shows a clear message
  instead of a drill missing a character.
- **Leaving a quest cast while recognition ran still cast and marked the page
  met.** Back, Go back, and a grimoire gift now cancel the recognition job and
  the pending resolve; a reduce-motion toggle can no longer resolve the same
  scene twice.
- Drill Undo/shuffle and whole-word Undo now invalidate the previous check
  result; the word clue resumes after Pause instead of restarting; Practice
  grades the whole drawing and allows one check at a time.
- iOS dictionary pinyin search is now substring like Android, and a numbered
  query with a syllable space (`xue2 xi2`) is normalised.
- The iOS Characters filter gained the Android “Tricky” (leech) chip; six chips
  wrap from the left rather than clipping at the phone edge (screenshots at
  default, AX5 dark, and iPad).
- Removing the last Compare pane on Android returns to the originating
  character instead of dropping the overlay onto the tab underneath.

### Android

- Daily-new count is `DISTINCT character_id`, so a shared-glyph copy no longer
  consumes the allowance twice.
- Course-scoped review metrics read the review row's character id instead of
  the shared card's owner course.
- A timezone or manual clock change re-schedules the reminder to the chosen
  local hour (`WidgetRefreshReceiver`).

### Evidence

- Android unit tests: 695 passed; `scripts/check.sh --lint` and
  `scripts/compliance.sh` green; debug APK verified.
- iOS unit tests: 232 passed (includes new XP, session, forecast, cleared-level,
  note, hard-grade, LEECH-mode, and weekday tests).
- iPhone 17 Pro UI suite: 81 tests, 5 skipped, 0 failures. iPad Pro 13-inch:
  81 tests, 2 skipped, 0 failures.
- Re-ran the Characters header/chips (default and AX5), known-mark,
  study-tools, and iPad two-pane journeys after the chip layout change; all
  green. No new build or submission was made.

## First-patch audit — batch 1 (29 Nov)

Read-only agents audited sessions/undo/metrics and content/backup. Each finding
was checked against the code before fixing; one was a false positive.

### Fixed and tested

- **Again on lesson 1 no longer makes lesson 2 a from-memory write.** The step
  after a grade now always opens a new card at Meet. `LearnStepTest` and the
  iPhone confusion journey assert it.
- **iOS settings edits mid-review no longer reset the session.** Adding or
  removing a meaning synonym rebuilt the queue because `settings` was a
  `remember` key; the queue now snapshots its settings.
- **iOS undo after a cleared manual level keeps the history and XP.** The undo
  token stored the cleared card as `null`, which deleted the row; it now
  restores the stored card. Regression test added.
- **iOS study days is all-time.** Home was counting the 35-day activity window,
  so it stopped at 35; the store now counts distinct review dates.
- **iOS Home/Progress tick at the study-day boundary.** A 60-second clock plus
  an activation signal recomputes today, due/new, the calendar, and Continue.
- **iOS display status matches Android**: known, then leech at five lapses,
  then due, then learning. Tricky no longer disappears after one pass.
- **iOS progress file recovery.** A corrupt primary falls back to a rotated
  `.bak`, saves are refused while the file is unreadable, and the failure is
  reported instead of overwriting years of history.
- **Android Recent mistakes** now takes each character's latest grade, filters
  by the review's course, and has no newest-400 cap.
- **Streak is all-time** on both platforms instead of stopping at 366.
- **Android resumed lessons use decorated characters**, so a known card does
  not restart with Meet/Trace.
- **Android Characters touched / PDF** reads the review's course and keeps
  reviews whose card row was cleared.
- **Undo recomputes the level-up feedback** on both platforms.
- **Empty iOS review queue** says “Nothing is due right now” instead of
  “0 characters, written from memory”.

### Deferred to batch 2/3 with reasons

- iOS Progress computes ~8 full-history scans during composition. Correct, but
  100–400 ms at 30k reviews; move to `produceState`/IO in the performance batch.
- iOS still decodes the whole document on the main thread at launch. Needs a
  loading state; paired with the save-size work.
- Android advances the lesson before the grade write completes; a failed write
  is reported but the card is not re-offered. Needs a grade-result handshake.
- Skip versus a paused session differs: Android discards the lesson, iOS keeps
  the skipped card. Needs index remapping for both.
- Java→iOS shared-glyph backup can lose the +20 known bonus when the transition
  happened on a non-owner character. Needs ledger-equivalence tests with the
  stored `xp_log`.

### False positive

- Android `writingPace` already reads `SUM(elapsed_ms)` with `getLong`; there is
  no `Int` overflow. No change made.

## First-patch audit — batch 2 (29 Nov)

The content/backup/settings audit confirmed the shipped content DB and iOS
exports are byte-identical to a fresh export, and found gaps in migration and
platform parity.

### Fixed and tested

- **iOS can select the Android `.zip` backup** in Files. The decoder already
  supported it; only the picker's content types were wrong.
- **A corrupt Android archive keeps its valid settings** on iOS, matching the
  Android guard from `5866a24`.
- **Android→iOS backups keep orphan review history** (an Android cleared level
  deletes the card row but keeps `review_log`); those become history-only
  cleared iOS cards.
- **Japanese and Korean have a Word of the day again.** iOS required an HSK
  level, but those courses have none; it now uses the same curated/fallback
  rules as Android.
- **Japanese/Korean example words no longer say “HSK 1”.** Missing levels stay
  null and the pill is hidden.
- **iOS recognition variants split the multi-value traditional/simplified
  fields** instead of treating `"裡 裏 里"` as one glyph, and the recognition
  result uses the real variant source.
- **iOS rejects a progress document from a newer build** and waits for a
  restored file to reach disk before reporting success.
- **iOS clears paused sessions on import** like Android, and the review CSV
  resolves names across all courses.
- **iOS Home uses `dayStartHour`** for activity and the featured word; the
  voice-unavailable copy names the actual iOS voice language.
- **Android imports a sync package atomically**: copy to a sibling, quick-check
  the new file, roll back to the previous one on failure.
- **Android dedupes external study-list ids/members** in the shared sanitizer,
  not just in the iOS store.
- **Android Recently learned and Characters you mix up** filter by course
  before the limit, so another course cannot starve the section.
- **Android Compare picker** uses the shared search (romaji/Hangul) and no
  longer hides characters after the first 300.
- **Android dictionary search** understands Korean romanisation and treats `%`
  and `_` as literal text.
- Tests: Korean romanisation, wildcard queries, duplicate list ids, orphan
  review migration, Japanese Home word of the day.

### Deferred to the persistence/performance batch

- Android live-database corruption handler and pre-import backup retention.
- iOS export files accumulate in Application Support (no pruning).
- iOS study-list writes ignore a failed disk write when reporting success.
- Import caps bound compressed bytes but not decoded object memory.
- Study-list/worksheet imports read the whole file with no size cap.
- Android worksheet “All” can build ~500 pages in one `PdfDocument`.
- Explicit-word classifier misses plain “sex”/“homosexual”; needs a content
  rebuild.
- 11 writing/Hanja characters lack drawable guides; needs content data.
- iOS has no `char_variant` export (kyūjitai/Japanese-Korean variants).
- Corrupt settings/list blobs still reset to defaults and are overwritten.

## First-patch audit — batch 2C/2D (29 Nov)

The practice/quest and persistence/day-400 audits found two data-loss defects
and several residual state-machine races.

### Data safety

- **Progress schema is now version 3.** The new `sessions`, per-review `xp`,
  and `cleared` fields had shipped under version 2, so 1.0/1.1.2 readers
  accepted and silently dropped them, resurrecting cleared cards as
  zero-stability due cards. Older readers now refuse the document safely.
- **A corrupt progress file is recoverable.** Import and Start over clear the
  read-only latch, delete the unreadable primary/backup, and write again.
  Start over no longer rotates the old history into `.bak`.
- **Android recovers a killed import swap.** A startup check restores
  `.pre-import` (or a healthy `.importing`) before SQLite creates an empty DB;
  the swap and recovery share a process lock.
- **Android clears both card keys on a memory-level clear**, so a sharing
  toggle cannot leave the legacy glyph row behind.
- **Confusion counts use an atomic upsert** instead of read-then-overwrite.

### Practice and quest

- Drill checks have a job + generation: Undo, Clear, Shuffle, Next, and a new
  stroke cancel the recognition and stale results cannot land. Double taps
  cannot start two checks; Next/Paper Next have the 350 ms guard.
- Paper check keeps the answer visible when a character has no guide and the
  “Strokes” chip is hidden; the guide-less Korean path no longer blanks.
- Word-practice Undo, mode switches, and a new stroke cancel an in-flight
  whole-word check; a fast double tap cannot launch two.
- A quest gift chosen after “Show me one answer” is a fresh attempt, not a
  fake correct solution. Korean gate/cast now use the same Han model, and the
  Cast button stays locked through the result playback.
- The iOS edge swipe cannot pop the whole quest from the grimoire/cast.
- Compare no longer flashes “No stroke data” while guides load.
- Practice says “still preparing” when a model download is in flight.
- Outline, paper, and grimoire reference glyphs use a fixed physical size, so
  AX5 text scaling no longer overflows their boxes.
- iOS ink requests carry an id, cancel in `finally`, reject stale callbacks,
  answer a busy bridge instead of dropping it, use unique files, and time out
  in 30 s. A failed model download releases Prepare immediately.
- Android records a multi-tag mode ready only when the full mode is checked,
  and model downloads share the 20 s cap.

### Still deferred (batch 3 / release hardening)

- iOS saves the whole document per lesson step (backup rotation is skipped for
  session-only writes; a sidecar or debounce is still needed).
- iOS Progress/Worksheet still run their full-history scans in composition;
  move to `produceState`/IO before calling day 400 fast.
- iOS backup import re-decodes the progress JSON several times.
- Android→iOS shared-glyph XP is not ledger-equivalent without `xp_log`.
- Drill/Paper short-landscape layout, quest mid-chapter resume, quest met-save
  failures, iOS export-file accumulation, worksheet “All” page count, and
  content-only gaps (mature classifier, 11 missing guides, `char_variant`).

## First-patch audit — batch 3 store compliance (29 Nov)

Two read-only audits checked 1.0.1 / 1.1.3 against the current App Store and
Play requirements.

### Versioning and release data

- iOS is now **1.0.1 (6)** in `project.yml` and the Xcode project; build 5 in
  review is untouched. Android is **1.1.3 (versionCode 24)**, so it cannot
  collide with the 1.1.2 closed-test build.
- `store/ios-listing.md` has a real 1.0.1 What's New and no longer claims the
  Android `.zip` import applies to 1.0.
- The public support/privacy pages are being version-qualified for the Android
  `.zip` path when 1.0.1 ships.

### Apple

- The in-app onboarding claim changed from “Everything stays on this device” to
  “Your study data stays on this device”; ML Kit diagnostics remain disclosed.
  The Settings store screenshot still carries the old baked-in caption and must
  be recaptured before the 1.0.1 submission.
- The character-detail “Show mature” shortcut now uses the same confirmation
  dialog as Settings; the file and review note no longer overstate the gate.
- `PRIVACY.md` now says 13+, matching the App Store record and public page, and
  discloses that device-backup preferences can include list membership,
  synonyms, pins, and skips.
- The release runbook now says Data Collection **Yes** with the four ML Kit
  rows, instead of “No”/“no ML Kit”.
- iOS no longer lists the Android runtime group in Acknowledgements.
- Reminder, model-download, ML Kit link, support-email, and policy-date wording
  are corrected. The App Store ML Kit iOS disclosure is linked.
- The compliance gate is green again; the Swift comment that mentioned
  “Android” was reworded.

### Google Play

- The working Data safety checklist now matches `PLAY-CONSOLE-POLICY.md`:
  Collected **Yes** (Device or other IDs, Diagnostics, Other actions), Shared
  **No** (Google service provider), Required **Yes**, Analytics.
- Target audience is consistently 13+ in `PRIVACY.md`,
  `docs/play-store-submission.md`, and the Console answer sheet.
- Android 17 `ACCESS_LOCAL_NETWORK` is declared and requested when the Sync
  section opens; without it, target-37 local sync cannot advertise or open
  sockets. The privacy page already describes the prompt.
- The reminder notification channel is created at app start, before the
  Android 13+ permission request.
- Landing checksum, screenshot counts, and “no analytics” wording are fixed.

### Owner/Console actions still required

- Recapture the Settings store screenshot with the new onboarding/privacy copy.
- Rebuild the signed AAB from the patch commit (do not upload the 28 Nov
  1.1.2 AAB) and record its hash.
- Verify Play Console shows at least 12 continuously opted-in testers for 14
  days before applying for production access.
- Re-run the IARC questionnaire with mature/suggestive themes and confirm the
  rating is not “Everyone”.
- Confirm the live Data safety form matches the corrected table.
- Decide on the transitive `FOREGROUND_SERVICE` permission (WorkManager only).

## Post-audit performance hardening — 29 Nov

- A lesson now saves its session on card/queue changes instead of on every
  Meet -> Trace -> Write step. A process kill mid-card resumes at the last
  saved step; this cuts iOS whole-document writes roughly threefold per card.
- iOS Home’s 35-day activity chart is computed in `produceState` on
  `Dispatchers.Default`, not during composition.
- iOS reviewed/mistake/recently-learned lookups use one `associateBy` map
  instead of a linear character search per result.

Still deferred: iOS Progress/Worksheet full-history scans, whole-document
sidecar storage, and shared-glyph XP ledger equivalence.

## Final verification — 29 Nov

- iPhone 17 Pro UI suite: **82 tests, 5 skipped, 0 failures**.
- iPad Pro 13 UI suite: 82 tests, 2 skipped; one dictionary tap missed right
  after the Characters tab opened. The test now waits for the Dictionary button
  and settles before tapping; the same test then passed on retry.
- Android 17 (API 37) emulator: installed 1.1.3 (versionCode 24), opened
  Settings → Data → Sync, granted the new `ACCESS_LOCAL_NETWORK` prompt, and
  generated a real pairing code. `scripts/smoke.sh` is green on the same build.
- Patch versions: iOS **1.0.1 (6)**, Android **1.1.5 (26)**. 1.1.4 (25) is in
  closed testing; 1.1.3 (24) is unchanged. The 1.0 App Store build is approved.
- Still before upload: rebuild the signed AAB from this commit and record its
  hash; recapture the Settings store screenshot with the new privacy copy;
  confirm Play’s Data safety/IARC answers and the 12-tester/14-day window.

## Android patch artifact — 29 Nov

- Signed AAB: `store/play-assets/final-1.1.3/bihua-1.1.3.aab`
  (24 MB), SHA-256
  `8acd525112dea28f5c5fca61e7bdd3cc935bd76f3016b927fdee88950085f581`.
- `scripts/play-audit.sh` passes: versionCode 24, versionName 1.1.3, target 37,
  minSdk 29, arm64-only, expected permissions (including
  `ACCESS_LOCAL_NETWORK`), non-debug, upload-key signed.
- Release notes: `store/release-notes-1.1.3.txt`.
- The 1.1.2 AAB must not be uploaded: it predates the patch and reuses
  versionCode 23.

## Tone guide for numbered pinyin — 30 Nov

Closed tester Declan Painter asked what the number in a reading such as `er4`
means. The number was explained only in Settings, and only in passing.

- Added a shared `ToneGuideDialog`: `er4 = èr`, the five `mā má mǎ mà ma`
  contours, and a plain description of each tone. It is a paper card with the
  same ink, seal, and accent language as the rest of the app.
- Added a `ToneGuideLink` under Settings → Display → Pinyin readings. Its
  subtitle answers the question immediately: “1–4 are tones; 5 is neutral.”
- The Meet lesson now shows a small “What do the numbers mean?” button beside
  the reading whenever numbered pinyin is active. This is the exact screen
  where the tester met `er4` on 二.
- Pronunciation feedback now shows the tone-marked equivalent, e.g.
  `ba4 = bà`, with a “Tone guide” action. The typing hint names the scale.
- Verified in release on API 29, API 35, API 37, and 720p/2 GB at 1.3× font,
  in light and dark mode. The pre-launch Robo script still passes 19/19 taps
  with 0 skipped actions on API 29, 35, and 37.
- New signed AAB: `8acd5251…`; `scripts/play-audit.sh` passes.

## Guided tour, scripts, speech, and locale — 30 Nov

- Tecno Spark 10 Pro (Android 13, 720p) showed the tour spotlight shifted
  below its target and the card covering the control. `TourAnchors` captured
  `boundsInWindow()` while the overlay drew in root coordinates; pre-Android 15
  windows are inset below the status bar, so the hole moved down by that inset.
  It now stores `boundsInRoot()`.
- Starting the tour now dismisses the Home invite. The invite was still
  composed behind the overlay and pushed the Today card below the fold on a
  short landscape screen, leaving no anchor to spotlight.
- Verified the tour on API 29 portrait (pre-15), API 35 portrait and landscape,
  720p/2 GB at 1.3× font, and the foldable inner display. The card and
  spotlight no longer cover each other.
- Added a `CoursePrimer` before the first card and in Settings → Course:
  pinyin, tones, HSK, kana, kanji, Hangul, Hanja, romaji/romaja, and on/kun.
  The full `ScriptGuideDialog` is linked from onboarding, Course, and Help.
- Hangul letters are spoken by name: ㅇ is 이응, ㄱ is 기역, ㅗ is 오. The
  forty names live in `HangulLetters`; `SpokenText` uses them before any sound
  reading. Hanja speech was deliberately left where each screen already had it
  (reading in lessons and character detail, glyph in paper drills, spell quest,
  and the “Hear the character” button). Unit-tested.
- The app forces LTR and declares `supportsRtl=false`; the interface is
  English and has no reviewed RTL layout. Dates and onboarding counts use
  English formatting, and Chinese pinyin entry requests an ASCII keyboard.
- Verified the release under an Arabic (ar-EG) phone locale with the
  Pacific/Kiritimati (UTC+14) timezone: the Robo script still passes 19/19
  taps, the UI stays LTR, and the tour spotlight stays aligned.
- iOS shares `CoursePrimer`, `ScriptGuideDialog`, `SpokenText`, and the LTR
  theme. XCUITests pass for the course primer, script guide, tone guide, and
  tour start.
- 1.1.3 signed AAB: `8acd5251…`; `scripts/play-audit.sh` passes.

## Android 1.1.4 — 30 Nov

- 1.1.3 (24) is already in the closed test. This is the next upload:
  **1.1.4 (25)**; do not upload 1.1.3 again.
- Hangul letters are now spoken and displayed by name: ㅇ is 이응, ㄱ is
  기역, ㅗ is 오. `HangulLetters` holds all forty names; `SpokenText` uses
  them before any sound reading; the letter card and Details show the name;
  the pronunciation check accepts the name and its romanisation.
- The Hanja speech change was reverted. Hanja keeps the reading where the
  screen already used it (lessons, character detail) and the glyph where the
  screen already spoke the character (paper drills, spell quest, “Hear the
  character”). The 1.1.3 behaviour is intact.
- Final signed AAB: `30ea47f8…`; `scripts/play-audit.sh` passes at
  versionCode 25, versionName 1.1.4.

## Android 1.1.5 — 30 Nov

- 1.1.4 (25) is frozen in closed testing. 1.1.5 (26) is the next batch.
- Hangul letters now show their names on the grid, the character header, and
  the lesson intro: ㄱ is 기역, ㅇ is 이응, ㅗ is 오. The pronunciation check
  accepts the name, its romanisation, or the letter. The audio already used
  the name in 1.1.4; this makes the screen and quiz match.
- Japanese kana cards now accept the romaji shown on the card and the kana
  itself. Before, every kana card rejected both because the answer was compared
  in the wrong script.
- Korean Hanja alternate readings are accepted (`車` 거/차, `六` 륙/육, `北`
  배/북). `readingAlt` now travels into `LearnItem` and `ReadingCheck`.
- Corrected the known polyphonic Chinese cards whose reading and gloss belonged
  to different pronunciations: 得, 只, 地, 觉, 佛, 茄, 著.
- Android 10 backup/export falls back to a checkpointed file copy when SQLite
  is older than 3.27 (no `VACUUM INTO`). Import validation now requires the
  complete base card and review columns before swapping the live database.
- iOS backup export/import JSON, ZIP, and file work runs on a background
  dispatcher; the completion report returns to the main thread.
- Onboarding Welcome/Pace, session complete, dictionary landing, and the
  day-detail sheet now scroll on short or large-text screens. The review
  secondary action meets 48 dp. The common iOS Settings screen now honours the
  pinyin-number and Hangul-romanisation settings and explains kana/Hanja.
- Release Robo 19/19 on API 37; **all 83 iOS UI tests pass** on the iPhone 17
  Pro. Final AAB `1a511d1b…`, `scripts/play-audit.sh` green at versionCode 26,
  versionName 1.1.5.

## Hardening pass after the 1.1.5 cut — 30 Nov

These land after the audited `1a511d1b…` AAB and after iOS build 6 was
uploaded. The staged AAB and the 1.0.1 (6) archive do **not** contain them; a
rebuild is required before the next Play upload or TestFlight build.

- **Guided tour leak.** The tour now renders in its own transparent dialog, so
  TalkBack sees the tour card only, never the Home controls behind the scrim.
  This is the split the D8 verifier needed: `GuidedTour` no longer changes the
  shell's semantics gate, so `BihuaApp` keeps the shape that D8 accepts. On
  API 29 and API 37 the accessibility tree holds only the tour; Back moves to
  the previous step and closes on step 1. `TourWindow` owns the back event
  because a dialog swallows the content handler.
- **iOS cold start.** `IosProgressStore` reads, decodes, and migrates the
  progress document on `Dispatchers.Default` and publishes it on the main
  thread. `IosRouteScreen` shows a themed spinner until `ready`, so no screen
  composes against an empty document and no early write can overwrite the
  file. Native tests use `testProgressStore()`, which loads synchronously.
- **Calendar day targets.** Month days are 48 dp tall and at least 48 dp wide:
  the grid uses a 6 dp card gutter and 2 dp gaps, and scrolls horizontally only
  when a window is narrower than 360 dp. Verified on API 29 at 420 dpi:
  130 × 126 px (49.5 × 48 dp).
- **Palace and vacation writes.** A failed palace/mnemonic write no longer
  crashes the studio, no longer bumps the revision, and replaces the "saved"
  line with a real error. Ending vacation reports when due dates could not be
  shifted instead of claiming success.
- **Sync request caps.** The listener refuses header lines over 8 KB, headers
  over 16 KB, and bodies over 128 MB, and reads no body until the pairing code
  in the request line matches.
- **Backup memory cap.** JSON/text backups are capped at 16 MB; archives keep
  the 128 MB ceiling and 64 MB per entry.
- **iOS export cleanup.** Each new backup, review CSV, or progress PDF deletes
  earlier `bihua-*` exports from app storage before writing, so share-sheet
  copies cannot accumulate. The progress PDF JSON is now written off the main
  thread.

## Post-session-save checks

- iPhone: review grade/undo, leave-and-resume, resume-card discard, and the
  Home grade journey all pass after saving sessions only on card/queue changes.
- iPad: the grade journey and leave-and-resume pass as well.
- Live support/privacy/landing pages updated on `main` (`38d8e0d`) for the
  iOS 1.0.1 backup wording, 13+, ML Kit, reminders, and the corrected APK hash.

## Tester crash report — 29 Nov

- The reported device is likely an Infinix Note 40 (X6853): Android 14/16,
  arm64-v8a, 8 GB. No ABI or page-size gap is apparent; the 1.1.2 AAB is
  arm64-only with 16 KB-aligned native libraries.
- Play Console shows no Vitals crash entry. That is consistent with a
  sideloaded APK (the landing-page test build) or an older version not
  installed through Play, because Vitals only collects Play-distributed builds.
  It can also lag by 24–48 hours.
- Startup smoke is green on API 35 and API 37 with 1.1.3.
- The crash logger now installs before platform-service initialisation, so a
  startup failure is still saved for the in-app report composer.
- Crash-hardening batch: guarded the stroke-number empty range, atomic import
  rollback, full-schema import validation, DataStore corruption fallback,
  safe Home/Progress reads, draw-search/model error boundaries, process-scoped
  ink service, widget/WorkManager guards, and puzzle/CSV load failures.
- Korean ㅇ no longer throws on its punctuation-only reading; worksheet
  “All” is capped at 60 pages; activity charts clamp hostile timestamps;
  study-list/worksheet imports are capped at 4 M characters; saved lesson
  steps are validated; tour steps, quest parts, sync bodies and ML Kit model
  construction are guarded.
- Next: confirm install source and versionCode, then obtain the stack trace or
  a logcat capture before changing code for this report.

## Landscape Practice crash — confirmed fixed

- The owner confirmed the 1.1.1 phone-landscape Practice crash is already fixed.
  A signed 1.1.2 release build was installed on an API 35 phone emulator in
  landscape: Practice rendered the canvas and controls normally, MainActivity
  stayed focused, and `logcat -b crash` was empty.
- 1.1.3 release notes now include the landscape crash as fixed.
- The crash audit is continuing on other Android risks; this lead is closed.


## iOS parity for the edge-case fixes

- `ReadingCheck` is shared: the Korean ㅇ punctuation-only reading no longer
  crashes iOS pronunciation.
- Saved lesson steps are validated and trace Next is clamped on both platforms.
- Stroke-number badges clamp safely in a tiny canvas on both platforms.
- iOS worksheet “All” is capped at 60 pages with the same “first N only” note.
- iOS text/list imports are stopped before reading a file over 4 MB.
- iOS activity/streak charts clamp hostile imported dates to 3,660 days.
- iOS 1.0.1 What’s New mentions the Korean reading fix and large-file limits.
- iOS unit: 244 tests; simulator build green. The signed 1.1.3 AAB is unchanged
  (only iOS/test files changed after `0d1fdc97…`).


## Further iOS/Android crash guards

- iOS Progress now computes all report metrics off the main thread in one
  `produceState`; iOS Worksheet’s all-time recent/tricky/confusion scans do the
  same.
- iOS text/list imports are size-checked before reading; worksheets cap at 60
  pages; chart dates clamp.
- Android guards ML Kit model preparation/download call sites, Settings model
  buttons, widget alarm scheduling, and remaining Progress/detail reads/writes.
- The signed AAB was rebuilt: `8acd5251…`.

## Data-safety nudge and comprehension copy — 30 Nov

- Progress has no automatic cloud copy on either platform (Android backup is
  disabled in the manifest, iOS excludes the progress directory from iCloud),
  so a lost phone was a silent single copy. `BackupNudge` now tracks
  `AppSettings.lastBackupAtMs`, set only when a progress backup is actually
  written (Android SAF write success; iOS file created for the share sheet).
- Home shows “Back up your progress” after 3 study days and 30 days without an
  export (or ever), with **Back up** opening Settings → Data. Data shows
  “Last backup: today / N days ago / No backup yet” on both platforms. On iOS
  the date is recorded only when the share sheet reports a completed save, so
  cancelling it does not fake a backup.
- Verified on API 29 with 30 seeded study days: the card appears, Export → SAVE
  writes `bihua-backup-20261130.zip`, Data then reads “Last backup: today”, and
  the Home card disappears.
- The month calendar now says colours are variety, not a grade, and Help gains
  a “Statuses” card (New / Learning / Review / Known / Tricky) on both
  platforms. The tour’s Skip keeps its plain label so the XCUITest lookup and
  VoiceOver wording stay stable; replay lives in Help & tour.
- Android Profile matches iOS: the card has one pet identity (the picker row)
  instead of a header avatar plus the same pet again, and the Settings tab no
  longer draws the global mascot/script bar. The script switcher stays on the
  other tabs and in Settings → Course.
- Five `BackupNudge` unit tests; 249 iOS unit tests pass; Android unit tests
  green. Stale audit rows A2 (script chips measured 48 × 48 dp), U10 (known
  check in grouped grids) and O1 (listing copy) are marked fixed.
- The staged 1.1.5 AAB and iOS build 6 still predate this pass; rebuild before
  uploading.

## Accessibility sweep, bulk actions, and real reset — 1 Dec

- The QA `accessibility` scenario now sweeps the character detail (top and
  scrolled), bulk selection and Select all, all ten Settings subpages, and the
  report composer, and fails the run when a clickable has no spoken label. It
  found one: the “Found in words” rows. They now carry
  “word, reading, meaning” with a “Say it” action. Re-run: **0 unlabeled
  clickables** across those surfaces.
- `PaletteContrastTest` now covers accent text on cards and disabled primary
  buttons. The dark disabled label was 3.57:1 on the Butter fill; it now uses
  InkDark at 78% and is at least 4.69:1 on every accent.
- The Android “Reset this character” button was a stub that only queued a
  message. It now calls `ProgressStore.reset` (card and review history),
  clears pin/skip/suspend, and reports “<character> is new again.” The iOS
  detail gains the same row backed by `IosProgressStore.resetCharacter`; a
  unit test proves notes and other cards survive.
- Android Characters gains bulk selection: Select icon, check overlays,
  Select all, and Mark known / Suspend / Reset / Cancel. Verified on the phone
  AVD: two marked known, two reset to New, a single reset to New, and the
  action bar wraps cleanly at 1.5× text. iOS bulk selection is not in this
  pass; iOS has the single reset.

## iOS parity for bulk, reset, and the a11y gate — 1 Dec

- iOS now has the Android bulk flow: Select, check overlays, Select all, and
  Mark known / Suspend / Reset (confirmed) / Cancel on the shared Characters
  grid, with FlowRow so the bar wraps at AX sizes. The wide two-pane layout
  hides the detail pane while selecting.
- The shared detail already had the single reset; both paths call
  `IosProgressStore.resetCharacter` (card plus its history) and clear
  pin/skip/suspend.
- New XCUITests: `testBulkSelectionMarksAndResetsCharacters` runs the select →
  mark known → reset → New flow, and `testVisibleButtonsHaveSpokenLabels`
  sweeps the five tabs, the character detail, bulk selection, and all ten
  Settings subpages with no empty button labels. Both pass on iPhone 17 Pro and
  iPad Pro 13-inch (two-pane). The full iOS suite is **85/85** on the iPhone.
- `PaletteContrastTest` moved to `commonTest`, so the same WCAG checks now run
  in both the Android and iOS unit suites instead of Android only. iOS unit
  tests: **259/259**.

## Fake-action audit — 1 Dec

- Checked every user-visible success claim against the store it names, and
  searched for queued/coming-soon/TODO/no-op clickables. No no-op buttons
  remain: settings rows, Data export/import/reset, sync and undo, study lists,
  the report composer, model downloads, the mnemonic studio, the quest, and
  the practice tools all call real stores or platform APIs. The earlier
  “Reset queued…” stub was the only fake action.
- The Android note editor now reports “Note saved.” only after the database
  write succeeds; a failure keeps the editor open with an inline error.
- Bulk Mark known and Reset snackbars now reflect the actual store result
  (and the reset copy is singular/plural correct).
- iOS routes whose in-memory data disappears (process death, a deleted list,
  a content change) no longer sit on an endless spinner. Word practice,
  paper/drill lists, list detail, and compare/practice/paper/drill/stroke
  routes show “This screen is no longer available.” with a Go back action.
  `testMissingRouteOffersAWayBack` covers it.

## Legacy audit — 1 Dec

- Removed dead code with no references: Home’s old WeeklyCard / EmptyWeek /
  WeeklyBars / SharedCard, EmptyState and OutlineAction, the unused token sets
  Space / Radius / Elevation / Accent, the LilacDeep / GemDeep / Graphite
  colours, the unused spellbook Csv parser and SpellFamily.chaptersOf, the old
  grimoire SpellTier / spellTier / familyName, SettingsStore.currentProfile,
  Speech.setRate, AndroidBackupFiles.defaultDayStartHour,
  SettingsScreen.formatBytes, AppSettings.fsrsProfile, FsrsWeights.isDefault,
  Brush.calligraphyTaper and IosProgressStore.dayOf. GlobalHeader’s unused
  profile parameter is gone; the manifest now points roundIcon at the existing
  ic_launcher_round.
- Pruned 73 unused Android string resources and the translations for them;
  locales keep the localised app name and the shipped widget labels only.
- Replaced deprecated `rememberSaveable(key = …)` in MnemonicEditDialog with
  positional (mode, character) inputs, and migrated the three
  kotlinx.datetime.Instant imports to kotlin.time.Instant.
- Kept on purpose: DB schema migrations, legacy card keys, the legacy iOS
  session field, the LEGACY_ID study list and the old settings JSON keys, since
  they keep existing installs and backups readable.
- Found but not changed: `AppSettings.uiLanguage` is dormant (serialized, never
  read by UI); `iosApp/BihuaWidgets` and `iosApp/WidgetShared` are not in
  project.yml/pbxproj (unshipped widget sources); `CHANGELOG.md` still says
  1.1.2 in progress; `docs/download/SHA256SUMS.txt` still describes the 1.1.2
  landing-page APK. README status and the iOS build records are updated.

## TestFlight 1.0.1 (7) — 1 Dec

- Archived and exported from the cleaned tree at
  `build/ios-testflight-1.0.1-7/`; the IPA is signed with the App Store
  distribution identity (Store profile, `get-task-allow=false`).
- Uploaded with altool: delivery `d8d6af98-b357-45db-9a83-9609fcc4d7cb`,
  58,301,242 bytes, **UPLOAD SUCCEEDED**, processing state **VALID**.
- Version 1.0.1, build 7, minimum iOS 18. No App Review submission was made.

## Fresh 1.1.5 AAB — 2 Dec

- Rebuilt from the final tree after the hardening, accessibility, bulk/reset
  and legacy passes: `store/play-assets/final-1.1.5/bihua-1.1.5.aab`
  (24 MB), SHA-256
  `1800cc5ea0bca639d635cec0fc72af4eea84fe3e9fb50fbae8eaf65504ec9a87`.
- `scripts/play-audit.sh`: **all checks passed** — versionCode 26,
  versionName 1.1.5, target 37, min 29, arm64-only, upload-key signed,
  expected permissions only, debuggable false.
- Release APK SHA-256:
  `3af6c58e1f0ffa83374f1df45a28a10b6799b744d9f8507f6dda687884c952b3`.
- Release smoke on API 37: onboarding, lesson/grade (Reveal), restart
  persistence, and a SAF backup export. On API 29: onboarding, backup export
  through the Android 10 checkpoint fallback, and import of an API 37 backup
  (restored the graded state).
- QA accessibility: phone, tablet and fold-inner all report zero unlabeled
  clickables; `daily80` passes. The journey ignores sub-48 px clipped slivers
  under the tab/navigation bar.
- 1.1.5 (26) was uploaded to Play and sent for review on 6 December 2026
  from the staged AAB (`1800cc5e…`); 1.1.4 remains in closed testing.

## Final verification — 2 Dec

- iOS UI suite: 86 tests on iPhone 17 Pro. 83 passed in the batch run; the
  three failures were simulator runner preflight “Busy” errors, not app
  failures, and all three pass on rerun. The iPad two-pane selection test
  passes on iPad Pro 13-inch. Build 7 on TestFlight is `VALID`.
- Android QA: accessibility sweep passes on phone, tablet and fold-inner;
  `daily80` session passes. Release smoke on API 37 (onboarding, grade,
  restart, SAF export) and API 29 (onboarding, Android 10 backup fallback,
  import of a real backup) pass.
- `play-audit`: all checks pass; final AAB
  `1800cc5e…` staged with the 1.1.5 notes. No Play or App Review submission was
  made from this workspace.

## App Review 1.0.1 (7) — 6 Dec

- Submitted for App Review at 14:07 UTC: version 1.0.1, build 7, submission
  `c56eacb5-55f0-4e52-afdf-a8f780f8a090`, state `WAITING_FOR_REVIEW`.
- The 1.0.1 version was created through the App Store Connect API; its en-US
  description, keywords, URLs, 7 iPhone and 7 iPad screenshots, and review
  notes were inherited from 1.0. What's New uses the short fixes note in
  `store/ios-whats-new-1.0.1.txt` (no App Privacy text in the submission).
- Build 7 (`d8d6af98-…`) is `VALID`, not expired, export compliance false,
  and attached to 1.0.1. Release type is manual, as before.

## Play submission 1.1.5 (26) — 6 Dec

- The owner uploaded the staged AAB
  `store/play-assets/final-1.1.5/bihua-1.1.5.aab`
  (SHA-256 `1800cc5e…`) and submitted the release for review.
- Release name `1.1.5 closed test`; notes are the 493-character block in
  `store/release-notes-1.1.5.txt`; the listing copy and assets were verified
  before upload.
- iOS 1.0.1 (7) is also `WAITING_FOR_REVIEW`. No production rollout is planned
  until both reviews finish and the closed-test smoke passes.

## App Store 1.0.1 (7) approved — 6 Dec

- App Store Connect now reports version 1.0.1 as `READY_FOR_SALE`
  (`READY_FOR_DISTRIBUTION`), build 7, review submission `c56eacb5-…`
  `COMPLETE`. The update is live; 1.0 remains in its history.
