package com.example.mayuranddhyeyinternshipproject.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberEmeraldTapGlow
import com.example.mayuranddhyeyinternshipproject.ui.motion.shimmerSheen
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateSpacing
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Pill-shaped Toast notification (.toast) sliding up with spring overshoot.
 */
@Composable
fun Toast(
    visible: Boolean,
    message: String,
    modifier: Modifier = Modifier,
    leadingDotColor: Color = MedMateTeal,
    onDismiss: (() -> Unit)? = null
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current

    LaunchedEffect(visible, message) {
        if (visible && onDismiss != null) {
            delay(2200L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible && message.isNotBlank(),
        enter = if (reducedMotion) {
            fadeIn(tween(150))
        } else {
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it }
            ) + fadeIn(tween(180))
        },
        exit = slideOutVertically(tween(200), targetOffsetY = { it }) + fadeOut(tween(160)),
        modifier = modifier
    ) {
        Surface(
            shape = CircleShape,
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
            shadowElevation = 6.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(leadingDotColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Clean modal dialog (.dialog) matching MedMate_App_Animated_UI.html:
 * 26dp radius, --card fill, 1dp --line border, rgba(6,19,16,.45) scrim, NO blur.
 */
@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    var showInner by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showInner = true
    }

    val backdropAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (showInner) 0.45f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else MedMateMotionSpecs.DIALOG_BACKDROP_MS),
        label = "appDialogBackdrop"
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
                visible = showInner,
                enter = if (reducedMotion) {
                    fadeIn(tween(150))
                } else {
                    scaleIn(
                        initialScale = 0.84f,
                        animationSpec = MedMateMotionSpecs.OvershootSpring
                    ) + slideInVertically(
                        initialOffsetY = { 36 },
                        animationSpec = tween(360, easing = MedMateMotionSpecs.SmoothDecel)
                    ) + fadeIn(tween(240))
                },
                exit = scaleOut(targetScale = 0.88f) + fadeOut(tween(160))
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
                    color = palette.card,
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
data class LiquidNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

internal object LiquidNavMotionRegistry {
    var lastCenterPx: Float = -1f
    var lastSelectedIndex: Int = -1
}

/**
 * Liquid Wave Curve bottom navigation bar matching MedMate_App_Animated_UI.html:
 * - Total height 86dp; curved solid surface 70dp anchored bottom (#FFFFFF light / #0C1916 dark)
 * - 44dp emerald->teal orb (top 8dp), 2dp white 25% inner highlight, white active icon (no duplicate)
 * - Zero software BlurMaskFilter/setShadowLayer calls during frame animation for 60/120 fps smoothness
 * - 9.5sp labels auto-shrinking cleanly down to 8sp for Hindi / narrow screens
 */
@Composable
fun LiquidWaveNav(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    if (items.isEmpty()) return

    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val animationsActive = LocalAnimationsActive.current
    val density = LocalDensity.current
    val view = LocalView.current

    val navBackgroundColor = palette.bottomNavBg
    val navBorderColor = palette.bottomNavBorder
    val inactiveColor = palette.textSecondary
    val activeLabelColor = palette.accent

    val totalHeightDp = MedMateSpacing.NavTotalHeight
    val curveHeightDp = MedMateSpacing.NavCurveHeight
    val orbSizeDp = MedMateSpacing.NavOrbSize

    // Smooth bar slide-down off-screen (translationY +120%, 420ms) for sub-screens
    val barSlideFraction by animateFloatAsState(
        targetValue = if (visible) 0f else 1.2f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 120 else 420,
            easing = MedMateMotionSpecs.SmoothDecel
        ),
        label = "navBarSlideDown"
    )

    // Deferred State<Float> read inside drawBehind (ZERO recomposition per frame)
    val orbGlowPhaseState = if (animationsActive && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "orbGlowPulse")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotionSpecs.ORB_GLOW_LOOP_MS / 2, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orbHaloPhase"
        )
    } else {
        null
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = size.height * barSlideFraction
                alpha = (1f - (barSlideFraction / 1.2f)).coerceIn(0f, 1f)
            }
            .navigationBarsPadding()
            .height(totalHeightDp)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val halfPx = with(density) { 34.dp.toPx() }
        val dipPx = with(density) { 27.dp.toPx() }
        val c1OffsetPx = with(density) { 12.dp.toPx() }
        val c2OffsetPx = with(density) { 20.dp.toPx() }
        val orbSizePx = with(density) { orbSizeDp.toPx() }

        val tabCount = items.size
        val safeSelected = selectedIndex.coerceIn(0, tabCount - 1)
        val targetCenterPx = remember(widthPx, tabCount, safeSelected) {
            (safeSelected + 0.5f) * (widthPx / tabCount)
        }

        val animatedCx = remember {
            val startX = if (LiquidNavMotionRegistry.lastCenterPx >= 0f) {
                LiquidNavMotionRegistry.lastCenterPx
            } else {
                targetCenterPx
            }
            Animatable(startX)
        }

        val iconBounce = remember { Animatable(if (LiquidNavMotionRegistry.lastSelectedIndex >= 0) 0f else 1f) }

        LaunchedEffect(safeSelected, targetCenterPx, reducedMotion) {
            if (LiquidNavMotionRegistry.lastCenterPx < 0f || reducedMotion) {
                animatedCx.snapTo(targetCenterPx)
                iconBounce.snapTo(1f)
            } else if (kotlin.math.abs(animatedCx.value - targetCenterPx) > 0.5f) {
                // Glide notch X-position horizontally over 420ms with overshoot spring curve
                animatedCx.animateTo(
                    targetValue = targetCenterPx,
                    animationSpec = tween(
                        durationMillis = MedMateMotionSpecs.LIQUID_WAVE_MS,
                        easing = MedMateMotionSpecs.WaveOvershootEasing
                    )
                )
            }
            LiquidNavMotionRegistry.lastCenterPx = targetCenterPx
        }

        LaunchedEffect(safeSelected, reducedMotion) {
            val changed = LiquidNavMotionRegistry.lastSelectedIndex != safeSelected
            LiquidNavMotionRegistry.lastSelectedIndex = safeSelected
            if (changed && !reducedMotion) {
                iconBounce.snapTo(0f)
                iconBounce.animateTo(
                    targetValue = 1f,
                    animationSpec = MedMateMotionSpecs.OvershootSpring
                )
            } else {
                iconBounce.snapTo(1f)
            }
        }

        val wavePath = remember { Path() }
        val borderPath = remember { Path() }

        // 1. Single Canvas via drawWithCache + reused Path instances
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(curveHeightDp)
                .align(Alignment.BottomCenter)
                .drawWithCache {
                    val strokeStyle = Stroke(width = 1.dp.toPx())
                    onDrawBehind {
                        val w = size.width
                        val h = size.height
                        val cx = animatedCx.value.coerceIn(halfPx, (w - halfPx).coerceAtLeast(halfPx))

                        wavePath.reset()
                        wavePath.moveTo(0f, 0f)
                        wavePath.lineTo(cx - halfPx, 0f)
                        wavePath.cubicTo(
                            cx - halfPx + c1OffsetPx, 0f,
                            cx - c2OffsetPx, dipPx,
                            cx, dipPx
                        )
                        wavePath.cubicTo(
                            cx + c2OffsetPx, dipPx,
                            cx + halfPx - c1OffsetPx, 0f,
                            cx + halfPx, 0f
                        )
                        wavePath.lineTo(w, 0f)
                        wavePath.lineTo(w, h)
                        wavePath.lineTo(0f, h)
                        wavePath.close()

                        drawPath(path = wavePath, color = navBackgroundColor)

                        borderPath.reset()
                        borderPath.moveTo(0f, 0.5f)
                        borderPath.lineTo(cx - halfPx, 0.5f)
                        borderPath.cubicTo(
                            cx - halfPx + c1OffsetPx, 0.5f,
                            cx - c2OffsetPx, dipPx,
                            cx, dipPx
                        )
                        borderPath.cubicTo(
                            cx + c2OffsetPx, dipPx,
                            cx + halfPx - c1OffsetPx, 0.5f,
                            cx + halfPx, 0.5f
                        )
                        borderPath.lineTo(w, 0.5f)
                        drawPath(path = borderPath, color = navBorderColor, style = strokeStyle)
                    }
                }
        )

        // 2. 44dp floating emerald->teal orb with breathing halo glow (2600ms) & bouncing active icon
        val orbTopDp = 12.dp
        val orbBrush = remember {
            Brush.linearGradient(colors = listOf(MedMatePrimary, MedMateTeal))
        }
        val activeItem = items[safeSelected]

        Box(
            modifier = Modifier
                .offset {
                    val x = (animatedCx.value - orbSizePx / 2f).roundToInt()
                    val y = with(density) { orbTopDp.roundToPx() }
                    IntOffset(x, y)
                }
                .size(orbSizeDp)
                .drawBehind {
                    val phase = orbGlowPhaseState?.value ?: 0.3f
                    val haloRadius = (size.minDimension / 2f) + (4.dp.toPx() + 5.dp.toPx() * phase)
                    drawCircle(
                        color = MedMateTeal.copy(alpha = 0.14f + 0.14f * phase),
                        radius = haloRadius
                    )
                }
                .clip(CircleShape)
                .background(orbBrush, CircleShape)
                .drawWithCache {
                    val r = size.minDimension / 2f
                    val stroke = Stroke(width = 2.dp.toPx())
                    onDrawBehind {
                        val phase = orbGlowPhaseState?.value ?: 0.25f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.22f + 0.20f * phase),
                            radius = r - 1.dp.toPx(),
                            style = stroke
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.Crossfade(
                targetState = activeItem.selectedIcon,
                animationSpec = tween(durationMillis = 200),
                label = "orbIconFade"
            ) { icon ->
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            val b = iconBounce.value
                            val s = 0.55f + 0.45f * b
                            scaleX = s
                            scaleY = s
                            rotationZ = -12f * (1f - b)
                            translationY = 14.dp.toPx() * (1f - b)
                        }
                )
            }
        }

        // 3. Equal-width columns (single active icon inside orb; unselected icons in row)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(curveHeightDp)
                .align(Alignment.BottomCenter),
            verticalAlignment = Alignment.Bottom
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == safeSelected
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.92f else 1f,
                    animationSpec = tween(durationMillis = 120),
                    label = "tabScale_$index"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) activeLabelColor else inactiveColor.copy(alpha = 0.75f),
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                    label = "tabLabelColor_$index"
                )
                var labelFontSize by remember(item.label) { mutableFloatStateOf(9.5f) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(
                            if (visible) {
                                Modifier
                                    .semantics { contentDescription = item.label }
                                    .selectable(
                                        selected = isSelected,
                                        interactionSource = interactionSource,
                                        indication = null,
                                        role = Role.Tab,
                                        onClick = {
                                            if (!isSelected) {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onSelect(index)
                                            }
                                        }
                                    )
                            } else {
                                Modifier
                            }
                        )
                        .graphicsLayer {
                            scaleX = pressScale
                            scaleY = pressScale
                        }
                        .padding(top = 10.dp, bottom = 10.dp, start = 2.dp, end = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (!isSelected) {
                        Icon(
                            imageVector = item.unselectedIcon,
                            contentDescription = null,
                            tint = inactiveColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    } else {
                        Spacer(modifier = Modifier.height(25.dp))
                    }

                    val cappedFontScale = density.fontScale.coerceAtMost(1.15f)
                    val safeLabelSp = (labelFontSize / density.fontScale) * cappedFontScale
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = safeLabelSp.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            lineHeight = (safeLabelSp + 1.5f).sp,
                            letterSpacing = (-0.2).sp
                        ),
                        color = labelColor,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        onTextLayout = { result ->
                            if (result.didOverflowWidth && labelFontSize > 7.5f) {
                                labelFontSize = (labelFontSize - 0.5f).coerceAtLeast(7.5f)
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Extended floating action pill ("Add Med") matching .fab:
 * 50dp height, CircleShape, #0F766E->#14B8A6 gradient, white text, lifecycle-gated pulse ring.
 */
@Composable
fun AddMedFab(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    icon: ImageVector = Icons.Default.Add
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val animate = visible && LocalAnimationsActive.current && !reducedMotion
    val slideOffsetDp by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (visible) 0.dp else 115.dp,
        animationSpec = tween(durationMillis = MedMateMotionSpecs.FAB_SLIDE_MS, easing = MedMateMotionSpecs.SmoothDecel),
        label = "fabSlideY"
    )
    val slideScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(150)
        } else {
            tween(durationMillis = MedMateMotionSpecs.FAB_SLIDE_MS, easing = MedMateMotionSpecs.SmoothDecel)
        },
        label = "fabSlide"
    )

    val pulseFracState = if (animate) {
        val inf = rememberInfiniteTransition(label = "fabRingPulse")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MedMateMotionSpecs.FAB_PING_LOOP_MS, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fabRing"
        )
    } else {
        null
    }

    if (slideScale > 0.02f) {
        Box(
            modifier = modifier
                .height(50.dp)
                .graphicsLayer {
                    translationY = slideOffsetDp.toPx()
                    scaleX = slideScale
                    scaleY = slideScale
                    alpha = slideScale.coerceIn(0f, 1f)
                }
                .drawBehind {
                    val pf = pulseFracState?.value ?: 0f
                    if (animate && pf > 0.01f) {
                        val expandPx = 10.dp.toPx() * pf
                        val ringAlpha = (1f - pf) * 0.28f
                        drawRoundRect(
                            color = MedMateTeal.copy(alpha = ringAlpha),
                            topLeft = Offset(-expandPx, -expandPx * 0.65f),
                            size = androidx.compose.ui.geometry.Size(
                                size.width + expandPx * 2f,
                                size.height + expandPx * 1.3f
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height, size.height),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                .clip(CircleShape)
                .background(palette.primaryButtonBrush, CircleShape)
                .shimmerSheen(enabled = animate)
                .bouncyPress(pressedScale = 0.91f, onPrimary = true, haptic = true, onClick = onClick)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
