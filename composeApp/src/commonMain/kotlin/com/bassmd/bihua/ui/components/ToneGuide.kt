package com.bassmd.bihua.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.ButterDeep
import com.bassmd.bihua.ui.theme.GridLine
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.LocalBihuaPalette
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.MintDeep
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.PeachDeep
import com.bassmd.bihua.ui.theme.Sky
import com.bassmd.bihua.ui.theme.SkyDeep
import com.bassmd.bihua.ui.theme.SkyInk
import com.bassmd.bihua.ui.theme.SkyLight

/**
 * The small guide shown from Settings and from a numbered pronunciation answer.
 * It is deliberately a reading card, not a manual: five short rows, the same
 * `mā má mǎ mà ma` scale every pinyin chart uses, and one worked example.
 */
@Composable
fun ToneGuideDialog(onDismiss: () -> Unit) {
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
                    .heightIn(max = dialogMaxHeight * 0.94f),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Butter.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Pinyin tones",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDark,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close tone guide",
                                tint = InkSoft,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .heightIn(max = dialogMaxHeight * 0.60f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            "Tone marks (èr) and numbers (er4) are the same reading. " +
                                "The number is the tone.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft,
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Peach.copy(alpha = 0.16f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "er4 = èr",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkDark,
                                    )
                                    Text(
                                        "4 is the fourth tone: falling.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSoft,
                                    )
                                }
                                InkSeal(text = "声", size = 30.dp, rotation = -6f)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        toneRows.forEach { row ->
                            ToneGuideRow(row)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Change the style in Settings → Display → Pinyin readings.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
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

/**
 * The settings-row invitation. It answers the question before the tap, then
 * opens the full guide for the tone shapes.
 */
@Composable
fun ToneGuideLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Sky.copy(alpha = 0.10f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Sky.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.HelpOutline,
                    contentDescription = null,
                    tint = SkyInk,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "What do the numbers mean?",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                )
                Text(
                    "1–4 are tones; 5 is neutral. See the shapes.",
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
private fun ToneGuideRow(row: ToneRowSpec) {
    val palette = LocalBihuaPalette.current
    val toneColor = when (row.tone) {
        1 -> if (palette.isDark) SkyLight else SkyDeep
        2 -> if (palette.isDark) Mint else MintDeep
        3 -> if (palette.isDark) Butter else ButterDeep
        4 -> if (palette.isDark) Peach else PeachDeep
        else -> palette.inkSoft
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(toneColor.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                row.number,
                style = MaterialTheme.typography.labelLarge,
                color = toneColor,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        ToneContour(
            tone = row.tone,
            color = toneColor,
            modifier = Modifier.size(54.dp, 26.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    row.example,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    row.numbered,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            Text(
                row.label,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun ToneContour(
    tone: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val width = size.width
        val height = size.height
        val path = Path()
        when (tone) {
            1 -> {
                path.moveTo(width * 0.08f, height * 0.30f)
                path.lineTo(width * 0.92f, height * 0.30f)
            }
            2 -> {
                path.moveTo(width * 0.08f, height * 0.78f)
                path.cubicTo(
                    width * 0.36f,
                    height * 0.72f,
                    width * 0.64f,
                    height * 0.38f,
                    width * 0.92f,
                    height * 0.24f,
                )
            }
            3 -> {
                path.moveTo(width * 0.08f, height * 0.42f)
                path.cubicTo(
                    width * 0.24f,
                    height * 0.86f,
                    width * 0.54f,
                    height * 0.86f,
                    width * 0.72f,
                    height * 0.54f,
                )
                path.quadraticBezierTo(
                    width * 0.84f,
                    height * 0.30f,
                    width * 0.92f,
                    height * 0.34f,
                )
            }
            4 -> {
                path.moveTo(width * 0.08f, height * 0.24f)
                path.cubicTo(
                    width * 0.34f,
                    height * 0.38f,
                    width * 0.66f,
                    height * 0.66f,
                    width * 0.92f,
                    height * 0.80f,
                )
            }
            else -> {
                path.moveTo(width * 0.28f, height * 0.55f)
                path.lineTo(width * 0.72f, height * 0.55f)
            }
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.92f),
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = if (tone == 5) {
                    PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx()))
                } else {
                    null
                },
            ),
        )
    }
}

private data class ToneRowSpec(
    val number: String,
    val example: String,
    val numbered: String,
    val label: String,
    val tone: Int,
)

private val toneRows = listOf(
    ToneRowSpec("1", "mā", "ma1", "High and flat", 1),
    ToneRowSpec("2", "má", "ma2", "Rising", 2),
    ToneRowSpec("3", "mǎ", "ma3", "Dips, then rises", 3),
    ToneRowSpec("4", "mà", "ma4", "Falling", 4),
    ToneRowSpec("5", "ma", "ma5", "Neutral and quick", 5),
)
