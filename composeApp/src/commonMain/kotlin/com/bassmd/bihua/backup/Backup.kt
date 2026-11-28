package com.bassmd.bihua.backup

import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.SettingsJsonMigration
import com.bassmd.bihua.settings.UserProfile
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/**
 * The backup file. `version` only changes when the shape changes in a way old
 * readers can't handle; unknown fields are ignored so new fields are safe to add.
 */
@Serializable
data class BackupBundle(
    val format: String = FORMAT,
    val version: Int = CURRENT_VERSION,
    val exportedAtEpochMs: Long,
    val profile: UserProfile,
    val settings: AppSettings,
) {
    companion object {
        const val FORMAT = "bihua-backup"
        const val CURRENT_VERSION = 1
    }
}

class BackupException(message: String) : Exception(message)

/** A decoded Android backup plus the parts this reader does not know. */
data class DecodedBackup(
    val bundle: BackupBundle,
    /** Root, settings, or profile keys this build does not map. */
    val unsupported: List<String>,
)

/**
 * Reads the settings and profile document Android writes into `backup.json`.
 * The codec lives in commonMain so both platforms validate the same schema and
 * iOS can accept an Android backup directly.
 */
object BackupCodec {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val knownRootKeys = setOf(
        "format",
        "version",
        "exportedAtEpochMs",
        "profile",
        "settings",
    )

    /** Root/settings/profile keys this build does not map. */
    fun unsupportedKeys(
        root: JsonObject,
        extraRootKeys: Set<String> = emptySet(),
    ): List<String> = buildList {
        addAll((root.keys - knownRootKeys - extraRootKeys).sorted().map { "backup.$it" })
        (root["settings"] as? JsonObject)?.let { settings ->
            addAll(
                (settings.keys - fieldNames(AppSettings.serializer().descriptor))
                    .sorted()
                    .map { "settings.$it" },
            )
        }
        (root["profile"] as? JsonObject)?.let { profile ->
            addAll(
                (profile.keys - fieldNames(UserProfile.serializer().descriptor))
                    .sorted()
                    .map { "profile.$it" },
            )
        }
    }

    fun encode(bundle: BackupBundle): String = json.encodeToString(BackupBundle.serializer(), bundle)

    /** Throws [BackupException] with a message fit to show the learner. */
    fun decode(text: String): BackupBundle = decodeDetailed(text).bundle

    /**
     * Validates the envelope before any store is touched and reports keys that
     * only a newer or Android-only build understands. Unknown fields never make
     * the import fail: the app keeps reading new fields safely.
     */
    fun decodeDetailed(text: String): DecodedBackup {
        val root = runCatching {
            Json.parseToJsonElement(text) as? JsonObject
        }.getOrNull() ?: throw BackupException(NOT_A_BACKUP)
        val format = (root["format"] as? JsonPrimitive)?.contentOrNull
        if (format != BackupBundle.FORMAT) throw BackupException(NOT_A_BACKUP)
        val version = (root["version"] as? JsonPrimitive)?.intOrNull
            ?: throw BackupException(NOT_A_BACKUP)
        if (version < 1) throw BackupException(NOT_A_BACKUP)
        if (version > BackupBundle.CURRENT_VERSION) throw BackupException(NEWER_VERSION)
        val bundle = runCatching {
            json.decodeFromString(
                BackupBundle.serializer(),
                SettingsJsonMigration.migrateBackupText(text),
            )
        }.getOrElse { throw BackupException(NOT_A_BACKUP) }

        val unsupported = unsupportedKeys(root)
        return DecodedBackup(bundle = bundle, unsupported = unsupported)
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun fieldNames(descriptor: SerialDescriptor): Set<String> =
        (0 until descriptor.elementsCount)
            .map { descriptor.getElementName(it) }
            .toSet()

    const val NOT_A_BACKUP = "This file is not a Bihua backup."
    const val NEWER_VERSION = "This backup is from a newer version of Bihua. Update the app to import it."
}
