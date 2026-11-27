@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.backup

import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.UserProfile
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

/** The iOS backup document, kept beside the Android codec for detection. */
@Serializable
internal data class IosBackupDocument(
    val format: String = "bihua-ios-backup",
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val settings: AppSettings,
    val profile: UserProfile,
    val progressJson: String,
)

enum class IosBackupSource { ANDROID_ARCHIVE, ANDROID_JSON, IOS, PROGRESS }

/**
 * Everything one imported file would change, decoded and validated before any
 * store is written. Unsupported Android fields are reported, not fatal.
 */
data class IosBackupImport(
    val source: IosBackupSource,
    val settings: AppSettings?,
    val profile: UserProfile?,
    val progressJson: String?,
    val exportedAtEpochMs: Long,
    val unsupported: List<String>,
    val cardCount: Int = 0,
    val reviewCount: Int = 0,
    val listCount: Int = settings?.studyLists?.size ?: 0,
)

/**
 * Detects Android and iOS backups from the bytes behind the document picker.
 * Android writes a zip with `backup.json` and `progress.db`; the same settings
 * JSON alone is also accepted, as is iOS's own JSON export.
 */
object IosBackupFiles {

    private const val MAX_BYTES = 128 * 1024 * 1024
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun readBytes(path: String): ByteArray? {
        val data = NSData.dataWithContentsOfFile(path) ?: return null
        val length = data.length.toInt()
        if (length < 0 || length > MAX_BYTES) return null
        val bytes = ByteArray(length)
        if (length > 0) {
            bytes.usePinned { target ->
                memcpy(target.addressOf(0), data.bytes, length.convert())
            }
        }
        return bytes
    }

    fun decode(bytes: ByteArray): IosBackupImport {
        if (IosZipArchive.isZip(bytes)) return decodeArchive(bytes)
        return decodeText(bytes.decodeToString())
    }

    fun decodeText(text: String): IosBackupImport {
        val root = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()
            ?: throw BackupException(BackupCodec.NOT_A_BACKUP)
        val format = (root["format"] as? JsonPrimitive)?.contentOrNull
        return when (format) {
            BackupBundle.FORMAT -> {
                val decoded = BackupCodec.decodeDetailed(text)
                IosBackupImport(
                    source = IosBackupSource.ANDROID_JSON,
                    settings = decoded.bundle.settings,
                    profile = decoded.bundle.profile,
                    progressJson = null,
                    exportedAtEpochMs = decoded.bundle.exportedAtEpochMs,
                    unsupported = decoded.unsupported,
                )
            }
            IOS_FORMAT -> {
                val version = (root["version"] as? JsonPrimitive)?.intOrNull
                    ?: throw BackupException(BackupCodec.NOT_A_BACKUP)
                if (version < 1) throw BackupException(BackupCodec.NOT_A_BACKUP)
                if (version > IOS_VERSION) throw BackupException(BackupCodec.NEWER_VERSION)
                val backup = runCatching {
                    json.decodeFromString(IosBackupDocument.serializer(), text)
                }.getOrElse { throw BackupException(BackupCodec.NOT_A_BACKUP) }
                IosBackupImport(
                    source = IosBackupSource.IOS,
                    settings = backup.settings,
                    profile = backup.profile,
                    progressJson = backup.progressJson.takeIf { it.isNotBlank() },
                    exportedAtEpochMs = backup.exportedAtEpochMs,
                    unsupported = emptyList(),
                )
            }
            null -> {
                if ("cards" !in root) throw BackupException(BackupCodec.NOT_A_BACKUP)
                IosBackupImport(
                    source = IosBackupSource.PROGRESS,
                    settings = null,
                    profile = null,
                    progressJson = text,
                    exportedAtEpochMs = 0L,
                    unsupported = emptyList(),
                )
            }
            else -> throw BackupException(BackupCodec.NOT_A_BACKUP)
        }
    }

    private fun decodeArchive(bytes: ByteArray): IosBackupImport {
        val entries = IosZipArchive.decode(bytes)
        val backupText = entries["backup.json"]?.decodeToString()
        val progressBytes = entries["progress.db"]
        if (backupText == null && progressBytes == null) {
            throw BackupException(BackupCodec.NOT_A_BACKUP)
        }
        val decoded = backupText?.let { BackupCodec.decodeDetailed(it) }
        val snapshot = progressBytes?.let { AndroidProgressDatabase.read(it) }
        if (progressBytes != null && progressBytes.isEmpty()) {
            throw BackupException("This backup has an empty progress database.")
        }
        val extras = (entries.keys - setOf("backup.json", "progress.db"))
            .sorted()
            .map { "archive.$it" }
        return IosBackupImport(
            source = IosBackupSource.ANDROID_ARCHIVE,
            settings = decoded?.bundle?.settings,
            profile = decoded?.bundle?.profile,
            progressJson = snapshot?.let { IosAndroidProgressMapper.exportJson(it) },
            exportedAtEpochMs = decoded?.bundle?.exportedAtEpochMs ?: 0L,
            unsupported = (decoded?.unsupported.orEmpty() + snapshot?.unsupported.orEmpty() + extras),
            cardCount = snapshot?.cards?.size ?: 0,
            reviewCount = snapshot?.reviews?.count { !it.reverted } ?: 0,
            listCount = decoded?.bundle?.settings?.studyLists?.size ?: 0,
        )
    }

    const val IOS_FORMAT = "bihua-ios-backup"
    const val IOS_VERSION = 1
}
