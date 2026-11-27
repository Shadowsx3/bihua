package com.bassmd.bihua.progress

import com.bassmd.bihua.settings.DayBoundary
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/** One stored review, reduced to the fields the XP rules need. */
data class XpReview(
    val atMs: Long,
    val grade: Int,
)

/**
 * A card's review history and the state it had before that history began.
 *
 * [existedBeforeHistory] is true for a card that was placed by a known-list
 * import or a manual memory level; Android creates the card row without a
 * review, so the first stored review is not the card's first review and earns
 * no first-review bonus.
 */
data class XpCard(
    val reviews: List<XpReview>,
    val existedBeforeHistory: Boolean = false,
    val knownDotsBefore: Int = 0,
)

/**
 * The XP rules Android's progress store applies. Kept in shared code so the
 * level shown on Home and the session's XP feedback can never drift from the
 * Android ledger.
 */
object XpRules {
    const val FIRST_REVIEW_BONUS = 4
    const val KNOWN_BONUS = 20

    fun base(grade: Int): Int = when (grade) {
        1 -> 2
        2 -> 4
        3 -> 6
        else -> 8
    }

    fun award(grade: Int, firstReview: Boolean, becomesKnown: Boolean): Int =
        base(grade) +
            if (firstReview) FIRST_REVIEW_BONUS else 0 +
            if (becomesKnown) KNOWN_BONUS else 0

    /** How known dots move after one grade; Again clears them, others add one. */
    fun nextKnownDots(knownDots: Int, grade: Int): Int =
        if (grade == 1) 0 else (knownDots + 1).coerceAtMost(2)

    fun isKnown(knownDots: Int): Boolean = knownDots >= 2
}

/**
 * Replays stored reviews with the same one-row-per-card-per-study-day ledger
 * Android writes to `xp_log`. Only the first review of a card in a study day
 * awards XP; the first-ever review adds 4, and the review that turns a card
 * known adds 20.
 */
object XpLedger {

    fun totalXp(
        cards: Iterable<XpCard>,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): Int {
        var total = 0
        cards.forEach { card ->
            if (card.reviews.isEmpty()) return@forEach
            var knownDots = card.knownDotsBefore.coerceIn(0, 2)
            var firstReview = !card.existedBeforeHistory
            var lastRewardedDay: LocalDate? = null
            card.reviews
                .sortedBy { it.atMs }
                .forEach { review ->
                    val knownBefore = XpRules.isKnown(knownDots)
                    knownDots = XpRules.nextKnownDots(knownDots, review.grade)
                    val becomesKnown = !knownBefore && XpRules.isKnown(knownDots)
                    val day = DayBoundary.date(review.atMs, dayStartHour, zone)
                    if (day != lastRewardedDay) {
                        total += XpRules.award(
                            grade = review.grade,
                            firstReview = firstReview,
                            becomesKnown = becomesKnown,
                        )
                        lastRewardedDay = day
                    }
                    // The first-review bonus is once per card, not once per day.
                    firstReview = false
                }
        }
        return total
    }

    /**
     * XP the next review would add. [alreadyRewardedToday] is true when the
     * card already has a rewardable review in the same study day, which is
     * exactly the row Android's `xp_log` primary key rejects.
     */
    fun nextAward(
        grade: Int,
        firstReview: Boolean,
        knownDotsBefore: Int,
        alreadyRewardedToday: Boolean,
    ): Int {
        if (alreadyRewardedToday) return 0
        val becomesKnown = !XpRules.isKnown(knownDotsBefore) &&
            XpRules.isKnown(XpRules.nextKnownDots(knownDotsBefore, grade))
        return XpRules.award(grade, firstReview = firstReview, becomesKnown = becomesKnown)
    }
}
