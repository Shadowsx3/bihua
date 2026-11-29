package com.bassmd.bihua.backup

import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.DayBoundary
import kotlinx.datetime.TimeZone

/**
 * One decoded backup file, whichever platform wrote it. The whole document is
 * validated here, before any store is touched.
 */
internal data class AndroidBackupFile(
    val source: IosBackupSource,
    val bundle: BackupBundle?,
    /** Android `progress.db` bytes for a replace import. */
    val progressDb: ByteArray?,
    /** iOS progress mapped onto Android's tables and XP ledger. */
    val iosPlan: IosImportPlan?,
    val exportedAtEpochMs: Long,
    val unsupported: List<String>,
    val cardCount: Int = 0,
    val reviewCount: Int = 0,
    val listCount: Int = 0,
    val noteCount: Int = 0,
    val mnemonicCount: Int = 0,
    val questMetCount: Int = 0,
    val wordPracticeCount: Int = 0,
    val confusionCount: Int = 0,
    val playerXp: Int = 0,
) {
    val hasProgress: Boolean get() = progressDb != null || iosPlan != null
    val hasSettings: Boolean get() = bundle != null

    /** A short source label for the import preview and result message. */
    val sourceLabel: String
        get() = when (source) {
            IosBackupSource.ANDROID_ARCHIVE -> "Android backup"
            IosBackupSource.ANDROID_JSON -> "Android settings backup"
            IosBackupSource.IOS -> "iOS backup"
            IosBackupSource.PROGRESS -> "iOS progress document"
        }
}

/** Detects and validates Android and iOS backups for the Android importer. */
internal object AndroidBackupFiles {

    fun decode(
        bytes: ByteArray,
        dayStartHour: Int = DayBoundary.DEFAULT_HOUR,
        nowMs: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.currentSystemDefault(),
    ): AndroidBackupFile {
        if (BackupArchive.isZip(bytes)) return decodeArchive(bytes)
        return decodeText(bytes.decodeToString(), dayStartHour, nowMs, zone)
    }

    private fun decodeArchive(bytes: ByteArray): AndroidBackupFile {
        val archive = BackupArchive.decode(bytes)
        val decoded = archive.backupJson?.let { BackupCodec.decodeDetailed(it) }
        val snapshot = runCatching {
            archive.progressDb?.let { AndroidProgressDatabase.read(it) }
        }.getOrNull()
        // A database that cannot be opened must never replace the live one.
        // Settings from the same archive can still be restored.
        val unreadableProgress = archive.progressDb != null && snapshot == null
        return AndroidBackupFile(
            source = IosBackupSource.ANDROID_ARCHIVE,
            bundle = decoded?.bundle,
            progressDb = if (unreadableProgress) null else archive.progressDb,
            iosPlan = null,
            exportedAtEpochMs = decoded?.bundle?.exportedAtEpochMs ?: 0L,
            // An Android archive replaces the whole database, including the
            // Android-only XP tables. Do not tell the learner those tables were
            // "not imported". Only extra settings fields are really dropped.
            unsupported = decoded?.unsupported.orEmpty() +
                if (unreadableProgress) listOf("progress database (unreadable)") else emptyList(),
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

    private fun decodeText(
        text: String,
        dayStartHour: Int,
        nowMs: Long,
        zone: TimeZone,
    ): AndroidBackupFile {
        val imported = IosBackupCodec.decodeText(text)
        val settingsDayStart = imported.settings?.dayStartHour ?: dayStartHour
        val plan = if (imported.progress != null) {
            IosProgressImporter.plan(imported, settingsDayStart, zone)
        } else {
            null
        }
        val exportedAt = imported.exportedAtEpochMs.takeIf { it > 0L } ?: nowMs
        val bundle = if (imported.settings != null && imported.profile != null) {
            BackupBundle(
                exportedAtEpochMs = exportedAt,
                profile = imported.profile,
                settings = imported.settings,
            )
        } else {
            null
        }
        return AndroidBackupFile(
            source = imported.source,
            bundle = bundle,
            progressDb = null,
            iosPlan = plan,
            exportedAtEpochMs = exportedAt,
            unsupported = (imported.unsupported + plan?.unsupported.orEmpty()).distinct().sorted(),
            cardCount = plan?.cardCount ?: imported.cardCount,
            reviewCount = plan?.reviewCount ?: imported.reviewCount,
            listCount = imported.settings?.studyLists?.size ?: 0,
            noteCount = plan?.notes?.size ?: imported.noteCount,
            mnemonicCount = plan?.mnemonics?.size ?: imported.mnemonicCount,
            questMetCount = plan?.questMet?.size ?: imported.questMetCount,
            wordPracticeCount = plan?.wordPractice?.size ?: imported.wordPracticeCount,
            confusionCount = plan?.confusions?.size ?: imported.confusionCount,
            playerXp = plan?.playerXp ?: 0,
        )
    }

    /** Used by report copy without importing an `AppSettings` default. */
    fun defaultDayStartHour(settings: AppSettings?): Int =
        settings?.dayStartHour ?: DayBoundary.DEFAULT_HOUR
}
