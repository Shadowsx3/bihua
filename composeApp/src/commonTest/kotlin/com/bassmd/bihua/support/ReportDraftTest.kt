package com.bassmd.bihua.support

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReportDraftTest {
    private val facts = ReportFacts(
        versionName = "1.0",
        versionCode = 1,
        debug = false,
        platform = "iOS 26.0",
        device = "iPhone",
        course = "Simplified Chinese",
        locale = "en_US",
        whenIso = "2026-11-27T10:00:00Z",
    )

    @Test
    fun contentReportNamesTheExactScriptCharacterAndCorrection() {
        val body = ReportWriter.build(
            ReportDraft(
                kind = ReportKind.CONTENT,
                words = "The meaning is too narrow.",
                script = "Traditional Chinese",
                character = "愛",
                correction = "Should say “to love”, not “like”.",
            ),
            facts,
        )

        assertTrue(body.contains("Kind: Content looks wrong"))
        assertTrue(body.contains("Script: Traditional Chinese"))
        assertTrue(body.contains("Character or word: 愛"))
        assertTrue(body.contains("Expected correction: Should say “to love”, not “like”."))
        assertTrue(body.contains("Bihua 1.0 (code 1)"))
        assertTrue(body.contains("Platform: iOS 26.0"))
        assertTrue(body.contains("Course: Simplified Chinese"))
        assertTrue(body.contains("When: 2026-11-27T10:00:00Z"))
    }

    @Test
    fun noCrashSectionWhenThereIsNoCrashFile() {
        val body = ReportWriter.build(ReportDraft(words = "A note."), facts)
        assertFalse(body.contains("Crash log:"))
        assertTrue(body.contains("Your words:\nA note."))
    }

    @Test
    fun optionalCrashTextIsIncludedVerbatim() {
        val body = ReportWriter.build(
            ReportDraft(words = "It closed.", crashText = "EXC_BAD_ACCESS\nThread 0"),
            facts,
        )
        assertTrue(body.contains("Crash log:\nEXC_BAD_ACCESS\nThread 0"))
    }

    @Test
    fun onlyRealWordsOrContentDetailsMakeAReportSendable() {
        assertFalse(ReportWriter.isSendable(ReportDraft()))
        assertFalse(ReportWriter.isSendable(ReportDraft(kind = ReportKind.CONTENT, script = "Japanese")))
        assertTrue(ReportWriter.isSendable(ReportDraft(words = "Something.")))
        assertTrue(
            ReportWriter.isSendable(
                ReportDraft(kind = ReportKind.CONTENT, character = "愛"),
            ),
        )
        assertTrue(
            ReportWriter.isSendable(
                ReportDraft(kind = ReportKind.CONTENT, correction = "to love"),
            ),
        )
        assertTrue(
            ReportWriter.isSendable(
                ReportDraft(crashText = "java.lang.RuntimeException: boom"),
            ),
        )
    }

    @Test
    fun longWordsAreCappedAndMarked() {
        val body = ReportWriter.build(ReportDraft(words = "字".repeat(9_000)), facts)
        assertTrue(body.contains("[trimmed]"))
        assertTrue(body.length < ReportWriter.MAX_TOTAL)
    }

    @Test
    fun subjectMatchesTheKind() {
        assertEquals(
            "Bihua report: Bug",
            ReportWriter.subject(ReportDraft(kind = ReportKind.PROBLEM)),
        )
        assertEquals(
            "Bihua report: Content",
            ReportWriter.subject(ReportDraft(kind = ReportKind.CONTENT)),
        )
    }
}
