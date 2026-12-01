@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.bassmd.bihua.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.DictionarySource
import com.bassmd.bihua.content.hasHanCharacter
import com.bassmd.bihua.content.Pinyin
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.content.WordResult
import com.bassmd.bihua.content.visible
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.content.LocalContentRepository
import com.bassmd.bihua.progress.LocalProgressStore
import com.bassmd.bihua.progress.WordPracticeEntry
import com.bassmd.bihua.learn.MnemonicEditDialog
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.ReviewEntry
import com.bassmd.bihua.ui.components.BihuaSnackbarHost
import com.bassmd.bihua.ui.components.Dot
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.GuideGreen
import com.bassmd.bihua.ui.theme.Butter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.bassmd.bihua.ui.theme.AccentInk
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky
import kotlinx.coroutines.launch

enum class StatusFilter(val label: String, val status: StudyStatus?) {    ALL("All", null),
    NEW("New", StudyStatus.NEW),
    LEARNING("Learning", StudyStatus.LEARNING),
    REVIEW("Review", StudyStatus.REVIEW),
    KNOWN("Known", StudyStatus.KNOWN),
    LEECH("Tricky", StudyStatus.LEECH),
}

/**
 * Browse, search, and act on characters. On a wide window the detail panel sits
 * beside the grid; on a compact window it replaces the grid.
 */
@Composable
fun CharactersScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    onPractice: (CharacterEntry) -> Unit,
    initialId: String? = null,
    shareIdenticalGlyphs: Boolean = true,
    sharingOverrides: Map<String, Boolean> = emptyMap(),
    onSharingOverride: (String, Boolean?) -> Unit = { _, _ -> },
    speechEnabled: Boolean = true,
    onCompare: (CharacterEntry) -> Unit = {},
    onCompareFamily: (List<CharacterEntry>) -> Unit = {},
    onPracticeWord: (WordContext) -> Unit = {},
    onPaperCharacter: (CharacterEntry) -> Unit = {},
    priorityIds: Set<String> = emptySet(),
    skippedIds: Set<String> = emptySet(),
    suspendedIds: Set<String> = emptySet(),
    studyList: List<String> = emptyList(),
    onPrioritize: (CharacterEntry, Boolean) -> Unit = { _, _ -> },
    onSkip: (CharacterEntry, Boolean) -> Unit = { _, _ -> },
    onSuspend: (CharacterEntry, Boolean) -> Unit = { _, _ -> },
    /** Drops one character's card and review history so it returns as new. */
    onResetCharacter: suspend (CharacterEntry) -> Boolean = { false },
    /** Marks several characters known at once (bulk selection). */
    onMarkKnownMany: suspend (List<CharacterEntry>) -> Boolean = { false },
    onToggleStudyList: (CharacterEntry) -> Unit = {},
    brush: com.bassmd.bihua.settings.BrushConfig = com.bassmd.bihua.settings.BrushConfig(),
    allowFinger: Boolean = false,
    memoryLevels: Map<String, com.bassmd.bihua.progress.MemoryLevel> = emptyMap(),
    onSetMemoryLevel: (CharacterEntry, com.bassmd.bihua.progress.MemoryLevel?) -> Unit = { _, _ -> },
    onSpeak: (String) -> Unit = {},
    includeMatureContent: Boolean = false,
    meaningSynonyms: Map<String, List<String>> = emptyMap(),
    onAddMeaningSynonym: (String, String) -> Unit = { _, _ -> },
    onRemoveMeaningSynonym: (String, String) -> Unit = { _, _ -> },
    onCharacterSelected: (String?) -> Unit = {},
    mnemonicOpen: Boolean = false,
    onMnemonicOpenChange: (Boolean) -> Unit = {},
    detailStateHolder: androidx.compose.runtime.saveable.SaveableStateHolder =
        androidx.compose.runtime.saveable.rememberSaveableStateHolder(),
    recognitionService: com.bassmd.bihua.ai.InkRecognitionService? = null,
    browseState: CharactersBrowseState = rememberCharactersBrowseState(),
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var query by browseState.queryState
    var filter by browseState.filterState
    var selectedId by browseState.selectedIdState
    // Keeps the same glyph selected when the learner switches script.
    var selectedGlyph by browseState.selectedGlyphState
    // The wide layout selects a pane character without pushing the detail page.
    // Only an explicit tap (or the dictionary's Open character) opens it on a
    // compact window, so turning back from landscape does not replace a search
    // result grid with a character page.
    var detailPushed by browseState.detailPushedState
    var showReset by remember { mutableStateOf(false) }
    var showBulkReset by remember { mutableStateOf(false) }
    var resetChecked by remember { mutableStateOf(false) }
    var levelFilter by browseState.levelFilterState
    var frequencyLimit by browseState.frequencyLimitState
    var writingOnly by browseState.writingOnlyState
    var showFilters by remember { mutableStateOf(false) }
    var showDrawSearch by remember { mutableStateOf(false) }
    var showDictionary by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val exitSelection = {
        selectionMode = false
        selectedIds = emptySet()
    }

    val all = characters
    val counts = remember(all) { all.groupingBy { it.status }.eachCount() }
    val activeFilterCount = remember(levelFilter, frequencyLimit, writingOnly) {
        listOfNotNull(
            levelFilter,
            frequencyLimit?.let { "Top $it" },
            "Writing set".takeIf { writingOnly },
        ).size
    }
    val gridState = browseState.gridState
    val characterSet = remember(all) { all.mapTo(HashSet()) { it.character } }
    val allById = remember(all) { all.associateBy { it.id } }
    val filtered = remember(all, query, filter, levelFilter, frequencyLimit, writingOnly) {
        val needle = query.trim()
        all.filter { entry ->
            val matchesQuery = com.bassmd.bihua.content.CharacterSearch.matches(entry, needle)
            val matchesFilter = filter.status == null || entry.status == filter.status
            val matchesLevel = levelFilter == null || entry.levelLabel == levelFilter
            val matchesFrequency = frequencyLimit == null ||
                (entry.frequency != null && entry.frequency <= frequencyLimit!!)
            val matchesWriting = !writingOnly || entry.writingSet
            matchesQuery && matchesFilter && matchesLevel && matchesFrequency && matchesWriting
        }
    }
    val selected = selectedId?.let { allById[it] }
    androidx.activity.compose.BackHandler(enabled = selected != null) {
        selectedId = null
        detailPushed = false
    }
    // Hoist the open character so a layout change (phone to landscape or a
    // foldable opening) cannot close a page the learner is reading.
    LaunchedEffect(selectedId) {
        onCharacterSelected(selectedId)
    }
    val repository = LocalContentRepository.current
    val progressStore = LocalProgressStore.current
    val dictionarySource = remember(repository, progressStore) {
        if (repository == null || progressStore == null) {
            null
        } else {
            object : DictionarySource {
                override suspend fun searchWords(
                    mode: StudyMode,
                    query: String,
                    limit: Int,
                    includeMature: Boolean,
                ): List<WordResult> = repository.searchWords(mode, query, limit, includeMature)

                override suspend fun words(
                    characterId: String,
                    includeMature: Boolean,
                ): List<WordContext> = repository.words(characterId, includeMature)

                override suspend fun recentWordPractice(
                    mode: StudyMode,
                    limit: Int,
                    includeMature: Boolean,
                ): List<WordPracticeEntry> =
                    progressStore.recentWordPractice(mode, limit, includeMature)
            }
        }
    }
    LaunchedEffect(mode) {
        showDictionary = false
        // The same index is a different character in another script. Return to
        // the top so a language switch never lands the learner mid-list.
        gridState.scrollToItem(0)
    }
    var sharedModes by remember { mutableStateOf(emptyList<StudyMode>()) }
    LaunchedEffect(selected?.id, repository) {
        sharedModes = repository?.sharedModes(selected?.id.orEmpty()).orEmpty()
    }

    LaunchedEffect(initialId) {
        if (initialId != null) {
            selectedId = initialId
            detailPushed = true
        }
    }
    LaunchedEffect(selected?.id) {
        if (selected != null) selectedGlyph = selected.character
    }
    LaunchedEffect(mode, all) {
        // A rotation or a script reload can briefly hand us an empty list.
        // Dropping the selection then would close the detail page (and an open
        // mnemonic sheet) for no reason, so wait for real content.
        if (all.isNotEmpty() && all.none { it.id == selectedId }) {
            val sameGlyph = selectedGlyph?.let { glyph -> all.firstOrNull { it.character == glyph } }
            selectedId = sameGlyph?.id
            selectedGlyph = sameGlyph?.character
        }
    }

    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val book = LocalFoldState.current == FoldState.BOOK
            val wide = maxWidth >= if (book) 700.dp else 780.dp
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        ListHeader(
                            query = query,
                            onQueryChange = { query = it },
                            filter = filter,
                            onFilterChange = { filter = it },
                            counts = counts,
                            total = all.size,
                            mode = mode,
                            levelFilter = levelFilter,
                            frequencyLimit = frequencyLimit,
                            writingOnly = writingOnly,
                            activeFilters = activeFilterCount,
                            onOpenFilters = { showFilters = true },
                            onDrawSearch = { showDrawSearch = true },
                            onOpenDictionary = { showDictionary = true },
                            wrapFilters = LocalFoldState.current == FoldState.BOOK,
                            selectionMode = selectionMode,
                            onToggleSelectionMode = {
                                if (selectionMode) {
                                    exitSelection()
                                } else {
                                    selectedId = null
                                    detailPushed = false
                                    selectionMode = true
                                }
                            },
                        )
                        CharacterGrid(
                            entries = filtered,
                            selectedId = selectedId,
                            queryActive = query.isNotBlank(),
                            onSelect = {
                                if (selectionMode) {
                                    selectedIds = if (it.id in selectedIds) selectedIds - it.id else selectedIds + it.id
                                } else {
                                    selectedId = it.id
                                }
                            },
                            state = gridState,
                            selectionMode = selectionMode,
                            selectedIds = selectedIds,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (selected != null) {
                        Box(
                            modifier = Modifier
                                .width(if (book) 420.dp else 390.dp)
                                .fillMaxSize()
                                .padding(start = 4.dp),
                        ) {
                            CharacterDetailHost(detailStateHolder, selected) {
                                CharacterDetail(
                                    entry = selected,
                                    pinned = selected.id in priorityIds,
                                    skipped = selected.id in skippedIds,
                                    inStudyList = selected.id in studyList,
                                    memoryLevel = memoryLevels[selected.id],
                                    onSetMemoryLevel = { level -> onSetMemoryLevel(selected, level) },
                                    onSpeak = { text -> onSpeak(text) },
                                    onOpenComponent = { component ->
                                        all.firstOrNull { it.character == component }
                                            ?.let { selectedId = it.id }
                                    },
                                    availableComponents = characterSet,
                                    shareIdenticalGlyphs = shareIdenticalGlyphs,
                                    sharedModes = sharedModes,
                                    sharingOverride = sharingOverrides[selected.glyphGroupId],
                                    sharingEffective = sharingOverrides[selected.glyphGroupId] ?: shareIdenticalGlyphs,
                                    onSharingOverride = { value -> onSharingOverride(selected.glyphGroupId, value) },
                                    speechEnabled = speechEnabled,
                                    onCompare = { onCompare(selected) },
                                    onCompareFamily = onCompareFamily,
                                    onPracticeWord = onPracticeWord,
                                    includeMatureContent = includeMatureContent,
                                    onPaper = { onPaperCharacter(selected) },
                                    onPractice = { onPractice(selected) },
                                    onNoteSaved = { scope.launch { snackbar.showSnackbar("Note saved.") } },
                                    onPrioritize = {
                                        val next = selected.id !in priorityIds
                                        onPrioritize(selected, next)
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (next) "Pinned to the front of today's queue." else "Pin removed."
                                            )
                                        }
                                    },
                                    suspended = selected.id in suspendedIds,
                                    onSuspend = {
                                        val next = selected.id !in suspendedIds
                                        onSuspend(selected, next)
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (next) "Suspended until you resume it. Memory is untouched." else "Back in the queue."
                                            )
                                        }
                                    },
                                    onSkip = {
                                        val next = selected.id !in skippedIds
                                        onSkip(selected, next)
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (next) "Skipped until the next day. Memory is untouched." else "Back in today's queue."
                                            )
                                        }
                                    },
                                    onAddToList = {
                                        val adding = selected.id !in studyList
                                        onToggleStudyList(selected)
                                        com.bassmd.bihua.audio.Sfx.play(
                                            if (adding) {
                                                com.bassmd.bihua.audio.Sfx.Effect.ADD
                                            } else {
                                                com.bassmd.bihua.audio.Sfx.Effect.TICK
                                            },
                                        )
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                if (adding) "Added to the active list." else "Removed from the active list."
                                            )
                                        }
                                    },
                                    onReset = { showReset = true },
                                    synonyms = meaningSynonyms[selected.id].orEmpty(),
                                    onAddSynonym = { text -> onAddMeaningSynonym(selected.id, text) },
                                    onRemoveSynonym = { text -> onRemoveMeaningSynonym(selected.id, text) },
                                    mnemonicOpen = mnemonicOpen,
                                    onMnemonicOpenChange = onMnemonicOpenChange,
                                )
                            }
                        }
                    } else {
                        EmptyDetail(modifier = Modifier.width(390.dp))
                    }
                }
            } else {
                if (selected != null && detailPushed) {
                    Column(Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = {
                                selectedId = null
                                detailPushed = false
                            }) {
                                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                            }
                            Text("Characters", style = MaterialTheme.typography.titleLarge)
                        }
                        CharacterDetailHost(detailStateHolder, selected) {
                            CharacterDetail(
                                entry = selected,
                                pinned = selected.id in priorityIds,
                                skipped = selected.id in skippedIds,
                                inStudyList = selected.id in studyList,
                                memoryLevel = memoryLevels[selected.id],
                                onSetMemoryLevel = { level -> onSetMemoryLevel(selected, level) },
                                onSpeak = { text -> onSpeak(text) },
                                onOpenComponent = { component ->
                                    all.firstOrNull { it.character == component }
                                        ?.let { selectedId = it.id }
                                },
                                availableComponents = characterSet,
                                shareIdenticalGlyphs = shareIdenticalGlyphs,
                                sharedModes = sharedModes,
                                sharingOverride = sharingOverrides[selected.glyphGroupId],
                                sharingEffective = sharingOverrides[selected.glyphGroupId] ?: shareIdenticalGlyphs,
                                onSharingOverride = { value -> onSharingOverride(selected.glyphGroupId, value) },
                                speechEnabled = speechEnabled,
                                onCompare = { onCompare(selected) },
                                onCompareFamily = onCompareFamily,
                                onPracticeWord = onPracticeWord,
                                includeMatureContent = includeMatureContent,
                                onPaper = { onPaperCharacter(selected) },
                                onPractice = { onPractice(selected) },
                                onNoteSaved = { scope.launch { snackbar.showSnackbar("Note saved.") } },
                                onPrioritize = {
                                    val next = selected.id !in priorityIds
                                    onPrioritize(selected, next)
                                    scope.launch {
                                        snackbar.showSnackbar(
                                            if (next) "Pinned to the front of today's queue." else "Pin removed."
                                        )
                                    }
                                },
                                suspended = selected.id in suspendedIds,
                                onSuspend = {
                                    val next = selected.id !in suspendedIds
                                    onSuspend(selected, next)
                                    scope.launch {
                                        snackbar.showSnackbar(
                                            if (next) "Suspended until you resume it. Memory is untouched." else "Back in the queue."
                                        )
                                    }
                                },
                                onSkip = {
                                    val next = selected.id !in skippedIds
                                    onSkip(selected, next)
                                    scope.launch {
                                        snackbar.showSnackbar(
                                            if (next) "Skipped until the next day. Memory is untouched." else "Back in today's queue."
                                        )
                                    }
                                },
                                onAddToList = {
                                    val adding = selected.id !in studyList
                                    onToggleStudyList(selected)
                                    com.bassmd.bihua.audio.Sfx.play(
                                        if (adding) {
                                            com.bassmd.bihua.audio.Sfx.Effect.ADD
                                        } else {
                                            com.bassmd.bihua.audio.Sfx.Effect.TICK
                                        },
                                    )
                                    scope.launch {
                                        snackbar.showSnackbar(
                                            if (adding) "Added to the active list." else "Removed from the active list."
                                        )
                                    }
                                },
                                onReset = { showReset = true },
                                synonyms = meaningSynonyms[selected.id].orEmpty(),
                                onAddSynonym = { text -> onAddMeaningSynonym(selected.id, text) },
                                onRemoveSynonym = { text -> onRemoveMeaningSynonym(selected.id, text) },
                                mnemonicOpen = mnemonicOpen,
                                onMnemonicOpenChange = onMnemonicOpenChange,
                            )
                        }

                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        ListHeader(
                            query = query,
                            onQueryChange = { query = it },
                            filter = filter,
                            onFilterChange = { filter = it },
                            counts = counts,
                            total = all.size,
                            mode = mode,
                            levelFilter = levelFilter,
                            frequencyLimit = frequencyLimit,
                            writingOnly = writingOnly,
                            activeFilters = activeFilterCount,
                            onOpenFilters = { showFilters = true },
                            onDrawSearch = { showDrawSearch = true },
                            onOpenDictionary = { showDictionary = true },
                            wrapFilters = LocalFoldState.current == FoldState.BOOK,
                            selectionMode = selectionMode,
                            onToggleSelectionMode = {
                                if (selectionMode) {
                                    exitSelection()
                                } else {
                                    selectedId = null
                                    detailPushed = false
                                    selectionMode = true
                                }
                            },
                        )
                        CharacterGrid(
                            entries = filtered,
                            selectedId = selectedId,
                            queryActive = query.isNotBlank(),
                            onSelect = { entry ->
                                if (selectionMode) {
                                    selectedIds = if (entry.id in selectedIds) {
                                        selectedIds - entry.id
                                    } else {
                                        selectedIds + entry.id
                                    }
                                } else {
                                    selectedId = entry.id
                                    detailPushed = true
                                }
                            },
                            state = gridState,
                            selectionMode = selectionMode,
                            selectedIds = selectedIds,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        if (selectionMode) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp, start = 16.dp, end = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = PaperWarm,
                tonalElevation = 6.dp,
            ) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${selectedIds.size} selected",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = { selectedIds = filtered.mapTo(HashSet()) { it.id } },
                        ) { Text("Select all") }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        val chosen = all.filter { it.id in selectedIds }
                        val enabled = chosen.isNotEmpty()
                        TextButton(
                            enabled = enabled,
                            onClick = {
                                scope.launch {
                                    val ok = onMarkKnownMany(chosen)
                                    exitSelection()
                                    snackbar.showSnackbar(
                                        if (ok) {
                                            "${chosen.size} marked as known."
                                        } else {
                                            "Could not mark those characters. Try again."
                                        }
                                    )
                                }
                            },
                        ) { Text("Mark known") }
                        TextButton(
                            enabled = enabled,
                            onClick = {
                                chosen.filter { it.id !in suspendedIds }
                                    .forEach { onSuspend(it, true) }
                                exitSelection()
                                scope.launch {
                                    snackbar.showSnackbar("${chosen.size} paused from reviews.")
                                }
                            },
                        ) { Text("Suspend") }
                        TextButton(
                            enabled = enabled,
                            onClick = { showBulkReset = true },
                        ) {
                            Text("Reset", color = MaterialTheme.colorScheme.error)
                        }
                        TextButton(onClick = exitSelection) { Text("Cancel") }
                    }
                }
            }
        }
        BihuaSnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = if (selectionMode) 210.dp else 96.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
        )
    }

    val source = dictionarySource
    if (showDictionary && source != null) {
        DictionaryDialog(onClose = { showDictionary = false }) {
            DictionaryScreen(
                mode = mode,
                includeMatureContent = includeMatureContent,
                source = source,
                initialQuery = query,
                characters = all,
                speechEnabled = speechEnabled,
                onSpeak = { text -> onSpeak(text) },
                onPracticeWord = { word ->
                    showDictionary = false
                    onPracticeWord(word)
                },
                onOpenCharacter = { id ->
                    showDictionary = false
                    if (allById.containsKey(id)) {
                        selectedId = id
                        detailPushed = true
                    }
                },
                onCopyText = { text ->
                    com.bassmd.bihua.platform.Services.current.clipboard.copy(text)
                },
                onClose = { showDictionary = false },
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
                scope.launch {
                    val direct = all.firstOrNull { it.character == glyph }
                    val byVariant = if (direct == null) {
                        val variants = repository?.variants(glyph).orEmpty()
                        all.firstOrNull { it.character in variants }
                    } else {
                        null
                    }
                    val match = direct ?: byVariant
                    if (match != null) {
                        selectedId = match.id
                        selectedGlyph = match.character
                        query = ""
                    } else {
                        query = glyph
                    }
                }
            },
            onDismiss = { showDrawSearch = false },
        )
    }

    if (showFilters) {
        FilterSheet(
            levels = all.map { it.levelLabel }.distinct(),
            hasFrequency = all.any { it.frequency != null },
            hasWriting = all.any { it.writingSet },
            level = levelFilter,
            frequencyLimit = frequencyLimit,
            writingOnly = writingOnly,
            onLevel = { levelFilter = it },
            onFrequency = { frequencyLimit = it },
            onWritingOnly = { writingOnly = it },
            onClear = {
                levelFilter = null
                frequencyLimit = null
                writingOnly = false
                filter = StatusFilter.ALL
            },
            onDismiss = { showFilters = false },
        )
    }

    if (showReset && selected != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showReset = false; resetChecked = false },
            title = { Text("Reset ${selected.character}?") },
            text = {
                Column {
                    Text("This clears the card state and review history for this character. Notes, lists, and the other characters stay.")
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = resetChecked,
                            onCheckedChange = { resetChecked = it },
                        )
                        Text("I understand this cannot be undone.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val entry = selected
                        showReset = false
                        resetChecked = false
                        if (entry != null) {
                            scope.launch {
                                val ok = onResetCharacter(entry)
                                snackbar.showSnackbar(
                                    if (ok) {
                                        "${entry.character} is new again."
                                    } else {
                                        "Could not reset ${entry.character}. Try again."
                                    }
                                )
                            }
                        }
                    },
                    enabled = resetChecked,
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false; resetChecked = false }) { Text("Cancel") }
            },
        )
    }
    if (showBulkReset) {
        val chosen = all.filter { it.id in selectedIds }
        androidx.compose.material3.AlertDialog(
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
                Button(
                    onClick = {
                        showBulkReset = false
                        scope.launch {
                            var failures = 0
                            chosen.forEach { if (!onResetCharacter(it)) failures++ }
                            exitSelection()
                            snackbar.showSnackbar(
                                when {
                                    failures == 0 && chosen.size == 1 ->
                                        "1 character is new again."
                                    failures == 0 ->
                                        "${chosen.size} characters are new again."
                                    failures == 1 ->
                                        "1 character could not be reset. Try again."
                                    else ->
                                        "$failures characters could not be reset. Try again."
                                }
                            )
                        }
                    },
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showBulkReset = false }) { Text("Cancel") }
            },
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(
    levels: List<String>,
    hasFrequency: Boolean,
    hasWriting: Boolean,
    level: String?,
    frequencyLimit: Int?,
    writingOnly: Boolean,
    onLevel: (String?) -> Unit,
    onFrequency: (Int?) -> Unit,
    onWritingOnly: (Boolean) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Filters", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onClear) { Text("Clear all") }
            }
            Text("Level", style = MaterialTheme.typography.titleSmall, color = InkDark)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = level == null, onClick = { onLevel(null) }, label = { Text("All") }, shape = CircleShape)
                levels.forEach { label ->
                    FilterChip(
                        selected = level == label,
                        onClick = { onLevel(if (level == label) null else label) },
                        label = { Text(label) },
                        shape = CircleShape,
                    )
                }
            }
            if (hasFrequency) {
                Text("Frequency", style = MaterialTheme.typography.titleSmall, color = InkDark)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(500, 1000, 2000).forEach { limit ->
                        FilterChip(
                            selected = frequencyLimit == limit,
                            onClick = { onFrequency(if (frequencyLimit == limit) null else limit) },
                            label = { Text("Top $limit") },
                            shape = CircleShape,
                        )
                    }
                }
            }
            if (hasWriting) {
                FilterChip(
                    selected = writingOnly,
                    onClick = { onWritingOnly(!writingOnly) },
                    label = { Text("Writing set only") },
                    shape = CircleShape,
                )
            }
        }
    }
}

private fun StudyMode.plainName(): String = when (this) {
    StudyMode.SIMPLIFIED -> "Simplified"
    StudyMode.TRADITIONAL -> "Traditional"
    StudyMode.JAPANESE -> "Japanese"
    StudyMode.KOREAN -> "Korean"
}

@Composable
private fun ListHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    filter: StatusFilter,
    onFilterChange: (StatusFilter) -> Unit,
    counts: Map<StudyStatus, Int>,
    total: Int,
    mode: StudyMode,
    levelFilter: String?,
    frequencyLimit: Int?,
    writingOnly: Boolean,
    activeFilters: Int,
    onOpenFilters: () -> Unit,
    onDrawSearch: () -> Unit,
    onOpenDictionary: () -> Unit,
    wrapFilters: Boolean = false,
    selectionMode: Boolean = false,
    onToggleSelectionMode: () -> Unit = {},
) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Characters",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                )
                Text(
                    "${formatCompactCount(total)} in ${mode.plainName()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .tourAnchor("characters.search"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        "Character, meaning, or reading",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    Row {
                        IconButton(onClick = onDrawSearch) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Search by drawing")
                        }
                        if (query.isNotBlank()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
            Spacer(Modifier.width(6.dp))
            Surface(
                onClick = onOpenFilters,
                shape = CircleShape,
                color = if (activeFilters > 0) Sky.copy(alpha = 0.55f) else PaperWarm,
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Filters", tint = InkDark)
                    if (activeFilters > 0) {
                        Surface(
                            shape = CircleShape,
                            color = InkDark,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 5.dp, end = 5.dp),
                        ) {
                            Text(
                                "$activeFilters",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentInk,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            Surface(
                onClick = onToggleSelectionMode,
                shape = CircleShape,
                color = if (selectionMode) Sky.copy(alpha = 0.55f) else PaperWarm,
            ) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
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
        Spacer(Modifier.height(6.dp))
        if (wrapFilters) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TextButton(onClick = onOpenDictionary) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Dictionary")
                }
                StatusFilter.entries.forEach { item ->
                    val count = if (item.status == null) total else counts[item.status] ?: 0
                    FilterChip(
                        selected = filter == item,
                        onClick = { onFilterChange(item) },
                        label = { Text("${item.label} ${formatCompactCount(count)}") },
                        shape = CircleShape,
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    TextButton(onClick = onOpenDictionary) {
                        Icon(
                            Icons.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Dictionary")
                    }
                }
                items(StatusFilter.entries) { item ->
                    val count = if (item.status == null) total else counts[item.status] ?: 0
                    FilterChip(
                        selected = filter == item,
                        onClick = { onFilterChange(item) },
                        label = { Text("${item.label} ${formatCompactCount(count)}") },
                        shape = CircleShape,
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterGrid(
    entries: List<CharacterEntry>,
    selectedId: String?,
    queryActive: Boolean,
    onSelect: (CharacterEntry) -> Unit,
    state: LazyGridState,
    modifier: Modifier = Modifier,
    selectionMode: Boolean = false,
    selectedIds: Set<String> = emptySet(),
) {
    if (entries.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Rounded.FilterAlt, contentDescription = null, tint = InkSoft, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text("Nothing matches that filter.", style = MaterialTheme.typography.titleMedium)
            Text(
                "Try another status, script, or search.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                textAlign = TextAlign.Center,
            )
        }
        return
    }
    val groups = remember(entries) {
        val grouped = LinkedHashMap<String, MutableList<CharacterEntry>>()
        entries.forEach { entry ->
            val label = entry.levelLabel.ifBlank { "Level ${entry.level}" }
            grouped.getOrPut(label) { mutableListOf() }.add(entry)
        }
        grouped.toList()
    }
    var collapsed by remember { mutableStateOf<Set<String>>(emptySet()) }
    val showHeaders = !queryActive && groups.size > 1
    LazyVerticalGrid(
        columns = GridCells.Adaptive(86.dp),
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (!showHeaders) {
            items(entries, key = { it.id }, contentType = { "character" }) { entry ->
                CharacterTile(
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
                    key = "category:$label",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "category",
                ) {
                    CategoryHeader(
                        label = label,
                        count = group.size,
                        collapsed = isCollapsed,
                        onToggle = {
                            collapsed = if (isCollapsed) collapsed - label else collapsed + label
                        },
                    )
                }
                if (!isCollapsed) {
                    items(group, key = { it.id }, contentType = { "character" }) { entry ->
                        CharacterTile(
                            entry = entry,
                            selected = entry.id == selectedId,
                            showLevelLabel = false,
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

@Composable
private fun CategoryHeader(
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
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                modifier = Modifier.weight(1f),
            )
            Pill(
                text = formatCompactCount(count),
                color = Lilac.copy(alpha = 0.20f),
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (collapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                contentDescription = if (collapsed) "Expand $label" else "Collapse $label",
                tint = InkSoft,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun CharacterTile(
    entry: CharacterEntry,
    selected: Boolean,
    showLevelLabel: Boolean = true,
    actionSelected: Boolean = false,
    selectionMode: Boolean = false,
    onClick: () -> Unit,
) {
    // These are pure text transforms. Cache them per card so scrolling never
    // repeats tone/romanisation work for a tile that is already on screen.
    val pinyinNumbers = LocalPinyinNumbers.current
    val reading = remember(entry.character, entry.reading, entry.mode, pinyinNumbers) {
        displayCharacterReading(entry.character, entry.reading, entry.mode, pinyinNumbers)
    }
    val detail = remember(entry.level, entry.levelLabel, entry.status, showLevelLabel) {
        if (showLevelLabel) {
            entry.levelLabel.ifBlank { "Level ${entry.level}" }
        } else {
            entry.status.label
        }
    }
    val known = entry.status == StudyStatus.KNOWN
    val label = remember(entry.character, reading, entry.meaning, detail, known, actionSelected) {
        buildString {
            append("${entry.character}, $reading, ${entry.meaning}, $detail")
            if (known) append(", completed")
            if (actionSelected) append(", selected")
        }
    }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected || actionSelected) Sky.copy(alpha = 0.52f) else PaperWarm,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick(label = label) {
                    onClick()
                    true
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(entry.character, fontSize = 30.sp, color = InkDark)
            Text(
                reading,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) InkDark else InkSoft,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (known) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Mint,
                        modifier = Modifier.size(14.dp),
                    )
                } else {
                    Dot(statusColor(entry.status), 5.dp)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) InkDark else InkSoft,
                )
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

@Composable
private fun CharacterDetailHost(
    stateHolder: androidx.compose.runtime.saveable.SaveableStateHolder,
    entry: CharacterEntry,
    content: @Composable () -> Unit,
) {
    stateHolder.SaveableStateProvider(entry.id) { content() }
}

@Composable
private fun CharacterDetail(
    entry: CharacterEntry,
    pinned: Boolean,
    skipped: Boolean,
    suspended: Boolean = false,
    inStudyList: Boolean = false,
    memoryLevel: com.bassmd.bihua.progress.MemoryLevel? = null,
    onSetMemoryLevel: (com.bassmd.bihua.progress.MemoryLevel?) -> Unit = {},
    onSpeak: (String) -> Unit = {},
    onOpenComponent: (String) -> Unit = {},
    availableComponents: Set<String> = emptySet(),
    shareIdenticalGlyphs: Boolean,
    sharedModes: List<StudyMode>,
    sharingOverride: Boolean?,
    sharingEffective: Boolean,
    onSharingOverride: (Boolean?) -> Unit,
    speechEnabled: Boolean = true,
    onCompare: () -> Unit,
    onCompareFamily: (List<CharacterEntry>) -> Unit = {},
    onPracticeWord: (WordContext) -> Unit = {},
    includeMatureContent: Boolean = false,
    onPaper: () -> Unit = {},
    onPractice: () -> Unit,
    onNoteSaved: () -> Unit = {},
    onPrioritize: () -> Unit,
    onSkip: () -> Unit,
    onSuspend: () -> Unit,
    onAddToList: () -> Unit,
    onReset: () -> Unit,
    synonyms: List<String> = emptyList(),
    onAddSynonym: (String) -> Unit = {},
    onRemoveSynonym: (String) -> Unit = {},
    mnemonicOpen: Boolean = false,
    onMnemonicOpenChange: (Boolean) -> Unit = {},
) {
    val repository = LocalContentRepository.current
    val progress = LocalProgressStore.current
    val largeText = LocalDensity.current.fontScale > 1.25f
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var words by remember(entry.id, includeMatureContent) {
        mutableStateOf(entry.words.visible(includeMatureContent))
    }
    var note by remember(entry.id) { mutableStateOf("") }
    var noteDraft by remember(entry.id) { mutableStateOf("") }
    var editingNote by remember(entry.id) { mutableStateOf(false) }
    var noteError by remember(entry.id) { mutableStateOf(false) }
    var variants by remember(entry.id) { mutableStateOf(emptySet<String>()) }
    var history by remember(entry.id) { mutableStateOf<List<ReviewEntry>>(emptyList()) }
    var historyOpen by rememberSaveable(entry.id) { mutableStateOf(true) }
    var wordsOpen by rememberSaveable(entry.id) { mutableStateOf(true) }
    var mnemonic by remember(entry.id) { mutableStateOf<MnemonicEntry?>(null) }
    var palacePegs by remember(entry.mode) {
        mutableStateOf<List<com.bassmd.bihua.progress.PalacePeg>>(emptyList())
    }
    var meta by remember(entry.id) { mutableStateOf<com.bassmd.bihua.content.CharacterMeta?>(null) }
    var family by remember(entry.id) { mutableStateOf<com.bassmd.bihua.content.CharacterFamily?>(null) }
    var showStory by remember(entry.id) { mutableStateOf(false) }
    var synonymsOpen by remember(entry.id) { mutableStateOf(false) }
    var synonymDraft by remember(entry.id) { mutableStateOf("") }
    val synonymList = remember(synonyms, entry.meaning) {
        synonyms.mapNotNull {
            com.bassmd.bihua.settings.MeaningSanitizer.synonym(it, entry.meaning)
        }.distinctBy { it.lowercase() }
    }
    val canTeachMeaning = com.bassmd.bihua.settings.MeaningSanitizer.isTeachableView(entry.meaning)
    val featureWord = if (entry.status == com.bassmd.bihua.content.StudyStatus.KNOWN) {
        words.firstOrNull { it.word.length > 1 } ?: words.firstOrNull()
    } else {
        null
    }
    LaunchedEffect(entry.character, entry.mode, repository) {
        variants = runCatching { repository?.variants(entry.character) }
            .getOrNull().orEmpty()
        meta = runCatching { repository?.meta(entry.character) }.getOrNull()
        family = runCatching { repository?.family(entry.character, entry.mode) }
            .getOrNull()
    }
    LaunchedEffect(entry.id, repository, includeMatureContent) {
        words = runCatching {
            repository?.words(entry.id, includeMatureContent)
        }.getOrNull().orEmpty().visible(includeMatureContent)
    }
    LaunchedEffect(entry.id, progress) {
        note = runCatching { progress?.note(entry.id) }.getOrNull().orEmpty()
        noteDraft = note
        history = runCatching { progress?.characterHistory(entry.id, 10) }
            .getOrNull().orEmpty()
        mnemonic = runCatching { progress?.mnemonic(entry.mode.name, entry.character) }
            .getOrNull()
        palacePegs = runCatching { progress?.palacePegs(entry.mode.name) }
            .getOrNull().orEmpty()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.character, fontSize = 76.sp, color = InkDark)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        displayCharacterReading(entry.character, entry.reading, entry.mode),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSoft,
                    )
                    if (speechEnabled) {
                        IconButton(
                            onClick = {
                                onSpeak(
                                    com.bassmd.bihua.content.SpokenText.reading(
                                        entry.character,
                                        entry.reading,
                                        entry.mode,
                                    ),
                                )
                            }
                        ) {
                            Icon(
                                Icons.Rounded.VolumeUp,
                                contentDescription = "Hear the character",
                                tint = InkSoft,
                            )
                        }
                    }
                }
                Text(entry.meaning, style = MaterialTheme.typography.bodyLarge, color = InkDark)
                CopyMenuButton(
                    choices = listOf(
                        CopyChoice("Copy character", ClipboardText.character(entry)),
                        CopyChoice(
                            "Copy reading",
                            ClipboardText.reading(entry, LocalPinyinNumbers.current),
                        ),
                        CopyChoice("Copy meaning", ClipboardText.meaning(entry)),
                        CopyChoice(
                            "Copy all",
                            ClipboardText.card(entry, LocalPinyinNumbers.current),
                        ),
                    ),
                    onCopy = { text -> com.bassmd.bihua.platform.Services.current.clipboard.copy(text) },
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Pill(entry.status.label, statusColor(entry.status).copy(alpha = 0.55f))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(2) { index ->
                        if (index < entry.knownDots) {
                            Dot(Mint, 9.dp)
                        } else {
                            // An empty dot needs a visible ring in both themes:
                            // the surface-variant fill alone is ~1.3:1 on paper.
                            Dot(
                                color = Color.Transparent,
                                size = 9.dp,
                                border = InkSoft.copy(alpha = 0.8f),
                                borderWidth = 1.5.dp,
                            )
                        }
                    }
                }
                Text(
                    "${entry.knownDots} of 2 known",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onPractice,
                shape = CircleShape,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Practice")
            }
            OutlinedButton(onClick = onAddToList, shape = CircleShape) {
                Text(if (inStudyList) "In study list" else "Add to list")
            }
        }
        if (canTeachMeaning) {
            SoftCard(Modifier.fillMaxWidth(), color = Lilac.copy(alpha = 0.13f)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = InkDark,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Your synonyms",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = {
                                synonymDraft = ""
                                synonymsOpen = true
                            },
                        ) {
                            Text(
                                if (largeText) {
                                    "Add"
                                } else if (synonymList.isEmpty()) {
                                    "Add synonym"
                                } else {
                                    "Add another"
                                },
                            )
                        }
                    }
                    if (synonymList.isEmpty()) {
                        Text(
                            "A wording you would accept for this meaning.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            synonymList.forEach { synonym ->
                                Surface(
                                    shape = CircleShape,
                                    color = Mint.copy(alpha = 0.28f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            synonym,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkDark,
                                        )
                                        IconButton(
                                            onClick = {
                                                com.bassmd.bihua.audio.Sfx.play(
                                                    com.bassmd.bihua.audio.Sfx.Effect.TICK,
                                                )
                                                onRemoveSynonym(synonym)
                                            },
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Remove $synonym",
                                                modifier = Modifier.size(14.dp),
                                                tint = InkSoft,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        featureWord?.let { word ->
            SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.16f)) {
                Column {
                    Text(
                        "Use it in a word",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            word.word,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkDark,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            displayReading(word.reading, entry.mode),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft,
                            modifier = Modifier.weight(1f),
                        )
                        if (speechEnabled) {
                            IconButton(onClick = {
                                onSpeak(
                                    com.bassmd.bihua.content.SpokenText.word(
                                        word.word,
                                        word.reading,
                                        entry.mode,
                                    ),
                                )
                            }) {
                                Icon(
                                    Icons.Rounded.VolumeUp,
                                    contentDescription = "Hear the word",
                                    tint = InkSoft,
                                )
                            }
                        }
                    }
                    Text(
                        word.meaning,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onPracticeWord(word) },
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Write the word")
                    }
                }
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (featureWord == null) {
                words.firstOrNull()?.let { word ->
                    CharacterActionChip(
                        icon = Icons.Rounded.Brush,
                        label = "Word",
                        description = "Write a word",
                        onClick = { onPracticeWord(word) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            CharacterActionChip(
                icon = Icons.Rounded.Edit,
                label = "Paper",
                description = "Write on paper",
                onClick = onPaper,
                modifier = Modifier.weight(1f),
            )
            CharacterActionChip(
                icon = Icons.Rounded.Compare,
                label = "Compare",
                description = "Compare characters",
                onClick = onCompare,
                modifier = Modifier.weight(1f),
            )
        }

        if (sharedModes.size > 1) {
            val names = sharedModes.filter { it != entry.mode }.joinToString(" and ") { it.label() }
            Surface(
                shape = CircleShape,
                color = if (sharingEffective) Mint.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    if (sharingEffective) {
                        "Writing progress is shared with $names."
                    } else {
                        "Writing progress stays separate from $names."
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onSharingOverride(!sharingEffective) }) {
                    Text(
                        if (sharingEffective) "Keep this character separate" else "Share with the other scripts",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                if (sharingOverride != null) {
                    TextButton(onClick = { onSharingOverride(null) }) {
                        Text("Use the global setting", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        SoftCard(Modifier.fillMaxWidth()) {
            Column {
                Text("Details", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Spacer(Modifier.height(6.dp))
                DetailRow("Level", entry.levelLabel.ifBlank { "—" })
                if (entry.strokeCount > 0) DetailRow("Strokes", "${entry.strokeCount}")
                entry.frequency?.let { DetailRow("Frequency rank", "#$it") }
                if (entry.readingAlt.isNotBlank()) DetailRow("Other reading", entry.readingAlt)
                if (entry.traditional.isNotBlank() && entry.traditional != entry.character) {
                    DetailRow("Traditional", entry.traditional)
                }
                if (entry.simplified.isNotBlank() && entry.simplified != entry.character) {
                    DetailRow("Simplified", entry.simplified)
                }
                val shownVariants = variants.filter {
                    it != entry.character && it != entry.traditional && it != entry.simplified
                }
                if (shownVariants.isNotEmpty()) {
                    DetailRow("Variants", shownVariants.take(8).joinToString(" "))
                }
                meta?.radical?.takeIf { it.isNotBlank() }?.let { DetailRow("Radical", it) }
                meta?.decomposition
                    ?.takeIf { structureText(it) != "—" }
                    ?.let { structure ->
                    DetailRow("Structure", structureText(structure))
                    val components = structureComponents(structure)
                        .filter { it != entry.character && it in availableComponents }
                    if (components.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.padding(start = 120.dp, top = 2.dp, bottom = 4.dp),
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
                meta?.etymology?.takeIf { it.isNotBlank() }?.let { story ->
                    val shapeOnly = meta?.etymologyType == "shape"
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (shapeOnly) "Shape" else "Story",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSoft,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { showStory = !showStory }) {
                            Text(
                                if (showStory) {
                                    "Hide"
                                } else if (shapeOnly) {
                                    "Show shape"
                                } else {
                                    "Show story"
                                },
                            )
                        }
                    }
                    if (showStory) {
                        Text(
                            story,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDark,
                        )
                    }
                }
            }
        }

        family?.let { group ->
            val members = group.members.filter { it.character != entry.character }
            if (members.isNotEmpty()) {
                SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.12f)) {
                    Column {
                        Text(
                            "Related by structure",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                        Text(
                            "${group.role.replaceFirstChar { it.uppercase() }} ${group.part} · ${members.size} characters",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(members.take(12)) { member ->
                                Surface(
                                    onClick = { onOpenComponent(member.character) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PaperWarm,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            member.character,
                                            fontSize = 26.sp,
                                            color = InkDark,
                                        )
                                        Text(
                                            displayReading(member.reading, member.mode),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSoft,
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (members.size >= 2) {
                                val shown = members.take(4)
                                TextButton(onClick = { onCompareFamily(shown) }) {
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

        if (entry.character.hasHanCharacter()) {
        Surface(
            onClick = { onMnemonicOpenChange(true) },
            shape = RoundedCornerShape(18.dp),
            color = Lilac.copy(alpha = 0.11f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = InkDark,
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Mnemonic palace",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                        Text(
                            if (mnemonic == null) {
                                "A scene for this character."
                            } else {
                                "Your page. Change it any time."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    Text(
                        if (mnemonic == null) "Write a page" else "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark,
                    )
                }
                mnemonic?.let { page ->
                    val scene = listOf(page.story, page.person, page.place, page.action)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    if (scene.isNotBlank()) {
                        Text(
                            scene,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                        )
                    }
                }
            }
        }
        }


        if (history.isNotEmpty()) {
            SoftCard(Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { historyOpen = !historyOpen },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Review history", style = MaterialTheme.typography.titleMedium, color = InkDark)
                            Text(
                                "Each graded drawing, newest first · ${history.size} entries.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                            )
                        }
                        Icon(
                            if (historyOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (historyOpen) {
                                "Collapse review history"
                            } else {
                                "Expand review history"
                            },
                            tint = InkSoft,
                        )
                    }
                    if (!historyOpen) return@Column
                    Spacer(Modifier.height(8.dp))
                    history.forEach { review ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = reviewGradeColor(review.grade).copy(alpha = 0.45f),
                            ) {
                                Text(
                                    reviewGradeLabel(review.grade),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkDark,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    reviewDate(review.atMs),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDark,
                                )
                                Text(
                                    buildString {
                                        append(
                                            if (review.intervalDays >= 1f) {
                                                "${review.intervalDays.toInt()} day interval"
                                            } else {
                                                "same day"
                                            }
                                        )
                                        append(" · ")
                                        append(
                                            when (review.task) {
                                                "PRONOUNCE" -> "pronunciation"
                                                "MEANING" -> "meaning"
                                                else -> "writing"
                                            }
                                        )
                                        if (review.reason.isNotBlank()) {
                                            append(" · ")
                                            append(
                                                com.bassmd.bihua.learn.ReviewReason
                                                    .labelFor(review.reason)
                                            )
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSoft,
                                )
                            }
                            Text(
                                buildString {
                                    if (review.strokes > 0) {
                                        append("${review.strokes} strokes · ")
                                    }
                                    append(if (review.elapsedMs > 0) formatDuration(review.elapsedMs) else "—")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
            }
        }

        SoftCard(Modifier.fillMaxWidth()) {
            Column {
                Text("Memory level", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Text(
                    "Use this if you already know the character. It does not add XP or a review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = memoryLevel == null,
                        onClick = { onSetMemoryLevel(null) },
                        label = { Text("New") },
                        shape = CircleShape,
                    )
                    com.bassmd.bihua.progress.MemoryLevel.entries.forEach { level ->
                        FilterChip(
                            selected = memoryLevel == level,
                            onClick = { onSetMemoryLevel(level) },
                            label = { Text(level.label) },
                            shape = CircleShape,
                        )
                    }
                }
            }
        }

        SoftCard(Modifier.fillMaxWidth()) {
            Column {
                Text("Today", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Spacer(Modifier.height(8.dp))
                ActionLine(
                    icon = Icons.Rounded.PushPin,
                    label = if (pinned) "Pinned to the front of the queue" else "Prioritize in today's queue",
                    active = pinned,
                    onClick = onPrioritize,
                )
                ActionLine(
                    icon = Icons.Rounded.SkipNext,
                    label = if (skipped) "Skipped until the next day" else "Skip until the next day",
                    active = skipped,
                    onClick = onSkip,
                )
                ActionLine(
                    icon = Icons.Rounded.Block,
                    label = if (suspended) "Suspended until you resume it" else "Skip always",
                    active = suspended,
                    onClick = onSuspend,
                )
                ActionLine(
                    icon = Icons.Rounded.Brush,
                    label = "Write on paper",
                    active = false,
                    onClick = onPaper,
                )
            }
        }

        SoftCard(Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = words.isNotEmpty(), role = Role.Button) {
                            wordsOpen = !wordsOpen
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Found in words", style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Text(
                            if (words.isEmpty()) {
                                "No dictionary examples for this character yet."
                            } else {
                                "Tap Write to practise · ${words.size} words."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    if (words.isNotEmpty()) {
                        Icon(
                            if (wordsOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (wordsOpen) {
                                "Collapse words"
                            } else {
                                "Expand words"
                            },
                            tint = InkSoft,
                        )
                    }
                }
                if (words.isEmpty() || !wordsOpen) return@Column
                Spacer(Modifier.height(10.dp))
                if (words.isEmpty()) {
                    Text(
                        "No dictionary examples for this character yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                } else {
                    words.forEach { word ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (speechEnabled) {
                                        Modifier
                                            .semantics {
                                                contentDescription =
                                                    "${word.word}, ${word.reading}, ${word.meaning}"
                                            }
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = "Say it",
                                            ) {
                                                onSpeak(
                                                    com.bassmd.bihua.content.SpokenText.word(
                                                        word.word,
                                                        word.reading,
                                                        entry.mode,
                                                    ),
                                                )
                                            }
                                    } else {
                                        Modifier.semantics {
                                            contentDescription =
                                                "${word.word}, ${word.reading}, ${word.meaning}"
                                        }
                                    }
                                )
                                .padding(vertical = 6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    word.word,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    displayReading(word.reading, entry.mode),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSoft,
                                )
                                Spacer(Modifier.weight(1f))
                                TextButton(
                                    onClick = { onPracticeWord(word) },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                        horizontal = 8.dp,
                                        vertical = 4.dp,
                                    ),
                                ) {
                                    Icon(
                                        Icons.Rounded.Brush,
                                        contentDescription = null,
                                        tint = InkSoft,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Write",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSoft,
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                word.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                                maxLines = 3,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        SoftCard(Modifier.fillMaxWidth()) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your note", style = MaterialTheme.typography.titleMedium, color = InkDark, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        editingNote = !editingNote
                        noteDraft = note
                    }) { Text(if (editingNote) "Cancel" else if (note.isBlank()) "Add note" else "Edit") }
                }
                if (editingNote) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("A mnemonic, a picture, a sound…") },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = {
                                val store = progress
                                scope.launch {
                                    val saved = store != null && runCatching {
                                        store.saveNote(entry.id, noteDraft.trim())
                                    }.isSuccess
                                    if (saved) {
                                        note = noteDraft.trim()
                                        editingNote = false
                                        noteError = false
                                        onNoteSaved()
                                    } else {
                                        noteError = true
                                    }
                                }
                            },
                            shape = CircleShape,
                        ) { Text("Save note") }
                    }
                    if (noteError) {
                        Text(
                            "Could not save the note. Free up space and try again.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    Text(
                        if (note.isBlank()) "Add a note about how you remember this one." else note,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
            }
        }

        TextButton(onClick = onReset, modifier = Modifier.align(Alignment.Start)) {
            Text("Reset this character", color = MaterialTheme.colorScheme.error)
        }
    }
    if (synonymsOpen) {
        val cleaned = com.bassmd.bihua.settings.MeaningSanitizer.synonym(
            synonymDraft,
            entry.meaning,
        )
        AlertDialog(
            onDismissRequest = { synonymsOpen = false },
            modifier = Modifier.imePadding(),
            properties = DialogProperties(decorFitsSystemWindows = false),
            title = { Text("Add a synonym") },
            text = {
                Column {
                    Text(
                        "A wording you would accept for ${entry.character}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    if (synonymList.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Already accepted: ${synonymList.joinToString(" · ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = synonymDraft,
                        onValueChange = { synonymDraft = it.take(60) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("For example, affection") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (synonymDraft.isNotBlank() && cleaned == null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try a different wording.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (cleaned != null) {
                            onAddSynonym(cleaned)
                            com.bassmd.bihua.audio.Sfx.play(
                                com.bassmd.bihua.audio.Sfx.Effect.ADD,
                            )
                            synonymDraft = ""
                            synonymsOpen = false
                        }
                    },
                    enabled = cleaned != null,
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { synonymsOpen = false }) { Text("Cancel") }
            },
        )

    }

    if (mnemonicOpen && entry.character.hasHanCharacter()) {
        MnemonicEditDialog(
            mode = entry.mode,
            character = entry.character,
            initial = mnemonic,
            reading = entry.reading,
            palacePegs = palacePegs,
            loadMeta = { character -> repository?.meta(character) },
            onDismiss = { onMnemonicOpenChange(false) },
            onSave = { page ->
                scope.launch {
                    runCatching { progress?.saveMnemonic(page) }
                    mnemonic = page
                    onMnemonicOpenChange(false)
                }
            },
        )
    }
}

@Composable
private fun CharacterActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PaperWarm,
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.14f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = description },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = InkDark, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = InkDark,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActionLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (active) InkDark else InkSoft)
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkDark, modifier = Modifier.weight(1f))
        if (active) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = GuideGreen, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun EmptyDetail(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = InkSoft, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(10.dp))
            Text("Pick a character", style = MaterialTheme.typography.titleMedium)
            Text(
                "Its reading, words, notes, and today's actions appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun StudyMode.label(): String = when (this) {
    StudyMode.SIMPLIFIED -> "Simplified"
    StudyMode.TRADITIONAL -> "Traditional"
    StudyMode.JAPANESE -> "Japanese"
    StudyMode.KOREAN -> "Korean"
}

@Composable
private fun DetailRow(label: String, value: String) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    if (largeText) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = InkSoft,
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = InkDark,
            )
        }
    } else {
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
                modifier = Modifier.width(120.dp),
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = InkDark,
                modifier = Modifier.weight(1f),
            )
        }
    }
}


private fun reviewDate(atMs: Long): String =
    java.text.DateFormat.getDateTimeInstance(
        java.text.DateFormat.MEDIUM,
        java.text.DateFormat.SHORT,
        java.util.Locale.ENGLISH,
    ).format(java.util.Date(atMs))

private fun reviewGradeLabel(grade: Int): String = when (grade) {
    1 -> "Again"
    2 -> "Hard"
    3 -> "Good"
    4 -> "Easy"
    else -> "—"
}

private fun reviewGradeColor(grade: Int): Color = when (grade) {
    1 -> Rose
    2 -> Butter
    3 -> Mint
    else -> Sky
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
