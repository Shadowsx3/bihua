package com.bassmd.bihua.content

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingCorrectionsTest {

    @Test
    fun polyphonicCardsKeepReadingAndGlossTogether() {
        assertEquals("dé", ReadingCorrections.reading("得", "de"))
        assertEquals("get; obtain; win", ReadingCorrections.meaning("得", "get; obtain; win"))
        assertEquals("zhǐ", ReadingCorrections.reading("只", "zhī"))
        assertEquals("dì", ReadingCorrections.reading("地", "de"))
        assertEquals("jiào", ReadingCorrections.reading("觉", "jué"))
        assertEquals("fó", ReadingCorrections.reading("佛", "fú"))
        assertEquals("qié", ReadingCorrections.reading("茄", "jiā"))
        assertEquals("zhù", ReadingCorrections.reading("著", "zhe"))
    }

    @Test
    fun otherCharactersAreUntouched() {
        assertEquals("ài", ReadingCorrections.reading("爱", "ài"))
        assertEquals("to love", ReadingCorrections.meaning("爱", "to love"))
    }
}
