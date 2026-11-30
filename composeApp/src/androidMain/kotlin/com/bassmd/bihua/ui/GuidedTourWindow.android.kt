package com.bassmd.bihua.ui

import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

@Composable
actual fun TourWindow(onBack: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        // The tour decides whether back moves to the previous step or closes;
        // the dialog must not dismiss itself.
        onDismissRequest = onBack,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            decorFitsSystemWindows = !LocalEdgeToEdge.current,
        ),
    ) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.apply {
                // The tour draws its own scrim and spotlight. A dimmed dialog
                // window would double-darken the app and hide the cutout.
                setDimAmount(0f)
                clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setBackgroundDrawable(ColorDrawable(Color.Transparent.toArgb()))
            }
        }
        content()
    }
}
