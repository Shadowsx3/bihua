package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry

/**
 * The shared placement rule for a known-list import. A bulk import must not
 * turn into one giant due day, so each character gets a stable day between
 * [MIN_DAY] and [MAX_DAY] after the import and the overflow is spread across
 * the window. Android and iOS use the same rule, so the same file produces the
 * same schedule on both platforms.
 */
object KnownImport {
    const val MIN_DAY = 10
    const val MAX_DAY = 45
    const val DAYS = MAX_DAY - MIN_DAY + 1

    /** Stable per-character due offsets, keyed by character id. */
    fun assignDays(characters: List<CharacterEntry>): Map<String, Int> {
        if (characters.isEmpty()) return emptyMap()
        val counts = IntArray(DAYS)
        val cap = ((characters.size + DAYS - 1) / DAYS) + 2
        val offsets = HashMap<String, Int>(characters.size)
        characters.forEach { character ->
            var offset = stableDay(character)
            var guard = 0
            while (counts[offset - MIN_DAY] >= cap && guard < DAYS) {
                offset = if (offset >= MAX_DAY) MIN_DAY else offset + 1
                guard++
            }
            counts[offset - MIN_DAY]++
            offsets[character.id] = offset
        }
        return offsets
    }

    /** The starting stability for an imported card, lifted a little by level. */
    fun stabilityDays(character: CharacterEntry, offsetDays: Int): Float {
        val levelBump = (character.level.coerceIn(1, 9) - 1) / 3
        return offsetDays.toFloat() + levelBump * 0.4f
    }

    fun dueAtMs(nowMs: Long, offsetDays: Int): Long = nowMs + offsetDays * 86_400_000L

    /** Deterministic across devices and runs, unlike a random or time seed. */
    fun stableDay(character: CharacterEntry): Int {
        val hash = stableHash(character.id)
        val levelBump = (character.level.coerceIn(1, 9) - 1) / 3
        return (MIN_DAY + hash % DAYS + levelBump).coerceIn(MIN_DAY, MAX_DAY)
    }

    private fun stableHash(text: String): Int {
        var hash = 0x811C9DC5.toInt()
        for (char in text) {
            hash = hash xor char.code
            hash *= 0x01000193
        }
        return hash and 0x7FFFFFFF
    }
}
