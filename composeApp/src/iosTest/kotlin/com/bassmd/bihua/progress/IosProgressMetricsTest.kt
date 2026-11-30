@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.serialization.json.Json

class IosProgressMetricsTest {
    private lateinit var store: IosProgressStore

    @BeforeTest
    fun installServices() {
        Services.install(IosPlatformServices())
        store = testProgressStore()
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

    @Test
    fun progressIsScopedToTheSelectedCourse() {
        val settings = AppSettings()
        val now = localNoon()
        val simToday = entry(id = "SIMPLIFIED:U+6C34", glyph = "水")
        val simYesterday = entry(id = "SIMPLIFIED:U+706B", glyph = "火")
        val jpToday = entry(id = "JAPANESE:U+6C34", glyph = "水", mode = StudyMode.JAPANESE)
        val jpEarlier = entry(id = "JAPANESE:U+706B", glyph = "火", mode = StudyMode.JAPANESE)
        val day = 86_400_000L

        store.grade(simToday, grade = 3, settings = settings, nowMs = now)
        store.grade(simYesterday, grade = 3, settings = settings, nowMs = now - day)
        store.grade(jpToday, grade = 3, settings = settings, nowMs = now)
        store.grade(jpEarlier, grade = 3, settings = settings, nowMs = now - 3 * day)

        val simplified = store.activity(7, mode = StudyMode.SIMPLIFIED)
        val japanese = store.activity(7, mode = StudyMode.JAPANESE)
        val all = store.activity(7)

        assertEquals(2, simplified.sumOf { it.reviewed })
        assertEquals(2, simplified.sumOf { it.learned })
        assertEquals(2, japanese.sumOf { it.reviewed })
        assertEquals(2, japanese.sumOf { it.learned })
        assertEquals(4, all.sumOf { it.reviewed })
        assertEquals(4, all.sumOf { it.learned })

        assertEquals(2, simplified.count { it.reviewed + it.learned > 0 })
        assertEquals(2, japanese.count { it.reviewed + it.learned > 0 })
        assertEquals(3, all.count { it.reviewed + it.learned > 0 })

        assertEquals(1, store.learnedTodayCount(StudyMode.SIMPLIFIED))
        assertEquals(1, store.learnedTodayCount(StudyMode.JAPANESE))
        assertEquals(2, store.learnedTodayCount())

        val simplifiedHistory = store.learnedHistory(7, mode = StudyMode.SIMPLIFIED)
        val japaneseHistory = store.learnedHistory(7, mode = StudyMode.JAPANESE)
        val allHistory = store.learnedHistory(7)
        assertEquals(2, simplifiedHistory.sumOf { it.learned })
        assertEquals(2, simplifiedHistory.last().reviewed)
        assertEquals(2, japaneseHistory.sumOf { it.learned })
        assertEquals(2, japaneseHistory.last().reviewed)
        assertEquals(4, allHistory.sumOf { it.learned })
        assertEquals(4, allHistory.last().reviewed)

        assertEquals(2, studyStreak(simplified))
        assertEquals(1, studyStreak(japanese))
        assertEquals(2, studyStreak(all))
    }

    @Test
    fun confusionsOrderByCountAndLastSeen() {
        val settings = AppSettings()
        val now = localNoon()
        val a = entry(id = "SIMPLIFIED:U+672A", glyph = "未")
        val b = entry(id = "SIMPLIFIED:U+672B", glyph = "末")
        val c = entry(id = "SIMPLIFIED:U+571F", glyph = "土")
        val d = entry(id = "SIMPLIFIED:U+58EB", glyph = "士")

        store.grade(a, grade = 1, settings = settings, task = "WRITE", nowMs = now - 4_000)
        store.grade(a, grade = 1, settings = settings, task = "MEANING", nowMs = now - 1_000)
        store.grade(c, grade = 1, settings = settings, task = "WRITE", nowMs = now - 2_000)
        store.grade(c, grade = 1, settings = settings, task = "PRONOUNCE", nowMs = now - 500)
        store.grade(b, grade = 1, settings = settings, task = "PRONOUNCE", nowMs = now - 3_000)
        store.grade(d, grade = 3, settings = settings, task = "WRITE", nowMs = now - 400)

        val ordered = store.topConfusions(listOf(a, b, c, d), limit = 12)
        assertEquals(listOf(c.id, a.id, b.id), ordered.map { it.id })
        assertEquals(listOf(c.id, a.id), store.topConfusions(listOf(a, b, c, d), limit = 2).map { it.id })
    }

    @Test
    fun realRecognitionPairsDriveConfusionsByCountAndLastSeen() {
        val now = localNoon()
        val a = entry(id = "SIMPLIFIED:U+672A", glyph = "未")
        val b = entry(id = "SIMPLIFIED:U+672B", glyph = "末")
        val c = entry(id = "SIMPLIFIED:U+571F", glyph = "土")
        val d = entry(id = "SIMPLIFIED:U+58EB", glyph = "士")
        val e = entry(id = "SIMPLIFIED:U+65E5", glyph = "日")
        val f = entry(id = "SIMPLIFIED:U+66F0", glyph = "曰")

        assertTrue(store.recordConfusion(a.id, b.id, now - 9_000))
        assertTrue(store.recordConfusion(a.id, b.id, now - 8_000))
        assertTrue(store.recordConfusion(c.id, d.id, now - 7_000))
        assertTrue(store.recordConfusion(e.id, f.id, now - 6_000))
        // A pair is not a confusion when the recognizer saw the same character.
        assertEquals(false, store.recordConfusion(a.id, a.id, now))

        val all = listOf(a, b, c, d, e, f)
        assertEquals(
            listOf(a.id, e.id, c.id),
            store.topConfusions(all, limit = 12).map { it.id },
        )
        assertEquals(
            listOf(a.id, e.id),
            store.topConfusions(all, limit = 2).map { it.id },
        )
        // Count comes before recency: a second evidence for c ties a's count,
        // and c is newer, so it moves to the front.
        assertTrue(store.recordConfusion(c.id, d.id, now - 5_000))
        assertEquals(
            listOf(c.id, a.id, e.id),
            store.topConfusions(all, limit = 12).map { it.id },
        )
    }

    @Test
    fun legacyAgainHistoryStaysVisibleUntilARealPairExists() {
        val now = localNoon()
        val a = entry(id = "SIMPLIFIED:U+672A", glyph = "未")
        val b = entry(id = "SIMPLIFIED:U+672B", glyph = "末")
        val legacy = IosProgressFile(
            version = 2,
            cards = mapOf(
                a.id to IosCardState(
                    id = a.id,
                    mode = StudyMode.SIMPLIFIED.name,
                    firstAtMs = now,
                    lastAtMs = now,
                    history = listOf(IosReviewEvent(atMs = now, grade = 1, task = "WRITE")),
                ),
            ),
        )
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        assertTrue(store.importJson(json.encodeToString(IosProgressFile.serializer(), legacy)))

        // No pair table yet: the Again review is the clearly-marked fallback.
        assertEquals(listOf(a.id), store.topConfusions(listOf(a, b), limit = 12).map { it.id })

        // Once a real pair exists the table is the only source, like Android.
        assertTrue(store.recordConfusion(b.id, a.id, now))
        assertEquals(listOf(b.id), store.topConfusions(listOf(a, b), limit = 12).map { it.id })
    }

    @Test
    fun scopedMetricsNeverCountAnotherCourse() {
        val settings = AppSettings()
        val now = localNoon()
        val sim = entry(id = "SIMPLIFIED:U+6C34", glyph = "水")
        val jp = entry(id = "JAPANESE:U+6C34", glyph = "水", mode = StudyMode.JAPANESE)

        store.grade(sim, grade = 3, settings = settings, task = "WRITE", elapsedMs = 1_000, strokes = 5, nowMs = now)
        store.grade(sim, grade = 1, settings = settings, task = "WRITE", elapsedMs = 1_500, strokes = 4, nowMs = now + 1)
        store.grade(jp, grade = 4, settings = settings, task = "MEANING", elapsedMs = 700, strokes = 0, nowMs = now + 2)

        val from = now - 60_000
        val to = now + 60_000
        val chars = listOf(sim, jp)

        val simMix = store.gradeMix(from, to, StudyMode.SIMPLIFIED)
        assertEquals(1, simMix.again)
        assertEquals(1, simMix.good)
        assertEquals(2, simMix.total)
        val jpMix = store.gradeMix(from, to, StudyMode.JAPANESE)
        assertEquals(1, jpMix.easy)
        assertEquals(1, jpMix.total)
        assertEquals(3, store.gradeMix(from, to).total)

        val simTasks = store.taskStats(from, to, StudyMode.SIMPLIFIED)
        assertEquals(setOf("WRITE"), simTasks.keys)
        assertEquals(2, simTasks.getValue("WRITE").reviews)
        val jpTasks = store.taskStats(from, to, StudyMode.JAPANESE)
        assertEquals(setOf("MEANING"), jpTasks.keys)
        assertEquals(1, jpTasks.getValue("MEANING").reviews)

        assertEquals(2_500L, store.practiceTimeMs(from, to, StudyMode.SIMPLIFIED))
        assertEquals(700L, store.practiceTimeMs(from, to, StudyMode.JAPANESE))
        assertEquals(9, store.writingPace(from, to, StudyMode.SIMPLIFIED)?.strokes)
        assertEquals(2_500L, store.writingPace(from, to, StudyMode.SIMPLIFIED)?.elapsedMs)
        assertEquals(null, store.writingPace(from, to, StudyMode.JAPANESE))

        assertEquals(listOf(sim.id), store.reviewedInRange(chars, from, to, mode = StudyMode.SIMPLIFIED).map { it.id })
        assertEquals(listOf(jp.id), store.reviewedInRange(chars, from, to, mode = StudyMode.JAPANESE).map { it.id })
        assertEquals(listOf(sim.id), store.recentMistakes(chars, from, to, mode = StudyMode.SIMPLIFIED).map { it.id })
        assertEquals(emptyList(), store.recentMistakes(chars, from, to, mode = StudyMode.JAPANESE).map { it.id })
        assertEquals(listOf(sim.id), store.recentlyLearned(chars, from, to, mode = StudyMode.SIMPLIFIED).map { it.id })
        assertEquals(listOf(jp.id), store.recentlyLearned(chars, from, to, mode = StudyMode.JAPANESE).map { it.id })
    }

    @Test
    fun xpIsGlobalLikeAndroid() {
        val settings = AppSettings()
        val now = localNoon()
        val sim = entry(id = "SIMPLIFIED:U+6C34", glyph = "水")
        val jp = entry(id = "JAPANESE:U+6C34", glyph = "水", mode = StudyMode.JAPANESE)

        store.grade(sim, grade = 3, settings = settings, nowMs = now)
        store.grade(jp, grade = 4, settings = settings, nowMs = now)

        val allXp = runBlocking { runBlocking { store.xpTotal(settings.dayStartHour) } }

        assertEquals(22, allXp)
        assertEquals(1, PlayerStats.forXp(allXp).level)
    }

    @Test
    fun legacyDocumentsKeepReviewsAndGainTheirCourse() {
        val now = localNoon()
        val legacy = IosProgressFile(
            version = 2,
            cards = mapOf(
                "SIMPLIFIED:U+6C34" to IosCardState(
                    id = "SIMPLIFIED:U+6C34",
                    firstAtMs = now,
                    lastAtMs = now,
                    history = listOf(IosReviewEvent(atMs = now, grade = 3, task = "WRITE")),
                ),
                "JAPANESE:U+6C34" to IosCardState(
                    id = "JAPANESE:U+6C34",
                    firstAtMs = now - 1_000,
                    lastAtMs = now - 1_000,
                    history = listOf(IosReviewEvent(atMs = now - 1_000, grade = 1, task = "WRITE")),
                ),
            ),
        )
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        assertTrue(store.importJson(json.encodeToString(IosProgressFile.serializer(), legacy)))

        assertEquals(2, store.totalReviews)
        assertEquals(
            1,
            store.activity(7, mode = StudyMode.SIMPLIFIED).sumOf { it.reviewed },
        )
        assertEquals(
            1,
            store.activity(7, mode = StudyMode.JAPANESE).sumOf { it.reviewed },
        )
        assertEquals(1, store.learnedTodayCount(StudyMode.SIMPLIFIED))
        assertEquals(1, store.topConfusions(store.decorate(listOf(
            entry(id = "SIMPLIFIED:U+6C34", glyph = "水"),
            entry(id = "JAPANESE:U+6C34", glyph = "水", mode = StudyMode.JAPANESE),
        )), limit = 12).size)
    }

    @Test
    fun oldJsonWithoutModeFieldsMigratesEveryEvent() {
        val now = localNoon()
        // A version-1 backup from before course scoping: no card mode, no event
        // mode, and no confusions field at all.
        val text = """
            {
              "version": 1,
              "cards": {
                "SIMPLIFIED:U+6C34": {
                  "id": "SIMPLIFIED:U+6C34",
                  "status": "REVIEW",
                  "reps": 2,
                  "firstAtMs": $now,
                  "lastAtMs": $now,
                  "history": [
                    {"atMs": $now, "grade": 3, "task": "WRITE"},
                    {"atMs": ${now + 1}, "grade": 1, "task": "WRITE"}
                  ]
                },
                "TRADITIONAL:U+6C34": {
                  "id": "TRADITIONAL:U+6C34",
                  "status": "REVIEW",
                  "reps": 1,
                  "firstAtMs": ${now - 1_000},
                  "lastAtMs": ${now - 1_000},
                  "history": [
                    {"atMs": ${now - 1_000}, "grade": 4, "task": "MEANING"}
                  ]
                }
              }
            }
        """.trimIndent()

        assertTrue(store.importJson(text))
        assertEquals(3, store.totalReviews)
        assertEquals(2, store.gradeMix(null, now + 60_000, StudyMode.SIMPLIFIED).total)
        assertEquals(1, store.gradeMix(null, now + 60_000, StudyMode.TRADITIONAL).total)

        // The migration writes the inferred course back into the document and
        // keeps every review event.
        val exported = store.exportJson()
        assertTrue(exported.contains("\"mode\":\"SIMPLIFIED\""))
        assertTrue(exported.contains("\"mode\":\"TRADITIONAL\""))
        assertEquals(3, Regex("\"atMs\"").findAll(exported).count())
    }

    private fun localNoon(): Long {
        val date = DayBoundary.date(
            Clock.System.now().toEpochMilliseconds(),
            DayBoundary.DEFAULT_HOUR,
        )
        return LocalDateTime(date, LocalTime(12, 0))
            .toInstant(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
    }

    @Test
    fun hardAdvancesTheKnownDotAndANoteNeverCreatesACard() {
        val settings = AppSettings()
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        val base = Clock.System.now().toEpochMilliseconds()
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = base)
        store.grade(han, grade = 2, settings = settings, task = "WRITE", nowMs = base + 1_000)

        val graded = assertNotNull(store.stateFor(han.id))
        assertEquals(2, graded.knownProgress, "Hard advances a known dot like Android")
        assertEquals(StudyStatus.KNOWN, graded.status)

        val fresh = entry(id = "SIMPLIFIED:U+5B66", glyph = "学")
        store.saveNote(fresh.id, "A note before the first lesson.")
        assertNull(store.stateFor(fresh.id), "a note must not create a phantom card")
        assertEquals("A note before the first lesson.", store.note(fresh.id))
        assertEquals(0, store.dueCount(listOf(fresh), settings))
    }

    @Test
    fun markKnownPlacesTheCardAheadAndNotDue() {
        val settings = AppSettings()
        val fresh = entry(id = "SIMPLIFIED:U+5B66", glyph = "学")
        store.setStatus(fresh.id, StudyStatus.KNOWN)

        val placed = assertNotNull(store.stateFor(fresh.id))
        assertEquals(2, placed.knownProgress)
        assertEquals(StudyStatus.KNOWN, placed.status)
        assertTrue(placed.dueAtMs > Clock.System.now().toEpochMilliseconds())
        assertEquals(0, store.dueCount(listOf(fresh), settings))

        store.setStatus(fresh.id, StudyStatus.LEARNING)
        val unmarked = assertNotNull(store.stateFor(fresh.id))
        assertEquals(0, unmarked.knownProgress)
        assertFalse(unmarked.dueAtMs > 0L)
    }

    @Test
    fun clearingAMemoryLevelKeepsHistoryAndXp() {
        val settings = AppSettings(dayStartHour = 4)
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        val now = Clock.System.now().toEpochMilliseconds()
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = now)
        assertEquals(10, runBlocking { store.xpTotal(settings.dayStartHour) })

        store.setMemoryLevel(han, MemoryLevel.SOLID)
        store.setMemoryLevel(han, null)

        assertNull(store.stateFor(han.id), "a cleared card is a new lesson again")
        assertEquals(1, store.totalReviewCount(), "the review history stays, like Android's review_log")
        assertEquals(10, runBlocking { store.xpTotal(settings.dayStartHour) }, "paid XP is not deleted with the placement")
        assertEquals(0, store.dueCount(listOf(han), settings))

        // Re-learning earns the first-review bonus again, as Android does after
        // its card row is deleted.
        val nextDay = now + 86_400_000L
        val relearned = store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = nextDay)
        assertEquals(10, relearned.xpAwarded)
        assertEquals(20, runBlocking { store.xpTotal(settings.dayStartHour) })
        assertNotNull(store.stateFor(han.id))
    }

    @Test
    fun trickyDueAndLearningStatusesMatchAndroid() {
        val settings = AppSettings(dayStartHour = 4)
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        val now = Clock.System.now().toEpochMilliseconds()
        repeat(5) { day ->
            store.grade(
                han,
                grade = 1,
                settings = settings,
                task = "WRITE",
                nowMs = now - (4 - day) * 86_400_000L,
            )
        }
        assertEquals(StudyStatus.LEECH, store.decorate(listOf(han)).single().status)

        // One pass clears a known dot but not the leech flag; the next pass
        // makes it known, exactly like Android's derived status.
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = now + 1_000L)
        assertEquals(StudyStatus.LEECH, store.decorate(listOf(han)).single().status)
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = now + 2_000L)
        assertEquals(StudyStatus.KNOWN, store.decorate(listOf(han)).single().status)

        val placed = entry(id = "SIMPLIFIED:U+5B66", glyph = "学")
        store.setMemoryLevel(placed, MemoryLevel.FAIR)
        assertEquals(StudyStatus.LEARNING, store.decorate(listOf(placed)).single().status)
    }

    @Test
    fun studyDaysCountsTheWholeHistoryNotJustTheActivityWindow() {
        val settings = AppSettings(dayStartHour = 4)
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        val base = Clock.System.now().toEpochMilliseconds()
        repeat(40) { day ->
            store.grade(
                han,
                grade = 3,
                settings = settings,
                task = "WRITE",
                nowMs = base - (39 - day) * 86_400_000L,
            )
        }
        assertEquals(40, runBlocking { store.studyDays(settings.dayStartHour) })
        assertEquals(35, store.activity(35, dayStartHour = settings.dayStartHour).count {
            it.reviewed + it.learned > 0
        })
    }

    @Test
    fun undoingAGradeOnAClearedCardRestoresItsHistory() {
        val settings = AppSettings(dayStartHour = 4)
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        val now = Clock.System.now().toEpochMilliseconds()
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = now)
        store.setMemoryLevel(han, MemoryLevel.SOLID)
        store.setMemoryLevel(han, null)
        assertEquals(1, store.totalReviewCount())
        val xpBefore = runBlocking { store.xpTotal(settings.dayStartHour) }

        val outcome = store.grade(
            han,
            grade = 3,
            settings = settings,
            task = "WRITE",
            nowMs = now + 86_400_000L,
        )
        assertEquals(true, store.undoGrade(outcome.undo))

        assertEquals(1, store.totalReviewCount(), "undo must not delete the retained history")
        assertEquals(xpBefore, runBlocking { store.xpTotal(settings.dayStartHour) })
        assertNull(store.stateFor(han.id), "the card returns to its cleared state")
    }

    @Test
    fun anAbsurdImportedDateCannotAllocateAnUnboundedChart() {
        val settings = AppSettings(dayStartHour = 4)
        val han = entry(id = "SIMPLIFIED:U+6C49", glyph = "汉")
        // 1970 is far enough back to exceed the chart cap.
        store.grade(han, grade = 3, settings = settings, task = "WRITE", nowMs = 0L)

        val activity = store.activity(0, dayStartHour = settings.dayStartHour)
        assertTrue(activity.size in 1..3660)
        assertTrue(store.learnedHistory(0, dayStartHour = settings.dayStartHour).size <= 3660)
    }

    @Test
    fun theForecastHonoursTheScriptFilters() {
        val kana = entry(id = "JAPANESE:U+3042", glyph = "あ", mode = StudyMode.JAPANESE)
        val kanji = entry(id = "JAPANESE:U+6F22", glyph = "漢", mode = StudyMode.JAPANESE)
        store.setMemoryLevel(kana, MemoryLevel.SHAKY)
        store.setMemoryLevel(kanji, MemoryLevel.SHAKY)

        val all = AppSettings(includeHiragana = true)
        val noKana = AppSettings(includeHiragana = false)
        val today = DayBoundary.date(Clock.System.now().toEpochMilliseconds(), all.dayStartHour)

        val withKana = store.dueForecast(listOf(kana, kanji), all, 14, today, all.dayStartHour)
        val withoutKana = store.dueForecast(listOf(kana, kanji), noKana, 14, today, noKana.dayStartHour)
        assertEquals(2, withKana.sumOf { it.due })
        assertEquals(1, withoutKana.sumOf { it.due })
    }

    private fun entry(
        id: String = "han-1",
        glyph: String = "汉",
        mode: StudyMode = StudyMode.SIMPLIFIED,
    ) = CharacterEntry(
        id = id,
        character = glyph,
        reading = "han4",
        meaning = "Han",
        mode = mode,
        level = 1,
        levelLabel = "HSK 1",
    )
}
