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

## Fixed — characters batch (`4e82ef7`, `01f0868`)

- **VIS-09 P1 — “Character drill” vertical sliver.** Actions now wrap in
  natural-width `FlowRow` groups; label stays on one line.
- **VIS-10 P2 — filter pills.** One centered `FlowRow`, symmetric padding, no
  clipped edge pill; 4+1 wrap at large text.
- **VIS-11 P2 — detail page hierarchy.** Header and action grouping now mirror
  Android; added Details rows; landscape compact header.
- **VIS-14 P2 — double bottom clearance.** Removed the local 40dp allowance
  after the shell-level tab-bar inset landed; regression test asserts Suspend
  ends above the bar.

## Fixed — visual polish (`26a3e52`)

- **VIS-13 P2 — iPad top tab selected label contrast.** Real `UITabBarAppearance`
  for stacked/inline/compact layouts; hierarchy tint walk for the iPadOS 26 top
  bar; dynamic AccentColor.
- **VIS-15 P2 — landscape detail reachability.** Compact landscape header and a
  single secondary `FlowRow`; all secondary rows visible above the bar at rest.
- **VIS-16 P2 — dark inactive known dots.** Sage ring plus stronger fill.
- **VIS-17 P2 — iPad detail gap.** Wide two-column header with the status panel
  on the right.

## Remaining

- iPad split view / Stage Manager under 700pt intentionally uses the phone
  header.
- AX3 portrait scrolls naturally; not clipped.

## Notes

- Home, Practice, and the quest gate/card look correct in light and dark.
- No text overflow or broken rows found on Home.
