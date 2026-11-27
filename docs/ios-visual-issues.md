# iOS visual sweep — 27 Nov 2026

Evidence lives in `.qa/visual-sweep/` (gitignored). Build: current `ios/kmp`
debug app on iPhone 17 simulator, light and dark.

## Fixed

- **VIS-01 — gift result circle stayed empty.** The gift effect captured a null
  `bookGuide`; the loaded guide never restarted it. Fixed in `ce7c2be`.
- **VIS-02 — launch mark had a cream tile with white corners.** Replaced with a
  transparent mascot on `LaunchPaper`. Fixed in `263aa26`.

## In progress — Chrome agent

- **VIS-03 P1 — Settings title twice.** Native large title plus shared header.
  Evidence: `light-tab4.png`, user screenshot in dark.
- **VIS-04 P1 — Progress title twice.** Same cause. Evidence: `light-tab3.png`.
- **VIS-05 P1 — content under the floating tab bar.** Characters grid last row,
  Progress level cards, Settings rows, character detail bottom actions. Needs a
  shell-level tab-bar safe-area inset. Evidence: `light-tab1.png`,
  `light-tab3.png`, `light-tab4.png`, `dark-character-detail.png`.
- **VIS-06 P1 — quest tab-bar pill on a real iPhone.** Old device build; verify
  after reinstalling. Evidence: user photo.
- **VIS-07 P1 — dark back/close glyphs.** Simulator shows a white chevron with
  the dynamic tint path; the device build was older. Verify after reinstall.
- **VIS-08 P1 — app icon white corners.** 1024 icon has a rounded tile over
  white. Flatten onto cream.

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
