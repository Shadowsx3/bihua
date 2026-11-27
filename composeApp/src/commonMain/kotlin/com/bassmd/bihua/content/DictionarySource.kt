package com.bassmd.bihua.content

import com.bassmd.bihua.progress.WordPracticeEntry

/**
 * The small read-only surface the shared dictionary needs from a platform
 * content store: word search, the examples for one character, and the words the
 * learner has already practised.
 */
interface DictionarySource {
    suspend fun searchWords(
        mode: StudyMode,
        query: String,
        limit: Int = 20,
        includeMature: Boolean = false,
    ): List<WordResult>

    suspend fun words(characterId: String, includeMature: Boolean = false): List<WordContext>

    suspend fun recentWordPractice(
        mode: StudyMode,
        limit: Int = 6,
        includeMature: Boolean = false,
    ): List<WordPracticeEntry>
}
