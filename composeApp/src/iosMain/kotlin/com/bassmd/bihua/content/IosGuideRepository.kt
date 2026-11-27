@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.content

import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

/** Stroke guides from the Android content database, sharded and loaded on demand. */
class IosGuideRepository {
    private val json = Json { ignoreUnknownKeys = true }
    // 32 shards are roughly 29 MB in total. A learner can meet many glyphs in
    // one session, so keep only the few shards around the current character;
    // the least recently used shard is dropped instead of growing forever.
    private val shards = IosLruCache<Int, Map<String, GuideDto>>(SHARD_CACHE_SIZE)
    private val shardLock = Mutex()

    suspend fun guide(glyphGroupId: String): CharacterGuide? = withContext(Dispatchers.Default) {
        try {
            loadGuide(glyphGroupId)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun loadGuide(glyphGroupId: String): CharacterGuide? {
        val shard = glyphGroupId.sumOf { it.code } % SHARD_COUNT
        val entries = shardLock.withLock {
            shards.getOrPut(shard) { load(shard) }
        }
        val dto = entries[glyphGroupId] ?: return null
        return CharacterGuide(
            strokes = dto.strokes.map { stroke ->
                GuideStroke(
                    points = stroke.points.map { Offset(it[0], it[1]) },
                    pathData = stroke.path,
                )
            },
            source = dto.source,
            kana = dto.kana,
        )
    }

    private fun load(shard: Int): Map<String, GuideDto> {
        val name = "guide_${shard.toString().padStart(2, '0')}"
        val path = platform.Foundation.NSBundle.mainBundle.pathForResource(name, ofType = "json")
            ?: error("Missing stroke guide $name.json")
        val text = NSString.stringWithContentsOfFile(
            path = path,
            encoding = NSUTF8StringEncoding,
            error = null,
        ) ?: error("Could not read $path")
        return json.decodeFromString(
            MapSerializer(String.serializer(), GuideDto.serializer()),
            text,
        )
    }
}

private const val SHARD_COUNT = 32
private const val SHARD_CACHE_SIZE = 6

@Serializable
private data class GuideDto(
    val source: String = "",
    val kana: Boolean = false,
    val strokes: List<GuideStrokeDto> = emptyList(),
)

@Serializable
private data class GuideStrokeDto(
    val points: List<List<Float>> = emptyList(),
    val path: String? = null,
)
