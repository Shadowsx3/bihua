package com.bassmd.bihua.content

/**
 * The best text to hand to a TTS engine.
 *
 * A Hangul letter is always spoken by its name: ㅇ is 이응, ㄱ is 기역. For a
 * Hanja or a Hangul syllable, the call site keeps the choice it made before:
 * [reading] uses the reading where the screen already did, [glyph] uses the
 * character where it already did. That keeps the 1.1.3 Hanja behaviour intact.
 */
object SpokenText {

    /** Hangul letter name, else the reading (used by lessons and character detail). */
    fun reading(character: String, reading: String, mode: StudyMode): String =
        if (mode == StudyMode.KOREAN) {
            HangulLetters.name(character)
                ?: if (isHangulSyllable(character)) {
                    character
                } else {
                    reading.substringBefore('/').trim().ifBlank { character }
                }
        } else {
            character
        }

    /** Hangul letter name, else the character itself (used where the glyph was spoken). */
    fun glyph(character: String, mode: StudyMode): String =
        if (mode == StudyMode.KOREAN) {
            HangulLetters.name(character) ?: character
        } else {
            character
        }

    /** Hangul letter name, else the word reading. */
    fun word(word: String, reading: String, mode: StudyMode): String =
        if (mode == StudyMode.KOREAN) {
            HangulLetters.name(word)
                ?: if (word.any { it in '\uAC00'..'\uD7A3' }) {
                    word
                } else {
                    reading.substringBefore('/').trim().ifBlank { word }
                }
        } else {
            word
        }

    private fun isHangulSyllable(text: String): Boolean =
        text.length == 1 && text[0] in '\uAC00'..'\uD7A3'
}
