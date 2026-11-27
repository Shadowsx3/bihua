package com.bassmd.bihua.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.DayActivity
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.progress.ForecastDay
import com.bassmd.bihua.progress.ProgressRange
import com.bassmd.bihua.progress.progressWindow
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.ui.theme.BihuaTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-420dpi")
class ProgressScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate(2026, 11, 27)
    private val window = progressWindow(ProgressRange.WEEK, null, null, today, 4)

    @Test
    fun progressShowsRealRangeControlsAndExports() {
        var picked: ProgressRange? = null
        var exported = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ProgressScreen(
                    mode = StudyMode.SIMPLIFIED,
                    characters = characters(),
                    activity = week(),
                    rangeActivity = week(),
                    window = window,
                    onRangeChange = { picked = it },
                    today = today,
                    forecast = (0 until 7).map { ForecastDay(today, 1) },
                    onOpenCharacter = {},
                    onReview = {},
                    onExportPdf = { exported++ },
                )
            }
        }

        compose.onNodeWithText("Progress").assertIsDisplayed()
        compose.onNodeWithContentDescription("Last 30 days").performClick()
        assertEquals(ProgressRange.MONTH, picked)
        compose.onNodeWithText("Momentum").assertIsDisplayed()
        compose.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasContentDescription("Export progress PDF"))
        compose.onNodeWithContentDescription("Export progress PDF").performClick()
        assertEquals(1, exported)
    }

    @Test
    fun progressEmptyStatesExplainWhatWillFillThem() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ProgressScreen(
                    mode = StudyMode.SIMPLIFIED,
                    characters = listOf(characters().first().copy(status = StudyStatus.NEW)),
                    activity = week().map { it.copy(reviewed = 0, learned = 0) },
                    rangeActivity = week().map { it.copy(reviewed = 0, learned = 0) },
                    window = window,
                    today = today,
                    forecast = (0 until 7).map { ForecastDay(today, 0) },
                    onOpenCharacter = {},
                )
            }
        }

        compose.onNodeWithText("No practice in this window yet. One session starts it.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("No reviews yet. Grade a few characters and this fills in.")
            .performScrollTo().assertIsDisplayed()
    }

    private fun week(): List<DayActivity> = (6 downTo 0).map { ago ->
        DayActivity(today.minus(ago, DateTimeUnit.DAY), reviewed = 7 - ago, learned = 1)
    }

    private fun characters(): List<CharacterEntry> = listOf(
        CharacterEntry(
            id = "ai4",
            character = "爱",
            reading = "ai4",
            meaning = "love",
            mode = StudyMode.SIMPLIFIED,
            level = 1,
            levelLabel = "HSK 1",
            status = StudyStatus.REVIEW,
        ),
        CharacterEntry(
            id = "ba4",
            character = "爸",
            reading = "ba4",
            meaning = "father",
            mode = StudyMode.SIMPLIFIED,
            level = 1,
            levelLabel = "HSK 1",
            status = StudyStatus.KNOWN,
            knownProgress = 2,
        ),
    )
}
