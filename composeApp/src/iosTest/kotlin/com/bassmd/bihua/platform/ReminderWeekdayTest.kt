package com.bassmd.bihua.platform

import kotlin.test.Test
import kotlin.test.assertEquals

class ReminderWeekdayTest {
    @Test
    fun isoDaysMapToFoundationWeekdays() {
        // The app stores Monday=1 … Sunday=7; NSDateComponents uses Sunday=1.
        assertEquals(2, isoToFoundationWeekday(1)) // Monday
        assertEquals(3, isoToFoundationWeekday(2)) // Tuesday
        assertEquals(4, isoToFoundationWeekday(3)) // Wednesday
        assertEquals(5, isoToFoundationWeekday(4)) // Thursday
        assertEquals(6, isoToFoundationWeekday(5)) // Friday
        assertEquals(7, isoToFoundationWeekday(6)) // Saturday
        assertEquals(1, isoToFoundationWeekday(7)) // Sunday
    }
}
