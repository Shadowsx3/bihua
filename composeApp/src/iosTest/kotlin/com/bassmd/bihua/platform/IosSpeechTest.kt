package com.bassmd.bihua.platform

import com.bassmd.bihua.content.StudyMode
import kotlin.test.Test
import kotlin.test.assertEquals

class IosSpeechTest {
    @Test
    fun eachCourseAsksForItsOwnLanguage() {
        val speech = IosSpeech()
        assertEquals("zh-CN", speech.language(StudyMode.SIMPLIFIED))
        assertEquals("zh-TW", speech.language(StudyMode.TRADITIONAL))
        assertEquals("ja-JP", speech.language(StudyMode.JAPANESE))
        assertEquals("ko-KR", speech.language(StudyMode.KOREAN))
    }

    @Test
    fun stopIsSafeWhenNothingIsSpeaking() {
        IosSpeech().stop()
    }
}
