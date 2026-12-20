package com.example.mayuranddhyeyinternshipproject.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateDangerLight
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateRingEnd
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateSpacing
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTealDark
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateWarn
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Clean accordion card (.acc) with a 36dp circular chevron button (.chev) that rotates 180deg
 * with spring and fills with #0F766E->#14B8A6 gradient with white icon when open.
 */
@Composable
fun ChevronAccordion(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color? = null,
    elevated: Boolean = false,
    cornerRadius: Dp = MedMateSpacing.CardRadius,
    headerExtra: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val resolvedAccent = accentColor ?: palette.accent

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) {
            tween(MedMateMotion.REDUCED_FEEDBACK_MS)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "chevronRot"
    )
    val chevronIconTint by animateColorAsState(
        targetValue = if (expanded) Color.White else palette.accent,
        animationSpec = tween(220),
        label = "chevronTint"
    )

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        elevated = elevated,
        cornerRadius = cornerRadius,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = androidx.compose.material3.ripple(),
                    onClick = onToggle
                ),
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

            if (headerExtra != null) {
                headerExtra()
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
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
                    tint = chevronIconTint,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        val expandDuration = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else MedMateMotion.ACCORDION_EXPAND_MS
        val collapseDuration = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else MedMateMotion.ACCORDION_COLLAPSE_MS
        val fadeDelay = if (reducedMotion) 0 else MedMateMotion.ACCORDION_FADE_DELAY_MS

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = expandDuration, easing = FastOutSlowInEasing)
            ) + fadeIn(
                animationSpec = tween(durationMillis = 280, delayMillis = fadeDelay, easing = FastOutSlowInEasing)
            ),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = collapseDuration, easing = FastOutSlowInEasing)
            ) + fadeOut(
                animationSpec = tween(durationMillis = 180)
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = palette.cardBorder)
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
        }
    }
}

/**
 * First-appearance staggered reveal helper.
 * Uses rememberSaveable so list items inside LazyColumn animate ONLY the first time they show
 * and never re-fade/slide on every scroll.
 */
@Composable
fun StaggeredItemReveal(
    index: Int,
    modifier: Modifier = Modifier,
    slideFromLeftPx: Float = 0f,
    slideUpPx: Float = 16f,
    content: @Composable () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var alreadyShown by rememberSaveable { mutableStateOf(false) }
    val skipAnim = reducedMotion || alreadyShown
    val alphaAnim = remember { Animatable(if (skipAnim) 1f else 0f) }
    val offsetAnim = remember { Animatable(if (skipAnim) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (skipAnim) {
            alphaAnim.snapTo(1f)
            offsetAnim.snapTo(0f)
            alreadyShown = true
        } else {
            val stagger = (index.coerceAtMost(6) * MedMateMotion.ACCORDION_CHILD_STAGGER_MS).toLong()
            delay(stagger)
            alphaAnim.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
            alreadyShown = true
        }
    }
    LaunchedEffect(Unit) {
        if (!skipAnim) {
            val stagger = (index.coerceAtMost(6) * MedMateMotion.ACCORDION_CHILD_STAGGER_MS).toLong()
            delay(stagger)
            offsetAnim.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            translationX = -slideFromLeftPx * offsetAnim.value
            translationY = slideUpPx * offsetAnim.value
        }
    ) {
        content()
    }
}

/**
 * Reusable Home Schedule dose row (.medrow):
 * --card2 surface, 18dp radius, soft-green border/fill when done, #0F766E->#14B8A6 white-text button
 * transitioning into a 500ms self-drawing checkmark badge.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoseRow(
    medicineName: String,
    dosageAndTime: String,
    stockLabel: String,
    isTaken: Boolean,
    takenLabel: String,
    markTakenLabel: String,
    enabled: Boolean,
    onMarkTaken: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit,
    statusBadge: @Composable () -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val bgColor by animateColorAsState(
        targetValue = if (isTaken) Color(0x1410B981) else palette.innerCard,
        animationSpec = tween(if (reducedMotion) 140 else 360),
        label = "doseRowBg"
    )
    val checkProgress = remember { Animatable(if (isTaken) 1f else 0f) }
    val rowBounce = remember { Animatable(1f) }
    var wasTaken by remember { mutableStateOf(isTaken) }

    LaunchedEffect(isTaken) {
        val newlyTaken = isTaken && !wasTaken
        wasTaken = isTaken
        if (isTaken) {
            if (reducedMotion) {
                checkProgress.snapTo(1f)
                rowBounce.snapTo(1f)
            } else {
                checkProgress.snapTo(0f)
                checkProgress.animateTo(1f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
                if (newlyTaken) {
                    rowBounce.snapTo(0.92f)
                    rowBounce.animateTo(
                        1f,
                        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
                    )
                }
            }
        } else {
            checkProgress.snapTo(0f)
            rowBounce.snapTo(1f)
        }
    }

    val animateBadgeGlow = isTaken && LocalAnimationsActive.current && !reducedMotion
    val badgeGlowAlphaState = if (animateBadgeGlow) {
        val inf = rememberInfiniteTransition(label = "takenSoftGlow")
        inf.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "takenGlowA"
        )
    } else {
        null
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowBounce.value
                scaleY = rowBounce.value
            },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(
            1.dp,
            if (isTaken) Color(0x8010B981) else palette.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                leadingContent()
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicineName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dosageAndTime,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusBadge()
                        EmeraldStatusBadge(
                            text = stockLabel,
                            containerColor = palette.inputBackground,
                            contentColor = palette.accent,
                            borderColor = palette.cardBorder
                        )
                    }
                }
            }

            if (isTaken) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0x5510B981)),
                    modifier = Modifier.drawWithCache {
                        val cr = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                        onDrawBehind {
                            drawRoundRect(
                                color = Color(0xFF10B981).copy(alpha = badgeGlowAlphaState?.value ?: 0.16f),
                                cornerRadius = cr
                            )
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val checkColor = palette.accent
                        Canvas(modifier = Modifier.size(16.dp)) {
                            val p = Path().apply {
                                moveTo(size.width * 0.14f, size.height * 0.54f)
                                lineTo(size.width * 0.42f, size.height * 0.80f)
                                lineTo(size.width * 0.88f, size.height * 0.22f)
                            }
                            val pm = PathMeasure().apply { setPath(p, false) }
                            val seg = Path()
                            if (pm.getSegment(0f, pm.length * checkProgress.value, seg, true)) {
                                drawPath(
                                    path = seg,
                                    color = checkColor,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = takenLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = palette.accent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                EmeraldPillButton(
                    text = markTakenLabel,
                    onClick = onMarkTaken,
                    enabled = enabled
                )
            }
        }
    }
}

/**
 * Circular Progress Ring (.ring):
 * 96dp diameter, 9dp round-cap stroke, linearGradient(#0F766E -> #34D399) matching #gRing.
 */
@Composable
fun Ring(
    progress: Float,
    centerLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 9.dp,
    onHeroSurface: Boolean = false,
    textColor: Color = MedMateColors.current.textPrimary
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(
            durationMillis = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else MedMateMotion.RING_SWEEP_MS,
            easing = FastOutSlowInEasing
        ),
        label = "ringSweep"
    )

    val trackColor = palette.ringTrack
    val ringColors = remember { listOf(MedMatePrimary, MedMateRingEnd) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val strokePx = strokeWidth.toPx()
                    val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round)
                    val ringBrush = Brush.linearGradient(colors = ringColors)

                    onDrawBehind {
                        val inset = strokePx / 2f
                        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                        val arcOffset = Offset(inset, inset)
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcOffset,
                            size = arcSize,
                            style = strokeStyle
                        )
                        val sweep = 360f * animatedProgress
                        if (sweep > 0.5f) {
                            rotate(degrees = -90f) {
                                drawArc(
                                    brush = ringBrush,
                                    startAngle = 0f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = arcOffset,
                                    size = arcSize,
                                    style = strokeStyle
                                )
                            }
                        }
                    }
                }
        )

        Text(
            text = centerLabel,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.21f).sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * Wellness Rhythm ECG wave (.ecg) matching exact reference SVG and trailing-exit timing:
 * - 56dp tall, full width, 2.8s linear loop (draw-phase only)
 * - Runs ONLY when LocalAnimationsActive && !LocalReducedMotion
 * - Persistent low-alpha baseline always visible
 * - 0..45% draw left-to-right; 45..62% hold; 62..84% trailing left-edge exit; 84..100% gone
 */
@Composable
fun EcgWave(
    waveColor: Color,
    baselineColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp
) {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val loopProgressState = if (animate) {
        val infiniteTransition = rememberInfiniteTransition(label = "ecgCycle")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotion.ECG_LOOP_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ecgPhase"
        )
    } else {
        null
    }

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val baseY = h * (34f / 56f)

                val ecgPath = Path().apply {
                    moveTo(0f, baseY)
                    lineTo(w * (70f / 300f), baseY)
                    lineTo(w * (84f / 300f), baseY)
                    lineTo(w * (94f / 300f), h * (14f / 56f))
                    lineTo(w * (104f / 300f), h * (50f / 56f))
                    lineTo(w * (114f / 300f), h * (26f / 56f))
                    lineTo(w * (124f / 300f), baseY)
                    lineTo(w * (200f / 300f), baseY)
                    lineTo(w * (212f / 300f), baseY)
                    lineTo(w * (222f / 300f), h * (14f / 56f))
                    lineTo(w * (232f / 300f), h * (50f / 56f))
                    lineTo(w * (242f / 300f), h * (26f / 56f))
                    lineTo(w * (252f / 300f), baseY)
                    lineTo(w, baseY)
                }

                val baseStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val frontStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

                onDrawBehind {
                    drawPath(path = ecgPath, color = baselineColor, style = baseStroke)

                    val p = loopProgressState?.value ?: 0.52f
                    val clipLeft: Float
                    val clipRight: Float
                    when {
                        p < 0.45f -> {
                            clipLeft = 0f
                            clipRight = w * (p / 0.45f).coerceIn(0f, 1f)
                        }
                        p < 0.62f -> {
                            clipLeft = 0f
                            clipRight = w
                        }
                        p < 0.84f -> {
                            clipLeft = w * ((p - 0.62f) / 0.22f).coerceIn(0f, 1f)
                            clipRight = w
                        }
                        else -> {
                            clipLeft = 0f
                            clipRight = 0f
                        }
                    }

                    if (clipRight > clipLeft) {
                        clipRect(left = clipLeft, top = 0f, right = clipRight, bottom = h) {
                            drawPath(path = ecgPath, color = waveColor, style = frontStroke)
                        }
                    }
                }
            }
    )
}

/**
 * Count-up numeric text with ease-out interpolation and vertical flip-in reveal on change.
 */
@Composable
fun CountUpText(
    targetValue: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    style: TextStyle = MaterialTheme.typography.displayLarge,
    color: Color = MedMateColors.current.textPrimary,
    maxLines: Int = 1
) {
    val reducedMotion = LocalReducedMotion.current
    val animatedFloat = remember { Animatable(0f) }
    val flipOffsetY = remember { Animatable(0f) }
    var initialized by remember { mutableIntStateOf(-1) }

    LaunchedEffect(targetValue, reducedMotion) {
        if (reducedMotion) {
            animatedFloat.snapTo(targetValue.toFloat())
            flipOffsetY.snapTo(0f)
        } else {
            val prev = initialized
            initialized = targetValue
            if (prev != -1 && prev != targetValue) {
                flipOffsetY.snapTo(-12f)
                flipOffsetY.animateTo(0f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium))
            }
            animatedFloat.animateTo(
                targetValue.toFloat(),
                tween(
                    durationMillis = com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs.COUNT_UP_MS,
                    easing = com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs.SmoothDecel
                )
            )
        }
    }

    Text(
        text = "$prefix${animatedFloat.value.toInt()}$suffix",
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.graphicsLayer { translationY = flipOffsetY.value }
    )
}

@Immutable
data class BarChartEntry(
    val key: String,
    val label: String,
    val percentage: Int,
    val isHighlighted: Boolean,
    val isToday: Boolean
)

/**
 * 7-day adherence bar chart (.bars) matching MedMate_App_Animated_UI.html:
 * 170dp height, --field tracks, #14B8A6->#0F766E bars, #0F766E->#0B5C56 for today/highlighted.
 */
@Composable
fun BarChart(
    entries: List<BarChartEntry>,
    onSelectEntry: (BarChartEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val defaultBrush = remember { Brush.verticalGradient(listOf(MedMateTeal, MedMatePrimary)) }
    val todayBrush = remember { Brush.verticalGradient(listOf(MedMatePrimary, MedMateTealDark)) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        entries.forEachIndexed { index, entry ->
            val targetRatio = (entry.percentage / 100f).coerceIn(0f, 1f).coerceAtLeast(0.08f)
            val heightAnim = remember(entry.key) { Animatable(if (reducedMotion) targetRatio else 0f) }

            LaunchedEffect(entry.key, targetRatio, reducedMotion) {
                if (reducedMotion) {
                    heightAnim.snapTo(targetRatio)
                } else {
                    delay((index * MedMateMotion.BAR_STAGGER_MS).toLong())
                    heightAnim.animateTo(
                        targetRatio,
                        tween(durationMillis = MedMateMotion.BAR_GROW_MS, easing = FastOutSlowInEasing)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectEntry(entry) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .weight(1f)
                        .clip(CircleShape)
                        .background(palette.inputBackground),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val useTodayBrush = entry.isToday || entry.isHighlighted
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(heightAnim.value.coerceAtLeast(0.06f))
                            .clip(CircleShape)
                            .background(if (useTodayBrush) todayBrush else defaultBrush)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (entry.isHighlighted || entry.isToday) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (entry.isHighlighted || entry.isToday) palette.accent else palette.textSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Lightweight 24-particle confetti burst overlay (1050ms, draw-phase only).
 * Supports bursting from exact tapped screen coordinates or default upper-center origin.
 */
class ConfettiController {
    internal var triggerCount by mutableIntStateOf(0)
        private set
    internal var origin by mutableStateOf(Offset.Unspecified)
        private set

    fun burst() {
        origin = Offset.Unspecified
        triggerCount += 1
    }

    fun burst(origin: Offset) {
        this.origin = origin
        triggerCount += 1
    }
}

private data class ConfettiParticle(
    val angleRad: Float,
    val distancePx: Float,
    val sizeDp: Float,
    val spinDeg: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun ConfettiBurst(
    controller: ConfettiController,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(1f) }
    val particles = remember { mutableStateListOf<ConfettiParticle>() }
    val colors = remember {
        listOf(MedMatePrimary, MedMateTeal, MedMateGlow, MedMateWarn, Color.White)
    }

    LaunchedEffect(controller.triggerCount) {
        if (controller.triggerCount <= 0) return@LaunchedEffect
        particles.clear()
        val rng = Random(controller.triggerCount * 997 + 17)
        repeat(24) { idx ->
            // Upward fan biased between -165° and -15° so particles erupt upward before gravity pulls them down
            val upwardAngle = (-(15f + rng.nextFloat() * 150f) * PI / 180.0).toFloat()
            particles += ConfettiParticle(
                angleRad = upwardAngle,
                distancePx = 120f + rng.nextFloat() * 280f,
                sizeDp = 5f + rng.nextFloat() * 5f,
                spinDeg = (rng.nextFloat() * 720f) - 360f,
                color = colors[idx % colors.size],
                isCircle = idx % 3 == 0
            )
        }
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (reducedMotion) 400 else MedMateMotion.CONFETTI_MS,
                easing = FastOutSlowInEasing
            )
        )
    }

    if (particles.isNotEmpty() && progress.value < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - (t * t)).coerceIn(0f, 1f)
            val resolvedOrigin = if (controller.origin != Offset.Unspecified) {
                controller.origin
            } else {
                Offset(size.width * 0.5f, size.height * 0.42f)
            }
            particles.forEach { pt ->
                val travel = pt.distancePx * t
                val gravity = 280f * t * t
                val cx = resolvedOrigin.x + cos(pt.angleRad) * travel
                val cy = resolvedOrigin.y + sin(pt.angleRad) * travel + gravity
                val px = pt.sizeDp.dp.toPx()
                val c = pt.color.copy(alpha = alpha)
                if (pt.isCircle) {
                    drawCircle(color = c, radius = px * 0.5f, center = Offset(cx, cy))
                } else {
                    rotate(degrees = pt.spinDeg * t, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(cx - px * 0.5f, cy - px * 0.35f),
                            size = Size(px, px * 0.7f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 1.4s shimmering skeleton placeholder tile gated by LocalAnimationsActive && !LocalReducedMotion.
 */
@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    cornerRadius: Dp = MedMateSpacing.CardRadius
) {
    val palette = MedMateColors.current
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val shimmerState = if (animate) {
        val inf = rememberInfiniteTransition(label = "skelShimmer")
        inf.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotion.SHIMMER_LOOP_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "skelX"
        )
    } else {
        null
    }

    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(palette.card, shape)
            .border(1.dp, palette.cardBorder, shape)
            .drawWithCache {
                val baseColor = palette.inputBackground
                val hiColor = Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.60f)
                val band = size.width * 0.45f
                val brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, hiColor, Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(band, size.height)
                )
                onDrawBehind {
                    drawRect(baseColor)
                    if (shimmerState != null) {
                        val x = (size.width + band) * shimmerState.value - band
                        drawRect(brush = brush, topLeft = Offset(x, 0f), size = Size(band, size.height))
                    }
                }
            }
    )
}
