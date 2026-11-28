package com.bassmd.bihua.worksheet

import kotlinx.serialization.Serializable

/**
 * The print model both platforms share. Android draws it with
 * `android.graphics.pdf`; iOS hands the same JSON to the native PDF renderer.
 * Keeping the fields in commonMain means a sheet means the same thing on both
 * platforms, including its template, grid, paper size, and practice counts.
 */
enum class WorksheetTemplate(val label: String) {
    TRACE("Trace + write"),
    TRACE_TWICE("Trace twice"),
    COPY("Model + copy"),
    MEMORY("Write from memory"),
    ALTERNATE("Alternate"),
    TRACE_ALL("Trace only"),
}

enum class WorksheetGrid(val label: String) {
    MI_ZI("Mi zi ge"),
    TIAN_ZI("Tian zi ge"),
    BLANK("Plain boxes"),
}

enum class WorksheetPage(val label: String, val width: Int, val height: Int) {
    A4("A4", 595, 842),
    LETTER("Letter", 612, 792),
}

@Serializable
data class WorksheetPoint(val x: Float, val y: Float)

@Serializable
data class WorksheetStroke(
    val points: List<WorksheetPoint> = emptyList(),
    val pathData: String? = null,
)

@Serializable
data class WorksheetCharacter(
    val character: String,
    val reading: String,
    val meaning: String,
    val strokes: List<WorksheetStroke> = emptyList(),
    val levelLabel: String = "",
)

@Serializable
data class WorksheetOptions(
    val title: String,
    val subtitle: String,
    val characters: List<WorksheetCharacter>,
    val template: WorksheetTemplate = WorksheetTemplate.TRACE,
    val grid: WorksheetGrid = WorksheetGrid.MI_ZI,
    val page: WorksheetPage = WorksheetPage.A4,
    val cellsPerCharacter: Int = 6,
    val charactersPerPage: Int = 6,
    val showReading: Boolean = true,
    val showMeaning: Boolean = true,
    val showStrokeCount: Boolean = false,
    val showLevel: Boolean = false,
    val showNumbers: Boolean = true,
    val includeCover: Boolean = true,
    val studentName: String = "",
)
