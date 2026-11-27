package com.bassmd.bihua.progress

import kotlinx.serialization.Serializable

@Serializable
data class WorksheetPdfData(
    val title: String,
    val subtitle: String,
    val characters: List<WorksheetPdfCharacter>,
)

@Serializable
data class WorksheetPdfCharacter(
    val character: String,
    val reading: String,
    val meaning: String,
)
