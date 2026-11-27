@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.bassmd.bihua.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.progress.MemoryLevel
import com.bassmd.bihua.ui.displayReading
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.ButterTint
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky

/**
 * One place to see and undo the study tools: study list, pins, one-day skips,
 * permanent suspensions, and manual memory levels. They are written from a
 * character's detail pane, which makes them easy to forget: the sheet is the
 * only surface that shows the whole set, and the only way to clear it.
 *
 * The screen is shared. Each platform supplies the real store callbacks, so
 * Android's SQLite cards and iOS's local progress file behave the same here.
 */
@Composable
fun StudyToolsSheet(
    mode: StudyMode,
    preparingInk: Boolean = false,
    studyList: List<CharacterEntry>,
    pinned: List<CharacterEntry>,
    skipped: List<CharacterEntry>,
    suspended: List<CharacterEntry>,
    onStudyList: () -> Unit,
    onRemoveFromStudyList: (CharacterEntry) -> Unit,
    onClearStudyList: () -> Unit,
    onUnpin: (CharacterEntry) -> Unit,
    onResume: (CharacterEntry) -> Unit,
    onResumeAll: () -> Unit,
    onResumeSuspended: (CharacterEntry) -> Unit,
    onResumeAllSuspended: () -> Unit,
    onOpenCharacter: (CharacterEntry) -> Unit,
    activeListName: String = "",
    memoryLevels: Map<String, MemoryLevel> = emptyMap(),
    onSetMemoryLevel: ((CharacterEntry, MemoryLevel?) -> Unit)? = null,
    onDrillList: (() -> Unit)? = null,
    onPaperList: (() -> Unit)? = null,
    onOpenStudyLists: () -> Unit = {},
    onOpenQuest: () -> Unit = {},
    onOpenMnemonicStudio: (() -> Unit)? = null,
    onOpenWorksheet: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperWarm,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
        ) {
            Text("Study tools", style = MaterialTheme.typography.headlineSmall, color = InkDark)
            Text(
                "${mode.label} course. Study lists, pins, and skips follow the script you set them in.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(Modifier.height(14.dp))
            Surface(
                onClick = onOpenQuest,
                enabled = !preparingInk,
                shape = RoundedCornerShape(16.dp),
                color = Mint.copy(alpha = if (preparingInk) 0.10f else 0.18f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = InkDark.copy(alpha = if (preparingInk) 0.4f else 1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Spell quest",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark.copy(alpha = if (preparingInk) 0.4f else 1f),
                        )
                        Text(
                            "An endless road · write to cast, nothing graded",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    if (!preparingInk) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkSoft)
                    }
                }
            }

            onOpenMnemonicStudio?.let { openStudio ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = openStudio,
                    shape = RoundedCornerShape(16.dp),
                    color = Lilac.copy(alpha = 0.18f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = InkDark)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Mnemonic palace", style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text(
                                "A picture for a stubborn character",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkSoft)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = onOpenStudyLists,
                shape = RoundedCornerShape(16.dp),
                color = Sky.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.FormatListBulleted, contentDescription = null, tint = InkDark)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Named study lists", style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Text(
                            "Characters and words · presets, import, export",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkSoft)
                }
            }

            onOpenWorksheet?.let { openWorksheet ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = openWorksheet,
                    shape = RoundedCornerShape(16.dp),
                    color = ButterTint(0.24f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, tint = InkDark)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Character PDF", style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text(
                                "A4 or Letter · trace, write, print",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = InkSoft)
                    }
                }
            }

            StudyToolSection(
                title = "Study list",
                count = studyList.size,
                empty = "No characters yet. Add one from any character's detail pane to practice it outside the schedule.",
                subtitle = activeListName.takeIf { it.isNotBlank() }?.let { "Active: $it" },
                actions = {
                    if (studyList.isNotEmpty()) {
                        TextButton(onClick = onClearStudyList) { Text("Clear") }
                        TextButton(onClick = onStudyList) { Text("Study") }
                        onDrillList?.let { TextButton(onClick = it) { Text("Drill") } }
                        onPaperList?.let { TextButton(onClick = it) { Text("Paper") } }
                    }
                },
            ) {
                studyList.forEach { entry ->
                    StudyToolRow(
                        entry = entry,
                        action = "Remove",
                        level = memoryLevels[entry.id],
                        onAction = { onRemoveFromStudyList(entry) },
                        onOpen = { onOpenCharacter(entry) },
                    )
                }
            }

            onSetMemoryLevel?.let { setLevel ->
                StudyToolSection(
                    title = "Memory levels",
                    count = studyList.size,
                    empty = "Add a character to the list to set how solid it feels.",
                ) {
                    studyList.forEach { entry ->
                        MemoryLevelRow(
                            entry = entry,
                            level = memoryLevels[entry.id],
                            onSet = { level -> setLevel(entry, level) },
                        )
                    }
                }
            }

            StudyToolSection(
                title = "Pinned",
                count = pinned.size,
                empty = "Nothing pinned. Pin a character to put it at the front of today's queue.",
            ) {
                pinned.forEach { entry ->
                    StudyToolRow(
                        entry = entry,
                        action = "Unpin",
                        level = memoryLevels[entry.id],
                        onAction = { onUnpin(entry) },
                        onOpen = { onOpenCharacter(entry) },
                    )
                }
            }

            StudyToolSection(
                title = "Skipped today",
                count = skipped.size,
                empty = "Nothing skipped today. Skip a character to leave it out until the next day.",
                actions = {
                    if (skipped.isNotEmpty()) {
                        TextButton(onClick = onResumeAll) { Text("Resume all") }
                    }
                },
            ) {
                skipped.forEach { entry ->
                    StudyToolRow(
                        entry = entry,
                        action = "Resume",
                        level = memoryLevels[entry.id],
                        onAction = { onResume(entry) },
                        onOpen = { onOpenCharacter(entry) },
                    )
                }
            }

            StudyToolSection(
                title = "Suspended",
                count = suspended.size,
                empty = "Nothing suspended. Use Skip always when a character should stay out until you bring it back.",
                actions = {
                    if (suspended.isNotEmpty()) {
                        TextButton(onClick = onResumeAllSuspended) { Text("Resume all") }
                    }
                },
            ) {
                suspended.forEach { entry ->
                    StudyToolRow(
                        entry = entry,
                        action = "Resume",
                        level = memoryLevels[entry.id],
                        onAction = { onResumeSuspended(entry) },
                        onOpen = { onOpenCharacter(entry) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "A one-day skip ends at your day boundary. A suspended character stays out until you resume it. " +
                    "Memory and XP are not changed by pinning, skipping, or the list.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun StudyToolSection(
    title: String,
    count: Int,
    empty: String,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {},
    rows: @Composable () -> Unit,
) {
    Spacer(Modifier.height(22.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = InkSoft)
            }
        }
        if (count > 0) {
            Text("$count", style = MaterialTheme.typography.labelLarge, color = InkSoft)
        }
        actions()
    }
    Spacer(Modifier.height(6.dp))
    if (count == 0) {
        Text(empty, style = MaterialTheme.typography.bodySmall, color = InkSoft)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { rows() }
    }
}

@Composable
private fun StudyToolRow(
    entry: CharacterEntry,
    action: String,
    level: MemoryLevel?,
    onAction: () -> Unit,
    onOpen: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Paper,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = PaperWarm) {
                Text(
                    entry.character,
                    fontSize = 26.sp,
                    color = InkDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    displayReading(entry.reading, entry.mode).ifBlank { entry.meaning },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.reading.isNotBlank() && entry.meaning.isNotBlank()) {
                    Text(
                        entry.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                level?.let {
                    Text(
                        it.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
            TextButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun MemoryLevelRow(
    entry: CharacterEntry,
    level: MemoryLevel?,
    onSet: (MemoryLevel?) -> Unit,
) {
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Paper,
    ) {
        val chips: @Composable () -> Unit = {
            LevelChip("Auto", selected = level == null, onClick = { onSet(null) })
            MemoryLevel.entries.forEach { option ->
                Spacer(Modifier.width(4.dp))
                LevelChip(option.label, selected = level == option, onClick = { onSet(option) })
            }
        }
        if (largeText) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.character, fontSize = 22.sp, color = InkDark)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        displayReading(entry.reading, entry.mode).ifBlank { entry.meaning },
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    chips()
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(entry.character, fontSize = 22.sp, color = InkDark)
                Spacer(Modifier.width(10.dp))
                Text(
                    displayReading(entry.reading, entry.mode).ifBlank { entry.meaning },
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                chips()
            }
        }
    }
}

@Composable
private fun LevelChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val dark = com.bassmd.bihua.ui.theme.LocalBihuaPalette.current.isDark
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) {
            Mint.copy(alpha = if (dark) 0.35f else 0.55f)
        } else {
            PaperWarm
        },
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .selectable(
                selected = selected,
                role = androidx.compose.ui.semantics.Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                label,
                fontSize = 10.sp,
                color = InkDark,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}
