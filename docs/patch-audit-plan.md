# First-patch audit plan — 29 Nov 2026

## Goal

Ship **one** strong follow-up build per store, not a stream of small patches.

- iOS: 1.0.1 after 1.0 leaves App Review and the owner releases it.
- Android: next closed-testing build as soon as the 14-day / tester window allows
  (owner estimate: ~3 days), then promote only after approval.
- No changes to App Store build 5 while it is in review. No Play production
  rollout.

The patch must be worth waiting for: real logic fixes, no speculative refactors,
no "polish churn", and no new feature surface.

## Guardrails

- Android is the source of truth; iOS must match behaviour, not copy quirks.
- No mocks, placeholders, dead rows, fake success, or hidden stubs.
- No iOS widgets, sync, accounts, analytics, community, or auto-grading.
- Practice before Progress on both platforms.
- Two audit agents at a time, maximum. Each report is verified by the main agent
  before any fix.
- Every fix needs a repro, a test where the layer allows it, and a note in
  `docs/night-status.md`.
- Every UI change needs screenshots at default and AX5/large text, light and
  dark, phone and iPad where the surface differs.
- Reject a finding unless it is reproducible in the shipped code or a real
  external-data path.

## Triage

| Level | Meaning | Action |
|---|---|---|
| P0 | Data loss, crash, wrong grade/schedule, store rejection | Fix before the patch |
| P1 | User-visible wrong state, XP/streak/report mismatch, broken flow | Fix before the patch |
| P2 | Narrow or defensive path, confusing but recoverable | Fix if cheap; otherwise document why not |
| Nit | Style, wording without behaviour | Skip unless it hides a real defect |

## Workstreams and batches

### Batch 1 — now (two agents)

**A. Session, review, undo, lifecycle, cross-surface metrics**
- Learn/Review state machines on both platforms: grade → undo → regrade,
  double taps, rapid Next/back, leave mid-session, resume, completion, XP and
  level-up feedback, task switching, hints, Again/skip.
- Undo semantics: card restore, review log, XP log/ledger, player XP, stats,
  due count, streak; undo after restart/background; repeated undo.
- Day rollover, DST, timezone, `dayStartHour` change, vacation start/end while
  the app is open or backgrounded.
- Home vs Progress vs widgets vs settings stats vs PDF data: due/new, activity,
  forecast, memory buckets, weakest/strongest, recent mistakes, per-course
  filters, shared glyphs.
- Paused session XP baseline, per-course sessions, import/export of sessions.
- Pin/skip/suspend/list practice/ease-back interactions.

**B. Content, search, backup, data integrity, PDFs, speech, settings**
- Shipped content DB invariants for all four courses: word/character rows,
  ordering, duplicates, glyph groups, levels/frequency, mature flags, examples,
  stroke/guide coverage, spellbook data.
- Search parity: characters, dictionary, compare picker, list add; tones, marks,
  spaces, substrings, meanings, mature gating, limits and ordering.
- Backup: zip/JSON validation, size and decompression limits, corrupt entries,
  path traversal, atomicity, partial failure, idempotency, cross-platform
  round-trip, new fields (`sessions`, per-review `xp`, `cleared`), file cleanup,
  honest error messages.
- Study lists: imports, dedupe, words, presets, legacy migration, export
  quoting, huge lists, missing characters.
- PDFs: worksheet and progress PDFs with empty/oversized data, long names,
  missing strokes, page limits, share sheet.
- Speech/audio: voice availability per course, toggles, interruption, fallback
  copy, sounds/haptics.
- Settings: sanitization, migrations, invalid ranges, sharing overrides, theme,
  profile, settings-only restore.

### Batch 2 — after batch 1 reports are verified/fixed

**C. Recognition, model, and practice/quest state machines**
- ML Kit download/cancel/failure/offline paths, repeated model checks, reader
  cache, recognition cancellation, stale results, error copy.
- Stroke order grading, compare picker/removal, paper check, drill, word
  practice, practice canvas edge cases.
- Spell quest generation/solving, met/chapter accounting, grimoire, gift
  cancellation, reduce motion, back stack, resume after killing the app.
- Android/iOS parity for every above flow.

**D. Persistence, concurrency, crash safety**
- Writes that can interleave: rapid grade/undo/session save/settings update;
  background file writes; SQLite transactions; iOS document flush; failure
  surfacing.
- App background/foreground, process death, low storage, corrupt file recovery.
- Large histories, 500-card known imports, long study lists, memory/time.
- Cross-version backups: a 1.0.1 iOS document (`sessions`, per-review `xp`,
  `cleared` cards) imported by shipped Android 1.1.2 / iOS 1.0, and the
  reverse. A cleared card currently looks like a NEW card with due 0 to an old
  reader, which would resurrect the phantom-card bug. Decide whether to
  version the document or retire cleared placements into a field old readers
  ignore.

**E. Math and edge values**
- FSRS-7/SBD: first review, again/hard/good/easy, retention bounds, maximum
  interval, elapsed-day rounding, leech thresholds, undo.
- XP/level/streak arithmetic: day boundaries, timezone changes, shared glyphs,
  manual levels, cleared cards, imports.
- Known-import scheduling and per-day spread.
- Cross-platform replay parity against Android's stored ledger.

### Batch 3 — store compliance and release hardening

**F. Apple App Store**
- Guidelines: 2.1 completeness, 2.3 metadata accuracy, 3.1 IAP (none), 4.2
  minimum functionality, 5.1.1 data collection, 5.1.2 data use, 4.7 third-party
  content, age rating, encryption, content rights.
- App Privacy answers vs actual code (ML Kit diagnostics/identifiers/usage),
  privacy manifest, tracking = no, no account deletion requirement.
- Screenshot/description claims match the build; review notes; support/privacy
  URLs live; manual release.
- Accessibility: VoiceOver labels, Dynamic Type to AX5, contrast, reduce
  motion, 44pt targets.

**G. Google Play**
- Data safety vs ML Kit only, permissions, target SDK 37, edge-to-edge,
  predictive back, large screens/foldables, notification permission.
- Closed-testing obligations (tester count/duration), content rating, ads/news/
  families declarations, no account deletion requirement.
- Play listing claims and screenshots match the build; no production rollout.

## Day 1 / day 400 matrix (priority)

The patch must be trustworthy on the first day of use and after more than a
year. Every review/lesson change is checked against both ends.

**Day 1 — fresh install**
- Onboarding -> first lesson; no cards/reviews/XP/streak.
- First grade, first undo, first XP/level, NEW -> LEARNING/REVIEW, first known,
  first due-tomorrow, first streak day, first reminder.
- Resume after the first grade; empty Progress/forecast/memory; empty widgets;
  empty PDF and empty backup.

**Day 400 — long history**
- ~400 study days and tens of thousands of reviews; year-plus intervals,
  lapses/leeches, cleared/manual levels, shared glyphs.
- Queue composition, due counts, undo of an old card, day rollover, XP replay,
  streak scan, activity windows (all-time/30d/400d), forecast beyond a year,
  memory buckets.
- Max-interval clamps, epoch/day/Int arithmetic, session caps, backup
  size/flush, metric performance, vacation/ease-back after a long absence.
- Import/export of a long history and the same backup on both platforms.

**Test fixtures to add**
- A synthetic fresh-install progress document.
- A synthetic 400-day / 20k-review history generated deterministically.
- A large backup round-trip (Android -> iOS -> Android) timed and compared.
- Widget snapshots at day 1, day 400, and the day boundary.

## Test-gap backlog

Add coverage where the layer allows, in priority order:

1. Screen state machines: quest cast/gift/back, practice check cancel, word
   practice progression, drill shuffle/undo, compare removal.
2. iOS reminders `apply`/`schedule` (weekday map is covered; schedule timing is
   not).
3. Backup fuzz: truncated zip, duplicate entries, oversized JSON, settings-only,
   progress-only, cleared/session/xp fields.
4. iOS dictionary search parity and word-practice character resolution.
5. Date/DST/timezone matrices for Home, Progress, widgets, reminders.
6. Android widget snapshots vs Home at boundaries.
7. Real-device checks still undriven: ML Kit recognition, backup round-trip,
   VoiceOver/TalkBack.

## Release gates for the patch

- Android unit tests, `scripts/check.sh --lint`, `scripts/compliance.sh`, debug
  APK verification.
- iOS unit tests, simulator build, iPhone and iPad UI suites.
- Android phone/tablet/fold journeys plus widget/sync/notification smoke.
- Backup round-trip Android→iOS→Android with the real fixture and a synthetic
  400-day history (size, time, totals).
- Screenshots for every changed surface, default + AX5, light + dark.
- Docs updated: `night-status.md`, store checklists, version/build notes.
- One final "no new findings" audit pass on the exact patch commit before
  upload.

## Batch log

| Date | Batch | Agents | Outcome |
|---|---|---|---|
| 29 Nov | 1A | session/undo/metrics | reported; P0/P1 fixed, perf items deferred |
| 29 Nov | 1B | content/backup/PDF/settings | reported; P1/cheap P2 fixed, persistence deferred |
| 29 Nov | 2C | recognition/model/practice/quest | reported; P1s fixed, landscape/mid-chapter deferred |
| 29 Nov | 2D | persistence/concurrency/day-400 performance | reported; two data-loss defects fixed, perf deferred |
| 29 Nov | 3F/3G | App Store / Play compliance | reported; code/docs fixed, Console actions queued |
