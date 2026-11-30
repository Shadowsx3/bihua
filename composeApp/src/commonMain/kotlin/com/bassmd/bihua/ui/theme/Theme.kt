package com.bassmd.bihua.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.bassmd.bihua.settings.ThemeMode

private val LightColors = lightColorScheme(
    primary = SkyDeep,
    onPrimary = LightPalette.paperWarm,
    primaryContainer = Color(0xFFD6ECF7),
    onPrimaryContainer = LightPalette.inkDark,
    secondary = Lilac,
    onSecondary = LightPalette.inkDark,
    secondaryContainer = Color(0xFFEADFF6),
    onSecondaryContainer = LightPalette.inkDark,
    tertiary = Mint,
    onTertiary = LightPalette.inkDark,
    tertiaryContainer = Color(0xFFD7F0E5),
    onTertiaryContainer = LightPalette.inkDark,
    background = LightPalette.paper,
    onBackground = LightPalette.inkDark,
    surface = LightPalette.paper,
    onSurface = LightPalette.inkDark,
    surfaceVariant = Color(0xFFE9EBD9),
    onSurfaceVariant = LightPalette.inkSoft,
    surfaceContainerLowest = Color(0xFFFFFCF1),
    surfaceContainerLow = LightPalette.paper,
    surfaceContainer = LightPalette.paperWarm,
    surfaceContainerHigh = Color(0xFFEDEAD6),
    surfaceContainerHighest = Color(0xFFE5E2CC),
    outline = OutlineWarm,
    outlineVariant = Color(0xFFDDE1C9),
    error = RoseDeep,
    onError = LightPalette.paperWarm,
    errorContainer = Color(0xFFFFE2E8),
    onErrorContainer = RoseDeep,
)

private val DarkColors = darkColorScheme(
    primary = SkyLight,
    onPrimary = Color(0xFF0B1A20),
    primaryContainer = Color(0xFF1E3C4C),
    onPrimaryContainer = Color(0xFFD6ECF7),
    secondary = Lilac,
    onSecondary = Color(0xFF1A1224),
    secondaryContainer = Color(0xFF392B4A),
    onSecondaryContainer = DarkPalette.inkDark,
    tertiary = Mint,
    onTertiary = Color(0xFF0C2017),
    tertiaryContainer = Color(0xFF214536),
    onTertiaryContainer = DarkPalette.inkDark,
    background = DarkPalette.paper,
    onBackground = DarkPalette.inkDark,
    surface = DarkPalette.paper,
    onSurface = DarkPalette.inkDark,
    surfaceVariant = Color(0xFF2A372E),
    onSurfaceVariant = DarkPalette.inkSoft,
    surfaceContainerLowest = Color(0xFF0B110C),
    surfaceContainerLow = DarkPalette.paper,
    surfaceContainer = DarkPalette.paperWarm,
    surfaceContainerHigh = Color(0xFF202C23),
    surfaceContainerHighest = Color(0xFF29372D),
    outline = OutlineNight,
    outlineVariant = Color(0xFF2F3D33),
    error = RoseLight,
    onError = Color(0xFF2A0D14),
    errorContainer = Color(0xFF4B202A),
    onErrorContainer = Color(0xFFFFD9E1),
)

private val BihuaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun BihuaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(
        LocalBihuaPalette provides if (dark) DarkPalette else LightPalette,
        // The interface is English and has no RTL layout. Keep it LTR on an
        // Arabic or Hebrew phone instead of mirroring navigation, charts, and
        // the tour spotlight into an unreviewed layout.
        LocalLayoutDirection provides LayoutDirection.Ltr,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = BihuaTypography,
            shapes = BihuaShapes,
            content = content,
        )
    }
}
