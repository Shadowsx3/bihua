package com.bassmd.bihua.content

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContentLoadStateTest {
    @Test
    fun keepsTheLastGoodContentWhenAReloadFails() = runBlocking {
        val state = ContentLoadState<String>()
        state.reload { "爱" }
        assertEquals("爱", state.value)
        assertNull(state.error)
        assertFalse(state.loading)

        state.reload { error("Missing iOS content resource content_simplified.json") }

        assertEquals("爱", state.value)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("Missing"))
        assertFalse(state.loading)
    }

    @Test
    fun retryBumpsTheAttemptSoTheShellReloads() {
        val state = ContentLoadState<String>()
        val before = state.attempt
        state.retry()
        assertEquals(before + 1, state.attempt)
    }

    @Test
    fun cancellationIsNotSwallowed() = runBlocking {
        val state = ContentLoadState<String>()
        state.reload { "kept" }

        assertFailsWith<CancellationException> {
            state.reload { throw CancellationException("cancelled") }
        }
        assertEquals("kept", state.value)
        assertNull(state.error)
        assertFalse(state.loading)
    }
}
