package com.example.mayuranddhyeyinternshipproject.ui.screens.wellness

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.bioluminescentGlow
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.delay

@Composable
fun WellnessScreen(
    wellnessViewModel: WellnessViewModel,
    onRetakeQuestionnaire: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by wellnessViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val palette = MedMateColors.current

    LaunchedEffect(Unit) {
        wellnessViewModel.loadWellness(context)
    }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            wellnessViewModel.clearFeedback()
        }
    }

    // Input states for cards
    var systolicInput by rememberSaveable { mutableStateOf("") }
    var diastolicInput by rememberSaveable { mutableStateOf("") }
    var glucoseInput by rememberSaveable { mutableStateOf("") }
    var mealTiming by rememberSaveable { mutableStateOf("Fasting") }
    var oncologyNote by rememberSaveable { mutableStateOf("") }
    var sleepHours by rememberSaveable { mutableStateOf("") }
    var sleepQuality by rememberSaveable { mutableStateOf("Rested") }

    // Interactive Guided Meditation Breathing Timer
    var isMeditating by remember { mutableStateOf(false) }
    var meditationSecondsLeft by remember { mutableIntStateOf(60) }

    LaunchedEffect(isMeditating, meditationSecondsLeft) {
        if (isMeditating && meditationSecondsLeft > 0) {
            delay(1000L)
            meditationSecondsLeft -= 1
        } else if (isMeditating && meditationSecondsLeft == 0) {
            isMeditating = false
            wellnessViewModel.logMeditationSession(1)
            meditationSecondsLeft = 60
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.inputBackground,
        unfocusedContainerColor = palette.inputBackground,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.cardBorder,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.textSecondary,
        focusedPlaceholderColor = palette.textMuted,
        unfocusedPlaceholderColor = palette.textMuted,
        cursorColor = palette.accent
    )

    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MedMateTopAppBar(
                    title = "Wellness & Care Plan",
                    subtitle = "Personalized schedule & health trackers",
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications
                )
            },
            bottomBar = {
                MedMateBottomNavigation(
                    selectedTab = BottomNavTab.WELLNESS,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = onNavigateToMedicines,
                    onNavigateToWellness = {},
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Personalized Daily Schedule Summary Card (Q1-Q4 + Q7 + Q10)
                item {
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevated = true,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                            ) {
                                EmeraldIconBox(
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    containerColor = palette.accentSoft,
                                    borderColor = palette.cardBorder
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Your Daily Schedule",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(onClick = onRetakeQuestionnaire) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = palette.accent
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Update Q&A",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.accent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val times = uiState.profile?.defaultTimes ?: emptyMap()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimeSlot.entries.forEach { slot ->
                                val raw = times[slot.name] ?: String.format("%02d:%02d", slot.defaultHour, slot.defaultMinute)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.inputBackground,
                                    border = BorderStroke(1.dp, palette.cardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = ReminderScheduler.formatDisplayTime(context, raw),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = palette.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        val medTime = uiState.profile?.meditationTime ?: ""
                        val sleepTime = uiState.profile?.sleepReminderTime ?: ""
                        if (medTime.isNotBlank() || sleepTime.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (medTime.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.accentSoft,
                                        border = BorderStroke(1.dp, palette.cardBorder)
                                    ) {
                                        Text(
                                            text = "Meditation: ${ReminderScheduler.formatDisplayTime(context, medTime)}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = palette.accent,
                                            modifier = Modifier.padding(10.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                if (sleepTime.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.takenBadgeBg,
                                        border = BorderStroke(1.dp, palette.cardBorder)
                                    ) {
                                        Text(
                                            text = "Wind-Down: ${ReminderScheduler.formatDisplayTime(context, sleepTime)}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = palette.accent2,
                                            modifier = Modifier.padding(10.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Guided Meditation & Breathing Card (Q7)
                item {
                    WellnessSectionCard(
                        icon = Icons.Default.SelfImprovement,
                        accentColor = palette.accent,
                        title = "Daily Meditation & Breathing",
                        subtitle = if (uiState.profile?.meditationTime?.isNotBlank() == true) {
                            "Scheduled daily at ${ReminderScheduler.formatDisplayTime(context, uiState.profile!!.meditationTime)}"
                        } else {
                            "Guided 60-second calm breathing for stress & BP relief"
                        }
                    ) {
                        AnimatedVisibility(visible = isMeditating) {
                            val infiniteTransition = rememberInfiniteTransition(label = "breath")
                            val breathScaleState = infiniteTransition.animateFloat(
                                initialValue = 0.86f,
                                targetValue = 1.14f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(4000, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "breath_scale"
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .graphicsLayer {
                                            val s = breathScaleState.value
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .bioluminescentGlow(
                                            glowColor = palette.buttonGlow.copy(alpha = 0.45f),
                                            cornerRadius = 48.dp,
                                            blurRadius = 16.dp
                                        )
                                        .background(palette.accentSoft, CircleShape)
                                        .border(1.5.dp, palette.accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${meditationSecondsLeft}s",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = palette.accent
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Inhale slowly... Exhale slowly...",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            EmeraldPrimaryButton(
                                text = if (isMeditating) "Pause Timer" else "Start 1-Min Calm",
                                onClick = {
                                    if (isMeditating) {
                                        isMeditating = false
                                    } else {
                                        meditationSecondsLeft = 60
                                        isMeditating = true
                                    }
                                },
                                height = 46.dp,
                                cornerRadius = 14.dp,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { wellnessViewModel.logMeditationSession(5) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.inputBackground,
                                    contentColor = palette.textPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Text(
                                    text = "Log 5-Min Done",
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // 3. Blood Pressure Tracker Card (Q5)
                item {
                    val bpLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.BLOOD_PRESSURE, uiState.bpStatus)
                    val bpAccent = if (uiState.hasBpConcern) {
                        if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                    } else {
                        palette.accent
                    }
                    WellnessSectionCard(
                        icon = Icons.Default.Favorite,
                        accentColor = bpAccent,
                        title = "Blood Pressure Monitor",
                        subtitle = "Profile: $bpLabel"
                    ) {
                        Text(
                            text = if (uiState.bpStatus == "bp_low") {
                                "Tip: Stay hydrated, rise slowly from sitting, and log readings when dizzy."
                            } else {
                                "AHA Normal: <120/80 mmHg • Stage 1 High: 130–139 / 80–89 mmHg."
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = systolicInput,
                                onValueChange = { if (it.length <= 3) systolicInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Systolic") },
                                placeholder = { Text("120") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = diastolicInput,
                                onValueChange = { if (it.length <= 3) diastolicInput = it.filter { c -> c.isDigit() } },
                                label = { Text("Diastolic") },
                                placeholder = { Text("80") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        EmeraldPrimaryButton(
                            text = "Save BP Reading",
                            onClick = {
                                wellnessViewModel.logBloodPressure(systolicInput, diastolicInput)
                                systolicInput = ""
                                diastolicInput = ""
                            },
                            height = 46.dp,
                            cornerRadius = 14.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 4. Diabetes & Blood Sugar Card (Q6)
                if (uiState.hasDiabetesConcern) {
                    item {
                        val diabLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.DIABETES, uiState.diabetesStatus)
                        WellnessSectionCard(
                            icon = Icons.Default.Bloodtype,
                            accentColor = palette.refillWarningText,
                            title = "Diabetes & Glucose Care",
                            subtitle = "Profile: $diabLabel"
                        ) {
                            Text(
                                text = "Log fasting or post-meal glucose regularly and keep meal-time meds consistent.",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Fasting", "Post-Meal").forEach { timing ->
                                    val selected = mealTiming == timing
                                    FilterChip(
                                        selected = selected,
                                        onClick = { mealTiming = timing },
                                        shape = CircleShape,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) palette.accent else palette.cardBorder
                                        ),
                                        label = {
                                            Text(
                                                text = timing,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = palette.inputBackground,
                                            labelColor = palette.textSecondary,
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.primaryButtonText
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = glucoseInput,
                                    onValueChange = { if (it.length <= 3) glucoseInput = it.filter { c -> c.isDigit() } },
                                    label = { Text("Sugar (mg/dL)") },
                                    placeholder = { Text("110") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                EmeraldPrimaryButton(
                                    text = "Log",
                                    onClick = {
                                        wellnessViewModel.logBloodSugar(glucoseInput, mealTiming)
                                        glucoseInput = ""
                                    },
                                    height = 52.dp,
                                    cornerRadius = 14.dp
                                )
                            }
                        }
                    }
                }

                // 5. Oncology Supportive Care Card (Q8)
                if (uiState.hasCancerSupport) {
                    item {
                        val cancerLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.CANCER, uiState.cancerStatus)
                        WellnessSectionCard(
                            icon = Icons.Default.HealthAndSafety,
                            accentColor = palette.accent2,
                            title = "Oncology Supportive Care",
                            subtitle = cancerLabel
                        ) {
                            Text(
                                text = "Track daily hydration and note any fatigue, nausea, or pain symptoms for your oncologist visit.",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { wellnessViewModel.logHydrationGlass() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.inputBackground,
                                    contentColor = palette.accent
                                ),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalDrink,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = palette.accent
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log +1 Glass of Water", fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = oncologyNote,
                                    onValueChange = { oncologyNote = it },
                                    label = { Text("Symptom / Energy Note") },
                                    placeholder = { Text("e.g. Mild fatigue after lunch") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                EmeraldPrimaryButton(
                                    text = "Save",
                                    onClick = {
                                        wellnessViewModel.logOncologyNote(oncologyNote)
                                        oncologyNote = ""
                                    },
                                    height = 52.dp,
                                    cornerRadius = 14.dp
                                )
                            }
                        }
                    }
                }

                // 6. Habit & Addiction Recovery Support Card (Q9)
                if (uiState.hasAddictionSupport) {
                    item {
                        val habitLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.ADDICTION, uiState.addictionStatus)
                        WellnessSectionCard(
                            icon = Icons.Default.Spa,
                            accentColor = palette.takenBadgeText,
                            title = "Habit & Recovery Companion",
                            subtitle = habitLabel
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.takenBadgeBg,
                                border = BorderStroke(1.dp, palette.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${uiState.recoveryDaysClean} Days Clean",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = palette.takenBadgeText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Cravings usually peak and pass within 5–10 minutes. Take 5 deep breaths!",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                EmeraldPrimaryButton(
                                    text = "I Beat a Craving!",
                                    onClick = { wellnessViewModel.logCravingBeaten() },
                                    height = 46.dp,
                                    cornerRadius = 14.dp,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { wellnessViewModel.resetRecoveryStreak(context) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.inputBackground,
                                        contentColor = palette.textSecondary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier.height(46.dp)
                                ) {
                                    Text("Reset", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                // 7. Sleep Care & Wind-Down Card (Q10)
                item {
                    val sleepLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.SLEEP, uiState.sleepStatus)
                    WellnessSectionCard(
                        icon = Icons.Default.Bedtime,
                        accentColor = palette.accent2,
                        title = "Sleep Care & Wind-Down",
                        subtitle = sleepLabel
                    ) {
                        Text(
                            text = when (uiState.sleepStatus) {
                                "sleep_insomnia" -> "Tip: Keep a fixed bedtime, avoid caffeine after 3 PM, and dim lights 30 mins before sleep."
                                "sleep_apnea" -> "Tip: Side sleeping helps airway comfort; share snoring/fatigue logs with your doctor."
                                "sleep_irregular" -> "Tip: Keep night doses anchored to a consistent 24-hour window even on shift days."
                                else -> "Tip: Adults do best with 7–8 hours of regular sleep for immune & medicine efficacy."
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Rested", "Light", "Interrupted").forEach { q ->
                                val selected = sleepQuality == q
                                FilterChip(
                                    selected = selected,
                                    onClick = { sleepQuality = q },
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) palette.accent else palette.cardBorder
                                    ),
                                    label = {
                                        Text(
                                            text = q,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = palette.inputBackground,
                                        labelColor = palette.textSecondary,
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.primaryButtonText
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = sleepHours,
                                onValueChange = { if (it.length <= 4) sleepHours = it },
                                label = { Text("Hours Slept") },
                                placeholder = { Text("7.5") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            EmeraldPrimaryButton(
                                text = "Log Sleep",
                                onClick = {
                                    wellnessViewModel.logSleepQuality(sleepHours, sleepQuality)
                                    sleepHours = ""
                                },
                                height = 52.dp,
                                cornerRadius = 14.dp
                            )
                        }
                    }
                }

                // 8. Recent Wellness Activity Logs
                item {
                    Text(
                        text = "Recent Wellness Check-Ins",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary
                    )
                }

                if (uiState.logs.isEmpty()) {
                    item {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 18.dp,
                            showGlow = false,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Text(
                                text = "No wellness check-ins logged yet. Use any tracker above to save your readings.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.logs,
                        key = { log ->
                            log.id.ifBlank { "${log.category}_${log.timestamp}_${log.value}" }
                        }
                    ) { log ->
                        WellnessLogRow(log)
                    }
                }
            }
        }
    }
}

@Composable
private fun WellnessSectionCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    val palette = MedMateColors.current
    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmeraldIconBox(
                size = 42.dp,
                cornerRadius = 14.dp,
                containerColor = accentColor.copy(alpha = 0.14f),
                borderColor = accentColor.copy(alpha = 0.30f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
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
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun WellnessLogRow(log: WellnessLog) {
    val palette = MedMateColors.current
    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        showGlow = false,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                EmeraldIconBox(
                    size = 38.dp,
                    cornerRadius = 12.dp,
                    containerColor = palette.takenBadgeBg,
                    borderColor = palette.cardBorder
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = palette.takenBadgeText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary
                    )
                    if (log.notes.isNotBlank()) {
                        Text(
                            text = "${log.date} • ${log.notes}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            EmeraldStatusBadge(
                text = log.value,
                containerColor = palette.accentSoft,
                contentColor = palette.accent,
                borderColor = palette.cardBorder
            )
        }
    }
}
