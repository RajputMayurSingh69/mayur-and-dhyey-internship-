package com.example.mayuranddhyeyinternshipproject.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * Global bioluminescent emerald tap-glow IndicationNodeFactory (420ms).
 * Renders BOTH an expanding radial glow AND a thin expanding shockwave ring from the exact
 * PressInteraction.Press coordinate. Pure DrawModifierNode: ZERO recomposition and ZERO
 * pointerInput conflict with LazyColumn scrolling.
 */
class EmeraldTapGlowIndication(
    private val color: Color = Color(0xFF14B8A6),
    private val ringColor: Color = Color(0xFF2EE59D),
    private val maxAlpha: Float = 0.28f,
    private val durationMs: Int = 420
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return EmeraldTapGlowNode(interactionSource, color, ringColor, maxAlpha, durationMs)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EmeraldTapGlowIndication) return false
        return color == other.color &&
            ringColor == other.ringColor &&
            maxAlpha == other.maxAlpha &&
            durationMs == other.durationMs
    }

    override fun hashCode(): Int {
        var result = color.hashCode()
        result = 31 * result + ringColor.hashCode()
        result = 31 * result + maxAlpha.hashCode()
        result = 31 * result + durationMs
        return result
    }
}

private class EmeraldTapGlowNode(
    private val interactionSource: InteractionSource,
    private val glowColor: Color,
    private val ringColor: Color,
    private val maxAlpha: Float,
    private val durationMs: Int
) : Modifier.Node(), DrawModifierNode {

    private var pressPosition: Offset = Offset.Zero
    private val radiusFraction = Animatable(0f)
    private val alphaFraction = Animatable(0f)
    private var radiusJob: Job? = null
    private var alphaJob: Job? = null

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        pressPosition = interaction.pressPosition
                        radiusJob?.cancel()
                        alphaJob?.cancel()
                        radiusJob = launch {
                            radiusFraction.snapTo(0.08f)
                            radiusFraction.animateTo(
                                targetValue = 1.0f,
                                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                            )
                        }
                        alphaJob = launch {
                            alphaFraction.snapTo(1f)
                            alphaFraction.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> {
                        alphaJob?.cancel()
                        alphaJob = launch {
                            alphaFraction.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val a = alphaFraction.value
        val rFrac = radiusFraction.value
        if (a <= 0.01f || rFrac <= 0.01f) return

        val center = if (pressPosition == Offset.Unspecified) {
            Offset(size.width / 2f, size.height / 2f)
        } else {
            pressPosition
        }
        val maxRadius = maxOf(
            hypot(center.x, center.y),
            hypot(size.width - center.x, center.y),
            hypot(center.x, size.height - center.y),
            hypot(size.width - center.x, size.height - center.y)
        ).coerceAtLeast(24f) * 1.12f

        val radius = (maxRadius * rFrac).coerceAtLeast(1f)
        val peak = glowColor.copy(alpha = (maxAlpha * a).coerceIn(0f, 1f))
        val mid = glowColor.copy(alpha = (maxAlpha * a * 0.40f).coerceIn(0f, 1f))
        val ringAlpha = (a * 0.58f * (1f - rFrac * 0.35f)).coerceIn(0f, 1f)
        val ringStrokeWidth = (1.8f - 0.8f * rFrac).coerceAtLeast(0.75f).dp.toPx()

        clipRect {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(peak, mid, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            if (ringAlpha > 0.02f) {
                drawCircle(
                    color = ringColor.copy(alpha = ringAlpha),
                    radius = (radius * 0.92f).coerceAtLeast(1f),
                    center = center,
                    style = Stroke(width = ringStrokeWidth)
                )
            }
        }
    }
}

@Composable
fun rememberEmeraldTapGlow(
    onPrimary: Boolean = false
): EmeraldTapGlowIndication = remember(onPrimary) {
    if (onPrimary) {
        EmeraldTapGlowIndication(
            color = Color.White,
            ringColor = Color.White,
            maxAlpha = 0.36f,
            durationMs = 420
        )
    } else {
        EmeraldTapGlowIndication(
            color = Color(0xFF14B8A6),
            ringColor = Color(0xFF2EE59D),
            maxAlpha = 0.28f,
            durationMs = 420
        )
    }
}
