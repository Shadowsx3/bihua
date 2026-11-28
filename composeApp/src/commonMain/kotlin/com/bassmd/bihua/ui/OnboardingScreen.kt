package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.UserProfile
import com.bassmd.bihua.ui.components.InkMascot
import com.bassmd.bihua.ui.components.MascotMood
import com.bassmd.bihua.ui.components.PetPicker
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky

/**
 * First-run pages for the iOS app. Five small pages: welcome, how the loop
 * works, course, pet, and keeping a local backup. The choices are saved before
 * Home appears, and the learner can change all of them later in Settings.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun IosOnboardingScreen(
    settings: AppSettings,
    profile: UserProfile,
    onDone: (AppSettings, UserProfile, Boolean) -> Unit,
    onOpenDataSettings: ((OnboardingBackup) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var mode by remember { mutableStateOf(settings.studyMode) }
    var petId by remember { mutableStateOf(profile.petId) }
    val pages = 5
    // The page content follows Dynamic Type in full. The fixed wordmark and
    // footer stay readable at accessibility sizes without eating the viewport.
    val uiDensity = LocalDensity.current
    val headerDensity = Density(uiDensity.density, uiDensity.fontScale.coerceAtMost(1.4f))
    val actionDensity = Density(uiDensity.density, uiDensity.fontScale.coerceAtMost(1.8f))
    val backup = OnboardingBackup(
        studyMode = mode,
        dailyNewGoal = settings.dailyNewGoal,
        brush = settings.brush,
        shareIdenticalGlyphs = settings.shareIdenticalGlyphs,
        recallCue = settings.recallCue,
        pronunciationPractice = settings.pronunciationPractice,
        memoryModel = settings.memoryModel,
        desiredRetention = settings.desiredRetention,
        allowFingerDrawing = settings.allowFingerDrawing,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompositionLocalProvider(LocalDensity provides headerDensity) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Bihua 筆畫",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.weight(1f))
                    if (page < pages - 1) {
                        TextButton(
                            onClick = { onDone(settings.copy(onboarded = true), profile, false) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Skip")
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            // Short landscape windows leave only a small page viewport. This
            // scrolls when a page is taller (the welcome page and the rule
            // list both are) and centres when it fits. A fixed min-height box
            // measured the page against the viewport and clipped the headline
            // with no scroll range on a landscape phone.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when (page) {
                        0 -> WelcomePage()
                        1 -> LoopPage()
                        2 -> CoursePage(selected = mode, onSelect = { mode = it })
                        3 -> PetPage(petId = petId, onSelect = { petId = it })
                        else -> OnboardingBackupPage()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(pages) { index ->
                    Box(
                        Modifier
                            .size(if (index == page) 22.dp else 7.dp, 7.dp)
                            .clip(CircleShape)
                            .background(if (index == page) Mint else InkSoft.copy(alpha = 0.25f)),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            CompositionLocalProvider(LocalDensity provides actionDensity) {
                Button(
                    onClick = {
                        if (page < pages - 1) {
                            page += 1
                        } else if (onOpenDataSettings != null) {
                            onOpenDataSettings(backup)
                        } else {
                            onDone(
                                settings.copy(onboarded = true, studyMode = mode),
                                profile.copy(petId = petId),
                                false,
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                ) {
                    Text(
                        if (page < pages - 1) "Continue" else "Open Data settings",
                        textAlign = TextAlign.Center,
                    )
                }
                if (page == pages - 1) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        TextButton(
                            onClick = {
                                onDone(
                                    settings.copy(onboarded = true, studyMode = mode),
                                    profile.copy(petId = petId),
                                    false,
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Later")
                        }
                        TextButton(
                            onClick = {
                                onDone(
                                    settings.copy(onboarded = true, studyMode = mode),
                                    profile.copy(petId = petId),
                                    true,
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Take the tour")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        InkMascot(
            size = 150.dp,
            mood = MascotMood.HAPPY,
            sparkle = true,
            withBrush = true,
        )
        Spacer(Modifier.height(22.dp))
        Text(
            "Write it. Keep it.",
            style = MaterialTheme.typography.displayMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "A calm, offline notebook for Chinese, Japanese, and Korean characters. " +
                "No account, no ads, and no one else reading your progress.",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LoopPage() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "A cue. Your hand. A schedule.",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        listOf(
            "See a meaning and a reading.",
            "Write the character on paper-like ink.",
            "Reveal the reference and grade honestly.",
            "The schedule brings it back before it fades.",
        ).forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Mint))
                Spacer(Modifier.width(10.dp))
                Text(line, style = MaterialTheme.typography.bodyLarge, color = InkDark)
            }
        }
        Spacer(Modifier.height(14.dp))
        Pill("Everything stays on this device", Sky.copy(alpha = 0.35f))
    }
}

@Composable
private fun CoursePage(selected: StudyMode, onSelect: (StudyMode) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "What are you studying?",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Each script keeps its own schedule. You can switch later.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        StudyMode.entries.forEach { mode ->
            Surface(
                onClick = { onSelect(mode) },
                shape = RoundedCornerShape(16.dp),
                color = if (mode == selected) Sky.copy(alpha = 0.30f) else PaperWarm,
                border = BorderStroke(
                    width = if (mode == selected) 2.dp else 1.dp,
                    color = if (mode == selected) Sky else InkSoft.copy(alpha = 0.18f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                    Text(mode.label, style = MaterialTheme.typography.titleSmall, color = InkDark)
                    Text(
                        when (mode) {
                            StudyMode.SIMPLIFIED -> "Simplified Chinese · HSK"
                            StudyMode.TRADITIONAL -> "Traditional Chinese · TOCFL"
                            StudyMode.JAPANESE -> "Japanese kanji · kana"
                            StudyMode.KOREAN -> "Korean Hangul · Hanja"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
            }
        }
    }
}

@Composable
private fun PetPage(petId: String, onSelect: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Choose your Mò",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Twelve drawn looks. No photo, no name, no permissions.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        PetPicker(selectedId = petId, onSelect = onSelect)
    }
}
