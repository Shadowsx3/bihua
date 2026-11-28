package com.bassmd.bihua.ai

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.bassmd.bihua.content.StudyMode

/**
 * What the on-device handwriting model can do for one script right now.
 *
 * Android's `ModelDownloads` and iOS's `IosInkModels` both describe the same
 * few facts; this is the one shape every screen and Settings row reads so the
 * quest gate, word practice, and the status card can never disagree.
 */
enum class InkModelPhase {
    /** This build has no handwriting engine (for example an iOS simulator). */
    UNAVAILABLE,

    /** The engine exists but the script's model is not on the device. */
    NOT_READY,

    /** A real download is running. */
    PREPARING,

    /** The model is on the device and works offline. */
    READY,

    /** The last attempt did not produce a usable model. */
    FAILED,
}

data class InkModelStatus(
    val mode: StudyMode,
    val phase: InkModelPhase,
    /** The failure was caused by no usable connection. */
    val offline: Boolean = false,
    /** A platform error code, kept only for diagnostics. */
    val error: String? = null,
) {
    val isReady: Boolean get() = phase == InkModelPhase.READY

    val isPreparing: Boolean get() = phase == InkModelPhase.PREPARING

    val canPrepare: Boolean
        get() = phase == InkModelPhase.NOT_READY || phase == InkModelPhase.FAILED

    /** Null when there is nothing useful to tap. */
    val actionLabel: String?
        get() = when (phase) {
            InkModelPhase.NOT_READY -> "Prepare"
            InkModelPhase.FAILED -> "Retry"
            else -> null
        }
}

/**
 * One mapping used by every platform. A download wins over a stale failure,
 * and a ready model wins over a stale "not ready" probe. [available] is the
 * build/device capability, so a pod-free or simulator build is never dressed
 * up as a successful download.
 */
fun inkModelStatus(
    mode: StudyMode,
    available: Boolean,
    ready: Boolean,
    downloading: Boolean,
    failed: Boolean,
    offline: Boolean = false,
    error: String? = null,
): InkModelStatus {
    val phase = when {
        !available -> InkModelPhase.UNAVAILABLE
        downloading -> InkModelPhase.PREPARING
        failed && !ready -> InkModelPhase.FAILED
        ready -> InkModelPhase.READY
        else -> InkModelPhase.NOT_READY
    }
    return InkModelStatus(
        mode = mode,
        phase = phase,
        offline = offline && phase == InkModelPhase.FAILED,
        error = error,
    )
}

/**
 * One shared revision counter the platform downloaders bump whenever a model
 * starts, finishes, fails, or becomes available. Screens read it during
 * composition and re-check, so the quest gate and word practice follow a
 * download started in Settings without either screen polling.
 */
object InkModelSignals {
    var revision by mutableIntStateOf(0)
        private set

    fun changed() {
        revision++
    }
}
