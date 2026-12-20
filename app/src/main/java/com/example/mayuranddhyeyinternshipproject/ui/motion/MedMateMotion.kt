package com.example.mayuranddhyeyinternshipproject.ui.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiBurst
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.components.CountUpText
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.PulseDot
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateSpacing
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.pow

/**
 * Root-provided ConfettiController so any screen or button can trigger celebratory
 * bursts at tapped screen coordinates without duplicating Canvas overlays.
 */
val LocalConfettiController = staticCompositionLocalOf<ConfettiController?> { null }

/**
 * Centralized zero-recomposition MedMate motion engine (60/120 FPS).
 * All continuous animations return State<Float> read STRICTLY inside drawWithCache / graphicsLayer.
 */
object MedMateMotionSpecs {
    val SmoothDecel = CubicBezierEasing(0.2f, 0.85f, 0.2f, 1.0f)
    val OvershootSpring = spring<Float>(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
    val PressSpring = spring<Float>(dampingRatio = 0.70f, stiffness = Spring.StiffnessMedium)
    val TabBounceEasing = CubicBezierEasing(0.3f, 1.5f, 0.6f, 1.0f)

    /** Liquid wave overshoot curve: 1 + 2.70158*(p-1)^3 + 1.70158*(p-1)^2 */
    val WaveOvershootEasing = Easing { fraction ->
        val p = fraction.coerceIn(0f, 1f)
        val t = p - 1f
        1f + 2.70158f * t.pow(3) + 1.70158f * t.pow(2)
    }

    const val MESH_LOOP_MS = 16000
    const val THEME_COLOR_MS = 450
    const val WARM_FILTER_MS = 550
    const val NAV_FADE_MS = 220
    const val NAV_SLIDE_MS = 320
    const val LIQUID_WAVE_MS = 420
    const val ORB_GLOW_LOOP_MS = 2600
    const val ORB_ICON_BOUNCE_MS = 480
    const val FAB_SLIDE_MS = 340
    const val FAB_PING_LOOP_MS = 2400
    const val SHEEN_LOOP_MS = 3800
    const val CONIC_SPIN_MS = 5000
    const val SPARKLE_LOOP_MS = 3200
    const val SPARKLE_STAGGER_MS = 600
    const val RADAR_PING_MS = 1400
    const val RADAR_PING_OFFSET_MS = 700
    const val ACCORDION_MS = 380
    const val CHEVRON_SPRING_MS = 420
    const val COUNT_UP_MS = 780
    const val FLIP_MS = 480
    const val SHAKE_MS = 400
    const val DIALOG_BACKDROP_MS = 300
    const val TOAST_AUTO_DISMISS_MS = 2400L
    const val SHARED_MORPH_MS = 450
}

/**
 * Single root-level animated Mesh Gradient background.
 * Deferred State<Float> read STRICTLY inside drawWithCache -> onDrawBehind:
 * ZERO recompositions per frame and cached radial gradient brushes.
 */
@Composable
fun MedMateMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val palette = MedMateColors.current
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val phaseState: State<Float> = if (animate) {
        val inf = rememberInfiniteTransition(label = "meshDrift")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotionSpecs.MESH_LOOP_MS, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "meshPhase"
        )
    } else {
        remember { mutableStateOf(0.2f) }
    }

    val a1 = if (palette.isDark) 0.13f else 0.20f
    val a2 = if (palette.isDark) 0.09f else 0.16f
    val a3 = if (palette.isDark) 0.09f else 0.14f
    val bgBrush = palette.backgroundBrush

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val r1 = maxOf(w, h) * 0.56f
                val r2 = maxOf(w, h) * 0.52f
                val r3 = maxOf(w, h) * 0.58f
                val c1x = w * 0.15f
                val c1y = h * 0.10f
                val c2x = w * 0.90f
                val c2y = h * 0.30f
                val c3x = w * 0.40f
                val c3y = h * 0.95f
                val blob1 = Brush.radialGradient(
                    colors = listOf(MedMateTeal.copy(alpha = a1), Color.Transparent),
                    center = Offset.Zero,
                    radius = r1
                )
                val blob2 = Brush.radialGradient(
                    colors = listOf(MedMateGlow.copy(alpha = a2), Color.Transparent),
                    center = Offset.Zero,
                    radius = r2
                )
                val blob3 = Brush.radialGradient(
                    colors = listOf(MedMatePrimary.copy(alpha = a3), Color.Transparent),
                    center = Offset.Zero,
                    radius = r3
                )
                onDrawBehind {
                    val p = phaseState.value
                    withTransform({
                        translate(left = c1x + w * 0.22f * p, top = c1y + h * 0.12f * p)
                    }) { drawCircle(brush = blob1, radius = r1, center = Offset.Zero) }
                    withTransform({
                        translate(left = c2x - w * 0.24f * p, top = c2y + h * 0.14f * p)
                    }) { drawCircle(brush = blob2, radius = r2, center = Offset.Zero) }
                    withTransform({
                        translate(left = c3x - w * 0.18f * p, top = c3y - h * 0.18f * p)
                    }) { drawCircle(brush = blob3, radius = r3, center = Offset.Zero) }
                }
            },
        content = content
    )
}

/**
 * Zero-lag translucent glass card modifier (NO .blur()).
 * Light mode: white @ 0.90f alpha; Dark mode: #0D221D @ 0.86f alpha.
 * Crisp 1dp emerald-tinted border + subtle cached top-edge inner rim highlight.
 */
fun Modifier.emeraldGlassCard(
    isDark: Boolean,
    cornerRadius: Dp = MedMateSpacing.CardRadius
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val fill = if (isDark) Color(0xDB0D221D) else Color(0xE6FFFFFF)
    val borderCol = if (isDark) Color(0x2434D399) else Color(0x140F2620)
    val rimAlpha = if (isDark) 0.10f else 0.72f
    return this
        .clip(shape)
        .background(fill, shape)
        .border(1.dp, borderCol, shape)
        .drawWithCache {
            val strokePx = 1.dp.toPx()
            val insetPx = strokePx
            val radiusPx = (cornerRadius.toPx() - insetPx).coerceAtLeast(0f)
            val rimBrush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = rimAlpha), Color.Transparent),
                startY = 0f,
                endY = size.height * 0.22f
            )
            val rimStyle = Stroke(width = strokePx)
            onDrawWithContent {
                drawContent()
                drawRoundRect(
                    brush = rimBrush,
                    topLeft = Offset(insetPx, insetPx),
                    size = Size(
                        (size.width - insetPx * 2f).coerceAtLeast(0f),
                        (size.height - insetPx * 2f).coerceAtLeast(0f)
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = rimStyle
                )
            }
        }
}

/**
 * Focus halo + crisp 1.5dp teal border (#14B8A6) for text inputs (zero .blur()).
 */
fun Modifier.emeraldFocusHalo(
    focused: Boolean,
    cornerRadius: Dp = MedMateSpacing.FieldRadius
): Modifier = composed {
    val borderAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = MedMateMotionSpecs.SmoothDecel),
        label = "focusHaloAlpha"
    )
    this.drawWithCache {
        val r = cornerRadius.toPx()
        val haloStroke = Stroke(width = 4.dp.toPx())
        val innerStroke = Stroke(width = 1.5.dp.toPx())
        onDrawWithContent {
            drawContent()
            val a = borderAlpha
            if (a > 0.01f) {
                drawRoundRect(
                    color = MedMateTeal.copy(alpha = 0.20f * a),
                    cornerRadius = CornerRadius(r, r),
                    style = haloStroke
                )
                drawRoundRect(
                    color = MedMateTeal.copy(alpha = a),
                    cornerRadius = CornerRadius(r, r),
                    style = innerStroke
                )
            }
        }
    }
}

/**
 * Reusable validation horizontal shake (-7, +7, -4, +3, 0 dp over 400ms) using GPU translationX only.
 */
fun Modifier.horizontalShake(
    trigger: Int
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger <= 0 || reducedMotion) return@LaunchedEffect
        val dp = density.density
        offsetX.snapTo(0f)
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = MedMateMotionSpecs.SHAKE_MS
                (-7f * dp) at 75
                (7f * dp) at 155
                (-4f * dp) at 240
                (3f * dp) at 320
                0f at MedMateMotionSpecs.SHAKE_MS
            }
        )
    }

    graphicsLayer { translationX = offsetX.value }
}

/**
 * Tactile press scale + expanding EmeraldTapGlow indication + light haptic feedback.
 * Uses interactionSource.collectIsPressedAsState() read strictly inside graphicsLayer
 * (ZERO raw pointerInput scroll conflicts).
 */
fun Modifier.bouncyPress(
    pressedScale: Float = 0.96f,
    enabled: Boolean = true,
    onPrimary: Boolean = false,
    haptic: Boolean = true,
    role: Role = Role.Button,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val hapticFeedback = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = MedMateMotionSpecs.PressSpring,
        label = "bouncyPressScale"
    )
    val indication = rememberEmeraldTapGlow(onPrimary = onPrimary)
    this
        .graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
        }
        .clickable(
            interactionSource = interactionSource,
            indication = indication,
            enabled = enabled,
            role = role,
            onClick = {
                if (haptic) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
}

/**
 * Diagonal -20° translucent white sheen sweep (3800ms loop with resting pause).
 * Deferred State<Float> read ONLY inside onDrawWithContent: ZERO recomposition per frame.
 */
fun Modifier.shimmerSheen(
    enabled: Boolean = true
): Modifier = composed {
    val animate = enabled && LocalAnimationsActive.current && !LocalReducedMotion.current
    if (!animate) return@composed this

    val inf = rememberInfiniteTransition(label = "btnSheenLoop")
    val fracState = inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = MedMateMotionSpecs.SHEEN_LOOP_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenFrac"
    )

    this.drawWithCache {
        val bandW = size.width * 0.36f
        val overshootH = size.height * 1.8f
        val sheenBrush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.34f), Color.Transparent),
            startX = 0f,
            endX = bandW
        )
        onDrawWithContent {
            drawContent()
            val frac = fracState.value
            if (frac >= 0.56f) {
                val localP = ((frac - 0.56f) / 0.44f).coerceIn(0f, 1f)
                val x = -bandW * 1.4f + (size.width + bandW * 2.8f) * localP
                withTransform({
                    translate(left = x, top = -size.height * 0.4f)
                    rotate(degrees = -20f, pivot = Offset(bandW / 2f, overshootH / 2f))
                }) {
                    drawRect(brush = sheenBrush, size = Size(bandW, overshootH))
                }
            }
        }
    }
}

/**
 * Rotating conic-gradient border (5000ms linear spin).
 * Deferred State<Float> read ONLY inside onDrawWithContent: ZERO recomposition per frame.
 */
fun Modifier.conicGlowBorder(
    cornerRadius: Dp = 24.dp,
    strokeWidth: Dp = 1.6.dp
): Modifier = composed {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val angleState: State<Float> = if (animate) {
        val inf = rememberInfiniteTransition(label = "conicBorderSpin")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotionSpecs.CONIC_SPIN_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "conicAngle"
        )
    } else {
        remember { mutableStateOf(40f) }
    }

    this.drawWithCache {
        val radiusPx = cornerRadius.toPx()
        val strokePx = strokeWidth.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val sweepBrush = Brush.sweepGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.68f to Color.Transparent,
                0.80f to MedMateGlow.copy(alpha = 0.85f),
                0.92f to Color.Transparent,
                1.00f to Color.Transparent
            ),
            center = center
        )
        val strokeStyle = Stroke(width = strokePx)
        onDrawWithContent {
            drawContent()
            withTransform({
                rotate(degrees = angleState.value, pivot = center)
            }) {
                drawRoundRect(
                    brush = sweepBrush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = strokeStyle
                )
            }
        }
    }
}

/**
 * Deferred scale State<Float> for focused input leading icons (1.0f -> 1.1f over 300ms).
 */
@Composable
fun rememberFocusedIconScaleState(focused: Boolean): State<Float> {
    val reducedMotion = LocalReducedMotion.current
    return animateFloatAsState(
        targetValue = if (focused && !reducedMotion) 1.1f else 1f,
        animationSpec = tween(durationMillis = 300, easing = MedMateMotionSpecs.SmoothDecel),
        label = "focusedIconScale"
    )
}

@Composable
fun rememberFocusedIconScale(focused: Boolean): Float = rememberFocusedIconScaleState(focused).value

/**
 * 5 tiny floating emerald sparkle dots drifting upward in Home header (ZERO recomposition per frame).
 */
@Composable
fun HeaderSparkleDots(
    modifier: Modifier = Modifier
) {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    if (!animate) return
    val inf = rememberInfiniteTransition(label = "headerSparkles")
    val states = List(5) { idx ->
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = MedMateMotionSpecs.SPARKLE_LOOP_MS,
                    delayMillis = idx * MedMateMotionSpecs.SPARKLE_STAGGER_MS,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "spark_$idx"
        )
    }

    Canvas(modifier = modifier.fillMaxWidth().height(64.dp)) {
        val xStops = floatArrayOf(0.10f, 0.28f, 0.46f, 0.64f, 0.82f)
        val yStops = floatArrayOf(0.56f, 0.72f, 0.50f, 0.74f, 0.54f)
        val dotRadiusBase = 3.dp.toPx()
        val drift = 40.dp.toPx()
        for (idx in 0 until 5) {
            val f = states[idx].value
            val alpha = if (f < 0.40f) (f / 0.40f) * 0.80f else (1f - (f - 0.40f) / 0.60f) * 0.80f
            val scale = 0.4f + 0.6f * f
            val cy = size.height * yStops[idx] - drift * f
            drawCircle(
                color = MedMateGlow.copy(alpha = alpha.coerceIn(0f, 1f)),
                radius = dotRadiusBase * scale,
                center = Offset(size.width * xStops[idx], cy)
            )
        }
    }
}

/**
 * 2 staggered expanding emerald radar pulse rings (ZERO recomposition per frame).
 */
@Composable
fun RadarPulseRings(
    active: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MedMateTeal,
    durationMs: Int = MedMateMotionSpecs.RADAR_PING_MS,
    offsetMs: Int = MedMateMotionSpecs.RADAR_PING_OFFSET_MS
) {
    val animate = active && LocalAnimationsActive.current && !LocalReducedMotion.current
    if (!animate) return

    val inf = rememberInfiniteTransition(label = "radarPulse")
    val p1State = inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar1"
    )
    val p2State = inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, delayMillis = offsetMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar2"
    )

    Canvas(modifier = modifier) {
        val baseR = size.minDimension / 2f
        val stroke = Stroke(width = 2.dp.toPx())
        val p1 = p1State.value
        drawCircle(
            color = color.copy(alpha = ((1f - p1) * 0.7f).coerceIn(0f, 1f)),
            radius = baseR * (0.6f + 0.9f * p1),
            style = stroke
        )
        val p2 = p2State.value
        drawCircle(
            color = color.copy(alpha = ((1f - p2) * 0.7f).coerceIn(0f, 1f)),
            radius = baseR * (0.6f + 0.9f * p2),
            style = stroke
        )
    }
}

/**
 * Crisp 35ms + (index.coerceAtMost(10) * 42ms) entrance reveal using GPU graphicsLayer only.
 * Uses rememberSaveable so LazyColumn items animate only on first appearance.
 */
@Composable
fun StaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val slidePx = with(LocalDensity.current) { 14.dp.toPx() }
    var alreadyShown by rememberSaveable { mutableStateOf(false) }
    val skipAnim = reducedMotion || alreadyShown
    val progress = remember { Animatable(if (skipAnim) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (skipAnim) {
            progress.snapTo(1f)
            alreadyShown = true
        } else {
            delay((35 + index.coerceAtMost(10) * 42).toLong())
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = MedMateMotionSpecs.SmoothDecel)
            )
            alreadyShown = true
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = slidePx * (1f - p)
            val s = 0.985f + 0.015f * p
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

/**
 * Smooth accordion card: animateContentSize(tween(380, SmoothDecel)) + 34dp circular
 * mint chevron rotating 0° -> 180° (420ms spring) and filling emerald gradient when expanded.
 */
@Composable
fun SmoothAccordionCard(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val resolvedAccent = accentColor ?: palette.accent

    val chevronRotationState = animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) {
            tween(150)
        } else {
            tween(durationMillis = MedMateMotionSpecs.CHEVRON_SPRING_MS, easing = MedMateMotionSpecs.TabBounceEasing)
        },
        label = "smoothAccordionChevron"
    )
    val chevronTint by animateColorAsState(
        targetValue = if (expanded) Color.White else palette.accent,
        animationSpec = tween(220),
        label = "smoothAccordionTint"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = MedMateSpacing.CardRadius)
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 120 else MedMateMotionSpecs.ACCORDION_MS,
                    easing = MedMateMotionSpecs.SmoothDecel
                )
            )
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .bouncyPress(pressedScale = 0.985f, haptic = true, onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                if (icon != null) {
                    IconTile(
                        icon = icon,
                        tint = resolvedAccent,
                        containerColor = if (accentColor != null) resolvedAccent.copy(alpha = 0.12f) else palette.inputBackground,
                        tilted = expanded
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .then(
                        if (expanded) {
                            Modifier.background(palette.primaryButtonBrush, CircleShape)
                        } else {
                            Modifier
                                .background(palette.inputBackground, CircleShape)
                                .border(1.dp, palette.cardBorder, CircleShape)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = title,
                    tint = chevronTint,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotationState.value }
                )
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.cardBorder)
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

/**
 * Vertical flip-in numeric display (translateY -13dp -> 0, scale 0.92 -> 1, 480ms).
 */
@Composable
fun FlipNumberText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(1f) }
    var initialized by remember { mutableIntStateOf(0) }

    LaunchedEffect(text) {
        if (initialized == 0 || reducedMotion) {
            initialized = 1
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(MedMateMotionSpecs.FLIP_MS, easing = MedMateMotionSpecs.SmoothDecel))
        }
    }

    Text(
        text = text,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = 0.35f + 0.65f * p
            translationY = -13.dp.toPx() * (1f - p)
            val s = 0.92f + 0.08f * p
            scaleX = s
            scaleY = s
        }
    )
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    style: TextStyle = MaterialTheme.typography.displayLarge,
    color: Color = MedMateColors.current.textPrimary
) = CountUpText(targetValue = targetValue, modifier = modifier, prefix = prefix, suffix = suffix, style = style, color = color)

@Composable
fun ConfettiOverlay(
    controller: ConfettiController,
    modifier: Modifier = Modifier
) = ConfettiBurst(controller = controller, modifier = modifier)

/**
 * Animated dialog wrapper: 300ms backdrop fade + spring dialog scale (0.84f -> 1f), zero blur.
 */
@Composable
fun AnimatedMedMateDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val backdropAlpha by animateFloatAsState(
        targetValue = if (visible) 0.45f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else MedMateMotionSpecs.DIALOG_BACKDROP_MS),
        label = "dialogBackdropAlpha"
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF061310).copy(alpha = backdropAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = if (reducedMotion) {
                    fadeIn(tween(140))
                } else {
                    scaleIn(
                        initialScale = 0.84f,
                        animationSpec = MedMateMotionSpecs.OvershootSpring
                    ) + fadeIn(tween(240, easing = MedMateMotionSpecs.SmoothDecel))
                },
                exit = scaleOut(targetScale = 0.88f, animationSpec = tween(160)) + fadeOut(tween(150))
            ) {
                Surface(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(26.dp),
                    color = palette.elevatedCard,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    shadowElevation = 10.dp,
                    tonalElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        content = content
                    )
                }
            }
        }
    }
}

@Immutable
data class MedMateToastPayload(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

object MedMateToastController {
    private val _payload = MutableStateFlow<MedMateToastPayload?>(null)
    val payload: StateFlow<MedMateToastPayload?> = _payload.asStateFlow()

    fun show(
        msg: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        _payload.value = MedMateToastPayload(
            message = msg,
            actionLabel = actionLabel,
            onAction = onAction
        )
    }

    fun clear() {
        _payload.value = null
    }
}

@Composable
fun MedMateFloatingToastHost(
    modifier: Modifier = Modifier
) {
    val payload by MedMateToastController.payload.collectAsState()
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current

    LaunchedEffect(payload) {
        if (payload != null && payload!!.message.isNotBlank()) {
            val timeout = if (payload?.actionLabel != null) 4200L else MedMateMotionSpecs.TOAST_AUTO_DISMISS_MS
            delay(timeout)
            MedMateToastController.clear()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = payload != null && !payload!!.message.isBlank(),
            enter = if (reducedMotion) {
                fadeIn(tween(150))
            } else {
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { 90 }
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = tween(280, easing = MedMateMotionSpecs.SmoothDecel)
                ) + fadeIn(tween(240))
            },
            exit = slideOutVertically(tween(200), targetOffsetY = { 70 }) +
                scaleOut(targetScale = 0.95f) +
                fadeOut(tween(160))
        ) {
            val current = payload
            Surface(
                shape = CircleShape,
                color = palette.elevatedCard,
                border = BorderStroke(1.dp, palette.cardBorder),
                shadowElevation = 6.dp,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PulseDot(color = MedMateTeal, size = 10.dp)
                    Text(
                        text = current?.message.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!current?.actionLabel.isNullOrBlank() && current?.onAction != null) {
                        Text(
                            text = current.actionLabel.orEmpty(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = palette.accent,
                            modifier = Modifier
                                .clip(CircleShape)
                                .bouncyPress(pressedScale = 0.92f, onClick = {
                                    current.onAction.invoke()
                                    MedMateToastController.clear()
                                })
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
