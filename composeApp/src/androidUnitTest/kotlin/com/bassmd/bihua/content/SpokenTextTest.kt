package com.bassmd.bihua.content

import org.junit.Assert.assertEquals
import org.junit.Test

class SpokenTextTest {

    @Test
    fun koreanHanjaUsesItsHangulName() {
        assertEquals("오", SpokenText.character("五", "오", StudyMode.KOREAN))
        assertEquals("일", SpokenText.character("一", "일", StudyMode.KOREAN))
    }

    @Test
    fun koreanFallsBackToTheGlyphWhenNoReadingExists() {
        assertEquals("五", SpokenText.character("五", "", StudyMode.KOREAN))
        assertEquals("五", SpokenText.character("五", "  ", StudyMode.KOREAN))
    }

    @Test
    fun chineseAndJapaneseSpeakTheCharacter() {
        assertEquals("五", SpokenText.character("五", "wǔ", StudyMode.SIMPLIFIED))
        assertEquals("五", SpokenText.character("五", "ご", StudyMode.JAPANESE))
    }

    @Test
    fun koreanWordUsesTheReading() {
        assertEquals("오", SpokenText.word("五", "오", StudyMode.KOREAN))
        assertEquals("five", SpokenText.word("five", "five", StudyMode.SIMPLIFIED))
    }
}
