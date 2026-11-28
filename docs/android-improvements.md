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
- **Shared report composer**: Android now opens the shared
  `ReportComposerScreen`, so it has the script / character / word /
  expected-correction fields, exact preview, Copy, and the honest Send path.
  The Android host keeps the real crash-file attachment, clipboard, and share
  intent; About and Help & tour both open it.
- **Content-load keep-previous banner**: a failed reload keeps the last good
  course on Android and shows the cause with Retry. A first-load failure shows
  the full failure state instead of an empty "0 of 0" grid. The loader and both
  surfaces are shared with iOS.
- **Tab reselect**: tapping the selected bottom-bar tab returns that tab to its
  root and scroll top. Only the tapped tab is keyed for reset, so other tabs
  keep their saved section and scroll, and a lesson or quest is never
  interrupted.

## Next

- **Model-status UI**: expose the existing Android downloader state in the same
  compact Settings/Home treatment chosen for iOS (Android is the source of the
  download logic, not the UI).
- **Onboarding**: no port needed; Android is the source for pace/brush/recall.

## Do not port

- iOS-only chrome (native tab bar, `UITabBarAppearance`, edge swipe).
- iPad-specific layout/lock behaviour.
- iOS PDF/worksheet scope (Android is richer).
