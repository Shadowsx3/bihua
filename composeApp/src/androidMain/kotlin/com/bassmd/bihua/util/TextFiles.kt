package com.bassmd.bihua.util

import java.io.Reader

/** Keeps text/file importers from allocating a multi-hundred-MB string. */
internal const val MAX_IMPORT_CHARS = 4_000_000

internal fun Reader.readTextLimited(maxChars: Int = MAX_IMPORT_CHARS): String {
    val out = StringBuilder()
    val buffer = CharArray(8_192)
    var total = 0
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        require(total <= maxChars) { "This file is too large to import." }
        out.append(buffer, 0, read)
    }
    return out.toString()
}
