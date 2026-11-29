package com.bassmd.bihua.progress

import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.fsrs.FsrsMemory
import com.bassmd.bihua.learn.LearnSessionState
import kotlinx.serialization.Serializable

/**
 * The JSON document iOS stores in Application Support and embeds in its backup.
 *
 * It lives in `commonMain` so Android can validate and import an iOS backup
 * with exactly the same schema instead of maintaining a second reader.
 */
@Serializable
data class IosReviewEvent(
    val atMs: Long,
    val grade: Int,
    val task: String = "WRITE",
    val intervalDays: Float = 0f,
    /** Time spent on the recall, used by practice-time and writing pace. */
    val elapsedMs: Long = 0L,
    /** Strokes written during a WRITE review; zero for spoken or meaning reviews. */
    val strokes: Int = 0,
    /**
     * XP this review paid when it was graded. Rows written before this field
     * existed are null and are replayed from the rules instead.
     */
    val xp: Int? = null,
    /**
     * The course this review belongs to. Older documents leave it blank; the
     * store fills it from the card and the card id when it loads them.
     */
    val mode: String = "",
)

@Serializable
data class IosCardState(
    val id: String,
    /** Course that owns this card, so the progress views never blend scripts. */
    val mode: String = "",
    val status: StudyStatus = StudyStatus.NEW,
    val reps: Int = 0,
    val lapses: Int = 0,
    val sLong: Float = 0f,
    val sShort: Float = 0f,
    val difficulty: Float = 0f,
    /** SBD state is kept beside FSRS, so switching models never resets progress. */
    val sbdActive: Boolean = false,
    val sbdLogS: Float = 0f,
    val sbdGradeIndex: Float = 0f,
    val sbdN: Float = 0f,
    val dueAtMs: Long = 0L,
    val lastAtMs: Long = 0L,
    val firstAtMs: Long = 0L,
    val knownProgress: Int = 0,
    val note: String = "",
    /**
     * A cleared manual memory level keeps the review history (and the XP it
     * paid) but removes the placement, like Android deleting the card row
     * while its review_log rows stay. The character is a new lesson again.
     */
    val cleared: Boolean = false,
    val history: List<IosReviewEvent> = emptyList(),
) {
    fun fsrsMemory(): FsrsMemory = FsrsMemory(sLong, sShort, difficulty)

    fun sbdMemory(): com.bassmd.bihua.fsrs.SbdMemory? =
        if (sbdActive) {
            com.bassmd.bihua.fsrs.SbdMemory(sbdLogS, sbdGradeIndex, sbdN)
        } else {
            null
        }
}

@Serializable
internal data class IosProgressFile(
    val version: Int = CURRENT_VERSION,
    val cards: Map<String, IosCardState> = emptyMap(),
    val questMet: Map<String, List<String>> = emptyMap(),
    val questChapter: Map<String, Int> = emptyMap(),
    val mnemonics: Map<String, MnemonicEntry> = emptyMap(),
    val palace: Map<String, List<PalacePeg>> = emptyMap(),
    val reasons: Map<String, String> = emptyMap(),
    /** Notes survive a progress reset even though the card row does not. */
    val notes: Map<String, String> = emptyMap(),
    /** The single paused lesson written by older builds. Read, never written. */
    val session: LearnSessionState? = null,
    /** One paused lesson per course, so switching scripts keeps both. */
    val sessions: Map<String, LearnSessionState> = emptyMap(),
    /** Free word practice is not a card, so it lives beside the schedule. */
    val wordPractice: Map<String, IosWordPractice> = emptyMap(),
    /**
     * Recognition pairs: the character the learner was writing (seen) and the
     * one the recognizer read (wrote). Newer documents use this table; older
     * ones have no field and keep their Again history as a legacy fallback.
     */
    val confusions: Map<String, IosConfusion> = emptyMap(),
) {
    companion object {
        const val CURRENT_VERSION = 3
    }
}

/** One seen/wrote recognition pair, stored like Android's `confusion` row. */
@Serializable
internal data class IosConfusion(
    val seenId: String = "",
    val wroteId: String = "",
    val count: Int = 1,
    val lastAtMs: Long = 0L,
)

/** One practised dictionary word, newest write wins per word and script. */
@Serializable
internal data class IosWordPractice(
    val mode: String = "",
    val word: String = "",
    val reading: String = "",
    val meaning: String = "",
    val practicedAtMs: Long = 0L,
    val completions: Int = 1,
    val mature: Boolean = false,
)
