package com.bassmd.bihua.widget

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.fsrs.FsrsMemory
import com.bassmd.bihua.progress.CardSnapshot
import com.bassmd.bihua.settings.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetSnapshotLogicTest {
    private fun entry(id: String, glyph: String) = CharacterEntry(
        id = id,
        character = glyph,
        reading = "yi",
        meaning = "one",
        mode = StudyMode.SIMPLIFIED,
        level = 1,
        glyphGroupId = "g-$glyph",
    )

    private fun card(characterId: String) = CardSnapshot(
        id = "char:$characterId",
        characterId = characterId,
        glyphGroupId = "g-一",
        mode = StudyMode.SIMPLIFIED.name,
        memory = FsrsMemory(4f, 3f, 5f),
        dueAtMs = 0L,
        lastReviewAtMs = 1L,
        reps = 2,
        lapses = 0,
        introducedAtMs = 1L,
        knownDots = 1,
        lastGrade = 3,
    )

    @Test
    fun introducedCharactersNoLongerCountAsNewLessons() {
        val introduced = entry("SIMPLIFIED:U+4E00", "一")
        val fresh = entry("SIMPLIFIED:U+4E8C", "二")
        val settings = AppSettings()
        val cards = mapOf("char:${introduced.id}" to card(introduced.id))

        assertEquals(
            1,
            remainingNewCount(listOf(introduced, fresh), settings, cards),
        )
        assertEquals(
            0,
            remainingNewCount(listOf(introduced), settings, cards),
        )
    }
}
