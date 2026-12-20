package com.example.mayuranddhyeyinternshipproject.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import com.example.mayuranddhyeyinternshipproject.data.repository.NotificationRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateSpacing
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusSuccess
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusWarning
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * No-op retained for binary/source compatibility so no offscreen BlurMaskFilter runs on cards or lists.
 */
fun Modifier.bioluminescentGlow(
    glowColor: Color,
    cornerRadius: Dp,
    blurRadius: Dp,
    offsetY: Dp = 0.dp
): Modifier = this

/**
 * Full-screen Emerald Bioluminescent backdrop with top-right and bottom-left radial glows.
 */
@Composable
fun EmeraldScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = MedMateColors.current
    val topRightGlow = palette.backgroundGlowTopRight
    val bottomLeftGlow = palette.backgroundGlowBottomLeft
    val backgroundBrush = palette.backgroundBrush
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .drawWithCache {
                val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)
                val glowRadius = maxDim * 0.45f
                val topRightCenter = Offset(size.width * 0.85f, size.height * 0.08f)
                val topRightBrush = if (topRightGlow != Color.Transparent) {
                    Brush.radialGradient(
                        colors = listOf(topRightGlow, Color.Transparent),
                        center = topRightCenter,
                        radius = glowRadius
                    )
                } else null

                val bottomLeftCenter = Offset(size.width * 0.10f, size.height * 0.85f)
                val bottomLeftBrush = if (bottomLeftGlow != Color.Transparent) {
                    Brush.radialGradient(
                        colors = listOf(bottomLeftGlow, Color.Transparent),
                        center = bottomLeftCenter,
                        radius = glowRadius
                    )
                } else null

                onDrawBehind {
                    topRightBrush?.let {
                        drawCircle(brush = it, radius = glowRadius, center = topRightCenter)
                    }
                    bottomLeftBrush?.let {
                        drawCircle(brush = it, radius = glowRadius, center = bottomLeftCenter)
                    }
                }
            },
        content = content
    )
}

/**
 * Non-interactive Eye-Comfort warm amber tint overlay matching HTML `#warm`:
 * Uses cheap hardware alpha-blend (NO BlendMode.Multiply offscreen layer!) with smooth 450ms fade.
 */
@Composable
fun EyeComfortWarmFilterOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = MedMateColors.current.eyeComfortTint
    val alpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "warmFilterAlpha"
    )
    if (alpha <= 0.01f) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
            .background(tint)
    )
}

/**
 * Shared 22dp-radius Emerald Bioluminescent card with 1dp luminous border, shadow, and dark-mode glow.
 */
@Composable
fun EmeraldCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    cornerRadius: Dp = MedMateColors.current.cardRadius,
    containerColor: Color = if (elevated) MedMateColors.current.elevatedCard else MedMateColors.current.card,
    borderColor: Color = MedMateColors.current.cardBorder,
    showGlow: Boolean = MedMateColors.current.isDark,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(MedMateSpacing.CardInner),
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        elevated = elevated,
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        borderColor = borderColor,
        showGlow = showGlow,
        onClick = onClick,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Rounded-square icon box used across top bar, medicine rows, insight tips, and settings.
 */
@Composable
fun EmeraldIconBox(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    containerColor: Color = MedMateColors.current.accentSoft,
    borderColor: Color = MedMateColors.current.cardBorder,
    glowColor: Color = Color.Transparent,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .size(size)
            .pressScale(pressed = pressed && onClick != null, targetScale = 0.90f)
            .clip(shape)
            .background(containerColor, shape)
            .border(1.dp, borderColor, shape)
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
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Full-width or custom-sized primary 135-degree emerald gradient button with bioluminescent glow.
 */
@Composable
fun EmeraldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    cornerRadius: Dp = MedMateSpacing.ButtonRadius,
    height: Dp = MedMateSpacing.ButtonHeight
) {
    AuroraButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        height = height,
        cornerRadius = cornerRadius,
        leadingIcon = leadingIcon
    )
}

/**
 * Compact #0F766E->#14B8A6 pill button (.mbtn) with white text.
 */
@Composable
fun EmeraldPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val palette = MedMateColors.current
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pillBtnScale"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier.background(palette.primaryButtonBrush, shape)
                } else {
                    Modifier.background(palette.inputBackground, shape)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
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
                    tint = if (enabled) palette.primaryButtonText else palette.textMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                color = if (enabled) palette.primaryButtonText else palette.textMuted,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Glowing gradient floating pill button delegating to AddMedFab.
 */
@Composable
fun EmeraldFloatingAddButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Add
) {
    AddMedFab(
        text = text,
        onClick = onClick,
        modifier = modifier,
        visible = true,
        icon = icon
    )
}

/**
 * Pill status or metric badge (e.g., "Taken", "50% Complete", "1 Refill Alert", "Refill +").
 */
@Composable
fun EmeraldStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MedMateColors.current.takenBadgeBg,
    contentColor: Color = MedMateColors.current.takenBadgeText,
    borderColor: Color = MedMateColors.current.cardBorder,
    leadingIcon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
            ),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun LiquidWaveBottomNav(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) = LiquidWaveNav(
    items = items,
    selectedIndex = selectedIndex,
    onSelect = onSelect,
    modifier = modifier
)

/**
 * Custom heart-with-plus brand emblem matching the 01 Emerald Bioluminescent top-left badge.
 */
@Composable
private fun HeartPlusEmblem(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val heartPath = Path().apply {
            moveTo(w * 0.50f, h * 0.86f)
            cubicTo(w * 0.14f, h * 0.64f, w * 0.06f, h * 0.36f, w * 0.22f, h * 0.20f)
            cubicTo(w * 0.33f, h * 0.10f, w * 0.46f, h * 0.15f, w * 0.50f, h * 0.26f)
            cubicTo(w * 0.54f, h * 0.15f, w * 0.67f, h * 0.10f, w * 0.78f, h * 0.20f)
            cubicTo(w * 0.94f, h * 0.36f, w * 0.86f, h * 0.64f, w * 0.50f, h * 0.86f)
            close()
        }
        drawPath(
            path = heartPath,
            color = color,
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Small '+' inside the heart
        val strokeWidth = w * 0.09f
        val centerX = w * 0.50f
        val centerY = h * 0.47f
        val arm = w * 0.13f
        drawLine(
            color = color,
            start = Offset(centerX - arm, centerY),
            end = Offset(centerX + arm, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(centerX, centerY - arm),
            end = Offset(centerX, centerY + arm),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Top App Bar matching 01 Emerald Bioluminescent: glowing rounded-square brand/back badge,
 * bold Plus Jakarta Sans heading, and framed notification/settings action buttons.
 */
@Composable
fun MedMateTopAppBar(
    title: String,
    canNavigateBack: Boolean = false,
    onNavigateBack: () -> Unit = {},
    showSettings: Boolean = false,
    onSettingsClick: () -> Unit = {},
    showNotificationIcon: Boolean = false,
    onNotificationClick: () -> Unit = {},
    showShareIcon: Boolean = false,
    onShareClick: () -> Unit = {},
    subtitle: String? = null,
    useLargeTitle: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val palette = MedMateColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canNavigateBack) {
            EmeraldIconBox(
                size = 46.dp,
                cornerRadius = 16.dp,
                containerColor = palette.card,
                borderColor = palette.cardBorder,
                onClick = onNavigateBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr("Back", "वापस"),
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else if (leadingContent != null) {
            leadingContent()
        } else {
            EmeraldIconBox(
                size = 46.dp,
                cornerRadius = 16.dp,
                containerColor = palette.inputBackground,
                borderColor = palette.cardBorder
            ) {
                HeartPlusEmblem(color = palette.accent)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        val reducedMotion = LocalReducedMotion.current
        var titleShown by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
        val titleAnim = remember { androidx.compose.animation.core.Animatable(if (reducedMotion || titleShown) 1f else 0f) }
        LaunchedEffect(Unit) {
            if (!reducedMotion && !titleShown) {
                titleAnim.animateTo(1f, tween(520, easing = MedMateEasings.Decelerate))
                titleShown = true
            } else {
                titleAnim.snapTo(1f)
                titleShown = true
            }
        }
        val titleSlidePx = with(LocalDensity.current) { 10.dp.toPx() }

        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    alpha = titleAnim.value
                    translationX = -titleSlidePx * (1f - titleAnim.value)
                }
        ) {
            Text(
                text = title,
                style = if (useLargeTitle) {
                    MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        lineHeight = 29.sp
                    )
                } else {
                    MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (showShareIcon || showNotificationIcon || showSettings) {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (showShareIcon) {
            EmeraldIconBox(
                size = 48.dp,
                cornerRadius = 16.dp,
                containerColor = palette.card,
                borderColor = palette.cardBorder,
                onClick = onShareClick
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = tr("Share summary", "सारांश साझा करें"),
                    tint = palette.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (showShareIcon && (showNotificationIcon || showSettings)) {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (showNotificationIcon) {
            val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
            val dotScale = if (animate) {
                val inf = rememberInfiniteTransition(label = "bellDotPulse")
                inf.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.35f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "bellDotScale"
                ).value
            } else {
                1f
            }

            EmeraldIconBox(
                size = 48.dp,
                cornerRadius = 16.dp,
                containerColor = palette.card,
                borderColor = palette.cardBorder,
                onClick = {
                    TopNotificationBannerState.onBellClicked(onNotificationClick)
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = tr("Notifications", "सूचनाएं"),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .graphicsLayer {
                                scaleX = dotScale
                                scaleY = dotScale
                            }
                            .background(palette.accent2, CircleShape)
                            .border(1.5.dp, palette.card, CircleShape)
                    )
                }
            }
        }

        if (showNotificationIcon && showSettings) {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (showSettings) {
            EmeraldIconBox(
                size = 48.dp,
                cornerRadius = 16.dp,
                containerColor = palette.card,
                borderColor = palette.cardBorder,
                onClick = onSettingsClick
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = tr("Settings", "सेटिंग्स"),
                    tint = palette.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Fullscreen loading overlay.
 */
@Composable
fun LoadingOverlay(isLoading: Boolean) {
    val palette = MedMateColors.current
    AnimatedVisibility(
        visible = isLoading,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.40f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            EmeraldCard(
                elevated = true,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(26.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = palette.accent,
                        trackColor = palette.ringTrack,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = tr("Please wait...", "कृपया प्रतीक्षा करें..."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

/**
 * Empty state container.
 */
@Composable
fun EmptyStateView(
    icon: ImageVector = Icons.Default.Info,
    title: String,
    description: String,
    actionButtonText: String? = null,
    onActionClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        EmeraldIconBox(
            size = 72.dp,
            cornerRadius = 22.dp,
            containerColor = palette.accentSoft,
            borderColor = palette.cardBorder,
            glowColor = if (palette.isDark) palette.cardGlow else Color.Transparent
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            textAlign = TextAlign.Center
        )
        if (actionButtonText != null) {
            Spacer(modifier = Modifier.height(18.dp))
            EmeraldPrimaryButton(
                text = actionButtonText,
                onClick = onActionClick
            )
        }
    }
}

/**
 * Motivational / Feedback Dialog shown when a medicine is marked as taken.
 */
@Composable
fun DoseFeedbackDialog(
    status: DoseStatus,
    onDismiss: () -> Unit
) {
    val palette = MedMateColors.current
    val (title, message, icon, color) = when (status) {
        DoseStatus.ON_TIME -> Quadruple(
            stringResource(R.string.taken_on_time_title),
            stringResource(R.string.taken_on_time_msg),
            Icons.Default.CheckCircle,
            palette.accent
        )
        DoseStatus.SLIGHTLY_LATE -> Quadruple(
            stringResource(R.string.taken_late_title),
            stringResource(R.string.taken_late_msg),
            Icons.Default.Info,
            palette.refillWarningText
        )
        DoseStatus.VERY_LATE -> Quadruple(
            stringResource(R.string.taken_very_late_title),
            stringResource(R.string.taken_very_late_msg),
            Icons.Default.Warning,
            StatusError
        )
        else -> Quadruple(
            tr("Medicine Recorded", "दवाई दर्ज हो गई"),
            tr("Your dose intake has been recorded in your history.", "आपकी खुराक आपके इतिहास में दर्ज हो गई है।"),
            Icons.Default.CheckCircle,
            StatusSuccess
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            EmeraldPrimaryButton(
                text = tr("Got It", "समझ गया"),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp,
                cornerRadius = 14.dp
            )
        },
        icon = {
            EmeraldIconBox(
                size = 56.dp,
                cornerRadius = 18.dp,
                containerColor = color.copy(alpha = 0.14f),
                borderColor = color.copy(alpha = 0.32f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.elevatedCard,
        tonalElevation = 0.dp
    )
}

/**
 * Exit confirmation dialog shown when the user presses back on root screens.
 */
@Composable
fun ExitConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = MedMateColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.exit_dialog_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.exit_dialog_msg),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.yes), color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Text(stringResource(R.string.no), color = palette.textPrimary)
            }
        },
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.elevatedCard,
        tonalElevation = 0.dp
    )
}

/**
 * Shared in-memory UI state for the floating top dynamic notification pill shown when tapping the bell icon.
 * First bell tap reveals the glowing top pill ("Next: <Medicine> at <Time>"); tapping the pill or
 * tapping the bell again while visible opens the full NotificationScreen.
 */
object TopNotificationBannerState {
    private sealed interface BannerSource {
        data object None : BannerSource
        data class NextDose(val medicineName: String, val displayTime: String) : BannerSource
        data class AllCompleted(val totalDoses: Int) : BannerSource
    }

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _bannerText = MutableStateFlow(
        AppLanguageManager.tr("No upcoming doses scheduled", "कोई आगामी खुराक निर्धारित नहीं है")
    )
    val bannerText: StateFlow<String> = _bannerText.asStateFlow()

    @Volatile
    private var currentSource: BannerSource = BannerSource.None

    private fun resolveSourceText(): String? {
        return when (val src = currentSource) {
            is BannerSource.NextDose -> AppLanguageManager.tr(
                "Next: ${src.medicineName} at ${src.displayTime}",
                "अगली खुराक: ${src.medicineName} (${src.displayTime})"
            )
            is BannerSource.AllCompleted -> AppLanguageManager.tr(
                "All ${src.totalDoses} doses completed today",
                "आज की सभी ${src.totalDoses} खुराकें पूरी हो गईं"
            )
            is BannerSource.None -> null
        }
    }

    fun updateNextDose(medicineName: String, displayTime: String) {
        currentSource = BannerSource.NextDose(medicineName, displayTime)
        val formatted = resolveSourceText()
        if (!_isVisible.value && !formatted.isNullOrBlank()) {
            _bannerText.value = formatted
        }
    }

    fun updateAllCompleted(totalDoses: Int) {
        currentSource = BannerSource.AllCompleted(totalDoses)
        val formatted = resolveSourceText()
        if (!_isVisible.value && !formatted.isNullOrBlank()) {
            _bannerText.value = formatted
        }
    }

    fun updateNextDoseText(text: String?) {
        if (text == null) {
            currentSource = BannerSource.None
        } else if (!_isVisible.value && text.isNotBlank()) {
            _bannerText.value = text
        }
    }

    fun refreshForLanguage() {
        val isHindi = AppLanguageManager.isHindi()
        val latestNotif = NotificationRepository.notificationsFlow.value.firstOrNull()?.let {
            LegacyDataLocalizer.localizeNotification(it, isHindi)
        }
        _bannerText.value = resolveSourceText()
            ?: latestNotif?.let { "${it.title}: ${it.message}" }
            ?: AppLanguageManager.tr("No upcoming medicines right now", "अभी कोई आगामी दवाई नहीं है")
    }

    fun onBellClicked(onOpenNotificationScreen: () -> Unit) {
        if (_isVisible.value) {
            _isVisible.value = false
            onOpenNotificationScreen()
        } else {
            val isHindi = AppLanguageManager.isHindi()
            val latestNotif = NotificationRepository.notificationsFlow.value.firstOrNull()?.let {
                LegacyDataLocalizer.localizeNotification(it, isHindi)
            }
            val resolved = resolveSourceText()
                ?: latestNotif?.let { "${it.title}: ${it.message}" }
                ?: AppLanguageManager.tr("No upcoming medicines right now", "अभी कोई आगामी दवाई नहीं है")
            _bannerText.value = resolved
            _isVisible.value = true
        }
    }

    fun dismiss() {
        _isVisible.value = false
    }
}

/**
 * Floating top pill notification matching the 01 Emerald Bioluminescent dynamic pill design.
 */
@Composable
fun EmeraldFloatingNotificationPill(
    onOpenAllNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    val isVisible by TopNotificationBannerState.isVisible.collectAsState()
    val bannerText by TopNotificationBannerState.bannerText.collectAsState()

    LaunchedEffect(isVisible, bannerText) {
        if (isVisible) {
            delay(3600L)
            TopNotificationBannerState.dismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 14.dp, start = 48.dp, end = 48.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val reducedMotion = LocalReducedMotion.current
        AnimatedVisibility(
            visible = isVisible,
            enter = if (reducedMotion) {
                fadeIn(tween(150))
            } else {
                fadeIn(tween(220)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
                ) { -it / 2 }
            },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 }
        ) {
            Surface(
                modifier = Modifier
                    .bioluminescentGlow(
                        glowColor = palette.buttonGlow.copy(alpha = 0.35f),
                        cornerRadius = 50.dp,
                        blurRadius = 16.dp,
                        offsetY = 4.dp
                    )
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = palette.cardShadow,
                        spotColor = palette.cardShadow
                    )
                    .clip(CircleShape)
                    .clickable {
                        TopNotificationBannerState.dismiss()
                        onOpenAllNotifications()
                    },
                shape = CircleShape,
                color = palette.elevatedCard.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .bioluminescentGlow(
                                glowColor = palette.accent.copy(alpha = 0.75f),
                                cornerRadius = 4.dp,
                                blurRadius = 6.dp
                            )
                            .background(palette.accent, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Clean, uncluttered Emerald Bioluminescent feature card showing Feature Name, 1-line status,
 * and an inline "Open" / "Hide" pill button. Tapping either the card row or button opens the
 * feature right inside the box without crowding the screen.
 */
@Composable
fun EmeraldExpandableFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    openButtonLabel: String = tr("Open", "खोलें"),
    closeButtonLabel: String = tr("Hide", "छुपाएं"),
    cornerRadius: Dp = MedMateSpacing.CardRadius,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    ChevronAccordion(
        title = title,
        subtitle = subtitle,
        expanded = expanded,
        onToggle = onToggle,
        modifier = modifier,
        icon = icon,
        accentColor = accentColor,
        elevated = elevated,
        cornerRadius = cornerRadius,
        content = content
    )
}
