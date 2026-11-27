@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.spellbook

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

/** Loads the authored spellbook and puzzle parts bundled with the iOS app. */
class IosQuestRepository {
    private val json = Json { ignoreUnknownKeys = true }
    private var cachedParts: PuzzleParts? = null
    private var cachedSpells: List<Spell>? = null

    suspend fun load(mode: StudyMode, characters: List<CharacterEntry>): QuestData =
        withContext(Dispatchers.Default) {
            val parts = cachedParts ?: loadParts().also { cachedParts = it }
            val allSpells = cachedSpells ?: loadSpells().also { cachedSpells = it }
            val spells = Spellbook.forScript(allSpells, mode.name)
            val byGlyph = characters.associate { entry ->
                val spell = spells.firstOrNull { it.character == entry.character }
                entry.character to QuestSpell(
                    character = entry.character,
                    family = spell?.family.orEmpty(),
                    reading = entry.reading,
                    meaning = entry.meaning,
                )
            }
            QuestData(parts = parts, spells = spells, byGlyph = byGlyph)
        }

    private fun loadParts(): PuzzleParts {
        val path = platform.Foundation.NSBundle.mainBundle.pathForResource("puzzle_parts", ofType = "json")
            ?: error("Missing puzzle_parts.json")
        val text = read(path) ?: error("Could not read $path")
        val dto = json.decodeFromString(PuzzlePartsDto.serializer(), text)
        return PuzzleParts(
            familyNames = dto.familyNames,
            familyTags = dto.familyTags.mapValues { it.value.toSet() },
            obstacles = dto.obstacles.map { obstacle ->
                Obstacle(
                    id = obstacle.id,
                    prompt = obstacle.prompt,
                    lines = obstacle.lines,
                    need = obstacle.need,
                    accepts = obstacle.accepts.toSet(),
                )
            },
            outcomes = dto.outcomes,
            settings = dto.settings,
            times = dto.times.map { TimeOfDay(it.suffix, it.line) },
            weathers = dto.weathers.map { Weather(it.suffix, it.line) },
            settingTags = dto.settingTags.mapValues { it.value.toSet() },
            obstaclePlaces = dto.obstaclePlaces.mapValues { it.value.toSet() },
            obstacleSuccess = dto.obstacleSuccess,
        )
    }

    private fun loadSpells(): List<Spell> {
        val path = platform.Foundation.NSBundle.mainBundle.pathForResource("spellbook", ofType = "csv")
            ?: error("Missing spellbook.csv")
        val text = read(path) ?: error("Could not read $path")
        return Spellbook.parse(text.lineSequence())
    }

    private fun read(path: String): String? = NSString.stringWithContentsOfFile(
        path = path,
        encoding = NSUTF8StringEncoding,
        error = null,
    )
}

@Serializable
private data class PuzzlePartsDto(
    val familyNames: Map<String, String> = emptyMap(),
    val familyTags: Map<String, List<String>> = emptyMap(),
    val obstacles: List<ObstacleDto> = emptyList(),
    val outcomes: Map<String, List<String>> = emptyMap(),
    val settings: List<String> = emptyList(),
    val times: List<NamedLineDto> = emptyList(),
    val weathers: List<NamedLineDto> = emptyList(),
    val settingTags: Map<String, List<String>> = emptyMap(),
    val obstaclePlaces: Map<String, List<String>> = emptyMap(),
    val obstacleSuccess: Map<String, String> = emptyMap(),
)

@Serializable
private data class ObstacleDto(
    val id: String,
    val prompt: String,
    val lines: List<String> = emptyList(),
    val need: String = "",
    val accepts: List<String> = emptyList(),
)

@Serializable
private data class NamedLineDto(val suffix: String, val line: String)
