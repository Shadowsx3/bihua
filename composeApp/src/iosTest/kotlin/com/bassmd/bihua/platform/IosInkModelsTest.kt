package com.bassmd.bihua.platform

import com.bassmd.bihua.content.StudyMode
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlinx.coroutines.runBlocking

class IosInkModelsTest {
    @Test
    fun aFailedDownloadReleasesPrepareImmediately() {
        setInkModelAvailable(true)
        IosInkModels.requestModel = { tag ->
            IosInkModels.report(tag, isReady = false, isDownloading = false, error = "download")
        }
        val started = kotlin.time.TimeSource.Monotonic.markNow()
        val ready = runBlocking { IosInkModels.prepare(StudyMode.JAPANESE) }
        assertFalse(ready)
        // The old path waited the full two-minute timeout.
        assertTrue(started.elapsedNow().inWholeSeconds < 5)
    }

    private fun assertTrue(value: Boolean) = kotlin.test.assertTrue(value)
}
