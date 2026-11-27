package com.bassmd.bihua.ui

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import kotlin.test.Test
import kotlin.test.assertEquals

class ClipboardTextTest {

    private val entry = CharacterEntry(
        id = "SIMPLIFIED:爱",
        character = "爱",
        reading = "ai4",
        meaning = "love",
        mode = StudyMode.SIMPLIFIED,
        level = 1,
    )

    @Test
    fun characterAndMeaningAreCopiedAsShown() {
        assertEquals("爱", ClipboardText.character(entry))
        assertEquals("love", ClipboardText.meaning(entry))
    }

    @Test
    fun readingFollowsThePinyinSetting() {
        assertEquals("ài", ClipboardText.reading(entry, numbers = false))
        assertEquals("ai4", ClipboardText.reading(entry, numbers = true))
    }

    @Test
    fun aFullCardIsOneLinePerField() {
        assertEquals("爱\nài\nlove", ClipboardText.card(entry, numbers = false))
    }

    @Test
    fun wordCardUsesTheDisplayedReading() {
        val word = WordContext(word = "爱情", reading = "ai4qing2", meaning = "love")
        assertEquals(
            "爱情\nàiqíng\nlove",
            ClipboardText.wordCard(word, StudyMode.SIMPLIFIED, numbers = false),
        )
        assertEquals("爱情", ClipboardText.word(word))
        assertEquals("love", ClipboardText.wordMeaning(word))
    }

    @Test
    fun blankFieldsAreNotCopiedAsEmptyLines() {
        val word = WordContext(word = "好", reading = "", meaning = "good")
        assertEquals("好\ngood", ClipboardText.wordCard(word, StudyMode.SIMPLIFIED, numbers = false))
    }
}
