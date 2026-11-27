@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSBundle
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfFile

/**
 * Reads the licence and notice texts that the iOS target's post-build step
 * copies into `Bihua.app/Licenses/`. Returning null lets the shared screen say
 * that a build does not carry a particular file instead of showing an empty
 * page.
 */
suspend fun readLicenceText(name: String): String? = withContext(Dispatchers.Default) {
    val path = bundlePath(name) ?: return@withContext null
    NSString.stringWithContentsOfFile(
        path = path,
        encoding = NSUTF8StringEncoding,
        error = null,
    )
}

private fun bundlePath(name: String): String? {
    val dot = name.lastIndexOf('.')
    if (dot <= 0 || dot == name.lastIndex) {
        return NSBundle.mainBundle.pathForResource(name, ofType = null, inDirectory = "Licenses")
    }
    return NSBundle.mainBundle.pathForResource(
        name = name.substring(0, dot),
        ofType = name.substring(dot + 1),
        inDirectory = "Licenses",
    )
}
