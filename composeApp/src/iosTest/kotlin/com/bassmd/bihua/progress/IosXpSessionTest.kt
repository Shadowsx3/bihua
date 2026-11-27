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
import kotlin.time.Clock
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class IosXpSessionTest {
    private val files = MemoryFiles()
    private val store = IosProgressStore(files)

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
        val state = LearnSessionState(
            mode = StudyMode.SIMPLIFIED,
            itemIds = listOf("han-1", "han-2"),
            pending = listOf(0, 1),
            position = 0,
            attempts = listOf(1, 0),
            stepOrdinal = 2,
            learned = 1,
            xpEarned = 26,
            leveledUp = true,
            savedAtMs = 1234L,
        )
        store.saveSession(state)
        store.flushBlocking()

        val reloaded = IosProgressStore(files)
        assertEquals(state, reloaded.session())

        reloaded.clearSession()
        reloaded.flushBlocking()
        assertNull(IosProgressStore(files).session())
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
