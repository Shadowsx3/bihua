package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KnownImportTest {

    @Test
    fun daysStayInsideTheSpreadWindow() {
        val offsets = KnownImport.assignDays(entries(120))
        assertEquals(120, offsets.size)
        assertTrue(offsets.values.all { it in KnownImport.MIN_DAY..KnownImport.MAX_DAY })
    }

    @Test
    fun noDayGetsACliff() {
        val offsets = KnownImport.assignDays(entries(300)).values.toList()
        val counts = offsets.groupingBy { it }.eachCount()
        val cap = ((300 + KnownImport.DAYS - 1) / KnownImport.DAYS) + 2
        assertTrue(counts.values.all { it <= cap }, "counts=$counts cap=$cap")
    }

    @Test
    fun placementIsStableAcrossRuns() {
        val first = KnownImport.assignDays(entries(40))
        val second = KnownImport.assignDays(entries(40).shuffled())
        assertEquals(first, second)
    }

    @Test
    fun stabilityRisesWithLevelWithoutLeavingTheWindow() {
        val entry = entry(1, "a", level = 9)
        val offset = KnownImport.stableDay(entry)
        assertTrue(offset in KnownImport.MIN_DAY..KnownImport.MAX_DAY)
        assertTrue(KnownImport.stabilityDays(entry, offset) >= offset)
    }

    private fun entries(count: Int): List<CharacterEntry> =
        (0 until count).map { index -> entry(index, "U+${0x4E00 + index}", level = 1 + index % 9) }

    private fun entry(index: Int, text: String, level: Int) = CharacterEntry(
        id = "SIMPLIFIED:$index",
        character = text,
        reading = "ai4",
        meaning = "love",
        mode = StudyMode.SIMPLIFIED,
        level = level,
    )
}
