@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterSearch
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.settings.StudyList
import com.bassmd.bihua.settings.StudyListImportResult
import com.bassmd.bihua.settings.StudyListPreset
import com.bassmd.bihua.settings.summaryLabel
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.ButterTint
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Sky

/**
 * Named character and word lists. Starting one never touches FSRS, adds
 * reviews, or changes the daily queue.
 */
@Composable
fun StudyListsOverviewScreen(
    lists: List<StudyList>,
    characters: List<CharacterEntry>,
    mode: StudyMode,
    activeId: String? = null,
    characterPresets: List<StudyListPreset> = emptyList(),
    wordPresets: List<StudyListPreset> = emptyList(),
    onCreate: () -> Unit,
    onOpen: (StudyList) -> Unit,
    onDelete: (StudyList) -> Unit,
    onActivate: (StudyList) -> Unit,
    onDuplicate: (StudyList) -> Unit,
    onExport: (StudyList) -> Unit,
    onImport: () -> Unit = {},
    onAddPreset: (StudyListPreset) -> Unit = {},
    onStudy: (StudyList) -> Unit = {},
    onPracticeWords: (StudyList) -> Unit = {},
    onPracticeWord: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val byId = remember(characters) { characters.associateBy { it.id } }
    val active = lists.firstOrNull { it.id == activeId }
    var deleteTarget by remember { mutableStateOf<StudyList?>(null) }
    fun requestDelete(list: StudyList) {
        val native = Services.installedServices?.confirmations
        val shown = native?.confirm(
            title = "Delete ${list.name}?",
            message = "The characters stay in your course. Only this list is removed.",
            confirmLabel = "Delete",
            cancelLabel = "Keep",
            onConfirm = { onDelete(list) },
        ) == true
        if (!shown) deleteTarget = list
    }
    Box(modifier = modifier.fillMaxWidth()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Lists collect characters and words for extra practice. Studying a list keeps " +
                    "the session to its characters; their grades still count in the schedule. " +
                    "Word practice stays free.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onCreate,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("New list")
                }
                OutlinedButton(
                    onClick = onImport,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Import")
                }
            }
        }
        item {
            ActiveListCard(
                active = active,
                entries = active?.characterIds?.mapNotNull { byId[it] }.orEmpty(),
                onStudy = active?.takeIf { it.hasCharacters }?.let { list -> { onStudy(list) } },
                onPracticeWords = active?.takeIf { it.hasWords }?.let { list -> { onPracticeWords(list) } },
                onPracticeWord = onPracticeWord,
            )
        }
        if (characterPresets.isNotEmpty() || wordPresets.isNotEmpty()) {
            item {
                SectionHeader("Start from a preset", "Added as a list you can rename or change")
            }
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    characterPresets.forEach { preset ->
                        PresetChip(
                            label = preset.name,
                            count = preset.characterIds.size,
                            accent = Sky.copy(alpha = 0.16f),
                        ) { onAddPreset(preset) }
                    }
                    wordPresets.forEach { preset ->
                        PresetChip(
                            label = preset.name,
                            count = preset.words.size,
                            accent = Peach.copy(alpha = 0.22f),
                        ) { onAddPreset(preset) }
                    }
                }
            }
        }
        item {
            HorizontalDivider(color = InkSoft.copy(alpha = 0.14f))
        }
        item {
            SectionHeader(
                "Your lists",
                when (lists.size) {
                    0 -> "Nothing saved yet."
                    1 -> "1 list"
                    else -> "${lists.size} lists"
                },
            )
        }
        if (lists.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper, RoundedCornerShape(18.dp))
                        .padding(vertical = 26.dp, horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No lists yet", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Start from a preset, import a file, or make a list and add characters as you meet them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        items(lists, key = { it.id }) { list ->
            StudyListCard(
                list = list,
                active = list.id == activeId,
                entries = list.characterIds.mapNotNull { byId[it] },
                onOpen = { onOpen(list) },
                onStudy = if (list.hasCharacters) {
                    { onStudy(list) }
                } else {
                    null
                },
                onPracticeWords = if (list.hasWords) {
                    { onPracticeWords(list) }
                } else {
                    null
                },
                onPracticeWord = onPracticeWord,
                onMakeActive = { onActivate(list) },
                onDuplicate = { onDuplicate(list) },
                onExport = { onExport(list) },
                onDelete = { requestDelete(list) },
            )
        }
    }
        deleteTarget?.let { list ->
            AlertDialog(
                onDismissRequest = { deleteTarget = null },
                title = { Text("Delete ${list.name}?") },
                text = { Text("The characters stay in your course. Only this list is removed.") },
                confirmButton = {
                    Button(
                        onClick = {
                            deleteTarget = null
                            onDelete(list)
                        },
                    ) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { deleteTarget = null }) { Text("Keep") }
                },
            )
        }
    }
}

@Composable
private fun ActiveListCard(
    active: StudyList?,
    entries: List<CharacterEntry>,
    onStudy: (() -> Unit)?,
    onPracticeWords: (() -> Unit)?,
    onPracticeWord: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (active != null) Mint.copy(alpha = 0.16f) else Paper,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.10f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                if (active != null) "Quick add goes to" else "No active list",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            Text(
                active?.name ?: "Pick a list below to start one.",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
            if (active != null) {
                Text(active.summaryLabel(), style = MaterialTheme.typography.labelSmall, color = InkSoft)
                if (entries.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    GlyphRow(entries)
                }
                if (active.words.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    WordChips(active.words, onPracticeWord)
                }
                if (onStudy != null || onPracticeWords != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (onStudy != null) {
                            Button(
                                onClick = onStudy,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(38.dp),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Study")
                            }
                        }
                        if (onPracticeWords != null) {
                            OutlinedButton(
                                onClick = onPracticeWords,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(38.dp),
                                border = BorderStroke(1.dp, Peach.copy(alpha = 0.75f)),
                            ) {
                                Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Practise words")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(label: String, count: Int, accent: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accent,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.08f)),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = InkDark)
            Spacer(Modifier.width(6.dp))
            Text("$count", style = MaterialTheme.typography.labelSmall, color = InkSoft)
        }
    }
}

@Composable
private fun StudyListCard(
    list: StudyList,
    active: Boolean,
    entries: List<CharacterEntry>,
    onOpen: () -> Unit,
    onStudy: (() -> Unit)?,
    onPracticeWords: (() -> Unit)?,
    onPracticeWord: (String) -> Unit,
    onMakeActive: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember(list.id) { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (active) Mint.copy(alpha = 0.13f) else PaperWarm,
        border = BorderStroke(
            1.5.dp,
            if (active) Mint.copy(alpha = 0.60f) else InkSoft.copy(alpha = 0.12f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(onClick = onOpen),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(list.name, style = MaterialTheme.typography.titleMedium, color = InkDark)
                        if (active) {
                            Spacer(Modifier.width(6.dp))
                            Pill("Active", Mint.copy(alpha = 0.45f))
                        }
                    }
                    Text(list.summaryLabel(), style = MaterialTheme.typography.labelSmall, color = InkSoft)
                }
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "List actions", tint = InkSoft)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("Open") },
                            leadingIcon = { Icon(Icons.Rounded.FormatListBulleted, contentDescription = null) },
                            onClick = { menu = false; onOpen() },
                        )
                        if (!active) {
                            DropdownMenuItem(
                                text = { Text("Make active") },
                                onClick = { menu = false; onMakeActive() },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Duplicate") },
                            onClick = { menu = false; onDuplicate() },
                        )
                        DropdownMenuItem(
                            text = { Text("Export .txt") },
                            leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null) },
                            onClick = { menu = false; onExport() },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                            onClick = { menu = false; onDelete() },
                        )
                    }
                }
            }
            if (entries.isNotEmpty()) {
                Spacer(Modifier.height(9.dp))
                GlyphRow(entries)
            }
            if (list.words.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                WordChips(list.words, onPracticeWord)
            }
            if (onStudy != null || onPracticeWords != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onStudy != null) {
                        Button(
                            onClick = onStudy,
                            shape = CircleShape,
                            modifier = Modifier.height(40.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Study")
                        }
                    }
                    if (onPracticeWords != null) {
                        Button(
                            onClick = onPracticeWords,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Peach.copy(alpha = 0.60f),
                                contentColor = InkDark,
                            ),
                            modifier = Modifier.height(40.dp),
                        ) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Words")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordChips(words: List<String>, onWord: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        words.take(8).forEach { word ->
            Surface(
                onClick = { onWord(word) },
                shape = RoundedCornerShape(8.dp),
                color = Sky.copy(alpha = 0.12f),
            ) {
                Text(
                    word,
                    fontSize = 14.sp,
                    color = InkDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        if (words.size > 8) {
            Surface(shape = RoundedCornerShape(8.dp), color = ButterTint(0.45f)) {
                Text(
                    "+${words.size - 8}",
                    fontSize = 11.sp,
                    color = InkSoft,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun GlyphRow(entries: List<CharacterEntry>) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        entries.take(9).forEach { entry ->
            Surface(shape = RoundedCornerShape(8.dp), color = Paper) {
                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    Text(entry.character, fontSize = 17.sp, color = InkDark)
                }
            }
        }
        if (entries.size > 9) {
            Surface(shape = RoundedCornerShape(8.dp), color = ButterTint(0.45f)) {
                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    Text("+${entries.size - 9}", fontSize = 10.sp, color = InkSoft)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkSoft)
        }
    }
}

@Composable
fun StudyListDetailScreen(
    list: StudyList,
    allCharacters: List<CharacterEntry>,
    active: Boolean = false,
    onRename: (String) -> Unit,
    onAdd: (CharacterEntry) -> Unit,
    onRemove: (CharacterEntry) -> Unit,
    onStudy: () -> Unit = {},
    onDrill: () -> Unit = {},
    onPaper: () -> Unit = {},
    onPracticeWords: () -> Unit = {},
    onPracticeWord: (String) -> Unit = {},
    onAddWord: (String) -> Unit = {},
    onRemoveWord: (String) -> Unit = {},
    onActivate: () -> Unit = {},
    onExport: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var nameDraft by remember(list.id) { mutableStateOf(list.name) }
    var query by rememberSaveable { mutableStateOf("") }
    var wordDraft by rememberSaveable { mutableStateOf("") }
    val members = remember(list.characterIds, allCharacters) {
        val byId = allCharacters.associateBy { it.id }
        list.characterIds.mapNotNull { byId[it] }
    }
    val memberIds = remember(list.characterIds) { list.characterIds.toSet() }
    val candidates = remember(query, allCharacters, memberIds) {
        val needle = query.trim()
        if (needle.isBlank()) {
            emptyList()
        } else {
            allCharacters.asSequence()
                .filter { it.id !in memberIds && CharacterSearch.matches(it, needle) }
                .take(12)
                .toList()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .imePadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = nameDraft,
                onValueChange = { nameDraft = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text("List name") },
                trailingIcon = {
                    if (nameDraft.trim() != list.name && nameDraft.isNotBlank()) {
                        TextButton(onClick = { onRename(nameDraft) }) { Text("Save") }
                    }
                },
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildString {
                        append("${members.size} ${if (members.size == 1) "character" else "characters"}")
                        if (list.words.isNotEmpty()) {
                            append(" · ${list.words.size} ${if (list.words.size == 1) "word" else "words"}")
                        }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                    modifier = Modifier.weight(1f),
                )
                if (active) {
                    Pill("Active", Mint.copy(alpha = 0.45f))
                } else {
                    TextButton(onClick = onActivate) { Text("Make active") }
                }
            }
        }
        if (members.isNotEmpty() || list.words.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (members.isNotEmpty()) {
                        Button(onClick = onStudy, shape = RoundedCornerShape(50)) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Study")
                        }
                        OutlinedButton(onClick = onDrill, shape = RoundedCornerShape(50)) {
                            Text("Drill")
                        }
                        OutlinedButton(onClick = onPaper, shape = RoundedCornerShape(50)) {
                            Text("Paper")
                        }
                    }
                    if (list.words.isNotEmpty()) {
                        OutlinedButton(onClick = onPracticeWords, shape = RoundedCornerShape(50)) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Words")
                        }
                    }
                    OutlinedButton(onClick = onExport, shape = RoundedCornerShape(50)) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                }
            }
        }
        if (members.isEmpty()) {
            item {
                Text(
                    "Search below to add the first character.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
        }
        items(members, key = { it.id }) { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(entry.character, style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.reading, style = MaterialTheme.typography.labelMedium, color = InkSoft)
                    Text(
                        entry.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { onRemove(entry) }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove ${entry.character}")
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                placeholder = { Text("Add a character, reading, or meaning") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        if (query.isNotBlank() && candidates.isEmpty()) {
            item {
                Text("No new character matches.", style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
        }
        items(candidates, key = { it.id }) { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(entry.character, style = MaterialTheme.typography.headlineSmall, color = InkDark)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.reading, style = MaterialTheme.typography.labelMedium, color = InkSoft)
                    Text(entry.meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft, maxLines = 1)
                }
                OutlinedButton(onClick = { onAdd(entry) }, shape = RoundedCornerShape(50)) {
                    Text("Add")
                }
            }
        }
        item {
            HorizontalDivider(color = InkSoft.copy(alpha = 0.14f))
            Spacer(Modifier.height(8.dp))
            Text("Words", style = MaterialTheme.typography.titleSmall, color = InkDark)
        }
        if (list.words.isNotEmpty()) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    list.words.forEach { word ->
                        Surface(
                            onClick = { onPracticeWord(word) },
                            shape = RoundedCornerShape(10.dp),
                            color = Sky.copy(alpha = 0.12f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(word, fontSize = 14.sp, color = InkDark)
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onRemoveWord(word) },
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove $word",
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = wordDraft,
                    onValueChange = { wordDraft = it.take(20) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Add a word") },
                )
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        val word = wordDraft.trim()
                        if (word.isNotEmpty()) {
                            onAddWord(word)
                            wordDraft = ""
                        }
                    },
                    enabled = wordDraft.isNotBlank(),
                    shape = RoundedCornerShape(50),
                ) { Text("Add word") }
            }
        }
        item {
            TextButton(onClick = onExport) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export this list")
            }
        }
    }
}

/**
 * The Android import check: show what the file actually contains, let the
 * learner rename it, and add nothing until Add list is tapped.
 */
@Composable
fun StudyListImportDialog(
    preview: StudyListImportResult,
    onName: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import list") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    buildList {
                        if (preview.found.isNotEmpty()) {
                            add(
                                "${preview.found.size} " +
                                    if (preview.found.size == 1) "character" else "characters",
                            )
                        }
                        if (preview.words.isNotEmpty()) {
                            add("${preview.words.size} ${if (preview.words.size == 1) "word" else "words"}")
                        }
                        if (preview.duplicates > 0) add("${preview.duplicates} duplicates")
                        if (preview.skipped > 0) add("${preview.skipped} not in this script")
                    }.joinToString(" · ").ifEmpty { "Nothing readable" },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                if (preview.found.isNotEmpty()) {
                    GlyphRow(preview.found)
                }
                if (preview.words.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        preview.words.take(10).forEach { word ->
                            Surface(shape = RoundedCornerShape(8.dp), color = Sky.copy(alpha = 0.12f)) {
                                Text(
                                    word,
                                    fontSize = 13.sp,
                                    color = InkDark,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        }
                        if (preview.words.size > 10) {
                            Text(
                                "+${preview.words.size - 10} more words",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = preview.name,
                    onValueChange = onName,
                    label = { Text("List name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { Button(onClick = onConfirm) { Text("Add list") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
