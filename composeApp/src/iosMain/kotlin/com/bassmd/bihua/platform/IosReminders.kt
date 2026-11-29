@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.platform

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bassmd.bihua.settings.AppSettings
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/** The current system authorization for local notifications. */
enum class IosReminderPermission {
    UNKNOWN,
    NOT_DETERMINED,
    DENIED,
    AUTHORIZED,
    PROVISIONAL,
}

/**
 * The app stores weekdays as ISO (Monday = 1 … Sunday = 7). Foundation's
 * NSDateComponents uses Sunday = 1 … Saturday = 7, so Monday must become 2
 * and Sunday must wrap to 1. Kept top-level so a unit test can call it without
 * building UNUserNotificationCenter.
 */
internal fun isoToFoundationWeekday(isoDay: Int): Int =
    ((isoDay.coerceIn(1, 7) % 7) + 1)

/** The text of one repeating reminder. */
internal data class IosReminderMessage(val title: String, val body: String)

/**
 * One local notification per selected weekday. Nothing is sent to a server and
 * there is no background worker: the system owns the schedule. Authorization is
 * requested only when the learner turns reminders on or asks for a test.
 */
object IosReminders {
    private val center = UNUserNotificationCenter.currentNotificationCenter()
    private const val PREFIX = "bihua.reminder."
    private const val TEST_ID = "bihua.reminder.test"

    /**
     * Bumped whenever the schedule is replaced. An authorization callback that
     * arrives after a newer apply() must not schedule the old days.
     */
    private var generation = 0

    /** Read by Settings so a denied permission is visible, not silent. */
    var permission by mutableStateOf(IosReminderPermission.UNKNOWN)
        private set

    fun apply(settings: AppSettings) {
        cancelAll()
        if (!settings.remindersEnabled || settings.reminderDays.isEmpty()) return
        val token = generation
        center.requestAuthorizationWithOptions(
            options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or
                UNAuthorizationOptionBadge,
        ) { granted, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                refreshPermission()
                if (!granted) return@dispatch_async
                if (token != generation) return@dispatch_async
                // iOS cannot evaluate the queue at fire time. A stored count
                // became a lie within a week, and skipping the schedule when
                // nothing was due that instant meant no reminder at all. A
                // repeating, count-free message stays truthful.
                if (settings.vacationStartedAtMs != 0L) return@dispatch_async
                schedule(
                    settings,
                    IosReminderMessage(
                        title = "A few minutes with Bihua",
                        body = "Write a character or two; the schedule will take care of the rest.",
                    ),
                )
            }
        }
    }

    fun refreshPermission() {
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val next = when (settings?.authorizationStatus) {
                UNAuthorizationStatusAuthorized -> IosReminderPermission.AUTHORIZED
                UNAuthorizationStatusDenied -> IosReminderPermission.DENIED
                UNAuthorizationStatusNotDetermined -> IosReminderPermission.NOT_DETERMINED
                UNAuthorizationStatusProvisional -> IosReminderPermission.PROVISIONAL
                else -> IosReminderPermission.UNKNOWN
            }
            dispatch_async(dispatch_get_main_queue()) {
                permission = next
            }
        }
    }

    /**
     * Schedules a notification five seconds out so the learner can prove the
     * permission and delivery path without waiting for the daily time.
     */
    fun sendTest(onResult: (String) -> Unit) {
        center.requestAuthorizationWithOptions(
            options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or
                UNAuthorizationOptionBadge,
        ) { granted, _ ->
            dispatch_async(dispatch_get_main_queue()) {
                refreshPermission()
                if (!granted) {
                    onResult("Notifications are off for Bihua. Turn them on in the system Settings app.")
                    return@dispatch_async
                }
                val content = UNMutableNotificationContent()
                content.setTitle("Bihua")
                content.setBody("Your reminders are working. This is a test notification.")
                content.setSound(UNNotificationSound.defaultSound)
                val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                    timeInterval = 5.0,
                    repeats = false,
                )
                val request = UNNotificationRequest.requestWithIdentifier(
                    identifier = TEST_ID,
                    content = content,
                    trigger = trigger,
                )
                center.addNotificationRequest(request) { error ->
                    dispatch_async(dispatch_get_main_queue()) {
                        onResult(
                            if (error == null) {
                                "Test notification scheduled in 5 seconds."
                            } else {
                                "Could not schedule the test notification."
                            },
                        )
                    }
                }
            }
        }
    }

    private fun schedule(settings: AppSettings, message: IosReminderMessage) {
        settings.reminderDays.sorted().forEach { day ->
            val components = NSDateComponents().apply {
                weekday = isoToFoundationWeekday(day).toLong()
                hour = settings.reminderHour.toLong()
                minute = settings.reminderMinute.toLong()
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                dateComponents = components,
                repeats = true,
            )
            val content = UNMutableNotificationContent()
            content.setTitle(message.title)
            content.setBody(message.body)
            content.setSound(UNNotificationSound.defaultSound)
            val request = UNNotificationRequest.requestWithIdentifier(
                identifier = "$PREFIX$day",
                content = content,
                trigger = trigger,
            )
            center.addNotificationRequest(request) { _ -> }
        }
    }

    fun cancelAll() {
        generation += 1
        val ids = (1..7).map { "$PREFIX$it" } + TEST_ID
        center.removePendingNotificationRequestsWithIdentifiers(ids)
        center.removeDeliveredNotificationsWithIdentifiers(ids)
    }
}
