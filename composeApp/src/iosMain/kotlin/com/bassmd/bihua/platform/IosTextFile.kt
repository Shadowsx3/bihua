@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.platform

import com.bassmd.bihua.backup.IosBackupFiles
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber

/** Reads an imported text/list file without allocating an unbounded string. */
internal fun readTextFileLimited(
    path: String,
    maxBytes: Int = 4_000_000,
): String? {
    val attributes = NSFileManager.defaultManager
        .attributesOfItemAtPath(path, error = null)
    val size = (attributes?.get(NSFileSize) as? NSNumber)?.longLongValue ?: return null
    if (size < 0L || size > maxBytes) return null
    return IosBackupFiles.readBytes(path)
        ?.takeIf { it.size <= maxBytes }
        ?.decodeToString()
}
