# Android improvements from the iOS pass

Some improvements made on iOS are not iOS-specific. Port the useful ones back
without changing Android’s established behaviour.

## Done

- **System Remove animations**: Android’s `animator_duration_scale = 0` is now
  treated like the in-app Reduce motion setting for quest, tour, and opening
  animations.
- Shared visual/a11y fixes already reach Android: Butter tint contrast, pill
  text colours, singular copy, 48dp targets, quest status-bar icons, full-bleed
  quest, docked phone card, shared lesson planner.
- Shared character/compare/family, study lists, backup import, and report
  draft/formatting already live in `commonMain`.

## Next

- **Shared report composer**: replace the older Android `ReportDialog` with the
  shared `ReportComposerScreen` so Android also gets the script / character /
  word / expected-correction fields, exact preview, Copy, and the same honest
  Send path. Keep Android’s real crash-file attachment.
- **Content-load keep-previous banner**: iOS now keeps the last good course on a
  failed reload and offers Retry. Match that on Android instead of dropping to
  an empty grid.
- **Tab reselect**: tapping the selected bottom-bar tab should return that tab to
  its root/scroll top, without losing the tab’s state.
- **Model-status UI**: expose the existing Android downloader state in the same
  compact Settings/Home treatment chosen for iOS (Android is the source of the
  download logic, not the UI).
- **Onboarding**: no port needed; Android is the source for pace/brush/recall.

## Do not port

- iOS-only chrome (native tab bar, `UITabBarAppearance`, edge swipe).
- iPad-specific layout/lock behaviour.
- iOS PDF/worksheet scope (Android is richer).
