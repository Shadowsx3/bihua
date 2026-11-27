# iOS UI test run — findings

Status: **interrupted on request**. The suite was stopped partway through the
iPhone baseline. No app or test code was changed, so this records exactly what
ran, what it proved, and what is still unknown.

## Build and targets

- Commit under test: `511a2dc` (`fix(ios): strengthen the empty known-dot ring`)
  on branch `feat/ios-qa`, worktree `/tmp/bihua-ios-qa`.
- Build command: `xcodebuild build-for-testing -project iosApp/Bihua.xcodeproj
  -scheme Bihua -destination "id=D24CCEA9-1F9A-4CDB-84B6-F2E334D3A436"
  -derivedDataPath iosApp/DerivedData CODE_SIGNING_ALLOWED=NO`.
  Result: `** TEST BUILD SUCCEEDED **`.
- iPhone destination: iPhone 17 Pro simulator, iOS 26.5,
  `D24CCEA9-1F9A-4CDB-84B6-F2E334D3A436` (already booted before this run).
- iPad destination: iPad Pro 13-inch (M5), iOS 26.5,
  `145CA6E1-0ED8-4180-9BEA-B2F81177F89C` — **not exercised**. The run was
  stopped before the iPad pass began.
- Runner: a one-test-per-`xcodebuild` loop (same shape as
  `scripts/ios-ui-tests.sh`, with per-test logs). Each test was launched with a
  fresh runner process.

## Counts

| Device | Total | Passed | Failed | Skipped | Not run |
|---|---|---|---|---|---|
| iPhone 17 Pro (26.5) | 56 | 46 | 0 | 0 | 10 |
| iPad Pro 13-inch (M5) (26.5) | 56 | 0 | 0 | 0 | 56 |

No test failed and no test was skipped in the portion that ran. The ten
not-run tests are listed below; they were never executed, so they are unknown,
not green.

### iPhone tests that ran and passed (46, in run order)

`testFirstRunOnboardingReachesHome`,
`testFirstRunOnboardingBackupPageExplainsManualRestore`,
`testFirstRunOnboardingTourCtaStartsTheDeskTour`,
`testHomeStartsAReviewAndGradesIt`,
`testTabsAndSettingsPersistACourseChoice`,
`testCharactersPushADetailAndReturn`,
`testKnownCharacterKeepsACompletedMarkInTheGroupedGrid`,
`testCharactersSearchFiltersTheGrid`,
`testPetChoicePersistsAcrossLaunch`,
`testLandscapeKeepsTheHomeActionVisible`,
`testSwipeBackFromReview`,
`testSwipeBackFromCharacterDetail`,
`testWordOfTheDayOpensWordPractice`,
`testWordPracticeKeepsAUsableCanvasInLandscape`,
`testWordPracticeCheckOpensADialogWithoutMovingTheCanvas`,
`testSettingsRowsClearTheFloatingTabBar`,
`testSettingsRowsClearTheFloatingTabBarInLight`,
`testProgressTitleAndCardsClearTheFloatingTabBar`,
`testCharacterDetailBottomClearsTheFloatingTabBar`,
`testQuestHidesTabChromeAndRestoresIt`,
`testReviewKeepsFullBleedChrome`,
`testReviewHidesTabChromeAndRestoresIt`,
`testDictionarySearchesTheOfflineWords`,
`testDictionarySearchOpensWordPractice`,
`testSpellQuestOpensTheRoad`,
`testSpellQuestLeaveReturnsHome`,
`testCharacterDetailOffersTheFullActions`,
`testCharacterDetailActionsClearTheTabBar`,
`testCharacterPracticeActionOpensPractice`,
`testCharacterSheetActionOpensPaperCheck`,
`testSpellQuestGrimoireOpens`,
`testSpellQuestFillsTheScreenAndDocksTheCard`,
`testGiftFinishesDrawingItsGuide`,
`testCompareAddsASecondCharacterAndWritesBoth`,
`testCharacterFamilyOpensCompare`,
`testStrokeOrderGuidePlays`,
`testStartOverClearsProgress`,
`testStudyToolsSheetOpensRealActions`,
`testStudyListCanBeCreatedAndFilled`,
`testPracticeCanvasAcceptsAStroke`,
`testPracticeCheckShowsMeaningAndARealExample`,
`testPracticeSheetOpensTheShareSheet`,
`testProgressPdfOpensTheShareSheet`,
`testBackupExportOpensTheShareSheet`,
`testBackupImportOpensTheFilePicker`,
`testAboutOpensTermsAndKeepsPrivacy`.

### Not run (10)

`testSettingsShowsThePracticeControls` (was starting when the run was stopped),
`testSettingsSearchFindsTheBackupControls`,
`testPracticeTabOpensTheWritingPad`,
`testDarkModeKeepsTheNativeChromeReadable`,
`testGuidedTourWalksEveryIosStopAndStaysDismissed`,
`testKnownListImportPreviewsAndMarksCharacters`,
`testCharacterCopyPutsTextOnTheClipboard`,
`testAboutOpensAcknowledgementsAndReadsABundledLicence`,
`testMnemonicStudioCreatesAPageAndAPalaceAnchor`,
`testHandwritingCheckReadsADeviceStroke` (simulator build; expected to
`XCTSkip`).

## Baseline failures re-checked on 26.5

- **Swipe-back:** both `testSwipeBackFromReview` and
  `testSwipeBackFromCharacterDetail` **pass** on iOS 26.5. The iOS 27.2
  baseline failure is therefore version-specific, not reproduced here.
- **Character detail “Example words”:** the two tests that exercise it and ran
  here pass: `testCharactersPushADetailAndReturn` and
  `testSwipeBackFromCharacterDetail`. The third,
  `testCharacterCopyPutsTextOnTheClipboard`, did not run. On 26.5 the detail
  page composes the section (and it has real content for 爱), so no test change
  is warranted for that assertion at this point.

## Triage

No failures were observed, so there is no real-app bug, stale selector, or
environment failure to classify from this run.

Two risks were identified from source review but **not confirmed by a run**:

1. **iPad tab-bar assumptions (likely environment/selector issue, untested).**
   `testSettingsRowsClearTheFloatingTabBar`,
   `testSettingsRowsClearTheFloatingTabBarInLight`, and
   `testProgressTitleAndCardsClearTheFloatingTabBar` read
   `app.tabBars.firstMatch` and require content to end above
   `bar.frame.minY`. On iPadOS 26 the tab bar is drawn at the top
   (`RootTabs.swift` only adds bottom clearance when
   `barFrame.minY > bounds.midY`), so these geometry assertions are expected to
   need a device-aware tab-chrome helper rather than a phone-only bottom-bar
   frame. This must be measured on the iPad before changing anything.
2. **iOS 27.x behaviour (known baseline).** Swipe-back and the character
   detail “Example words” assertions are still unverified on 27.x; the task's
   baseline note still stands there.

## Harness observation

`scripts/ios-ui-tests.sh` redirects every test to the same
`/tmp/bihua-ui-test.log`, so each result overwrites the previous failure log.
The ad-hoc loop used for this run kept per-test logs instead. A durable
improvement would be to write each log under `.qa/ui-tests/<device>/` and keep
the summary. This was not changed because the run was stopped.

## Evidence

All under `.qa/ios-qa/` (git-ignored):

- `iphone-baseline-summary.txt` — full stdout of the iPhone run, with the
  `ok` line per test.
- `all-uitests.txt` — the 56 test names discovered in
  `iosApp/BihuaUITests/BihuaUITests.swift`.
- `iphone-baseline/testSettingsShowsThePracticeControls.log` — empty in-flight
  log for the test that was interrupted.
- Build products: `iosApp/DerivedData/Build/Products/Debug-iphonesimulator/`
  (git-ignored).

## What changed

Nothing in app or test code. The worktree was clean at `511a2dc`; this document
is the only addition, so there is no failing build and no unverified “fix” to
carry forward.

## What remains

1. Finish the iPhone run (10 tests) and run the full suite on iPad.
2. Run the iPad pass and measure the three tab-bar-clearance tests; update them
   with a device-aware tab-chrome helper if they fail for the expected layout
   reason.
3. Re-check swipe-back and “Example words” on iOS 27.x if that runtime is still
   in scope.
4. Optionally persist per-test logs in `scripts/ios-ui-tests.sh`.
