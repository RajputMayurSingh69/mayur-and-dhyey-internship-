package com.example.mayuranddhyeyinternshipproject.ui.screens.wellness

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MintAccent
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusPending
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusSuccess
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusSuccessBg
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusWarning
import com.example.mayuranddhyeyinternshipproject.ui.theme.TealPrimary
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
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Personalized Daily Schedule Summary Card (Q1-Q4 + Q7 + Q10)
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = TealPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Your Daily Schedule",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            TextButton(onClick = onRetakeQuestionnaire) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Update Q&A", color = TealPrimary, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        val times = uiState.profile?.defaultTimes ?: emptyMap()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimeSlot.entries.forEach { slot ->
                                val raw = times[slot.name] ?: String.format("%02d:%02d", slot.defaultHour, slot.defaultMinute)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MintAccent.copy(alpha = 0.18f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = ReminderScheduler.formatDisplayTime(context, raw),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TealPrimary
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
                                        shape = RoundedCornerShape(10.dp),
                                        color = TealPrimary.copy(alpha = 0.1f)
                                    ) {
                                        Text(
                                            text = "Meditation: ${ReminderScheduler.formatDisplayTime(context, medTime)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TealPrimary,
                                            modifier = Modifier.padding(10.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                if (sleepTime.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        color = StatusPending.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "Wind-Down: ${ReminderScheduler.formatDisplayTime(context, sleepTime)}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = StatusPending,
                                            modifier = Modifier.padding(10.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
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
                    accentColor = TealPrimary,
                    title = "Daily Meditation & Breathing",
                    subtitle = if (uiState.profile?.meditationTime?.isNotBlank() == true) {
                        "Scheduled daily at ${ReminderScheduler.formatDisplayTime(context, uiState.profile!!.meditationTime)}"
                    } else {
                        "Guided 60-second calm breathing for stress & BP relief"
                    }
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "breath")
                    val breathScale by infiniteTransition.animateFloat(
                        initialValue = 0.85f,
                        targetValue = 1.15f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(4000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "breath_scale"
                    )

                    AnimatedVisibility(visible = isMeditating) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .scale(breathScale)
                                    .background(TealPrimary.copy(alpha = 0.18f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${meditationSecondsLeft}s",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TealPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Inhale slowly... Exhale slowly...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (isMeditating) {
                                    isMeditating = false
                                } else {
                                    meditationSecondsLeft = 60
                                    isMeditating = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isMeditating) "Pause Timer" else "Start 1-Min Calm")
                        }
                        OutlinedButton(
                            onClick = { wellnessViewModel.logMeditationSession(5) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Log 5-Min Done")
                        }
                    }
                }
            }

            // 3. Blood Pressure Tracker Card (Q5)
            item {
                val bpLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.BLOOD_PRESSURE, uiState.bpStatus)
                WellnessSectionCard(
                    icon = Icons.Default.Favorite,
                    accentColor = if (uiState.hasBpConcern) StatusError else TealPrimary,
                    title = "Blood Pressure Monitor",
                    subtitle = "Profile: $bpLabel"
                ) {
                    Text(
                        text = if (uiState.bpStatus == "bp_low") {
                            "Tip: Stay hydrated, rise slowly from sitting, and log readings when dizzy."
                        } else {
                            "AHA Normal: <120/80 mmHg • Stage 1 High: 130–139 / 80–89 mmHg."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = diastolicInput,
                            onValueChange = { if (it.length <= 3) diastolicInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Diastolic") },
                            placeholder = { Text("80") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            wellnessViewModel.logBloodPressure(systolicInput, diastolicInput)
                            systolicInput = ""
                            diastolicInput = ""
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save BP Reading")
                    }
                }
            }

            // 4. Diabetes & Blood Sugar Card (Q6)
            if (uiState.hasDiabetesConcern) {
                item {
                    val diabLabel = HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.DIABETES, uiState.diabetesStatus)
                    WellnessSectionCard(
                        icon = Icons.Default.Bloodtype,
                        accentColor = StatusWarning,
                        title = "Diabetes & Glucose Care",
                        subtitle = "Profile: $diabLabel"
                    ) {
                        Text(
                            text = "Log fasting or post-meal glucose regularly and keep meal-time meds consistent.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fasting", "Post-Meal").forEach { timing ->
                                FilterChip(
                                    selected = mealTiming == timing,
                                    onClick = { mealTiming = timing },
                                    label = { Text(timing) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TealPrimary,
                                        selectedLabelColor = Color.White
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    wellnessViewModel.logBloodSugar(glucoseInput, mealTiming)
                                    glucoseInput = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Log")
                            }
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
                        accentColor = StatusPending,
                        title = "Oncology Supportive Care",
                        subtitle = cancerLabel
                    ) {
                        Text(
                            text = "Track daily hydration and note any fatigue, nausea, or pain symptoms for your oncologist visit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { wellnessViewModel.logHydrationGlass() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.LocalDrink, contentDescription = null, modifier = Modifier.size(18.dp), tint = TealPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log +1 Glass of Water")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    wellnessViewModel.logOncologyNote(oncologyNote)
                                    oncologyNote = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Save")
                            }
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
                        accentColor = StatusSuccess,
                        title = "Habit & Recovery Companion",
                        subtitle = habitLabel
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = StatusSuccessBg
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${uiState.recoveryDaysClean} Days Clean",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = StatusSuccess
                                )
                                Text(
                                    text = "Cravings usually peak and pass within 5–10 minutes. Take 5 deep breaths!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF1B5E20),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { wellnessViewModel.logCravingBeaten() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("I Beat a Craving!")
                            }
                            OutlinedButton(
                                onClick = { wellnessViewModel.resetRecoveryStreak(context) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("Reset")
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
                    accentColor = StatusPending,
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
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Rested", "Light", "Interrupted").forEach { q ->
                            FilterChip(
                                selected = sleepQuality == q,
                                onClick = { sleepQuality = q },
                                label = { Text(q) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealPrimary,
                                    selectedLabelColor = Color.White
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                wellnessViewModel.logSleepQuality(sleepHours, sleepQuality)
                                sleepHours = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Log Sleep")
                        }
                    }
                }
            }

            // 8. Recent Wellness Activity Logs
            item {
                Text(
                    text = "Recent Wellness Check-Ins",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (uiState.logs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "No wellness check-ins logged yet. Use any tracker above to save your readings.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(uiState.logs) { log ->
                    WellnessLogRow(log)
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(accentColor.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun WellnessLogRow(log: WellnessLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    if (log.notes.isNotBlank()) {
                        Text(
                            text = "${log.date} • ${log.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = MintAccent.copy(alpha = 0.25f)) {
                Text(
                    text = log.value,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TealPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
