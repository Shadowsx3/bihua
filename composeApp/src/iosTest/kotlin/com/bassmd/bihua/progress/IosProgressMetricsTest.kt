@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.IosPlatformServices
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock

class IosProgressMetricsTest {
    private lateinit var store: IosProgressStore

    @BeforeTest
    fun installServices() {
        Services.install(IosPlatformServices())
        store = IosProgressStore()
        store.clear()
    }

    @AfterTest
    fun resetServices() {
        store.clear()
        Services.reset()
    }

    @Test
    fun gradedReviewsFeedEveryProgressCard() {
        val settings = AppSettings()
        val entry = entry()
        val base = Clock.System.now().toEpochMilliseconds()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE", elapsedMs = 1_000, strokes = 5, nowMs = base)
        store.grade(entry, grade = 3, settings = settings, task = "MEANING", elapsedMs = 500, strokes = 0, nowMs = base + 1)
        store.grade(entry, grade = 1, settings = settings, task = "WRITE", elapsedMs = 1_500, strokes = 4, nowMs = base + 2)

        val now = Clock.System.now().toEpochMilliseconds()
        val from = now - 60_000
        val to = now + 60_000
        val mix = store.gradeMix(from, to)
        assertEquals(1, mix.again)
        assertEquals(2, mix.good)
        assertEquals(3, mix.total)

        val tasks = store.taskStats(from, to)
        assertEquals(2, tasks.getValue("WRITE").reviews)
        assertEquals(1, tasks.getValue("MEANING").reviews)

        assertEquals(3_000L, store.practiceTimeMs(from, to))
        val pace = store.writingPace(from, to)
        assertEquals(9, pace?.strokes)
        assertEquals(2_500L, pace?.elapsedMs)

        val decorated = store.decorate(listOf(entry))
        assertEquals(listOf("han-1"), store.reviewedInRange(decorated, from, to).map { it.id })
        assertEquals(listOf("han-1"), store.recentlyLearned(decorated, from, to).map { it.id })
        assertEquals(listOf("han-1"), store.recentMistakes(decorated, from, to).map { it.id })
        assertEquals(3, store.totalReviews)
    }

    @Test
    fun aSelectedRangeOnlyCountsItsOwnDays() {
        val settings = AppSettings()
        val entry = entry()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE", elapsedMs = 800, strokes = 3)

        val today = DayBoundary.date(Clock.System.now().toEpochMilliseconds(), DayBoundary.DEFAULT_HOUR)
        val todayActivity = store.activity(7, dayStartHour = DayBoundary.DEFAULT_HOUR)
        assertEquals(7, todayActivity.size)
        assertEquals(1, todayActivity.last().reviewed)
        assertEquals(1, store.learnedHistory(7, dayStartHour = DayBoundary.DEFAULT_HOUR).last().reviewed)

        val yesterdayOnly = store.activity(7, endDaysAgo = 1, dayStartHour = DayBoundary.DEFAULT_HOUR)
        assertEquals(0, yesterdayOnly.sumOf { it.reviewed })

        val forecast = store.dueForecast(store.decorate(listOf(entry)), settings, 14, today)
        assertEquals(14, forecast.size)
        assertEquals(1, forecast.sumOf { it.due })
        assertNotNull(store.memoryBuckets(listOf(entry)).firstOrNull { it.count == 1 })
        assertTrue(store.averageInterval(listOf(entry)) > 0f)
    }

    @Test
    fun manualMemoryLevelsAreRealAndClearable() {
        val entry = entry()
        store.setMemoryLevel(entry, MemoryLevel.SOLID)
        assertEquals(MemoryLevel.SOLID, store.memoryLevel(entry.id))
        assertEquals(mapOf(entry.id to MemoryLevel.SOLID), store.memoryLevels(listOf(entry.id)))

        store.setMemoryLevel(entry, null)
        assertEquals(null, store.memoryLevel(entry.id))
        assertEquals(0, store.totalReviews)
    }

    @Test
    fun skipsAndPinsShapeTheSharedSession() {
        val a = entry(id = "han-a", glyph = "汉")
        val b = entry(id = "han-b", glyph = "字")
        val c = entry(id = "han-c", glyph = "学")
        store.setStatus(a.id, com.bassmd.bihua.content.StudyStatus.REVIEW)
        store.setStatus(b.id, com.bassmd.bihua.content.StudyStatus.REVIEW)

        val pinned = AppSettings(priorityIds = setOf(b.id))
        val ordered = store.sessionItems(listOf(a, b, c), pinned, limit = 10)
        assertEquals(b.id, ordered.first().id)

        val skippedToday = pinned.today().toString()
        val skipped = pinned.copy(skippedUntil = mapOf(a.id to skippedToday))
        assertTrue(store.sessionItems(listOf(a, b, c), skipped, limit = 10).none { it.id == a.id })
        assertEquals(1, store.dueCount(listOf(a, b, c), skipped))

        // A list-scoped session keeps every list character, even a new one.
        val listOnly = store.sessionItems(
            listOf(a, b, c),
            pinned,
            limit = 10,
            onlyIds = setOf(a.id, b.id, c.id),
        )
        assertEquals(setOf(a.id, b.id, c.id), listOnly.map { it.id }.toSet())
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
