package com.bassmd.bihua

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * System accessibility preferences pushed from the Swift host. The Swift shell
 * seeds the value at launch and observes
 * `UIAccessibilityReduceMotionStatusDidChangeNotification`, so a change made in
 * Settings while Bihua is open reaches every shared screen.
 */
object IosAccessibility {
    private var systemReduceMotion by mutableStateOf(false)

    /** Mirrors `UIAccessibilityIsReduceMotionEnabled`. */
    val reduceMotion: Boolean get() = systemReduceMotion

    fun setSystemReduceMotion(enabled: Boolean) {
        if (systemReduceMotion != enabled) systemReduceMotion = enabled
    }
}

/**
 * The in-app switch can add motion reduction, never restore motion that the
 * system setting already removed. Shared screens call this before they animate.
 */
internal fun effectiveReduceMotion(inApp: Boolean): Boolean =
    inApp || IosAccessibility.reduceMotion
