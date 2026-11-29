@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.bassmd.bihua.backup

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

/**
 * Detects Android and iOS backups from the bytes behind the document picker.
 * Android writes a zip with `backup.json` and `progress.db`; the same settings
 * JSON alone is also accepted, as is iOS's own JSON export. The JSON schemas
 * live in `commonMain` so Android validates exactly the same documents.
 */
object IosBackupFiles {

    private const val MAX_BYTES = 128 * 1024 * 1024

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

    internal fun decode(bytes: ByteArray): IosBackupImport {
        if (IosZipArchive.isZip(bytes)) return decodeArchive(bytes)
        return decodeText(bytes.decodeToString())
    }

    internal fun decodeText(text: String): IosBackupImport = IosBackupCodec.decodeText(text)

    private fun decodeArchive(bytes: ByteArray): IosBackupImport {
        val entries = IosZipArchive.decode(bytes)
        val backupText = entries["backup.json"]?.decodeToString()
        val progressBytes = entries["progress.db"]
        if (backupText == null && progressBytes == null) {
            throw BackupException(BackupCodec.NOT_A_BACKUP)
        }
        val decoded = backupText?.let { BackupCodec.decodeDetailed(it) }
        if (progressBytes != null && progressBytes.isEmpty()) {
            throw BackupException("This backup has an empty progress database.")
        }
        // A damaged progress database must not discard valid settings, the
        // same split Android's importer makes.
        val snapshot = progressBytes?.let {
            runCatching { AndroidProgressDatabase.read(it) }.getOrNull()
        }
        val unreadableProgress = progressBytes != null && snapshot == null
        val extras = (entries.keys - setOf("backup.json", "progress.db"))
            .sorted()
            .map { "archive.$it" }
            .toMutableList()
        if (unreadableProgress) {
            extras += "progress.db (unreadable; settings kept)"
        }
        return IosBackupImport(
            source = IosBackupSource.ANDROID_ARCHIVE,
            settings = decoded?.bundle?.settings,
            profile = decoded?.bundle?.profile,
            progressJson = snapshot?.let { IosAndroidProgressMapper.exportJson(it) },
            progress = null,
            exportedAtEpochMs = decoded?.bundle?.exportedAtEpochMs ?: 0L,
            unsupported = (decoded?.unsupported.orEmpty() + snapshot?.unsupported.orEmpty() + extras),
            cardCount = snapshot?.cards?.size ?: 0,
            reviewCount = snapshot?.reviews?.count { !it.reverted } ?: 0,
            listCount = decoded?.bundle?.settings?.studyLists?.size ?: 0,
            noteCount = snapshot?.notes?.size ?: 0,
            mnemonicCount = snapshot?.mnemonics?.size ?: 0,
            questMetCount = snapshot?.questMet?.size ?: 0,
            wordPracticeCount = snapshot?.wordPractice?.size ?: 0,
            confusionCount = snapshot?.confusions?.size ?: 0,
        )
    }

    const val IOS_FORMAT = IosBackupCodec.IOS_FORMAT
    const val IOS_VERSION = IosBackupCodec.IOS_VERSION
}
