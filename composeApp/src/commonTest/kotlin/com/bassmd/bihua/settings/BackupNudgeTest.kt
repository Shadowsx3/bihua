package com.bassmd.bihua.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackupNudgeTest {
    private val day = 24L * 60L * 60L * 1000L

    @Test
    fun staysQuietBeforeTheFirstFewStudyDays() {
        assertFalse(BackupNudge.isDue(studyDays = 2, lastBackupAtMs = 0L, nowMs = 0L))
    }

    @Test
    fun asksForAFirstBackupOnceThereIsSomethingToLose() {
        assertTrue(BackupNudge.isDue(studyDays = 3, lastBackupAtMs = 0L, nowMs = 1_000L))
    }

    @Test
    fun returnsOnlyAfterThirtyDays() {
        val now = 1000L * day
        assertFalse(
            BackupNudge.isDue(3, lastBackupAtMs = now - 29 * day, nowMs = now),
        )
        assertTrue(
            BackupNudge.isDue(3, lastBackupAtMs = now - 30 * day, nowMs = now),
        )
    }

    @Test
    fun aFutureTimestampFromClockSkewIsNotNegative() {
        assertEquals(0, BackupNudge.daysSince(lastBackupAtMs = 5 * day, nowMs = day))
        assertEquals("Last backup: today", BackupNudge.summary(5 * day, day))
    }

    @Test
    fun summariesReadNaturally() {
        val now = 10 * day
        assertNull(BackupNudge.daysSince(0L, now))
        assertEquals("No backup yet", BackupNudge.summary(0L, now))
        assertEquals("Last backup: today", BackupNudge.summary(now - day / 2, now))
        assertEquals("Last backup: yesterday", BackupNudge.summary(now - day, now))
        assertEquals("Last backup: 9 days ago", BackupNudge.summary(day, now))
    }
}
