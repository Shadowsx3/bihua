package com.bassmd.bihua.learn

import com.bassmd.bihua.fsrs.Fsrs7
import com.bassmd.bihua.fsrs.FsrsGrade
import com.bassmd.bihua.fsrs.Sbd7
import com.bassmd.bihua.settings.MemoryModel
import kotlin.math.roundToInt

/** Human-readable interval for a grade button, not a full duration formatter. */
fun formatGradeInterval(days: Float): String {
    val minutes = (days.coerceAtLeast(0f) * 1_440f).coerceAtLeast(1f)
    return when {
        minutes < 60f -> "${minutes.roundToInt()}m"
        days < 1f -> "${(minutes / 60f).roundToInt()}h"
        days < 30f -> "${days.roundToInt()}d"
        days < 365f -> "${(days / 30f).roundToInt()}mo"
        else -> {
            val years = days / 365f
            if (years < 10f) {
                String.format(java.util.Locale.US, "%.1fy", years)
            } else {
                "${years.roundToInt()}y"
            }
        }
    }
}

/**
 * What each grade would do to the schedule. The learner sees this before
 * choosing, so the buttons stop being a guess about the algorithm.
 */
fun gradeIntervalLabels(
    card: com.bassmd.bihua.progress.CardSnapshot?,
    weights: FloatArray,
    nowMs: Long,
    onlyAgainAndGood: Boolean = false,
    model: MemoryModel = MemoryModel.FSRS7,
    sbdWeights: FloatArray = Sbd7.DEFAULT_W,
    desiredRetention: Float = 0.90f,
): Map<Grade, String> {
    val elapsed = if (card == null) {
        0f
    } else {
        (nowMs - card.lastReviewAtMs).coerceAtLeast(0L) / 86_400_000f
    }
    return Grade.entries
        .filter { it.available(onlyAgainAndGood) }
        .associateWith { grade ->
            val days = if (model == MemoryModel.SBD) {
                if (card == null) {
                    Sbd7.firstReview(
                        grade.toFsrs().value,
                        nowMs,
                        desiredRetention = desiredRetention,
                        w = sbdWeights,
                    ).intervalDays
                } else {
                    Sbd7.review(
                        card.sbd ?: Sbd7.fromFsrs(card.memory),
                        grade.toFsrs().value,
                        elapsed,
                        nowMs,
                        desiredRetention = desiredRetention,
                        w = sbdWeights,
                    ).intervalDays
                }
            } else {
                val review = if (card == null) {
                    Fsrs7.firstReview(
                        grade.toFsrs(),
                        nowMs,
                        desiredRetention = desiredRetention,
                        w = weights,
                    )
                } else {
                    Fsrs7.review(
                        card.memory,
                        grade.toFsrs(),
                        elapsed,
                        nowMs,
                        desiredRetention = desiredRetention,
                        w = weights,
                    )
                }
                review.intervalDays
            }
            formatGradeInterval(
                if (grade == Grade.AGAIN) days.coerceAtLeast(1f / 1_440f) else days,
            )
        }
}
