package com.bassmd.bihua.content

/**
 * The HSK source pairs a few polyphonic characters with the gloss of a
 * different reading (得 de with "get", 只 zhī with "only", 地 de with "earth").
 * Keep the card's reading and gloss on the same pronunciation until the next
 * content rebuild can regenerate the table from the dictionary.
 */
object ReadingCorrections {

    private data class Fix(val reading: String, val meaning: String)

    private val fixes = mapOf(
        "得" to Fix("dé", "get; obtain; win"),
        "只" to Fix("zhǐ", "only; merely"),
        "地" to Fix("dì", "earth; ground"),
        "觉" to Fix("jiào", "to nap, to sleep"),
        "佛" to Fix("fó", "Buddha"),
        "茄" to Fix("qié", "eggplant"),
        "著" to Fix("zhù", "to show, to prove"),
    )

    /** Small kana are parts of a digraph, not full-size syllables. */
    private val smallKana = mapOf(
        "ゃ" to "small ya (digraph)",
        "ゅ" to "small yu (digraph)",
        "ょ" to "small yo (digraph)",
        "っ" to "small tsu (sokuon)",
        "ャ" to "small ya (digraph)",
        "ュ" to "small yu (digraph)",
        "ョ" to "small yo (digraph)",
        "ッ" to "small tsu (sokuon)",
    )

    fun reading(character: String, reading: String): String =
        fixes[character]?.reading ?: reading

    fun meaning(character: String, meaning: String): String =
        fixes[character]?.meaning ?: smallKana[character] ?: meaning
}
