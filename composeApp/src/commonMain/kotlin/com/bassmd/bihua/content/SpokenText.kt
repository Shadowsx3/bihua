package com.bassmd.bihua.content

/**
 * The best text to hand to a TTS engine.
 *
 * Korean engines read Hangul reliably but often mispronounce a Hanja glyph, so
 * Korean speech always uses the Hangul reading (the eum). That is the Hanja's
 * Korean name: 五 is spoken as 오, not as the glyph. Chinese and Japanese
 * engines expect the character itself.
 */
object SpokenText {

    fun character(character: String, reading: String, mode: StudyMode): String =
        if (mode == StudyMode.KOREAN) {
            reading.substringBefore('/').trim().ifBlank { character }
        } else {
            character
        }

    fun word(word: String, reading: String, mode: StudyMode): String =
        if (mode == StudyMode.KOREAN) {
            reading.substringBefore('/').trim().ifBlank { word }
        } else {
            word
        }
}
