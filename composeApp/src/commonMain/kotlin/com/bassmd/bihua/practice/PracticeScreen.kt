@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.bassmd.bihua.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.ai.InkReader
import com.bassmd.bihua.ai.RecognitionResult
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ink.InkCanvas
import com.bassmd.bihua.ink.WritingGrid
import com.bassmd.bihua.ink.InkState
import com.bassmd.bihua.ink.InkStroke
import com.bassmd.bihua.ink.StrokeGuideLayer
import com.bassmd.bihua.ink.OrderAssessment
import com.bassmd.bihua.ink.StrokeCoach
import com.bassmd.bihua.ink.StrokeEvidence
import com.bassmd.bihua.ink.StrokeGrade
import com.bassmd.bihua.ink.StrokeOrderGrader
import com.bassmd.bihua.ink.StrokeOrderPlayer
import com.bassmd.bihua.ink.centerlines
import com.bassmd.bihua.ink.StrokePlayback
import com.bassmd.bihua.ui.FoldState
import com.bassmd.bihua.ui.LocalFoldState
import com.bassmd.bihua.ui.components.InkHistoryPlaybackBar
import com.bassmd.bihua.ink.rememberStrokeOrderPlayer
import com.bassmd.bihua.ink.rememberStrokePlayback
import com.bassmd.bihua.settings.DrawingTool
import com.bassmd.bihua.settings.GridStyle
import com.bassmd.bihua.settings.WritingSize
import com.bassmd.bihua.ui.components.OutlineGuide
import com.bassmd.bihua.ui.components.writingSheet
import com.bassmd.bihua.ui.tourAnchor
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.RecognitionResultView
import com.bassmd.bihua.ui.components.StrokeCoachFeedback
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Free practice with a reference character. Nothing here is graded or scheduled.
 * The square is capped to a wrist-sized area; the rest of the screen holds the
 * cue and the pen controls.
 */
@Composable
fun PracticeScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    widthScale: Float,
    gridStyle: GridStyle,
    showStrokeNumbers: Boolean,
    writingSize: WritingSize,
    drawingTool: DrawingTool,
    brush: com.bassmd.bihua.settings.BrushConfig,
    allowFinger: Boolean,
    pinyinNumbers: Boolean = false,
    guideMode: com.bassmd.bihua.settings.GuideMode = com.bassmd.bihua.settings.GuideMode.FADE,
    recognitionService: com.bassmd.bihua.ai.InkReader? = null,
    initialCharacter: CharacterEntry? = null,
    includeMatureContent: Boolean = false,
    onConfusion: (String, String) -> Unit = { _, _ -> },
    onWorksheetPdf: (() -> Unit)? = null,
) {
    var selectedId by rememberSaveable { mutableStateOf(initialCharacter?.id) }
    // The glyph the learner picked, kept across script switches.
    var selectedGlyph by rememberSaveable { mutableStateOf(initialCharacter?.character) }
    var showReference by rememberSaveable {
        mutableStateOf(guideMode != com.bassmd.bihua.settings.GuideMode.HIDDEN)
    }
    var showOrder by rememberSaveable { mutableStateOf(showStrokeNumbers) }
    var showPicker by remember { mutableStateOf(false) }
    val ink = remember { InkState() }
    val playback = rememberStrokePlayback(ink.strokes)
    val reveal = if (playback.isManualCursor || playback.isPlaying) playback.progress else null
    // One app-scoped reader keeps a single recognizer cache and one download
    // state; a standalone screen can still create its own.
    val reader = recognitionService
    val scope = rememberCoroutineScope()
    var recognition by remember { mutableStateOf<RecognitionResult?>(null) }
    var recognizing by remember { mutableStateOf(false) }
    var recognitionJob by remember { mutableStateOf<Job?>(null) }
    var checkingGeneration by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var orderCheck by remember { mutableStateOf<OrderAssessment?>(null) }
    var evidence by remember { mutableStateOf<StrokeEvidence?>(null) }
    var showFeedback by remember { mutableStateOf(false) }
    val sound = com.bassmd.bihua.audio.LocalQuestSound.current

    fun visibleInk(): List<InkStroke> {
        if (!playback.isManualCursor && !playback.isPlaying) return ink.strokes.toList()
        val count = ink.strokes.size
        if (playback.progress >= count) return ink.strokes.toList()
        val shown = kotlin.math.floor(playback.progress).toInt().coerceIn(0, count)
        return ink.strokes.take(shown)
    }

    fun trimReplay() {
        if (playback.isPlaying || !playback.isManualCursor) return
        val count = ink.strokes.size
        if (playback.progress >= count) return
        ink.truncate(kotlin.math.floor(playback.progress).toInt().coerceIn(0, count))
    }

    fun checkWriting(entry: CharacterEntry?, strokes: List<InkStroke>) {
        if (recognizing || strokes.isEmpty()) return
        checkingGeneration += 1
        val generation = checkingGeneration
        recognizing = true
        recognitionJob?.cancel()
        recognitionJob = scope.launch {
            try {
                if (generation != checkingGeneration) return@launch
                // If the reader is not ready right now, show the local shape
                // and order feedback instead of spending a long wait on it.
                if (reader == null || !reader.canReadNow(mode)) {
                    // A download in flight is "preparing", not "unavailable";
                    // the old copy sent learners to Settings for a model that
                    // was already arriving.
                    val preparing = runCatching {
                        reader?.modelStatus(mode)?.isPreparing == true
                    }.getOrDefault(false)
                    recognition = RecognitionResult(
                        emptyList(),
                        false,
                        preparing = preparing,
                    )
                    return@launch
                }
                val result = reader.recognize(
                    strokes,
                    mode,
                    entry?.character,
                )
                recognition = result
                val read = result.candidates.firstOrNull()
                val targetId = entry?.id
                val readEntry = read?.let { glyph -> characters.firstOrNull { it.character == glyph } }
                if (targetId != null && readEntry != null && readEntry.id != targetId) {
                    runCatching { onConfusion(targetId, readEntry.id) }
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                recognition = RecognitionResult(emptyList(), false)
            } finally {
                if (generation == checkingGeneration) {
                    recognizing = false
                    recognitionJob = null
                }
            }
        }
    }

    fun cancelCheck() {
        checkingGeneration += 1
        recognitionJob?.cancel()
        recognitionJob = null
        recognizing = false
        recognition = null
        orderCheck = null
        evidence = null
        showFeedback = false
    }

    LaunchedEffect(ink.strokes.size) {
        if (!recognizing) {
            recognition = null
            orderCheck = null
            evidence = null
            showFeedback = false
        }
    }

    val curriculumFirst = remember(mode, characters) {
        com.bassmd.bihua.content.Curriculum.order(
            characters,
            com.bassmd.bihua.content.CharacterOrder.CURRICULUM,
        ).firstOrNull()
    }
    val selected = characters.firstOrNull { it.id == selectedId }
        ?: curriculumFirst
        ?: characters.firstOrNull()
    val player = rememberStrokeOrderPlayer(selected?.glyphGroupId)

    fun checkAll() {
        // Grade the whole drawing, even if a replay is paused part-way.
        val strokes = ink.strokes.toList()
        if (strokes.isEmpty()) return
        val guide = player.guide?.centerlines().orEmpty()
        val drawn = strokes.map { stroke -> stroke.points.map { Offset(it.x, it.y) } }
        orderCheck = if (guide.isEmpty()) null else StrokeOrderGrader.assess(drawn, guide)
        evidence = if (guide.isEmpty()) null else StrokeGrade.assess(drawn, guide)
        showFeedback = true
        checkWriting(selected, strokes)
    }

    LaunchedEffect(selected?.id) {
        recognition = null
        orderCheck = null
        evidence = null
        showFeedback = false
        // A new target starts with a clean sheet, even when it was chosen from
        // another screen rather than the picker.
        ink.clear()
        if (selected != null) selectedGlyph = selected.character
    }
    LaunchedEffect(mode, characters) {
        if (characters.none { it.id == selectedId }) {
            val sameGlyph = selectedGlyph?.let { glyph ->
                characters.firstOrNull { it.character == glyph }
            }
            val next = sameGlyph ?: curriculumFirst ?: characters.firstOrNull()
            selectedId = next?.id
            selectedGlyph = next?.character
        }
    }
    LaunchedEffect(initialCharacter?.id) {
        if (initialCharacter != null) {
            selectedId = initialCharacter.id
            selectedGlyph = initialCharacter.character
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val book = LocalFoldState.current == FoldState.BOOK
        // A landscape phone has plenty of width and little height. Use the
        // same two-pane arrangement as a book fold instead of stacking the
        // canvas and the tools until the canvas has no height left.
        val landscape = maxWidth > maxHeight && maxWidth >= 600.dp
        val wide = landscape || maxWidth >= if (book) 700.dp else 900.dp
        if (wide) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp),
            ) {
                ScreenTitle()
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        PracticeCanvas(
                            entry = selected,
                            ink = ink,
                            player = player,
                            widthScale = widthScale,
                            gridStyle = gridStyle,
                            showStrokeNumbers = showStrokeNumbers,
                            writingSize = writingSize,
                            drawingTool = drawingTool,
                            brush = brush,
                            allowFinger = allowFinger,
                            showReference = showReference,
                            outlineOnly = guideMode == com.bassmd.bihua.settings.GuideMode.OUTLINE,
                            showOrder = showOrder,
                            revealProgress = reveal,
                            onStrokeStart = { trimReplay() },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(
                        modifier = (if (book) Modifier.weight(1f) else Modifier.width(320.dp))
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CharacterSummary(
                            entry = selected,
                            showReference = showReference,
                            pinyinNumbers = pinyinNumbers,
                            onChange = { showPicker = true },
                            onWorksheetPdf = onWorksheetPdf,
                        )
                        PracticeTools(
                            player = player,
                            showReference = showReference,
                            onToggleReference = { showReference = it },
                            ink = ink,
                            playback = playback,
                            showOrder = showOrder,
                            onToggleOrder = { showOrder = it },
                            orderAvailable = player.strokeCount > 0,
                            checking = recognizing,
                            onCancel = { cancelCheck() },
                            onCheck = {
                                sound(com.bassmd.bihua.audio.QuestSound.CHECK)
                                checkAll()
                            },
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 8.dp),
            ) {
                ScreenTitle()
                Spacer(Modifier.height(4.dp))
                CharacterSummary(
                    entry = selected,
                    showReference = showReference,
                    pinyinNumbers = pinyinNumbers,
                    onChange = { showPicker = true },
                    onWorksheetPdf = onWorksheetPdf,
                )
                Spacer(Modifier.height(4.dp))
                PracticeCanvas(
                    entry = selected,
                    ink = ink,
                    player = player,
                    widthScale = widthScale,
                    gridStyle = gridStyle,
                    showStrokeNumbers = showStrokeNumbers,
                    writingSize = writingSize,
                    drawingTool = drawingTool,
                    brush = brush,
                    allowFinger = allowFinger,
                    showReference = showReference,
                    outlineOnly = guideMode == com.bassmd.bihua.settings.GuideMode.OUTLINE,
                    showOrder = showOrder,
                    revealProgress = reveal,
                    onStrokeStart = {
                        recognition = null
                        orderCheck = null
                        evidence = null
                        trimReplay()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                Spacer(Modifier.height(6.dp))
                PracticeTools(
                    player = player,
                    showReference = showReference,
                    onToggleReference = { showReference = it },
                    ink = ink,
                    playback = playback,
                    showOrder = showOrder,
                    onToggleOrder = { showOrder = it },
                    orderAvailable = player.strokeCount > 0,
                    checking = recognizing,
                    onCancel = { cancelCheck() },
                    onCheck = {
                        sound(com.bassmd.bihua.audio.QuestSound.CHECK)
                        checkAll()
                    },
                )
            }
        }
    }

    val coach = orderCheck?.let { remember(it) { StrokeCoach.from(it) } }
    val closeFeedback = {
        // Closing the sheet must also cancel the reader; it must never keep
        // working invisibly and touch the next check.
        cancelCheck()
    }
    if (showFeedback) {
        androidx.compose.ui.window.Dialog(onDismissRequest = closeFeedback) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PaperWarm,
                tonalElevation = 6.dp,
                modifier = Modifier.widthIn(max = 460.dp),
            ) {
                Column(
                    Modifier
                        .heightIn(max = 620.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RecognitionResultView(
                        result = recognition,
                        target = selected?.character,
                        recognizing = recognizing,
                        practiceOnly = true,
                        compact = true,
                    )
                    selected?.let { entry ->
                        PracticeMeaningCard(
                            entry = entry,
                            includeMature = includeMatureContent,
                        )
                    }
                    coach?.let {
                        StrokeCoachFeedback(
                            coach = it,
                            player = player,
                            hint = it.repairHint(),
                            drawingTool = drawingTool,
                            brush = brush,
                            widthScale = widthScale,
                            allowFinger = allowFinger,
                            gridStyle = gridStyle,
                            onRewrite = {
                                ink.clear()
                                closeFeedback()
                            },
                        )
                    }
                    evidence?.let {
                        Text(
                            "Shape: ${it.shapeLabel} · ${it.drawnStrokes} of ${it.expectedStrokes} ${if (it.expectedStrokes == 1) "stroke" else "strokes"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (recognizing) {
                            TextButton(onClick = { cancelCheck() }) {
                                Text("Stop reading")
                            }
                        }
                        TextButton(onClick = closeFeedback) { Text("Close") }
                    }
                }
            }
        }
    }

    if (showPicker) {
        CharacterPicker(
            entries = characters,
            selectedId = selected?.id,
            onDismiss = { showPicker = false },
            onSelect = {
                selectedId = it.id
                selectedGlyph = it.character
                ink.clear()
                showPicker = false
            },
        )
    }
}

@Composable
private fun PracticeMeaningCard(
    entry: CharacterEntry,
    includeMature: Boolean,
) {
    val examples = remember(entry.id, entry.words, includeMature) {
        practiceExampleWords(entry, includeMature)
    }
    SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.14f)) {
        Column {
            Text(
                "What it means",
                style = MaterialTheme.typography.labelMedium,
                color = InkSoft,
            )
            Text(
                entry.meaning,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
            if (examples.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "In a word",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                )
                examples.forEach { word ->
                    Column(Modifier.padding(top = 4.dp)) {
                        Text(
                            word.word,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                        val reading = buildList {
                            if (word.reading.isNotBlank()) add(word.reading)
                            if (word.readingAlt.isNotBlank() &&
                                word.readingAlt != word.reading
                            ) {
                                add(word.readingAlt)
                            }
                        }.joinToString(" · ")
                        if (reading.isNotBlank()) {
                            Text(
                                reading,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSoft,
                            )
                        }
                        Text(
                            word.meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkDark,
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    "No example words for this character in this course yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Practice only. Your schedule is unchanged.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun ScreenTitle() {
    Column {
        Text("Practice", style = MaterialTheme.typography.headlineLarge, color = InkDark)
        Text(
            "Draw freely. Your schedule stays as it is.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
        )
    }
}

@Composable
private fun CharacterSummary(
    entry: CharacterEntry?,
    showReference: Boolean,
    pinyinNumbers: Boolean,
    onChange: () -> Unit,
    onWorksheetPdf: (() -> Unit)? = null,
) {
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    val heading: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Text(
            entry?.character ?: "字",
            fontSize = 34.sp,
            color = InkDark,
            modifier = Modifier.width(52.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                entry?.reading?.let {
                    com.bassmd.bihua.content.Pinyin.display(it, entry.mode, pinyinNumbers)
                } ?: "Pick a character",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
            )
            Text(
                buildString {
                    append(entry?.meaning ?: "")
                    val strokes = entry?.strokeCount ?: 0
                    if (strokes > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("$strokes ${if (strokes == 1) "stroke" else "strokes"}")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
                maxLines = 3,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
    val actions: @Composable () -> Unit = {
        onWorksheetPdf?.let { export ->
            TextButton(onClick = export) {
                Icon(
                    Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text("Sheet")
            }
        }
        TextButton(onClick = onChange) {
            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Change")
        }
    }
    if (largeText) {
        // At AX sizes the two actions starve the reading column, so give them
        // their own row instead of squeezing the label.
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                heading()
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                actions()
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            heading()
            actions()
        }
    }
}

@Composable
private fun PracticeTools(
    player: StrokeOrderPlayer,
    showReference: Boolean,
    onToggleReference: (Boolean) -> Unit,
    ink: com.bassmd.bihua.ink.InkState,
    playback: StrokePlayback,
    showOrder: Boolean,
    onToggleOrder: (Boolean) -> Unit,
    orderAvailable: Boolean,
    checking: Boolean,
    onCancel: () -> Unit,
    onCheck: () -> Unit,
) {
    val hasInk = ink.strokes.isNotEmpty()
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (!orderAvailable) {
            Text(
                "No stroke-order source for this character. Trace the outline instead.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
        if (largeText) {
            // Two full-width rows keep Guide and Order from breaking mid-word
            // when the system text size is AX3 or larger.
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        onToggleReference(true)
                        player.play()
                    },
                    enabled = player.strokeCount > 0,
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Play stroke order",
                        tint = if (player.strokeCount > 0) InkDark else InkSoft.copy(alpha = 0.35f),
                    )
                }
                com.bassmd.bihua.ui.components.TonalAction(
                    text = "Guide",
                    onClick = { onToggleReference(!showReference) },
                    modifier = Modifier.weight(1f),
                    icon = if (showReference) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    accent = if (showReference) Mint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant,
                )
            }
            com.bassmd.bihua.ui.components.TonalAction(
                text = "Order",
                onClick = { onToggleOrder(!showOrder) },
                enabled = showReference && orderAvailable,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.FormatListNumbered,
                accent = if (showOrder && showReference) Lilac.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        onToggleReference(true)
                        player.play()
                    },
                    enabled = player.strokeCount > 0,
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Play stroke order",
                        tint = if (player.strokeCount > 0) InkDark else InkSoft.copy(alpha = 0.35f),
                    )
                }
                com.bassmd.bihua.ui.components.TonalAction(
                    text = "Guide",
                    onClick = { onToggleReference(!showReference) },
                    modifier = Modifier.weight(1f),
                    icon = if (showReference) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    accent = if (showReference) Mint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant,
                )
                com.bassmd.bihua.ui.components.TonalAction(
                    text = "Order",
                    onClick = { onToggleOrder(!showOrder) },
                    enabled = showReference && orderAvailable,
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.FormatListNumbered,
                    accent = if (showOrder && showReference) Lilac.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
        InkHistoryPlaybackBar(
            ink = ink,
            playback = playback,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(2.dp))
        com.bassmd.bihua.ui.components.PrimaryAction(
            text = when {
                checking -> "Stop reading"
                !hasInk -> "Draw first"
                else -> "Check"
            },
            onClick = if (checking) onCancel else onCheck,
            enabled = checking || hasInk,
            icon = if (checking) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
            accent = Sky.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}


@Composable
private fun PracticeCanvas(
    entry: CharacterEntry?,
    ink: InkState,
    player: StrokeOrderPlayer,
    widthScale: Float,
    gridStyle: GridStyle,
    showStrokeNumbers: Boolean,
    writingSize: WritingSize,
    drawingTool: DrawingTool,
    brush: com.bassmd.bihua.settings.BrushConfig,
    allowFinger: Boolean,
    showReference: Boolean,
    outlineOnly: Boolean = false,
    showOrder: Boolean,
    revealProgress: Float?,
    onStrokeStart: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val side = minOf(
            maxWidth,
            if (maxHeight == androidx.compose.ui.unit.Dp.Infinity) maxWidth else maxHeight,
            writingSize.sideDp.dp,
        )
        Box(
            Modifier
                .size(side)
                .writingSheet()
                .tourAnchor("practice.canvas"),
            contentAlignment = Alignment.Center,
        ) {
            WritingGrid(gridStyle, Modifier.fillMaxSize())
            if (showReference) {
                if (!outlineOnly && player.strokeCount > 0) {
                    StrokeGuideLayer(
                        player = player,
                        showNumbers = showOrder,
                        modifier = Modifier.fillMaxSize(),
                        ghostCharacter = entry?.character.orEmpty(),
                    )
                } else {
                    OutlineGuide(character = entry?.character.orEmpty(), side = side)
                }
            }
            InkCanvas(
                state = ink,
                modifier = Modifier.fillMaxSize(),
                widthScale = widthScale,
                gridStyle = gridStyle,
                drawingTool = drawingTool,
                brush = brush,
                allowFinger = allowFinger,
                revealProgress = revealProgress,
                drawGrid = false,
                contentDescription = "Handwriting canvas for ${entry?.character.orEmpty()}.",
                onStrokeStart = onStrokeStart,
            )
        }
    }
}

@Composable
private fun CharacterPicker(
    entries: List<CharacterEntry>,
    selectedId: String?,
    onDismiss: () -> Unit,
    onSelect: (CharacterEntry) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(entries, query) {
        entries.filter { com.bassmd.bihua.content.CharacterSearch.matches(it, query) }
    }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = PaperWarm,
        ) {
            Column(Modifier.imePadding().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Choose a character", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Character, meaning, or reading") },
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        "No characters match.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(72.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        Surface(
                            onClick = { onSelect(entry) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (entry.id == selectedId) {
                                Sky.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(entry.character, fontSize = 26.sp, color = InkDark)
                                Text(
                                    entry.reading,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSoft,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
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

private fun StudyMode.label(): String = when (this) {
    StudyMode.SIMPLIFIED -> "Simplified"
    StudyMode.TRADITIONAL -> "Traditional"
    StudyMode.JAPANESE -> "Japanese"
    StudyMode.KOREAN -> "Korean"
}
