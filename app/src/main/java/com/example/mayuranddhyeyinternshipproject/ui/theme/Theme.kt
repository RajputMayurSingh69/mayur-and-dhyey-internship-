package com.example.mayuranddhyeyinternshipproject.ui.theme

import android.app.Activity
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Spacing and geometry tokens matching MedMate_App_Animated_UI.html.
 */
object MedMateSpacing {
    val ScreenHorizontal: Dp = 18.dp
    val CardInner: Dp = 18.dp
    val SectionTop: Dp = 20.dp
    val SectionBottom: Dp = 10.dp
    val CardRadius: Dp = 24.dp
    val ButtonRadius: Dp = 18.dp
    val ButtonHeight: Dp = 52.dp
    val FieldRadius: Dp = 18.dp
    val FieldHeight: Dp = 58.dp
    val IconTileSize: Dp = 48.dp
    val IconTileRadius: Dp = 16.dp
    val NavTotalHeight: Dp = 86.dp
    val NavCurveHeight: Dp = 70.dp
    val NavOrbSize: Dp = 44.dp
}

/**
 * Centralized animation timings matching MedMate_App_Animated_UI.html (light, native, 300-350ms nav).
 */
object MedMateMotion {
    const val ACCORDION_EXPAND_MS = 450
    const val ACCORDION_COLLAPSE_MS = 360
    const val ACCORDION_FADE_DELAY_MS = 50
    const val ACCORDION_CHILD_STAGGER_MS = 55
    const val NAV_PUSH_MS = 320
    const val NAV_TAB_CROSSFADE_MS = 220
    const val SHARED_ELEMENT_MS = 450
    const val RING_SWEEP_MS = 1100
    const val COUNT_UP_MS = 900
    const val ECG_LOOP_MS = 2800
    const val BUTTON_SHEEN_LOOP_MS = 3600
    const val HERO_SHEEN_LOOP_MS = 5500
    const val ORB_PULSE_LOOP_MS = 2600
    const val FAB_PULSE_LOOP_MS = 2400
    const val LIQUID_NAV_SPRING_MS = 520
    const val BAR_GROW_MS = 1000
    const val BAR_STAGGER_MS = 75
    const val QUOTA_BAR_MS = 800
    const val CONFETTI_MS = 1050
    const val SHIMMER_LOOP_MS = 1400
    const val FEEDBACK_CHECK_MS = 1500
    const val REDUCED_FEEDBACK_MS = 150
}

/**
 * CompositionLocal indicating whether ambient/decorative motion should be disabled
 * (system "Remove animations" setting or active Battery Saver).
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * CompositionLocal indicating whether the host Activity/Lifecycle is resumed & visible.
 * Infinite decorative animations must only run when LocalAnimationsActive.current && !LocalReducedMotion.current.
 */
val LocalAnimationsActive = staticCompositionLocalOf { true }

fun isReducedMotionPreferred(context: Context): Boolean {
    val animatorScaleZero = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (_: Exception) {
        false
    }
    val powerSave = try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isPowerSaveMode == true
    } catch (_: Exception) {
        false
    }
    return animatorScaleZero || powerSave
}

/**
 * Complete semantic color and gradient palette for Light and Dark MedMate UI
 * matching MedMate_App_Animated_UI.html CSS variables verbatim.
 */
@Immutable
data class EmeraldColorPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundEnd: Color,
    val backgroundGlowTopRight: Color,
    val backgroundGlowBottomLeft: Color,
    val card: Color,
    val innerCard: Color,
    val elevatedCard: Color,
    val cardBorder: Color,
    val cardShadow: Color,
    val cardGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accent2: Color,
    val violetAccent: Color,
    val accentSoft: Color,
    val primaryButtonStart: Color,
    val primaryButtonMid: Color,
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
    val refillWarningBorder: Color,
    val refillWarningText: Color,
    val dangerColor: Color,
    val dangerBg: Color,
    val eyeComfortTint: Color,
    val cardRadius: Dp
) {
    /**
     * 120-degree Emerald -> Teal linear gradient cached once per palette (zero per-frame allocation).
     */
    val primaryButtonBrush: Brush = Brush.linearGradient(
        colors = listOf(primaryButtonStart, primaryButtonEnd)
    )

    /**
     * Backward-compatible alias kept clean as cached card surface brush.
     */
    val heroAuroraBrush: Brush = Brush.verticalGradient(listOf(card, card))

    /**
     * Cached screen backdrop gradient (#EEF8F4 -> #E2F1EB in light, #061310 -> #0B201B in dark).
     */
    val backgroundBrush: Brush = Brush.verticalGradient(listOf(background, backgroundEnd))
}

val LightEmeraldPalette = EmeraldColorPalette(
    isDark = false,
    background = EmeraldLightBgStart,
    backgroundEnd = EmeraldLightBgEnd,
    backgroundGlowTopRight = EmeraldLightGlowTopRight,
    backgroundGlowBottomLeft = EmeraldLightGlowBottomLeft,
    card = EmeraldLightCard,
    innerCard = EmeraldLightCard2,
    elevatedCard = EmeraldLightElevatedCard,
    cardBorder = EmeraldLightCardBorder,
    cardShadow = EmeraldLightCardShadow,
    cardGlow = Color.Transparent,
    textPrimary = EmeraldLightTextPrimary,
    textSecondary = EmeraldLightTextSecondary,
    textMuted = EmeraldLightTextMuted,
    accent = EmeraldLightAccent,
    accent2 = MedMateTeal,
    violetAccent = MedMatePrimary,
    accentSoft = EmeraldLightAccentSoft,
    primaryButtonStart = MedMatePrimary,
    primaryButtonMid = MedMatePrimary,
    primaryButtonEnd = MedMateTeal,
    primaryButtonText = EmeraldLightButtonText,
    buttonGlow = EmeraldLightButtonGlow,
    buttonGlowRadius = 0.dp,
    takenBadgeBg = EmeraldLightTakenBg,
    takenBadgeText = EmeraldLightTakenText,
    bottomNavBg = EmeraldLightBottomNavBg,
    bottomNavBorder = EmeraldLightBottomNavBorder,
    ringTrack = EmeraldLightRingTrack,
    ringBar = MedMatePrimary,
    ringGlowRadius = 0.dp,
    inputBackground = EmeraldLightInputBg,
    waveLineColor = MedMatePrimary,
    refillWarningBg = EmeraldLightWarnBg,
    refillWarningBorder = EmeraldLightWarnLine,
    refillWarningText = MedMateWarnText,
    dangerColor = MedMateDangerLight,
    dangerBg = MedMateDangerLightBg,
    eyeComfortTint = EyeComfortWarmOverlay,
    cardRadius = MedMateSpacing.CardRadius
)

val DarkEmeraldPalette = EmeraldColorPalette(
    isDark = true,
    background = EmeraldDarkBgStart,
    backgroundEnd = EmeraldDarkBgEnd,
    backgroundGlowTopRight = EmeraldDarkGlowTopRight,
    backgroundGlowBottomLeft = EmeraldDarkGlowBottomLeft,
    card = EmeraldDarkCard,
    innerCard = EmeraldDarkCard2,
    elevatedCard = EmeraldDarkElevatedCard,
    cardBorder = EmeraldDarkCardBorder,
    cardShadow = EmeraldDarkCardShadow,
    cardGlow = Color.Transparent,
    textPrimary = EmeraldDarkTextPrimary,
    textSecondary = EmeraldDarkTextSecondary,
    textMuted = EmeraldDarkTextMuted,
    accent = EmeraldDarkAccent,
    accent2 = MedMateTeal,
    violetAccent = MedMateGlow,
    accentSoft = EmeraldDarkAccentSoft,
    primaryButtonStart = MedMatePrimary,
    primaryButtonMid = MedMatePrimary,
    primaryButtonEnd = MedMateTeal,
    primaryButtonText = EmeraldDarkButtonText,
    buttonGlow = EmeraldDarkButtonGlow,
    buttonGlowRadius = 0.dp,
    takenBadgeBg = EmeraldDarkTakenBg,
    takenBadgeText = EmeraldDarkTakenText,
    bottomNavBg = EmeraldDarkBottomNavBg,
    bottomNavBorder = EmeraldDarkBottomNavBorder,
    ringTrack = EmeraldDarkRingTrack,
    ringBar = MedMateGlow,
    ringGlowRadius = 0.dp,
    inputBackground = EmeraldDarkInputBg,
    waveLineColor = MedMateGlow,
    refillWarningBg = EmeraldDarkWarnBg,
    refillWarningBorder = EmeraldDarkWarnLine,
    refillWarningText = MedMateWarn,
    dangerColor = MedMateDangerDark,
    dangerBg = MedMateDangerDarkBg,
    eyeComfortTint = EyeComfortWarmOverlay,
    cardRadius = MedMateSpacing.CardRadius
)

val LocalMedMateColors = staticCompositionLocalOf { LightEmeraldPalette }

object MedMateColors {
    val current: EmeraldColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalMedMateColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = MedMatePrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightAccentSoft,
    onPrimaryContainer = MedMatePrimary,
    secondary = MedMateTeal,
    onSecondary = Color.White,
    secondaryContainer = EmeraldLightAccentSoft,
    onSecondaryContainer = MedMatePrimary,
    tertiary = MedMateTealDark,
    onTertiary = Color.White,
    background = EmeraldLightBgStart,
    onBackground = EmeraldLightTextPrimary,
    surface = EmeraldLightCard,
    onSurface = EmeraldLightTextPrimary,
    surfaceVariant = EmeraldLightInputBg,
    onSurfaceVariant = EmeraldLightTextSecondary,
    outline = EmeraldLightCardBorder,
    outlineVariant = EmeraldLightBottomNavBorder,
    error = MedMateDangerLight,
    onError = Color.White,
    errorContainer = MedMateDangerLightBg,
    onErrorContainer = MedMateDangerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MedMateGlow,
    onPrimary = Color(0xFF061310),
    primaryContainer = EmeraldDarkCard2,
    onPrimaryContainer = MedMateGlow,
    secondary = MedMateTeal,
    onSecondary = Color.White,
    secondaryContainer = EmeraldDarkCard2,
    onSecondaryContainer = MedMateGlow,
    tertiary = MedMateRingEnd,
    onTertiary = Color(0xFF061310),
    background = EmeraldDarkBgStart,
    onBackground = EmeraldDarkTextPrimary,
    surface = EmeraldDarkCard,
    onSurface = EmeraldDarkTextPrimary,
    surfaceVariant = EmeraldDarkCard2,
    onSurfaceVariant = EmeraldDarkTextSecondary,
    outline = EmeraldDarkCardBorder,
    outlineVariant = EmeraldDarkBottomNavBorder,
    error = MedMateDangerDark,
    onError = Color(0xFF3A1717),
    errorContainer = MedMateDangerDarkBg,
    onErrorContainer = MedMateDangerDark
)

val MedMateShapes = Shapes(
    small = RoundedCornerShape(MedMateSpacing.IconTileRadius),
    medium = RoundedCornerShape(MedMateSpacing.ButtonRadius),
    large = RoundedCornerShape(MedMateSpacing.CardRadius),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MedMateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val targetPalette = if (darkTheme) DarkEmeraldPalette else LightEmeraldPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val themeSpec = androidx.compose.animation.core.tween<Color>(durationMillis = 450)
    val animBg by androidx.compose.animation.animateColorAsState(targetPalette.background, themeSpec, label = "themeBg")
    val animBgEnd by androidx.compose.animation.animateColorAsState(targetPalette.backgroundEnd, themeSpec, label = "themeBgEnd")
    val animCard by androidx.compose.animation.animateColorAsState(targetPalette.card, themeSpec, label = "themeCard")
    val animInnerCard by androidx.compose.animation.animateColorAsState(targetPalette.innerCard, themeSpec, label = "themeInnerCard")
    val animElevatedCard by androidx.compose.animation.animateColorAsState(targetPalette.elevatedCard, themeSpec, label = "themeElevatedCard")
    val animTextPrimary by androidx.compose.animation.animateColorAsState(targetPalette.textPrimary, themeSpec, label = "themeInk")
    val animTextSecondary by androidx.compose.animation.animateColorAsState(targetPalette.textSecondary, themeSpec, label = "themeMuted")
    val animNavBg by androidx.compose.animation.animateColorAsState(targetPalette.bottomNavBg, themeSpec, label = "themeNavBg")
    val animInputBg by androidx.compose.animation.animateColorAsState(targetPalette.inputBackground, themeSpec, label = "themeField")

    val emeraldPalette = remember(
        darkTheme,
        animBg,
        animBgEnd,
        animCard,
        animInnerCard,
        animElevatedCard,
        animTextPrimary,
        animTextSecondary,
        animNavBg,
        animInputBg
    ) {
        targetPalette.copy(
            background = animBg,
            backgroundEnd = animBgEnd,
            card = animCard,
            innerCard = animInnerCard,
            elevatedCard = animElevatedCard,
            textPrimary = animTextPrimary,
            textSecondary = animTextSecondary,
            bottomNavBg = animNavBg,
            inputBackground = animInputBg
        )
    }

    var reducedMotion by remember(context) { mutableStateOf(isReducedMotionPreferred(context)) }
    var animationsActive by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    animationsActive = true
                    reducedMotion = isReducedMotionPreferred(context)
                }
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_DESTROY -> {
                    animationsActive = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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

    val globalTapGlow = com.example.mayuranddhyeyinternshipproject.ui.motion.rememberEmeraldTapGlow(onPrimary = false)
    CompositionLocalProvider(
        LocalMedMateColors provides emeraldPalette,
        LocalReducedMotion provides reducedMotion,
        LocalAnimationsActive provides animationsActive,
        androidx.compose.foundation.LocalIndication provides globalTapGlow
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MedMateShapes,
            content = content
        )
    }
}
