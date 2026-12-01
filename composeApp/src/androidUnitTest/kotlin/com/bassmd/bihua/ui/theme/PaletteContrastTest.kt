package com.bassmd.bihua.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Text must stay readable when the palette flips. These are the pairings the
 * app actually uses: body text on paper, soft text on cards, and dark accent
 * text on the pastel action colours.
 */
class PaletteContrastTest {

    private fun luminance(color: Color): Double {
        fun channel(value: Float): Double {
            val c = value.toDouble()
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val first = luminance(a)
        val second = luminance(b)
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }

    private fun assertReadable(name: String, foreground: Color, background: Color, minimum: Double) {
        val ratio = contrast(foreground, background)
        assertTrue("$name is $ratio, expected at least $minimum", ratio >= minimum)
    }

    @Test
    fun lightTextPairsPassWcagAa() {
        assertReadable("ink on paper", LightPalette.inkDark, LightPalette.paper, 4.5)
        assertReadable("soft ink on paper", LightPalette.inkSoft, LightPalette.paper, 4.5)
        assertReadable("soft ink on card", LightPalette.inkSoft, LightPalette.paperWarm, 4.5)
        assertReadable("paper on filled action", LightPalette.paper, LightPalette.inkDark, 4.5)
    }

    @Test
    fun darkTextPairsPassWcagAa() {
        assertReadable("ink on paper", DarkPalette.inkDark, DarkPalette.paper, 4.5)
        assertReadable("soft ink on paper", DarkPalette.inkSoft, DarkPalette.paper, 4.5)
        assertReadable("soft ink on card", DarkPalette.inkSoft, DarkPalette.paperWarm, 4.5)
        assertReadable("paper on filled action", DarkPalette.paper, DarkPalette.inkDark, 4.5)
    }

    @Test
    fun pastelAccentsKeepDarkTextReadable() {
        listOf(Sky, Mint, Lilac, Butter, Peach, Rose).forEach { accent ->
            assertReadable("accent ink on $accent", AccentInk, accent, 4.5)
        }
    }

    /** Semi-transparent accent fills over the current surface. */
    private fun blend(foreground: Color, background: Color, alpha: Float): Color = Color(
        red = foreground.red * alpha + background.red * (1f - alpha),
        green = foreground.green * alpha + background.green * (1f - alpha),
        blue = foreground.blue * alpha + background.blue * (1f - alpha),
        alpha = 1f,
    )

    @Test
    fun darkPillFillsKeepLightTextReadable() {
        // Pill caps translucent accent fills at 0.40 in dark mode.
        listOf(Sky, Mint, Lilac, Butter, Peach, Rose).forEach { accent ->
            val fill = blend(accent, DarkPalette.paperWarm, 0.40f)
            assertReadable("dark pill ink on $accent", DarkPalette.inkDark, fill, 4.5)
        }
    }

    @Test
    fun darkSelectedCardsKeepSecondaryTextReadable() {
        // Selected tiles switch their secondary text to InkDark, not InkSoft.
        val fill = blend(Sky, DarkPalette.paperWarm, 0.45f)
        assertReadable("primary text on selected dark card", DarkPalette.inkDark, fill, 4.5)
        assertReadable("light selection on dark paper", Sky, DarkPalette.paperWarm, 3.0)
    }

    @Test
    fun accentTextOnCardsPasses() {
        assertReadable("SkyDeep on light card", SkyDeep, LightPalette.paperWarm, 4.5)
        assertReadable("SkyLight on dark card", SkyLight, DarkPalette.paperWarm, 4.5)
        assertReadable("ButterDeep on light card", ButterDeep, LightPalette.paperWarm, 4.5)
        assertReadable("ButterInk on dark card", Butter, DarkPalette.paperWarm, 4.5)
    }

    @Test
    fun disabledPrimaryActionsKeepReadableLabels() {
        listOf(Sky, Mint, Lilac, Butter, Peach, Rose, Gem).forEach { accent ->
            val darkFill = blend(accent, DarkPalette.paper, 0.35f)
            val darkInk = blend(DarkPalette.inkDark, darkFill, 0.78f)
            assertReadable("dark disabled label on $accent", darkInk, darkFill, 4.5)
            val lightFill = blend(accent, LightPalette.paper, 0.35f)
            assertReadable("light disabled label on $accent", LightPalette.inkSoft, lightFill, 4.5)
        }
    }

    @Test
    fun dictionaryReadingInkFlipsWithTheTheme() {        assertReadable("SkyDeep reading on light paper", SkyDeep, LightPalette.paper, 4.5)
        assertReadable("SkyLight reading on dark paper", SkyLight, DarkPalette.paper, 4.5)
    }

    @Test
    fun inactiveKnownDotRingIsVisible() {
        val lightRing = blend(LightPalette.inkSoft, LightPalette.paper, 0.8f)
        val darkRing = blend(DarkPalette.inkSoft, DarkPalette.paper, 0.8f)
        assertReadable("light inactive dot ring", lightRing, LightPalette.paper, 3.0)
        assertReadable("dark inactive dot ring", darkRing, DarkPalette.paper, 3.0)
    }
}
