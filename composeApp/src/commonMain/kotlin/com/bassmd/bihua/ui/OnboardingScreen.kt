package com.bassmd.bihua.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush as GradientBrush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.content.StudyMode
import com.bassmd.bihua.settings.AppSettings
import com.bassmd.bihua.settings.BrushConfig
import com.bassmd.bihua.settings.DrawingTool
import com.bassmd.bihua.settings.RecallCue
import com.bassmd.bihua.settings.UserProfile
import com.bassmd.bihua.settings.currentLocalDate
import com.bassmd.bihua.ui.components.CoursePrimer
import com.bassmd.bihua.ui.components.InkMascot
import com.bassmd.bihua.ui.components.MascotMood
import com.bassmd.bihua.ui.components.PetPicker
import com.bassmd.bihua.ui.components.Pill
import com.bassmd.bihua.ui.theme.Butter
import com.bassmd.bihua.ui.theme.ButterInk
import com.bassmd.bihua.ui.theme.ButterTint
import com.bassmd.bihua.ui.theme.GuideGreen
import com.bassmd.bihua.ui.theme.InkDark
import com.bassmd.bihua.ui.theme.InkSoft
import com.bassmd.bihua.ui.theme.Lilac
import com.bassmd.bihua.ui.theme.Mint
import com.bassmd.bihua.ui.theme.PaperWarm
import com.bassmd.bihua.ui.theme.Sky
import com.bassmd.bihua.ui.theme.SkyInk
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

private const val IOS_ONBOARDING_PAGES = 8
private const val RECOMMENDED_NEW_PER_DAY = 5

/**
 * First-run pages for the iOS app: welcome, the loop, course (with the Android
 * share-progress choice), daily pace, writing feel, recall setup, pet, and the
 * local backup handoff. Every page writes its choice before Home appears, and
 * all of them can be changed later in Settings.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun IosOnboardingScreen(
    settings: AppSettings,
    profile: UserProfile,
    onDone: (AppSettings, UserProfile, Boolean) -> Unit,
    onOpenDataSettings: ((OnboardingBackup) -> Unit)? = null,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    supportsApplePencil: Boolean = true,
) {
    var page by rememberSaveable {
        mutableIntStateOf(initialPage.coerceIn(0, IOS_ONBOARDING_PAGES - 1))
    }
    var mode by remember { mutableStateOf(settings.studyMode) }
    var petId by remember { mutableStateOf(profile.petId) }
    var goal by remember { mutableStateOf(settings.dailyNewGoal.takeIf { it > 0 } ?: RECOMMENDED_NEW_PER_DAY) }
    var tool by remember { mutableStateOf(settings.brush.tool) }
    var allowFinger by remember { mutableStateOf(settings.allowFingerDrawing) }
    var shareProgress by remember { mutableStateOf(settings.shareIdenticalGlyphs) }
    var cue by remember { mutableStateOf(settings.recallCue) }
    var pronunciation by remember { mutableStateOf(settings.pronunciationPractice) }
    // Keep a custom brush when the chosen tool has not changed; a different
    // tool starts from its real factory preset, as Android does.
    val brush = remember(tool, settings.brush) {
        if (tool == settings.brush.tool) settings.brush else BrushConfig.preset(tool)
    }
    val request = OnboardingBackup(
        studyMode = mode,
        dailyNewGoal = goal,
        brush = brush,
        shareIdenticalGlyphs = shareProgress,
        recallCue = cue,
        pronunciationPractice = pronunciation,
        memoryModel = settings.memoryModel,
        desiredRetention = settings.desiredRetention,
        // iPhone has no Apple Pencil, so a restored iPad-only choice must not
        // leave a phone unable to draw.
        allowFingerDrawing = if (supportsApplePencil) allowFinger else true,
    )
    fun finish(startTour: Boolean) {
        onDone(
            request.applyTo(settings, onboarded = true),
            profile.copy(petId = petId),
            startTour,
        )
    }

    // The page content follows Dynamic Type in full. The fixed wordmark and
    // footer stay readable at accessibility sizes without eating the viewport.
    val uiDensity = LocalDensity.current
    val headerDensity = Density(uiDensity.density, uiDensity.fontScale.coerceAtMost(1.4f))
    val actionDensity = Density(uiDensity.density, uiDensity.fontScale.coerceAtMost(1.8f))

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
                    if (page < IOS_ONBOARDING_PAGES - 1) {
                        TextButton(
                            onClick = { finish(false) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Skip")
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            // Short landscape windows leave only a small page viewport. This
            // scrolls when a page is taller (pace, brush, recall) and centres
            // when it fits. A fixed min-height box measured the page against
            // the viewport and clipped the headline with no scroll range on a
            // landscape phone.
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
                        0 -> IosWelcomePage()
                        1 -> IosLoopPage()
                        2 -> IosCoursePage(
                            selected = mode,
                            onSelect = { mode = it },
                            shareProgress = shareProgress,
                            onShareChange = { shareProgress = it },
                        )
                        3 -> IosPacePage(
                            mode = mode,
                            goal = goal,
                            onGoal = { goal = it },
                        )
                        4 -> IosBrushPage(
                            tool = tool,
                            onTool = { tool = it },
                            allowFinger = allowFinger,
                            onAllowFinger = { allowFinger = it },
                            supportsApplePencil = supportsApplePencil,
                        )
                        5 -> IosRecallPage(
                            mode = mode,
                            cue = cue,
                            onCue = { cue = it },
                            pronunciation = pronunciation,
                            onPronunciation = { pronunciation = it },
                        )
                        6 -> IosPetPage(petId = petId, onSelect = { petId = it })
                        else -> OnboardingBackupPage()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(IOS_ONBOARDING_PAGES) { index ->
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
                        if (page < IOS_ONBOARDING_PAGES - 1) {
                            page += 1
                        } else if (onOpenDataSettings != null) {
                            onOpenDataSettings(request)
                        } else {
                            finish(false)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = InkDark),
                ) {
                    Text(
                        if (page < IOS_ONBOARDING_PAGES - 1) "Continue" else "Open Data settings",
                        textAlign = TextAlign.Center,
                    )
                }
                if (page == IOS_ONBOARDING_PAGES - 1) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        TextButton(
                            onClick = { finish(false) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("Later")
                        }
                        TextButton(
                            onClick = { finish(true) },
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
private fun IosWelcomePage() {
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
private fun IosLoopPage() {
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
        Pill("Your study data stays on this device", Sky.copy(alpha = 0.35f))
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IosCoursePage(
    selected: StudyMode,
    onSelect: (StudyMode) -> Unit,
    shareProgress: Boolean,
    onShareChange: (Boolean) -> Unit,
) {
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
                            StudyMode.SIMPLIFIED -> "Simplified characters · pinyin readings · HSK"
                            StudyMode.TRADITIONAL -> "Traditional characters · pinyin readings · HSK"
                            StudyMode.JAPANESE -> "Kanji (Chinese characters) · kana (Japanese syllabaries)"
                            StudyMode.KOREAN -> "Hangul (Korean alphabet) · Hanja (Chinese characters)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        CoursePrimer(mode = selected)
        Spacer(Modifier.height(12.dp))
        Surface(
            onClick = { onShareChange(!shareProgress) },
            shape = RoundedCornerShape(18.dp),
            color = if (shareProgress) ButterTint(0.45f) else PaperWarm,
            border = BorderStroke(
                1.dp,
                if (shareProgress) Butter else InkSoft.copy(alpha = 0.18f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Share progress across scripts" },
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Share progress across scripts",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkDark,
                    )
                    Text(
                        "Characters you already know stay learned in every script. " +
                            "Turn this on if you plan to study more than one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                }
                Checkbox(
                    checked = shareProgress,
                    onCheckedChange = { onShareChange(it) },
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IosPacePage(
    mode: StudyMode,
    goal: Int,
    onGoal: (Int) -> Unit,
) {
    val average = when (goal) {
        5 -> 65
        10 -> 85
        15 -> 100
        else -> 110
    }
    val busy = when (goal) {
        5 -> 80
        10 -> 110
        15 -> 130
        else -> 150
    }
    val accent = when (goal) {
        5 -> Mint
        10 -> Sky
        15 -> Butter
        else -> Lilac
    }
    val courseSize = courseSize(mode)
    val yearTotal = min(goal * 365, courseSize)
    val monthsToFinish = ceil(courseSize / (goal * 30.0)).toInt().coerceAtLeast(1)
    val today = remember { currentLocalDate() }
    val oneYear = remember(today) { today.plus(1, DateTimeUnit.YEAR) }
    val finishDate = remember(today, monthsToFinish) {
        today.plus(monthsToFinish, DateTimeUnit.MONTH)
    }
    var reviews by remember { mutableStateOf(false) }
    val goals = remember(goal) { (listOf(5, 10, 15, 20) + goal).distinct().sorted() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "How many new characters a day?",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "A smaller pace means fewer reviews later. Five a day is the recommended " +
                "start. You can change it in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            goals.forEach { value ->
                val selected = goal == value
                Surface(
                    onClick = { onGoal(value) },
                    shape = CircleShape,
                    color = if (selected) accent.copy(alpha = 0.38f) else PaperWarm,
                    border = BorderStroke(
                        1.dp,
                        if (selected) accent else InkSoft.copy(alpha = 0.18f),
                    ),
                    modifier = Modifier.semantics {
                        contentDescription = "$value new characters a day"
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$value", style = MaterialTheme.typography.titleSmall, color = InkDark)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PaperWarm,
            border = BorderStroke(1.dp, InkSoft.copy(alpha = 0.18f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Your projection",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                        modifier = Modifier.weight(1f),
                    )
                    Pill(modeShortName(mode), accent.copy(alpha = 0.24f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProjectionPill(
                        label = "Characters",
                        selected = !reviews,
                        accent = accent,
                        onClick = { reviews = false },
                    )
                    ProjectionPill(
                        label = "Reviews",
                        selected = reviews,
                        accent = accent,
                        onClick = { reviews = true },
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (reviews) {
                            "~$average / day"
                        } else if (monthsToFinish <= 12) {
                            "${grouped(courseSize)} by ${monthLabel(finishDate)}"
                        } else {
                            "${grouped(yearTotal)} by ${monthLabel(oneYear)}"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkDark,
                        modifier = Modifier.weight(1f),
                    )
                    if (!reviews && monthsToFinish <= 12) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = "Course complete within a year",
                            tint = ButterInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Pill(
                        if (reviews) "busy $busy" else "$goal new / day",
                        accent.copy(alpha = 0.32f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (reviews) {
                    ReviewProjectionChart(
                        goal = goal,
                        average = average,
                        busy = busy,
                        accent = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp),
                    )
                } else {
                    CharacterProjectionChart(
                        goal = goal,
                        courseSize = courseSize,
                        accent = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp),
                    )
                }
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        monthDayLabel(today),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (reviews) {
                            monthDayLabel(today.plus(3, DateTimeUnit.MONTH))
                        } else {
                            monthLabel(oneYear)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (reviews) {
                "The load grows over the first months. The first weeks are much lighter."
            } else {
                "Steady practice, with no missed days. Breaks add time."
            },
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProjectionPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) accent.copy(alpha = 0.38f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (selected) accent else InkSoft.copy(alpha = 0.18f),
        ),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkDark)
        }
    }
}

@Composable
private fun CharacterProjectionChart(
    goal: Int,
    courseSize: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val months = 12
    val values = remember(goal, courseSize) {
        List(months) { month ->
            min(goal * 30 * (month + 1), courseSize).toFloat()
        }
    }
    val axisColor = InkSoft.copy(alpha = 0.35f)
    val paper = PaperWarm
    val starFill = Butter
    val starOutline = InkDark.copy(alpha = 0.55f)
    Canvas(
        modifier = modifier.semantics {
            contentDescription =
                if (values.last() >= courseSize) {
                    "At $goal new characters a day, the course is complete in " +
                        "${values.indexOfFirst { it >= courseSize } + 1} months. " +
                        "The course has ${grouped(courseSize)} characters."
                } else {
                    "At $goal new characters a day, about ${grouped(values.last().toInt())} " +
                        "characters in a year. The course has ${grouped(courseSize)} characters."
                }
        },
    ) {
        val top = 4.dp.toPx()
        val bottom = size.height - 2.dp.toPx()
        val usable = bottom - top
        val maxValue = courseSize.toFloat().coerceAtLeast(1f)
        val stepX = size.width / (months - 1)
        val points = values.mapIndexed { index, value ->
            Offset(
                x = index * stepX,
                y = bottom - usable * (value / maxValue),
            )
        }
        val area = Path().apply {
            moveTo(points.first().x, bottom)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, bottom)
            close()
        }
        drawPath(
            path = area,
            brush = GradientBrush.verticalGradient(
                listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.02f)),
            ),
        )
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = line,
            color = accent,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawLine(
            color = axisColor,
            start = Offset(0f, top),
            end = Offset(size.width, top),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(6.dp.toPx(), 6.dp.toPx()),
            ),
        )
        drawCircle(color = paper, radius = 5.dp.toPx(), center = points.last())
        drawCircle(color = accent, radius = 3.5.dp.toPx(), center = points.last())
        val finishIndex = values.indexOfFirst { it >= courseSize }
        if (finishIndex >= 0) {
            val center = points[finishIndex]
            val outer = 8.dp.toPx()
            val inner = outer * 0.45f
            drawCircle(color = paper, radius = outer + 2.dp.toPx(), center = center)
            val star = Path()
            repeat(10) { index ->
                val radius = if (index % 2 == 0) outer else inner
                val angle = -PI / 2.0 + index * PI / 5.0
                val x = center.x + cos(angle).toFloat() * radius
                val y = center.y + sin(angle).toFloat() * radius
                if (index == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, color = starFill)
            drawPath(star, color = starOutline, style = Stroke(width = 1.dp.toPx()))
        }
    }
}

@Composable
private fun ReviewProjectionChart(
    goal: Int,
    average: Int,
    busy: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val weeks = 12
    val values = remember(goal, average, busy) {
        List(weeks) { week ->
            val t = week / (weeks - 1f)
            val ramp = 1f - exp(-3.2f * t)
            val base = goal + (average - goal) * ramp
            val wave = sin(PI * t).toFloat()
            val hump = (busy - average) * wave * wave * 1.6f
            (base + hump).coerceAtMost(busy.toFloat())
        }
    }
    val axisColor = InkSoft.copy(alpha = 0.35f)
    Canvas(
        modifier = modifier.semantics {
            contentDescription =
                "Projected review load for $goal new characters a day. " +
                    "About $average reviews a day, busy days around $busy."
        },
    ) {
        val maxValue = busy * 1.08f
        val gap = 4.dp.toPx()
        val barWidth = (size.width - gap * (weeks - 1)) / weeks
        values.forEachIndexed { index, value ->
            val height = size.height * (value / maxValue)
            drawRoundRect(
                color = accent.copy(alpha = 0.86f),
                topLeft = Offset(index * (barWidth + gap), size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f),
            )
        }
        val averageY = size.height * (1f - average / maxValue)
        drawLine(
            color = axisColor,
            start = Offset(0f, averageY),
            end = Offset(size.width, averageY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(6.dp.toPx(), 6.dp.toPx()),
            ),
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IosBrushPage(
    tool: DrawingTool,
    onTool: (DrawingTool) -> Unit,
    allowFinger: Boolean,
    onAllowFinger: (Boolean) -> Unit,
    supportsApplePencil: Boolean,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Pick a writing feel",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Four real brushes. Each keeps its own width and taper, and you can " +
                "tune them later in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        DrawingTool.entries.forEach { value ->
            val selected = tool == value
            val accent = toolAccent(value)
            Surface(
                onClick = { onTool(value) },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) accent.copy(alpha = 0.24f) else PaperWarm,
                border = BorderStroke(
                    1.dp,
                    if (selected) accent else InkSoft.copy(alpha = 0.18f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .semantics { contentDescription = "${value.label} brush" },
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(value.label, style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Text(
                            when (value) {
                                DrawingTool.INK -> "A brush: light hairs, heavy press."
                                DrawingTool.PEN -> "A crisp pen with a steady line."
                                DrawingTool.PENCIL -> "Soft graphite with a little grain."
                                DrawingTool.MARKER -> "A flat, wide marker."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PaperWarm,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(96.dp)
                            .height(44.dp),
                    ) {
                        BrushPreview(value, Modifier.fillMaxSize())
                    }
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = GuideGreen,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (supportsApplePencil) {
            Text(
                "How do you want to draw?",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "On iPad you can draw with a finger or Apple Pencil. Turn the finger " +
                    "off to keep palm marks away; you can change this later in Settings.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            ChoiceCard(
                title = "Finger or Apple Pencil",
                subtitle = "Both draw. Best for quick notes and two-handed use.",
                selected = allowFinger,
                onClick = { onAllowFinger(true) },
                contentDescription = "Allow finger drawing",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            ChoiceCard(
                title = "Apple Pencil only",
                subtitle = "Ignore finger touches while drawing.",
                selected = !allowFinger,
                onClick = { onAllowFinger(false) },
                contentDescription = "Apple Pencil only",
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            // No choice exists on iPhone, so show a note rather than a control
            // that cannot do anything.
            Text(
                "Draw with a finger",
                style = MaterialTheme.typography.titleSmall,
                color = InkDark,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "iPhone does not support Apple Pencil, so finger drawing is always on. " +
                    "Nothing to set up here.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun BrushPreview(tool: DrawingTool, modifier: Modifier = Modifier) {
    val preset = remember(tool) { BrushConfig.preset(tool) }
    val color = when (tool) {
        DrawingTool.INK -> InkDark
        DrawingTool.PEN -> SkyInk
        DrawingTool.PENCIL -> InkSoft
        DrawingTool.MARKER -> Lilac
    }
    Canvas(modifier) {
        val steps = 48
        val points = (0..steps).map { index ->
            val t = index / steps.toFloat()
            Offset(
                x = size.width * (0.10f + 0.80f * t),
                y = size.height * (0.50f + 0.16f * sin(t * PI * 2f).toFloat()),
            )
        }
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val width = when (tool) {
            DrawingTool.INK -> preset.maxWidthDp * 0.62f
            DrawingTool.PEN -> 1.8f
            DrawingTool.PENCIL -> 2.1f
            DrawingTool.MARKER -> 7.2f
        }.dp.toPx()
        drawPath(
            path = path,
            color = color.copy(alpha = if (tool == DrawingTool.PENCIL) 0.62f else 0.90f),
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun IosRecallPage(
    mode: StudyMode,
    cue: RecallCue,
    onCue: (RecallCue) -> Unit,
    pronunciation: Boolean,
    onPronunciation: (Boolean) -> Unit,
) {
    val examples = cueExample(mode)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Set up your reviews",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Two choices. Change them later.",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PaperWarm)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text("Practice", style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(
                "What each review asks you to do.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            ChoiceCard(
                title = "Drawing",
                subtitle = "Write the character.",
                selected = !pronunciation,
                onClick = { onPronunciation(false) },
                contentDescription = "Draw only",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            ChoiceCard(
                title = "Drawing + reading",
                subtitle = "Adds reading reviews.",
                selected = pronunciation,
                onClick = { onPronunciation(true) },
                contentDescription = "Draw and read",
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PaperWarm)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text("Before you write", style = MaterialTheme.typography.titleSmall, color = InkDark)
            Text(
                "The character stays hidden.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // The recommended cue leads, like Android, so the default is
                // the first choice the eye lands on.
                val cues = listOf(RecallCue.MEANING_READING) +
                    RecallCue.entries.filter { it != RecallCue.MEANING_READING }
                cues.forEach { value ->
                    CueChip(
                        title = value.label,
                        selected = cue == value,
                        recommended = value == RecallCue.MEANING_READING,
                        onClick = { onCue(value) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Sky.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = SkyInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Example", style = MaterialTheme.typography.labelSmall, color = InkSoft)
                        Text(
                            when (cue) {
                                RecallCue.MEANING_READING -> "${examples.meaning} · ${examples.reading}"
                                RecallCue.MEANING -> examples.meaning
                                RecallCue.READING -> examples.reading
                                RecallCue.WORD -> examples.word
                                RecallCue.MIXED -> "Varies by review"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                        Text(
                            cue.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CueChip(
    title: String,
    selected: Boolean,
    recommended: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) Mint.copy(alpha = 0.24f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (selected) GuideGreen else InkSoft.copy(alpha = 0.18f),
        ),
        modifier = Modifier.semantics { contentDescription = "Cue: $title" },
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = InkDark)
            if (recommended) {
                Spacer(Modifier.width(6.dp))
                Pill("Recommended", Mint.copy(alpha = 0.38f))
            }
            if (selected) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = GuideGreen,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ChoiceCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Mint.copy(alpha = 0.24f) else PaperWarm,
        border = BorderStroke(
            1.dp,
            if (selected) GuideGreen else InkSoft.copy(alpha = 0.18f),
        ),
        modifier = modifier.semantics { this.contentDescription = contentDescription },
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkSoft)
            }
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = GuideGreen,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun IosPetPage(petId: String, onSelect: (String) -> Unit) {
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

private data class CueExample(
    val meaning: String,
    val reading: String,
    val word: String,
)

private fun cueExample(mode: StudyMode): CueExample = when (mode) {
    StudyMode.SIMPLIFIED, StudyMode.TRADITIONAL ->
        CueExample(meaning = "to learn", reading = "xué", word = "xuéshēng · student")
    StudyMode.JAPANESE ->
        CueExample(meaning = "mountain", reading = "やま", word = "いわやま · rocky mountain")
    StudyMode.KOREAN ->
        CueExample(meaning = "mountain", reading = "산", word = "화산 (hwasan) · volcano")
}

private fun modeShortName(mode: StudyMode): String = when (mode) {
    StudyMode.SIMPLIFIED -> "Simplified"
    StudyMode.TRADITIONAL -> "Traditional"
    StudyMode.JAPANESE -> "Japanese"
    StudyMode.KOREAN -> "Korean"
}

private fun toolAccent(tool: DrawingTool): Color = when (tool) {
    DrawingTool.INK -> Mint
    DrawingTool.PEN -> Sky
    DrawingTool.PENCIL -> Butter
    DrawingTool.MARKER -> Lilac
}

private fun courseSize(mode: StudyMode): Int = when (mode) {
    StudyMode.SIMPLIFIED -> 3180
    StudyMode.TRADITIONAL -> 3163
    StudyMode.JAPANESE -> 2286
    StudyMode.KOREAN -> 2239
}

private fun grouped(value: Int): String {
    val text = value.toString()
    return text.reversed().chunked(3).joinToString(",").reversed()
}

private val MonthShort = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun monthLabel(date: LocalDate): String =
    "${MonthShort[date.monthNumber - 1]} ${date.year}"

private fun monthDayLabel(date: LocalDate): String =
    "${MonthShort[date.monthNumber - 1]} ${date.day}"
