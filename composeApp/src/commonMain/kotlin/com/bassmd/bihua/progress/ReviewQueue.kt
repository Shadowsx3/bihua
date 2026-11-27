package com.bassmd.bihua.progress

import com.bassmd.bihua.settings.ReviewOrder
import kotlin.random.Random

/**
 * The scheduling facts that decide due order. Android's [CardSnapshot] and the
 * iOS store both expose this shape, so the queue has one implementation.
 */
interface DueCard {
    val dueAtMs: Long
    val lastReviewAtMs: Long
    val sLong: Float
    val sShort: Float
}

/**
 * Ordering for the due part of a session. Kept pure so the behaviour is tested
 * without a database. New characters are ordered separately by Curriculum.
 */
object ReviewQueue {

    fun <T : DueCard> order(
        due: List<T>,
        order: ReviewOrder,
        random: Random = Random.Default,
    ): List<T> = when (order) {
        ReviewOrder.RANDOM -> due.shuffled(random)
        ReviewOrder.WEAKEST_FIRST -> due.sortedWith(
            compareBy<T> { it.sLong }
                .thenBy { it.sShort }
                .thenBy { it.dueAtMs }
        )
        ReviewOrder.STRONGEST_FIRST -> due.sortedWith(
            compareByDescending<T> { it.sLong }
                .thenBy { it.dueAtMs }
        )
        ReviewOrder.OLDEST_FIRST -> due.sortedBy { it.lastReviewAtMs }
        ReviewOrder.NEWEST_FIRST -> due.sortedByDescending { it.lastReviewAtMs }
    }
}
