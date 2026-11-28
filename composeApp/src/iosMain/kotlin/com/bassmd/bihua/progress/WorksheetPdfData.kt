package com.bassmd.bihua.progress

import com.bassmd.bihua.worksheet.WorksheetOptions
import kotlinx.serialization.Serializable

/**
 * One worksheet render request. The native renderer reads the action so the
 * same rendered PDF can go to the Files picker or the share sheet without
 * duplicating the layout.
 */
@Serializable
data class WorksheetPdfRequest(
    val action: String,
    val options: WorksheetOptions,
)

const val WORKSHEET_ACTION_SHARE = "share"
const val WORKSHEET_ACTION_SAVE = "save"
