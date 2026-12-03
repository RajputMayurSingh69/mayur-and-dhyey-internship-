package com.example.mayuranddhyeyinternshipproject.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class EmeraldColorPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundGlowTopRight: Color,
    val backgroundGlowBottomLeft: Color,
    val card: Color,
    val elevatedCard: Color,
    val cardBorder: Color,
    val cardShadow: Color,
    val cardGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accent2: Color,
    val accentSoft: Color,
    val primaryButtonStart: Color,
    val primaryButtonEnd: Color,
    val primaryButtonText: Color,
    val buttonGlow: Color,
    val buttonGlowRadius: Dp,
    val takenBadgeBg: Color,
    val takenBadgeText: Color,
    val bottomNavBg: Color,
    val bottomNavBorder: Color,
    val ringTrack: Color,
    val ringBar: Color,
    val ringGlowRadius: Dp,
    val inputBackground: Color,
    val waveLineColor: Color,
    val refillWarningBg: Color,
    val refillWarningText: Color,
    val eyeComfortTint: Color,
    val cardRadius: Dp
) {
    val primaryButtonBrush: Brush = Brush.linearGradient(colors = listOf(primaryButtonStart, primaryButtonEnd))
}

val LightEmeraldPalette = EmeraldColorPalette(
    isDark = false,
    background = EmeraldLightBackground,
    backgroundGlowTopRight = EmeraldLightGlowTopRight,
    backgroundGlowBottomLeft = Color.Transparent,
    card = EmeraldLightCard,
    elevatedCard = EmeraldLightElevatedCard,
    cardBorder = EmeraldLightCardBorder,
    cardShadow = EmeraldLightCardShadow,
    cardGlow = Color.Transparent,
    textPrimary = EmeraldLightTextPrimary,
    textSecondary = EmeraldLightTextSecondary,
    textMuted = EmeraldLightTextMuted,
    accent = EmeraldLightAccent,
    accent2 = EmeraldLightAccent2,
    accentSoft = EmeraldLightAccentSoft,
    primaryButtonStart = EmeraldLightAccent,
    primaryButtonEnd = EmeraldLightAccent2,
    primaryButtonText = EmeraldLightButtonText,
    buttonGlow = EmeraldLightButtonGlow,
    buttonGlowRadius = 12.dp,
    takenBadgeBg = EmeraldLightTakenBg,
    takenBadgeText = EmeraldLightTakenText,
    bottomNavBg = EmeraldLightBottomNavBg,
    bottomNavBorder = EmeraldLightBottomNavBorder,
    ringTrack = EmeraldLightRingTrack,
    ringBar = EmeraldLightRingBar,
    ringGlowRadius = 0.dp,
    inputBackground = EmeraldLightInputBg,
    waveLineColor = EmeraldLightWaveColor,
    refillWarningBg = RefillAmberLightBg,
    refillWarningText = RefillAmberLight,
    eyeComfortTint = EyeComfortWarmOverlay,
    cardRadius = 22.dp
)

val DarkEmeraldPalette = EmeraldColorPalette(
    isDark = true,
    background = EmeraldDarkBackground,
    backgroundGlowTopRight = EmeraldDarkGlowTopRight,
    backgroundGlowBottomLeft = EmeraldDarkGlowBottomLeft,
    card = EmeraldDarkCard,
    elevatedCard = EmeraldDarkElevatedCard,
    cardBorder = EmeraldDarkCardBorder,
    cardShadow = EmeraldDarkCardShadow,
    cardGlow = EmeraldDarkCardGlow,
    textPrimary = EmeraldDarkTextPrimary,
    textSecondary = EmeraldDarkTextSecondary,
    textMuted = EmeraldDarkTextMuted,
    accent = EmeraldDarkAccent,
    accent2 = EmeraldDarkAccent2,
    accentSoft = EmeraldDarkAccentSoft,
    primaryButtonStart = EmeraldDarkAccent,
    primaryButtonEnd = EmeraldDarkAccent2,
    primaryButtonText = EmeraldDarkButtonText,
    buttonGlow = EmeraldDarkButtonGlow,
    buttonGlowRadius = 18.dp,
    takenBadgeBg = EmeraldDarkTakenBg,
    takenBadgeText = EmeraldDarkTakenText,
    bottomNavBg = EmeraldDarkBottomNavBg,
    bottomNavBorder = EmeraldDarkBottomNavBorder,
    ringTrack = EmeraldDarkRingTrack,
    ringBar = EmeraldDarkRingBar,
    ringGlowRadius = 5.dp,
    inputBackground = EmeraldDarkInputBg,
    waveLineColor = EmeraldDarkWaveColor,
    refillWarningBg = RefillAmberDarkBg,
    refillWarningText = RefillAmberDark,
    eyeComfortTint = EyeComfortWarmOverlay,
    cardRadius = 22.dp
)

val LocalMedMateColors = staticCompositionLocalOf { LightEmeraldPalette }

object MedMateColors {
    val current: EmeraldColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalMedMateColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldLightAccent,
    onPrimary = EmeraldLightButtonText,
    primaryContainer = EmeraldLightAccentSoft,
    onPrimaryContainer = EmeraldLightAccent,
    secondary = EmeraldLightAccent2,
    onSecondary = Color.White,
    secondaryContainer = EmeraldLightAccentSoft,
    onSecondaryContainer = EmeraldLightAccent,
    tertiary = EmeraldLightAccent2,
    onTertiary = EmeraldLightTextPrimary,
    background = EmeraldLightBackground,
    onBackground = EmeraldLightTextPrimary,
    surface = EmeraldLightCard,
    onSurface = EmeraldLightTextPrimary,
    surfaceVariant = EmeraldLightInputBg,
    onSurfaceVariant = EmeraldLightTextSecondary,
    outline = EmeraldLightCardBorder,
    outlineVariant = EmeraldLightBottomNavBorder,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkAccent,
    onPrimary = EmeraldDarkButtonText,
    primaryContainer = EmeraldDarkElevatedCard,
    onPrimaryContainer = EmeraldDarkAccent,
    secondary = EmeraldDarkAccent2,
    onSecondary = EmeraldDarkButtonText,
    secondaryContainer = EmeraldDarkAccentSoft,
    onSecondaryContainer = EmeraldDarkTakenText,
    tertiary = EmeraldDarkAccent2,
    onTertiary = EmeraldDarkTextPrimary,
    background = EmeraldDarkBackground,
    onBackground = EmeraldDarkTextPrimary,
    surface = EmeraldDarkCard,
    onSurface = EmeraldDarkTextPrimary,
    surfaceVariant = EmeraldDarkElevatedCard,
    onSurfaceVariant = EmeraldDarkTextSecondary,
    outline = EmeraldDarkCardBorder,
    outlineVariant = EmeraldDarkBottomNavBorder,
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF5D0005)
)

val MedMateShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MedMateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val emeraldPalette = if (darkTheme) DarkEmeraldPalette else LightEmeraldPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.LaunchedEffect(darkTheme, colorScheme.background) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = colorScheme.background.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = colorScheme.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalMedMateColors provides emeraldPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MedMateShapes,
            content = content
        )
    }
}
