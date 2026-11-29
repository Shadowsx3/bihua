package com.bassmd.bihua.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.bassmd.bihua.progress.ProgressStore
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class IosBackupAndroidImportTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(DB_NAME)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun anIosBackupWritesEveryStoreAndExportsBackToIos() = runBlocking {
        val store = ProgressStore(context)
        val decoded = AndroidBackupFiles.decode(
            bytes = iosBackupJson().encodeToByteArray(),
            dayStartHour = 4,
            nowMs = IOS_BACKUP_EXPORTED_AT,
        )
        assertEquals(IosBackupSource.IOS, decoded.source)
        assertEquals(2, decoded.cardCount)
        assertEquals(5, decoded.reviewCount)
        assertEquals(54, decoded.playerXp)
        assertTrue("backup.futureRoot" in decoded.unsupported)
        assertTrue("progress.futureProgress" in decoded.unsupported)

        store.importIos(decoded.iosPlan!!)

        assertEquals(54, store.playerStats().totalXp)
        val cards = store.allCards()
        assertEquals(
            setOf("char:TRADITIONAL:U+611B", "char:JAPANESE:U+732B"),
            cards.keys,
        )
        val love = cards.getValue("char:TRADITIONAL:U+611B")
        assertEquals(18.5, love.memory.sLong.toDouble(), 0.0001)
        assertEquals(2, love.knownDots)
        assertEquals(1794312000000L, love.dueAtMs)
        assertEquals(0.9f, love.sbd?.logS ?: 0f, 0.0001f)

        val dbFile = File(context.cacheDir, "ios-import-export.db")
        store.exportTo(dbFile)
        val snapshot = AndroidProgressDatabase.read(dbFile.readBytes())
        assertEquals(2, snapshot.cards.size)
        assertEquals(5, snapshot.reviews.size)
        assertEquals("confused with 受", snapshot.reviews.first { it.reason.isNotBlank() }.reason)
        assertEquals(2, snapshot.notes.size)
        assertEquals("A friend under a roof.", snapshot.mnemonics.single().story)
        assertEquals("Mei", snapshot.palace.single().label)
        assertEquals(setOf("愛", "學"), snapshot.questMet.map { it.character }.toSet())
        assertEquals(4, snapshot.questRoad.single().chapter)
        assertEquals("愛心", snapshot.wordPractice.single().word)
        assertEquals(3, snapshot.confusions.single().count)

        SQLiteDatabase.openDatabase(
            dbFile.path,
            null,
            SQLiteDatabase.OPEN_READONLY,
        ).use { db ->
            db.rawQuery("SELECT COUNT(*), SUM(xp) FROM xp_log", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(5, cursor.getInt(0))
                assertEquals(54, cursor.getInt(1))
            }
            db.rawQuery("SELECT xp FROM player WHERE id=1", null).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(54, cursor.getInt(0))
            }
        }

        val bundle = decoded.bundle!!
        val archive = BackupArchive.encode(
            BackupCodec.encode(bundle),
            dbFile.readBytes(),
        )
        val preview = AndroidBackupFiles.decode(archive, nowMs = IOS_BACKUP_EXPORTED_AT)
        assertEquals(IosBackupSource.ANDROID_ARCHIVE, preview.source)
        assertTrue(
            "an Android archive does not report its own XP tables as dropped",
            preview.unsupported.none { "Android only" in it },
        )

        val zip = BackupArchive.decode(archive)
        val zipSnapshot = AndroidProgressDatabase.read(zip.progressDb!!)
        val iosJson = IosAndroidProgressMapper.exportJson(zipSnapshot, nowMs = IOS_BACKUP_EXPORTED_AT)
        val round = IosBackupCodec.decodeText(iosJson)
        assertEquals(IosBackupSource.PROGRESS, round.source)
        assertEquals(2, round.cardCount)
        assertEquals(5, round.reviewCount)

        val replanned = IosProgressImporter.plan(round, dayStartHour = 4)
        assertEquals(54, replanned.playerXp)
        assertEquals(
            "Love under the same roof.",
            replanned.notes.first { it.characterId == "TRADITIONAL:U+611B" }.text,
        )
        assertEquals("A friend under a roof.", replanned.mnemonics.single().story)
        assertEquals(4, replanned.questRoad.single().chapter)
        assertEquals("愛心", replanned.wordPractice.single().word)
        assertEquals(3, replanned.confusions.single().count)
    }

    @Test
    fun aCorruptProgressDatabaseIsNeverApplied() {
        val archive = BackupArchive.encode(
            backupJson = null,
            progressDb = "this is not a sqlite database".encodeToByteArray(),
        )
        val decoded = AndroidBackupFiles.decode(archive, nowMs = 1L)
        assertNull(decoded.progressDb)
        assertFalse(decoded.hasProgress)
        assertTrue(decoded.unsupported.any { it.contains("unreadable") })
    }

    private companion object {
        const val DB_NAME = "bihua_progress.db"
    }
}
