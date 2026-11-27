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
    val mode: String,
    val expected: String,
    val strokes: List<List<InkCheckPoint>>,
)

@Serializable
data class InkCheckResponse(
    val available: Boolean = true,
    val candidates: List<String> = emptyList(),
    val error: String? = null,
)

/**
 * The ML Kit bridge. Swift writes the recognition result back through
 * [deliverInkCheckResult]; the app hides the check button when the pod is not
 * linked (simulator or a pod-free build).
 */
object IosInkCheck {
    var available by mutableStateOf(false)
    var pending: ((InkCheckResponse) -> Unit)? = null

    fun requestJson(mode: StudyMode, expected: String, strokes: List<List<Offset>>): String =
        Json.encodeToString(
            InkCheckRequest.serializer(),
            InkCheckRequest(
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
    IosInkCheck.pending = null
    pending?.invoke(response)
}
