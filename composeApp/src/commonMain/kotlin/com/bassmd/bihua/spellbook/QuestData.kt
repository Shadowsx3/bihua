package com.bassmd.bihua.spellbook

/** Authored quest data resolved for one course. */
data class QuestData(
    val parts: PuzzleParts?,
    val spells: List<Spell>,
    val byGlyph: Map<String, QuestSpell>,
)
