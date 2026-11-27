@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.bassmd.bihua.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.DayActivity
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.progress.DueDay
import com.bassmd.bihua.progress.ForecastDay
import com.bassmd.bihua.progress.GradeMix
import com.bassmd.bihua.progress.MemoryBucket
import com.bassmd.bihua.progress.ProgressRange
import com.bassmd.bihua.progress.ProgressReportData
import com.bassmd.bihua.progress.ProgressReportPdf
import com.bassmd.bihua.progress.ProgressWindow
import com.bassmd.bihua.progress.TaskStat
import com.bassmd.bihua.progress.WritingPace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate

/**
 * Android host for the shared Progress body. The page itself is common; this
 * wrapper only owns the Android PDF save/share flow.
 */
@Composable
fun DashboardScreen(
    mode: StudyMode,
    characters: List<CharacterEntry>,
    activity: List<DayActivity>,
    rangeActivity: List<DayActivity> = activity,
    window: ProgressWindow,
    onRangeChange: (ProgressRange) -> Unit = {},
    onCustomRange: (LocalDate, LocalDate) -> Unit = { _, _ -> },
    streakDays: Int = 0,
    today: LocalDate,
    forecast: List<DueDay>,
    history: List<DayActivity> = emptyList(),
    mistakes: List<CharacterEntry> = emptyList(),
    recent: List<CharacterEntry> = emptyList(),
    confusions: List<CharacterEntry> = emptyList(),
    memoryBuckets: List<MemoryBucket> = emptyList(),
    gradeMix: GradeMix = GradeMix(0, 0, 0, 0),
    averageInterval: Float = 0f,
    practiceTimeMs: Long = 0,
    writingPace: WritingPace? = null,
    previousWritingPace: WritingPace? = null,
    taskStats: Map<String, TaskStat> = emptyMap(),
    profileName: String = "",
    reviewedInRange: List<CharacterEntry> = emptyList(),
    onOpenCharacter: (CharacterEntry) -> Unit,
    onReview: () -> Unit = {},
) {
    var reportBuilding by remember { mutableStateOf(false) }
    var showPdfExport by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val touched = remember(reviewedInRange, rangeActivity, characters) {
        if (reviewedInRange.isNotEmpty()) {
            reviewedInRange
        } else {
            val byId = characters.associateBy { it.id }
            rangeActivity.flatMap { it.characters }.distinct().mapNotNull { byId[it] }
        }
    }
    val reportData = remember(
        profileName, mode, window, today, characters, rangeActivity, history,
        gradeMix, averageInterval, practiceTimeMs, streakDays, writingPace,
        previousWritingPace, taskStats, memoryBuckets, touched, mistakes,
        confusions, recent, reviewedInRange,
    ) {
        ProgressReportData(
            profileName = profileName,
            modeLabel = mode.label,
            rangeLabel = window.label,
            generatedOn = today.toJavaLocalDate(),
            characters = characters,
            days = rangeActivity,
            history = history,
            gradeMix = gradeMix,
            averageInterval = averageInterval,
            practiceTimeMs = practiceTimeMs,
            streakDays = streakDays,
            writingPace = writingPace,
            previousWritingPace = previousWritingPace,
            taskStats = taskStats,
            memoryBuckets = memoryBuckets,
            touched = touched.ifEmpty { recent },
            mistakes = mistakes,
            confusions = confusions,
            recentlyLearned = recent,
        )
    }
    LaunchedEffect(
        com.bassmd.bihua.ai.QaFlags.reportProbe,
        window.label,
        today,
        rangeActivity,
        history,
        characters,
        gradeMix,
        practiceTimeMs,
        streakDays,
    ) {
        if (!com.bassmd.bihua.ai.QaFlags.reportProbe) return@LaunchedEffect
        val label = window.label.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-')
        val file = java.io.File(
            context.getExternalFilesDir(null),
            "bihua-progress-report-${label.ifBlank { "range" }}.pdf",
        )
        withContext(Dispatchers.IO) {
            runCatching {
                file.parentFile?.mkdirs()
                val temp = java.io.File(file.parentFile, "${file.name}.tmp")
                temp.outputStream().use { ProgressReportPdf.write(reportData, it) }
                if (!temp.renameTo(file)) {
                    temp.copyTo(file, overwrite = true)
                    temp.delete()
                }
            }.onFailure {
                android.util.Log.e("ProgressReport", "could not write ${file.name}", it)
            }
        }
        android.util.Log.d("ProgressReport", "wrote ${file.absolutePath} ${file.length()} bytes")
    }
    val reportFileName = remember(window, today) {
        val range = window.label
            .replace(Regex("[^A-Za-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "progress" }
        "bihua-progress-$range-${today}.pdf"
    }
    val createReport = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            reportBuilding = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            ProgressReportPdf.write(reportData, stream)
                        } ?: error("Could not open the report file.")
                    }.isSuccess
                }
                reportBuilding = false
                Toast.makeText(
                    context,
                    if (ok) "Progress report saved." else "Could not write the report.",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val shareReport: () -> Unit = {
        reportBuilding = true
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                com.bassmd.bihua.ui.components.cachePdf(
                    context,
                    reportFileName,
                ) { stream -> ProgressReportPdf.write(reportData, stream) }
            }
            reportBuilding = false
            if (file != null) {
                runCatching {
                    com.bassmd.bihua.ui.components.sharePdf(
                        context,
                        file,
                        "Share progress summary",
                    )
                }.onFailure {
                    Toast.makeText(context, "No app could share the PDF.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(
                    context,
                    "Could not prepare the report.",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    ProgressScreen(
        mode = mode,
        characters = characters,
        activity = activity,
        rangeActivity = rangeActivity,
        window = window,
        onRangeChange = onRangeChange,
        onCustomRange = onCustomRange,
        streakDays = streakDays,
        today = today,
        forecast = forecast.map { ForecastDay(it.date.toKotlinLocalDate(), it.due) },
        history = history,
        mistakes = mistakes,
        recent = recent,
        confusions = confusions,
        memoryBuckets = memoryBuckets,
        gradeMix = gradeMix,
        averageInterval = averageInterval,
        practiceTimeMs = practiceTimeMs,
        writingPace = writingPace,
        previousWritingPace = previousWritingPace,
        taskStats = taskStats,
        reviewedInRange = reviewedInRange,
        onOpenCharacter = onOpenCharacter,
        onReview = onReview,
        onExportPdf = { showPdfExport = true },
        exportBusy = reportBuilding,
    )
    if (showPdfExport) {
        com.bassmd.bihua.ui.components.PdfExportDialog(
            title = "Progress summary PDF",
            onDismiss = { showPdfExport = false },
            onSave = {
                showPdfExport = false
                createReport.launch(reportFileName)
            },
            onShare = {
                showPdfExport = false
                shareReport()
            },
        )
    }
}
