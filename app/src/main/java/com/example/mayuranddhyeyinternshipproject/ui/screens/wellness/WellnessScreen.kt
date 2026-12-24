package com.example.mayuranddhyeyinternshipproject.ui.screens.wellness

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.LegacyDataLocalizer
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.Chip
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiBurst
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldExpandableFeatureCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.ScreenRevealItem
import com.example.mayuranddhyeyinternshipproject.ui.components.StaggeredItemReveal
import com.example.mayuranddhyeyinternshipproject.ui.components.bounceOnTrigger
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.horizontalShake
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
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
    onNavigateToMediInfo: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by wellnessViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val confettiController = LocalConfettiController.current ?: remember { ConfettiController() }
    val palette = MedMateColors.current

    LaunchedEffect(Unit) {
        wellnessViewModel.loadWellness(context)
    }

    var bpShakeTrigger by remember { mutableIntStateOf(0) }
    var sleepShakeTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            val lower = msg.lowercase()
            val isSuccess = (lower.contains("logged") ||
                lower.contains("saved") ||
                lower.contains("recorded") ||
                lower.contains("great") ||
                lower.contains("दर्ज") ||
                lower.contains("सहेज") ||
                lower.contains("बहुत अच्छा") ||
                lower.contains("पूरा")) &&
                !lower.contains("fail") &&
                !lower.contains("error") &&
                !lower.contains("unable") &&
                !lower.contains("विफल") &&
                !lower.contains("त्रुटि") &&
                !lower.contains("मान्य")
            if (isSuccess) {
                confettiController.burst()
            }
            MedMateToastController.show(msg)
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
    var expandedSectionKey by rememberSaveable { mutableStateOf<String?>(null) }

    fun toggleSection(key: String) {
        expandedSectionKey = if (expandedSectionKey == key) null else key
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Wellness & Care Plan", "स्वास्थ्य और देखभाल योजना"),
                    subtitle = tr("Personalized schedule & health trackers", "व्यक्तिगत समय-सारणी और स्वास्थ्य ट्रैकर"),
                    useLargeTitle = true,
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
                    onNavigateToMediInfo = onNavigateToMediInfo,
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Personalized Daily Schedule Summary Card (SmoothAccordionCard)
                item(key = "care_schedule") {
                    StaggeredReveal(index = 0) {
                    SmoothAccordionCard(
                        icon = Icons.Default.AccessTime,
                        title = tr("Your Daily Schedule", "आपका दैनिक शेड्यूल"),
                        subtitle = tr("Morning, Afternoon, Evening & Night care plan", "सुबह, दोपहर, शाम और रात की देखभाल योजना"),
                        expanded = expandedSectionKey == "schedule",
                        onToggle = { toggleSection("schedule") }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onRetakeQuestionnaire) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = palette.accent
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr("Update Q&A", "प्रश्नोत्तर अपडेट करें"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.accent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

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
                                            text = slot.localizedTitle(),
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
                                            text = tr(
                                                "Meditation: ${ReminderScheduler.formatDisplayTime(context, medTime)}",
                                                "ध्यान: ${ReminderScheduler.formatDisplayTime(context, medTime)}"
                                            ),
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
                                            text = tr(
                                                "Wind-Down: ${ReminderScheduler.formatDisplayTime(context, sleepTime)}",
                                                "सोने की तैयारी: ${ReminderScheduler.formatDisplayTime(context, sleepTime)}"
                                            ),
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
                }

                // 2. Guided Meditation & Breathing Card (Q7)
                item {
                    WellnessSectionCard(
                        icon = Icons.Default.SelfImprovement,
                        accentColor = palette.accent,
                        title = tr("Daily Meditation & Breathing", "दैनिक ध्यान और श्वास अभ्यास"),
                        subtitle = if (uiState.profile?.meditationTime?.isNotBlank() == true) {
                            tr(
                                "Scheduled daily at ${ReminderScheduler.formatDisplayTime(context, uiState.profile!!.meditationTime)}",
                                "रोज़ाना निर्धारित समय: ${ReminderScheduler.formatDisplayTime(context, uiState.profile!!.meditationTime)}"
                            )
                        } else {
                            tr(
                                "Guided 60-second calm breathing for stress & BP relief",
                                "तनाव और बीपी कम करने के लिए 60-सेकंड का शांत श्वास अभ्यास"
                            )
                        },
                        expanded = expandedSectionKey == "meditation",
                        onToggle = { toggleSection("meditation") }
                    ) {
                        AnimatedVisibility(visible = isMeditating) {
                            val animateBreath = LocalAnimationsActive.current && !LocalReducedMotion.current
                            val breathScaleState = if (animateBreath) {
                                val infiniteTransition = rememberInfiniteTransition(label = "breath")
                                infiniteTransition.animateFloat(
                                    initialValue = 0.78f,
                                    targetValue = 1.38f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(4000, easing = EaseInOut),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "breath_scale"
                                )
                            } else {
                                null
                            }
                            val isBreathingIn = ((60 - meditationSecondsLeft) / 4) % 2 == 0
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(144.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Soft pulsing emerald breathing halo (0.78f <-> 1.38f, 4s In / 4s Out)
                                    Box(
                                        modifier = Modifier
                                            .size(96.dp)
                                            .graphicsLayer {
                                                val bs = breathScaleState?.value ?: 1f
                                                scaleX = bs
                                                scaleY = bs
                                                alpha = (0.35f + 0.45f * ((bs - 0.78f) / 0.60f)).coerceIn(0.25f, 0.85f)
                                            }
                                            .drawWithCache {
                                                val halo = Brush.radialGradient(
                                                    colors = listOf(MedMateGlow.copy(alpha = 0.42f), MedMateTeal.copy(alpha = 0.16f), Color.Transparent),
                                                    center = Offset(size.width / 2f, size.height / 2f),
                                                    radius = size.minDimension / 2f
                                                )
                                                onDrawBehind { drawCircle(brush = halo) }
                                            }
                                    )
                                    com.example.mayuranddhyeyinternshipproject.ui.components.Ring(
                                        progress = ((60 - meditationSecondsLeft).toFloat() / 60f).coerceIn(0f, 1f),
                                        centerLabel = tr("${meditationSecondsLeft}s", "${meditationSecondsLeft}से"),
                                        size = 96.dp,
                                        strokeWidth = 7.dp,
                                        textColor = palette.accent
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isBreathingIn) {
                                        tr("Breathe In...", "सांस अंदर लें...")
                                    } else {
                                        tr("Breathe Out...", "सांस बाहर छोड़ें...")
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.accent
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            EmeraldPrimaryButton(
                                text = if (isMeditating) tr("Pause Timer", "टाइमर रोकें") else tr("Start 1-Min Calm", "1-मिनट शांति शुरू करें"),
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
                            val log5Bounce = remember { com.example.mayuranddhyeyinternshipproject.ui.components.BounceController() }
                            OutlinedButton(
                                onClick = {
                                    log5Bounce.trigger()
                                    wellnessViewModel.logMeditationSession(5)
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.inputBackground,
                                    contentColor = palette.textPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .bounceOnTrigger(log5Bounce)
                            ) {
                                Text(
                                    text = tr("Log 5-Min Done", "5-मिनट पूरा दर्ज करें"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                        title = tr("Blood Pressure Monitor", "ब्लड प्रेशर मॉनिटर"),
                        subtitle = tr("Profile: $bpLabel", "प्रोफ़ाइल: $bpLabel"),
                        expanded = expandedSectionKey == "bp",
                        onToggle = { toggleSection("bp") }
                    ) {
                        Text(
                            text = if (uiState.bpStatus == "bp_low") {
                                tr(
                                    "Tip: Stay hydrated, rise slowly from sitting, and log readings when dizzy.",
                                    "सुझाव: पर्याप्त पानी पिएं, बैठने के बाद धीरे उठें और चक्कर आने पर रीडिंग दर्ज करें।"
                                )
                            } else {
                                tr(
                                    "AHA Normal: <120/80 mmHg • Stage 1 High: 130–139 / 80–89 mmHg.",
                                    "सामान्य (AHA): <120/80 mmHg • स्टेज 1 उच्च: 130–139 / 80–89 mmHg।"
                                )
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val sysInteraction = remember { MutableInteractionSource() }
                        val sysFocused by sysInteraction.collectIsFocusedAsState()
                        val diaInteraction = remember { MutableInteractionSource() }
                        val diaFocused by diaInteraction.collectIsFocusedAsState()
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalShake(bpShakeTrigger)
                        ) {
                            OutlinedTextField(
                                value = systolicInput,
                                onValueChange = { if (it.length <= 3) systolicInput = it.filter { c -> c.isDigit() } },
                                interactionSource = sysInteraction,
                                label = { Text(tr("Systolic", "सिस्टोलिक (ऊपरी)")) },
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
                                interactionSource = diaInteraction,
                                label = { Text(tr("Diastolic", "डायस्टोलिक (निचली)")) },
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
                            text = tr("Save BP Reading", "बीपी रीडिंग सहेजें"),
                            onClick = {
                                val sysVal = systolicInput.toIntOrNull()
                                val diaVal = diastolicInput.toIntOrNull()
                                if (sysVal == null || diaVal == null || sysVal !in 50..260 || diaVal !in 30..160) {
                                    bpShakeTrigger += 1
                                    MedMateToastController.show(
                                        com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                                            "Enter valid BP (e.g. 120 / 80)",
                                            "मान्य बीपी दर्ज करें (जैसे 120 / 80)"
                                        )
                                    )
                                } else {
                                    wellnessViewModel.logBloodPressure(systolicInput, diastolicInput)
                                    systolicInput = ""
                                    diastolicInput = ""
                                }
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
                            title = tr("Diabetes & Glucose Care", "डायबिटीज और ग्लूकोज़ देखभाल"),
                            subtitle = tr("Profile: $diabLabel", "प्रोफ़ाइल: $diabLabel"),
                            expanded = expandedSectionKey == "diabetes",
                            onToggle = { toggleSection("diabetes") }
                        ) {
                            Text(
                                text = tr(
                                    "Log fasting or post-meal glucose regularly and keep meal-time meds consistent.",
                                    "नियमित रूप से खाली पेट या भोजन के बाद का शुगर स्तर दर्ज करें और भोजन समय की दवाइयां नियमित रखें।"
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "Fasting" to tr("Fasting", "खाली पेट"),
                                    "Post-Meal" to tr("Post-Meal", "भोजन के बाद")
                                ).forEach { (timing, timingLabel) ->
                                    Chip(
                                        text = timingLabel,
                                        selected = mealTiming == timing,
                                        onClick = { mealTiming = timing }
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
                                    label = { Text(tr("Sugar (mg/dL)", "शुगर (mg/dL)")) },
                                    placeholder = { Text("110") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                EmeraldPrimaryButton(
                                    text = tr("Log", "दर्ज करें"),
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
                            title = tr("Oncology Supportive Care", "कैंसर सहायक देखभाल"),
                            subtitle = cancerLabel,
                            expanded = expandedSectionKey == "cancer",
                            onToggle = { toggleSection("cancer") }
                        ) {
                            Text(
                                text = tr(
                                    "Track daily hydration and note any fatigue, nausea, or pain symptoms for your oncologist visit.",
                                    "अपने डॉक्टर को दिखाने के लिए रोज़ाना पानी की मात्रा और थकान, मतली या दर्द के लक्षण नोट करें।"
                                ),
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
                                Text(tr("Log +1 Glass of Water", "+1 गिलास पानी दर्ज करें"), fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = oncologyNote,
                                    onValueChange = { oncologyNote = it },
                                    label = { Text(tr("Symptom / Energy Note", "लक्षण / ऊर्जा नोट")) },
                                    placeholder = { Text(tr("e.g. Mild fatigue after lunch", "उदा. दोपहर के भोजन के बाद हल्की थकान")) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.weight(1f)
                                )
                                EmeraldPrimaryButton(
                                    text = tr("Save", "सहेजें"),
                                    onClick = {
                                        if (oncologyNote.isBlank()) {
                                            MedMateToastController.show(
                                                com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                                                    "Please enter a symptom or energy note.",
                                                    "कृपया लक्षण या ऊर्जा नोट दर्ज करें।"
                                                )
                                            )
                                        } else {
                                            wellnessViewModel.logOncologyNote(oncologyNote)
                                            oncologyNote = ""
                                        }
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
                            title = tr("Habit & Recovery Companion", "आदत सुधार और रिकवरी साथी"),
                            subtitle = tr("${uiState.recoveryDaysClean} Days Clean • $habitLabel", "${uiState.recoveryDaysClean} दिन संयमित • $habitLabel"),
                            expanded = expandedSectionKey == "habit",
                            onToggle = { toggleSection("habit") }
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
                                        text = tr("${uiState.recoveryDaysClean} Days Clean", "${uiState.recoveryDaysClean} दिन संयमित"),
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = palette.takenBadgeText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tr(
                                            "Cravings usually peak and pass within 5–10 minutes. Take 5 deep breaths!",
                                            "लालसा आमतौर पर 5–10 मिनट में कम हो जाती है। 5 गहरी सांसें लें!"
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                EmeraldPrimaryButton(
                                    text = tr("I Beat a Craving!", "मैंने लालसा पर काबू पाया!"),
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
                                    Text(tr("Reset", "रीसेट"), style = MaterialTheme.typography.labelLarge)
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
                        title = tr("Sleep Care & Wind-Down", "नींद की देखभाल और आराम"),
                        subtitle = sleepLabel,
                        expanded = expandedSectionKey == "sleep",
                        onToggle = { toggleSection("sleep") }
                    ) {
                        Text(
                            text = when (uiState.sleepStatus) {
                                "sleep_insomnia" -> tr(
                                    "Tip: Keep a fixed bedtime, avoid caffeine after 3 PM, and dim lights 30 mins before sleep.",
                                    "सुझाव: सोने का एक निश्चित समय रखें, दोपहर 3 बजे के बाद कैफीन न लें और सोने से 30 मिनट पहले रोशनी कम कर दें।"
                                )
                                "sleep_apnea" -> tr(
                                    "Tip: Side sleeping helps airway comfort; share snoring/fatigue logs with your doctor.",
                                    "सुझाव: करवट लेकर सोने से सांस लेने में आसानी होती है; खर्राटे/थकान का रिकॉर्ड डॉक्टर से साझा करें।"
                                )
                                "sleep_irregular" -> tr(
                                    "Tip: Keep night doses anchored to a consistent 24-hour window even on shift days.",
                                    "सुझाव: शिफ्ट वाले दिनों में भी रात की दवाइयां एक नियमित 24-घंटे के अंतराल पर ही लें।"
                                )
                                else -> tr(
                                    "Tip: Adults do best with 7–8 hours of regular sleep for immune & medicine efficacy.",
                                    "सुझाव: बेहतर रोग प्रतिरोधक क्षमता और दवा के असर के लिए वयस्कों को 7–8 घंटे की नियमित नींद लेनी चाहिए।"
                                )
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Rested" to tr("Rested", "ताज़गी भरी"),
                                "Light" to tr("Light", "हल्की"),
                                "Interrupted" to tr("Interrupted", "टूटती हुई")
                            ).forEach { (q, qLabel) ->
                                CarePopChip(
                                    text = qLabel,
                                    selected = sleepQuality == q,
                                    onClick = { sleepQuality = q }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val sleepInteraction = remember { MutableInteractionSource() }
                        val sleepFocused by sleepInteraction.collectIsFocusedAsState()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalShake(sleepShakeTrigger)
                        ) {
                            OutlinedTextField(
                                value = sleepHours,
                                onValueChange = { if (it.length <= 4) sleepHours = it },
                                interactionSource = sleepInteraction,
                                label = { Text(tr("Hours Slept", "सोने के घंटे")) },
                                placeholder = { Text("7.5") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            EmeraldPrimaryButton(
                                text = tr("Log Sleep", "नींद दर्ज करें"),
                                onClick = {
                                    val hrs = sleepHours.toFloatOrNull()
                                    if (hrs == null || hrs <= 0f || hrs > 24f) {
                                        sleepShakeTrigger += 1
                                        MedMateToastController.show(
                                            com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                                                "Enter valid sleep hours (1–24)",
                                                "मान्य नींद के घंटे दर्ज करें (1–24)"
                                            )
                                        )
                                    } else {
                                        wellnessViewModel.logSleepQuality(sleepHours, sleepQuality)
                                        sleepHours = ""
                                    }
                                },
                                height = 52.dp,
                                cornerRadius = 14.dp
                            )
                        }
                    }
                }

                // 8. Recent Wellness Activity Logs (SmoothAccordionCard)
                item(key = "care_logs") {
                    StaggeredReveal(index = 2) {
                    SmoothAccordionCard(
                        icon = Icons.Default.CheckCircle,
                        title = tr("Recent Wellness Check-Ins", "हाल के स्वास्थ्य चेक-इन"),
                        subtitle = if (uiState.logs.isEmpty()) {
                            tr("No check-ins logged yet", "अभी तक कोई चेक-इन दर्ज नहीं है")
                        } else {
                            tr("${uiState.logs.size} check-in(s) logged", "${uiState.logs.size} चेक-इन दर्ज किए गए")
                        },
                        expanded = expandedSectionKey == "logs",
                        onToggle = { toggleSection("logs") }
                    ) {
                        if (uiState.logs.isEmpty()) {
                            Text(
                                text = tr(
                                    "No wellness check-ins logged yet. Open any tracker above to save your readings.",
                                    "अभी तक कोई स्वास्थ्य चेक-इन दर्ज नहीं हुआ है। अपनी रीडिंग सहेजने के लिए ऊपर कोई भी ट्रैकर खोलें।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        } else {
                            val slide12Px = with(LocalDensity.current) { 12.dp.toPx() }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.logs.forEachIndexed { idx, log ->
                                    StaggeredItemReveal(index = idx, slideFromLeftPx = slide12Px, slideUpPx = 0f) {
                                        WellnessLogRow(log)
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
    if (LocalConfettiController.current == null) {
        ConfettiBurst(controller = confettiController)
    }
    }
}

@Composable
private fun CarePopChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = MedMateColors.current
    val popScale = remember { Animatable(1f) }
    val reducedMotion = LocalReducedMotion.current
    LaunchedEffect(selected) {
        if (selected && !reducedMotion) {
            popScale.snapTo(0.90f)
            popScale.animateTo(1f, MedMateMotionSpecs.OvershootSpring)
        }
    }
    Box(
        modifier = Modifier
            .graphicsLayer {
                val s = popScale.value
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier.background(palette.primaryButtonBrush, CircleShape)
                } else {
                    Modifier
                        .background(palette.inputBackground, CircleShape)
                        .border(1.dp, palette.cardBorder, CircleShape)
                }
            )
            .bouncyPress(pressedScale = 0.93f, onPrimary = selected, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = if (selected) Color.White else palette.textPrimary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun WellnessSectionCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    StaggeredReveal(index = 1) {
        SmoothAccordionCard(
            icon = icon,
            accentColor = accentColor,
            title = title,
            subtitle = subtitle,
            expanded = expanded,
            onToggle = onToggle,
            content = { content() }
        )
    }
}

@Composable
private fun WellnessLogRow(log: WellnessLog) {
    val palette = MedMateColors.current
    val isHindi = LocalAppLanguage.current == AppLanguage.HINDI
    val displayLog = remember(log, isHindi) {
        LegacyDataLocalizer.localizeWellnessLog(log, isHindi)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 18.dp)
            .padding(14.dp)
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
                        text = displayLog.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary
                    )
                    if (displayLog.notes.isNotBlank()) {
                        Text(
                            text = "${displayLog.date} • ${displayLog.notes}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            EmeraldStatusBadge(
                text = displayLog.value,
                containerColor = palette.accentSoft,
                contentColor = palette.accent,
                borderColor = palette.cardBorder
            )
        }
    }
}
