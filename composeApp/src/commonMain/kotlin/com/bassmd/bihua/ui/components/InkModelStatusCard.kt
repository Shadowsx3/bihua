package com.bassmd.bihua.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.ai.InkModelPhase
import com.bassmd.bihua.ai.InkModelStatus
import com.bassmd.bihua.ui.theme.ButterDeep
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.MintDeep
import com.bassmd.bihua.ui.theme.SkyDeep

/** The one-line title shared by the Settings card and the practice note. */
fun inkModelStatusTitle(status: InkModelStatus): String =
    "${status.mode.label} handwriting"

/**
 * Plain-language state. No phase claims a download that is not running, and
 * an unavailable build says so instead of showing an empty Ready row.
 */
fun inkModelStatusDetail(status: InkModelStatus): String = when (status.phase) {
    InkModelPhase.UNAVAILABLE ->
        "Unavailable in this build: no on-device handwriting engine."
    InkModelPhase.READY ->
        "Ready on this device and works offline."
    InkModelPhase.PREPARING ->
        "Downloading now. About 20 MB, once; then it works offline."
    InkModelPhase.FAILED -> if (status.offline) {
        "No connection. Retry when you're online; about 20 MB."
    } else {
        "The download did not finish. Check your connection and retry."
    }
    InkModelPhase.NOT_READY ->
        "Not downloaded yet. About 20 MB, once; then it works offline."
}

/** A short, stable description for tests and assistive technology. */
fun inkModelStatusDescription(status: InkModelStatus): String =
    "${inkModelStatusTitle(status)}: ${inkModelStatusDetail(status)}"

private fun phaseIcon(status: InkModelStatus): ImageVector = when (status.phase) {
    InkModelPhase.UNAVAILABLE -> Icons.Rounded.CloudOff
    InkModelPhase.READY -> Icons.Rounded.CloudDone
    InkModelPhase.PREPARING -> Icons.Rounded.CloudDownload
    InkModelPhase.FAILED -> Icons.Rounded.ErrorOutline
    InkModelPhase.NOT_READY -> Icons.Rounded.AutoAwesome
}

@Composable
private fun phaseTint(status: InkModelStatus): Color = when (status.phase) {
    InkModelPhase.READY -> MintDeep
    InkModelPhase.PREPARING -> SkyDeep
    InkModelPhase.FAILED -> ButterDeep
    InkModelPhase.UNAVAILABLE -> InkSoft
    InkModelPhase.NOT_READY -> SkyDeep
}

/**
 * The real model status for the active script, with a Prepare or Retry action.
 * Both platforms pass the same [InkModelStatus], so this row can only show
 * what the downloader actually reported. There is no button when the build
 * cannot download, and no disabled "Ready" placeholder.
 */
@Composable
fun InkModelStatusCard(
    status: InkModelStatus,
    onAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actionInFlight: Boolean = false,
) {
    val tint = phaseTint(status)
    SoftCard(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .semantics { contentDescription = inkModelStatusDescription(status) },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ModelIconWell(tint) {
                    if (status.isPreparing || actionInFlight) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = tint,
                        )
                    } else {
                        Icon(
                            phaseIcon(status),
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        inkModelStatusTitle(status),
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Ink check, review evidence, draw search, and the spell road.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                inkModelStatusDetail(status),
                style = MaterialTheme.typography.bodySmall,
                color = if (status.phase == InkModelPhase.UNAVAILABLE) InkSoft else InkDark,
            )
            val label = status.actionLabel
            val busy = actionInFlight || status.isPreparing
            if (onAction != null && (label != null || busy)) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAction,
                    enabled = !busy,
                    shape = CircleShape,
                    modifier = Modifier.widthIn(min = 112.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (busy) "Preparing…" else label.orEmpty())
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "A reading can miss; you choose the grade. The model is optional and never blocks practice.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
}

/**
 * A compact version for practice pages: one line of state plus an inline
 * Prepare/Retry action. Hidden when the model is ready.
 */
@Composable
fun InkModelStatusNote(
    status: InkModelStatus,
    onAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actionInFlight: Boolean = false,
) {
    if (status.phase == InkModelPhase.READY) return
    val tint = phaseTint(status)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = inkModelStatusDescription(status) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (status.isPreparing || actionInFlight) {
            CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                strokeWidth = 2.dp,
                color = tint,
            )
        } else {
            Icon(
                phaseIcon(status),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            inkModelStatusDetail(status),
            style = MaterialTheme.typography.labelSmall,
            color = InkSoft,
            modifier = Modifier.weight(1f),
        )
        val label = status.actionLabel
        val busy = actionInFlight || status.isPreparing
        if (onAction != null && (label != null || busy)) {
            OutlinedButton(
                onClick = onAction,
                enabled = !busy,
                shape = CircleShape,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 12.dp,
                    vertical = 4.dp,
                ),
            ) {
                Text(
                    if (busy) "Preparing…" else label.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun ModelIconWell(tint: Color, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(tint.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) { content() }
}
