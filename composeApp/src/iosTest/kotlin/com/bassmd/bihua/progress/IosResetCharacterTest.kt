package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.settings.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class IosResetCharacterTest {

    private class MemoryFiles : AppFiles {
        val data = mutableMapOf<String, ByteArray>()
        override val filesDir: String = "/memory"
        override val cacheDir: String = "/memory"
        override fun readBytes(path: String): ByteArray? = data[path]
        override fun writeBytes(path: String, bytes: ByteArray): Boolean {
            data[path] = bytes
            return true
        }
        override fun exists(path: String): Boolean = data.containsKey(path)
        override fun delete(path: String): Boolean = data.remove(path) != null
    }

    private fun entry() = CharacterEntry(
        id = "SIMPLIFIED:1",
        character = "爱",
        reading = "ai4",
        meaning = "love",
        mode = StudyMode.SIMPLIFIED,
        level = 1,
    )

    @Test
    fun resettingOneCharacterKeepsItsNoteAndOtherCards() {
        val files = MemoryFiles()
        val settings = AppSettings()
        val store = testProgressStore(files)
        val reset = entry()
        val kept = reset.copy(id = "SIMPLIFIED:2", character = "好", meaning = "good")
        store.markKnown(listOf(reset, kept), settings, setOf(reset.id, kept.id))
        store.saveNote(reset.id, "shape and sound")
        store.flushBlocking()

        store.resetCharacter(reset, settings)
        assertNull(store.stateFor(reset.id))
        assertNotNull(store.stateFor(kept.id))
        assertEquals("shape and sound", store.note(reset.id))
        store.flushBlocking()

        val reloaded = testProgressStore(files)
        assertNull(reloaded.stateFor(reset.id))
        assertNotNull(reloaded.stateFor(kept.id))
        assertEquals("shape and sound", reloaded.note(reset.id))
    }
}
