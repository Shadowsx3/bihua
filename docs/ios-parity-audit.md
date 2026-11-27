# Android → iOS parity audit

**Snapshot:** 27 November 2026, working tree based on `aa89c43` with the
in-flight iOS Settings workstream present (`SettingsOverviewScreen.kt` deleted,
`commonMain/.../ui/SettingsScreen.kt` and `IosSettingsProgressTest.kt`
untracked, `IosShell.kt`, `IosProgressStore.kt`, `IosSettingsStore.kt`, the UI
tests, and the Xcode project modified). Statuses below describe **that tree**,
not the last commit. The Settings workstream can change rows 24, 27, 28, and
36–38, plus the test map, before it lands.

**Scope:** every Android user-facing screen or flow, compared with the iOS
implementation. Sync and widgets are out of scope. Foldable layouts are
Platform-N/A. Unit tests and XCUITests are evidence; code alone is accepted
only where no test exists and is marked accordingly.

**Status legend**

| Status | Meaning |
|---|---|
| **Done** | The user-visible Android flow has an iOS equivalent with code and/or test evidence, and no material gap was found. |
| **Partial** | The flow exists but a user-visible control, state, data path, or verification is missing. |
| **Missing** | No iOS implementation of the user-facing flow exists. |
| **Platform-N/A** | The Android surface is platform-specific and has no iOS counterpart by design. |

**Method:** read the Android host (`BihuaApp.kt`), every Android-only screen,
the shared Compose screens, the iOS Kotlin shell, the SwiftUI/UIKit shell, the
Swift platform seams, and every test in `iosApp/BihuaUITests/BihuaUITests.swift`
plus the iOS unit tests. No build, archive, pod install, or device run was
performed for this audit. “Verify on device” means the only committed evidence
is simulator-side or code-only.

---

## Counts

| Status | Count |
|---|---:|
| Done | 7 |
| Partial | 25 |
| Missing | 6 |
| Platform-N/A | 1 |
| **Total** | **39** |

The six Missing rows are: study tools, mnemonic studio, known-list import,
rate, Report a Problem/crash attachment, and clipboard copy. Seven Done rows
are: pronunciation review, practice, grimoire, mnemonic dialog, dictionary,
stroke order, and draw search. The one N/A row is foldables. Every other row is
Partial.

> The older `docs/ios-feature-parity.md` marks Compare, Word practice, Progress,
> Study lists, Backup, and Settings as “done.” This audit does not: the code and
> tests show narrower iOS implementations for those rows. Where the two
> documents disagree, this document cites the source line or test name.

---

## 1. Shell and first run

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 1 | App shell: five tabs, per-tab navigation stacks, global course switch, profile header | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/BihuaApp.kt:159-169`, `2821-2899` (`GlobalHeader`, `ModeSwitch`, `NavigationRail`) | `iosApp/Bihua/RootTabs.swift:9-173`; native `UITabBarController` + one `UINavigationController` per tab; no shared header | **Partial** | Code: `RootTabs.swift:147-153`; tests: `testTabsAndSettingsPersistACourseChoice`, `testSwipeBackFromReview`, `testSwipeBackFromCharacterDetail` | Tabs and push/pop work, but the always-visible Simplified/Traditional/Japanese/Korean switch and profile/avatar header are gone. Switching course requires Settings → Course, several taps away from the study surface. Tab reselect does not pop to root (also recorded as D-2 in `docs/apple-guidelines.md`). |
| 2 | Onboarding: welcome, script preview, pace, brush, recall, skip, restore backup | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/Onboarding.kt:130-296` (five pages; `ScriptPage` 364, `PacePage` 454, `BrushPage` 1236, `RecallPage` 872); restore 277-292 | `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/OnboardingScreen.kt:61-141` (`IosOnboardingScreen`), called from `IosShell.kt:699-711` | **Partial** | Code: pages at `OnboardingScreen.kt:102-107`; test `testFirstRunOnboardingReachesHome` | iOS has four pages: welcome, loop, course, pet. Missing the daily-new-goal/pace projection page, brush/tool + finger-choice page, recall-cue and pronunciation page, “share progress across scripts” choice, and onboarding **restore backup**. Defaults are written without telling the learner what was chosen. No test covers the course or pet page choices. |
| 3 | Home / dashboard: today card, resume, study list, study tools, vacation/ease-back, word of the day, stats, calendar, featured character | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/BihuaApp.kt:2633-2680`; shared `commonMain/.../ui/HomeScreen.kt:119-162` | `IosShell.kt:714-800`; shared `HomeScreen` | **Partial** | Code: `IosShell.kt:737-779`; tests `testHomeStartsAReviewAndGradesIt`, `testWordOfTheDayOpensWordPractice`, `testLandscapeKeepsTheHomeActionVisible`, tour test | iOS does not pass `resumeSession`/`onResumeSession`/`onDiscardSession`, `studyList`, `activeListName`, `pinnedCount`, `skippedCount`, `suspendedCount`, `vacationStartedAtMs`, `easeBackUntilMs`, or `onEndVacation`. “Continue your lesson,” the Study tools card, the active-list summary, and the vacation banner/End vacation button never appear. `onOpenMnemonicPalace` is a no-op (`IosShell.kt:764`) and `showStudyTools = false` (`765`). Home XP is `totalReviews * 10` (`741`) rather than the Android XP ledger, so level/XP can differ from the same history on Android. |
| 4 | Guided tour: all live spotlight stops | `commonMain/.../ui/GuidedTour.kt:112-213` (11 steps); overlay `GuidedTour.kt:315+`; Android host `BihuaApp.kt:2470-2490` | `IosShell.kt:122-127` (`TOUR_STEPS.take(4)`), `IosShell.kt:781-798`; shared overlay | **Partial** | Code: 4-step list at `IosShell.kt:127`; test `testHomeTourWalksTheDeskStopsAndStaysDismissed` (`BihuaUITests.swift:555-585`) | Only steps 1–4 (welcome, new character, why things return, spell road) run. Missing the Characters search stop, Practice canvas stop, three Help/grading stops, and the final About stop. Because all four remaining destinations are Home, the overlay never switches tabs or opens Settings. The iOS copy is deliberately sync-free, but the tour is incomplete relative to the Android “one minute with Mò” promise. |

---

## 2. Review and lesson

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 5 | Review/lesson phases: Meet, Trace, Write, checks, FSRS grades, reasons, mnemonics, resume, leave, completion | Shared `commonMain/.../learn/LearnScreen.kt:215-270`; Android host `BihuaApp.kt:1806-1962`; leave sheet `BihuaApp.kt:1565-1622`; undo/XP `1908-1937` | `IosShell.kt:514-632`; shared `LearnScreen` | **Partial** | Code: `IosShell.kt:537-628`; test `testHomeStartsAReviewAndGradesIt` (one item only); `testSwipeBackFromReview` | The phases and grade bar are shared and one full item is tested. Missing on iOS: grade-save error snackbar and **Undo**, session XP/level-up (`xpEarned`, `leveledUp`, `undoSignal` are not passed), “Leave this session?” sheet with Resume later / End session / Keep studying (`onClose` simply pops), per-item synonym add/remove callbacks, and variant loading (`onLoadVariants = { emptySet() }`). A saved resume exists (`IosShell.kt:588`) but Home never offers it. |
| 6 | Pronunciation task | Shared `LearnScreen.kt:2828-2935` (`PronunciationReview`); Android host passes task mix | `IosShell.kt:537-628` passes `pronunciationPractice`, `revealPronunciation`, `onSpeak`, `speechEnabled` | **Done** | Code: `LearnScreen.kt:684-710`, `2828-2935`; no dedicated UI test | Shared implementation is wired. Speech itself has the gaps in row 29; verify the spoken prompt on a device with a Chinese/Japanese/Korean voice (“Verify on device”). |
| 7 | Meaning task, including accepted synonyms | Shared `LearnScreen.kt:2420-2825` (`MeaningReview`); Android host adds/removes synonyms (`BihuaApp.kt:362-387`, `1955-1960`) | `IosShell.kt:537-628` passes `meaningSynonyms` but **not** `onAddMeaningSynonym` / `onRemoveMeaningSynonym` | **Partial** | Code: `IosShell.kt:558`; missing callbacks visible by absence at `IosShell.kt:537-628`; shared dialog `LearnScreen.kt:2784-2825` | Typing, reveal, gloss, word example, and grading work. “Add a synonym” opens the dialog, but Add calls the default no-op and nothing persists; the remove chip is also a no-op. Character detail has no synonym editor either (row 15). |

---

## 3. Practice surfaces

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 8 | Practice tab: character picker, guide/order/outline, brush, eraser, undo/redo, check, sheet | Shared `commonMain/.../practice/PracticeScreen.kt:121-140`; Android host `BihuaApp.kt:2747-2761` | `IosShell.kt:830-868`; shared `PracticeScreen` | **Done** | Code: `IosShell.kt:834-867`; tests `testPracticeCanvasAcceptsAStroke`, `testPracticeTabOpensTheWritingPad`, `testCharacterPracticeActionOpensPractice` | Canvas, guide modes, toolbar, and sheet button are wired. The ML Kit check is device-only (row 35); canvas gesture coverage is simulator-only, so verify recognition and Pencil behavior on a device. |
| 9 | Word practice, including word queues and bookmarks | Shared `WordPracticeScreen.kt:120-160`; Android host `BihuaApp.kt:1630-1673` (queue) and `1681-1710` (single word); add-to-list `StudyLists.toggleWord` | `IosShell.kt:432-466` (`word-practice` route, single word only) | **Partial** | Code: `IosShell.kt:447-462`; tests `testWordOfTheDayOpensWordPractice`, `testDictionarySearchOpensWordPractice` (both only assert the screen opens) | iOS supports one word: no queue (`position`, `onNext`, `nextLabel`), no bookmark/add-to-list (`onAddToList`, `addedToList`), no in-screen brush tray (`onBrushChange`), and no “word not in this course” toast — an unavailable word leaves a spinner (`IosShell.kt:436-437`). Study-list word practice is absent entirely (row 25). |
| 10 | Character drill (batch) | Android host `BihuaApp.kt:1714-1731`, opened from study tools for the whole study list (`BihuaApp.kt:2304-2370`); shared `DrillScreen.kt:83-105` | `IosShell.kt:406-431`; single character from detail only | **Partial** | Code: `IosShell.kt:416-427`; no UI test | iOS can drill exactly one character. Android drills the active study list; iOS has no study-tools entry and no list-scoped drill. No test covers reveal/strokes/next/back. |
| 11 | Paper sheet / paper check | Shared `PaperDrillScreen.kt:58-75`; Android host `BihuaApp.kt:1734-1752` from detail and whole list | `IosShell.kt:388-405`; single character from detail | **Partial** | Code: `IosShell.kt:395-401`; test `testCharacterSheetActionOpensPaperCheck` (opens only) | Single-character paper check works and native back returns to the detail. Missing the Android whole-list paper sheet; the iOS route only ever receives one entry. Reveal/strokes/next are untested. |
| 12 | Spell quest: gate, story, cast, gifts, chapters | Shared `SpellQuestScreen.kt:188-207`; Android host `BihuaApp.kt:2444-2461` (passes ambient start/stop) | `IosShell.kt:240-281`; shared `SpellQuestScreen` | **Partial** | Code: `IosShell.kt:263-276`; tests `testSpellQuestOpensTheRoad`, `testSpellQuestLeaveReturnsHome` | Story/gate/cast code is shared and open/leave is tested. iOS passes no `onAmbientStart`/`onAmbientStop`, so the Android quest soundscape is silent. The missing seam is ambient audio; no test covers solving a scene, a wrong cast, a gift, or a chapter transition. |
| 13 | Grimoire | Shared `GrimoireScreen.kt:179-200`, rendered inside the quest | Same quest route; `IosShell.kt:263-276` | **Done** | Code: `GrimoireScreen` is entirely shared and the quest supplies quest data; test `testSpellQuestGrimoireOpens` | Index/spreads/seals are the shared component. Only “opens” is tested; verify page turns and met stars on device/tablet. |

---

## 4. Characters, dictionary, compare

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 14 | Characters grid: search, status chips with counts, level headers, filters, draw search, dictionary entry | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/CharactersScreen.kt:146-240` (header `729-887`, grid `888-1079`); shared-only iOS variant `commonMain/.../ui/CharactersOverviewScreen.kt:92-391` | `IosShell.kt:816-829`; shared `CharactersOverviewScreen`; dictionary is a nav-bar button (`RootTabs.swift:220-227`) | **Partial** | Code: `CharactersOverviewScreen.kt:100-120`; tests `testCharactersPushADetailAndReturn`, `testCharactersSearchFiltersTheGrid` | iOS has search, status chips, collapsible level headers, level/frequency/writing filters, and draw search, but no total “X in Simplified” line and no counts on status chips. The Dictionary entry moved from the screen header to the nav bar, which is equivalent. iPad/wide gets a pushed detail instead of the Android two-pane grid+detail. Selection is not preserved across a script switch: the pushed `character/<mode:id>` route resolves to “That character is not in this course.” (`IosShell.kt:693`). |
| 15 | Character detail: practice, sheet, drill, compare, review, known, notes, structure, words, history, mnemonic, memory level, synonyms, pin/skip/suspend, family, components, reset, speech | `CharactersScreen.kt:1089-2010` (full detail); Android passes memory levels, priority/skip/suspend, synonyms, sharing, family, components | `IosShell.kt:634-697`; shared `CharacterDetailOverviewScreen` (`CharactersOverviewScreen.kt:500-802`) | **Partial** | Code: `IosShell.kt:652-691`; test `testCharacterDetailOffersTheFullActions` (asserts action labels/note/hook exist, does not save) | iOS detail has practice, stroke order, compare, paper, drill, review, mark known/learning, study list, note, structure, example words, review history, memory hook, mature toggle, and word practice. Missing: memory-level selector, pin/priority, skip today, suspend, “Reset this character,” synonyms, shared-glyph status/override, related-by-structure family strip, component chips that navigate, “Use it in a word” feature card, speech buttons, and reset/known progress dots. |
| 16 | Study tools sheet: pinned/skipped/suspended counts, unpin/resume, whole-list study/draw/paper, links to lists/quest/studio/worksheet | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/components/StudyToolsSheet.kt:56-120`; host `BihuaApp.kt:2304-2370`; Home card `HomeScreen.kt:1329-1490` | No route or sheet exists; `IosShell.kt:765` sets `showStudyTools = false` and never imports `StudyToolsSheet` | **Missing** | Code absence; Home call `IosShell.kt:737-779`; no test | iOS learners cannot see or manage pinned, skipped, or suspended characters, cannot start a study session limited to the active list, and cannot launch list-wide drill/paper from Home. This is the largest single visible feature hole. |
| 17 | Mnemonic dialog (per character) | Shared `commonMain/.../learn/MnemonicEditDialog.kt:64-120`; opened from Android detail | Shared dialog opened from `CharactersOverviewScreen.kt:536-552`; iOS passes `palacePegs`, `onLoadMeta`, `onSaveMnemonic` (`IosShell.kt:651-690`) | **Done** | Code: `CharactersOverviewScreen.kt:536-552`, `IosShell.kt:690`; test only asserts the “Memory hook” card exists (`testCharacterDetailOffersTheFullActions`) | Saving is wired but not tested. Verify the dialog’s palace suggestions and save on device. The separate studio/overview is missing (row 18). |
| 18 | Mnemonic studio and palace browser | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/learn/MnemonicStudioScreen.kt:220-360`; Android host `BihuaApp.kt:2382-2408`, opened from Home `HomeScreen.kt:1412` | No route; Home callback is `{}` (`IosShell.kt:764`) | **Missing** | Code absence; `IosShell.kt:764`; no test | There is no screen to browse all mnemonics/palace pegs, toggle memory hooks, or edit a scene from Home. Only the per-character dialog (row 17) is reachable. |
| 19 | Dictionary: offline word search, detail, examples, recent practice, speech, open character, practice word | Shared `commonMain/.../ui/DictionaryScreen.kt:89-104`; Android host `CharactersScreen.kt:548-570` | `IosShell.kt:467-513` (`dictionary` route); nav-bar button `RootTabs.swift:220-227`; shared `DictionaryScreen` | **Done** | Code: `IosShell.kt:494-509`; tests `testDictionarySearchesTheOfflineWords`, `testDictionarySearchOpensWordPractice` | The same shared screen is used with real content and recent practice. No draw-search inside Dictionary on either platform. Word detail is the shared detail; “Verify on device” for speech. |
| 20 | Compare: up to four characters, add/remove, stroke playback, write-both canvas, family compare | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/CompareScreen.kt:106-340`, write view `533-746`; family entry `CharactersScreen.kt:1490-1535` | `IosShell.kt:282-293`; shared read-only `CompareOverviewScreen.kt:49-150` | **Partial** | Code: `CompareOverviewScreen.kt:49-150`; test `testCompareShowsTheInitialCharacter` (initial card + helper text only) | iOS comparison is read-only cards with search-to-add. Missing the Android “Write both” trace canvas, guide playback, brush/grid settings, and family compare actions. No test covers adding a second character, removing, or the four-character limit. |
| 21 | Stroke order screen + playback | Android playback lives in Practice/Compare/Drill/Paper (`PracticeScreen.kt:613`, `CompareScreen.kt:628`, `DrillScreen.kt:211`, `PaperDrillScreen.kt:204`); no dedicated Android route | `IosShell.kt:294-321` (`stroke/<id>`); shared `commonMain/.../ui/StrokeOrderScreen.kt:56-120`; guide from `IosGuideRepository.kt:17-45` | **Done** | Code: `IosShell.kt:313-317`; test `testStrokeOrderGuidePlays` (Play again + Stroke text) | iOS actually adds a dedicated screen Android does not have as a route. Guide shards load from the bundle. Playback only tested at a coarse level; verify outline reveal and missing-guide copy. |

---

## 5. Progress and PDFs

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 22 | Progress: range selector + custom range, calendar, momentum, quality, forecast, mistakes, confusions, memory, task stats, pace, export | Shared `commonMain/.../ui/ProgressScreen.kt:119-150`; Android host `DashboardScreen.kt:45-240`; Android computes per-mode metrics in `BihuaApp.kt:914-1026` | `IosShell.kt:869-1029`; shared `ProgressScreen` | **Partial** | Code: `IosShell.kt:951-1028`; tests `testProgressPdfOpensTheShareSheet`; unit `IosProgressMetricsTest.gradedReviewsFeedEveryProgressCard`, `aSelectedRangeOnlyCountsItsOwnDays` | Range/custom range, calendar, charts, forecast, mistakes, memory, quality, task stats, writing pace, streak, and PDF entry exist. Missing the **confusions** list (`confusions = emptyList()` at `IosShell.kt:973`; Android computes `topConfusions` at `BihuaApp.kt:1019-1026`). More seriously, iOS `activity()`, `learnedHistory()`, `learnedOn()`, and `learnedTodayCount()` are not course-scoped (`IosProgressStore.kt:262`, `561-633`, `880-882`), so Home “new today,” study days, calendar, streak, and progress counts blend all four scripts, unlike Android. XP is derived, not ledgered. The shared day-detail sheet is reachable from the calendar, but no iOS test covers opening/closing it or an empty day. |
| 23 | PDFs: progress report and worksheet | `ProgressReportPdf.kt:73-1245` (three pages: summary, detail, characters, mistakes/confusions, task table, study log); worksheet builder `WorksheetScreen.kt:136-470` and `WorksheetPdf.kt` | Progress: `IosShell.kt:984-1026` → `ProgressPdfRenderer.swift:7-106`; worksheet: `IosShell.kt:847-866`, `1122-1141` → `WorksheetPdfRenderer.swift:5-100`; share sheet `RootTabs.swift:25-64` | **Partial** | Code: `ProgressPdfRenderer.swift:46-96` (title, stats, flat character list); `WorksheetPdfRenderer.swift:40-87` (6 per page, 3 boxes); tests only assert the share sheet opens | The iOS progress PDF is a short summary plus a flat character list that paginates; Android’s report has dashboard cards, quality/coverage/momentum/growth, memory/task tables, focus lists, and a study log. The iOS worksheet is hard-coded to the first 12 current-course characters; Android has course/picked/imported/study-list/recent/mistakes/confusions sources, templates, grids, A4/Letter, per-page counts, title/learner name, and preview. iOS offers share only; Android offers “Save to Files” and “Share PDF.” |

---

## 6. Settings and data

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 24 | Settings desk + all sections/search | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/settings/SettingsScreen.kt:100-4654`; sections at 2469 (handwriting), 2614 (orientation), 2710 (widget outfit, out of scope), 2810 (known list), 2913 (sync, out of scope), 3294 (report), 3307 (rate) | `composeApp/src/commonMain/.../ui/SettingsScreen.kt:278-310` (desk, search, 11 sections); host `IosShell.kt:1030-1163`; actions `1114-1160` | **Partial** | Code: sections at `SettingsScreen.kt:185-260`; tests `testSettingsShowsThePracticeControls`, `testSettingsSearchFindsTheBackupControls`, `testTabsAndSettingsPersistACourseChoice`, `testPetChoicePersistsAcrossLaunch`, `testDarkModeKeepsTheNativeChromeReadable` | Core sections exist: Profile, Course, Practice, Study, Reminders, Schedule, Writing, Display, Data, Help, About; search works. Missing Android sub-screens/rows: **Handwriting models** (download/cancel/retry status), **Orientation lock**, **Import a known list**, **Rate Bihua**, **Report a problem**/crash composer, **Licences**, **Stroke order rules**, source-code/full-licence links, and “Send a test notification.” `supportsPressure = false` and `supportsSharedGlyphs = false` (`IosShell.kt:1116-1117`) hide pressure and shared-glyph rows. Vacation exists but Home/Review ignore it (row 3/22). |
| 25 | Study lists: create, rename, delete, add/remove characters, words, presets, import/export, active list, list-scoped study, practice words, duplicate | `composeApp/src/androidMain/kotlin/com/bassmd/bihua/ui/StudyListsScreen.kt:100-882` | `IosShell.kt:322-358`; shared `StudyListsOverviewScreen.kt:52-234`; store `IosStudyListStore.kt:19-105` | **Partial** | Code: `IosShell.kt:324-354`; shared create/rename/add/remove; test `testStudyListCanBeCreatedAndFilled` | iOS lists hold character IDs only. Missing word lists and `StudyListRecord.words`, Android-format .txt/.csv/.tsv/.json import with preview, .txt export, duplicate, presets (“Everyday words,” starter/level lists), active-list selection, “Study this list” session limiting, “Practise words,” and add-word-from-bookmark. `StudyListRecord` has no words field (`StudyListRecord.kt:7-15`). |
| 26 | Known-list import | Android Data → “Import a known list (.txt)” `SettingsScreen.kt:2804-2810`; parser `content/KnownList.kt`; preview dialog `SettingsScreen.kt:4223+` | None | **Missing** | Code absence; no route or settings action in `IosShell.kt:1030-1163`; no test | iOS cannot bulk-mark a learner’s existing vocabulary as known. Only one-character-at-a-time “Mark known” exists on detail (row 15). |
| 27 | Backup export/import | Android `SettingsScreen.kt:646-760` (zip with settings JSON + progress DB, scopes, restore preview), `BackupArchive.kt:18-80`; onboarding restore `Onboarding.kt:277-292` | `IosShell.kt:1055-1113`; `IosSettingsStore.kt:70-99`; JSON progress `IosProgressStore.kt:527-535`; picker `RootTabs.swift:76-86` | **Partial** | Code: export scopes Everything/Settings/Progress; unit `IosBackupTest.settingsAndAProgressDocumentRoundTrip`, `aMalformedFileDoesNotChangeTheSettings`, `aSettingsOnlyBackupAppliesSettingsWithoutProgress`; UI `testBackupExportOpensTheShareSheet`, `testBackupImportOpensTheFilePicker` | Export/import exists and the JSON round trip is unit-tested. Gaps: iOS backup is a JSON document, not the Android zip/DB archive, and cannot read Android archives; no onboarding restore; no “this backup replaces settings/progress” preview; UI tests only open the share sheet/picker and never complete a restore. No cross-device round trip is evidenced. |
| 28 | Reminders | Android `ReminderScheduler.kt:18-35`, `ReminderWorker`, content/selection; Settings test notification `SettingsScreen.kt:2240` | `IosReminders.kt:24-62` (one repeating `UNCalendarNotificationTrigger` per weekday); shared settings section `SettingsScreen.kt:1454-1565` | **Partial** | Code: `IosReminders.kt:27-47`; no UI or unit test | iOS schedules local weekday notifications and requests permission only when enabled. It always says “A few characters are waiting…” regardless of whether anything is due, has no due-count-aware body/selection, no badge count, no permission-denied/status row, and no “Send a test notification.” Android gates content on the real review state and offers a test. |
| 29 | Speech (read aloud) | Android `audio/Speech.kt:38-143`: prepares offline voice, returns false and toasts when a script voice is missing, stops on script/read-aloud changes (`BihuaApp.kt:350-407`) | `IosSpeech.kt:16-34`; host calls from Home/learn/paper/word/dictionary | **Partial** | Code: `IosSpeech.kt:16-34`; no test; “Verify on device” | iOS uses `AVSpeechSynthesizer` with a course language, but never stops current speech when read-aloud is turned off or the course changes, never reports an unavailable voice, and does not warm/prepare a voice. The character-detail speaker buttons are absent (row 15). |
| 30 | Sounds / ambient | Android `audio/Sfx.kt`, `audio/Ambient.kt`; quest passes `onAmbientStart/Stop` (`BihuaApp.kt:2453-2454`) | `IosSfx.kt:17-60`; mapping `IosShell.kt:138-156`; quest call `IosShell.kt:263-276` | **Partial** | Code: `IosSfx.kt:22-33`; no dedicated UI test | Ticks/pop/add/check/grade/session/reveal/wrong/tour cues work, but `CAST`→`CHECK`, `WALK`→`TICK`, and `CHAPTER`→`SESSION` are approximations and the generated **ambient quest soundscape is absent**. Settings “Play a test sound” only exercises `CHECK`. |
| 31 | Rate Bihua | Android About → Rate `SettingsScreen.kt:3307-3320`; `RateLinks.kt` | None; `IosPlatformServices.kt:50-57` sets `rateUrl = null` | **Missing** | Code absence; `rateUrl = null` | No Rate row and no App Store listing URL. The existing parity doc defers it until the App Store record exists. |
| 32 | Report a problem / crash log | Android `settings/ReportDialog.kt:128-220` (kind chips, words, saved crash, preview, Send/Copy); crash files `diagnostics/*` | None; `IosPlatformServices.kt:54` sets `crashAttach = false`; no report route | **Missing** | Code absence; `crashAttach = false` | iOS has no in-app feedback composer, no crash attachment, and no “what will be sent” preview. |
| 33 | Clipboard copy | Android report composer “Copy” `ReportDialog.kt:159-160` | None; no iOS report composer | **Missing** | Code absence; no `UIPasteboard` usage in `composeApp/src` or `iosApp/Bihua` | Because the report composer is absent, iOS has no clipboard-copy action at all. |

---

## 7. Platform seams and states

| # | Screen / flow | Android source | iOS implementation / route | Status | Evidence | Concrete user-visible gap |
|---|---|---|---|---|---|---|
| 34 | Draw search | `commonMain/.../ui/DrawSearchDialog.kt:71-160`; Android entry `CharactersScreen.kt:574-599` | `CharactersOverviewScreen.kt:290-302`; reader `IosInkReader.kt`, `onRequestInkCheck` → `RootTabs.swift:68-72` → `InkRecognition.swift` | **Done** | Code: `IosShell.kt:817-818` passes `IosInkReader`; no UI test | The dialog and ML Kit bridge are wired. Simulator has no ML Kit slice (`RootTabs.swift:65-72`), so “Verify on device” that a drawn glyph resolves and that an empty/short drawing is handled. |
| 35 | ML Kit handwriting check and ink pressure | Android `ai/InkRecognition.kt`, `ink/Stylus.kt`; pressure settings `SettingsScreen.kt`; report evidence | `InkRecognition.swift:11-173`; `IosInkCheck` seam; `supportsPressure = false` (`IosShell.kt:1116`) | **Partial** | Code: device-gated `RootTabs.swift:65-72`; test `testHandwritingCheckReadsADeviceStroke` is skipped on simulator (`BihuaUITests.swift:588-609`); no model-management UI | Recognition works only in device builds; the pod has no arm64 simulator slice. iOS downloads the model lazily inside the first check and waits up to 60 s, with no pre-download, progress, retry, cancel, or offline state in Settings (Android has a Handwriting models screen at `SettingsScreen.kt:2469-2605`). Native Pencil pressure is not surfaced in the brush settings; lines are uniform width. The only test is skipped unless run on a physical device and only asserts “Reads as.” |
| 36 | Empty, error, offline, loading states | Android content error + “Try again” `BihuaApp.kt:2600-2630`; full-screen opening ink `MainActivity.kt:119`; model download/offline notice `BihuaApp.kt:569-581`; busy dialog `2463`; “Nothing is due” toast `1078-1082`; grade undo `1908-1937` | iOS `IosShell.kt:1368-1373` (`Loading`), `252-254` (quest spinner), `811-814` (tab spinner); `IosContentRepository.kt:45-48` (errors → empty list); no notice/offline monitor | **Partial** | Code: `IosContentRepository.kt:47`; `IosShell.kt:252-254`, `811-814`; no tests | A content resource/parse failure becomes `emptyList()`; the grid then shows “0 of 0 characters” or “Nothing matches that filter” with no retry. A quest load failure leaves an infinite spinner. There is no opening-ink/splash, no model-download/offline/failed notice, no “nothing due” feedback, no busy dialog while a session starts, and no grade-save failure warning or undo (IosProgressStore `save()` swallows write errors at `IosProgressStore.kt:898-902`). Worksheet renderer failure is silent (`RootTabs.swift:60-64`); only the progress PDF shows an alert. |
| 37 | iPhone layouts (portrait/landscape, safe areas) | Shared Compose + Android adaptive shell | Native tab/nav shell `RootTabs.swift`; shared screens; `IosShell.kt:803-807` max widths | **Partial** | Test `testLandscapeKeepsTheHomeActionVisible` (`BihuaUITests.swift:216-223`); `scripts/verify.sh:20-26` runs the same suite on iPhone and iPad; no per-screen landscape test | Only Home’s primary action is asserted in landscape. Characters, Practice, Progress, Settings, Compare, Paper, Review, and Word practice have no committed landscape/safe-area assertions. Home itself is intentionally two-column at ≥700 dp, so verify the wide composition on a landscape phone, not just that one button is hittable. |
| 38 | iPad layouts (two-pane, multitasking) | Android two-pane Characters `CharactersScreen.kt:344-460`; rail/wide Home | Native iPad tab bar; shared Home wide layout; no iPad-specific Compose branch in `IosShell.kt` | **Partial** | `scripts/verify.sh:23-24` runs the same XCUITests on “iPad Pro 13-inch (M5)”; tests use an iPad-tolerant tab helper (`BihuaUITests.swift:20-34`); no iPad-only assertion | The same phone journeys are replayed on iPad, but there is no test that asserts iPad composition. Character detail is a pushed page instead of the Android grid+detail two-pane; Settings/Compare/Progress are single-column capped at 760–1000 dp. App Store iPad support is declared, so layout and multitasking need a dedicated pass. |
| 39 | Foldable book layouts | Android `FoldStateAndroid.kt`, `FoldState.BOOK`, two-page quest/compare | `IosPlatformServices.kt:53` (`foldables = false`); no fold API | **Platform-N/A** | Code: capability false; no iOS foldable target | iOS runs on iPhone/iPad only. No fold hinge, book spread, or fold-state branch is expected. |

---

## Out of scope

**Widgets.** Android `widget/` (Today, Week, Word providers, outfit, refresh) and
the Day/Word widget previews. iOS has `iosApp/BihuaWidgets` and
`WidgetShared/` source, but no Xcode target/appex and
`Capabilities.widgets = false` (`IosPlatformServices.kt:52`). Not counted as a
parity gap.

**Sync.** Android `sync/` and Settings → Sync (`SettingsScreen.kt:2913+`),
pairing code, merge, undo. iOS has no local sync and
`Capabilities.localSync = false` (`IosPlatformServices.kt:51`). Not counted as
a parity gap.

Both are intentionally absent from iOS; neither should appear as a dead row in
Settings search.

---

## iOS UI test map

All 33 tests in `iosApp/BihuaUITests/BihuaUITests.swift` are mapped below. The
suite is run per test by `scripts/ios-ui-tests.sh`; `scripts/verify.sh` repeats
it on iPhone and iPad.

| Test | Screen / flow | What it proves | Limits / untested part |
|---|---|---|---|
| `testFirstRunOnboardingReachesHome` (94) | Onboarding → Home | Four pages advance; “Start studying” persists onboarding; Home opens | Does not choose a non-default course, pet, pace, brush, or recall; no restore |
| `testHomeStartsAReviewAndGradesIt` (108) | Home → Review | Start, Meet/Trace/Write, check, Good, next item, persistence after relaunch | One item; no pronunciation/meaning, reasons, mnemonic save, undo, leave sheet, completion, resume |
| `testTabsAndSettingsPersistACourseChoice` (132) | Settings → Course | Script choice persists across relaunch | No header switch (iOS has none); no per-course data check |
| `testCharactersPushADetailAndReturn` (153) | Characters grid/detail/nav | Tile opens detail; native back returns | Only first tile; no filters, draw search, status chips, list toggle |
| `testCharactersSearchFiltersTheGrid` (170) | Characters search | Query “love” yields 5 of 3180; clear restores | No reading/pinyin search, no empty result, no draw search |
| `testPetChoicePersistsAcrossLaunch` (190) | Settings → Profile | Pet selection and preview persist | No avatar/name; no onboarding pet assertion |
| `testLandscapeKeepsTheHomeActionVisible` (216) | Home landscape | “Learn 5 new” exists and is hittable in landscape | No other screen, no iPad, no large text |
| `testSwipeBackFromReview` (225) | Review nav gesture | Edge swipe returns to Home | Does not verify session save/resume after swipe |
| `testSwipeBackFromCharacterDetail` (237) | Character detail nav | Edge swipe returns to grid | Same |
| `testWordOfTheDayOpensWordPractice` (251) | Home featured word → word practice | “Write” opens “Write the word” | Does not draw, check, finish, or test the queue/bookmark |
| `testDictionarySearchesTheOfflineWords` (259) | Dictionary | Search “love” finds 爱情 | No detail, recent words, mature words, speech |
| `testDictionarySearchOpensWordPractice` (273) | Dictionary detail → word practice | Result tap → detail → Practise writing → screen | Does not complete a word |
| `testSpellQuestOpensTheRoad` (291) | Spell quest gate | Gate and Start the road | No scene/cast/gift/chapter |
| `testSpellQuestLeaveReturnsHome` (303) | Spell quest leave | Leave returns Home | No resume of quest progress |
| `testCharacterDetailOffersTheFullActions` (311) | Character detail | Practice/sheet/drill/known labels, note and memory hook exist | Does not save note, toggle status, open mnemonic, or test missing actions |
| `testCharacterPracticeActionOpensPractice` (329) | Detail → Practice | “Practice this character” opens “Draw freely” | Does not draw/check |
| `testCharacterSheetActionOpensPaperCheck` (341) | Detail → Paper | Sheet opens “Paper check” | No reveal/strokes/next |
| `testSpellQuestGrimoireOpens` (353) | Grimoire | Grimoire opens | No page/spread/met star |
| `testCompareShowsTheInitialCharacter` (360) | Compare | Initial character and helper text | No add/remove/write-both/family |
| `testStrokeOrderGuidePlays` (366) | Stroke order | “Play again” and “Stroke” | No guide completion/outline reveal |
| `testStartOverClearsProgress` (372) | Settings → Data reset | Reset confirmation; Home opens | Does not verify notes/lists retained or all scripts cleared |
| `testStudyListCanBeCreatedAndFilled` (402) | Study lists | New list, add via search, “1 character” | No rename/delete/words/import/export/study/practice |
| `testPracticeCanvasAcceptsAStroke` (419) | Practice | Canvas accepts a drag; check/feedback appears | Simulator only; no stroke evidence accuracy |
| `testPracticeSheetOpensTheShareSheet` (433) | Practice → worksheet PDF | Sheet button opens share UI | Does not inspect the PDF or save to Files |
| `testProgressPdfOpensTheShareSheet` (445) | Progress → PDF | Export opens share UI | Does not inspect report sections/content |
| `testBackupExportOpensTheShareSheet` (460) | Settings → Data export | Export opens share UI | Does not verify file contents/scope |
| `testBackupImportOpensTheFilePicker` (476) | Settings → Data import | Import opens Files picker; Cancel | Does not restore a file or round-trip |
| `testSettingsShowsThePracticeControls` (490) | Settings Practice/Study/Display | Mode toggles, reveal, goal, mature, reduce motion, read aloud, sound | Does not change values; no Schedule/Writing/Reminders/About |
| `testSettingsSearchFindsTheBackupControls` (515) | Settings search | “backup” shows Data, hides Course/Profile | Single query; no no-result state |
| `testPracticeTabOpensTheWritingPad` (529) | Practice tab | Practice title, Draw freely, canvas, Guide | No check/toolbar/sheet |
| `testDarkModeKeepsTheNativeChromeReadable` (538) | Settings Display + native chrome | Dark launch reaches Display; screenshot attached | No assertion on contrast; screenshot only |
| `testHomeTourWalksTheDeskStopsAndStaysDismissed` (555) | Guided tour | Four Home stops; no sync/Google Play; dismissal persists | Steps 5–11 absent; no tab switch |
| `testHandwritingCheckReadsADeviceStroke` (588) | Practice → ML Kit | Device-only: a stroke yields “Reads as” | Skipped on simulator; no accuracy or model-download/offline case |

### Untested screens/flows

The following have **no committed iOS UI test**. Some are covered by iOS unit
tests, noted in parentheses; the rest are code-only.

- Onboarding script picker, pace page, brush page, recall page, pet page,
  share-progress choice, Skip setup, and restore-backup. iOS has welcome/loop/
  course/pet pages; pace, brush, recall, share-progress, and restore do not
  exist, and no test selects the course or pet page.
- Home resume card, vacation banner/End vacation, study list card, study tools
  card, stat/calendar details, ease-back, empty/all-done state, XP/level.
- Guided tour steps 5–11 (absent) and replay from Settings → Help.
- Review pronunciation and meaning tasks, reveal-only modes, mnemonic save,
  synonym add/remove, reasons, the only-Again-and-Good mode, session
  completion, leave confirmation, resume/discard, grade undo, grade-save error.
- Word practice drawing/check/next/bookmark/brush tray and word queue.
- Character drill (single or list) and paper check reveal/strokes/next.
- Spell quest solving, wrong cast, gift, chapter transition, ambient sound.
- Grimoire page turns, seals, met stars.
- Characters status chips/counts, level collapse, filters, draw search,
  select-across-script, dictionary button, study-list toggle, status toggle,
  note save, mature toggle, speech, memory-level actions.
- Dictionary recent words, mature words, character handoff, speech.
- Compare add/remove/limit, write-both canvas, guide playback, family compare.
- Stroke-order completion, outline modes, missing guide.
- Progress range/custom range, calendar/day sheet, confusions, writing pace,
  task stats, mode scoping, empty state, PDF contents.
- PDF content/save-to-Files for progress and worksheet; worksheet sources,
  templates, picked/imported characters, title.
- Settings Schedule/weights, Writing brush, Reminders permission/test,
  vacation, CSV export, worksheet-from-Settings, Help/tour, About/privacy/
  support, mature confirmation; known-list import, handwriting models,
  orientation, report, rate, licences (absent).
- Study list rename/delete/duplicate/words/import/export/study/practice.
- Mnemonic studio/palace browser (absent).
- Backup restore round-trip, malformed file, scope preview (unit tests cover
  JSON decode, not the UI).
- Reminders scheduling/permission/delivery.
- Speech voice availability/stop behavior.
- Sounds on/off and ambient.
- ML Kit model download/failure/offline and Pencil pressure.
- Empty/error/offline/retry states, opening/loading states.
- iPad-specific composition, landscape on every screen, large Dynamic Type,
  VoiceOver.

### iOS unit tests relevant to parity

- `IosProgressMetricsTest.gradedReviewsFeedEveryProgressCard` and
  `aSelectedRangeOnlyCountsItsOwnDays` cover progress aggregation and range
  windows, but not course scoping.
- `IosBackupTest.settingsAndAProgressDocumentRoundTrip`,
  `aMalformedFileDoesNotChangeTheSettings`, and
  `aSettingsOnlyBackupAppliesSettingsWithoutProgress` cover the JSON backup
  decoder, not the UI or Android archive compatibility.
- `IosSettingsProgressTest` covers weight training rows, CSV, vacation due-date
  shifting, reset retaining notes, memory-model switching, and script filters
  for the new queue. It does not cover the missing Home/Review vacation gate or
  mode-scoped activity counts.

---

## Cross-cutting findings

1. **Course scoping is inconsistent.** Character ids are per script, but iOS
   `activity`, `learnedHistory`, `learnedTodayCount`, and the new-card allowance
   count every card in `bihua_progress.json`. Android passes `mode.name` into
   `ProgressStore.activity`/`newLearnedToday` (`BihuaApp.kt:821-873`). A learner
   who studies two scripts sees blended “new today,” study days, calendar,
   streak, and momentum on iOS.
2. **Vacation is only a Settings flag on iOS.** `IosProgressStore.dueCards`
   (`IosProgressStore.kt:152-205`) never checks `Vacation.isActive`, Home is not
   given `vacationStartedAtMs`, and Review can start during vacation. Android
   blocks `startSession` (`BihuaApp.kt:1058-1063`) and shows zero due.
3. **Silent write failures.** `IosProgressStore.save()` swallows errors
   (`IosProgressStore.kt:898-902`); Android shows a “That grade did not save”
   snackbar and offers Undo after a successful grade. On a full disk or sandbox
   error, iOS grades appear to save and then vanish on relaunch.
4. **The Android Settings surface is broader than the shared iOS one.** The
   shared screen intentionally omits sync/widgets/foldables, but it also omits
   Android's handwriting-model manager, known-list import, orientation, report,
   rate, licences, and stroke-order help. Some omissions are product decisions;
   they are still parity gaps against Android.
5. **“Done” in the old parity doc overstates iOS.** Compare, word practice,
   progress PDF, worksheet, study lists, and Settings are narrower than the
   Android implementations above. This audit treats them as Partial.

---

## Prioritized implementation order

### P0 — data integrity and trust

1. **Make progress/Home counts course-scoped and honor vacation/skip.** Add a
   mode (or character-id filter) to `activity`, `learnedHistory`,
   `learnedTodayCount`, and the new allowance; gate `dueCards` and Home’s
   `dueNow` on `Vacation.isActive`, `skippedIds`, and `suspendedIds`; pass
   `vacationStartedAtMs`/`easeBackUntilMs`/`onEndVacation` into Home. Add unit
   tests that grade two scripts and assert separate windows.
2. **Restore grade persistence feedback.** Make `IosProgressStore.save()`
   return success; surface “Grade did not save” with retry/undo; pass
   `undoSignal` into `LearnScreen` and implement the Android snackbar flow.
3. **Backup/restore hardening.** Decide the iOS backup contract: either read
   Android zip archives and the progress DB, or state the JSON-only boundary in
   the UI. Add a real UI restore test (write a fixture, import, relaunch,
   verify a card/review). Add onboarding restore.

### P1 — the largest visible feature holes

4. **Study tools sheet.** Port pin/skip/suspend, unpin/resume, active study
   list, list-scoped study, list drill/paper, and links to lists/quest. This
   also unlocks Home’s Study tools card and whole-list drill/paper.
5. **Character detail completion.** Memory levels, priority/skip/suspend,
   synonyms add/remove, shared-glyph status/override, related-by-structure
   family with compare, component navigation, feature-word card, reset
   character, speech buttons, known progress dots.
6. **Study lists completion.** Add `words` to `StudyListRecord`, word chips and
   word practice, Android-format import with preview, .txt export, duplicate,
   presets, active list, and list-scoped study sessions.
7. **Guided tour completion or honest scope.** Add the Characters, Practice,
   three Help, and final About stops with iOS-safe destinations; if 1.0 ships
   four stops, change the invitation/Help copy so it does not imply the full
   Android tour.
8. **Progress PDF + confusions + worksheet builder.** Feed `confusions` from
   `topConfusions`; expand `ProgressPdfRenderer` to the Android sections, or
   deliberately document a shorter report; expose the Android worksheet sources
   and templates instead of the fixed 12 characters.
9. **Meaning synonyms in review.** Pass `onAddMeaningSynonym`/
   `onRemoveMeaningSynonym` and add the character-detail synonym editor.

### P2 — practice depth and polish

10. **Compare write-both.** Add the shared ink canvas, guide playback, brush/grid
    settings, family compare, and add/remove tests.
11. **ML Kit lifecycle.** Add a model manager (pre-download, status, retry,
    cancel), an offline/unavailable state, and either Pencil pressure support or
    clear “uniform width” copy. Keep the device-only test and add an offline
    case.
12. **Empty/error/offline/loading states.** Replace `getOrDefault(emptyList())`
    with a retryable error, add quest load failure, model notice, “nothing due”
    and session-busy states, and worksheet failure feedback.
13. **Settings missing sub-screens.** Reminders test/due-aware content,
    known-list import, handwriting models, orientation, rate, report/crash
    composer, licences/stroke rules, About links. Keep sync/widgets absent.
14. **Mnemonic studio/palace browser.** Reuse the shared mnemonic model and add
    a Home/Help entry.
15. **iPad and landscape matrix.** Add a two-pane Characters layout at iPad
    width; add landscape assertions for Characters, Practice, Progress,
    Settings, Compare, Paper, Review, and Word practice; run large Dynamic Type
    and VoiceOver checks.

### P3 — small parity items

16. Rate row (when the App Store record exists), clipboard copy via the report
    composer, ambient quest soundscape, speech stop/unavailable feedback,
    complete level/count copy on status chips, header course switch, and tab
    reselect-to-root.

---

## Release blockers

A release should not ship until these are true:

1. **Green tree and a repeatable iOS gate.** The Settings refactor is
   uncommitted in the audited tree; `docs/apple-guidelines.md:85` already marks
   P-1 as a gap. Land it, then run `make check`, `make lint`,
   `make compliance`, the iOS unit tests, and the iPhone + iPad UI suites on
   the exact release commit.
2. **Progress and vacation are not misleading.** Course-scoped counts, a real
   vacation pause, and grade-save failure handling are trust issues, not
   polish. A learner must not lose a grade silently or see another script’s
   reviews in “new today.”
3. **Backup restore is proven.** At minimum, an end-to-end import → relaunch →
   verify test; ideally Android archive compatibility or an explicit,
   user-visible format boundary.
4. **The core handwriting check has a real unavailable/offline story.** ML Kit
   is device-only and downloads lazily; App Review and offline learners need a
   visible status, retry, and explanation rather than a silently missing
   “Check.”
5. **iPad and landscape are verified, not assumed.** The app declares iPad
   support. A layout pass (and tests) for the iPad compositions and landscape
   screens is required before calling the iOS build complete.

Known but not release-blocking for 1.0 if the copy is honest: four-stop tour,
study tools/character-detail depth, study-list words/import/export, compare
write-both, mnemonic studio, known-list import, rate, report, and clipboard.
They are prioritized above so the team can choose the 1.0 cut deliberately.
