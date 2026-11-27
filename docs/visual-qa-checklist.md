# Visual QA checklist

Every UI change ships with a screenshot, and every screenshot is read back for
issues — not just captured. Evidence goes to `.qa/visual-sweep/<batch>/`.

## Per change

- [ ] Screenshot the changed screen at the default size.
- [ ] Read the screenshot back and list anything clipped, misaligned, squeezed,
      duplicated, or low-contrast. Fix or log it before committing.
- [ ] Dark mode if the screen uses themed surfaces.
- [ ] Compare against the Android screen for shared UI.

## Per batch / feature

- [ ] iPhone portrait: Home, Characters, Practice, Progress, Settings + changed
      pushed screens.
- [ ] iPhone landscape for writing flows (practice, word practice, lesson,
      quest) and any row that can wrap.
- [ ] iPad portrait and landscape for grid, detail, quest, and cards.
- [ ] Large Dynamic Type (AX3+) on the changed screen.
- [ ] Light and dark.
- [ ] Save before/after evidence for visual fixes.

## What to look for

- Duplicate titles (native bar + Compose header).
- Content under the floating tab bar, navigation bar, or home indicator.
- Pills/chips: label centering, equal height, last item not hard-clipped.
- Rows that squeeze a label into a vertical sliver.
- Buttons wrapping awkwardly or losing their label.
- Icon contrast in dark mode (back, close, toolbar, copy, status icons).
- Cards with dead space, uneven gaps, or ragged alignment.
- iPad layouts that keep phone-sized columns or leave huge side borders.
- Truncated text, missing ellipsis, and overlapping cards.
- Empty states and long labels.
- Touch targets below 44pt/48dp.

## Ledger

Log confirmed issues in `docs/ios-visual-issues.md` with ID, severity, screen,
evidence path, and owner. Do not close one without a new screenshot.
