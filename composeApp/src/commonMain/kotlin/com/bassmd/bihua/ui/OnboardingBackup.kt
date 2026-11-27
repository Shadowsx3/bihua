package com.bassmd.bihua.ui

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.BrushConfig
import com.bassmd.bihua.settings.MemoryModel
import com.bassmd.bihua.settings.RecallCue

/**
 * The choices made on the first-run pages. The last page opens the real Data
 * section, so it applies the same values as the finish action before leaving
 * setup. That keeps the course and brush the learner just picked.
 */
data class OnboardingBackup(
    val studyMode: StudyMode,
    val dailyNewGoal: Int,
    val brush: BrushConfig,
    val shareIdenticalGlyphs: Boolean,
    val recallCue: RecallCue,
    val pronunciationPractice: Boolean,
    val memoryModel: MemoryModel = MemoryModel.FSRS7,
    val desiredRetention: Float = 0.90f,
    val allowFingerDrawing: Boolean = true,
) {
    /** Applies these choices without changing anything the first run does not set. */
    fun applyTo(settings: AppSettings, onboarded: Boolean): AppSettings =
        settings.withToolBrush(brush.tool, brush).copy(
            studyMode = studyMode,
            dailyNewGoal = dailyNewGoal,
            shareIdenticalGlyphs = shareIdenticalGlyphs,
            recallCue = recallCue,
            pronunciationPractice = pronunciationPractice,
            memoryModel = memoryModel,
            desiredRetention = desiredRetention,
            allowFingerDrawing = allowFingerDrawing,
            fingerDrawingMigrated = true,
            onboarded = onboarded,
        )
}
