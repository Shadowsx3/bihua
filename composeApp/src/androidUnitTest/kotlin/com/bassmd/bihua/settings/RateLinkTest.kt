package com.bassmd.bihua.settings

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RateLinkTest {
    private val packageId = "com.bassmd.bihua"

    @Test
    fun marketListingComesFirstWithHttpsAsTheFallback() {
        val candidates = RateLinks.candidates(packageId).map { it.toString() }
        assertEquals(
            listOf(
                "market://details?id=$packageId",
                "https://play.google.com/store/apps/details?id=$packageId",
            ),
            candidates,
        )
    }

    @Test
    fun openingRateTriesTheInstalledStoreFirst() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(RateLinks.open(context, packageId))

        val started = shadowOf(context as Application).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertEquals("market://details?id=$packageId", started.data.toString())
    }

    @Test
    fun aMissingStoreFallsBackToTheHttpsListing() {
        val attempted = mutableListOf<String>()
        val opened = RateLinks.open(packageId) { uri ->
            attempted += uri.toString()
            uri.scheme == "https"
        }

        assertTrue(opened)
        assertEquals(
            listOf(
                "market://details?id=$packageId",
                "https://play.google.com/store/apps/details?id=$packageId",
            ),
            attempted,
        )
    }
}
