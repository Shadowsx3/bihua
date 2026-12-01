@file:OptIn(
    kotlin.time.ExperimentalTime::class,
    kotlinx.cinterop.ExperimentalForeignApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

package com.bassmd.bihua

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import platform.Foundation.NSBundle
import platform.Foundation.NSHomeDirectory
import platform.Foundation.NSProcessInfo
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.ContentLoadState
import com.bassmd.bihua.content.DictionarySource
import com.bassmd.bihua.content.IosContentRepository
import com.bassmd.bihua.content.IosGuideRepository
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.fsrs.Fsrs7
import com.bassmd.bihua.fsrs.FsrsTrainingRow
import com.bassmd.bihua.fsrs.FsrsWeights
import com.bassmd.bihua.fsrs.Sbd7
import com.bassmd.bihua.learn.Grade
import com.bassmd.bihua.learn.available
import com.bassmd.bihua.progress.IosCardState
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.FsrsProfile
import com.bassmd.bihua.settings.MemoryModel
import com.bassmd.bihua.platform.readTextFileLimited
import com.bassmd.bihua.platform.IosInkCheck
import com.bassmd.bihua.platform.IosReminders
import com.bassmd.bihua.platform.IosReminderPermission
import com.bassmd.bihua.platform.IosSfx
import com.bassmd.bihua.platform.IosSpeech
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.progress.IosProgressStore
import com.bassmd.bihua.progress.IosGradeUndo
import com.bassmd.bihua.progress.ProgressPdfData
import com.bassmd.bihua.progress.progressPdfData
import com.bassmd.bihua.progress.PlayerStats
import com.bassmd.bihua.progress.ProgressRange
import com.bassmd.bihua.progress.progressWindow
import com.bassmd.bihua.progress.studyStreak
import com.bassmd.bihua.audio.QuestSound
import com.bassmd.bihua.content.GuideSource
import com.bassmd.bihua.content.LocalGuideSource
import com.bassmd.bihua.content.LocalVariantSource
import com.bassmd.bihua.content.VariantSource
import com.bassmd.bihua.platform.IosInkModels
import com.bassmd.bihua.platform.IosInkReader
import com.bassmd.bihua.platform.readLicenceText
import com.bassmd.bihua.practice.DrillScreen
import com.bassmd.bihua.practice.PaperDrillScreen
import com.bassmd.bihua.practice.SpellQuestScreen
import com.bassmd.bihua.spellbook.IosQuestRepository
import com.bassmd.bihua.backup.BackupException
import com.bassmd.bihua.backup.BackupCodec
import com.bassmd.bihua.backup.IosBackupFiles
import com.bassmd.bihua.backup.IosBackupImport
import com.bassmd.bihua.backup.IosBackupSource
import com.bassmd.bihua.settings.IosSettingsStore
import com.bassmd.bihua.settings.IosStudyListStore
import com.bassmd.bihua.settings.StudyList
import com.bassmd.bihua.settings.StudyListImport
import com.bassmd.bihua.settings.StudyListImportResult
import com.bassmd.bihua.settings.StudyListPresets
import com.bassmd.bihua.settings.StudyTools
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.ui.StudyListDetailScreen
import com.bassmd.bihua.ui.StudyListImportDialog
import com.bassmd.bihua.ui.StudyListsOverviewScreen
import com.bassmd.bihua.ui.components.StudyToolsSheet
import com.bassmd.bihua.platform.IosFileImport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.bassmd.bihua.ui.AcknowledgementsScreen
import com.bassmd.bihua.ui.LicenceDocument
import com.bassmd.bihua.ui.SettingsActions
import com.bassmd.bihua.ui.SettingsBackupScope
import com.bassmd.bihua.ui.SettingsInkModelHost
import com.bassmd.bihua.ui.SettingsKnownListHost
import com.bassmd.bihua.ui.SettingsScreen
import com.bassmd.bihua.ui.acknowledgementGroups
import com.bassmd.bihua.ui.licenceDocuments
import com.bassmd.bihua.ui.SettingsWeightHost
import com.bassmd.bihua.ui.CharacterDetailOverviewScreen
import com.bassmd.bihua.ui.CharacterHistoryEntry
import com.bassmd.bihua.ui.CompareScreen
import com.bassmd.bihua.ui.CharactersOverviewScreen
import com.bassmd.bihua.ui.DictionaryScreen
import com.bassmd.bihua.ui.GuidedTourOverlay
import com.bassmd.bihua.ui.LocalHangulRomanization
import com.bassmd.bihua.ui.LocalPinyinNumbers
import com.bassmd.bihua.ui.IosOnboardingScreen
import com.bassmd.bihua.ui.TOUR_STEPS
import com.bassmd.bihua.ui.TourDestination
import com.bassmd.bihua.ui.TourInviteCard
import com.bassmd.bihua.ui.TourStep
import com.bassmd.bihua.practice.PracticeScreen
import com.bassmd.bihua.practice.WordPracticeScreen as PracticeWordScreen
import com.bassmd.bihua.ui.ProgressScreen
import com.bassmd.bihua.ui.ReportComposerScreen
import com.bassmd.bihua.support.ReportFacts
import com.bassmd.bihua.learn.LearnScreen
import com.bassmd.bihua.learn.MnemonicStudioScreen
import com.bassmd.bihua.learn.NoRecommender
import com.bassmd.bihua.ui.StrokeOrderScreen
import com.bassmd.bihua.ui.components.BihuaBackground
import com.bassmd.bihua.ui.components.BihuaSnackbarHost
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.BihuaTheme
import com.bassmd.bihua.ui.theme.LightPalette
import com.bassmd.bihua.ui.theme.LocalBihuaPalette
import kotlinx.datetime.LocalDate

/** Routes the native tab bar asks the shared shell to render. */
enum class IosRoute(val id: String) {
    HOME("home"),
    CHARACTERS("characters"),
    PRACTICE("practice"),
    PROGRESS("progress"),
    SETTINGS("settings"),
    ;

    companion object {
        fun from(id: String?): IosRoute = entries.firstOrNull { it.id == id } ?: HOME
    }
}

/**
 * Android's tour is the source of truth. iOS keeps every stop that has a real
 * screen and anchor here: the four Home stops plus Characters, Practice, the
 * Help grade and paper cards, the reveal setting, and About. Peer sync and the
 * Google Play copy have no iOS screen, so they are omitted instead of pointing
 * at a dead target.
 */
internal data class IosTourStop(
    val step: TourStep,
    val route: IosRoute,
    /** Settings section to open before the step is shown. */
    val section: String? = null,
)

internal val IOS_TOUR_STOPS: List<IosTourStop> = listOf(
    IosTourStop(TOUR_STEPS[0], IosRoute.HOME),
    IosTourStop(TOUR_STEPS[1], IosRoute.HOME),
    IosTourStop(TOUR_STEPS[2], IosRoute.HOME),
    IosTourStop(TOUR_STEPS[3], IosRoute.HOME),
    IosTourStop(TOUR_STEPS[4], IosRoute.CHARACTERS),
    IosTourStop(TOUR_STEPS[5], IosRoute.PRACTICE),
    IosTourStop(TOUR_STEPS[6], IosRoute.SETTINGS, section = "help"),
    IosTourStop(TOUR_STEPS[7], IosRoute.SETTINGS, section = "help"),
    IosTourStop(
        step = TourStep(
            anchor = "help.modes",
            title = "No pen today?",
            body = "Turn on Reveal review and I’ll show the answer for you to grade: " +
                "writing, pronunciation, or meaning. Off by default.",
            destination = TourDestination.SETTINGS_HELP,
            mood = com.bassmd.bihua.ui.components.MascotMood.THINKING,
            gesture = com.bassmd.bihua.ui.MoGesture.SHRUG,
            prop = com.bassmd.bihua.ui.MoProp.PENCIL,
        ),
        route = IosRoute.SETTINGS,
        section = "practice",
    ),
    IosTourStop(
        step = TourStep(
            anchor = "about.free",
            title = "That’s the tour",
            body = "Bihua is free on the App Store, with no account and no ads. " +
                "It works offline. Go write something.",
            destination = TourDestination.SETTINGS_ABOUT,
            mood = com.bassmd.bihua.ui.components.MascotMood.EXCITED,
            gesture = com.bassmd.bihua.ui.MoGesture.CHEER,
            prop = com.bassmd.bihua.ui.MoProp.STAR,
        ),
        route = IosRoute.SETTINGS,
        section = "about",
    ),
)

internal val IOS_TOUR_STEPS: List<TourStep> = IOS_TOUR_STOPS.map { it.step }

internal object IosDesk {
    /**
     * Bumped when iOS activates the app. Long-lived Compose controllers do not
     * otherwise recompose on foreground, so today/due/new would stay stale.
     */
    var foregroundTick by androidx.compose.runtime.mutableStateOf(0)
        private set

    fun noteForeground() {
        foregroundTick += 1
    }

    val store = IosSettingsStore()
    val content = IosContentRepository()
    val progress = IosProgressStore()
    val speech = IosSpeech()
    val sfx = IosSfx()
    val studyLists = IosStudyListStore()
    val guides = IosGuideRepository()
    val quests = IosQuestRepository()
    fun play(cue: QuestSound) {
        val effect = when (cue) {
            QuestSound.TICK -> IosSfx.Effect.TICK
            QuestSound.POP -> IosSfx.Effect.POP
            QuestSound.CAST -> IosSfx.Effect.CHECK
            QuestSound.WRONG -> IosSfx.Effect.WRONG
            QuestSound.GIFT -> IosSfx.Effect.ADD
            QuestSound.REVEAL -> IosSfx.Effect.REVEAL
            QuestSound.WALK -> IosSfx.Effect.TICK
            QuestSound.CHAPTER -> IosSfx.Effect.SESSION
            QuestSound.TOUR_TALK -> IosSfx.Effect.TICK
            QuestSound.TOUR_NEXT -> IosSfx.Effect.TOUR_NEXT
            QuestSound.TOUR_DONE -> IosSfx.Effect.TOUR_DONE
            QuestSound.CHECK -> IosSfx.Effect.CHECK
            QuestSound.GRADE -> IosSfx.Effect.GRADE
            QuestSound.SESSION -> IosSfx.Effect.SESSION
        }
        sfx.play(effect)
    }

    val guideSource: GuideSource = object : GuideSource {
        override suspend fun guide(characterId: String) = guides.guide(characterId)
    }
    val variantSource: VariantSource = object : VariantSource {
        override suspend fun variants(character: String): Set<String> =
            content.variants(store.settings.studyMode, character)
    }
    var pendingWord: WordContext? = null
    var pendingWords: List<WordContext>? = null
    var pendingWordIndex = 0
    var pendingDrillEntries: List<CharacterEntry> = emptyList()
    var pendingCompareEntries: List<CharacterEntry> = emptyList()
    var pendingPaperEntries: List<CharacterEntry> = emptyList()
    var pendingReviewIds: List<String>? = null
    /** Set only by Home's Continue card; a normal Study tap starts a new session. */
    var resumeReviewSession = false
        private set

    fun requestResumeReview() {
        resumeReviewSession = true
    }

    fun requestNewReview() {
        resumeReviewSession = false
    }

    fun consumeResumeReview(): Boolean {
        val resume = resumeReviewSession
        resumeReviewSession = false
        return resume
    }
    /** A short notice for list import/export results. */
    var listNotice by mutableStateOf<String?>(null)
    /** A parsed list import waiting for the learner to confirm its name. */
    var pendingListImport by mutableStateOf<StudyListImportResult?>(null)
    /** Settings can request the Home tour; Home consumes the request. */
    var tourRequest by mutableStateOf(0)
    /** Which stop the native overlay is showing. */
    var tourStep by mutableStateOf(0)
    /** First run can open the real Data section after onboarding ends. */
    var requestedSettingsSection by mutableStateOf<String?>(null)

    /** Starts at the desk with the current Settings section cleared. */
    fun startTour() {
        tourStep = 0
        requestedSettingsSection = null
    }

    /** Moves one stop and brings the real screen for that stop to the front. */
    fun moveTour(delta: Int, selectTab: (String) -> Unit) {
        val next = (tourStep + delta).coerceIn(0, IOS_TOUR_STOPS.lastIndex)
        if (next == tourStep) return
        tourStep = next
        val stop = IOS_TOUR_STOPS[next]
        requestedSettingsSection = stop.section
        selectTab(stop.route.id)
    }

    /**
     * Done and Skip both mark the one-time invitation answered, so the card
     * does not return after a relaunch, then land on Home like Android.
     */
    fun finishTour(selectTab: (String) -> Unit) {
        tourStep = 0
        requestedSettingsSection = null
        store.updateSettings { it.copy(tourInviteDismissed = true) }
        selectTab(IosRoute.HOME.id)
    }
}

private data class IosProgressData(
    val rangeActivity: List<com.bassmd.bihua.content.DayActivity> = emptyList(),
    val calendarActivity: List<com.bassmd.bihua.content.DayActivity> = emptyList(),
    val streakDays: Int = 0,
    val history: List<com.bassmd.bihua.content.DayActivity> = emptyList(),
    val gradeMix: com.bassmd.bihua.progress.GradeMix =
        com.bassmd.bihua.progress.GradeMix(0, 0, 0, 0),
    val taskStats: Map<String, com.bassmd.bihua.progress.TaskStat> = emptyMap(),
    val practiceTimeMs: Long = 0L,
    val writingPace: com.bassmd.bihua.progress.WritingPace? = null,
    val previousWritingPace: com.bassmd.bihua.progress.WritingPace? = null,
    val forecast: List<com.bassmd.bihua.progress.ForecastDay> = emptyList(),
    val reviewedInRange: List<com.bassmd.bihua.content.CharacterEntry> = emptyList(),
    val mistakes: List<com.bassmd.bihua.content.CharacterEntry> = emptyList(),
    val confusions: List<com.bassmd.bihua.content.CharacterEntry> = emptyList(),
    val recentlyLearned: List<com.bassmd.bihua.content.CharacterEntry> = emptyList(),
    val memoryBuckets: List<com.bassmd.bihua.progress.MemoryBucket> = emptyList(),
    val averageInterval: Float = 0f,
)

@Composable
fun IosRouteScreen(
    routeId: String?,
    onSelectTab: (String) -> Unit = {},
    onPush: (String) -> Unit = {},
    onThemeChange: (Boolean) -> Unit = {},
    onPop: () -> Unit = {},
    onShareFile: (String) -> Unit = {},
    onShareText: (String, String) -> Boolean = { _, _ -> false },
    onRequestFilePicker: () -> Unit = {},
    onOnboardingChanged: (Boolean) -> Unit = {},
    onRenderProgressPdf: (String) -> Unit = {},
    onRenderWorksheetPdf: (String) -> Unit = {},
    onRequestInkCheck: (String) -> Unit = {},
    onRequestInkModel: (String) -> Unit = {},
    onShowTour: () -> Unit = {},
    onOrientationSetting: (String) -> Unit = {},
    onSpeechUnavailable: (String) -> Unit = {},
) {
    val route = IosRoute.from(routeId)
    val settings = IosDesk.store.settings
    val profile = IosDesk.store.profile
    val mode = settings.studyMode
    if (!IosDesk.progress.ready) {
        Themed(
            settings.themeMode,
            pinyinNumbers = settings.pinyinNumbers,
            romanization = settings.showHangulRomanization,
        ) { Loading() }
        return
    }
    // Only an iPad can pair an Apple Pencil. The phone still draws by finger,
    // and a restored iPad backup must not leave it with drawing disabled.
    val supportsApplePencil =
        platform.UIKit.UIDevice.currentDevice.userInterfaceIdiom ==
            platform.UIKit.UIUserInterfaceIdiomPad
    LaunchedEffect(supportsApplePencil, settings.allowFingerDrawing) {
        if (!supportsApplePencil && !settings.allowFingerDrawing) {
            IosDesk.store.updateSettings { it.copy(allowFingerDrawing = true) }
        }
    }
    // Swift owns the ML Kit model download; Kotlin owns the readiness state.
    // Prepare the active script once the shell is alive, exactly like Android.
    androidx.compose.runtime.SideEffect {
        IosInkModels.requestModel = onRequestInkModel
    }
    LaunchedEffect(settings.studyMode, IosInkModels.available) {
        if (IosInkModels.available) {
            IosInkModels.prepare(settings.studyMode)
        }
    }
    // Re-evaluate "today", due counts, and the Continue card every minute and
    // whenever iOS activates the app. Android already ticks every 60 seconds;
    // without this, a desk left open across 4 a.m. kept yesterday's numbers.
    val foregroundTick = IosDesk.foregroundTick
    var minuteTick by androidx.compose.runtime.mutableIntStateOf(0)
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            minuteTick++
        }
    }
    val clockTick = minuteTick + foregroundTick
    val today = remember(clockTick, settings.dayStartHour) { settings.today() }
    val systemDark = isSystemInDarkTheme()
    var progressRangeName by rememberSaveable {
        mutableStateOf(com.bassmd.bihua.progress.ProgressRange.MONTH.name)
    }
    var progressStartIso by rememberSaveable { mutableStateOf<String?>(null) }
    var progressEndIso by rememberSaveable { mutableStateOf<String?>(null) }
    var showAcknowledgements by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        debugBackupPath()?.let { path ->
            val message = importBackupFile(path)
            if (message != null) IosDesk.listNotice = message
        }
        if (Services.current.info.isDebug) {
            // QA helper: `-settings-section writing` opens that desk section
            // for a simulator screenshot without a UI-driving dependency.
            argumentValue("-settings-section")?.let { section ->
                IosDesk.requestedSettingsSection = section
            }
        }
    }

    LaunchedEffect(settings.onboarded) {
        onOnboardingChanged(!settings.onboarded)
    }

    LaunchedEffect(settings.soundEffects, settings.muteAppSounds) {
        IosDesk.sfx.enabled = settings.soundEffects && !settings.muteAppSounds
        if (!IosDesk.sfx.enabled) com.bassmd.bihua.audio.Ambient.stop()
    }
    androidx.compose.runtime.SideEffect {
        com.bassmd.bihua.audio.Ambient.isEnabled = { IosDesk.sfx.enabled }
        com.bassmd.bihua.audio.Ambient.isDebug = Services.current.info.isDebug
    }

    LaunchedEffect(
        settings.remindersEnabled,
        settings.reminderHour,
        settings.reminderMinute,
        settings.reminderDays,
        settings.studyMode,
        settings.vacationStartedAtMs,
    ) {
        if (settings.remindersEnabled) {
            IosReminders.apply(settings)
        } else {
            IosReminders.cancelAll()
            IosReminders.refreshPermission()
        }
    }

    LaunchedEffect(settings.themeMode, systemDark) {
        onThemeChange(
            when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            },
        )
    }

    // The native shell applies this only inside the writing flows, never to the
    // whole app, and leaves iPad multitasking alone.
    LaunchedEffect(settings.orientation) {
        onOrientationSetting(settings.orientation.name.lowercase())
    }

    val charactersState = remember { ContentLoadState<List<CharacterEntry>>() }
    LaunchedEffect(mode, charactersState.attempt) {
        charactersState.reload { IosDesk.content.characters(mode) }
    }
    val characters = charactersState.value
    val contentError = charactersState.error?.let { charactersState.explanation(mode.label) }
    val retryContent: () -> Unit = { charactersState.retry() }
    val revision = IosDesk.progress.revision
    val decorated = remember(characters, revision, clockTick) {
        characters?.let { IosDesk.progress.decorate(it) }
    }
    val activity by produceState(
        emptyList<com.bassmd.bihua.content.DayActivity>(),
        revision,
        today,
        mode,
        settings.dayStartHour,
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            IosDesk.progress.activity(35, mode = mode, dayStartHour = settings.dayStartHour)
        }
    }
    // All-time, not the 35-day activity window: Android's study-days tile is
    // a lifetime count and must not stop at 35.
    val studyDays by produceState(0, revision, settings.dayStartHour) {
        value = IosDesk.progress.studyDays(settings.dayStartHour)
    }
    val featured by produceState<WordContext?>(null, mode, today, characters, settings.dayStartHour) {
        if (characters == null) return@produceState
        value = try {
            IosDesk.content.featuredWord(
                mode = mode,
                epochDay = today.toEpochDays().toInt(),
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }
    val scope = rememberCoroutineScope()
    // The system Settings app lists language names, not course names.
    val voiceLabel = when (mode) {
        StudyMode.SIMPLIFIED -> "Chinese (China)"
        StudyMode.TRADITIONAL -> "Chinese (Taiwan)"
        StudyMode.JAPANESE -> "Japanese"
        StudyMode.KOREAN -> "Korean"
    }
    val speak: (String) -> Unit = { text ->
        if (!IosDesk.speech.speak(text, mode)) {
            onSpeechUnavailable(
                "No $voiceLabel voice is installed. Add one in iOS Settings > " +
                    "Accessibility > Spoken Content > Voices.",
            )
        }
    }
    // Turning read-aloud off or changing course must stop the old utterance.
    LaunchedEffect(settings.readAloud, settings.studyMode) {
        if (!settings.readAloud) IosDesk.speech.stop()
    }
    LaunchedEffect(settings.studyMode) { IosDesk.speech.stop() }
    LaunchedEffect(routeId) { IosDesk.speech.stop() }
    DisposableEffect(Unit) { onDispose { IosDesk.speech.stop() } }

    fun openWord(word: WordContext) {
        IosDesk.pendingWords = null
        IosDesk.pendingWord = word
        onPush("word-practice")
    }

    fun practiceWordList(words: List<String>) {
        val loaded = decorated.orEmpty()
        scope.launch {
            val resolved = words.distinct().mapNotNull { text ->
                val chars = text.mapNotNull { char ->
                    loaded.firstOrNull { it.character == char.toString() }
                }
                if (chars.isEmpty() || chars.size != text.length) return@mapNotNull null
                IosDesk.content.word(mode, text)
                    ?: WordContext(word = text, reading = "", meaning = "")
            }
            if (resolved.isEmpty()) {
                IosDesk.listNotice = "Those words are not fully available in this script."
            } else {
                IosDesk.pendingWord = null
                IosDesk.pendingWordIndex = 0
                IosDesk.pendingWords = resolved
                onPush("word-practice")
            }
        }
    }

    fun exportList(list: StudyList) {
        val text = IosDesk.studyLists.exportText(list, decorated.orEmpty())
        val safe = list.name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "bihua-list" }
        val name = "$safe.txt"
        if (Services.current.files.writeBytes(name, text.encodeToByteArray())) {
            onShareFile("${Services.current.files.filesDir}/$name")
            IosDesk.listNotice = "${list.name} exported."
        } else {
            IosDesk.listNotice = "${list.name} did not save."
        }
    }

    fun beginListImport() {
        val loaded = decorated.orEmpty()
        IosFileImport.pending = { path ->
            if (path == null) {
                IosDesk.listNotice = "No file chosen."
            } else {
                val text = readTextFileLimited(path)
                if (text == null) {
                    IosDesk.listNotice = "That file could not be read. Try .txt, .csv, .tsv, or .json."
                } else {
                    val fileName = path.substringAfterLast('/')
                    val parsed = StudyListImport.parse(text, fileName, loaded)
                    if (parsed.found.isEmpty() && parsed.words.isEmpty()) {
                        IosDesk.listNotice =
                            "No characters or words from ${mode.label} were found in that file."
                    } else {
                        IosDesk.pendingListImport = parsed
                    }
                }
            }
        }
        onRequestFilePicker()
    }

    if (routeId == "worksheet") {
        val loaded = decorated
        if (loaded == null) {
            Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) { Loading() }
        } else {
            IosWorksheetScreen(
                mode = mode,
                characters = loaded,
                themeMode = settings.themeMode,
                pinyinNumbers = settings.pinyinNumbers,
                onRequestFilePicker = onRequestFilePicker,
                onRender = onRenderWorksheetPdf,
            )
        }
        return
    }

    if (routeId == "report") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 760.dp) {
            val info = Services.current.info
            val facts = remember(info.versionName, info.versionCode, mode.name) {
                ReportFacts(
                    versionName = info.versionName,
                    versionCode = info.versionCode,
                    debug = info.isDebug,
                    platform = info.osVersion,
                    device = info.deviceModel,
                    course = mode.label,
                    locale = NSBundle.mainBundle.preferredLocalizations.firstOrNull() as? String ?: "unknown",
                    whenIso = kotlin.time.Clock.System.now().toString(),
                )
            }
            ReportComposerScreen(
                facts = facts,
                course = mode.label,
                onSend = { subject, body -> onShareText(subject, body) },
                onCopy = { text -> Services.current.clipboard.copy(text) },
                onClose = onPop,
            )
        }
        return
    }

    if (routeId == "quest") {
        // The quest is its own full-bleed storybook: no paper backdrop, no
        // safe-area box, and no tablet max-width. SpellQuestScreen owns its
        // insets so the scene can use every edge of the screen.
        BihuaTheme(settings.themeMode) {
            val loaded = decorated
            var questRetry by remember { mutableIntStateOf(0) }
            var questError by remember { mutableStateOf<String?>(null) }
            val quest by androidx.compose.runtime.produceState<com.bassmd.bihua.spellbook.QuestData?>(
                initialValue = null,
                loaded,
                mode,
                questRetry,
            ) {
                questError = null
                if (loaded != null) {
                    try {
                        value = IosDesk.quests.load(mode, loaded)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        questError = failure.message?.takeIf { it.isNotBlank() }
                            ?: "The bundled spellbook could not be read."
                    }
                }
            }
            when {
                contentError != null -> ContentFailureState(contentError, retryContent)
                loaded == null -> Loading()
                quest == null && questError != null -> ContentFailureState(
                    message = "The spell quest content could not be read. $questError",
                    onRetry = { questRetry++ },
                )
                quest == null -> Loading()
                else -> {
                    val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                        IosInkReader(onRequestInkCheck, onRequestInkModel)
                    }
                    androidx.compose.runtime.CompositionLocalProvider(
                        LocalPinyinNumbers provides false,
                        LocalHangulRomanization provides true,
                        LocalBihuaPalette provides LightPalette,
                    ) {
                        SpellQuestScreen(
                            mode = mode,
                            characters = loaded,
                            data = quest!!,
                            reduceMotion = effectiveReduceMotion(settings.reduceMotion),
                            onSpeak = speak,
                            onClose = onPop,
                            brush = settings.brush,
                            progress = IosDesk.progress,
                            dark = settings.themeMode == ThemeMode.DARK,
                            reader = reader,
                            onSound = { cue -> IosDesk.play(cue) },
                            onAmbientStart = { com.bassmd.bihua.audio.Ambient.start() },
                            onAmbientStop = { com.bassmd.bihua.audio.Ambient.stop() },
                        )
                    }
                }
            }
        }
        return
    }
    if (routeId?.startsWith("compare/") == true) {
        val id = routeId.removePrefix("compare/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 1200.dp) {
            val entry = decorated?.firstOrNull { it.id == id }
            if (decorated == null) {
                Loading()
            } else if (entry == null) {
                UnavailableRoute("That character is not in this course.", onPop)
            } else {
                val seeded = remember(entry.id) {
                    val pending = IosDesk.pendingCompareEntries
                        .filter { it.mode == entry.mode && it.id != entry.id }
                        .distinctBy { it.id }
                    (listOf(entry) + pending).take(4)
                }
                var entries by remember(entry.id) { mutableStateOf(seeded) }
                androidx.compose.runtime.LaunchedEffect(entry.id) {
                    IosDesk.pendingCompareEntries = emptyList()
                }
                CompareScreen(
                    entries = entries,
                    pool = decorated.orEmpty().filter { it.mode == entry.mode },
                    onAdd = { picked ->
                        if (entries.size < 4 && entries.none { it.id == picked.id }) {
                            entries = entries + picked
                        }
                    },
                    onRemove = { removed ->
                        val next = entries.filterNot { it.id == removed.id }
                        if (next.isEmpty()) onPop() else entries = next
                    },
                    onBackToCharacter = { onPop() },
                    onClose = onPop,
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    drawingTool = settings.drawingTool,
                    brush = settings.brush,
                    allowFinger = settings.allowFingerDrawing,
                    showNavigationActions = true,
                    applyWindowInsets = false,
                )
            }
        }
        return
    }
    if (routeId?.startsWith("stroke/") == true) {
        val id = routeId.removePrefix("stroke/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 760.dp) {
            val entry = decorated?.firstOrNull { it.id == id }
            var guideFinished by androidx.compose.runtime.remember(entry?.id) {
                androidx.compose.runtime.mutableStateOf(false)
            }
            val guide by androidx.compose.runtime.produceState<com.bassmd.bihua.content.CharacterGuide?>(
                initialValue = null,
                entry?.glyphGroupId,
            ) {
                if (entry != null) {
                    value = runCatching { IosDesk.guides.guide(entry.glyphGroupId) }.getOrNull()
                }
                guideFinished = true
            }
            if (decorated == null) {
                Loading()
            } else if (entry == null) {
                UnavailableRoute("That character is not in this course.", onPop)
            } else {
                StrokeOrderScreen(
                    entry = entry,
                    guide = guide,
                    loading = !guideFinished,
                )
            }
        }
        return
    }
    if (routeId == "lists") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            val loaded = decorated
            if (loaded == null) {
                Loading()
            } else {
                StudyListsOverviewScreen(
                    lists = IosDesk.studyLists.lists,
                    characters = loaded,
                    mode = mode,
                    activeId = IosDesk.studyLists.activeId,
                    characterPresets = remember(mode, loaded) {
                        StudyListPresets.forMode(mode, loaded)
                    },
                    wordPresets = remember(mode, loaded) {
                        StudyListPresets.wordsForMode(mode, loaded)
                    },
                    onCreate = {
                        val list = IosDesk.studyLists.create()
                        onPush("list/${list.id}")
                    },
                    onOpen = { list -> onPush("list/${list.id}") },
                    onDelete = { list ->
                        IosDesk.studyLists.delete(list.id)
                        IosDesk.listNotice = "${list.name} deleted."
                    },
                    onActivate = { list ->
                        IosDesk.studyLists.activate(list.id)
                        IosDesk.listNotice = "${list.name} is now where Add to list saves."
                    },
                    onDuplicate = { list ->
                        IosDesk.studyLists.duplicate(list.id)
                        IosDesk.listNotice = "${list.name} copied."
                    },
                    onExport = { list -> exportList(list) },
                    onImport = { beginListImport() },
                    onAddPreset = { preset ->
                        IosDesk.studyLists.addPreset(preset)
                        IosDesk.listNotice = "${preset.name} is ready."
                    },
                    onStudy = { list ->
                        IosDesk.pendingReviewIds = list.characterIds
                        onPush("review")
                    },
                    onPracticeWords = { list -> practiceWordList(list.words) },
                    onPracticeWord = { word -> practiceWordList(listOf(word)) },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }
        IosDesk.listNotice?.let { notice ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { IosDesk.listNotice = null },
                title = { Text("Study lists") },
                text = { Text(notice) },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { IosDesk.listNotice = null },
                    ) { Text("OK") }
                },
            )
        }
        return
    }
    if (routeId?.startsWith("list/") == true) {
        val id = routeId.removePrefix("list/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            val list = IosDesk.studyLists.find(id)
            val loaded = decorated
            if (loaded == null) {
                Loading()
            } else if (list == null) {
                UnavailableRoute("That study list was removed.", onPop)
            } else {
                StudyListDetailScreen(
                    list = list,
                    allCharacters = loaded,
                    active = list.id == IosDesk.studyLists.activeId,
                    onRename = { name -> IosDesk.studyLists.rename(id, name) },
                    onAdd = { entry ->
                        IosDesk.studyLists.add(id, entry.id)
                        IosDesk.sfx.play(IosSfx.Effect.ADD)
                    },
                    onRemove = { entry -> IosDesk.studyLists.remove(id, entry.id) },
                    onStudy = {
                        IosDesk.pendingReviewIds = list.characterIds
                        onPush("review")
                    },
                    onDrill = {
                        IosDesk.pendingDrillEntries =
                            IosDesk.studyLists.charactersIn(list, loaded)
                        onPush("drill-list")
                    },
                    onPaper = {
                        IosDesk.pendingPaperEntries =
                            IosDesk.studyLists.charactersIn(list, loaded)
                        onPush("paper-list")
                    },
                    onPracticeWords = { practiceWordList(list.words) },
                    onPracticeWord = { word -> practiceWordList(listOf(word)) },
                    onAddWord = { word -> IosDesk.studyLists.addWord(id, word) },
                    onRemoveWord = { word -> IosDesk.studyLists.removeWord(id, word) },
                    onActivate = { IosDesk.studyLists.activate(id) },
                    onExport = { exportList(list) },
                )
            }
        }
        return
    }
    if (routeId?.startsWith("practice/") == true) {
        val id = routeId.removePrefix("practice/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 1100.dp) {
            val entry = decorated?.firstOrNull { it.id == id }
            if (decorated == null) {
                Loading()
            } else if (entry == null) {
                UnavailableRoute("That character is not in this course.", onPop)
            } else {
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                PracticeScreen(
                    mode = mode,
                    characters = decorated.orEmpty(),
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    showStrokeNumbers = settings.showStrokeNumbers,
                    writingSize = settings.writingSize,
                    drawingTool = settings.drawingTool,
                    brush = settings.brush,
                    allowFinger = settings.allowFingerDrawing,
                    pinyinNumbers = settings.pinyinNumbers,
                    guideMode = settings.guideMode,
                    recognitionService = reader,
                    initialCharacter = entry,
                    includeMatureContent = settings.includeMatureContent,
                    onConfusion = { seen, wrote ->
                        IosDesk.progress.recordConfusion(seen, wrote)
                    },
                )
            }
        }
        return
    }
    if (routeId == "paper-list") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 900.dp) {
            val entries = IosDesk.pendingPaperEntries
            if (entries.isEmpty()) {
                UnavailableRoute("Those characters are no longer selected.", onPop)
            } else {
                PaperDrillScreen(
                    entries = entries,
                    mode = mode,
                    onSpeak = speak,
                    speechEnabled = settings.readAloud,
                    onBackToCharacter = { onPop() },
                    onClose = {
                        IosDesk.pendingPaperEntries = emptyList()
                        onPop()
                    },
                )
            }
        }
        return
    }
    if (routeId?.startsWith("paper/") == true) {
        val id = routeId.removePrefix("paper/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 900.dp) {
            val entry = decorated?.firstOrNull { it.id == id }
            if (decorated == null) {
                Loading()
            } else if (entry == null) {
                UnavailableRoute("That character is not in this course.", onPop)
            } else {
                PaperDrillScreen(
                    entries = listOf(entry),
                    mode = mode,
                    onSpeak = speak,
                    speechEnabled = settings.readAloud,
                    onBackToCharacter = { onPop() },
                    onClose = onPop,
                )
            }
        }
        return
    }
    if (routeId == "drill-list") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 900.dp) {
            val entries = IosDesk.pendingDrillEntries
            if (entries.isEmpty()) {
                UnavailableRoute("Those characters are no longer selected.", onPop)
            } else {
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                DrillScreen(
                    entries = entries,
                    mode = mode,
                    brush = settings.brush,
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    showStrokeNumbers = settings.showStrokeNumbers,
                    writingSize = settings.writingSize,
                    allowFinger = settings.allowFingerDrawing,
                    recognitionService = reader,
                    onClose = {
                        IosDesk.pendingDrillEntries = emptyList()
                        onPop()
                    },
                )
            }
        }
        return
    }
    if (routeId?.startsWith("drill/") == true) {
        val id = routeId.removePrefix("drill/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 900.dp) {
            val entry = decorated?.firstOrNull { it.id == id }
            if (decorated == null) {
                Loading()
            } else if (entry == null) {
                UnavailableRoute("That character is not in this course.", onPop)
            } else {
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                DrillScreen(
                    entries = listOf(entry),
                    mode = mode,
                    brush = settings.brush,
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    showStrokeNumbers = settings.showStrokeNumbers,
                    writingSize = settings.writingSize,
                    allowFinger = settings.allowFingerDrawing,
                    recognitionService = reader,
                    onClose = onPop,
                )
            }
        }
        return
    }
    if (routeId == "word-practice") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            val queue = IosDesk.pendingWords
                ?: IosDesk.pendingWord?.let { listOf(it) }
            val loaded = characters
            if (loaded == null) {
                Loading()
            } else if (queue.isNullOrEmpty()) {
                UnavailableRoute("Those words are no longer open.", onPop)
            } else {
                var index by remember(queue) { mutableIntStateOf(IosDesk.pendingWordIndex) }
                val word = queue.getOrNull(index) ?: queue.first()
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                val chars = remember(word, loaded) {
                    // One entry per position, so 谢谢 keeps both 谢 characters.
                    word.word.mapNotNull { char ->
                        loaded.firstOrNull { it.character == char.toString() }
                    }
                }
                val closeWord = {
                    IosDesk.pendingWord = null
                    IosDesk.pendingWords = null
                    IosDesk.pendingWordIndex = 0
                    onPop()
                }
                if (chars.size != word.word.length) {
                    // Android refuses an incomplete word; never open a drill
                    // that is missing one of its characters.
                    Box(
                        Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "This word is not fully available in the current script.",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = closeWord, shape = CircleShape) {
                                Text("Back")
                            }
                        }
                    }
                } else PracticeWordScreen(
                    word = word,
                    characters = chars,
                    mode = mode,
                    brush = settings.brush,
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    showStrokeNumbers = settings.showStrokeNumbers,
                    writingSize = settings.writingSize,
                    allowFinger = settings.allowFingerDrawing,
                    onSpeak = speak,
                    speechEnabled = settings.readAloud,
                    recognitionService = reader,
                    onCompleted = { IosDesk.progress.recordWordPractice(mode, word) },
                    position = if (queue.size > 1) "${index + 1} of ${queue.size}" else null,
                    nextLabel = if (index == queue.lastIndex) "Done" else "Next word",
                    onNext = {
                        if (index < queue.lastIndex) {
                            index++
                        } else {
                            closeWord()
                        }
                    },
                    onAddToList = { IosDesk.studyLists.toggleWord(word.word) },
                    addedToList = IosDesk.studyLists.containsWord(word.word),
                    onBack = closeWord,
                )
            }
        }
        return
    }
    if (routeId == "dictionary") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            val loaded = decorated
            if (loaded == null) {
                if (contentError != null) {
                    ContentFailureState(contentError, retryContent)
                } else {
                    Loading()
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                if (contentError != null) ContentFailureBanner(contentError, retryContent)
                Box(Modifier.weight(1f)) {
                val source = remember(mode) {
                    object : DictionarySource {
                        override suspend fun searchWords(
                            mode: StudyMode,
                            query: String,
                            limit: Int,
                            includeMature: Boolean,
                        ) = IosDesk.content.searchWords(mode, query, limit, includeMature)

                        override suspend fun words(
                            characterId: String,
                            includeMature: Boolean,
                        ) = IosDesk.content.words(mode, characterId, includeMature)

                        override suspend fun recentWordPractice(
                            mode: StudyMode,
                            limit: Int,
                            includeMature: Boolean,
                        ) = IosDesk.progress.recentWordPractice(mode, limit, includeMature)
                    }
                }
                DictionaryScreen(
                    mode = mode,
                    includeMatureContent = settings.includeMatureContent,
                    source = source,
                    initialQuery = argumentValue("-dictionary-query").orEmpty(),
                    characters = loaded,
                    speechEnabled = settings.readAloud,
                    onSpeak = speak,
                    onPracticeWord = { word -> openWord(word) },
                    onOpenCharacter = { id -> onPush("character/$id") },
                    onCopyText = { text -> Services.current.clipboard.copy(text) },
                    showTitle = false,
                    recentRevision = revision,
                )
                }
                }
            }
        }
        return
    }
    if (routeId == "review") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 1400.dp) {
            val loaded = characters
            if (loaded == null) {
                if (contentError != null) {
                    ContentFailureState(contentError, retryContent)
                } else {
                    Loading()
                }
            } else {
                val wantsResume = remember { IosDesk.consumeResumeReview() }
                val pending = IosDesk.pendingReviewIds
                // Capture the resume state once. Later saves from LearnScreen
                // must not rebuild the item list (and reset the session).
                val saved = remember(mode, settings.dayStartHour) {
                    IosDesk.progress.session(mode, settings.dayStartHour)
                }
                val resumeItems = remember(loaded, saved) {
                    saved?.itemIds.orEmpty().mapNotNull { id ->
                        loaded.firstOrNull { it.id == id }?.toLearnItem(
                            IosDesk.progress.stateFor(id)?.reps ?: 0,
                        )
                    }
                }
                val resumeOk = wantsResume &&
                    saved != null &&
                    resumeItems.size == saved.itemIds.size &&
                    saved.pending.all { it in resumeItems.indices }
                var resumeLost by remember { mutableStateOf(wantsResume && !resumeOk) }
                // The queue is fixed when the lesson starts. Editing a setting
                // mid-review (for example adding a meaning synonym) must not
                // rebuild it and reset the session to the first card.
                val sessionSettings = remember { settings }
                val items = remember(loaded, pending, resumeOk, resumeItems) {
                    if (resumeOk) {
                        resumeItems
                    } else {
                        loaded
                            .let { all ->
                                pending?.let { ids ->
                                    IosDesk.progress.sessionItems(
                                        all,
                                        sessionSettings,
                                        limit = 20,
                                        onlyIds = ids.toSet(),
                                    )
                                } ?: IosDesk.progress.dueCards(all, sessionSettings, limit = 20)
                            }
                            .map { entry ->
                                entry.toLearnItem(IosDesk.progress.stateFor(entry.id)?.reps ?: 0)
                            }
                    }
                }
                // A normal Study tap replaces any old saved lesson. A resumed
                // lesson keeps it. Effects run in composition order, so this
                // clear happens before LearnScreen saves its own first state.
                LaunchedEffect(Unit) {
                    IosDesk.pendingReviewIds = null
                    if (!resumeOk) IosDesk.progress.clearSession(mode)
                }
                var sessionXp by remember {
                    mutableIntStateOf(if (resumeOk) saved?.xpEarned ?: 0 else 0)
                }
                var sessionLevelUp by remember {
                    mutableStateOf(resumeOk && saved?.leveledUp == true)
                }
                var runXp by remember { mutableIntStateOf(0) }
                var baseXp by remember { mutableStateOf<Int?>(null) }
                var undoSignal by remember { mutableIntStateOf(0) }
                var lastUndo by remember { mutableStateOf<IosGradeUndo?>(null) }
                var showLeaveSession by remember { mutableStateOf(false) }
                val snackbar = remember { SnackbarHostState() }
                LaunchedEffect(settings.dayStartHour) {
                    // Capture the run total before the background scan so a
                    // grade that lands mid-scan is not subtracted twice.
                    val runAtCall = runXp
                    val total = IosDesk.progress.xpTotal(settings.dayStartHour)
                    val base = total - runAtCall
                    baseXp = base
                    if (PlayerStats.forXp(base + runXp).level > PlayerStats.forXp(base).level) {
                        sessionLevelUp = true
                    }
                }
                val saveFailures = IosDesk.progress.saveFailures
                LaunchedEffect(saveFailures) {
                    if (saveFailures > 0) {
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar(
                            message = "That grade did not save. Your progress file may be full.",
                        )
                    }
                }
                val reader = remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                Box(Modifier.fillMaxSize()) {
                    LearnScreen(
                        items = items,
                        mode = mode,
                        recommender = NoRecommender,
                        widthScale = settings.inkWidth.scale,
                        gridStyle = settings.gridStyle,
                        showStrokeNumbers = settings.showStrokeNumbers,
                        writingSize = settings.writingSize,
                        drawingTool = settings.drawingTool,
                        brush = settings.brush,
                        allowFinger = settings.allowFingerDrawing,
                        showCounters = settings.showCounters,
                        reduceMotion = effectiveReduceMotion(settings.reduceMotion),
                        pronunciationPractice = settings.pronunciationPractice,
                        meaningPractice = settings.meaningPractice,
                        writingPractice = settings.writingPractice,
                        reviewReasonsEnabled = settings.reviewReasonsEnabled,
                        memoryHooksEnabled = settings.memoryHooksEnabled,
                        revealWriting = settings.revealWriting,
                        revealPronunciation = settings.revealPronunciation,
                        revealMeaning = settings.revealMeaning,
                        meaningSynonyms = settings.meaningSynonyms,
                        courseCharacters = loaded,
                        onConfusion = { seen, wrote ->
                            IosDesk.progress.recordConfusion(seen, wrote)
                        },
                        onAddMeaningSynonym = { id, text ->
                            IosDesk.store.updateSettings { current ->
                                current.copy(
                                    meaningSynonyms =
                                        com.bassmd.bihua.settings.MeaningSanitizer.add(
                                            current.meaningSynonyms,
                                            id,
                                            text,
                                        ),
                                )
                            }
                        },
                        onRemoveMeaningSynonym = { id, text ->
                            IosDesk.store.updateSettings { current ->
                                current.copy(
                                    meaningSynonyms =
                                        com.bassmd.bihua.settings.MeaningSanitizer.remove(
                                            current.meaningSynonyms,
                                            id,
                                            text,
                                        ),
                                )
                            }
                        },
                        onlyAgainAndGood = settings.onlyAgainAndGood,
                        recognitionService = reader,
                        pinyinNumbers = settings.pinyinNumbers,
                        guideMode = settings.guideMode,
                        guideInRecall = settings.guideInRecall,
                        recallCue = settings.recallCue,
                        showHangulRomanization = settings.showHangulRomanization,
                        includeMatureContent = settings.includeMatureContent,
                        showGradeIntervals = settings.showGradeIntervals,
                        gradeIntervals = { item ->
                            if (!settings.showGradeIntervals) {
                                emptyMap()
                            } else {
                                val entry = loaded.firstOrNull { it.id == item.id }
                                val card = IosDesk.progress.stateFor(item.id)
                                val weights = entry?.let {
                                    settings.parametersFor(it.mode, it.glyphGroupId)
                                } ?: Fsrs7.DEFAULT_W
                                iosGradeIntervals(
                                    card = card,
                                    weights = weights,
                                    settings = settings,
                                    nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds(),
                                )
                            }
                        },
                        mnemonicMode = settings.mnemonicMode,
                        sessionOrder = settings.sessionOrder,
                        sessionProgress = settings.sessionProgress,
                        resume = if (resumeOk) saved else null,
                        onSessionChanged = { state ->
                            if (state.pending.isEmpty()) {
                                IosDesk.progress.clearSession(mode)
                            } else {
                                IosDesk.progress.saveSession(state)
                            }
                        },
                        onClose = { complete ->
                            if (complete) {
                                IosDesk.progress.clearSession(mode)
                                onPop()
                            } else {
                                showLeaveSession = true
                            }
                        },
                        xpEarned = sessionXp,
                        leveledUp = sessionLevelUp,
                        undoSignal = undoSignal,
                        onSpeak = speak,
                        speechEnabled = settings.readAloud,
                        onGrade = { item, grade, elapsedMs, task, strokes ->
                            val entry = loaded.firstOrNull { it.id == item.id }
                            if (entry != null) {
                                val outcome = IosDesk.progress.grade(
                                    entry = entry,
                                    grade = grade.ordinal + 1,
                                    settings = settings,
                                    task = task.name,
                                    elapsedMs = elapsedMs,
                                    strokes = strokes,
                                )
                                if (outcome.xpAwarded > 0) {
                                    sessionXp += outcome.xpAwarded
                                    runXp += outcome.xpAwarded
                                    val base = baseXp
                                    if (base != null &&
                                        PlayerStats.forXp(base + runXp).level >
                                        PlayerStats.forXp(base).level
                                    ) {
                                        sessionLevelUp = true
                                    }
                                }
                                lastUndo = outcome.undo
                                scope.launch {
                                    snackbar.currentSnackbarData?.dismiss()
                                    val action = snackbar.showSnackbar(
                                        message = "Grade saved",
                                        actionLabel = "Undo",
                                        withDismissAction = false,
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (action == SnackbarResult.ActionPerformed) {
                                        val token = lastUndo
                                        if (token != null && IosDesk.progress.undoGrade(token)) {
                                            if (token.xpAwarded > 0) {
                                                sessionXp =
                                                    (sessionXp - token.xpAwarded).coerceAtLeast(0)
                                                runXp =
                                                    (runXp - token.xpAwarded).coerceAtLeast(0)
                                                val base = baseXp
                                                sessionLevelUp = base != null &&
                                                    PlayerStats.forXp(base + runXp).level >
                                                    PlayerStats.forXp(base).level
                                            }
                                            lastUndo = null
                                            undoSignal++
                                        }
                                    }
                                }
                            }
                            IosDesk.sfx.play(IosSfx.Effect.GRADE)
                        },
                        onAddReason = { item, reason ->
                            IosDesk.progress.setLatestReason(item.id, reason)
                        },
                        onLoadMnemonic = { character ->
                            IosDesk.progress.mnemonic(mode.name, character)
                        },
                        palacePegs = IosDesk.progress.palacePegs(mode.name),
                        onSaveMnemonic = { entry -> IosDesk.progress.saveMnemonic(entry) },
                        onLoadMeta = { character -> IosDesk.content.meta(mode, character) },
                        onLoadWords = { item, mature ->
                            loaded.firstOrNull { it.id == item.id }?.words.orEmpty()
                                .filter { mature || !it.mature }
                        },
                        onLoadVariants = { character ->
                            IosDesk.content.variants(mode, character)
                        },
                    )
                    BihuaSnackbarHost(
                        hostState = snackbar,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 72.dp, start = 20.dp, end = 20.dp),
                    )
                }
                if (showLeaveSession) {
                    val leaveSheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { showLeaveSession = false },
                        sheetState = leaveSheet,
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                "Leave this session?",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                "Progress is saved. Graded cards keep their schedule, " +
                                    "and the rest of the queue can wait.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    showLeaveSession = false
                                    onPop()
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Resume later") }
                            OutlinedButton(
                                onClick = {
                                    showLeaveSession = false
                                    IosDesk.progress.clearSession()
                                    onPop()
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("End session") }
                            TextButton(
                                onClick = { showLeaveSession = false },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) { Text("Keep studying") }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                if (resumeLost) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { resumeLost = false },
                        title = { Text("Saved lesson") },
                        text = { Text("That saved lesson is no longer available.") },
                        confirmButton = {
                            TextButton(onClick = { resumeLost = false }) { Text("OK") }
                        },
                    )
                }
            }
        }
        return
    }

    if (routeId == "mnemonic") {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 1100.dp) {
            val revision = IosDesk.progress.revision
            val loaded = decorated.orEmpty()
            val pages = remember(revision, mode.name) {
                IosDesk.progress.mnemonics(mode.name)
            }
            val pegs = remember(revision, mode.name) {
                IosDesk.progress.palacePegs(mode.name)
            }
            MnemonicStudioScreen(
                mode = mode,
                characters = loaded,
                mnemonics = pages,
                palacePegs = pegs,
                memoryHooksEnabled = settings.memoryHooksEnabled,
                onMemoryHooksChange = { enabled ->
                    IosDesk.store.updateSettings { it.copy(memoryHooksEnabled = enabled) }
                },
                onSaveMnemonic = { entry ->
                    IosDesk.progress.saveMnemonic(entry)
                    IosDesk.sfx.play(IosSfx.Effect.POP)
                },
                onDeleteMnemonic = { character ->
                    IosDesk.progress.deleteMnemonic(mode.name, character)
                    IosDesk.sfx.play(IosSfx.Effect.TICK)
                },
                onSavePalacePeg = { peg ->
                    IosDesk.progress.savePalacePeg(peg)
                    IosDesk.sfx.play(IosSfx.Effect.ADD)
                },
                onDeletePalacePeg = { kind, label ->
                    IosDesk.progress.deletePalacePeg(mode.name, kind, label)
                    IosDesk.sfx.play(IosSfx.Effect.TICK)
                },
                onReorderPalacePegs = { kind, labels ->
                    IosDesk.progress.reorderPalacePegs(mode.name, kind, labels)
                },
                onOpenCharacter = { character ->
                    loaded.firstOrNull { it.character == character }?.let { entry ->
                        onPush("character/${entry.id}")
                    }
                },
                onPracticeCharacter = { character ->
                    loaded.firstOrNull { it.character == character }?.let { entry ->
                        onPush("practice/${entry.id}")
                    } ?: onSelectTab(IosRoute.PRACTICE.id)
                },
                onReviewCharacters = { wanted ->
                    val ids = loaded.filter { it.character in wanted }.map { it.id }
                    if (ids.isNotEmpty()) {
                        IosDesk.pendingReviewIds = ids
                        onPush("review")
                    }
                },
                loadMeta = { character -> IosDesk.content.meta(mode, character) },
                onClose = onPop,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        return
    }

    if (routeId?.startsWith("character/") == true) {
        val id = routeId.removePrefix("character/")
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            val entry = decorated?.firstOrNull { it.id == id }
            when {
                decorated == null -> Loading()
                entry != null -> IosCharacterDetailPage(
                    entry = entry,
                    mode = mode,
                    all = decorated.orEmpty(),
                    onOpenEntry = { next -> onPush("character/${next.id}") },
                    onPush = onPush,
                )
                else -> UnavailableRoute("That character is not in this course.", onPop)
            }
        }
        return
    }

    if (route == IosRoute.HOME && !settings.onboarded) {
        Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
            IosOnboardingScreen(
                settings = settings,
                profile = profile,
                initialPage = debugOnboardingPage(),
                supportsApplePencil = supportsApplePencil,
                onDone = { nextSettings, nextProfile, startTour ->
                    IosDesk.store.updateSettings { nextSettings }
                    IosDesk.store.updateProfile { nextProfile }
                    IosDesk.sfx.play(IosSfx.Effect.SESSION)
                    if (startTour) IosDesk.tourRequest += 1
                },
                onOpenDataSettings = { request ->
                    IosDesk.store.updateSettings {
                        request.applyTo(it, onboarded = true)
                    }
                    IosDesk.requestedSettingsSection = "data"
                    IosDesk.sfx.play(IosSfx.Effect.SESSION)
                    onSelectTab(IosRoute.SETTINGS.id)
                },
            )
        }
        return
    }

    if (route == IosRoute.HOME) {
        val loaded = decorated
        val raw = characters
        if (loaded == null || raw == null) {
            Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization) {
                if (contentError != null) {
                    ContentFailureState(contentError, retryContent)
                } else {
                    Loading()
                }
            }
            return
        }
        var showStudyTools by remember { mutableStateOf(false) }
        val studyEntries = IosDesk.studyLists.activeCharacters(loaded)
        val hiddenToday = settings.skippedIdsToday(settings.today())
        val suspendedEntries = loaded.filter { it.id in settings.suspendedIds }
        val skippedEntries = loaded.filter { it.id in hiddenToday && it.id !in settings.suspendedIds }
        val pinnedEntries = loaded.filter { it.id in settings.priorityIds }
        val studyMemoryLevels = remember(revision, studyEntries) {
            IosDesk.progress.memoryLevels(studyEntries.map { it.id })
        }
        LaunchedEffect(IosDesk.tourRequest) {
            if (IosDesk.tourRequest > 0) {
                IosDesk.tourRequest = 0
                IosDesk.startTour()
                onShowTour()
            }
        }
        val dismissTourInvite: () -> Unit = {
            IosDesk.store.updateSettings { it.copy(tourInviteDismissed = true) }
        }
        // XP is replayed from the stored reviews off the main thread. A home
        // visit never walks thousands of history rows during composition.
        val playerStats by produceState(PlayerStats.forXp(0), revision, settings.dayStartHour, mode) {
            value = PlayerStats.forXp(
                IosDesk.progress.xpTotal(settings.dayStartHour),
            )
        }
        val resumeSession = IosDesk.progress.session(mode, settings.dayStartHour)
        val endVacation: () -> Unit = {
            val nowMs = kotlin.time.Clock.System.now().toEpochMilliseconds()
            val elapsed = com.bassmd.bihua.settings.Vacation.elapsedMs(
                settings.vacationStartedAtMs,
                nowMs,
            )
            IosDesk.store.updateSettings {
                it.copy(
                    vacationStartedAtMs = 0L,
                    easeBackUntilMs = com.bassmd.bihua.settings.EaseBack.until(nowMs),
                )
            }
            if (elapsed > 0L) IosDesk.progress.shiftDueDates(elapsed)
        }
        // The native tour overlay sits above the tab bar, so it can walk into
        // Characters, Practice, and Settings without losing its spotlight.
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                if (contentError != null) {
                    ContentFailureBanner(contentError, retryContent)
                }
                Box(Modifier.weight(1f)) {
                    Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = 1100.dp) {
                com.bassmd.bihua.ui.HomeScreen(
                    profile = profile,
                    mode = mode,
                    characters = loaded,
                    playerStats = playerStats,
                    studyDays = studyDays,
                    newToday = (settings.dailyNewGoal - IosDesk.progress.learnedTodayCount(mode, settings.dayStartHour))
                        .coerceAtLeast(0)
                        .coerceAtMost(loaded.count { it.status == com.bassmd.bihua.content.StudyStatus.NEW }),
                    dailyGoal = settings.dailyNewGoal,
                    dueNow = IosDesk.progress.dueCount(raw, settings),
                    resumeSession = resumeSession,
                    onResumeSession = {
                        IosDesk.pendingReviewIds = null
                        IosDesk.requestResumeReview()
                        onPush("review")
                    },
                    onDiscardSession = {
                        resumeSession?.let { IosDesk.progress.clearSession(it.mode) }
                    },
                    vacationStartedAtMs = settings.vacationStartedAtMs,
                    easeBackUntilMs = settings.easeBackUntilMs,
                    onEndVacation = endVacation,
                    activity = activity,
                    today = today,
                    onOpenSettings = { onSelectTab(IosRoute.SETTINGS.id) },
                    onStudy = {
                        IosDesk.requestNewReview()
                        onPush("review")
                    },
                    onBrowse = { onSelectTab(IosRoute.CHARACTERS.id) },
                    studyList = studyEntries,
                    activeListName = IosDesk.studyLists.active?.name.orEmpty(),
                    onStudyList = {
                        IosDesk.requestNewReview()
                        IosDesk.pendingReviewIds = studyEntries.map { it.id }
                        onPush("review")
                    },
                    onOpenStudyLists = { onPush("lists") },
                    onDrill = {
                        if (studyEntries.isNotEmpty()) {
                            IosDesk.pendingDrillEntries = studyEntries
                            onPush("drill-list")
                        }
                    },
                    onPaper = {
                        if (studyEntries.isNotEmpty()) {
                            IosDesk.pendingPaperEntries = studyEntries
                            onPush("paper-list")
                        }
                    },
                    pinnedCount = pinnedEntries.size,
                    skippedCount = skippedEntries.size,
                    suspendedCount = suspendedEntries.size,
                    skippedIds = hiddenToday,
                    onOpenStudyTools = { showStudyTools = true },
                    onOpenQuest = { onPush("quest") },
                    showMnemonicPalace = true,
                    onOpenMnemonicPalace = {
                        showStudyTools = false
                        onPush("mnemonic")
                    },
                    onPractice = { onSelectTab(IosRoute.PRACTICE.id) },
                    onOpenCharacter = { entry -> onPush("character/${entry.id}") },
                    onPracticeWord = { word -> openWord(word) },
                    featuredWord = featured,
                    speechEnabled = settings.readAloud,
                    reduceMotion = effectiveReduceMotion(settings.reduceMotion),
                    onSpeak = speak,
                    showStudyTools = true,
                    showSpellQuest = true,
                    showTourInvite = !settings.tourInviteDismissed,
                    tourInvite = { compact ->
                        TourInviteCard(
                            onStart = {
                                // Hide the doorway before the overlay opens; on
                                // a short landscape screen it would push the
                                // Today card and its anchor below the fold.
                                dismissTourInvite()
                                IosDesk.startTour()
                                onShowTour()
                            },
                            onDismiss = dismissTourInvite,
                            reduceMotion = effectiveReduceMotion(settings.reduceMotion),
                            compact = compact,
                        )
                    },
                    lastBackupAtMs = settings.lastBackupAtMs,
                    onOpenBackup = {
                        IosDesk.requestedSettingsSection = "data"
                        onSelectTab(IosRoute.SETTINGS.id)
                    },
                    bottomClearance = IosTabChrome.bottomClearance,
                )
                    }
                }
            }
            if (showStudyTools) {
                StudyToolsSheet(
                    mode = mode,
                    studyList = studyEntries,
                    pinned = pinnedEntries,
                    skipped = skippedEntries,
                    suspended = suspendedEntries,
                    activeListName = IosDesk.studyLists.active?.name.orEmpty(),
                    memoryLevels = studyMemoryLevels,
                    onSetMemoryLevel = { entry, level ->
                        IosDesk.progress.setMemoryLevel(entry, level)
                    },
                    onStudyList = {
                        showStudyTools = false
                        IosDesk.pendingReviewIds = studyEntries.map { it.id }
                        onPush("review")
                    },
                    onDrillList = {
                        showStudyTools = false
                        IosDesk.pendingDrillEntries = studyEntries
                        onPush("drill-list")
                    },
                    onPaperList = {
                        showStudyTools = false
                        IosDesk.pendingPaperEntries = studyEntries
                        onPush("paper-list")
                    },
                    onRemoveFromStudyList = { entry ->
                        IosDesk.studyLists.active?.let { list ->
                            IosDesk.studyLists.remove(list.id, entry.id)
                        }
                    },
                    onClearStudyList = {
                        IosDesk.studyLists.active?.let { list ->
                            IosDesk.studyLists.clear(list.id)
                        }
                    },
                    onUnpin = { entry ->
                        IosDesk.store.updateSettings {
                            it.copy(priorityIds = it.priorityIds - entry.id)
                        }
                    },
                    onResume = { entry ->
                        IosDesk.store.updateSettings {
                            it.copy(skippedUntil = StudyTools.resume(it.skippedUntil, entry.id))
                        }
                    },
                    onResumeAll = {
                        val ids = skippedEntries.map { it.id }
                        IosDesk.store.updateSettings {
                            it.copy(skippedUntil = StudyTools.resumeAll(it.skippedUntil, ids))
                        }
                    },
                    onResumeSuspended = { entry ->
                        IosDesk.store.updateSettings {
                            it.copy(suspendedIds = it.suspendedIds - entry.id)
                        }
                    },
                    onResumeAllSuspended = {
                        val ids = suspendedEntries.map { it.id }.toSet()
                        IosDesk.store.updateSettings {
                            it.copy(suspendedIds = it.suspendedIds - ids)
                        }
                    },
                    onOpenCharacter = { entry ->
                        showStudyTools = false
                        onPush("character/${entry.id}")
                    },
                    onOpenStudyLists = {
                        showStudyTools = false
                        onPush("lists")
                    },
                    onOpenQuest = {
                        showStudyTools = false
                        onPush("quest")
                    },
                    onOpenMnemonicStudio = {
                        showStudyTools = false
                        onPush("mnemonic")
                    },
                    onOpenWorksheet = {
                        showStudyTools = false
                        onPush("worksheet")
                    },
                    onDismiss = { showStudyTools = false },
                )
            }
        }
        return
    }

    val tabMaxWidth = when (route) {
        IosRoute.SETTINGS -> 760.dp
        IosRoute.CHARACTERS, IosRoute.PROGRESS -> 1000.dp
        else -> 900.dp
    }
    Themed(settings.themeMode, pinyinNumbers = settings.pinyinNumbers, romanization = settings.showHangulRomanization, maxWidth = tabMaxWidth) {
        val loaded = decorated
        val raw = characters
        if (loaded == null && route != IosRoute.SETTINGS) {
            if (contentError != null) {
                ContentFailureState(contentError, retryContent)
            } else {
                Loading()
            }
            return@Themed
        }
        Column(Modifier.fillMaxSize()) {
            if (contentError != null && route != IosRoute.SETTINGS) {
                ContentFailureBanner(contentError, retryContent)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (route) {
            IosRoute.CHARACTERS -> {
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                CharactersOverviewScreen(
                    mode = mode,
                    characters = loaded.orEmpty(),
                    onOpen = { entry -> onPush("character/${entry.id}") },
                    recognitionService = reader,
                    brush = settings.brush,
                    allowFinger = settings.allowFingerDrawing,
                    onOpenDictionary = { onPush("dictionary") },
                    onBulkMarkKnown = { entries ->
                        if (entries.isNotEmpty()) {
                            IosDesk.progress.markKnown(
                                entries,
                                settings,
                                entries.mapTo(HashSet()) { it.id },
                            )
                        }
                    },
                    onBulkSuspend = { entries ->
                        if (entries.isNotEmpty()) {
                            val ids = entries.mapTo(HashSet()) { it.id }
                            IosDesk.store.updateSettings { current ->
                                current.copy(
                                    suspendedIds = current.suspendedIds + ids,
                                    skippedUntil = current.skippedUntil - ids,
                                )
                            }
                        }
                    },
                    onBulkReset = { entries ->
                        if (entries.isNotEmpty()) {
                            entries.forEach { IosDesk.progress.resetCharacter(it, settings) }
                            val ids = entries.mapTo(HashSet()) { it.id }
                            IosDesk.store.updateSettings { current ->
                                current.copy(
                                    priorityIds = current.priorityIds - ids,
                                    skippedUntil = current.skippedUntil - ids,
                                    suspendedIds = current.suspendedIds - ids,
                                )
                            }
                        }
                    },
                    detailPane = { entry, onSelectEntry ->
                        IosCharacterDetailPage(
                            entry = entry,
                            mode = mode,
                            all = loaded.orEmpty(),
                            onOpenEntry = onSelectEntry,
                            onPush = onPush,
                        )
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                    bottomClearance = IosTabChrome.bottomClearance,
                )
            }
            IosRoute.PRACTICE -> {
                val reader = androidx.compose.runtime.remember(onRequestInkCheck) {
                    IosInkReader(onRequestInkCheck, onRequestInkModel)
                }
                PracticeScreen(
                    mode = mode,
                    characters = loaded.orEmpty(),
                    widthScale = settings.inkWidth.scale,
                    gridStyle = settings.gridStyle,
                    showStrokeNumbers = settings.showStrokeNumbers,
                    writingSize = settings.writingSize,
                    drawingTool = settings.drawingTool,
                    brush = settings.brush,
                    allowFinger = settings.allowFingerDrawing,
                    pinyinNumbers = settings.pinyinNumbers,
                    guideMode = settings.guideMode,
                    recognitionService = reader,
                    includeMatureContent = settings.includeMatureContent,
                    onConfusion = { seen, wrote ->
                        IosDesk.progress.recordConfusion(seen, wrote)
                    },
                    onWorksheetPdf = { onPush("worksheet") },
                )
            }
            IosRoute.PROGRESS -> {
                val progressToday = settings.today()
                val range = runCatching { ProgressRange.valueOf(progressRangeName) }
                    .getOrDefault(ProgressRange.MONTH)
                val startDate = progressStartIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                val endDate = progressEndIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                val window = remember(range, startDate, endDate, progressToday, settings.dayStartHour) {
                    progressWindow(
                        preset = range,
                        customStart = startDate,
                        customEnd = endDate,
                        today = progressToday,
                        dayStartHour = settings.dayStartHour,
                    )
                }
                val progress = IosDesk.progress
                val hour = settings.dayStartHour
                val chars = loaded.orEmpty()
                // Compute the report off the main thread. At 400 days these
                // are full-history scans; doing them inside composition could
                // trip the watchdog on a slow device.
                val progressData by produceState(
                    IosProgressData(),
                    revision,
                    window,
                    hour,
                    mode,
                    chars,
                    settings,
                    progressToday,
                ) {
                    value = kotlinx.coroutines.withContext(
                        kotlinx.coroutines.Dispatchers.Default,
                    ) {
                        fun <T> safe(fallback: T, block: () -> T): T =
                            try {
                                block()
                            } catch (_: Exception) {
                                fallback
                            }
                        val calendarWindow = when {
                            window.isCustom -> window.days.coerceAtMost(366)
                            window.preset == ProgressRange.WEEK -> 7
                            window.preset == ProgressRange.MONTH -> 35
                            window.preset == ProgressRange.QUARTER -> 91
                            window.preset == ProgressRange.YEAR -> 365
                            else -> 0
                        }
                        val calendarActivity = safe(emptyList()) {
                            val days = progress.activity(
                                calendarWindow,
                                window.endDaysAgo,
                                hour,
                                mode,
                            )
                            if (calendarWindow == 0) days.takeLast(366) else days
                        }
                        IosProgressData(
                            rangeActivity = safe(emptyList()) {
                                progress.activity(window.days, window.endDaysAgo, hour, mode)
                            },
                            calendarActivity = calendarActivity,
                            streakDays = safe(0) {
                                studyStreak(progress.activity(0, 0, hour, mode))
                            },
                            history = safe(emptyList()) {
                                progress.learnedHistory(window.days, window.endDaysAgo, hour, mode)
                            },
                            gradeMix = safe(com.bassmd.bihua.progress.GradeMix(0, 0, 0, 0)) {
                                progress.gradeMix(window.startMs, window.endMs, mode)
                            },
                            taskStats = safe(emptyMap()) {
                                progress.taskStats(window.startMs, window.endMs, mode)
                            },
                            practiceTimeMs = safe(0L) {
                                progress.practiceTimeMs(window.startMs, window.endMs, mode)
                            },
                            writingPace = safe(null) {
                                progress.writingPace(window.startMs, window.endMs, mode)
                            },
                            previousWritingPace = safe(null) {
                                val startMs = window.startMs
                                if (window.allTime || startMs == null) {
                                    null
                                } else {
                                    progress.writingPace(
                                        startMs - window.days * 86_400_000L,
                                        startMs,
                                        mode,
                                    )
                                }
                            },
                            forecast = safe(emptyList()) {
                                progress.dueForecast(chars, settings, 14, progressToday, hour)
                            },
                            reviewedInRange = safe(emptyList()) {
                                progress.reviewedInRange(
                                    chars,
                                    window.startMs,
                                    window.endMs,
                                    mode = mode,
                                )
                            },
                            mistakes = safe(emptyList()) {
                                progress.recentMistakes(
                                    chars,
                                    window.startMs,
                                    window.endMs,
                                    mode = mode,
                                )
                            },
                            confusions = safe(emptyList()) {
                                progress.topConfusions(chars, 12)
                            },
                            recentlyLearned = safe(emptyList()) {
                                progress.recentlyLearned(
                                    chars,
                                    window.startMs,
                                    window.endMs,
                                    mode = mode,
                                )
                            },
                            memoryBuckets = safe(emptyList()) {
                                progress.memoryBuckets(chars)
                            },
                            averageInterval = safe(0f) { progress.averageInterval(chars) },
                        )
                    }
                }
                val rangeActivity = progressData.rangeActivity
                val calendarActivity = progressData.calendarActivity
                val streakDays = progressData.streakDays
                val history = progressData.history
                val gradeMix = progressData.gradeMix
                val taskStats = progressData.taskStats
                val practiceTimeMs = progressData.practiceTimeMs
                val writingPace = progressData.writingPace
                val previousWritingPace = progressData.previousWritingPace
                val forecast = progressData.forecast
                val reviewedInRange = progressData.reviewedInRange
                val mistakes = progressData.mistakes
                val confusions = progressData.confusions
                val recentlyLearned = progressData.recentlyLearned
                val memoryBuckets = progressData.memoryBuckets
                val averageInterval = progressData.averageInterval
                ProgressScreen(
                    mode = mode,
                    characters = chars,
                    activity = calendarActivity,
                    rangeActivity = rangeActivity,
                    window = window,
                    onRangeChange = { next ->
                        progressRangeName = next.name
                        progressStartIso = null
                        progressEndIso = null
                    },
                    onCustomRange = { start, end ->
                        progressRangeName = ProgressRange.CUSTOM.name
                        progressStartIso = start.toString()
                        progressEndIso = end.toString()
                    },
                    streakDays = streakDays,
                    today = progressToday,
                    forecast = forecast,
                    history = history,
                    mistakes = mistakes,
                    recent = recentlyLearned,
                    confusions = confusions,
                    memoryBuckets = memoryBuckets,
                    gradeMix = gradeMix,
                    averageInterval = averageInterval,
                    practiceTimeMs = practiceTimeMs,
                    writingPace = writingPace,
                    previousWritingPace = previousWritingPace,
                    taskStats = taskStats,
                    reviewedInRange = reviewedInRange,
                    onOpenCharacter = { entry -> onPush("character/${entry.id}") },
                    onReview = { onPush("review") },
                    onExportPdf = {
                        val data = progressPdfData(
                            window = window,
                            modeLabel = mode.label,
                            profileName = "",
                            generatedOn = progressToday,
                            characters = chars,
                            days = rangeActivity,
                            history = history,
                            gradeMix = gradeMix,
                            averageInterval = averageInterval,
                            practiceTimeMs = practiceTimeMs,
                            streakDays = streakDays,
                            writingPace = writingPace,
                            previousWritingPace = previousWritingPace,
                            taskStats = taskStats,
                            memoryBuckets = memoryBuckets,
                            touched = reviewedInRange,
                            mistakes = mistakes,
                            confusions = confusions,
                            recentlyLearned = recentlyLearned,
                        )
                        val text = kotlinx.serialization.json.Json { encodeDefaults = true }
                            .encodeToString(ProgressPdfData.serializer(), data)
                        val name = "bihua-progress-${progressToday}.json"
                        scope.launch {
                            val written = withContext(Dispatchers.Default) {
                                cleanupExports()
                                Services.current.files.writeBytes(
                                    name,
                                    text.encodeToByteArray(),
                                )
                            }
                            if (written) {
                                onRenderProgressPdf("${Services.current.files.filesDir}/$name")
                            }
                        }
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            IosRoute.SETTINGS -> {
                val weightsHost = remember(onShareFile) {
                    IosSettingsWeightHost(IosDesk.store, IosDesk.progress, onShareFile)
                }
                val knownHost = remember(loaded) {
                    object : SettingsKnownListHost {
                        override fun entries(): List<CharacterEntry> = loaded.orEmpty()

                        override fun pickText(onText: (String?) -> Unit) {
                            // XCUITest cannot drive the system Files picker, so
                            // the debug harness can hand the same text the
                            // picker would return. Release builds never set it.
                            // The launch-argument plumbing splits a real
                            // newline into separate argv entries, so the
                            // fixture uses a literal \n and is expanded here.
                            val fixture = argumentValue("-known-list-text")
                                ?.replace("\\n", "\n")
                            if (fixture != null) {
                                onText(fixture)
                                return
                            }
                            com.bassmd.bihua.platform.IosFileImport.pending = onText
                            onRequestFilePicker()
                        }

                        override suspend fun markKnown(ids: Set<String>): Boolean =
                            IosDesk.progress.markKnown(
                                loaded.orEmpty(),
                                IosDesk.store.settings,
                                ids,
                            )
                    }
                }
                val inkModelHost = androidx.compose.runtime.remember {
                    object : SettingsInkModelHost {
                        override fun status(mode: com.bassmd.bihua.content.StudyMode) =
                            IosInkModels.status(mode)

                        override suspend fun prepare(mode: com.bassmd.bihua.content.StudyMode) =
                            IosInkModels.prepare(mode)
                    }
                }
                SettingsScreen(
                    settings = settings,
                    profile = profile,
                    versionLabel = run {
                        val info = Services.current.info
                        "${info.versionName} (${info.versionCode})"
                    },
                    onSettingsChange = { next ->
                        IosDesk.store.updateSettings { next }
                    },
                    onProfileChange = { next ->
                        IosDesk.store.updateProfile { next }
                    },
                    onOpenStudyLists = { onPush("lists") },
                    onOpenPrivacy = {
                        Services.current.links.open("https://shadowsx3.github.io/bihua/privacy.html")
                    },
                    onOpenTerms = {
                        Services.current.links.open("https://shadowsx3.github.io/bihua/terms.html")
                    },
                    onOpenSupport = {
                        Services.current.links.open("https://shadowsx3.github.io/bihua/support.html")
                    },
                    onOpenAcknowledgements = { showAcknowledgements = true },
                    onStartOver = { IosDesk.progress.resetLearning() },
                    onExportBackup = { backupScope, report ->
                        scope.launch {
                            val stamp = today.toString()
                            val name = when (backupScope) {
                                SettingsBackupScope.EVERYTHING -> "bihua-backup-$stamp.json"
                                SettingsBackupScope.SETTINGS -> "bihua-settings-$stamp.json"
                                SettingsBackupScope.PROGRESS -> "bihua-progress-$stamp.json"
                            }
                            val text = withContext(Dispatchers.Default) {
                                when (backupScope) {
                                    SettingsBackupScope.EVERYTHING -> IosDesk.store.exportBackup(
                                        progressJson = IosDesk.progress.exportJson(),
                                        exportedAtEpochMs = kotlin.time.Clock.System.now().toEpochMilliseconds(),
                                        studyLists = IosDesk.studyLists.lists,
                                        activeStudyListId = IosDesk.studyLists.activeId,
                                    )
                                    SettingsBackupScope.SETTINGS -> IosDesk.store.exportBackup(
                                        progressJson = "",
                                        exportedAtEpochMs = kotlin.time.Clock.System.now().toEpochMilliseconds(),
                                        studyLists = IosDesk.studyLists.lists,
                                        activeStudyListId = IosDesk.studyLists.activeId,
                                    )
                                    SettingsBackupScope.PROGRESS -> IosDesk.progress.exportJson()
                                }
                            }
                            val written = withContext(Dispatchers.Default) {
                                cleanupExports()
                                Services.current.files.writeBytes(name, text.encodeToByteArray())
                            }
                            if (written) {
                                onShareFile("${Services.current.files.filesDir}/$name")
                                report("Backup ready. Choose where to save it in the share sheet.")
                            } else {
                                report("Could not write the backup file.")
                            }
                        }
                    },
                    onImportBackup = { report ->
                        report("Choose a Bihua backup file.")
                        com.bassmd.bihua.platform.IosFileImport.pending = { path ->
                            scope.launch {
                                val message = if (path == null) {
                                    "No backup chosen."
                                } else {
                                    withContext(Dispatchers.Default) {
                                        importBackupFile(path)
                                    } ?: "That file is not a Bihua backup."
                                }
                                report(message)
                                IosDesk.tourRequest += 1
                                onSelectTab(IosRoute.HOME.id)
                            }
                        }
                        onRequestFilePicker()
                    },
                    actions = SettingsActions(
                        onTestSound = { IosDesk.sfx.play(IosSfx.Effect.CHECK) },
                        onOpenReport = { onPush("report") },
                        knownList = knownHost,
                        supportsPressure = false,
                        supportsApplePencil = supportsApplePencil,
                        supportsSharedGlyphs = false,
                        notificationsBlocked =
                            IosReminders.permission == IosReminderPermission.DENIED,
                        onTestNotification = { report -> IosReminders.sendTest(report) },
                        onStartTour = {
                            IosDesk.tourRequest += 1
                            onSelectTab(IosRoute.HOME.id)
                        },
                        onOpenMnemonicPalace = { onPush("mnemonic") },
                        onOpenWorksheet = loaded?.let { { onPush("worksheet") } },
                        onVacationEnded = { elapsed ->
                            IosDesk.progress.shiftDueDates(elapsed)
                        },
                        onExportReviewCsv = { report ->
                            scope.launch {
                                // The CSV contains every course; resolve names for
                                // all of them, not just the one on screen.
                                val names = StudyMode.entries
                                    .flatMap { course ->
                                        runCatching { IosDesk.content.characters(course) }
                                            .getOrDefault(emptyList())
                                    }
                                    .associate { it.id to it.character }
                                val text = IosDesk.progress.reviewCsv(names, settings.dayStartHour)
                                val name = "bihua-reviews-${today}.csv"
                                val written = withContext(Dispatchers.Default) {
                                    cleanupExports()
                                    Services.current.files.writeBytes(
                                        name,
                                        text.encodeToByteArray(),
                                    )
                                }
                                if (written) {
                                    onShareFile("${Services.current.files.filesDir}/$name")
                                    report("Review history ready. Choose where to save it in the share sheet.")
                                } else {
                                    report("Could not write the review history.")
                                }
                            }
                        },
                        weights = weightsHost,
                        inkModel = inkModelHost,
                    ),
                    initialSection = IosDesk.requestedSettingsSection,
                    onInitialSectionOpened = { IosDesk.requestedSettingsSection = null },
                    modifier = Modifier.padding(bottom = 8.dp),
                    bottomClearance = IosTabChrome.bottomClearance,
                )
                if (showAcknowledgements) {
                    val info = Services.current.info
                    BihuaBackground(decorated = true) {
                        AcknowledgementsScreen(
                            title = "Third-party licences and sources",
                            versionLabel = "${info.versionName} (${info.versionCode})",
                            groups = acknowledgementGroups(includeAndroidRuntime = false),
                            documents = licenceDocuments() + LicenceDocument(
                                "CocoaPods acknowledgements (iOS)",
                                "Pods-acknowledgements.markdown",
                            ),
                            loadDocument = { file -> readLicenceText(file) },
                            onClose = { showAcknowledgements = false },
                        )
                    }
                }
            }
                IosRoute.HOME -> Unit
                }
            }
        }
        IosDesk.pendingListImport?.let { preview ->
            StudyListImportDialog(
                preview = preview,
                onName = { name ->
                    IosDesk.pendingListImport = preview.copy(name = name)
                },
                onDismiss = { IosDesk.pendingListImport = null },
                onConfirm = {
                    IosDesk.pendingListImport = null
                    val list = IosDesk.studyLists.importParsed(preview)
                    IosDesk.listNotice = if (list == null) {
                        "No characters or words from ${mode.label} were found in that file."
                    } else {
                        "${list.name} is ready."
                    }
                },
            )
        }
    }
}

private fun debugBackupPath(): String? {
    if (!Services.current.info.isDebug) return null
    val args = NSProcessInfo.processInfo.arguments
    val index = args.indexOf("-import-backup")
    if (index < 0) return null
    val chosen = args.getOrNull(index + 1) as? String
    return chosen ?: "${NSHomeDirectory()}/Documents/bihua-android-backup.zip"
}

/** Old share-sheet exports are copies of progress/settings; keep only the newest. */
private fun cleanupExports() {
    val dir = Services.current.files.filesDir
    val names = platform.Foundation.NSFileManager.defaultManager
        .contentsOfDirectoryAtPath(dir, error = null)
        ?.mapNotNull { it as? String }
        ?: return
    names.filter { name ->
        name.startsWith("bihua-backup-") ||
            name.startsWith("bihua-settings-") ||
            name.startsWith("bihua-progress-") ||
            name.startsWith("bihua-reviews-")
    }.forEach { name ->
        Services.current.files.delete(name)
    }
}

/**
 * Validates the whole file before writing, then applies progress first so a bad
 * progress document cannot leave settings half-restored. Returns null when the
 * bytes are not a Bihua backup.
 */
private fun importBackupFile(path: String): String? {
    val bytes = IosBackupFiles.readBytes(path)
        ?: return "Could not read that file."
    val imported: IosBackupImport = try {
        IosBackupFiles.decode(bytes)
    } catch (error: BackupException) {
        return error.message ?: BackupCodec.NOT_A_BACKUP
    } catch (error: Exception) {
        return "That file is not a Bihua backup."
    }
    val progressJson = imported.progressJson
    if (progressJson == null && imported.settings == null) return null
    if (progressJson != null && !IosDesk.progress.validateJson(progressJson)) {
        return "That backup's progress could not be read. Nothing was changed."
    }
    if (progressJson != null && !IosDesk.progress.importJson(progressJson)) {
        return "That backup's progress could not be read. Nothing was changed."
    }
    if (progressJson != null) {
        // Wait for the queued write: "Backup restored" must mean the file is on
        // disk, not just in memory.
        IosDesk.progress.flushBlocking()
    }
    if (imported.settings != null && imported.profile != null) {
        // Sanitize before the list store sees it: an older backup carries the
        // flat studyList and migrates it to a named list only in sanitized().
        val settings = imported.settings.sanitized()
        IosDesk.store.applyImported(settings, imported.profile)
        IosDesk.studyLists.replaceAll(settings.studyLists, settings.activeStudyListId)
    }
    // Restoring from another device must not leave this device's paused lesson
    // pointing at the old settings, matching Android's clearAll on import.
    IosDesk.progress.clearSession()
    val parts = buildList {
        if (imported.settings != null) add("settings and profile")
        if (imported.cardCount > 0) add("${imported.cardCount} cards")
        if (imported.reviewCount > 0) add("${imported.reviewCount} reviews")
        if (imported.listCount > 0) add("${imported.listCount} lists")
        if (progressJson != null && imported.cardCount == 0) add("progress")
    }
    val prefix = when (imported.source) {
        IosBackupSource.ANDROID_ARCHIVE, IosBackupSource.ANDROID_JSON -> "Android backup restored"
        IosBackupSource.IOS -> "Backup restored"
        IosBackupSource.PROGRESS -> "Progress and review history restored"
    }
    val ignored = imported.unsupported
        .distinct()
        .sorted()
        .take(6)
        .joinToString(", ")
    val more = (imported.unsupported.distinct().size - 6).coerceAtLeast(0)
    return buildString {
        append(prefix)
        if (parts.isNotEmpty()) append(": ").append(parts.joinToString(", "))
        append('.')
        if (ignored.isNotBlank()) {
            append(" Ignored: ").append(ignored)
            if (more > 0) append(" and $more more")
            append('.')
        }
    }
}

private fun iosGradeIntervals(
    card: IosCardState?,
    weights: FloatArray,
    settings: AppSettings,
    nowMs: Long,
): Map<Grade, String> {
    val elapsed = if (card == null) {
        0f
    } else {
        (nowMs - card.lastAtMs).coerceAtLeast(0L) / 86_400_000f
    }
    val retention = settings.desiredRetention.coerceIn(0.70f, 0.97f)
    val sbdWeights = settings.sbdParameters()
    return Grade.entries
        .filter { it.available(settings.onlyAgainAndGood) }
        .associateWith { grade ->
            val days = if (settings.memoryModel == MemoryModel.SBD) {
                if (card == null) {
                    Sbd7.firstReview(
                        grade = grade.ordinal + 1,
                        nowMs = nowMs,
                        desiredRetention = retention,
                        w = sbdWeights,
                    ).intervalDays
                } else {
                    Sbd7.review(
                        current = card.sbdMemory() ?: Sbd7.fromFsrs(card.fsrsMemory()),
                        grade = grade.ordinal + 1,
                        elapsedDays = elapsed,
                        nowMs = nowMs,
                        desiredRetention = retention,
                        w = sbdWeights,
                    ).intervalDays
                }
            } else {
                if (card == null) {
                    Fsrs7.firstReview(
                        grade = grade.toFsrs(),
                        nowMs = nowMs,
                        desiredRetention = retention,
                        w = weights,
                    ).intervalDays
                } else {
                    Fsrs7.review(
                        current = card.fsrsMemory(),
                        grade = grade.toFsrs(),
                        elapsedDays = elapsed,
                        nowMs = nowMs,
                        desiredRetention = retention,
                        w = weights,
                    ).intervalDays
                }
            }
            formatIosGradeInterval(
                if (grade == Grade.AGAIN) days.coerceAtLeast(1f / 1_440f) else days,
            )
        }
}

private fun formatIosGradeInterval(days: Float): String {
    val minutes = (days.coerceAtLeast(0f) * 1_440f).coerceAtLeast(1f)
    return when {
        minutes < 60f -> "${minutes.toInt()}m"
        days < 1f -> "${(minutes / 60f).toInt()}h"
        days < 30f -> "${days.toInt()}d"
        days < 365f -> "${(days / 30f).toInt()}mo"
        else -> {
            val years = days / 365f
            if (years < 10f) {
                val tenths = (years * 10f).toInt()
                "${tenths / 10}.${tenths % 10}y"
            } else {
                "${years.toInt()}y"
            }
        }
    }
}

private class IosSettingsWeightHost(
    private val store: IosSettingsStore,
    private val progress: IosProgressStore,
    private val share: (String) -> Unit,
) : SettingsWeightHost {
    override fun reviewCount(profile: String): Int =
        progress.reviewCount(profile, store.settings.shareIdenticalGlyphs)

    override fun totalReviewCount(): Int = progress.totalReviewCount()

    override fun trainingRows(shareAll: Boolean): List<FsrsTrainingRow> =
        progress.trainingRows(shareAll)

    override fun saveWeights(profile: String, weights: FloatArray, source: String) {
        val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
        store.updateSettings { current ->
            if (profile == AppSettings.SHARED_WEIGHTS) {
                current.copy(
                    fsrsWeights = weights.toList(),
                    fsrsWeightsSource = source,
                    fsrsWeightsUpdatedAtMs = now,
                )
            } else {
                current.copy(
                    fsrsProfiles = current.fsrsProfiles + (
                        profile to FsrsProfile(
                            weights = weights.toList(),
                            source = source,
                            updatedAtMs = now,
                        )
                        ),
                )
            }
        }
    }

    override fun saveSbdWeights(weights: FloatArray, source: String) {
        store.updateSettings {
            it.copy(
                sbdWeights = weights.toList(),
                sbdWeightsSource = source,
                sbdWeightsUpdatedAtMs = kotlin.time.Clock.System.now().toEpochMilliseconds(),
            )
        }
    }

    override fun clearWeights(profile: String) {
        store.updateSettings { current ->
            if (profile == AppSettings.SHARED_WEIGHTS) {
                current.copy(
                    fsrsWeights = emptyList(),
                    fsrsWeightsSource = "",
                    fsrsWeightsUpdatedAtMs = 0L,
                )
            } else {
                current.copy(fsrsProfiles = current.fsrsProfiles - profile)
            }
        }
    }

    override fun exportWeights(profile: String, report: (String) -> Unit) {
        val current = store.settings
        val custom = current.fsrsParameters(profile)
        val weights = custom ?: Fsrs7.DEFAULT_W
        val source = when (profile) {
            AppSettings.SHARED_WEIGHTS -> current.fsrsWeightsSource
            else -> current.fsrsProfiles[profile]?.source.orEmpty()
        }.ifBlank { if (custom != null) "Custom" else "Bihua defaults" }
        val text = FsrsWeights.format(
            weights = weights,
            source = source,
            reviews = reviewCount(profile),
        )
        val name = "bihua-fsrs-${profile.lowercase()}.json"
        if (Services.current.files.writeBytes(name, text.encodeToByteArray())) {
            share("${Services.current.files.filesDir}/$name")
            report("FSRS weights ready. Choose where to save them in the share sheet.")
        } else {
            report("Could not write the weights file.")
        }
    }
}

private fun argumentValue(flag: String): String? {
    val args = platform.Foundation.NSProcessInfo.processInfo.arguments
    val index = args.indexOf(flag)
    return if (index >= 0 && index + 1 < args.size) args[index + 1] as? String else null
}

/**
 * Screenshot helper only. `-onboarding-page 4` opens the app on the brush page
 * so the visual QA sweep can capture each real page without tapping through a
 * simulator by hand. Release builds ignore the flag.
 */
@OptIn(kotlin.experimental.ExperimentalNativeApi::class)
private fun debugOnboardingPage(): Int {
    if (!kotlin.native.Platform.isDebugBinary) return 0
    return argumentValue("-onboarding-page")?.toIntOrNull() ?: 0
}

@Composable
internal fun IosTourOverlay(
    onSelectTab: (String) -> Unit,
    onClose: () -> Unit,
) {
    val settings = IosDesk.store.settings
    BihuaTheme(themeMode = settings.themeMode) {
        GuidedTourOverlay(
            stepIndex = IosDesk.tourStep,
            reduceMotion = effectiveReduceMotion(settings.reduceMotion),
            steps = IOS_TOUR_STEPS,
            onNext = { IosDesk.moveTour(1, onSelectTab) },
            onBack = { IosDesk.moveTour(-1, onSelectTab) },
            onClose = {
                IosDesk.finishTour(onSelectTab)
                onClose()
            },
        )
    }
}

@Composable
private fun IosCharacterDetailPage(
    entry: CharacterEntry,
    mode: StudyMode,
    all: List<CharacterEntry>,
    onOpenEntry: (CharacterEntry) -> Unit,
    onPush: (String) -> Unit,
) {
    val settings = IosDesk.store.settings
    val note = IosDesk.progress.note(entry.id)
    val history = IosDesk.progress.history(entry.id).map {
        CharacterHistoryEntry(it.atMs, it.grade, it.task)
    }
    val meta by produceState<com.bassmd.bihua.content.CharacterMeta?>(
        initialValue = null,
        entry.character,
    ) {
        value = IosDesk.content.meta(mode, entry.character)
    }
    val mnemonic = IosDesk.progress.mnemonic(mode.name, entry.character)
    val characterSet = remember(all) { all.map { it.character }.toSet() }
    CharacterDetailOverviewScreen(
        entry = entry,
        note = note,
        history = history,
        meta = meta,
        mnemonic = mnemonic,
        palacePegs = IosDesk.progress.palacePegs(mode.name),
        inStudyList = IosDesk.studyLists.containsInActive(entry.id),
        pinned = entry.id in settings.priorityIds,
        skipped = settings.isSkipped(entry.id),
        suspended = entry.id in settings.suspendedIds,
        includeMature = settings.includeMatureContent,
        dayStartHour = settings.dayStartHour,
        onStrokeOrder = { onPush("stroke/${entry.id}") },
        onCompare = { onPush("compare/${entry.id}") },
        onPractice = { onPush("practice/${entry.id}") },
        onPaper = { onPush("paper/${entry.id}") },
        onDrill = { onPush("drill/${entry.id}") },
        onReview = {
            IosDesk.pendingReviewIds = listOf(entry.id)
            onPush("review")
        },
        onSaveNote = { text ->
            IosDesk.progress.saveNote(entry.id, text)
            IosDesk.sfx.play(IosSfx.Effect.POP)
        },
        onToggleStudyList = {
            val added = IosDesk.studyLists.toggle(entry.id)
            IosDesk.sfx.play(if (added) IosSfx.Effect.ADD else IosSfx.Effect.TICK)
        },
        onSetStatus = { status ->
            IosDesk.progress.setStatus(entry.id, status)
            IosDesk.sfx.play(IosSfx.Effect.TICK)
        },
        onTogglePin = {
            IosDesk.store.updateSettings {
                it.copy(priorityIds = StudyTools.setPriority(
                    it.priorityIds,
                    entry.id,
                    entry.id !in it.priorityIds,
                ))
            }
            IosDesk.sfx.play(IosSfx.Effect.TICK)
        },
        onSkip = {
            IosDesk.store.updateSettings {
                if (it.isSkipped(entry.id)) {
                    it.copy(skippedUntil = StudyTools.resume(it.skippedUntil, entry.id))
                } else {
                    it.copy(skippedUntil = StudyTools.skipToday(it.skippedUntil, entry.id, it.today()))
                }
            }
            IosDesk.sfx.play(IosSfx.Effect.TICK)
        },
        onSuspend = {
            IosDesk.store.updateSettings {
                it.withSuspended(entry.id, entry.id !in it.suspendedIds)
            }
            IosDesk.sfx.play(IosSfx.Effect.TICK)
        },
        onReset = {
            IosDesk.progress.resetCharacter(entry, settings)
            IosDesk.store.updateSettings {
                it.copy(
                    priorityIds = it.priorityIds - entry.id,
                    skippedUntil = it.skippedUntil - entry.id,
                    suspendedIds = it.suspendedIds - entry.id,
                )
            }
            IosDesk.sfx.play(IosSfx.Effect.TICK)
        },
        onMatureChange = { include ->
            IosDesk.store.updateSettings { it.copy(includeMatureContent = include) }
        },
        onOpenWord = { word ->
            IosDesk.pendingWords = null
            IosDesk.pendingWord = word
            onPush("word-practice")
        },
        onCopyText = { text -> Services.current.clipboard.copy(text) },
        onLoadMeta = { character -> IosDesk.content.meta(mode, character) },
        onLoadFamily = { character -> IosDesk.content.family(mode, character) },
        onSaveMnemonic = { saved -> IosDesk.progress.saveMnemonic(saved) },
        onOpenPalace = { onPush("mnemonic") },
        availableComponents = characterSet,
        onOpenComponent = { component ->
            all.firstOrNull { it.character == component && it.mode == mode }?.let(onOpenEntry)
        },
        onCompareFamily = { familyEntries ->
            val shown = familyEntries.take(4)
            if (shown.isNotEmpty()) {
                IosDesk.pendingCompareEntries = shown
                onPush("compare/${shown.first().id}")
            }
        },
    )
}

@Composable
private fun Themed(
    themeMode: ThemeMode,
    maxWidth: androidx.compose.ui.unit.Dp = 900.dp,
    pinyinNumbers: Boolean = false,
    romanization: Boolean = true,
    content: @Composable () -> Unit,
) {
    BihuaTheme(themeMode = themeMode) {
        CompositionLocalProvider(
            LocalPinyinNumbers provides pinyinNumbers,
            LocalHangulRomanization provides romanization,
        ) {
            BihuaBackground(decorated = true) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = maxWidth)
                            .fillMaxWidth(),
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * A route whose in-memory data disappeared (process death, a deleted list, or
 * a content change). It must never leave the learner on a spinner with no way
 * back.
 */
@Composable
private fun UnavailableRoute(message: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "This screen is no longer available.",
            style = MaterialTheme.typography.titleMedium,
            color = InkDark,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) { Text("Go back") }
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
