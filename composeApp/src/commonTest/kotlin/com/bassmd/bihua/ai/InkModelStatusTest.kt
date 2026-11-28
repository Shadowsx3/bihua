package com.bassmd.bihua.ai

import com.bassmd.bihua.content.StudyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InkModelStatusTest {
    @Test
    fun unavailableBuildIsHonestAndHasNoAction() {
        val status = inkModelStatus(
            mode = StudyMode.SIMPLIFIED,
            available = false,
            ready = false,
            downloading = false,
            failed = false,
        )

        assertEquals(InkModelPhase.UNAVAILABLE, status.phase)
        assertFalse(status.isReady)
        assertFalse(status.canPrepare)
        assertNull(status.actionLabel)
    }

    @Test
    fun aMissingModelOffersPrepare() {
        val status = inkModelStatus(
            mode = StudyMode.JAPANESE,
            available = true,
            ready = false,
            downloading = false,
            failed = false,
        )

        assertEquals(InkModelPhase.NOT_READY, status.phase)
        assertTrue(status.canPrepare)
        assertEquals("Prepare", status.actionLabel)
    }

    @Test
    fun aRealDownloadOutranksAStaleFailure() {
        val status = inkModelStatus(
            mode = StudyMode.TRADITIONAL,
            available = true,
            ready = false,
            downloading = true,
            failed = true,
            offline = true,
        )

        assertEquals(InkModelPhase.PREPARING, status.phase)
        assertTrue(status.isPreparing)
        assertFalse(status.offline, "a download in flight is not a failure")
        assertNull(status.actionLabel)
    }

    @Test
    fun aReadyModelOutranksAStaleNotReadyProbe() {
        val status = inkModelStatus(
            mode = StudyMode.KOREAN,
            available = true,
            ready = true,
            downloading = false,
            failed = false,
        )

        assertEquals(InkModelPhase.READY, status.phase)
        assertTrue(status.isReady)
        assertFalse(status.canPrepare)
        assertNull(status.actionLabel)
    }

    @Test
    fun aFailureOffersRetryAndKeepsOffline() {
        val status = inkModelStatus(
            mode = StudyMode.SIMPLIFIED,
            available = true,
            ready = false,
            downloading = false,
            failed = true,
            offline = true,
            error = "download",
        )

        assertEquals(InkModelPhase.FAILED, status.phase)
        assertTrue(status.offline)
        assertEquals("Retry", status.actionLabel)
        assertEquals("download", status.error)
    }

    @Test
    fun aFailureWithAReadyCopyDoesNotLoseReadiness() {
        val status = inkModelStatus(
            mode = StudyMode.SIMPLIFIED,
            available = true,
            ready = true,
            downloading = false,
            failed = true,
        )

        assertEquals(InkModelPhase.READY, status.phase)
        assertFalse(status.offline)
    }
}
