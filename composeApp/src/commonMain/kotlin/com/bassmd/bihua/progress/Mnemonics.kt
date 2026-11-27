package com.bassmd.bihua.progress

import kotlinx.serialization.Serializable

@Serializable
/** A personal memory hook for one character in one script. */
data class MnemonicEntry(
    val mode: String,
    val character: String,
    val part1: String = "",
    val part2: String = "",
    val part3: String = "",
    val person: String = "",
    val place: String = "",
    val action: String = "",
    val story: String = "",
    val strength: Int = 3,
    val updatedAtMs: Long = 0,
) {
    fun hasContent(): Boolean = listOf(part1, part2, part3, person, place, action, story)
        .any { it.isNotBlank() }
}

@Serializable
/** One reusable person, place, or action in the learner's palace. */
data class PalacePeg(
    val mode: String,
    val kind: String,
    val label: String,
    val note: String = "",
    val updatedAtMs: Long = 0,
    /** Position inside its room; zero is the canonical order. */
    val order: Int = 0,
)
