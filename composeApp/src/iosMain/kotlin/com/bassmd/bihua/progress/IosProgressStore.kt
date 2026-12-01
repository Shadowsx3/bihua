@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.DayActivity
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.fsrs.Fsrs7
import com.bassmd.bihua.fsrs.FsrsGrade
import com.bassmd.bihua.fsrs.FsrsMemory
import com.bassmd.bihua.fsrs.FsrsTrainingRow
import com.bassmd.bihua.learn.LearnSessionState
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import com.bassmd.bihua.spellbook.QuestProgressStore
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import com.bassmd.bihua.settings.currentLocalDate
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json

private sealed interface SaveWork {
    data class Write(
        val file: IosProgressFile,
        /** Session-only saves skip rotating the whole backup copy. */
        val rotateBackup: Boolean = true,
    ) : SaveWork
    data object Delete : SaveWork
}

/** The exact card row to put back when a grade is undone. */
data class IosGradeUndo(
    val cardId: String,
    val previousCard: IosCardState?,
    val xpAwarded: Int,
)

/** What a stored grade changed, so the caller can show XP and offer Undo. */
data class IosGradeOutcome(
    val xpAwarded: Int,
    val undo: IosGradeUndo,
)

/**
 * Progress for iOS, stored as one JSON document in Application Support. The
 * scheduler is the shared FSRS-7 and SBD implementation, and every card keeps
 * both states, so a grade here has the same meaning as on Android even though
 * the storage format is different.
 */
internal fun IosCardState.displayStatus(
    nowMs: Long = Clock.System.now().toEpochMilliseconds(),
): StudyStatus = when {
    knownProgress >= 2 -> StudyStatus.KNOWN
    lapses >= 5 -> StudyStatus.LEECH
    dueAtMs > 0L && dueAtMs <= nowMs -> StudyStatus.REVIEW
    else -> StudyStatus.LEARNING
}

class IosProgressStore(
    private val files: AppFiles = Services.current.files,
    /**
     * The app loads off the main thread and shows a loading state until
     * [ready] flips. Tests construct a store and read it on the next line, so
     * they load synchronously.
     */
    loadInBackground: Boolean = true,
) : QuestProgressStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /**
     * The load flags must be initialized before [file]: load() writes them,
     * and touching a not-yet-initialized Compose state crashes on Kotlin/
     * Native.
     */
    /** Bumped when a background write fails, so the session can report it. */
    var saveFailures by mutableStateOf(0)
        private set

    /** True once the first document has been read, parsed, and migrated. */
    var ready by mutableStateOf(false)
        private set

    /**
     * True when a progress file existed but neither it nor its backup could
     * be decoded. Saves are refused in that state so an empty in-memory
     * document cannot overwrite years of history.
     */
    private var loadFailed = false
    private var skipNextBackupRotation = false

    private var file by mutableStateOf(IosProgressFile())

    /**
     * Progress is written off the main thread. Bursts of grades and notes are
     * coalesced to the newest document: an older queued write notices that a
     * newer revision exists and skips serialization entirely. A flush joins
     * every queued write for app background/termination and for tests.
     */
    private val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val saveMutex = Mutex()
    private val saveJobs = mutableListOf<Job>()
    @Volatile private var saveGeneration = 0L

    /** Bumped on every write so Compose screens recompose against the new cards. */
    var revision by mutableStateOf(0)
        private set

    init {
        if (platform.Foundation.NSProcessInfo.processInfo.arguments.contains("-reset-progress")) {
            files.delete(FILE_NAME)
            files.delete(BACKUP_NAME)
            file = IosProgressFile()
            ready = true
        } else if (files.exists(FILE_NAME) || files.exists(BACKUP_NAME)) {
            // Reading, decoding, and a possible migration rewrite can take a
            // noticeable moment on a long history. Do it before the shell
            // renders screens that read cards, then publish the snapshot on
            // the main thread.
            if (!loadInBackground) {
                file = loadOrEmpty()
                ready = true
            } else {
                saveScope.launch {
                    val loaded = loadOrEmpty()
                    withContext(Dispatchers.Main) {
                        file = loaded
                        ready = true
                        revision += 1
                    }
                }
            }
        } else {
            // First run: there is nothing to read, so skip the spinner.
            ready = true
        }
    }

    /** Reading a damaged file must not take the app down with it. */
    private fun loadOrEmpty(): IosProgressFile = runCatching { load() }.getOrElse {
        loadFailed = true
        saveFailures += 1
        IosProgressFile()
    }

    val totalReviews: Int get() = file.cards.values.sumOf { it.history.size }

    /**
     * The ledger total for the current history, computed on a background
     * dispatcher. Home and Review call this from `produceState` or a
     * `LaunchedEffect`; they never scan histories during composition.
     */
    suspend fun xpTotal(
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
    ): Int {
        // Android's player XP is one global ledger across scripts; match it so
        // the same history gives the same level on both platforms.
        val snapshot = file.cards
        return withContext(Dispatchers.Default) {
            XpLedger.totalXp(
                cards = snapshot.map { (id, card) ->
                    // Reviews carry the course they were graded in; a card
                    // created before scoping falls back to its own mode.
                    val firstEvent = card.history.firstOrNull()
                    // A known-list import or a manual memory level creates the
                    // card without a review, so its first stored review is not
                    // the card's first review.
                    val existedBefore = firstEvent != null &&
                        card.firstAtMs > 0L &&
                        card.firstAtMs < firstEvent.atMs
                    XpCard(
                        reviews = card.history.map { XpReview(it.atMs, it.grade, it.xp) },
                        existedBeforeHistory = existedBefore,
                        knownDotsBefore = if (existedBefore) card.knownProgress else 0,
                    )
                },
                dayStartHour = dayStartHour,
            )
        }
    }

    /** Waits for every queued document to reach disk. */
    suspend fun flush() {
        while (true) {
            saveJobs.removeAll { it.isCompleted }
            val jobs = saveJobs.toList()
            if (jobs.isEmpty()) return
            jobs.forEach { it.join() }
        }
    }

    /** Flush path for app background/termination and for native tests. */
    fun flushBlocking() {
        runBlocking { flush() }
    }

    fun stateFor(id: String): IosCardState? = file.cards[id]?.takeIf { !it.cleared }

    /** Applies the saved scheduling state to the read-only content list. */
    fun decorate(characters: List<CharacterEntry>): List<CharacterEntry> = characters.map { entry ->
        val state = file.cards[entry.id]?.takeIf { !it.cleared }
        if (state == null) {
            entry
        } else {
            entry.copy(
                status = state.displayStatus(),
                knownProgress = state.knownProgress,
                note = state.note.ifBlank { file.notes[entry.id].orEmpty() },
            )
        }
    }

    fun dueCards(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        limit: Int = 60,
    ): List<CharacterEntry> = sessionItems(characters, settings, limit)

    /**
     * The Android session rules on iOS: skipped and suspended characters stay
     * out, pinned characters lead, and a list-scoped session keeps every list
     * character regardless of the new-card limit. The ordering itself comes
     * from the shared [SessionPlanner].
     */
    fun sessionItems(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        limit: Int = 60,
        onlyIds: Set<String>? = null,
    ): List<CharacterEntry> {
        val now = nowMs()
        val pool = characters.filter { scriptIncluded(it, settings) }
        val facts = pool.mapNotNull { entry ->
            cardFor(entry, settings)?.let { card ->
                entry.id to SessionCardFact(
                    dueAtMs = card.dueAtMs,
                    lastReviewAtMs = card.lastAtMs,
                    sLong = card.sLong,
                    sShort = card.sShort,
                    known = card.knownProgress >= 2,
                    leech = card.lapses >= 5,
                )
            }
        }.toMap()
        val byId = pool.associateBy { it.id }
        val learnedToday = newLearnedToday(pool, settings, now)
        return SessionPlanner.order(
            characters = pool,
            cards = facts,
            settings = settings,
            learnedNewToday = learnedToday,
            size = limit,
            nowMs = now,
            onlyIds = onlyIds,
        ).mapNotNull { byId[it] }
    }

    /**
     * The card the learner actually sees for a character. Native iOS cards use
     * the bare character id; shared glyph and legacy prefixed keys resolve
     * through the same fallback list as Android.
     */
    private fun cardFor(entry: CharacterEntry, settings: AppSettings): IosCardState? {
        val preferred = CardKey.preferred(entry, settings)
        file.cards[preferred]?.takeIf { !it.cleared }?.let { return it }
        file.cards[entry.id]?.takeIf { !it.cleared }?.let { return it }
        return file.cards["glyph:${entry.glyphGroupId}"]?.takeIf { !it.cleared }
    }

    /** Course of a stored card, falling back to the mode prefix of its id. */
    private fun modeOf(id: String, card: IosCardState): StudyMode? {
        card.mode.takeIf { it.isNotBlank() }?.let { name ->
            return StudyMode.entries.firstOrNull { it.name == name }
        }
        return modeFromId(id)
    }

    private fun modeFromId(id: String): StudyMode? {
        val prefix = id.substringBefore(':')
        return StudyMode.entries.firstOrNull { it.name == prefix }
    }

    /** The stored review's own course, or the card's when an older row has none. */
    private fun eventMode(event: IosReviewEvent, id: String, card: IosCardState): StudyMode? {
        event.mode.takeIf { it.isNotBlank() }?.let { name ->
            return StudyMode.entries.firstOrNull { it.name == name }
        }
        return modeOf(id, card)
    }

    private fun matchesMode(id: String, card: IosCardState, mode: StudyMode?): Boolean =
        mode == null || modeOf(id, card) == mode

    /**
     * Cards introduced in the current study day. This honours [AppSettings.dayStartHour]
     * and counts a shared glyph once, matching Android's daily new allowance.
     */
    fun newLearnedToday(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        nowMs: Long = nowMs(),
    ): Int {
        val learned = characters.mapNotNull { entry ->
            val card = cardFor(entry, settings) ?: return@mapNotNull null
            val shared = settings.effectiveSharing(entry.glyphGroupId)
            LearnedCard(
                cardId = if (shared) "glyph:${entry.glyphGroupId}" else "char:${entry.id}",
                mode = entry.mode,
                introducedAtMs = card.firstAtMs,
                shared = shared,
            )
        }
        return LearnedToday.count(
            cards = learned,
            nowMs = nowMs,
            dayStartHour = settings.dayStartHour,
            mode = characters.firstOrNull()?.mode,
            includeSharedGlyphs = settings.shareIdenticalGlyphs,
        )
    }

    /** Mirrors Android's script filters; kanji and Hanja always stay in the queue. */
    private fun scriptIncluded(entry: CharacterEntry, settings: AppSettings): Boolean {
        val code = entry.character.firstOrNull()?.code ?: return true
        return when (entry.mode) {
            StudyMode.JAPANESE -> when {
                code in 0x3040..0x309F -> settings.includeHiragana
                code in 0x30A0..0x30FF || code in 0xFF66..0xFF9D ->
                    settings.includeKatakana
                else -> true
            }
            StudyMode.KOREAN -> when {
                code in 0xAC00..0xD7AF ||
                    code in 0x1100..0x11FF ||
                    code in 0x3130..0x318F -> settings.includeHangul
                else -> true
            }
            else -> true
        }
    }

    fun dueCount(characters: List<CharacterEntry>, settings: AppSettings): Int {
        val now = nowMs()
        val skipped = settings.skippedIdsToday(settings.today())
        return characters.count { entry ->
            if (!scriptIncluded(entry, settings)) return@count false
            if (entry.id in skipped) return@count false
            val state = file.cards[entry.id]?.takeIf { !it.cleared }
            // A known or leech card that has come due is still offered by the
            // session planner, so the badge and the reminder must count it.
            state != null && state.dueAtMs <= now
        }
    }

    fun learnedTodayCount(
        mode: StudyMode? = null,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        nowMs: Long = nowMs(),
    ): Int {
        // Use the learner's day boundary, not the wall-clock date: before the
        // 4am rollover the study day is still yesterday.
        val day = DayBoundary.date(nowMs, dayStartHour).toEpochDays().toInt()
        return learnedOn(day, mode, dayStartHour)
    }

    @OptIn(ExperimentalTime::class)
    fun grade(
        entry: CharacterEntry,
        grade: Int,
        settings: AppSettings,
        task: String = "WRITE",
        elapsedMs: Long = 0L,
        strokes: Int = 0,
        nowMs: Long = Clock.System.now().toEpochMilliseconds(),
    ): IosGradeOutcome {
        val now = nowMs
        val stored = file.cards[entry.id]
        // A cleared card keeps its history but is a new lesson: scheduling,
        // known dots, and the first-review bonus start from scratch.
        val current = stored?.takeIf { !it.cleared }
        // A card created by a known-list import or a manual memory level has
        // no review yet but already carries a schedule. Treating reps == 0 as a
        // first review would throw that schedule away.
        val firstReview = current == null
        val today = DayBoundary.date(now, settings.dayStartHour)
        // Android's xp_log keeps one row per card and study day. A second grade
        // after the first today is practice and earns no XP.
        val rewardedToday = stored?.history?.any { event ->
            DayBoundary.date(event.atMs, settings.dayStartHour) == today
        } == true
        val xpAwarded = XpLedger.nextAward(
            grade = grade,
            firstReview = current == null,
            knownDotsBefore = current?.knownProgress ?: 0,
            alreadyRewardedToday = rewardedToday,
        )
        val fsrsGrade = when (grade) {
            1 -> FsrsGrade.AGAIN
            2 -> FsrsGrade.HARD
            3 -> FsrsGrade.GOOD
            else -> FsrsGrade.EASY
        }
        val retention = settings.desiredRetention.coerceIn(0.70f, 0.97f)
        val weights = settings.parametersFor(entry.mode, entry.glyphGroupId) ?: Fsrs7.DEFAULT_W
        val sbdWeights = settings.sbdParameters()
        val elapsedDays = if (current == null) {
            0f
        } else {
            ((now - current.lastAtMs).coerceAtLeast(0L) / 86_400_000f)
        }
        val fsrs = if (firstReview) {
            Fsrs7.firstReview(
                grade = fsrsGrade,
                nowMs = now,
                desiredRetention = retention,
                maxIntervalDays = 365,
                w = weights,
            )
        } else {
            Fsrs7.review(
                current = current!!.fsrsMemory(),
                grade = fsrsGrade,
                elapsedDays = elapsedDays,
                nowMs = now,
                desiredRetention = retention,
                maxIntervalDays = 365,
                w = weights,
            )
        }
        // SBD keeps its own state. A card created before SBD existed starts from
        // its FSRS memory, so the first SBD review does not throw the history away.
        val sbdBefore = when {
            firstReview -> null
            current.sbdMemory() != null -> current.sbdMemory()
            else -> com.bassmd.bihua.fsrs.Sbd7.fromFsrs(current.fsrsMemory())
        }
        val sbd = if (firstReview) {
            com.bassmd.bihua.fsrs.Sbd7.firstReview(
                grade = grade.coerceIn(1, 4),
                nowMs = now,
                desiredRetention = retention,
                maxIntervalDays = 365,
                w = sbdWeights,
            )
        } else {
            com.bassmd.bihua.fsrs.Sbd7.review(
                current = sbdBefore!!,
                grade = grade.coerceIn(1, 4),
                elapsedDays = elapsedDays,
                nowMs = now,
                desiredRetention = retention,
                maxIntervalDays = 365,
                w = sbdWeights,
            )
        }
        val intervalDays = if (settings.memoryModel == com.bassmd.bihua.settings.MemoryModel.SBD) {
            sbd.intervalDays
        } else {
            fsrs.intervalDays
        }
        val knownProgress = when {
            grade == 1 -> 0
            // Android advances a known dot on every non-Again grade, including
            // Hard. The XP ledger uses the same rule, so they must agree.
            else -> ((current?.knownProgress ?: 0) + 1).coerceAtMost(2)
        }
        val status = when {
            grade == 1 && (current?.lapses ?: 0) >= 3 -> StudyStatus.LEECH
            grade == 1 -> StudyStatus.LEARNING
            knownProgress >= 2 -> StudyStatus.KNOWN
            else -> StudyStatus.REVIEW
        }
        val event = IosReviewEvent(
            atMs = now,
            grade = grade,
            task = task,
            intervalDays = intervalDays,
            elapsedMs = elapsedMs.coerceAtLeast(0L),
            strokes = strokes.coerceAtLeast(0),
            xp = xpAwarded,
            mode = entry.mode.name,
        )
        val next = (current ?: IosCardState(
            id = entry.id,
            mode = entry.mode.name,
            firstAtMs = now,
        )).copy(
            mode = current?.mode?.takeIf { it.isNotBlank() } ?: entry.mode.name,
            status = status,
            reps = (current?.reps ?: 0) + 1,
            lapses = (current?.lapses ?: 0) + if (grade == 1) 1 else 0,
            sLong = fsrs.memory.sLong,
            sShort = fsrs.memory.sShort,
            difficulty = fsrs.memory.difficulty,
            sbdActive = true,
            sbdLogS = sbd.memory.logS,
            sbdGradeIndex = sbd.memory.gradeIndex,
            sbdN = sbd.memory.n,
            dueAtMs = if (grade == 1) {
                maxOf(now + (intervalDays * 86_400_000f).toLong(), now + 60_000L)
            } else {
                now + (intervalDays * 86_400_000f).toLong()
            },
            lastAtMs = now,
            firstAtMs = current?.firstAtMs?.takeIf { it > 0 } ?: now,
            knownProgress = knownProgress,
            cleared = false,
            history = stored?.history.orEmpty() + event,
        )
        file = file.copy(cards = file.cards + (entry.id to next))
        revision += 1
        save()
        return IosGradeOutcome(
            xpAwarded = xpAwarded,
            undo = IosGradeUndo(
                cardId = entry.id,
                // Restore the whole stored row, including a cleared card's
                // retained history; current is null for a cleared placement.
                previousCard = stored,
                xpAwarded = xpAwarded,
            ),
        )
    }

    /**
     * Reverses one grade exactly like Android's undoReview: the previous card
     * row comes back, a first review removes the card, and the day's XP award
     * disappears with the review event.
     */
    fun undoGrade(undo: IosGradeUndo): Boolean {
        if (file.cards[undo.cardId] == null) return false
        val cards = file.cards - undo.cardId
        file = file.copy(
            cards = undo.previousCard?.let { cards + (undo.cardId to it) } ?: cards,
        )
        revision += 1
        save()
        return true
    }

    /** Records a completed free word practice. Never creates a card or XP. */
    fun recordWordPractice(mode: StudyMode, word: WordContext) {
        val key = "${mode.name}\u0000${word.word}"
        val current = file.wordPractice[key]
        val next = IosWordPractice(
            mode = mode.name,
            word = word.word,
            reading = word.reading,
            meaning = word.meaning,
            practicedAtMs = nowMs(),
            completions = (current?.completions ?: 0) + 1,
            mature = word.mature,
        )
        file = file.copy(wordPractice = file.wordPractice + (key to next))
        revision += 1
        save()
    }

    /** Recent completed words for one script, newest first. */
    fun recentWordPractice(
        mode: StudyMode,
        limit: Int = 6,
        includeMature: Boolean = false,
    ): List<WordPracticeEntry> = file.wordPractice.values
        .asSequence()
        .filter { it.mode == mode.name && (includeMature || !it.mature) }
        .sortedByDescending { it.practicedAtMs }
        .take(limit)
        .map { entry ->
            WordPracticeEntry(
                word = entry.word,
                reading = entry.reading,
                meaning = entry.meaning,
                practicedAtMs = entry.practicedAtMs,
                completions = entry.completions,
                mature = entry.mature,
            )
        }
        .toList()

    /** Deletes the local progress document. Settings stay untouched. */
    fun clear() {
        // A corrupt file must not keep the store read-only after an explicit
        // reset: drop both the primary and the rotation.
        loadFailed = false
        skipNextBackupRotation = false
        file = IosProgressFile()
        revision += 1
        enqueue(SaveWork.Delete)
    }

    /**
     * Clears every card and review while keeping what the Android reset keeps:
     * notes, study lists, spells, and settings. Word practice is progress, so it
     * is cleared with the schedule.
     */
    fun resetLearning() {
        // Start over must not rotate the old history into the backup where a
        // later bad write could resurrect it.
        runCatching { files.delete(FILE_NAME) }
        runCatching { files.delete(BACKUP_NAME) }
        loadFailed = false
        skipNextBackupRotation = true
        val notes = file.notes + file.cards.mapValues { it.value.note }
            .filterValues { it.isNotBlank() }
        file = IosProgressFile(
            mnemonics = file.mnemonics,
            palace = file.palace,
            notes = notes,
            questMet = file.questMet,
            questChapter = file.questChapter,
        )
        revision += 1
        save()
    }

    /** Review rows for a local FSRS or SBD fit, oldest first. */
    fun trainingRows(shareAll: Boolean = false): List<FsrsTrainingRow> = buildList {
        file.cards.forEach { (id, card) ->
            val profile = if (shareAll || id.startsWith("glyph:")) {
                AppSettings.SHARED_WEIGHTS
            } else {
                id.substringBefore(':')
            }
            card.history.forEach { event ->
                add(
                    FsrsTrainingRow(
                        cardId = id,
                        atMs = event.atMs,
                        grade = event.grade.coerceIn(1, 4),
                        profile = profile,
                    ),
                )
            }
        }
    }.sortedBy { it.atMs }

    /** Count for one weight profile without allocating the training rows. */
    fun reviewCount(profile: String, shareAll: Boolean = false): Int =
        file.cards.entries.sumOf { (id, card) ->
            val rowProfile = if (shareAll || id.startsWith("glyph:")) {
                AppSettings.SHARED_WEIGHTS
            } else {
                id.substringBefore(':')
            }
            if (rowProfile == profile) card.history.size else 0
        }

    fun totalReviewCount(): Int = file.cards.values.sumOf { it.history.size }

    /** Every graded review as CSV, for a spreadsheet or a personal archive. */
    fun reviewCsv(
        names: Map<String, String> = emptyMap(),
        dayStartHour: Int = 4,
    ): String {
        val out = StringBuilder(
            "reviewed_at,character,character_id,grade,interval_days,elapsed_ms,task,study_day\n",
        )
        file.cards.forEach { (id, card) ->
            val character = names[id].orEmpty().replace(",", " ")
            card.history.sortedBy { it.atMs }.forEach { event ->
                out.append(Instant.fromEpochMilliseconds(event.atMs)).append(',')
                    .append(character).append(',')
                    .append(id.replace(",", " ")).append(',')
                    .append(event.grade).append(',')
                    .append(event.intervalDays).append(',')
                    .append(event.elapsedMs).append(',')
                    .append(event.task).append(',')
                    .append(
                        com.bassmd.bihua.settings.DayBoundary.date(
                            event.atMs,
                            dayStartHour,
                        ),
                    ).append('\n')
            }
        }
        return out.toString()
    }

    /**
     * Moves every due date and last-review time forward by the vacation length.
     * The history timestamps stay as they happened, so the memory model does not
     * mistake the pause for a long interval.
     */
    fun shiftDueDates(byMs: Long) {
        if (byMs <= 0L) return
        file = file.copy(
            cards = file.cards.mapValues { (_, card) ->
                card.copy(
                    dueAtMs = if (card.dueAtMs > 0L) card.dueAtMs + byMs else 0L,
                    lastAtMs = if (card.lastAtMs > 0L) card.lastAtMs + byMs else 0L,
                )
            },
        )
        revision += 1
        save()
    }

    fun exportJson(): String = json.encodeToString(IosProgressFile.serializer(), file)

    fun validateJson(text: String): Boolean = runCatching {
        val decoded = json.decodeFromString(IosProgressFile.serializer(), text)
        decoded.version <= IosProgressFile.CURRENT_VERSION
    }.getOrDefault(false)

    fun importJson(text: String): Boolean = runCatching {
        val decoded = json.decodeFromString(IosProgressFile.serializer(), text)
        // A document from a newer build may contain fields this one would
        // drop on the next save; refuse it instead of downgrading silently.
        if (decoded.version > IosProgressFile.CURRENT_VERSION) return false
        val shape = if (decoded.version < IosProgressFile.CURRENT_VERSION) {
            decoded.copy(
                version = IosProgressFile.CURRENT_VERSION,
                palace = decoded.palace.mapValues { (_, pegs) -> normalizePalaceOrder(pegs) },
            )
        } else {
            decoded
        }
        if (loadFailed) {
            // Import is an explicit replacement; quarantine the unreadable
            // files so the new document can be written.
            runCatching { files.delete(FILE_NAME) }
            runCatching { files.delete(BACKUP_NAME) }
            loadFailed = false
            skipNextBackupRotation = false
        }
        file = normalizeModes(shape)
        revision += 1
        save()
        true
    }.getOrDefault(false)

    fun note(id: String): String =
        file.cards[id]?.note?.takeIf { it.isNotBlank() } ?: file.notes[id].orEmpty()

    fun setStatus(id: String, status: StudyStatus) {
        val current = file.cards[id] ?: IosCardState(id = id, mode = modeFromId(id)?.name.orEmpty())
        val now = nowMs()
        val known = status == StudyStatus.KNOWN
        val placed = if (known) {
            current.copy(
                cleared = false,
                status = StudyStatus.KNOWN,
                knownProgress = 2,
                dueAtMs = maxOf(current.dueAtMs, now + 30L * 86_400_000L),
                lastAtMs = current.lastAtMs.takeIf { it > 0L } ?: now,
                firstAtMs = current.firstAtMs.takeIf { it > 0L } ?: now,
                sLong = current.sLong.takeIf { it > 0f } ?: 30f,
                sShort = current.sShort.takeIf { it > 0f } ?: 24f,
                difficulty = current.difficulty.takeIf { it > 0f } ?: 5f,
            )
        } else {
            current.copy(
                status = status,
                knownProgress = if (status == StudyStatus.LEARNING) 0 else current.knownProgress,
                dueAtMs = if (status == StudyStatus.LEARNING) 0L else current.dueAtMs,
            )
        }
        file = file.copy(cards = file.cards + (id to placed))
        revision += 1
        save()
    }

    /** The manual level implied by a card's stability, like Android's bucket. */
    fun memoryLevel(id: String): MemoryLevel? {
        val stability = file.cards[id]?.takeIf { !it.cleared }?.sLong ?: return null
        return when {
            stability < 5f -> MemoryLevel.SHAKY
            stability < 20f -> MemoryLevel.FAIR
            stability < 60f -> MemoryLevel.SOLID
            else -> MemoryLevel.STRONG
        }
    }

    fun memoryLevels(ids: Collection<String>): Map<String, MemoryLevel> =
        ids.mapNotNull { id -> memoryLevel(id)?.let { id to it } }.toMap()

    /**
     * Places a card at a representative stability for the level the learner
     * picked. It writes no review event and awards no XP, exactly like Android.
     * Clearing the level removes the placement; the paid reviews stay, so the
     * character becomes a new lesson without losing its XP.
     */
    fun setMemoryLevel(entry: CharacterEntry, level: MemoryLevel?) {
        val current = file.cards[entry.id]
        val next = if (level == null) {
            current ?: return
        } else {
            val now = nowMs()
            val stability = level.stabilityDays
            (current ?: IosCardState(id = entry.id, mode = entry.mode.name)).copy(
                mode = current?.mode?.takeIf { it.isNotBlank() } ?: entry.mode.name,
                cleared = false,
                status = current?.status ?: StudyStatus.REVIEW,
                sLong = stability,
                sShort = stability * 0.8f,
                difficulty = 5f,
                dueAtMs = now + (stability * 86_400_000f).toLong(),
                lastAtMs = now,
                firstAtMs = current?.firstAtMs?.takeIf { it > 0L } ?: now,
                knownProgress = level.knownDots,
            )
        }
        val placed = if (level == null) {
            next.copy(
                cleared = true,
                status = StudyStatus.NEW,
                reps = 0,
                sLong = 0f,
                sShort = 0f,
                difficulty = 0f,
                sbdActive = false,
                sbdLogS = 0f,
                sbdGradeIndex = 0f,
                sbdN = 0f,
                dueAtMs = 0L,
                lastAtMs = 0L,
                firstAtMs = 0L,
                knownProgress = 0,
            )
        } else {
            next
        }
        file = file.copy(cards = file.cards + (entry.id to placed))
        revision += 1
        save()
    }

    /**
     * Marks characters from a known-list import in one pass. The cards arrive
     * across 10 to 45 days with the same stable placement Android uses, so the
     * import never becomes one giant due day. No review event or XP is written.
     */
    fun markKnown(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        ids: Set<String>,
        nowMs: Long = nowMs(),
    ): Boolean {
        val targets = characters.filter { it.id in ids }
        if (targets.isEmpty()) return false
        val offsets = KnownImport.assignDays(targets)
        val cards = HashMap(file.cards)
        targets.forEach { character ->
            val offset = offsets.getValue(character.id)
            val stability = KnownImport.stabilityDays(character, offset)
            val memory = FsrsMemory(sLong = stability, sShort = stability * 0.8f, difficulty = 5f)
            val sbd = com.bassmd.bihua.fsrs.Sbd7.fromFsrs(memory)
            cards[character.id] = (cards[character.id] ?: IosCardState(
                id = character.id,
                mode = character.mode.name,
            )).copy(
                mode = cards[character.id]?.mode?.takeIf { it.isNotBlank() }
                    ?: character.mode.name,
                cleared = false,
                status = StudyStatus.KNOWN,
                reps = 0,
                lapses = 0,
                sLong = memory.sLong,
                sShort = memory.sShort,
                difficulty = memory.difficulty,
                sbdActive = true,
                sbdLogS = sbd.logS,
                sbdGradeIndex = sbd.gradeIndex,
                sbdN = sbd.n,
                dueAtMs = KnownImport.dueAtMs(nowMs, offset),
                lastAtMs = nowMs,
                firstAtMs = nowMs,
                knownProgress = 2,
            )
        }
        file = file.copy(cards = cards)
        revision += 1
        save()
        return true
    }

    fun saveNote(id: String, note: String) {
        val clean = note.take(2_000)
        val current = file.cards[id]
        // A note must not create a card. A phantom card with no review became a
        // permanently due character that could never arrive as a new lesson.
        file = if (current == null) {
            file.copy(
                notes = if (clean.isBlank()) file.notes - id else file.notes + (id to clean),
            )
        } else {
            file.copy(
                cards = file.cards + (id to current.copy(note = clean)),
                notes = if (clean.isBlank()) file.notes - id else file.notes + (id to clean),
            )
        }
        revision += 1
        save()
    }

    fun history(id: String): List<IosReviewEvent> =
        file.cards[id]?.history.orEmpty().asReversed()

    fun activity(
        days: Int = 35,
        endDaysAgo: Int = 0,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        mode: StudyMode? = null,
    ): List<DayActivity> {
        val endDate = DayBoundary.date(nowMs(), dayStartHour)
            .minus(endDaysAgo.coerceAtLeast(0), DateTimeUnit.DAY)
        val allTime = days <= 0
        val firstDate = if (allTime) null else endDate.minus(days - 1, DateTimeUnit.DAY)
        val startMs = firstDate?.let { DayBoundary.startMs(it, dayStartHour) }
        val endMs = DayBoundary.startMs(endDate.plus(1, DateTimeUnit.DAY), dayStartHour)
        val reviews = mutableMapOf<LocalDate, Int>()
        val learned = mutableMapOf<LocalDate, Int>()
        file.cards.forEach { (id, card) ->
            if (!matchesMode(id, card, mode)) return@forEach
            card.history.forEach { event ->
                if (event.atMs >= (startMs ?: Long.MIN_VALUE) && event.atMs < endMs &&
                    (mode == null || eventMode(event, id, card) == mode)
                ) {
                    val day = DayBoundary.date(event.atMs, dayStartHour)
                    reviews[day] = (reviews[day] ?: 0) + 1
                }
            }
            if (card.firstAtMs > 0 &&
                card.firstAtMs >= (startMs ?: Long.MIN_VALUE) &&
                card.firstAtMs < endMs
            ) {
                val day = DayBoundary.date(card.firstAtMs, dayStartHour)
                learned[day] = (learned[day] ?: 0) + 1
            }
        }
        val startDate = if (allTime) {
            (reviews.keys + learned.keys).minOrNull() ?: endDate
        } else {
            firstDate!!
        }
        return daysBetween(startDate, endDate).map { date ->
            DayActivity(
                date = date,
                reviewed = reviews[date] ?: 0,
                learned = learned[date] ?: 0,
            )
        }
    }

    /** Cumulative characters learned per study day, for the growth chart. */
    fun learnedHistory(
        days: Int = 120,
        endDaysAgo: Int = 0,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        mode: StudyMode? = null,
    ): List<DayActivity> {
        val endDate = DayBoundary.date(nowMs(), dayStartHour)
            .minus(endDaysAgo.coerceAtLeast(0), DateTimeUnit.DAY)
        val allTime = days <= 0
        val firstDate = if (allTime) null else endDate.minus(days - 1, DateTimeUnit.DAY)
        val startMs = firstDate?.let { DayBoundary.startMs(it, dayStartHour) }
        val endMs = DayBoundary.startMs(endDate.plus(1, DateTimeUnit.DAY), dayStartHour)
        val perDay = mutableMapOf<LocalDate, Int>()
        var running = if (startMs == null) {
            0
        } else {
            file.cards.entries.count { (id, card) ->
                matchesMode(id, card, mode) && card.firstAtMs in 1 until startMs
            }
        }
        file.cards.forEach { (id, card) ->
            if (!matchesMode(id, card, mode)) return@forEach
            if (card.firstAtMs > 0 && card.firstAtMs >= (startMs ?: Long.MIN_VALUE) && card.firstAtMs < endMs) {
                val day = DayBoundary.date(card.firstAtMs, dayStartHour)
                perDay[day] = (perDay[day] ?: 0) + 1
            }
        }
        val startDate = if (allTime) perDay.keys.minOrNull() ?: endDate else firstDate!!
        return daysBetween(startDate, endDate).map { date ->
            val learned = perDay[date] ?: 0
            running += learned
            DayActivity(date = date, reviewed = running, learned = learned)
        }
    }

    fun gradeMix(fromMs: Long?, toMs: Long, mode: StudyMode? = null): GradeMix {
        var again = 0
        var hard = 0
        var good = 0
        var easy = 0
        forEachEvent(fromMs, toMs, mode) { event ->
            when (event.grade) {
                1 -> again++
                2 -> hard++
                3 -> good++
                else -> if (event.grade >= 4) easy++
            }
        }
        return GradeMix(again = again, hard = hard, good = good, easy = easy)
    }

    fun taskStats(fromMs: Long?, toMs: Long, mode: StudyMode? = null): Map<String, TaskStat> {
        val counts = LinkedHashMap<String, MutableList<Int>>()
        forEachEvent(fromMs, toMs, mode) { event ->
            val row = counts.getOrPut(event.task.ifBlank { "WRITE" }) { mutableListOf(0, 0, 0) }
            row[0] = row[0] + 1
            if (event.grade > 1) row[1] = row[1] + 1
            row[2] = row[2] + event.grade
        }
        return counts.mapValues { (_, row) ->
            TaskStat(
                reviews = row[0],
                passed = row[1],
                averageGrade = if (row[0] == 0) 0f else row[2].toFloat() / row[0],
            )
        }
    }

    /** Total time spent inside graded recalls in the window. */
    fun practiceTimeMs(fromMs: Long?, toMs: Long, mode: StudyMode? = null): Long {
        var total = 0L
        forEachEvent(fromMs, toMs, mode) { event -> total += event.elapsedMs.coerceAtLeast(0L) }
        return total
    }

    /** Stroke-weighted writing pace, or null until real stroke timings exist. */
    fun writingPace(fromMs: Long?, toMs: Long, mode: StudyMode? = null): WritingPace? {
        var strokes = 0
        var elapsed = 0L
        forEachEvent(fromMs, toMs, mode) { event ->
            if (event.task == "WRITE" && event.strokes > 0 && event.elapsedMs > 0) {
                strokes += event.strokes
                elapsed += event.elapsedMs
            }
        }
        return WritingPace(strokes, elapsed).takeIf { it.msPerStroke != null }
    }

    /** Mean FSRS stability across the cards these characters have. */
    fun averageInterval(characters: List<CharacterEntry>): Float {
        val intervals = characters.mapNotNull { file.cards[it.id]?.sLong?.takeIf { s -> s > 0f } }
        return if (intervals.isEmpty()) 0f else intervals.average().toFloat()
    }

    fun reviewedInRange(
        characters: List<CharacterEntry>,
        fromMs: Long?,
        toMs: Long,
        limit: Int = 24,
        mode: StudyMode? = null,
    ): List<CharacterEntry> {
        val latest = mutableMapOf<String, Long>()
        file.cards.forEach { (id, card) ->
            if (!matchesMode(id, card, mode)) return@forEach
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs) &&
                    (mode == null || eventMode(event, id, card) == mode)
                ) {
                    latest[id] = maxOf(latest[id] ?: 0L, event.atMs)
                }
            }
        }
        val byId = characters.associateBy { it.id }
        return latest.entries
            .sortedByDescending { it.value }
            .mapNotNull { entry -> byId[entry.key] }
            .take(limit)
    }

    /** Characters whose newest grade in the window was Again, newest first. */
    fun recentMistakes(
        characters: List<CharacterEntry>,
        fromMs: Long?,
        toMs: Long,
        limit: Int = 12,
        mode: StudyMode? = null,
    ): List<CharacterEntry> {
        val latest = mutableMapOf<String, IosReviewEvent>()
        file.cards.forEach { (id, card) ->
            if (!matchesMode(id, card, mode)) return@forEach
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs) &&
                    (mode == null || eventMode(event, id, card) == mode)
                ) {
                    val current = latest[id]
                    if (current == null || event.atMs > current.atMs) latest[id] = event
                }
            }
        }
        val byId = characters.associateBy { it.id }
        return latest.entries
            .filter { it.value.grade == 1 }
            .sortedByDescending { it.value.atMs }
            .mapNotNull { entry -> byId[entry.key] }
            .take(limit)
    }

    fun recentlyLearned(
        characters: List<CharacterEntry>,
        fromMs: Long?,
        toMs: Long,
        limit: Int = 12,
        mode: StudyMode? = null,
    ): List<CharacterEntry> {
        val byId = characters.associateBy { it.id }
        return file.cards.entries
            .filter { (id, card) ->
                matchesMode(id, card, mode) &&
                    card.firstAtMs > 0 && inRange(card.firstAtMs, fromMs, toMs)
            }
            .sortedByDescending { it.value.firstAtMs }
            .mapNotNull { entry -> byId[entry.key] }
            .take(limit)
    }

    /** Real due counts for the next [days] study dates. */
    fun dueForecast(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        days: Int = 14,
        today: LocalDate,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
    ): List<ForecastDay> {
        val counts = mutableMapOf<LocalDate, Int>()
        characters.forEach { character ->
            // The forecast must show the queue the session would build, so the
            // course's script filters apply here too.
            if (!scriptIncluded(character, settings)) return@forEach
            val state = file.cards[character.id]?.takeIf { !it.cleared } ?: return@forEach
            if (state.dueAtMs <= 0L) return@forEach
            val date = DayBoundary.date(state.dueAtMs, dayStartHour)
            if (settings.isSkipped(character.id, date)) return@forEach
            if (date >= today && date < today.plus(days, DateTimeUnit.DAY)) {
                counts[date] = (counts[date] ?: 0) + 1
            }
        }
        return (0 until days).map { offset ->
            val date = today.plus(offset, DateTimeUnit.DAY)
            ForecastDay(date, counts[date] ?: 0)
        }
    }

    /** Stability buckets and live recall for the cards these characters have. */
    fun memoryBuckets(
        characters: List<CharacterEntry>,
        nowMs: Long = nowMs(),
    ): List<MemoryBucket> = MemoryLevel.entries.map { level ->
        val states = characters.mapNotNull { file.cards[it.id]?.takeIf { !it.cleared } }
            .filter { state ->
                val stability = state.sLong
                when (level) {
                    MemoryLevel.SHAKY -> stability < 5f
                    MemoryLevel.FAIR -> stability >= 5f && stability < 20f
                    MemoryLevel.SOLID -> stability >= 20f && stability < 60f
                    MemoryLevel.STRONG -> stability >= 60f
                }
            }
        val recalls = states.map { state ->
            Fsrs7.retrievability(
                memory = FsrsMemory(state.sLong, state.sShort, state.difficulty),
                elapsedDays = (nowMs - state.lastAtMs).coerceAtLeast(0L) / 86_400_000f,
            )
        }
        MemoryBucket(
            level = level,
            count = states.size,
            averageRecall = recalls.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
        )
    }

    /**
     * Records that the recognizer read [wroteId] while the learner was writing
     * [seenId]. This is evidence about the learner's own confusion, not a grade,
     * and matches Android's `confusion` row: one count per pair, latest time.
     */
    fun recordConfusion(
        seenId: String,
        wroteId: String,
        nowMs: Long = nowMs(),
    ): Boolean {
        if (seenId.isBlank() || wroteId.isBlank() || seenId == wroteId) return false
        val key = "$seenId\u0000$wroteId"
        val current = file.confusions[key]
        val next = IosConfusion(
            seenId = seenId,
            wroteId = wroteId,
            count = (current?.count ?: 0) + 1,
            lastAtMs = nowMs,
        )
        file = file.copy(confusions = file.confusions + (key to next))
        revision += 1
        save()
        return true
    }

    /**
     * The characters the learner most often confuses. Real recognition pairs
     * come first, ordered by count then newest evidence and limited exactly like
     * Android's `topConfusions` query.
     *
     * LEGACY: documents written before the pair table keep their Again history.
     * Until the first real pair is recorded, derive the same count from Again
     * reviews so older progress is not hidden. Once the table has any row, it
     * is the only source, just as on Android.
     */
    fun topConfusions(characters: List<CharacterEntry>, limit: Int = 12): List<CharacterEntry> {
        val byId = characters.associateBy { it.id }
        if (file.confusions.isNotEmpty()) {
            return file.confusions.values
                .sortedWith(
                    compareByDescending<IosConfusion> { it.count }
                        .thenByDescending { it.lastAtMs },
                )
                .take(limit)
                .mapNotNull { pair -> byId[pair.seenId] }
                .distinctBy { it.id }
        }
        val counts = mutableMapOf<String, ConfusionCount>()
        file.cards.forEach { (id, card) ->
            card.history.forEach { event ->
                if (event.grade != 1) return@forEach
                if (event.task.ifBlank { "WRITE" } !in CONFUSION_TASKS) return@forEach
                val current = counts[id]
                counts[id] = ConfusionCount(
                    count = (current?.count ?: 0) + 1,
                    lastAtMs = maxOf(current?.lastAtMs ?: 0L, event.atMs),
                )
            }
        }
        return counts.entries
            .sortedWith(
                compareByDescending<Map.Entry<String, ConfusionCount>> { it.value.count }
                    .thenByDescending { it.value.lastAtMs },
            )
            .take(limit)
            .mapNotNull { entry -> byId[entry.key] }
    }

    private data class ConfusionCount(val count: Int, val lastAtMs: Long)

    private fun forEachEvent(
        fromMs: Long?,
        toMs: Long,
        mode: StudyMode?,
        block: (IosReviewEvent) -> Unit,
    ) {
        file.cards.forEach { (id, card) ->
            if (!matchesMode(id, card, mode)) return@forEach
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs) &&
                    (mode == null || eventMode(event, id, card) == mode)
                ) {
                    block(event)
                }
            }
        }
    }

    private fun inRange(atMs: Long, fromMs: Long?, toMs: Long): Boolean =
        atMs >= (fromMs ?: Long.MIN_VALUE) && atMs < toMs

    private fun daysBetween(first: LocalDate, last: LocalDate): List<LocalDate> {
        // A hostile imported timestamp must not allocate an unbounded chart.
        val raw = (last.toEpochDays() - first.toEpochDays()).toInt()
        val span = raw.coerceIn(0, MAX_CHART_DAYS - 1)
        val start = if (raw > span) {
            last.minus((MAX_CHART_DAYS - 1).toLong(), DateTimeUnit.DAY)
        } else {
            first
        }
        return (0..span).map { start.plus(it, DateTimeUnit.DAY) }
    }



    override suspend fun spellQuestMet(mode: String): Set<String> =
        file.questMet[mode].orEmpty().toSet()

    override suspend fun markSpellQuestMet(mode: String, character: String): Boolean {
        if (character.isBlank()) return false
        val current = file.questMet[mode].orEmpty()
        if (character in current) return false
        file = file.copy(questMet = file.questMet + (mode to (current + character)))
        save()
        return true
    }

    override suspend fun spellQuestChapter(mode: String): Int =
        file.questChapter[mode] ?: 1

    override suspend fun saveSpellQuestChapter(mode: String, chapter: Int): Long {
        file = file.copy(questChapter = file.questChapter + (mode to chapter.coerceAtLeast(1)))
        save()
        return 0L
    }


    fun mnemonic(mode: String, character: String): MnemonicEntry? =
        file.mnemonics["$mode:$character"]

    /** Every page for one script, newest first, for the studio and the backup. */
    fun mnemonics(mode: String): List<MnemonicEntry> =
        file.mnemonics.values
            .filter { it.mode == mode }
            .sortedByDescending { it.updatedAtMs }

    fun saveMnemonic(entry: MnemonicEntry) {
        val saved = entry.copy(updatedAtMs = nowMs())
        file = file.copy(mnemonics = file.mnemonics + ("${entry.mode}:${entry.character}" to saved))
        revision += 1
        save()
    }

    fun deleteMnemonic(mode: String, character: String) {
        val key = "$mode:$character"
        if (key !in file.mnemonics) return
        file = file.copy(mnemonics = file.mnemonics - key)
        revision += 1
        save()
    }

    fun palacePegs(mode: String): List<PalacePeg> =
        file.palace[mode].orEmpty()
            .sortedWith(compareBy<PalacePeg>({ it.kind }, { it.order }, { it.label }))

    fun savePalacePeg(peg: PalacePeg) {
        val current = file.palace[peg.mode].orEmpty()
        val existing = current.firstOrNull { it.kind == peg.kind && it.label == peg.label }
        val order = when {
            peg.order != 0 -> peg.order
            existing != null -> existing.order
            else -> (current.filter { it.kind == peg.kind }.maxOfOrNull { it.order } ?: -1) + 1
        }
        val next = current.filterNot { it.kind == peg.kind && it.label == peg.label } +
            peg.copy(updatedAtMs = nowMs(), order = order)
        file = file.copy(palace = file.palace + (peg.mode to next))
        revision += 1
        save()
    }

    fun deletePalacePeg(mode: String, kind: String, label: String) {
        val current = file.palace[mode].orEmpty()
        val next = current.filterNot { it.kind == kind && it.label == label }
        if (next.size == current.size) return
        file = file.copy(palace = file.palace + (mode to next))
        revision += 1
        save()
    }

    /** Persists the visible order of one room; labels not in [labels] keep their old slot. */
    fun reorderPalacePegs(mode: String, kind: String, labels: List<String>) {
        val positions = labels.withIndex().associate { (index, label) -> label to index }
        if (positions.isEmpty()) return
        val current = file.palace[mode].orEmpty()
        val next = current.map { peg ->
            if (peg.kind == kind && peg.label in positions) {
                peg.copy(order = positions.getValue(peg.label))
            } else {
                peg
            }
        }
        file = file.copy(palace = file.palace + (mode to next))
        revision += 1
        save()
    }

    fun setLatestReason(id: String, reason: String) {
        file = file.copy(reasons = file.reasons + (id to reason.take(400)))
        save()
    }


    /**
     * A paused lesson dies at the study-day boundary, like Android's
     * LearnSessionStore, and each course keeps its own queue.
     */
    fun session(
        mode: StudyMode? = null,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        nowMs: Long = nowMs(),
    ): LearnSessionState? {
        val all = if (file.sessions.isNotEmpty()) {
            file.sessions
        } else {
            file.session?.let { mapOf(it.mode.name to it) }.orEmpty()
        }
        val candidate = if (mode == null) {
            all.values.maxByOrNull { it.savedAtMs }
        } else {
            all[mode.name]
        } ?: return null
        val today = DayBoundary.date(nowMs, dayStartHour)
        return candidate.takeIf {
            it.isValid && it.mode == (mode ?: it.mode) &&
                DayBoundary.date(it.savedAtMs, dayStartHour) == today
        }
    }

    fun saveSession(state: LearnSessionState) {
        if (!state.isValid) {
            clearSession(state.mode)
            return
        }
        file = file.copy(
            sessions = file.sessions + (state.mode.name to state),
            session = null,
        )
        // A lesson step changes only the session; the card/history document
        // is already on disk. Do not duplicate it into the backup each step.
        save(rotateBackup = false)
    }

    /**
     * Drops one character's card and the review history stored on it, so the
     * character returns as new. Notes, lists, and other characters stay.
     */
    fun resetCharacter(character: CharacterEntry, settings: AppSettings) {
        // iOS cards are keyed by character id; accept the prefixed card keys
        // too so a document imported from Android resets the same entry.
        val keys = setOf(character.id) + CardKey.fallbacks(character, settings)
        val existing = file.cards.keys.filter { it in keys }
        if (existing.isEmpty()) return
        file = file.copy(cards = file.cards - existing.toSet())
        revision += 1
        save()
    }

    /** Clears one course's paused lesson, or every course when mode is null. */
    fun clearSession(mode: StudyMode? = null) {
        val sessions = if (mode == null) emptyMap() else file.sessions - mode.name
        val legacy = file.session?.takeIf { mode == null || it.mode != mode }
        if (sessions == file.sessions && legacy == file.session) return
        file = file.copy(sessions = sessions, session = legacy)
        save()
    }

    /**
     * Distinct study dates with at least one review, all time. Android reads
     * this from review_log; iOS keeps the same rows on each card history.
     */
    suspend fun studyDays(dayStartHour: Int = DayBoundary.DEFAULT_HOUR): Int =
        withContext(Dispatchers.Default) {
            val days = HashSet<LocalDate>()
            file.cards.values.forEach { card ->
                card.history.forEach { event ->
                    days += DayBoundary.date(event.atMs, dayStartHour)
                }
            }
            days.size
        }

    fun knownCount(characters: List<CharacterEntry>): Int =
        characters.count { (file.cards[it.id]?.knownProgress ?: 0) >= 2 }

    private fun learnedOn(
        epochDay: Int,
        mode: StudyMode? = null,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
    ): Int = file.cards.entries.count { (id, card) ->
        card.firstAtMs > 0 &&
            matchesMode(id, card, mode) &&
            DayBoundary.date(card.firstAtMs, dayStartHour).toEpochDays().toInt() == epochDay
    }

    private fun dayOf(atMs: Long): Int =
        Instant.fromEpochMilliseconds(atMs)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
            .toEpochDays()
            .toInt()

    private fun decodeDocument(bytes: ByteArray): IosProgressFile? =
        runCatching {
            json.decodeFromString(IosProgressFile.serializer(), bytes.decodeToString())
        }.getOrNull()?.takeIf { it.version <= IosProgressFile.CURRENT_VERSION }

    private fun load(): IosProgressFile {
        val primaryBytes = runCatching { files.readBytes(FILE_NAME) }.getOrNull()
        val backupBytes = if (primaryBytes == null) null else {
            runCatching { files.readBytes(BACKUP_NAME) }.getOrNull()
        }
        val primary = primaryBytes?.let(::decodeDocument)
        val decoded = primary ?: backupBytes?.let(::decodeDocument)
        if (decoded == null) {
            // Keep the unreadable file untouched; persist() refuses to write
            // until an import or reset explicitly replaces it.
            loadFailed = primaryBytes != null || backupBytes != null
            if (loadFailed) saveFailures += 1
            return IosProgressFile()
        }
        // If the primary was unreadable, the decoded copy came from the
        // backup. Do not rotate that corrupt primary over the good backup on
        // the next save.
        if (primaryBytes != null && primary == null) {
            skipNextBackupRotation = true
        }
        val shaped = if (decoded.version >= IosProgressFile.CURRENT_VERSION) {
            decoded
        } else {
            // Version 1 predates palace ordering and the shared studio. Older
            // documents (including a JSON backup from the first iOS build) keep
            // every page and anchor, and gain a stable position so the new studio
            // can move, remove, and reuse them without losing anything.
            decoded.copy(
                version = IosProgressFile.CURRENT_VERSION,
                palace = decoded.palace.mapValues { (_, pegs) -> normalizePalaceOrder(pegs) },
            )
        }
        val migrated = normalizeModes(shaped)
        if (migrated != decoded) {
            runCatching {
                files.writeBytes(
                    FILE_NAME,
                    json.encodeToString(IosProgressFile.serializer(), migrated).encodeToByteArray(),
                )
            }
        }
        return migrated
    }

    /**
     * Fills the course of cards and review events written before mode scoping
     * existed. The content ids start with the course name, so no review is
     * dropped and no history needs a second version of the document.
     */
    private fun normalizeModes(document: IosProgressFile): IosProgressFile {
        var changed = false
        val cards = document.cards.mapValues { (id, card) ->
            val mode = card.mode.ifBlank { modeFromId(id)?.name.orEmpty() }
            val history = if (mode.isNotBlank() && card.history.any { it.mode.isBlank() }) {
                card.history.map { event ->
                    if (event.mode.isBlank()) event.copy(mode = mode) else event
                }
            } else {
                card.history
            }
            if (mode == card.mode && history == card.history) {
                card
            } else {
                changed = true
                card.copy(mode = mode, history = history)
            }
        }
        return if (changed) document.copy(cards = cards) else document
    }

    private fun normalizePalaceOrder(pegs: List<PalacePeg>): List<PalacePeg> =
        pegs.groupBy { it.kind }.flatMap { (_, room) ->
            room.sortedWith(compareBy({ it.updatedAtMs }, { it.label }))
                .mapIndexed { index, peg -> peg.copy(order = index) }
        }

    private fun save(rotateBackup: Boolean = true) {
        // The shell is gated on `ready`; this guards any early caller from
        // publishing an empty document over a file that is still loading.
        if (!ready) return
        enqueue(SaveWork.Write(file, rotateBackup))
    }

    /**
     * Queue one background write/delete. The generation check lets a newer
     * request skip an older snapshot before it serializes, so a burst of
     * grades never writes every intermediate document.
     */
    private fun enqueue(work: SaveWork) {
        val generation = ++saveGeneration
        saveJobs.removeAll { it.isCompleted }
        saveJobs += saveScope.launch {
            saveMutex.withLock {
                if (generation < saveGeneration) return@withLock
                when (work) {
                    is SaveWork.Write -> persist(work.file, work.rotateBackup)
                    SaveWork.Delete -> {
                        runCatching { files.delete(FILE_NAME) }
                        runCatching { files.delete(BACKUP_NAME) }
                    }
                }
            }
        }
    }

    private fun persist(snapshot: IosProgressFile, rotateBackup: Boolean = true) {
        if (loadFailed) {
            saveFailures += 1
            return
        }
        val bytes = runCatching {
            json.encodeToString(IosProgressFile.serializer(), snapshot).encodeToByteArray()
        }.getOrElse {
            saveFailures += 1
            return
        }
        // Rotate the current document first. A bad write or a later decode
        // failure can then fall back to the last complete file.
        if (rotateBackup) {
            if (skipNextBackupRotation) {
                skipNextBackupRotation = false
            } else {
                runCatching { files.readBytes(FILE_NAME) }.getOrNull()?.let { previous ->
                    runCatching { files.writeBytes(BACKUP_NAME, previous) }
                }
            }
        }
        val written = runCatching { files.writeBytes(FILE_NAME, bytes) }.getOrDefault(false)
        if (written) {
            saveFailures = 0
        } else {
            saveFailures += 1
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    private companion object {
        const val FILE_NAME = "bihua_progress.json"
        const val BACKUP_NAME = "bihua_progress.bak.json"

        /** Longest activity/streak chart, including hostile imported timestamps. */
        const val MAX_CHART_DAYS = 3_660
        val CONFUSION_TASKS = setOf("WRITE", "PRONOUNCE", "MEANING", "READ")
    }
}
