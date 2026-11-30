package com.bassmd.bihua.ui

import androidx.compose.runtime.Composable

@Composable
actual fun TourWindow(onBack: () -> Unit, content: @Composable () -> Unit) {
    content()
}
