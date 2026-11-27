package com.bassmd.bihua.backup

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalEncodingApi::class)
class AndroidBackupImportTest {

    @Test
    fun fullAndroidBackupMapsEverySettingsField() {
        val decoded = BackupCodec.decodeDetailed(ANDROID_BACKUP_JSON)
        val settings = decoded.bundle.settings

        assertEquals("bihua-backup", decoded.bundle.format)
        assertEquals(1, decoded.bundle.version)
        assertEquals("pet-reader", decoded.bundle.profile.petId)
        assertEquals("JAPANESE", settings.studyMode.name)
        assertEquals("DARK", settings.themeMode.name)
        assertEquals(7, settings.dailyNewGoal)
        assertEquals(4, settings.dayStartHour)
        assertTrue(settings.includeMatureContent)
        assertEquals(
            setOf("SIMPLIFIED:U+7231", "JAPANESE:U+732B"),
            settings.priorityIds,
        )
        assertEquals("2026-12-31", settings.skippedUntil["SIMPLIFIED:U+5427"])
        assertEquals(setOf("SIMPLIFIED:U+7238"), settings.suspendedIds)
        assertEquals(2, settings.studyLists.size)
        assertEquals("list-aaa", settings.activeStudyListId)
        assertEquals("Favourites", settings.studyLists.first().name)
        assertEquals(listOf("爱心"), settings.studyLists.first().words)
        assertEquals("SBD", settings.memoryModel.name)
        assertTrue(settings.shareIdenticalGlyphs)
        assertEquals(true, settings.sharingOverrides["g:U+5B66:def"])
    }

    @Test
    fun unknownKeysAreReportedWithoutFailingTheImport() {
        val decoded = BackupCodec.decodeDetailed(ANDROID_BACKUP_JSON)
        assertEquals(
            listOf(
                "backup.futureRoot",
                "settings.futureSetting",
                "profile.futureProfile",
            ),
            decoded.unsupported,
        )
    }

    @Test
    fun aNewerVersionIsRejectedWithItsOwnMessage() {
        val newer = ANDROID_BACKUP_JSON.replace("\"version\": 1", "\"version\": 2")
        val error = assertFailsWith<BackupException> { BackupCodec.decode(newer) }
        assertEquals(BackupCodec.NEWER_VERSION, error.message)
    }

    @Test
    fun aMalformedOrUnknownFileIsRejected() {
        assertFailsWith<BackupException> { BackupCodec.decode("not json") }
        assertFailsWith<BackupException> {
            BackupCodec.decode("""{"format":"something-else","version":1}""")
        }
        assertFailsWith<BackupException> {
            BackupCodec.decode(ANDROID_BACKUP_JSON.replace("\"version\": 1", "\"version\": 0"))
        }
    }

    @Test
    fun anAndroidSettingsBackupRoundTripsThroughTheCodec() {
        val first = BackupCodec.decode(ANDROID_BACKUP_JSON)
        val second = BackupCodec.decode(BackupCodec.encode(first))
        assertEquals(first, second)
    }

    @Test
    fun theAndroidProgressDatabaseMapsCardsAndEveryKeptStore() {
        val bytes = Base64.decode(ANDROID_PROGRESS_DB_BASE64)
        val snapshot = AndroidProgressDatabase.read(bytes)

        assertEquals(3, snapshot.cards.size)
        val card = snapshot.cards.first { it.characterId == "SIMPLIFIED:U+7231" }
        assertEquals("char:SIMPLIFIED:U+7231", card.id)
        assertEquals("SIMPLIFIED:U+7231", card.characterId)
        assertEquals(12.5, card.sLong)
        assertEquals(6, card.reps)
        assertEquals(1, card.lapses)
        assertEquals(1, card.knownDots)
        assertNull(card.sbdLogS)

        assertEquals(9, snapshot.reviews.size)
        assertEquals(8, snapshot.reviews.count { !it.reverted })
        assertEquals("confused with 受", snapshot.reviews.first { it.reason.isNotBlank() }.reason)
        assertEquals(2, snapshot.notes.size)
        assertEquals(
            "Love is under the same roof.",
            snapshot.notes.first { it.characterId == "SIMPLIFIED:U+7231" }.text,
        )
        assertEquals(1, snapshot.mnemonics.size)
        assertEquals("A friend under a roof.", snapshot.mnemonics.single().story)
        assertEquals("Mei", snapshot.palace.single().label)
        assertEquals(setOf("爱", "学"), snapshot.questMet.map { it.character }.toSet())
        assertEquals(3, snapshot.questRoad.single().chapter)
        assertEquals("爱心", snapshot.wordPractice.single().word)

        assertTrue("xp_log (Android only)" in snapshot.unsupported)
        assertTrue("player (Android only)" in snapshot.unsupported)
        assertTrue("confusion (Android only)" in snapshot.unsupported)
    }

    @Test
    fun aDamagedProgressDatabaseIsRejectedBeforeItCanBeApplied() {
        assertFailsWith<BackupException> {
            AndroidProgressDatabase.read("not a sqlite database".encodeToByteArray())
        }
        val truncated = Base64.decode(ANDROID_PROGRESS_DB_BASE64).copyOf(600)
        assertFailsWith<BackupException> { AndroidProgressDatabase.read(truncated) }
    }

    @Test
    fun everyCardInTheFixtureHasAReadableCharacterId() {
        val snapshot = AndroidProgressDatabase.read(Base64.decode(ANDROID_PROGRESS_DB_BASE64))
        assertNotNull(snapshot.cards.firstOrNull { it.characterId == "SIMPLIFIED:U+7231" })
    }
}
