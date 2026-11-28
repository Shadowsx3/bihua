package com.bassmd.bihua.support

/** The three kinds of report the iOS composer offers, matching Android. */
enum class ReportKind(val label: String, val subject: String) {
    PROBLEM("Something broke", "Bug"),
    IDEA("An idea", "Idea"),
    CONTENT("Content looks wrong", "Content"),
}

/**
 * The facts the report is allowed to say about this device. There are no
 * identifiers, no account, and no telemetry: only what the learner can read in
 * the preview.
 */
data class ReportFacts(
    val versionName: String,
    val versionCode: Long,
    val debug: Boolean,
    val platform: String,
    val device: String,
    val course: String,
    val locale: String,
    val whenIso: String,
)

/**
 * Everything the learner typed. The content fields are only sent for a content
 * report, so a teacher can name the exact script and character and state the
 * correction without writing a paragraph.
 */
data class ReportDraft(
    val kind: ReportKind = ReportKind.PROBLEM,
    val words: String = "",
    val script: String = "",
    val character: String = "",
    val correction: String = "",
    /** Android passes a saved crash file here; iOS has none and hides the row. */
    val crashText: String? = null,
)

/**
 * The exact text the learner copies or shares. Pure, so the composer preview,
 * the copy button, and the tests all produce the same string.
 */
object ReportWriter {
    const val MAX_WORDS = 8_000
    const val MAX_TOTAL = 48_000
    private const val WORDS_MARKER = "[trimmed]"
    private const val TRACE_MARKER = "[trace truncated]"

    fun subject(draft: ReportDraft): String = "Bihua report: ${draft.kind.subject}"

    fun isSendable(draft: ReportDraft): Boolean =
        draft.words.isNotBlank() ||
            draft.character.isNotBlank() ||
            draft.correction.isNotBlank() ||
            !draft.crashText.isNullOrBlank()

    fun build(draft: ReportDraft, facts: ReportFacts): String {
        val words = capWords(draft.words)
        val content = if (draft.kind == ReportKind.CONTENT) {
            buildString {
                appendLine()
                appendLine("Content details:")
                appendLine("Script: ${draft.script.ifBlank { facts.course }}")
                if (draft.character.isNotBlank()) {
                    appendLine("Character or word: ${draft.character.trim()}")
                }
                if (draft.correction.isNotBlank()) {
                    appendLine("Expected correction: ${draft.correction.trim()}")
                }
            }
        } else {
            ""
        }
        val head = buildString {
            appendLine("Bihua report")
            appendLine("Kind: ${draft.kind.label}")
            appendLine()
            appendLine("Bihua ${facts.versionName} (code ${facts.versionCode})")
            appendLine("Build: ${if (facts.debug) "debug" else "release"}")
            appendLine("Platform: ${facts.platform.trim()}")
            appendLine("Device: ${facts.device.trim()}")
            appendLine("Course: ${facts.course.ifBlank { "unknown" }}")
            appendLine("Locale: ${facts.locale}")
            appendLine("When: ${facts.whenIso}")
            appendLine()
            appendLine("Your words:")
            appendLine(words.ifBlank { "(none)" })
        }.trimEnd()
        val body = buildString {
            append(head)
            append(content.trimEnd())
            val crash = draft.crashText?.takeIf { it.isNotBlank() }
            if (crash != null) {
                appendLine()
                appendLine()
                appendLine("Crash log:")
                append(capCrash(crash, MAX_TOTAL - length - "Crash log:\n".length))
            }
            appendLine()
        }.trimEnd() + "\n"
        return if (body.length <= MAX_TOTAL) body else body.take(MAX_TOTAL).trimEnd() + "\n"
    }

    private fun capWords(words: String): String {
        val clean = words.trim()
        if (clean.length <= MAX_WORDS) return clean
        return clean.take(MAX_WORDS).trimEnd() + "\n$WORDS_MARKER"
    }

    private fun capCrash(trace: String, room: Int): String {
        if (room <= 0) return TRACE_MARKER
        if (trace.length <= room) return trace
        val cut = trace.lastIndexOf('\n', room).let { if (it > 0) it else room }
        return trace.take(cut.coerceAtMost(trace.length)).trimEnd() + "\n$TRACE_MARKER"
    }
}
