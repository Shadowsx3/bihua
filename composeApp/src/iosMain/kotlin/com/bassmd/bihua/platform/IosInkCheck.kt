package com.bassmd.bihua.platform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.bassmd.bihua.content.StudyMode
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class InkCheckPoint(val x: Float, val y: Float)

@Serializable
data class InkCheckRequest(
    val id: Int,
    val mode: String,
    val expected: String,
    val strokes: List<List<InkCheckPoint>>,
)

@Serializable
data class InkCheckResponse(
    val id: Int? = null,
    val available: Boolean = true,
    val candidates: List<String> = emptyList(),
    val error: String? = null,
)

/** One in-flight request. A late callback for an older id is ignored. */
data class PendingInkCheck(val id: Int, val complete: (InkCheckResponse) -> Unit)

/**
 * The ML Kit bridge. Swift writes the recognition result back through
 * [deliverInkCheckResult]; the app hides the check button when the pod is not
 * linked (simulator or a pod-free build).
 */
object IosInkCheck {
    var available by mutableStateOf(false)
    var pending: PendingInkCheck? = null

    fun requestJson(
        id: Int,
        mode: StudyMode,
        expected: String,
        strokes: List<List<Offset>>,
    ): String =
        Json.encodeToString(
            InkCheckRequest.serializer(),
            InkCheckRequest(
                id = id,
                mode = mode.name,
                expected = expected,
                strokes = strokes.map { stroke -> stroke.map { InkCheckPoint(it.x, it.y) } },
            ),
        )
}

fun setInkRecognitionAvailable(available: Boolean) {
    IosInkCheck.available = available
}

fun deliverInkCheckResult(json: String) {
    val response = runCatching {
        Json.decodeFromString(InkCheckResponse.serializer(), json)
    }.getOrElse { InkCheckResponse(available = false, error = it.message) }
    val pending = IosInkCheck.pending
    if (pending == null || response.id != pending.id) return
    IosInkCheck.pending = null
    pending.complete(response)
}
