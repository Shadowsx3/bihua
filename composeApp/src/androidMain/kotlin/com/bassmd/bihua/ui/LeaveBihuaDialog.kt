package com.bassmd.bihua.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** The one place where the Home desk asks before closing the app. */
@Composable
fun LeaveBihuaDialog(
    onStay: () -> Unit,
    onLeave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStay,
        title = { Text("Leave Bihua?") },
        text = {
            Text(
                "Your progress is saved on this device. You can pick up where you left off next time.",
            )
        },
        confirmButton = {
            TextButton(onClick = onLeave) { Text("Leave") }
        },
        dismissButton = {
            TextButton(onClick = onStay) { Text("Stay") }
        },
    )
}
