# Cross-platform backup

Status: iOS can import Android ZIP/JSON backups. **Android cannot yet import an
iOS backup.** That is required for device migration in both directions.

## Formats

- Android export: ZIP with `backup.json` (`format: bihua-backup`, settings +
  profile) and `progress.db` (SQLite).
- iOS export: JSON with `format: bihua-ios-backup`, settings, profile, and
  `progressJson` (cards, review history, notes, quest, mnemonics, palace, word
  practice, confusions).

## Required

1. Android detects `bihua-ios-backup` JSON as well as its own ZIP/raw JSON.
2. Validate and stage the whole file before writing.
3. Map iOS progress into Android storage:
   - cards and FSRS/SBD state
   - review history and review reasons
   - notes
   - quest met/chapter
   - mnemonics and palace pegs
   - word practice
   - confusions
   - XP: replay the review history through the shared XP rules so the Android
     ledger matches the imported history
4. Restore settings/profile/study lists.
5. Report unsupported iOS keys instead of silently dropping them.
6. Keep Android export importable by iOS; add a round-trip test in both
   directions.
7. UI: import preview/counts and a clear success/failure state.

## Tests

- Android imports a real iOS backup fixture: settings, profile, cards, history,
  notes, lists, quest, mnemonics, word practice, confusions.
- iOS imports the same Android archive after the round trip.
- Malformed/unknown/newer versions fail without writing.
- No data loss when the import aborts midway (stage first).
