package com.example.mayuranddhyeyinternshipproject.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import kotlinx.coroutines.delay

/**
 * Exact easing curves extracted from MedMate_App_Animated_UI.html (<style> & <script>).
 */
object MedMateEasings {
    val Decelerate = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)   // .screen, .rv, .acc-body, .ring, .bar .fl
    val Bounce = CubicBezierEasing(0.3f, 1.4f, 0.6f, 1f)       // .bounce, .fab
    val SpringPop = CubicBezierEasing(0.3f, 1.3f, 0.6f, 1f)    // .sw, .cb, .dialog, .toast, .day
    val TabPop = CubicBezierEasing(0.3f, 1.5f, 0.6f, 1f)       // .chip.on, .tab.on .ico, .day.sel b
    val SegSlide = CubicBezierEasing(0.3f, 1.2f, 0.6f, 1f)     // .seg .ind
    val Confetti = CubicBezierEasing(0.15f, 0.7f, 0.3f, 1f)    // @keyframes confFly
}

/**
 * Reusable trigger controller for horizontal validation shake (@keyframes shake: 400ms).
 */
class ShakeController {
    internal var triggerCount by mutableIntStateOf(0)
        private set

    fun trigger() {
        triggerCount += 1
    }
}

@Composable
fun rememberShakeController(): ShakeController = remember { ShakeController() }

/**
 * Applies the HTML validation shake (-6, +6, -4, +3, 0 dp over 400ms) using GPU translationX only.
 */
fun Modifier.shakeOnTrigger(controller: ShakeController): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(controller.triggerCount) {
        if (controller.triggerCount <= 0 || reducedMotion) return@LaunchedEffect
        val dp = density.density
        offsetX.snapTo(0f)
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 400
                (-6f * dp) at 80
                (6f * dp) at 160
                (-4f * dp) at 240
                (3f * dp) at 320
                0f at 400
            }
        )
    }

    graphicsLayer { translationX = offsetX.value }
}

/**
 * Reusable trigger controller for celebratory tap bounce (@keyframes bounce: 0.9 -> 1.06 -> 1.0, 500ms).
 */
class BounceController {
    internal var triggerCount by mutableIntStateOf(0)
        private set

    fun trigger() {
        triggerCount += 1
    }
}

@Composable
fun rememberBounceController(): BounceController = remember { BounceController() }

/**
 * Applies the HTML bounce scale pop using GPU graphicsLayer only.
 */
fun Modifier.bounceOnTrigger(controller: BounceController): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val scale = remember { Animatable(1f) }

    LaunchedEffect(controller.triggerCount) {
        if (controller.triggerCount <= 0 || reducedMotion) return@LaunchedEffect
        scale.snapTo(0.90f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = keyframes {
                durationMillis = 500
                1.06f at 300 using MedMateEasings.Bounce
                1f at 500
            }
        )
    }

    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/**
 * GPU-only press-scale helper (.btn:active / .iconbtn:active) with optional click handling.
 */
fun Modifier.pressScale(
    pressed: Boolean,
    targetScale: Float = 0.96f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) targetScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Clickable press-scale wrapper for icon tiles / rows without adding layout overhead.
 */
fun Modifier.bounceClickable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    targetScale: Float = 0.94f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    this
        .pressScale(pressed = pressed && enabled, targetScale = targetScale)
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

/**
 * Staggered first-appearance screen reveal matching HTML `.rv` / `enter()`:
 * translateY(16dp) -> 0, scale(0.985) -> 1, alpha(0) -> 1, stagger 60 + i*55ms, decelerate easing.
 * Uses rememberSaveable so items animate ONCE when a screen opens and NEVER re-fade while scrolling.
 */
@Composable
fun ScreenRevealItem(
    index: Int,
    modifier: Modifier = Modifier,
    slideUpDp: Dp = 16.dp,
    startScale: Float = 0.985f,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val slidePx = with(LocalDensity.current) { slideUpDp.toPx() }
    var alreadyShown by rememberSaveable { mutableStateOf(false) }
    val skipAnim = reducedMotion || alreadyShown

    val progress = remember { Animatable(if (skipAnim) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (skipAnim) {
            progress.snapTo(1f)
            alreadyShown = true
        } else {
            delay((40 + index.coerceAtMost(8) * 55).toLong())
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = MedMateEasings.Decelerate)
            )
            alreadyShown = true
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = slidePx * (1f - p)
            val s = startScale + (1f - startScale) * p
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

/**
 * Gentle floating vertical motion matching `@keyframes floatY` (4s loop),
 * strictly gated by LocalAnimationsActive && !LocalReducedMotion.
 */
fun Modifier.floatingMotion(
    amplitudeDp: Dp = 6.dp,
    durationMs: Int = 3600
): Modifier = composed {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val ampPx = with(LocalDensity.current) { amplitudeDp.toPx() }
    val offsetYState = if (animate) {
        val inf = rememberInfiniteTransition(label = "floatY")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = -ampPx,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs / 2, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "floatYVal"
        )
    } else {
        null
    }
    graphicsLayer { translationY = offsetYState?.value ?: 0f }
}

/**
 * Lifecycle- and reduced-motion-gated pulsing indicator dot (ZERO recomposition per frame).
 */
@Composable
fun PulseDot(
    color: Color = MedMateTeal,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val scaleState = if (animate) {
        val inf = rememberInfiniteTransition(label = "pulseDot")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseDotScale"
        )
    } else {
        null
    }
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = scaleState?.value ?: 1f
                scaleX = s
                scaleY = s
            }
            .background(color, CircleShape)
    )
}
