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
