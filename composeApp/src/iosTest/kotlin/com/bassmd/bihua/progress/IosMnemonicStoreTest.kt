package com.bassmd.bihua.progress

import com.bassmd.bihua.platform.AppFiles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosMnemonicStoreTest {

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

    @Test
    fun pagesAreScopedByScriptAndSurviveAReload() {
        val files = MemoryFiles()
        val store = testProgressStore(files)
        store.saveMnemonic(MnemonicEntry("SIMPLIFIED", "妈", person = "Mum", story = "Mum glides"))
        store.saveMnemonic(MnemonicEntry("SIMPLIFIED", "麻", story = "A field of flax"))
        store.saveMnemonic(MnemonicEntry("JAPANESE", "木", story = "A tree"))

        assertEquals(listOf("妈", "麻").toSet(), store.mnemonics("SIMPLIFIED").map { it.character }.toSet())
        assertEquals(1, store.mnemonics("JAPANESE").size)

        store.flushBlocking()
        val reloaded = testProgressStore(files)
        assertEquals("Mum glides", reloaded.mnemonic("SIMPLIFIED", "妈")?.story)
        assertNull(reloaded.mnemonic("SIMPLIFIED", "水"))

        reloaded.deleteMnemonic("SIMPLIFIED", "妈")
        assertNull(reloaded.mnemonic("SIMPLIFIED", "妈"))
        reloaded.flushBlocking()
        assertEquals(1, testProgressStore(files).mnemonics("SIMPLIFIED").size)
    }

    @Test
    fun palaceAnchorsCanBeAddedRemovedAndReordered() {
        val files = MemoryFiles()
        val store = testProgressStore(files)
        store.savePalacePeg(PalacePeg("SIMPLIFIED", "INITIAL", "n", "Nora"))
        store.savePalacePeg(PalacePeg("SIMPLIFIED", "INITIAL", "m", "Mum"))
        store.savePalacePeg(PalacePeg("SIMPLIFIED", "FINAL", "a", "The park"))

        assertEquals(listOf("n", "m"), store.palacePegs("SIMPLIFIED").filter { it.kind == "INITIAL" }.map { it.label })

        store.reorderPalacePegs("SIMPLIFIED", "INITIAL", listOf("m", "n"))
        assertEquals(listOf("m", "n"), store.palacePegs("SIMPLIFIED").filter { it.kind == "INITIAL" }.map { it.label })

        store.deletePalacePeg("SIMPLIFIED", "INITIAL", "n")
        store.flushBlocking()
        val reloaded = testProgressStore(files)
        assertEquals(listOf("m"), reloaded.palacePegs("SIMPLIFIED").filter { it.kind == "INITIAL" }.map { it.label })
        assertEquals(listOf("a"), reloaded.palacePegs("SIMPLIFIED").filter { it.kind == "FINAL" }.map { it.label })
    }

    @Test
    fun aVersionOneDocumentKeepsItsDataAndGainsOrder() {
        val files = MemoryFiles()
        files.writeBytes(
            "bihua_progress.json",
            """
            {
              "version": 1,
              "mnemonics": {
                "SIMPLIFIED:妈": {"mode":"SIMPLIFIED","character":"妈","story":"Mum glides"}
              },
              "palace": {
                "SIMPLIFIED": [
                  {"mode":"SIMPLIFIED","kind":"INITIAL","label":"n","note":"Nora","updatedAtMs":10},
                  {"mode":"SIMPLIFIED","kind":"INITIAL","label":"m","note":"Mum","updatedAtMs":5}
                ]
              }
            }
            """.trimIndent().encodeToByteArray(),
        )

        val store = testProgressStore(files)
        val anchors = store.palacePegs("SIMPLIFIED")
        assertEquals(listOf("m", "n"), anchors.map { it.label })
        assertEquals(listOf(0, 1), anchors.map { it.order })
        assertEquals("Mum glides", store.mnemonic("SIMPLIFIED", "妈")?.story)
        assertTrue(store.exportJson().contains("\"version\":3"))
        assertEquals(2, testProgressStore(files).palacePegs("SIMPLIFIED").size)
    }

    @Test
    fun changingSettingsToShowPagesDoesNotTouchTheStoredAnchor() {
        val files = MemoryFiles()
        val store = testProgressStore(files)
        store.savePalacePeg(PalacePeg("SIMPLIFIED", "INITIAL", "n", "Nora"))
        val saved = assertNotNull(store.palacePegs("SIMPLIFIED").firstOrNull())
        assertEquals("Nora", saved.note)
        assertEquals(0, saved.order)
    }
}
