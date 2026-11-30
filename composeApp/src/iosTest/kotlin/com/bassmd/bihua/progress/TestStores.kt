package com.bassmd.bihua.progress

import com.bassmd.bihua.platform.AppFiles

/**
 * The app loads progress off the main thread and shows a spinner until
 * `ready`. Native tests read the store on the next line, so they load
 * synchronously instead.
 */
internal fun testProgressStore(files: AppFiles): IosProgressStore =
    IosProgressStore(files, loadInBackground = false)

internal fun testProgressStore(): IosProgressStore =
    IosProgressStore(loadInBackground = false)
