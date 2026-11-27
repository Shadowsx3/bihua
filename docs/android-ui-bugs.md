# Android UI audit — confirmed bugs

Status: evidence-only report from the cancelled Android UI audit (2026-11-27).
No new build, install, or device automation was run. Findings come from the
screenshots and uiautomator dumps already in `.qa/android-audit/`, checked
against the current source.

- Build in evidence: Bihua 1.1.2 (`182-about.png`, `183-privacy.png`).
- Configs: phone 1080×2400; landscape 2400×1080; tablet 2560×1600;
  font scale 1.5× on the phone.
- Evidence: 96 PNGs and 78 XML dumps (see the gaps and mislabels at the end).
- Severity: **P0** blocker, **P1** major / task blocked, **P2** minor.

## Counts

| Severity | Count |
|---|---|
| P0 | 0 |
| P1 | 2 |
| P2 | 6 |
| **Total** | **8** |

All eight are below. The two P1s are both word practice in landscape; the rest
are phone/theme/copy issues. Tablet and 1.5× text have no confirmed defects in
this evidence set.

| ID | Sev | Area | Finding |
|---|---|---|---|
| WP-01 | P1 | Word practice / landscape | Writing canvas collapses to ~0 height |
| WP-02 | P1 | Word practice / landscape | Check result and actions are invisible/overlapping |
| WP-03 | P2 | Word practice / portrait | Check result is inline, not a dialog; canvas shrinks |
| PH-01 | P2 | Phone / quest | Status-bar icons are dark on the dark quest |
| PH-02 | P2 | Phone / dark theme | Secondary text on Butter cards is ~2.9:1 |
| PH-03 | P2 | Phone / Home | “1 study days” |
| PH-04 | P2 | Phone / Progress | “1 Reviews” / “best day 1 reviews” |
| PH-05 | P2 | Phone / character detail | “0 of 2 to Known” |

---

## Phone (portrait)

### PH-01 — Quest status bar is dark-on-dark (P2)

**Screen:** Spell quest (gate, scene, cast).
**Repro/observed:** Open Home → Spell quest → Start the road. The clock, signal
and battery icons draw in the normal dark-appearance colour over the dark
purple/navy quest background; they are nearly unreadable on all quest captures.
**Expected:** light status-bar icons while a permanently dark quest surface is
showing, as the app already does in dark theme.
**Evidence:** `160-quest-gate.png`, `161-quest-scene.png`,
`162-quest-cast.png`, `164-quest-leave.png`.
**Code:** `composeApp/src/androidMain/kotlin/com/bassmd/bihua/MainActivity.kt:87`
only reconciles the bars with the *app theme* (`isAppearanceLightStatusBars =
!dark`, SDK 35+). The quest draws a dark scene in a light-theme app and never
overrides the bar appearance.

### PH-02 — Dark theme: secondary text on Butter cards is below AA (P2)

**Screen:** Home “Study tools” card; Settings → Data “Backups stay with you”.
**Repro/observed:** Use the Dark theme. The Butter-tinted cards become olive
(`#71641C`–`#72631B`) while secondary copy stays `InkSoft` (`#A9B9AC`). Sampled
contrast is about **2.9:1** for 12–14 sp text. The unselected scope chips and
“Pin, skip, or add characters.” are the clearest examples.
**Expected:** a dark-mode card/text pair at 4.5:1 or better.
**Evidence:** `187-settings-data2.png` (Home, despite the name),
`188-data.png`, `crop-188-data.png`.
**Code:** `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/HomeScreen.kt:1344`
(Butter 0.35), `composeApp/src/androidMain/kotlin/com/bassmd/bihua/settings/SettingsScreen.kt:2736`
(Butter 0.38), tokens in `ui/theme/Color.kt:58` and `:130`.

### PH-03 — “1 study days” (P2)

**Screen:** Home stat row.
**Repro/observed:** With exactly one study day the card reads `1` / `study days`
(also in dark theme and at 1.5×).
**Expected:** “1 study day”.
**Evidence:** `187-settings-data2.png`, `140-home-1.5x.png`,
`144-wordpractice-1.5x.png` (this file shows Home).
**Code:** `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/HomeScreen.kt:1035` —
label is the fixed string `"study days"`; the value is formatted separately.

### PH-04 — “1 Reviews” / “best day 1 reviews” (P2)

**Screen:** Progress → Momentum.
**Repro/observed:** With one review the tile shows `1` above `Reviews`, and the
caption ends “best day 1 reviews”.
**Expected:** “1 review” / “best day 1 review” (or a neutral “Reviews: 1”).
**Evidence:** `147-progress-1.5x.png`.
**Code:** `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/ProgressScreen.kt:933`
(static “Reviews”) and `:953` (`"best day ${best.reviewed} reviews"`).

### PH-05 — “0 of 2 to Known” (P2)

**Screen:** Character detail header.
**Repro/observed:** The status block reads `0 of 2 to Known` beside two dots.
The phrase is ungrammatical and does not say what the two items are.
**Expected:** “0 of 2 known” / “2 parts to know”.
**Evidence:** `20-character-detail.png` (portrait), `98-character-detail-landscape.png`,
`ui-detail.xml`.
**Code:** `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/CharactersScreen.kt:1236`
(`"${entry.knownDots} of 2 to Known"`).

---

## Tablet

No confirmed tablet-only defect.

`tablet/00-home.png` (2560×1600) shows the wide layout working: left nav rail,
two-column Home, readable type, no overlap. Coverage is thin — one screenshot,
and it is Home only.

**Evidence risk:** `tablet/ui-home.xml` is **not** a Home dump; it is the
onboarding “Write characters that stay” page at 2560×1600. There is therefore
no tablet Home semantics/accessibility dump. If the tablet Home were not
scrollable, the clipped “Start with these” card and the calendar rows at the
bottom edge would matter; the screenshot alone cannot prove or disprove that.
Worth one manual scroll check, not filed as a bug.

---

## Landscape

The only landscape failures are word practice: **WP-01** and **WP-02** (full
details in the next-but-one section).

Other landscape surfaces hold up in the evidence:

- Home uses a two-column dashboard; the left and right columns scroll
  independently (`100`–`102`). Scrolling one column does not move the other;
  that reads as intentional for a wide dashboard.
- Characters/character detail use a master-detail split (`95`–`99`).
- Settings stretches to one column (`110`); usable, just sparse.
- The Practice tab's canvas is visible and correctly proportioned (`94`), which
  makes the word-practice failure stand out.

The 0×0 content-desc nodes in `ui-home-landscape*.xml` (calendar dates) are not
clickable or focusable off-screen lazy cells, not phantom buttons.

---

## Large text (1.5×)

No confirmed defect at 1.5×. Home, Characters, Practice, Lesson, Progress,
Settings and Word practice all render, scroll, and keep their primary actions
reachable. Observations that are **not** filed as bugs:

- Characters: the status chip row is wider than the viewport, so “New 3.1k” is
  clipped and “Learning” is off-screen until the row is swiped (`141`). The row
  is horizontally scrollable; there is no scroll affordance, which is a polish
  issue.
- Word practice: the subtitle wraps to two lines and the back button centres
  against the two-line block, so the arrow sits beside the second line rather
  than the title (`145`, `ui-wordpractice-1.5x.xml`). Cosmetic only.
- Lesson Meet: the word cards sit under the sticky “Next: trace” bar at the
  initial scroll position (`143`). The page scrolls; a bottom-scrolled 1.5×
  capture was not collected, so unreachability is unproven.
- The short bottom-nav labels at 1.5× (“Chars / Draw / Stats / More”) are the
  compact labels, not a regression; see “Intentional” below.

---

## Word practice

### WP-01 — Landscape canvas collapses to nothing (P1)

**Screen:** Word practice, “Write the word”, whole-word and one-by-one.
**Repro:** Home → Word of the day → Write → rotate to landscape (Orientation:
Auto). Try to write.
**Observed:** The writing sheet disappears. Only a ~2 px light-blue line remains
where the canvas was (`91`), and drawing enables undo but shows no ink (`92`).
The primary action also vanishes below/over the controls. Semantics contains no
`Handwriting canvas` node in landscape, while the portrait dump has one at
`[53,948][1027,2051]`.
**Expected:** a landscape writing surface of usable height (or a scrollable
layout that preserves a minimum canvas), as the Practice tab does.
**Evidence:** `91-wordpractice-landscape.png`, `92-wordpractice-landscape-drawn.png`,
`ui-wordpractice-landscape.xml`, `ui-wordpractice-landscape-drawn.xml`.
**Code:** `composeApp/src/commonMain/kotlin/com/bassmd/bihua/practice/WordPracticeScreen.kt:219`
(the page is a non-scrolling `Column`); the canvas is
`BoxWithConstraints(...).weight(1f)` at `:586-590` and `:641-645`. In a 1080 px
landscape window the fixed header, cue card, mode switch, guidance, chips and
tool rows consume the height, so `weight(1f)` resolves to zero.

### WP-02 — Landscape check state has no usable result or actions (P1)

**Screen:** Word practice → Check word (landscape).
**Repro:** From WP-01, draw and tap “Check word”.
**Observed:** No “Handwriting check” card is rendered and neither action is
visible (`93`, `175`). The dump has no check card at all, and the “Show answer”
hit-box `[1059,933][1342,1059]` sits entirely inside “Try again”
`[518,933][1883,1059]`; the “Show answer” label is missing. The user cannot
retry or reveal the answer.
**Expected:** the result card and both actions visible and separately tappable.
**Evidence:** `93-wordpractice-check-landscape.png`,
`175-wordpractice-check-landscape2.png`,
`ui-wordpractice-check-landscape.xml`, `ui-wordpractice-check-landscape2.xml`.
**Code:** `WordPracticeScreen.kt:819-824` (inline `WordCheckCard`),
`:836-884` (primary action), `:885-890` (secondary “Show answer” text button).

### WP-03 — Check result is inline, not a dialog (P2)

**Screen:** Word practice → Check word (portrait).
**Repro:** Whole word → draw → Check word.
**Observed:** The result is inserted below the canvas inside the same page, so
the canvas shrinks (about 1103 → 974 px in the evidence), “Try again” becomes a
full-width button, and “Show answer” is a detached text button underneath. The
window root is the full 1080×2400 screen, i.e. not a dialog window. The regular
Practice check is a real modal (`ui-practice-result.xml`, root 960×1954); word
practice behaves differently.
**Expected:** a modal/sheet above a fixed canvas, with both actions in the
sheet, per the known parity item.
**Evidence:** `174-wordpractice-check-whole-portrait.png`,
`172-wordpractice-check-portrait.png`,
`ui-wordpractice-check-whole-portrait.xml`, compare `ui-practice-result.xml`.
**Code:** `WordPracticeScreen.kt:819-890`.
**Related:** `docs/ios-parity-todo.md:212` records the same dialog/layout defect
for iOS.

---

## Intentional, not bugs

- **Sync and widgets are out of scope.** The Settings → Sync row and the widget
  provider are not part of this audit; their presence is not a defect.
- **Manual self-grading is by design.** Lesson review asks Again / Hard / Good /
  Easy (with “Suggested: Good”); ML Kit only reads ink and reports shape/order.
  It never assigns a grade.
- **Word practice is extra practice.** “Practice only” and “this word is not in
  your review schedule” are deliberate; “Show answer” / “Try again” are the
  intended recovery path.
- **Spell quest is ungraded.** “Write to cast · nothing graded” is deliberate.
  “Leave the road” returns Home immediately with no confirmation; that is the
  documented flow (`docs/flow-inventory.md:109`). `165-quest-leave-dialog.png`
  is Home, not a missing dialog.
- **Short nav labels are responsive.** “Chars / Draw / Stats / More” are the
  compact labels at 1.5×/narrow width; the full names remain the accessibility
  labels (`BihuaApp.kt:165-169`). The old full labels in other captures are a
  different layout state, not an inconsistency.
- **Scroll-edge clipping is normal.** Rows clipped by the bottom bar or the
  sticky lesson CTA belong to scrollable lists; the same content is reachable
  after scrolling (`81`).
- **Recognition mismatch is feedback.** “Reads as 一” with “The ink reads
  differently” is the real check result, not a data bug.
- **“Learning” filter cards show the level, not the status.** The status is the
  active filter, so the card showing “HSK 1” is intentional.

## Evidence gaps and mislabels

- `00-launch.png` is the device launcher, not the app.
- `150-home-reset.png` is the in-app splash/logo.
- `183-privacy.png` is the external policy web page in a browser.
- `120-settings-display.png` shows Profile, not Display.
- `187-settings-data2.png` shows Home (Study tools section), not Settings → Data.
- `144-wordpractice-1.5x.png` shows Home, not word practice.
- `165-quest-leave-dialog.png` shows Home; the leave dialog was not captured.
- `tablet/ui-home.xml` is the onboarding page, not Home (see Tablet).
- Not covered by this evidence set: word-practice finish state, one-by-one
  check failure, Settings sub-pages (Writing, Study, Reminders, Schedule),
  Dictionary, Compare, study lists, Paper drill, Mnemonic Studio, guided tour,
  and TalkBack. Do not read “no finding” there as “verified good”.

## Priority order (all confirmed findings)

1. **WP-01 (P1)** — landscape word-practice canvas collapses.
2. **WP-02 (P1)** — landscape check result/actions invisible and overlapping.
3. **WP-03 (P2)** — check result is inline instead of a modal; canvas shifts.
4. **PH-01 (P2)** — quest status bar is dark-on-dark.
5. **PH-02 (P2)** — dark-theme Butter cards fall to ~2.9:1 contrast.
6. **PH-03 (P2)** — “1 study days”.
7. **PH-04 (P2)** — “1 Reviews” / “best day 1 reviews”.
8. **PH-05 (P2)** — “0 of 2 to Known”.
