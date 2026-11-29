package com.bassmd.bihua.backup

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.StudyList
import com.bassmd.bihua.settings.ThemeMode
import com.bassmd.bihua.settings.UserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class IosBackupImportTest {

    @Test
    fun reviewsWhoseAndroidCardWasClearedBecomeAClearedIosCard() {
        val snapshot = AndroidProgressSnapshot(
            cards = emptyList(),
            reviews = listOf(
                AndroidReviewRow(
                    id = 1L,
                    cardId = "char:SIMPLIFIED:U+4E00",
                    characterId = "SIMPLIFIED:U+4E00",
                    reviewedAtMs = 1_000L,
                    grade = 3,
                    intervalDays = 4.0,
                    reverted = false,
                    elapsedMs = 2_000L,
                    task = "WRITE",
                    strokes = 5,
                    reason = "",
                ),
            ),
            notes = emptyList(),
            mnemonics = emptyList(),
            palace = emptyList(),
            questMet = emptyList(),
            questRoad = emptyList(),
            wordPractice = emptyList(),
            unsupported = emptyList(),
        )

        val file = IosAndroidProgressMapper.toProgressFile(snapshot, nowMs = 10_000L)
        val card = assertNotNull(file.cards["SIMPLIFIED:U+4E00"])
        assertTrue(card.cleared)
        assertEquals(StudyStatus.NEW, card.status)
        assertEquals(1, card.history.size)
        assertEquals(3, card.history.single().grade)
    }

    @Test
    fun anIosBackupMapsEveryAndroidStoreAndReplaysXp() {
        val decoded = IosBackupCodec.decodeText(iosBackupJson())
        assertEquals(IosBackupSource.IOS, decoded.source)
        assertEquals("pet-scholar", decoded.profile?.petId)
        assertEquals(StudyMode.TRADITIONAL, decoded.settings?.studyMode)
        assertEquals(2, decoded.cardCount)
        assertEquals(5, decoded.reviewCount)
        assertEquals(1, decoded.listCount)
        assertEquals(2, decoded.noteCount)
        assertEquals(1, decoded.mnemonicCount)
        assertEquals(2, decoded.questMetCount)
        assertEquals(1, decoded.wordPracticeCount)
        assertEquals(1, decoded.confusionCount)

        val plan = IosProgressImporter.plan(decoded, dayStartHour = 4)
        assertEquals(2, plan.cards.size)
        val love = assertNotNull(plan.cards.firstOrNull { it.characterId == "TRADITIONAL:U+611B" })
        assertEquals("char:TRADITIONAL:U+611B", love.id)
        assertEquals("TRADITIONAL:U+611B", love.glyphGroupId)
        assertEquals("TRADITIONAL", love.mode)
        assertEquals(18.5, love.sLong)
        assertEquals(2, love.knownDots)
        assertEquals(3, love.reps)
        assertEquals(1, love.lapses)
        assertEquals(0.9, love.sbdLogS!!, 0.0001)
        assertEquals(1794312000000L, love.dueAtMs)

        assertEquals(5, plan.reviews.size)
        assertEquals(3, plan.reviews.count { it.cardId == love.id })
        assertEquals(
            "confused with 受",
            plan.reviews.filter { it.cardId == love.id }.maxByOrNull { it.reviewedAtMs }?.reason,
        )

        assertEquals(
            "Love under the same roof.",
            plan.notes.first { it.characterId == "TRADITIONAL:U+611B" }.text,
        )
        assertEquals(
            "A cat by the door.",
            plan.notes.first { it.characterId == "JAPANESE:U+732B" }.text,
        )
        assertEquals("A friend under a roof.", plan.mnemonics.single().story)
        assertEquals("Mei", plan.palace.single().label)
        assertEquals(setOf("愛", "學"), plan.questMet.map { it.character }.toSet())
        assertEquals(4, plan.questRoad.single().chapter)
        assertEquals("愛心", plan.wordPractice.single().word)
        assertTrue(plan.wordPractice.single().mature)
        assertEquals(3, plan.confusions.single().count)

        assertEquals(54, plan.playerXp)
        assertEquals(5, plan.xpLog.size)
        assertEquals(54, plan.xpLog.sumOf { it.xp })
    }

    @Test
    fun unknownIosKeysAreReportedNotDropped() {
        val decoded = IosBackupCodec.decodeText(iosBackupJson())
        assertTrue("backup.futureRoot" in decoded.unsupported)
        assertTrue("settings.futureSetting" in decoded.unsupported)
        assertTrue("progress.futureProgress" in decoded.unsupported)
        assertTrue(
            "progress.cards.TRADITIONAL:U+611B.futureCardField" in decoded.unsupported,
        )
    }

    @Test
    fun anIosProgressDocumentAloneIsAccepted() {
        val decoded = IosBackupCodec.decodeText(IOS_PROGRESS_JSON)
        assertEquals(IosBackupSource.PROGRESS, decoded.source)
        assertNull(decoded.settings)
        assertNull(decoded.profile)
        assertEquals(2, decoded.cardCount)
        assertEquals(5, decoded.reviewCount)
        val plan = IosProgressImporter.plan(decoded, dayStartHour = 4)
        assertEquals(54, plan.playerXp)
    }

    @Test
    fun newerOrMalformedIosDocumentsFailBeforeAnyStoreIsTouched() {
        assertEquals(
            BackupCodec.NEWER_VERSION,
            assertFailsWith<BackupException> {
                IosBackupCodec.decodeText(iosBackupJson(version = 2))
            }.message,
        )
        assertEquals(
            BackupCodec.NEWER_VERSION,
            assertFailsWith<BackupException> {
                IosBackupCodec.decodeText(
                    iosBackupJson(progressJson = IOS_PROGRESS_JSON.replace("\"version\": 2", "\"version\": 3")),
                )
            }.message,
        )
        assertEquals(
            IosBackupCodec.BAD_PROGRESS,
            assertFailsWith<BackupException> {
                IosBackupCodec.decodeText(iosBackupJson(progressJson = "not json"))
            }.message,
        )
        assertFailsWith<BackupException> {
            IosBackupCodec.decodeText("""{"format":"something-else","version":1}""")
        }
    }

    @Test
    fun theAndroidViewOfTheImportExportsBackToIosWithTheSameCoreState() {
        val decoded = IosBackupCodec.decodeText(iosBackupJson())
        val plan = IosProgressImporter.plan(decoded, dayStartHour = 4)
        val snapshot = AndroidProgressSnapshot(
            cards = plan.cards,
            reviews = plan.reviews,
            notes = plan.notes,
            mnemonics = plan.mnemonics,
            palace = plan.palace,
            questMet = plan.questMet,
            questRoad = plan.questRoad,
            wordPractice = plan.wordPractice,
            confusions = plan.confusions,
            unsupported = plan.unsupported,
        )

        val exported = IosAndroidProgressMapper.exportJson(snapshot, nowMs = IOS_BACKUP_EXPORTED_AT)
        val round = IosBackupCodec.decodeText(exported)
        assertEquals(IosBackupSource.PROGRESS, round.source)
        assertEquals(2, round.cardCount)
        assertEquals(5, round.reviewCount)

        val replanned = IosProgressImporter.plan(round, dayStartHour = 4)
        assertEquals(54, replanned.playerXp)
        assertEquals(plan.cards.map { it.id to it.sLong }.toSet(), replanned.cards.map { it.id to it.sLong }.toSet())
        assertEquals(5, replanned.reviews.size)
        assertEquals(
            "confused with 受",
            replanned.reviews.filter { it.cardId == "char:TRADITIONAL:U+611B" }
                .maxByOrNull { it.reviewedAtMs }?.reason,
        )
        assertEquals(
            "Love under the same roof.",
            replanned.notes.first { it.characterId == "TRADITIONAL:U+611B" }.text,
        )
        assertEquals("A friend under a roof.", replanned.mnemonics.single().story)
        assertEquals(4, replanned.questRoad.single().chapter)
        assertEquals("愛心", replanned.wordPractice.single().word)
        assertEquals(3, replanned.confusions.single().count)
    }
}

internal const val IOS_BACKUP_EXPORTED_AT = 1795168800000L

private val fixtureJson = Json { encodeDefaults = true }

internal fun iosBackupJson(
    version: Int = 1,
    progressJson: String = IOS_PROGRESS_JSON,
): String {
    val settings = AppSettings(
        studyMode = StudyMode.TRADITIONAL,
        themeMode = ThemeMode.DARK,
        dailyNewGoal = 6,
        dayStartHour = 4,
        onboarded = true,
        tourInviteDismissed = true,
        priorityIds = setOf("TRADITIONAL:U+611B"),
        suspendedIds = setOf("TRADITIONAL:U+53D7"),
        studyList = listOf("TRADITIONAL:U+611B"),
        studyLists = listOf(
            StudyList(
                id = "list-ios",
                name = "iOS favourites",
                characterIds = listOf("TRADITIONAL:U+611B"),
                words = listOf("愛心"),
                source = "manual",
                createdAtMs = 1794391200000L,
            ),
        ),
        activeStudyListId = "list-ios",
    )
    val profile = UserProfile(createdAtEpochMs = 1786528800000L, petId = "pet-scholar")
    val root = buildJsonObject {
        put("format", JsonPrimitive("bihua-ios-backup"))
        put("version", JsonPrimitive(version))
        put("exportedAtEpochMs", JsonPrimitive(IOS_BACKUP_EXPORTED_AT))
        put("settings", fixtureJson.encodeToJsonElement(AppSettings.serializer(), settings))
        put("profile", fixtureJson.encodeToJsonElement(UserProfile.serializer(), profile))
        put("progressJson", JsonPrimitive(progressJson))
        put("futureRoot", JsonObject(mapOf("keep" to JsonPrimitive(true))))
        put(
            "settings",
            JsonObject(
                (fixtureJson.encodeToJsonElement(AppSettings.serializer(), settings) as JsonObject)
                    .toMutableMap()
                    .apply { put("futureSetting", JsonPrimitive(true)) },
            ),
        )
    }
    return root.toString()
}

internal val IOS_PROGRESS_JSON = """
{
  "version": 2,
  "cards": {
    "TRADITIONAL:U+611B": {
      "id": "TRADITIONAL:U+611B",
      "mode": "TRADITIONAL",
      "status": "REVIEW",
      "reps": 3,
      "lapses": 1,
      "sLong": 18.5,
      "sShort": 7.2,
      "difficulty": 5.1,
      "sbdActive": true,
      "sbdLogS": 0.9,
      "sbdGradeIndex": 0.4,
      "sbdN": 3.0,
      "dueAtMs": 1794312000000,
      "lastAtMs": 1793707200000,
      "firstAtMs": 1793534400000,
      "knownProgress": 2,
      "note": "Love under the same roof.",
      "history": [
        {"atMs": 1793534400000, "grade": 3, "task": "WRITE", "intervalDays": 1.0, "elapsedMs": 3200, "strokes": 7, "mode": "TRADITIONAL"},
        {"atMs": 1793620800000, "grade": 2, "task": "WRITE", "intervalDays": 2.0, "elapsedMs": 2800, "strokes": 8, "mode": "TRADITIONAL"},
        {"atMs": 1793707200000, "grade": 3, "task": "WRITE", "intervalDays": 4.0, "elapsedMs": 2500, "strokes": 6, "mode": "TRADITIONAL"}
      ],
      "futureCardField": 1
    },
    "JAPANESE:U+732B": {
      "id": "JAPANESE:U+732B",
      "mode": "JAPANESE",
      "status": "LEARNING",
      "reps": 2,
      "lapses": 1,
      "sLong": 4.5,
      "sShort": 2.1,
      "difficulty": 6.2,
      "sbdActive": false,
      "dueAtMs": 1794225600000,
      "lastAtMs": 1793793600000,
      "firstAtMs": 1793620800000,
      "knownProgress": 1,
      "history": [
        {"atMs": 1793620800000, "grade": 1, "task": "WRITE", "intervalDays": 0.1, "elapsedMs": 4200, "strokes": 5, "mode": "JAPANESE"},
        {"atMs": 1793793600000, "grade": 4, "task": "WRITE", "intervalDays": 3.0, "elapsedMs": 1800, "strokes": 5, "mode": "JAPANESE"}
      ]
    }
  },
  "questMet": {"TRADITIONAL": ["愛", "學"]},
  "questChapter": {"TRADITIONAL": 4},
  "mnemonics": {
    "TRADITIONAL:愛": {
      "mode": "TRADITIONAL",
      "character": "愛",
      "part1": "爫",
      "part2": "冖",
      "part3": "心",
      "person": "Mei",
      "place": "Roof",
      "action": "hugging a heart",
      "story": "A friend under a roof.",
      "strength": 4,
      "updatedAtMs": 1794391200000
    }
  },
  "palace": {
    "TRADITIONAL": [
      {"mode": "TRADITIONAL", "kind": "person", "label": "Mei", "note": "friend at the door", "updatedAtMs": 1794391200000, "order": 0}
    ]
  },
  "reasons": {"TRADITIONAL:U+611B": "confused with 受"},
  "notes": {
    "TRADITIONAL:U+611B": "Love under the same roof.",
    "JAPANESE:U+732B": "A cat by the door."
  },
  "session": null,
  "wordPractice": {
    "TRADITIONAL\u0000愛心": {
      "mode": "TRADITIONAL",
      "word": "愛心",
      "reading": "àixīn",
      "meaning": "kindness",
      "practicedAtMs": 1794391200000,
      "completions": 2,
      "mature": true
    }
  },
  "confusions": {
    "TRADITIONAL:U+611B\u0000TRADITIONAL:U+53D7": {
      "seenId": "TRADITIONAL:U+611B",
      "wroteId": "TRADITIONAL:U+53D7",
      "count": 3,
      "lastAtMs": 1794391200000
    }
  },
  "futureProgress": "keep me"
}
"""
