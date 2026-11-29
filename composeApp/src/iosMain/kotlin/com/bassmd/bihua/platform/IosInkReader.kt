package com.bassmd.bihua.platform

import androidx.compose.ui.geometry.Offset
import com.bassmd.bihua.ai.InkCandidate
import com.bassmd.bihua.ai.InkReader
import com.bassmd.bihua.ai.RecognitionSanitizer
import com.bassmd.bihua.ai.RecognitionResult
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ink.InkStroke
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The iOS reader, bridging to the ML Kit pod through the Swift seam. One
 * recognition runs at a time; the bridge writes JSON to the app's files and
 * calls back through `onRequest`.
 */
class IosInkReader(
    private val onRequest: (String) -> Unit,
    onRequestModel: ((String) -> Unit)? = null,
) : InkReader {
    private val mutex = Mutex()
    private var sequence = 0

    init {
        if (onRequestModel != null) IosInkModels.requestModel = onRequestModel
    }

    override suspend fun canReadNow(mode: StudyMode): Boolean = IosInkModels.isReady(mode)

    override suspend fun prepare(mode: StudyMode): Boolean = IosInkModels.prepare(mode)

    override suspend fun modelStatus(mode: StudyMode) = IosInkModels.status(mode)

    override suspend fun recognize(
        strokes: List<InkStroke>,
        mode: StudyMode,
        target: String?,
    ): RecognitionResult = mutex.withLock {
        if (!IosInkCheck.available || strokes.isEmpty()) {
            return@withLock RecognitionResult(emptyList(), IosInkCheck.available)
        }
        sequence += 1
        val requestId = sequence
        // Include the reader identity: two live readers must not overwrite each
        // other's request file.
        val name = "ink-check-${hashCode()}-$requestId.json"
        val json = IosInkCheck.requestJson(
            id = requestId,
            mode = mode,
            expected = target.orEmpty(),
            strokes = strokes.map { stroke ->
                stroke.points.map { Offset(it.x, it.y) }
            },
        )
        if (!Services.current.files.writeBytes(name, json.encodeToByteArray())) {
            return@withLock RecognitionResult(emptyList(), false)
        }
        val deferred = CompletableDeferred<InkCheckResponse>()
        IosInkCheck.pending = PendingInkCheck(requestId) { response -> deferred.complete(response) }
        try {
            onRequest("${Services.current.files.filesDir}/$name")
            val response = withTimeoutOrNull(30_000L) { deferred.await() }
            when {
                response == null -> RecognitionResult(emptyList(), false)
                !response.available -> RecognitionResult(emptyList(), false)
                response.error == "busy" -> RecognitionResult(emptyList(), false)
                else -> {
                    val raw = response.candidates.map { InkCandidate(it, null) }
                    val cleaned = if (target != null && target.length > 1) {
                        RecognitionSanitizer.sanitizeWord(raw, target, mode)
                    } else {
                        RecognitionSanitizer.sanitize(raw, target, mode)
                    }
                    RecognitionResult(
                        candidates = cleaned,
                        modelReady = response.error == null,
                        preparing = response.error != null && response.error != "recognize",
                    )
                }
            }
        } finally {
            if (IosInkCheck.pending?.id == requestId) IosInkCheck.pending = null
            runCatching { Services.current.files.delete(name) }
        }
    }

    override fun close() = Unit
}
