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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.composed
import androidx.compose.animation.core.keyframes
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
import com.example.mayuranddhyeyinternshipproject.ui.components.AppDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.ChevronAccordion
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiBurst
import com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.components.CountUpText
import com.example.mayuranddhyeyinternshipproject.ui.components.DoseFeedbackDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.DoseRow
import com.example.mayuranddhyeyinternshipproject.ui.components.EcgWave
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldExpandableFeatureCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingAddButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.ExitConfirmationDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.LiquidNavItem
import com.example.mayuranddhyeyinternshipproject.ui.components.LiquidWaveBottomNav
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateShareHelper
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.Ring
import com.example.mayuranddhyeyinternshipproject.ui.components.ScreenRevealItem
import com.example.mayuranddhyeyinternshipproject.ui.components.Skeleton
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedCounterText
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.FlipNumberText
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.horizontalShake
import com.example.mayuranddhyeyinternshipproject.ui.motion.shimmerSheen
import com.example.mayuranddhyeyinternshipproject.ui.components.StaggeredItemReveal
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateRingEnd
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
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
        AnimatedMedMateDialog(
            onDismissRequest = { outOfStockMedicineAlertName = null }
        ) {
            Text(
                text = tr("Update Stock Details", "स्टॉक विवरण अपडेट करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "Please update the stock details for $medName. Stock is currently 0, so it cannot be marked as taken and reminders are paused until refilled.",
                    "कृपया $medName का स्टॉक विवरण अपडेट करें। स्टॉक अभी 0 है, इसलिए इसे 'ली गई' चिह्नित नहीं किया जा सकता और रिफिल होने तक रिमाइंडर रुके रहेंगे।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { outOfStockMedicineAlertName = null }) {
                    Text(tr("OK", "ठीक है"), color = palette.textSecondary)
                }
                EmeraldPillButton(
                    text = tr("Update Stock", "स्टॉक अपडेट करें"),
                    onClick = {
                        outOfStockMedicineAlertName = null
                        onNavigateToMedicineList()
                    }
                )
            }
        }
    }

    if (showShareSummaryDialog) {
        AnimatedMedMateDialog(onDismissRequest = { showShareSummaryDialog = false }) {
            Text(
                text = tr("Share summary", "सारांश साझा करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "This summary contains health information. Please share it only with trusted people.",
                    "इस सारांश में स्वास्थ्य जानकारी शामिल है। कृपया इसे केवल विश्वसनीय लोगों के साथ साझा करें।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showShareSummaryDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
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
            }
        }
    }

    val currentLang = LocalAppLanguage.current
    val weekDays = remember(currentLang) { buildCurrentWeekDays(currentLang) }
    val todayDayKey = remember(weekDays) { weekDays.firstOrNull { it.isToday }?.key ?: weekDays.first().key }
    var selectedDayKey by rememberSaveable { mutableStateOf(todayDayKey) }
    val selectedDay = weekDays.firstOrNull { it.key == selectedDayKey } ?: weekDays.first()
    val confettiController = LocalConfettiController.current ?: remember { ConfettiController() }
    val listState = rememberLazyListState()
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    var ecgBoostActive by remember { mutableStateOf(false) }
    var ecgBoostTrigger by remember { mutableStateOf(0) }
    val expandedSlotOverrides = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(ecgBoostTrigger) {
        if (ecgBoostTrigger > 0) {
            ecgBoostActive = true
            delay(1500L)
            ecgBoostActive = false
        }
    }

    val nextPendingDose = remember(uiState.slotMedicines) {
        val pending = uiState.slotMedicines.values.flatten().filter { !it.isTaken }
        if (pending.isEmpty()) {
            null
        } else {
            val cal = java.util.Calendar.getInstance()
            val nowMin = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
            fun toMin(hhMm: String): Int {
                val p = hhMm.split(":")
                return (p.getOrNull(0)?.toIntOrNull() ?: 23) * 60 + (p.getOrNull(1)?.toIntOrNull() ?: 59)
            }
            pending.filter { toMin(it.scheduledTime) >= nowMin }.minByOrNull { toMin(it.scheduledTime) }
                ?: pending.minByOrNull { toMin(it.scheduledTime) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HomeHeaderSparkleDots(modifier = Modifier.align(Alignment.Center))
                    MedMateTopAppBar(
                    title = tr("Hello, ${uiState.userName} 👋", "नमस्ते, ${uiState.userName} 👋"),
                    subtitle = tr("Stay consistent with your medicines", "अपनी दवाइयां समय पर लेते रहें"),
                    useLargeTitle = false,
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
                }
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
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 0A. Sleek Centered Live Next-Dose Banner (expands & scrolls to slot on tap)
                if (nextPendingDose != null) {
                    item(key = "live_next_dose_banner") {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            HomeLiveNextDosePill(
                                medicineName = nextPendingDose.medicine.name,
                                slotLabel = nextPendingDose.slot.localizedTitle(),
                                onClick = {
                                    expandedSlotOverrides[nextPendingDose.slot.name] = true
                                    val visibleItems = listState.layoutInfo.totalItemsCount
                                    val targetKey = "slot_${nextPendingDose.slot.name}"
                                    val activeSlots = TimeSlot.entries.filter { !(uiState.slotMedicines[it].isNullOrEmpty()) }
                                    val slotOffset = activeSlots.indexOf(nextPendingDose.slot)
                                    val baseIdx = (if (needsNotificationPerm || needsExactAlarmPerm || needsFullScreenPerm) 1 else 0) +
                                        1 + // banner
                                        1 + // week strip
                                        1 + // hero
                                        1 + // AI card
                                        (if (uiState.userProfile != null) 1 else 0) +
                                        1   // schedule header
                                    val destIdx = (baseIdx + slotOffset.coerceAtLeast(0)).coerceAtMost((visibleItems - 1).coerceAtLeast(0))
                                    coroutineScope.launch {
                                        if (targetKey.isNotBlank()) {
                                            listState.animateScrollToItem(destIdx)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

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
                            val missingNames = listOfNotNull(
                                if (needsNotificationPerm) tr("Notifications", "सूचनाएं") else null,
                                if (needsExactAlarmPerm) tr("Exact Alarms", "सटीक अलार्म") else null,
                                if (needsFullScreenPerm) tr("Full-Screen Alerts", "फुल-स्क्रीन अलर्ट") else null
                            )
                            Text(
                                text = tr(
                                    "Missing: ${missingNames.joinToString(", ")}. Allow them so reminders ring on time.",
                                    "अनुपलब्ध: ${missingNames.joinToString(", ")}। रिमाइंडर समय पर बजने के लिए अनुमति दें।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val permActivity = context as? android.app.Activity
                            val notifPermanentlyDenied = needsNotificationPerm &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                permActivity != null &&
                                !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                                    permActivity,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) &&
                                com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences(context).let {
                                    context.getSharedPreferences("perm_prompt_prefs", android.content.Context.MODE_PRIVATE)
                                        .getBoolean("asked_post_notif", false)
                                }
                            Button(
                                onClick = {
                                    when {
                                        notifPermanentlyDenied -> {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                        needsNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                                            context.getSharedPreferences("perm_prompt_prefs", android.content.Context.MODE_PRIVATE)
                                                .edit()
                                                .putBoolean("asked_post_notif", true)
                                                .apply()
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
                                    text = if (notifPermanentlyDenied) {
                                        tr("Open Settings", "सेटिंग्स खोलें")
                                    } else {
                                        tr("Grant Permission", "अनुमति दें")
                                    },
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

                // 1. Today's Summary Progress Hero Card (or shimmering skeleton while first loading)
                item(key = "hero_summary") {
                    StaggeredReveal(index = 0) {
                        AnimatedVisibility(
                            visible = uiState.isLoading && uiState.medicines.isEmpty(),
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(320))
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Skeleton(height = 196.dp, cornerRadius = 24.dp)
                                Skeleton(height = 84.dp, cornerRadius = 24.dp)
                            }
                        }
                        AnimatedVisibility(
                            visible = !(uiState.isLoading && uiState.medicines.isEmpty()),
                            enter = fadeIn(tween(360))
                        ) {
                            TodaySummaryCard(
                                totalDoses = uiState.totalDosesToday,
                                takenDoses = uiState.takenDosesToday,
                                ecgBoosted = ecgBoostActive,
                                onAddMedicineClick = onAddMedicine
                            )
                        }
                    }
                }

                // 1A. MedMate AI Assistant & Prescription Scanner Card
                item(key = "bento_ai") {
                    StaggeredReveal(index = 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .bouncyPress(pressedScale = 0.985f, onClick = onNavigateToAiAssistant)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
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
                                IconTile(
                                    icon = Icons.Default.AutoAwesome,
                                    size = 46.dp,
                                    cornerRadius = 16.dp
                                )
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
                }

                // 1B. Personalized Wellness & Care Focus Card (from 10-question onboarding)
                uiState.userProfile?.let { profile ->
                    item(key = "bento_care") {
                        StaggeredReveal(index = 2) {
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .bouncyPress(pressedScale = 0.985f, onClick = onNavigateToWellness)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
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
                                    IconTile(
                                        icon = Icons.Default.Favorite,
                                        size = 46.dp,
                                        cornerRadius = 16.dp
                                    )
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
                                val hasPending = medsInSlot.any { !it.isTaken }
                                val isSlotExpanded = expandedSlotOverrides[slot.name] ?: hasPending
                                SlotCard(
                                    slot = slot,
                                    preferredTime24 = defaultSlotTime,
                                    items = medsInSlot,
                                    expanded = isSlotExpanded,
                                    onToggleExpanded = {
                                        expandedSlotOverrides[slot.name] = !isSlotExpanded
                                    },
                                    onOutOfStock = { medName ->
                                        outOfStockMedicineAlertName = medName
                                    },
                                    onMarkAsTaken = { item ->
                                        val active = AlarmStateManager.activeAlarm.value
                                        if (active != null && active.medicineId == item.medicine.id && active.slotName.equals(item.slot.name, ignoreCase = true)) {
                                            AlarmActionHandler.stopAlarmServiceAndClear(context, active.notificationId)
                                        }
                                        homeViewModel.markAsTaken(item, context)
                                        confettiController.burst()
                                        ecgBoostTrigger += 1
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Recent Activity Records Section (SmoothAccordionCard)
                item(key = "recent_activity_log") {
                    StaggeredReveal(index = 3) {
                        SmoothAccordionCard(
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
                                val slide12Px = with(LocalDensity.current) { 12.dp.toPx() }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    uiState.todayRecords.forEachIndexed { idx, record ->
                                        StaggeredItemReveal(
                                            index = idx,
                                            slideFromLeftPx = slide12Px,
                                            slideUpPx = 0f
                                        ) {
                                            RecentActivityItem(record = record)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Feedback Card
                item(key = "home_feedback_card") {
                    StaggeredReveal(index = 4) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .bouncyPress(pressedScale = 0.985f, onClick = onNavigateToFeedback)
                                .padding(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconTile(
                                        icon = Icons.Default.Feedback,
                                        size = 48.dp,
                                        cornerRadius = 16.dp
                                    )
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
    }
    if (LocalConfettiController.current == null) {
        ConfettiBurst(controller = confettiController)
    }
    }
}

/**
 * Today's Summary Hero card (#progCard):
 * 4800ms rotating SweepGradient border (drawWithCache), 950ms Progress Ring + AnimatedCounterText %,
 * FlipNumberText X/Y Taken, and 2600ms live ECG wave with 1500ms post-dose speed boost.
 */
@Composable
fun TodaySummaryCard(
    totalDoses: Int,
    takenDoses: Int,
    ecgBoosted: Boolean = false,
    onAddMedicineClick: () -> Unit
) {
    val palette = MedMateColors.current
    val targetProgress = if (totalDoses > 0) (takenDoses.toFloat() / totalDoses.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = (targetProgress * 100).toInt()
    val ecgWaveColor = if (palette.isDark) Color(0xFF2EE59D) else Color(0xFF0F766E)
    val ecgBaseColor = if (palette.isDark) Color(0x332EE59D) else Color(0x330F766E)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
            .homeConicGlowBorder(cornerRadius = 24.dp, strokeWidth = 1.8.dp, durationMs = 4800)
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                    containerColor = palette.takenBadgeBg,
                    contentColor = palette.takenBadgeText,
                    borderColor = Color.Transparent
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlipNumberText(
                    text = tr("$takenDoses/$totalDoses Taken", "$takenDoses/$totalDoses ली गई"),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 31.sp
                    ),
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (totalDoses > 0) {
                        tr("$takenDoses of $totalDoses doses taken today", "आज $totalDoses में से $takenDoses खुराक ली गईं")
                    } else {
                        tr("No doses scheduled", "कोई खुराक निर्धारित नहीं है")
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = palette.textSecondary
                )
            }

            // 96dp Progress Ring (950ms SmoothDecel sweep + AnimatedCounterText %)
            HomeProgressRing(
                progress = targetProgress,
                percent = percent,
                size = 96.dp,
                strokeWidth = 9.dp
            )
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
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.cardBorder)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("WELLNESS RHYTHM", "स्वास्थ्य लय"),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = palette.textSecondary
            )
            Text(
                text = if (ecgBoosted) {
                    tr("Dose Logged • Synced", "खुराक दर्ज • सिंक")
                } else {
                    tr("Calm & Steady", "शांत और स्थिर")
                },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.accent
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        HomeLiveEcgWave(
            waveColor = ecgWaveColor,
            baselineColor = ecgBaseColor,
            boosted = ecgBoosted,
            height = 56.dp
        )
        }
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
    val reducedMotion = LocalReducedMotion.current
    val animate = com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive.current && !reducedMotion
    val dayShape = remember { RoundedCornerShape(18.dp) }
    val pulseScaleState = if (animate) {
        val inf = rememberInfiniteTransition(label = "dayDotPulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dayDotScale"
        )
    } else {
        null
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        days.forEach { day ->
            val isSelected = day.key == selectedDayKey
            val tileScale by animateFloatAsState(
                targetValue = if (isSelected && !reducedMotion) 1.05f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "dayScale_${day.key}"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = tileScale
                        scaleY = tileScale
                    }
                    .clip(dayShape)
                    .then(
                        if (isSelected) {
                            Modifier.background(palette.primaryButtonBrush, dayShape)
                        } else {
                            Modifier
                                .background(palette.card, dayShape)
                                .border(1.dp, palette.cardBorder, dayShape)
                        }
                    )
                    .clickable { onSelectDay(day) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = day.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isSelected) Color(0xFFD7F5EE) else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val dayNumScale = remember(day.key) { Animatable(1f) }
                LaunchedEffect(isSelected) {
                    if (isSelected && !reducedMotion) {
                        dayNumScale.snapTo(0.70f)
                        dayNumScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                    } else {
                        dayNumScale.snapTo(1f)
                    }
                }
                Text(
                    text = "${day.dayNumber}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (isSelected) Color.White else palette.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.graphicsLayer {
                        scaleX = dayNumScale.value
                        scaleY = dayNumScale.value
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                val dotColor = when {
                    isSelected -> Color.White
                    day.isToday -> palette.accent
                    else -> Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .graphicsLayer {
                            if (isSelected) {
                                val ps = pulseScaleState?.value ?: 1f
                                scaleX = ps
                                scaleY = ps
                            }
                        }
                        .background(dotColor, CircleShape)
                )
            }
        }
    }
}

/**
 * Card for each time slot (Morning, Afternoon, Evening, Night) using SmoothAccordionCard + HomeDoseRow.
 */
@Composable
fun SlotCard(
    slot: TimeSlot,
    preferredTime24: String? = null,
    items: List<ScheduledSlotMedicine>,
    expanded: Boolean = items.any { !it.isTaken },
    onToggleExpanded: (() -> Unit)? = null,
    onOutOfStock: (String) -> Unit = {},
    onMarkAsTaken: (ScheduledSlotMedicine) -> Unit
) {
    val context = LocalContext.current
    var localExpanded by rememberSaveable(slot.name) { mutableStateOf(items.any { !it.isTaken }) }
    val resolvedExpanded = if (onToggleExpanded != null) expanded else localExpanded
    val slotTitleWithTime = if (!preferredTime24.isNullOrBlank()) {
        "${slot.localizedTitle()} (${ReminderScheduler.formatDisplayTime(context, preferredTime24)})"
    } else {
        slot.localizedTitle()
    }

    SmoothAccordionCard(
        title = slotTitleWithTime,
        subtitle = tr("${items.count { it.isTaken }}/${items.size} Taken", "${items.count { it.isTaken }}/${items.size} ली गई"),
        expanded = resolvedExpanded,
        onToggle = {
            if (onToggleExpanded != null) onToggleExpanded() else localExpanded = !localExpanded
        },
        icon = Icons.Default.Alarm
    ) {
        items.forEachIndexed { index, item ->
            StaggeredItemReveal(index = index, slideUpPx = 14f) {
                SlotMedicineRow(
                    item = item,
                    onOutOfStock = { onOutOfStock(item.medicine.name) },
                    onMarkAsTaken = { onMarkAsTaken(item) }
                )
            }
            if (index < items.size - 1) {
                Spacer(modifier = Modifier.height(10.dp))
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
 * Individual medicine row inside a slot with zero-lag animations:
 * - stock == 0: horizontalShake + error haptic + Update Stock dialog
 * - stock > 0: 450ms checkmark stroke draw, 0.91 -> 1.05 -> 1 bounce, 3000ms breathing badge glow
 * - Mark taken button: shimmerSheen + bouncyPress(0.96f) + white EmeraldTapGlowIndication
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlotMedicineRow(
    item: ScheduledSlotMedicine,
    onOutOfStock: () -> Unit = {},
    onMarkAsTaken: () -> Unit
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    val displayTime = ReminderScheduler.formatDisplayTime(context, item.scheduledTime)

    var shakeTrigger by remember { mutableStateOf(0) }
    val rowBounce = remember { Animatable(1f) }
    val checkProgress = remember { Animatable(if (item.isTaken) 1f else 0f) }
    var prevTaken by remember { mutableStateOf(item.isTaken) }

    LaunchedEffect(item.isTaken) {
        if (item.isTaken && !prevTaken && !reducedMotion) {
            checkProgress.snapTo(0f)
            launch {
                checkProgress.animateTo(1f, tween(durationMillis = 450, easing = MedMateMotionSpecs.SmoothDecel))
            }
            rowBounce.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0.91f at 80
                    1.05f at 220
                    1.00f at 420
                }
            )
        } else if (item.isTaken) {
            checkProgress.snapTo(1f)
            rowBounce.snapTo(1f)
        } else {
            checkProgress.snapTo(0f)
            rowBounce.snapTo(1f)
        }
        prevTaken = item.isTaken
    }

    val animateBadgeGlow = item.isTaken && LocalAnimationsActive.current && !reducedMotion
    val badgeGlowAlphaState = if (animateBadgeGlow) {
        val inf = rememberInfiniteTransition(label = "homeTakenGlow")
        inf.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "homeTakenGlowA"
        )
    } else {
        null
    }

    val bgColor = if (item.isTaken) palette.takenBadgeBg else palette.innerCard

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalShake(shakeTrigger)
            .graphicsLayer {
                scaleX = rowBounce.value
                scaleY = rowBounce.value
            },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(
            1.dp,
            if (item.isTaken) Color(0x8010B981) else palette.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                IconTile(
                    icon = medicineIconForForm(item.medicine.form),
                    size = 44.dp,
                    cornerRadius = 14.dp,
                    tint = if (item.isTaken) palette.takenBadgeText else palette.accent,
                    containerColor = if (item.isTaken) palette.takenBadgeBg else palette.accentSoft
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.medicine.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.medicine.dosage} • $displayTime",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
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
                            containerColor = palette.inputBackground,
                            contentColor = if (item.medicine.stockCount <= 0) palette.dangerColor else palette.accent,
                            borderColor = palette.cardBorder
                        )
                    }
                }
            }

            if (item.isTaken) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0x5510B981)),
                    modifier = Modifier.drawWithCache {
                        val cr = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                        onDrawBehind {
                            drawRoundRect(
                                color = Color(0xFF10B981).copy(alpha = badgeGlowAlphaState?.value ?: 0.16f),
                                cornerRadius = cr
                            )
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val checkColor = palette.accent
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
                                    color = checkColor,
                                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.status_taken),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = palette.accent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                val shape = remember { RoundedCornerShape(14.dp) }
                val btnEnabled = !item.isPendingWrite
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(shape)
                        .then(
                            if (btnEnabled) {
                                Modifier
                                    .background(palette.primaryButtonBrush, shape)
                                    .shimmerSheen(enabled = true)
                            } else {
                                Modifier.background(palette.inputBackground, shape)
                            }
                        )
                        .bouncyPress(
                            pressedScale = 0.96f,
                            enabled = btnEnabled,
                            onPrimary = btnEnabled,
                            onClick = {
                                if (item.medicine.stockCount <= 0) {
                                    shakeTrigger += 1
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOutOfStock()
                                } else {
                                    onMarkAsTaken()
                                }
                            }
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.mark_as_taken),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = if (btnEnabled) Color.White else palette.textMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLiveNextDosePill(
    medicineName: String,
    slotLabel: String,
    onClick: () -> Unit
) {
    val palette = MedMateColors.current
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val dotScaleState = if (animate) {
        val inf = rememberInfiniteTransition(label = "nextDoseLiveDot")
        inf.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.48f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "nextDoseDotScale"
        )
    } else {
        null
    }

    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .bouncyPress(pressedScale = 0.95f, onClick = onClick),
        shape = CircleShape,
        color = palette.elevatedCard,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
        shadowElevation = 2.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        val s = dotScaleState?.value ?: 1f
                        scaleX = s
                        scaleY = s
                    }
                    .background(MedMateGlow, CircleShape)
            )
            Text(
                text = tr("Next: $medicineName ($slotLabel)", "अगली: $medicineName ($slotLabel)"),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeHeaderSparkleDots(
    modifier: Modifier = Modifier
) {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    if (!animate) return
    val inf = rememberInfiniteTransition(label = "homeHeaderSparkles")
    val states = List(5) { idx ->
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 3200,
                    delayMillis = idx * 550,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "homeSpark_$idx"
        )
    }

    Canvas(modifier = modifier.fillMaxWidth().height(64.dp)) {
        val xStops = floatArrayOf(0.10f, 0.28f, 0.46f, 0.64f, 0.82f)
        val yStops = floatArrayOf(0.56f, 0.72f, 0.50f, 0.74f, 0.54f)
        val dotRadiusBase = 3.dp.toPx()
        val drift = 40.dp.toPx()
        for (idx in 0 until 5) {
            val f = states[idx].value
            val alpha = if (f < 0.40f) (f / 0.40f) * 0.80f else (1f - (f - 0.40f) / 0.60f) * 0.80f
            val scale = 0.4f + 0.6f * f
            val cy = size.height * yStops[idx] - drift * f
            drawCircle(
                color = MedMateGlow.copy(alpha = alpha.coerceIn(0f, 1f)),
                radius = dotRadiusBase * scale,
                center = Offset(size.width * xStops[idx], cy)
            )
        }
    }
}

private fun Modifier.homeConicGlowBorder(
    cornerRadius: androidx.compose.ui.unit.Dp = 24.dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 1.8.dp,
    durationMs: Int = 4800
): Modifier = composed {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val angleState = if (animate) {
        val inf = rememberInfiniteTransition(label = "homeConicSpin")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "homeConicAngle"
        )
    } else {
        remember { mutableStateOf(40f) }
    }

    this.drawWithCache {
        val radiusPx = cornerRadius.toPx()
        val strokePx = strokeWidth.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)
        val sweepBrush = Brush.sweepGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.68f to Color.Transparent,
                0.80f to MedMateGlow.copy(alpha = 0.90f),
                0.92f to Color.Transparent,
                1.00f to Color.Transparent
            ),
            center = center
        )
        val strokeStyle = Stroke(width = strokePx)
        onDrawWithContent {
            drawContent()
            withTransform({
                rotate(degrees = angleState.value, pivot = center)
            }) {
                drawRoundRect(
                    brush = sweepBrush,
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = strokeStyle
                )
            }
        }
    }
}

@Composable
private fun HomeProgressRing(
    progress: Float,
    percent: Int,
    size: androidx.compose.ui.unit.Dp = 96.dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 9.dp
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = if (reducedMotion) MedMateMotion.REDUCED_FEEDBACK_MS else 950,
            easing = MedMateMotionSpecs.SmoothDecel
        ),
        label = "homeRingProgress"
    )
    val ringColors = remember { listOf(MedMatePrimary, MedMateTeal, MedMateRingEnd) }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val strokePx = strokeWidth.toPx()
                    val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round)
                    val glowStyle = Stroke(width = strokePx + 5.dp.toPx(), cap = StrokeCap.Round)
                    val ringBrush = Brush.linearGradient(colors = ringColors)
                    val glowBrush = Brush.linearGradient(
                        colors = listOf(MedMateTeal.copy(alpha = 0.22f), MedMateGlow.copy(alpha = 0.26f))
                    )
                    onDrawBehind {
                        val inset = strokePx / 2f
                        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
                        val arcOffset = Offset(inset, inset)
                        drawArc(
                            color = palette.ringTrack,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcOffset,
                            size = arcSize,
                            style = strokeStyle
                        )
                        val sweep = 360f * animatedProgress
                        if (sweep > 0.5f) {
                            rotate(degrees = -90f) {
                                drawArc(
                                    brush = glowBrush,
                                    startAngle = 0f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = arcOffset,
                                    size = arcSize,
                                    style = glowStyle
                                )
                                drawArc(
                                    brush = ringBrush,
                                    startAngle = 0f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = arcOffset,
                                    size = arcSize,
                                    style = strokeStyle
                                )
                            }
                        }
                    }
                }
        )
        AnimatedCounterText(
            targetValue = percent,
            suffix = "%",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.21f).sp
            ),
            color = palette.textPrimary
        )
    }
}

@Composable
private fun HomeLiveEcgWave(
    waveColor: Color,
    baselineColor: Color,
    boosted: Boolean,
    height: androidx.compose.ui.unit.Dp = 56.dp
) {
    val animate = LocalAnimationsActive.current && !LocalReducedMotion.current
    val loopProgressState = if (animate) {
        val cycleMs = if (boosted) 1150 else 2600
        val inf = rememberInfiniteTransition(label = "homeEcgCycle")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "homeEcgPhase"
        )
    } else {
        null
    }

    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .drawWithCache {
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val baseY = h * (34f / 56f)

                val ecgPath = Path().apply {
                    moveTo(0f, baseY)
                    lineTo(w * (70f / 300f), baseY)
                    lineTo(w * (84f / 300f), baseY)
                    lineTo(w * (94f / 300f), h * (14f / 56f))
                    lineTo(w * (104f / 300f), h * (50f / 56f))
                    lineTo(w * (114f / 300f), h * (26f / 56f))
                    lineTo(w * (124f / 300f), baseY)
                    lineTo(w * (200f / 300f), baseY)
                    lineTo(w * (212f / 300f), baseY)
                    lineTo(w * (222f / 300f), h * (14f / 56f))
                    lineTo(w * (232f / 300f), h * (50f / 56f))
                    lineTo(w * (242f / 300f), h * (26f / 56f))
                    lineTo(w * (252f / 300f), baseY)
                    lineTo(w, baseY)
                }

                val baseStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val frontStroke = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val glowStroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

                onDrawBehind {
                    drawPath(path = ecgPath, color = baselineColor, style = baseStroke)

                    val p = loopProgressState?.value ?: 0.52f
                    val clipLeft: Float
                    val clipRight: Float
                    when {
                        p < 0.45f -> {
                            clipLeft = 0f
                            clipRight = w * (p / 0.45f).coerceIn(0f, 1f)
                        }
                        p < 0.62f -> {
                            clipLeft = 0f
                            clipRight = w
                        }
                        p < 0.86f -> {
                            clipLeft = w * ((p - 0.62f) / 0.24f).coerceIn(0f, 1f)
                            clipRight = w
                        }
                        else -> {
                            clipLeft = 0f
                            clipRight = 0f
                        }
                    }

                    if (clipRight > clipLeft) {
                        clipRect(left = clipLeft, top = 0f, right = clipRight, bottom = h) {
                            drawPath(path = ecgPath, color = waveColor.copy(alpha = 0.22f), style = glowStroke)
                            drawPath(path = ecgPath, color = waveColor, style = frontStroke)
                        }
                    }
                }
            }
    )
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
                    val formattedTaken = if (record.takenTime.contains(":")) {
                        ReminderScheduler.formatDisplayTime(LocalContext.current, record.takenTime)
                    } else {
                        record.takenTime
                    }
                    Text(
                        text = tr("Taken at $formattedTaken ($slotLabel)", "$formattedTaken पर ली गई ($slotLabel)"),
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
