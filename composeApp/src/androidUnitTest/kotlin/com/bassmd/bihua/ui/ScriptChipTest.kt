package com.bassmd.bihua.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.ui.theme.BihuaTheme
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
class ScriptChipTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun compactScriptChipsHaveEnglishLabelsAnd48DpTargets() {
        compose.setContent {
            BihuaTheme(ThemeMode.LIGHT) {
                ModeSwitch(mode = StudyMode.SIMPLIFIED, onModeChange = {}, compact = true)
            }
        }

        listOf(
            "Simplified" to "SC",
            "Traditional" to "TC",
            "Japanese" to "JP",
            "Korean" to "KR",
        ).forEach { (spoken, code) ->
            val chip = compose.onNodeWithContentDescription(spoken).fetchSemanticsNode()
            val density = chip.layoutInfo.density.density
            assertTrue(
                "$spoken chip is ${chip.boundsInRoot.height / density}dp tall",
                chip.boundsInRoot.height >= 48.dp.value * density,
            )
            assertTrue(
                "$spoken chip is ${chip.boundsInRoot.width / density}dp wide",
                chip.boundsInRoot.width >= 48.dp.value * density,
            )
            compose.onNodeWithText(code, useUnmergedTree = true).assertExists()
        }
    }
}
