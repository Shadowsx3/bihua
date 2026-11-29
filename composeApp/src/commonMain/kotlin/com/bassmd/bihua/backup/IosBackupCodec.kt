package com.bassmd.bihua.backup

import com.bassmd.bihua.progress.IosProgressFile
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.UserProfile
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/** The iOS backup document. Kept in commonMain so Android validates the schema. */
@Serializable
internal data class IosBackupDocument(
    val format: String = IosBackupCodec.IOS_FORMAT,
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val settings: AppSettings,
    val profile: UserProfile,
    val progressJson: String,
)

enum class IosBackupSource { ANDROID_ARCHIVE, ANDROID_JSON, IOS, PROGRESS }

/**
 * Everything one imported file would change, decoded and validated before any
 * store is written. Unsupported Android or iOS fields are reported, not fatal.
 */
internal data class IosBackupImport(
    val source: IosBackupSource,
    val settings: AppSettings?,
    val profile: UserProfile?,
    val progressJson: String?,
    val progress: IosProgressFile?,
    val exportedAtEpochMs: Long,
    val unsupported: List<String>,
    val cardCount: Int = 0,
    val reviewCount: Int = 0,
    val listCount: Int = settings?.studyLists?.size ?: 0,
    val noteCount: Int = 0,
    val mnemonicCount: Int = 0,
    val questMetCount: Int = 0,
    val wordPracticeCount: Int = 0,
    val confusionCount: Int = 0,
)

/**
 * Detects the JSON documents both platforms write. The Android zip is handled
 * by the platform (Android's `BackupArchive`, iOS's `IosZipArchive`), so this
 * object only owns the shared JSON schema and its version checks.
 */
internal object IosBackupCodec {

    const val IOS_FORMAT = "bihua-ios-backup"
    const val IOS_VERSION = 1
    const val BAD_PROGRESS = "That backup's progress could not be read. Nothing was changed."

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val knownProgressKeys = setOf(
        "version",
        "cards",
        "questMet",
        "questChapter",
        "mnemonics",
        "palace",
        "reasons",
        "notes",
        "session",
        "sessions",
        "wordPractice",
        "confusions",
    )

    fun decodeText(text: String): IosBackupImport {
        val root = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: throw BackupException(BackupCodec.NOT_A_BACKUP)
        val format = (root["format"] as? JsonPrimitive)?.contentOrNull
        return when (format) {
            BackupBundle.FORMAT -> decodeAndroidJson(text)
            IOS_FORMAT -> decodeIosDocument(text, root)
            null -> {
                if ("cards" !in root) throw BackupException(BackupCodec.NOT_A_BACKUP)
                val progress = decodeProgress(text)
                IosBackupImport(
                    source = IosBackupSource.PROGRESS,
                    settings = null,
                    profile = null,
                    progressJson = text,
                    progress = progress,
                    exportedAtEpochMs = 0L,
                    unsupported = progressUnsupported(root),
                    cardCount = progress.cards.size,
                    reviewCount = progress.cards.values.sumOf { it.history.size },
                    noteCount = progress.noteCount(),
                    mnemonicCount = progress.mnemonics.size,
                    questMetCount = progress.questMet.values.sumOf { it.size },
                    wordPracticeCount = progress.wordPractice.size,
                    confusionCount = progress.confusions.size,
                )
            }
            else -> throw BackupException(BackupCodec.NOT_A_BACKUP)
        }
    }

    private fun decodeAndroidJson(text: String): IosBackupImport {
        val decoded = BackupCodec.decodeDetailed(text)
        return IosBackupImport(
            source = IosBackupSource.ANDROID_JSON,
            settings = decoded.bundle.settings,
            profile = decoded.bundle.profile,
            progressJson = null,
            progress = null,
            exportedAtEpochMs = decoded.bundle.exportedAtEpochMs,
            unsupported = decoded.unsupported,
            listCount = decoded.bundle.settings.studyLists.size,
        )
    }

    private fun decodeIosDocument(text: String, root: JsonObject): IosBackupImport {
        val version = (root["version"] as? JsonPrimitive)?.intOrNull
            ?: throw BackupException(BackupCodec.NOT_A_BACKUP)
        if (version < 1) throw BackupException(BackupCodec.NOT_A_BACKUP)
        if (version > IOS_VERSION) throw BackupException(BackupCodec.NEWER_VERSION)
        val backup = runCatching {
            json.decodeFromString(IosBackupDocument.serializer(), text)
        }.getOrElse { throw BackupException(BackupCodec.NOT_A_BACKUP) }
        val progressJson = backup.progressJson.takeIf { it.isNotBlank() }
        val progress = progressJson?.let(::decodeProgress)
        return IosBackupImport(
            source = IosBackupSource.IOS,
            settings = backup.settings,
            profile = backup.profile,
            progressJson = progressJson,
            progress = progress,
            exportedAtEpochMs = backup.exportedAtEpochMs,
            unsupported = BackupCodec.unsupportedKeys(
                root,
                extraRootKeys = setOf("progressJson"),
            ) +
                (progressJson?.let { progressJsonUnsupported(it) }.orEmpty()),
            cardCount = progress?.cards?.size ?: 0,
            reviewCount = progress?.cards?.values?.sumOf { it.history.size } ?: 0,
            listCount = backup.settings.studyLists.size,
            noteCount = progress?.noteCount() ?: 0,
            mnemonicCount = progress?.mnemonics?.size ?: 0,
            questMetCount = progress?.questMet?.values?.sumOf { it.size } ?: 0,
            wordPracticeCount = progress?.wordPractice?.size ?: 0,
            confusionCount = progress?.confusions?.size ?: 0,
        )
    }

    private fun decodeProgress(text: String): IosProgressFile {
        val root = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: throw BackupException(BAD_PROGRESS)
        val version = (root["version"] as? JsonPrimitive)?.intOrNull
        if (version != null) {
            if (version < 1) throw BackupException(BAD_PROGRESS)
            if (version > IosProgressFile.CURRENT_VERSION) throw BackupException(BackupCodec.NEWER_VERSION)
        }
        return runCatching {
            json.decodeFromString(IosProgressFile.serializer(), text)
        }.getOrElse { throw BackupException(BAD_PROGRESS) }
    }

    private fun progressJsonUnsupported(text: String): List<String> {
        val root = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: return emptyList()
        return progressUnsupported(root)
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun progressUnsupported(root: JsonObject): List<String> {
        val known = knownProgressKeys + fieldNames(IosProgressFile.serializer().descriptor)
        val keys = (root.keys - known).sorted().map { "progress.$it" }
        val cards = root["cards"] as? JsonObject
        if (cards == null) return keys
        val cardFields = fieldNames(com.bassmd.bihua.progress.IosCardState.serializer().descriptor)
        val eventFields = fieldNames(com.bassmd.bihua.progress.IosReviewEvent.serializer().descriptor)
        val cardUnsupported = cards.entries.flatMap { (id, value) ->
            val card = value as? JsonObject ?: return@flatMap emptyList()
            val unknown = (card.keys - cardFields).sorted().map { "progress.cards.$id.$it" }
            val history = card["history"] as? kotlinx.serialization.json.JsonArray
            val eventUnknown = history.orEmpty().flatMapIndexed { index, event ->
                val eventObject = event as? JsonObject ?: return@flatMapIndexed emptyList()
                (eventObject.keys - eventFields).sorted()
                    .map { "progress.cards.$id.history[$index].$it" }
            }
            unknown + eventUnknown
        }
        return (keys + cardUnsupported).sorted()
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun fieldNames(descriptor: SerialDescriptor): Set<String> =
        (0 until descriptor.elementsCount)
            .map { descriptor.getElementName(it) }
            .toSet()

    private fun IosProgressFile.noteCount(): Int =
        (notes.keys + cards.values.filter { it.note.isNotBlank() }.map { it.id }).size
}
