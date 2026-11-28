package com.bassmd.bihua.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Apple caps its largest title styles around the AX3 metrics while body text
 * keeps growing to AX5. Without the same cap a 30sp display heading becomes
 * 94sp at AX5 and breaks a single word across three lines. These are the caps
 * used by the shared screens; body copy still follows the system scale.
 */
const val DISPLAY_TEXT_MAX_SCALE = 1.6f
const val HEADING_TEXT_MAX_SCALE = 1.8f
const val FIELD_TEXT_MAX_SCALE = 1.8f

/**
 * A display or heading style clamped to [maxScale]. The base size is kept
 * unchanged when the system is at or below the cap, so normal type is untouched.
 */
@Composable
fun cappedTextStyle(style: TextStyle, maxScale: Float): TextStyle {
    val fontScale = LocalDensity.current.fontScale
    if (fontScale <= maxScale) return style
    val factor = maxScale / fontScale
    return style.copy(
        fontSize = style.fontSize.scaledBy(factor),
        lineHeight = style.lineHeight.scaledBy(factor),
    )
}

/**
 * Wrap text so lines break at word boundaries instead of inside a word when a
 * heading is too wide for the column.
 */
fun TextStyle.wordBoundaryWrap(): TextStyle = copy(lineBreak = LineBreak.Paragraph)

/**
 * Caps every sp inside [content] while leaving dp sizes alone. Used for form
 * fields: at AX5 an uncapped single-line field grows past 180dp and consumes the
 * screen, while the field still needs a comfortably large label.
 */
@Composable
fun CappedFontScale(maxScale: Float, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale.coerceAtMost(maxScale),
        ),
        content = content,
    )
}

/**
 * The spoken name for a shared text field. Visible placeholders stay in place;
 * this only gives VoiceOver and TalkBack an AXLabel for the control.
 */
fun Modifier.fieldName(label: String): Modifier = semantics {
    contentDescription = label
}

private fun TextUnit.scaledBy(factor: Float): TextUnit =
    if (this == TextUnit.Unspecified) this else (value * factor).sp
