# Google Play adaptive quality — what applies to Bihua

Source: Android Developers blog, 18 Nov 2026,
“Elevating apps: New adaptive quality standards on Google Play”.

## Deadlines

- **November 2026 (live):** foldable screenshots can be uploaded; Tier 2/1
  badging applications open.
- **April 2027:** new apps and updates must meet **Tier 3** adaptive quality for
  foldables, and submissions must include **3 foldable screenshots** plus the
  standard phone screenshots.
- **August 2027:** new and updated apps must target **API 37 (Android 17)**;
  large-screen orientation/resizability opt-outs are removed.

## Tier 3 — what is required

- Fill the available display without letterboxing or compatibility modes.
- Preserve state (scroll, text input, media) through rotation, folding and
  resizing.
- Support multi-window and resizable windows.

## Current status

- `targetSdk` / `compileSdk` 36. API 37 bump is still ahead (August 2027).
- `android:resizeableActivity="true"` is now explicit; no manifest
  `screenOrientation` lock and no compatibility-mode opt-out.
- The shell already has a wide navigation rail, fold-state awareness
  (`rememberFoldState`), a two-pane quest, collapsible grids and max-width
  columns.
- The Display orientation setting is now applied **only on phones**
  (`screenWidthDp < 600`); tablets and foldables stay freely resizable, matching
  the iOS iPad behaviour and the API 37 rule.
- Compose state is retained through fold/resize; `configChanges` covers
  orientation/screen size without recreating the activity.

## Remaining actions

- [ ] Capture the 3 foldable Play screenshots on `bihua_fold`:
      inner 1:1, inner 4:3, and folded outer 10:16.
- [ ] Verify fold/unfold and multi-window at 1:1 and 4:3 without losing the
      current tab, scroll position, or typed text.
- [ ] Bump `targetSdk` to 37 when the SDK is available.
- [ ] Optional Tier 2/1: keyboard/mouse/stylus pass, book/tabletop postures,
      and badging application.
