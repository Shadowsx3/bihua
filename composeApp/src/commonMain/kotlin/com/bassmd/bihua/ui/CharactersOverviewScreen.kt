@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, kotlin.time.ExperimentalTime::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterFamily
import com.bassmd.bihua.content.CharacterMeta
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.learn.MnemonicEditDialog
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.content.CharacterSearch
import com.bassmd.bihua.content.Pinyin
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky

/**
 * The first shared Characters pass for iOS: the real grid, search, and status
 * filters over the shared content model. The full Android detail (notes,
 * mnemonics, history, synonyms) arrives with the shared progress store.
 */
@Composable
fun CharactersOverviewScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    onOpen: (CharacterEntry) -> Unit,
    recognitionService: com.bassmd.bihua.ai.InkReader? = null,
    brush: com.bassmd.bihua.settings.BrushConfig = com.bassmd.bihua.settings.BrushConfig(),
    allowFinger: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(CharacterStatusFilter.ALL) }
    var levelFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var writingOnly by rememberSaveable { mutableStateOf(false) }
    var frequencyLimit by rememberSaveable { mutableStateOf<Int?>(null) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showDrawSearch by rememberSaveable { mutableStateOf(false) }
    val levels = remember(characters) {
        characters.map { it.levelLabel.ifBlank { "Level ${it.level}" } }.distinct()
    }
    val filtered = remember(characters, query, filter, levelFilter, writingOnly, frequencyLimit) {
        characters.filter { entry ->
            val level = entry.levelLabel.ifBlank { "Level ${entry.level}" }
            CharacterSearch.matches(entry, query.trim()) &&
                (filter.status == null || entry.status == filter.status) &&
                (levelFilter == null || level == levelFilter) &&
                (!writingOnly || entry.writingSet) &&
                (frequencyLimit == null || (entry.frequency != null && entry.frequency <= frequencyLimit!!))
        }
    }

    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .tourAnchor("characters.search"),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text("Search characters", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        } else if (recognitionService != null) {
                            IconButton(onClick = { showDrawSearch = true }) {
                                Icon(
                                    androidx.compose.material.icons.Icons.Rounded.Edit,
                                    contentDescription = "Draw search",
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                )
                Surface(
                    onClick = { showFilters = true },
                    shape = CircleShape,
                    color = if (levelFilter != null || writingOnly) Mint.copy(alpha = 0.28f) else PaperWarm,
                    border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.FilterList,
                            contentDescription = "Filters",
                            tint = InkDark,
                        )
                    }
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                items(CharacterStatusFilter.entries) { item ->
                    val selected = filter == item
                    Surface(
                        onClick = { filter = item },
                        shape = RoundedCornerShape(50),
                        color = if (selected) Mint.copy(alpha = 0.28f) else PaperWarm,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Mint else InkSoft.copy(alpha = 0.16f),
                        ),
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) {
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${filtered.size} of ${characters.size} characters",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                    modifier = Modifier.weight(1f),
                )
                if (levelFilter != null || writingOnly || frequencyLimit != null) {
                    Text(
                        listOfNotNull(
                            levelFilter,
                            frequencyLimit?.let { "Top $it" },
                            "Writing set".takeIf { writingOnly },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Nothing matches that filter.", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Text(
                    "Try another status or search.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            return
        }
        val groups = remember(filtered) {
            val grouped = LinkedHashMap<String, MutableList<CharacterEntry>>()
            filtered.forEach { entry ->
                val label = entry.levelLabel.ifBlank { "Level ${entry.level}" }
                grouped.getOrPut(label) { mutableListOf() }.add(entry)
            }
            grouped.toList()
        }
        val showHeaders = query.isBlank() && groups.size > 1
        var collapsed by rememberSaveable { mutableStateOf(emptySet<String>()) }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(88.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!showHeaders) {
                items(filtered, key = { it.id }) { entry ->
                    CharacterCard(entry = entry, onClick = { onOpen(entry) })
                }
            } else {
                groups.forEach { (label, group) ->
                    val isCollapsed = label in collapsed
                    item(
                        key = "level:$label",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        LevelHeader(
                            label = label,
                            count = group.size,
                            collapsed = isCollapsed,
                            onToggle = {
                                collapsed = if (isCollapsed) {
                                    collapsed - label
                                } else {
                                    collapsed + label
                                }
                            },
                        )
                    }
                    if (!isCollapsed) {
                        items(group, key = { it.id }) { entry ->
                            CharacterCard(
                                entry = entry,
                                showLevel = false,
                                onClick = { onOpen(entry) },
                            )
                        }
                    }
                }
            }
        }
    }


    if (showDrawSearch) {
        DrawSearchDialog(
            mode = mode,
            brush = brush,
            allowFinger = allowFinger,
            recognitionService = recognitionService,
            onPick = { glyph ->
                showDrawSearch = false
                query = glyph
            },
            onDismiss = { showDrawSearch = false },
        )
    }
    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Filters", style = MaterialTheme.typography.headlineSmall, color = InkDark)
                    Spacer(Modifier.weight(1f))
                    androidx.compose.material3.TextButton(
                        onClick = {
                            levelFilter = null
                            writingOnly = false
                            frequencyLimit = null
                        },
                    ) { Text("Clear all") }
                }
                Text("Level", style = MaterialTheme.typography.titleSmall, color = InkDark)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    levels.forEach { level ->
                        val selected = levelFilter == level
                        Surface(
                            onClick = { levelFilter = if (selected) null else level },
                            shape = RoundedCornerShape(50),
                            color = if (selected) Sky.copy(alpha = 0.24f) else PaperWarm,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Sky else InkSoft.copy(alpha = 0.14f),
                            ),
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Text(
                                level,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
                if (characters.any { it.frequency != null }) {
                    Text("Frequency", style = MaterialTheme.typography.titleSmall, color = InkDark)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(500, 1000, 2000).forEach { limit ->
                            val selected = frequencyLimit == limit
                            Surface(
                                onClick = { frequencyLimit = if (selected) null else limit },
                                shape = RoundedCornerShape(50),
                                color = if (selected) Butter.copy(alpha = 0.35f) else PaperWarm,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Butter else InkSoft.copy(alpha = 0.14f),
                                ),
                                modifier = Modifier.heightIn(min = 44.dp),
                            ) {
                                Text(
                                    "Top $limit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkDark,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
                Surface(
                    onClick = { writingOnly = !writingOnly },
                    shape = RoundedCornerShape(50),
                    color = if (writingOnly) Mint.copy(alpha = 0.24f) else PaperWarm,
                    border = BorderStroke(
                        width = if (writingOnly) 2.dp else 1.dp,
                        color = if (writingOnly) Mint else InkSoft.copy(alpha = 0.14f),
                    ),
                    modifier = Modifier.heightIn(min = 44.dp),
                ) {
                    Text(
                        "Writing set only",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }

}


@Composable
private fun LevelHeader(
    label: String,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(16.dp),
        color = PaperWarm,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.12f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = if (collapsed) "Expand $label" else "Collapse $label"
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                modifier = Modifier.weight(1f),
            )
            Pill("$count", Lilac.copy(alpha = 0.20f))
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = if (collapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                contentDescription = null,
                tint = InkSoft,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun CharacterCard(
    entry: CharacterEntry,
    showLevel: Boolean = true,
    onClick: () -> Unit,
) {
    val reading = Pinyin.display(entry.reading, entry.mode, numbers = false)
    val known = entry.status == StudyStatus.KNOWN
    // Grouped grids hide the level label, but a completed card must still say
    // so in the spoken label as well as showing the check or status dot.
    val label = buildString {
        append("${entry.character}, $reading, ${entry.meaning}, ${entry.status.label}")
        if (known) append(", completed")
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick(label = label) {
                    onClick()
                    true
                }
            },
        shape = RoundedCornerShape(20.dp),
        color = PaperWarm,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(entry.character, fontSize = 30.sp, color = InkDark)
            Text(
                reading,
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (known) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Mint,
                        modifier = Modifier.size(13.dp),
                    )
                } else {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(statusColor(entry.status), RoundedCornerShape(50)),
                    )
                }
                if (showLevel) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        entry.levelLabel.ifBlank { "Level ${entry.level}" },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
    }
}

data class CharacterHistoryEntry(
    val atMs: Long,
    val grade: Int,
    val task: String = "WRITE",
)

private val GradeNames = listOf("Again", "Hard", "Good", "Easy")

@Composable
fun CharacterDetailOverviewScreen(
    entry: CharacterEntry,
    note: String = "",
    history: List<CharacterHistoryEntry> = emptyList(),
    meta: CharacterMeta? = null,
    mnemonic: MnemonicEntry? = null,
    palacePegs: List<PalacePeg> = emptyList(),
    inStudyList: Boolean = false,
    includeMature: Boolean = false,
    onStrokeOrder: (() -> Unit)? = null,
    onCompare: (() -> Unit)? = null,
    onPractice: (() -> Unit)? = null,
    onPaper: (() -> Unit)? = null,
    onDrill: (() -> Unit)? = null,
    onReview: (() -> Unit)? = null,
    onSaveNote: (String) -> Unit = {},
    onToggleStudyList: () -> Unit = {},
    onSetStatus: (StudyStatus) -> Unit = {},
    pinned: Boolean = false,
    skipped: Boolean = false,
    suspended: Boolean = false,
    onTogglePin: (() -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
    onSuspend: (() -> Unit)? = null,
    onMatureChange: (Boolean) -> Unit = {},
    onOpenWord: (WordContext) -> Unit = {},
    onLoadMeta: suspend (String) -> CharacterMeta? = { null },
    onLoadFamily: suspend (String) -> CharacterFamily? = { null },
    onSaveMnemonic: suspend (MnemonicEntry) -> Unit = {},
    onOpenPalace: (() -> Unit)? = null,
    availableComponents: Set<String> = emptySet(),
    onOpenComponent: ((String) -> Unit)? = null,
    onCompareFamily: ((List<CharacterEntry>) -> Unit)? = null,
    onCopyText: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val reading = Pinyin.display(entry.reading, entry.mode, numbers = false)
    var noteDraft by remember(entry.id, note) { mutableStateOf(note) }
    var editingNote by remember(entry.id) { mutableStateOf(false) }
    var showMnemonic by remember(entry.id) { mutableStateOf(false) }
    var family by remember(entry.id) { mutableStateOf<CharacterFamily?>(null) }
    val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
    androidx.compose.runtime.LaunchedEffect(entry.character) {
        family = onLoadFamily(entry.character)
    }
    val visibleWords = remember(entry.words, includeMature) {
        entry.words.filter { includeMature || !it.mature }
    }
    val hasMatureWords = remember(entry.words) { entry.words.any { it.mature } }
    val known = entry.status == StudyStatus.KNOWN

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    if (showMnemonic) {
        MnemonicEditDialog(
            mode = entry.mode,
            character = entry.character,
            initial = mnemonic,
            reading = entry.reading,
            palacePegs = palacePegs,
            loadMeta = onLoadMeta,
            onDismiss = { showMnemonic = false },
            onSave = { saved ->
                scope.launch {
                    onSaveMnemonic(saved)
                    showMnemonic = false
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(entry.character, fontSize = 88.sp, color = InkDark)
                    Text(reading, style = MaterialTheme.typography.titleMedium, color = InkSoft)
                    Spacer(Modifier.height(8.dp))
                    Text(entry.meaning, style = MaterialTheme.typography.bodyLarge, color = InkDark)
                    CopyMenuButton(
                        choices = listOf(
                            CopyChoice("Copy character", ClipboardText.character(entry)),
                            CopyChoice("Copy reading", ClipboardText.reading(entry, numbers = false)),
                            CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                            CopyChoice("Copy all", ClipboardText.card(entry, numbers = false)),
                        ),
                        onCopy = onCopyText,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(entry.levelLabel.ifBlank { "Level ${entry.level}" }, Sky.copy(alpha = 0.40f))
                        Pill(entry.status.label, Mint.copy(alpha = 0.30f))
                        if (entry.strokeCount > 0) Pill("${entry.strokeCount} strokes", PaperWarm)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onPractice != null) {
                            androidx.compose.material3.Button(
                                onClick = onPractice,
                                shape = RoundedCornerShape(50),
                            ) { Text("Practice this character") }
                        }
                        if (onStrokeOrder != null) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = onStrokeOrder,
                                shape = RoundedCornerShape(50),
                            ) { Text("Stroke order") }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (onCompare != null) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = onCompare,
                                shape = RoundedCornerShape(50),
                            ) { Text("Compare") }
                        }
                        if (onPaper != null) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = onPaper,
                                shape = RoundedCornerShape(50),
                            ) { Text("Practice sheet") }
                        }
                        if (onDrill != null) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = onDrill,
                                shape = RoundedCornerShape(50),
                            ) { Text("Character drill") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onSetStatus(if (known) StudyStatus.LEARNING else StudyStatus.KNOWN) },
                            shape = RoundedCornerShape(50),
                        ) { Text(if (known) "Mark learning" else "Mark known") }
                        androidx.compose.material3.OutlinedButton(
                            onClick = onToggleStudyList,
                            shape = RoundedCornerShape(50),
                        ) { Text(if (inStudyList) "In study list" else "Add to list") }
                    }
                    if (onTogglePin != null || onSkip != null || onSuspend != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            onTogglePin?.let { toggle ->
                                androidx.compose.material3.OutlinedButton(
                                    onClick = toggle,
                                    shape = RoundedCornerShape(50),
                                ) { Text(if (pinned) "Unpin" else "Pin") }
                            }
                            onSkip?.let { skip ->
                                androidx.compose.material3.OutlinedButton(
                                    onClick = skip,
                                    shape = RoundedCornerShape(50),
                                ) { Text(if (skipped) "Resume today" else "Skip today") }
                            }
                            onSuspend?.let { suspend ->
                                androidx.compose.material3.OutlinedButton(
                                    onClick = suspend,
                                    shape = RoundedCornerShape(50),
                                ) { Text(if (suspended) "Resume always" else "Suspend") }
                            }
                        }
                    }
                    if (onReview != null) {
                        Spacer(Modifier.height(6.dp))
                        androidx.compose.material3.TextButton(onClick = onReview) {
                            Text("Review this character")
                        }
                    }
                }
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Your note", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.weight(1f))
                        androidx.compose.material3.TextButton(
                            onClick = { editingNote = !editingNote },
                        ) { Text(if (editingNote) "Cancel" else if (note.isBlank()) "Add note" else "Edit") }
                    }
                    if (editingNote) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it.take(2_000) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 8,
                            placeholder = { Text("A hook, a mistake to avoid, anything.") },
                            shape = RoundedCornerShape(16.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        androidx.compose.material3.Button(
                            onClick = {
                                onSaveNote(noteDraft)
                                editingNote = false
                            },
                            shape = RoundedCornerShape(50),
                        ) { Text("Save note") }
                    } else if (note.isBlank()) {
                        Text(
                            "No note yet. Write one to keep this character close.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    } else {
                        Text(note, style = MaterialTheme.typography.bodyMedium, color = InkDark)
                    }
                }
            }
        }
        if (meta != null && listOfNotNull(meta.radical, meta.decomposition, meta.etymology)
                .any { it.isNotBlank() }) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Structure", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.height(6.dp))
                        if (meta.radical.isNotBlank()) {
                            Text("Radical · ${meta.radical}", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        }
                        if (meta.decomposition.isNotBlank()) {
                            Text(
                                "Parts · ${structureText(meta.decomposition)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSoft,
                            )
                            if (onOpenComponent != null) {
                                val components = structureComponents(meta.decomposition)
                                    .filter { it != entry.character && it in availableComponents }
                                if (components.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        components.forEach { component ->
                                            FilterChip(
                                                selected = false,
                                                onClick = { onOpenComponent(component) },
                                                label = { Text(component) },
                                                shape = CircleShape,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (meta.etymology.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(meta.etymology, style = MaterialTheme.typography.bodyMedium, color = InkDark)
                        }
                    }
                }
            }
        }
        family?.let { group ->
            val members = group.members.filter { it.character != entry.character }
            if (members.isNotEmpty()) {
                item {
                    SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.12f)) {
                        Column {
                            Text(
                                "Related by structure",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Text(
                                "${group.role.replaceFirstChar { it.uppercase() }} ${group.part} · " +
                                    "${members.size} characters",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(members.take(12), key = { it.id }) { member ->
                                    Surface(
                                        onClick = { onOpenComponent?.invoke(member.character) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = PaperWarm,
                                        enabled = onOpenComponent != null,
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(member.character, fontSize = 26.sp, color = InkDark)
                                            Text(
                                                Pinyin.display(member.reading, member.mode, numbers = false),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSoft,
                                            )
                                        }
                                    }
                                }
                            }
                            if (members.size >= 2 && onCompareFamily != null) {
                                val shown = members.take(4)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    androidx.compose.material3.TextButton(
                                        onClick = { onCompareFamily(shown) },
                                    ) {
                                        Text(
                                            when (shown.size) {
                                                2 -> "Compare both"
                                                3 -> "Compare these three"
                                                else -> "Compare four"
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Example words", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.weight(1f))
                        if (hasMatureWords) {
                            androidx.compose.material3.TextButton(onClick = { onMatureChange(!includeMature) }) {
                                Text(if (includeMature) "Hide mature" else "Show mature")
                            }
                        }
                    }
                    if (visibleWords.isEmpty()) {
                        Text(
                            "No example words for this character.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    } else {
                        visibleWords.take(12).forEach { word ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenWord(word) }
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(word.word, fontSize = 22.sp, color = InkDark)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(word.reading, style = MaterialTheme.typography.labelMedium, color = InkSoft)
                                    Text(word.meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                                }
                                Text("Practice", style = MaterialTheme.typography.labelSmall, color = InkSoft)
                            }
                        }
                    }
                }
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Text("Review history", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    Spacer(Modifier.height(4.dp))
                    if (history.isEmpty()) {
                        Text(
                            "No reviews yet. The first grade will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    } else {
                        history.take(10).forEach { event ->
                            val days = ((now - event.atMs).coerceAtLeast(0L) / 86_400_000L).toInt()
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Text(
                                    GradeNames.getOrElse(event.grade - 1) { "Grade ${event.grade}" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark,
                                    modifier = Modifier.width(80.dp),
                                )
                                Text(
                                    when (days) {
                                        0 -> "today"
                                        1 -> "yesterday"
                                        else -> "$days days ago"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSoft,
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Memory hook", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.weight(1f))
                        if (onOpenPalace != null) {
                            androidx.compose.material3.TextButton(
                                onClick = onOpenPalace,
                                modifier = Modifier.sizeIn(minHeight = 44.dp),
                            ) { Text("Palace") }
                        }
                        androidx.compose.material3.TextButton(
                            onClick = { showMnemonic = true },
                            modifier = Modifier.sizeIn(minHeight = 44.dp),
                        ) {
                            Text(if (mnemonic?.hasContent() == true) "Edit" else "Add")
                        }
                    }
                    if (mnemonic?.hasContent() == true) {
                        val hook = listOf(
                            mnemonic.story,
                            listOf(mnemonic.person, mnemonic.action, mnemonic.place)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            listOf(mnemonic.part1, mnemonic.part2, mnemonic.part3)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                        ).firstOrNull { it.isNotBlank() }.orEmpty()
                        Text(hook, style = MaterialTheme.typography.bodyMedium, color = InkDark)
                    } else {
                        Text(
                            "Turn the parts into a small story. It is yours; the app never shares it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                }
            }
        }
    }
}

internal enum class CharacterStatusFilter(val label: String, val status: StudyStatus?) {
    ALL("All", null),
    NEW("New", StudyStatus.NEW),
    LEARNING("Learning", StudyStatus.LEARNING),
    REVIEW("Review", StudyStatus.REVIEW),
    KNOWN("Known", StudyStatus.KNOWN),
}

private val ideographicDescriptionChars = setOf(
    '⿰', '⿱', '⿲', '⿳', '⿴', '⿵', '⿶', '⿷', '⿸', '⿹', '⿺', '⿻', '？',
)

private fun structureParts(decomposition: String): List<String> {
    if (decomposition.any { it in ideographicDescriptionChars }) {
        return decomposition.filterNot { it in ideographicDescriptionChars }
            .map { it.toString() }
            .filter { it.isNotBlank() }
    }
    return decomposition.split(Regex("\\s+")).filter { it.isNotBlank() }
}

private fun structureComponents(decomposition: String): List<String> =
    structureParts(decomposition).distinct()

private fun structureText(decomposition: String): String {
    val parts = structureParts(decomposition)
    if (parts.isEmpty()) return "—"
    return parts.joinToString(" ")
}
