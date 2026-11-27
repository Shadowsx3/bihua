package com.bassmd.bihua.progress

import kotlinx.datetime.LocalDate

/** Grade mix over a window, for the review-quality card. */
data class GradeMix(
    val again: Int,
    val hard: Int,
    val good: Int,
    val easy: Int,
) {
    val total: Int get() = again + hard + good + easy
    val passRate: Float get() = if (total == 0) 0f else (hard + good + easy).toFloat() / total
    val averageGrade: Float get() =
        if (total == 0) 0f else (again + hard * 2f + good * 3f + easy * 4f) / total
}

/** How one review type is going over a window. */
data class TaskStat(
    val reviews: Int,
    val passed: Int,
    val averageGrade: Float,
) {
    val passRate: Float get() = if (reviews == 0) 0f else passed.toFloat() / reviews
}

/** One row of the memory card: how many characters sit at a level and how well they are recalled. */
data class MemoryBucket(
    val level: MemoryLevel,
    val count: Int,
    val averageRecall: Float?,
)

/** One day of the upcoming review forecast. */
data class ForecastDay(
    val date: LocalDate,
    val due: Int,
)
