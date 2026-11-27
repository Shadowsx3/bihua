package com.bassmd.bihua.learn

import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.progress.MnemonicEntry
import com.bassmd.bihua.progress.PalacePeg

/**
 * One room in the learner's memory palace. Chinese uses the three sound rooms;
 * Japanese and Korean keep a single parts room because a kana or Hangul
 * syllable does not need a sound actor.
 *
 * Room order is fixed by the method. Anchor order inside a room is personal and
 * persisted on [PalacePeg.order], so a learner can put the anchors they use
 * first at the front without changing the sound they belong to.
 */
data class PalaceRoom(
    val key: String,
    val title: String,
    val hint: String,
    val units: List<String>,
) {
    /** A parts room has no fixed list; the learner names every anchor. */
    val acceptsNewAnchors: Boolean get() = units.isEmpty()
}

/** One page of the short how-to-guide that opens the studio. */
data class PalaceGuidePage(
    val title: String,
    val body: String,
    val example: String,
    val exampleNote: String,
)

fun palaceRooms(mode: StudyMode): List<PalaceRoom> = when (mode) {
    StudyMode.SIMPLIFIED, StudyMode.TRADITIONAL -> listOf(
        PalaceRoom(
            key = "INITIAL",
            title = "Initials",
            hint = "An actor for the first sound.",
            units = listOf(
                "b", "p", "m", "f", "d", "t", "n", "l", "g", "k", "h",
                "j", "q", "x", "zh", "ch", "sh", "r", "z", "c", "s", "y", "w",
            ),
        ),
        PalaceRoom(
            key = "FINAL",
            title = "Finals",
            hint = "A place for the ending sound.",
            units = listOf(
                "a", "o", "e", "i", "u", "ü", "ai", "ei", "ao", "ou",
                "an", "en", "ang", "eng", "er", "ia", "ie", "iao", "iu",
                "ian", "in", "iang", "ing", "iong", "ua", "uo", "uai", "ui",
                "uan", "un", "uang", "ueng", "ong", "üe", "üan", "ün",
            ),
        ),
        PalaceRoom(
            key = "TONE",
            title = "Tones",
            hint = "An action for the tone.",
            units = listOf("1", "2", "3", "4", "5"),
        ),
    )

    StudyMode.JAPANESE -> listOf(
        PalaceRoom(
            key = "PART",
            title = "Kanji parts",
            hint = "A small picture for a reusable piece. Kana do not need a palace.",
            units = emptyList(),
        ),
    )

    StudyMode.KOREAN -> listOf(
        PalaceRoom(
            key = "HANJA_PART",
            title = "Hanja parts",
            hint = "A small picture for a reusable radical. Hangul does not need a palace.",
            units = emptyList(),
        ),
    )
}

fun palaceGuide(mode: StudyMode): List<PalaceGuidePage> = when (mode) {
    StudyMode.SIMPLIFIED, StudyMode.TRADITIONAL -> listOf(
        PalaceGuidePage(
            title = "A role for every sound",
            body = "Make one small picture for each sound, then reuse it. After a while the same people and places keep showing up.",
            example = "n · a · 1",
            exampleNote = "Nora / the park / gliding.",
        ),
        PalaceGuidePage(
            title = "Give each part a job",
            body = "For Mandarin, the first sound gets a person, the ending gets a place, and the tone gets an action.",
            example = "m → Mum",
            exampleNote = "The same Mum comes back for every m- sound.",
        ),
        PalaceGuidePage(
            title = "Then give a character a page",
            body = "Open a character, choose from your palace, and write one line. You can see the page again in lessons and reviews.",
            example = "妈 mā",
            exampleNote = "Mum glides through the park.",
        ),
    )

    StudyMode.JAPANESE -> listOf(
        PalaceGuidePage(
            title = "The palace is for kanji",
            body = "Kana are their own alphabet. Use the palace for the pieces inside kanji, not for every sound.",
            example = "木 → tree",
            exampleNote = "Pieces first, reading second.",
        ),
        PalaceGuidePage(
            title = "Name the pieces",
            body = "氵 is water. 青 is blue-green. The same pieces come back in other kanji, so the palace gets easier.",
            example = "氵 + 青",
            exampleNote = "The same water returns.",
        ),
        PalaceGuidePage(
            title = "Then give a character a page",
            body = "Open a kanji, pick a part, and write one line. Readings can be long, so keep them as a note, not a sound actor.",
            example = "清",
            exampleNote = "Water and blue-green, one line.",
        ),
    )

    StudyMode.KOREAN -> listOf(
        PalaceGuidePage(
            title = "The palace is for Hanja",
            body = "Hangul is its own alphabet. The palace is for the pieces inside Hanja, not for every syllable.",
            example = "木 → tree",
            exampleNote = "Pieces first, reading second.",
        ),
        PalaceGuidePage(
            title = "Name the pieces",
            body = "氵 is water. 木 is a tree. 口 is a mouth. The same pieces return in other Hanja.",
            example = "氵 + 木",
            exampleNote = "The same water returns.",
        ),
        PalaceGuidePage(
            title = "Then give a character a page",
            body = "Open a Hanja character, pick a part, and write one line. The reading is a note, not a sound actor.",
            example = "韓",
            exampleNote = "One part, one line.",
        ),
    )
}

/** All anchors in a room, in the order the learner sees them. */
fun palaceRoomPegs(pegs: List<PalacePeg>, room: PalaceRoom): List<PalacePeg> {
    val roomPegs = pegs.filter { it.kind == room.key }
    if (room.acceptsNewAnchors) {
        return roomPegs.sortedWith(anchorOrder)
    }
    val fixedOrder = room.units.withIndex().associate { (index, unit) -> unit to index }
    val assigned = roomPegs.filter { it.label in fixedOrder }
    val reordered = assigned.any { it.order != 0 }
    return if (reordered) {
        assigned.sortedWith(anchorOrder)
    } else {
        assigned.sortedBy { fixedOrder.getValue(it.label) }
    }
}

/** The unit labels for a room: personal order first, then canonical empty slots. */
fun palaceRoomUnits(room: PalaceRoom, pegs: List<PalacePeg>): List<String> {
    val ordered = palaceRoomPegs(pegs, room).map { it.label }
    if (room.acceptsNewAnchors) return ordered.distinct()
    val reordered = pegs.any { it.kind == room.key && it.order != 0 }
    val extras = ordered.filter { it !in room.units }
    return if (reordered) {
        (ordered + room.units.filter { it !in ordered } + extras).distinct()
    } else {
        (room.units + extras).distinct()
    }
}

fun palaceNote(pegs: List<PalacePeg>, kind: String, label: String): String =
    pegs.firstOrNull { it.kind == kind && it.label == label }?.note.orEmpty()

/** Adds or replaces one anchor and gives a new anchor the last position. */
fun upsertPalacePeg(pegs: List<PalacePeg>, peg: PalacePeg): List<PalacePeg> {
    val existing = pegs.firstOrNull {
        it.mode == peg.mode && it.kind == peg.kind && it.label == peg.label
    }
    val position = existing?.order ?: (pegs.filter {
        it.mode == peg.mode && it.kind == peg.kind
    }.maxOfOrNull { it.order } ?: -1) + 1
    val saved = peg.copy(order = position)
    return pegs.filterNot {
        it.mode == peg.mode && it.kind == peg.kind && it.label == peg.label
    } + saved
}

fun removePalacePeg(
    pegs: List<PalacePeg>,
    mode: String,
    kind: String,
    label: String,
): List<PalacePeg> = pegs.filterNot {
    it.mode == mode && it.kind == kind && it.label == label
}

/**
 * Swaps one anchor with its neighbour and rewrites the room positions. Returns
 * the new list, or null when the anchor is already at that end.
 */
fun movePalacePeg(
    pegs: List<PalacePeg>,
    room: PalaceRoom,
    label: String,
    up: Boolean,
): List<PalacePeg>? {
    val anchors = palaceRoomPegs(pegs, room).distinctBy { it.label }
    val index = anchors.indexOfFirst { it.label == label }
    if (index < 0) return null
    val target = if (up) index - 1 else index + 1
    if (target !in anchors.indices) return null
    val reordered = anchors.toMutableList().apply {
        val moved = removeAt(index)
        add(target, moved)
    }
    val positions = reordered.withIndex().associate { (position, peg) -> peg.label to position }
    return pegs.map { peg ->
        if (peg.kind == room.key && peg.label in positions) {
            peg.copy(order = positions.getValue(peg.label))
        } else {
            peg
        }
    }
}

/** Every page whose story or part already contains this anchor's picture. */
fun pagesUsingPeg(peg: PalacePeg, pages: List<MnemonicEntry>): List<MnemonicEntry> {
    val note = peg.note.trim()
    if (note.isEmpty()) return emptyList()
    return pages.filter { page ->
        page.mode == peg.mode && listOf(
            page.person,
            page.place,
            page.action,
            page.story,
            page.part1,
            page.part2,
            page.part3,
        ).any { field -> field.contains(note, ignoreCase = true) }
    }.sortedBy { it.character }
}

/** One short line for a page row, preferring the full story. */
fun MnemonicEntry.previewText(): String =
    listOf(story, person, place, action).firstOrNull { it.isNotBlank() }
        ?: listOf(part1, part2, part3).filter { it.isNotBlank() }.joinToString(" · ")

private val anchorOrder = compareBy<PalacePeg>({ it.order }, { it.label })
