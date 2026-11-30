@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.CharacterOrder
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.MemoryModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosSettingsProgressTest {
    private val files = FakeFiles()
    private val store = testProgressStore(files)

    @Test
    fun trainingRowsUseTheRealCardHistory() {
        val settings = AppSettings()
        val entry = entry()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE", elapsedMs = 500, strokes = 4)
        store.grade(entry, grade = 1, settings = settings, task = "MEANING", elapsedMs = 700, strokes = 0)

        val rows = store.trainingRows()
        assertEquals(2, rows.size)
        assertEquals(listOf(3, 1), rows.map { it.grade })
        assertTrue(rows.all { it.profile == StudyMode.SIMPLIFIED.name })

        val shared = store.trainingRows(shareAll = true)
        assertTrue(shared.all { it.profile == AppSettings.SHARED_WEIGHTS })
        assertEquals(2, store.reviewCount(StudyMode.SIMPLIFIED.name))
        assertEquals(0, store.reviewCount(StudyMode.JAPANESE.name))
        assertEquals(2, store.reviewCount(AppSettings.SHARED_WEIGHTS, shareAll = true))
        assertEquals(2, store.totalReviewCount())
    }

    @Test
    fun reviewCsvCarriesEveryGradedReview() {
        val settings = AppSettings()
        val entry = entry()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE", elapsedMs = 500, strokes = 4)

        val csv = store.reviewCsv(mapOf(entry.id to entry.character))
        val lines = csv.trim().lines()
        assertEquals(2, lines.size)
        assertTrue(lines[0].startsWith("reviewed_at,character,character_id"))
        assertTrue(lines[1].contains("爱"))
        assertTrue(lines[1].contains(entry.id))
        assertTrue(lines[1].contains(",3,"))
        assertTrue(lines[1].contains("WRITE"))
    }

    @Test
    fun vacationShiftsDueDatesWithoutEditsToHistory() {
        val settings = AppSettings()
        val entry = entry()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE")
        val before = assertNotNull(store.stateFor(entry.id))
        val day = 86_400_000L

        store.shiftDueDates(day)

        val after = assertNotNull(store.stateFor(entry.id))
        assertEquals(before.dueAtMs + day, after.dueAtMs)
        assertEquals(before.lastAtMs + day, after.lastAtMs)
        assertEquals(before.history.size, after.history.size)
    }

    @Test
    fun resetLearningKeepsNotesAndClearsReviews() {
        val settings = AppSettings()
        val entry = entry()
        store.grade(entry, grade = 3, settings = settings, task = "WRITE")
        store.saveNote(entry.id, "remember the heart")
        assertEquals(1, store.totalReviews)

        store.resetLearning()

        assertEquals(0, store.totalReviews)
        assertNull(store.stateFor(entry.id))
        assertEquals("remember the heart", store.note(entry.id))
    }

    @Test
    fun switchingMemoryModelsKeepsBothStates() {
        val sbdSettings = AppSettings(memoryModel = MemoryModel.SBD)
        val entry = entry()
        store.grade(entry, grade = 3, settings = sbdSettings)
        val sbdState = assertNotNull(store.stateFor(entry.id))
        assertTrue(sbdState.sbdActive)
        assertTrue(sbdState.sLong > 0f)

        store.grade(entry, grade = 3, settings = sbdSettings.copy(memoryModel = MemoryModel.FSRS7))
        val switched = assertNotNull(store.stateFor(entry.id))
        assertTrue(switched.sbdActive)
        assertTrue(switched.sbdN >= sbdState.sbdN)
        assertTrue(switched.sLong > 0f)
    }

    @Test
    fun scriptFiltersAndFrequencyOrderShapeTheNewQueue() {
        val hiragana = entry(id = "JAPANESE:U+3042", character = "あ", mode = StudyMode.JAPANESE)
        val katakana = entry(id = "JAPANESE:U+30A2", character = "ア", mode = StudyMode.JAPANESE)
        val kanji = entry(id = "JAPANESE:U+611B", character = "愛", mode = StudyMode.JAPANESE)
        val settings = AppSettings(
            studyMode = StudyMode.JAPANESE,
            dailyNewGoal = 5,
            includeHiragana = false,
            includeKatakana = false,
            characterOrder = CharacterOrder.FREQUENCY,
        )

        val queue = store.dueCards(listOf(hiragana, katakana, kanji), settings)
        assertEquals(listOf(kanji.id), queue.map { it.id })

        val rarer = kanji.copy(id = "JAPANESE:U+9F98", character = "龘", frequency = 9)
        val common = kanji.copy(id = "JAPANESE:U+4E00", character = "一", frequency = 1)
        val ordered = store.dueCards(
            listOf(rarer, common),
            settings.copy(dailyNewGoal = 2),
        )
        assertEquals(listOf(common.id, rarer.id), ordered.map { it.id })
    }
}

private class FakeFiles : AppFiles {
    private val data = mutableMapOf<String, ByteArray>()

    override val filesDir: String = "/fake"
    override val cacheDir: String = "/fake/cache"

    override fun readBytes(path: String): ByteArray? = data[path]
    override fun writeBytes(path: String, bytes: ByteArray): Boolean {
        data[path] = bytes
        return true
    }

    override fun exists(path: String): Boolean = path in data
    override fun delete(path: String): Boolean {
        data.remove(path)
        return true
    }
}

private fun entry(
    id: String = "${StudyMode.SIMPLIFIED.name}:U+7231",
    character: String = "爱",
    mode: StudyMode = StudyMode.SIMPLIFIED,
) = CharacterEntry(
    id = id,
    character = character,
    reading = "ài",
    meaning = "to love",
    mode = mode,
    level = 1,
)
