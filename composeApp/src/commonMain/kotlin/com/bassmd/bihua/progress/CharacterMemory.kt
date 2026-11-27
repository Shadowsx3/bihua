package com.bassmd.bihua.progress

/** How solid the learner says a character feels. */
enum class MemoryLevel(val label: String, val stabilityDays: Float, val knownDots: Int) {
    SHAKY("Shaky", 2f, 0),
    FAIR("Fair", 8f, 1),
    SOLID("Solid", 30f, 2),
    STRONG("Strong", 120f, 2),
}

data class ReviewEntry(
    val atMs: Long,
    val grade: Int,
    val intervalDays: Float,
    val elapsedMs: Long,
    val task: String = "WRITE",
    val strokes: Int = 0,
    val reason: String = "",
)
