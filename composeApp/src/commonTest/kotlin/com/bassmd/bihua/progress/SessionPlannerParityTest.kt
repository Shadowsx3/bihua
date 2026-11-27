package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterOrder
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import com.bassmd.bihua.settings.EaseBack
import com.bassmd.bihua.settings.ReviewOrder
import com.bassmd.bihua.settings.SessionOrder
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The same facts run on Android and iOS through the shared planner. If a
 * platform drifts, one of these fails on that target.
 */
class SessionPlannerParityTest {

    private val now = 1_767_268_800_000L // 2026-01-01 12:00 UTC

    private fun entry(
        id: String,
        level: Int = 1,
        frequency: Int? = null,
        glyph: String = id,
        mode: StudyMode = StudyMode.SIMPLIFIED,
    ) = CharacterEntry(
        id = id,
        character = id,
        reading = "reading-$id",
        meaning = "meaning-$id",
        mode = mode,
        level = level,
        glyphGroupId = glyph,
        frequency = frequency,
    )

    private fun fact(
        dueAtMs: Long,
        lastReviewAtMs: Long,
        sLong: Float,
        sShort: Float = sLong / 2f,
        known: Boolean = false,
        leech: Boolean = false,
    ) = SessionCardFact(
        dueAtMs = dueAtMs,
        lastReviewAtMs = lastReviewAtMs,
        sLong = sLong,
        sShort = sShort,
        known = known,
        leech = leech,
    )

    @Test
    fun identicalFactsProduceTheSameOrderOnEveryPlatform() {
        val dueOld = entry("due-old", level = 1)
        val dueNew = entry("due-new", level = 2)
        val duePinned = entry("due-pinned", level = 3)
        val dueSkipped = entry("due-skipped", level = 4)
        val newHighLevel = entry("new-level-3", level = 3)
        val newLowLevel = entry("new-level-1", level = 1)
        val newPinned = entry("new-pinned", level = 2)
        val newSkipped = entry("new-skipped", level = 2)

        val characters = listOf(
            dueOld,
            dueNew,
            duePinned,
            dueSkipped,
            newHighLevel,
            newLowLevel,
            newPinned,
            newSkipped,
        )
        val cards = mapOf(
            dueOld.id to fact(dueAtMs = now - 300, lastReviewAtMs = 100, sLong = 1f),
            dueNew.id to fact(dueAtMs = now - 200, lastReviewAtMs = 200, sLong = 2f),
            duePinned.id to fact(dueAtMs = now - 100, lastReviewAtMs = 300, sLong = 3f),
            dueSkipped.id to fact(dueAtMs = now - 400, lastReviewAtMs = 50, sLong = 1f),
        )
        val base = AppSettings(
            dailyNewGoal = 3,
            reviewOrder = ReviewOrder.OLDEST_FIRST,
            characterOrder = CharacterOrder.CURRICULUM,
            priorityIds = setOf(duePinned.id, newPinned.id),
            skippedUntil = mapOf(
                dueSkipped.id to settingsDate(now),
                newSkipped.id to settingsDate(now),
            ),
        )

        // One card was already learned today, so two of the three lessons remain.
        val learnedToday = 1

        val reviewsFirst = plan(characters, cards, base, learnedToday, SessionOrder.REVIEWS_FIRST)
        assertEquals(
            listOf(duePinned.id, dueOld.id, dueNew.id, newPinned.id, newLowLevel.id),
            reviewsFirst,
        )

        val lessonsFirst = plan(characters, cards, base, learnedToday, SessionOrder.LESSONS_FIRST)
        assertEquals(
            listOf(newPinned.id, newLowLevel.id, duePinned.id, dueOld.id, dueNew.id),
            lessonsFirst,
        )

        val mixed = plan(
            characters,
            cards,
            base.copy(mixInterval = 2),
            learnedToday,
            SessionOrder.MIXED,
        )
        assertEquals(
            listOf(duePinned.id, dueOld.id, newPinned.id, dueNew.id, newLowLevel.id),
            mixed,
        )
    }

    @Test
    fun weakestFirstBreaksTiesByShortStabilityThenDueTime() {
        val first = entry("tie-first", level = 1)
        val second = entry("tie-second", level = 2)
        val third = entry("tie-third", level = 3)
        val cards = mapOf(
            first.id to fact(dueAtMs = now - 30, lastReviewAtMs = 1, sLong = 5f, sShort = 3f),
            second.id to fact(dueAtMs = now - 20, lastReviewAtMs = 2, sLong = 5f, sShort = 2f),
            third.id to fact(dueAtMs = now - 10, lastReviewAtMs = 3, sLong = 5f, sShort = 2f),
        )
        val settings = AppSettings(
            dailyNewGoal = 0,
            reviewOrder = ReviewOrder.WEAKEST_FIRST,
            sessionOrder = SessionOrder.REVIEWS_FIRST,
        )

        assertEquals(
            listOf(second.id, third.id, first.id),
            SessionPlanner.order(
                characters = listOf(first, second, third),
                cards = cards,
                settings = settings,
                learnedNewToday = 0,
                size = 10,
                nowMs = now,
            ),
        )
    }

    @Test
    fun newCardsFollowCurriculumOrFrequencyOrder() {
        val highLevel = entry("high-level", level = 3, frequency = 10)
        val midLevel = entry("mid-level", level = 2, frequency = 100)
        val lowLevel = entry("low-level", level = 1, frequency = 300)
        val characters = listOf(highLevel, midLevel, lowLevel)
        val settings = AppSettings(dailyNewGoal = 5, sessionOrder = SessionOrder.LESSONS_FIRST)

        assertEquals(
            listOf(lowLevel.id, midLevel.id, highLevel.id),
            SessionPlanner.order(
                characters = characters,
                cards = emptyMap(),
                settings = settings.copy(characterOrder = CharacterOrder.CURRICULUM),
                learnedNewToday = 0,
                size = 20,
                nowMs = now,
            ),
        )
        assertEquals(
            listOf(highLevel.id, midLevel.id, lowLevel.id),
            SessionPlanner.order(
                characters = characters,
                cards = emptyMap(),
                settings = settings.copy(characterOrder = CharacterOrder.FREQUENCY),
                learnedNewToday = 0,
                size = 20,
                nowMs = now,
            ),
        )
    }

    @Test
    fun easeBackLimitsTheRequestedSessionSize() {
        val characters = (1..15).map { entry("due-$it", level = 1) }
        val cards = characters.mapIndexed { index, character ->
            character.id to fact(
                dueAtMs = now - 1_000 + index,
                lastReviewAtMs = index.toLong(),
                sLong = index.toFloat(),
            )
        }.toMap()
        val easeBack = AppSettings(
            dailyNewGoal = 0,
            reviewOrder = ReviewOrder.OLDEST_FIRST,
            easeBackUntilMs = now + EaseBack.DAY_MS,
        )

        assertEquals(
            10,
            SessionPlanner.order(characters, cards, easeBack, 0, size = 20, nowMs = now).size,
        )
        assertEquals(
            4,
            SessionPlanner.order(characters, cards, easeBack, 0, size = 4, nowMs = now).size,
        )
    }

    @Test
    fun aStudyListIsPracticeOnDemandRegardlessOfTheNewLimitOrEaseBack() {
        val newInList = entry("list-new", level = 1)
        val dueLate = entry("list-due-late", level = 2)
        val dueEarly = entry("list-due-early", level = 3)
        val outside = entry("outside", level = 1)
        val characters = listOf(newInList, dueLate, dueEarly, outside)
        val cards = mapOf(
            dueLate.id to fact(dueAtMs = now - 10, lastReviewAtMs = 10, sLong = 2f),
            dueEarly.id to fact(dueAtMs = now - 100, lastReviewAtMs = 20, sLong = 1f),
            outside.id to fact(dueAtMs = now - 500, lastReviewAtMs = 5, sLong = 1f),
        )
        val settings = AppSettings(
            dailyNewGoal = 0,
            easeBackUntilMs = now + EaseBack.DAY_MS,
            priorityIds = setOf(newInList.id),
        )

        val plan = SessionPlanner.order(
            characters = characters,
            cards = cards,
            settings = settings,
            learnedNewToday = 5,
            size = 10,
            nowMs = now,
            onlyIds = setOf(newInList.id, dueLate.id, dueEarly.id),
        )
        assertEquals(listOf(dueEarly.id, dueLate.id, newInList.id), plan)
    }

    @Test
    fun sharedGlyphCardsCountOnceForTheDailyNewAllowance() {
        val dayStartHour = 4
        val start = DayBoundary.startMs(DayBoundary.date(now, dayStartHour), dayStartHour)
        val sharedCard = LearnedCard(
            cardId = "glyph:g-shan",
            mode = StudyMode.SIMPLIFIED,
            introducedAtMs = start + 1_000,
            shared = true,
        )
        val sameStoredCard = sharedCard.copy(mode = StudyMode.SIMPLIFIED)
        val oldCard = LearnedCard(
            cardId = "char:old",
            mode = StudyMode.SIMPLIFIED,
            introducedAtMs = start - 1,
            shared = false,
        )

        assertEquals(
            1,
            LearnedToday.count(
                cards = listOf(sharedCard, sameStoredCard, oldCard),
                nowMs = now,
                dayStartHour = dayStartHour,
                mode = StudyMode.JAPANESE,
                includeSharedGlyphs = true,
            ),
        )
        assertEquals(
            0,
            LearnedToday.count(
                cards = listOf(sharedCard, sameStoredCard, oldCard),
                nowMs = now,
                dayStartHour = dayStartHour,
                mode = StudyMode.JAPANESE,
                includeSharedGlyphs = false,
            ),
        )
    }

    @Test
    fun aSharedCardLearnedTodayConsumesOneLessonSlot() {
        val dayStartHour = 4
        val start = DayBoundary.startMs(DayBoundary.date(now, dayStartHour), dayStartHour)
        val learned = LearnedToday.count(
            cards = listOf(
                LearnedCard(
                    cardId = "glyph:g-shan",
                    mode = StudyMode.SIMPLIFIED,
                    introducedAtMs = start + 1_000,
                    shared = true,
                ),
            ),
            nowMs = now,
            dayStartHour = dayStartHour,
            mode = StudyMode.JAPANESE,
            includeSharedGlyphs = true,
        )
        val characters = listOf(
            entry("new-1", level = 1),
            entry("new-2", level = 2),
            entry("new-3", level = 3),
        )

        val plan = SessionPlanner.order(
            characters = characters,
            cards = emptyMap(),
            settings = AppSettings(
                dailyNewGoal = 3,
                sessionOrder = SessionOrder.LESSONS_FIRST,
                shareIdenticalGlyphs = true,
            ),
            learnedNewToday = learned,
            size = 20,
            nowMs = now,
        )
        assertEquals(listOf("new-1", "new-2"), plan)
    }

    @Test
    fun randomReviewOrderIsRepeatableForASeed() {
        val characters = (1..6).map { entry("due-$it", level = 1) }
        val cards = characters.mapIndexed { index, character ->
            character.id to fact(
                dueAtMs = now - 1,
                lastReviewAtMs = index.toLong(),
                sLong = index.toFloat(),
            )
        }.toMap()
        val settings = AppSettings(
            dailyNewGoal = 0,
            reviewOrder = ReviewOrder.RANDOM,
            sessionOrder = SessionOrder.REVIEWS_FIRST,
        )

        val first = SessionPlanner.order(
            characters,
            cards,
            settings,
            0,
            size = 20,
            nowMs = now,
            random = Random(7),
        )
        val second = SessionPlanner.order(
            characters,
            cards,
            settings,
            0,
            size = 20,
            nowMs = now,
            random = Random(7),
        )
        assertEquals(first, second)
        assertEquals(characters.map { it.id }.toSet(), first.toSet())
    }

    private fun plan(
        characters: List<CharacterEntry>,
        cards: Map<String, SessionCardFact>,
        settings: AppSettings,
        learnedToday: Int,
        order: SessionOrder,
    ): List<String> = SessionPlanner.order(
        characters = characters,
        cards = cards,
        settings = settings.copy(sessionOrder = order),
        learnedNewToday = learnedToday,
        size = 20,
        nowMs = now,
    )

    private fun settingsDate(nowMs: Long): String =
        DayBoundary.date(nowMs, AppSettings().dayStartHour).toString()
}
