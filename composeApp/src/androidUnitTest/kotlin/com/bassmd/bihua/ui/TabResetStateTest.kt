package com.bassmd.bihua.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TabResetStateTest {
    @Test
    fun reselectingTheActiveTabResetsOnlyThatTab() {
        val state = TabResetState()
        val other = state.key(Tab.CHARACTERS)

        assertTrue(state.onSelect(current = Tab.HOME, tapped = Tab.HOME, blocked = false))
        assertEquals("HOME#1", state.key(Tab.HOME))
        assertEquals(other, state.key(Tab.CHARACTERS))
    }

    @Test
    fun switchingTabsDoesNotResetAnything() {
        val state = TabResetState()
        val home = state.key(Tab.HOME)

        assertFalse(state.onSelect(current = Tab.HOME, tapped = Tab.SETTINGS, blocked = false))
        assertEquals(home, state.key(Tab.HOME))
        assertEquals("SETTINGS#0", state.key(Tab.SETTINGS))
    }

    @Test
    fun aLessonOrQuestKeepsTheSelectedTab() {
        val state = TabResetState()
        val home = state.key(Tab.HOME)

        assertFalse(state.onSelect(current = Tab.HOME, tapped = Tab.HOME, blocked = true))
        assertEquals(home, state.key(Tab.HOME))
    }

    @Test
    fun theResetCountSurvivesActivityRecreation() {
        val state = TabResetState()
        state.onSelect(current = Tab.SETTINGS, tapped = Tab.SETTINGS, blocked = false)

        val saved = with(TabResetState.Saver) {
            androidx.compose.runtime.saveable.SaverScope { true }.save(state)
        }
        val restored = TabResetState.Saver.restore(checkNotNull(saved))

        assertEquals("SETTINGS#1", restored?.key(Tab.SETTINGS))
    }
}
