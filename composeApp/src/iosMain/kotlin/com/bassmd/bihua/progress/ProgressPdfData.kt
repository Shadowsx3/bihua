package com.bassmd.bihua.progress

import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.content.DayActivity
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.ui.formatDuration
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

/**
 * The Progress report hand-off to the native renderer. Every field is a real
 * value from the same course-scoped inputs the on-screen report uses; the
 * renderer never invents a row or a placeholder.
 */
@Serializable
data class ProgressPdfData(
    val title: String,
    val course: String,
    val profileName: String,
    val rangeLabel: String,
    val generatedOn: String,
    val summary: ProgressPdfSummary,
    val days: List<ProgressPdfDay>,
    val buckets: List<ProgressPdfBucket>,
    val cumulative: List<Int>,
    val levels: List<ProgressPdfLevel>,
    val memory: List<ProgressPdfMemory>,
    val tasks: List<ProgressPdfTask>,
    val mistakes: List<ProgressPdfCharacter>,
    val confusions: List<ProgressPdfCharacter>,
    val characters: List<ProgressPdfCharacter>,
    val studyLog: List<ProgressPdfDay>,
    val empty: Boolean,
)

@Serializable
data class ProgressPdfSummary(
    val reviews: Int,
    val newCharacters: Int,
    val studyDays: Int,
    val studyDaysTotal: Int,
    val practiceTimeLabel: String,
    val totalCharacters: Int,
    val introducedEnd: Int,
    val introducedStart: Int,
    val coverageStart: Float,
    val coverageEnd: Float,
    val known: Int,
    val active: Int,
    val touched: Int,
    val passRate: Float,
    val gradeTotal: Int,
    val again: Int,
    val hard: Int,
    val good: Int,
    val easy: Int,
    val averageInterval: Float,
    val streakDays: Int,
    val paceLabel: String,
    val paceTrend: Int?,
    val strongestDay: String?,
)

@Serializable
data class ProgressPdfDay(
    val date: String,
    val dateLabel: String,
    val reviewed: Int,
    val learned: Int,
)

@Serializable
data class ProgressPdfBucket(
    val label: String,
    val reviews: Int,
    val learned: Int,
    val studyDays: Int,
)

@Serializable
data class ProgressPdfLevel(
    val label: String,
    val total: Int,
    val known: Int,
    val coverage: Float,
)

@Serializable
data class ProgressPdfMemory(
    val label: String,
    val count: Int,
    val recall: Float?,
)

@Serializable
data class ProgressPdfTask(
    val label: String,
    val reviews: Int,
    val passRate: Float,
    val averageGrade: Float,
)

@Serializable
data class ProgressPdfCharacter(
    val character: String,
    val reading: String,
    val meaning: String,
    val status: String,
    val statusLabel: String,
)

/** Builds the renderer payload from the Progress screen's own inputs. */
fun progressPdfData(
    window: ProgressWindow,
    modeLabel: String,
    profileName: String,
    generatedOn: LocalDate,
    characters: List<CharacterEntry>,
    days: List<DayActivity>,
    history: List<DayActivity>,
    gradeMix: GradeMix,
    averageInterval: Float,
    practiceTimeMs: Long,
    streakDays: Int,
    writingPace: WritingPace?,
    previousWritingPace: WritingPace?,
    taskStats: Map<String, TaskStat>,
    memoryBuckets: List<MemoryBucket>,
    touched: List<CharacterEntry>,
    mistakes: List<CharacterEntry>,
    confusions: List<CharacterEntry>,
    recentlyLearned: List<CharacterEntry>,
): ProgressPdfData {
    val total = characters.size.coerceAtLeast(1)
    val introducedEnd = introducedEnd(history, characters)
    val introducedStart = introducedStart(history, introducedEnd)
    val introducedInRange = (introducedEnd - introducedStart).coerceAtLeast(0)
    val studyDays = days.count { it.reviewed > 0 || it.learned > 0 }
    val known = characters.count { it.status == StudyStatus.KNOWN }
    val active = characters.count {
        it.status == StudyStatus.REVIEW || it.status == StudyStatus.LEARNING
    }
    val strongest = days.maxByOrNull { it.reviewed + it.learned }
        ?.takeIf { it.reviewed + it.learned > 0 }
    val list = (touched.ifEmpty { recentlyLearned }).distinctBy { it.id }
    val groups = characters
        .groupBy { it.levelLabel.ifBlank { "Level ${it.level}" } to it.level }
        .entries
        .sortedBy { it.key.second }
        .take(12)
        .map { (key, group) ->
            ProgressPdfLevel(
                label = key.first,
                total = group.size,
                known = group.count { it.status != StudyStatus.NEW },
                coverage = if (group.isEmpty()) 0f else {
                    group.count { it.status != StudyStatus.NEW }.toFloat() / group.size
                },
            )
        }
    val taskRows = listOf(
        "WRITING" to "Writing",
        "PRONOUNCE" to "Pronunciation",
        "MEANING" to "Meaning",
    ).map { (key, label) ->
        val stat = taskStats[key]
        ProgressPdfTask(
            label = label,
            reviews = stat?.reviews ?: 0,
            passRate = stat?.passRate ?: 0f,
            averageGrade = stat?.averageGrade ?: 0f,
        )
    }
    val activeDays = days.filter { it.reviewed > 0 || it.learned > 0 }
    return ProgressPdfData(
        title = "Progress report",
        course = modeLabel,
        profileName = profileName.trim().ifBlank { "Bihua learner" },
        rangeLabel = window.label,
        generatedOn = generatedOn.toString(),
        summary = ProgressPdfSummary(
            reviews = days.sumOf { it.reviewed },
            newCharacters = introducedInRange,
            studyDays = studyDays,
            studyDaysTotal = days.size,
            practiceTimeLabel = if (practiceTimeMs > 0) formatDuration(practiceTimeMs) else "—",
            totalCharacters = characters.size,
            introducedEnd = introducedEnd,
            introducedStart = introducedStart,
            coverageStart = introducedStart.toFloat() / total,
            coverageEnd = introducedEnd.toFloat() / total,
            known = known,
            active = active,
            touched = touched.size,
            passRate = gradeMix.passRate,
            gradeTotal = gradeMix.total,
            again = gradeMix.again,
            hard = gradeMix.hard,
            good = gradeMix.good,
            easy = gradeMix.easy,
            averageInterval = averageInterval,
            streakDays = streakDays,
            paceLabel = formatPace(writingPace) ?: "—",
            paceTrend = paceTrendPercent(writingPace, previousWritingPace),
            strongestDay = strongest?.date?.let(::shortDate),
        ),
        days = days.map { it.toPdfDay() },
        buckets = activityBuckets(days, ::shortDate),
        cumulative = cumulativeValues(days, history, introducedStart),
        levels = groups,
        memory = memoryBuckets.map {
            ProgressPdfMemory(
                label = it.level.label,
                count = it.count,
                recall = it.averageRecall,
            )
        },
        tasks = taskRows,
        mistakes = mistakes.map { it.toPdfCharacter() },
        confusions = confusions.map { it.toPdfCharacter() },
        characters = list.take(20).map { it.toPdfCharacter() },
        studyLog = activeDays.takeLast(12).map { it.toPdfDay() },
        empty = days.none { it.reviewed > 0 || it.learned > 0 } && introducedEnd == 0,
    )
}

private fun CharacterEntry.toPdfCharacter() = ProgressPdfCharacter(
    character = character,
    reading = reading,
    meaning = meaning,
    status = status.name,
    statusLabel = status.label,
)

private fun DayActivity.toPdfDay() = ProgressPdfDay(
    date = date.toString(),
    dateLabel = shortDate(date),
    reviewed = reviewed,
    learned = learned,
)

private fun introducedEnd(history: List<DayActivity>, characters: List<CharacterEntry>): Int =
    history.lastOrNull()?.reviewed ?: characters.count { it.status != StudyStatus.NEW }

private fun introducedStart(history: List<DayActivity>, end: Int): Int {
    val first = history.firstOrNull() ?: return end
    return (first.reviewed - first.learned).coerceAtLeast(0)
}

private fun cumulativeValues(
    days: List<DayActivity>,
    history: List<DayActivity>,
    introducedStart: Int,
): List<Int> {
    if (history.isNotEmpty()) return history.map { it.reviewed }
    var running = introducedStart
    return days.map {
        running += it.learned
        running
    }
}

private data class Bucket(
    val label: String,
    val reviews: Int,
    val learned: Int,
    val studyDays: Int,
)

/** Same bucketing rule as Android: daily up to 45 days, weekly to 160, then monthly. */
private fun activityBuckets(
    days: List<DayActivity>,
    label: (LocalDate) -> String,
): List<ProgressPdfBucket> {
    if (days.isEmpty()) return emptyList()
    val byWeek = days.size > 45
    val byMonth = days.size > 160
    val grouped = LinkedHashMap<String, MutableList<DayActivity>>()
    days.forEach { day ->
        val key = when {
            byMonth -> "${day.date.year}-${day.date.monthNumber.toString().padStart(2, '0')}"
            byWeek -> day.date.minus(day.date.dayOfWeek.ordinal, DateTimeUnit.DAY).toString()
            else -> day.date.toString()
        }
        grouped.getOrPut(key) { mutableListOf() }.add(day)
    }
    return grouped.entries.map { (_, group) ->
        val first = group.first().date
        Bucket(
            label = when {
                byMonth -> "${monthShort(first)} ${first.year.toString().takeLast(2)}"
                else -> label(first)
            },
            reviews = group.sumOf { it.reviewed },
            learned = group.sumOf { it.learned },
            studyDays = group.count { it.reviewed > 0 || it.learned > 0 },
        )
    }.map {
        ProgressPdfBucket(
            label = it.label,
            reviews = it.reviews,
            learned = it.learned,
            studyDays = it.studyDays,
        )
    }
}

private fun shortDate(date: LocalDate): String = "${monthShort(date)} ${date.day}"

private fun monthShort(date: LocalDate): String {
    val month = date.month.name
    return month.take(3).lowercase().replaceFirstChar { it.uppercase() }
}

private fun formatPace(pace: WritingPace?): String? {
    val ms = pace?.msPerStroke ?: return null
    if (ms < 1000f) return "${ms.toInt()} ms/stroke"
    val tenths = (ms / 100f).roundToInt()
    return "${tenths / 10}.${tenths % 10}s per stroke"
}

private fun paceTrendPercent(current: WritingPace?, previous: WritingPace?): Int? {
    val now = current?.msPerStroke ?: return null
    val before = previous?.msPerStroke ?: return null
    if (current.strokes < 100 || previous.strokes < 100) return null
    if (before <= 0f) return null
    return ((before - now) / before * 100f).roundToInt()
}
