package com.bassmd.bihua.reminder

import java.time.Duration
import java.time.ZonedDateTime
import kotlin.math.abs

/** Pure reminder time arithmetic, kept separate from Android so it is testable. */
object ReminderTime {

    /**
     * A DST shift changes the local clock but not the absolute WorkManager
     * delay, so the worker can fire an hour early or late. Treat anything
     * outside this window as a missed slot and re-arm instead of notifying at
     * the wrong local hour.
     */
    fun isNearScheduledTime(
        now: ZonedDateTime,
        hour: Int,
        minute: Int,
        toleranceMinutes: Int = 30,
    ): Boolean {
        val target = hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)
        val current = now.hour * 60 + now.minute
        val raw = abs(current - target)
        val delta = minOf(raw, 24 * 60 - raw)
        return delta <= toleranceMinutes.coerceIn(0, 12 * 60)
    }
    fun nextDelayMs(
        hour: Int,
        minute: Int = 0,
        days: Set<Int>,
        now: ZonedDateTime = ZonedDateTime.now(),
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val safeDays = days.filter { it in 1..7 }.toSet()
        if (safeDays.isEmpty()) return Duration.ofDays(1).toMillis()
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            if (date.dayOfWeek.value !in safeDays) continue
            val candidate = date.atTime(safeHour, safeMinute).atZone(now.zone)
            // Ten seconds from now should still fire today. The old 30-second
            // guard silently moved a just-enabled reminder to the next day.
            if (!candidate.isBefore(now)) {
                return Duration.between(now, candidate).toMillis().coerceAtLeast(1_000)
            }
        }
        return Duration.ofDays(1).toMillis()
    }
}
