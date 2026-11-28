package com.bassmd.bihua.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bassmd.bihua.diagnostics.CrashEntry
import com.bassmd.bihua.diagnostics.CrashInfo
import com.bassmd.bihua.diagnostics.CrashLog
import com.bassmd.bihua.support.ReportFacts
import com.bassmd.bihua.ui.ReportComposerScreen
import com.bassmd.bihua.ui.ReportDraftState
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.PaperWarm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Android host for the shared report composer. It keeps the real crash file
 * attachment, the clipboard, and the Android share intent, while the fields,
 * exact preview, and honest Send wording come from commonMain.
 */
@Composable
fun ReportSheet(
    course: String,
    crash: CrashEntry?,
    onDismiss: () -> Unit,
    onCrashConsumed: () -> Unit,
    draftState: ReportDraftState? = null,
) {
    val context = LocalContext.current
    var crashText by remember(crash?.file?.name) { mutableStateOf<String?>(null) }
    var crashLoaded by remember(crash?.file?.name) { mutableStateOf(crash == null) }

    LaunchedEffect(crash?.file?.name) {
        crashText = withContext(Dispatchers.IO) { crash?.let { CrashLog.read(it) } }
        crashLoaded = true
    }

    fun crashed(body: String): Boolean =
        crash != null && body.contains("\nCrash log:\n")

    fun consumeCrash(body: String) {
        if (crashed(body)) {
            CrashLog.delete(crash)
            onCrashConsumed()
        }
    }

    fun copy(body: String): Boolean {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        val copied = runCatching {
            clipboard?.setPrimaryClip(ClipData.newPlainText("Bihua report", body))
        }.isSuccess
        if (copied) consumeCrash(body)
        return copied
    }

    fun share(subject: String, body: String): Boolean {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(send, "Send report")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val opened = runCatching { context.startActivity(chooser) }.isSuccess
        if (opened) consumeCrash(body)
        return opened
    }

    val facts = remember(course) {
        val meta = CrashInfo.current()
        ReportFacts(
            versionName = meta.versionName,
            versionCode = meta.versionCode.toLong(),
            debug = meta.debug,
            platform = "Android ${meta.androidRelease} (SDK ${meta.sdkInt})",
            device = meta.device,
            course = course,
            locale = meta.locale,
            whenIso = meta.whenIso,
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val wide = maxWidth >= 700.dp
            Surface(
                modifier = Modifier
                    .fillMaxWidth(if (wide) 0.72f else 0.97f)
                    .widthIn(max = 820.dp)
                    .fillMaxHeight(0.94f)
                    .navigationBarsPadding(),
                shape = RoundedCornerShape(28.dp),
                color = PaperWarm,
                shadowElevation = 8.dp,
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Text(
                        "Send a report",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark,
                    )
                    Spacer(Modifier.height(4.dp))
                    if (!crashLoaded) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        ReportComposerScreen(
                            facts = facts,
                            course = course,
                            onSend = ::share,
                            onCopy = ::copy,
                            onClose = onDismiss,
                            crashText = crashText,
                            draftState = draftState,
                        )
                    }
                }
            }
        }
    }
}
