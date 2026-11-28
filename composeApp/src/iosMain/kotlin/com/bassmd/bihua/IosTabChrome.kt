package com.bassmd.bihua

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The native tab bar owns the real frame, including the iOS 26 floating pill.
 * The Swift shell reports the clearance that is not already in the child safe
 * area, and the shared list screens add it below their last row. The value is a
 * Compose state object so a rotation or AX resize reflows the lists.
 */
object IosTabChrome {
    var bottomClearance: Dp by mutableStateOf(0.dp)
        private set

    fun setBottomClearance(points: Double) {
        bottomClearance = points.coerceIn(0.0, 200.0).dp
    }
}

/** Called from `BihuaTabBarController.applyContentClearance` in points. */
fun setTabBarClearance(points: Double) {
    IosTabChrome.setBottomClearance(points)
}
