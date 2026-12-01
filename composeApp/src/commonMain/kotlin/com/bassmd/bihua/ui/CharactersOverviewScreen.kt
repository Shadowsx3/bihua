@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, kotlin.time.ExperimentalTime::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Rose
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
    /** The iOS shell hides its native root bar, so Dictionary lives in this header. */
    onOpenDictionary: (() -> Unit)? = null,
    /** Bulk actions for a large library; null hides the selection entry. */
    onBulkMarkKnown: ((List<CharacterEntry>) -> Unit)? = null,
    onBulkSuspend: ((List<CharacterEntry>) -> Unit)? = null,
    onBulkReset: ((List<CharacterEntry>) -> Unit)? = null,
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
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBulkReset by remember { mutableStateOf(false) }
    val canBulk = onBulkMarkKnown != null || onBulkSuspend != null || onBulkReset != null
    val exitSelection: () -> Unit = {
        selectionMode = false
        selectedIds = emptySet()
    }
    val toggleSelected: (CharacterEntry) -> Unit = { entry ->
        selectedIds = if (entry.id in selectedIds) {
            selectedIds - entry.id
        } else {
            selectedIds + entry.id
        }
    }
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

    Box(modifier.fillMaxSize()) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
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
                    onSelect = { entry ->
                        if (selectionMode) toggleSelected(entry) else selectedId = entry.id
                    },
                    selectionMode = selectionMode,
                    selectedIds = selectedIds,
                    onToggleSelectionMode = if (canBulk) {
                        {
                            if (selectionMode) {
                                exitSelection()
                            } else {
                                selectedId = null
                                selectionMode = true
                            }
                        }
                    } else {
                        null
                    },
                    onOpenFilters = { showFilters = true },
                    onDrawSearch = { showDrawSearch = true },
                    onOpenDictionary = onOpenDictionary,
                    recognitionService = recognitionService,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    bottomClearance = bottomClearance,
                )
                val selected = selectedId?.let { id -> characters.firstOrNull { it.id == id } }
                if (selected != null && !selectionMode) {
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
                onSelect = { entry ->
                    if (selectionMode) toggleSelected(entry) else onOpen(entry)
                },
                selectionMode = selectionMode,
                selectedIds = selectedIds,
                onToggleSelectionMode = if (canBulk) {
                    {
                        if (selectionMode) {
                            exitSelection()
                        } else {
                            selectionMode = true
                        }
                    }
                } else {
                    null
                },
                onOpenFilters = { showFilters = true },
                onDrawSearch = { showDrawSearch = true },
                onOpenDictionary = onOpenDictionary,
                recognitionService = recognitionService,
                modifier = Modifier.fillMaxSize(),
                bottomClearance = bottomClearance,
            )
        }
    }
    if (selectionMode && canBulk) {
        BulkSelectionBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            count = selectedIds.size,
            bottomClearance = bottomClearance,
            onSelectAll = { selectedIds = filtered.mapTo(HashSet()) { it.id } },
            onMarkKnown = onBulkMarkKnown?.let { action ->
                {
                    action(characters.filter { it.id in selectedIds })
                    exitSelection()
                }
            },
            onSuspend = onBulkSuspend?.let { action ->
                {
                    action(characters.filter { it.id in selectedIds })
                    exitSelection()
                }
            },
            onReset = onBulkReset?.let {
                { showBulkReset = true }
            },
            onCancel = exitSelection,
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
    if (showBulkReset) {
        val chosen = characters.filter { it.id in selectedIds }
        AlertDialog(
            onDismissRequest = { showBulkReset = false },
            title = {
                Text(
                    if (chosen.size == 1) "Reset 1 character?" else "Reset ${chosen.size} characters?",
                )
            },
            text = {
                Text(
                    "They return as new and their review history is cleared. " +
                        "Notes, lists, and other characters stay. This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showBulkReset = false
                        onBulkReset?.invoke(chosen)
                        exitSelection()
                    },
                ) { Text("Reset", color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { showBulkReset = false }) { Text("Cancel") }
            },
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
    selectionMode: Boolean = false,
    selectedIds: Set<String> = emptySet(),
    onToggleSelectionMode: (() -> Unit)? = null,
    onOpenFilters: () -> Unit,
    onDrawSearch: () -> Unit,
    onOpenDictionary: (() -> Unit)?,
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
            val selectionButton: @Composable () -> Unit = {
                val toggle = onToggleSelectionMode
                if (toggle != null) {
                    Surface(
                        onClick = toggle,
                        shape = CircleShape,
                        color = if (selectionMode) Sky.copy(alpha = 0.45f) else PaperWarm,
                        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (selectionMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                                contentDescription = if (selectionMode) {
                                    "Cancel selection"
                                } else {
                                    "Select characters"
                                },
                                tint = InkDark,
                            )
                        }
                    }
                }
            }
            val dictionaryButton: @Composable () -> Unit = {
                val openDictionary = onOpenDictionary
                if (openDictionary != null) {
                    CappedFontScale(FIELD_TEXT_MAX_SCALE) {
                        Surface(
                            onClick = openDictionary,
                            shape = CircleShape,
                            color = PaperWarm,
                            border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .semantics {
                                    contentDescription = "Dictionary"
                                    role = Role.Button
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = InkDark,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    "Dictionary",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkDark,
                                    maxLines = 1,
                                )
                            }
                        }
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
            val largeText = LocalDensity.current.fontScale > 1.3f
            // The title and Dictionary action replace the native root bar. At
            // AX sizes the action row gets its own line, the search keeps the
            // full width, and the chips wrap instead of scrolling under the
            // filter button.
            if (largeText) {
                Text(
                    "Characters",
                    style = cappedTextStyle(
                        MaterialTheme.typography.headlineLarge,
                        DISPLAY_TEXT_MAX_SCALE,
                    ).wordBoundaryWrap(),
                    color = InkDark,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    dictionaryButton()
                    filterButton()
                    selectionButton()
                }
                searchField(Modifier.fillMaxWidth())
                CappedFontScale(FIELD_TEXT_MAX_SCALE) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.Start,
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        chips()
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Characters",
                        style = cappedTextStyle(
                            MaterialTheme.typography.headlineLarge,
                            DISPLAY_TEXT_MAX_SCALE,
                        ).wordBoundaryWrap(),
                        color = InkDark,
                        modifier = Modifier.weight(1f),
                    )
                    dictionaryButton()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    searchField(Modifier.weight(1f))
                    filterButton()
                    selectionButton()
                }
                // Six chips no longer fit one phone row. Wrapping from the
                // left keeps the last filter readable instead of clipping it
                // at the screen edge; AX sizes wrap the same way.
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    chips()
                }
            }
            CappedFontScale(FIELD_TEXT_MAX_SCALE) {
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
                        actionSelected = entry.id in selectedIds,
                        selectionMode = selectionMode,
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
                                actionSelected = entry.id in selectedIds,
                                selectionMode = selectionMode,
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
    actionSelected: Boolean = false,
    selectionMode: Boolean = false,
    onClick: () -> Unit,
) {
    val reading = displayCharacterReading(
        entry.character,
        entry.reading,
        entry.mode,
        LocalPinyinNumbers.current,
    )
    val known = entry.status == StudyStatus.KNOWN
    // Grouped grids hide the level label, but a completed card must still say
    // so in the spoken label as well as showing the check or status dot.
    val label = buildString {
        append("${entry.character}, $reading, ${entry.meaning}, ${entry.status.label}")
        if (known) append(", completed")
        if (actionSelected) append(", selected")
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
        color = if (selected || actionSelected) Sky.copy(alpha = 0.40f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (selected || actionSelected) Sky else InkSoft.copy(alpha = 0.12f),
        ),
    ) {
        Box {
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
        if (selectionMode) {
            Surface(
                shape = CircleShape,
                color = if (actionSelected) Mint else PaperWarm,
                border = BorderStroke(1.5.dp, InkSoft.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
            ) {
                Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    if (actionSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = InkDark,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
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
    /** The learner's study-day boundary, so history labels match Home/Progress. */
    dayStartHour: Int = 4,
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
    /** Drops the card and its history so the character returns as new. */
    onReset: (() -> Unit)? = null,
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
    val reading = displayCharacterReading(
        entry.character,
        entry.reading,
        entry.mode,
        LocalPinyinNumbers.current,
    )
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
    var confirmMature by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    if (confirmMature) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmMature = false },
            title = { Text("Show mature words?") },
            text = {
                Text(
                    "Mature words are dictionary examples with explicit meanings. " +
                        "They stay out of review cues, character cards, and word practice " +
                        "until you turn this on. You can hide them again at any time.",
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        confirmMature = false
                        onMatureChange(true)
                    },
                ) { Text("Show them") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { confirmMature = false },
                ) { Text("Keep hidden") }
            },
        )
    }

    if (confirmReset && onReset != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset ${entry.character}?") },
            text = {
                Text(
                    "This clears the card state and review history for this character. " +
                        "Notes, lists, and the other characters stay. This cannot be undone.",
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        confirmReset = false
                        onReset?.invoke()
                    },
                ) { Text("Reset", color = Rose) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { confirmReset = false },
                ) { Text("Cancel") }
            },
        )
    }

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
        // The hero glyph keeps its visual size when Dynamic Type grows; the
        // reading and meaning around it still scale and wrap.
        val glyphSize = with(LocalDensity.current) {
            (if (compactHeight) 48.dp else 76.dp).toSp()
        }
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
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 12.dp else 16.dp),
            ) {
                if (wideHeader) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(entry.character, fontSize = glyphSize, color = InkDark)
                            Text(reading, style = MaterialTheme.typography.titleMedium, color = InkSoft)
                            Text(entry.meaning, style = MaterialTheme.typography.bodyLarge, color = InkDark)
                        }
                        CharacterStatusBlock(
                            entry = entry,
                            onCopyText = onCopyText,
                            modifier = Modifier
                                .widthIn(max = 240.dp)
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
                        Text(entry.character, fontSize = glyphSize, color = InkDark)
                        Spacer(Modifier.weight(1f))
                        Spacer(Modifier.width(12.dp))
                        CharacterStatusBlock(
                            entry = entry,
                            onCopyText = onCopyText,
                            modifier = Modifier.widthIn(max = 190.dp),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    if (compactHeight) {
                        Text(
                            "$reading · ${entry.meaning}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkDark,
                        )
                    } else {
                        Text(reading, style = MaterialTheme.typography.titleMedium, color = InkSoft)
                        Text(entry.meaning, style = MaterialTheme.typography.bodyLarge, color = InkDark)
                    }
                }
                if (onPractice != null) {
                    androidx.compose.material3.Button(
                        onClick = onPractice,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .semantics { contentDescription = "Practice this character" },
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Brush,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Practice",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                val tools = buildList {
                    onStrokeOrder?.let {
                        add(PracticeTool(Icons.Rounded.FormatListNumbered, "Stroke order", it))
                    }
                    onCompare?.let {
                        add(PracticeTool(Icons.Rounded.Compare, "Compare", it))
                    }
                    onPaper?.let {
                        add(PracticeTool(Icons.Rounded.Print, "Practice sheet", it))
                    }
                    onDrill?.let {
                        add(PracticeTool(Icons.Rounded.Edit, "Character drill", it))
                    }
                }
                if (tools.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Practice tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                        PracticeToolGrid(tools)
                    }
                }
                SoftCard(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Manage", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Spacer(Modifier.height(4.dp))
                        ManageSwitchRow(
                            title = "Mark known",
                            detail = if (known) "Known" else "Not marked known",
                            checked = known,
                            onCheckedChange = { checked ->
                                onSetStatus(
                                    if (checked) StudyStatus.KNOWN else StudyStatus.LEARNING,
                                )
                            },
                        )
                        ManageDivider()
                        ManageActionRow(
                            title = "Add to study list",
                            detail = if (inStudyList) "In your study list" else null,
                            onClick = onToggleStudyList,
                        ) {
                            Icon(
                                if (inStudyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = InkSoft,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        onTogglePin?.let { toggle ->
                            ManageDivider()
                            ManageSwitchRow(
                                title = "Pin",
                                detail = if (pinned) "Pinned to the top" else "Keep it near the top",
                                checked = pinned,
                                onCheckedChange = { toggle() },
                            )
                        }
                        onSkip?.let { skip ->
                            ManageDivider()
                            ManageSwitchRow(
                                title = "Skip today",
                                detail = if (skipped) "Hidden until tomorrow" else "Hide it until tomorrow",
                                checked = skipped,
                                onCheckedChange = { skip() },
                            )
                        }
                        onSuspend?.let { suspend ->
                            ManageDivider()
                            ManageActionRow(
                                title = if (suspended) "Resume always" else "Suspend",
                                detail = if (suspended) "Paused from reviews" else "Pause it from reviews",
                                onClick = suspend,
                            ) {
                                Icon(
                                    if (suspended) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = null,
                                    tint = InkSoft,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        onReview?.let { review ->
                            ManageDivider()
                            ManageActionRow(
                                title = "Review this character",
                                onClick = review,
                            ) {
                                Icon(
                                    Icons.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = InkSoft,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        onReset?.let {
                            ManageDivider()
                            ManageActionRow(
                                title = "Reset this character",
                                detail = "Returns as new; review history is cleared",
                                onClick = { confirmReset = true },
                            ) {
                                Icon(
                                    Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = Rose,
                                    modifier = Modifier.size(20.dp),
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
                                    DetailTokenRow("Components", components, onOpenComponent)
                                }
                            }
                        }
                        if (meta.etymology.isNotBlank()) {
                            DetailRow("Etymology", meta.etymology)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Radical: a shared building block. Components: the parts inside. " +
                                "Etymology: where the character comes from.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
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
                                                Pinyin.display(member.reading, member.mode, numbers = LocalPinyinNumbers.current),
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
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    if (includeMature) {
                                        onMatureChange(false)
                                    } else {
                                        confirmMature = true
                                    }
                                },
                            ) {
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
                        val today = com.bassmd.bihua.settings.DayBoundary.date(now, dayStartHour)
                        history.take(10).forEach { event ->
                            val eventDay = com.bassmd.bihua.settings.DayBoundary.date(
                                event.atMs,
                                dayStartHour,
                            )
                            val days = (today.toEpochDays() - eventDay.toEpochDays())
                                .toInt()
                                .coerceAtLeast(0)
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
    LEECH("Tricky", StudyStatus.LEECH),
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
 * Status, the two known dots, and the copy menu. The copy action stays a small
 * icon so the header has one quiet control instead of another capsule.
 */
@Composable
private fun CharacterStatusBlock(
    entry: CharacterEntry,
    onCopyText: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Pill(entry.status.label, statusColor(entry.status).copy(alpha = 0.55f))
            CopyMenuButton(
                choices = listOf(
                    CopyChoice("Copy character", ClipboardText.character(entry)),
                    CopyChoice("Copy reading", ClipboardText.reading(entry, numbers = LocalPinyinNumbers.current)),
                    CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                    CopyChoice("Copy all", ClipboardText.card(entry, numbers = LocalPinyinNumbers.current)),
                ),
                onCopy = onCopyText,
            )
        }
        Spacer(Modifier.height(6.dp))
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
            textAlign = TextAlign.End,
        )
    }
}

private class PracticeTool(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
)

@Composable
private fun PracticeToolGrid(tools: List<PracticeTool>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tools.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { tool ->
                    PracticeToolTile(tool, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PracticeToolTile(
    tool: PracticeTool,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = tool.onClick,
        shape = RoundedCornerShape(18.dp),
        color = Paper,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.12f)),
        modifier = modifier.heightIn(min = 88.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            // Keep the 2x2 shape at accessibility sizes while preventing a
            // single word from breaking mid-word. The label still grows with
            // Dynamic Type, but stops at the width the tile can actually draw.
            val scaledDefault = with(LocalDensity.current) { 14.sp.toDp() }
            val fitted = minOf(scaledDefault, maxWidth / 5.6f)
            val labelStyle = MaterialTheme.typography.labelLarge.copy(
                fontSize = with(LocalDensity.current) { fitted.toSp() },
                lineHeight = with(LocalDensity.current) { (fitted * 1.2f).toSp() },
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    tool.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    tool.label,
                    style = labelStyle,
                    color = InkDark,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ManageSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    detail: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ManageActionRow(
    title: String,
    onClick: () -> Unit,
    detail: String? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
        }
        trailing()
    }
}

@Composable
private fun ManageDivider() {
    HorizontalDivider(color = InkSoft.copy(alpha = 0.12f))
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

@Composable
private fun DetailTokenRow(
    label: String,
    tokens: List<String>,
    onOpen: (String) -> Unit,
) {
    val stacked = LocalDensity.current.fontScale > 1.3f
    val content: @Composable () -> Unit = {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tokens.forEach { token ->
                FilterChip(
                    selected = false,
                    onClick = { onOpen(token) },
                    label = { Text(token) },
                    shape = CircleShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                )
            }
        }
    }
    if (stacked) {
        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
            Spacer(Modifier.height(4.dp))
            content()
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
        Box(Modifier.weight(1f)) { content() }
    }
}

/**
 * The phone/tablet bulk bar. FlowRow keeps every action reachable at AX sizes;
 * a plain Row crushed the last button to zero width.
 */
@Composable
private fun BulkSelectionBar(
    modifier: Modifier = Modifier,
    count: Int,
    bottomClearance: Dp,
    onSelectAll: () -> Unit,
    onMarkKnown: (() -> Unit)?,
    onSuspend: (() -> Unit)?,
    onReset: (() -> Unit)?,
    onCancel: () -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp + bottomClearance),
        shape = RoundedCornerShape(24.dp),
        color = PaperWarm,
        tonalElevation = 6.dp,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$count selected",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onSelectAll) { Text("Select all") }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                onMarkKnown?.let { action ->
                    TextButton(onClick = action) { Text("Mark known") }
                }
                onSuspend?.let { action ->
                    TextButton(onClick = action) { Text("Suspend") }
                }
                onReset?.let { action ->
                    TextButton(onClick = action) { Text("Reset", color = Rose) }
                }
                TextButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    }
}
