@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class,
)

package com.bassmd.bihua

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterOrder
import com.bassmd.bihua.content.Curriculum
import com.bassmd.bihua.content.Pinyin
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.platform.readTextFileLimited
import com.bassmd.bihua.platform.IosFileImport
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.progress.WORKSHEET_ACTION_SAVE
import com.bassmd.bihua.progress.WORKSHEET_ACTION_SHARE
import com.bassmd.bihua.progress.WorksheetPdfRequest
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.ui.LocalHangulRomanization
import com.bassmd.bihua.ui.LocalPinyinNumbers
import com.bassmd.bihua.ui.components.BihuaBackground
import com.bassmd.bihua.ui.components.PrimaryAction
import com.bassmd.bihua.ui.components.SectionHeader
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.theme.BihuaTheme
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.MintDeep
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky
import com.bassmd.bihua.worksheet.WorksheetCharacter
import com.bassmd.bihua.worksheet.WorksheetGrid
import com.bassmd.bihua.worksheet.WorksheetOptions
import com.bassmd.bihua.worksheet.WorksheetPage
import com.bassmd.bihua.worksheet.WorksheetPoint
import com.bassmd.bihua.worksheet.WorksheetStroke
import com.bassmd.bihua.worksheet.WorksheetTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.ceil

private enum class WorksheetSource(val label: String) {
    COURSE("Course order"),
    PICKED("Picked"),
    IMPORTED("Imported"),
    STUDY_LIST("Study list"),
    RECENT("Recently learned"),
    TRICKY("Recent mistakes"),
    CONFUSIONS("Confusions"),
}

/**
 * The iOS practice-sheet studio. It mirrors the Android sources, templates,
 * grid, paper size, and counts, then renders the shared [WorksheetOptions] with
 * the native PDF renderer and sends the file to Files or the share sheet.
 */
@Composable
fun IosWorksheetScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    themeMode: ThemeMode,
    pinyinNumbers: Boolean,
    onRequestFilePicker: () -> Unit,
    onRender: (String) -> Unit,
) {
    BihuaTheme(themeMode) {
        CompositionLocalProvider(
            LocalPinyinNumbers provides pinyinNumbers,
            LocalHangulRomanization provides true,
        ) {
            BihuaBackground(decorated = true) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxHeight()
                            .fillMaxWidth(),
                    ) {
                        WorksheetHeader()
                        WorksheetBody(
                            mode = mode,
                            characters = characters,
                            pinyinNumbers = pinyinNumbers,
                            onRequestFilePicker = onRequestFilePicker,
                            onRender = onRender,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorksheetBody(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    pinyinNumbers: Boolean,
    onRequestFilePicker: () -> Unit,
    onRender: (String) -> Unit,
) {
    var source by remember { mutableStateOf(WorksheetSource.COURSE) }
    var template by remember { mutableStateOf(WorksheetTemplate.TRACE) }
    var grid by remember { mutableStateOf(WorksheetGrid.MI_ZI) }
    var page by remember { mutableStateOf(WorksheetPage.A4) }
    var count by remember { mutableStateOf(12) }
    var cells by remember { mutableStateOf(6) }
    var perPage by remember { mutableStateOf(6) }
    var showReading by remember { mutableStateOf(true) }
    var showMeaning by remember { mutableStateOf(true) }
    var showStrokeCount by remember { mutableStateOf(false) }
    var showLevel by remember { mutableStateOf(false) }
    var showNumbers by remember { mutableStateOf(true) }
    var includeCover by remember { mutableStateOf(true) }
    var studentName by remember { mutableStateOf("") }
    var pickedIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var imported by remember { mutableStateOf<List<CharacterEntry>>(emptyList()) }
    var importMessage by remember { mutableStateOf<String?>(null) }
    var startAtText by remember { mutableStateOf("1") }
    var reverse by remember { mutableStateOf(false) }
    var selectAll by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val byId = remember(characters) { characters.associateBy { it.id } }
    val course = remember(characters) {
        Curriculum.order(characters, CharacterOrder.CURRICULUM)
    }
    val studyEntries = remember(characters, IosDesk.studyLists.activeId) {
        IosDesk.studyLists.activeCharacters(characters)
    }
    // These walk the whole history; keep them off the composition thread.
    val recent by produceState(
        emptyList<com.bassmd.bihua.content.CharacterEntry>(),
        characters,
        mode,
        IosDesk.progress.revision,
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                IosDesk.progress.recentlyLearned(characters, null, Long.MAX_VALUE, 16, mode)
            }.getOrDefault(emptyList())
        }
    }
    val tricky by produceState(
        emptyList<com.bassmd.bihua.content.CharacterEntry>(),
        characters,
        mode,
        IosDesk.progress.revision,
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                IosDesk.progress.recentMistakes(characters, null, Long.MAX_VALUE, 16, mode)
            }.getOrDefault(emptyList())
        }
    }
    val confusions by produceState(
        emptyList<com.bassmd.bihua.content.CharacterEntry>(),
        characters,
        IosDesk.progress.revision,
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                IosDesk.progress.topConfusions(characters, 16)
            }.getOrDefault(emptyList())
        }
    }
    val picked = remember(pickedIds, byId) { pickedIds.mapNotNull { byId[it] } }
    val startAt = startAtText.toIntOrNull()?.coerceIn(1, course.size.coerceAtLeast(1)) ?: 1
    val pool = when (source) {
        WorksheetSource.COURSE -> course.drop(startAt - 1)
        WorksheetSource.PICKED -> picked
        WorksheetSource.IMPORTED -> imported
        WorksheetSource.STUDY_LIST -> studyEntries.ifEmpty { course }
        WorksheetSource.RECENT -> recent.ifEmpty {
            characters.filter { it.status != StudyStatus.NEW }
        }.ifEmpty { course }
        WorksheetSource.TRICKY -> tricky.ifEmpty {
            characters.filter { it.status == StudyStatus.LEECH }
        }.ifEmpty { course }
        WorksheetSource.CONFUSIONS -> confusions.ifEmpty { course }
    }
    val ordered = if (reverse) pool.reversed() else pool
    // Keep "All" from producing a 300+ page worksheet, matching Android.
    val maxCharacters = 60 * perPage
    val requested = if (selectAll) ordered else ordered.take(count)
    val selected = requested.take(maxCharacters)
    val truncated = requested.size > selected.size
    val pages = if (selected.isEmpty()) 0 else {
        ceil(selected.size.toDouble() / perPage).toInt() + if (includeCover) 1 else 0
    }
    val sheetSummary = buildString {
        append(compactCount(selected.size))
        append(" · ")
        append(pages)
        append(if (pages == 1) " page" else " pages")
        if (truncated) append(" · first ${selected.size} only")
    }
    val sourceCounts = mapOf(
        WorksheetSource.COURSE to (course.size - startAt + 1).coerceAtLeast(0),
        WorksheetSource.PICKED to picked.size,
        WorksheetSource.IMPORTED to imported.size,
        WorksheetSource.STUDY_LIST to studyEntries.size,
        WorksheetSource.RECENT to recent.size,
        WorksheetSource.TRICKY to tricky.size,
        WorksheetSource.CONFUSIONS to confusions.size,
    )
    val note = when (source) {
        WorksheetSource.PICKED -> if (picked.isEmpty()) {
            "Pick characters below, or import a list."
        } else null
        WorksheetSource.IMPORTED -> if (imported.isEmpty()) {
            "Import a .txt or .csv to use this source."
        } else null
        WorksheetSource.STUDY_LIST -> if (studyEntries.isEmpty()) {
            "Your study list is empty. Course order is used instead."
        } else null
        WorksheetSource.RECENT -> if (recent.isEmpty()) {
            "Nothing learned recently yet. Course order is used instead."
        } else null
        WorksheetSource.TRICKY -> if (tricky.isEmpty()) {
            "No recent mistakes yet. Course order is used instead."
        } else null
        WorksheetSource.CONFUSIONS -> if (confusions.isEmpty()) {
            "No mix-ups recorded yet. Course order is used instead."
        } else null
        WorksheetSource.COURSE -> null
    }

    fun beginImport() {
        IosFileImport.pending = { path ->
            if (path == null) {
                importMessage = "No file chosen."
            } else {
                val text = readTextFileLimited(path)
                if (text == null) {
                    importMessage = "That file could not be read. Try .txt or .csv."
                } else {
                    val byGlyph = characters.associateBy { it.character }
                    val found = LinkedHashMap<String, CharacterEntry>()
                    var skipped = 0
                    text.lineSequence().forEach { raw ->
                        val token = raw.trim()
                            .removePrefix("\uFEFF")
                            .substringBefore(',')
                            .substringBefore('\t')
                            .substringBefore(';')
                            .substringBefore(' ')
                            .trim()
                        if (token.isEmpty()) return@forEach
                        val entry = byGlyph[token]
                        if (entry != null) {
                            if (found[entry.id] == null) found[entry.id] = entry
                        } else {
                            skipped++
                        }
                    }
                    imported = found.values.toList()
                    importMessage = if (found.isEmpty()) {
                        "No characters from this script were found."
                    } else {
                        "Imported ${found.size}" + if (skipped > 0) " · $skipped lines skipped." else "."
                    }
                    if (found.isNotEmpty()) source = WorksheetSource.IMPORTED
                }
            }
        }
        onRequestFilePicker()
    }

    fun render(action: String) {
        if (selected.isEmpty() || busy) return
        busy = true
        message = null
        val chosen = selected
        val title = studentName.trim()
        scope.launch {
            try {
                val options = withContext(Dispatchers.Default) {
                    val sheet = chosen.map { entry ->
                        val guide = runCatching {
                            IosDesk.guides.guide(entry.glyphGroupId)
                        }.getOrNull()
                        WorksheetCharacter(
                            character = entry.character,
                            reading = Pinyin.display(entry.reading, entry.mode, pinyinNumbers),
                            meaning = entry.meaning,
                            strokes = guide?.strokes.orEmpty().map { stroke ->
                                WorksheetStroke(
                                    points = stroke.points.map { WorksheetPoint(it.x, it.y) },
                                    pathData = stroke.pathData,
                                )
                            },
                            levelLabel = entry.levelLabel,
                        )
                    }
                    WorksheetOptions(
                        title = title.ifBlank { "Bihua writing practice" },
                        subtitle = "${mode.label} · ${page.label} · write each character, then from memory.",
                        characters = sheet,
                        template = template,
                        grid = grid,
                        page = page,
                        cellsPerCharacter = cells,
                        charactersPerPage = perPage,
                        showReading = showReading,
                        showMeaning = showMeaning,
                        showStrokeCount = showStrokeCount,
                        showLevel = showLevel,
                        showNumbers = showNumbers,
                        includeCover = includeCover,
                        studentName = title,
                    )
                }
                val request = WorksheetPdfRequest(action = action, options = options)
                val text = Json { encodeDefaults = true }
                    .encodeToString(WorksheetPdfRequest.serializer(), request)
                val name = "bihua-worksheet-${mode.name.lowercase()}-$action.json"
                if (Services.current.files.writeBytes(name, text.encodeToByteArray())) {
                    onRender("${Services.current.files.filesDir}/$name")
                    message = "${chosen.size} characters ready · $pages pages."
                } else {
                    message = "The worksheet did not prepare. Try again."
                }
            } catch (_: Exception) {
                message = "The worksheet did not prepare. Try again."
            } finally {
                busy = false
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                if (busy) "Preparing PDF…" else if (selected.isEmpty()) {
                    "Choose at least one character"
                } else {
                    sheetSummary
                },
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedButton(
                    onClick = { render(WORKSHEET_ACTION_SAVE) },
                    enabled = selected.isNotEmpty() && !busy,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save to Files")
                }
                PrimaryAction(
                    text = if (busy) "Preparing…" else "Share",
                    onClick = { render(WORKSHEET_ACTION_SHARE) },
                    enabled = selected.isNotEmpty() && !busy,
                    icon = Icons.Rounded.Print,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        message?.let { text ->
            item {
                Text(
                    text,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (text.startsWith("The ")) Rose else MintDeep,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item { HorizontalDivider(color = InkSoft.copy(alpha = 0.16f)) }
        item { SectionHeader("Characters", "Choose what goes on the sheet") }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                WorksheetSource.entries.forEach { item ->
                    OptionChip(
                        label = item.label,
                        detail = compactCount(sourceCounts[item] ?: 0),
                        selected = source == item,
                        accent = Lilac,
                        onClick = { source = item },
                    )
                }
            }
        }
        note?.let { text ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Butter.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
        if (source == WorksheetSource.COURSE) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Start at",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = InkDark,
                        )
                        Text(
                            "Skip ahead in course order",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    OutlinedTextField(
                        value = startAtText,
                        onValueChange = { value ->
                            startAtText = value.filter(Char::isDigit).take(4)
                        },
                        singleLine = true,
                        modifier = Modifier.width(82.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "of ${compactCount(course.size)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ActionTile(
                    title = "Pick characters",
                    subtitle = if (picked.isEmpty()) "From the grid" else "${picked.size} picked",
                    tint = Mint,
                    modifier = Modifier.weight(1f),
                    onClick = { showPicker = true },
                )
                ActionTile(
                    title = "Import list",
                    subtitle = if (imported.isEmpty()) ".txt or .csv" else "${imported.size} imported",
                    tint = Sky,
                    modifier = Modifier.weight(1f),
                    onClick = { beginImport() },
                )
            }
        }
        item {
            Text(
                importMessage ?: "One character per line, or the first column of a CSV.",
                style = MaterialTheme.typography.labelSmall,
                color = if (importMessage?.startsWith("No") == true) Rose else InkSoft,
            )
        }
        item {
            ChoiceGroup("Number of characters") {
                listOf(5, 8, 12, 16, 24).forEach { value ->
                    OptionChip(
                        label = "$value",
                        selected = !selectAll && count == value,
                        accent = Lilac,
                        onClick = {
                            count = value
                            selectAll = false
                        },
                    )
                }
                OptionChip(
                    label = "All",
                    selected = selectAll,
                    accent = Mint,
                    onClick = { selectAll = true },
                )
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth(), color = Butter.copy(alpha = 0.16f)) {
                Column {
                    Text(
                        "On the sheet",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                    )
                    Text(
                        sheetSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        selected.take(14).forEach { entry ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PaperWarm,
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(entry.character, fontSize = 19.sp, color = InkDark)
                                }
                            }
                        }
                        if (selected.size > 14) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Butter.copy(alpha = 0.55f),
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "+${selected.size - 14}",
                                        fontSize = 11.sp,
                                        color = InkSoft,
                                    )
                                }
                            }
                        }
                        if (selected.isEmpty()) {
                            Text(
                                "No characters yet. Choose a source above.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
            }
        }
        item {
            ToggleRow("Reverse order", "Start from the end of the selected source.", reverse) {
                reverse = it
            }
        }
        item { HorizontalDivider(color = InkSoft.copy(alpha = 0.16f)) }
        item { SectionHeader("Layout", "Choose a template, then fine-tune") }
        item {
            ChoiceGroup("Template") {
                WorksheetTemplate.entries.forEach { item ->
                    OptionChip(
                        label = item.label,
                        selected = template == item,
                        accent = Mint,
                        onClick = { template = item },
                    )
                }
            }
        }
        item {
            ChoiceGroup("Grid") {
                WorksheetGrid.entries.forEach { item ->
                    OptionChip(
                        label = item.label,
                        selected = grid == item,
                        accent = Lilac,
                        onClick = { grid = item },
                    )
                }
            }
        }
        item {
            ChoiceGroup("Boxes per character") {
                listOf(2, 3, 4, 6, 8).forEach { value ->
                    OptionChip(
                        label = "$value",
                        selected = cells == value,
                        accent = Lilac,
                        onClick = { cells = value },
                    )
                }
            }
        }
        item {
            ChoiceGroup("Characters per page") {
                listOf(1, 2, 3, 4, 6, 8).forEach { value ->
                    OptionChip(
                        label = "$value",
                        selected = perPage == value,
                        accent = Lilac,
                        onClick = { perPage = value },
                    )
                }
            }
        }
        item {
            ChoiceGroup("Paper size") {
                WorksheetPage.entries.forEach { item ->
                    OptionChip(
                        label = item.label,
                        selected = page == item,
                        accent = Lilac,
                        onClick = { page = item },
                    )
                }
            }
        }
        item { HorizontalDivider(color = InkSoft.copy(alpha = 0.16f)) }
        item { SectionHeader("Details", "Small print, labels, and the sheet name") }
        item {
            ToggleRow("Show reading", "Pinyin, romaji, or Hangul under each character.", showReading) {
                showReading = it
            }
        }
        item {
            ToggleRow("Show meaning", "A short gloss to anchor the character.", showMeaning) {
                showMeaning = it
            }
        }
        item {
            ToggleRow("Show stroke count", "A small count beside the reading.", showStrokeCount) {
                showStrokeCount = it
            }
        }
        item {
            ToggleRow("Show level", "HSK, JLPT, or course level when available.", showLevel) {
                showLevel = it
            }
        }
        item {
            ToggleRow("Number the model strokes", "Small numbered starts on the model.", showNumbers) {
                showNumbers = it
            }
        }
        item {
            ToggleRow("Cover page", "Name, date, instructions, and the sheet contents.", includeCover) {
                includeCover = it
            }
        }
        item {
            OutlinedTextField(
                value = studentName,
                onValueChange = { studentName = it.take(40) },
                label = { Text("Sheet title or learner name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Pill(page.label, Butter.copy(alpha = 0.38f))
                Pill(template.label, Mint.copy(alpha = 0.30f))
                Pill(grid.label, Lilac.copy(alpha = 0.24f))
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    if (showPicker) {
        WorksheetCharacterPicker(
            characters = characters,
            selectedIds = pickedIds,
            onToggle = { id ->
                pickedIds = if (id in pickedIds) pickedIds - id else pickedIds + id
            },
            onClear = { pickedIds = emptyList() },
            onDone = {
                showPicker = false
                if (pickedIds.isNotEmpty()) source = WorksheetSource.PICKED
            },
            onDismiss = {
                showPicker = false
                if (pickedIds.isNotEmpty()) source = WorksheetSource.PICKED
            },
        )
    }
}

@Composable
private fun WorksheetHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = Mint.copy(alpha = 0.20f),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Print, contentDescription = null, tint = InkDark)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Practice sheets",
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
            )
            Text(
                "Print-ready PDF · A4 or Letter · offline",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun WorksheetCharacterPicker(
    characters: List<CharacterEntry>,
    selectedIds: List<String>,
    onToggle: (String) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(characters, query) {
        val needle = query.trim()
        characters.filter { entry ->
            needle.isEmpty() ||
                entry.character.contains(needle, ignoreCase = true) ||
                entry.reading.contains(needle, ignoreCase = true) ||
                entry.meaning.contains(needle, ignoreCase = true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pick characters", modifier = Modifier.weight(1f))
                Text(
                    "${selectedIds.size} selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                )
            }
        },
        text = {
            Column(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Character, meaning, or reading") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(62.dp),
                    modifier = Modifier.height(360.dp),
                    contentPadding = PaddingValues(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        val selected = entry.id in selectedIds
                        Surface(
                            onClick = { onToggle(entry.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Mint.copy(alpha = 0.28f) else PaperWarm,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selected) Mint else InkSoft.copy(alpha = 0.18f),
                            ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(entry.character, fontSize = 24.sp, color = InkDark)
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = Mint,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDone, enabled = selectedIds.isNotEmpty()) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onClear, enabled = selectedIds.isNotEmpty()) {
                Text("Clear")
            }
        },
    )
}

@Composable
private fun ChoiceGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = InkDark,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color,
    detail: String? = null,
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                if (selected) accent.copy(alpha = 0.24f) else Paper,
                CircleShape,
            )
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.44f) else InkSoft.copy(alpha = 0.12f),
                CircleShape,
            )
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = InkDark,
        )
        if (detail != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) InkDark.copy(alpha = 0.62f) else InkSoft,
            )
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = tint.copy(alpha = 0.16f),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = InkDark)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = InkDark,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun compactCount(value: Int): String = when {
    value < 1000 -> "$value"
    value < 1_000_000 -> {
        val thousands = value / 1000
        val tenths = (value % 1000) / 100
        if (tenths == 0) "${thousands}k" else "$thousands.${tenths}k"
    }
    else -> "${value / 1_000_000}M"
}
