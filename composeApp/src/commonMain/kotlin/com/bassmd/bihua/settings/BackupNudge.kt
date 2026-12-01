package com.bassmd.bihua.settings

/**
 * Decides when to remind the learner that their progress lives only on this
 * device. A backup is not automatic on either platform: Android backup is
 * disabled in the manifest and the iOS progress directory is excluded from
 * iCloud backup, so an unexported phone is a single copy.
 *
 * The reminder stays quiet until the learner has a few study days behind them,
 * then returns every [STALE_DAYS] days without a fresh export.
 */
object BackupNudge {
    const val MIN_STUDY_DAYS = 3
    const val STALE_DAYS = 30

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    /** Whole days since the last export, or null when the learner never exported. */
    fun daysSince(lastBackupAtMs: Long, nowMs: Long): Int? {
        if (lastBackupAtMs <= 0L) return null
        val elapsed = (nowMs - lastBackupAtMs).coerceAtLeast(0L)
        return (elapsed / DAY_MS).toInt()
    }

    /** True when Home should show the reminder. */
    fun isDue(studyDays: Int, lastBackupAtMs: Long, nowMs: Long): Boolean {
        if (studyDays < MIN_STUDY_DAYS) return false
        val days = daysSince(lastBackupAtMs, nowMs) ?: return true
        return days >= STALE_DAYS
    }

    /** One line for the card and the Data screen. */
    fun summary(lastBackupAtMs: Long, nowMs: Long): String {
        val days = daysSince(lastBackupAtMs, nowMs) ?: return "No backup yet"
        return when (days) {
            0 -> "Last backup: today"
            1 -> "Last backup: yesterday"
            else -> "Last backup: $days days ago"
        }
    }
}
