package com.example.mayuranddhyeyinternshipproject.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.bioluminescentGlow
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

private enum class SplashDestination {
    HOME,
    ONBOARDING,
    VERIFY_EMAIL,
    LOGIN
}

private const val SPLASH_TOTAL_MS = 1250L

private val EaseDecel = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val EaseEcg = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private val EaseSpringPop = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
private val EaseProgress = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1f)
private val EaseExit = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * MedMate App-Open Splash Screen featuring the 5-second Emerald Pulse animation
 * (ambient aurora orbs, glowing ECG heartbeat draw-in, glassmorphic capsule + medical cross
 * emblem, multi-tone MedMate typography reveal, and glowing bottom progress track).
 */
@Composable
fun SplashScreen(
    isUserLoggedIn: Boolean,
    isEmailVerified: Boolean = false,
    onNavigateToHome: () -> Unit,
    onNavigateToOnboardingQuiz: () -> Unit = {},
    onNavigateToVerifyEmail: () -> Unit = {},
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val authRepository = remember { AuthRepository() }
    val userRepository = remember { UserRepository() }
    val securityPreferences = remember { SecurityPreferences(context) }

    val elapsedMs = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val targetDestination = coroutineScope {
            val authCheckDeferred = async {
                val uid = authRepository.getCurrentUserId()
                if (authRepository.isUserLoggedIn() && !uid.isNullOrBlank()) {
                    try {
                        authRepository.reloadUser()
                    } catch (_: Exception) {
                    }
                    if (!authRepository.isEmailVerified()) {
                        SplashDestination.VERIFY_EMAIL
                    } else {
                        val serverResult = userRepository.fetchUserProfileFromServer(uid)
                        var ageBlocked = false
                        var missingServerProfile = false
                        val onboardingDone = serverResult.fold(
                            onSuccess = { profile ->
                                if (profile == null) {
                                    missingServerProfile = true
                                    false
                                } else {
                                    val dobInvalid = profile.dob.isNotBlank() &&
                                        ValidationUtils.validateDateOfBirth(profile.dob) != null
                                    if (dobInvalid) {
                                        ageBlocked = true
                                        false
                                    } else {
                                        val done = profile.onboardingCompleted
                                        securityPreferences.setOnboardingCompleted(uid, done)
                                        done
                                    }
                                }
                            },
                            onFailure = {
                                securityPreferences.isOnboardingCompleted(uid)
                            }
                        )
                        when {
                            ageBlocked || missingServerProfile -> {
                                authRepository.signOut(context)
                                SplashDestination.LOGIN
                            }
                            onboardingDone -> SplashDestination.HOME
                            else -> SplashDestination.ONBOARDING
                        }
                    }
                } else {
                    SplashDestination.LOGIN
                }
            }

            if (reducedMotion) {
                delay(150L)
            } else {
                // Match MainActivity's CinematicSplashOverlay so launch shows a single cohesive splash
                delay(SPLASH_TOTAL_MS)
            }

            withTimeoutOrNull(4000L) { authCheckDeferred.await() } ?: SplashDestination.LOGIN
        }

        when (targetDestination) {
            SplashDestination.HOME -> onNavigateToHome()
            SplashDestination.ONBOARDING -> onNavigateToOnboardingQuiz()
            SplashDestination.VERIFY_EMAIL -> onNavigateToVerifyEmail()
            SplashDestination.LOGIN -> onNavigateToLogin()
        }
    }

    val topOrbColor = if (palette.isDark) Color(0x382EE59D) else Color(0x1F0F766E)
    val bottomOrbColor = if (palette.isDark) Color(0x2914B8A6) else Color(0x1814B8A6)
    val glassBg = if (palette.isDark) {
        Color(0xFF14342A).copy(alpha = 0.68f)
    } else {
        Color.White.copy(alpha = 0.78f)
    }
    val topSpecular = Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.65f)
    val auraTint = if (palette.isDark) Color(0x6B2EE59D) else Color(0x400F766E)

    val brandWordmark = remember(palette.textPrimary, palette.accent) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = palette.textPrimary)) {
                append("Med")
            }
            withStyle(SpanStyle(color = palette.accent)) {
                append("Mate")
            }
        }
    }

    val emblemShape = remember { RoundedCornerShape(28.dp) }

    // MainActivity displays CinematicSplashOverlay over SplashScreen; keep SplashScreen visually clean
    // so launch shows one unified splash with zero duplicate emblem clash or blank fade-out.
    EmeraldScreenBackground {}
}

@Suppress("unused")
private fun legacySplashUnusedPlaceholder() {
    val _placeholder = Unit
    Unit
}

@Composable
private fun UnusedLegacySplashBody(
    elapsedMs: Animatable<Float, *>,
    topOrbColor: Color,
    bottomOrbColor: Color,
    glassBg: Color,
    topSpecular: Color,
    auraTint: Color,
    brandWordmark: androidx.compose.ui.text.AnnotatedString,
    emblemShape: RoundedCornerShape
) {
    val palette = MedMateColors.current
    EmeraldScreenBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val t = elapsedMs.value
                    val exitFrac = ((t - 4550f) / 450f).coerceIn(0f, 1f)
                    val easedExit = EaseExit.transform(exitFrac)
                    val exitScale = 1f + 0.055f * easedExit
                    scaleX = exitScale
                    scaleY = exitScale
                    alpha = 1f - easedExit
                }
        ) {
            // Ambient Floating Orbs (matching HTML .splash-ambient)
            Spacer(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 46.dp, y = (-36).dp)
                    .size(200.dp)
                    .graphicsLayer {
                        val t = elapsedMs.value
                        val fade = (t / 1500f).coerceIn(0f, 1f)
                        val drift = (t / SPLASH_TOTAL_MS.toFloat()).coerceIn(0f, 1f)
                        alpha = fade
                        translationX = (-12f * drift).dp.toPx()
                        translationY = (14f * drift).dp.toPx()
                        val s = 1f + 0.10f * drift
                        scaleX = s
                        scaleY = s
                    }
                    .drawWithCache {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val brush = Brush.radialGradient(
                            colors = listOf(topOrbColor, Color.Transparent),
                            center = c,
                            radius = size.minDimension * 0.5f
                        )
                        onDrawBehind { drawCircle(brush = brush, center = c) }
                    }
            )

            Spacer(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-52).dp, y = (-40).dp)
                    .size(180.dp)
                    .graphicsLayer {
                        val t = elapsedMs.value
                        val fade = (t / 1600f).coerceIn(0f, 1f)
                        val drift = (t / SPLASH_TOTAL_MS.toFloat()).coerceIn(0f, 1f)
                        alpha = fade
                        translationX = (14f * drift).dp.toPx()
                        translationY = (-14f * drift).dp.toPx()
                        val s = 1.06f + 0.08f * drift
                        scaleX = s
                        scaleY = s
                    }
                    .drawWithCache {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val brush = Brush.radialGradient(
                            colors = listOf(bottomOrbColor, Color.Transparent),
                            center = c,
                            radius = size.minDimension * 0.5f
                        )
                        onDrawBehind { drawCircle(brush = brush, center = c) }
                    }
            )

            // Center Stage + Brand Typography
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 26.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Visual Stage: 220dp x 200dp (matching HTML .splash-stage)
                Box(
                    modifier = Modifier.size(width = 220.dp, height = 200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 1. Emerald Radial Aura (164dp)
                    Spacer(
                        modifier = Modifier
                            .size(164.dp)
                            .graphicsLayer {
                                val t = elapsedMs.value
                                val bloomRaw = ((t - 960f) / 1520f).coerceIn(0f, 1f)
                                val bloom = EaseDecel.transform(bloomRaw)
                                val breathePhase = ((t - 2480f) / 2120f).coerceIn(0f, 1f)
                                val breatheOffset = ((1f - kotlin.math.cos(breathePhase * Math.PI.toFloat() * 2f)) * 0.5f) * 0.11f
                                val s = (0.60f + 0.40f * bloom) + if (t > 2480f) breatheOffset else 0f
                                scaleX = s
                                scaleY = s
                                alpha = (0.90f * bloom).coerceIn(0f, 1f)
                            }
                            .drawWithCache {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val brush = Brush.radialGradient(
                                    colors = listOf(auraTint, Color.Transparent),
                                    center = c,
                                    radius = size.minDimension * 0.48f
                                )
                                onDrawBehind { drawCircle(brush = brush, center = c) }
                            }
                    )

                    // 2. Animated ECG Heartbeat Line (240dp x 76dp, exact HTML path)
                    val accentColor = palette.accent
                    val hasGlow = palette.isDark
                    Spacer(
                        modifier = Modifier
                            .size(width = 240.dp, height = 76.dp)
                            .drawWithCache {
                                val w = size.width
                                val h = size.height
                                fun px(x: Float) = w * (x / 240f)
                                fun py(y: Float) = h * (y / 76f)

                                // M0 38 H56 L70 38 L82 14 L96 62 L110 22 L120 38 H162 L172 26 L182 50 L192 38 H240
                                val ecgPath = Path().apply {
                                    moveTo(0f, py(38f))
                                    lineTo(px(56f), py(38f))
                                    lineTo(px(70f), py(38f))
                                    lineTo(px(82f), py(14f))
                                    lineTo(px(96f), py(62f))
                                    lineTo(px(110f), py(22f))
                                    lineTo(px(120f), py(38f))
                                    lineTo(px(162f), py(38f))
                                    lineTo(px(172f), py(26f))
                                    lineTo(px(182f), py(50f))
                                    lineTo(px(192f), py(38f))
                                    lineTo(w, py(38f))
                                }

                                val pathMeasure = PathMeasure().apply { setPath(ecgPath, false) }
                                val totalLen = pathMeasure.length.coerceAtLeast(1f)
                                val segPath = Path()
                                val strokePx = 2.8.dp.toPx()

                                val mainStroke = Stroke(
                                    width = strokePx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                                val haloStroke = Stroke(
                                    width = strokePx * 2.2f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )

                                onDrawBehind {
                                    val t = elapsedMs.value
                                    val raw = (t / 2250f).coerceIn(0f, 1f)
                                    val p = EaseEcg.transform(raw)

                                    val startFrac: Float
                                    val endFrac: Float
                                    val lineAlpha: Float
                                    if (p <= 0.68f) {
                                        startFrac = 0f
                                        endFrac = (p / 0.68f).coerceIn(0f, 1f)
                                        lineAlpha = 0.95f
                                    } else {
                                        val tailP = ((p - 0.68f) / 0.32f).coerceIn(0f, 1f)
                                        startFrac = 0.35f * tailP
                                        endFrac = 1f
                                        lineAlpha = 0.95f - 0.73f * tailP
                                    }

                                    val startD = totalLen * startFrac
                                    val endD = totalLen * endFrac
                                    segPath.reset()
                                    if (endD > startD && pathMeasure.getSegment(startD, endD, segPath, true)) {
                                        drawPath(
                                            path = segPath,
                                            color = accentColor.copy(alpha = (if (hasGlow) 0.22f else 0.12f) * lineAlpha),
                                            style = haloStroke
                                        )
                                        drawPath(
                                            path = segPath,
                                            color = accentColor.copy(alpha = lineAlpha),
                                            style = mainStroke
                                        )
                                    }
                                }
                            }
                    )

                    // 3. Glassmorphic Capsule & Medical Cross Emblem (96dp)
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                val t = elapsedMs.value
                                val raw = ((t - 1000f) / 1440f).coerceIn(0f, 1f)
                                val pop = EaseSpringPop.transform(raw)
                                val fade = (raw / 0.45f).coerceIn(0f, 1f)
                                val s = 0.55f + 0.45f * pop
                                scaleX = s
                                scaleY = s
                                translationY = (10f * (1f - pop)).dp.toPx()
                                alpha = fade
                            }
                            .bioluminescentGlow(
                                glowColor = palette.buttonGlow.copy(alpha = if (palette.isDark) 0.45f else 0.24f),
                                cornerRadius = 28.dp,
                                blurRadius = 22.dp
                            )
                            .clip(emblemShape)
                            .background(glassBg, emblemShape)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(topSpecular, Color.Transparent, Color.Transparent)
                                ),
                                shape = emblemShape
                            )
                            .border(1.dp, palette.cardBorder, emblemShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val accent2 = palette.accent2
                        val crossColor = palette.textPrimary
                        val capsuleFill = palette.accentSoft
                        Spacer(
                            modifier = Modifier
                                .size(48.dp)
                                .drawWithCache {
                                    val w = size.width
                                    val h = size.height
                                    fun vx(v: Float) = w * (v / 48f)
                                    fun vy(v: Float) = h * (v / 48f)

                                    val capBrush = Brush.linearGradient(
                                        colors = listOf(accentColor, accent2),
                                        start = Offset(vx(10f), vy(8f)),
                                        end = Offset(vx(38f), vy(40f))
                                    )
                                    val capLeft = vx(14f)
                                    val capTop = vy(6f)
                                    val capW = vx(20f)
                                    val capH = vy(36f)
                                    val capRadius = CornerRadius(vx(10f), vx(10f))
                                    val capStroke = Stroke(width = 2.6.dp.toPx())
                                    val dividerPx = 2.2.dp.toPx()
                                    val crossPx = 2.4.dp.toPx()

                                    onDrawBehind {
                                        drawRoundRect(
                                            color = capsuleFill,
                                            topLeft = Offset(capLeft, capTop),
                                            size = Size(capW, capH),
                                            cornerRadius = capRadius
                                        )
                                        drawRoundRect(
                                            brush = capBrush,
                                            topLeft = Offset(capLeft, capTop),
                                            size = Size(capW, capH),
                                            cornerRadius = capRadius,
                                            style = capStroke
                                        )
                                        drawLine(
                                            color = accentColor.copy(alpha = 0.65f),
                                            start = Offset(vx(14.5f), vy(24f)),
                                            end = Offset(vx(33.5f), vy(24f)),
                                            strokeWidth = dividerPx
                                        )
                                        // Medical Cross (+) inside top capsule half
                                        drawLine(
                                            color = crossColor,
                                            start = Offset(vx(24f), vy(12.5f)),
                                            end = Offset(vx(24f), vy(18.5f)),
                                            strokeWidth = crossPx,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = crossColor,
                                            start = Offset(vx(21f), vy(15.5f)),
                                            end = Offset(vx(27f), vy(15.5f)),
                                            strokeWidth = crossPx,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. MedMate Multi-Tone Wordmark
                Text(
                    text = brandWordmark,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    ),
                    modifier = Modifier.graphicsLayer {
                        val raw = ((elapsedMs.value - 1600f) / 1280f).coerceIn(0f, 1f)
                        val p = EaseDecel.transform(raw)
                        alpha = p
                        translationY = (16f * (1f - p)).dp.toPx()
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Subtitle Tagline
                Text(
                    text = tr("Smart Medicine Companion", "स्मार्ट दवाई साथी"),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.25.sp
                    ),
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        val raw = ((elapsedMs.value - 2040f) / 1160f).coerceIn(0f, 1f)
                        val p = EaseDecel.transform(raw)
                        alpha = p
                        translationY = (10f * (1f - p)).dp.toPx()
                    }
                )
            }

            // 5. Minimal Bottom Glowing Progress Bar (148dp x 4dp, matching HTML)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 44.dp)
                    .width(148.dp)
                    .height(4.dp)
                    .graphicsLayer {
                        alpha = ((elapsedMs.value - 1480f) / 720f).coerceIn(0f, 1f)
                    }
                    .clip(CircleShape)
                    .background(palette.ringTrack, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .graphicsLayer {
                            val raw = ((elapsedMs.value - 1480f) / 3120f).coerceIn(0f, 1f)
                            val fillFrac = EaseProgress.transform(raw)
                            scaleX = fillFrac.coerceAtLeast(0.001f)
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                        }
                        .background(brush = palette.primaryButtonBrush, shape = CircleShape)
                )
            }
        }
    }
}
