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

## HIG fixes — 27 Nov 2026 (`feat/hig-fixes`)

Evidence: `.qa/hig/` (gitignored). iPhone 17 and iPad Pro 11-inch, light,
dark, AX3 (`accessibility-extra-large`), portrait and landscape.

### Fixed

- **VIS-18 P1 — iPad Characters had no page title.** iPadOS 26 draws the top
  tab bar in the navigation-bar row; with `.automatic` large-title mode the
  root title was dropped while the Dictionary bar button stayed, so the screen
  was unnamed. The Characters root now asks for `.always`. Evidence:
  `ipad/characters.png` (before), `ipad/characters-title.png` (after).
- **VIS-19 P1 — landscape quest gate clipped "About reading ink".** On a
  402pt-tall phone the rules column ran under the Start button and cut the
  note in half. The short-landscape gate now tightens its vertical padding and
  card spacing so the three rules, the reading-ink note, and both actions
  clear the home indicator. Evidence: `landscape/quest.png` (before),
  `landscape/quest-fixed.png` (after).
- **VIS-20 P1 — landscape onboarding headline and body were unreachable.** The
  welcome page was laid out under the dots/Continue with no scroll range, so
  the headline and body could not be brought on screen (`XCUITest` reported the
  title fixed at y=276 before and after a swipe). The fixed min-height page box
  is now a scrollable, centred column; the title and body scroll into view.
  Evidence: `onboarding-landscape.png` (before),
  `onboarding-landscape-scrolled4.png` (after).

### New — P2, not fixed in this batch

- **VIS-20b P2 — landscape onboarding still opens below the fold.** The page
  now scrolls, but the welcome headline is not visible until the learner
  scrolls; a landscape two-column page would show it immediately. Evidence:
  `onboarding-landscape-fixed.png`.
- **VIS-21 P2 — iPad character-detail header has dead space.** The status panel
  is parked at the far right while the glyph block stays left, leaving a large
  empty band; the Details rows also hug the left of a full-width card.
  Evidence: `ipad/detail.png`.
- **VIS-22 P2 — word practice shows two back affordances in landscape.** The
  native chevron and the Compose back arrow both remain on screen.
  Evidence: `landscape/word-practice.png`.
- **VIS-23 P2 — study-list overflow is a Material dropdown.** Delete/Duplicate
  now confirm with the system alert, but the menu itself is still Compose.
  Evidence: `iphone-light/list-menu.png`.
- **VIS-24 P2 — iPad report composer is wider than a readable form.** The
  fields span the 900dp cap while the content only needs a column; the same
  applies to the large empty band above the actions. Evidence: `ipad/report.png`.

## Notes

- Home, Practice, and the quest gate/card look correct in light and dark.
- No text overflow or broken rows found on Home.

## Accessibility and contrast sweep — 27 Nov 2026 (`feat/a11y`)

Evidence: `.qa/a11y/` (gitignored). iPhone 17, iPad Pro 11-inch, light,
dark, and AX3 (`accessibility-extra-large`).

### Fixed

- **A11Y-01 P1 — Dictionary readings were invisible in dark mode.** The
  readings used the fixed `AccentInk` (#15221A) on dark paper (#101712):
  **1.11:1**. They now use the theme-aware `SkyInk`: **5.62:1** light,
  **10.01:1** dark.
- **A11Y-02 P1 — Home hero text failed in dark mode.** The bright Sky→Mint
  card kept light `InkDark` copy in dark mode: **2.11:1** on Sky, **1.94:1**
  on Mint. It now uses `AccentInk`: **6.9:1** and **7.5:1**.
- **A11Y-03 P1 — Pills and tonal buttons failed on dark tinted fills.** Solid
  pastel pills kept light text, and translucent pastel fills reached
  **3.0–3.8:1**. `Pill` and `TonalAction` now pick the readable ink and cap
  translucent accent fills at 0.40 in dark mode; measured dark pill fill
  **5.02:1** and all six accents pass in `PaletteContrastTest`.
- **A11Y-04 P2 — Selected character tiles lost their secondary text.** The
  selected Sky tile used `InkSoft`: **2.61:1** dark. Selected tiles now use
  `InkDark` (**4.73:1**) and a 0.45 fill.
- **A11Y-05 P2 — Quest and word-practice status text on light parchment.**
  Mint on parchment was **1.5:1**; Sky on card was **1.71:1**. Now
  `QuestMoss` and `SkyInk`.
- **A11Y-06 P2 — Android bottom tab label.** Active label on the Sky pill was
  **4.44:1** dark; `InkBlack` gives **4.72:1**. Short labels were already used
  above 1.15x.
- **A11Y-07 P2 — Dark inactive known dots (Android).** The empty dot used
  `surfaceVariant` on paper: **1.19:1** light / **1.46:1** dark. Android now
  draws a hollow ring at `InkSoft` 0.8 alpha: **4.07:1** / **6.07:1**.
- **A11Y-08 P1 — Icon-only clear button had no label.** The word-practice
  eraser now announces "Clear ink".
- **A11Y-09 P1 — Two mnemonic switches shared one label.** The palace-bar
  switch is now "Show memory pages in lessons, palace bar".
- **A11Y-10 P1 — Tap targets under 48dp.** Icon buttons in stroke playback,
  word practice, the lesson top bar and canvas tools, the quest note and brush
  tray, the grimoire pager, memory-level chips and snackbar dismiss are now
  at least 48dp. Pager pills, quest "Go back", Progress day rows, Characters
  action rows, the Home "See all" action and the study-tools preset chips were
  raised to 48dp.
- **A11Y-11 P1 — AX3 clipping and mid-word wraps.** Practice summary actions
  now move to their own row and Guide/Order get full-width rows. Memory-level
  chips moved to a `FlowRow` above 1.3x and no longer show "Shak/Soli/Stre".
  The lesson display glyph is capped and the intro pane scrolls. Word cue
  boxes scale with Dynamic Type. Character detail rows stack the label above
  the value above 1.3x. Calendar cells grow instead of clipping. Stat and
  reading labels gained ellipsis; the intro word grid drops to one column.
- **A11Y-12 P2 — Quest result announcement.** The circle stage is a polite
  live region, so "Your spell: …" is announced without moving focus.

### Hand-off — files owned by visual-polish

- **A11Y-13 P2 — `CharactersOverviewScreen.kt`: inactive known dots.** Fill is
  `surfaceVariant`: **1.15:1** on light paper and **1.46:1** on dark paper. Use
  the same hollow `Dot` ring added to `Components.kt`
  (`border = InkSoft.copy(alpha = 0.8f)`, 1.5dp).
- **A11Y-14 P2 — `CharactersOverviewScreen.kt`: tile status dot.** The 5dp dot
  is the only status cue. On light cards Sky is **2.1:1**, Mint **1.63:1**,
  Butter **1.25:1**, Rose **1.9:1**, Lilac **2.0:1** — all below 3:1. Add a
  ring or the status word in light mode.
- **A11Y-15 P3 — `CharactersOverviewScreen.kt`: detail label column.** The
  110dp `DetailRow` label breaks "Frequency rank" mid-word above 1.3x; mirror
  the stacking branch in the Android `CharactersScreen.kt`.
- **A11Y-16 P3 — `CharactersOverviewScreen.kt`: AX3 search placeholder.**
  "Search characters" truncates to "Search c…" at AX3. Use a shorter
  placeholder at large text (the Settings field already fits).
- **A11Y-17 P2 — `RootTabs.swift`: iPad floating tab bar.** VIS-13 still
  stands: measure and raise the selected label contrast in light and dark.
  Not shown in these captures (the bar was hidden on the iPad root), so the
  ratio still needs a dedicated capture.


## Fixed — full-suite batch (28 Nov 2026)

- **VIS-18 P1 — iPad writing stroke popped the practice page.** iPadOS 26's
  parallax back pan started anywhere over the canvas. The navigation controller
  now edge-guards every pan on its view. Evidence:
  `.qa/full-suite/practice-ipad3.log`, `testPracticeCheckShowsMeaningAndARealExample`.
- **VIS-19 P2 — iPad dark selected tab label was nearly invisible.** The top
  bar is not a `UITabBar`; the controller view tint now carries the dynamic ink.
  Evidence: `.qa/full-suite/ipad-settings-dark-tabs.png` (before) and
  `ipad-settings-dark-tabs2.png` (after).

## Fixed — second App Store design pass (28 Nov 2026, `feat/ipad-design`)

- **VIS-25 P1 — Characters root used a blank native row and a toolbar
  Dictionary.** The Characters tab root now hides the native bar. The shared
  header owns the "Characters" title, the Dictionary action (44pt, visible
  label) and search/filters. Pushed detail keeps the native back bar. Evidence:
  `.qa/after/iphone-characters.png`, `.qa/ios/real-ipad-characters.png`,
  `.qa/ios/real-ipad-detail2.png`.
- **VIS-26 P1 — AX5 chips slid under Filters and clipped "Learni".** Above 1.3x
  the action row moves above the search field, the chip labels cap at the field
  scale and wrap as a `FlowRow`, so no chip sits under the filter control and
  every label stays whole. Evidence: `.qa/after/iphone-ax5-characters.png`,
  `.qa/attachments-iphone/characters-ax5-chips...png`.
- **VIS-27 P1 — iPad Settings was hidden behind the 810pt tab overflow.** The
  iPad shell now uses a native left sidebar with all five stacks visible. The
  system `UITabBarController` sidebar mode was tried first but presents as a
  dimmed glass sheet over the full-bleed Compose view on iPadOS 26, so the shell
  owns the rail. iPhone keeps the system tab bar unchanged; quest/review hide
  the rail and restore it; Stage Manager windows under 700pt use an icon rail.
  Evidence: `.qa/ios/real-ipad-settings.png` (810pt device),
  `.qa/after/ipad-settings.png`, `.qa/after/ipad-settings-dark.png`.
- **VIS-28 P2 — iPad Home ended at 62% (9th gen) / 37% (13-inch).** The tablet
  dashboard now uses a balanced two-column grid with a taller hero, the real
  level, recent-character and browse sections instead of a collapsed "More"
  card, plus the real daily-goal card. Phone layout is untouched. Evidence:
  `.qa/after/ipad-home-final-light.png`,
  `.qa/after/ipad-home-final-dark.png`, `.qa/ios/real-ipad-home.png`.

### Remaining after this pass

- **P2 — fixed sidebar width.** A 240pt rail leaves 570pt of content on the
  810pt iPad 9th generation, so Home and Characters use their compact layout
  there; the two-pane Characters returns in wider windows. A collapsible rail
  would restore the two-pane grid at 810pt.
- **P2 — 13-inch portrait still has airy lower third.** The balanced columns
  end together around 70% of a 13-inch portrait screen. Filling the rest would
  need additional real content rather than stretched cards.
- **P2 — rail is not user-collapsible.** It switches to an icon rail below
  700pt but has no manual collapse control in regular width.
