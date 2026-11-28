@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.platform

import com.bassmd.bihua.content.StudyMode
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

/**
 * Read-aloud through the system voice. The text never leaves the device unless
 * the installed voice provider chooses to process it, which is disclosed in the
 * policy. The voice follows the course script.
 *
 * [speak] returns false when the course language has no installed voice. It
 * never falls back to the system's default voice, which would read Chinese as
 * English without telling the learner.
 */
class IosSpeech {
    private val synthesizer = AVSpeechSynthesizer()

    fun speak(text: String, mode: StudyMode): Boolean {
        if (text.isBlank()) return true
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage(language(mode)) ?: return false
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text)
        utterance.voice = voice
        utterance.rate = 0.46f
        // A new card replaces the old one instead of queueing a backlog.
        stop()
        synthesizer.speakUtterance(utterance)
        return true
    }

    /** Stops the current utterance immediately. Safe when nothing is speaking. */
    fun stop() {
        if (synthesizer.speaking || synthesizer.paused) {
            synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        }
    }

    internal fun language(mode: StudyMode): String = when (mode) {
        StudyMode.SIMPLIFIED -> "zh-CN"
        StudyMode.TRADITIONAL -> "zh-TW"
        StudyMode.JAPANESE -> "ja-JP"
        StudyMode.KOREAN -> "ko-KR"
    }
}
