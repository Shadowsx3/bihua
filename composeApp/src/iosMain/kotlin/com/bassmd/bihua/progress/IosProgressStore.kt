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
import com.bassmd.bihua.learn.LearnSessionState
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import com.bassmd.bihua.spellbook.QuestProgressStore
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import com.bassmd.bihua.settings.currentLocalDate
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One review event, kept for the character timeline and the progress heatmap. */
@Serializable
data class IosReviewEvent(
    val atMs: Long,
    val grade: Int,
    val task: String = "WRITE",
    val intervalDays: Float = 0f,
    /** Time spent on the recall, used by practice-time and writing pace. */
    val elapsedMs: Long = 0L,
    /** Strokes written during a WRITE review; zero for spoken or meaning reviews. */
    val strokes: Int = 0,
)

@Serializable
data class IosCardState(
    val id: String,
    val status: StudyStatus = StudyStatus.NEW,
    val reps: Int = 0,
    val lapses: Int = 0,
    val sLong: Float = 0f,
    val sShort: Float = 0f,
    val difficulty: Float = 0f,
    val dueAtMs: Long = 0L,
    val lastAtMs: Long = 0L,
    val firstAtMs: Long = 0L,
    val knownProgress: Int = 0,
    val note: String = "",
    val history: List<IosReviewEvent> = emptyList(),
)

@Serializable
private data class IosProgressFile(
    val version: Int = 1,
    val cards: Map<String, IosCardState> = emptyMap(),
    val questMet: Map<String, List<String>> = emptyMap(),
    val questChapter: Map<String, Int> = emptyMap(),
    val mnemonics: Map<String, MnemonicEntry> = emptyMap(),
    val palace: Map<String, List<PalacePeg>> = emptyMap(),
    val reasons: Map<String, String> = emptyMap(),
    val session: LearnSessionState? = null,
    /** Free word practice is not a card, so it lives beside the schedule. */
    val wordPractice: Map<String, IosWordPractice> = emptyMap(),
)

/** One practised dictionary word, newest write wins per word and script. */
@Serializable
private data class IosWordPractice(
    val mode: String = "",
    val word: String = "",
    val reading: String = "",
    val meaning: String = "",
    val practicedAtMs: Long = 0L,
    val completions: Int = 1,
    val mature: Boolean = false,
)

/**
 * Progress for iOS, stored as one JSON document in Application Support. The
 * scheduler is the shared FSRS-7 implementation, so a grade here has the same
 * meaning as on Android even though the storage format is different. A later
 * P2 step replaces this file with the shared schema; the card fields are chosen
 * to make that migration direct.
 */
class IosProgressStore(
    private val files: AppFiles = Services.current.files,
) : QuestProgressStore {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var file by mutableStateOf(load())

    init {
        if (platform.Foundation.NSProcessInfo.processInfo.arguments.contains("-reset-progress")) {
            files.delete(FILE_NAME)
            file = IosProgressFile()
        }
    }

    /** Bumped on every write so Compose screens recompose against the new cards. */
    var revision by mutableStateOf(0)
        private set

    val totalReviews: Int get() = file.cards.values.sumOf { it.history.size }

    fun stateFor(id: String): IosCardState? = file.cards[id]

    /** Applies the saved scheduling state to the read-only content list. */
    fun decorate(characters: List<CharacterEntry>): List<CharacterEntry> = characters.map { entry ->
        val state = file.cards[entry.id]
        if (state == null) {
            entry
        } else {
            entry.copy(
                status = state.status,
                knownProgress = state.knownProgress,
                note = state.note,
            )
        }
    }

    fun dueCards(
        characters: List<CharacterEntry>,
        settings: AppSettings,
        limit: Int = 60,
    ): List<CharacterEntry> {
        val now = nowMs()
        val learnedToday = learnedOn(currentLocalDate().toEpochDays().toInt())
        val newAllowance = (settings.dailyNewGoal - learnedToday).coerceAtLeast(0)
        val due = characters.filter { entry ->
            val state = file.cards[entry.id]
            when {
                state == null -> false
                state.status == StudyStatus.KNOWN || state.status == StudyStatus.LEECH -> false
                else -> state.dueAtMs <= now
            }
        }
        val new = characters
            .asSequence()
            .filter { file.cards[it.id] == null }
            .take(newAllowance)
            .toList()
        return (due + new).take(limit)
    }

    fun dueCount(characters: List<CharacterEntry>): Int {
        val now = nowMs()
        return characters.count { entry ->
            val state = file.cards[entry.id]
            state != null &&
                state.status != StudyStatus.KNOWN &&
                state.status != StudyStatus.LEECH &&
                state.dueAtMs <= now
        }
    }

    fun learnedTodayCount(): Int = learnedOn(currentLocalDate().toEpochDays().toInt())

    @OptIn(ExperimentalTime::class)
    fun grade(
        entry: CharacterEntry,
        grade: Int,
        settings: AppSettings,
        task: String = "WRITE",
        elapsedMs: Long = 0L,
        strokes: Int = 0,
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        val current = file.cards[entry.id]
        val fsrsGrade = when (grade) {
            1 -> FsrsGrade.AGAIN
            2 -> FsrsGrade.HARD
            3 -> FsrsGrade.GOOD
            else -> FsrsGrade.EASY
        }
        val memory = if (current == null || current.reps == 0) {
            val first = Fsrs7.firstReview(
                grade = fsrsGrade,
                nowMs = now,
                desiredRetention = 0.90f,
                maxIntervalDays = 365,
            )
            first.memory to first.intervalDays
        } else {
            val elapsedDays = ((now - current.lastAtMs).coerceAtLeast(0L) / 86_400_000f)
            val review = Fsrs7.review(
                current = FsrsMemory(current.sLong, current.sShort, current.difficulty),
                grade = fsrsGrade,
                elapsedDays = elapsedDays,
                nowMs = now,
                desiredRetention = 0.90f,
                maxIntervalDays = 365,
            )
            review.memory to review.intervalDays
        }
        val (nextMemory, intervalDays) = memory
        val knownProgress = when {
            grade == 1 -> 0
            grade >= 3 -> ((current?.knownProgress ?: 0) + 1).coerceAtMost(2)
            else -> current?.knownProgress ?: 0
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
        )
        val next = (current ?: IosCardState(
            id = entry.id,
            firstAtMs = now,
        )).copy(
            status = status,
            reps = (current?.reps ?: 0) + 1,
            lapses = (current?.lapses ?: 0) + if (grade == 1) 1 else 0,
            sLong = nextMemory.sLong,
            sShort = nextMemory.sShort,
            difficulty = nextMemory.difficulty,
            dueAtMs = now + (intervalDays * 86_400_000f).toLong(),
            lastAtMs = now,
            firstAtMs = current?.firstAtMs?.takeIf { it > 0 } ?: now,
            knownProgress = knownProgress,
            history = (current?.history.orEmpty() + event).takeLast(200),
        )
        file = file.copy(cards = file.cards + (entry.id to next))
        revision += 1
        save()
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
        files.delete(FILE_NAME)
        file = IosProgressFile()
        revision += 1
    }

    fun exportJson(): String = json.encodeToString(IosProgressFile.serializer(), file)

    fun importJson(text: String): Boolean = runCatching {
        val next = json.decodeFromString(IosProgressFile.serializer(), text)
        file = next
        revision += 1
        save()
        true
    }.getOrDefault(false)

    fun note(id: String): String = file.cards[id]?.note.orEmpty()

    fun setStatus(id: String, status: StudyStatus) {
        val current = file.cards[id] ?: IosCardState(id = id)
        file = file.copy(cards = file.cards + (id to current.copy(status = status)))
        revision += 1
        save()
    }

    fun saveNote(id: String, note: String) {
        val current = file.cards[id] ?: IosCardState(id = id)
        file = file.copy(cards = file.cards + (id to current.copy(note = note.take(2_000))))
        revision += 1
        save()
    }

    fun history(id: String): List<IosReviewEvent> =
        file.cards[id]?.history.orEmpty().asReversed()

    fun activity(
        days: Int = 35,
        endDaysAgo: Int = 0,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
    ): List<DayActivity> {
        val endDate = DayBoundary.date(nowMs(), dayStartHour)
            .minus(endDaysAgo.coerceAtLeast(0), DateTimeUnit.DAY)
        val allTime = days <= 0
        val firstDate = if (allTime) null else endDate.minus(days - 1, DateTimeUnit.DAY)
        val startMs = firstDate?.let { DayBoundary.startMs(it, dayStartHour) }
        val endMs = DayBoundary.startMs(endDate.plus(1, DateTimeUnit.DAY), dayStartHour)
        val reviews = mutableMapOf<LocalDate, Int>()
        val learned = mutableMapOf<LocalDate, Int>()
        file.cards.values.forEach { card ->
            card.history.forEach { event ->
                if (event.atMs >= (startMs ?: Long.MIN_VALUE) && event.atMs < endMs) {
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
            file.cards.values.count { it.firstAtMs in 1 until startMs }
        }
        file.cards.values.forEach { card ->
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

    fun gradeMix(fromMs: Long?, toMs: Long): GradeMix {
        var again = 0
        var hard = 0
        var good = 0
        var easy = 0
        forEachEvent(fromMs, toMs) { event ->
            when (event.grade) {
                1 -> again++
                2 -> hard++
                3 -> good++
                else -> if (event.grade >= 4) easy++
            }
        }
        return GradeMix(again = again, hard = hard, good = good, easy = easy)
    }

    fun taskStats(fromMs: Long?, toMs: Long): Map<String, TaskStat> {
        val counts = LinkedHashMap<String, MutableList<Int>>()
        forEachEvent(fromMs, toMs) { event ->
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
    fun practiceTimeMs(fromMs: Long?, toMs: Long): Long {
        var total = 0L
        forEachEvent(fromMs, toMs) { event -> total += event.elapsedMs.coerceAtLeast(0L) }
        return total
    }

    /** Stroke-weighted writing pace, or null until real stroke timings exist. */
    fun writingPace(fromMs: Long?, toMs: Long): WritingPace? {
        var strokes = 0
        var elapsed = 0L
        forEachEvent(fromMs, toMs) { event ->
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
    ): List<CharacterEntry> {
        val latest = mutableMapOf<String, Long>()
        file.cards.forEach { (id, card) ->
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs)) {
                    latest[id] = maxOf(latest[id] ?: 0L, event.atMs)
                }
            }
        }
        return latest.entries
            .sortedByDescending { it.value }
            .mapNotNull { entry -> characters.firstOrNull { it.id == entry.key } }
            .take(limit)
    }

    /** Characters whose newest grade in the window was Again, newest first. */
    fun recentMistakes(
        characters: List<CharacterEntry>,
        fromMs: Long?,
        toMs: Long,
        limit: Int = 12,
    ): List<CharacterEntry> {
        val latest = mutableMapOf<String, IosReviewEvent>()
        file.cards.forEach { (id, card) ->
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs)) {
                    val current = latest[id]
                    if (current == null || event.atMs > current.atMs) latest[id] = event
                }
            }
        }
        return latest.entries
            .filter { it.value.grade == 1 }
            .sortedByDescending { it.value.atMs }
            .mapNotNull { entry -> characters.firstOrNull { it.id == entry.key } }
            .take(limit)
    }

    fun recentlyLearned(
        characters: List<CharacterEntry>,
        fromMs: Long?,
        toMs: Long,
        limit: Int = 12,
    ): List<CharacterEntry> = file.cards.entries
        .filter { (_, card) -> card.firstAtMs > 0 && inRange(card.firstAtMs, fromMs, toMs) }
        .sortedByDescending { it.value.firstAtMs }
        .mapNotNull { entry -> characters.firstOrNull { it.id == entry.key } }
        .take(limit)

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
            val state = file.cards[character.id] ?: return@forEach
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
        val states = characters.mapNotNull { file.cards[it.id] }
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

    private fun forEachEvent(fromMs: Long?, toMs: Long, block: (IosReviewEvent) -> Unit) {
        file.cards.values.forEach { card ->
            card.history.forEach { event ->
                if (inRange(event.atMs, fromMs, toMs)) block(event)
            }
        }
    }

    private fun inRange(atMs: Long, fromMs: Long?, toMs: Long): Boolean =
        atMs >= (fromMs ?: Long.MIN_VALUE) && atMs < toMs

    private fun daysBetween(first: LocalDate, last: LocalDate): List<LocalDate> {
        val count = (last.toEpochDays() - first.toEpochDays()).toInt().coerceAtLeast(0) + 1
        return (0 until count).map { first.plus(it, DateTimeUnit.DAY) }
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

    fun saveMnemonic(entry: MnemonicEntry) {
        val saved = entry.copy(updatedAtMs = nowMs())
        file = file.copy(mnemonics = file.mnemonics + ("${entry.mode}:${entry.character}" to saved))
        save()
    }

    fun palacePegs(mode: String): List<PalacePeg> = file.palace[mode].orEmpty()

    fun savePalacePeg(peg: PalacePeg) {
        val current = file.palace[peg.mode].orEmpty()
        val next = current.filterNot { it.kind == peg.kind && it.label == peg.label } +
            peg.copy(updatedAtMs = nowMs())
        file = file.copy(palace = file.palace + (peg.mode to next))
        save()
    }

    fun setLatestReason(id: String, reason: String) {
        file = file.copy(reasons = file.reasons + (id to reason.take(400)))
        save()
    }


    fun session(): LearnSessionState? = file.session?.takeIf { it.isValid }

    fun saveSession(state: LearnSessionState) {
        file = file.copy(session = state)
        save()
    }

    fun clearSession() {
        if (file.session == null) return
        file = file.copy(session = null)
        save()
    }

    fun knownCount(characters: List<CharacterEntry>): Int =
        characters.count { file.cards[it.id]?.status == StudyStatus.KNOWN }

    private fun learnedOn(epochDay: Int): Int = file.cards.values.count { card ->
        card.firstAtMs > 0 && dayOf(card.firstAtMs) == epochDay
    }

    private fun dayOf(atMs: Long): Int =
        Instant.fromEpochMilliseconds(atMs)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
            .toEpochDays()
            .toInt()

    private fun load(): IosProgressFile {
        val bytes = runCatching { files.readBytes(FILE_NAME) }.getOrNull() ?: return IosProgressFile()
        return runCatching {
            json.decodeFromString(IosProgressFile.serializer(), bytes.decodeToString())
        }.getOrElse { IosProgressFile() }
    }

    private fun save() {
        runCatching {
            files.writeBytes(
                FILE_NAME,
                json.encodeToString(IosProgressFile.serializer(), file).encodeToByteArray(),
            )
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    private companion object {
        const val FILE_NAME = "bihua_progress.json"
    }
}
