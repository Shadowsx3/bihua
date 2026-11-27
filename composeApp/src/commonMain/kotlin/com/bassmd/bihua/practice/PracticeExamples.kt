package com.bassmd.bihua.practice

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.WordContext
import com.bassmd.bihua.content.visible

/**
 * The examples shown after a practice check. They come only from the content
 * row for the target character; Practice never authors a sentence or invents a
 * word. Real words that contain more than the target come first, then the
 * character's own single-character word if that is all the course has.
 */
fun practiceExampleWords(
    entry: CharacterEntry,
    includeMature: Boolean,
    limit: Int = 2,
): List<WordContext> {
    if (limit <= 0) return emptyList()
    val words = entry.words
        .visible(includeMature)
        .filter { it.word.isNotBlank() && it.meaning.isNotBlank() }
        .distinctBy { it.word }
    val multiCharacter = words.filter { it.word != entry.character }
    return (multiCharacter + words)
        .distinctBy { it.word }
        .take(limit)
}
