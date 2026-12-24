package com.example.mayuranddhyeyinternshipproject.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionItem
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import androidx.compose.ui.text.style.TextOverflow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun OnboardingQuizScreen(
    viewModel: OnboardingQuizViewModel,
    isRetake: Boolean = false,
    onCompleted: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    val questions = HealthQuestionnaireCatalog.questions
    val currentQuestion: HealthQuestionItem = questions[uiState.currentIndex]
    val selectedOptionId = uiState.selectedOptions[currentQuestion.key]
    val selectedTime24 = uiState.customTimes24[currentQuestion.key] ?: "08:00"
    val progress = (uiState.currentIndex + 1).toFloat() / questions.size.toFloat()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onCompleted()
        }
    }

    // Prevent accidental back exit during mandatory initial onboarding
    BackHandler(enabled = !isRetake) {
        if (uiState.currentIndex > 0) {
            viewModel.previousQuestion()
        } else {
            MedMateToastController.show(
                com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Please complete the quick health setup to continue.",
                    "जारी रखने के लिए कृपया स्वास्थ्य सेटअप पूरा करें।"
                )
            )
        }
    }

    fun openTimePicker(questionKey: String, current24: String) {
        val parts = current24.split(":")
        val initH = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val initM = parts.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, h, m ->
                viewModel.setCustomTime(questionKey, String.format("%02d:%02d", h, m))
            },
            initH,
            initM,
            DateFormat.is24HourFormat(context)
        ).show()
    }

    EmeraldScreenBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.bottomNavBg)
                ) {
                    HorizontalDivider(thickness = 1.dp, color = palette.bottomNavBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.currentIndex > 0) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .bouncyPress(
                                        pressedScale = 0.96f,
                                        enabled = !uiState.isSaving,
                                        onClick = { viewModel.previousQuestion() }
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                color = palette.inputBackground,
                                border = BorderStroke(1.dp, palette.cardBorder),
                                tonalElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        tr("Previous", "पिछला"),
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val isLast = uiState.currentIndex == questions.lastIndex
                        EmeraldPrimaryButton(
                            text = if (isLast) {
                                tr("Finish & Personalize App", "समाप्त करें और ऐप सेट करें")
                            } else {
                                tr("Next Question", "अगला प्रश्न")
                            },
                            onClick = {
                                if (isLast) {
                                    viewModel.completeOnboarding(context)
                                } else {
                                    viewModel.nextQuestion()
                                }
                            },
                            enabled = !uiState.isSaving && !selectedOptionId.isNullOrBlank(),
                            modifier = Modifier.weight(if (uiState.currentIndex > 0) 1.5f else 1f)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            if (isRetake && onNavigateBack != null) {
                                EmeraldIconBox(
                                    size = 46.dp,
                                    cornerRadius = 14.dp,
                                    containerColor = palette.card,
                                    borderColor = palette.cardBorder,
                                    onClick = onNavigateBack
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = tr("Back", "पीछे"),
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column {
                                Text(
                                    text = tr("Personalize Your Health Plan", "अपनी स्वास्थ्य योजना सेट करें"),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = tr(
                                        "Question ${uiState.currentIndex + 1} of ${questions.size}",
                                        "प्रश्न ${uiState.currentIndex + 1} / ${questions.size}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.accent
                                )
                            }
                        }

                        EmeraldStatusBadge(
                            text = "${(progress * 100).toInt()}%",
                            containerColor = palette.accentSoft,
                            contentColor = palette.accent,
                            borderColor = palette.cardBorder
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val animatedQuizProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                        label = "quizProgress"
                    )
                    LinearProgressIndicator(
                        progress = { animatedQuizProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = palette.accent,
                        trackColor = palette.ringTrack
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error Banner
                    AnimatedVisibility(visible = uiState.errorMessage != null) {
                        uiState.errorMessage?.let { err ->
                            val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                            EmeraldCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp),
                                containerColor = StatusError.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                borderColor = errorText.copy(alpha = 0.35f),
                                showGlow = false,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = errorText)
                                )
                            }
                        }
                    }

                    // Question Card
                    EmeraldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(animationSpec = tween(250)),
                        elevated = true,
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        EmeraldIconBox(
                            size = 42.dp,
                            cornerRadius = 14.dp,
                            containerColor = palette.accentSoft,
                            borderColor = palette.cardBorder
                        ) {
                            Text(
                                text = "${tr("Q", "प्र.")}${currentQuestion.number}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.accent
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = currentQuestion.localizedTitle(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = currentQuestion.localizedDescription(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Options
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            currentQuestion.options.forEach { option ->
                                val isSelected = selectedOptionId == option.id
                                val displayLabel = if (option.requiresCustomTime && isSelected) {
                                    "${tr("Custom Time", "कस्टम समय")}: ${ReminderScheduler.formatDisplayTime(context, selectedTime24)}"
                                } else {
                                    option.localizedLabel()
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .bouncyPress(
                                            pressedScale = 0.98f,
                                            onClick = {
                                                if (option.requiresCustomTime) {
                                                    openTimePicker(currentQuestion.key, selectedTime24)
                                                } else {
                                                    viewModel.selectOption(
                                                        questionKey = currentQuestion.key,
                                                        optionId = option.id,
                                                        fixedTime24 = option.timeValue24
                                                    )
                                                }
                                            }
                                        ),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) palette.accentSoft else palette.inputBackground,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) palette.accent else palette.cardBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (option.requiresCustomTime) {
                                                Icons.Default.AccessTime
                                            } else if (isSelected) {
                                                Icons.Default.CheckCircle
                                            } else {
                                                Icons.Default.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) palette.accent else palette.textMuted,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = displayLabel,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                                ),
                                                color = if (isSelected) palette.accent else palette.textPrimary
                                            )
                                            if (option.subtitle.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = option.localizedSubtitle(),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                                    color = palette.textSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                LoadingOverlay(isLoading = uiState.isLoading || uiState.isSaving)
            }
        }
    }
}
