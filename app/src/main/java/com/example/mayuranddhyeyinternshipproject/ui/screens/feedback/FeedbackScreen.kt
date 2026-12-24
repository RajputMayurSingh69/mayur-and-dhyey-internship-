package com.example.mayuranddhyeyinternshipproject.ui.screens.feedback

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackErrorType
import com.example.mayuranddhyeyinternshipproject.ui.components.AuroraButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.medMateFieldColors
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.RadarPulseRings
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.delay

@Composable
fun FeedbackScreen(
    onNavigateBack: () -> Unit,
    onFeedbackSubmitted: () -> Unit,
    viewModel: FeedbackViewModel = viewModel()
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val reducedMotion = LocalReducedMotion.current
    val checkProgress = remember { Animatable(0f) }
    val circleScale = remember { Animatable(0.55f) }
    val confettiController = LocalConfettiController.current
    val fieldInteraction = remember { MutableInteractionSource() }
    val fieldFocused by fieldInteraction.collectIsFocusedAsState()

    LaunchedEffect(uiState.showSuccessDialog) {
        if (uiState.showSuccessDialog) {
            confettiController?.burst()
            if (reducedMotion) {
                circleScale.snapTo(1f)
                checkProgress.snapTo(1f)
                delay(450L)
            } else {
                circleScale.snapTo(0.55f)
                checkProgress.snapTo(0f)
                circleScale.animateTo(1f, animationSpec = MedMateMotionSpecs.OvershootSpring)
                checkProgress.animateTo(
                    1f,
                    tween(550, easing = MedMateMotionSpecs.SmoothDecel)
                )
                delay((MedMateMotion.FEEDBACK_CHECK_MS - 550).coerceAtLeast(500).toLong())
            }
            viewModel.dismissSuccessDialog()
            onFeedbackSubmitted()
        }
    }

    val fieldColors = medMateFieldColors()

    Box(modifier = Modifier.fillMaxSize()) {
    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = stringResource(R.string.feedback_screen_heading),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StaggeredReveal(index = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.feedback_privacy_note),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 23.sp
                            ),
                            color = palette.textSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = uiState.message,
                            onValueChange = { viewModel.onMessageChanged(it) },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.feedback_input_placeholder),
                                    fontSize = 16.sp
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 23.sp
                            ),
                            minLines = 5,
                            maxLines = 8,
                            enabled = !uiState.isSending,
                            interactionSource = fieldInteraction,
                            shape = RoundedCornerShape(18.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(
                                R.string.feedback_counter_format,
                                uiState.message.length
                            ),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = palette.textSecondary,
                            modifier = Modifier.align(Alignment.End)
                        )

                        val errorType = uiState.errorType
                        if (errorType != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val errorText = when (errorType) {
                                FeedbackErrorType.EMPTY_MESSAGE ->
                                    stringResource(R.string.feedback_empty_error)
                                FeedbackErrorType.DAILY_LIMIT_REACHED ->
                                    stringResource(R.string.feedback_daily_limit_error)
                                FeedbackErrorType.SEND_FAILED ->
                                    stringResource(R.string.feedback_send_failed_error)
                            }
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (uiState.isSending) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(palette.inputBackground),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = palette.accent,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.feedback_send_button),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            AuroraButton(
                                text = stringResource(R.string.feedback_send_button),
                                onClick = { viewModel.sendFeedback(context) },
                                enabled = uiState.message.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    BackHandler(enabled = uiState.showSuccessDialog) { /* Block back during success overlay */ }

    // Full-screen emerald success overlay with bouncing circle, 550ms self-drawing checkmark & 1500ms halo pulse
    AnimatedVisibility(
        visible = uiState.showSuccessDialog,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(220))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0062E26))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    RadarPulseRings(
                        active = uiState.showSuccessDialog,
                        color = Color(0xFF2EE59D),
                        durationMs = 1500,
                        offsetMs = 750,
                        modifier = Modifier.size(152.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .graphicsLayer {
                                val s = circleScale.value
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(palette.primaryButtonBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(54.dp)) {
                            val p = Path().apply {
                                moveTo(size.width * 0.14f, size.height * 0.52f)
                                lineTo(size.width * 0.42f, size.height * 0.80f)
                                lineTo(size.width * 0.88f, size.height * 0.22f)
                            }
                            val pm = PathMeasure().apply { setPath(p, false) }
                            val seg = Path()
                            if (pm.getSegment(0f, pm.length * checkProgress.value, seg, true)) {
                                drawPath(
                                    path = seg,
                                    color = Color.White,
                                    style = Stroke(
                                        width = 5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.feedback_success_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    }
}
