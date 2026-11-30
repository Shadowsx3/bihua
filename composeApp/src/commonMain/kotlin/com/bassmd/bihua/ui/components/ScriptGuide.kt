package com.bassmd.bihua.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.GridLine
import com.bassmd.bihua.ui.theme.GuideGreen
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Sky

/**
 * A compact field guide to the four courses. It exists because the course
 * names use four writing-system words that a new learner may never have met:
 * kana, kanji, Hangul, and Hanja.
 */
@Composable
fun ScriptGuideDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            val dialogMaxHeight = maxHeight
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = PaperWarm,
                border = BorderStroke(1.dp, GridLine.copy(alpha = 0.55f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(0.94f)
                    .heightIn(max = dialogMaxHeight * 0.96f),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Mint.copy(alpha = 0.24f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Scripts and readings",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDark,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close script guide",
                                tint = InkSoft,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .heightIn(max = dialogMaxHeight * 0.72f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            "Bihua has four courses. These are the writing systems and reading " +
                                "names you will see.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft,
                        )
                        Spacer(Modifier.height(8.dp))
                        ScriptCourseCard(
                            glyph = "简",
                            title = "Simplified Chinese",
                            detail = "Simplified characters, pinyin readings, HSK levels.",
                            accent = Sky,
                        )
                        ScriptCourseCard(
                            glyph = "繁",
                            title = "Traditional Chinese",
                            detail = "Traditional characters, pinyin readings, HSK levels.",
                            accent = Mint,
                        )
                        ScriptCourseCard(
                            glyph = "日",
                            title = "Japanese",
                            detail = "Kanji (Chinese characters) and kana (hiragana, katakana). " +
                                "Romaji is the Latin-letter spelling.",
                            accent = Butter,
                        )
                        ScriptCourseCard(
                            glyph = "한",
                            title = "Korean",
                            detail = "Hangul (the Korean alphabet) and Hanja (Chinese characters). " +
                                "Romaja is the Latin-letter spelling.",
                            accent = Peach,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Terms",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                        Spacer(Modifier.height(2.dp))
                        glossary.forEach { (term, meaning) ->
                            GlossaryRow(term, meaning)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Switch courses any time in Settings → Course.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryAction(
                        text = "Got it",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

/** The settings and onboarding invitation to the script guide. */
@Composable
fun ScriptGuideLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Mint.copy(alpha = 0.12f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Mint.copy(alpha = 0.20f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = GuideGreen,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Kana, kanji, Hangul, Hanja — what are they?",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                )
                Text(
                    "A quick guide to the four courses and their readings.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = InkSoft,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ScriptCourseCard(
    glyph: String,
    title: String,
    detail: String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.20f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    glyph,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                )
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
        }
    }
}

@Composable
private fun GlossaryRow(term: String, meaning: String) {
    val stacked = LocalDensity.current.fontScale > 1.3f
    if (stacked) {
        Column(Modifier.padding(vertical = 3.dp)) {
            Text(term, style = MaterialTheme.typography.labelMedium, color = InkDark)
            Text(meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                term,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
                modifier = Modifier.width(96.dp),
            )
            Text(
                meaning,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private val glossary = listOf(
    "Pinyin" to "The Latin-alphabet reading of Chinese. Tone marks (èr) or numbers (er4).",
    "Kana" to "The Japanese syllabaries: hiragana and katakana. Each sign is a sound.",
    "Kanji" to "Chinese characters used in Japanese. Many have on and kun readings.",
    "Hangul" to "The Korean alphabet. Its blocks are syllables.",
    "Hanja" to "Chinese characters used in Korean.",
    "Romaji / romaja" to "The Latin-letter spelling of Japanese / Korean.",
    "On / kun" to "On is the Chinese-derived reading; kun is native Japanese.",
    "Radical" to "A shared building block inside characters.",
    "HSK / Jōyō" to "HSK is the Chinese proficiency test. Jōyō is the official Japanese kanji list.",
)
