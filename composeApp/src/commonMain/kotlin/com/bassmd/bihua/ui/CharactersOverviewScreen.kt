@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, kotlin.time.ExperimentalTime::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterFamily
import com.bassmd.bihua.content.CharacterMeta
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.learn.MnemonicEditDialog
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import com.bassmd.bihua.ui.components.Dot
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
import com.bassmd.bihua.ui.theme.LocalBihuaPalette
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky

/**
 * The shared Characters screen. On a phone the grid pushes the detail page; on
 * an iPad-sized window the same screen keeps the grid on the left and the
 * selected character on the right, like Android's tablet layout. The detail
 * itself is supplied by the caller so the iOS shell can keep its real note,
 * mnemonic, history, and tool actions.
 */
@Composable
fun CharactersOverviewScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    onOpen: (CharacterEntry) -> Unit,
    recognitionService: com.bassmd.bihua.ai.InkReader? = null,
    brush: com.bassmd.bihua.settings.BrushConfig = com.bassmd.bihua.settings.BrushConfig(),
    allowFinger: Boolean = true,
    detailPane: (@Composable (entry: CharacterEntry, onSelectEntry: (CharacterEntry) -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** Space the native shell reserves below the last row for the tab bar. */
    bottomClearance: Dp = 0.dp,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(CharacterStatusFilter.ALL) }
    var levelFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var writingOnly by rememberSaveable { mutableStateOf(false) }
    var frequencyLimit by rememberSaveable { mutableStateOf<Int?>(null) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var showDrawSearch by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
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

    BoxWithConstraints(modifier.fillMaxSize()) {
        // iPad portrait and landscape clear both thresholds. iPhone landscape
        // is wide but short, and must keep the pushed phone detail.
        val wide = detailPane != null && maxWidth >= 700.dp && maxHeight >= 600.dp
        // Keep the open card while it is still in the result set. A filter or
        // search that hides it falls back to the first result, so the right
        // pane never shows a character the learner just filtered away. The
        // effect follows the result set, not the selection: tapping a component
        // can still open a character outside the current filter, as on Android.
        LaunchedEffect(wide, filtered) {
            if (!wide) return@LaunchedEffect
            if (filtered.isEmpty()) {
                selectedId = null
            } else if (selectedId == null || filtered.none { it.id == selectedId }) {
                selectedId = filtered.first().id
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                CharactersListPane(
                    characters = characters,
                    filtered = filtered,
                    query = query,
                    onQueryChange = { query = it },
                    filter = filter,
                    onFilterChange = { filter = it },
                    levelFilter = levelFilter,
                    frequencyLimit = frequencyLimit,
                    writingOnly = writingOnly,
                    selectedId = selectedId,
                    onSelect = { entry -> selectedId = entry.id },
                    onOpenFilters = { showFilters = true },
                    onDrawSearch = { showDrawSearch = true },
                    recognitionService = recognitionService,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    bottomClearance = bottomClearance,
                )
                val selected = selectedId?.let { id -> characters.firstOrNull { it.id == id } }
                if (selected != null) {
                    Box(
                        modifier = Modifier
                            .width(390.dp)
                            .fillMaxHeight()
                            .padding(start = 4.dp)
                            .semantics {
                                contentDescription = "Character detail for ${selected.character}"
                            },
                    ) {
                        androidx.compose.runtime.key(selected.id) {
                            detailPane(selected) { next -> selectedId = next.id }
                        }
                    }
                }
            }
        } else {
            CharactersListPane(
                characters = characters,
                filtered = filtered,
                query = query,
                onQueryChange = { query = it },
                filter = filter,
                onFilterChange = { filter = it },
                levelFilter = levelFilter,
                frequencyLimit = frequencyLimit,
                writingOnly = writingOnly,
                selectedId = null,
                onSelect = onOpen,
                onOpenFilters = { showFilters = true },
                onDrawSearch = { showDrawSearch = true },
                recognitionService = recognitionService,
                modifier = Modifier.fillMaxSize(),
                bottomClearance = bottomClearance,
            )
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
                        FilterPill(
                            label = level,
                            selected = selected,
                            accent = Sky,
                            selectedFill = Sky.copy(alpha = 0.24f),
                            onClick = { levelFilter = if (selected) null else level },
                        )
                    }
                }
                if (characters.any { it.frequency != null }) {
                    Text("Frequency", style = MaterialTheme.typography.titleSmall, color = InkDark)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(500, 1000, 2000).forEach { limit ->
                            val selected = frequencyLimit == limit
                            FilterPill(
                                label = "Top $limit",
                                selected = selected,
                                accent = Butter,
                                selectedFill = Butter.copy(alpha = 0.35f),
                                onClick = { frequencyLimit = if (selected) null else limit },
                            )
                        }
                    }
                }
                FilterPill(
                    label = "Writing set only",
                    selected = writingOnly,
                    accent = Mint,
                    selectedFill = Mint.copy(alpha = 0.24f),
                    onClick = { writingOnly = !writingOnly },
                )
            }
        }
    }

}


@Composable
private fun CharactersListPane(
    characters: List<CharacterEntry>,
    filtered: List<CharacterEntry>,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: CharacterStatusFilter,
    onFilterChange: (CharacterStatusFilter) -> Unit,
    levelFilter: String?,
    frequencyLimit: Int?,
    writingOnly: Boolean,
    selectedId: String?,
    onSelect: (CharacterEntry) -> Unit,
    onOpenFilters: () -> Unit,
    onDrawSearch: () -> Unit,
    recognitionService: com.bassmd.bihua.ai.InkReader?,
    modifier: Modifier = Modifier,
    bottomClearance: Dp = 0.dp,
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val searchField: @Composable (Modifier) -> Unit = { fieldModifier ->
                CappedFontScale(FIELD_TEXT_MAX_SCALE) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = fieldModifier
                            .tourAnchor("characters.search")
                            .fieldName("Search characters"),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = {
                            Text(
                                "Search characters",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            } else if (recognitionService != null) {
                                IconButton(onClick = onDrawSearch) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Draw search",
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    )
                }
            }
            val filterButton: @Composable () -> Unit = {
                Surface(
                    onClick = onOpenFilters,
                    shape = CircleShape,
                    color = if (levelFilter != null || writingOnly || frequencyLimit != null) {
                        Mint.copy(alpha = 0.28f)
                    } else {
                        PaperWarm
                    },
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
            val chips: @Composable () -> Unit = {
                CharacterStatusFilter.entries.forEach { item ->
                    FilterPill(
                        label = item.label,
                        selected = filter == item,
                        accent = Mint,
                        selectedFill = Mint.copy(alpha = 0.28f),
                        horizontalPadding = 12.dp,
                        onClick = { onFilterChange(item) },
                    )
                }
            }
            if (LocalDensity.current.fontScale > 1.3f) {
                // At AX sizes the filter button used to squeeze the placeholder
                // to "Search" and the five status chips wrapped into three rows.
                // Give the field the full width and keep the chips on one
                // horizontally scrollable line beside the button.
                searchField(Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        chips()
                    }
                    filterButton()
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    searchField(Modifier.weight(1f))
                    filterButton()
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    chips()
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
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 28.dp + bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!showHeaders) {
                items(filtered, key = { it.id }) { entry ->
                    CharacterCard(
                        entry = entry,
                        selected = entry.id == selectedId,
                        onClick = { onSelect(entry) },
                    )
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
                                selected = entry.id == selectedId,
                                onClick = { onSelect(entry) },
                            )
                        }
                    }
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
    selected: Boolean = false,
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
        color = if (selected) Sky.copy(alpha = 0.40f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (selected) Sky else InkSoft.copy(alpha = 0.12f),
        ),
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
                            .size(6.dp)
                            .background(statusColor(entry.status), RoundedCornerShape(50))
                            // The colour alone is below 3:1 on light cards, so
                            // the ring keeps the status visible without colour.
                            .border(1.dp, InkSoft.copy(alpha = 0.65f), RoundedCornerShape(50)),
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

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val compactHeight = maxHeight < 500.dp
        // iPad portrait and landscape have room for a real two-column header;
        // the phone keeps the stacked Android header in both orientations.
        // The height guard matters: iPhone landscape is wide but short, and
        // must stay on the compact stacked path.
        val wideHeader = maxWidth >= 700.dp && maxHeight >= 600.dp
        val isDark = LocalBihuaPalette.current.isDark
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = if (compactHeight) 8.dp else 16.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 14.dp),
        ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 10.dp else 14.dp),
            ) {
                if (wideHeader) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.character, fontSize = 76.sp, color = InkDark)
                            Text(reading, style = MaterialTheme.typography.titleMedium, color = InkSoft)
                            Text(entry.meaning, style = MaterialTheme.typography.bodyLarge, color = InkDark)
                            CopyMenuButton(
                                choices = listOf(
                                    CopyChoice("Copy character", ClipboardText.character(entry)),
                                    CopyChoice("Copy reading", ClipboardText.reading(entry, numbers = false)),
                                    CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                                    CopyChoice("Copy all", ClipboardText.card(entry, numbers = false)),
                                ),
                                onCopy = onCopyText,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        // The wide header gives the status its own column
                        // instead of leaving a phone-sized block against a
                        // far-right pill with dead space between them.
                        CharacterStatusBlock(
                            entry = entry,
                            isDark = isDark,
                            onCopyText = onCopyText,
                            modifier = Modifier
                                .widthIn(min = 250.dp)
                                .background(
                                    PaperWarm.copy(alpha = 0.62f),
                                    RoundedCornerShape(22.dp),
                                )
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.character,
                                fontSize = if (compactHeight) 44.sp else 76.sp,
                                color = InkDark,
                            )
                            if (compactHeight) {
                                // Landscape phones are about 400dp tall. One
                                // reading/meaning line keeps every tool and
                                // status control above the floating tab bar.
                                Text(
                                    "$reading · ${entry.meaning}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Text(
                                    reading,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkSoft,
                                )
                                Text(
                                    entry.meaning,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkDark,
                                )
                            }
                            if (!compactHeight) {
                                CopyMenuButton(
                                    choices = listOf(
                                        CopyChoice("Copy character", ClipboardText.character(entry)),
                                        CopyChoice("Copy reading", ClipboardText.reading(entry, numbers = false)),
                                        CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                                        CopyChoice("Copy all", ClipboardText.card(entry, numbers = false)),
                                    ),
                                    onCopy = onCopyText,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                        CharacterStatusBlock(
                            entry = entry,
                            isDark = isDark,
                            onCopyText = onCopyText,
                            showCopy = compactHeight,
                        )
                    }
                }
                val secondaryActions: @Composable () -> Unit = {
                    if (onCompare != null) {
                        DetailAction(
                            icon = Icons.Rounded.Compare,
                            label = "Compare",
                            onClick = onCompare,
                        )
                    }
                    if (onPaper != null) {
                        DetailAction(
                            icon = Icons.Rounded.Brush,
                            label = "Practice sheet",
                            onClick = onPaper,
                        )
                    }
                    if (onDrill != null) {
                        DetailAction(
                            icon = Icons.Rounded.Edit,
                            label = "Character drill",
                            onClick = onDrill,
                        )
                    }
                }
                val statusActions: @Composable () -> Unit = {
                    DetailButton(
                        label = if (known) "Mark learning" else "Mark known",
                        onClick = { onSetStatus(if (known) StudyStatus.LEARNING else StudyStatus.KNOWN) },
                    )
                    DetailButton(
                        label = if (inStudyList) "In study list" else "Add to list",
                        onClick = onToggleStudyList,
                    )
                }
                val studyActions: @Composable () -> Unit = {
                    onTogglePin?.let { toggle ->
                        DetailButton(
                            label = if (pinned) "Unpin" else "Pin",
                            onClick = toggle,
                        )
                    }
                    onSkip?.let { skip ->
                        DetailButton(
                            label = if (skipped) "Resume today" else "Skip today",
                            onClick = skip,
                        )
                    }
                    onSuspend?.let { suspend ->
                        DetailButton(
                            label = if (suspended) "Resume always" else "Suspend",
                            onClick = suspend,
                        )
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onPractice != null) {
                        androidx.compose.material3.Button(
                            onClick = onPractice,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Brush,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Practice this character", textAlign = TextAlign.Center)
                        }
                    }
                    if (onStrokeOrder != null) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = onStrokeOrder,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) { Text("Stroke order", textAlign = TextAlign.Center) }
                    }
                }
                if (compactHeight) {
                    // Phone landscape is only about 340dp of visible height
                    // above the floating bar. The three secondary groups keep
                    // their order but share one wrap, so every tool and status
                    // control sits on the first screen instead of peeking out
                    // from under the tab bar.
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        secondaryActions()
                        statusActions()
                        studyActions()
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        secondaryActions()
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        statusActions()
                    }
                    if (onTogglePin != null || onSkip != null || onSuspend != null) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            studyActions()
                        }
                    }
                }
                if (onReview != null) {
                    androidx.compose.material3.TextButton(
                        onClick = onReview,
                        modifier = Modifier.heightIn(min = 44.dp),
                    ) {
                        Text("Review this character")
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
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Text("Details", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    Spacer(Modifier.height(6.dp))
                    DetailRow("Level", entry.levelLabel.ifBlank { "Level ${entry.level}" })
                    if (entry.strokeCount > 0) DetailRow("Strokes", "${entry.strokeCount}")
                    entry.frequency?.let { DetailRow("Frequency rank", "#$it") }
                    if (meta != null) {
                        if (meta.radical.isNotBlank()) DetailRow("Radical", meta.radical)
                        if (meta.decomposition.isNotBlank() && structureText(meta.decomposition) != "—") {
                            DetailRow("Structure", structureText(meta.decomposition))
                            if (onOpenComponent != null) {
                                val components = structureComponents(meta.decomposition)
                                    .filter { it != entry.character && it in availableComponents }
                                if (components.isNotEmpty()) {
                                    FlowRow(
                                        modifier = Modifier.padding(start = 110.dp, top = 2.dp, bottom = 4.dp),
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
                            Spacer(Modifier.height(6.dp))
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

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    selectedFill: Color,
    onClick: () -> Unit,
    horizontalPadding: Dp = 14.dp,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) selectedFill else PaperWarm,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else InkSoft.copy(alpha = 0.16f),
        ),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .padding(horizontal = horizontalPadding, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Status, the two known dots, and (in phone landscape) the copy menu. The
 * inactive dot gets a sage ring in dark mode: a plain surfaceVariant fill is
 * nearly the same value as the night paper, so the empty half of the pair
 * disappeared.
 */
@Composable
private fun CharacterStatusBlock(
    entry: CharacterEntry,
    isDark: Boolean,
    onCopyText: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
    showCopy: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Pill(entry.status.label, statusColor(entry.status).copy(alpha = 0.55f))
            if (showCopy) {
                // Phone landscape: keep the copy menu beside the status pill
                // so it does not add a fourth row above the fold.
                CopyMenuButton(
                    choices = listOf(
                        CopyChoice("Copy character", ClipboardText.character(entry)),
                        CopyChoice("Copy reading", ClipboardText.reading(entry, numbers = false)),
                        CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                        CopyChoice("Copy all", ClipboardText.card(entry, numbers = false)),
                    ),
                    onCopy = onCopyText,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(2) { index ->
                val known = index < entry.knownDots
                Dot(
                    color = if (known) Mint else Color.Transparent,
                    size = 9.dp,
                    // An empty dot is a state cue, not decoration: a full-strength
                    // ring stays visible on paper and night surfaces.
                    borderColor = if (known) null else InkSoft,
                    borderWidth = 1.5.dp,
                )
            }
        }
        Text(
            "${entry.knownDots} of 2 known",
            style = MaterialTheme.typography.labelSmall,
            color = InkSoft,
        )
    }
}

@Composable
private fun DetailButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DetailAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PaperWarm,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val stacked = LocalDensity.current.fontScale > 1.3f
    if (stacked) {
        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = InkDark)
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = InkSoft,
            modifier = Modifier.width(110.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = InkDark,
            modifier = Modifier.weight(1f),
        )
    }
}
