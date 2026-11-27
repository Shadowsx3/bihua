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

/**
 * Extra clearance for chrome that floats over scroll content instead of
 * contributing to the safe area. iOS draws its tab bar as a floating pill over
 * the bottom of the screen; Android handles the same space with the system
 * navigation inset, so this is zero there.
 */
@Composable
expect fun appFloatingChromeBottomInset(): Dp

/** The platform's back gesture. iOS uses the native navigation bar instead. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)
