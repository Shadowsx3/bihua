# Cross-platform backup

Status: iOS and Android can import each other's backups. Device migration works
in both directions.

## Formats

- Android export: ZIP with `backup.json` (`format: bihua-backup`, settings +
  profile) and `progress.db` (SQLite).
- iOS export: JSON with `format: bihua-ios-backup`, settings, profile, and
  `progressJson` (cards, review history, notes, quest, mnemonics, palace, word
  practice, confusions).
- iOS also accepts its raw progress document (a JSON object with `cards`) as a
  progress-only import. Android accepts the same document.

## Import pipeline (both platforms)

1. Detect the document from its bytes: Android ZIP, Android settings JSON, iOS
   JSON, or an iOS progress-only document.
2. Validate the whole envelope and every progress row before writing.
   Malformed files, unknown formats, and newer envelope/progress versions fail
   with their own message and leave both stores untouched.
3. Map the source into the platform stores:
   - settings, profile, study lists, active list
   - cards and FSRS/SBD state
   - review history, task, elapsed time, strokes, and reasons
   - notes
   - quest met characters and chapter
   - mnemonics and palace pegs
   - free word practice
   - recognition confusions
   - XP: Android replays the imported review history through the shared
     `XpLedger` rules, so `player.xp` and the `xp_log` rows match the history.
4. Write in one transaction (or replace the exported database file) after
   validation. A failure rolls back and re-applies the pre-import snapshot.
5. Report unsupported source keys and tables in the import result instead of
   dropping them silently.

## Fields Android cannot represent

Android has no column for these iOS values; they are reported in the import
result where present:

- `progress.session`: Android does not restore an in-progress lesson.
- `palace_peg.order`: Android keeps palace pegs without an explicit order.
- A card's stored `status`: Android derives `NEW`/`LEARNING`/`REVIEW`/`KNOWN`
  from the schedule and known dots; a `NEW` card with no history becomes a due
  card row rather than a non-existent NEW row.
- Shared-glyph review history: iOS stores reviews on the glyph card without
  the character that was written. Android derives the character from the glyph
  codepoint and the review's script, and falls back to the glyph card id when
  that is not possible.

## Tests

- `IosBackupImportTest` (common): an iOS backup fixture maps every store and
  replays XP; unknown keys are reported; newer/malformed documents fail.
- `IosBackupAndroidImportTest` (Android): the fixture is imported into the real
  `ProgressStore`, exported as a ZIP, re-read, and mapped back to iOS JSON.
- `IosRoundTripBackupTest` (iOS): the Android archive produced by that import
  restores on iOS with the same settings, cards, history, notes, quest,
  mnemonics, word practice, confusions, and XP.
