package com.bassmd.bihua.platform

/** The notification text for one reminder, matching Android's worker copy. */
internal data class IosReminderMessage(val title: String, val body: String)

/**
 * Chooses reminder content from the same due/new state Home uses. Android skips
 * the notification when there is nothing to do, so iOS returns null here and
 * the scheduler simply leaves that slot empty.
 */
internal object IosReminderCopy {
    fun message(due: Int, hasNew: Boolean, vacation: Boolean): IosReminderMessage? {
        if (vacation) return null
        return when {
            due == 1 -> IosReminderMessage(
                title = "One character is waiting",
                body = "A minute of writing keeps it fresh.",
            )
            due > 1 -> IosReminderMessage(
                title = "$due characters are waiting",
                body = "A few minutes now keeps them fresh.",
            )
            hasNew -> IosReminderMessage(
                title = "A new character is ready",
                body = "Meet one new character and write it from memory.",
            )
            else -> null
        }
    }
}
