package com.bassmd.bihua.platform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bassmd.bihua.ai.InkModelSignals
import com.bassmd.bihua.ai.InkModelStatus
import com.bassmd.bihua.ai.inkModelStatus
import com.bassmd.bihua.content.StudyMode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * iOS ML Kit model state, mirroring Android's `ModelDownloads`: readiness is
 * real (is the model on disk?), preparation is a real download, and the UI can
 * show progress/failure instead of claiming the reader is ready.
 *
 * Swift reports state through [deliverInkModelState] and receives download
 * requests through [requestModel].
 */
object IosInkModels {
    /** True only when the ML Kit pod is linked into this build. */
    var available by mutableStateOf(false)

    private val ready = mutableStateMapOf<String, Boolean>()
    private val downloading = mutableStateMapOf<String, Boolean>()
    private val errors = mutableStateMapOf<String, String?>()

    /** Set by the iOS shell; receives a language tag to download. */
    var requestModel: ((String) -> Unit)? = null

    private val awaiting = mutableListOf<Pair<Set<String>, CompletableDeferred<Boolean>>>()

    fun requiredTags(mode: StudyMode): List<String> = when (mode) {
        StudyMode.SIMPLIFIED -> listOf("zh-Hans")
        StudyMode.TRADITIONAL -> listOf("zh-Hant")
        StudyMode.JAPANESE -> listOf("ja")
        StudyMode.KOREAN -> listOf("ko", "zh-Hant")
    }

    fun isReady(mode: StudyMode): Boolean =
        available && requiredTags(mode).all { ready[it] == true }

    fun isDownloading(mode: StudyMode): Boolean =
        requiredTags(mode).any { downloading[it] == true }

    fun error(mode: StudyMode): String? =
        requiredTags(mode).firstNotNullOfOrNull { errors[it] }

    /**
     * The shared status shape. Reads the Compose state maps, so calling this
     * during composition keeps the Settings row and practice notes live while
     * Swift reports download progress.
     */
    fun status(mode: StudyMode): InkModelStatus {
        val tags = requiredTags(mode)
        return inkModelStatus(
            mode = mode,
            available = available,
            ready = tags.all { ready[it] == true },
            downloading = tags.any { downloading[it] == true },
            failed = tags.any { errors[it] != null },
            offline = false,
            error = error(mode),
        )
    }

    /**
     * Download every tag the mode needs. A downloaded model works offline, so
     * an already-ready set returns at once. One request per missing tag; Swift
     * reports each result and this waits for the whole set.
     */
    suspend fun prepare(mode: StudyMode): Boolean {
        if (!available) return false
        val tags = requiredTags(mode)
        if (tags.all { ready[it] == true }) return true
        val request = requestModel ?: return false
        val deferred = CompletableDeferred<Boolean>()
        awaiting += tags.toSet() to deferred
        tags.filter { ready[it] != true }.forEach { tag ->
            errors[tag] = null
            downloading[tag] = true
            request(tag)
        }
        val finished = withTimeoutOrNull(120_000L) { deferred.await() } ?: false
        awaiting.removeAll { it.second === deferred }
        return finished && tags.all { ready[it] == true }
    }

    internal fun report(tag: String, isReady: Boolean, isDownloading: Boolean, error: String?) {
        ready[tag] = isReady
        downloading[tag] = isDownloading
        errors[tag] = error
        InkModelSignals.changed()
        if (!isReady) {
            // A failed download must release Prepare immediately; the old code
            // waited for the full timeout because only success completed it.
            if (!isDownloading && error != null) {
                val failed = awaiting.filter { (tags, _) -> tag in tags }
                awaiting.removeAll(failed)
                failed.forEach { it.second.complete(false) }
            }
            return
        }
        val completed = awaiting.filter { (tags, _) ->
            tag in tags && tags.all { ready[it] == true }
        }
        awaiting.removeAll(completed)
        completed.forEach { it.second.complete(true) }
    }
}

fun setInkModelAvailable(available: Boolean) {
    IosInkModels.available = available
    InkModelSignals.changed()
}

fun deliverInkModelState(tag: String, ready: Boolean, downloading: Boolean, error: String?) {
    IosInkModels.report(tag, ready, downloading, error)
}
