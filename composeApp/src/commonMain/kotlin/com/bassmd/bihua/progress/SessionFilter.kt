package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry

/**
 * The queue rules shared by Android and iOS: a list-scoped session keeps only
 * its own characters, skipped characters stay out, and pinned characters move
 * to the front without changing the order inside each group.
 */
object SessionFilter {

    fun eligible(
        characters: List<CharacterEntry>,
        onlyIds: Set<String>?,
        skippedIds: Set<String>,
    ): List<CharacterEntry> = characters.filter { entry ->
        (onlyIds == null || entry.id in onlyIds) && entry.id !in skippedIds
    }

    /** Prioritized characters first, preserving the order inside each group. */
    fun prioritize(
        characters: List<CharacterEntry>,
        priorityIds: Set<String>,
    ): List<CharacterEntry> =
        characters.filter { it.id in priorityIds } + characters.filter { it.id !in priorityIds }
}
