# iOS visual sweep — 27 Nov 2026

Evidence lives in `.qa/visual-sweep/` (gitignored). Build: current `ios/kmp`
debug app on iPhone 17 simulator, light and dark.

## Fixed

- **VIS-01 — gift result circle stayed empty.** The gift effect captured a null
  `bookGuide`; the loaded guide never restarted it. Fixed in `ce7c2be`.
- **VIS-02 — launch mark had a cream tile with white corners.** Replaced with a
  transparent mascot on `LaunchPaper`. Fixed in `263aa26`.

## Fixed — chrome batch (`c579425`)

- **VIS-03 P1 — Settings title twice.** Settings root now hides the native bar.
- **VIS-04 P1 — Progress title twice.** Progress root hides the native bar.
- **VIS-05 P1 — content under the floating tab bar.** Shell-level safe-area
  inset using the floating bar’s real top edge; immersive screens unaffected.
- **VIS-06 P1 — quest tab-bar pill.** Hidden with the controller API plus
  `isHidden`, `alpha`, and interaction state; verified on the real iPhone.
- **VIS-07 P1 — dark back/close glyphs.** Dynamic navigation tint; verified on
  the real iPhone and iPad in both themes.
- **VIS-08 P1 — app icon white corners.** White border flood-filled to the
  sampled cream; Springboard shows cream under the mask.
- **VIS-12 P2 — AX3 Progress title/Momentum wrapping.** Title and count pill
  now reflow instead of breaking mid-word.

## New — unassigned

- **VIS-13 P2 — iPad floating top tab bar selected label is low contrast** in
  light and dark on iPadOS 26/27. Needs a stronger selected tint/background.
  Evidence: chrome worktree `settings-ipad-*.png`.

## In progress — Characters agent

- **VIS-09 P1 — “Character drill” collapsed into a vertical sliver.** Three
  buttons in a non-wrapping row. Evidence: `dark-character-detail.png`.
- **VIS-10 P2 — filter pill labels not optically centered; last pill clipped.**
  Evidence: `light-tab1.png`, `dark-tab1.png`.
- **VIS-11 P2 — detail page wastes vertical space and does not match the
  Android grouping.** Agent is mirroring the Android screen.

## Notes

- Home, Practice, and the quest gate/card look correct in light and dark.
- No text overflow or broken rows found on Home.
