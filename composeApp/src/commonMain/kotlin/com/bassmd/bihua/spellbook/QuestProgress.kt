package com.bassmd.bihua.spellbook

/** The small part of a progress store the endless quest reads and writes. */
interface QuestProgressStore {
    suspend fun spellQuestMet(mode: String): Set<String>
    suspend fun markSpellQuestMet(mode: String, character: String): Boolean
    suspend fun spellQuestChapter(mode: String): Int
    suspend fun saveSpellQuestChapter(mode: String, chapter: Int): Long
}
