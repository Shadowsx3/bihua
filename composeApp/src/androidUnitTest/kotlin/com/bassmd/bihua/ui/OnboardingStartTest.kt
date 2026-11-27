package com.bassmd.bihua.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.ui.theme.BihuaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-420dpi")
class OnboardingStartTest {
    @get:Rule
    val compose = createComposeRule()

    private fun reachBackupPage() {
        repeat(5) {
            compose.onNodeWithText("Continue", useUnmergedTree = true).performClick()
            compose.waitForIdle()
        }
    }

    @Test
    fun theReaderStartsAfterAScriptIsPickedNotWhenThePageOpens() {
        val previews = mutableListOf<StudyMode>()
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                OnboardingScreen(
                    onFinish = { _, _ -> },
                    onModePreview = { previews += it },
                )
            }
        }

        // Welcome -> script page. Opening the page alone must not start a
        // download for the default script.
        compose.onNodeWithText("Continue", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertTrue("opening the script page started a download", previews.isEmpty())

        compose.onNodeWithText("Japanese", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals(listOf(StudyMode.JAPANESE), previews)
    }

    @Test
    fun theBackupPageExplainsTheManualExportAndImportFlow() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                OnboardingScreen(onFinish = { _, _ -> })
            }
        }

        reachBackupPage()

        compose.onNodeWithText("Keep it safe", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText(
            "No account. Progress stays on this device until you export a backup.",
            useUnmergedTree = true,
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("Step 1").assertIsDisplayed()
        compose.onNodeWithText("Export", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText(
            "Settings → Data → Export",
            useUnmergedTree = true,
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("Step 2")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Save", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText(
            "Save to Google Drive or another Files app.",
            useUnmergedTree = true,
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Step 3")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Import", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Settings → Data → Import", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText(
            "Bihua does not upload your backup; where you save it is " +
                "controlled by you and your file provider.",
            useUnmergedTree = true,
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Restore help", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Open Data settings", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("Later", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("Save it to iCloud Drive", useUnmergedTree = true)
            .assertDoesNotExist()
        compose.onNodeWithText("Back up now", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("Automatic backup", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun theBackupPageScrollsAtLargeTextInsteadOfClipping() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = LocalDensity.current.density,
                        fontScale = 2f,
                    ),
                ) {
                    OnboardingScreen(onFinish = { _, _ -> })
                }
            }
        }

        reachBackupPage()

        compose.onNodeWithText(
            "Bihua does not upload your backup; where you save it is " +
                "controlled by you and your file provider.",
            useUnmergedTree = true,
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Restore help", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Open Data settings", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun theFinalPageCanOpenDataSettings() {
        var opened: OnboardingBackup? = null
        var finished = false
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                OnboardingScreen(
                    onFinish = { _, _ -> finished = true },
                    onOpenDataSettings = { opened = it },
                )
            }
        }

        reachBackupPage()
        compose.onNodeWithText("Open Data settings", useUnmergedTree = true).performClick()
        compose.waitForIdle()

        assertNotNull(opened)
        assertFalse(finished)
    }

    @Test
    fun theFinalPageCanTakeTheTourOrSkipIt() {
        var finished = false
        var startTour = false
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                OnboardingScreen(
                    onFinish = { _, tour ->
                        finished = true
                        startTour = tour
                    },
                )
            }
        }

        reachBackupPage()
        compose.onNodeWithText("Take the tour", useUnmergedTree = true).performClick()
        compose.waitForIdle()

        assertTrue(finished)
        assertTrue(startTour)
    }

    @Test
    fun theFinalPageLaterFinishesWithoutTheTour() {
        var finished = false
        var startTour = true
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                OnboardingScreen(
                    onFinish = { _, tour ->
                        finished = true
                        startTour = tour
                    },
                )
            }
        }

        reachBackupPage()
        compose.onNodeWithText("Later", useUnmergedTree = true).performClick()
        compose.waitForIdle()

        assertTrue(finished)
        assertFalse(startTour)
    }
}
