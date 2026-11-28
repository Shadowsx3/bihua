@file:OptIn(kotlin.experimental.ExperimentalNativeApi::class)

package com.bassmd.bihua.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bassmd.bihua.backup.IosBackupDocument
import com.bassmd.bihua.backup.IosBackupFiles
import kotlinx.serialization.json.Json
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSUserDefaults

/**
 * Settings and profile on iOS, stored as the same JSON documents Android uses.
 * The shape is the backup shape, so the codec, sanitizers, and migrations stay
 * shared. `NSUserDefaults` is app-private; the widget never reads this store,
 * only the small App Group snapshot.
 */
class IosSettingsStore {
    private val defaults = NSUserDefaults.standardUserDefaults
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    var settings by mutableStateOf(loadSettings())
        private set
    var profile by mutableStateOf(loadProfile())
        private set

    init {
        applyDebugArguments()
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = iosSanitized(transform(settings))
        settings = next
        defaults.setObject(json.encodeToString(AppSettings.serializer(), next), forKey = SETTINGS_KEY)
    }

    fun updateProfile(transform: (UserProfile) -> UserProfile) {
        val next = transform(profile).sanitized()
        profile = next
        defaults.setObject(json.encodeToString(UserProfile.serializer(), next), forKey = PROFILE_KEY)
    }

    /**
     * Applies an already validated Android or iOS backup snapshot. Imported
     * values keep every Android field, including shared-glyph flags the iOS
     * picker hides, so a later export does not silently drop them.
     */
    fun applyImported(settings: AppSettings, profile: UserProfile) {
        val nextSettings = settings.sanitized()
        val nextProfile = profile.sanitized()
        this.settings = nextSettings
        this.profile = nextProfile
        defaults.setObject(
            json.encodeToString(AppSettings.serializer(), nextSettings),
            forKey = SETTINGS_KEY,
        )
        defaults.setObject(
            json.encodeToString(UserProfile.serializer(), nextProfile),
            forKey = PROFILE_KEY,
        )
    }

    /**
     * Screenshot and QA helper, Debug only. It changes the real stored values so
     * a relaunch can prove persistence; it never runs in Release.
     */
    private fun applyDebugArguments() {
        if (!isDebugBinary) return
        val args = NSProcessInfo.processInfo.arguments
        if (args.contains("-reset-settings")) {
            updateSettings { AppSettings() }
            updateProfile { UserProfile() }
        }
        if (args.contains("-skip-onboarding")) updateSettings { it.copy(onboarded = true) }
        if (args.contains("-dismiss-tour")) updateSettings { it.copy(tourInviteDismissed = true) }
        if (args.contains("-theme-dark")) updateSettings { it.copy(themeMode = ThemeMode.DARK) }
        if (args.contains("-theme-light")) updateSettings { it.copy(themeMode = ThemeMode.LIGHT) }
        if (args.contains("-mute-sounds")) updateSettings { it.copy(muteAppSounds = true) }
        if (args.contains("-no-sound-effects")) updateSettings { it.copy(soundEffects = false) }
        if (args.contains("-course-japanese")) {
            updateSettings { it.copy(studyMode = com.bassmd.bihua.content.StudyMode.JAPANESE) }
        }
        if (args.contains("-pet-reader")) updateProfile { it.copy(petId = "pet-reader") }
    }

    private val isDebugBinary: Boolean
        get() = kotlin.native.Platform.isDebugBinary

    /**
     * Exports the current settings with the named lists that live in their own
     * file. Without this merge a list made on iOS would not reach the backup.
     */
    fun exportBackup(
        progressJson: String,
        exportedAtEpochMs: Long,
        studyLists: List<StudyList> = settings.studyLists,
        activeStudyListId: String? = settings.activeStudyListId,
    ): String {
        val active = studyLists.firstOrNull { it.id == activeStudyListId }
        val snapshot = settings.copy(
            studyLists = studyLists,
            activeStudyListId = activeStudyListId,
            studyList = active?.characterIds.orEmpty(),
        )
        return json.encodeToString(
            IosBackupDocument.serializer(),
            IosBackupDocument(
                exportedAtEpochMs = exportedAtEpochMs,
                settings = snapshot,
                profile = profile,
                progressJson = progressJson,
            ),
        )
    }

    /**
     * Applies the settings/profile and returns the progress document, or null
     * when the file is malformed. A settings-only backup returns null because it
     * carries no progress to import.
     */
    fun importBackup(text: String): String? = importBackupResult(text)?.progressJson

    /** A successful import with the optional progress document. */
    fun importBackupResult(text: String): IosBackupResult? = runCatching {
        val root = Json.parseToJsonElement(text)
        val format = (root as? kotlinx.serialization.json.JsonObject)
            ?.get("format")
            ?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
        if (format != IosBackupFiles.IOS_FORMAT) return null
        val backup = json.decodeFromString(IosBackupDocument.serializer(), text)
        if (backup.version !in 1..IosBackupFiles.IOS_VERSION) return null
        applyImported(backup.settings, backup.profile)
        IosBackupResult(
            progressJson = backup.progressJson.takeIf { it.isNotBlank() },
            exportedAtEpochMs = backup.exportedAtEpochMs,
        )
    }.getOrNull()

    private fun loadSettings(): AppSettings {
        val text = defaults.stringForKey(SETTINGS_KEY) ?: return iosSanitized(AppSettings())
        val migrated = SettingsJsonMigration.migrateText(text)
        return runCatching {
            iosSanitized(json.decodeFromString(AppSettings.serializer(), migrated))
        }.getOrElse { iosSanitized(AppSettings()) }
    }

    /**
     * iOS schedules cards per character, but an imported Android setting stays
     * in place so the Data page can export it again unchanged. The sharing
     * picker is hidden, so this flag is inert on iOS.
     */
    private fun iosSanitized(settings: AppSettings): AppSettings = settings.sanitized()

    private fun loadProfile(): UserProfile {
        val text = defaults.stringForKey(PROFILE_KEY) ?: return UserProfile().sanitized()
        return runCatching {
            json.decodeFromString(UserProfile.serializer(), text).sanitized()
        }.getOrElse { UserProfile().sanitized() }
    }

    private companion object {
        const val SETTINGS_KEY = "settings_json"
        const val PROFILE_KEY = "profile_json"
    }
}

/** What a successful backup import applied. */
data class IosBackupResult(
    val progressJson: String?,
    val exportedAtEpochMs: Long,
)
