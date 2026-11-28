# Character detail redesign (iOS)

The current iOS page is functionally complete but reads as a wall of pills. The
goal is fewer capsule buttons, clearer groups, and the same actions.

## Keep

- Character, reading, meaning, status/known dots, copy.
- Practice, stroke order, compare, practice sheet, drill.
- Mark known, add to list, pin, skip today, suspend, review.
- Details, example words, family/components, memory hook, history.

## New structure

1. **Header**
   - Large glyph left, reading + meaning below, status/known dots right.
   - Copy as a small icon action, not a pill.
2. **Primary action**
   - One full-width filled **Practice** button. No second pill beside it.
3. **Practice tools**
   - A 2×2 tile grid with icon + label:
     Stroke order · Compare · Practice sheet · Character drill
   - Tiles use a quiet surface and clear tap area, not capsule outlines.
4. **Manage**
   - A settings-like list card with rows, trailing controls:
     - Mark known — switch/check
     - Add to study list — row
     - Pin — toggle
     - Skip today — toggle/row
     - Suspend — row
     - Review this character — row
   - Destructive/queue rows use the existing confirmations.
5. **Details**
   - One card of label/value rows (level, strokes, frequency, radical,
     structure, etymology). No pills for level/strokes.
6. **Words / family / memory**
   - Keep the existing cards; use plain chips only where a chip is genuinely a
     filter or a component token, not for actions.

## Why

- One primary action instead of competing capsules.
- Tools are recognisable by icon and label, not by width.
- Queue/status actions read as settings, matching the rest of the app.
- Fewer shapes means the character art and content get the attention.

## Implementation notes

- Shared `CharacterDetailOverviewScreen` (iOS phone + iPad two-pane) so both stay consistent. Android keeps its own screen.
- iPad two-pane detail uses the same body.
- 44pt/48dp targets; labels never truncate or wrap vertically.
- Do not ship until the store reviewers finish on the current build, then
  implement this and run the second reviewer pass.
