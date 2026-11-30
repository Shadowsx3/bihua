@file:OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)

package com.bassmd.bihua.settings

import com.bassmd.bihua.backup.IosBackupCodec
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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The other half of the cross-platform round trip: Android exported this zip
 * after importing the same iOS fixture that `IosBackupImportTest` checks, and
 * iOS now restores it with the real importer.
 */
class IosRoundTripBackupTest {

    @BeforeTest
    fun installServices() {
        Services.install(IosPlatformServices())
    }

    @AfterTest
    fun resetServices() {
        Services.reset()
    }

    @Test
    fun anAndroidExportOfAnImportedIosBackupRestoresOnIos() {
        val imported = IosBackupFiles.decode(Base64.decode(IOS_ROUND_TRIP_ANDROID_ARCHIVE_BASE64))
        assertEquals(IosBackupSource.ANDROID_ARCHIVE, imported.source)
        assertEquals(2, imported.cardCount)
        assertEquals(5, imported.reviewCount)
        assertEquals(1, imported.listCount)
        assertEquals(1, imported.confusionCount)
        assertTrue("xp_log (Android only)" in imported.unsupported)

        val settings = assertNotNull(imported.settings)
        val profile = assertNotNull(imported.profile)
        assertEquals(StudyMode.TRADITIONAL, settings.studyMode)
        assertEquals(6, settings.dailyNewGoal)
        assertEquals("pet-scholar", profile.petId)

        val store = IosSettingsStore()
        val lists = IosStudyListStore()
        val progress = testProgressStore()
        store.applyImported(settings, profile)
        lists.replaceAll(settings.studyLists, settings.activeStudyListId)
        progress.clear()
        assertTrue(progress.importJson(assertNotNull(imported.progressJson)))

        assertEquals(1, lists.lists.size)
        assertEquals("list-ios", lists.activeId)

        val love = assertNotNull(progress.stateFor("TRADITIONAL:U+611B"))
        assertEquals(18.5f, love.sLong, 0.0001f)
        assertEquals(2, love.knownProgress)
        assertEquals(3, love.history.size)
        assertEquals("Love under the same roof.", love.note)
        assertEquals(1794312000000L, love.dueAtMs)

        assertEquals("A friend under a roof.", progress.mnemonic("TRADITIONAL", "愛")?.story)
        runBlocking {
            assertEquals(54, progress.xpTotal(dayStartHour = 4))
            assertEquals(4, progress.spellQuestChapter("TRADITIONAL"))
            assertTrue("愛" in progress.spellQuestMet("TRADITIONAL"))
            assertEquals(
                "愛心",
                progress.recentWordPractice(StudyMode.TRADITIONAL, includeMature = true)
                    .firstOrNull()?.word,
            )
        }

        val exported = IosBackupCodec.decodeText(progress.exportJson())
        assertEquals(2, exported.cardCount)
        assertEquals(5, exported.reviewCount)
        assertEquals(1, exported.confusionCount)
        assertEquals(
            54,
            com.bassmd.bihua.backup.IosProgressImporter.plan(exported, dayStartHour = 4).playerXp,
        )
    }
}
