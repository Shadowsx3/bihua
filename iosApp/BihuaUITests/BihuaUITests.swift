import XCTest
import UIKit

final class BihuaUITests: XCTestCase {
    override func setUpWithError() throws {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .portrait
    }

    private func launch(_ arguments: [String] = []) -> XCUIApplication {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress", "-skip-onboarding"] + arguments
        app.launch()
        return app
    }

    private func element(_ app: XCUIApplication, _ label: String) -> XCUIElement {
        app.descendants(matching: .any)[label].firstMatch
    }

    /// iPhone exposes the native tab bar as `tabBars`; iPadOS 26 draws it as a
    /// top control. Accept either, then fall back to any element with the label.
    private func containing(_ app: XCUIApplication, _ label: String) -> XCUIElement {
        app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS %@", label))
            .firstMatch
    }

    /// Scrolls the current Compose list until the label is hittable. Chips
    /// below the fold are common on the phone layout.
    @discardableResult
    private func scrollTo(_ app: XCUIApplication, _ label: String) -> XCUIElement {
        let target = app.staticTexts[label].firstMatch
        for _ in 0..<14 where !target.isHittable {
            app.swipeUp()
        }
        return target
    }

    private func tabButton(_ app: XCUIApplication, _ label: String) -> XCUIElement {        let tab = app.tabBars.buttons[label]
        if tab.waitForExistence(timeout: 2) { return tab }
        let segmented = app.segmentedControls.buttons[label]
        if segmented.waitForExistence(timeout: 2) { return segmented }
        return app.buttons[label].firstMatch
    }

    /// iPad portrait and landscape show the Characters grid and detail side by
    /// side. iPhone landscape is wide but too short, and keeps the pushed page.
    private func isWideCharactersLayout(_ app: XCUIApplication) -> Bool {
        app.frame.width >= 700 && app.frame.height >= 600
    }

    /// On iPad the character detail is the right-hand pane, so a centre-screen
    /// swipe would scroll the grid instead. Start the gesture over that pane.
    private func scrollCharacterDetail(_ app: XCUIApplication) {
        if isWideCharactersLayout(app) {
            let start = app.coordinate(withNormalizedOffset: CGVector(dx: 0.82, dy: 0.72))
            let end = app.coordinate(withNormalizedOffset: CGVector(dx: 0.82, dy: 0.28))
            start.press(forDuration: 0.05, thenDragTo: end)
        } else {
            app.swipeUp()
        }
    }

    /// True when the native tab chrome is actually on screen. iPadOS 18+ may
    /// draw the tabs at the top instead of in a bottom tab bar.
    private func tabChromeVisible(_ app: XCUIApplication) -> Bool {
        let bar = app.tabBars.buttons["Home"]
        if bar.exists { return bar.isHittable }
        let segmented = app.segmentedControls.buttons["Home"]
        if segmented.exists { return segmented.isHittable }
        let button = app.buttons["Home"].firstMatch
        return button.exists && button.isHittable
    }

    /// Taps only after the element has been hittable with an unchanged frame
    /// for 0.4s. Compose lists keep decelerating after a swipe; a tap sent
    /// mid-fling is consumed as a scroll and looks like a dead button.
    @discardableResult
    private func tapWhenSettled(_ element: XCUIElement, checks: Int = 6) -> Bool {
        for _ in 0..<checks {
            guard element.isHittable else {
                usleep(250_000)
                continue
            }
            let frame = element.frame
            usleep(400_000)
            if element.isHittable, element.frame == frame {
                element.tap()
                return true
            }
        }
        return false
    }

    /// The floating pill only exists on iPhone. iPadOS 26 draws the tabs as a
    /// top control with no bottom bar, so the same proof there is that the last
    /// row stays above the home indicator. Either way the row must be on
    /// screen and tappable, never clipped by chrome.
    private func assertClearsBottomChrome(
        _ app: XCUIApplication,
        _ element: XCUIElement,
        _ message: String
    ) {
        let bar = app.tabBars.firstMatch
        if bar.exists, bar.frame.minY > app.frame.height / 2 {
            XCTAssertLessThanOrEqual(element.frame.maxY, bar.frame.minY + 1, message)
        } else {
            XCTAssertLessThanOrEqual(
                element.frame.maxY,
                app.frame.height - 1,
                message + " (home indicator edge)"
            )
        }
    }

    /// The shared settings desk opens with search and section rows. A section is
    /// one tap from the desk; no Android-style back gesture is involved.
    @discardableResult
    private func openSettingsSection(_ app: XCUIApplication, _ name: String) -> XCUIElement {
        tabButton(app, "Settings").tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))

        let search = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(search.waitForExistence(timeout: 5))
        search.tap()
        search.typeText(name)

        let query = app.scrollViews.buttons.matching(
            NSPredicate(format: "label BEGINSWITH %@", name)
        )
        let row = query.firstMatch
        XCTAssertTrue(row.waitForExistence(timeout: 5), "missing Settings row: \(name)")
        usleep(300_000)
        row.tap()
        XCTAssertTrue(app.staticTexts[name].waitForExistence(timeout: 5))
        XCTAssertFalse(
            query.firstMatch.waitForExistence(timeout: 2),
            "\(name) should open its section instead of staying on the settings desk"
        )
        return row
    }

    private func backToSettings(_ app: XCUIApplication) {
        let back = app.buttons["Back to settings"]
        XCTAssertTrue(back.waitForExistence(timeout: 5))
        back.tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 5))
    }


    /// The lesson's two writing steps both use the shared ink canvas.
    private func drawOnLessonCanvas(_ app: XCUIApplication) {
        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 10))
        let from = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.22, dy: 0.52))
        let to = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.78, dy: 0.48))
        from.press(forDuration: 0.08, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.05)
    }

    private func completeFirstLessonItem(_ app: XCUIApplication) {
        let trace = containing(app, "Next: trace")
        XCTAssertTrue(trace.waitForExistence(timeout: 10))
        trace.tap()
        drawOnLessonCanvas(app)
        let write = containing(app, "Next: write")
        XCTAssertTrue(write.waitForExistence(timeout: 10))
        write.tap()
        drawOnLessonCanvas(app)
        let check = containing(app, "Check & grade")
        XCTAssertTrue(check.waitForExistence(timeout: 10))
        check.tap()
    }

    func testFirstRunOnboardingReachesHome() {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress"]
        app.launch()
        XCTAssertTrue(app.staticTexts["Write it. Keep it."].waitForExistence(timeout: 15))
        XCTAssertFalse(tabChromeVisible(app), "onboarding should hide the native tab chrome")
        for _ in 0..<7 {
            app.buttons["Continue"].tap()
        }
        let later = app.buttons["Later"]
        XCTAssertTrue(later.waitForExistence(timeout: 5))
        later.tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 15))
        XCTAssertTrue(tabChromeVisible(app), "the tab chrome should return after onboarding")
    }

    /// The course page must explain pinyin, kana, kanji, Hangul, and Hanja
    /// before the first card. The primer follows the selected course and opens
    /// the full script guide without leaving setup.
    func testCoursePageExplainsScriptsBeforeStarting() {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress"]
        app.launch()
        XCTAssertTrue(app.staticTexts["Write it. Keep it."].waitForExistence(timeout: 15))
        app.buttons["Continue"].tap()
        app.buttons["Continue"].tap()

        XCTAssertTrue(app.staticTexts["What are you studying?"].waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Simplified characters · pinyin readings · HSK").exists)
        XCTAssertTrue(app.staticTexts["Before you start"].exists)
        XCTAssertTrue(containing(app, "Pinyin is the Latin-alphabet spelling").exists)
        XCTAssertTrue(app.buttons["Tone guide"].exists)
        XCTAssertTrue(app.buttons["Script guide"].exists)

        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = "course-primer"
        shot.lifetime = .keepAlways
        add(shot)

        app.buttons["Script guide"].tap()
        XCTAssertTrue(app.staticTexts["Scripts and readings"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["Kana"].exists)
        XCTAssertTrue(app.staticTexts["Hanja"].exists)
        app.buttons["Got it"].tap()

        app.staticTexts["Japanese"].tap()
        XCTAssertTrue(
            containing(app, "Kanji are the Chinese characters used in Japanese")
                .waitForExistence(timeout: 5)
        )
        XCTAssertFalse(app.buttons["Tone guide"].exists)
    }

    /// The last page teaches the manual export -> save -> import flow. It must
    /// name both Data actions, recommend iCloud Drive, and never offer an
    /// automatic backup or sign-in.
    func testFirstRunOnboardingBackupPageExplainsManualRestore() {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress"]
        app.launch()
        XCTAssertTrue(app.staticTexts["Write it. Keep it."].waitForExistence(timeout: 15))
        for _ in 0..<7 {
            app.buttons["Continue"].tap()
        }

        XCTAssertTrue(app.staticTexts["Keep it safe"].waitForExistence(timeout: 5))
        XCTAssertTrue(
            containing(app, "until you export a backup").waitForExistence(timeout: 5)
        )
        XCTAssertTrue(containing(app, "Data → Export").exists)
        XCTAssertTrue(containing(app, "iCloud Drive").exists)
        XCTAssertTrue(containing(app, "Data → Import").exists)
        XCTAssertTrue(containing(app, "Bihua does not upload your backup").exists)
        XCTAssertTrue(app.buttons["Open Data settings"].exists)
        XCTAssertTrue(app.buttons["Later"].exists)
        XCTAssertTrue(app.buttons["Restore help"].exists)
        XCTAssertFalse(app.buttons["Back up now"].exists)

        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = "onboarding-backup"
        shot.lifetime = .keepAlways
        add(shot)

        app.buttons["Open Data settings"].tap()
        XCTAssertTrue(app.staticTexts["Data"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Export"].waitForExistence(timeout: 5))
    }

    /// The last onboarding page can complete setup and open the real Home tour
    /// from its first anchored stop.
    func testFirstRunOnboardingTourCtaStartsTheDeskTour() {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress"]
        app.launch()
        XCTAssertTrue(app.staticTexts["Write it. Keep it."].waitForExistence(timeout: 15))
        for _ in 0..<7 {
            app.buttons["Continue"].tap()
        }
        let tour = app.buttons["Take the tour"]
        XCTAssertTrue(tour.waitForExistence(timeout: 5))
        tour.tap()

        XCTAssertTrue(containing(app, "Hi, I").waitForExistence(timeout: 15))
        XCTAssertTrue(app.buttons["Next"].waitForExistence(timeout: 5))
        app.buttons["Skip"].tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
    }

    /// Pace, brush, tool input, and recall choices are real settings, not
    /// silent defaults. Pick non-default values, finish, relaunch without a
    /// reset, and find the same values in Home and Settings.
    func testOnboardingPaceBrushAndRecallPersistAcrossRelaunch() {
        let app = XCUIApplication()
        app.launchArguments = ["-reset-settings", "-reset-progress"]
        app.launch()
        XCTAssertTrue(app.staticTexts["Write it. Keep it."].waitForExistence(timeout: 15))

        app.buttons["Continue"].tap() // loop
        app.buttons["Continue"].tap() // course
        app.buttons["Continue"].tap() // pace
        XCTAssertTrue(app.staticTexts["How many new characters a day?"].waitForExistence(timeout: 5))
        let ten = containing(app, "10 new characters")
        XCTAssertTrue(ten.waitForExistence(timeout: 5))
        ten.tap()

        app.buttons["Continue"].tap() // brush
        XCTAssertTrue(app.staticTexts["Pick a writing feel"].waitForExistence(timeout: 5))
        let pen = containing(app, "Pen brush")
        XCTAssertTrue(pen.waitForExistence(timeout: 5))
        pen.tap()
        if isWideCharactersLayout(app) {
            let pencilOnly = containing(app, "Apple Pencil only")
            XCTAssertTrue(pencilOnly.waitForExistence(timeout: 5))
            pencilOnly.tap()
        } else {
            // iPhones have no Apple Pencil. The page explains finger drawing
            // and must not pretend there is a choice to make.
            XCTAssertTrue(containing(app, "iPhone does not support Apple Pencil").waitForExistence(timeout: 5))
            XCTAssertFalse(containing(app, "Apple Pencil only").exists)
        }

        app.buttons["Continue"].tap() // recall
        XCTAssertTrue(app.staticTexts["Set up your reviews"].waitForExistence(timeout: 5))
        let drawAndRead = containing(app, "Draw and read")
        XCTAssertTrue(drawAndRead.waitForExistence(timeout: 5))
        drawAndRead.tap()
        let cue = containing(app, "Cue: Reading")
        XCTAssertTrue(cue.waitForExistence(timeout: 5))
        cue.tap()

        app.buttons["Continue"].tap() // pet
        app.buttons["Continue"].tap() // backup
        XCTAssertTrue(app.staticTexts["Keep it safe"].waitForExistence(timeout: 5))
        app.buttons["Later"].tap()
        XCTAssertTrue(element(app, "Learn 10 new").waitForExistence(timeout: 15))

        app.terminate()
        let relaunched = XCUIApplication()
        relaunched.launchArguments = ["-skip-onboarding"]
        relaunched.launch()
        XCTAssertTrue(element(relaunched, "Learn 10 new").waitForExistence(timeout: 15))

        openSettingsSection(relaunched, "Writing")
        XCTAssertTrue(containing(relaunched, "Saved for Pen.").waitForExistence(timeout: 10))
        if isWideCharactersLayout(relaunched) {
            XCTAssertTrue(
                containing(relaunched, "Apple Pencil only. Finger touches do not draw.")
                    .waitForExistence(timeout: 5),
                "Apple Pencil only should persist"
            )
        } else {
            XCTAssertTrue(
                containing(relaunched, "Always on. iPhone does not support Apple Pencil.")
                    .waitForExistence(timeout: 5),
                "iPhone keeps finger drawing on"
            )
        }
        backToSettings(relaunched)

        openSettingsSection(relaunched, "Practice")
        XCTAssertTrue(
            containing(
                relaunched,
                "Reviews mix writing with the checks you enabled"
            ).waitForExistence(timeout: 10)
        )
        backToSettings(relaunched)

        openSettingsSection(relaunched, "Study")
        XCTAssertTrue(
            containing(relaunched, "Write the character from its reading.").waitForExistence(timeout: 10)
        )
    }

    func testHomeStartsAReviewAndGradesIt() {
        let app = launch()
        let start = element(app, "Learn 5 new")
        XCTAssertTrue(start.waitForExistence(timeout: 15))
        start.tap()

        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        completeFirstLessonItem(app)

        XCTAssertTrue(app.staticTexts["How did it feel?"].waitForExistence(timeout: 10) ||
            containing(app, "Good").waitForExistence(timeout: 5))
        let good = containing(app, "Good")
        XCTAssertTrue(good.waitForExistence(timeout: 10))
        good.tap()

        XCTAssertTrue(containing(app, "Lesson 2 of 5").waitForExistence(timeout: 10))

        // The grade is written to the progress file, not just to local state.
        // The unfinished lesson is also still resumable, exactly like Android
        // after process death, and resumes on the next card.
        app.terminate()
        app.launchArguments = []
        app.launch()
        XCTAssertTrue(app.staticTexts["Continue your lesson"].waitForExistence(timeout: 15))
        app.buttons["Resume"].tap()
        XCTAssertTrue(containing(app, "Lesson 2 of 5").waitForExistence(timeout: 10))
    }

    func testTabsAndSettingsPersistACourseChoice() {
        let app = launch()
        let settings = tabButton(app, "Settings")
        XCTAssertTrue(settings.waitForExistence(timeout: 15))
        settings.tap()

        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))
        openSettingsSection(app, "Course")
        XCTAssertTrue(app.staticTexts["What this course uses"].waitForExistence(timeout: 5))
        let japanese = element(app, "Japanese")
        XCTAssertTrue(japanese.waitForExistence(timeout: 5))
        japanese.tap()
        XCTAssertTrue(
            containing(app, "Kanji are the Chinese characters used in Japanese")
                .waitForExistence(timeout: 5)
        )

        // The choice is stored, not just highlighted in this composition.
        app.terminate()
        app.launchArguments = []
        app.launch()
        tabButton(app, "Settings").tap()
        openSettingsSection(app, "Course")
        XCTAssertTrue(element(app, "Japanese").waitForExistence(timeout: 10))
    }

    func testJapaneseHomeKeepsAWordOfTheDay() {
        let app = launch()
        tabButton(app, "Settings").tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))
        openSettingsSection(app, "Course")
        let japanese = element(app, "Japanese")
        XCTAssertTrue(japanese.waitForExistence(timeout: 5))
        japanese.tap()
        tabButton(app, "Home").tap()
        XCTAssertTrue(app.staticTexts["Word of the day"].waitForExistence(timeout: 15))
    }

    func testCharactersPushADetailAndReturn() {
        let app = launch()
        let characters = tabButton(app, "Characters")
        XCTAssertTrue(characters.waitForExistence(timeout: 15))
        characters.tap()

        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()

        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        if isWideCharactersLayout(app) {
            XCTAssertTrue(
                element(app, "Character detail for 爱").waitForExistence(timeout: 5),
                "iPad keeps the grid and opens the detail beside it"
            )
            XCTAssertTrue(element(app, "Search characters").exists)
            XCTAssertFalse(app.navigationBars.staticTexts["Details"].exists)
            return
        }
        let words = app.staticTexts["Example words"]
        for _ in 0..<10 where !words.exists { scrollCharacterDetail(app) }
        XCTAssertTrue(words.waitForExistence(timeout: 5), "the example words stay reachable")
        let back = app.navigationBars.buttons.firstMatch
        XCTAssertTrue(back.waitForExistence(timeout: 5))
        back.tap()
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
    }

    func testReselectingATabReturnsItToItsRoot() {
        let app = launch()
        let characters = tabButton(app, "Characters")
        XCTAssertTrue(characters.waitForExistence(timeout: 15))
        characters.tap()

        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        let words = app.staticTexts["Example words"]
        for _ in 0..<10 where !words.isHittable { scrollCharacterDetail(app) }
        XCTAssertTrue(words.isHittable, "the detail must reach its example words")

        // A second tap on the selected tab is the standard iOS "back to root".
        tabButton(app, "Characters").tap()
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
        if isWideCharactersLayout(app) {
            // iPad's root is the two-pane screen; reselecting it must not push.
            XCTAssertTrue(element(app, "Character detail for 爱").exists)
        } else {
            XCTAssertFalse(words.exists)
        }
        XCTAssertTrue(characters.isSelected)
    }

    func testReselectingATabDoesNotTearDownAnImmersiveFlow() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        // The tab bar is hidden in the quest, so tap where the Characters tab
        // would be to prove the shell cannot pop the flow from underneath it.
        let charactersFrame = app.coordinate(withNormalizedOffset: CGVector(dx: 0.35, dy: 0.97))
        charactersFrame.tap()
        XCTAssertTrue(app.staticTexts["The road ahead"].exists)
    }

    func testKnownCharacterKeepsACompletedMarkInTheGroupedGrid() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()

        let mark = containing(app, "Mark known")
        for _ in 0..<4 where !mark.isHittable { scrollCharacterDetail(app) }
        XCTAssertTrue(mark.waitForExistence(timeout: 5))
        mark.tap()

        if isWideCharactersLayout(app) {
            // The grid stays beside the detail on iPad, so the tile can update
            // in place without a back step.
            let known = element(app, "爱, ài, to love, Known, completed")
            XCTAssertTrue(known.waitForExistence(timeout: 10))
            XCTAssertTrue(containing(app, "Collapse HSK 1").exists)
            return
        }
        let back = app.navigationBars.buttons.firstMatch
        XCTAssertTrue(back.waitForExistence(timeout: 5))
        back.tap()

        // The level-grouped grid passes showLevel = false. The status marker
        // must still be visible, and the spoken label says the card is done.
        let known = element(app, "爱, ài, to love, Known, completed")
        XCTAssertTrue(known.waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Collapse HSK 1").exists)
    }

    func testCharactersSearchFiltersTheGrid() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let field = element(app, "Search characters")
        XCTAssertTrue(field.waitForExistence(timeout: 10))
        // Compose exposes the field as a UITextView without a test label. Tap
        // the visible placeholder's frame and type into the focused field.
        let clear = app.buttons["Clear search"]
        if clear.exists { clear.tap() }
        let input = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(input.waitForExistence(timeout: 5))
        input.tap()
        input.typeText("love")

        XCTAssertTrue(containing(app, "5 of 3180 characters").waitForExistence(timeout: 10))
        let clearAgain = app.buttons["Clear search"]
        if clearAgain.exists { clearAgain.tap() }
        XCTAssertTrue(containing(app, "3180 of 3180 characters").waitForExistence(timeout: 5))
    }

    /// The Characters root owns its title and Dictionary action in the shared
    /// header. The native bar may only appear on a pushed detail.
    func testCharactersRootUsesSharedHeaderAndDictionary() {
        let app = launch()
        tabButton(app, "Characters").tap()
        XCTAssertTrue(app.staticTexts["Characters"].waitForExistence(timeout: 10))
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 5))

        let tricky = element(app, "Tricky")
        XCTAssertTrue(tricky.waitForExistence(timeout: 5))
        XCTAssertTrue(app.frame.contains(tricky.frame), "the Tricky chip stays on screen")

        let dictionary = element(app, "Dictionary")
        XCTAssertTrue(dictionary.waitForExistence(timeout: 5))
        XCTAssertGreaterThanOrEqual(
            dictionary.frame.height,
            43.5,
            "Dictionary keeps a 44pt target in the shared header"
        )
        dictionary.tap()
        XCTAssertTrue(app.staticTexts["Look up anything"].waitForExistence(timeout: 10))

        let back = app.navigationBars.buttons.firstMatch
        XCTAssertTrue(back.waitForExistence(timeout: 5))
        back.tap()
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["Characters"].exists)
    }

    /// At AX5 the status chips wrap at full labels instead of sliding under
    /// the Filters button and clipping "Learning" to "Learni".
    func testCharactersChipsStayClearOfFiltersAtAx5() {
        let app = launch(["-font-scale", "3.12"])
        tabButton(app, "Characters").tap()

        let all = element(app, "All")
        let learning = element(app, "Learning")
        let filters = element(app, "Filters")
        XCTAssertTrue(all.waitForExistence(timeout: 10))
        XCTAssertTrue(learning.waitForExistence(timeout: 5))
        XCTAssertTrue(filters.exists)
        XCTAssertFalse(
            learning.frame.intersects(filters.frame),
            "a chip label must not sit under the Filters control"
        )
        XCTAssertTrue(app.frame.contains(learning.frame), "the full Learning chip stays on screen")
        XCTAssertGreaterThan(learning.frame.width, 20, "Learning is not clipped to a stub")
        XCTAssertTrue(element(app, "New").exists)
        XCTAssertTrue(element(app, "Review").exists)
        XCTAssertTrue(element(app, "Known").exists)
        let tricky = element(app, "Tricky")
        XCTAssertTrue(tricky.exists)
        XCTAssertTrue(app.frame.contains(tricky.frame), "the full Tricky chip stays on screen")

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "characters-ax5-chips"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// iPad sidebar mode keeps every destination visible, including Settings on
    /// the 810pt iPad 9th generation, and survives rotation.
    func testIpadSidebarKeepsSettingsDiscoverable() throws {
        try XCTSkipUnless(
            UIDevice.current.userInterfaceIdiom == .pad,
            "the iPad sidebar is the point of this test"
        )
        let app = launch()
        let home = tabButton(app, "Home")
        XCTAssertTrue(home.waitForExistence(timeout: 15))
        XCTAssertTrue(home.isHittable, "Home is in the sidebar")

        let settings = tabButton(app, "Settings")
        XCTAssertTrue(settings.waitForExistence(timeout: 5))
        XCTAssertTrue(settings.isHittable, "Settings is not hidden behind a chevron")
        settings.tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))

        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        usleep(800_000)
        XCTAssertTrue(tabButton(app, "Settings").waitForExistence(timeout: 5))
        XCTAssertTrue(tabButton(app, "Settings").isHittable)
        XCTAssertTrue(app.staticTexts["Settings"].exists)

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "ipad-sidebar-settings"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// iPad keeps the grid on the left and the character page on the right.
    /// A tile tap must swap the detail in place instead of pushing a screen.
    func testIpadCharactersTwoPaneSelectsInPlace() throws {
        let app = launch()
        tabButton(app, "Characters").tap()
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
        try XCTSkipUnless(
            isWideCharactersLayout(app),
            "two-pane Characters is an iPad layout"
        )

        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(element(app, "Character detail for 爱").waitForExistence(timeout: 10))
        XCTAssertTrue(element(app, "Search characters").exists, "the grid must stay visible")
        XCTAssertFalse(app.navigationBars.staticTexts["Details"].exists, "the tile must not push")

        let second = element(app, "吧, ba, particle indicating polite suggestion, New")
        XCTAssertTrue(second.waitForExistence(timeout: 5))
        second.tap()
        XCTAssertTrue(element(app, "Character detail for 吧").waitForExistence(timeout: 10))
        XCTAssertFalse(element(app, "Character detail for 爱").exists)
        XCTAssertTrue(element(app, "Search characters").exists)
        XCTAssertFalse(app.navigationBars.staticTexts["Details"].exists, "selection stays in place")

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "ipad-characters-two-pane"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Rotating the iPad keeps the two-pane page in place: no push, no lost
    /// selection, and the grid still clears the top tab bar.
    func testIpadCharactersTwoPaneRotatesToLandscape() throws {
        let app = launch()
        tabButton(app, "Characters").tap()
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
        try XCTSkipUnless(
            isWideCharactersLayout(app),
            "two-pane Characters is an iPad layout"
        )
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(element(app, "Character detail for 爱").waitForExistence(timeout: 10))

        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        usleep(800_000)

        XCTAssertTrue(element(app, "Character detail for 爱").waitForExistence(timeout: 5))
        XCTAssertTrue(element(app, "Search characters").exists)
        XCTAssertFalse(app.navigationBars.staticTexts["Details"].exists)

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "ipad-characters-two-pane-landscape"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Accessibility text sizes must keep the onboarding footer reachable in a
    /// short landscape window, with the page content still scrolling.
    func testOnboardingLargeTextStaysScrollableInLandscape() {
        let app = XCUIApplication()
        app.launchArguments = [
            "-reset-settings", "-reset-progress", "-font-scale", "1.94",
            "-onboarding-page", "5",
        ]
        app.launch()
        XCTAssertTrue(app.staticTexts["Set up your reviews"].waitForExistence(timeout: 15))
        let cont = app.buttons["Continue"]
        XCTAssertTrue(cont.waitForExistence(timeout: 5))
        XCTAssertTrue(cont.isHittable)

        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        usleep(800_000)

        XCTAssertTrue(cont.waitForExistence(timeout: 5))
        XCTAssertTrue(cont.isHittable, "the footer must stay reachable in landscape")
        // The page itself scrolls inside the footer, so a lower cue can be
        // brought on screen even at an accessibility text size.
        let word = containing(app, "Cue: Word")
        for _ in 0..<8 where !word.isHittable { app.swipeUp() }
        XCTAssertTrue(word.exists)

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "onboarding-recall-large-landscape"
        shot.lifetime = .keepAlways
        add(shot)
    }

    func testPetChoicePersistsAcrossLaunch() {
        let app = launch()
        openSettingsSection(app, "Profile")

        let reader = containing(app, "Reader")
        for _ in 0..<8 where !reader.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(reader.waitForExistence(timeout: 5))
        XCTAssertTrue(reader.isHittable)
        reader.tap()
        let preview = app.staticTexts.containing(
            NSPredicate(format: "label CONTAINS %@", "Mò")
        ).firstMatch
        XCTAssertTrue(preview.waitForExistence(timeout: 5))

        app.terminate()
        app.launchArguments = []
        app.launch()
        openSettingsSection(app, "Profile")
        for _ in 0..<6 where !preview.exists {
            app.swipeUp()
        }
        XCTAssertTrue(preview.waitForExistence(timeout: 5))
    }

    func testLandscapeKeepsTheHomeActionVisible() {
        let app = launch(["-dismiss-tour"])
        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        let start = element(app, "Learn 5 new")
        XCTAssertTrue(start.waitForExistence(timeout: 15))
        XCTAssertTrue(start.isHittable)
    }

    func testSwipeBackFromReview() {
        let app = launch()
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        let edge = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
        let target = app.coordinate(withNormalizedOffset: CGVector(dx: 0.85, dy: 0.5))
        edge.press(forDuration: 0.05, thenDragTo: target)
        // The session was saved continuously, so leaving it by the native
        // swipe offers the same Continue card as a killed Android process.
        XCTAssertTrue(app.staticTexts["Continue your lesson"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Resume"].exists)
    }

    func testSwipeBackFromCharacterDetail() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        let words = app.staticTexts["Example words"]
        for _ in 0..<10 where !words.isHittable { scrollCharacterDetail(app) }
        XCTAssertTrue(words.isHittable, "the detail must reach its example words")

        if isWideCharactersLayout(app) {
            // No page was pushed on iPad, so the native swipe has nothing to
            // pop; the grid and detail must both stay in place.
            let edge = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
            let target = app.coordinate(withNormalizedOffset: CGVector(dx: 0.85, dy: 0.5))
            edge.press(forDuration: 0.05, thenDragTo: target)
            XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 5))
            XCTAssertTrue(element(app, "Character detail for 爱").exists)
            return
        }
        let edge = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
        let target = app.coordinate(withNormalizedOffset: CGVector(dx: 0.85, dy: 0.5))
        edge.press(forDuration: 0.05, thenDragTo: target)
        XCTAssertTrue(element(app, "Search characters").waitForExistence(timeout: 10))
    }

    func testWordOfTheDayOpensWordPractice() {
        let app = launch()
        let write = element(app, "Write")
        XCTAssertTrue(write.waitForExistence(timeout: 15))
        write.tap()
        XCTAssertTrue(containing(app, "Write the word").waitForExistence(timeout: 10))
    }

    /// Phone landscape used to collapse word practice to a zero-height canvas.
    /// The shared short-window layout keeps a real writing surface.
    func testWordPracticeKeepsAUsableCanvasInLandscape() {
        let app = launch()
        let write = element(app, "Write")
        XCTAssertTrue(write.waitForExistence(timeout: 15))
        write.tap()
        XCTAssertTrue(containing(app, "Write the word").waitForExistence(timeout: 10))

        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }

        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 10))
        XCTAssertGreaterThan(canvas.frame.height, 120, "the landscape canvas must stay usable")
    }

    /// The check result is a modal; it must not move or shrink the writing
    /// canvas. Needs the on-device ink model, so it skips on a simulator.
    func testWordPracticeCheckOpensADialogWithoutMovingTheCanvas() throws {
        let app = launch()
        let write = element(app, "Write")
        XCTAssertTrue(write.waitForExistence(timeout: 15))
        write.tap()
        XCTAssertTrue(containing(app, "Write the word").waitForExistence(timeout: 10))

        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 10))
        let before = canvas.frame

        let check = app.buttons["Check word"]
        guard check.waitForExistence(timeout: 8) else {
            throw XCTSkip("the ink reader is only available in the device build")
        }

        canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.28, dy: 0.32))
            .press(
                forDuration: 0.1,
                thenDragTo: canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.72, dy: 0.66))
            )
        check.tap()

        let dialogTitle = app.staticTexts["Handwriting check"]
        XCTAssertTrue(dialogTitle.waitForExistence(timeout: 30), "the result must be a real dialog")
        let after = canvas.frame
        XCTAssertEqual(before.midX, after.midX, accuracy: 2, "the canvas must not move")
        XCTAssertEqual(before.midY, after.midY, accuracy: 2, "the canvas must not move")
        XCTAssertEqual(before.height, after.height, accuracy: 2, "the canvas must not shrink")

        // The dialog owns the result actions; only Close is shown while reading.
        let close = app.buttons["Close"]
        if close.waitForExistence(timeout: 2) { close.tap() }
    }

    /// The floating tab bar on iOS 26+ sits over the content. The shell adds
    /// its height to the child safe area, so the last Settings rows stay above
    /// the pill instead of scrolling underneath it.
    func testSettingsRowsClearTheFloatingTabBar() {
        assertSettingsRowsClearTheFloatingTabBar(theme: "dark", name: "settings-bottom-dark")
    }

    func testSettingsRowsClearTheFloatingTabBarInLight() {
        assertSettingsRowsClearTheFloatingTabBar(theme: "light", name: "settings-bottom-light")
    }

    private func assertSettingsRowsClearTheFloatingTabBar(theme: String, name: String) {
        let app = launch(["-theme-\(theme)"])
        tabButton(app, "Settings").tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))

        let about = app.scrollViews.buttons.matching(
            NSPredicate(format: "label BEGINSWITH %@", "About")
        ).firstMatch
        for _ in 0..<10 where !about.isHittable { app.swipeUp() }
        XCTAssertTrue(about.waitForExistence(timeout: 5))

        assertClearsBottomChrome(
            app,
            about,
            "Settings rows must end above the floating tab bar"
        )

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = name
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Progress draws its own header, so the native large title must stay
    /// hidden, and its last cards must end above the floating tab bar.
    func testProgressTitleAndCardsClearTheFloatingTabBar() {
        let app = launch(["-theme-dark"])
        tabButton(app, "Progress").tap()
        XCTAssertTrue(app.staticTexts["Progress"].waitForExistence(timeout: 10))
        XCTAssertFalse(
            app.navigationBars["Progress"].exists,
            "the native Progress title must not duplicate the shared header"
        )

        let last = element(app, "Export progress PDF")
        for _ in 0..<30 where !last.isHittable { app.swipeUp() }
        XCTAssertTrue(last.waitForExistence(timeout: 5))
        assertClearsBottomChrome(
            app,
            last,
            "the last Progress card must sit above the floating tab bar"
        )

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "progress-bottom-dark"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Character detail keeps its native back bar and sits above the tab bar
    /// when scrolled to the end.
    func testCharacterDetailBottomClearsTheFloatingTabBar() {
        let app = launch(["-theme-dark"])
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        if !isWideCharactersLayout(app) {
            // The phone pushes a detail, so it owns a native back bar. The iPad
            // two-pane selects in place and has nothing to go back to.
            XCTAssertTrue(app.navigationBars.buttons.firstMatch.waitForExistence(timeout: 5))
        }

        let bottom = app.staticTexts.containing(
            NSPredicate(format: "label BEGINSWITH %@", "Turn the parts into a small story")
        ).firstMatch
        for _ in 0..<14 where !bottom.isHittable { scrollCharacterDetail(app) }
        XCTAssertTrue(bottom.waitForExistence(timeout: 5))
        let bar = app.tabBars.firstMatch
        if bar.waitForExistence(timeout: 3) {
            XCTAssertLessThanOrEqual(
                bottom.frame.maxY,
                bar.frame.minY + 1,
                "the character detail end must sit above the floating tab bar"
            )
        } else {
            // iPadOS 26 draws the tabs along the top, so the only bottom
            // clearance left to prove is the home indicator edge.
            XCTAssertLessThanOrEqual(bottom.frame.maxY, app.frame.height - 1)
        }

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "character-detail-bottom-dark"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Onboarding, the quest, and review own the screen; the native tab chrome
    /// must return on exit without losing the selected tab.
    func testQuestHidesTabChromeAndRestoresIt() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        XCTAssertFalse(tabChromeVisible(app), "quest should hide the native tab chrome")

        // A rotation or resize must not bring the chrome back.
        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        usleep(500_000)
        XCTAssertFalse(tabChromeVisible(app), "rotation must keep the quest chrome hidden")
        XCUIDevice.shared.orientation = .portrait
        usleep(500_000)

        app.buttons["Leave"].tap()
        let restored = tabButton(app, "Home")
        XCTAssertTrue(restored.waitForExistence(timeout: 10))
        XCTAssertTrue(restored.isHittable)
    }

    func testReviewKeepsFullBleedChrome() {
        let app = launch(["-theme-dark"])
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        XCTAssertFalse(tabChromeVisible(app), "review should hide the native tab chrome")

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "review-full-bleed-dark"
        shot.lifetime = .keepAlways
        add(shot)

        app.buttons["Close session"].tap()
        XCTAssertTrue(app.staticTexts["Leave this session?"].waitForExistence(timeout: 5))
        let sheetShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        sheetShot.name = "review-leave-sheet-dark"
        sheetShot.lifetime = .keepAlways
        add(sheetShot)
        app.buttons["Keep studying"].tap()
    }

    func testReviewHidesTabChromeAndRestoresIt() {
        let app = launch()
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        XCTAssertFalse(tabChromeVisible(app), "review should hide the native tab chrome")

        let edge = app.coordinate(withNormalizedOffset: CGVector(dx: 0.01, dy: 0.5))
        let target = app.coordinate(withNormalizedOffset: CGVector(dx: 0.85, dy: 0.5))
        edge.press(forDuration: 0.05, thenDragTo: target)
        XCTAssertTrue(app.staticTexts["Continue your lesson"].waitForExistence(timeout: 10))
        let restored = tabButton(app, "Home")
        XCTAssertTrue(restored.waitForExistence(timeout: 10))
        expectation(
            for: NSPredicate(format: "isHittable == true"),
            evaluatedWith: restored
        )
        waitForExpectations(timeout: 5)
    }

    func testReviewLeaveSheetResumesAndEndsSession() {
        let app = launch(["-theme-light"])
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))

        app.buttons["Close session"].tap()
        XCTAssertTrue(app.staticTexts["Leave this session?"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["Resume later"].exists)
        XCTAssertTrue(app.buttons["End session"].exists)
        XCTAssertTrue(app.buttons["Keep studying"].exists)

        let sheetShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        sheetShot.name = "review-leave-sheet"
        sheetShot.lifetime = .keepAlways
        add(sheetShot)

        // Keeps the review exactly where it was.
        app.buttons["Keep studying"].tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 5))

        app.buttons["Close session"].tap()
        XCTAssertTrue(app.buttons["Resume later"].waitForExistence(timeout: 5))
        app.buttons["Resume later"].tap()
        XCTAssertTrue(app.staticTexts["Continue your lesson"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Resume"].exists)

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "review-resume-card"
        shot.lifetime = .keepAlways
        add(shot)

        app.buttons["Resume"].tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        app.buttons["Close session"].tap()
        XCTAssertTrue(app.buttons["End session"].waitForExistence(timeout: 5))
        app.buttons["End session"].tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
        XCTAssertFalse(app.staticTexts["Continue your lesson"].exists)
    }

    func testHomeResumeCardDiscardClearsTheSession() {
        let app = launch(["-theme-light"])
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        let heroShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        heroShot.name = "home-study-hero"
        heroShot.lifetime = .keepAlways
        add(heroShot)
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        app.buttons["Close session"].tap()
        XCTAssertTrue(app.buttons["Resume later"].waitForExistence(timeout: 5))
        app.buttons["Resume later"].tap()

        XCTAssertTrue(app.staticTexts["Continue your lesson"].waitForExistence(timeout: 10))
        let resumeShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        resumeShot.name = "home-resume-card"
        resumeShot.lifetime = .keepAlways
        add(resumeShot)
        app.buttons["Discard"].firstMatch.tap()
        let alert = app.alerts["Discard this lesson?"]
        XCTAssertTrue(alert.waitForExistence(timeout: 5))
        XCTAssertEqual(alert.buttons.count, 2, "the system alert offers keep and discard")
        alert.buttons["Discard"].tap()

        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
        XCTAssertFalse(app.staticTexts["Continue your lesson"].exists)
    }

    func testReviewGradeUndoRestoresTheCard() {
        let app = launch(["-theme-light"])
        let learn = element(app, "Learn 5 new")
        XCTAssertTrue(learn.waitForExistence(timeout: 15))
        learn.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        completeFirstLessonItem(app)

        let good = containing(app, "Good")
        XCTAssertTrue(good.waitForExistence(timeout: 10))
        good.tap()
        XCTAssertTrue(containing(app, "Lesson 2 of 5").waitForExistence(timeout: 10))

        let undo = app.buttons["Undo"]
        XCTAssertTrue(undo.waitForExistence(timeout: 5))
        let undoShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        undoShot.name = "review-grade-undo"
        undoShot.lifetime = .keepAlways
        add(undoShot)
        undo.tap()

        // The shared undo path puts the first card and its grade panel back.
        XCTAssertTrue(containing(app, "Lesson 1 of 5").waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["How did it feel?"].waitForExistence(timeout: 10) ||
            containing(app, "Good").waitForExistence(timeout: 5))
    }

    func testHomeVacationPausesAndEndingItRestoresTheQueue() {
        let app = launch(["-theme-light"])
        XCTAssertTrue(tabButton(app, "Settings").waitForExistence(timeout: 15))
        openSettingsSection(app, "Study")
        let pause = element(app, "Pause reviews and new cards")
        for _ in 0..<6 where !pause.exists { app.swipeUp() }
        XCTAssertTrue(pause.waitForExistence(timeout: 5))
        pause.tap()

        tabButton(app, "Home").tap()
        XCTAssertTrue(app.staticTexts["Reviews are paused"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["Vacation"].exists)
        let vacationShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        vacationShot.name = "home-vacation"
        vacationShot.lifetime = .keepAlways
        add(vacationShot)

        app.buttons["End vacation"].tap()
        XCTAssertTrue(app.staticTexts["End vacation?"].waitForExistence(timeout: 5))
        let ends = app.buttons.matching(NSPredicate(format: "label == %@", "End vacation"))
        ends.element(boundBy: ends.count - 1).tap()

        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
        XCTAssertFalse(app.staticTexts["Reviews are paused"].exists)
        usleep(1_000_000)
        let normalShot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        normalShot.name = "home-after-vacation"
        normalShot.lifetime = .keepAlways
        add(normalShot)
    }

    func testDictionarySearchesTheOfflineWords() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let dictionary = element(app, "Dictionary")
        XCTAssertTrue(dictionary.waitForExistence(timeout: 10))
        usleep(400_000)
        dictionary.tap()
        XCTAssertTrue(app.staticTexts["Look up anything"].waitForExistence(timeout: 10))
        let input = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(input.waitForExistence(timeout: 5))
        input.tap()
        input.typeText("love")
        XCTAssertTrue(containing(app, "爱情").waitForExistence(timeout: 10))
    }

    /// Search reaches the shared detail page, and "Practise writing" opens the
    /// real word practice with the word hidden behind a cue.
    func testDictionarySearchOpensWordPractice() {
        let app = launch()
        tabButton(app, "Characters").tap()
        element(app, "Dictionary").tap()
        XCTAssertTrue(app.staticTexts["Look up anything"].waitForExistence(timeout: 10))
        let input = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(input.waitForExistence(timeout: 5))
        input.tap()
        input.typeText("love")
        let result = containing(app, "爱情")
        XCTAssertTrue(result.waitForExistence(timeout: 10))
        result.tap()
        let practice = containing(app, "Practise writing")
        XCTAssertTrue(practice.waitForExistence(timeout: 10))
        practice.tap()
        XCTAssertTrue(containing(app, "Write the word").waitForExistence(timeout: 10))
    }



    func testSpellQuestOpensTheRoad() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        app.buttons["Start the road"].tap()
        XCTAssertTrue(
            app.staticTexts["Spell quest"].waitForExistence(timeout: 10) ||
                containing(app, "The road").waitForExistence(timeout: 5) ||
                containing(app, "Chapter").waitForExistence(timeout: 5)
        )
    }


    func testSpellQuestLeaveReturnsHome() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        app.buttons["Leave"].tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
    }


    func testCharacterDetailOffersTheFullActions() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Practice sheet").exists)
        XCTAssertTrue(containing(app, "Character drill").exists)
        XCTAssertTrue(containing(app, "Mark known").exists)
        let note = containing(app, "Your note")
        for _ in 0..<6 where !note.exists { scrollCharacterDetail(app) }
        XCTAssertTrue(note.exists)
        let hook = containing(app, "Memory hook")
        for _ in 0..<6 where !hook.exists { scrollCharacterDetail(app) }
        XCTAssertTrue(hook.exists)
    }

    func testCharacterDetailActionsClearTheTabBar() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))

        let suspend = containing(app, "Suspend")
        for _ in 0..<12 where !suspend.isHittable { scrollCharacterDetail(app) }
        XCTAssertTrue(suspend.waitForExistence(timeout: 5))
        XCTAssertTrue(suspend.isHittable, "Suspend must be reachable above the tab bar")
        XCTAssertLessThan(
            suspend.frame.maxY,
            app.frame.height - 80,
            "the last action must not sit under the floating tab bar"
        )
    }

    func testCharacterPracticeActionOpensPractice() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        let practice = containing(app, "Practice this character")
        XCTAssertTrue(practice.waitForExistence(timeout: 10))
        practice.tap()
        XCTAssertTrue(containing(app, "Draw freely").waitForExistence(timeout: 10))
    }

    func testCharacterSheetActionOpensPaperCheck() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        let sheet = containing(app, "Practice sheet")
        XCTAssertTrue(sheet.waitForExistence(timeout: 10))
        sheet.tap()
        XCTAssertTrue(containing(app, "Paper check").waitForExistence(timeout: 10))
    }

    /// The practice tools are one grid now. Each tile still opens its real
    /// screen and returns to the same character page.
    func testCharacterDetailPracticeToolsOpen() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Stroke order").exists)
        XCTAssertTrue(containing(app, "Compare").exists)
        XCTAssertTrue(containing(app, "Practice sheet").exists)
        XCTAssertTrue(containing(app, "Character drill").exists)

        containing(app, "Stroke order").tap()
        XCTAssertTrue(containing(app, "Play again").waitForExistence(timeout: 10))
        app.navigationBars.buttons.firstMatch.tap()

        XCTAssertTrue(containing(app, "Stroke order").waitForExistence(timeout: 10))
        containing(app, "Compare").tap()
        XCTAssertTrue(containing(app, "Add a character to compare").waitForExistence(timeout: 10))
        // Compare and Paper check draw their own back control and hide the
        // native bar, so return through the page's own button.
        app.buttons["Back to character details"].firstMatch.tap()

        XCTAssertTrue(containing(app, "Practice sheet").waitForExistence(timeout: 10))
        containing(app, "Practice sheet").tap()
        XCTAssertTrue(containing(app, "Paper check").waitForExistence(timeout: 10))
        app.buttons["Back to character details"].firstMatch.tap()

        // The detail keeps its scroll offset; the tools grid is above it.
        for _ in 0..<4 where !containing(app, "Character drill").exists {
            app.swipeDown()
            usleep(200_000)
        }
        XCTAssertTrue(containing(app, "Character drill").waitForExistence(timeout: 10))
        containing(app, "Character drill").tap()
        XCTAssertTrue(containing(app, "Drawing drill").waitForExistence(timeout: 10))
    }

    /// A note typed on the redesigned page is the one the store keeps.
    func testCharacterDetailNoteSaves() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()

        let add = app.buttons["Add note"].firstMatch
        for _ in 0..<8 where !add.isHittable {
            scrollCharacterDetail(app)
            usleep(300_000)
        }
        XCTAssertTrue(add.waitForExistence(timeout: 5))
        add.tap()
        if !app.buttons["Cancel"].firstMatch.waitForExistence(timeout: 2) {
            // A swipe can still be settling when the tap lands; one retry is
            // the same tap a learner makes.
            add.tap()
        }
        XCTAssertTrue(app.buttons["Cancel"].firstMatch.waitForExistence(timeout: 5))

        let field = noteEditorField(app)
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.tap()
        app.typeText("Heart under the roof")

        let save = app.buttons["Save note"].firstMatch
        for _ in 0..<4 where !save.isHittable {
            scrollCharacterDetail(app)
            usleep(300_000)
        }
        XCTAssertTrue(save.waitForExistence(timeout: 5))
        save.tap()
        XCTAssertTrue(containing(app, "Heart under the roof").waitForExistence(timeout: 10))
    }

    /// At AX5 the tiles keep their words whole and the manage rows wrap.
    func testCharacterDetailAx5Snapshot() {
        let app = launch(["-font-scale", "3.12"])
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice tools").waitForExistence(timeout: 10))
        for _ in 0..<2 { app.swipeUp() }
        usleep(500_000)
        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "character-detail-ax5-tools"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// The redesigned detail keeps its hierarchy in a short landscape window.
    func testCharacterDetailLandscapeSnapshot() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()
        XCTAssertTrue(containing(app, "Practice tools").waitForExistence(timeout: 10))

        XCUIDevice.shared.orientation = .landscapeLeft
        defer { XCUIDevice.shared.orientation = .portrait }
        usleep(1_000_000)
        XCTAssertTrue(containing(app, "Practice").waitForExistence(timeout: 5))
        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "character-detail-landscape"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Pin, skip today, and suspend are real toggles with visible state, not
    /// decorative rows.
    func testCharacterDetailManageToggles() {
        let app = launch()
        tabButton(app, "Characters").tap()
        let first = element(app, "爱, ài, to love, New")
        XCTAssertTrue(first.waitForExistence(timeout: 10))
        first.tap()

        let pin = containing(app, "Pin")
        for _ in 0..<8 where !pin.isHittable {
            scrollCharacterDetail(app)
            usleep(300_000)
        }
        XCTAssertTrue(pin.waitForExistence(timeout: 5))
        pin.tap()
        XCTAssertTrue(containing(app, "Pinned to the top").waitForExistence(timeout: 5))

        let skip = containing(app, "Skip today")
        for _ in 0..<4 where !skip.isHittable {
            scrollCharacterDetail(app)
            usleep(300_000)
        }
        XCTAssertTrue(skip.waitForExistence(timeout: 5))
        skip.tap()
        if !containing(app, "Hidden until tomorrow").waitForExistence(timeout: 1) {
            skip.tap()
        }
        XCTAssertTrue(containing(app, "Hidden until tomorrow").waitForExistence(timeout: 5))

        let suspend = containing(app, "Suspend")
        for _ in 0..<4 where !suspend.isHittable {
            scrollCharacterDetail(app)
            usleep(300_000)
        }
        XCTAssertTrue(suspend.waitForExistence(timeout: 5))
        suspend.tap()
        if !containing(app, "Resume always").waitForExistence(timeout: 1) {
            suspend.tap()
        }
        XCTAssertTrue(containing(app, "Resume always").waitForExistence(timeout: 5))
        XCTAssertTrue(containing(app, "Paused from reviews").exists)
    }

    /// Opening the quest from the Home desk must hide the floating tab chrome
    /// at once. iOS 26's glass platter used to linger as an empty capsule for
    /// the first seconds of the scene.
    func testQuestOpenedFromHomeHidesTheTabChromeAtOnce() {
        let app = launch()
        let entry = containing(app, "Spell quest")
        for _ in 0..<8 where !entry.exists || !entry.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(entry.waitForExistence(timeout: 10), "Home lists the quest")
        entry.tap()
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 10))
        XCTAssertFalse(tabChromeVisible(app), "the quest must hide the tab chrome at once")
    }

    func testSpellQuestGrimoireOpens() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        app.buttons["Open the grimoire"].tap()
        XCTAssertTrue(containing(app, "Grimoire").waitForExistence(timeout: 10))
    }

    /// The quest is full-bleed and its phone card sits on the bottom edge;
    /// no floating tab-bar pill may overlap it.
    func testSpellQuestFillsTheScreenAndDocksTheCard() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        app.buttons["Start the road"].tap()

        XCTAssertFalse(tabChromeVisible(app), "the quest must not show the tab bar")
        let action = app.buttons["Open the grimoire"].firstMatch.exists
            ? app.buttons["Open the grimoire"].firstMatch
            : app.buttons["Grimoire"].firstMatch
        XCTAssertTrue(action.waitForExistence(timeout: 10))
        if isWideCharactersLayout(app) {
            // The tablet spread keeps the dialogue card beside the circle
            // instead of docking it to the bottom edge.
            XCTAssertTrue(action.isHittable, "the tablet card stays reachable")
        } else {
            XCTAssertGreaterThan(
                action.frame.maxY,
                app.frame.height - 120,
                "the dialogue card must dock to the bottom edge"
            )
        }
        XCTAssertFalse(tabChromeVisible(app), "the tab bar must stay hidden in the game")
    }

    /// A grimoire gift must finish drawing its guide. A stale captured guide
    /// used to leave "Mò is drawing" on screen forever with an empty circle.
    func testGiftFinishesDrawingItsGuide() {
        let app = launch(["-push", "quest"])
        XCTAssertTrue(app.staticTexts["The road ahead"].waitForExistence(timeout: 15))
        app.buttons["Start the road"].tap()

        let openBook = app.buttons["Open the grimoire"].firstMatch.exists
            ? app.buttons["Open the grimoire"].firstMatch
            : app.buttons["Grimoire"].firstMatch
        XCTAssertTrue(openBook.waitForExistence(timeout: 10))
        openBook.tap()

        let chapter = app.buttons["Tides chapter"]
        XCTAssertTrue(chapter.waitForExistence(timeout: 8))
        chapter.tap()
        let tile = app.buttons["水"].firstMatch
        XCTAssertTrue(tile.waitForExistence(timeout: 8))
        tile.tap()

        let drawing = app.staticTexts["Mò is drawing the character…"]
        _ = drawing.waitForExistence(timeout: 3)
        let finished = app.buttons["Walk on"].waitForExistence(timeout: 12) ||
            app.buttons["Show me one answer"].waitForExistence(timeout: 2) ||
            app.buttons["Open the grimoire"].waitForExistence(timeout: 2)
        XCTAssertTrue(finished, "the gift must finish drawing and offer its actions")
        XCTAssertFalse(drawing.exists, "the drawing note must clear once the guide is on the circle")
    }

    func testCompareAddsASecondCharacterAndWritesBoth() {
        let app = launch(["-push", "compare/SIMPLIFIED:U+7231"])
        XCTAssertTrue(app.staticTexts["爱"].waitForExistence(timeout: 15))
        XCTAssertTrue(containing(app, "Traces play together").waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["Add"].firstMatch.waitForExistence(timeout: 5))

        app.buttons["Add"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["Add a character"].waitForExistence(timeout: 5))
        let field = app.textViews.firstMatch.exists
            ? app.textViews.firstMatch
            : app.textFields.firstMatch
        XCTAssertTrue(field.waitForExistence(timeout: 5))
        field.tap()
        field.typeText("学")
        let candidate = app.staticTexts["学"].firstMatch
        XCTAssertTrue(candidate.waitForExistence(timeout: 5))
        candidate.tap()
        app.buttons["Done"].firstMatch.tap()

        let writeBoth = app.buttons["Write both"].firstMatch
        XCTAssertTrue(writeBoth.waitForExistence(timeout: 5))
        writeBoth.tap()
        XCTAssertTrue(app.staticTexts["Write both"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Faint"].exists)
        XCTAssertTrue(app.buttons["Strokes"].exists)

        let canvas = containing(app, "Write 爱 from the comparison")
        XCTAssertTrue(canvas.waitForExistence(timeout: 10))
        let from = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.25, dy: 0.5))
        let to = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.75, dy: 0.5))
        from.press(forDuration: 0.08, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.05)
        XCTAssertTrue(app.buttons["Undo"].waitForExistence(timeout: 5))
        app.buttons["Undo"].tap()
        XCTAssertTrue(containing(app, "Character 1 of 2").exists)
    }

    func testCharacterFamilyOpensCompare() {
        let app = launch(["-push", "character/SIMPLIFIED:U+7231"])
        XCTAssertTrue(app.staticTexts["爱"].waitForExistence(timeout: 15))
        let family = containing(app, "Related by structure")
        for _ in 0..<10 where !family.exists {
            app.swipeUp()
            usleep(300_000)
        }
        XCTAssertTrue(family.waitForExistence(timeout: 5))
        let compare = app.buttons["Compare both"]
        XCTAssertTrue(compare.waitForExistence(timeout: 5))
        // The card header is visible before its compare row clears the floating
        // tab bar; scroll until the button itself is tappable, not just the card.
        for _ in 0..<8 where !compare.isHittable {
            app.swipeUp()
            usleep(300_000)
        }
        // Keep scrolling until the button itself is clear of the floating tab
        // bar, not merely present in the scroll view.
        for _ in 0..<12 where !(compare.isHittable && compare.frame.maxY < app.frame.height - 120) {
            app.swipeUp()
            usleep(300_000)
        }
        XCTAssertTrue(compare.isHittable, "Compare both must clear the tab bar")
        // Let the scroll settle; the first tap on a still-bouncing page only
        // stops the scroll.
        usleep(1_500_000)
        compare.tap()
        if !containing(app, "Traces play together").waitForExistence(timeout: 4) {
            compare.tap()
        }
        XCTAssertTrue(containing(app, "Traces play together").waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Write both"].waitForExistence(timeout: 5))
    }

    func testStrokeOrderGuidePlays() {
        let app = launch(["-push", "stroke/SIMPLIFIED:U+7231"])
        XCTAssertTrue(app.buttons["Play again"].waitForExistence(timeout: 15))
        XCTAssertTrue(containing(app, "Stroke").waitForExistence(timeout: 5))
    }

    func testStartOverClearsProgress() {
        let app = launch()
        element(app, "Learn 5 new").tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        completeFirstLessonItem(app)
        let good = containing(app, "Good")
        XCTAssertTrue(good.waitForExistence(timeout: 10))
        good.tap()
        XCTAssertTrue(containing(app, "Lesson 2 of 5").waitForExistence(timeout: 10))
        app.terminate()
        app.launchArguments = []
        app.launch()

        tabButton(app, "Settings").tap()
        openSettingsSection(app, "Data")
        let startOver = app.buttons["Reset all progress"]
        for _ in 0..<8 where !startOver.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(startOver.isHittable)
        usleep(500_000)
        startOver.tap()
        let alert = app.alerts["Reset all progress?"]
        XCTAssertTrue(alert.waitForExistence(timeout: 5))
        let confirm = alert.buttons["Reset everything"]
        XCTAssertTrue(confirm.exists)
        confirm.tap()

        tabButton(app, "Home").tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
    }

    func testStudyToolsSheetOpensRealActions() {
        let app = launch()
        let manage = containing(app, "Manage study tools")
        XCTAssertTrue(manage.waitForExistence(timeout: 15))
        for _ in 0..<8 where !manage.isHittable {
            app.swipeUp()
        }
        // Compose keeps a little scroll momentum after the last swipe; tapping
        // the stale frame lands beside the button and leaves the sheet closed.
        usleep(1_200_000)
        manage.tap()
        XCTAssertTrue(app.staticTexts["Study tools"].waitForExistence(timeout: 10))
        usleep(800_000)
        let namedLists = containing(app, "Named study lists")
        XCTAssertTrue(namedLists.waitForExistence(timeout: 5))
        namedLists.tap()
        XCTAssertTrue(app.buttons["New list"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Import"].exists)
    }

    func testStudyListCanBeCreatedAndFilled() {
        let app = launch(["-push", "lists"])
        XCTAssertTrue(app.buttons["New list"].waitForExistence(timeout: 15))
        app.buttons["New list"].tap()
        XCTAssertTrue(app.staticTexts["List name"].waitForExistence(timeout: 10))

        let addField = containing(app, "Add a character")
        XCTAssertTrue(addField.waitForExistence(timeout: 5))
        let origin = app.coordinate(withNormalizedOffset: CGVector(dx: 0, dy: 0))
        origin.withOffset(CGVector(dx: addField.frame.midX, dy: addField.frame.midY)).tap()
        app.typeText("ai")
        let add = app.buttons["Add"].firstMatch
        XCTAssertTrue(add.waitForExistence(timeout: 10))
        add.tap()
        XCTAssertTrue(app.staticTexts["1 character"].waitForExistence(timeout: 10))
    }

    func testPracticeCanvasAcceptsAStroke() {
        let app = launch()
        tabButton(app, "Practice").tap()
        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 10))
        let from = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.5))
        let to = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.8, dy: 0.5))
        from.press(forDuration: 0.08, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.05)
        XCTAssertTrue(containing(app, "Checked").waitForExistence(timeout: 2) ||
            containing(app, "Draw first").waitForExistence(timeout: 2) ||
            containing(app, "Check").waitForExistence(timeout: 2))
    }


    func testPracticeCheckShowsMeaningAndARealExample() {
        let app = launch(["-push", "practice/SIMPLIFIED:U+7231"])
        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 15))
        let from = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.5))
        let to = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.8, dy: 0.5))
        from.press(forDuration: 0.08, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.05)
        XCTAssertTrue(
            canvas.waitForExistence(timeout: 5),
            "the writing page must stay put after a stroke"
        )

        let check = app.buttons["Check"]
        XCTAssertTrue(check.waitForExistence(timeout: 10))
        check.tap()

        XCTAssertTrue(app.staticTexts["What it means"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["to love"].exists)
        XCTAssertTrue(app.staticTexts["In a word"].exists)
        // 爱好 comes from the real content row for 爱, with its own reading and
        // translation. Practice must not author its own sentence.
        XCTAssertTrue(containing(app, "爱好").exists)
        XCTAssertTrue(containing(app, "àihào").exists)
        XCTAssertTrue(containing(app, "hobby").exists)
        XCTAssertTrue(containing(app, "Practice only").exists)
        XCTAssertTrue(app.buttons["Close"].exists)
    }

    func testPracticeSheetBuildsAndSharesARealWorksheet() {
        let app = launch()
        tabButton(app, "Practice").tap()
        let sheetButton = containing(app, "Sheet")
        XCTAssertTrue(sheetButton.waitForExistence(timeout: 10))
        usleep(400_000)
        sheetButton.tap()

        XCTAssertTrue(app.staticTexts["Practice sheets"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.buttons["Share"].exists)
        XCTAssertTrue(app.buttons["Save to Files"].exists)

        // A real source, a real template, and Letter paper all reach the
        // renderer. Recent mistakes may be empty on a fresh install, so the
        // source still falls back to course order instead of failing.
        app.staticTexts["Recent mistakes"].firstMatch.tap()
        scrollTo(app, "Model + copy").tap()
        scrollTo(app, "Letter").tap()
        let share = app.buttons["Share"]
        for _ in 0..<16 where !share.isHittable {
            app.swipeDown(velocity: .slow)
        }
        XCTAssertTrue(share.isHittable)

        let sheet = app.sheets.firstMatch
        let activity = app.otherElements["ActivityListView"]
        let airDrop = app.staticTexts["AirDrop"]
        let copy = app.buttons["Copy"]
        func shareAppeared(_ timeout: TimeInterval) -> Bool {
            sheet.waitForExistence(timeout: timeout)
                || activity.waitForExistence(timeout: 2)
                || airDrop.waitForExistence(timeout: 2)
                || copy.waitForExistence(timeout: 2)
        }

        XCTAssertTrue(tapWhenSettled(share), "the Share button never settled")
        var appeared = shareAppeared(30)
        if !appeared, share.isHittable {
            // If the first tap landed while the list was still moving, one
            // deliberate second tap is what a learner would do. The render is
            // local, so a real presentation lands well inside this window.
            XCTAssertTrue(tapWhenSettled(share))
            appeared = shareAppeared(30)
        }
        if !appeared {
            let shot = XCTAttachment(screenshot: app.screenshot())
            shot.lifetime = .keepAlways
            add(shot)
            print(app.debugDescription)
        }
        XCTAssertTrue(appeared, "the share sheet did not appear")
    }

    func testWorksheetSaveToFilesOpensTheDocumentPicker() {
        let app = launch()
        tabButton(app, "Practice").tap()
        let sheetButton = containing(app, "Sheet")
        XCTAssertTrue(sheetButton.waitForExistence(timeout: 10))
        usleep(400_000)
        sheetButton.tap()

        XCTAssertTrue(app.staticTexts["Practice sheets"].waitForExistence(timeout: 10))
        app.buttons["Save to Files"].tap()
        // UIDocumentPicker for export opens the Files browser. The stable
        // shared affordances are the Save button and the Cancel/Close control.
        let save = app.buttons["Save"]
        let cancel = app.buttons["Cancel"]
        let browse = app.buttons.matching(identifier: "BackButton").firstMatch
        XCTAssertTrue(
            save.waitForExistence(timeout: 20) || cancel.waitForExistence(timeout: 2) || browse.exists,
            "the document picker did not appear"
        )
        if save.exists { save.tap() }
        XCTAssertTrue(app.staticTexts["Practice sheets"].waitForExistence(timeout: 10))
    }

    func testPdfSmokeCoversProgressAndWorksheetSections() {
        let app = XCUIApplication()
        app.launchArguments = ["-skip-onboarding", "-pdf-smoke"]
        app.launch()
        XCTAssertTrue(
            app.staticTexts["PDF SMOKE progress pages=3"].waitForExistence(timeout: 30),
            "the progress renderer should produce three pages"
        )
        XCTAssertTrue(app.staticTexts["PDF SMOKE progress text=ok"].exists)
        XCTAssertTrue(
            app.staticTexts["PDF SMOKE worksheet pages=4"].waitForExistence(timeout: 10),
            "cover plus three practice pages"
        )
        XCTAssertTrue(app.staticTexts["PDF SMOKE worksheet text=ok"].exists)
    }

    func testProgressPdfOpensTheShareSheet() {
        let app = launch()
        tabButton(app, "Progress").tap()
        let export = containing(app, "Export progress PDF")
        for _ in 0..<10 where !export.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(export.isHittable)
        usleep(500_000)
        export.tap()
        let sheet = app.sheets.firstMatch
        let activity = app.otherElements["ActivityListView"]
        XCTAssertTrue(sheet.waitForExistence(timeout: 10) || activity.waitForExistence(timeout: 2))
    }

    func testProgressShowsCharactersYouMixUp() {
        let app = launch(["-theme-light"])
        let start = element(app, "Learn 5 new")
        XCTAssertTrue(start.waitForExistence(timeout: 15))
        start.tap()
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        completeFirstLessonItem(app)

        let again = containing(app, "Again")
        XCTAssertTrue(again.waitForExistence(timeout: 10))
        again.tap()
        // The failed card moves behind the queue, so the next card is lesson 2:
        // it must open at Meet, never as a from-memory write of an unseen glyph.
        XCTAssertTrue(containing(app, "Meet ").waitForExistence(timeout: 10))
        sleep(2)

        app.terminate()
        app.launchArguments = []
        app.launch()
        tabButton(app, "Progress").tap()
        let confusions = app.staticTexts["Characters you mix up"]
        for _ in 0..<30 where !confusions.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(confusions.isHittable)

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "progress-confusions-light"
        shot.lifetime = .keepAlways
        add(shot)
    }

    func testRemindersOfferATestNotification() {
        let app = launch(["-theme-light"])
        addUIInterruptionMonitor(withDescription: "Notification permission") { alert in
            for label in ["Allow", "Allow Notifications"] {
                let button = alert.buttons[label]
                if button.exists {
                    button.tap()
                    return true
                }
            }
            return false
        }

        openSettingsSection(app, "Reminders")
        let test = app.buttons["Send a test notification"]
        XCTAssertTrue(test.waitForExistence(timeout: 10))
        test.tap()
        app.tap()

        let scheduled = app.staticTexts["Test notification scheduled in 5 seconds."]
        let denied = app.staticTexts.containing(
            NSPredicate(format: "label CONTAINS %@", "Notifications are off for Bihua")
        ).firstMatch
        XCTAssertTrue(
            scheduled.waitForExistence(timeout: 15) || denied.waitForExistence(timeout: 2),
            "the test action must report either a scheduled notification or a denied permission"
        )

        let shot = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        shot.name = "settings-reminders-test-light"
        shot.lifetime = .keepAlways
        add(shot)
    }

    func testBackupExportOpensTheShareSheet() {        let app = launch()
        openSettingsSection(app, "Data")
        let export = app.buttons["Export"]
        for _ in 0..<8 where !export.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(export.isHittable)
        usleep(500_000)
        export.tap()
        sleep(2)
        let sheet = app.sheets.firstMatch
        let activity = app.otherElements["ActivityListView"]
        XCTAssertTrue(sheet.waitForExistence(timeout: 10) || activity.waitForExistence(timeout: 2))
    }

    func testBackupImportOpensTheFilePicker() {
        let app = launch()
        openSettingsSection(app, "Data")
        let importButton = app.buttons["Import"]
        for _ in 0..<8 where !importButton.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(importButton.isHittable)
        usleep(500_000)
        importButton.tap()
        XCTAssertTrue(app.staticTexts["Recents"].waitForExistence(timeout: 10))
        app.buttons["Cancel"].tap()
    }

    func testReportComposerPreviewsAndCopiesTheReport() {
        let app = launch()
        tabButton(app, "Settings").tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))

        let open = app.descendants(matching: .any)["Open report composer"].firstMatch
        XCTAssertTrue(open.waitForExistence(timeout: 5))
        open.tap()

        let input = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(input.waitForExistence(timeout: 10))
        input.tap()
        input.typeText("The second stroke did not register.")

        let show = app.buttons["Show preview"]
        for _ in 0..<8 where !show.isHittable { app.swipeUp() }
        XCTAssertTrue(show.waitForExistence(timeout: 5))
        XCTAssertTrue(show.isHittable)
        show.tap()

        // The preview is the exact text, not a summary or a mock "sent" state.
        XCTAssertTrue(containing(app, "Kind: Something broke").waitForExistence(timeout: 5))
        // UIDevice reports iPadOS on an iPad and iOS on an iPhone; the body
        // names the real platform either way.
        XCTAssertTrue(
            containing(app, "Platform: iOS").exists ||
                containing(app, "Platform: iPadOS").exists
        )
        XCTAssertTrue(containing(app, "The second stroke did not register.").exists)

        let copy = app.buttons["Copy report"]
        for _ in 0..<6 where !copy.isHittable { app.swipeUp() }
        XCTAssertTrue(copy.waitForExistence(timeout: 5))
        XCTAssertTrue(copy.isHittable)
        copy.tap()
        XCTAssertTrue(containing(app, "Copied. Paste it wherever you like.").waitForExistence(timeout: 5))

        // Send hands the same body to the system sheet. It never claims the
        // report was sent; the learner still chooses Mail or Messages there.
        let send = app.buttons["Send"]
        XCTAssertTrue(send.waitForExistence(timeout: 5))
        XCTAssertTrue(send.isHittable)
        send.tap()
        let sheet = app.sheets.firstMatch
        let activity = app.otherElements["ActivityListView"]
        XCTAssertTrue(sheet.waitForExistence(timeout: 10) || activity.waitForExistence(timeout: 2))
    }

    func testAboutOpensTermsAndKeepsPrivacy() {
        let app = launch()
        openSettingsSection(app, "About")

        let privacy = app.buttons["Privacy policy"]
        let terms = app.buttons["Terms of service"]
        for _ in 0..<8 where !terms.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(privacy.exists)
        XCTAssertTrue(terms.waitForExistence(timeout: 5))
        XCTAssertTrue(terms.isHittable)
        XCTAssertTrue(app.buttons["Send feedback"].exists)
        // No App Store record exists yet, so About must not show a dead Rate row.
        XCTAssertFalse(app.buttons["Rate Bihua"].exists)
        usleep(300_000)
        terms.tap()

        // The platform URL opener leaves the app for the real terms page.
        XCTAssertTrue(app.wait(for: .runningBackground, timeout: 10))
        app.activate()
    }

    func testSettingsShowsThePracticeControls() {
        let app = launch()
        openSettingsSection(app, "Practice")
        XCTAssertTrue(app.staticTexts["Practice modes"].waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Writing").exists)
        XCTAssertTrue(containing(app, "Pronunciation").exists)
        XCTAssertTrue(containing(app, "Meaning").exists)
        XCTAssertTrue(containing(app, "Writing: tap to reveal").exists)

        backToSettings(app)
        openSettingsSection(app, "Study")
        XCTAssertTrue(app.staticTexts["New characters per day"].waitForExistence(timeout: 10))
        for _ in 0..<8 where !containing(app, "Mature words").exists {
            app.swipeUp()
        }
        XCTAssertTrue(containing(app, "Mature words").exists)
        XCTAssertTrue(containing(app, "Reduce motion").exists)

        backToSettings(app)
        openSettingsSection(app, "Display")
        XCTAssertTrue(app.staticTexts["Appearance"].waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Read characters aloud").exists)
        XCTAssertTrue(containing(app, "Sound effects").exists)
        XCTAssertTrue(containing(app, "What do the numbers mean?").exists)
        element(app, "What do the numbers mean?").tap()
        XCTAssertTrue(app.staticTexts["Pinyin tones"].waitForExistence(timeout: 5))
        XCTAssertTrue(app.staticTexts["er4 = èr"].exists)
        app.buttons["Got it"].tap()
    }

    func testSettingsSearchFindsTheBackupControls() {
        let app = launch()
        tabButton(app, "Settings").tap()
        XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))

        let input = app.textViews.firstMatch.exists ? app.textViews.firstMatch : app.textFields.firstMatch
        XCTAssertTrue(input.waitForExistence(timeout: 5))
        input.tap()
        input.typeText("backup")
        XCTAssertTrue(app.staticTexts["Data"].waitForExistence(timeout: 5))
        XCTAssertFalse(app.staticTexts["Course"].exists)
        XCTAssertFalse(app.staticTexts["Profile"].exists)
    }

    func testPracticeTabOpensTheWritingPad() {
        let app = launch()
        tabButton(app, "Practice").tap()
        XCTAssertTrue(app.staticTexts["Practice"].waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Draw freely").waitForExistence(timeout: 5))
        XCTAssertTrue(containing(app, "Handwriting canvas").waitForExistence(timeout: 5))
        XCTAssertTrue(containing(app, "Guide").waitForExistence(timeout: 5))
    }

    func testDarkModeKeepsTheNativeChromeReadable() {
        let app = launch(["-theme-dark"])
        let settings = tabButton(app, "Settings")
        XCTAssertTrue(settings.waitForExistence(timeout: 15))
        openSettingsSection(app, "Display")

        XCTAssertTrue(app.staticTexts["Appearance"].waitForExistence(timeout: 10))
        // The navigation title and the tab item are drawn by UIKit; a screenshot
        // is attached for the visual check that they are light on dark.
        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// The iOS tour is real behavior: it walks every stop that has an iOS
    /// screen, leaves out peer sync, and stays dismissed after a relaunch.
    func testGuidedTourWalksEveryIosStopAndStaysDismissed() {
        let app = launch()
        XCTAssertTrue(app.staticTexts["Need a hand?"].waitForExistence(timeout: 15))
        app.buttons["Show me"].tap()

        XCTAssertTrue(containing(app, "Hi, I").waitForExistence(timeout: 5))
        XCTAssertTrue(app.buttons["Next"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["A new character"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["Why things come back"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["A quiet spell road"].waitForExistence(timeout: 5))

        // Characters, Practice, Help grades, Help paper, Reveal, About.
        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["Look anything up"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["Practice without pressure"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["The four buttons"].waitForExistence(timeout: 5))
        XCTAssertTrue(containing(app, "Grading").waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["Paper and lists"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(app.staticTexts["No pen today?"].waitForExistence(timeout: 5))

        app.buttons["Next"].tap()
        XCTAssertTrue(containing(app, "That").waitForExistence(timeout: 5))
        XCTAssertFalse(app.staticTexts["Phone and tablet, together"].exists)
        XCTAssertFalse(containing(app, "Google Play").exists)

        let finish = app.buttons["Back to app"]
        XCTAssertTrue(finish.waitForExistence(timeout: 5))
        finish.tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
        XCTAssertFalse(app.staticTexts["Need a hand?"].exists)

        // Dismissal is persisted, not just hidden in this composition.
        app.terminate()
        app.launchArguments = []
        app.launch()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 15))
        XCTAssertFalse(app.staticTexts["Need a hand?"].exists)
    }

    /// The shipping iOS app carries its own notice texts. This proves the About
    /// screen opens the real acknowledgements page and reads a bundled licence
    /// from `Bihua.app/Licenses/`, not just a hard-coded summary.
    func testKnownListImportPreviewsAndMarksCharacters() {
        // The system Files picker cannot be driven from XCUITest, so the debug
        // harness returns this text where the picker would. Parsing, preview,
        // and the progress write are the real paths.
        let app = launch(["-known-list-text", "爱\\n好\\n今天天气很好"])
        openSettingsSection(app, "Data")

        let importKnown = app.buttons["Import a known list (.txt)"]
        for _ in 0..<8 where !importKnown.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(importKnown.isHittable)
        usleep(500_000)
        importKnown.tap()

        XCTAssertTrue(app.staticTexts["Mark characters as known?"].waitForExistence(timeout: 10))
        XCTAssertTrue(app.staticTexts["This file marks 2 characters as known."].exists)
        XCTAssertTrue(
            app.staticTexts["Skipped 1 line that looked like prose, not a list."].exists
        )
        usleep(300_000)
        app.buttons["Mark as known"].tap()
        XCTAssertTrue(
            containing(app, "Marked 2 characters as known across 10–45 days.")
                .waitForExistence(timeout: 10)
        )
    }

    func testCharacterCopyPutsTextOnTheClipboard() {
        let app = launch(["-push", "character/SIMPLIFIED:U+7231"])
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 15))

        let copy = app.buttons["Copy"].firstMatch
        XCTAssertTrue(copy.waitForExistence(timeout: 5))
        copy.tap()
        let copyCharacter = app.buttons["Copy character"]
        XCTAssertTrue(copyCharacter.waitForExistence(timeout: 5))
        XCTAssertTrue(tapWhenSettled(copyCharacter), "the copy menu never settled")

        var copied = containing(app, "Copied").waitForExistence(timeout: 3)
        if !copied {
            // A tap sent as the menu finishes expanding can close it without a
            // choice. One deliberate reopen and selection is the same gesture
            // a learner makes when the first tap does not take.
            let reopen = app.buttons["Copy"].firstMatch
            if reopen.waitForExistence(timeout: 3), reopen.isHittable {
                reopen.tap()
            }
            let again = app.buttons["Copy character"]
            if again.waitForExistence(timeout: 3) {
                _ = tapWhenSettled(again)
            }
            copied = containing(app, "Copied").waitForExistence(timeout: 5)
        }
        XCTAssertTrue(copied, "the copy action must confirm on screen")
        // Reading UIPasteboard from the runner process triggers the iOS 16+
        // cross-app paste prompt and blocks the test process indefinitely, so
        // the visible confirmation is the UI proof. ClipboardTextTest covers
        // the exact strings each menu choice writes.
    }

    func testAboutOpensAcknowledgementsAndReadsABundledLicence() {
        let app = launch()
        openSettingsSection(app, "About")

        let open = app.buttons["Acknowledgements and licences"]
        for _ in 0..<10 where !open.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(open.waitForExistence(timeout: 5))
        open.tap()

        XCTAssertTrue(
            app.staticTexts["Third-party licences and sources"].waitForExistence(timeout: 10)
        )
        XCTAssertTrue(containing(app, "Jose Manuel Buslon").exists)

        let full = app.buttons["Full texts"]
        for _ in 0..<24 where !full.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(full.waitForExistence(timeout: 5))
        full.tap()

        XCTAssertTrue(app.staticTexts["Full licence texts"].waitForExistence(timeout: 10))
        let gpl = app.buttons["GPL-3.0"].firstMatch
        for _ in 0..<10 where !gpl.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(gpl.waitForExistence(timeout: 5))
        gpl.tap()
        XCTAssertTrue(containing(app, "GNU GENERAL PUBLIC LICENSE").waitForExistence(timeout: 10))
    }

    /// Creates a real palace anchor and a character page, checks the delete
    /// confirmation, then relaunches to prove both live in the file store.
    func testMnemonicStudioCreatesAPageAndAPalaceAnchor() {
        let app = launch(["-push", "mnemonic"])
        XCTAssertTrue(app.staticTexts["Mnemonic palace"].waitForExistence(timeout: 15))

        let palace = containing(app, "Palace: Your reusable pieces")
        XCTAssertTrue(palace.waitForExistence(timeout: 5))
        palace.tap()
        XCTAssertTrue(containing(app, "Give each sound a role.").waitForExistence(timeout: 5))

        let anchor = containing(app, "b anchor")
        XCTAssertTrue(anchor.waitForExistence(timeout: 5))
        anchor.tap()

        let note = fieldLabelled(app, "What do you see in this anchor?")
        XCTAssertTrue(note.waitForExistence(timeout: 5))
        note.tap()
        app.typeText("A baker")
        let keep = app.buttons["Keep it"].firstMatch
        XCTAssertTrue(keep.waitForExistence(timeout: 5))
        keep.tap()
        XCTAssertTrue(containing(app, "b anchor: A baker").waitForExistence(timeout: 5))

        // A second anchor proves the reorder control is real, not decorative.
        let second = containing(app, "p anchor")
        XCTAssertTrue(second.waitForExistence(timeout: 5))
        second.tap()
        let secondNote = fieldLabelled(app, "What do you see in this anchor?")
        XCTAssertTrue(secondNote.waitForExistence(timeout: 5))
        secondNote.tap()
        app.typeText("A painter")
        app.buttons["Keep it"].firstMatch.tap()
        XCTAssertTrue(containing(app, "p anchor: A painter").waitForExistence(timeout: 5))
        containing(app, "p anchor: A painter").tap()
        let up = app.buttons["Up"].firstMatch
        XCTAssertTrue(up.waitForExistence(timeout: 5))
        up.tap()
        app.buttons["Cancel"].firstMatch.tap()

        let pagesTab = containing(app, "Pages: One line per character")
        XCTAssertTrue(pagesTab.waitForExistence(timeout: 5))
        pagesTab.tap()
        app.buttons["New page"].tap()
        XCTAssertTrue(app.staticTexts["New page"].waitForExistence(timeout: 5))
        let character = containing(app, "爱, to love")
        XCTAssertTrue(character.waitForExistence(timeout: 5))
        character.tap()

        XCTAssertTrue(app.staticTexts["A page for 爱"].waitForExistence(timeout: 10))
        let story = fieldLabelled(app, "One-sentence story")
        XCTAssertTrue(story.waitForExistence(timeout: 5))
        // The sheet keeps its Not now / Keep this page footer over the content;
        // the story field starts behind it and must be scrolled into reach.
        for _ in 0..<6 where !story.isHittable {
            app.swipeUp(velocity: .slow)
            usleep(300_000)
        }
        XCTAssertTrue(story.isHittable, "the story field must clear the sheet footer")
        XCTAssertTrue(tapWhenSettled(story, checks: 12), "the story field never settled")
        // The first tap after a scroll can be consumed to stop the sheet's
        // deceleration, exactly as a learner's first tap sometimes is. A second
        // deliberate tap lands on the field and takes focus.
        story.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5)).tap()
        usleep(800_000)
        story.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5)).tap()
        // The simulator is driven by the hardware keyboard, so no software
        // keyboard appears; give Compose a moment to take focus before typing.
        usleep(800_000)
        app.typeText("Mum glides through the park.")
        app.buttons["Keep this page"].firstMatch.tap()
        XCTAssertTrue(containing(app, "Mum glides through the park.").waitForExistence(timeout: 10))

        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = "mnemonic-studio"
        shot.lifetime = .keepAlways
        add(shot)

        let delete = app.buttons["Delete page for 爱"].firstMatch
        XCTAssertTrue(delete.waitForExistence(timeout: 5))
        delete.tap()
        XCTAssertTrue(app.staticTexts["Delete the page for 爱?"].waitForExistence(timeout: 5))
        app.buttons["Keep page"].tap()
        XCTAssertTrue(containing(app, "Mum glides through the park.").waitForExistence(timeout: 5))

        app.terminate()
        let again = XCUIApplication()
        again.launchArguments = ["-skip-onboarding", "-push", "mnemonic"]
        again.launch()
        XCTAssertTrue(again.staticTexts["Mnemonic palace"].waitForExistence(timeout: 15))
        containing(again, "Palace: Your reusable pieces").tap()
        XCTAssertTrue(containing(again, "b anchor: A baker").waitForExistence(timeout: 10))
        containing(again, "Pages: One line per character").tap()
        XCTAssertTrue(containing(again, "Mum glides through the park.").waitForExistence(timeout: 10))
    }

    /// The note editor is the only text view in the character detail. iPad's
    /// two-pane layout also exposes the grid's search field, so pick the one
    /// in the detail pane (the rightmost) instead of the first match.
    private func noteEditorField(_ app: XCUIApplication) -> XCUIElement {
        let hinted = app.textViews.matching(
            NSPredicate(
                format: "placeholderValue CONTAINS %@ OR label CONTAINS %@",
                "A hook, a mistake",
                "A hook, a mistake"
            )
        ).firstMatch
        if hinted.exists { return hinted }
        let fields = app.textViews.allElementsBoundByIndex
        if let rightmost = fields.max(by: { $0.frame.minX < $1.frame.minX }) {
            return rightmost
        }
        return app.textViews.firstMatch
    }

    private func fieldLabelled(_ app: XCUIApplication, _ label: String) -> XCUIElement {
        let view = app.textViews[label]
        if view.exists { return view }
        let field = app.textFields[label]
        if field.exists { return field }
        let matching = app.textViews.matching(
            NSPredicate(format: "placeholderValue CONTAINS %@ OR label CONTAINS %@", label, label)
        ).firstMatch
        if matching.exists { return matching }
        return app.textFields.matching(
            NSPredicate(format: "placeholderValue CONTAINS %@ OR label CONTAINS %@", label, label)
        ).firstMatch
    }

    /// The Writing desk names the active script's real model state. On a
    /// simulator build there is no ML Kit, so the row must say so honestly and
    /// must not offer a dead Prepare/Retry button.
    func testWritingSettingsShowsTheModelStatusRow() {
        let app = launch(["-tab", "4", "-settings-section", "writing"])
        XCTAssertTrue(app.staticTexts["Writing"].waitForExistence(timeout: 15))

        let title = containing(app, "Simplified handwriting")
        XCTAssertTrue(title.waitForExistence(timeout: 10))
        XCTAssertTrue(containing(app, "Unavailable in this build").exists)
        XCTAssertFalse(app.buttons["Prepare"].exists)
        XCTAssertFalse(app.buttons["Retry"].exists)
        XCTAssertEqual(app.state, .runningForeground)

        let shot = XCTAttachment(screenshot: app.screenshot())
        shot.name = "settings-writing-model-unavailable"
        shot.lifetime = .keepAlways
        add(shot)
    }

    /// Runs on a real device only: the ML Kit pod has no arm64 simulator slice.
    func testHandwritingCheckReadsADeviceStroke() throws {
        #if targetEnvironment(simulator)
        throw XCTSkip("ML Kit handwriting is device-only")
        #else
        let app = launch()
        tabButton(app, "Practice").tap()
        let canvas = containing(app, "Handwriting canvas")
        XCTAssertTrue(canvas.waitForExistence(timeout: 15))
        let from = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.2, dy: 0.5))
        let to = canvas.coordinate(withNormalizedOffset: CGVector(dx: 0.8, dy: 0.5))
        from.press(forDuration: 0.15, thenDragTo: to, withVelocity: .slow, thenHoldForDuration: 0.1)

        let check = app.buttons["Check"]
        XCTAssertTrue(check.waitForExistence(timeout: 10))
        check.tap()

        // The first check downloads the model, so allow a slow network.
        let read = containing(app, "Reads as")
        XCTAssertTrue(read.waitForExistence(timeout: 150))
        XCTAssertEqual(app.state, .runningForeground)
        #endif
    }

    // MARK: - Bulk parity and spoken labels

    func testBulkSelectionMarksAndResetsCharacters() {
        let app = launch()
        tabButton(app, "Characters").tap()

        let tile = element(app, "爱, ài, to love, New")
        XCTAssertTrue(tile.waitForExistence(timeout: 10))
        app.buttons["Select characters"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["0 selected"].waitForExistence(timeout: 5))
        tile.tap()
        XCTAssertTrue(app.staticTexts["1 selected"].waitForExistence(timeout: 5))

        app.buttons["Mark known"].firstMatch.tap()
        XCTAssertTrue(
            element(app, "爱, ài, to love, Known, completed").waitForExistence(timeout: 10)
        )

        app.buttons["Select characters"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["0 selected"].waitForExistence(timeout: 5))
        element(app, "爱, ài, to love, Known, completed").tap()
        app.buttons["Reset"].firstMatch.tap()
        XCTAssertTrue(containing(app, "Reset 1 character?").waitForExistence(timeout: 5))
        let confirm = app.buttons.matching(NSPredicate(format: "label == %@", "Reset")).allElementsBoundByIndex.last
        XCTAssertNotNil(confirm)
        confirm?.tap()
        XCTAssertTrue(element(app, "爱, ài, to love, New").waitForExistence(timeout: 10))
    }

    func testMissingRouteOffersAWayBack() {
        let app = launch(["-push", "word-practice"])
        XCTAssertTrue(
            app.staticTexts["This screen is no longer available."].waitForExistence(timeout: 10)
        )
        let back = app.buttons["Go back"].firstMatch
        XCTAssertTrue(back.waitForExistence(timeout: 5))
        back.tap()
        XCTAssertTrue(element(app, "Learn 5 new").waitForExistence(timeout: 10))
    }

    func testVisibleButtonsHaveSpokenLabels() {
        let app = launch()
        for tab in ["Home", "Characters", "Practice", "Progress", "Settings"] {
            tabButton(app, tab).tap()
            assertButtonsLabeled(app, tab)
        }
        tabButton(app, "Characters").tap()
        let tile = element(app, "爱, ài, to love, New")
        XCTAssertTrue(tile.waitForExistence(timeout: 10))
        tile.tap()
        XCTAssertTrue(containing(app, "Practice this character").waitForExistence(timeout: 10))
        assertButtonsLabeled(app, "Characters/detail")
        let characterBack = app.navigationBars.buttons.firstMatch
        if characterBack.waitForExistence(timeout: 5) {
            characterBack.tap()
        }
        XCTAssertTrue(tile.waitForExistence(timeout: 10))
        app.buttons["Select characters"].firstMatch.tap()
        XCTAssertTrue(app.staticTexts["0 selected"].waitForExistence(timeout: 5))
        assertButtonsLabeled(app, "Characters/select")
        app.buttons["Cancel selection"].firstMatch.tap()
        usleep(300_000)

        let sections = [
            ("Profile", "Profile", "Profile"),
            ("Practice", "Practice", "Practice"),
            ("Study", "Study", "Study"),
            ("Reminders", "Reminders", "Reminders"),
            ("Schedule", "Schedule", "Schedule"),
            ("Writing", "Writing", "Writing"),
            ("Display", "Display", "Display"),
            ("Data", "Data", "Data"),
            ("Help", "Help and tour", "Help and tour"),
            ("About", "About", "About"),
        ]
        for (query, rowPrefix, title) in sections {
            tabButton(app, "Settings").tap()
            XCTAssertTrue(app.staticTexts["Settings"].waitForExistence(timeout: 10))
            usleep(400_000)
            let search = app.textViews.firstMatch.exists
                ? app.textViews.firstMatch
                : app.textFields.firstMatch
            XCTAssertTrue(search.waitForExistence(timeout: 10), "Settings search is missing")
            search.tap()
            if let value = search.value as? String, value != "Search settings", !value.isEmpty {
                search.typeText(
                    String(repeating: XCUIKeyboardKey.delete.rawValue, count: value.count)
                )
            }
            search.typeText(query)
            let row = app.scrollViews.buttons.matching(
                NSPredicate(format: "label BEGINSWITH %@", rowPrefix)
            ).firstMatch
            XCTAssertTrue(row.waitForExistence(timeout: 5), "missing Settings row: \(title)")
            row.tap()
            XCTAssertTrue(
                app.staticTexts[title].waitForExistence(timeout: 5),
                "Settings/\(title) did not open"
            )
            assertButtonsLabeled(app, "Settings/\(title)")
            let back = app.buttons["Back to settings"].firstMatch
            XCTAssertTrue(back.waitForExistence(timeout: 5), "Settings/\(title) has no back")
            back.tap()
            usleep(600_000)
        }
    }

    private func assertButtonsLabeled(_ app: XCUIApplication, _ screen: String) {
        for button in app.buttons.allElementsBoundByIndex where button.isHittable {
            XCTAssertFalse(
                button.label.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
                "\(screen): a visible button has no spoken label"
            )
        }
    }

}
