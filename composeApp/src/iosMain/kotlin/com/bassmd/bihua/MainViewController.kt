package com.bassmd.bihua

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.bassmd.bihua.content.LocalGuideSource
import com.bassmd.bihua.content.LocalVariantSource
import com.bassmd.bihua.platform.IosPlatformServices
import com.bassmd.bihua.platform.Services
import platform.UIKit.UIViewController

/**
 * iOS entry point. Each native tab asks for one route; the native shell keeps
 * the tab bar and navigation stack, while the screen content is shared Compose.
 */
fun MainViewController(
    route: String,
    onSelectTab: (String) -> Unit,
    onPush: (String) -> Unit,
    onThemeChange: (Boolean) -> Unit,
    onPop: () -> Unit,
    onShareFile: (String) -> Unit,
    onShareText: (String, String) -> Unit,
    onRequestFilePicker: () -> Unit,
    onOnboardingChanged: (Boolean) -> Unit,
    onRenderProgressPdf: (String) -> Unit,
    onRenderWorksheetPdf: (String) -> Unit,
    onRequestInkCheck: (String) -> Unit,
    onRequestInkModel: (String) -> Unit,
    onShowTour: () -> Unit,
    onOrientationSetting: (String) -> Unit,
    onSpeechUnavailable: (String) -> Unit,
): UIViewController {
    Services.install(IosPlatformServices())
    return ComposeUIViewController {
        IosDynamicType {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalGuideSource provides IosDesk.guideSource,
                LocalVariantSource provides IosDesk.variantSource,
                com.bassmd.bihua.audio.LocalQuestSound provides { cue -> IosDesk.play(cue) },
            ) {
                IosRouteScreen(
                    routeId = route,
                    onSelectTab = onSelectTab,
                    onPush = onPush,
                    onThemeChange = onThemeChange,
                    onPop = onPop,
                    onShareFile = onShareFile,
                    onShareText = { subject, body ->
                        onShareText(subject, body)
                        true
                    },
                    onRequestFilePicker = onRequestFilePicker,
                    onOnboardingChanged = onOnboardingChanged,
                    onRenderProgressPdf = onRenderProgressPdf,
                    onRenderWorksheetPdf = onRenderWorksheetPdf,
                    onRequestInkCheck = onRequestInkCheck,
                    onRequestInkModel = onRequestInkModel,
                    onShowTour = onShowTour,
                    onOrientationSetting = onOrientationSetting,
                    onSpeechUnavailable = onSpeechUnavailable,
                )
            }
        }
    }
}

/**
 * Flush queued progress writes before iOS suspends or terminates the app. The
 * native shell calls this on resign-active and will-terminate notifications.
 */
fun flushProgress() {
    IosDesk.progress.flushBlocking()
}

/**
 * Called by the iOS share sheet after the learner saved a backup. Only a
 * completed export counts: opening the sheet and cancelling must not claim the
 * progress is safe. Settings-only exports do not protect progress.
 */
@OptIn(kotlin.time.ExperimentalTime::class)
fun backupShared(path: String) {
    val name = path.substringAfterLast('/')
    val isProgressBackup =
        name.startsWith("bihua-backup-") || name.startsWith("bihua-progress-")
    if (!isProgressBackup || !(name.endsWith(".zip") || name.endsWith(".json"))) return
    val now = kotlin.time.Clock.System.now().toEpochMilliseconds()
    IosDesk.store.updateSettings { it.copy(lastBackupAtMs = now) }
}

/**
 * Called when iOS activates the app: granting notifications in the system
 * Settings app must take effect without a cold start or a settings change.
 */
fun refreshReminders() {
    IosDesk.noteForeground()
    val settings = IosDesk.store.settings
    if (settings.remindersEnabled) {
        com.bassmd.bihua.platform.IosReminders.apply(settings)
    } else {
        com.bassmd.bihua.platform.IosReminders.cancelAll()
        com.bassmd.bihua.platform.IosReminders.refreshPermission()
    }
}

/**
 * The guided tour is a transparent Compose scene presented over the native tab
 * shell. It reads the real window-space anchors and survives tab changes, so
 * one overlay can walk Home, Characters, Practice, and Settings without the
 * underlying screens ever being replaced by mock cards.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun TourOverlayViewController(
    onSelectTab: (String) -> Unit,
    onClose: () -> Unit,
): UIViewController {
    return ComposeUIViewController(
        configure = { opaque = false },
    ) {
        IosDynamicType {
            CompositionLocalProvider(
                com.bassmd.bihua.audio.LocalQuestSound provides { cue -> IosDesk.play(cue) },
            ) {
                Box(Modifier.fillMaxSize()) {
                    IosTourOverlay(onSelectTab = onSelectTab, onClose = onClose)
                }
            }
        }
    }
}
