@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.learn.LearnSessionState
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.settings.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class IosXpSessionTest {
    private val files = MemoryFiles()
    private val store = testProgressStore(files)

    private val zone = TimeZone.currentSystemDefault()
    private val noon: Long = run {
        val today = Clock.System.now().toLocalDateTime(zone).date
        LocalDateTime(today, LocalTime(12, 0)).toInstant(zone).toEpochMilliseconds()
    }

    private fun day(offset: Int): Long = noon + offset * 86_400_000L

    private fun xpTotal(dayStartHour: Int = 4): Int = runBlocking {
        store.xpTotal(dayStartHour)
    }

    @Test
    fun theLedgerAwardsOncePerCardPerStudyDay() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)

        val first = store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        assertEquals(10, first.xpAwarded) // 6 base + 4 first review

        val sameDay = store.grade(entry, grade = 3, settings = settings, nowMs = day(0) + 60_000)
        assertEquals(0, sameDay.xpAwarded)
        assertEquals(10, xpTotal())

        // The same-day grade still moved the card to known, exactly like the
        // Android card row, so the next day earns base XP without the bonus.
        val nextDay = store.grade(entry, grade = 3, settings = settings, nowMs = day(1))
        assertEquals(6, nextDay.xpAwarded)
        assertEquals(16, xpTotal())

        val again = store.grade(entry, grade = 1, settings = settings, nowMs = day(2))
        assertEquals(2, again.xpAwarded)
        assertEquals(18, xpTotal())

        // A transition on the first review of a day does earn the 20 XP bonus.
        val other = entry(id = "han-2", glyph = "字")
        assertEquals(10, store.grade(other, grade = 3, settings = settings, nowMs = day(0)).xpAwarded)
        assertEquals(26, store.grade(other, grade = 3, settings = settings, nowMs = day(1)).xpAwarded)
        assertEquals(54, xpTotal())

        val stats = PlayerStats.forXp(xpTotal())
        assertEquals(1, stats.level)
        assertEquals(54, stats.xpIntoLevel)
    }

    @Test
    fun aKnownImportKeepsItsNoXpBaseline() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        store.setMemoryLevel(entry, MemoryLevel.SOLID)
        assertEquals(0, xpTotal())

        // The card row already existed, so this is not a first review and the
        // card was already known: only the base grade XP is earned.
        val reviewAt = maxOf(day(0), Clock.System.now().toEpochMilliseconds() + 1_000L)
        val outcome = store.grade(entry, grade = 3, settings = settings, nowMs = reviewAt)
        assertEquals(6, outcome.xpAwarded)
        assertEquals(6, xpTotal())
    }

    @Test
    fun manualMemoryLevelsDoNotRewriteXpAlreadyPaid() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)

        // Good on day 0, then the learner marks the card Solid, then grades it
        // again. The paid ledger stays put; the second grade is not a bonus.
        assertEquals(10, store.grade(entry, grade = 3, settings = settings, nowMs = day(0)).xpAwarded)
        store.setMemoryLevel(entry, MemoryLevel.SOLID)
        val afterLevel = store.grade(entry, grade = 3, settings = settings, nowMs = day(1))
        assertEquals(6, afterLevel.xpAwarded)
        assertEquals(16, xpTotal())

        // A level placed before the first review is part of the baseline: the
        // already-known card earns no +20 when its first review arrives.
        val fair = entry(id = "han-3", glyph = "字")
        store.setMemoryLevel(fair, MemoryLevel.FAIR)
        val placedAt = maxOf(day(4), Clock.System.now().toEpochMilliseconds() + 1_000L)
        val fairReview = store.grade(fair, grade = 3, settings = settings, nowMs = placedAt)
        assertEquals(26, fairReview.xpAwarded)
        assertEquals(42, xpTotal())
    }

    @Test
    fun aPlacedCardReviewsItsExistingScheduleInsteadOfResetting() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        store.setMemoryLevel(entry, MemoryLevel.SOLID)
        val reviewAt = maxOf(day(0), Clock.System.now().toEpochMilliseconds() + 1_000L)
        store.grade(entry, grade = 3, settings = settings, nowMs = reviewAt)

        val reviewed = assertNotNull(store.stateFor(entry.id))
        assertTrue(
            reviewed.dueAtMs - reviewAt > 10L * 86_400_000L,
            "a 30-day stability must survive the first stored review",
        )
    }

    @Test
    fun aDueKnownCardIsCountedAndScheduled() {
        val settings = AppSettings(dayStartHour = 4)
        val known = entry(id = "SIMPLIFIED:U+5B66", glyph = "学")
        val past = Clock.System.now().toEpochMilliseconds() - 86_400_000L
        assertTrue(
            store.importJson(
                """{"version":2,"cards":{"${known.id}":{"id":"${known.id}",""" +
                    """"mode":"SIMPLIFIED","status":"KNOWN","knownProgress":2,""" +
                    """"dueAtMs":$past,"firstAtMs":$past,"sLong":20.0,""" +
                    """"sShort":16.0,"difficulty":5.0}}}""",
            ),
        )
        assertEquals(1, store.dueCount(listOf(known), settings))
        assertEquals(listOf(known.id), store.sessionItems(listOf(known), settings, limit = 5).map { it.id })
    }

    @Test
    fun startOverDoesNotLeaveTheOldHistoryInTheBackup() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        store.flushBlocking()
        store.resetLearning()
        store.flushBlocking()

        assertEquals(null, files.readBytes("bihua_progress.bak.json"))
        // Corrupt the reset document; it must not restore the pre-reset history.
        files.writeBytes("bihua_progress.json", "{ bad".encodeToByteArray())
        assertEquals(0, testProgressStore(files).totalReviewCount())
    }

    @Test
    fun bothProgressFilesCorruptCanStillBeReplacedByAnImport() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        store.flushBlocking()
        val good = store.exportJson()

        files.writeBytes("bihua_progress.json", "{ bad".encodeToByteArray())
        files.writeBytes("bihua_progress.bak.json", "{ bad".encodeToByteArray())
        val broken = testProgressStore(files)
        assertEquals(0, broken.totalReviewCount())

        assertEquals(true, broken.importJson(good))
        broken.flushBlocking()
        assertEquals(1, testProgressStore(files).totalReviewCount())
    }

    @Test
    fun bothProgressFilesCorruptCanStillBeReset() {
        files.writeBytes("bihua_progress.json", "{ bad".encodeToByteArray())
        files.writeBytes("bihua_progress.bak.json", "{ bad".encodeToByteArray())
        val broken = testProgressStore(files)
        broken.resetLearning()
        broken.flushBlocking()

        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        broken.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        broken.flushBlocking()
        assertEquals(1, testProgressStore(files).totalReviewCount())
    }

    @Test
    fun aCorruptProgressFileFallsBackToTheLastGoodBackup() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        store.flushBlocking()
        store.grade(entry, grade = 3, settings = settings, nowMs = day(1))
        store.flushBlocking()

        files.writeBytes("bihua_progress.json", "{ not json".encodeToByteArray())
        val recovered = testProgressStore(files)
        assertEquals(1, recovered.totalReviewCount(), "the backup keeps the last complete document")
        assertEquals(0, recovered.saveFailures)

        recovered.grade(entry, grade = 3, settings = settings, nowMs = day(2))
        recovered.flushBlocking()
        assertEquals(2, testProgressStore(files).totalReviewCount())
    }

    @Test
    fun undoTakesBackTheGradeAndItsXp() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        val outcome = store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        assertEquals(10, outcome.xpAwarded)
        assertNotNull(store.stateFor(entry.id))

        assertEquals(true, store.undoGrade(outcome.undo))
        assertNull(store.stateFor(entry.id))
        assertEquals(0, xpTotal())

        // With the day's ledger row gone, the next grade earns it again.
        val regraded = store.grade(entry, grade = 3, settings = settings, nowMs = day(0))
        assertEquals(10, regraded.xpAwarded)
    }

    @Test
    fun aResumedLessonSurvivesAReloadAndDiscardClearsIt() {
        val state = session(mode = StudyMode.SIMPLIFIED, savedAtMs = day(0))
        store.saveSession(state)
        store.flushBlocking()

        val reloaded = testProgressStore(files)
        assertEquals(state, reloaded.session(StudyMode.SIMPLIFIED, nowMs = day(0) + 60_000))

        reloaded.clearSession(StudyMode.SIMPLIFIED)
        reloaded.flushBlocking()
        assertNull(testProgressStore(files).session(StudyMode.SIMPLIFIED, nowMs = day(0)))
    }

    @Test
    fun eachCourseKeepsItsOwnPausedLesson() {
        val chinese = session(mode = StudyMode.SIMPLIFIED, savedAtMs = day(0))
        val japanese = session(mode = StudyMode.JAPANESE, savedAtMs = day(0) + 1_000L)
        store.saveSession(chinese)
        store.saveSession(japanese)
        store.flushBlocking()

        val reloaded = testProgressStore(files)
        assertEquals(chinese, reloaded.session(StudyMode.SIMPLIFIED, nowMs = day(0) + 60_000))
        assertEquals(japanese, reloaded.session(StudyMode.JAPANESE, nowMs = day(0) + 60_000))

        reloaded.clearSession(StudyMode.SIMPLIFIED)
        assertNull(reloaded.session(StudyMode.SIMPLIFIED, nowMs = day(0) + 60_000))
        assertEquals(japanese, reloaded.session(StudyMode.JAPANESE, nowMs = day(0) + 60_000))
    }

    @Test
    fun aSessionFromAnotherStudyDayIsNotResumed() {
        val state = session(mode = StudyMode.SIMPLIFIED, savedAtMs = day(0))
        store.saveSession(state)
        store.flushBlocking()

        val reloaded = testProgressStore(files)
        assertNull(reloaded.session(StudyMode.SIMPLIFIED, dayStartHour = 4, nowMs = day(2)))
        // The single-course view still reports it, but Home filters by day.
        assertEquals(state, reloaded.session(StudyMode.SIMPLIFIED, dayStartHour = 4, nowMs = day(0)))
    }

    @Test
    fun levelTotalsMatchPlayerStats() {
        val entry = entry()
        val settings = AppSettings(dayStartHour = 4)
        repeat(9) { index ->
            store.grade(
                entry.copy(id = "han-$index", character = "汉"),
                grade = 4,
                settings = settings,
                nowMs = day(0) + index * 1_000L,
            )
        }
        val total = xpTotal()
        assertEquals(108, total) // nine first EASY reviews: (8 + 4) each
        assertEquals(2, PlayerStats.forXp(total).level)
        assertEquals(8, PlayerStats.forXp(total).xpIntoLevel)
    }

    private fun session(mode: StudyMode, savedAtMs: Long) = LearnSessionState(
        mode = mode,
        itemIds = listOf("han-1", "han-2"),
        pending = listOf(0, 1),
        position = 0,
        attempts = listOf(1, 0),
        stepOrdinal = 2,
        learned = 1,
        xpEarned = 26,
        leveledUp = true,
        savedAtMs = savedAtMs,
    )

    private fun entry(
        id: String = "han-1",
        glyph: String = "汉",
    ) = CharacterEntry(
        id = id,
        character = glyph,
        reading = "han4",
        meaning = "Han",
        mode = StudyMode.SIMPLIFIED,
        level = 1,
        levelLabel = "HSK 1",
    )
}

private class MemoryFiles : AppFiles {
    val data = mutableMapOf<String, ByteArray>()
    override val filesDir: String = "/memory"
    override val cacheDir: String = "/memory"
    override fun readBytes(path: String): ByteArray? = data[path]
    override fun writeBytes(path: String, bytes: ByteArray): Boolean {
        data[path] = bytes
        return true
    }
    override fun exists(path: String): Boolean = data.containsKey(path)
    override fun delete(path: String): Boolean = data.remove(path) != null
}
