package com.bassmd.bihua.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.support.ReportDraft
import com.bassmd.bihua.support.ReportFacts
import com.bassmd.bihua.support.ReportKind
import com.bassmd.bihua.support.ReportWriter
import com.bassmd.bihua.ui.theme.BihuaTheme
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
class ReportComposerTest {
    @get:Rule
    val compose = createComposeRule()

    private val facts = ReportFacts(
        versionName = "1.1.2",
        versionCode = 23,
        debug = false,
        platform = "Android 16 (SDK 36)",
        device = "Google Pixel 9",
        course = "Simplified",
        locale = "en_US",
        whenIso = "2026-11-27T10:00:00Z",
    )

    @Test
    fun contentReportShowsScriptCharacterAndCorrectionFields() {
        var copied: String? = null
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ReportComposerScreen(
                    facts = facts,
                    course = "Simplified",
                    onSend = { _, _ -> true },
                    onCopy = {
                        copied = it
                        true
                    },
                    onClose = {},
                )
            }
        }

        compose.onNodeWithText("Copy report").assertIsNotEnabled()
        compose.onNodeWithText("Content looks wrong").performClick()
        compose.onNodeWithText("Script").assertExists()
        compose.onNodeWithText("Character or word").assertExists()
        compose.onNodeWithText("Expected correction").assertExists()

        val fields = compose.onAllNodes(hasSetTextAction())
        fields[2].performTextInput("愛")
        fields[3].performTextInput("to love")

        compose.onNodeWithText("Show preview").performClick()
        compose.onNodeWithText("Kind: Content looks wrong", substring = true).assertExists()
        compose.onNodeWithText("Character or word: 愛", substring = true).assertExists()
        compose.onNodeWithText("Expected correction: to love", substring = true).assertExists()

        compose.onNodeWithText("Copy report").performClick()
        val expected = ReportWriter.build(
            ReportDraft(
                kind = ReportKind.CONTENT,
                script = "Simplified",
                character = "愛",
                correction = "to love",
            ),
            facts,
        )
        assertEquals(expected, copied)
    }

    @Test
    fun savedCrashIsIncludedByDefaultAndPreviewedVerbatim() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ReportComposerScreen(
                    facts = facts,
                    course = "Simplified",
                    onSend = { _, _ -> true },
                    onCopy = { true },
                    onClose = {},
                    crashText = "java.lang.RuntimeException: boom",
                )
            }
        }

        compose.onNodeWithText("Include the saved crash text").assertExists()
        compose.onNodeWithText("Included").assertExists()
        compose.onNodeWithText("Show preview").performClick()
        compose.onNodeWithText("Crash log:", substring = true).assertExists()
        compose.onNodeWithText("java.lang.RuntimeException: boom", substring = true)
            .assertExists()
    }

    @Test
    fun copyConfirmationStaysVisibleInAShortSheet() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                Box(Modifier.fillMaxWidth().height(420.dp)) {
                    ReportComposerScreen(
                        facts = facts,
                        course = "Simplified",
                        onSend = { _, _ -> true },
                        onCopy = { true },
                        onClose = {},
                    )
                }
            }
        }

        val field = compose.onAllNodes(hasSetTextAction())[0]
        field.performTextInput("A week view for the widget.")
        compose.onNodeWithText("Copy report").performClick()
        compose.onNodeWithText("Copied. Paste it wherever you like.")
            .assertIsDisplayed()
    }

    @Test
    fun expandingThePreviewScrollsItIntoViewInAShortSheet() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                Box(Modifier.fillMaxWidth().height(460.dp)) {
                    ReportComposerScreen(
                        facts = facts,
                        course = "Simplified",
                        onSend = { _, _ -> true },
                        onCopy = { true },
                        onClose = {},
                    )
                }
            }
        }
        compose.onAllNodes(hasSetTextAction())[0]
            .performTextInput("A week view for the widget.")
        compose.onNodeWithText("Show preview").performClick()
        compose.onNodeWithText("Preview").assertIsDisplayed()
    }

    @Test
    fun draftWordsAndKindSurviveStateRestoration() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ReportComposerScreen(
                    facts = facts,
                    course = "Simplified",
                    onSend = { _, _ -> true },
                    onCopy = { true },
                    onClose = {},
                )
            }
        }
        compose.onNodeWithText("An idea").performClick()
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("rotation draft")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("rotation draft").assertIsDisplayed()
        compose.onNodeWithText("An idea").assertIsDisplayed()
    }
}
