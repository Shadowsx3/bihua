# iOS parity work queue

Android is the source of truth. Each item is ported to `commonMain` where
possible, then adapted to iOS only at the native shell seam. Sync and widgets
are out of scope.

## Done

- [x] Shared ink engine, stroke guides, sanitizer, sounds, and readers.
- [x] Full spell quest and grimoire, including two-page tablet layout.
- [x] Full lesson screen: Meet, Trace, Write, checks, FSRS grades, reasons,
      mnemonics, resume, pronunciation/meaning, study words.
- [x] Full practice and word-practice screens: guide, order, brush, eraser,
      undo/redo, shape/order evidence, ML Kit check.
- [x] Practice tab before Progress on both platforms.
- [x] Characters grid: search, status chips, collapsible level headers,
      level/frequency/writing filters, draw search, three-column grid.
- [x] Character detail: practice, sheet, drill, compare, review, study list,
      known toggle, notes, structure, words, history, memory hook.
- [x] ML Kit reader sanitization matches Android script, duplicate, and
      single-glyph rules; verified on an iPad.
- [x] iOS 18 minimum; Xcode archive and App Store IPA export succeed.
- [x] Live policy and App Privacy answers updated for linked ML Kit.

## Next, highest visible value

- [x] Guided tour with iOS-safe steps: all Home, Characters, Practice,
      Help, Reveal, and About stops; peer sync is omitted.
- [ ] Full Android Character detail extras: in-screen dictionary, memory
      levels, shared-glyph setting, priority/skip/suspend, synonyms, family.
- [ ] Dictionary parity: draw search and the full word detail.
- [ ] Progress parity: range selector, charts, and the complete PDF controls.
- [x] Settings parity: search, all shared sections, Android-equivalent options,
      real reminder scheduling, local weight fits, and backup scopes. Sync,
      widgets, orientation lock, shared-glyph cards, known-list import, and
      handwriting-model management stay off iOS until their platform seams exist.
- [ ] Study lists: Android import/export, word lists, and add-from-anywhere.
- [x] Mnemonic Studio and memory-palace screens (`e4eba73`, merged; focused XCUITest still to run).
- [x] Known-list import (`87eab80`, merged).
- [ ] iPad and landscape verification for every screen.
- [ ] Full UI suite on iPhone and iPad; update screenshots.
- [ ] Upload the final build to TestFlight after App Privacy is saved as Yes.

## Rules

- No mock data, no placeholder actions, no fallback guide ids.
- Shared UI uses the real content, progress, study-list, and reader stores.
- Keep the native iOS tab bar, navigation stack, sheets, and share/file pickers.
- Re-run `make check`, `make lint`, `make compliance`, the UI suite, and the
  content audit after each batch.

## Current handoff

Last green state: `4c7517d` (`polish(ios): collapsible character levels, draw search, and practice-first tabs`).

Verified:

- `make check`, `make lint`, `make compliance`: green.
- iOS 18 simulator build: green with only the Compose/AppIntents warnings.
- Key UI journeys: lesson, practice, sheet, word practice, quest open/leave,
  character search, character actions, draw search, grimoire.
- ML Kit on a physical iPad: model download and `Reads as` result.
- Android debug APK and Android compile: green.
- No release archive or IPA is retained; do not upload yet.

After the next batch:

```bash
make check
make lint
make compliance
python3 scripts/ios-content-check.py
scripts/ios-ui-tests.sh "iPhone 17 Pro"
scripts/ios-ui-tests.sh "iPad Pro 13-inch (M5)"
. scripts/env.sh && ./gradlew :composeApp:bundleRelease
```

The Android release artifact is stale and must be rebuilt before it is used.
The App Store Connect App Privacy answer must be saved as **Yes** before the
first upload. Build/version remain `1.0` / `1`.

Known polish items still open are the unchecked rows above. Keep Android as the
source of truth; port the screen or flow to `commonMain` first, then wire only
the platform seams.

## Onboarding backup education

Sync is intentionally excluded, so onboarding must teach device migration:

- Add a final “Keep it safe” page after the course/pet choice.
- Explain: progress is local; use Settings → Export backup to a file; on a new
  device use Settings → Import backup; the file is the user's, not an account.
- Provide a real “Back up now” action that opens the existing export flow, plus
  “Later” to continue.
- Do not force file access or sign-in. Both Android and iOS should show the same
  page and use their real backup/import seams.
- Keep the copy short; link to the support page for step-by-step restore.

## Testers Community follow-up

- [ ] Settings → Rate Bihua: Android Play listing/in-app review, iOS App Store
      review/listing once the record exists. Neutral timing, dismissible.
- [ ] Android root Back confirmation: “Leave Bihua?” Stay/Leave, optional
      setting, never on inner navigation screens.
- [ ] Settings → Send feedback: use the support page/email. No analytics,
      accounts, forums, or community features.
- [ ] Complete the guided tour beyond the four Home stops, using only real
      anchors; show the tour invite during onboarding as well as Home.
- [ ] ASO keyword refresh: learn Chinese characters, hanzi, kanji, hangul,
      stroke order, handwriting practice, dictionary, spaced repetition.
      Natural language, no stuffing.

## AppDadz accessibility/colour audit

- [ ] Dark theme contrast failures from report pages 12–13: “Today” pill,
      “No reviews due”, “10 new characters ready”, calendar selected day,
      “3163 total”, “Draw first”, “Save”. Target 4.5:1 for normal text and
      3:1 for large text/UI.
- [ ] Replace pastel-on-pastel text with dark ink on light accents, or white
      on sufficiently deep accents. Audit light and dark palettes.
- [x] Raise flagged touch targets to 48dp Android / 44pt iOS
      (calendar day cells, undo, compact chips). Month calendar days are now
      48 × 48 dp (common `StudyCalendar`, so 48 pt on iOS too), with a
      2 dp gap and a 6 dp card gutter; the grid scrolls only below 360 dp.
      Stroke playback, undo, quest trays, pager pills and preset chips were
      raised earlier. Day details are reached through the month grid; the
      year heatmap remains a compact overview of past days.
- [ ] Remove duplicate accessibility descriptions: give every calendar arrow,
      day, and icon a unique action label (e.g. “Previous month”,
      “24 November, 3 reviews”).
- [ ] Re-run Accessibility Scanner on Home, Characters, Practice, Progress,
      Settings, and the quest; attach before/after evidence.

## Consolidated report follow-up (both PDFs)

Old-build note: both reports predate the current 1.1.2/1.0 builds. Keep only
findings that still reproduce.

Still to implement/verify:
- [ ] Fix wrapping pills/badges such as “None yet”; keep short labels on one
      line and give buttons consistent padding.
- [ ] Verify nested corner radii in the floating bottom bar; inner selected pill
      must match the outer container.
- [ ] Verify content is not cut off under the floating bar on Home, Characters,
      Practice, Progress, Settings, and the quest; keep safe-area/bottom insets.
- [ ] Evaluate a collapsing Characters header; collapsible level headers are
      already present.
- [ ] Add meaning plus two translated example sentences after a checked
      Practice attempt, not only in lessons.
- [ ] Add an unmistakable completed/known checkmark to both grids while keeping
      level headers compact; keep new/learning/review states distinct.
- [ ] Add English/VoiceOver names to the compact script chips.
- [ ] About: Terms, Privacy, Send feedback, and acknowledgements.
- [ ] Rate Bihua, root Back confirmation, feedback entry, full tour, ASO keyword
      refresh.
- [ ] Contrast, 48dp/44pt targets, unique accessibility descriptions, AX5,
      TalkBack 2× and VoiceOver passes.

Deliberate non-goals (do not implement):
- Login/cloud sync and community forums: excluded by product scope.
- Analytics: no tracking/analytics SDK.
- Auto-grade/auto-check at 90%: conflicts with self-grading; manual Check stays.
- Premium cloud backup: no accounts or server.

Conditional fixes to verify on device, not assume old:
- Dark/light contrast on Home cards, calendar, disabled/primary buttons.
- “Send feedback”/about links.
- Notification permission rationale.
- Release logging and `allowBackup=false`.

## Testers Community report decisions

- [ ] Surface the guided tour in onboarding, not only as a dismissible Home
      card; provide “Take the tour” and “Skip”. The full tour must use real
      anchors and include the Android stops that exist on iOS.
- [ ] Add a one-line “Send feedback” path to the support page/email.
- [ ] Keep a regular update cadence; no in-app community or analytics SDK.
- [ ] Community forums, social features, and analytics are deliberate
      non-goals because they require accounts/moderation/tracking.
- [ ] Accessibility remains an ongoing gate for every new screen.

## Spell quest screenshot/device pass

Code is ported and basic UI tests pass, but the full visual flow is not yet
screenshot-verified.

- [ ] iPhone, real device with ML Kit: gate → Start the road → draw a real
      character → black ink + working green guide → recognition → cast/effect
      → result → Walk on.
- [ ] Grimoire: open, turn pages, inspect a spell, choose a gift spell.
- [ ] Chapter transition and chapter banner.
- [ ] iPad landscape in a real landscape window: two-page tablet layout.
- [ ] Re-check the road screen card/clipping after the light-palette and leave
      fixes.
- [ ] Capture store-quality screenshots: quest gate, cast circle, result,
      grimoire page, tablet spread.
- [ ] Verify no white ink/guides in dark system appearance; the quest must stay
      on its light paper palette.
- [ ] Add/extend UI tests for cast/recognition and grimoire selection where the
      simulator cannot exercise ML Kit.

## Spell quest next subtask

- [ ] Make the quest a true standalone iOS screen: no native tab bar, keep a
      clear back/Leave action, and extend the night/paper background across the
      whole window including safe areas. Match Android’s own-screen behavior.
- [ ] Fix the automatic grimoire gift drawing: when a spell is chosen from the
      grimoire, the real guide strokes must be visible in the casting circle
      (currently invisible). Reuse the same guide/player path that works in the
      grimoire and Practice; do not add a second fake animation.
- [ ] After a valid cast, lock the cast/draw/book actions until the result is
      acknowledged and the learner taps Walk on/Next. Prevent double casts and
      confused re-taps; keep manual drawing usable before the cast.
- [ ] Do not regress the grimoire guide, which currently works.
- [ ] Verify on iPhone and iPad with screenshots: gate → road → grimoire gift
      guide → cast → result → next scene.

## Word practice check dialog bug (after parity)

Evidence: `.qa/word-practice-dialog-bug.png` (iPad landscape, current build).

- [ ] The “Handwriting check” result must be a real modal dialog/sheet, not an
      inline overlay that shifts/rotates the writing canvas.
- [ ] Keep the canvas fixed in place; open the result above it without
      reflowing the header, tabs, or drawing area.
- [ ] Make the dialog responsive on iPad portrait and landscape; no vertical
      “Try again / Show answer” strip or detached card.
- [ ] Preserve the one-by-one/whole-word modes and the real recognition/order
      feedback.
- [ ] Add iPhone portrait/landscape and iPad portrait/landscape screenshots as
      regression evidence.

## Full-screen chrome hiding (tablet + phone)

- [x] Onboarding, spell quest, review, and other immersive flows hide the tab
      bar/navigation chrome on iPhone and iPad and restore the selected tab on
      exit (`d9e119f`).
- [x] iPadOS 18+ uses `BihuaTabBarController.setTabBarHidden(_:animated:)`.
- [x] Android omits the bottom bar/rail while the quest owns the screen.
- [x] Chrome is reconciled on `viewDidLayoutSubviews`; rotation and Stage
      Manager resizing do not leave it hidden or flash it.
- [x] Focused iPhone/iPad UI checks pass for onboarding, quest rotation, and
      review swipe-back.

## Remaining parity gaps (release queue)

- [x] Word practice landscape canvas + real modal check result (`d9e119f`).
- [x] Full-screen chrome hiding for onboarding/quest/review on iPhone/iPad and Android.
- [x] Android runtime check for landscape word practice and quest chrome
      (Pixel 6, debug build): two-pane canvas holds at 1080x2400 rotated, reveal
      keeps the canvas fixed, quest hides the bottom bar and uses light status
      icons, onboarding "Keep it safe" shows the numbered stepper. Evidence in
      `.qa/android-audit/after-*.png`. The check dialog itself is shared with the
      iOS-verified composable; its Android recognition path still needs one
      model-ready run.
- [x] Full guided tour: 10 real stops across Home, Characters, Practice and Settings (`87cf076`, merged).
- [x] Android backup-format import, staging validation, unsupported-key report, list import preview and delete confirmation (`5a358f9`, merged).
- [~] ML Kit model downloader: real per-tag readiness, proactive prepare for the
      active script, mutex-free state bridge, real download with failure state.
      Still to add: the visible Settings/Home model row with progress/retry.
- [ ] Apple Pencil pressure support.
- [x] Mnemonic Studio and memory-palace screens (`e4eba73`, merged; focused XCUITest still to run).
- [x] Known-list import (`87eab80`, merged).
- [x] Clipboard actions and writing-flow orientation lock (`87eab80`, merged).
- [ ] Rate row on iOS once the App Store record exists.
- [x] Study-list import preview and delete confirmation (`5a358f9`, merged).
- [x] Shared lesson/session planner across Android and iOS (`e92bade`).
- [x] Character detail Android-parity layout and filter pills (`4e82ef7`).
- [ ] Contrast, TalkBack/VoiceOver, Dynamic Type/AX5, unique labels, 48dp/44pt sweep.
- [~] Spell quest full-bleed/docked layout on iOS (`89a3ac9`); gate and card
      verified, gift-stroke result still needs a device screenshot.
- [ ] Final full iPhone/iPad suite, screenshots, Android AAB rebuild, archive/TestFlight.

## Branch reconciliation (27 Nov)

All subagent branches are merged into `ios/kmp`:

- `feat/tour` → 10-stop guided tour.
- `feat/backup` → Android ZIP backup import, list preview/delete.
- `feat/mnemonic` → Mnemonic Studio and memory palace.
- `feat/misc-parity` → known-list import, clipboard, orientation lock.
- `feat/compare` and `feat/licenses` were merged earlier.

Focused device verification is still required for the mnemonic UI test, the
gift-stroke result, and the orientation lock on a real phone.

## Lesson order parity (must fix)

The iOS session queue reimplements Android's instead of sharing it, so the
lesson order can diverge.

- [ ] Move `ReviewQueue` to `commonMain` and add one pure `SessionPlanner`.
- [ ] Feed both stores the same card facts: due, last review, FSRS long/short,
      known/leech, shared-glyph resolution.
- [ ] Use `Curriculum.order` for new cards on iOS (it currently keeps raw list
      order).
- [ ] Use `dayStartHour` and `shareIdenticalGlyphs` for the daily new allowance.
- [ ] Apply ease-back to the requested session size, not the built list size.
- [ ] Add a shared fixture test that asserts identical ordered IDs from the
      Android and iOS inputs.

## Spell quest gift result

Root cause: the gift effect captured `bookGuide` in a `snapshotFlow`; because it
was a plain local value, the flow never saw the asynchronously loaded guide, so
the player was never started. The effect is now keyed on `bookGuide` and plays
when it arrives. Tracked by `testGiftFinishesDrawingItsGuide`.

## Performance pass (in progress)

High-load paths that must stay off the main thread and bounded in memory:

- [x] Progress persistence is async/coalesced with a flush path; ~80.6 ms →
      ~4.7 ms amortized per grade on a 10k-event history.
- [x] Content cache: 2-entry LRU; RMS 416→345 MB after all four scripts on
      iPhone, 405→326 MB on iPad.
- [x] Guide shard cache: 6-shard LRU instead of all 32.
- [x] XP and aggregation scans are off the main thread; shared `XpLedger`
      matches Android and Home/review use it.
- [x] Quest/backdrop/rune/live-ink allocation audit; drawWithCache, one live
      canvas layer, hidden animations stop.
- [x] Android allCards/cardFor allocation cleanup and Home status off-thread.

## QA status after the interrupted runs

- Android phone: 10/12 completed scenarios passed; debug QA bridge manifest bug
  fixed; 111 phone scenarios and all fold/tablet profiles still unrun.
- iOS iPhone: 46/56 passed, 0 failures, 10 not run; iPad suite not started.
- Both findings docs are merged: `docs/android-qa-findings.md`,
  `docs/ios-qa-findings.md`.

## Session parity notes

- XP now comes from the shared `XpLedger` over stored review history; Android
  backups still do not carry `xp_log`, so imported progress replays XP rather
  than preserving the original ledger.
- A manually seeded FAIR card that becomes known on its first review of a day
  can miss the +20 known bonus because the seed known-state is not stored.
- Save failures are reported asynchronously; a grade may briefly show “Grade
  saved” before the failure notice.

## No-stub closure (latest)

Fixed:
- real ML Kit readiness/download, no silent `canReadNow`
- real variants and XP ledger
- course-scoped activity/learned/streak and Home new-today
- confusions from stored review data (pair recording is the remaining depth)
- due-aware reminders with permission status and test action
- content load error + Retry, previous content retained
- in-app report composer with preview/Copy/share, no fake sent state
- speech stop and unavailable-voice alert
- worksheet render failure alert
- dead quest branch removed

Still intentionally absent or outstanding:
- [~] richer progress PDF/worksheet parity (agent running)
- [x] iPad Characters two-pane grid+detail (`feat/tablet-onboarding`; tile selection updates the right pane, filters fall back to the first result)
- [x] onboarding pace/brush/recall/share-progress pages (`feat/tablet-onboarding`; every choice persists before Home)
- [x] quest ambient soundscape, verified through AVFoundation runtime logs.
- [x] visible model status with ready/downloading/failed/unavailable and retry.
- Apple Pencil pressure
- Rate row (blocked by the App Store record)
