package com.bassmd.bihua.practice

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.WordContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PracticeExamplesTest {
    private fun entry(vararg words: WordContext) = CharacterEntry(
        id = "SIMPLIFIED:U+7231",
        character = "爱",
        reading = "ai4",
        meaning = "to love",
        mode = StudyMode.SIMPLIFIED,
        level = 1,
        words = words.toList(),
    )

    private fun word(
        value: String,
        reading: String = "reading",
        meaning: String = "meaning",
        mature: Boolean = false,
    ) = WordContext(
        word = value,
        reading = reading,
        meaning = meaning,
        mature = mature,
    )

    @Test
    fun examplesComeFromTheTargetWordListAndPreferMultiCharacterWords() {
        val result = practiceExampleWords(
            entry(
                word("爱"),
                word("爱好", reading = "àihào", meaning = "hobby"),
                word("爱情", reading = "àiqíng", meaning = "love"),
                word("爱人", reading = "àiren", meaning = "spouse"),
            ),
            includeMature = false,
        )

        assertEquals(listOf("爱好", "爱情"), result.map { it.word })
        assertEquals(listOf("àihào", "àiqíng"), result.map { it.reading })
        assertEquals(listOf("hobby", "love"), result.map { it.meaning })
    }

    @Test
    fun matureExamplesStayHiddenUntilTheSettingAllowsThem() {
        val target = entry(
            word("恋爱", mature = true, meaning = "romance"),
            word("爱心", meaning = "kindness"),
        )

        assertEquals(listOf("爱心"), practiceExampleWords(target, false).map { it.word })
        assertEquals(
            listOf("恋爱", "爱心"),
            practiceExampleWords(target, true).map { it.word },
        )
    }

    @Test
    fun anEmptyCourseListStaysEmptyInsteadOfInventingASentence() {
        assertTrue(practiceExampleWords(entry(), includeMature = true).isEmpty())
    }

    @Test
    fun duplicateOrBlankRowsAreSkipped() {
        val result = practiceExampleWords(
            entry(
                word("", meaning = "blank"),
                word("爱好", meaning = ""),
                word("爱心", meaning = "kindness"),
                word("爱心", meaning = "kindness again"),
            ),
            includeMature = false,
        )

        assertEquals(listOf("爱心"), result.map { it.word })
        assertEquals(listOf("kindness"), result.map { it.meaning })
    }
}
