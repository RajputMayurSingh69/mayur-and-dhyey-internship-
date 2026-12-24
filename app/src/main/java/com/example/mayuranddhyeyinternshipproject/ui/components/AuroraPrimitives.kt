package com.example.mayuranddhyeyinternshipproject.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberEmeraldTapGlow
import com.example.mayuranddhyeyinternshipproject.ui.motion.shimmerSheen
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateSpacing
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily

/**
 * Clean card surface matching MedMate_App_Animated_UI.html (.card):
 * 24dp radius, 1dp --line border, solid --card fill, single lightweight shadow (no blur, no double shadow).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    cornerRadius: Dp = MedMateSpacing.CardRadius,
    containerColor: Color = if (elevated) MedMateColors.current.elevatedCard else MedMateColors.current.card,
    borderColor: Color = MedMateColors.current.cardBorder,
    showGlow: Boolean = false,
    enableStaticBackdropBlur: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(MedMateSpacing.CardInner),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MedMateColors.current
    val shape: Shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = LocalReducedMotion.current
    val pressScaleState = animateFloatAsState(
        targetValue = if (onClick != null && isPressed && !reducedMotion) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glassCardPress"
    )
    val surfaceElevation = if (palette.isDark) 0.dp else if (elevated) 2.dp else 1.dp
    val highlightAlpha = if (palette.isDark) 0.08f else 0.65f

    Surface(
        modifier = modifier
            .graphicsLayer {
                val s = pressScaleState.value
                scaleX = s
                scaleY = s
            }
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = rememberEmeraldTapGlow(onPrimary = false),
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = surfaceElevation
    ) {
        Column(
            modifier = Modifier
                .drawWithCache {
                    val insetPx = 16.dp.toPx()
                    val strokePx = 1.dp.toPx()
                    val lineBrush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = highlightAlpha), Color.Transparent)
                    )
                    onDrawBehind {
                        val endX = (size.width - insetPx).coerceAtLeast(insetPx + 1f)
                        drawLine(
                            brush = lineBrush,
                            start = Offset(insetPx, strokePx),
                            end = Offset(endX, strokePx),
                            strokeWidth = strokePx
                        )
                    }
                }
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Primary emerald->teal gradient CTA button (18dp radius, 52dp height, white text, 0.97 spring press).
 * Continuous per-frame sheen sweeps removed so lists and screens run smoothly at 60/120 fps.
 */
@Composable
fun AuroraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    height: Dp = MedMateSpacing.ButtonHeight,
    cornerRadius: Dp = MedMateSpacing.ButtonRadius,
    leadingIcon: ImageVector? = null
) {
    val palette = MedMateColors.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "auroraBtnScale"
    )

    val containerModifier = if (outlined) {
        Modifier
            .background(palette.card, shape)
            .border(1.dp, if (enabled) palette.cardBorder else palette.cardBorder.copy(alpha = 0.4f), shape)
    } else if (enabled) {
        Modifier
            .background(palette.primaryButtonBrush, shape)
            .shimmerSheen(enabled = true)
    } else {
        Modifier.background(palette.inputBackground, shape)
    }

    val contentColor = when {
        outlined && enabled -> palette.textPrimary
        outlined && !enabled -> palette.textMuted
        enabled -> palette.primaryButtonText
        else -> palette.textMuted
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .clip(shape)
            .then(containerModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = rememberEmeraldTapGlow(onPrimary = !outlined && enabled),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp
                ),
                color = contentColor,
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Pill selection chip (.chip) with spring pop (0.93 -> 1.0), #0F766E->#14B8A6 gradient and white text when selected.
 */
@Composable
fun Chip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(selected) {
        if (selected && !reducedMotion) {
            popScale.snapTo(0.93f)
            popScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier.background(palette.primaryButtonBrush, CircleShape)
                } else {
                    Modifier
                        .background(palette.card, CircleShape)
                        .border(1.dp, palette.cardBorder, CircleShape)
                }
            )
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberEmeraldTapGlow(onPrimary = selected),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) palette.primaryButtonText else palette.accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = if (selected) palette.primaryButtonText else palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Custom 54x32dp toggle switch (.sw) with 24dp white knob, spring overshoot, and emerald->teal active track.
 */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = if (reducedMotion) {
            tween(MedMateMotion.REDUCED_FEEDBACK_MS)
        } else {
            spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "appSwitchKnob"
    )
    val trackAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(220),
        label = "appSwitchAlpha"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 54.dp, height = 32.dp)
            .clip(CircleShape)
            .background(palette.inputBackground, CircleShape)
            .drawWithCache {
                val activeBrush = palette.primaryButtonBrush
                onDrawBehind {
                    if (trackAlpha > 0f) {
                        drawRoundRect(
                            brush = activeBrush,
                            alpha = trackAlpha,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                        )
                    }
                }
            }
            .border(
                1.dp,
                if (checked) Color.Transparent else palette.cardBorder,
                CircleShape
            )
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(24.dp)
                .background(Color.White, CircleShape)
                .border(0.5.dp, Color(0x1A0F2620), CircleShape)
        )
    }
}

/**
 * Custom 26dp rounded-square checkbox (.cb, 9dp radius) with #0F766E fill, spring pop,
 * and self-drawing white checkmark stroke.
 */
@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val boxScale = remember { Animatable(1f) }
    val checkProgress = remember { Animatable(if (checked) 1f else 0f) }

    LaunchedEffect(checked) {
        if (checked) {
            if (reducedMotion) {
                checkProgress.snapTo(1f)
                boxScale.snapTo(1f)
            } else {
                boxScale.snapTo(0.86f)
                checkProgress.snapTo(0f)
                boxScale.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium))
                checkProgress.animateTo(1f, tween(280, easing = MedMateEasings.Decelerate))
            }
        } else {
            if (reducedMotion) {
                checkProgress.snapTo(0f)
            } else {
                checkProgress.animateTo(0f, tween(140))
            }
        }
    }
    val shape = remember { RoundedCornerShape(9.dp) }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = boxScale.value
                scaleY = boxScale.value
            }
            .size(26.dp)
            .clip(shape)
            .then(
                if (checked) {
                    Modifier.background(palette.primaryButtonStart, shape)
                } else {
                    Modifier
                        .background(Color.Transparent, shape)
                        .border(2.dp, palette.textSecondary, shape)
                }
            )
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checkProgress.value > 0.02f) {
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
                        color = Color.White,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

/**
 * 48dp icon tile (.ibox, 16dp radius) with --field fill, 1dp --line border, and -4deg tilt on press/open.
 */
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = MedMateSpacing.IconTileSize,
    cornerRadius: Dp = MedMateSpacing.IconTileRadius,
    tint: Color = MedMateColors.current.accent,
    containerColor: Color = MedMateColors.current.inputBackground,
    tilted: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val tiltDeg by animateFloatAsState(
        targetValue = if ((pressed || tilted) && !reducedMotion) -4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "iconTileTilt"
    )
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer { rotationZ = tiltDeg }
            .size(size)
            .clip(shape)
            .background(containerColor, shape)
            .border(1.dp, palette.cardBorder, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}

/**
 * Pill segmented control (.seg) with 5dp padding and sliding #0F766E->#14B8A6 indicator with white text.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder),
        shadowElevation = if (palette.isDark) 0.dp else 2.dp
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        val segmentWidth = if (options.isNotEmpty()) maxWidth / options.size else maxWidth

        val indicatorOffsetDp by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = if (reducedMotion) {
                tween(MedMateMotion.REDUCED_FEEDBACK_MS)
            } else {
                spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
            },
            label = "segControlSlideDp"
        )

        if (options.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorOffsetDp.roundToPx(), 0) }
                    .width(segmentWidth)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(palette.primaryButtonBrush, CircleShape)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) palette.primaryButtonText else palette.textPrimary,
                    animationSpec = tween(220),
                    label = "segText_$idx"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .selectable(
                            selected = isSelected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(idx) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    }
}

/**
 * Official Google "Continue with Google" button drawing the multicolor 4-path Google "G" mark.
 */
@Composable
fun GoogleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = MedMateColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "googleBtnScale"
    )
    val shape = remember { RoundedCornerShape(MedMateSpacing.ButtonRadius) }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .height(MedMateSpacing.ButtonHeight)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = rememberEmeraldTapGlow(onPrimary = false),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            GoogleMulticolorLogo(modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = palette.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GoogleMulticolorLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 48f
        val sy = size.height / 48f

        drawPath(
            path = Path().apply {
                moveTo(24f * sx, 9.5f * sy)
                cubicTo(27.54f * sx, 9.5f * sy, 30.71f * sx, 10.72f * sy, 33.21f * sx, 13.1f * sy)
                lineTo(40.06f * sx, 6.25f * sy)
                cubicTo(35.9f * sx, 2.38f * sy, 30.47f * sx, 0f, 24f * sx, 0f)
                cubicTo(14.62f * sx, 0f, 6.51f * sx, 5.38f * sy, 2.56f * sx, 13.22f * sy)
                lineTo(10.54f * sx, 19.41f * sy)
                cubicTo(12.43f * sx, 13.72f * sy, 17.74f * sx, 9.5f * sy, 24f * sx, 9.5f * sy)
                close()
            },
            color = Color(0xFFEA4335)
        )

        drawPath(
            path = Path().apply {
                moveTo(46.98f * sx, 24.55f * sy)
                cubicTo(46.98f * sx, 22.98f * sy, 46.83f * sx, 21.46f * sy, 46.6f * sx, 20f * sy)
                lineTo(24f * sx, 20f * sy)
                lineTo(24f * sx, 29.02f * sy)
                lineTo(36.94f * sx, 29.02f * sy)
                cubicTo(36.36f * sx, 31.98f * sy, 34.68f * sx, 34.5f * sy, 32.16f * sx, 36.2f * sy)
                lineTo(39.89f * sx, 42.2f * sy)
                cubicTo(44.4f * sx, 38.02f * sy, 46.98f * sx, 31.84f * sy, 46.98f * sx, 24.55f * sy)
                close()
            },
            color = Color(0xFF4285F4)
        )

        drawPath(
            path = Path().apply {
                moveTo(10.53f * sx, 28.59f * sy)
                cubicTo(10.05f * sx, 27.14f * sy, 9.77f * sx, 25.6f * sy, 9.77f * sx, 24f * sy)
                cubicTo(9.77f * sx, 22.4f * sy, 10.04f * sx, 20.86f * sy, 10.53f * sx, 19.41f * sy)
                lineTo(2.55f * sx, 13.22f * sy)
                cubicTo(0.92f * sx, 16.46f * sy, 0f, 20.12f * sy, 0f, 24f * sy)
                cubicTo(0f, 27.88f * sy, 0.92f * sx, 31.54f * sy, 2.56f * sx, 34.78f * sy)
                lineTo(10.53f * sx, 28.59f * sy)
                close()
            },
            color = Color(0xFFFBBC05)
        )

        drawPath(
            path = Path().apply {
                moveTo(24f * sx, 48f * sy)
                cubicTo(30.48f * sx, 48f * sy, 35.93f * sx, 45.87f * sy, 39.89f * sx, 42.19f * sy)
                lineTo(32.16f * sx, 36.19f * sy)
                cubicTo(30.01f * sx, 37.64f * sy, 27.24f * sx, 38.49f * sy, 24f * sx, 38.49f * sy)
                cubicTo(17.74f * sx, 38.49f * sy, 12.43f * sx, 34.27f * sy, 10.53f * sx, 28.58f * sy)
                lineTo(2.55f * sx, 34.77f * sy)
                cubicTo(6.51f * sx, 42.62f * sy, 14.62f * sx, 48f * sy, 24f * sx, 48f * sy)
                close()
            },
            color = Color(0xFF34A853)
        )
    }
}

/**
 * Standard MedMate text-field colors (18dp radius, --field fill, --teal focus border).
 */
@Composable
fun medMateFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MedMateColors.current.inputBackground,
    unfocusedContainerColor = MedMateColors.current.inputBackground,
    focusedBorderColor = MedMateColors.current.accent,
    unfocusedBorderColor = MedMateColors.current.cardBorder,
    focusedTextColor = MedMateColors.current.textPrimary,
    unfocusedTextColor = MedMateColors.current.textPrimary,
    focusedLabelColor = MedMateColors.current.accent,
    unfocusedLabelColor = MedMateColors.current.textSecondary,
    focusedPlaceholderColor = MedMateColors.current.textMuted,
    unfocusedPlaceholderColor = MedMateColors.current.textMuted,
    cursorColor = MedMateColors.current.accent
)

/**
 * Retained as a no-op for source compatibility: Material 3 OutlinedTextField renders its own
 * notched focused border using focusedBorderColor so floating labels are never crossed over.
 */
@Composable
fun Modifier.auroraFocusRing(
    focused: Boolean,
    cornerRadius: Dp = MedMateSpacing.FieldRadius
): Modifier = this
