package com.example.mayuranddhyeyinternshipproject.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cold-launch cinematic splash overlay (non-destructive: sits above NavHost while
 * existing SplashScreen auth/onboarding checks run uninterrupted underneath).
 *
 * Motion spec:
 * - Real MedMate logo in a 92dp rounded-square (28dp radius) Surface with soft shadow
 * - Pops in (scale 0.55f -> 1f, rotationZ -8f -> 0f, OvershootSpring)
 * - 2 staggered expanding emerald aura rings (1500ms, 550ms offset)
 * - MedMate wordmark fades + rises up beneath the logo
 * - Dissolves cleanly (scale 1f -> 1.06f, alpha 1f -> 0f, 550ms) after 1150ms
 */
@Composable
fun CinematicSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current

    val logoScale = remember { Animatable(if (reducedMotion) 1f else 0.55f) }
    val logoRotation = remember { Animatable(if (reducedMotion) 0f else -8f) }
    val titleAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleOffset = remember { Animatable(if (reducedMotion) 0f else 18f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        if (reducedMotion) {
            delay(400L)
            onFinished()
            return@LaunchedEffect
        }
        launch {
            logoScale.animateTo(1f, animationSpec = MedMateMotionSpecs.OvershootSpring)
        }
        launch {
            logoRotation.animateTo(0f, animationSpec = MedMateMotionSpecs.OvershootSpring)
        }
        launch {
            delay(160L)
            titleAlpha.animateTo(1f, animationSpec = tween(420, easing = MedMateMotionSpecs.SmoothDecel))
        }
        launch {
            delay(160L)
            titleOffset.animateTo(0f, animationSpec = tween(420, easing = MedMateMotionSpecs.SmoothDecel))
        }
        delay(1150L)
        val fadeJob = launch {
            exitAlpha.animateTo(0f, animationSpec = tween(550, easing = MedMateMotionSpecs.SmoothDecel))
        }
        val scaleJob = launch {
            exitScale.animateTo(1.06f, animationSpec = tween(550, easing = MedMateMotionSpecs.SmoothDecel))
        }
        fadeJob.join()
        scaleJob.join()
        onFinished()
    }

    val wordmark = remember(palette.textPrimary, palette.accent) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = palette.textPrimary)) { append("Med") }
            withStyle(SpanStyle(color = palette.accent)) { append("Mate") }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(palette.backgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                RadarPulseRings(
                    active = true,
                    color = if (palette.isDark) MedMateGlow else MedMateTeal,
                    durationMs = 1500,
                    offsetMs = 550,
                    modifier = Modifier.size(116.dp)
                )

                Surface(
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            rotationZ = logoRotation.value
                        },
                    shape = RoundedCornerShape(28.dp),
                    color = palette.elevatedCard,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    shadowElevation = 10.dp,
                    tonalElevation = 0.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.medmate_header_logo),
                        contentDescription = "MedMate",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = wordmark,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = (-0.5).sp
                ),
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffset.value
                }
            )
        }
    }
}
