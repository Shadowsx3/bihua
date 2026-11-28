package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.support.ReportDraft
import com.bassmd.bihua.support.ReportFacts
import com.bassmd.bihua.support.ReportKind
import com.bassmd.bihua.support.ReportWriter
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky
import kotlinx.coroutines.flow.first

/**
 * The report draft that must survive a rotation from the phone shell to the
 * wide shell. It lives above the shell branch in [BihuaApp], so the words and
 * the kind are not recreated when the composition location changes.
 */
@Stable
class ReportDraftState(
    initialKindName: String = ReportKind.PROBLEM.name,
    initialWords: String = "",
) {
    var kindName by mutableStateOf(initialKindName)
    var words by mutableStateOf(initialWords)

    fun reset() {
        kindName = ReportKind.PROBLEM.name
        words = ""
    }

    companion object {
        val Saver = listSaver<ReportDraftState, Any?>(
            save = { listOf(it.kindName, it.words) },
            restore = { saved ->
                ReportDraftState(
                    initialKindName = saved.getOrNull(0) as? String
                        ?: ReportKind.PROBLEM.name,
                    initialWords = (saved.getOrNull(1) as? String).orEmpty(),
                )
            },
        )
    }
}

@Composable
fun rememberReportDraftState(): ReportDraftState =
    rememberSaveable(saver = ReportDraftState.Saver) { ReportDraftState() }

/**
 * The shared report composer used by iOS and Android. It shows the exact report
 * before anything leaves the device: no account, no automatic upload, and no
 * "sent" claim after the share sheet opens. Crash evidence is only offered when
 * the platform really has crash text, so no dead row is drawn.
 */
@Composable
fun ReportComposerScreen(
    facts: ReportFacts,
    course: String,
    onSend: (subject: String, body: String) -> Boolean,
    onCopy: (String) -> Boolean,
    onClose: () -> Unit,
    crashText: String? = null,
    draftState: ReportDraftState? = null,
) {
    val composer = draftState ?: rememberReportDraftState()
    val kindName = composer.kindName
    val words = composer.words
    var script by rememberSaveable(course) { mutableStateOf(course) }
    var character by rememberSaveable { mutableStateOf("") }
    var correction by rememberSaveable { mutableStateOf("") }
    var includeCrash by rememberSaveable(crashText) { mutableStateOf(crashText != null) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val pageScroll = rememberScrollState()
    var previewTopPx by remember { mutableIntStateOf(0) }
    // Expanding the preview below a long form must show the preview header.
    // Scrolling to the very bottom hides it behind the tall report body.
    LaunchedEffect(showPreview) {
        if (!showPreview) return@LaunchedEffect
        snapshotFlow { previewTopPx }.first { it > 0 }
        pageScroll.animateScrollTo(previewTopPx)
    }
    val kind = ReportKind.entries.firstOrNull { it.name == kindName } ?: ReportKind.PROBLEM
    val draft = ReportDraft(
        kind = kind,
        words = words,
        script = script,
        character = character,
        correction = correction,
        crashText = if (includeCrash) crashText else null,
    )
    val body = remember(draft, facts) { ReportWriter.build(draft, facts) }
    val sendable = ReportWriter.isSendable(draft)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(pageScroll),
        ) {
            Text(
                "Tell me what happened, or what would help. The report below is exactly " +
                    "what you copy or share: version, device, course, and your words.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ReportKind.entries.forEach { option ->
                    FilterChip(
                        selected = kind == option,
                        onClick = {
                            composer.kindName = option.name
                            status = null
                        },
                        label = { Text(option.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { showPreview = !showPreview },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (showPreview) "Hide preview" else "Show preview")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = words,
                onValueChange = {
                    composer.words = it
                    status = null
                },
                label = { Text("Your words") },
                placeholder = {
                    Text(
                        if (kind == ReportKind.CONTENT) {
                            "What looks wrong, and what should it say?"
                        } else {
                            "What happened, or what would help."
                        },
                    )
                },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .fieldName("Your words"),
            )
            if (kind == ReportKind.CONTENT) {
                Spacer(Modifier.height(12.dp))
                SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.12f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Content details",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                        Text(
                            "Name the exact script and character or word, then the correction " +
                                "you expect. A teacher can send this without retyping the entry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                        OutlinedTextField(
                            value = script,
                            onValueChange = {
                                script = it
                                status = null
                            },
                            label = { Text("Script") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldName("Script"),
                        )
                        OutlinedTextField(
                            value = character,
                            onValueChange = {
                                character = it
                                status = null
                            },
                            label = { Text("Character or word") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldName("Character or word"),
                        )
                        OutlinedTextField(
                            value = correction,
                            onValueChange = {
                                correction = it
                                status = null
                            },
                            label = { Text("Expected correction") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fieldName("Expected correction"),
                        )
                    }
                }
            }
            if (crashText != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = { includeCrash = !includeCrash },
                    shape = RoundedCornerShape(16.dp),
                    color = if (includeCrash) {
                        Rose.copy(alpha = 0.13f)
                    } else {
                        InkSoft.copy(alpha = 0.07f)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Include the saved crash text",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDark,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            if (includeCrash) "Included" else "Not included",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = InkSoft,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "No account and no automatic upload. Nothing leaves the device until " +
                        "you tap Send or Copy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            Spacer(Modifier.height(10.dp))
            if (showPreview) {
                Spacer(Modifier.height(10.dp))
                SoftCard(
                    Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { previewTopPx = it.positionInParent().y.toInt() },
                    color = Lilac.copy(alpha = 0.14f),
                ) {
                    Column {
                        Text(
                            "Preview",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            body,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = InkDark,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        // Keep the copy/send confirmation outside the scroll area. At 1.5x text
        // or with the keyboard up, the tail of the sheet can sit below the
        // viewport; the learner must still see that the report was copied.
        status?.let { message ->
            Spacer(Modifier.height(4.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            TextButton(onClick = onClose) { Text("Cancel") }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    if (onCopy(body)) {
                        status = "Copied. Paste it wherever you like."
                    } else {
                        status = "Could not copy. Select the preview text instead."
                    }
                },
                enabled = sendable,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Copy report", maxLines = 1)
            }
            Button(
                onClick = {
                    val opened = onSend(ReportWriter.subject(draft), body)
                    status = if (opened) {
                        "The share sheet is open. Nothing is sent until you choose an app."
                    } else {
                        "Could not open a share app. Use Copy to keep the report."
                    }
                },
                enabled = sendable,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Send", maxLines = 1)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
