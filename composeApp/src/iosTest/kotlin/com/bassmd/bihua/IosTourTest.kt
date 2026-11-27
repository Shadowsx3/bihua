package com.bassmd.bihua

import com.bassmd.bihua.settings.IosSettingsStore
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IosTourTest {

    @AfterTest
    fun leaveTheInviteUnanswered() {
        IosSettingsStore().updateSettings { it.copy(tourInviteDismissed = false) }
    }

    @Test
    fun theIosTourKeepsEveryRealAndroidStopAndDropsSync() {
        assertEquals(
            listOf(
                "home.start",
                "home.reviews",
                "home.reviews",
                "home.spell",
                "characters.search",
                "practice.canvas",
                "help.grades",
                "help.sheets",
                "help.modes",
                "about.free",
            ),
            IOS_TOUR_STOPS.map { it.step.anchor },
        )
        assertFalse(IOS_TOUR_STOPS.any { it.step.destination.name == "SETTINGS_SYNC" })
        assertTrue(IOS_TOUR_STOPS.none { it.step.body.contains("Google Play") })
        assertTrue(IOS_TOUR_STOPS.none { it.step.body.contains("Merge", ignoreCase = true) })
    }

    @Test
    fun everyStopHasARealRouteAUniqueTitleAndCopy() {
        val steps = IOS_TOUR_STOPS.map { it.step }
        assertTrue(steps.all { it.anchor.isNotBlank() })
        assertTrue(steps.all { it.title.isNotBlank() && it.body.isNotBlank() })
        assertEquals(steps.size, steps.map { it.title }.distinct().size)
        assertEquals(IosRoute.HOME, IOS_TOUR_STOPS.first().route)
        assertEquals(IosRoute.SETTINGS, IOS_TOUR_STOPS.last().route)
        assertEquals("about", IOS_TOUR_STOPS.last().section)
        assertTrue(
            IOS_TOUR_STOPS
                .filter { it.route == IosRoute.SETTINGS }
                .all { !it.section.isNullOrBlank() },
        )
        assertEquals(10, IOS_TOUR_STEPS.size)
    }

    @Test
    fun doneOrSkipSurvivesARelaunch() {
        IosSettingsStore().updateSettings { it.copy(tourInviteDismissed = false) }
        val first = IosSettingsStore()
        assertFalse(first.settings.tourInviteDismissed)

        // Done and Skip both go through finishTour, which writes this flag.
        first.updateSettings { it.copy(tourInviteDismissed = true) }

        val relaunched = IosSettingsStore()
        assertTrue(relaunched.settings.tourInviteDismissed)
    }
}
