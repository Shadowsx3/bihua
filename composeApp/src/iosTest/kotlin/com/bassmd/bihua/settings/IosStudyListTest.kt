package com.bassmd.bihua.settings

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.AppFiles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosStudyListTest {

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

    private val characters = listOf(
        entry("U+4F60", "你", "nǐ", "you"),
        entry("U+597D", "好", "hǎo", "good"),
        entry("U+5B66", "学", "xué", "study"),
        entry("U+4E60", "习", "xí", "practice"),
    )

    private fun entry(id: String, glyph: String, reading: String, meaning: String) =
        CharacterEntry(
            id = id,
            character = glyph,
            reading = reading,
            meaning = meaning,
            mode = StudyMode.SIMPLIFIED,
            level = 1,
        )

    @Test
    fun creatingAListMakesItActiveAndPersists() {
        val files = MemoryFiles()
        val store = IosStudyListStore(files)
        val list = store.create()
        assertEquals(list.id, store.activeId)
        assertEquals(list.id, store.active?.id)
        assertTrue(files.data.keys.any { it.endsWith("bihua_study_lists.json") })

        val reloaded = IosStudyListStore(files)
        assertEquals(list.id, reloaded.activeId)
        assertEquals(1, reloaded.lists.size)
    }

    @Test
    fun charactersAndWordsShareTheActiveList() {
        val store = IosStudyListStore(MemoryFiles())
        val list = store.create()
        store.add(list.id, "U+4F60")
        store.add(list.id, "U+4F60")
        store.addWord(list.id, "学习")
        store.removeWord(list.id, "学习")
        store.toggleWord("你好")

        val current = store.find(list.id)
        assertNotNull(current)
        assertEquals(listOf("U+4F60"), current.characterIds)
        assertEquals(listOf("你好"), current.words)
        assertTrue(store.contains("U+4F60"))
        assertTrue(store.containsWord("你好"))
    }

    @Test
    fun exportAndImportKeepTheSameCharactersAndWords() {
        val store = IosStudyListStore(MemoryFiles())
        val list = store.create()
        store.add(list.id, "U+4F60")
        store.add(list.id, "U+597D")
        store.addWord(list.id, "学习")
        val text = store.exportText(store.find(list.id)!!, characters)
        assertEquals("你\n好\n学习", text)

        val imported = store.importText(text, "My List.txt", characters)
        assertEquals(listOf("U+4F60", "U+597D", "U+5B66", "U+4E60"), imported.characterIds)
        assertEquals(listOf("学习"), imported.words)
        assertEquals(2, store.lists.size)
        assertEquals(store.lists.last().id, store.activeId)
    }

    @Test
    fun duplicateAndDeleteKeepTheActiveMirrorHonest() {
        val store = IosStudyListStore(MemoryFiles())
        val list = store.create()
        store.add(list.id, "U+4F60")
        store.duplicate(list.id)
        assertEquals(2, store.lists.size)
        assertEquals(list.id, store.activeId)

        store.activate(store.lists.last().id)
        store.delete(store.lists.last().id)
        assertNull(store.activeId)
        assertNull(store.active)
    }

    @Test
    fun presetCreatesARealCharacterList() {
        val store = IosStudyListStore(MemoryFiles())
        store.addPreset(
            StudyListPreset(
                name = "Starter",
                description = "20 characters",
                characterIds = listOf("U+4F60", "U+597D"),
            ),
        )
        assertEquals("Starter", store.active?.name)
        assertEquals(listOf("U+4F60", "U+597D"), store.active?.characterIds)
    }

    @Test
    fun theOldCharacterOnlyFileMigratesOnce() {
        val files = MemoryFiles()
        val path = "bihua_study_lists.json"
        files.data[path] = (
            """{"version":1,"lists":[{"id":"old","name":"Old list","mode":"SIMPLIFIED",""" +
                """"characters":["U+4F60","U+597D"],"createdAtMs":12}]}"""
            ).encodeToByteArray()
        val store = IosStudyListStore(files)
        assertEquals(1, store.lists.size)
        assertEquals("Old list", store.lists.first().name)
        assertEquals(listOf("U+4F60", "U+597D"), store.lists.first().characterIds)
        assertEquals("old", store.activeId)

        val reopened = IosStudyListStore(files)
        assertEquals(store.lists, reopened.lists)
        assertEquals("old", reopened.activeId)
    }
}
