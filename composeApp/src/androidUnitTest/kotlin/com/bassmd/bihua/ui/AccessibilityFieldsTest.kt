package com.bassmd.bihua.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.bassmd.bihua.content.DictionarySource
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.content.WordResult
import com.bassmd.bihua.progress.WordPracticeEntry
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.settings.UserProfile
import com.bassmd.bihua.support.ReportFacts
import com.bassmd.bihua.ui.theme.BihuaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * The App Store review found the shared search fields exposed no AXLabel and
 * that the Settings field consumed the screen at AX5. These targeted checks
 * render the real shared screens at the AX5 scale.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w402dp-h874dp-420dpi")
class AccessibilityFieldsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun atAx5(content: @Composable () -> Unit) {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = LocalDensity.current.density,
                        fontScale = 3.12f,
                    ),
                ) {
                    content()
                }
            }
        }
    }

    private fun settings() {
        atAx5 {
            SettingsScreen(
                settings = AppSettings(),
                profile = UserProfile(),
                versionLabel = "1.0 (1)",
                onSettingsChange = {},
                onProfileChange = {},
                onOpenStudyLists = {},
                onOpenPrivacy = {},
                onOpenTerms = {},
                onOpenSupport = {},
                onStartOver = {},
                onExportBackup = { _, _ -> },
                onImportBackup = {},
            )
        }
    }

    @Test
    fun settingsSearchHasASpokenNameAtAx5() {
        settings()
        compose.onNodeWithContentDescription("Search settings").assertExists()
    }

    @Test
    fun settingsSearchStaysAFieldInsteadOfFillingTheScreen() {
        settings()
        val node = compose.onNodeWithContentDescription("Search settings").fetchSemanticsNode()
        val heightDp = node.boundsInRoot.height / node.layoutInfo.density.density
        assertTrue(
            "AX5 Settings search is ${heightDp}dp tall; it should stay below 120dp",
            heightDp < 120f,
        )
    }

    @Test
    fun charactersSearchHasASpokenNameAtAx5() {
        atAx5 {
            CharactersOverviewScreen(
                mode = StudyMode.SIMPLIFIED,
                characters = emptyList(),
                onOpen = {},
            )
        }
        compose.onNodeWithContentDescription("Search characters").assertExists()
    }

    @Test
    fun theFiveStatusChipsStayOnOneScrollableLineAtAx5() {
        atAx5 {
            CharactersOverviewScreen(
                mode = StudyMode.SIMPLIFIED,
                characters = emptyList(),
                onOpen = {},
            )
        }
        val all = compose.onNodeWithText("All").fetchSemanticsNode().boundsInRoot
        val learning = compose.onNodeWithText("Learning").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "status chips should share one row at AX5 (All top=${all.top}, Learning top=${learning.top})",
            abs(all.top - learning.top) < 2f,
        )
    }

    @Test
    fun dictionarySearchHasASpokenNameAtAx5() {
        atAx5 {
            DictionaryScreen(
                mode = StudyMode.SIMPLIFIED,
                includeMatureContent = false,
                source = EmptyDictionarySource,
            )
        }
        compose.onNodeWithContentDescription("Search dictionary").assertExists()
    }

    @Test
    fun theEmptyReportFieldStillHasASpokenName() {
        atAx5 {
            ReportComposerScreen(
                facts = ReportFacts(
                    versionName = "1.0",
                    versionCode = 1,
                    debug = true,
                    platform = "iOS",
                    device = "Simulator",
                    course = "Simplified",
                    locale = "en",
                    whenIso = "2026-11-28T12:00:00Z",
                ),
                course = "Simplified",
                onSend = { _, _ -> false },
                onCopy = { false },
                onClose = {},
            )
        }
        compose.onNodeWithContentDescription("Your words").assertExists()
    }
}

private object EmptyDictionarySource : DictionarySource {
    override suspend fun searchWords(
        mode: StudyMode,
        query: String,
        limit: Int,
        includeMature: Boolean,
    ): List<WordResult> = emptyList()

    override suspend fun words(
        characterId: String,
        includeMature: Boolean,
    ): List<WordContext> = emptyList()

    override suspend fun recentWordPractice(
        mode: StudyMode,
        limit: Int,
        includeMature: Boolean,
    ): List<WordPracticeEntry> = emptyList()
}
