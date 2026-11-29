package com.bassmd.bihua.ai

import android.util.Log
import com.bassmd.bihua.BuildConfig
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.ink.InkStroke
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicInteger

/**
 * On-device handwriting evidence. It never grades; LearnScreen shows the
 * candidates and the learner still picks Again, Hard, Good, or Easy.
 */
class InkRecognitionService : InkReader {

    // Shared by the whole app, so screens can recognize and preload at once.
    private val recognizers =
        java.util.concurrent.ConcurrentHashMap<String, DigitalInkRecognizer>()

    /** Set by [close]; a late call must fail instead of using a dead client. */
    @Volatile
    private var closed = false

    /** Downloads in flight. Shown as one quiet notice wherever the learner is. */
    private val downloads = DownloadTracker { active ->
        _downloading.value = active
        ModelDownloads.downloadState(active)
    }
    private val _downloading = MutableStateFlow(false)
    val downloading: StateFlow<Boolean> = _downloading.asStateFlow()

    /** Debug-only path for the shared notice; never called in release. */
    suspend fun simulateDownloadFor(durationMs: Long) {
        ModelDownloads.starting(StudyMode.SIMPLIFIED)
        downloads.begin()
        try {
            kotlinx.coroutines.delay(durationMs)
        } finally {
            downloads.end()
            ModelDownloads.ending(StudyMode.SIMPLIFIED)
            if (QaFlags.noInkModel) ModelDownloads.failed(StudyMode.SIMPLIFIED)
        }
    }

    override suspend fun isModelReady(mode: StudyMode): Boolean {
        if (QaFlags.noInkModel || QaFlags.missingMode == mode) {
            ModelDownloads.recordReady(mode, false)
            return false
        }
        val ready = requiredModelTags(mode).all { tag -> tagReady(tag) }
        ModelDownloads.recordReady(mode, ready)
        return ready
    }

    /**
     * A short local check: skip the reader if it is not ready now. A positive
     * cached result is instant; a missing or stale result gets one 900 ms
     * probe. This is the path every check uses, never the 20 s download wait.
     */
    override suspend fun canReadNow(mode: StudyMode): Boolean {
        if (QaFlags.noInkModel || QaFlags.missingMode == mode) {
            ModelDownloads.recordReady(mode, false)
            return false
        }
        if (ModelDownloads.cachedReady(mode) == true) return true
        return runCatching {
            kotlinx.coroutines.withTimeoutOrNull(900L) { isModelReady(mode) } ?: false
        }.getOrDefault(false)
    }

    override suspend fun modelStatus(mode: StudyMode): InkModelStatus {
        val download = ModelDownloads.stateFor(mode)
        val ready = ModelDownloads.lastKnownReady(mode) ?: canReadNow(mode)
        return inkModelStatus(
            mode = mode,
            available = true,
            ready = ready,
            downloading = download.preparing,
            failed = download.failed,
            offline = download.offline,
        )
    }

    private suspend fun tagReady(tag: String): Boolean {
        if (closed) return false
        val identifier = runCatching {
            DigitalInkRecognitionModelIdentifier.fromLanguageTag(tag)
        }.getOrNull() ?: return false
        val model = runCatching {
            DigitalInkRecognitionModel.builder(identifier).build()
        }.getOrNull() ?: return false
        return runCatching {
            kotlinx.coroutines.withTimeoutOrNull(READY_WAIT_MS) {
                RemoteModelManager.getInstance().isModelDownloaded(model).await()
            } ?: false
        }.getOrDefault(false)
    }

    override suspend fun prepare(mode: StudyMode): Boolean {
        if (closed) return false
        if (QaFlags.noInkModel) {
            ModelDownloads.recordReady(mode, false)
            ModelDownloads.failed(mode)
            return false
        }
        if (QaFlags.missingMode == mode) {
            ModelDownloads.recordReady(mode, false)
            if (NetworkStatus.isOnline()) ModelDownloads.failed(mode)
            else ModelDownloads.offlineFailure(mode)
            return false
        }
        // A downloaded model works offline. Only a missing model needs the
        // network, so check readiness first without starting a download.
        if (!NetworkStatus.isOnline()) {
            val local = runCatching { isModelReady(mode) }.getOrDefault(false)
            if (local) {
                ModelDownloads.recordReady(mode, true)
                ModelDownloads.succeeded(mode)
                return true
            }
            ModelDownloads.offlineFailure(mode)
            return false
        }
        return ModelDownloads.mutexFor(mode).withLock {
            ModelDownloads.starting(mode)
            try {
                val ready = requiredModelTags(mode)
                    .map { tag -> prepareTag(tag) }
                    .all { it }
                ModelDownloads.recordReady(mode, ready)
                if (ready) {
                    ModelDownloads.succeeded(mode)
                } else if (!NetworkStatus.isOnline()) {
                    ModelDownloads.offlineFailure(mode)
                } else {
                    ModelDownloads.failed(mode)
                }
                ready
            } finally {
                ModelDownloads.ending(mode)
            }
        }
    }

    private suspend fun prepareTag(tag: String): Boolean {
        if (QaFlags.noInkModel) return false
        if (QaFlags.slowInkMs > 0L) kotlinx.coroutines.delay(QaFlags.slowInkMs)
        val identifier = runCatching {
            DigitalInkRecognitionModelIdentifier.fromLanguageTag(tag)
        }.getOrNull() ?: return false
        val model = runCatching {
            DigitalInkRecognitionModel.builder(identifier).build()
        }.getOrNull() ?: return false
        val manager = runCatching { RemoteModelManager.getInstance() }
            .getOrNull() ?: return false
        return runCatching {
            val downloaded = kotlinx.coroutines.withTimeoutOrNull(READY_WAIT_MS) {
                manager.isModelDownloaded(model).await()
            } ?: false
            if (!downloaded) {
                if (!NetworkStatus.isOnline()) return false
                // The model is required for the ink check, so any usable
                // connection is fine. Wi-Fi is not a prerequisite.
                beginDownload()
                try {
                    val finished = kotlinx.coroutines.withTimeoutOrNull(MODEL_WAIT_MS) {
                        manager.download(
                            model,
                            com.google.mlkit.common.model.DownloadConditions.Builder().build(),
                        ).await()
                        true
                    } ?: false
                    if (!finished) return false
                } finally {
                    endDownload()
                }
            }
            true
        }.onFailure { error ->
            if (BuildConfig.DEBUG) Log.w("InkRecognition", "model $tag is not available", error)
        }.getOrDefault(false)
    }

    private fun beginDownload() = downloads.begin()

    private fun endDownload() = downloads.end()

    suspend fun recognize(
        strokes: List<InkStroke>,
        mode: StudyMode,
    ): RecognitionResult = recognize(strokes, mode, null)

    override suspend fun recognize(
        strokes: List<InkStroke>,
        mode: StudyMode,
        target: String?,
    ): RecognitionResult = recognizeInternal(
        strokes = strokes,
        mode = mode,
        target = target,
        multiCharacter = false,
    )

    /**
     * Word practice draws several characters on one page. ML Kit accepts the
     * whole ink and can return a multi-character candidate; this path keeps
     * that candidate instead of reducing it to one glyph.
     */
    override suspend fun recognizeWord(
        strokes: List<InkStroke>,
        word: String,
        mode: StudyMode,
    ): RecognitionResult = recognizeInternal(
        strokes = strokes,
        mode = mode,
        target = word,
        multiCharacter = true,
    )

    private suspend fun recognizeInternal(
        strokes: List<InkStroke>,
        mode: StudyMode,
        target: String?,
        multiCharacter: Boolean,
    ): RecognitionResult {
        if (closed || QaFlags.noInkModel) return RecognitionResult(emptyList(), false)
        // The Korean model reads Hangul, not Hanja. For a Han character we use
        // the Chinese model that matches the glyph tradition instead.
        val tag = if (multiCharacter) {
            wordLanguageTag(mode, target.orEmpty())
        } else {
            targetLanguageTag(mode, target)
        } ?: return RecognitionResult(emptyList(), false)
        val identifier = runCatching {
            DigitalInkRecognitionModelIdentifier.fromLanguageTag(tag)
        }.getOrNull() ?: return RecognitionResult(emptyList(), false)
        val model = runCatching {
            DigitalInkRecognitionModel.builder(identifier).build()
        }.getOrNull() ?: return RecognitionResult(emptyList(), false)
        // A missing model can wait a long time on a slow connection. Give the
        // download a reasonable window, then fail visibly instead of spinning
        // forever.
        val wasPreparing = ModelDownloads.activeModes.isNotEmpty()
        val ready = kotlinx.coroutines.withTimeoutOrNull(MODEL_WAIT_MS) {
            prepareTag(tag)
        } ?: false
        if (!ready) {
            ModelDownloads.recordReady(mode, false)
            return RecognitionResult(
                emptyList(),
                false,
                preparing = wasPreparing || ModelDownloads.activeModes.isNotEmpty(),
            )
        }
        // A check may have prepared only the one tag this glyph needed. A
        // multi-tag mode (Korean needs Hangul + Han) is not ready until all of
        // them are; the background prepare records that.
        if (requiredModelTags(mode).size <= 1) {
            ModelDownloads.recordReady(mode, true)
        }

        // Client/ink construction can fail on a broken ML Kit install or a
        // native load error; that must not escape as a crash.
        val recognizer = runCatching {
            recognizers.computeIfAbsent(tag) {
                DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
            }
        }.getOrElse { return RecognitionResult(emptyList(), false) }
        val ink = runCatching {
            Ink.builder().apply {
                strokes.forEach { stroke ->
                    val builder = Ink.Stroke.builder()
                    stroke.points.forEach { point ->
                        builder.addPoint(
                            Ink.Point.create(point.x * 1000f, point.y * 1000f, point.timeMs),
                        )
                    }
                    addStroke(builder.build())
                }
            }.build()
        }.getOrElse { return RecognitionResult(emptyList(), false) }
        return runCatching {
            // A wedged Play Services call must not leave the check spinning.
            val result = kotlinx.coroutines.withTimeoutOrNull(RECOGNIZE_WAIT_MS) {
                recognizer.recognize(ink).await()
            } ?: return RecognitionResult(emptyList(), false)
            if (BuildConfig.DEBUG) {
                result.candidates.forEach {
                    Log.d("InkRecognition", "raw='${it.text}' score=${it.score}")
                }
            }
            val candidates = if (multiCharacter) {
                RecognitionSanitizer.sanitizeWord(
                    candidates = result.candidates.map { InkCandidate(it.text, it.score) },
                    word = target.orEmpty(),
                    mode = mode,
                )
            } else {
                RecognitionSanitizer.sanitize(
                    candidates = result.candidates.map { InkCandidate(it.text, it.score) },
                    target = target,
                    mode = mode,
                )
            }
            if (BuildConfig.DEBUG) {
                Log.d("InkRecognition", "shown=$candidates")
            }
            RecognitionResult(candidates, true)
        }.getOrElse { RecognitionResult(emptyList(), false) }
    }

    override fun close() {
        closed = true
        recognizers.values.forEach { runCatching { it.close() } }
        recognizers.clear()
    }

    private fun languageTag(mode: StudyMode): String? = when (mode) {
        StudyMode.SIMPLIFIED -> "zh-Hans"
        StudyMode.TRADITIONAL -> "zh-Hant"
        StudyMode.JAPANESE -> "ja"
        StudyMode.KOREAN -> "ko"
    }

    /**
     * A word can mix kanji and kana, or Hangul and Hanja. Pick the model from
     * the scripts that are actually present before falling back to the course.
     */
    private fun wordLanguageTag(mode: StudyMode, word: String): String? {
        var hasHan = false
        var hasKana = false
        var hasHangul = false
        var index = 0
        while (index < word.length) {
            val codePoint = word.codePointAt(index)
            index += Character.charCount(codePoint)
            hasHan = hasHan || isHan(codePoint)
            hasKana = hasKana || isKana(codePoint)
            hasHangul = hasHangul || isHangul(codePoint)
        }
        return when {
            hasHangul -> "ko"
            hasKana -> "ja"
            hasHan -> when (mode) {
                StudyMode.SIMPLIFIED -> "zh-Hans"
                StudyMode.TRADITIONAL, StudyMode.KOREAN -> "zh-Hant"
                StudyMode.JAPANESE -> "ja"
            }
            else -> languageTag(mode)
        }
    }

    /**
     * Picks a model from the character being written rather than only from the
     * app mode. Korean Hanja are Han characters, so they use zh-Hant; Hangul
     * letters and syllables use ko; kana use ja.
     */
    private fun targetLanguageTag(mode: StudyMode, target: String?): String? {
        val codePoint = target
            ?.takeIf { it.codePointCount(0, it.length) == 1 }
            ?.codePointAt(0)
            ?: return languageTag(mode)
        return when {
            isHangul(codePoint) -> "ko"
            isKana(codePoint) -> "ja"
            isHan(codePoint) -> when (mode) {
                StudyMode.SIMPLIFIED -> "zh-Hans"
                StudyMode.TRADITIONAL, StudyMode.KOREAN -> "zh-Hant"
                StudyMode.JAPANESE -> "ja"
            }
            else -> languageTag(mode)
        }
    }

    private fun isHan(codePoint: Int): Boolean =
        codePoint in 0x4E00..0x9FFF ||
            codePoint in 0x3400..0x4DBF ||
            codePoint in 0xF900..0xFAFF ||
            codePoint in 0x20000..0x2FA1F

    private fun isHangul(codePoint: Int): Boolean =
        codePoint in 0xAC00..0xD7AF ||
            codePoint in 0x1100..0x11FF ||
            codePoint in 0x3130..0x318F ||
            codePoint in 0xA960..0xA97F ||
            codePoint in 0xD7B0..0xD7FF

    private fun isKana(codePoint: Int): Boolean =
        codePoint in 0x3040..0x309F ||
            codePoint in 0x30A0..0x30FF ||
            codePoint in 0x31F0..0x31FF ||
            codePoint in 0xFF66..0xFF9D

    companion object {
        /**
         * One service for the process. Closing it when an Activity is
         * recreated (font/display/locale change) could close ML Kit clients
         * underneath an in-flight recognition.
         */
        @Volatile
        private var shared: InkRecognitionService? = null

        fun instance(): InkRecognitionService =
            shared ?: synchronized(this) {
                shared ?: InkRecognitionService().also { shared = it }
            }

        /** Longest wait for Play Services to answer a readiness check. */
        const val READY_WAIT_MS = 4_000L

        /** Longest wait for a first-use model download before reporting it unavailable. */
        const val MODEL_WAIT_MS = 20_000L

        /** Longest wait for the recognizer itself once the model is ready. */
        const val RECOGNIZE_WAIT_MS = 10_000L
    }
}


/**
 * One place every reader instance reports to, so the shared notice, Settings,
 * and the quest all see the same download and the same completion.
 */
object ModelDownloads {
    private val stateLock = Any()

    /** Last known readiness per script, so screens do not re-probe Play Services. */
    private val readyCache = mutableStateMapOf<StudyMode, ReadyEntry>()

    fun cachedReady(mode: StudyMode, maxAgeMs: Long = 60_000L): Boolean? {
        val entry = readyCache[mode] ?: return null
        return entry.ready.takeIf {
            System.currentTimeMillis() - entry.atMs <= maxAgeMs
        }
    }

    /** The last recorded answer, however old; used only for status display. */
    fun lastKnownReady(mode: StudyMode): Boolean? = readyCache[mode]?.ready

    internal fun recordReady(mode: StudyMode, ready: Boolean) = synchronized(stateLock) {
        readyCache[mode] = ReadyEntry(ready, System.currentTimeMillis())
        InkModelSignals.changed()
    }

    fun forgetReady(mode: StudyMode? = null) = synchronized(stateLock) {
        if (mode == null) readyCache.clear() else readyCache.remove(mode)
    }

    /** True while any model is being fetched, from any screen. */
    var active by mutableStateOf(false)
        internal set

    /** Scripts currently being prepared or checked, so each row is honest. */
    var activeModes by mutableStateOf<Set<StudyMode>>(emptySet())
        internal set

    /** Increments whenever a download run ends, so waiting screens can re-check. */
    var completed by mutableIntStateOf(0)
        internal set

    /** True when the last preparation could not produce a usable model. */
    var failed by mutableStateOf(false)
        internal set

    /** True when the failure was caused by no usable network. */
    var offline by mutableStateOf(false)
        internal set

    /** The script whose preparation failed, for a specific message. */
    var failedMode by mutableStateOf<StudyMode?>(null)
        internal set

    /** Increments on every failed run, so a retry can show the notice again. */
    var failedRuns by mutableIntStateOf(0)
        internal set

    private val mutexes = java.util.concurrent.ConcurrentHashMap<StudyMode, kotlinx.coroutines.sync.Mutex>()

    internal fun mutexFor(mode: StudyMode): kotlinx.coroutines.sync.Mutex =
        mutexes.getOrPut(mode) { kotlinx.coroutines.sync.Mutex() }

    internal fun downloadState(active: Boolean) = synchronized(stateLock) {
        this.active = active
        if (!active) completed++
        InkModelSignals.changed()
    }

    internal fun starting(mode: StudyMode) = synchronized(stateLock) {
        activeModes = activeModes + mode
        offline = false
        if (failedMode == mode) {
            failed = false
            failedMode = null
        }
        InkModelSignals.changed()
    }

    internal fun ending(mode: StudyMode) = synchronized(stateLock) {
        activeModes = activeModes - mode
        InkModelSignals.changed()
    }

    internal fun succeeded(mode: StudyMode) = synchronized(stateLock) {
        if (failedMode == mode || failedMode == null) {
            failed = false
            failedMode = null
        }
        offline = false
        InkModelSignals.changed()
    }

    internal fun failed(mode: StudyMode) = synchronized(stateLock) {
        failed = true
        failedMode = mode
        failedRuns++
        offline = false
        InkModelSignals.changed()
    }

    internal fun offlineFailure(mode: StudyMode) = synchronized(stateLock) {
        failed = true
        failedMode = mode
        failedRuns++
        offline = true
        InkModelSignals.changed()
    }

    /** One script's download state, so a failure in another script never leaks. */
    fun stateFor(mode: StudyMode): ModeDownloadState = synchronized(stateLock) {
        ModeDownloadState(
            preparing = activeModes.contains(mode),
            failed = failed && failedMode == mode,
            offline = offline && failedMode == mode,
        )
    }
}

data class ModeDownloadState(
    val preparing: Boolean,
    val failed: Boolean,
    val offline: Boolean,
)

private data class ReadyEntry(val ready: Boolean, val atMs: Long)

/** True only while a download is running and the active script is not ready. */
internal fun shouldWaitForInk(active: Boolean, ready: Boolean?): Boolean =
    active && ready != true

/**
 * Every model a script needs. Korean draws Hangul with the Korean model and
 * Hanja with the Chinese one, so it needs two downloads.
 */
internal fun requiredModelTags(mode: StudyMode): List<String> = when (mode) {
    StudyMode.SIMPLIFIED -> listOf("zh-Hans")
    StudyMode.TRADITIONAL -> listOf("zh-Hant")
    StudyMode.JAPANESE -> listOf("ja")
    StudyMode.KOREAN -> listOf("ko", "zh-Hant")
}

/** Reference-counts overlapping downloads so the notice stays until all end. */
internal class DownloadTracker(private val onChange: (Boolean) -> Unit) {
    private val count = AtomicInteger(0)

    fun begin() {
        if (count.incrementAndGet() == 1) onChange(true)
    }

    fun end() {
        if (count.decrementAndGet() <= 0) {
            count.set(0)
            onChange(false)
        }
    }
}
