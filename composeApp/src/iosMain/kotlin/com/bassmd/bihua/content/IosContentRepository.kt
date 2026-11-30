@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.content

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import platform.Foundation.NSBundle
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

/**
 * Read-only content for iOS, exported from the Android content database by
 * `scripts/export-ios-content.py`. At most the current and the previous mode
 * stay parsed: switching scripts back and forth does not re-parse, while a
 * long session cannot keep four full dictionaries resident.
 */
class IosContentRepository {
    private val json = Json { ignoreUnknownKeys = true }
    // Access-ordered so the mode used most recently is the one kept when a
    // third script is opened.
    private val cache = IosLruCache<StudyMode, LoadedContent>(2)
    private val cacheLock = Mutex()

    suspend fun variants(mode: StudyMode, character: String): Set<String> =
        withContext(Dispatchers.Default) {
            val entry = load(mode).characters.firstOrNull { it.character == character }
            fun split(field: String): List<String> = field
                .split(' ', ',', '/', '、', ';')
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != character }
            (split(entry?.traditional.orEmpty()) + split(entry?.simplified.orEmpty()))
                .toSet() + character
        }

    suspend fun meta(mode: StudyMode, character: String): CharacterMeta? =
        withContext(Dispatchers.Default) {
            load(mode).meta[character]
        }

    suspend fun characters(mode: StudyMode): List<CharacterEntry> =
        withContext(Dispatchers.Default) {
            load(mode).characters
        }

    /**
     * Characters that share the current character's sound, meaning, or radical
     * part. This mirrors the Android content query, using the bundled meta map
     * instead of SQLite.
     */
    suspend fun family(
        mode: StudyMode,
        character: String,
        limit: Int = 24,
    ): CharacterFamily? = withContext(Dispatchers.Default) {
        val loaded = load(mode)
        val meta = loaded.meta[character] ?: return@withContext null
        val byCharacter = loaded.meta
        val candidates = loaded.characters.filter { it.character != character }
        buildCharacterFamily(meta, candidates, { byCharacter[it.character] }, limit)
    }

    suspend fun find(mode: StudyMode, id: String): CharacterEntry? =
        withContext(Dispatchers.Default) { load(mode).characters.firstOrNull { it.id == id } }

    suspend fun searchWords(
        mode: StudyMode,
        query: String,
        limit: Int = 20,
        includeMature: Boolean = false,
    ): List<WordResult> = withContext(Dispatchers.Default) {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return@withContext emptyList()
        val words = load(mode).words
        words.asSequence()
            .filter { includeMature || !it.mature }
            .filter {
                it.word.contains(needle, ignoreCase = true) ||
                    it.meaning.contains(needle, ignoreCase = true) ||
                    Pinyin.matches(it.reading, needle) ||
                    Pinyin.readingContains(it.reading, needle) ||
                    (mode == StudyMode.JAPANESE &&
                        Romaji.normalise(Romaji.toHiragana(needle)).let { kana ->
                            kana.isNotEmpty() && Romaji.normalise(it.reading).contains(kana)
                        }) ||
                    (mode == StudyMode.KOREAN &&
                        Hangul.romanise(it.reading).lowercase().contains(needle))
            }
            // The same order as the Android dictionary: common first, then a
            // known frequency, shorter words, and finally the authored id.
            .sortedWith(
                compareByDescending<ContentWord> { it.common }
                    .thenBy { it.frequency == null }
                    .thenBy { it.frequency ?: Int.MAX_VALUE }
                    .thenBy { it.word.length }
                    .thenBy { it.id },
            )
            .take(limit)
            .map { word ->
                WordResult(
                    word = word.word,
                    reading = word.reading,
                    meaning = word.meaning,
                    characterId = word.characters.firstOrNull(),
                    mature = word.mature,
                )
            }
            .toList()
    }

    suspend fun words(
        mode: StudyMode,
        characterId: String,
        includeMature: Boolean = false,
    ): List<WordContext> = withContext(Dispatchers.Default) {
        val byCharacter = load(mode).wordsByCharacter[characterId]
        byCharacter
            ?.asSequence()
            ?.filter { includeMature || !it.mature }
            ?.sortedWith(
                compareByDescending<ContentWord> { it.common }
                    .thenBy { it.frequency == null }
                    .thenBy { it.frequency ?: Int.MAX_VALUE }
                    .thenBy { it.level ?: Int.MAX_VALUE }
                    .thenBy { it.word.length }
                    .thenBy { it.id },
            )
            ?.take(10)
            ?.map { it.toContext() }
            ?.toList()
            .orEmpty()
    }

    /** Resolves a word by its text, for list word practice. */
    suspend fun word(mode: StudyMode, text: String): WordContext? =
        withContext(Dispatchers.Default) {
            load(mode).words.firstOrNull { it.word == text }?.toContext()
        }

    suspend fun featuredWord(
        mode: StudyMode,
        epochDay: Int,
        includeMature: Boolean = false,
    ): WordContext? = withContext(Dispatchers.Default) {
        val allWords = load(mode).words
        // Same candidate rules and fixed order as Android: a curated list per
        // course, then a common, short, non-explicit fallback. Japanese and
        // Korean have no HSK level, so level must never be a requirement.
        val curated = FeaturedWords.forMode(mode)
        val byWord = allWords.associateBy { it.word }
        val curatedRows = curated.mapNotNull { byWord[it] }
            .filter { !it.mature }
            .sortedBy { (it.id * 2654435761) and 0x7fffffff }
            .shuffled(Random(mode.ordinal * 7919 + 13))
        val quality = allWords
            .filter { !it.mature || includeMature }
            .filter { it.word.length in 2..6 }
            .filter { it.meaning.isNotBlank() }
            .filter {
                val meaning = it.meaning.lowercase()
                listOf("variant", "surname", "place name", "archaic", "rare", "dialect", "abbr")
                    .none { bad -> bad in meaning }
            }
            .filter { it.common }
            .filter { it.word !in curated }
            .sortedBy { (it.id * 2654435761) and 0x7fffffff }
        val total = curatedRows.size + quality.size
        if (total <= 0) return@withContext null
        val startDay = kotlinx.datetime.LocalDate(2026, 11, 23).toEpochDays().toInt()
        val cycle = (((epochDay - startDay) % total) + total) % total
        val word = if (cycle < curatedRows.size) {
            curatedRows[cycle]
        } else {
            quality[cycle - curatedRows.size]
        }
        word.toContext()
    }

    private suspend fun load(mode: StudyMode): LoadedContent = cacheLock.withLock {
        cache.getOrPut(mode) { read(mode) }
    }

    private fun read(mode: StudyMode): LoadedContent {
        val name = "content_${mode.name.lowercase()}"
        val path = NSBundle.mainBundle.pathForResource(name, ofType = "json", inDirectory = "Content")
            ?: NSBundle.mainBundle.pathForResource(name, ofType = "json")
            ?: error("Missing iOS content resource $name.json")
        val text = NSString.stringWithContentsOfFile(
            path = path,
            encoding = NSUTF8StringEncoding,
            error = null,
        ) ?: error("Could not read $path")
        val file = json.decodeFromString(ContentFile.serializer(), text)
        val wordsByCharacter = mutableMapOf<String, MutableList<ContentWord>>()
        val words = file.words
        words.forEach { word ->
            word.characters.forEach { characterId ->
                wordsByCharacter.getOrPut(characterId) { mutableListOf() }.add(word)
            }
        }
        val characters = file.characters.map { entry ->
            CharacterEntry(
                id = entry.id,
                character = entry.character,
                reading = ReadingCorrections.reading(entry.character, entry.reading),
                readingAlt = entry.readingAlt,
                meaning = ReadingCorrections.meaning(entry.character, entry.meaning),
                traditional = entry.traditional,
                simplified = entry.simplified,
                mode = mode,
                level = entry.level,
                levelLabel = entry.levelLabel,
                status = StudyStatus.NEW,
                writingSet = entry.writingSet,
                words = wordsByCharacter[entry.id].orEmpty().map { it.toContext() },
                glyphGroupId = entry.glyphGroupId,
                strokeCount = entry.strokeCount,
                strokeSource = "",
                frequency = entry.frequency,
            )
        }
        return LoadedContent(
            characters = characters,
            words = words,
            wordsByCharacter = wordsByCharacter,
            meta = file.meta.mapValues { (_, value) ->
                CharacterMeta(
                    radical = value.radical,
                    decomposition = value.decomposition,
                    etymology = value.etymology,
                    etymologyType = value.etymologyType,
                    phonetic = value.phonetic,
                    semantic = value.semantic,
                )
            },
        )
    }
}

private fun ContentWord.toContext() = WordContext(
    word = word,
    reading = reading,
    meaning = meaning,
    level = level,
    common = common,
    mature = mature,
)

private data class LoadedContent(
    val characters: List<CharacterEntry>,
    val words: List<ContentWord>,
    val wordsByCharacter: Map<String, List<ContentWord>> = emptyMap(),
    val meta: Map<String, CharacterMeta>,
)

@Serializable
private data class ContentFile(
    val mode: String,
    val characters: List<ContentCharacter>,
    val words: List<ContentWord>,
    val meta: Map<String, ContentMeta> = emptyMap(),
)

@Serializable
private data class ContentCharacter(
    val id: String,
    val glyphGroupId: String,
    val character: String,
    val level: Int,
    val levelLabel: String,
    val listIndex: Int = 0,
    val reading: String,
    val readingAlt: String = "",
    val meaning: String,
    val traditional: String = "",
    val simplified: String = "",
    val writingSet: Boolean = false,
    val frequency: Int? = null,
    val strokeCount: Int = 0,
)

@Serializable
private data class ContentWord(
    val id: Int,
    val word: String,
    val reading: String,
    val meaning: String,
    val level: Int? = null,
    val common: Boolean = false,
    val mature: Boolean = false,
    val frequency: Int? = null,
    val characters: List<String> = emptyList(),
)

@Serializable
private data class ContentMeta(
    val radical: String = "",
    val decomposition: String = "",
    val etymology: String = "",
    val etymologyType: String = "",
    val phonetic: String = "",
    val semantic: String = "",
)
