@file:OptIn(
    kotlin.time.ExperimentalTime::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterOrder
import com.bassmd.bihua.content.KnownList
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ai.InkModelStatus
import com.bassmd.bihua.ui.components.InkModelStatusCard
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.fsrs.Fsrs7
import com.bassmd.bihua.fsrs.FsrsOptimizer
import com.bassmd.bihua.fsrs.FsrsTrainingRow
import com.bassmd.bihua.fsrs.FsrsWeights
import com.bassmd.bihua.fsrs.SbdOptimizer
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.BrushConfig
import com.bassmd.bihua.settings.DayBoundary
import com.bassmd.bihua.settings.DrawingTool
import com.bassmd.bihua.settings.EaseBack
import com.bassmd.bihua.settings.FsrsProfile
import com.bassmd.bihua.settings.GridStyle
import com.bassmd.bihua.settings.GuideMode
import com.bassmd.bihua.settings.MemoryModel
import com.bassmd.bihua.settings.MnemonicMode
import com.bassmd.bihua.settings.OrientationLock
import com.bassmd.bihua.settings.RecallCue
import com.bassmd.bihua.settings.ReviewOrder
import com.bassmd.bihua.settings.SessionOrder
import com.bassmd.bihua.settings.SessionProgress
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.settings.UserProfile
import com.bassmd.bihua.settings.Vacation
import com.bassmd.bihua.settings.WritingSize
import com.bassmd.bihua.ui.components.CoursePrimer
import com.bassmd.bihua.ui.components.PetPicker
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.components.ScriptGuideDialog
import com.bassmd.bihua.ui.components.ScriptGuideLink
import com.bassmd.bihua.ui.components.SoftCard
import com.bassmd.bihua.ui.components.ToneGuideDialog
import com.bassmd.bihua.ui.components.ToneGuideLink
import com.bassmd.bihua.ui.theme.AccentInk
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.ButterTint
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Peach
import com.bassmd.bihua.ui.theme.Rose
import com.bassmd.bihua.ui.theme.Sky
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** What a backup export should contain. */
enum class SettingsBackupScope(val label: String) {
    EVERYTHING("Everything"),
    SETTINGS("Settings"),
    PROGRESS("Progress"),
}

/**
 * Platform work that the shared settings rows can request. Everything is a
 * callback so the screen owns no Android or Apple API, and a row is only shown
 * when its host can do real work.
 */
data class SettingsActions(
    val onTestSound: (() -> Unit)? = null,
    val onStartTour: (() -> Unit)? = null,
    val onOpenWorksheet: (() -> Unit)? = null,
    /** Opens the shared studio; null hides the entry point on platforms without it. */
    val onOpenMnemonicPalace: (() -> Unit)? = null,
    val onVacationEnded: ((elapsedMs: Long) -> Unit)? = null,
    val onExportReviewCsv: ((report: (String) -> Unit) -> Unit)? = null,
    /** Opens the platform report composer; null keeps the support link only. */
    val onOpenReport: (() -> Unit)? = null,
    /** The real known-list import for a platform that can pick and write a file. */
    val knownList: SettingsKnownListHost? = null,
    /** False on iOS: a Pencil reports touch, but the shared brush keeps one width. */
    val supportsPressure: Boolean = true,
    /** False on iPhone: only an iPad can pair an Apple Pencil. */
    val supportsApplePencil: Boolean = true,
    /** False until iOS cards can be keyed by glyph group across scripts. */
    val supportsSharedGlyphs: Boolean = true,
    val weights: SettingsWeightHost? = null,
    /** True when the OS has denied notification permission for this app. */
    val notificationsBlocked: Boolean = false,
    /** Schedules a local test notification and reports the result to the row. */
    val onTestNotification: ((onResult: (String) -> Unit) -> Unit)? = null,
    /**
     * The real handwriting model state for the active script. Null hides the
     * status card entirely; a host whose build cannot download reports
     * UNAVAILABLE instead of a fake Ready row.
     */
    val inkModel: SettingsInkModelHost? = null,
)

/**
 * The small seam the shared Settings screen uses for the handwriting model.
 * The host reads the platform downloader and performs the same prepare call
 * the quest gate and word practice use.
 */
interface SettingsInkModelHost {
    fun status(mode: StudyMode): InkModelStatus
    suspend fun prepare(mode: StudyMode): Boolean
}

/**
 * A known-list import the shared settings row can drive: the platform picks a
 * text file, the shared screen parses and previews it against the real course,
 * and the platform writes the cards.
 */
interface SettingsKnownListHost {
    fun entries(): List<CharacterEntry>
    fun pickText(onText: (String?) -> Unit)
    suspend fun markKnown(ids: Set<String>): Boolean
}

/**
 * The small seam for the memory-model cards. The shared screen runs the common
 * optimizer; the host supplies the learner's real review rows and writes the
 * chosen profile back to the platform settings store.
 */
interface SettingsWeightHost {
    fun reviewCount(profile: String): Int
    fun totalReviewCount(): Int = trainingRows(shareAll = true).size
    fun trainingRows(shareAll: Boolean): List<FsrsTrainingRow>
    fun saveWeights(profile: String, weights: FloatArray, source: String)
    fun saveSbdWeights(weights: FloatArray, source: String)
    fun clearWeights(profile: String)
    fun exportWeights(profile: String, report: (String) -> Unit)
}

private enum class SettingsGroup(val label: String) {
    YOU("YOU"),
    LEARNING("LEARNING"),
    WRITING("WRITING"),
    DATA("YOUR DATA"),
    HELP("HELP"),
    ABOUT("ABOUT"),
}

private enum class SettingsSection(
    val id: String,
    val label: String,
    val subtitle: String,
    val group: SettingsGroup,
    val keywords: String,
) {
    PROFILE(
        "profile",
        "Profile",
        "Your pet and desk companion",
        SettingsGroup.YOU,
        "pet avatar companion profile mo",
    ),
    COURSE(
        "course",
        "Course",
        "Script and study language",
        SettingsGroup.YOU,
        "course script simplified traditional japanese korean language",
    ),
    PRACTICE(
        "practice",
        "Practice",
        "Writing, pronunciation, meaning, reveal",
        SettingsGroup.LEARNING,
        "writing pronunciation reading meaning comprehension reveal review tap show answer practice modes reasons mnemonic",
    ),
    STUDY(
        "study",
        "Study",
        "Pace, order, cues, words, vacation",
        SettingsGroup.LEARNING,
        "goal pace new characters order queue review cue story hints counters motion share progress vacation session mixed lessons first intervals grade buttons mature explicit words dictionary content schedule",
    ),
    REMINDERS(
        "reminders",
        "Reminders",
        "Daily study nudge, time and days",
        SettingsGroup.LEARNING,
        "reminder notification notifications daily time days study review lesson nudge",
    ),
    SCHEDULE(
        "schedule",
        "Schedule",
        "Memory model, target recall, weights",
        SettingsGroup.LEARNING,
        "fsrs sbd weights optimize fit tune schedule retention personal memory",
    ),
    WRITING(
        "writing",
        "Writing",
        "Brush, size, guides, stroke numbers",
        SettingsGroup.WRITING,
        "brush ink pen pencil marker width size guide grid stroke numbers finger stylus",
    ),
    DISPLAY(
        "display",
        "Display",
        "Theme, readings, voice, sound",
        SettingsGroup.WRITING,
        "theme light dark appearance pinyin tone numbers read aloud voice sound effects mute music",
    ),
    DATA(
        "data",
        "Data",
        "Backup, import, known list, worksheets, reset",
        SettingsGroup.DATA,
        "backup export import reset start over data csv worksheet print progress known list",
    ),
    HELP(
        "help",
        "Help and tour",
        "Grading, guided tour, character sheets",
        SettingsGroup.HELP,
        "help tour guide grading again hard good easy reveal review show answer character sheets print worksheet report bug problem feedback content correction translation idea",
    ),
    ABOUT(
        "about",
        "About",
        "Version, privacy, support",
        SettingsGroup.ABOUT,
        "version privacy terms conditions support feedback acknowledgements about report bug problem content correction",
    ),
}

/**
 * The shared Settings desk. It follows the Android information architecture and
 * controls; rows with no iOS implementation (sync and widgets) are absent
 * rather than disabled or labelled with another platform.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    profile: UserProfile,
    versionLabel: String,
    onSettingsChange: (AppSettings) -> Unit,
    onProfileChange: (UserProfile) -> Unit,
    onOpenStudyLists: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAcknowledgements: (() -> Unit)? = null,
    onStartOver: () -> Unit,
    onExportBackup: (SettingsBackupScope, (String) -> Unit) -> Unit,
    onImportBackup: ((String) -> Unit) -> Unit,
    actions: SettingsActions = SettingsActions(),
    initialSection: String? = null,
    onInitialSectionOpened: () -> Unit = {},
    modifier: Modifier = Modifier,
    /** Space the native shell reserves below the last row for the tab bar. */
    bottomClearance: Dp = 0.dp,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var query by rememberSaveable { mutableStateOf("") }
    var sectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var backupScopeName by rememberSaveable { mutableStateOf(SettingsBackupScope.EVERYTHING.name) }
    var confirmMature by rememberSaveable { mutableStateOf(false) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    var showWeightsImport by remember { mutableStateOf(false) }
    var weightDraft by remember { mutableStateOf("") }
    var weightsMessage by remember { mutableStateOf<String?>(null) }
    var weightsBusy by remember { mutableStateOf(false) }
    var showFitScope by remember { mutableStateOf(false) }
    var weightProfile by rememberSaveable { mutableStateOf(AppSettings.SHARED_WEIGHTS) }
    var sbdBusy by remember { mutableStateOf(false) }
    var sbdMessage by remember { mutableStateOf<String?>(null) }
    var knownPreview by remember { mutableStateOf<KnownList.Preview?>(null) }
    var knownBusy by remember { mutableStateOf(false) }

    LaunchedEffect(initialSection) {
        if (initialSection != null) {
            sectionId = initialSection
            onInitialSectionOpened()
        }
    }

    val section = SettingsSection.entries.firstOrNull { it.id == sectionId }
    val backupScope = runCatching { SettingsBackupScope.valueOf(backupScopeName) }
        .getOrDefault(SettingsBackupScope.EVERYTHING)

    LaunchedEffect(sectionId) {
        listState.scrollToItem(0)
        message = null
    }

    fun change(next: AppSettings) {
        onSettingsChange(next)
    }

    fun beginKnownImport() {
        val host = actions.knownList ?: return
        if (knownBusy) return
        message = null
        host.pickText { text ->
            if (text == null) {
                message = "No character list chosen."
                return@pickText
            }
            scope.launch {
                val preview = withContext(Dispatchers.Default) {
                    runCatching { KnownList.preview(text, host.entries()) }.getOrNull()
                }
                if (preview == null) {
                    message = "Could not read that file. Use a plain .txt list."
                } else if (preview.count == 0) {
                    message = if (preview.skippedLines > 0) {
                        "No characters from this course were found. Use one character per line."
                    } else {
                        "That file has no characters in the current course."
                    }
                } else {
                    knownPreview = preview
                }
            }
        }
    }

    fun markKnown(preview: KnownList.Preview) {
        val host = actions.knownList ?: return
        if (knownBusy) return
        knownBusy = true
        scope.launch {
            val ok = runCatching { host.markKnown(preview.ids) }.getOrDefault(false)
            knownBusy = false
            knownPreview = null
            message = if (ok) {
                "Marked ${preview.count} characters as known across 10–45 days."
            } else {
                "Could not mark those characters. Try again."
            }
        }
    }

    fun togglePractice(which: String, enabled: Boolean) {
        val next = when (which) {
            "writing" -> settings.copy(writingPractice = enabled)
            "pronunciation" -> settings.copy(pronunciationPractice = enabled)
            else -> settings.copy(meaningPractice = enabled)
        }
        val anyOn = next.writingPractice || next.pronunciationPractice || next.meaningPractice
        if (!anyOn) {
            message = "Keep one practice mode on. Turn Writing, Pronunciation, or Meaning back on first."
            return
        }
        change(next)
    }

    fun fitWeights(profile: String, allReviews: Boolean) {
        val host = actions.weights ?: return
        if (weightsBusy) return
        weightsBusy = true
        weightsMessage = null
        scope.launch {
            val resultMessage = withContext(Dispatchers.Default) {
                runCatching {
                    val rows = host.trainingRows(settings.shareIdenticalGlyphs)
                        .filter { it.profile == profile }
                    val cards = FsrsOptimizer.buildCards(rows)
                    val result = FsrsOptimizer.optimize(
                        cards = cards,
                        start = settings.fsrsParameters(profile) ?: Fsrs7.DEFAULT_W,
                        maxReviews = if (allReviews) null else FsrsOptimizer.MAX_REVIEWS,
                    )
                    when {
                        result == null ->
                            "A local fit needs at least ${FsrsOptimizer.MIN_REVIEWS} reviews and " +
                                "30 recent reviews to check."
                        result.accepted -> {
                            host.saveWeights(
                                profile,
                                result.weights,
                                "Local fit, ${result.reviews} reviews",
                            )
                            "Personal weights saved. New reviews use them."
                        }
                        else -> result.reason
                    }
                }.getOrElse { error ->
                    if (error is CancellationException) throw error
                    "The fit failed. The current weights are unchanged."
                }
            }
            weightsBusy = false
            weightsMessage = resultMessage
        }
    }

    fun fitSbd() {
        val host = actions.weights ?: return
        if (sbdBusy) return
        sbdBusy = true
        sbdMessage = null
        scope.launch {
            val resultMessage = withContext(Dispatchers.Default) {
                runCatching {
                    val rows = host.trainingRows(settings.shareIdenticalGlyphs)
                    val cards = FsrsOptimizer.buildCards(rows)
                    val result = SbdOptimizer.optimize(cards, start = settings.sbdParameters())
                    when {
                        result == null ->
                            "An SBD fit needs at least ${SbdOptimizer.MIN_REVIEWS} reviews and " +
                                "30 recent reviews to check."
                        result.accepted -> {
                            host.saveSbdWeights(
                                result.weights,
                                "Local fit, ${result.reviews} reviews",
                            )
                            "SBD weights fitted. New reviews use them."
                        }
                        else -> result.reason
                    }
                }.getOrElse { error ->
                    if (error is CancellationException) throw error
                    "The SBD fit failed. The published defaults are unchanged."
                }
            }
            sbdBusy = false
            sbdMessage = resultMessage
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 28.dp + bottomClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            if (section == null) {
                Column {
                    Text(
                        "Settings",
                        style = cappedTextStyle(
                            MaterialTheme.typography.headlineLarge,
                            DISPLAY_TEXT_MAX_SCALE,
                        ).wordBoundaryWrap(),
                        color = InkDark,
                    )
                    Text(
                        "Make Bihua yours. Changes save on this device.",
                        style = cappedTextStyle(
                            MaterialTheme.typography.bodyMedium,
                            DISPLAY_TEXT_MAX_SCALE,
                        ).wordBoundaryWrap(),
                        color = InkSoft,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            sectionId = null
                            query = ""
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to settings")
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            section.label,
                            style = cappedTextStyle(
                                MaterialTheme.typography.headlineSmall,
                                HEADING_TEXT_MAX_SCALE,
                            ).wordBoundaryWrap(),
                            color = InkDark,
                        )
                        Text(
                            "Settings",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                }
            }
        }

        if (section == null) {
            item {
                SettingsHome(
                    query = query,
                    onQueryChange = { query = it.take(50) },
                    onOpen = { id ->
                        sectionId = id
                        query = ""
                        message = null
                    },
                    onOpenReport = actions.onOpenReport,
                )
            }
        } else {
            item {
                SectionContent(
                    section = section,
                    settings = settings,
                    profile = profile,
                    versionLabel = versionLabel,
                    actions = actions,
                    weightProfile = weightProfile,
                    weightsBusy = weightsBusy,
                    weightsMessage = weightsMessage,
                    sbdBusy = sbdBusy,
                    sbdMessage = sbdMessage,
                    message = message,
                    onMessage = { message = it },
                    onSettingsChange = ::change,
                    onProfileChange = onProfileChange,
                    onTogglePractice = ::togglePractice,
                    onOpenStudyLists = onOpenStudyLists,
                    onOpenPrivacy = onOpenPrivacy,
                    onOpenTerms = onOpenTerms,
                    onOpenSupport = onOpenSupport,
                    onOpenAcknowledgements = onOpenAcknowledgements,
                    onBackupScope = {
                        backupScopeName = it.name
                        message = null
                    },
                    backupScope = backupScope,
                    onExportBackup = {
                        onExportBackup(backupScope) { text -> message = text }
                    },
                    onImportBackup = {
                        message = "Choose a Bihua backup file."
                        onImportBackup { text -> message = text }
                    },
                    onRequestStartOver = {
                        val reset = {
                            onStartOver()
                            message = "All progress reset."
                        }
                        val native = Services.installedServices?.confirmations
                        val shown = native?.confirm(
                            title = "Reset all progress?",
                            message = "Every card, review, and word practice entry is deleted " +
                                "for all four scripts. Notes, study lists, and settings are " +
                                "kept. This cannot be undone.",
                            confirmLabel = "Reset everything",
                            cancelLabel = "Keep my progress",
                            onConfirm = reset,
                        ) == true
                        if (!shown) confirmReset = true
                    },
                    onMatureRequest = { confirmMature = true },
                    onStartTour = actions.onStartTour,
                    onTestSound = actions.onTestSound,
                    onOpenWorksheet = actions.onOpenWorksheet,
                    onExportCsv = actions.onExportReviewCsv,
                    onImportKnownList = if (actions.knownList != null) ::beginKnownImport else null,
                    onRequestFit = {
                        weightsMessage = null
                        showFitScope = true
                    },
                    onRequestSbdFit = ::fitSbd,
                    onImportWeights = {
                        weightDraft = ""
                        weightsMessage = null
                        showWeightsImport = true
                    },
                    onExportWeights = {
                        actions.weights?.exportWeights(weightProfile) { text ->
                            weightsMessage = text
                        }
                    },
                    onClearWeights = {
                        actions.weights?.clearWeights(weightProfile)
                        weightsMessage = "Back to the published weights."
                    },
                    onProfileChangeWeightProfile = { weightProfile = it },
                )
            }
        }
    }

    knownPreview?.let { known ->
        AlertDialog(
            onDismissRequest = { if (!knownBusy) knownPreview = null },
            title = { Text("Mark characters as known?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "This file marks ${known.count} " +
                            (if (known.count == 1) "character" else "characters") +
                            " as known.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                    )
                    if (known.missing > 0) {
                        Text(
                            "${known.missing} more were not in this course and will be skipped.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    if (known.skippedLines > 0) {
                        Text(
                            "Skipped ${known.skippedLines} " +
                                (if (known.skippedLines == 1) "line" else "lines") +
                                " that looked like prose, not a list.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    Text(
                        "They will come back across 10–45 days, not all on one day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Text(
                        known.sample.joinToString(" "),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                    )
                    if (known.count > known.sample.size) {
                        Text(
                            "and ${known.count - known.sample.size} more",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !knownBusy,
                    onClick = { markKnown(known) },
                ) {
                    Text(if (knownBusy) "Marking…" else "Mark as known")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !knownBusy,
                    onClick = { knownPreview = null },
                ) { Text("Cancel") }
            },
        )
    }

    if (confirmMature) {
        AlertDialog(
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
                TextButton(
                    onClick = {
                        confirmMature = false
                        change(settings.copy(includeMatureContent = true))
                    },
                ) { Text("Show them") }
            },
            dismissButton = {
                TextButton(onClick = { confirmMature = false }) { Text("Keep hidden") }
            },
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all progress?") },
            text = {
                Text(
                    "Every card, review, and word practice entry is deleted for all four " +
                        "scripts. Notes, study lists, and settings are kept. This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onStartOver()
                        message = "All progress reset."
                    },
                ) { Text("Reset everything", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Keep my progress") }
            },
        )
    }

    if (showFitScope) {
        AlertDialog(
            onDismissRequest = { showFitScope = false },
            title = { Text("Fit $weightProfile weights?") },
            text = {
                Text(
                    "Use the most recent ${FsrsOptimizer.MAX_REVIEWS} reviews for a faster fit, " +
                        "or all reviews. Complete card histories are kept either way.",
                )
            },
            confirmButton = {
                Row {
                    TextButton(
                        onClick = {
                            showFitScope = false
                            fitWeights(weightProfile, false)
                        },
                    ) { Text("Recent ${FsrsOptimizer.MAX_REVIEWS}") }
                    TextButton(
                        onClick = {
                            showFitScope = false
                            fitWeights(weightProfile, true)
                        },
                    ) { Text("All reviews") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showFitScope = false }) { Text("Cancel") }
            },
        )
    }

    if (showWeightsImport) {
        val profileLabel = weightProfileLabel(weightProfile)
        AlertDialog(
            onDismissRequest = { showWeightsImport = false },
            title = { Text("Import $profileLabel weights") },
            text = {
                Column {
                    Text(
                        "Paste the 34 numbers from the official optimizer. A JSON array, " +
                            "a JSON weights object, or a comma-separated list all work.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = weightDraft,
                        onValueChange = { weightDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 8,
                        placeholder = { Text("[0.1104, 2.2395, ...]") },
                        shape = RoundedCornerShape(12.dp),
                    )
                    weightsMessage?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        runCatching { FsrsWeights.parse(weightDraft) }
                            .onSuccess { weights ->
                                actions.weights?.saveWeights(weightProfile, weights, "Pasted weights")
                                weightsMessage = "Custom weights saved. New reviews use them."
                                showWeightsImport = false
                                weightDraft = ""
                            }
                            .onFailure {
                                weightsMessage = it.message ?: "That does not look like 34 FSRS-7 weights."
                            }
                    },
                    enabled = weightDraft.isNotBlank(),
                ) { Text("Use weights") }
            },
            dismissButton = {
                TextButton(onClick = { showWeightsImport = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SendReportRow(onClick: () -> Unit) {
    CappedFontScale(HEADING_TEXT_MAX_SCALE) {
        SoftCard(
            Modifier.fillMaxWidth(),
            color = Sky.copy(alpha = 0.12f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .semantics { contentDescription = "Open report composer" }
                    .clickable(onClick = onClick)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Sky.copy(alpha = 0.9f),
                ) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = AccentInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Send a report",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                    )
                    Text(
                        "A bug, a content correction, or an idea. Preview it before you send.",
                        style = MaterialTheme.typography.bodySmall.wordBoundaryWrap(),
                        color = InkSoft,
                    )
                }
                Icon(
                    Icons.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = InkSoft,
                )
            }
        }
    }
}

@Composable
private fun SettingsHome(
    query: String,
    onQueryChange: (String) -> Unit,
    onOpen: (String) -> Unit,
    onOpenReport: (() -> Unit)? = null,
) {
    val needle = query.trim()
    val matches = SettingsSection.entries.filter { entry ->
        needle.isEmpty() ||
            entry.label.contains(needle, ignoreCase = true) ||
            entry.subtitle.contains(needle, ignoreCase = true) ||
            entry.keywords.contains(needle, ignoreCase = true)
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CappedFontScale(FIELD_TEXT_MAX_SCALE) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .fieldName("Search settings"),
                singleLine = true,
                placeholder = { Text("Search settings") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = InkSoft)
                },
                shape = RoundedCornerShape(18.dp),
            )
        }
        if (onOpenReport != null && needle.isEmpty()) {
            SendReportRow(onClick = onOpenReport)
        }
        if (matches.isEmpty()) {
            Text(
                "No settings match.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }
        SettingsGroup.entries.forEach { group ->
            val rows = matches.filter { it.group == group }
            if (rows.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        group.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSoft,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                    )
                    SoftCard(Modifier.fillMaxWidth()) {
                        Column {
                            rows.forEachIndexed { index, entry ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 60.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                    )
                                }
                                SettingsSectionRow(entry = entry, onClick = { onOpen(entry.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionRow(
    entry: SettingsSection,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accentFor(entry).copy(alpha = 0.9f),
        ) {
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    iconFor(entry),
                    contentDescription = null,
                    tint = AccentInk,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.label, style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Icon(
            Icons.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = InkSoft,
        )
    }
}

@Composable
private fun SectionContent(
    section: SettingsSection,
    settings: AppSettings,
    profile: UserProfile,
    versionLabel: String,
    actions: SettingsActions,
    weightProfile: String,
    weightsBusy: Boolean,
    weightsMessage: String?,
    sbdBusy: Boolean,
    sbdMessage: String?,
    message: String?,
    onMessage: (String) -> Unit,
    onSettingsChange: (AppSettings) -> Unit,
    onProfileChange: (UserProfile) -> Unit,
    onTogglePractice: (String, Boolean) -> Unit,
    onOpenStudyLists: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAcknowledgements: (() -> Unit)?,
    onBackupScope: (SettingsBackupScope) -> Unit,
    backupScope: SettingsBackupScope,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onRequestStartOver: () -> Unit,
    onMatureRequest: () -> Unit,
    onStartTour: (() -> Unit)?,
    onTestSound: (() -> Unit)?,
    onOpenWorksheet: (() -> Unit)?,
    onExportCsv: ((report: (String) -> Unit) -> Unit)?,
    onImportKnownList: (() -> Unit)?,
    onRequestFit: () -> Unit,
    onRequestSbdFit: () -> Unit,
    onImportWeights: () -> Unit,
    onExportWeights: () -> Unit,
    onClearWeights: () -> Unit,
    onProfileChangeWeightProfile: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Data renders the status inside its own card; showing the same
        // sentence as a page banner duplicated the backup confirmation.
        if (section != SettingsSection.DATA) {
            message?.let { MessageLine(it) }
        }
        when (section) {
            SettingsSection.PROFILE -> ProfileSection(profile, onProfileChange)
            SettingsSection.COURSE -> CourseSection(settings, onSettingsChange)
            SettingsSection.PRACTICE -> PracticeSection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                onTogglePractice = onTogglePractice,
                onOpenMnemonicPalace = actions.onOpenMnemonicPalace,
            )
            SettingsSection.STUDY -> StudySection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                onOpenStudyLists = onOpenStudyLists,
                onMatureRequest = onMatureRequest,
                actions = actions,
                supportsSharedGlyphs = actions.supportsSharedGlyphs,
            )
            SettingsSection.REMINDERS -> RemindersSection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                notificationsBlocked = actions.notificationsBlocked,
                onTestNotification = actions.onTestNotification,
            )
            SettingsSection.SCHEDULE -> ScheduleSection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                host = actions.weights,
                weightProfile = weightProfile,
                onWeightProfileChange = onProfileChangeWeightProfile,
                busy = weightsBusy,
                message = weightsMessage,
                onFit = onRequestFit,
                onImport = onImportWeights,
                onExport = onExportWeights,
                onClear = onClearWeights,
                sbdBusy = sbdBusy,
                sbdMessage = sbdMessage,
                onFitSbd = onRequestSbdFit,
            )
            SettingsSection.WRITING -> WritingSection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                supportsPressure = actions.supportsPressure,
                supportsApplePencil = actions.supportsApplePencil,
                inkModel = actions.inkModel,
            )
            SettingsSection.DISPLAY -> DisplaySection(
                settings = settings,
                onSettingsChange = onSettingsChange,
                onTestSound = onTestSound,
            )
            SettingsSection.DATA -> DataSection(
                backupScope = backupScope,
                lastBackupAtMs = settings.lastBackupAtMs,
                onBackupScope = onBackupScope,
                message = message,
                onMessage = onMessage,
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup,
                onOpenWorksheet = onOpenWorksheet,
                onExportCsv = onExportCsv,
                onImportKnownList = onImportKnownList,
                onRequestStartOver = onRequestStartOver,
            )
            SettingsSection.HELP -> HelpSection(
                onStartTour = onStartTour,
                onOpenStudyLists = onOpenStudyLists,
                onOpenSupport = onOpenSupport,
                onOpenReport = actions.onOpenReport,
            )
            SettingsSection.ABOUT -> AboutSection(
                versionLabel = versionLabel,
                onOpenPrivacy = onOpenPrivacy,
                onOpenTerms = onOpenTerms,
                onOpenSupport = onOpenSupport,
                onOpenAcknowledgements = onOpenAcknowledgements,
            )
        }
    }
}

@Composable
private fun ProfileSection(
    profile: UserProfile,
    onProfileChange: (UserProfile) -> Unit,
) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            Text("Your pet", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "Mò keeps you company. Pick a look; it shows on Home.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(10.dp))
            PetPicker(
                selectedId = profile.petId,
                onSelect = { id -> onProfileChange(profile.copy(petId = id)) },
            )
        }
    }
}

@Composable
private fun CourseSection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Course", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "Each script keeps its own schedule, notes, and study lists.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(2.dp))
            StudyMode.entries.forEach { mode ->
                val selected = settings.studyMode == mode
                Surface(
                    onClick = { onSettingsChange(settings.copy(studyMode = mode)) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Sky.copy(alpha = 0.22f) else PaperWarm,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) Sky else InkSoft.copy(alpha = 0.12f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(mode.label, style = MaterialTheme.typography.titleSmall, color = InkDark)
                            Text(
                                courseDetail(mode),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft,
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Selected course",
                                tint = Mint,
                            )
                        } else {
                            Spacer(Modifier.width(24.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            CoursePrimer(
                mode = settings.studyMode,
                title = "What this course uses",
            )
        }
    }
}

@Composable
private fun PracticeSection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onTogglePractice: (String, Boolean) -> Unit,
    onOpenMnemonicPalace: (() -> Unit)? = null,
) {
    SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.12f)) {
        Column {
            CardTitle(
                icon = Icons.Rounded.School,
                title = "Practice modes",
                subtitle = "Drawing is the default. Add pronunciation or meaning checks, " +
                    "or switch drawing off for recognition-only reviews.",
            )
            PracticeModeRow(
                title = "Writing",
                detail = if (settings.writingPractice) {
                    "Draw the character from memory."
                } else {
                    "Drawing is off. Reviews ask only the checks you enabled."
                },
                checked = settings.writingPractice,
                accent = Mint,
                onCheckedChange = { onTogglePractice("writing", it) },
            )
            Spacer(Modifier.height(8.dp))
            PracticeModeRow(
                title = "Pronunciation",
                detail = "Some reviews show the character and ask for its reading.",
                checked = settings.pronunciationPractice,
                accent = Sky,
                onCheckedChange = { onTogglePractice("pronunciation", it) },
            )
            Spacer(Modifier.height(8.dp))
            PracticeModeRow(
                title = "Meaning",
                detail = "Some reviews ask what the character means, with a real word for context.",
                checked = settings.meaningPractice,
                accent = Peach,
                onCheckedChange = { onTogglePractice("meaning", it) },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    !settings.writingPractice -> {
                        val checks = buildList {
                            if (settings.pronunciationPractice) add("pronunciation")
                            if (settings.meaningPractice) add("meaning")
                        }.joinToString(" and ")
                        "Drawing is off. Reviews ask only for $checks."
                    }
                    settings.pronunciationPractice || settings.meaningPractice ->
                        "Reviews mix writing with the checks you enabled, so writing stays the core."
                    else -> "Every review asks only for the drawing. Turn on a check to switch drawing off."
                },
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(
        Modifier
            .fillMaxWidth()
            .tourAnchor("help.modes"),
        color = ButterTint(0.18f),
    ) {
        Column {
            CardTitle(
                icon = Icons.Rounded.RecordVoiceOver,
                title = "Reveal review",
                subtitle = "Show the answer, then grade. Skip the canvas or choices if that suits you.",
            )
            ToggleRow(
                title = "Writing: tap to reveal",
                detail = if (settings.writingPractice) {
                    "Show the character, then grade. No canvas."
                } else {
                    "Turn Writing practice on to use this."
                },
                checked = settings.revealWriting,
                enabled = settings.writingPractice,
                onCheckedChange = {
                    onSettingsChange(settings.copy(revealWriting = it))
                },
            )
            ToggleRow(
                title = "Pronunciation: tap to reveal",
                detail = if (settings.pronunciationPractice) {
                    "Show the reading, then grade. No typing."
                } else {
                    "Turn Pronunciation on to use this."
                },
                checked = settings.revealPronunciation,
                enabled = settings.pronunciationPractice,
                onCheckedChange = {
                    onSettingsChange(settings.copy(revealPronunciation = it))
                },
            )
            ToggleRow(
                title = "Meaning: tap to reveal",
                detail = if (settings.meaningPractice) {
                    "Show the meaning and an example word, then grade."
                } else {
                    "Turn Meaning on to use this."
                },
                checked = settings.revealMeaning,
                enabled = settings.meaningPractice,
                onCheckedChange = {
                    onSettingsChange(settings.copy(revealMeaning = it))
                },
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = ButterTint(0.14f)) {
        Column {
            CardTitle(
                icon = Icons.Rounded.RecordVoiceOver,
                title = "Grade with a reason",
                subtitle = "After Again or Hard, one optional row of chips records why. " +
                    "It never changes the schedule.",
            )
            ToggleRow(
                title = "Show reason chips",
                detail = "Stroke order, direction, a missing stroke, spacing, or the meaning.",
                checked = settings.reviewReasonsEnabled,
                onCheckedChange = {
                    onSettingsChange(settings.copy(reviewReasonsEnabled = it))
                },
            )
            ToggleRow(
                title = "Mnemonic palace",
                detail = "Adds a small book button to lessons. The palace is always in Study tools.",
                checked = settings.memoryHooksEnabled,
                onCheckedChange = {
                    onSettingsChange(settings.copy(memoryHooksEnabled = it))
                },
            )
            onOpenMnemonicPalace?.let { open ->
                Surface(
                    onClick = open,
                    shape = RoundedCornerShape(14.dp),
                    color = PaperWarm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .semantics {
                            contentDescription = "Open the mnemonic palace"
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = InkDark,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Open the palace",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkDark,
                            )
                            Text(
                                "Your reusable people, places, actions, and parts.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft,
                            )
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = InkSoft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudySection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onOpenStudyLists: () -> Unit,
    onMatureRequest: () -> Unit,
    actions: SettingsActions,
    supportsSharedGlyphs: Boolean,
) {
    SoftCard(Modifier.fillMaxWidth(), color = ButterTint(0.22f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Study lists", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Text(
                    "Named shelves of characters for a chapter, a trip, or a stubborn group.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            TextButton(onClick = onOpenStudyLists) {
                Text("Open")
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.10f)) {
        Column {
            CardTitle(
                icon = Icons.Rounded.School,
                title = "New characters per day",
                subtitle = "0 pauses new characters; reviews continue. Most learners start at 5.",
            )
            StepperRow(
                value = "${settings.dailyNewGoal}",
                decrementEnabled = settings.dailyNewGoal > AppSettings.MIN_DAILY_GOAL,
                incrementEnabled = settings.dailyNewGoal < AppSettings.MAX_DAILY_GOAL,
                onDecrement = {
                    onSettingsChange(settings.withDailyNewGoal(settings.dailyNewGoal - 1))
                },
                onIncrement = {
                    onSettingsChange(settings.withDailyNewGoal(settings.dailyNewGoal + 1))
                },
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Text("Day starts at", style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(
                "A late-night review stays in the day you started.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Slider(
                value = settings.dayStartHour.toFloat(),
                onValueChange = { onSettingsChange(settings.withDayStartHour(it.toInt())) },
                valueRange = DayBoundary.MIN_HOUR.toFloat()..DayBoundary.MAX_HOUR.toFloat(),
                steps = DayBoundary.MAX_HOUR - DayBoundary.MIN_HOUR - 1,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                dayStartLabel(settings.dayStartHour),
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = Lilac.copy(alpha = 0.10f)) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Face,
                title = "Vacation mode",
                subtitle = "Pause new cards and reviews while you are away.",
            )
            ToggleRow(
                title = "Pause reviews and new cards",
                detail = "When you turn it off, due dates shift by the time away and the " +
                    "next week uses shorter sessions.",
                checked = Vacation.isActive(settings.vacationStartedAtMs),
                onCheckedChange = { enabled ->
                    val now = Clock.System.now().toEpochMilliseconds()
                    if (enabled) {
                        onSettingsChange(
                            settings.copy(vacationStartedAtMs = now),
                        )
                    } else {
                        val startedAt = settings.vacationStartedAtMs
                        val elapsed = Vacation.elapsedMs(startedAt, now)
                        onSettingsChange(
                            settings.copy(
                                vacationStartedAtMs = 0L,
                                easeBackUntilMs = EaseBack.until(now),
                            ),
                        )
                        actions.onVacationEnded?.invoke(elapsed)
                    }
                },
            )
            if (Vacation.isActive(settings.vacationStartedAtMs)) {
                Text(
                    "Paused since ${formatEpochDate(settings.vacationStartedAtMs)}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            if (EaseBack.isActive(
                    settings.easeBackUntilMs,
                    Clock.System.now().toEpochMilliseconds(),
                )
            ) {
                Text(
                    "Ease-back is on: shorter sessions until " +
                        "${formatEpochDate(settings.easeBackUntilMs)}.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Tune,
                title = "Lesson and review order",
                subtitle = "Curriculum finishes each level before the next one. " +
                    "The review order decides how due cards are mixed.",
            )
            Text("Lesson order", style = MaterialTheme.typography.titleSmall, color = InkDark)
            ChipRow {
                CharacterOrder.entries.forEach { order ->
                    FilterChip(
                        selected = settings.characterOrder == order,
                        onClick = { onSettingsChange(settings.copy(characterOrder = order)) },
                        label = { Text(order.label) },
                        shape = CircleShape,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Review order", style = MaterialTheme.typography.titleSmall, color = InkDark)
            ChipRow {
                ReviewOrder.entries.forEach { order ->
                    FilterChip(
                        selected = settings.reviewOrder == order,
                        onClick = { onSettingsChange(settings.copy(reviewOrder = order)) },
                        label = { Text(order.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                settings.reviewOrder.description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            Text("Session order", style = MaterialTheme.typography.titleSmall, color = InkDark)
            ChipRow {
                SessionOrder.entries.forEach { order ->
                    FilterChip(
                        selected = settings.sessionOrder == order,
                        onClick = { onSettingsChange(settings.copy(sessionOrder = order)) },
                        label = { Text(order.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                settings.sessionOrder.description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            if (settings.sessionOrder == SessionOrder.MIXED) {
                Spacer(Modifier.height(8.dp))
                Text("Reviews before a lesson", style = MaterialTheme.typography.titleSmall, color = InkDark)
                StepperRow(
                    value = "${settings.mixInterval}",
                    decrementEnabled = settings.mixInterval > 1,
                    incrementEnabled = settings.mixInterval < 10,
                    onDecrement = {
                        onSettingsChange(settings.copy(mixInterval = (settings.mixInterval - 1).coerceIn(1, 10)))
                    },
                    onIncrement = {
                        onSettingsChange(settings.copy(mixInterval = (settings.mixInterval + 1).coerceIn(1, 10)))
                    },
                )
                Text(
                    "After ${settings.mixInterval} reviews, one new character appears.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
                Spacer(Modifier.height(8.dp))
                Text("Progress bar", style = MaterialTheme.typography.titleSmall, color = InkDark)
                ChipRow {
                    SessionProgress.entries.forEach { progress ->
                        FilterChip(
                            selected = settings.sessionProgress == progress,
                            onClick = { onSettingsChange(settings.copy(sessionProgress = progress)) },
                            label = { Text(progress.label) },
                            shape = CircleShape,
                        )
                    }
                }
                Text(
                    settings.sessionProgress.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Recall cue", style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(
                "What you see before writing; the character is hidden.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            ChipRow {
                RecallCue.entries.forEach { cue ->
                    FilterChip(
                        selected = settings.recallCue == cue,
                        onClick = { onSettingsChange(settings.copy(recallCue = cue)) },
                        label = { Text(cue.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                settings.recallCue.description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Language,
                title = "Scripts and hints",
                subtitle = "Script options follow the active course.",
            )
            if (settings.studyMode == StudyMode.JAPANESE) {
                ToggleRow(
                    title = "Hiragana",
                    detail = "ひらがな",
                    checked = settings.includeHiragana,
                    onCheckedChange = { onSettingsChange(settings.copy(includeHiragana = it)) },
                )
                ToggleRow(
                    title = "Katakana",
                    detail = "カタカナ",
                    checked = settings.includeKatakana,
                    onCheckedChange = { onSettingsChange(settings.copy(includeKatakana = it)) },
                )
                Text(
                    "Kana are their own syllabaries. Turn both off to focus on kanji.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            if (settings.studyMode == StudyMode.KOREAN) {
                ToggleRow(
                    title = "Hangul",
                    detail = "한글",
                    checked = settings.includeHangul,
                    onCheckedChange = { onSettingsChange(settings.copy(includeHangul = it)) },
                )
                ToggleRow(
                    title = "Romanize Hangul",
                    detail = "Show san next to 산.",
                    checked = settings.showHangulRomanization,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(showHangulRomanization = it))
                    },
                )
                Text(
                    "Hanja stay in the queue. Turn off Hangul to focus on characters.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            Text("Story hints", style = MaterialTheme.typography.titleSmall, color = InkDark)
            ChipRow {
                MnemonicMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.mnemonicMode == mode,
                        onClick = { onSettingsChange(settings.copy(mnemonicMode = mode)) },
                        label = { Text(mode.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                settings.mnemonicMode.description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Tune,
                title = "Review display",
                subtitle = "Small desk choices that change how a session looks.",
            )
            ToggleRow(
                title = "Show counters while studying",
                detail = "Keep the review and new counts visible.",
                checked = settings.showCounters,
                onCheckedChange = { onSettingsChange(settings.copy(showCounters = it)) },
            )
            ToggleRow(
                title = "Intervals on grade buttons",
                detail = "Show the next review gap on each grade.",
                checked = settings.showGradeIntervals,
                onCheckedChange = { onSettingsChange(settings.copy(showGradeIntervals = it)) },
            )
            ToggleRow(
                title = "Only Again and Good",
                detail = "Hide Hard and Easy. Again and Good still schedule normally.",
                checked = settings.onlyAgainAndGood,
                onCheckedChange = { onSettingsChange(settings.copy(onlyAgainAndGood = it)) },
            )
            ToggleRow(
                title = "Reduce motion",
                detail = "Keeps feedback. Removes bobbing, confetti, and long transitions.",
                checked = settings.reduceMotion,
                onCheckedChange = { onSettingsChange(settings.copy(reduceMotion = it)) },
            )
            if (supportsSharedGlyphs) {
                ToggleRow(
                    title = "Share progress for identical characters",
                    detail = "Share one writing memory across Simplified, Traditional, and Japanese.",
                    checked = settings.shareIdenticalGlyphs,
                    onCheckedChange = {
                        onSettingsChange(settings.copy(shareIdenticalGlyphs = it))
                    },
                )
            }
            ToggleRow(
                title = "Mature words",
                detail = "Explicit dictionary examples. Off by default.",
                checked = settings.includeMatureContent,
                onCheckedChange = { enabled ->
                    if (enabled && !settings.includeMatureContent) {
                        onMatureRequest()
                    } else {
                        onSettingsChange(settings.copy(includeMatureContent = enabled))
                    }
                },
            )
        }
    }
}

@Composable
private fun RemindersSection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    notificationsBlocked: Boolean = false,
    onTestNotification: ((onResult: (String) -> Unit) -> Unit)? = null,
) {
    var testMessage by remember { mutableStateOf<String?>(null) }
    var sendingTest by remember { mutableStateOf(false) }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.NotificationsNone,
                title = "Study reminders",
                subtitle = "A quiet local notification when reviews or a new lesson are waiting. " +
                    "No reminder is sent to a server.",
            )
            ToggleRow(
                title = "Daily reminder",
                detail = if (settings.remindersEnabled) {
                    "On at ${twoDigits(settings.reminderHour)}:${twoDigits(settings.reminderMinute)} " +
                        reminderDaysLabel(settings.reminderDays) + "."
                } else {
                    "Off. Nothing is scheduled."
                },
                checked = settings.remindersEnabled,
                onCheckedChange = { enabled ->
                    onSettingsChange(
                        settings.copy(
                            remindersEnabled = enabled,
                            reminderDays = if (enabled && settings.reminderDays.isEmpty()) {
                                setOf(1, 2, 3, 4, 5, 6, 7)
                            } else {
                                settings.reminderDays
                            },
                        ),
                    )
                },
            )
            if (settings.remindersEnabled) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Text("Time", style = MaterialTheme.typography.titleSmall, color = InkDark)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TimeStepper(
                        label = "hour",
                        value = twoDigits(settings.reminderHour),
                        onDecrement = {
                            val hour = (settings.reminderHour + 23) % 24
                            onSettingsChange(settings.copy(reminderHour = hour))
                        },
                        onIncrement = {
                            val hour = (settings.reminderHour + 1) % 24
                            onSettingsChange(settings.copy(reminderHour = hour))
                        },
                    )
                    Text(
                        " : ",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                    )
                    TimeStepper(
                        label = "minute",
                        value = twoDigits(settings.reminderMinute),
                        onDecrement = {
                            val minute = ((settings.reminderMinute / 5 - 1 + 12) % 12) * 5
                            onSettingsChange(settings.copy(reminderMinute = minute))
                        },
                        onIncrement = {
                            val minute = ((settings.reminderMinute / 5 + 1) % 12) * 5
                            onSettingsChange(settings.copy(reminderMinute = minute))
                        },
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Days", style = MaterialTheme.typography.titleSmall, color = InkDark)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    reminderDays.forEach { (day, label) ->
                        FilterChip(
                            selected = day in settings.reminderDays,
                            onClick = {
                                val days = if (day in settings.reminderDays) {
                                    settings.reminderDays - day
                                } else {
                                    settings.reminderDays + day
                                }
                                onSettingsChange(
                                    settings.copy(
                                        reminderDays = days,
                                        remindersEnabled = days.isNotEmpty(),
                                    ),
                                )
                            },
                            label = { Text(label) },
                            shape = CircleShape,
                        )
                    }
                }
                if (settings.reminderDays.isEmpty()) {
                    Text(
                        "Choose at least one day. Reminders stay off while no day is selected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "The system asks for notification permission only when you turn this on. " +
                    "You can change the sound in the system Settings app.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            if (notificationsBlocked) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Notifications are off for Bihua. Turn them on in the system Settings app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (onTestNotification != null) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        if (sendingTest) return@TextButton
                        sendingTest = true
                        testMessage = null
                        onTestNotification { message ->
                            sendingTest = false
                            testMessage = message
                        }
                    },
                    enabled = !sendingTest,
                ) {
                    Text(if (sendingTest) "Sending…" else "Send a test notification")
                }
                testMessage?.let { message ->
                    Text(
                        message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (message.startsWith("Test notification scheduled")) {
                            Mint
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleSection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    host: SettingsWeightHost?,
    weightProfile: String,
    onWeightProfileChange: (String) -> Unit,
    busy: Boolean,
    message: String?,
    onFit: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onClear: () -> Unit,
    sbdBusy: Boolean,
    sbdMessage: String?,
    onFitSbd: () -> Unit,
) {
    SoftCard(Modifier.fillMaxWidth(), color = Mint.copy(alpha = 0.10f)) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Tune,
                title = "Memory model",
                subtitle = "How Bihua decides when a character comes back.",
            )
            ChipRow {
                MemoryModel.entries.forEach { model ->
                    FilterChip(
                        selected = settings.memoryModel == model,
                        onClick = { onSettingsChange(settings.copy(memoryModel = model)) },
                        label = { Text(model.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                when (settings.memoryModel) {
                    MemoryModel.FSRS7 ->
                        "FSRS-7 is the proven default: 34 weights fitted per script, with " +
                            "precise intervals."
                    MemoryModel.SBD ->
                        "SBD is a simpler model: 7 weights fitted to your whole history. " +
                            "Published defaults work before your first fit."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Text(
                "Each model keeps its own state on every card, so switching never resets progress.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = ButterTint(0.14f)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CardTitle(
                    icon = Icons.Rounded.Tune,
                    title = "Target recall",
                    subtitle = "How likely you want to remember a character at its next review.",
                    modifier = Modifier.weight(1f),
                )
                Pill("90% recommended", Mint.copy(alpha = 0.45f))
            }
            Slider(
                value = settings.desiredRetention,
                onValueChange = {
                    onSettingsChange(
                        settings.copy(
                            desiredRetention = (it * 100f).roundToInt() / 100f,
                        ),
                    )
                },
                valueRange = 0.70f..0.97f,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "${(settings.desiredRetention * 100f).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
            )
            Text(
                when {
                    settings.desiredRetention < 0.84f ->
                        "Fewer reviews and longer gaps, but more forgetting."
                    settings.desiredRetention > 0.93f ->
                        "Stronger recall with clearly more reviews."
                    else -> "The recommended balance for daily study."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
    if (host == null) return
    if (settings.memoryModel == MemoryModel.SBD) {
        SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.10f)) {
            Column {
                CardTitle(
                    icon = Icons.Rounded.Tune,
                    title = "SBD weights",
                    subtitle = "Seven values. Published defaults are a strong start.",
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(
                        if (settings.hasCustomSbdWeights()) "Custom" else "Defaults",
                        if (settings.hasCustomSbdWeights()) Mint.copy(alpha = 0.4f) else PaperWarm,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${host.totalReviewCount()} reviews",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                Spacer(Modifier.height(10.dp))
                val count = host.totalReviewCount()
                Button(
                    onClick = onFitSbd,
                    enabled = !sbdBusy && count >= SbdOptimizer.MIN_REVIEWS,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    if (sbdBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        when {
                            sbdBusy -> "Fitting…"
                            count < SbdOptimizer.MIN_REVIEWS -> "Need ${SbdOptimizer.MIN_REVIEWS} reviews"
                            else -> "Fit to my reviews"
                        },
                    )
                }
                if (sbdBusy) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                sbdMessage?.let {
                    Spacer(Modifier.height(6.dp))
                    MessageLine(it)
                }
            }
        }
    } else {
        SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.10f)) {
            Column {
                CardTitle(
                    icon = Icons.Rounded.Tune,
                    title = "FSRS-7 weights",
                    subtitle = "Defaults work well. A personal fit can improve the dates.",
                )
                Text("Profile", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                ChipRow {
                    weightProfiles.forEach { (key, label) ->
                        val enabled = key == AppSettings.SHARED_WEIGHTS || !settings.shareIdenticalGlyphs
                        FilterChip(
                            selected = weightProfile == key,
                            onClick = { onWeightProfileChange(key) },
                            enabled = enabled,
                            label = { Text(label) },
                            shape = CircleShape,
                        )
                    }
                }
                if (settings.shareIdenticalGlyphs) {
                    Text(
                        "Sharing is on, so all scripts use the shared profile.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val selectedWeights = settings.fsrsParameters(weightProfile)
                    Pill(
                        if (selectedWeights != null) "Custom" else "Defaults",
                        if (selectedWeights != null) Mint.copy(alpha = 0.4f) else PaperWarm,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${host.reviewCount(weightProfile)} reviews",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                Spacer(Modifier.height(10.dp))
                val count = host.reviewCount(weightProfile)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onFit,
                        enabled = !busy && count >= FsrsOptimizer.MIN_REVIEWS,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            when {
                                busy -> "Fitting…"
                                count < FsrsOptimizer.MIN_REVIEWS -> "Need ${FsrsOptimizer.MIN_REVIEWS} reviews"
                                else -> "Fit weights"
                            },
                        )
                    }
                    OutlinedButton(
                        onClick = onImport,
                        enabled = !busy,
                        shape = CircleShape,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text("Import") }
                }
                if (busy) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onExport, enabled = !busy) { Text("Export") }
                    if (settings.fsrsParameters(weightProfile) != null) {
                        TextButton(onClick = onClear, enabled = !busy) { Text("Use defaults") }
                    }
                }
                message?.let { MessageLine(it) }
            }
        }
    }
}

@Composable
private fun WritingSection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    supportsPressure: Boolean,
    supportsApplePencil: Boolean,
    inkModel: SettingsInkModelHost?,
) {
    if (inkModel != null) {
        val status = inkModel.status(settings.studyMode)
        var preparing by remember { mutableStateOf(false) }
        var resultMessage by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        Column(Modifier.fillMaxWidth()) {
            InkModelStatusCard(
                status = status,
                onAction = {
                    if (!preparing) {
                        preparing = true
                        resultMessage = null
                        scope.launch {
                            val ready = runCatching { inkModel.prepare(settings.studyMode) }
                                .getOrDefault(false)
                            preparing = false
                            resultMessage = when {
                                ready -> "${settings.studyMode.label} handwriting is ready."
                                status.offline ->
                                    "Still offline. Retry when a connection is available."
                                else ->
                                    "The model did not arrive. Check your connection and retry."
                            }
                        }
                    }
                },
                actionInFlight = preparing,
            )
            resultMessage?.let { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Brush,
                title = "Brush",
                subtitle = "Pen, pencil, brush, and marker presets. Each tool keeps its own feel.",
            )
            ChipRow {
                DrawingTool.entries.forEach { tool ->
                    FilterChip(
                        selected = settings.brush.tool == tool,
                        onClick = { onSettingsChange(settings.withTool(tool)) },
                        label = { Text(tool.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                if (supportsPressure) {
                    "A stylus reports pressure, so these settings change the line while you draw."
                } else {
                    "A finger or Apple Pencil both draw. Pressure is uniform on iOS; " +
                        "width, speed thinning, and end taper still apply."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            if (supportsApplePencil) {
                ToggleRow(
                    title = "Allow finger drawing",
                    detail = if (settings.allowFingerDrawing) {
                        "Finger and Apple Pencil both draw. Keep it on for quick notes."
                    } else {
                        "Apple Pencil only. Finger touches do not draw."
                    },
                    checked = settings.allowFingerDrawing,
                    onCheckedChange = { onSettingsChange(settings.copy(allowFingerDrawing = it)) },
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    Text(
                        "Draw with a finger",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                    )
                    Text(
                        "Always on. iPhone does not support Apple Pencil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
            }
            BrushSlider(
                title = "Thinnest line",
                value = settings.brush.minWidthDp,
                range = 0.3f..6f,
                suffix = "dp",
                onChange = { value ->
                    onSettingsChange(
                        settings.withBrush(
                            settings.brush.copy(
                                minWidthDp = value.coerceAtMost(settings.brush.maxWidthDp - 0.2f),
                            ),
                        ),
                    )
                },
            )
            BrushSlider(
                title = "Thickest line",
                value = settings.brush.maxWidthDp,
                range = 1f..14f,
                suffix = "dp",
                onChange = { value ->
                    onSettingsChange(
                        settings.withBrush(
                            settings.brush.copy(
                                maxWidthDp = value.coerceAtLeast(settings.brush.minWidthDp + 0.2f),
                            ),
                        ),
                    )
                },
            )
            if (supportsPressure) {
                BrushSlider(
                    title = "Pressure curve",
                    value = settings.brush.pressureCurve,
                    range = 0.2f..1.6f,
                    suffix = "×",
                    onChange = { value ->
                        onSettingsChange(settings.withBrush(settings.brush.copy(pressureCurve = value)))
                    },
                )
            }
            BrushSlider(
                title = "Speed thinning",
                value = settings.brush.speedThinning,
                range = 0f..0.5f,
                suffix = "×",
                onChange = { value ->
                    onSettingsChange(settings.withBrush(settings.brush.copy(speedThinning = value)))
                },
            )
            BrushSlider(
                title = "End taper",
                value = settings.brush.taper,
                range = 0f..0.3f,
                suffix = "×",
                onChange = { value ->
                    onSettingsChange(settings.withBrush(settings.brush.copy(taper = value)))
                },
            )
            Text(
                "Saved for ${settings.brush.tool.label}.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            TextButton(
                onClick = {
                    onSettingsChange(
                        settings.withBrush(BrushConfig.preset(settings.drawingTool)),
                    )
                },
            ) { Text("Reset this preset") }
            Spacer(Modifier.height(8.dp))
            Text("Writing size", style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(
                "A smaller square keeps the motion in your wrist.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            ChipRow {
                WritingSize.entries.forEach { size ->
                    FilterChip(
                        selected = settings.writingSize == size,
                        onClick = { onSettingsChange(settings.copy(writingSize = size)) },
                        label = { Text(size.label) },
                        shape = CircleShape,
                    )
                }
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Tune,
                title = "Guides and grid",
                subtitle = "How much of the reference appears while tracing.",
            )
            ChipRow {
                GuideMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.guideMode == mode,
                        onClick = { onSettingsChange(settings.copy(guideMode = mode)) },
                        label = { Text(mode.label) },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                settings.guideMode.description,
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
            ToggleRow(
                title = "Guide during recall",
                detail = "Keep the guide visible when writing from memory.",
                checked = settings.guideInRecall,
                onCheckedChange = { onSettingsChange(settings.copy(guideInRecall = it)) },
            )
            Spacer(Modifier.height(6.dp))
            Text("Guide lines", style = MaterialTheme.typography.titleSmall, color = InkDark)
            ChipRow {
                GridStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.gridStyle == style,
                        onClick = { onSettingsChange(settings.copy(gridStyle = style)) },
                        label = { Text(style.label) },
                        shape = CircleShape,
                    )
                }
            }
            ToggleRow(
                title = "Stroke numbers",
                detail = "Show the order and starting point of each guide stroke.",
                checked = settings.showStrokeNumbers,
                onCheckedChange = { onSettingsChange(settings.copy(showStrokeNumbers = it)) },
            )
            Text(
                "Stroke order follows the same published guide data as the rest of the app. " +
                    "The handwriting check is read on-device and you choose the grade.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
}

@Composable
private fun DisplaySection(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onTestSound: (() -> Unit)?,
) {
    var showToneGuide by remember { mutableStateOf(false) }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Tune,
                title = "Writing flow orientation",
                subtitle = "Practice, lessons, word practice, and spell quest. Auto follows the device.",
            )
            ChipRow {
                OrientationLock.entries.forEach { lock ->
                    FilterChip(
                        selected = settings.orientation == lock,
                        onClick = { onSettingsChange(settings.copy(orientation = lock)) },
                        label = {
                            Text(
                                when (lock) {
                                    OrientationLock.AUTO -> "Auto"
                                    OrientationLock.LANDSCAPE -> "Landscape"
                                    OrientationLock.PORTRAIT -> "Portrait"
                                }
                            )
                        },
                        shape = CircleShape,
                    )
                }
            }
            Text(
                "The rest of the app still rotates freely. On iPad the writing flows keep multitasking.",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.Palette,
                title = "Appearance",
                subtitle = "System follows the device; Light or Dark override it.",
            )
            ChipRow {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onSettingsChange(settings.copy(themeMode = mode)) },
                        label = { Text(if (mode == ThemeMode.SYSTEM) "Auto" else mode.label) },
                        shape = CircleShape,
                    )
                }
            }
            if (settings.studyMode == StudyMode.SIMPLIFIED ||
                settings.studyMode == StudyMode.TRADITIONAL
            ) {
                Spacer(Modifier.height(10.dp))
                Text("Chinese readings", style = MaterialTheme.typography.titleSmall, color = InkDark)
                Text(
                    "Shown on Chinese cards and cues. Printed sheets always use tone marks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
                ChipRow {
                    FilterChip(
                        selected = !settings.pinyinNumbers,
                        onClick = { onSettingsChange(settings.copy(pinyinNumbers = false)) },
                        label = { Text("Tone marks") },
                        shape = CircleShape,
                    )
                    FilterChip(
                        selected = settings.pinyinNumbers,
                        onClick = { onSettingsChange(settings.copy(pinyinNumbers = true)) },
                        label = { Text("Numbers") },
                        shape = CircleShape,
                    )
                }
                Spacer(Modifier.height(8.dp))
                ToneGuideLink(onClick = { showToneGuide = true })
                if (showToneGuide) {
                    ToneGuideDialog(onDismiss = { showToneGuide = false })
                }
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Column {
            CardTitle(
                icon = Icons.Rounded.RecordVoiceOver,
                title = "Voice and sound",
                subtitle = "Everything is generated or spoken on this device.",
            )
            ToggleRow(
                title = "Read characters aloud",
                detail = "Uses the best installed voice for the script. Off hides the speaker buttons.",
                checked = settings.readAloud,
                onCheckedChange = { onSettingsChange(settings.copy(readAloud = it)) },
            )
            ToggleRow(
                title = "Sound effects",
                detail = "A short cue when you navigate, check, grade, add, or finish.",
                checked = settings.soundEffects,
                onCheckedChange = { onSettingsChange(settings.copy(soundEffects = it)) },
            )
            ToggleRow(
                title = "Mute app sounds",
                detail = "Keeps your music playing: silences cues while speaker buttons still work.",
                checked = settings.muteAppSounds,
                onCheckedChange = { onSettingsChange(settings.copy(muteAppSounds = it)) },
            )
            if (settings.soundEffects && !settings.muteAppSounds && onTestSound != null) {
                TextButton(onClick = onTestSound) { Text("Play a test sound") }
            }
        }
    }
}

@Composable
private fun DataSection(
    backupScope: SettingsBackupScope,
    lastBackupAtMs: Long,
    onBackupScope: (SettingsBackupScope) -> Unit,
    message: String?,
    onMessage: (String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenWorksheet: (() -> Unit)?,
    onExportCsv: ((report: (String) -> Unit) -> Unit)?,
    onImportKnownList: (() -> Unit)?,
    onRequestStartOver: () -> Unit,
) {
    SoftCard(Modifier.fillMaxWidth(), color = ButterTint(0.38f)) {
        Column {
            Text("Backups stay with you", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "Choose what to export. Nothing is uploaded and no account is needed.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                com.bassmd.bihua.settings.BackupNudge.summary(
                    lastBackupAtMs,
                    kotlin.time.Clock.System.now().toEpochMilliseconds(),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text("What to export", style = MaterialTheme.typography.labelMedium, color = InkSoft)
            ChipRow {
                SettingsBackupScope.entries.forEach { scope ->
                    FilterChip(
                        selected = backupScope == scope,
                        onClick = { onBackupScope(scope) },
                        label = { Text(scope.label) },
                        shape = CircleShape,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExportBackup,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Export")
                }
                OutlinedButton(
                    onClick = onImportBackup,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Import")
                }
            }
            message?.let {
                Spacer(Modifier.height(8.dp))
                MessageLine(it)
            }
            if (onOpenWorksheet != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenWorksheet,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Print practice sheet (PDF)")
                }
                Text(
                    "US Letter worksheet with guided boxes, readings, and meanings.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
            if (onExportCsv != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onExportCsv(onMessage) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Export review history (.csv)")
                }
            }
            if (onImportKnownList != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onImportKnownList,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Import a known list (.txt)")
                }
                Text(
                    "One character or short word per line, or characters separated by commas. " +
                        "A preview shows the count before anything changes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft,
                )
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)) {
        Column {
            Text("Start over", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "Clears every card, review, and word practice entry for all four scripts. " +
                    "Notes, study lists, and settings stay. This cannot be undone.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onRequestStartOver,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.width(6.dp))
                Text("Reset all progress", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun HelpSection(
    onStartTour: (() -> Unit)?,
    onOpenStudyLists: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenReport: (() -> Unit)? = null,
) {
    var showScriptGuide by remember { mutableStateOf(false) }
    ScriptGuideLink(onClick = { showScriptGuide = true })
    if (showScriptGuide) {
        ScriptGuideDialog(onDismiss = { showScriptGuide = false })
    }
    SoftCard(
        Modifier
            .fillMaxWidth()
            .tourAnchor("help.grades"),
        color = PaperWarm,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Grading", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "You grade. Bihua picks the next date.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            HelpGrade("Again", "It slipped away.", Rose)
            HelpGrade("Hard", "Slow, but you got there.", Peach)
            HelpGrade("Good", "Right with a little thought.", Mint)
            HelpGrade("Easy", "Instant and effortless.", Sky)
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = PaperWarm) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Statuses", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "New: not started. Learning: in its first lessons. Review: scheduled. " +
                    "Known: finished. Tricky: missed often, still scheduled.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
        }
    }
    SoftCard(
        Modifier
            .fillMaxWidth()
            .tourAnchor("help.sheets"),
        color = ButterTint(0.22f),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Paper and lists", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "Sheets: Data → Print practice sheet (PDF).",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            TextButton(onClick = onOpenStudyLists) { Text("Open study lists") }
        }
    }
    if (onStartTour != null) {
        SoftCard(Modifier.fillMaxWidth(), color = Lilac.copy(alpha = 0.14f)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CardTitle(
                    icon = Icons.Rounded.HelpOutline,
                    title = "Guided tour",
                    subtitle = "One minute with Mò: the desk, reviews, and grades.",
                )
                TextButton(onClick = onStartTour) { Text("Start tour") }
            }
        }
    }
    if (onOpenReport != null) {
        SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.12f)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Send a report", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Text(
                    "A bug, a content correction, or an idea? Write it here, preview the exact " +
                        "text, then copy it or share it with your mail or messenger app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
                TextButton(onClick = onOpenReport) { Text("Open report composer") }
            }
        }
    }
    SoftCard(Modifier.fillMaxWidth(), color = Sky.copy(alpha = 0.12f)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Send feedback", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(
                "A bug, a missing word, or an idea? The support page is the fastest way to reach me.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            TextButton(onClick = onOpenSupport) { Text("Send feedback") }
        }
    }
}

@Composable
private fun AboutSection(
    versionLabel: String,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAcknowledgements: (() -> Unit)?,
) {
    SoftCard(
        Modifier
            .fillMaxWidth()
            .tourAnchor("about.free"),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(18.dp), color = Mint.copy(alpha = 0.45f)) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = InkDark,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Bihua $versionLabel", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    Text("Made by Shadowsx3", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    Text(
                        "© 2026 Jose Manuel Buslon. App code MIT; bundled data keeps its own licences.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "No account, no ads, no subscription. Everything is included. " +
                    "Handwriting runs on-device with ML Kit, which may send limited " +
                    "diagnostics and usage analytics. Model downloads and privacy details " +
                    "are in the policy.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Scheduling uses FSRS-7 and SBD. Thanks to Jarrett Ye and the " +
                    "open-spaced-repetition contributors, and to A. Schill for SBD.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onOpenAcknowledgements != null) {
                    TextButton(onClick = onOpenAcknowledgements) {
                        Text("Acknowledgements and licences")
                    }
                }
                TextButton(onClick = onOpenPrivacy) { Text("Privacy policy") }
                TextButton(onClick = onOpenTerms) { Text("Terms of service") }
                TextButton(onClick = onOpenSupport) { Text("Send feedback") }
            }
        }
    }
}

@Composable
private fun PracticeModeRow(
    title: String,
    detail: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (checked) accent.copy(alpha = 0.26f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (checked) accent else InkSoft.copy(alpha = 0.18f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    detail: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) InkDark else InkSoft,
            )
            Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun StepperRow(
    value: String,
    decrementEnabled: Boolean,
    incrementEnabled: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", enabled = decrementEnabled, onClick = onDecrement)
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
        StepButton("+", enabled = incrementEnabled, onClick = onIncrement)
    }
}

@Composable
private fun TimeStepper(
    label: String,
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", enabled = true, onClick = onDecrement, contentDescription = "Earlier $label")
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            color = InkDark,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .padding(horizontal = 4.dp),
            textAlign = TextAlign.Center,
        )
        StepButton("+", enabled = true, onClick = onIncrement, contentDescription = "Later $label")
    }
}

@Composable
private fun StepButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String? = null,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) Mint.copy(alpha = 0.24f) else InkSoft.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.16f)),
        modifier = Modifier
            .size(48.dp)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge,
                color = if (enabled) InkDark else InkSoft.copy(alpha = 0.4f),
            )
        }
    }
}

@Composable
private fun CardTitle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = InkDark, modifier = Modifier.padding(end = 10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun HelpGrade(label: String, body: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = accent.copy(alpha = 0.40f)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = InkDark,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = InkSoft)
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        content()
    }
}

@Composable
private fun BrushSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String,
    onChange: (Float) -> Unit,
) {
    var local by remember(value) { mutableStateOf(value) }
    Column(Modifier.padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${(local * 10).roundToInt() / 10f}$suffix",
                style = MaterialTheme.typography.labelMedium,
                color = InkSoft,
            )
        }
        Slider(
            value = local.coerceIn(range.start, range.endInclusive),
            onValueChange = { local = it },
            onValueChangeFinished = { onChange(local) },
            valueRange = range,
        )
    }
}

@Composable
private fun MessageLine(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Sky.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = InkDark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

private val weightProfiles = listOf(
    AppSettings.SHARED_WEIGHTS to "Shared",
    "SIMPLIFIED" to "Simplified",
    "TRADITIONAL" to "Traditional",
    "JAPANESE" to "Japanese",
    "KOREAN" to "Korean",
)

private fun weightProfileLabel(profile: String): String =
    weightProfiles.firstOrNull { it.first == profile }?.second ?: profile

private fun iconFor(section: SettingsSection): ImageVector = when (section) {
    SettingsSection.PROFILE -> Icons.Rounded.Person
    SettingsSection.COURSE -> Icons.Rounded.Language
    SettingsSection.PRACTICE -> Icons.Rounded.RecordVoiceOver
    SettingsSection.STUDY -> Icons.Rounded.School
    SettingsSection.REMINDERS -> Icons.Rounded.NotificationsNone
    SettingsSection.SCHEDULE -> Icons.Rounded.Tune
    SettingsSection.WRITING -> Icons.Rounded.Brush
    SettingsSection.DISPLAY -> Icons.Rounded.Palette
    SettingsSection.DATA -> Icons.Rounded.CloudUpload
    SettingsSection.HELP -> Icons.Rounded.HelpOutline
    SettingsSection.ABOUT -> Icons.Rounded.Info
}

private fun accentFor(section: SettingsSection): Color = when (section) {
    SettingsSection.PROFILE -> Lilac
    SettingsSection.COURSE -> Sky
    SettingsSection.PRACTICE -> Mint
    SettingsSection.STUDY -> Sky
    SettingsSection.REMINDERS -> Butter
    SettingsSection.SCHEDULE -> Mint
    SettingsSection.WRITING -> Peach
    SettingsSection.DISPLAY -> Butter
    SettingsSection.DATA -> Lilac
    SettingsSection.HELP -> Sky
    SettingsSection.ABOUT -> Peach
}

private fun courseDetail(mode: StudyMode): String = when (mode) {
    StudyMode.SIMPLIFIED -> "Simplified characters · pinyin readings · HSK"
    StudyMode.TRADITIONAL -> "Traditional characters · pinyin readings · HSK"
    StudyMode.JAPANESE -> "Kanji + kana · romaji readings"
    StudyMode.KOREAN -> "Hangul + Hanja · romaja readings"
}

private fun dayStartLabel(hour: Int): String =
    when (hour) {
        0 -> "Midnight"
        1 -> "1:00 AM"
        2 -> "2:00 AM"
        3 -> "3:00 AM"
        4 -> "4:00 AM"
        5 -> "5:00 AM"
        else -> "6:00 AM"
    }

private fun twoDigits(value: Int): String = if (value < 10) "0$value" else "$value"

private val reminderDays = listOf(
    1 to "Mon",
    2 to "Tue",
    3 to "Wed",
    4 to "Thu",
    5 to "Fri",
    6 to "Sat",
    7 to "Sun",
)

private fun reminderDaysLabel(days: Set<Int>): String = when {
    days.size == 7 -> "every day"
    days.isEmpty() -> "on no days"
    else -> reminderDays.filter { it.first in days }.joinToString(", ") { it.second }
}

private fun formatEpochDate(epochMs: Long): String {
    if (epochMs <= 0L) return "—"
    val date = Instant.fromEpochMilliseconds(epochMs)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    val month = date.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
    return "${date.day} $month ${date.year}"
}
