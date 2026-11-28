package com.bassmd.bihua.ai

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ink.InkStroke

data class RecognitionResult(
    val candidates: List<String>,
    val modelReady: Boolean,
    /** True when the model is still downloading, so the check skipped the wait. */
    val preparing: Boolean = false,
) {
    val best: String? get() = candidates.firstOrNull()
}

/**
 * The platform handwriting reader. Android uses ML Kit through Play Services;
 * iOS uses the ML Kit pod. The quest and lessons only need this surface.
 */
interface InkReader {
    suspend fun canReadNow(mode: StudyMode): Boolean

    suspend fun prepare(mode: StudyMode): Boolean

    suspend fun recognize(
        strokes: List<InkStroke>,
        mode: StudyMode,
        target: String? = null,
    ): RecognitionResult

    suspend fun isModelReady(mode: StudyMode): Boolean = canReadNow(mode)

    /**
     * The same state Settings and the quest gate read. Platforms that know
     * about a download in flight override this; the default is an honest
     * probe that never claims a model is ready without checking.
     */
    suspend fun modelStatus(mode: StudyMode): InkModelStatus =
        inkModelStatus(
            mode = mode,
            available = true,
            ready = isModelReady(mode),
            downloading = false,
            failed = false,
        )

    suspend fun recognizeWord(
        strokes: List<InkStroke>,
        word: String,
        mode: StudyMode,
    ): RecognitionResult = recognize(strokes, mode, word)

    fun close()
}
