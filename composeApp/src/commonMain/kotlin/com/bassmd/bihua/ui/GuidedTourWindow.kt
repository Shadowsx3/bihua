package com.bassmd.bihua.ui

import androidx.compose.runtime.Composable

/**
 * Hosts the tour in a platform window. Android uses a transparent dialog so
 * TalkBack sees only the tour, not the controls behind the scrim. iOS keeps the
 * in-place overlay; its modal accessibility handling already covers the tour.
 *
 * [onBack] receives the system back gesture. Android needs it because a dialog
 * owns the back dispatcher while it is up, so a handler inside the content
 * never sees the event.
 */
@Composable
expect fun TourWindow(onBack: () -> Unit, content: @Composable () -> Unit)
