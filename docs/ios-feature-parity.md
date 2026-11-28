# iOS feature parity

The port is judged against this table. Shared means the same Kotlin code runs on
both clients; Android-only means iOS hides the feature through `Capabilities`,
never labels it "Android only" inside the app (App Store 2.3.10).

Status legend: **shared** (common code today), **planned** (phase), **seam**
(Swift implementation of a Kotlin interface), **Android** (absent on iOS by
design).

| Area | Android | iOS | Phase | Notes |
|---|---|---|---|---|
| Onboarding pages | Yes | shared | done | Welcome, loop, course with share-progress, daily pace with projections, brush/tool and input, recall cue and practice, pet, backup; Skip and finish persist every choice before Home |
| Guided tour | Yes | **not in 1.0** | — | Deferred; the Home invitation is hidden, so no dead control |
| Home | Yes | shared | done | Today, resume of the saved session, vacation and ease-back, word of the day, stats, calendar, pet; XP and level come from the shared Android ledger rules |
| Review session | Yes | shared | done | The same Android lesson screen: Meet, Trace, Write, FSRS grade bar, reasons, mnemonics, pronunciation/meaning tasks, study words, grade undo, the leave sheet, persisted variants and synonyms, and the same XP/level feedback as Android |
| Pronunciation / meaning tasks | Yes | shared | P3 | Optional modes, no canvas |
| Characters grid and detail | Yes | shared | done | Real catalog, search, status filters, detail, example words, structure meta, notes, mnemonics, history, and a sequential stroke-order guide; iPad shows the grid and the selected character side by side |
| Stroke-order guide | Yes | shared + content export | done | Sequential playback from the Android glyph data; points animate, KanjiVG/Make Me a Hanzi outlines reveal in order; entry from Characters and Practice |
| Review loop | Yes | shared | done | Repeat-until-pass lesson queue, two ink steps, check and grade, session progress, reason capture, and a flowing session header |
| Dictionary | Yes | shared | done | The same Android dictionary: offline word search in the active course, word detail with linked characters and example words, mature examples opt-in, speech, recent practice, and Write/Open character actions |
| Practice canvas | Yes | shared | done | The same Android Practice screen: character picker, full guide/order/outline modes, brush and eraser, undo/redo, stroke playback, local shape and order evidence, and the ML Kit check |
| Compare | Yes | shared | done | Up to four characters side by side, search to add, remove; entry from character detail |
| Word practice | Yes | shared | done | The same Android whole-word screen: per-character and whole-word checks, cues, brush tray, guide playback, and next-word flow |
| Spell quest and grimoire | Yes | shared | done | The full Android visual-novel quest: illustrated scenes, typewriter dialogue, drawing circle, recognition, effects, gifts, chapter road, and the complete illustrated grimoire |
| Progress | Yes | shared | done | Real level, known/review/new, calendar, learned chart, study days, and the range selector; PDF report from the same model |
| Progress PDF | Yes | shared model + Swift writer | done | Real local stats and characters, US Letter PDF through the share sheet; entry at the end of Progress |
| Worksheet PDF | Yes | shared model + Swift writer | done | Twelve-character tracing sheet from the Practice header, US Letter, share sheet |
| Study lists | Yes | shared | in progress | Create, rename, add/remove, persist; Android-format import/export follows |
| Known-list import | Yes | **not in 1.0** | — | Deferred |
| Backup export/import | Yes | shared JSON + picker | done | iOS JSON backup of settings, pet, and progress; system share sheet and Files picker. The Android database format is not read yet. |
| Settings and search | Yes | shared | done | The Android information architecture in common code: profile and pet, course, practice modes and reveal, daily goal, day boundary, vacation, queue and cue order, script filters, counters, motion, mature words, reminders with time/days, FSRS/SBD and local fits, brush and guides, theme/readings/voice/sound, backup scopes, CSV export, worksheet PDF, reset, About/privacy/support, the in-app report composer, and search. Sync, widgets, orientation lock, shared-glyph cards, known-list import, and handwriting-model management stay Android-only and are absent rather than dead rows. |
| Reminders | Yes | seam | done | Optional local weekday notifications at the saved time; the shared Settings time/day picker reschedules them. No server. |
| Speech | Yes | seam | done | `AVSpeechSynthesizer` with a course-matched voice. Stopping read-aloud or changing course stops the current utterance; a missing course voice reports itself instead of speaking in another language. |
| Sounds | Yes | seam | done | Shared synthesis recipe ported to AVAudioPlayer; quiet ticks, add, grade, reveal, session; toggle in Settings |
| Reader / handwriting model | ML Kit Android | seam | done | The ML Kit pod is linked for device builds and the shared screens call it through `InkReader`; model download and recognition verified on an iPad. Simulator builds stay reader-free |
| Ink pressure | Android stylus + finger | **not in 1.0** | — | Uniform width; Pencil pressure deferred |
| File picker | SAF | seam | P4 | `UIDocumentPickerViewController` |
| Share sheet | Intent | seam | P4 | `UIActivityViewController` |
| Avatar / pet | Photo picker (1.1.x) | shared Compose pets | done | Twelve drawn Mò looks in a 3 x 4 picker; no photo library, file read, or image decoder. There is no name field and no photo access. |
| Rate | Play listing | **not in 1.0** | — | Deferred until the App Store record exists |
| Clipboard | ClipboardManager | **not in 1.0** | — | Deferred |
| Local sync | Yes | **Android** | — | `capabilities.localSync = false`; absent from Settings and search |
| Widgets and outfits | Yes | **Android** | — | Deferred from the first iOS build. The SwiftUI WidgetKit code stays in `iosApp/BihuaWidgets` but is not an Xcode target and is not embedded; `capabilities.widgets = false`. |
| Foldable book layouts | Yes | **Android** | — | iOS is iPhone/iPad only, no foldable target; `capabilities.foldables = false` |
| Crash attachment in report | Yes | **Android** | — | `capabilities.crashAttach = false`; the iOS composer hides the crash row instead of showing a dead control |
| Privacy policy | Yes | shared link | P7 | About to the iOS-aware page |
| Privacy manifest | n/a | Yes | P0 | `iosApp/Bihua/PrivacyInfo.xcprivacy` |

## Parity gates

1. `docs/ios-feature-parity.md` has no "planned" row left for a 1.0 feature.
2. Settings search on iOS returns nothing for sync, widgets, foldables, or
   crash attachment.
3. The iOS bundle contains no "Android" string, Play badge, or Android-only
   imagery. The report composer prints `iOS` and the device model.
4. Every Android journey that covers a shared screen has an iOS equivalent in
   `qa/ios/` (P6).
5. An Android v18 database opens on iOS, accepts a review, and exports a backup
   the Android build imports.
6. Offline first run reaches Home and a review on both.
7. The reader notice names the model size and is optional on both.

## Deliberate differences

- iOS has no local sync, widgets, or foldable-fold layout in the first build.
- iOS notifications use the system permission sheet; iOS may hide the app's
  reminder row until permission is granted.
- The iOS home indicator and safe areas replace Android's gesture insets; the
  floating bar keeps its height from live insets.
- The App Store rate URL replaces the Play URL.
- The iOS report composer has no crash attachment.

## Testing the table

- Shared rows: `make ios-test` (commonTest on both targets) plus the matching
  `qa/ios` scenario.
- Seam rows: a Swift unit test with a fake Kotlin caller (`iosAppTests`, P4).
- Android rows: the existing journeys are the referee.
- Visual rows: iPhone 6.9-inch and iPad 13-inch, light and dark, 1.0/1.5/2.0
  text; compare iOS to iOS.
