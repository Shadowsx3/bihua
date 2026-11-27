package com.bassmd.bihua.settings

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * The Play listing opened by "Rate Bihua". The market scheme goes straight to
 * the installed store app; the https listing is the browser-safe fallback.
 */
object RateLinks {
    fun marketListing(packageId: String): Uri =
        Uri.parse("market://details?id=$packageId")

    fun playListing(packageId: String): Uri =
        Uri.parse("https://play.google.com/store/apps/details?id=$packageId")

    /** Store app first, then the public listing when no store answered. */
    fun candidates(packageId: String): List<Uri> =
        listOf(marketListing(packageId), playListing(packageId))

    /** Returns true when either the store or the browser accepted the intent. */
    fun open(context: Context, packageId: String): Boolean =
        open(packageId) { uri ->
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, uri)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }.isSuccess
        }

    internal fun open(packageId: String, launch: (Uri) -> Boolean): Boolean =
        candidates(packageId).any(launch)
}
