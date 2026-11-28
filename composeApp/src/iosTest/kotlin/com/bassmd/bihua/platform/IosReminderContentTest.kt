package com.bassmd.bihua.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IosReminderContentTest {
    @Test
    fun dueReviewsChooseTheSameCopyAsAndroid() {
        assertEquals(
            IosReminderMessage(
                title = "One character is waiting",
                body = "A minute of writing keeps it fresh.",
            ),
            IosReminderCopy.message(due = 1, hasNew = false, vacation = false),
        )
        assertEquals(
            IosReminderMessage(
                title = "3 characters are waiting",
                body = "A few minutes now keeps them fresh.",
            ),
            IosReminderCopy.message(due = 3, hasNew = true, vacation = false),
        )
    }

    @Test
    fun newLessonsReplaceAnEmptyDueQueue() {
        assertEquals(
            IosReminderMessage(
                title = "A new character is ready",
                body = "Meet one new character and write it from memory.",
            ),
            IosReminderCopy.message(due = 0, hasNew = true, vacation = false),
        )
    }

    @Test
    fun nothingDueOrNewAndVacationAreSilent() {
        assertNull(IosReminderCopy.message(due = 0, hasNew = false, vacation = false))
        assertNull(IosReminderCopy.message(due = 4, hasNew = true, vacation = true))
    }
}
