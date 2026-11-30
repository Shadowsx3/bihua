@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.platform.IosPlatformServices
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.settings.AppSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock

class IosKnownImportTest {
    private lateinit var store: IosProgressStore

    @BeforeTest
    fun installServices() {
        Services.install(IosPlatformServices())
        store = testProgressStore()
        store.clear()
    }

    @AfterTest
    fun resetServices() {
        store.clear()
        Services.reset()
    }

    @Test
    fun aKnownListWritesRealCardsAcrossTheImportWindow() {
        val entries = (0 until 30).map { index ->
            CharacterEntry(
                id = "SIMPLIFIED:$index",
                character = (0x4E00 + index).toChar().toString(),
                reading = "ai4",
                meaning = "love",
                mode = StudyMode.SIMPLIFIED,
                level = 1,
            )
        }
        val now = Clock.System.now().toEpochMilliseconds()
        val done = store.markKnown(entries, AppSettings(), entries.map { it.id }.toSet(), nowMs = now)
        assertTrue(done)

        val dayMs = 86_400_000L
        entries.forEach { entry ->
            val card = store.stateFor(entry.id)
            assertNotNull(card)
            assertEquals(StudyStatus.KNOWN, card.status)
            assertEquals(2, card.knownProgress)
            assertEquals(0, card.reps)
            assertTrue(card.history.isEmpty())
            val offset = (card.dueAtMs - now) / dayMs
            assertTrue(
                offset in KnownImport.MIN_DAY.toLong()..KnownImport.MAX_DAY.toLong(),
                "offset=$offset for ${entry.id}",
            )
        }
        assertEquals(0, store.totalReviews)
    }

    @Test
    fun idsOutsideTheCourseAreIgnored() {
        val entry = CharacterEntry(
            id = "SIMPLIFIED:爱",
            character = "爱",
            reading = "ai4",
            meaning = "love",
            mode = StudyMode.SIMPLIFIED,
            level = 1,
        )
        assertTrue(store.markKnown(listOf(entry), AppSettings(), setOf(entry.id)))
        assertEquals(null, store.stateFor("SIMPLIFIED:not-here"))
        assertEquals(StudyStatus.KNOWN, store.stateFor(entry.id)?.status)
    }
}
