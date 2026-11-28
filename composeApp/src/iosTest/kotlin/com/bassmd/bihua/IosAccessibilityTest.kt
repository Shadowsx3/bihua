package com.bassmd.bihua

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IosAccessibilityTest {
    @AfterTest
    fun reset() {
        IosAccessibility.setSystemReduceMotion(false)
    }

    @Test
    fun theSystemSwitchAddsToTheInAppSwitchNeverReplacesIt() {
        IosAccessibility.setSystemReduceMotion(false)
        assertFalse(effectiveReduceMotion(inApp = false))
        assertTrue(effectiveReduceMotion(inApp = true))

        // Reduce Motion in iOS Settings must stop the same animations even when
        // the learner has never turned on Bihua's own switch.
        IosAccessibility.setSystemReduceMotion(true)
        assertTrue(effectiveReduceMotion(inApp = false))
        assertTrue(effectiveReduceMotion(inApp = true))
    }
}
