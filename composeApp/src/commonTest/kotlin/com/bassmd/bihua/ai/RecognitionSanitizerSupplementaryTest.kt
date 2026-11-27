package com.bassmd.bihua.ai

import com.bassmd.bihua.content.StudyMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** Supplementary-plane Han must survive sanitizing as one code point. */
class RecognitionSanitizerSupplementaryTest {
    private val supplementary = "\uD840\uDC00"

    @Test
    fun singleSupplementaryHanIsAccepted() {
        assertEquals(
            listOf(supplementary),
            RecognitionSanitizer.sanitize(
                listOf(InkCandidate(supplementary, null), InkCandidate("a", null)),
                target = null,
                mode = StudyMode.SIMPLIFIED,
            ),
        )
    }

    @Test
    fun supplementaryTargetDrivesTheHanScript() {
        assertEquals(
            listOf(supplementary, "山"),
            RecognitionSanitizer.sanitize(
                listOf(
                    InkCandidate(supplementary, null),
                    InkCandidate("a", null),
                    InkCandidate("山", null),
                ),
                target = supplementary,
                mode = StudyMode.SIMPLIFIED,
            ),
        )
    }

    @Test
    fun wordSanitizeKeepsSupplementaryCodePoints() {
        val word = supplementary + "山"
        assertEquals(
            listOf(word, supplementary, "山"),
            RecognitionSanitizer.sanitizeWord(
                listOf(
                    InkCandidate(word, null),
                    InkCandidate(supplementary, null),
                    InkCandidate(supplementary + "山水", null),
                    InkCandidate("山", null),
                ),
                word = word,
                mode = StudyMode.SIMPLIFIED,
            ),
        )
    }

    @Test
    fun wordSanitizeRejectsCandidatesLongerThanTheWordInCodePoints() {
        val word = supplementary + "山"
        assertEquals(
            emptyList(),
            RecognitionSanitizer.sanitizeWord(
                listOf(InkCandidate(supplementary + "山水", null)),
                word = word,
                mode = StudyMode.SIMPLIFIED,
            ),
        )
    }

    @Test
    fun supplementaryWordAcceptsASupplementaryCandidate() {
        assertEquals(
            listOf(supplementary),
            RecognitionSanitizer.sanitizeWord(
                listOf(InkCandidate(supplementary, null)),
                word = supplementary,
                mode = StudyMode.SIMPLIFIED,
            ),
        )
    }
}
