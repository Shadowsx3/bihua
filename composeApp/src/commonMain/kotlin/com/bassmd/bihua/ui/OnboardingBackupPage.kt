package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.PaperWarm

/**
 * The last first-run page. It teaches the real manual backup flow: export from
 * Settings -> Data, save the file in the platform's own Files provider, then
 * import it on the new device. Nothing here uploads, signs in, watches a
 * folder, or offers an automatic backup. The primary action stays outside this
 * page so both platforms can open the real Data settings section, with Later
 * beside it.
 */
@Composable
fun OnboardingBackupPage(
    saveStep: String = "Save to iCloud Drive (recommended) or another Files location.",
) {
    val uriHandler = LocalUriHandler.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Keep it safe",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Your progress lives on this device. There is no account and no cloud sync.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PaperWarm,
            border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.18f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    "Moving to a new device",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                )
                Spacer(Modifier.height(6.dp))
                listOf(
                    "1. Open Settings → Data → Export backup.",
                    "2. $saveStep",
                    "3. Install Bihua on the new device.",
                    "4. Open Settings → Data → Import backup and choose that file.",
                ).forEach { line ->
                    Text(
                        line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkDark,
                        modifier = Modifier.padding(vertical = 3.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "The file belongs to you. Bihua never uploads it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { uriHandler.openUri("https://shadowsx3.github.io/bihua/support.html") }) {
            Text("Restore help")
        }
    }
}
