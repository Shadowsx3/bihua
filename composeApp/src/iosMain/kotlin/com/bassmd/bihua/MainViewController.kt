package com.bassmd.bihua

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
    onRequestFilePicker: () -> Unit,
    onOnboardingChanged: (Boolean) -> Unit,
    onRenderProgressPdf: (String) -> Unit,
    onRenderWorksheetPdf: (String) -> Unit,
    onRequestInkCheck: (String) -> Unit,
    onOrientationSetting: (String) -> Unit,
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
                onRequestFilePicker = onRequestFilePicker,
                onOnboardingChanged = onOnboardingChanged,
                onRenderProgressPdf = onRenderProgressPdf,
                onRenderWorksheetPdf = onRenderWorksheetPdf,
                onRequestInkCheck = onRequestInkCheck,
                onOrientationSetting = onOrientationSetting,
            )
            }
        }
    }
}
