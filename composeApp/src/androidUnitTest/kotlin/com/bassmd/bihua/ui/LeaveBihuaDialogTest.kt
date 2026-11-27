package com.bassmd.bihua.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
class LeaveBihuaDialogTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theRootBackDialogOffersStayAndLeave() {
        var stayed = 0
        var left = 0
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                LeaveBihuaDialog(
                    onStay = { stayed += 1 },
                    onLeave = { left += 1 },
                )
            }
        }

        compose.onNodeWithText("Leave Bihua?").assertExists()
        compose.onNodeWithText("Stay").performClick()
        assertEquals(1, stayed)
        assertEquals(0, left)

        compose.onNodeWithText("Leave").performClick()
        assertEquals(1, left)
    }
}
