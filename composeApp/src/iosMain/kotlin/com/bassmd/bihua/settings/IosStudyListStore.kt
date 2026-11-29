@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.bassmd.bihua.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bassmd.bihua.content.CharacterEntry
import com.bassmd.bihua.platform.AppFiles
import com.bassmd.bihua.platform.Services
import kotlin.time.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class StudyListFileV2(
    val version: Int = 2,
    val lists: List<StudyList> = emptyList(),
    val activeId: String? = null,
)

/** The 1.x iOS file kept character ids only. Read it once and migrate. */
@Serializable
private data class StudyListFileV1(
    val version: Int = 1,
    val lists: List<StudyListRecord> = emptyList(),
)

/**
 * Named character and word lists on iOS. The model and the actions are the
 * shared [StudyList]/[StudyLists] ones Android uses, so presets, import,
 * export, activation, duplicate, and word toggles behave the same.
 *
 * The file is local; sync and widgets are out of scope.
 */
class IosStudyListStore(
    private val files: AppFiles = Services.current.files,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var loaded = load()
    var lists by mutableStateOf(loaded.lists)
        private set
    var activeId by mutableStateOf(loaded.activeId)
        private set

    init {
        if (platform.Foundation.NSProcessInfo.processInfo.arguments.contains("-reset-progress")) {
            files.delete(FILE_NAME)
            loaded = Snapshot(emptyList(), null)
            lists = emptyList()
            activeId = null
        }
    }

    val active: StudyList? get() = lists.firstOrNull { it.id == activeId }

    fun create(): StudyList {
        val now = Clock.System.now().toEpochMilliseconds()
        val list = StudyList(
            id = StudyLists.newId(),
            name = StudyLists.uniqueName(store(), "Study list ${lists.size + 1}"),
            source = "manual",
            createdAtMs = now,
        )
        commit(StudyLists.add(store(), list, activate = true))
        return list
    }

    fun rename(id: String, name: String) {
        commit(StudyLists.rename(store(), id, name))
    }

    fun delete(id: String) {
        commit(StudyLists.remove(store(), id))
    }

    fun activate(id: String?) {
        commit(StudyLists.activate(store(), id))
    }

    /** Replaces every list after a backup import. */
    fun replaceAll(next: List<StudyList>, active: String?) {
        // Backup files are external data: duplicate list ids or member ids
        // would collide with Compose lazy keys.
        val clean = next
            .distinctBy { it.id }
            .map { list ->
                list.copy(
                    characterIds = list.characterIds.distinct(),
                    words = list.words.distinct(),
                )
            }
        lists = clean
        activeId = active?.takeIf { id -> clean.any { it.id == id } }
        save()
    }

    fun duplicate(id: String) {
        StudyLists.duplicate(store(), id)?.let(::commit)
    }

    fun clear(id: String) {
        commit(StudyLists.clear(store(), id))
    }

    fun add(listId: String, characterId: String) {
        val list = find(listId) ?: return
        if (characterId in list.characterIds) return
        commit(StudyLists.replace(store(), list.copy(characterIds = list.characterIds + characterId)))
    }

    fun remove(listId: String, characterId: String) {
        val list = find(listId) ?: return
        commit(StudyLists.replace(store(), list.copy(characterIds = list.characterIds - characterId)))
    }

    fun addWord(listId: String, word: String) {
        val text = word.trim()
        if (text.isEmpty()) return
        val list = find(listId) ?: return
        if (text in list.words) return
        commit(StudyLists.replace(store(), list.copy(words = list.words + text)))
    }

    fun removeWord(listId: String, word: String) {
        val list = find(listId) ?: return
        commit(StudyLists.replace(store(), list.copy(words = list.words - word)))
    }

    fun find(id: String): StudyList? = lists.firstOrNull { it.id == id }

    fun contains(characterId: String): Boolean = lists.any { characterId in it.characterIds }

    /** The character page's toggle edits the active list, so the row must too. */
    fun containsInActive(characterId: String): Boolean =
        active?.characterIds?.contains(characterId) == true

    /** Quick add from a character page; uses the active list like Android. */
    fun toggle(characterId: String): Boolean {
        val present = active?.characterIds?.contains(characterId) == true
        commit(StudyLists.toggleCharacter(store(), characterId))
        return !present
    }

    fun toggleWord(word: String) {
        commit(StudyLists.toggleWord(store(), word))
    }

    fun containsWord(word: String): Boolean = StudyLists.containsWord(store(), word)

    fun addPreset(preset: StudyListPreset) {
        if (preset.characterIds.isEmpty() && preset.words.isEmpty()) return
        val list = StudyList(
            id = StudyLists.newId(),
            name = StudyLists.uniqueName(store(), preset.name),
            characterIds = preset.characterIds,
            words = preset.words,
            source = preset.source,
            createdAtMs = Clock.System.now().toEpochMilliseconds(),
        )
        commit(StudyLists.add(store(), list, activate = true))
    }

    /**
     * Adds a parsed list and makes it active. The parser is the shared one, so
     * TXT/CSV/TSV/JSON files from Android import identically here.
     */
    fun importParsed(
        parsed: StudyListImportResult,
        name: String = parsed.name,
    ): StudyList? {
        if (parsed.characterIds.isEmpty() && parsed.words.isEmpty()) return null
        val list = StudyList(
            id = StudyLists.newId(),
            name = StudyLists.uniqueName(store(), name),
            characterIds = parsed.characterIds,
            words = parsed.words,
            source = "imported",
            createdAtMs = Clock.System.now().toEpochMilliseconds(),
        )
        commit(StudyLists.add(store(), list, activate = true))
        return list
    }

    fun importText(
        text: String,
        fileName: String,
        characters: List<CharacterEntry>,
    ): StudyListImportResult {
        val parsed = StudyListImport.parse(text, fileName, characters)
        importParsed(parsed)
        return parsed
    }

    fun exportText(list: StudyList, characters: List<CharacterEntry>): String =
        StudyLists.exportText(list, characters)

    fun charactersIn(list: StudyList, all: List<CharacterEntry>): List<CharacterEntry> {
        val byId = all.associateBy { it.id }
        return list.characterIds.mapNotNull { byId[it] }
    }

    fun activeCharacters(all: List<CharacterEntry>): List<CharacterEntry> =
        active?.let { charactersIn(it, all) }.orEmpty()

    private fun store(): AppSettings = AppSettings(
        studyLists = lists,
        activeStudyListId = activeId,
        studyList = active?.characterIds.orEmpty(),
    )

    private fun commit(next: AppSettings) {
        lists = next.studyLists
        activeId = next.activeStudyListId
        save()
    }

    private fun load(): Snapshot {
        val bytes = runCatching { files.readBytes(FILE_NAME) }.getOrNull()
            ?: return Snapshot(emptyList(), null)
        val text = bytes.decodeToString()
        val legacy = runCatching {
            json.decodeFromString(StudyListFileV1.serializer(), text)
        }.getOrNull()
        if (legacy != null) {
            return Snapshot(
                lists = legacy.lists.map { record ->
                    StudyList(
                        id = record.id,
                        name = record.name,
                        characterIds = record.characters.distinct(),
                        source = "manual",
                        createdAtMs = record.createdAtMs,
                    )
                },
                activeId = legacy.lists.firstOrNull()?.id,
            )
        }
        return runCatching {
            val file = json.decodeFromString(StudyListFileV2.serializer(), text)
            Snapshot(file.lists, file.activeId)
        }.getOrDefault(Snapshot(emptyList(), null))
    }

    private fun save() {
        runCatching {
            files.writeBytes(
                FILE_NAME,
                json.encodeToString(
                    StudyListFileV2.serializer(),
                    StudyListFileV2(lists = lists, activeId = activeId),
                ).encodeToByteArray(),
            )
        }
    }

    private data class Snapshot(val lists: List<StudyList>, val activeId: String?)

    private companion object {
        const val FILE_NAME = "bihua_study_lists.json"
    }
}
