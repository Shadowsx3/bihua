package com.bassmd.bihua.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bassmd.bihua.ContentFailureBanner
import com.bassmd.bihua.ContentFailureState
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
class ContentFailureTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun failedReloadKeepsThePreviousCourseAndOffersRetry() {
        var retries = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ContentFailureBanner(
                    message = "The bundled content for Simplified could not be read.",
                    onRetry = { retries += 1 },
                )
            }
        }

        compose.onNodeWithText("Showing the previous course").assertExists()
        compose.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun aFirstLoadFailureExplainsThatContentDidNotLoad() {
        var retries = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ContentFailureState(
                    message = "The bundled content for Simplified could not be read.",
                    onRetry = { retries += 1 },
                )
            }
        }

        compose.onNodeWithText("Content didn't load").assertExists()
        compose.onNodeWithText(
            "The bundled content for Simplified could not be read.",
        ).assertExists()
        compose.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }
}
