# AppDadz review response

Source: AppDadz, *Bihua: Character Writing — App Testing Report* (November 2026),
text extracted to `/tmp/bihua-review.txt` from
`~/Downloads/Bihua Character Writing.pdf`.

Reviewed against the current working tree: Android **1.1.2** (versionCode 23)
and the iOS **1.0** draft. This is a documentation and static-code review, not a
new device pass. Play Console, App Store Connect, and the live store listing were
not available here; items that depend on those external forms are marked
"verify in console" rather than assumed complete.

Status values: **Fixed**, **Partially fixed**, **Still open**, **Won't fix**.
Priority: **P0** release blocker, **P1** polish for this release, **P2** later.

## Summary

| Status | Count |
| --- | ---: |
| Fixed | 14 |
| Partially fixed | 12 |
| Still open | 4 |
| Won't fix (with reason) | 4 |
| **Total findings** | **34** |

| Priority | Count |
| --- | ---: |
| P0 | 1 |
| P1 | 9 |
| P2 | 24 |

The report was written against an older build. Several of its biggest findings
are already closed in 1.1.2: the bottom bar is now floating with a measured
content inset, cloud/OS backup is disabled, Terms now exists, and sensitive
debug logging is debug-only. The remaining real gaps are narrower: the
compact top-bar script switch is still glyph-only, completed-character styling
is missing in the new iOS grouped grid, Terms is not linked from About, and the
Play Data safety form must be corrected before promotion.

## Usability findings

| ID | Report finding | Current status | Evidence | Concrete action | Priority |
| --- | --- | --- | --- | --- | --- |
| U1 | "Some button-style elements have text wrapping into two lines" — fix text alignment and button dimensions. | **Partially fixed** | The primary Home action is single-line (`HomeScreen.kt:1000-1004`, `maxLines = 1`); bottom and rail navigation switch to short labels above 1.15× font scale and use `softWrap = false` (`BihuaApp.kt:2946-2947`, `3032-3038`). There is no global single-line policy for every pill/outlined button; long labels can still wrap at 1.5×. | Run the layout audit at 1× and 1.5× on phone and tablet; add `maxLines = 1` / taller container only where a label is genuinely one word, and let action rows wrap below the title instead of inside the button. | P2 |
| U2 | "Simplify the home screen … add one prominent 'Start Practicing' button at the bottom." | **Partially fixed** | Home has one clear primary action in the study hero ("Start studying" / "Learn N new", `HomeScreen.kt:960-1006`). The rest of the lived-in desk (Word of the day, stats, calendar, study tools) is intentional per the design contract, not accidental clutter. | No structural change recommended. If first-run confusion persists, make the hero action the only filled button above the fold; do not remove the calendar/word card. | P2 |
| U3 | "The app is displayed in English, but some top-bar icons contain Chinese characters." | **Partially fixed** | The top bar is English at ≥620 dp (`BihuaApp.kt:2827`, `2858-2907`). On phones (`maxWidth < 620.dp`) the compact branch renders only `简 / 繁 / 日 / 韓`; the English label is omitted. TalkBack still gets the English label via `contentDescription`, but sighted English users see glyphs only. | On compact widths show a short English/latin label (`S`, `T`, `J`, `K`, or "Simp." etc.) next to or instead of the single glyph, and keep the full English name as the accessibility label. | P1 |
| U4 | "Nested items do not match the outer container's corner radius" in the bottom navigation. | **Partially fixed** | Outer bar uses `RoundedCornerShape(28.dp)` (`BihuaApp.kt:2991`); inner tabs use `18.dp` (`3005`). The inner corners are now rounded, but with 6 dp horizontal / 3 dp vertical padding they are not concentric (28 − 6 ≈ 22 dp). | Set the inner radius to the outer radius minus the inner inset (22 dp; re-check visually at 1× and 1.5×), or reduce the outer radius. | P2 |
| U5 | "Scrollable content gets cut off before reaching the bottom navigation" — make the bar float and use the full screen. | **Fixed** | The phone shell measures the bar's outer top with `onGloballyPositioned` and applies that measured height as the content inset (`BihuaApp.kt:2119-2136`, `2286-2291`); a fade sits under the floating bar (`2268-2278`). Regression: `nav-gap` at 1× and 1.5× (`qa/scenarios.py:2757`, `docs/test-matrix.md:109`). | Keep the measured inset; never restore a fixed `72.dp` inset. | P2 |
| U6 | "Large header and bottom navigation leave very little space" on Characters. | **Partially fixed** | The Android header is now a compact title + search + filter row rather than a hero (`CharactersScreen.kt:746-884`), and level groups collapse (`923-970`). iOS uses a native non-large title (`iosApp/Bihua/RootTabs.swift:132-133`) plus a compact search/filter block (`CharactersOverviewScreen.kt:122-217`). The bottom bar still stays visible while scrolling. | Keep the grouped collapse. If more room is still needed, collapse the search/filter block on scroll rather than hiding navigation. | P2 |
| U7 | "Hide the bottom navigation while scrolling." | **Won't fix** | Deliberate navigation contract: the floating bar is the primary route switcher and is tested by `nav-gap`; hiding it would make tabs undiscoverable and can trap users in a long grid. The original cutoff problem is fixed by U5. | Do not hide the bar. If scroll-room complaints continue, collapse the Characters header (U6) first. | P2 |
| U8 | "Show the character's meaning and two example sentences … after each practice." | **Partially fixed** | Review reveal shows character, reading, and meaning (`LearnScreen.kt:2356-2366`); the sticky grade bar repeats reading · meaning (`3496-3501`). The meaning review adds up to two real example words (`2659-2725`). Free Practice's result dialog shows recognition and stroke coaching but no meaning or examples (`PracticeScreen.kt:429-487`); the header behind it shows meaning only (`543-555`). | Add the meaning and one or two example words to the Practice result sheet and to the writing grade bar, not only to the meaning task. Keep them behind a compact "More" row so the grade bar stays short. | P1 |
| U9 | "The Characters grid does not clearly show which characters the user has already completed" — add a checkmark or distinct style. | **Partially fixed** | Android tiles always show a status dot plus the status text ("Known", "Review", etc.) (`CharactersScreen.kt:1066-1074`; colours at `HomeScreen.kt:1531-1537`). There is no checkmark and the label is small. | Add a simple check badge for `KNOWN` on Android tiles, or a distinct filled tile treatment; keep the status colour semantic. | P1 |
| U10 | Same completed-character finding on the new iOS collapsible-header grid. | **Still open** | iOS `CharacterCard` only renders the status dot when `showLevel = true` (`CharactersOverviewScreen.kt:471-486`). Inside a level group the grid passes `showLevel = false` (`275-283`), so completed characters show no status mark at all. | Render a check or status dot for `KNOWN` even when the level label is hidden; add a screenshot/UI assertion for a known character inside a collapsed/expanded level group. | P1 |
| U11 | "Add optional login and cloud sync" to restore progress across devices. | **Won't fix** | Out of scope by product decision. Android has user-initiated ZIP export/import and same-Wi-Fi TLS sync; iOS deliberately has no sync (`docs/ios-parity-todo.md:4-5`, `87`). Cloud backup is listed as disabled in the manifest and policy. | Do not add accounts or a developer server for 1.1.2/1.0. Keep onboarding and Settings focused on export/import; document device migration in the iOS onboarding page already planned. | P2 |
| U12 | "Automatically validate writing when about 90% of strokes are complete" and advance. | **Won't fix** | Self-grading is a core contract: recognition and guide checks are evidence, never the grade (AGENTS.md, "The handwriting check is a hint"; `docs/method.html:189` for the analogous meaning rule). The current flow requires Check & grade and shows "How did that feel?" (`LearnScreen.kt:2369`). Auto-advance would also conflict with the existing "only the first grade is scheduled" rule and would punish legitimate stroke variants. | Keep manual Check and self-grade on both platforms. A future optional "auto-open the grade bar at 90%" could be considered, but it must never choose a grade or advance. | P2 |
| U13 | "Terms & Conditions page is missing" — add it and make both links easy to find in About. | **Partially fixed** | `docs/terms.html` exists, is effective 27 Nov 2026, covers Android 1.1.2 and iOS 1.0, and returns HTTP 200 at `https://shadowsx3.github.io/bihua/terms.html`. It is linked from the site (`docs/index.html:730`) but the Android About section only links Privacy (`SettingsScreen.kt:3268-3275`), and the shared/iOS About also only exposes Privacy. | Add a "Terms of service" TextButton beside "Privacy policy" in Android Settings → About and the iOS About screen, pointing at the same URL. Keep the source and hosted page in sync. | P1 |

## Accessibility findings

| ID | Report finding | Current status | Evidence | Concrete action | Priority |
| --- | --- | --- | --- | --- | --- |
| A1 | "Add `android:contentDescription` to icons, buttons, and images so TalkBack can announce them." | **Partially fixed** | The shell, tabs, tiles, and major Home controls have explicit semantics (`BihuaApp.kt:2868-2876`, `2952-2960`, `3009-3017`; `CharactersScreen.kt:1043-1050`). `accessibility` checks unlabeled clickable nodes on Home, Characters, Progress, Practice, and Settings (`qa/scenarios.py:3364-3374`). The full-screen sweep is still listed as open (`docs/test-matrix.md:256`). | Extend the a11y journey to every Settings subpage, character detail, dialogs, Compare, Paper, report composer, and spell screens; fix any unlabeled node it finds. | P1 |
| A2 | Touch targets must be at least 48 dp; margins do not enlarge the hit area. | **Still open** | The compact script chips are `Surface(onClick)` with only 8 dp horizontal / 6 dp vertical padding (`BihuaApp.kt:2879-2883`), roughly 32 dp tall and with no minimum interactive size. iOS 44 × 44 pt targets are still an unchecked item (`docs/ios-design-guidelines.md:51`). | Give the mode chips `defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)` (or use a Material chip/button that enforces it), and audit custom `Surface`/icon rows against 44 pt on iOS. | P1 |
| A3 | "Always test with TalkBack enabled"; Accessibility report. | **Still open** | Android has an `accessibility` journey but only for five top-level tabs; the matrix explicitly leaves a full TalkBack sweep on all screens and both fold postures open (`docs/test-matrix.md:248`, `256`). VoiceOver order and focus traps are also unchecked (`docs/ios-design-guidelines.md:91-99`). | Run one recorded TalkBack pass at 1× and 2× and one VoiceOver pass on iPhone/iPad; fix focus order and duplicate announcements, then mark the matrix rows done. | P2 |
| A4 | Support large text / dynamic type without clipping. | **Partially fixed** | Android tests 1.3×+ text and has large-text layout fixes (`docs/test-matrix.md:248`, "Fixed in this pass" entries). iOS maps every `UIContentSizeCategory` through `IosDynamicType` (`composeApp/src/iosMain/kotlin/com/bassmd/bihua/DynamicType.kt:39`; wired at `MainViewController.kt:29`), but only Home has been verified at Accessibility Large; review, Settings, and detail still need re-checking (`docs/ios-design-guidelines.md:43-46`). | Re-run Home, review, Settings, and character detail at AX3/AX5 on iPhone and iPad; add a screenshot row to the iOS UI suite. | P1 |

## Security and compliance findings

| ID | Report finding | Current status | Evidence | Concrete action | Priority |
| --- | --- | --- | --- | --- | --- |
| S1 | Show a clear explanation before requesting notification permission. | **Partially fixed** | Reminders are off by default; the Settings card explains the local nudge and that nothing goes to a server (`SettingsScreen.kt:1458-1486`; Android equivalent `2029-2072`). The system prompt is requested only after the learner enables the switch. There is no separate pre-permission dialog. | Add a small one-time rationale sheet before the first system prompt (why, what is sent, how to turn it off), or document the Settings explanation as the rationale if Play accepts it. Do not ask on launch. | P2 |
| S2 | "Undeclared Personal Information Collection" — Data safety is high priority. | **Partially fixed** | The repository now has the correct answer sheet: Data safety **Yes** with Device/other IDs, Diagnostics, and App activity → Other actions, collected/not shared, for Analytics (`store/PLAY-CONSOLE-POLICY.md:19-55`). The same file warns: "If the current form says No data collected, it is wrong" (`54-55`). Play Console itself was not available to this review. | **P0:** open Play Console → App content → Data safety and confirm those three types are declared; do not leave "No data collected". Re-check whenever ML Kit or the SDK list changes. | P0 |
| S3 | Remove debug logs and sensitive values from release builds. | **Fixed** | The sensitive paths are debug-gated: ink candidates (`InkRecognition.kt:260-279`) and the sync pairing code/port (`Sync.kt:72-74`) only log under `BuildConfig.DEBUG`. One non-sensitive leftover writes a report file path unconditionally (`DashboardScreen.kt:138`). | Guard the `ProgressReport` path log with `BuildConfig.DEBUG` when convenient; it contains no user content. | P2 |
| S4 | `android:allowBackup="true"` lets app data be copied with adb. | **Fixed** | `android:allowBackup="false"`, `android:fullBackupContent="false"`, and `dataExtractionRules` exclude every domain for both cloud backup and device transfer (`AndroidManifest.xml:8-12`; `res/xml/data_extraction_rules.xml`). The intentional transfer paths are the learner-started ZIP export and local Wi-Fi sync, not OS backup. | Keep the exclusion rules. Do not "fix" this by re-enabling OS backup; the app's own export/import is the supported path. | P2 |
| S5 | Add password-protected backup exports. | **Won't fix** for launch | Backups are user-initiated files through the system picker; there is no server. The privacy page already tells learners to protect exported backups (`docs/privacy.html:155`). Password encryption adds key-recovery and support burden without protecting a server-side store that does not exist. | Keep the plain ZIP and the existing warning. Revisit only if backups become cloud-hosted or shared. | P2 |

## ASO and store findings

| ID | Report finding | Current status | Evidence | Concrete action | Priority |
| --- | --- | --- | --- | --- | --- |
| O1 | The listing copy is stale / the reviewed short description does not match the app. | **Still open** | The repo has two different short descriptions: `store/listing.md:9` ("Write Chinese, Japanese, Korean characters. Print sheets, offline, no account." — 78 chars, within Play's 80-char limit) and `store/short-description.txt:1` (130 chars, over the limit and different). The report quotes a third version: "Practise Chinese, Japanese and Korean handwriting with stroke feedback." | Pick `store/listing.md` as the source of truth, replace or delete the 130-char file, and paste the 78-char version into Play Console. Verify the live listing matches the repo after the next upload. | P1 |
| O2 | Claim: "sync two devices using your own Wi-Fi." | **Fixed** (accurate for Android) | Android has local TLS sync (`composeApp/src/androidMain/kotlin/com/bassmd/bihua/sync/Sync.kt`); iOS deliberately does not (`docs/ios-parity-todo.md:4-5`). The Play listing is Android-only. | Keep it out of the iOS listing; the iOS draft already says sync is absent (`store/ios-listing.md:101-103`). | P2 |
| O3 | Claim: foldable layouts. | **Fixed** (accurate for Android) | Fold state and BOOK/TABLETOP handling live in `ui/FoldState.kt` and the shell; fold screenshots are part of the upload set (`store/PLAY-UPLOAD.md`). Tabletop posture is detected but not fully used (`docs/test-matrix.md:253`). | Keep the claim on Android. Do not add it to iOS. | P2 |
| O4 | Claim: open source under the MIT licence. | **Fixed** (accurate) | `LICENSE` is MIT; source is public; About links Source code. | No change. | P2 |
| O5 | Claim: 1,387 spells across 10 chapters. | **Fixed** (accurate) | `composeApp/src/androidMain/assets/spellbook.csv` has 1,388 lines including the header, i.e. 1,387 spells; the count is repeated in `docs/test-matrix.md:126` and `README.md:120`. | No change; re-count if the CSV changes. | P2 |
| O6 | Claim: printable PDF worksheets. | **Fixed** (accurate) | `worksheet/WorksheetPdf.kt` and the worksheet screens exist; the progress report PDF also exists. | No change. | P2 |
| O7 | Claim: ML Kit Digital Ink. | **Fixed** (accurate, and disclosed) | The dependency is real (`ai/InkRecognition.kt`) and the privacy/Data safety copy discloses ML Kit diagnostics (`store/PLAY-CONSOLE-POLICY.md:29-35`, `docs/privacy.html`). | Keep the claim; make sure the Data safety form (S2) matches it. | P2 |
| O8 | Claim: local SQLite database. | **Fixed** (accurate for Android) | Content/progress use SQLite on Android (`bihua_content.db`, `ProgressStore`). iOS uses JSON in Application Support, so this sentence must not be reused in the iOS listing. | Keep it in the Play copy; the iOS listing already avoids it. | P2 |
| O9 | Play Console tags: Language education, Education, Study guide, Dictionary, Pronunciation. | **Fixed** (accepted; verify in console) | The same five tags are recorded in `store/listing.md:59-61`. | Confirm the five tags are saved in Play Console → Manage tags; drop any tag Play no longer offers. | P2 |

## Other findings

| ID | Report finding | Current status | Evidence | Concrete action | Priority |
| --- | --- | --- | --- | --- | --- |
| X1 | Crash/stress testing: repeated taps, background/resume. | **Fixed** (no defect found) | The report itself records "No Issue" for rapid taps, rapid transitions, background, and resume. The current build has local crash capture and no crash SDK (`diagnostics/CrashHandler.kt`). | Keep the existing smoke and monkey runs in the release gate. | P2 |
| X2 | Privacy policy missing or hard to find. | **Fixed** | Privacy is linked from About (`SettingsScreen.kt:3268-3275`) and returns HTTP 200 at `https://shadowsx3.github.io/bihua/privacy.html`. | No change; keep it in step with Data safety and ML Kit. | P2 |
| X3 | Make reset behavior clear. | **Fixed** | "Start over" explains exactly what is deleted and what is kept, and asks for confirmation (`composeApp/src/androidMain/kotlin/com/bassmd/bihua/settings/SettingsScreen.kt:2843-2863`, `3395-3398`; iOS/shared equivalent `composeApp/src/commonMain/kotlin/com/bassmd/bihua/ui/SettingsScreen.kt:561-581`). | No change. | P2 |

## Findings that are obsolete because the report is from an older build

These should not be carried forward as open defects:

1. **`android:allowBackup="true"`.** The current manifest sets it to `false`, disables full backup content, and excludes every data domain from both cloud backup and device transfer (`AndroidManifest.xml:10-12`, `res/xml/data_extraction_rules.xml`).
2. **Terms & Conditions missing.** `docs/terms.html` now exists, is effective 27 November 2026, covers Android 1.1.2 and iOS 1.0, and is live at the canonical URL. Only the in-app About link remains (U13).
3. **Bottom navigation cuts off content / is not floating.** The bar floats, the content inset is measured from the real bar height, and `nav-gap` guards it at 1× and 1.5× (U5).
4. **Chinese-only top bar.** The wide layout is fully English; content descriptions are English everywhere. Only the sub-620 dp compact chips remain glyph-only (U3).
5. **Missing content descriptions / unlabeled Home controls.** The shell, tabs, tiles, and major Home controls now have explicit semantics; the old blanket "item label missing" finding is no longer accurate (A1), though the full sweep is still open (A3).
6. **Sensitive debug logging.** Ink candidates and the sync pairing code are now `BuildConfig.DEBUG`-only (S3).
7. **"1,387 spells", "sync", "foldables", "SQLite", "MIT", "PDF", "ML Kit" as overclaims.** On the current Android build these are implemented features, not aspirational copy. The only genuine ASO issue left is the stale/over-limit short description and the live listing matching the repo (O1). On iOS, sync, widgets, and foldables are correctly absent from the draft listing.

## Top 10 still-open fixes, in priority order

1. **P0 — Correct Play Data safety.** Declare ML Kit's Device/other IDs, Diagnostics, and App activity/other actions as collected, not shared, for Analytics; remove any "No data collected" answer (`store/PLAY-CONSOLE-POLICY.md:19-55`).
2. **P1 — Make the live listing match the repo.** Use the 78-character short description from `store/listing.md:9`; retire the 130-character `store/short-description.txt`; re-check the live Play copy after upload (O1).
3. **P1 — Link Terms from About.** Add it beside Privacy on Android and iOS (U13).
4. **P1 — Give compact phones a visible English script label** instead of only `简 / 繁 / 日 / 韓` (U3).
5. **P1 — Show meaning plus one or two examples after Practice and writing checks**, not only in the meaning review (U8).
6. **P1 — Mark completed characters in the iOS grouped grid** and add a clearer completed badge on Android tiles (U9, U10).
7. **P1 — Enforce 48 dp Android / 44 pt iOS touch targets**, starting with the compact script chips (A2).
8. **P1 — Finish the large-text and screen-reader pass** on review, Settings, detail, dialogs, and both platforms (A1, A3, A4).
9. **P2 — Audit button labels at 1× and 1.5×** and fix any remaining two-line pill/button labels (U1).
10. **P2 — Polish the shell geometry:** concentric 22 dp inner nav radius and a collapsible Characters search/filter header if more grid room is still needed (U4, U6).

## Deliberately not implementing

- **Account login and cloud sync.** The product is offline-first and serverless. Progress transfer is a user-owned ZIP export/import plus same-Wi-Fi sync on Android; iOS is explicitly out of scope. Adding accounts would introduce a data controller, deletion obligations, and a backend the app does not need.
- **Automatic writing validation at ~90% strokes.** This conflicts with the self-grading contract and the principle that recognition is evidence, not a verdict. It would also auto-advance on a wrong but plausible stroke count. Keep Check & grade manual.
- **Hiding the bottom navigation while scrolling.** This trades a fixed cutoff bug for discoverability and back-navigation problems. The measured floating inset already solves the usable-area complaint.
- **Password-protected backups for this release.** There is no server-side store; the export is a local file the learner controls, and the privacy page already says to protect it. Key recovery and support cost outweigh the benefit until backups become shareable or hosted.
- **Removing the extra Home cards to make a single-button screen.** The study-desk layout is an intentional identity and the primary action is already unambiguous. Simplify only if first-run testing shows a real failure, not because the screen is rich.

## Release recommendation

**Android 1.1.2: conditional go.** The report's crash and stress findings are clean, the floating-bar/inset regression is fixed and guarded, and the security findings around backup and logging are closed. Do not promote until the P0 Data safety answer is corrected and the two P1 store/About items (live listing and Terms link) are done. The remaining P1 usability and accessibility items are polish; they do not justify holding the binary, but they should be scheduled before the next feature release.

**iOS 1.0: not signed off by this report.** The report tested Android. The iOS port still has its own open parity and accessibility checklist (`docs/ios-parity-todo.md`, `docs/ios-design-guidelines.md`), including the completed-character grid gap in U10 and the 44 pt/VoiceOver checks. Do not use this Android report as evidence that iOS is ready.

No app code, tests, build files, or `docs/ios-parity-todo.md` were changed for this response.
