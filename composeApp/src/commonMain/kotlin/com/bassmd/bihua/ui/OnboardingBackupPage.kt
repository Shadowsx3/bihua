package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.ui.components.QuietAction
import com.bassmd.bihua.ui.theme.AccentInk
import com.bassmd.bihua.ui.theme.GuideGreen
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky
import com.bassmd.bihua.ui.theme.SkyInk

/**
 * The last first-run page. It teaches the real manual backup flow: export from
 * Settings, save the file in the platform's own Files provider, then
 * import it on the new device. Nothing here uploads, signs in, watches a
 * folder, or offers an automatic backup. The primary action stays outside this
 * page so both platforms can open the real Data settings section, with Later
 * beside it.
 */
@Composable
fun OnboardingBackupPage(
    saveTarget: String = "iCloud Drive",
    saveDetail: String = "or another Files location",
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val ink = InkDark
    val softInk = InkSoft
    Column(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BackupKeepsake()
        Spacer(Modifier.height(10.dp))
        Text(
            "Keep it safe",
            style = MaterialTheme.typography.headlineMedium,
            color = ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "No account. Progress stays on this device until you export a backup.",
            style = MaterialTheme.typography.bodyLarge,
            color = softInk,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = PaperWarm,
            border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.18f)),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                BackupStep(
                    number = 1,
                    title = "Export",
                    body = "Save your progress as one file.",
                    path = "Settings → Data → Export",
                    icon = Icons.Rounded.CloudUpload,
                    accent = Sky,
                    iconTint = SkyInk,
                )
                BackupStep(
                    number = 2,
                    title = "Save",
                    saveTarget = saveTarget,
                    saveDetail = saveDetail,
                    icon = Icons.Rounded.Cloud,
                    accent = Mint,
                    iconTint = GuideGreen,
                )
                BackupStep(
                    number = 3,
                    title = "Import",
                    body = "Install Bihua on the new device, then pick that file.",
                    path = "Settings → Data → Import",
                    icon = Icons.Rounded.CloudDownload,
                    accent = Sky,
                    iconTint = SkyInk,
                    last = true,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Mint.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = Mint.copy(alpha = 0.22f)) {
                    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = GuideGreen,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Bihua does not upload your backup; where you save it is " +
                        "controlled by you and your file provider.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        QuietAction(
            text = "Restore help",
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            onClick = { uriHandler.openUri("https://shadowsx3.github.io/bihua/support.html") },
        )
    }
}

/** A small paper, cloud, and seal keepsake. Decorative, never spoken. */
@Composable
private fun BackupKeepsake() {
    val paper = PaperWarm
    val ink = InkSoft
    val warmPaper = Paper
    Canvas(Modifier.size(width = 138.dp, height = 100.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = Mint.copy(alpha = 0.16f),
            radius = h * 0.46f,
            center = Offset(w * 0.30f, h * 0.50f),
        )
        drawCircle(
            color = Sky.copy(alpha = 0.12f),
            radius = h * 0.38f,
            center = Offset(w * 0.74f, h * 0.44f),
        )

        // The backup sheet.
        val sheetLeft = w * 0.16f
        val sheetTop = h * 0.12f
        val sheetWidth = w * 0.36f
        val sheetHeight = h * 0.72f
        drawRoundRect(
            color = warmPaper,
            topLeft = Offset(sheetLeft, sheetTop),
            size = Size(sheetWidth, sheetHeight),
            cornerRadius = CornerRadius(9.dp.toPx()),
        )
        drawRoundRect(
            color = ink.copy(alpha = 0.35f),
            topLeft = Offset(sheetLeft, sheetTop),
            size = Size(sheetWidth, sheetHeight),
            cornerRadius = CornerRadius(9.dp.toPx()),
            style = Stroke(width = 1.4.dp.toPx()),
        )
        // Text lines.
        repeat(3) { index ->
            val y = sheetTop + sheetHeight * (0.27f + index * 0.13f)
            drawLine(
                color = ink.copy(alpha = 0.42f),
                start = Offset(sheetLeft + sheetWidth * 0.18f, y),
                end = Offset(sheetLeft + sheetWidth * (0.82f - index * 0.10f), y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        // A mint seal says the copy is safe.
        val seal = Offset(sheetLeft + sheetWidth * 0.72f, sheetTop + sheetHeight * 0.76f)
        drawCircle(color = paper, radius = 11.dp.toPx(), center = seal)
        drawCircle(color = Mint, radius = 9.dp.toPx(), center = seal)
        val check = Path().apply {
            moveTo(seal.x - 4.2.dp.toPx(), seal.y + 0.2.dp.toPx())
            lineTo(seal.x - 1.1.dp.toPx(), seal.y + 3.3.dp.toPx())
            lineTo(seal.x + 4.4.dp.toPx(), seal.y - 3.2.dp.toPx())
        }
        drawPath(
            path = check,
            color = AccentInk,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
        )

        // The cloud holds the copy.
        val cloudX = w * 0.74f
        val cloudY = h * 0.40f
        drawCircle(color = Sky.copy(alpha = 0.92f), radius = w * 0.070f, center = Offset(cloudX - w * 0.060f, cloudY))
        drawCircle(color = Sky.copy(alpha = 0.92f), radius = w * 0.088f, center = Offset(cloudX, cloudY - h * 0.045f))
        drawCircle(color = Sky.copy(alpha = 0.92f), radius = w * 0.062f, center = Offset(cloudX + w * 0.060f, cloudY + h * 0.005f))
        drawRoundRect(
            color = Sky.copy(alpha = 0.92f),
            topLeft = Offset(cloudX - w * 0.128f, cloudY),
            size = Size(w * 0.256f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f),
        )

        // Three quiet dots carry the file from the sheet to the cloud.
        repeat(3) { index ->
            drawCircle(
                color = ink.copy(alpha = 0.35f - index * 0.07f),
                radius = 1.8.dp.toPx(),
                center = Offset(
                    x = w * (0.57f + index * 0.045f),
                    y = h * (0.57f - index * 0.035f),
                ),
            )
        }
    }
}

@Composable
private fun BackupStep(
    number: Int,
    title: String,
    body: String? = null,
    icon: ImageVector,
    accent: Color,
    iconTint: Color,
    path: String? = null,
    saveTarget: String? = null,
    saveDetail: String? = null,
    last: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Column(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
                modifier = Modifier
                    .defaultMinSize(minWidth = 34.dp, minHeight = 34.dp)
                    .clearAndSetSemantics { contentDescription = "Step $number" },
            ) {
                Box(
                    Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$number",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (!last) {
                Box(
                    Modifier
                        .weight(1f)
                        .width(2.dp)
                        .padding(vertical = 1.dp)
                        .background(InkSoft.copy(alpha = 0.24f), CircleShape),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (last) 0.dp else 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            if (body != null) {
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                )
            }
            if (saveTarget != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Save to $saveTarget${saveDetail?.let { " $it" }.orEmpty()}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDark,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (path != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Paper,
                    border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        path,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    )
                }
            }
        }
    }
}
