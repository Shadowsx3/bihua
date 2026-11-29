package com.bassmd.bihua.backup

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.content.StudyStatus
import com.bassmd.bihua.progress.IosCardState
import com.bassmd.bihua.progress.IosProgressFile
import com.bassmd.bihua.progress.IosReviewEvent
import com.bassmd.bihua.progress.XpCard
import com.bassmd.bihua.progress.XpLedger
import com.bassmd.bihua.progress.XpLedgerRow
import com.bassmd.bihua.progress.XpReview
import kotlinx.datetime.TimeZone

/**
 * The Android stores an iOS backup would replace, decoded into plain rows so
 * the whole file can be validated before the database transaction starts.
 */
internal data class IosImportPlan(
    val cards: List<AndroidCardRow>,
    val reviews: List<AndroidReviewRow>,
    val notes: List<AndroidNoteRow>,
    val mnemonics: List<AndroidMnemonicRow>,
    val palace: List<AndroidPalacePegRow>,
    val questMet: List<AndroidQuestMetRow>,
    val questRoad: List<AndroidQuestRoadRow>,
    val wordPractice: List<AndroidWordPracticeRow>,
    val confusions: List<AndroidConfusionRow>,
    val xpLog: List<XpLedgerRow>,
    val playerXp: Int,
    val unsupported: List<String>,
) {
    val cardCount: Int get() = cards.size
    val reviewCount: Int get() = reviews.size
    val noteCount: Int get() = notes.size
    val listCount: Int get() = 0
}

/** Maps the iOS progress document onto Android's tables and XP ledger. */
internal object IosProgressImporter {

    fun plan(
        imported: IosBackupImport,
        dayStartHour: Int,
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): IosImportPlan {
        val progress = imported.progress
            ?: return IosImportPlan(
                cards = emptyList(),
                reviews = emptyList(),
                notes = emptyList(),
                mnemonics = emptyList(),
                palace = emptyList(),
                questMet = emptyList(),
                questRoad = emptyList(),
                wordPractice = emptyList(),
                confusions = emptyList(),
                xpLog = emptyList(),
                playerXp = 0,
                unsupported = imported.unsupported,
            )
        val unsupported = imported.unsupported.toMutableList()
        if (progress.session != null || progress.sessions.isNotEmpty()) {
            unsupported += "progress.session (Android does not restore an in-progress lesson)"
        }

        val cards = ArrayList<AndroidCardRow>()
        val reviews = ArrayList<AndroidReviewRow>()
        val xpInputs = ArrayList<Pair<String, XpCard>>()
        var reviewId = 1L

        progress.cards.entries
            .sortedBy { it.key }
            .forEach { (iosId, card) ->
                val characterId = characterId(iosId, card.mode)
                val cardId = androidCardId(iosId, characterId)
                if (cardId.isBlank() || characterId.isBlank()) {
                    unsupported += "progress.cards.$iosId (no usable card id)"
                    return@forEach
                }
                val history = card.history.sortedBy { it.atMs }
                val glyphGroupId = if (cardId.startsWith("glyph:")) {
                    cardId.removePrefix("glyph:")
                } else {
                    characterId
                }
                val mode = card.mode.ifBlank { characterId.substringBefore(':') }
                if (card.cleared) {
                    // A cleared placement is no card row on Android either; the
                    // reviews below still import, so XP and history survive.
                    unsupported += "progress.cards.$iosId.cleared (no Android card row)"
                } else cards += AndroidCardRow(
                    id = cardId,
                    characterId = characterId,
                    glyphGroupId = glyphGroupId,
                    mode = mode,
                    sLong = card.sLong.toDouble(),
                    sShort = card.sShort.toDouble(),
                    difficulty = card.difficulty.toDouble(),
                    dueAtMs = card.dueAtMs,
                    lastReviewAtMs = card.lastAtMs.takeIf { it > 0L }
                        ?: history.lastOrNull()?.atMs
                        ?: 0L,
                    reps = card.reps.coerceAtLeast(0),
                    lapses = card.lapses.coerceAtLeast(0),
                    introducedAtMs = card.firstAtMs.takeIf { it > 0L }
                        ?: history.firstOrNull()?.atMs
                        ?: card.lastAtMs,
                    knownDots = card.knownProgress.coerceIn(0, 2),
                    lastGrade = history.lastOrNull()?.grade?.coerceIn(1, 4) ?: 0,
                    sbdLogS = card.sbdLogS.takeIf { card.sbdActive }?.toDouble(),
                    sbdGrade = card.sbdGradeIndex.takeIf { card.sbdActive }?.toDouble(),
                    sbdN = card.sbdN.takeIf { card.sbdActive }?.toDouble(),
                )
                if (card.status == StudyStatus.NEW && history.isEmpty()) {
                    unsupported += "progress.cards.$iosId.status (Android has no NEW card row)"
                }

                val lastReviewFor = lastReviewIndexByCharacter(cardId, card, history)
                history.forEachIndexed { index, event ->
                    val eventCharacter = reviewCharacterId(cardId, characterId, event.mode.ifBlank { mode })
                    val reason = (
                        progress.reasons[eventCharacter]
                            ?: progress.reasons[characterId]
                            ?: progress.reasons[cardId]
                        )
                        ?.takeIf { lastReviewFor[eventCharacter] == index }
                        .orEmpty()
                    val trimmed = reason.take(REASON_LIMIT)
                    if (reason.length > REASON_LIMIT) {
                        unsupported += "progress.reasons.$eventCharacter (truncated to $REASON_LIMIT)"
                    }
                    reviews += AndroidReviewRow(
                        id = reviewId++,
                        cardId = cardId,
                        characterId = eventCharacter,
                        reviewedAtMs = event.atMs,
                        grade = event.grade.coerceIn(1, 4),
                        intervalDays = event.intervalDays.toDouble(),
                        reverted = false,
                        elapsedMs = event.elapsedMs.coerceAtLeast(0L),
                        task = event.task.ifBlank { "WRITE" },
                        strokes = event.strokes.coerceAtLeast(0),
                        reason = trimmed,
                    )
                }

                val firstEvent = history.firstOrNull()
                val existedBefore = firstEvent != null &&
                    card.firstAtMs > 0L &&
                    card.firstAtMs < firstEvent.atMs
                xpInputs += cardId to XpCard(
                    reviews = history.map {
                        XpReview(
                            atMs = it.atMs,
                            grade = it.grade.coerceIn(1, 4),
                            xp = it.xp,
                        )
                    },
                    existedBeforeHistory = existedBefore,
                    knownDotsBefore = if (existedBefore) card.knownProgress.coerceIn(0, 2) else 0,
                )
            }

        val notes = notes(progress, imported.exportedAtEpochMs, unsupported)
        val mnemonics = progress.mnemonics.values
            .filter { it.mode.isNotBlank() && it.character.isNotBlank() }
            .sortedWith(compareBy({ it.mode }, { it.character }))
            .map { entry ->
                AndroidMnemonicRow(
                    mode = entry.mode,
                    character = entry.character,
                    part1 = entry.part1,
                    part2 = entry.part2,
                    part3 = entry.part3,
                    person = entry.person,
                    place = entry.place,
                    action = entry.action,
                    story = entry.story,
                    strength = entry.strength,
                    updatedAtMs = entry.updatedAtMs,
                )
            }

        val palace = ArrayList<AndroidPalacePegRow>()
        progress.palace.forEach { (mode, pegs) ->
            pegs.forEachIndexed { index, peg ->
                val pegMode = peg.mode.ifBlank { mode }
                if (pegMode.isBlank() || peg.kind.isBlank() || peg.label.isBlank()) {
                    unsupported += "progress.palace.$mode[$index] (missing mode, kind, or label)"
                    return@forEachIndexed
                }
                if (peg.order != 0) {
                    unsupported += "progress.palace.$mode.order (Android does not store palace peg order)"
                }
                palace += AndroidPalacePegRow(
                    mode = pegMode,
                    kind = peg.kind,
                    label = peg.label,
                    note = peg.note,
                    updatedAtMs = peg.updatedAtMs,
                )
            }
        }

        val questBase = imported.exportedAtEpochMs.takeIf { it > 0L } ?: 0L
        var questIndex = 0L
        val questMet = ArrayList<AndroidQuestMetRow>()
        progress.questMet.forEach { (mode, characters) ->
            if (mode.isBlank()) {
                unsupported += "progress.questMet (missing mode)"
                return@forEach
            }
            characters.forEach { character ->
                if (character.isBlank()) return@forEach
                questMet += AndroidQuestMetRow(
                    mode = mode,
                    character = character,
                    metAtMs = if (questBase > 0L) questBase + questIndex++ else questIndex++,
                )
            }
        }

        val questRoad = progress.questChapter.mapNotNull { (mode, chapter) ->
            if (mode.isBlank()) {
                unsupported += "progress.questChapter (missing mode)"
                null
            } else {
                AndroidQuestRoadRow(mode = mode, chapter = chapter.coerceAtLeast(1))
            }
        }

        val wordPractice = progress.wordPractice.values.mapNotNull { entry ->
            if (entry.mode.isBlank() || entry.word.isBlank()) {
                unsupported += "progress.wordPractice (missing mode or word)"
                return@mapNotNull null
            }
            AndroidWordPracticeRow(
                mode = entry.mode,
                word = entry.word,
                reading = entry.reading,
                meaning = entry.meaning,
                practicedAtMs = entry.practicedAtMs,
                completions = entry.completions.coerceAtLeast(1),
                mature = entry.mature,
            )
        }

        val confusions = progress.confusions.values.mapNotNull { pair ->
            if (pair.seenId.isBlank() || pair.wroteId.isBlank() || pair.seenId == pair.wroteId) {
                unsupported += "progress.confusions (missing or identical ids)"
                return@mapNotNull null
            }
            AndroidConfusionRow(
                seenId = pair.seenId,
                wroteId = pair.wroteId,
                count = pair.count.coerceAtLeast(1),
                lastAtMs = pair.lastAtMs,
            )
        }

        val xpLog = XpLedger.ledger(xpInputs, dayStartHour = dayStartHour, zone = zone)

        return IosImportPlan(
            cards = cards,
            reviews = reviews,
            notes = notes,
            mnemonics = mnemonics,
            palace = palace,
            questMet = questMet,
            questRoad = questRoad,
            wordPractice = wordPractice,
            confusions = confusions,
            xpLog = xpLog,
            playerXp = xpLog.sumOf { it.xp },
            unsupported = unsupported.distinct().sorted(),
        )
    }

    private fun lastReviewIndexByCharacter(
        cardId: String,
        card: IosCardState,
        history: List<IosReviewEvent>,
    ): Map<String, Int> {
        val characterId = characterId(cardId, card.mode)
        val last = HashMap<String, Int>()
        history.forEachIndexed { index, event ->
            val id = reviewCharacterId(cardId, characterId, event.mode.ifBlank { card.mode })
            last[id] = index
        }
        return last
    }

    private fun notes(
        progress: IosProgressFile,
        exportedAtEpochMs: Long,
        unsupported: MutableList<String>,
    ): List<AndroidNoteRow> {
        val keys = (progress.notes.keys + progress.cards.values.filter { it.note.isNotBlank() }.map { it.id })
            .distinct()
        return keys.mapNotNull { key ->
            val card = progress.cards[key] ?: progress.cards["char:$key"]
            val stored = progress.notes[key] ?: progress.notes["char:$key"].orEmpty()
            val fromCard = card?.note.orEmpty()
            if (fromCard.isNotBlank() && stored.isNotBlank() && fromCard != stored) {
                unsupported += "progress.notes.$key (card note preferred)"
            }
            val text = fromCard.ifBlank { stored }
            if (text.isBlank()) return@mapNotNull null
            AndroidNoteRow(
                characterId = characterId(key, card?.mode.orEmpty()),
                text = text,
                updatedAtMs = card?.lastAtMs?.takeIf { it > 0L }
                    ?: card?.firstAtMs?.takeIf { it > 0L }
                    ?: exportedAtEpochMs,
            )
        }.sortedBy { it.characterId }
    }

    /** iOS keys characters by `MODE:U+XXXX`; Android prefixes the card table id. */
    private fun androidCardId(iosId: String, characterId: String): String = when {
        iosId.startsWith("glyph:") || iosId.startsWith("char:") -> iosId
        characterId.isBlank() -> ""
        else -> "char:$characterId"
    }

    private fun characterId(iosId: String, mode: String): String = when {
        iosId.startsWith("glyph:") -> glyphCharacterId(iosId, mode)
        iosId.startsWith("char:") -> iosId.removePrefix("char:")
        else -> iosId
    }

    private fun reviewCharacterId(cardId: String, fallback: String, mode: String): String =
        if (cardId.startsWith("glyph:")) glyphCharacterId(cardId, mode) else fallback

    /**
     * A shared glyph card keeps the glyph in its key but not the character the
     * learner wrote. Android stores one character id per review row; derive it
     * from the glyph codepoint and the review's course when possible.
     */
    private fun glyphCharacterId(cardId: String, mode: String): String {
        val group = cardId.removePrefix("glyph:")
        val codepoint = group.substringAfter("g:", "").substringBefore(':')
        val script = mode.takeIf { name -> StudyMode.entries.any { it.name == name } }
        return if (script != null && codepoint.startsWith("U+")) "$script:$codepoint" else cardId
    }

    private const val REASON_LIMIT = 32
}
