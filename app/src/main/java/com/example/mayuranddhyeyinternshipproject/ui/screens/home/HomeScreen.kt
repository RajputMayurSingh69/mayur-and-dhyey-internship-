package com.example.mayuranddhyeyinternshipproject.ui.screens.home

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.graphics.BlurMaskFilter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmActionHandler
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.DoseFeedbackDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldExpandableFeatureCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingAddButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.ExitConfirmationDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.LiquidNavItem
import com.example.mayuranddhyeyinternshipproject.ui.components.LiquidWaveBottomNav
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateShareHelper
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
import com.example.mayuranddhyeyinternshipproject.ui.components.bioluminescentGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMedicineList: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToDawaiJaankari: () -> Unit = {},
    onNavigateToAiAssistant: () -> Unit = {},
    onNavigateToFeedback: () -> Unit = {},
    onAddMedicine: () -> Unit,
    onExitApp: () -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var outOfStockMedicineAlertName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(homeViewModel) {
        homeViewModel.eventFlow.collect { event ->
            when (event) {
                is HomeUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is HomeUiEvent.OutOfStockAlert -> {
                    outOfStockMedicineAlertName = event.medicineName
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        homeViewModel.loadData()
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showShareSummaryDialog by remember { mutableStateOf(false) }
    var showRecentActivityLog by rememberSaveable { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    fun hasNotificationPerm(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun hasExactAlarmPerm(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.canScheduleExactAlarms() == true
        } else true
    }

    fun hasFullScreenPerm(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.canUseFullScreenIntent() == true
        } else true
    }

    var needsNotificationPerm by remember { mutableStateOf(!hasNotificationPerm()) }
    var needsExactAlarmPerm by remember { mutableStateOf(!hasExactAlarmPerm()) }
    var needsFullScreenPerm by remember { mutableStateOf(!hasFullScreenPerm()) }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                needsNotificationPerm = !hasNotificationPerm()
                needsExactAlarmPerm = !hasExactAlarmPerm()
                needsFullScreenPerm = !hasFullScreenPerm()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Intercept back button for exit confirmation
    BackHandler {
        showExitDialog = true
    }

    // Permission Launcher for Android 13+ Notifications
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            needsNotificationPerm = !isGranted
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPerm()) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Automatically schedule alarms whenever medicines list, today's taken records, or profile update
    LaunchedEffect(uiState.medicines, uiState.todayRecords, uiState.userProfile) {
        if (uiState.medicines.isNotEmpty() || uiState.userProfile != null) {
            homeViewModel.rescheduleAllAlarms(context)
        }
    }

    // Keep the top floating notification pill synced with the user's next pending medicine and live language
    val liveBannerLang = LocalAppLanguage.current
    LaunchedEffect(uiState.slotMedicines, uiState.totalDosesToday, uiState.takenDosesToday, liveBannerLang) {
        val pendingDoses = uiState.slotMedicines.values.flatten().filter { !it.isTaken }
        if (pendingDoses.isNotEmpty()) {
            val cal = java.util.Calendar.getInstance()
            val nowMinutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
            fun toMinutes(hhMm: String): Int {
                val p = hhMm.split(":")
                val h = p.getOrNull(0)?.toIntOrNull() ?: 23
                val m = p.getOrNull(1)?.toIntOrNull() ?: 59
                return h * 60 + m
            }
            val nextDose = pendingDoses
                .filter { toMinutes(it.scheduledTime) >= nowMinutes }
                .minByOrNull { toMinutes(it.scheduledTime) }
                ?: pendingDoses.minByOrNull { toMinutes(it.scheduledTime) }
            if (nextDose != null) {
                val displayTime = ReminderScheduler.formatDisplayTime(context, nextDose.scheduledTime)
                TopNotificationBannerState.updateNextDose(nextDose.medicine.name, displayTime)
            }
        } else if (uiState.totalDosesToday > 0) {
            TopNotificationBannerState.updateAllCompleted(uiState.totalDosesToday)
        } else {
            TopNotificationBannerState.updateNextDoseText(null)
        }
    }

    if (showExitDialog) {
        ExitConfirmationDialog(
            onConfirm = {
                showExitDialog = false
                onExitApp()
            },
            onDismiss = { showExitDialog = false }
        )
    }

    if (uiState.showFeedbackDialog && uiState.lastRecordedStatus != null) {
        DoseFeedbackDialog(
            status = uiState.lastRecordedStatus!!,
            onDismiss = { homeViewModel.dismissFeedbackDialog() }
        )
    }

    val palette = MedMateColors.current

    if (outOfStockMedicineAlertName != null) {
        val medName = outOfStockMedicineAlertName ?: ""
        AlertDialog(
            onDismissRequest = { outOfStockMedicineAlertName = null },
            title = {
                Text(
                    text = tr("Update Stock Details", "स्टॉक विवरण अपडेट करें"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        "Please update the stock details for $medName. Stock is currently 0, so it cannot be marked as taken and reminders are paused until refilled.",
                        "कृपया $medName का स्टॉक विवरण अपडेट करें। स्टॉक अभी 0 है, इसलिए इसे 'ली गई' चिह्नित नहीं किया जा सकता और रिफिल होने तक रिमाइंडर रुके रहेंगे।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                EmeraldPillButton(
                    text = tr("Update Stock", "स्टॉक अपडेट करें"),
                    onClick = {
                        outOfStockMedicineAlertName = null
                        onNavigateToMedicineList()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { outOfStockMedicineAlertName = null }) {
                    Text(tr("OK", "ठीक है"), color = palette.textSecondary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    if (showShareSummaryDialog) {
        AlertDialog(
            onDismissRequest = { showShareSummaryDialog = false },
            title = {
                Text(
                    text = tr("Share summary", "सारांश साझा करें"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        "This summary contains health information. Please share it only with trusted people.",
                        "इस सारांश में स्वास्थ्य जानकारी शामिल है। कृपया इसे केवल विश्वसनीय लोगों के साथ साझा करें।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                EmeraldPillButton(
                    text = tr("Share", "साझा करें"),
                    onClick = {
                        showShareSummaryDialog = false
                        val summary = MedMateShareHelper.buildDailySummaryText(
                            context = context,
                            slotMedicines = uiState.slotMedicines
                        )
                        MedMateShareHelper.launchPlainTextShareChooser(context, summary)
                    }
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showShareSummaryDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    val currentLang = LocalAppLanguage.current
    val weekDays = remember(currentLang) { buildCurrentWeekDays(currentLang) }
    val todayDayKey = remember(weekDays) { weekDays.firstOrNull { it.isToday }?.key ?: weekDays.first().key }
    var selectedDayKey by rememberSaveable { mutableStateOf(todayDayKey) }
    val selectedDay = weekDays.firstOrNull { it.key == selectedDayKey } ?: weekDays.first()

    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MedMateTopAppBar(
                    title = tr("Hello, ${uiState.userName} 👋", "नमस्ते, ${uiState.userName} 👋"),
                    subtitle = tr("Stay consistent with your medicines", "अपनी दवाइयां समय पर लेते रहें"),
                    showSettings = true,
                    onSettingsClick = onNavigateToSettings,
                    showShareIcon = true,
                    onShareClick = { showShareSummaryDialog = true },
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications,
                    leadingContent = {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.medmate_header_logo),
                                contentDescription = tr("MedMate Logo", "MedMate लोगो"),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                EmeraldFloatingAddButton(
                    text = tr("Add Med", "दवा जोड़ें"),
                    onClick = onAddMedicine
                )
            },
            bottomBar = {
                MedMateBottomNavigation(
                    selectedTab = BottomNavTab.HOME,
                    onNavigateToHome = {},
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = onNavigateToMedicineList,
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToMediInfo = onNavigateToDawaiJaankari,
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 0. Alarm & Pop-up Permissions Banner if missing
                if (needsNotificationPerm || needsExactAlarmPerm || needsFullScreenPerm) {
                    item {
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = palette.card,
                            borderColor = palette.refillWarningText.copy(alpha = 0.45f),
                            showGlow = false,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EmeraldIconBox(
                                    size = 36.dp,
                                    cornerRadius = 11.dp,
                                    containerColor = palette.refillWarningBg,
                                    borderColor = palette.refillWarningText.copy(alpha = 0.35f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = palette.refillWarningText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = tr("Enable Alarm & Pop-up Permissions", "अलार्म और पॉप-अप अनुमतियां चालू करें"),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.refillWarningText
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tr(
                                    "Allow exact alarms and full-screen alerts so your medicine reminder rings on time with a pop-up.",
                                    "सटीक अलार्म और फुल-स्क्रीन अलर्ट की अनुमति दें ताकि आपकी दवा का रिमाइंडर पॉप-अप के साथ समय पर बजे।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    when {
                                        needsNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        needsExactAlarmPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                        needsFullScreenPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                                            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.refillWarningText),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = tr("Grant Permission", "अनुमति दें"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // 0B. 7-Day Horizontal Date Selector
                item {
                    WeekDaySelectorRow(
                        days = weekDays,
                        selectedDayKey = selectedDayKey,
                        onSelectDay = { day ->
                            selectedDayKey = day.key
                        }
                    )
                }

                // 1. Today's Summary Progress Hero Card
                item {
                    TodaySummaryCard(
                        totalDoses = uiState.totalDosesToday,
                        takenDoses = uiState.takenDosesToday,
                        onAddMedicineClick = onAddMedicine
                    )
                }

                // 1A. MedMate AI Assistant & Prescription Scanner Card
                item {
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevated = true,
                        onClick = onNavigateToAiAssistant,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            ) {
                                EmeraldIconBox(
                                    size = 42.dp,
                                    cornerRadius = 14.dp,
                                    containerColor = palette.accentSoft,
                                    borderColor = palette.cardBorder,
                                    glowColor = palette.cardGlow
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = tr("MedMate AI Assistant", "MedMate AI सहायक"),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = tr(
                                            "Ask about doses or scan Rx photo",
                                            "दवाओं पर पूछें या पर्चा स्कैन करें"
                                        ),
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            EmeraldPillButton(
                                text = tr("Ask AI", "AI से पूछें"),
                                onClick = onNavigateToAiAssistant
                            )
                        }
                    }
                }

                // 1B. Personalized Wellness & Care Focus Card (from 10-question onboarding)
                uiState.userProfile?.let { profile ->
                    item {
                        val activeCareCount = listOf(
                            profile.healthOnboarding[HealthQuestionKeys.BLOOD_PRESSURE] != "bp_normal",
                            profile.healthOnboarding[HealthQuestionKeys.DIABETES] != "diab_none",
                            profile.healthOnboarding[HealthQuestionKeys.CANCER] !in listOf(null, "", "cancer_none", "cancer_private"),
                            profile.healthOnboarding[HealthQuestionKeys.ADDICTION] !in listOf(null, "", "addict_none"),
                            profile.healthOnboarding[HealthQuestionKeys.SLEEP] !in listOf(null, "", "sleep_healthy")
                        ).count { it }
                        val medLabel = profile.meditationTime.takeIf { it.isNotBlank() }?.let {
                            val displayMedTime = ReminderScheduler.formatDisplayTime(context, it)
                            tr("Meditation at $displayMedTime", "$displayMedTime पर ध्यान (मेडिटेशन)")
                        }
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false,
                            onClick = onNavigateToWellness,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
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
                                        size = 42.dp,
                                        cornerRadius = 14.dp,
                                        containerColor = palette.accentSoft,
                                        borderColor = palette.cardBorder
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Favorite,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = tr("Personalized Care Plan", "व्यक्तिगत देखभाल योजना"),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = PlusJakartaSansFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = palette.textPrimary
                                        )
                                        val summarySub = buildString {
                                            if (medLabel != null) append(medLabel)
                                            if (activeCareCount > 0) {
                                                if (isNotEmpty()) append(" • ")
                                                append(
                                                    tr(
                                                        "$activeCareCount health tracker(s) active",
                                                        "$activeCareCount स्वास्थ्य ट्रैकर सक्रिय"
                                                    )
                                                )
                                            }
                                            if (isEmpty()) {
                                                append(
                                                    tr(
                                                        "View daily schedule, breathing & logs",
                                                        "दैनिक शेड्यूल, श्वास अभ्यास और लॉग देखें"
                                                    )
                                                )
                                            }
                                        }
                                        Text(
                                            text = summarySub,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                TextButton(onClick = onNavigateToWellness) {
                                    Text(
                                        text = tr("Open Care", "देखभाल खोलें"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.accent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Reminder Slots Section
                item {
                    val remainingDoses = (uiState.totalDosesToday - uiState.takenDosesToday).coerceAtLeast(0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedDay.isToday) {
                                tr("Today's Schedule", "आज का शेड्यूल")
                            } else {
                                tr(
                                    "${selectedDay.shortLabel}, ${selectedDay.monthShort} ${selectedDay.dayNumber} Schedule",
                                    "${selectedDay.shortLabel}, ${selectedDay.dayNumber} ${selectedDay.monthShort} का शेड्यूल"
                                )
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        if (uiState.totalDosesToday > 0) {
                            EmeraldStatusBadge(
                                text = tr("$remainingDoses remaining", "$remainingDoses शेष"),
                                containerColor = palette.card,
                                contentColor = palette.textSecondary,
                                borderColor = palette.cardBorder
                            )
                        }
                    }
                }

                // If empty medicine list
                if (uiState.medicines.isEmpty() && !uiState.isLoading) {
                    item {
                        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
                            EmptyStateView(
                                icon = Icons.Default.Medication,
                                title = tr("No Medicines Added Yet", "अभी तक कोई दवाई नहीं जोड़ी गई"),
                                description = tr(
                                    "Add your prescribed medicines to receive daily reminders.",
                                    "दैनिक रिमाइंडर पाने के लिए अपनी निर्धारित दवाइयां जोड़ें।"
                                ),
                                actionButtonText = tr("Add Your First Medicine", "अपनी पहली दवाई जोड़ें"),
                                onActionClick = onAddMedicine
                            )
                        }
                    }
                } else {
                    // Time Slots (Morning, Afternoon, Evening, Night)
                    TimeSlot.entries.forEach { slot ->
                        val medsInSlot = uiState.slotMedicines[slot] ?: emptyList()
                        if (medsInSlot.isNotEmpty()) {
                            item(key = "slot_${slot.name}") {
                                val defaultSlotTime = uiState.userProfile?.defaultTimes?.get(slot.name)
                                SlotCard(
                                    slot = slot,
                                    preferredTime24 = defaultSlotTime,
                                    items = medsInSlot,
                                    onMarkAsTaken = { item ->
                                        val active = AlarmStateManager.activeAlarm.value
                                        if (active != null && active.medicineId == item.medicine.id && active.slotName.equals(item.slot.name, ignoreCase = true)) {
                                            AlarmActionHandler.stopAlarmServiceAndClear(context, active.notificationId)
                                        }
                                        homeViewModel.markAsTaken(item, context)
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Recent Activity Records Section (1-tap compact feature box)
                item {
                    EmeraldExpandableFeatureCard(
                        icon = Icons.Default.History,
                        title = tr("Recent Activity Log", "हाल की गतिविधि लॉग"),
                        subtitle = if (uiState.todayRecords.isEmpty()) {
                            tr("No doses taken yet today", "आज अभी तक कोई खुराक नहीं ली गई")
                        } else {
                            tr("${uiState.todayRecords.size} dose(s) logged today", "आज ${uiState.todayRecords.size} खुराक दर्ज की गई")
                        },
                        expanded = showRecentActivityLog,
                        onToggle = { showRecentActivityLog = !showRecentActivityLog }
                    ) {
                        if (uiState.todayRecords.isEmpty()) {
                            Text(
                                text = tr(
                                    "No doses taken yet today. Tap 'Mark as Taken' once you take your dose.",
                                    "आज अभी तक कोई खुराक नहीं ली गई है। दवाई लेने के बाद 'ली गई चिह्नित करें' पर टैप करें।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.todayRecords.forEach { record ->
                                    RecentActivityItem(record = record)
                                }
                            }
                        }
                    }
                }

                // 4. Feedback Card
                item {
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmeraldIconBox(
                                size = 44.dp,
                                cornerRadius = 14.dp,
                                containerColor = palette.accentSoft,
                                borderColor = palette.cardBorder
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Feedback,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.feedback_card_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.feedback_card_subtitle),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 16.sp
                                    ),
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        EmeraldPillButton(
                            text = stringResource(R.string.feedback_card_button),
                            onClick = onNavigateToFeedback,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/**
 * Today's Emerald Bioluminescent hero card with 76dp glowing ring and subtle animated ECG wave.
 */
@Composable
fun TodaySummaryCard(
    totalDoses: Int,
    takenDoses: Int,
    onAddMedicineClick: () -> Unit
) {
    val palette = MedMateColors.current
    val targetProgress = if (totalDoses > 0) (takenDoses.toFloat() / totalDoses.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgressState = animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "heroRingProgress"
    )
    val percent = (targetProgress * 100).toInt()

    EmeraldCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        elevated = true,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 14.dp)
            ) {
                EmeraldStatusBadge(
                    text = tr("$percent% Complete", "$percent% पूरा"),
                    containerColor = palette.accentSoft,
                    contentColor = palette.accent,
                    borderColor = palette.cardBorder
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = tr("$takenDoses/$totalDoses Taken", "$takenDoses/$totalDoses ली गई"),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 27.sp
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (totalDoses > 0) {
                        tr("$takenDoses of $totalDoses doses taken today", "आज $totalDoses में से $takenDoses खुराक ली गईं")
                    } else {
                        tr("No doses scheduled", "कोई खुराक निर्धारित नहीं है")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }

            // 76dp Circular Progress Ring with Dark-Mode Green Glow (cached paint & draw-phase state read)
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = palette.ringTrack
                val barColor = palette.ringBar
                val ringGlowRadius = palette.ringGlowRadius
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val strokePx = 7.dp.toPx()
                            val ringStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                            val glowPx = ringGlowRadius.toPx()
                            val glowFrameworkPaint = if (glowPx > 0f) {
                                Paint().asFrameworkPaint().apply {
                                    isAntiAlias = true
                                    style = android.graphics.Paint.Style.STROKE
                                    strokeWidth = strokePx
                                    strokeCap = android.graphics.Paint.Cap.ROUND
                                    color = barColor.toArgb()
                                    maskFilter = BlurMaskFilter(glowPx, BlurMaskFilter.Blur.NORMAL)
                                }
                            } else {
                                null
                            }

                            onDrawBehind {
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = ringStroke
                                )

                                val sweep = 360f * animatedProgressState.value
                                if (sweep > 0f) {
                                    if (glowFrameworkPaint != null) {
                                        drawIntoCanvas { canvas ->
                                            canvas.nativeCanvas.drawArc(
                                                0f,
                                                0f,
                                                size.width,
                                                size.height,
                                                -90f,
                                                sweep,
                                                false,
                                                glowFrameworkPaint
                                            )
                                        }
                                    }

                                    drawArc(
                                        color = barColor,
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = ringStroke
                                    )
                                }
                            }
                        }
                )

                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary
                )
            }
        }

        if (percent == 100 && totalDoses > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("All medications completed for today! Well done!", "आज की सभी दवाइयां पूरी हो गई हैं! बहुत बढ़िया!"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.cardBorder)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("WELLNESS RHYTHM", "स्वास्थ्य लय"),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = palette.textMuted
            )
            Text(
                text = tr("Calm & Steady", "शांत और स्थिर"),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = palette.accent
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        WellnessRhythmEcgWave(
            waveColor = palette.waveLineColor,
            trackColor = palette.ringTrack,
            hasGlow = palette.isDark,
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
        )
    }
}

private data class WeekDayItem(
    val key: String,
    val shortLabel: String,
    val monthShort: String,
    val dayNumber: Int,
    val isToday: Boolean
)

private fun buildCurrentWeekDays(lang: AppLanguage = AppLanguageManager.currentLanguage): List<WeekDayItem> {
    val todayCal = java.util.Calendar.getInstance()
    val todayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(todayCal.time)
    val displayLocale = java.util.Locale.forLanguageTag(lang.code)

    val cal = java.util.Calendar.getInstance().apply {
        firstDayOfWeek = java.util.Calendar.MONDAY
        set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
    }
    val keyFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val dayFmt = java.text.SimpleDateFormat("EEE", displayLocale)
    val monthFmt = java.text.SimpleDateFormat("MMM", displayLocale)

    return List(7) {
        val key = keyFmt.format(cal.time)
        val item = WeekDayItem(
            key = key,
            shortLabel = dayFmt.format(cal.time),
            monthShort = monthFmt.format(cal.time),
            dayNumber = cal.get(java.util.Calendar.DAY_OF_MONTH),
            isToday = key == todayKey
        )
        cal.add(java.util.Calendar.DAY_OF_MONTH, 1)
        item
    }
}

/**
 * 7-Day Horizontal Date Selector matching the interactive Emerald Bioluminescent preview.
 */
@Composable
private fun WeekDaySelectorRow(
    days: List<WeekDayItem>,
    selectedDayKey: String,
    onSelectDay: (WeekDayItem) -> Unit
) {
    val palette = MedMateColors.current
    val dayShape = remember { RoundedCornerShape(16.dp) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        days.forEach { day ->
            val isSelected = day.key == selectedDayKey
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isSelected) {
                            Modifier.bioluminescentGlow(
                                glowColor = palette.buttonGlow,
                                cornerRadius = 16.dp,
                                blurRadius = 12.dp,
                                offsetY = 2.dp
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(dayShape)
                    .background(if (isSelected) palette.accent else palette.card, dayShape)
                    .then(
                        if (!isSelected) {
                            Modifier.border(1.dp, palette.cardBorder, dayShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelectDay(day) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = day.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isSelected) palette.primaryButtonText.copy(alpha = 0.85f) else palette.textSecondary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${day.dayNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isSelected) palette.primaryButtonText else palette.textSecondary,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.height(4.dp))
                val dotColor = when {
                    isSelected -> palette.primaryButtonText
                    day.isToday -> palette.accent
                    else -> Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(dotColor, CircleShape)
                )
            }
        }
    }
}

/**
 * Animated Bioluminescent Wellness Rhythm ECG wave matching the pulseFlow animation
 * (draw-in 0%->50% and wipe-out 50%->100% over 4.2s on top of a dim static ECG track).
 */
@Composable
private fun WellnessRhythmEcgWave(
    waveColor: Color,
    trackColor: Color,
    hasGlow: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseFlow")
    val flowProgressState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseFlowProgress"
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val baseY = h * 0.50f

            // Exact viewBox 0..300 x 0..34 proportions from the live HTML ECG SVG
            val ecgPath = Path().apply {
                moveTo(0f, baseY)
                lineTo(w * (78f / 300f), baseY)
                lineTo(w * (92f / 300f), baseY)
                lineTo(w * (102f / 300f), h * (6f / 34f))
                lineTo(w * (114f / 300f), h * (28f / 34f))
                lineTo(w * (124f / 300f), h * (10f / 34f))
                lineTo(w * (132f / 300f), baseY)
                lineTo(w * (198f / 300f), baseY)
                lineTo(w * (208f / 300f), baseY)
                lineTo(w * (216f / 300f), h * (9f / 34f))
                lineTo(w * (226f / 300f), h * (25f / 34f))
                lineTo(w * (234f / 300f), h * (13f / 34f))
                lineTo(w * (241f / 300f), baseY)
                lineTo(w, baseY)
            }

            val pathMeasure = PathMeasure().apply { setPath(ecgPath, false) }
            val totalLength = pathMeasure.length.coerceAtLeast(1f)
            val segmentPath = Path()

            val trackPx = 2.dp.toPx()
            val strokePx = 2.3.dp.toPx()
            val glowPx = if (hasGlow) 5.dp.toPx() else 2.dp.toPx()
            val trackStroke = Stroke(
                width = trackPx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val waveStroke = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val glowFrameworkPaint = Paint().asFrameworkPaint().apply {
                isAntiAlias = true
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = strokePx * 1.45f
                strokeCap = android.graphics.Paint.Cap.ROUND
                strokeJoin = android.graphics.Paint.Join.ROUND
                maskFilter = BlurMaskFilter(glowPx, BlurMaskFilter.Blur.NORMAL)
            }
            val glowBaseAlpha = if (hasGlow) 0.55f else 0.25f

            onDrawBehind {
                // Static dim ECG baseline + pulse track behind
                drawPath(
                    path = ecgPath,
                    color = trackColor,
                    style = trackStroke
                )

                val p = flowProgressState.value
                val eased = if (p <= 0.5f) {
                    FastOutSlowInEasing.transform(p * 2f)
                } else {
                    FastOutSlowInEasing.transform((p - 0.5f) * 2f)
                }
                val startDist = if (p <= 0.5f) 0f else totalLength * eased
                val stopDist = if (p <= 0.5f) totalLength * eased else totalLength
                val alpha = if (p <= 0.5f) {
                    0.35f + 0.65f * eased
                } else {
                    1.0f - 0.65f * eased
                }

                segmentPath.reset()
                if (stopDist > startDist && pathMeasure.getSegment(startDist, stopDist, segmentPath, true)) {
                    glowFrameworkPaint.color = waveColor.copy(alpha = glowBaseAlpha * alpha).toArgb()
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawPath(segmentPath.asAndroidPath(), glowFrameworkPaint)
                    }

                    drawPath(
                        path = segmentPath,
                        color = waveColor.copy(alpha = alpha),
                        style = waveStroke
                    )
                }
            }
        }
    )
}

/**
 * Card for each time slot (Morning, Afternoon, Evening, Night).
 */
@Composable
fun SlotCard(
    slot: TimeSlot,
    preferredTime24: String? = null,
    items: List<ScheduledSlotMedicine>,
    onMarkAsTaken: (ScheduledSlotMedicine) -> Unit
) {
    val context = LocalContext.current
    val palette = MedMateColors.current
    val hasPending = items.any { !it.isTaken }
    var isExpanded by rememberSaveable(slot.name, hasPending) { mutableStateOf(hasPending) }
    val slotTitleWithTime = if (!preferredTime24.isNullOrBlank()) {
        "${slot.localizedTitle()} (${ReminderScheduler.formatDisplayTime(context, preferredTime24)})"
    } else {
        slot.localizedTitle()
    }
    EmeraldCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                EmeraldIconBox(
                    size = 38.dp,
                    cornerRadius = 12.dp,
                    containerColor = palette.accentSoft,
                    borderColor = palette.cardBorder
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slotTitleWithTime,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr("${items.count { it.isTaken }}/${items.size} Taken", "${items.count { it.isTaken }}/${items.size} ली गई"),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isExpanded = !isExpanded },
                shape = RoundedCornerShape(12.dp),
                color = if (isExpanded) palette.inputBackground else palette.accentSoft,
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) palette.cardBorder else palette.accent.copy(alpha = 0.45f)
                )
            ) {
                Text(
                    text = if (isExpanded) tr("Hide", "छुपाएं") else tr("Open", "खोलें"),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = if (isExpanded) palette.textSecondary else palette.accent,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                items.forEachIndexed { index, item ->
                    SlotMedicineRow(
                        item = item,
                        onMarkAsTaken = { onMarkAsTaken(item) }
                    )
                    if (index < items.size - 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

private fun medicineIconForForm(formName: String): ImageVector {
    return when (formName.uppercase()) {
        MedicineForm.SYRUP.name -> Icons.Default.LocalDrink
        MedicineForm.INJECTION.name -> Icons.Default.Vaccines
        MedicineForm.OINTMENT.name -> Icons.Default.MedicalServices
        else -> Icons.Default.Medication
    }
}

/**
 * Individual medicine row inside a slot.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlotMedicineRow(
    item: ScheduledSlotMedicine,
    onMarkAsTaken: () -> Unit
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val displayTime = ReminderScheduler.formatDisplayTime(context, item.scheduledTime)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.inputBackground,
        border = BorderStroke(1.dp, palette.cardBorder),
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EmeraldIconBox(
                size = 44.dp,
                cornerRadius = 14.dp,
                containerColor = if (item.isTaken) palette.takenBadgeBg else palette.accentSoft,
                borderColor = palette.cardBorder
            ) {
                Icon(
                    imageVector = medicineIconForForm(item.medicine.form),
                    contentDescription = null,
                    tint = if (item.isTaken) palette.takenBadgeText else palette.accent,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = item.medicine.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.medicine.dosage} • $displayTime",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DoseStatusChip(status = item.status)
                    EmeraldStatusBadge(
                        text = tr("Stock: ${item.medicine.stockCount}", "स्टॉक: ${item.medicine.stockCount}"),
                        containerColor = palette.accentSoft,
                        contentColor = palette.accent,
                        borderColor = palette.cardBorder
                    )
                }
            }

            if (item.isTaken) {
                EmeraldStatusBadge(
                    text = stringResource(R.string.status_taken),
                    leadingIcon = Icons.Default.Check,
                    containerColor = palette.takenBadgeBg,
                    contentColor = palette.takenBadgeText,
                    borderColor = palette.cardBorder
                )
            } else {
                EmeraldPillButton(
                    text = stringResource(R.string.mark_as_taken),
                    onClick = onMarkAsTaken,
                    enabled = !item.isPendingWrite
                )
            }
        }
    }
}

/**
 * Pill status chip showing Taken / Pending / Late (Locked horizontally, never wraps vertically).
 */
@Composable
fun DoseStatusChip(status: DoseStatus) {
    val palette = MedMateColors.current
    val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
    val errorBg = StatusError.copy(alpha = if (palette.isDark) 0.22f else 0.12f)

    val label = status.localizedLabel()
    val (bgColor, textColor) = when (status) {
        DoseStatus.ON_TIME -> palette.takenBadgeBg to palette.takenBadgeText
        DoseStatus.SLIGHTLY_LATE -> palette.refillWarningBg to palette.refillWarningText
        DoseStatus.VERY_LATE -> errorBg to errorText
        DoseStatus.PENDING -> palette.accentSoft to palette.accent2
        DoseStatus.MISSED -> errorBg to errorText
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = textColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/**
 * Recent Activity item row.
 */
@Composable
fun RecentActivityItem(record: com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord) {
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
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                EmeraldIconBox(
                    size = 40.dp,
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
                        text = record.medicineName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val slotLabel = TimeSlot.entries.firstOrNull {
                        it.name.equals(record.slot, ignoreCase = true) ||
                            it.title.equals(record.slot, ignoreCase = true)
                    }?.localizedTitle() ?: record.slot
                    Text(
                        text = tr("Taken at ${record.takenTime} ($slotLabel)", "${record.takenTime} पर ली गई ($slotLabel)"),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            DoseStatusChip(status = DoseStatus.fromString(record.status))
        }
    }
}

enum class BottomNavTab {
    HOME, HISTORY, MEDICINES, WELLNESS, MEDI_INFO, PROFILE
}

@Composable
fun MedMateBottomNavigation(
    selectedTab: BottomNavTab,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToMediInfo: () -> Unit = {},
    onNavigateToProfile: () -> Unit
) {
    val items = listOf(
        LiquidNavItem(
            route = "home",
            label = tr("Home", "होम"),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        LiquidNavItem(
            route = "history",
            label = tr("History", "इतिहास"),
            selectedIcon = Icons.Filled.History,
            unselectedIcon = Icons.Outlined.History
        ),
        LiquidNavItem(
            route = "medicines",
            label = tr("Meds", "दवाइयां"),
            selectedIcon = Icons.Filled.Medication,
            unselectedIcon = Icons.Outlined.Medication
        ),
        LiquidNavItem(
            route = "wellness",
            label = tr("Care", "देखभाल"),
            selectedIcon = Icons.Filled.Favorite,
            unselectedIcon = Icons.Outlined.FavoriteBorder
        ),
        LiquidNavItem(
            route = "medi_info",
            label = stringResource(R.string.medi_info_section_name),
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
        ),
        LiquidNavItem(
            route = "profile",
            label = tr("Profile", "प्रोफ़ाइल"),
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    val callbacks = listOf(
        onNavigateToHome,
        onNavigateToHistory,
        onNavigateToMedicines,
        onNavigateToWellness,
        onNavigateToMediInfo,
        onNavigateToProfile
    )

    LiquidWaveBottomNav(
        items = items,
        selectedIndex = selectedTab.ordinal,
        onSelect = { index -> callbacks.getOrNull(index)?.invoke() }
    )
}
