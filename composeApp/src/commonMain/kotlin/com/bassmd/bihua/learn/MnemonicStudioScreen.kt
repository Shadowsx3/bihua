@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

package com.bassmd.bihua.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterMeta
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import com.bassmd.bihua.text.codePointInts
import com.bassmd.bihua.ui.PlatformBackHandler
import com.bassmd.bihua.ui.components.InkMascot
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.Paper
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky

private enum class StudioStage(val title: String, val subtitle: String) {
    GUIDE("Guide", "How the method works"),
    PALACE("Palace", "Your reusable pieces"),
    PAGES("Pages", "One line per character"),
}

/**
 * A write the host could not persist. [id] lets the screen show the same
 * message twice in a row without treating it as already displayed.
 */
data class StudioPersistFailure(val id: Int, val message: String)

/**
 * The shared Mnemonic Studio. Android and iOS both run this screen; the host
 * supplies the real progress store, content, and navigation seams. Nothing in
 * here writes a placeholder: every button changes the persisted pages or
 * anchors, opens a real character, or starts a real review.
 */
@Composable
fun MnemonicStudioScreen(
    mode: StudyMode,
    characters: List<CharacterEntry> = emptyList(),
    mnemonics: List<MnemonicEntry> = emptyList(),
    palacePegs: List<PalacePeg> = emptyList(),
    memoryHooksEnabled: Boolean = false,
    onMemoryHooksChange: (Boolean) -> Unit = {},
    persistFailure: StudioPersistFailure? = null,
    onSaveMnemonic: (MnemonicEntry) -> Unit = {},
    onDeleteMnemonic: (String) -> Unit = {},
    onSavePalacePeg: (PalacePeg) -> Unit = {},
    onDeletePalacePeg: (kind: String, label: String) -> Unit = { _, _ -> },
    onReorderPalacePegs: ((kind: String, labels: List<String>) -> Unit)? = null,
    onOpenCharacter: ((String) -> Unit)? = null,
    onPracticeCharacter: ((String) -> Unit)? = null,
    onReviewCharacters: ((List<String>) -> Unit)? = null,
    loadMeta: suspend (String) -> CharacterMeta? = { null },
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(onBack = onClose)
    val rooms = remember(mode) { palaceRooms(mode) }
    val guide = remember(mode) { palaceGuide(mode) }
    var stageName by rememberSaveable(mode.name) { mutableStateOf(StudioStage.GUIDE.name) }
    val stage = runCatching { StudioStage.valueOf(stageName) }.getOrDefault(StudioStage.GUIDE)
    var guidePage by rememberSaveable(mode.name) { mutableIntStateOf(0) }
    var roomKey by rememberSaveable(mode.name) { mutableStateOf(rooms.first().key) }
    val room = rooms.firstOrNull { it.key == roomKey } ?: rooms.first()

    // The host owns the stores. Mirror their lists locally so a tap repaints
    // immediately even when the write is asynchronous, then accept the store's
    // version whenever it changes.
    var pages by remember(mode.name, mnemonics) { mutableStateOf(mnemonics) }
    var pegs by remember(mode.name, palacePegs) { mutableStateOf(palacePegs) }
    LaunchedEffect(mnemonics) { pages = mnemonics }
    LaunchedEffect(palacePegs) { pegs = palacePegs }

    var anchorEdit by remember { mutableStateOf<AnchorEdit?>(null) }
    var pageEdit by remember { mutableStateOf<PageEdit?>(null) }
    var newPageOpen by remember { mutableStateOf(false) }
    var deletePage by remember { mutableStateOf<MnemonicEntry?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var lastSaved by remember { mutableStateOf<String?>(null) }
    val partMeta = remember { mutableStateMapOf<String, CharacterMeta?>() }

    // The screen repaints from its optimistic copy before the disk write
    // finishes. A failed write must not keep claiming the page was saved.
    LaunchedEffect(persistFailure) {
        persistFailure?.let {
            lastSaved = null
            notice = it.message
        }
    }

    fun savePage(entry: MnemonicEntry) {
        pages = listOf(entry) + pages.filterNot {
            it.mode == entry.mode && it.character == entry.character
        }
        onSaveMnemonic(entry)
        lastSaved = if (entry.hasContent()) "${entry.character} is on the page." else null
        notice = null
    }

    fun removePage(entry: MnemonicEntry) {
        pages = pages.filterNot { it.mode == entry.mode && it.character == entry.character }
        onDeleteMnemonic(entry.character)
        lastSaved = null
        notice = "${entry.character} page removed."
    }

    fun savePeg(peg: PalacePeg, message: String?) {
        val next = upsertPalacePeg(pegs, peg)
        pegs = next
        onSavePalacePeg(next.first { it.kind == peg.kind && it.label == peg.label })
        lastSaved = message
        notice = null
    }

    fun deletePeg(kind: String, label: String) {
        pegs = removePalacePeg(pegs, mode.name, kind, label)
        onDeletePalacePeg(kind, label)
        lastSaved = null
        notice = "$label removed from the palace."
    }

    fun movePeg(target: PalaceRoom, label: String, up: Boolean) {
        val next = movePalacePeg(pegs, target, label, up) ?: return
        pegs = next
        val labels = palaceRoomPegs(next, target).map { it.label }
        onReorderPalacePegs?.invoke(target.key, labels)
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Paper),
    ) {
        Column(Modifier.fillMaxSize()) {
            StudioHeader(mode = mode, onClose = onClose)
            StudioTabs(
                stage = stage,
                onStage = { next ->
                    stageName = next.name
                    lastSaved = null
                    notice = null
                },
            )
            when (stage) {
                StudioStage.GUIDE -> GuideStage(
                    mode = mode,
                    pages = guide,
                    page = guidePage.coerceIn(0, guide.lastIndex),
                    hooksEnabled = memoryHooksEnabled,
                    onPage = { guidePage = it },
                    onHooks = onMemoryHooksChange,
                    onBuild = { stageName = StudioStage.PALACE.name },
                )

                StudioStage.PALACE -> PalaceStage(
                    mode = mode,
                    rooms = rooms,
                    room = room,
                    pegs = pegs,
                    hooksEnabled = memoryHooksEnabled,
                    onHooks = onMemoryHooksChange,
                    notice = notice,
                    lastSaved = lastSaved,
                    canReorder = onReorderPalacePegs != null,
                    onRoom = { roomKey = it },
                    onEdit = { unit, isNew ->
                        anchorEdit = AnchorEdit(
                            room = room,
                            label = unit,
                            isNew = isNew,
                        )
                    },
                )

                StudioStage.PAGES -> PagesStage(
                    mode = mode,
                    characters = characters,
                    pages = pages,
                    pegs = pegs,
                    lastSaved = lastSaved,
                    notice = notice,
                    partMeta = partMeta,
                    loadMeta = loadMeta,
                    onNewPage = { newPageOpen = true },
                    onEditPage = { pageEdit = PageEdit(it.character, it) },
                    onDeletePage = { deletePage = it },
                    onOpenCharacter = onOpenCharacter,
                    onPractice = onPracticeCharacter,
                    onReview = onReviewCharacters,
                    onEditPart = { part, initial -> pageEdit = PageEdit(part, initial) },
                )
            }
        }
    }

    anchorEdit?.let { edit ->
        AnchorEditor(
            mode = mode,
            edit = edit,
            pegs = pegs,
            pages = pages,
            onDismiss = { anchorEdit = null },
            onSave = { label, note ->
                val target = edit.room
                val cleanedLabel = label.trim().take(24)
                savePeg(
                    PalacePeg(
                        mode = mode.name,
                        kind = target.key,
                        label = cleanedLabel,
                        note = note.trim().take(160),
                    ),
                    message = if (note.isBlank()) null else "$note moved in.",
                )
                anchorEdit = null
            },
            onDelete = { label ->
                deletePeg(edit.room.key, label)
                anchorEdit = null
            },
            onMove = { label, up -> movePeg(edit.room, label, up) },
            onOpenPage = { character ->
                val page = pages.firstOrNull { it.character == character }
                anchorEdit = null
                pageEdit = PageEdit(character, page)
            },
            canReorder = onReorderPalacePegs != null,
        )
    }

    pageEdit?.let { edit ->
        MnemonicEditDialog(
            mode = mode,
            character = edit.character,
            initial = edit.initial,
            reading = characters.firstOrNull { it.character == edit.character }?.reading.orEmpty(),
            palacePegs = pegs,
            loadMeta = loadMeta,
            onDismiss = { pageEdit = null },
            onSave = { entry ->
                savePage(entry)
                pageEdit = null
            },
        )
    }

    if (newPageOpen) {
        NewPageDialog(
            mode = mode,
            characters = characters,
            pages = pages,
            onDismiss = { newPageOpen = false },
            onCreate = { character ->
                newPageOpen = false
                pageEdit = PageEdit(
                    character = character,
                    initial = pages.firstOrNull { it.character == character },
                )
            },
        )
    }

    deletePage?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletePage = null },
            title = { Text("Delete the page for ${entry.character}?") },
            text = {
                Text(
                    "The story and its sound notes are removed from this device. " +
                        "The character and your review progress stay.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        removePage(entry)
                        deletePage = null
                    },
                ) { Text("Delete page") }
            },
            dismissButton = {
                TextButton(onClick = { deletePage = null }) { Text("Keep page") }
            },
        )
    }
}

private data class AnchorEdit(
    val room: PalaceRoom,
    val label: String,
    val isNew: Boolean,
)

private data class PageEdit(val character: String, val initial: MnemonicEntry?)

@Composable
private fun StudioHeader(mode: StudyMode, onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Close mnemonic palace",
                tint = InkDark,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                "Mnemonic palace",
                style = MaterialTheme.typography.titleLarge,
                color = InkDark,
            )
            Text(
                "${mode.label} · only on this device",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun StudioTabs(stage: StudioStage, onStage: (StudioStage) -> Unit) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        val showSubtitle = maxWidth >= 560.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioStage.entries.forEach { entry ->
                val selected = entry == stage
                val description = "${entry.title}: ${entry.subtitle}" +
                    if (selected) ", selected" else ""
                Surface(
                    onClick = { onStage(entry) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) Mint.copy(alpha = 0.22f) else PaperWarm,
                    border = BorderStroke(
                        1.dp,
                        if (selected) Mint else InkSoft.copy(alpha = 0.14f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .semantics { contentDescription = description },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            when (entry) {
                                StudioStage.GUIDE -> Icons.Rounded.MenuBook
                                StudioStage.PALACE -> Icons.Rounded.AutoStories
                                StudioStage.PAGES -> Icons.Rounded.Edit
                            },
                            contentDescription = null,
                            tint = if (selected) InkDark else InkSoft,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = InkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (showSubtitle) {
                                Text(
                                    entry.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSoft,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStage(
    mode: StudyMode,
    pages: List<PalaceGuidePage>,
    page: Int,
    hooksEnabled: Boolean,
    onPage: (Int) -> Unit,
    onHooks: (Boolean) -> Unit,
    onBuild: () -> Unit,
) {
    val current = pages[page.coerceIn(0, pages.lastIndex)]
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = when (page % 3) {
                    0 -> Mint.copy(alpha = 0.24f)
                    1 -> Peach.copy(alpha = 0.26f)
                    else -> Sky.copy(alpha = 0.20f)
                },
                modifier = Modifier.size(120.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    InkMascot(size = 94.dp, withBrush = true)
                }
            }
            Spacer(Modifier.height(10.dp))
            SoftCard(Modifier.fillMaxWidth(), color = Paper) {
                Column(Modifier.padding(2.dp)) {
                    Text(
                        current.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        current.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Mint.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                current.example,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkDark,
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                current.exampleNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.semantics {
                    contentDescription = "Guide page ${page + 1} of ${pages.size}"
                },
                horizontalArrangement = Arrangement.Center,
            ) {
                pages.indices.forEach { index ->
                    Box(
                        Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (index == page) 10.dp else 8.dp)
                            .background(
                                if (index == page) InkDark else InkSoft.copy(alpha = 0.25f),
                                CircleShape,
                            ),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { if (page > 0) onPage(page - 1) },
                    enabled = page > 0,
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) { Text(if (page == 0) "Back" else "Back") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (page < pages.lastIndex) onPage(page + 1) else onBuild()
                    },
                    shape = CircleShape,
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) {
                    Text(if (page < pages.lastIndex) "Next" else "Build my palace")
                }
            }
            if (page == pages.lastIndex) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PaperWarm,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .sizeIn(minHeight = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Show pages in lessons",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkDark,
                            )
                            Text(
                                "A small book button in a lesson or review. You can turn it off later.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                        Switch(
                            checked = hooksEnabled,
                            onCheckedChange = onHooks,
                            modifier = Modifier.semantics {
                                contentDescription = "Show memory pages in lessons"
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PalaceStage(
    mode: StudyMode,
    rooms: List<PalaceRoom>,
    room: PalaceRoom,
    pegs: List<PalacePeg>,
    hooksEnabled: Boolean,
    onHooks: (Boolean) -> Unit,
    notice: String?,
    lastSaved: String?,
    canReorder: Boolean,
    onRoom: (String) -> Unit,
    onEdit: (label: String, isNew: Boolean) -> Unit,
) {
    val units = palaceRoomUnits(room, pegs)
    val assigned = palaceRoomPegs(pegs, room).count { it.note.isNotBlank() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 980.dp -> 8
            maxWidth >= 760.dp -> 6
            maxWidth >= 560.dp -> 5
            else -> 4
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PalaceHeader(
                    mode = mode,
                    rooms = rooms,
                    room = room,
                    assigned = assigned,
                    hooksEnabled = hooksEnabled,
                    onHooks = onHooks,
                    onRoom = onRoom,
                )
            }
            if (lastSaved != null || notice != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.padding(vertical = 2.dp)) {
                        lastSaved?.let { saved ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InkMascot(size = 32.dp, withBrush = true)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    saved,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDark,
                                )
                            }
                        }
                        notice?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = InkSoft)
                        }
                    }
                }
            }
            if (!room.acceptsNewAnchors && room.units.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LinearProgressIndicator(
                        progress = {
                            if (room.units.isEmpty()) 0f
                            else assigned.toFloat() / room.units.size
                        },
                        color = accentFor(room.key),
                        trackColor = accentFor(room.key).copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .semantics {
                                contentDescription = "$assigned of ${room.units.size} anchors assigned"
                            },
                    )
                }
            }
            items(units, key = { it }) { unit ->
                val note = palaceNote(pegs, room.key, unit)
                AnchorCard(
                    unit = unit.ifBlank { "New" },
                    note = note,
                    accent = accentFor(room.key),
                    onClick = { onEdit(unit, false) },
                )
            }
            if (room.acceptsNewAnchors) {
                item {
                    Surface(
                        onClick = { onEdit("", true) },
                        shape = RoundedCornerShape(16.dp),
                        color = PaperWarm,
                        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .semantics { contentDescription = "Add an anchor to ${room.title}" },
                    ) {
                        Column(
                            Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = InkSoft)
                            Text(
                                "Add",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    buildString {
                        append(
                            if (mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL) {
                                "Tap an anchor to name it. "
                            } else {
                                "Tap a part to name it. "
                            },
                        )
                        if (canReorder) {
                            append("Use the arrows in the editor to move it. ")
                        }
                        append("Each anchor can carry many characters.")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun PalaceHeader(
    mode: StudyMode,
    rooms: List<PalaceRoom>,
    room: PalaceRoom,
    assigned: Int,
    hooksEnabled: Boolean,
    onHooks: (Boolean) -> Unit,
    onRoom: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Peach.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InkMascot(size = 46.dp, withBrush = true)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL) {
                            "Give each sound a role."
                        } else {
                            "Give each part a picture."
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                    )
                    Text(
                        if (mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL) {
                            "An actor, a place, an action."
                        } else {
                            "The same pieces come back."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
            if (rooms.size > 1) {
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rooms.forEach { candidate ->
                        FilterChip(
                            selected = candidate.key == room.key,
                            onClick = { onRoom(candidate.key) },
                            label = { Text(candidate.title) },
                            modifier = Modifier
                                .sizeIn(minHeight = 44.dp)
                                .semantics {
                                    contentDescription = if (candidate.key == room.key) {
                                        "${candidate.title} room, selected"
                                    } else {
                                        "${candidate.title} room"
                                    }
                                },
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.sizeIn(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    if (rooms.size == 1) {
                        Text(
                            room.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                        )
                    }
                    Text(
                        room.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                    Text(
                        if (room.acceptsNewAnchors) {
                            "$assigned saved"
                        } else {
                            "$assigned of ${room.units.size} assigned."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
                Text(
                    "In lessons",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                Spacer(Modifier.width(6.dp))
                Switch(
                    checked = hooksEnabled,
                    onCheckedChange = onHooks,
                    modifier = Modifier.semantics {
                        contentDescription = "Show memory pages in lessons, palace bar"
                    },
                )
            }
        }
    }
}

@Composable
private fun AnchorCard(unit: String, note: String, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (note.isBlank()) PaperWarm else accent.copy(alpha = 0.20f),
        border = BorderStroke(
            1.dp,
            if (note.isBlank()) InkSoft.copy(alpha = 0.14f) else accent,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .semantics {
                contentDescription = if (note.isBlank()) {
                    "$unit anchor, empty. Double tap to assign a picture."
                } else {
                    "$unit anchor: $note. Double tap to edit."
                }
            },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                unit,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (note.isNotBlank()) {
                Text(
                    note,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            } else {
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        tint = InkSoft.copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "Empty",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft.copy(alpha = 0.7f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnchorEditor(
    mode: StudyMode,
    edit: AnchorEdit,
    pegs: List<PalacePeg>,
    pages: List<MnemonicEntry>,
    onDismiss: () -> Unit,
    onSave: (label: String, note: String) -> Unit,
    onDelete: (label: String) -> Unit,
    onMove: (label: String, up: Boolean) -> Unit,
    onOpenPage: (String) -> Unit,
    canReorder: Boolean,
) {
    val room = edit.room
    val current = pegs.firstOrNull { it.kind == room.key && it.label == edit.label }
    var label by remember(edit.room.key, edit.label) { mutableStateOf(edit.label) }
    var note by remember(edit.room.key, edit.label, current?.note) {
        mutableStateOf(current?.note.orEmpty())
    }
    var confirmDelete by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val anchors = palaceRoomPegs(pegs, room).distinctBy { it.label }
    val index = anchors.indexOfFirst { it.label == edit.label }
    val canMoveUp = canReorder && index > 0
    val canMoveDown = canReorder && index >= 0 && index < anchors.lastIndex
    val linked = if (edit.label.isBlank()) emptyList() else {
        pagesUsingPeg(
            PalacePeg(
                mode = mode.name,
                kind = room.key,
                label = edit.label,
                note = current?.note.orEmpty(),
            ),
            pages,
        )
    }
    val ideas = ideasFor(mode, room.key)
    val canSave = note.isNotBlank() && (room.units.isNotEmpty() || label.isNotBlank())

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier
                .imePadding()
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    label.ifBlank { "New anchor" },
                    fontSize = 40.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        promptFor(mode, room.key, label),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                    )
                    Text(
                        room.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Close anchor editor",
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (room.acceptsNewAnchors) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(24) },
                    singleLine = true,
                    label = {
                        Text(
                            when (room.key) {
                                "PART" -> "Kanji part"
                                "HANJA_PART" -> "Hanja part"
                                else -> "Part"
                            },
                        )
                    },
                    placeholder = {
                        Text(
                            when (room.key) {
                                "PART" -> "氵, 青, 木"
                                "HANJA_PART" -> "氵, 木, 口"
                                else -> "A part or piece"
                            },
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
            }
            if (ideas.isNotEmpty()) {
                Text(
                    "Need an idea?",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ideas.forEach { idea ->
                        Surface(
                            onClick = { note = idea },
                            shape = RoundedCornerShape(50),
                            color = PaperWarm,
                            modifier = Modifier
                                .sizeIn(minHeight = 44.dp)
                                .semantics {
                                    contentDescription = "Use idea: $idea"
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    idea,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(160) },
                minLines = 2,
                maxLines = 3,
                label = { Text("What do you see?") },
                placeholder = { Text(exampleFor(mode, room.key)) },
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { }),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "What do you see in this anchor?" },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (room.acceptsNewAnchors) {
                    "Keep it short and concrete. You will reuse this piece in other characters."
                } else {
                    "Keep it short and concrete. You will reuse it for other characters."
                },
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            if (linked.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Characters using this anchor",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    linked.forEach { page ->
                        Surface(
                            onClick = { onOpenPage(page.character) },
                            shape = RoundedCornerShape(50),
                            color = Mint.copy(alpha = 0.20f),
                            modifier = Modifier.semantics {
                                contentDescription =
                                    "Open the page for ${page.character}, which uses $note"
                            },
                        ) {
                            Text(
                                page.character,
                                fontSize = 20.sp,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (edit.label.isNotBlank() && current?.note?.isNotBlank() == true) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) { Text("Remove anchor") }
                }
                if (canMoveUp) {
                    TextButton(
                        onClick = { onMove(edit.label, true) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Up")
                    }
                }
                if (canMoveDown) {
                    TextButton(
                        onClick = { onMove(edit.label, false) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Down")
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) { Text("Cancel") }
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = { onSave(label, note) },
                    enabled = canSave,
                    shape = CircleShape,
                    modifier = Modifier.sizeIn(minHeight = 48.dp),
                ) { Text("Keep it") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Remove the ${edit.label} anchor?") },
            text = {
                Text(
                    "Pages that mention this picture keep their text, but the anchor " +
                        "will no longer appear in the palace.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete(edit.label)
                    },
                ) { Text("Remove anchor") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Keep it") }
            },
        )
    }
}

@Composable
private fun PagesStage(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    pages: List<MnemonicEntry>,
    pegs: List<PalacePeg>,
    lastSaved: String?,
    notice: String?,
    partMeta: MutableMap<String, CharacterMeta?>,
    loadMeta: suspend (String) -> CharacterMeta?,
    onNewPage: () -> Unit,
    onEditPage: (MnemonicEntry) -> Unit,
    onDeletePage: (MnemonicEntry) -> Unit,
    onOpenCharacter: ((String) -> Unit)?,
    onPractice: ((String) -> Unit)?,
    onReview: ((List<String>) -> Unit)?,
    onEditPart: (String, MnemonicEntry?) -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Your pages",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkDark,
                        )
                        Text(
                            "A story for a character, and one for any part that keeps returning.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onNewPage,
                        shape = CircleShape,
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) { Text("New page") }
                }
            }
            lastSaved?.let { saved ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InkMascot(size = 30.dp, withBrush = true)
                        Spacer(Modifier.width(8.dp))
                        Text(saved, style = MaterialTheme.typography.bodySmall, color = InkDark)
                    }
                }
            }
            notice?.let {
                item {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = InkSoft)
                }
            }
            if (pages.isEmpty()) {
                item {
                    SoftCard(Modifier.fillMaxWidth(), color = PaperWarm) {
                        Column {
                            Text(
                                "No pages yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Text(
                                "Open a character, or tap New page and type a character or " +
                                    "a part such as 氵. One concrete line is enough.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                            )
                        }
                    }
                }
            }
            items(pages, key = { it.mode + ":" + it.character }) { page ->
                PageCard(
                    mode = mode,
                    page = page,
                    characters = characters,
                    pages = pages,
                    pegs = pegs,
                    partMeta = partMeta,
                    loadMeta = loadMeta,
                    onEdit = { onEditPage(page) },
                    onDelete = { onDeletePage(page) },
                    onOpenCharacter = onOpenCharacter,
                    onPractice = onPractice,
                    onReview = onReview,
                    onEditPart = onEditPart,
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PageCard(
    mode: StudyMode,
    page: MnemonicEntry,
    characters: List<CharacterEntry>,
    pages: List<MnemonicEntry>,
    pegs: List<PalacePeg>,
    partMeta: MutableMap<String, CharacterMeta?>,
    loadMeta: suspend (String) -> CharacterMeta?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenCharacter: ((String) -> Unit)?,
    onPractice: ((String) -> Unit)?,
    onReview: ((List<String>) -> Unit)?,
    onEditPart: (String, MnemonicEntry?) -> Unit,
) {
    val entry = characters.firstOrNull { it.character == page.character }
    val meta by produceState<CharacterMeta?>(initialValue = null, page.character) {
        value = partMeta[page.character] ?: runCatching { loadMeta(page.character) }.getOrNull()
            .also { partMeta[page.character] = it }
    }
    val parts = remember(meta?.decomposition) { decompositionPieces(meta?.decomposition) }
    var partsOpen by rememberSaveable(page.character) { mutableStateOf(false) }
    val linkedPegs = remember(page, pegs) {
        pegs.filter { peg ->
            peg.note.isNotBlank() && listOf(
                page.person,
                page.place,
                page.action,
                page.story,
                page.part1,
                page.part2,
                page.part3,
            ).any { field -> field.contains(peg.note, ignoreCase = true) }
        }.distinctBy { it.kind to it.label }
    }
    val canReview = onReview != null && entry != null
    val canPractice = onPractice != null && entry != null

    SoftCard(Modifier.fillMaxWidth(), color = Paper) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PaperWarm,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            page.character,
                            fontSize = 32.sp,
                            color = InkDark,
                            modifier = Modifier.semantics {
                                contentDescription = "Character ${page.character}"
                            },
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (entry != null) entry.meaning else "Part from your palace",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (entry != null) {
                        Text(
                            entry.reading,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        page.previewText().ifBlank { "No story text yet." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "Edit page for ${page.character}",
                        tint = InkDark,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete page for ${page.character}",
                        tint = InkSoft,
                    )
                }
            }
            if (linkedPegs.isNotEmpty() || listOf(page.part1, page.part2, page.part3).any { it.isNotBlank() }) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (page.person.isNotBlank()) {
                        Pill(page.person, Mint.copy(alpha = 0.32f))
                    }
                    if (page.place.isNotBlank()) {
                        Pill(page.place, Sky.copy(alpha = 0.28f))
                    }
                    if (page.action.isNotBlank()) {
                        Pill(page.action, Peach.copy(alpha = 0.36f))
                    }
                    listOf(page.part1, page.part2, page.part3)
                        .filter { it.isNotBlank() }
                        .forEach { Pill(it, Butter.copy(alpha = 0.30f)) }
                }
            }
            Spacer(Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (canReview) {
                    TextButton(
                        onClick = { onReview?.invoke(listOf(page.character)) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Review")
                    }
                }
                if (canPractice) {
                    TextButton(
                        onClick = { onPractice?.invoke(page.character) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) { Text("Practice") }
                }
                if (onOpenCharacter != null && entry != null) {
                    TextButton(
                        onClick = { onOpenCharacter.invoke(page.character) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) { Text("Open character") }
                }
                if (parts.isNotEmpty()) {
                    TextButton(
                        onClick = { partsOpen = !partsOpen },
                        modifier = Modifier.sizeIn(minHeight = 48.dp),
                    ) { Text(if (partsOpen) "Hide parts" else "Parts") }
                }
            }
            if (partsOpen) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Parts of ${page.character}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    parts.forEach { part ->
                        val partPage = pages.firstOrNull {
                            it.mode == mode.name && it.character == part
                        }
                        Surface(
                            onClick = { onEditPart(part, partPage) },
                            shape = RoundedCornerShape(50),
                            color = if (partPage != null) Mint.copy(alpha = 0.24f) else PaperWarm,
                            border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.14f)),
                            modifier = Modifier.semantics {
                                contentDescription = if (partPage != null) {
                                    "Part $part, page written. Double tap to edit."
                                } else {
                                    "Part $part, no page. Double tap to write one."
                                }
                            },
                        ) {
                            Text(
                                if (partPage != null) "$part · page" else "$part · add page",
                                fontSize = 18.sp,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * A page row needs the whole page list to know which parts already have a page.
 * It is passed down rather than read from a global so recomposition stays
 * honest when the store changes.
 */

@Composable
private fun NewPageDialog(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    pages: List<MnemonicEntry>,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var manual by remember { mutableStateOf("") }
    val matches = remember(query, characters) {
        val text = query.trim()
        if (text.isEmpty()) {
            characters.take(12)
        } else {
            characters.filter {
                it.character == text ||
                    it.meaning.contains(text, ignoreCase = true) ||
                    it.reading.contains(text, ignoreCase = true)
            }.take(20)
        }
    }
    val manualText = manual.trim()
    val manualValid = manualText.codePointInts().size in 1..4 &&
        manualText.none { it.isWhitespace() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New page") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "${mode.label} · a character or a part.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(40) },
                    singleLine = true,
                    label = { Text("Find a character") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                matches.forEach { entry ->
                    Surface(
                        onClick = { onCreate(entry.character) },
                        shape = RoundedCornerShape(12.dp),
                        color = PaperWarm,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .semantics {
                                val written = pages.any {
                                    it.mode == mode.name && it.character == entry.character
                                }
                                contentDescription = "${entry.character}, ${entry.meaning}" +
                                    if (written) ", page already written" else ""
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(entry.character, fontSize = 24.sp, color = InkDark)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.meaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    entry.reading,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSoft,
                                )
                            }
                            if (pages.any {
                                    it.mode == mode.name && it.character == entry.character
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Mint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Or type a part that is not in the course",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
                OutlinedTextField(
                    value = manual,
                    onValueChange = { manual = it.take(8) },
                    singleLine = true,
                    label = { Text("Character or part") },
                    placeholder = { Text("氵, 青, 木") },
                    isError = manual.isNotBlank() && !manualValid,
                    supportingText = if (manual.isNotBlank() && !manualValid) {
                        { Text("Use one to four characters with no spaces.") }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Character or part" },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(manualText) },
                enabled = manualValid,
                modifier = Modifier.sizeIn(minHeight = 48.dp),
            ) { Text("Write this page") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun accentFor(kind: String): Color = when (kind) {
    "INITIAL", "FIRST" -> Mint
    "FINAL", "VOWEL" -> Sky
    "TONE" -> Butter
    "READING_ON" -> Lilac
    "READING_KUN" -> Peach
    "PART", "HANJA_PART" -> Rose
    else -> Mint
}

private fun exampleFor(mode: StudyMode, kind: String): String = when {
    mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL -> when (kind) {
        "INITIAL" -> "Nora the nurse, a cat called Momo, a runner"
        "FINAL" -> "The park, the kitchen, a train"
        else -> "Gliding, stomping, waving"
    }

    mode == StudyMode.JAPANESE -> when (kind) {
        "SOUND" -> "Nao, a key, a cat"
        else -> "The garden, the station, a kitchen"
    }

    else -> when (kind) {
        "FIRST" -> "A hiker, a teacher, a cat"
        "VOWEL" -> "The lake, the station, a kitchen"
        else -> "A net, a cup, a book"
    }
}

private fun promptFor(mode: StudyMode, kind: String, unit: String): String {
    if (unit.isBlank()) {
        return if (kind == "PART" || kind == "HANJA_PART") "Which piece?" else "What is this sound?"
    }
    return when (kind) {
        "INITIAL", "FIRST" -> "Who is $unit?"
        "FINAL" -> if (mode == StudyMode.KOREAN) "What sits under $unit?" else "Where does $unit live?"
        "TONE" -> "What happens on tone $unit?"
        "READING_ON", "READING_KUN" -> "What sounds like $unit?"
        "PART", "HANJA_PART" -> "What does $unit look like?"
        "KANA" -> "What does $unit look like?"
        "VOWEL" -> "Where does $unit open?"
        else -> "What do you see for $unit?"
    }
}

private fun ideasFor(mode: StudyMode, kind: String): List<String> = when {
    mode == StudyMode.SIMPLIFIED || mode == StudyMode.TRADITIONAL -> when (kind) {
        "INITIAL" -> listOf("Nora the nurse", "a nosy neighbor", "a noisy train")
        "FINAL" -> listOf("the park", "the kitchen", "a night market")
        else -> listOf("gliding", "stomping", "a slow dip")
    }

    mode == StudyMode.JAPANESE -> when (kind) {
        "READING_ON" -> listOf("a ninja", "a shopkeeper", "a curious cat")
        "READING_KUN" -> listOf("a tiny bird", "a quiet room", "a paper boat")
        "PART" -> listOf("water", "a tree", "a roof")
        else -> listOf("Kiki the cat", "a kite", "a little key")
    }

    else -> when (kind) {
        "FIRST" -> listOf("a hiker", "a teacher", "a cat")
        "VOWEL" -> listOf("the lake", "the station", "a kitchen")
        "HANJA_PART" -> listOf("water", "a tree", "a roof")
        else -> listOf("a net", "a cup", "a book")
    }
}
