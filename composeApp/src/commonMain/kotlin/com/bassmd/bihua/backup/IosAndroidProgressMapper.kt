@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.backup

import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.progress.IosCardState
import com.bassmd.bihua.progress.IosConfusion
import com.bassmd.bihua.progress.IosProgressFile
import com.bassmd.bihua.progress.IosReviewEvent
import com.bassmd.bihua.progress.IosWordPractice
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg
import kotlin.time.Clock
import kotlinx.serialization.json.Json

/**
 * Turns the Android `progress.db` tables into the JSON document iOS stores.
 * Each Android glyph card can have reviews for more than one script, so the
 * card state is copied to every character that actually reviewed it and the
 * history is kept per character.
 */
internal object IosAndroidProgressMapper {
    private fun modeOf(characterId: String): String =
        characterId.substringBefore(':').takeIf {
            it in setOf("SIMPLIFIED", "TRADITIONAL", "JAPANESE", "KOREAN")
        }.orEmpty()


    private val json = Json { encodeDefaults = true }

    fun exportJson(
        snapshot: AndroidProgressSnapshot,
        nowMs: Long = Clock.System.now().toEpochMilliseconds(),
    ): String = json.encodeToString(
        IosProgressFile.serializer(),
        toProgressFile(snapshot, nowMs),
    )

    fun toProgressFile(
        snapshot: AndroidProgressSnapshot,
        nowMs: Long = Clock.System.now().toEpochMilliseconds(),
    ): IosProgressFile {
        val notes = snapshot.notes
            .groupBy { it.characterId }
            .mapValues { (_, rows) -> rows.maxByOrNull { it.updatedAtMs }?.text.orEmpty() }
        val reviews = snapshot.reviews.filterNot { it.reverted }
        val reviewsByCharacter = reviews.groupBy { it.characterId }
        val reviewsByCard = reviews.groupBy { it.cardId }
        val cardsByCharacter = linkedMapOf<String, MutableList<AndroidCardRow>>()
        snapshot.cards.forEach { card ->
            if (card.characterId.isBlank()) return@forEach
            cardsByCharacter.getOrPut(card.characterId) { mutableListOf() } += card
            // A shared glyph card also belongs to the characters reviewed with it.
            reviewsByCard[card.id].orEmpty()
                .map { it.characterId }
                .filter { it.isNotBlank() && it != card.characterId }
                .distinct()
                .forEach { character ->
                    cardsByCharacter.getOrPut(character) { mutableListOf() } += card
                }
        }
        val cards = linkedMapOf<String, IosCardState>()
        cardsByCharacter.forEach { (characterId, rows) ->
            val state = rows.maxByOrNull { it.lastReviewAtMs } ?: return@forEach
            // A shared-glyph card keeps the owner's mode, but a review can
            // name another script's character. The copy and its history belong
            // to the script in the character id, not the owner.
            val mode = modeOf(characterId).ifBlank { state.mode }
            val cardIds = rows.map { it.id }.toSet()
            val history = reviewsByCharacter[characterId].orEmpty()
                .filter { it.cardId in cardIds }
                .sortedWith(compareBy<AndroidReviewRow> { it.reviewedAtMs }.thenBy { it.id })
                .map { review ->
                    IosReviewEvent(
                        atMs = review.reviewedAtMs,
                        grade = review.grade.coerceIn(1, 4),
                        task = review.task,
                        intervalDays = review.intervalDays.toFloat(),
                        elapsedMs = review.elapsedMs,
                        strokes = review.strokes,
                        mode = mode,
                    )
                }
            val lastAt = state.lastReviewAtMs.takeIf { it > 0 }
                ?: history.lastOrNull()?.atMs
                ?: 0L
            val firstAt = state.introducedAtMs.takeIf { it > 0 }
                ?: history.firstOrNull()?.atMs
                ?: 0L
            cards[characterId] = IosCardState(
                id = characterId,
                mode = mode,
                status = status(state, nowMs),
                reps = state.reps,
                lapses = state.lapses,
                sLong = state.sLong.toFloat(),
                sShort = state.sShort.toFloat(),
                difficulty = state.difficulty.toFloat(),
                sbdActive = state.sbdLogS != null,
                sbdLogS = (state.sbdLogS ?: 0.0).toFloat(),
                sbdGradeIndex = (state.sbdGrade ?: 0.0).toFloat(),
                sbdN = (state.sbdN ?: 0.0).toFloat(),
                dueAtMs = state.dueAtMs,
                lastAtMs = lastAt,
                firstAtMs = firstAt,
                knownProgress = state.knownDots,
                note = notes[characterId].orEmpty(),
                history = history,
            )
        }

        // Android keeps review_log rows after a manual level is cleared (the
        // card row is deleted). Those orphan reviews still have history and
        // XP; keep them as a cleared card so the migration does not drop them.
        reviewsByCharacter.forEach { (characterId, rows) ->
            if (characterId in cards || rows.isEmpty()) return@forEach
            val mode = modeOf(characterId)
            if (mode.isBlank()) return@forEach
            val history = rows
                .sortedWith(compareBy<AndroidReviewRow> { it.reviewedAtMs }.thenBy { it.id })
                .map { review ->
                    IosReviewEvent(
                        atMs = review.reviewedAtMs,
                        grade = review.grade.coerceIn(1, 4),
                        task = review.task,
                        intervalDays = review.intervalDays.toFloat(),
                        elapsedMs = review.elapsedMs,
                        strokes = review.strokes,
                        mode = mode,
                    )
                }
            cards[characterId] = IosCardState(
                id = characterId,
                mode = mode,
                status = StudyStatus.NEW,
                dueAtMs = 0L,
                lastAtMs = history.lastOrNull()?.atMs ?: 0L,
                firstAtMs = 0L,
                note = notes[characterId].orEmpty(),
                cleared = true,
                history = history,
            )
        }

        val reasons = reviews
            .filter { it.reason.isNotBlank() }
            .groupBy { it.characterId }
            .mapValues { (_, rows) -> rows.maxByOrNull { it.reviewedAtMs }?.reason.orEmpty() }
            .filterValues { it.isNotBlank() }

        val mnemonics = linkedMapOf<String, MnemonicEntry>()
        snapshot.mnemonics.forEach { row ->
            val entry = MnemonicEntry(
                mode = row.mode,
                character = row.character,
                part1 = row.part1,
                part2 = row.part2,
                part3 = row.part3,
                person = row.person,
                place = row.place,
                action = row.action,
                story = row.story,
                strength = row.strength,
                updatedAtMs = row.updatedAtMs,
            )
            mnemonics["${row.mode}:${row.character}"] = entry
        }

        val palace = linkedMapOf<String, MutableList<PalacePeg>>()
        snapshot.palace.forEach { row ->
            val peg = PalacePeg(
                mode = row.mode,
                kind = row.kind,
                label = row.label,
                note = row.note,
                updatedAtMs = row.updatedAtMs,
            )
            val pegs = palace.getOrPut(row.mode) { mutableListOf() }
            val existing = pegs.indexOfFirst { it.kind == peg.kind && it.label == peg.label }
            if (existing < 0) {
                pegs += peg
            } else if (pegs[existing].updatedAtMs <= peg.updatedAtMs) {
                pegs[existing] = peg
            }
        }

        val questMet = linkedMapOf<String, MutableList<String>>()
        snapshot.questMet
            .sortedBy { it.metAtMs }
            .forEach { row ->
                val characters = questMet.getOrPut(row.mode) { mutableListOf() }
                if (row.character !in characters) characters += row.character
            }

        val wordPractice = linkedMapOf<String, IosWordPractice>()
        snapshot.wordPractice.forEach { row ->
            val key = "${row.mode}\u0000${row.word}"
            val candidate = IosWordPractice(
                mode = row.mode,
                word = row.word,
                reading = row.reading,
                meaning = row.meaning,
                practicedAtMs = row.practicedAtMs,
                completions = row.completions.coerceAtLeast(1),
                mature = row.mature,
            )
            val current = wordPractice[key]
            if (current == null || current.practicedAtMs <= candidate.practicedAtMs) {
                wordPractice[key] = candidate
            }
        }

        val confusions = linkedMapOf<String, IosConfusion>()
        snapshot.confusions.forEach { row ->
            if (row.seenId.isBlank() || row.wroteId.isBlank()) return@forEach
            confusions["${row.seenId}\u0000${row.wroteId}"] = IosConfusion(
                seenId = row.seenId,
                wroteId = row.wroteId,
                count = row.count.coerceAtLeast(1),
                lastAtMs = row.lastAtMs,
            )
        }

        return IosProgressFile(
            cards = cards,
            questMet = questMet,
            questChapter = snapshot.questRoad.associate { it.mode to it.chapter.coerceAtLeast(1) },
            mnemonics = mnemonics,
            palace = palace,
            reasons = reasons,
            notes = notes,
            session = null,
            wordPractice = wordPractice,
            confusions = confusions,
        )
    }

    private fun status(card: AndroidCardRow, nowMs: Long): StudyStatus = when {
        card.knownDots >= 2 -> StudyStatus.KNOWN
        card.lapses >= 5 -> StudyStatus.LEECH
        card.dueAtMs <= nowMs -> StudyStatus.REVIEW
        else -> StudyStatus.LEARNING
    }
}
