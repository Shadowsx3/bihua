package com.bassmd.bihua.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bassmd.bihua.ai.InkModelPhase
import com.bassmd.bihua.ai.InkModelStatus
import com.bassmd.bihua.ai.inkModelStatus
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.ThemeMode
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
class InkModelStatusCardTest {
    @get:Rule
    val compose = createComposeRule()

    private fun readyStatus(mode: StudyMode = StudyMode.SIMPLIFIED) = InkModelStatus(
        mode = mode,
        phase = InkModelPhase.READY,
    )

    private fun missingStatus(mode: StudyMode = StudyMode.JAPANESE) =
        inkModelStatus(
            mode = mode,
            available = true,
            ready = false,
            downloading = false,
            failed = false,
        )

    @Test
    fun settingsRowNamesTheActiveScriptAndOffersPrepare() {
        var prepared = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                InkModelStatusCard(
                    status = missingStatus(),
                    onAction = { prepared++ },
                )
            }
        }

        compose.onNodeWithText("Japanese handwriting").assertIsDisplayed()
        compose.onNodeWithText(
            "Not downloaded yet. About 20 MB, once; then it works offline.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Prepare").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, prepared) }
    }

    @Test
    fun aFailureOffersRetry() {
        var retried = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                InkModelStatusCard(
                    status = InkModelStatus(
                        mode = StudyMode.TRADITIONAL,
                        phase = InkModelPhase.FAILED,
                    ),
                    onAction = { retried++ },
                )
            }
        }

        compose.onNodeWithText(
            "The download did not finish. Check your connection and retry.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, retried) }
    }

    @Test
    fun anOfflineFailureSaysWhenToRetry() {
        compose.setContent {
            BihuaTheme(ThemeMode.DARK) {
                InkModelStatusCard(
                    status = InkModelStatus(
                        mode = StudyMode.KOREAN,
                        phase = InkModelPhase.FAILED,
                        offline = true,
                    ),
                    onAction = {},
                )
            }
        }

        compose.onNodeWithText(
            "No connection. Retry when you're online; about 20 MB.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun preparingCannotStartASecondDownload() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                InkModelStatusCard(
                    status = InkModelStatus(
                        mode = StudyMode.SIMPLIFIED,
                        phase = InkModelPhase.PREPARING,
                    ),
                    onAction = {},
                    actionInFlight = true,
                )
            }
        }

        compose.onNodeWithText("Downloading now. About 20 MB, once; then it works offline.")
            .assertIsDisplayed()
        compose.onNodeWithText("Preparing…").assertExists()
    }

    @Test
    fun unavailableBuildShowsNoDeadButton() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                InkModelStatusCard(
                    status = InkModelStatus(
                        mode = StudyMode.SIMPLIFIED,
                        phase = InkModelPhase.UNAVAILABLE,
                    ),
                    onAction = {},
                )
            }
        }

        compose.onNodeWithText(
            "Unavailable in this build: no on-device handwriting engine.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Prepare").assertDoesNotExist()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun readyHasNoActionButStillNamesTheState() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                InkModelStatusCard(status = readyStatus(), onAction = {})
            }
        }

        compose.onNodeWithText("Ready on this device and works offline.").assertIsDisplayed()
        compose.onNodeWithText("Prepare").assertDoesNotExist()
    }
}
