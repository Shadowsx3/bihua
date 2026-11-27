package com.bassmd.bihua.progress

/** One word the learner has practised to completion, per script. */
data class WordPracticeEntry(
    val word: String,
    val reading: String,
    val meaning: String,
    val practicedAtMs: Long,
    val completions: Int,
    val mature: Boolean = false,
)
