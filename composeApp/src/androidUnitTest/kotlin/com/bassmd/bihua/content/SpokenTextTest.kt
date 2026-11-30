package com.bassmd.bihua.content

import org.junit.Assert.assertEquals
import org.junit.Test

class SpokenTextTest {

    @Test
    fun hangulLettersAreSpokenByName() {
        assertEquals("이응", SpokenText.reading("ㅇ", "-", StudyMode.KOREAN))
        assertEquals("기역", SpokenText.glyph("ㄱ", StudyMode.KOREAN))
        assertEquals("오", SpokenText.word("ㅗ", "o", StudyMode.KOREAN))
    }

    @Test
    fun hangulSyllablesAndWordsAreSpokenAsHangul() {
        assertEquals("가", SpokenText.reading("가", "ga", StudyMode.KOREAN))
        assertEquals("가방", SpokenText.word("가방", "gabang", StudyMode.KOREAN))
    }

    @Test
    fun hanjaKeepsTheReadingWhereTheScreenAlreadyUsedIt() {
        assertEquals("오", SpokenText.reading("五", "오", StudyMode.KOREAN))
    }

    @Test
    fun hanjaKeepsTheGlyphWhereTheScreenAlreadySpokeTheCharacter() {
        assertEquals("五", SpokenText.glyph("五", StudyMode.KOREAN))
        assertEquals("五", SpokenText.glyph("五", StudyMode.SIMPLIFIED))
        assertEquals("五", SpokenText.glyph("五", StudyMode.JAPANESE))
    }

    @Test
    fun missingReadingFallsBackToTheCharacter() {
        assertEquals("五", SpokenText.reading("五", "", StudyMode.KOREAN))
        assertEquals("五", SpokenText.reading("五", "  ", StudyMode.KOREAN))
    }

    @Test
    fun chineseAndJapaneseKeepTheCharacter() {
        assertEquals("五", SpokenText.reading("五", "wǔ", StudyMode.SIMPLIFIED))
        assertEquals("五", SpokenText.reading("五", "ご", StudyMode.JAPANESE))
        assertEquals("five", SpokenText.word("five", "five", StudyMode.SIMPLIFIED))
    }
}
