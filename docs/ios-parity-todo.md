# iOS parity work queue

Android is the source of truth. Each item is ported to `commonMain` where
possible, then adapted to iOS only at the native shell seam. Sync and widgets
are out of scope.

## Done

- [x] Shared ink engine, stroke guides, sanitizer, sounds, and readers.
- [x] Full spell quest and grimoire, including two-page tablet layout.
- [x] Full lesson screen: Meet, Trace, Write, checks, FSRS grades, reasons,
      mnemonics, resume, pronunciation/meaning, study words.
- [x] Full practice and word-practice screens: guide, order, brush, eraser,
      undo/redo, shape/order evidence, ML Kit check.
- [x] Practice tab before Progress on both platforms.
- [x] Characters grid: search, status chips, collapsible level headers,
      level/frequency/writing filters, draw search, three-column grid.
- [x] Character detail: practice, sheet, drill, compare, review, study list,
      known toggle, notes, structure, words, history, memory hook.
- [x] ML Kit reader sanitization matches Android script, duplicate, and
      single-glyph rules; verified on an iPad.
- [x] iOS 18 minimum; Xcode archive and App Store IPA export succeed.
- [x] Live policy and App Privacy answers updated for linked ML Kit.

## Next, highest visible value

- [ ] Guided tour with iOS-safe steps (skip the sync stop).
- [ ] Full Android Character detail extras: in-screen dictionary, memory
      levels, shared-glyph setting, priority/skip/suspend, synonyms, family.
- [ ] Dictionary parity: draw search and the full word detail.
- [ ] Progress parity: range selector, charts, and the complete PDF controls.
- [ ] Settings parity: search, all sections, and Android-equivalent options.
- [ ] Study lists: Android import/export, word lists, and add-from-anywhere.
- [ ] Mnemonic Studio and memory-palace screens.
- [ ] Known-list import.
- [ ] iPad and landscape verification for every screen.
- [ ] Full UI suite on iPhone and iPad; update screenshots.
- [ ] Upload the final build to TestFlight after App Privacy is saved as Yes.

## Rules

- No mock data, no placeholder actions, no fallback guide ids.
- Shared UI uses the real content, progress, study-list, and reader stores.
- Keep the native iOS tab bar, navigation stack, sheets, and share/file pickers.
- Re-run `make check`, `make lint`, `make compliance`, the UI suite, and the
  content audit after each batch.
