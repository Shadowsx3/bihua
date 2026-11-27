package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.Curriculum
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import com.bassmd.bihua.settings.EaseBack
import com.bassmd.bihua.settings.SessionOrder
import kotlin.random.Random

/**
 * One card's scheduling facts. A character absent from the map has never been
 * studied and belongs to the new-lesson pool.
 */
data class SessionCardFact(
    override val dueAtMs: Long,
    override val lastReviewAtMs: Long,
    override val sLong: Float,
    override val sShort: Float,
    val known: Boolean = false,
    val leech: Boolean = false,
) : DueCard

/** One card introduced today, used for the shared new-lesson allowance. */
data class LearnedCard(
    /** Stored card identity; shared glyph cards use one identity per glyph. */
    val cardId: String,
    val mode: StudyMode,
    val introducedAtMs: Long,
    /** True when this card is shared across scripts. */
    val shared: Boolean,
)

/**
 * The one session planner used by Android and iOS. It owns the ordering rules
 * that used to be copied into both stores: due order, curriculum new order,
 * pinning, list practice, the daily new allowance, mixing, and ease-back.
 *
 * [characters] is the platform's ordered pool (already limited to the active
 * script). [cards] maps a character id to its resolved card, so stores decide
 * how glyph sharing and legacy keys resolve. [learnedNewToday] is counted by
 * the store against its own day boundary and sharing setting.
 */
object SessionPlanner {

    fun order(
        characters: List<CharacterEntry>,
        cards: Map<String, SessionCardFact>,
        settings: AppSettings,
        learnedNewToday: Int,
        size: Int,
        nowMs: Long,
        onlyIds: Set<String>? = null,
        random: Random = Random.Default,
    ): List<String> {
        val skipped = settings.skippedIdsToday(settings.today(nowMs))
        val eligible = SessionFilter.eligible(characters, onlyIds, skipped)

        // A manual study list is practice on demand: scheduled due cards first,
        // then the rest of the list, regardless of the new-card limit.
        if (onlyIds != null) {
            return SessionFilter.prioritize(eligible, settings.priorityIds)
                .sortedBy { character ->
                    cards[character.id]?.dueAtMs?.takeIf { it <= nowMs } ?: Long.MAX_VALUE
                }
                .take(size)
                .map { it.id }
        }

        val due = eligible
            .mapNotNull { character ->
                cards[character.id]
                    ?.takeIf { it.dueAtMs <= nowMs }
                    ?.let { card ->
                        DueCharacter(
                            character = character,
                            dueAtMs = card.dueAtMs,
                            lastReviewAtMs = card.lastReviewAtMs,
                            sLong = card.sLong,
                            sShort = card.sShort,
                        )
                    }
            }
            .let { ReviewQueue.order(it, settings.reviewOrder, random) }
            .map { it.character }
            .let { SessionFilter.prioritize(it, settings.priorityIds) }

        val allowedNew = (settings.dailyNewGoal - learnedNewToday).coerceAtLeast(0)
        val fresh = eligible
            .filter { cards[it.id] == null }
            .let { Curriculum.order(it, settings.characterOrder) }
            .let { SessionFilter.prioritize(it, settings.priorityIds) }
            .take(allowedNew)

        val sessionLimit = if (EaseBack.isActive(settings.easeBackUntilMs, nowMs)) {
            EaseBack.sessionLimit(size)
        } else {
            size
        }
        val ordered = when (settings.sessionOrder) {
            SessionOrder.REVIEWS_FIRST -> due + fresh
            SessionOrder.LESSONS_FIRST -> fresh + due
            SessionOrder.MIXED -> mix(due, fresh, settings.mixInterval)
        }
        return ordered.take(sessionLimit).map { it.id }
    }

    private data class DueCharacter(
        val character: CharacterEntry,
        override val dueAtMs: Long,
        override val lastReviewAtMs: Long,
        override val sLong: Float,
        override val sShort: Float,
    ) : DueCard

    private fun <T> mix(reviews: List<T>, lessons: List<T>, every: Int): List<T> {
        if (reviews.isEmpty()) return lessons
        if (lessons.isEmpty()) return reviews
        val block = every.coerceIn(1, 20)
        val out = ArrayList<T>(reviews.size + lessons.size)
        var reviewIndex = 0
        var lessonIndex = 0
        while (reviewIndex < reviews.size || lessonIndex < lessons.size) {
            repeat(block) {
                if (reviewIndex < reviews.size) out += reviews[reviewIndex++]
            }
            if (lessonIndex < lessons.size) out += lessons[lessonIndex++]
        }
        return out
    }
}

/**
 * Counts cards introduced in the current study day. Shared glyph cards count
 * once, and count for every script when sharing is enabled.
 */
object LearnedToday {

    fun count(
        cards: List<LearnedCard>,
        nowMs: Long,
        dayStartHour: Int,
        mode: StudyMode? = null,
        includeSharedGlyphs: Boolean = false,
    ): Int {
        val start = DayBoundary.startMs(
            DayBoundary.date(nowMs, dayStartHour),
            dayStartHour,
        )
        return cards
            .asSequence()
            .filter { it.introducedAtMs >= start }
            .filter { card ->
                mode == null || card.mode == mode || (includeSharedGlyphs && card.shared)
            }
            .distinctBy { it.cardId }
            .count()
    }
}
