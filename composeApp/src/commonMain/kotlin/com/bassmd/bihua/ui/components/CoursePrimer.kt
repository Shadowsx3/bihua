package com.bassmd.bihua.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Sky

/**
 * The short explanation shown on the course page and in the course setting.
 * It names the writing system and the reading notation before the first card,
 * so "pinyin", "kana", "kanji", "Hangul", and "Hanja" are not assumed.
 */
@Composable
fun CoursePrimer(
    mode: StudyMode,
    modifier: Modifier = Modifier,
    title: String = "Before you start",
) {
    val accent = when (mode) {
        StudyMode.SIMPLIFIED -> Sky
        StudyMode.TRADITIONAL -> Mint
        StudyMode.JAPANESE -> Butter
        StudyMode.KOREAN -> Peach
    }
    var showToneGuide by remember { mutableStateOf(false) }
    var showScriptGuide by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
            )
            Text(
                primerText(mode),
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL) {
                    TextButton(onClick = { showToneGuide = true }) { Text("Tone guide") }
                }
                TextButton(onClick = { showScriptGuide = true }) { Text("Script guide") }
            }
        }
    }
    if (showToneGuide) {
        ToneGuideDialog(onDismiss = { showToneGuide = false })
    }
    if (showScriptGuide) {
        ScriptGuideDialog(onDismiss = { showScriptGuide = false })
    }
}

private fun primerText(mode: StudyMode): String = when (mode) {
    StudyMode.SIMPLIFIED ->
        "Chinese characters, read with pinyin. Pinyin is the Latin-alphabet spelling: " +
            "èr or er4. The number is the tone (1–4; 5 is neutral). HSK is the standard " +
            "proficiency ladder. Simplified characters are used in mainland China."
    StudyMode.TRADITIONAL ->
        "Chinese characters in traditional forms, used in Taiwan and Hong Kong. Pinyin is " +
            "the Latin-alphabet reading; the number is the tone (1–4; 5 is neutral). HSK is " +
            "the proficiency ladder."
    StudyMode.JAPANESE ->
        "Kanji are the Chinese characters used in Japanese. Kana are the two Japanese " +
            "syllabaries, hiragana and katakana. Romaji is the Latin-letter spelling. " +
            "On readings are Chinese-derived; kun readings are native Japanese."
    StudyMode.KOREAN ->
        "Hangul is the Korean alphabet. Hanja are the Chinese characters used in Korean. " +
            "Romaja is the Latin-letter spelling. Hanja readings are written in Hangul."
}
