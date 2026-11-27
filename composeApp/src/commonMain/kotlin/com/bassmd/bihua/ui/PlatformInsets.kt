package com.bassmd.bihua.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Safe-area padding shared by the native shells. */
@Composable
expect fun Modifier.appStatusBarsPadding(): Modifier

@Composable
expect fun Modifier.appNavigationBarsPadding(trim: Dp = 0.dp): Modifier

/** The platform's back gesture. iOS uses the native navigation bar instead. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)
