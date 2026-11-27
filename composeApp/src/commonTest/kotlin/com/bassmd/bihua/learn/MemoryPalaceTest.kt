package com.bassmd.bihua.learn

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemoryPalaceTest {

    private val initial = palaceRooms(StudyMode.SIMPLIFIED).first { it.key == "INITIAL" }
    private val tone = palaceRooms(StudyMode.SIMPLIFIED).first { it.key == "TONE" }

    @Test
    fun eachScriptGetsTheRoomsTheMethodNeeds() {
        assertEquals(
            listOf("INITIAL", "FINAL", "TONE"),
            palaceRooms(StudyMode.SIMPLIFIED).map { it.key },
        )
        assertEquals(listOf("PART"), palaceRooms(StudyMode.JAPANESE).map { it.key })
        assertEquals(listOf("HANJA_PART"), palaceRooms(StudyMode.KOREAN).map { it.key })
        assertTrue(palaceRooms(StudyMode.JAPANESE).single().acceptsNewAnchors)
        assertTrue(palaceGuide(StudyMode.SIMPLIFIED).size == 3)
    }

    @Test
    fun aNewAnchorGetsTheNextPositionAndKeepingItDoesNotMoveIt() {
        val first = upsertPalacePeg(
            emptyList(),
            PalacePeg("SIMPLIFIED", "INITIAL", "n", "Nora the nurse"),
        )
        val second = upsertPalacePeg(
            first,
            PalacePeg("SIMPLIFIED", "INITIAL", "m", "Mum"),
        )
        assertEquals(listOf(0, 1), second.map { it.order })
        assertEquals(listOf("n", "m"), palaceRoomPegs(second, initial).map { it.label })

        val edited = upsertPalacePeg(
            second,
            PalacePeg("SIMPLIFIED", "INITIAL", "n", "Nora at the park"),
        )
        assertEquals(2, edited.size)
        assertEquals(0, edited.first { it.label == "n" }.order)
        assertEquals("Nora at the park", edited.first { it.label == "n" }.note)
    }

    @Test
    fun fixedRoomsStayCanonicalUntilTheLearnerMovesAnAnchor() {
        val pegs = listOf(
            PalacePeg("SIMPLIFIED", "INITIAL", "sh", "A shopkeeper", order = 0),
            PalacePeg("SIMPLIFIED", "INITIAL", "b", "A baker", order = 0),
        )
        assertEquals(listOf("b", "sh"), palaceRoomPegs(pegs, initial).map { it.label })
        assertEquals(
            initial.units.take(3),
            palaceRoomUnits(initial, pegs).take(3),
        )

        val moved = pegs.mapIndexed { index, peg -> peg.copy(order = index + 1) }
        assertNull(movePalacePeg(moved, initial, "sh", up = true))
        val reordered = assertNotNull(
            movePalacePeg(moved, initial, "b", up = true),
        )
        assertEquals(listOf("b", "sh"), palaceRoomPegs(reordered, initial).map { it.label })
        assertEquals(listOf(0, 1), palaceRoomPegs(reordered, initial).map { it.order })
    }

    @Test
    fun movingPastTheEdgeIsANoOpAndRemovingDeletesOnlyThatAnchor() {
        val pegs = listOf(
            PalacePeg("SIMPLIFIED", "TONE", "1", "Gliding", order = 0),
            PalacePeg("SIMPLIFIED", "TONE", "2", "Climbing", order = 1),
        )
        assertNull(movePalacePeg(pegs, tone, "1", up = true))
        assertNull(movePalacePeg(pegs, tone, "2", up = false))

        val next = movePalacePeg(pegs, tone, "2", up = true)
        assertEquals(listOf("2", "1"), palaceRoomPegs(next.orEmpty(), tone).map { it.label })

        val removed = removePalacePeg(pegs, "SIMPLIFIED", "TONE", "1")
        assertEquals(listOf("2"), removed.map { it.label })
    }

    @Test
    fun partsRoomsListOnlyThePegsTheLearnerNamed() {
        val part = palaceRooms(StudyMode.JAPANESE).single()
        val pegs = listOf(
            PalacePeg("JAPANESE", "PART", "氵", "water", order = 1),
            PalacePeg("JAPANESE", "PART", "青", "blue-green", order = 0),
        )
        assertEquals(listOf("青", "氵"), palaceRoomUnits(part, pegs))
        assertEquals(listOf("青", "氵"), palaceRoomPegs(pegs, part).map { it.label })
    }

    @Test
    fun aPageFindsTheAnchorsItMentions() {
        val pegs = listOf(
            PalacePeg("SIMPLIFIED", "INITIAL", "m", "Mum"),
            PalacePeg("SIMPLIFIED", "INITIAL", "n", "Nora"),
            PalacePeg("SIMPLIFIED", "INITIAL", "l", "  "),
        )
        assertEquals(
            listOf("妈"),
            pagesUsingPeg(
                pegs.first(),
                listOf(
                    MnemonicEntry("SIMPLIFIED", "妈", person = "Mum"),
                    MnemonicEntry("SIMPLIFIED", "麻", story = "a field of flax"),
                ),
            ).map { it.character },
        )
        assertTrue(pagesUsingPeg(pegs.last(), listOf(MnemonicEntry("SIMPLIFIED", "妈"))).isEmpty())
        assertEquals("Mum glides", MnemonicEntry("SIMPLIFIED", "妈", story = "Mum glides").previewText())
    }
}
