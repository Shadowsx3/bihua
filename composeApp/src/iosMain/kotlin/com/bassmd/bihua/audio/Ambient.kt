package com.bassmd.bihua.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.AVAudioSessionInterruptionNotification
import platform.AVFAudio.AVAudioSessionRouteChangeNotification
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.AVAudioSessionPortDescription
import platform.AVFAudio.currentRoute
import platform.AVFAudio.outputVolume
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.NSLock
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.dataWithBytes
import platform.UIKit.UIApplicationDidEnterBackgroundNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * The same quiet generated soundscape as Android's `Ambient`, made with
 * AVFoundation instead of AudioTrack.
 *
 * Three calm progressions are synthesised once: a soft pad, a slow pulse, and
 * a few distant plucks from a pentatonic scale. The buffer is an exact number
 * of bars, and its head is crossfaded with a rendered tail so the loop has no
 * click and no obvious seam. The app's sound setting gates it, and the quest
 * host stops it on leave, background, interruption, or a route change.
 */
@OptIn(ExperimentalForeignApi::class)
object Ambient {
    private const val SAMPLE_RATE = 22_050
    private const val LOOP_SECONDS = 24.0
    private const val FADE_SECONDS = 0.75
    private const val VOLUME = 0.16f

    /** Set by the iOS shell so the ambient follows Sound effects and Mute. */
    var isEnabled: () -> Boolean = { true }

    /** Set by the shell; logs are for the local verification loop only. */
    var isDebug: Boolean = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = NSLock()

    private inline fun <T> locked(block: () -> T): T {
        lock.lock()
        try {
            return block()
        } finally {
            lock.unlock()
        }
    }
    private var player: AVAudioPlayer? = null
    private var generation = 0
    private var starting = false

    /** The learner asked for ambience; the system may pause it and resume. */
    private var wanted = false

    /** Generated once per process; the real source of the sound. */
    private var cachedWav: ByteArray? = null

    private var backgroundObserver: Any? = null
    private var foregroundObserver: Any? = null
    private var routeObserver: Any? = null
    private var interruptionObserver: Any? = null

    /** Soft, open intervals. Each row is one chord in semitones from A2. */
    private val progressions = listOf(
        listOf(intArrayOf(0, 7, 12), intArrayOf(-3, 4, 9), intArrayOf(-5, 2, 7), intArrayOf(0, 5, 12)),
        listOf(intArrayOf(0, 5, 9), intArrayOf(2, 7, 12), intArrayOf(-3, 4, 9), intArrayOf(-5, 0, 7)),
        listOf(intArrayOf(0, 7, 14), intArrayOf(5, 12, 17), intArrayOf(3, 10, 15), intArrayOf(-2, 5, 10)),
    )

    /** The pentatonic pool the plucks draw from, in semitones from A2. */
    private val pluckPool = intArrayOf(12, 15, 17, 19, 22, 24, 27, 29)

    fun start() {
        if (!isEnabled()) return
        var token = 0
        locked {
            wanted = true
            if (player != null || starting) return
            starting = true
            token = ++generation
        }
        installObservers()
        activateSession()
        // Synthesising 24 seconds of audio is too much for the first frame of
        // the quest. Build it on a worker; the screen opens immediately.
        scope.launch {
            val wav = cachedWav ?: runCatching {
                synthesise(progressions.random(), Random.Default)
            }.getOrNull()
            if (wav == null || !isEnabled()) {
                locked { if (token == generation) starting = false }
                return@launch
            }
            cachedWav = wav
            withContext(Dispatchers.Main) {
                val built = runCatching {
                    val data = wav.usePinned { pinned ->
                        NSData.dataWithBytes(pinned.addressOf(0), wav.size.toULong())
                    }
                    AVAudioPlayer(data = data, error = null).apply {
                        numberOfLoops = -1
                        volume = VOLUME
                        prepareToPlay()
                    }
                }.getOrNull()
                locked {
                    if (built == null || token != generation || !isEnabled() || !wanted) {
                        starting = false
                        if (built != null) runCatching { built.stop() }
                        return@locked
                    }
                    built.play()
                    player = built
                    starting = false
                    if (isDebug) {
                        println("BihuaAmbient: player started isPlaying=${built.playing}")
                        scope.launch {
                            kotlinx.coroutines.delay(1_500L)
                            val live = player
                            val session = AVAudioSession.sharedInstance()
                            val sessionVolume = runCatching { session.outputVolume }.getOrDefault(-1f)
                            val route = runCatching {
                                session.currentRoute.outputs
                                    .mapNotNull { (it as? AVAudioSessionPortDescription)?.portType }
                                    .joinToString(",")
                            }.getOrDefault("unknown")
                            println(
                                "BihuaAmbient: live isPlaying=${live?.playing} " +
                                    "t=${live?.currentTime}s volume=${live?.volume} " +
                                    "systemVolume=$sessionVolume route=$route",
                            )
                        }
                    }
                }
                if (player == null) deactivateSession()
            }
        }
    }

    fun stop() {
        locked {
            wanted = false
            generation++
            starting = false
        }
        if (isDebug) println("BihuaAmbient: stop requested")
        teardown(dropObservers = true)
    }

    /** Pause for the system but remember that the quest still wants sound. */
    private fun pauseForSystem() {
        locked {
            generation++
            starting = false
        }
        if (isDebug) println("BihuaAmbient: paused for background, route, or interruption")
        teardown(dropObservers = false)
    }

    private fun teardown(dropObservers: Boolean) {
        val current = locked {
            val held = player
            player = null
            held
        }
        runCatching {
            current?.stop()
            current?.setCurrentTime(0.0)
        }
        if (dropObservers) removeObservers()
        deactivateSession()
    }

    private fun activateSession() {
        runCatching {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryAmbient, error = null)
            session.setActive(true, error = null)
        }
    }

    private fun deactivateSession() {
        runCatching {
            AVAudioSession.sharedInstance().setActive(
                false,
                withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
                error = null,
            )
        }
    }

    private fun installObservers() {
        locked {
            if (backgroundObserver != null) return
            val center = NSNotificationCenter.defaultCenter
            backgroundObserver = center.addObserverForName(
                UIApplicationDidEnterBackgroundNotification,
                null,
                NSOperationQueue.mainQueue,
            ) { pauseForSystem() }
            foregroundObserver = center.addObserverForName(
                UIApplicationWillEnterForegroundNotification,
                null,
                NSOperationQueue.mainQueue,
            ) {
                val resume = locked { wanted && player == null && !starting }
                if (resume) {
                    if (isDebug) println("BihuaAmbient: resuming after foreground")
                    start()
                }
            }
            routeObserver = center.addObserverForName(
                AVAudioSessionRouteChangeNotification,
                null,
                NSOperationQueue.mainQueue,
            ) { pauseForSystem() }
            interruptionObserver = center.addObserverForName(
                AVAudioSessionInterruptionNotification,
                null,
                NSOperationQueue.mainQueue,
            ) { pauseForSystem() }
        }
    }

    private fun removeObservers() {
        val center = NSNotificationCenter.defaultCenter
        val tokens = locked {
            val held = listOfNotNull(
                backgroundObserver,
                foregroundObserver,
                routeObserver,
                interruptionObserver,
            )
            backgroundObserver = null
            foregroundObserver = null
            routeObserver = null
            interruptionObserver = null
            held
        }
        tokens.forEach { runCatching { center.removeObserver(it) } }
    }

    /**
     * Build one seamless loop. Content is rendered [FADE_SECONDS] longer than
     * the loop; the extra tail is mixed into the head so sample 0 continues
     * sample [total] - 1 exactly. The result is normalised low and keeps the
     * same quiet character as the Android bed.
     */
    private fun synthesise(progression: List<IntArray>, random: Random): ByteArray {
        val total = (SAMPLE_RATE * LOOP_SECONDS).toInt()
        val fade = (SAMPLE_RATE * FADE_SECONDS).toInt()
        val rendered = total + fade
        val buffer = FloatArray(rendered)
        val bars = progression.size
        val barLength = total / bars
        val a2 = 110.0

        // Pad: each chord held for a bar, with a slow swell and gentle tremolo.
        var barStart = 0
        var bar = 0
        while (barStart < rendered) {
            val chord = progression[bar % bars]
            for (note in chord) {
                val freq = a2 * 2.0.pow(note / 12.0)
                var i = barStart
                while (i < barStart + barLength && i < rendered) {
                    val local = i - barStart
                    val t = local.toDouble() / SAMPLE_RATE
                    val env = sin(PI * (local.toDouble() / barLength)).coerceAtLeast(0.0)
                    val swell = 0.55 + 0.45 * sin(2 * PI * 0.07 * t + bar)
                    val voice = sin(2 * PI * freq * t) +
                        0.24 * sin(4 * PI * freq * t) +
                        0.10 * sin(6 * PI * freq * t) +
                        0.12 * sin(2 * PI * freq * 1.003 * t)
                    buffer[i] += (voice * 0.045 * env * swell).toFloat()
                    i++
                }
            }
            barStart += barLength
            bar++
        }

        // A low open fifth under everything, with a very slow breath.
        for (i in 0 until rendered) {
            val t = i.toDouble() / SAMPLE_RATE
            val breath = 0.75 + 0.25 * sin(2 * PI * 0.021 * t)
            buffer[i] += (sin(2 * PI * 55.0 * t) * 0.016 * breath).toFloat()
            buffer[i] += (sin(2 * PI * 82.5 * t) * 0.010 * breath).toFloat()
        }

        // A soft heartbeat every two bars, barely there.
        var beat = 0
        while (beat * 2.0 * SAMPLE_RATE < rendered) {
            val at = (beat * SAMPLE_RATE * 2.0).toInt()
            val length = (SAMPLE_RATE * 0.9).toInt()
            for (i in 0 until length) {
                if (at + i >= rendered) break
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-3.2 * t)
                buffer[at + i] += (sin(2 * PI * 55.0 * t) * 0.05 * env).toFloat()
            }
            beat++
        }

        // Distant plucks, sparse and uneven so they feel found rather than sequenced.
        var cursor = random.nextInt(SAMPLE_RATE)
        while (cursor < rendered - SAMPLE_RATE) {
            val note = pluckPool[random.nextInt(pluckPool.size)]
            val freq = a2 * 2 * 2.0.pow(note / 12.0)
            val length = (SAMPLE_RATE * 1.6).toInt()
            val gain = 0.030 + random.nextDouble() * 0.020
            for (i in 0 until length) {
                if (cursor + i >= rendered) break
                val t = i.toDouble() / SAMPLE_RATE
                val attack = (t / 0.012).coerceAtMost(1.0)
                val env = attack * exp(-2.6 * t)
                buffer[cursor + i] += (sin(2 * PI * freq * t) * gain * env).toFloat()
                buffer[cursor + i] +=
                    (sin(2 * PI * freq * 2.003 * t) * gain * 0.22 * attack * exp(-4.2 * t)).toFloat()
                buffer[cursor + i] +=
                    (sin(2 * PI * freq * 3.01 * t) * gain * 0.08 * attack * exp(-6.0 * t)).toFloat()
            }
            cursor += SAMPLE_RATE * (2 + random.nextInt(4))
        }

        // One soft reflection pass, so the plucks sit in a room instead of a vacuum.
        val delay = (SAMPLE_RATE * 0.11).toInt()
        val dry = buffer.copyOf()
        for (i in delay until rendered) buffer[i] += dry[i - delay] * 0.16f

        // Crossfade the rendered tail into the head. At i = 0 the head is the
        // first sample after the loop end, so the seam is a continuation.
        for (i in 0 until fade) {
            val w = i.toFloat() / fade
            buffer[i] = buffer[i] * w + buffer[total + i] * (1f - w)
        }

        val peak = (0 until total).maxOf { kotlin.math.abs(buffer[it]) }.coerceAtLeast(0.0001f)
        val normalise = (0.55f / peak).coerceAtMost(6f)
        val samples = ShortArray(total) { i ->
            (buffer[i] * normalise * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        val peakSample = samples.maxOf { kotlin.math.abs(it.toInt()) }
        var sumSquares = 0.0
        var stepSum = 0.0
        for (index in samples.indices) {
            val sample = samples[index]
            sumSquares += sample.toDouble() * sample
            if (index > 0) {
                stepSum += kotlin.math.abs(sample.toInt() - samples[index - 1].toInt())
            }
        }
        val rms = kotlin.math.sqrt(sumSquares / samples.size)
        val dbfs = if (rms <= 0.0) -120.0 else 20.0 * kotlin.math.log10(rms / Short.MAX_VALUE)
        if (isDebug) {
            val seam = kotlin.math.abs(samples[0].toInt() - samples[samples.lastIndex].toInt())
            val averageStep = stepSum / (samples.size - 1)
            println(
                "BihuaAmbient: loop ${samples.size / SAMPLE_RATE}s peak=$peakSample " +
                    "rms=${(dbfs * 10).roundToInt() / 10.0}dBFS " +
                    "seam=$seam avgStep=${(averageStep * 10).roundToInt() / 10.0} " +
                    "(${samples.size} samples)",
            )
        }
        return wav(samples)
    }

    private fun wav(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val out = ByteArray(44 + dataSize)
        fun putAscii(offset: Int, text: String) {
            text.forEachIndexed { index, char -> out[offset + index] = char.code.toByte() }
        }
        fun putInt(offset: Int, value: Int) {
            out[offset] = (value and 0xFF).toByte()
            out[offset + 1] = ((value shr 8) and 0xFF).toByte()
            out[offset + 2] = ((value shr 16) and 0xFF).toByte()
            out[offset + 3] = ((value shr 24) and 0xFF).toByte()
        }
        fun putShort(offset: Int, value: Int) {
            out[offset] = (value and 0xFF).toByte()
            out[offset + 1] = ((value shr 8) and 0xFF).toByte()
        }
        putAscii(0, "RIFF")
        putInt(4, 36 + dataSize)
        putAscii(8, "WAVE")
        putAscii(12, "fmt ")
        putInt(16, 16)
        putShort(20, 1)
        putShort(22, 1)
        putInt(24, SAMPLE_RATE)
        putInt(28, SAMPLE_RATE * 2)
        putShort(32, 2)
        putShort(34, 16)
        putAscii(36, "data")
        putInt(40, dataSize)
        samples.forEachIndexed { index, value ->
            putShort(44 + index * 2, value.toInt())
        }
        return out
    }
}
