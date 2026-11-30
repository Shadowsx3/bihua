@file:OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)

package com.bassmd.bihua.settings

import com.bassmd.bihua.backup.BackupException
import com.bassmd.bihua.backup.IosBackupFiles
import com.bassmd.bihua.backup.IosBackupSource
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.platform.IosPlatformServices
import com.bassmd.bihua.platform.Services
import com.bassmd.bihua.progress.testProgressStore
import kotlin.io.encoding.Base64
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosBackupTest {
    @BeforeTest
    fun installServices() {
        Services.install(IosPlatformServices())
    }

    @AfterTest
    fun resetServices() {
        Services.reset()
    }

    @Test
    fun settingsAndAProgressDocumentRoundTrip() {
        val store = IosSettingsStore()
        store.updateSettings {
            it.copy(studyMode = StudyMode.JAPANESE, dailyNewGoal = 7, themeMode = ThemeMode.DARK)
        }
        store.updateProfile { it.copy(petId = "pet-reader") }

        val progress = """{"version":1,"cards":{}}"""
        val text = store.exportBackup(progressJson = progress, exportedAtEpochMs = 123L)
        assertTrue(text.contains("bihua-ios-backup"))

        store.updateSettings { AppSettings() }
        store.updateProfile { UserProfile() }

        val restored = store.importBackup(text)
        assertNotNull(restored)
        assertEquals(progress, restored)
        assertEquals(StudyMode.JAPANESE, store.settings.studyMode)
        assertEquals(7, store.settings.dailyNewGoal)
        assertEquals(ThemeMode.DARK, store.settings.themeMode)
        assertEquals("pet-reader", store.profile.petId)
    }

    @Test
    fun aMalformedFileDoesNotChangeTheSettings() {
        val store = IosSettingsStore()
        store.updateSettings { it.copy(dailyNewGoal = 4) }
        assertEquals(null, store.importBackup("not json"))
        assertEquals(4, store.settings.dailyNewGoal)
    }

    @Test
    fun aSettingsOnlyBackupAppliesSettingsWithoutProgress() {
        val store = IosSettingsStore()
        store.updateSettings {
            it.copy(dailyNewGoal = 9, includeMatureContent = true)
        }
        val text = store.exportBackup(progressJson = "", exportedAtEpochMs = 456L)
        store.updateSettings { AppSettings() }

        val result = store.importBackupResult(text)
        assertNotNull(result)
        assertNull(result.progressJson)
        assertEquals(9, store.settings.dailyNewGoal)
        assertTrue(store.settings.includeMatureContent)
    }

    @Test
    fun anAndroidArchiveRestoresSettingsListsProfileAndProgress() {
        val imported = IosBackupFiles.decode(Base64.decode(ANDROID_ARCHIVE_BASE64))
        assertEquals(IosBackupSource.ANDROID_ARCHIVE, imported.source)
        val settings = assertNotNull(imported.settings)
        val profile = assertNotNull(imported.profile)
        assertEquals(3, imported.cardCount)
        assertEquals(8, imported.reviewCount)
        assertEquals(2, imported.listCount)
        assertTrue("xp_log (Android only)" in imported.unsupported)

        val store = IosSettingsStore()
        store.applyImported(settings, profile)
        val lists = IosStudyListStore()
        lists.replaceAll(settings.studyLists, settings.activeStudyListId)
        assertEquals(2, lists.lists.size)
        assertEquals("list-aaa", lists.activeId)

        val progress = testProgressStore()
        progress.clear()
        assertTrue(progress.importJson(assertNotNull(imported.progressJson)))

        val love = assertNotNull(progress.stateFor("SIMPLIFIED:U+7231"))
        assertEquals(1, love.knownProgress)
        assertEquals(3, love.history.size)
        assertEquals("Love is under the same roof.", love.note)
        // A shared glyph card is copied to the traditional character that
        // actually reviewed it, keeping that review history separate.
        val traditional = assertNotNull(progress.stateFor("TRADITIONAL:U+5B78"))
        assertEquals(1, traditional.history.size)
        // The copy and its review belong to the script they name, not to the
        // shared card's owner.
        assertEquals("TRADITIONAL", traditional.mode)
        assertEquals("TRADITIONAL", traditional.history.single().mode)
        assertEquals(1, assertNotNull(progress.stateFor("JAPANESE:U+732B")).history.size)
        runBlocking {
            assertEquals(3, progress.spellQuestChapter("SIMPLIFIED"))
            assertTrue("爱" in progress.spellQuestMet("SIMPLIFIED"))
        }
        assertEquals("A friend under a roof.", progress.mnemonic("SIMPLIFIED", "爱")?.story)
        assertEquals(
            "爱心",
            progress.recentWordPractice(StudyMode.SIMPLIFIED, includeMature = true).firstOrNull()?.word,
        )
    }

    @Test
    fun anAndroidImportExportsAndReimportsWithoutLoss() {
        val imported = IosBackupFiles.decode(Base64.decode(ANDROID_ARCHIVE_BASE64))
        val settings = assertNotNull(imported.settings)
        val profile = assertNotNull(imported.profile)
        val store = IosSettingsStore()
        val lists = IosStudyListStore()
        val progress = testProgressStore()
        store.applyImported(settings, profile)
        lists.replaceAll(settings.studyLists, settings.activeStudyListId)
        progress.clear()
        assertTrue(progress.importJson(assertNotNull(imported.progressJson)))

        val exportedProgress = progress.exportJson()
        val exported = store.exportBackup(
            progressJson = exportedProgress,
            exportedAtEpochMs = 789L,
            studyLists = lists.lists,
            activeStudyListId = lists.activeId,
        )
        val round = IosBackupFiles.decodeText(exported)
        assertEquals(IosBackupSource.IOS, round.source)
        assertEquals(store.settings, round.settings)
        assertEquals(store.profile, round.profile)
        assertTrue(lists.lists.isNotEmpty())

        store.applyImported(AppSettings(), UserProfile())
        lists.replaceAll(emptyList(), null)
        progress.clear()

        store.applyImported(assertNotNull(round.settings), assertNotNull(round.profile))
        lists.replaceAll(round.settings.studyLists, round.settings.activeStudyListId)
        assertTrue(progress.importJson(assertNotNull(round.progressJson)))
        assertEquals(exportedProgress, progress.exportJson())
        assertEquals(2, store.settings.studyLists.size)
        assertEquals(4, progress.exportJson().let { text ->
            Regex("\"id\":\"").findAll(text).count()
        })
    }

    @Test
    fun anAndroidJsonSettingsBackupIsAcceptedWithoutProgress() {
        val imported = IosBackupFiles.decodeText(
            """
            {
              "format": "bihua-backup",
              "version": 1,
              "exportedAtEpochMs": 1234,
              "profile": {"createdAtEpochMs": 1, "petId": "pet-reader"},
              "settings": {
                "studyMode": "TRADITIONAL",
                "themeMode": "DARK",
                "dailyNewGoal": 11,
                "priorityIds": ["TRADITIONAL:U+611B"]
              }
            }
            """.trimIndent(),
        )
        assertEquals(IosBackupSource.ANDROID_JSON, imported.source)
        assertNull(imported.progressJson)
        assertEquals(11, imported.settings?.dailyNewGoal)
        assertEquals("pet-reader", imported.profile?.petId)
        assertEquals(setOf("TRADITIONAL:U+611B"), imported.settings?.priorityIds)
    }

    @Test
    fun anAndroidBackupFromTheFutureIsRejectedBeforeAnythingChanges() {
        val error = assertFailsWith<BackupException> {
            IosBackupFiles.decodeText(
                """{"format":"bihua-backup","version":2,"exportedAtEpochMs":1,"profile":{},"settings":{}}""",
            )
        }
        assertEquals("This backup is from a newer version of Bihua. Update the app to import it.", error.message)
    }
}
