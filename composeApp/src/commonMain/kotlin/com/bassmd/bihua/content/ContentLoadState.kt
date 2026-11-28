package com.bassmd.bihua.content

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

/**
 * Observable content loader that keeps the last good value when a reload fails.
 *
 * A course switch reuses the same state object, so a missing or corrupt bundled
 * file cannot replace real content with an empty list. The screen shows the
 * error and a retry, while [value] still holds the previous course so the
 * learner does not lose their place.
 */
class ContentLoadState<T> {
    var value by mutableStateOf<T?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    /** Bumped by [retry]; the shell keys its reload effect on this. */
    var attempt by mutableStateOf(0)
        private set

    fun retry() {
        attempt++
    }

    suspend fun reload(load: suspend () -> T) {
        loading = true
        error = null
        try {
            value = load()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            error = failure.message?.takeIf { it.isNotBlank() }
                ?: "The bundled content could not be read."
        } finally {
            loading = false
        }
    }

    /** A short line for the banner/state, keeping the file detail visible. */
    fun explanation(course: String): String =
        "The bundled content for $course could not be read. " +
            (error ?: "The file is missing or corrupt.")
}
