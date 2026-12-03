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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmActionHandler
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.DoseFeedbackDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldBottomBar
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingAddButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldNavItem
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.ExitConfirmationDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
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
    onAddMedicine: () -> Unit,
    onExitApp: () -> Unit
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(homeViewModel) {
        homeViewModel.eventFlow.collect { event ->
            when (event) {
                is HomeUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        homeViewModel.loadData()
    }

    var showExitDialog by remember { mutableStateOf(false) }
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

    // Keep the top floating notification pill synced with the user's next pending medicine
    LaunchedEffect(uiState.slotMedicines, uiState.totalDosesToday, uiState.takenDosesToday) {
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
                TopNotificationBannerState.updateNextDoseText("Next: ${nextDose.medicine.name} at $displayTime")
            }
        } else if (uiState.totalDosesToday > 0) {
            TopNotificationBannerState.updateNextDoseText("All ${uiState.totalDosesToday} doses completed today")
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

    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MedMateTopAppBar(
                    title = "Hello, ${uiState.userName} 👋",
                    subtitle = "Stay consistent with your medicines",
                    showSettings = true,
                    onSettingsClick = onNavigateToSettings,
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications
                )
            },
            floatingActionButton = {
                EmeraldFloatingAddButton(
                    text = "Add Med",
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
                                    text = "Enable Alarm & Pop-up Permissions",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.refillWarningText
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Allow exact alarms and full-screen alerts so your medicine reminder rings on time with a pop-up.",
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
                                    text = "Grant Permission",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // 1. Today's Summary Progress Hero Card
                item {
                    TodaySummaryCard(
                        totalDoses = uiState.totalDosesToday,
                        takenDoses = uiState.takenDosesToday,
                        onAddMedicineClick = onAddMedicine
                    )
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
                            "Meditation at ${ReminderScheduler.formatDisplayTime(context, it)}"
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
                                            text = "Personalized Care Plan",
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
                                                append("$activeCareCount health tracker(s) active")
                                            }
                                            if (isEmpty()) append("View daily schedule, breathing & logs")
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
                                        text = "Open Care",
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
                            text = "Today's Schedule",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        if (uiState.totalDosesToday > 0) {
                            EmeraldStatusBadge(
                                text = "$remainingDoses remaining",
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
                                title = "No Medicines Added Yet",
                                description = "Add your prescribed medicines to receive daily reminders.",
                                actionButtonText = "Add Your First Medicine",
                                onActionClick = onAddMedicine
                            )
                        }
                    }
                } else {
                    // Time Slots (Morning, Afternoon, Evening, Night)
                    TimeSlot.entries.forEach { slot ->
                        val medsInSlot = uiState.slotMedicines[slot] ?: emptyList()
                        if (medsInSlot.isNotEmpty()) {
                            item {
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
                                        homeViewModel.markAsTaken(item)
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Recent Activity Records Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Recent Activity Log",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary
                    )
                }

                if (uiState.todayRecords.isEmpty()) {
                    item {
                        EmeraldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No doses taken yet today. Tap 'Mark as Taken' once you take your dose.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else {
                    items(uiState.todayRecords) { record ->
                        RecentActivityItem(record = record)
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
    val animatedProgress by animateFloatAsState(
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
                    text = "$percent% Complete",
                    containerColor = palette.accentSoft,
                    contentColor = palette.accent,
                    borderColor = palette.cardBorder
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "$takenDoses/$totalDoses Taken",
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
                    text = if (totalDoses > 0) "$takenDoses of $totalDoses doses taken today" else "No doses scheduled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }

            // 76dp Circular Progress Ring with Dark-Mode Green Glow
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 7.dp.toPx()
                    drawArc(
                        color = palette.ringTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    val sweep = 360f * animatedProgress
                    if (sweep > 0f) {
                        if (palette.ringGlowRadius > 0.dp) {
                            val glowPx = palette.ringGlowRadius.toPx()
                            drawIntoCanvas { canvas ->
                                val glowPaint = Paint().apply {
                                    isAntiAlias = true
                                }
                                glowPaint.asFrameworkPaint().apply {
                                    style = android.graphics.Paint.Style.STROKE
                                    strokeWidth = strokePx
                                    strokeCap = android.graphics.Paint.Cap.ROUND
                                    color = palette.ringBar.toArgb()
                                    maskFilter = BlurMaskFilter(glowPx, BlurMaskFilter.Blur.NORMAL)
                                }
                                canvas.nativeCanvas.drawArc(
                                    0f,
                                    0f,
                                    size.width,
                                    size.height,
                                    -90f,
                                    sweep,
                                    false,
                                    glowPaint.asFrameworkPaint()
                                )
                            }
                        }

                        drawArc(
                            color = palette.ringBar,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }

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
                    text = "All medications completed for today! Well done!",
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
                text = "WELLNESS RHYTHM",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = palette.textMuted
            )
            Text(
                text = "Calm & Steady",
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

/**
 * Continuously flowing live ECG pulse wave matching a real cardiac rhythm monitor.
 */
@Composable
private fun WellnessRhythmEcgWave(
    waveColor: Color,
    trackColor: Color,
    hasGlow: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ecgFlow")
    val scrollPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecgScrollPhase"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.80f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ecgPulseAlpha"
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val baseY = h * 0.54f
            val periodWidth = (w * 0.52f).coerceAtLeast(1f)

            val ecgPath = Path().apply {
                moveTo(0f, baseY)
                var startX = 0f
                val limitX = w + periodWidth * 1.2f
                while (startX < limitX) {
                    lineTo(startX + periodWidth * 0.34f, baseY)
                    lineTo(startX + periodWidth * 0.39f, h * 0.42f)
                    lineTo(startX + periodWidth * 0.44f, h * 0.68f)
                    lineTo(startX + periodWidth * 0.51f, h * 0.14f)
                    lineTo(startX + periodWidth * 0.58f, h * 0.88f)
                    lineTo(startX + periodWidth * 0.64f, h * 0.46f)
                    lineTo(startX + periodWidth * 0.69f, baseY)
                    lineTo(startX + periodWidth, baseY)
                    startX += periodWidth
                }
            }

            val strokePx = 2.dp.toPx()
            val trackPx = 1.5.dp.toPx()
            val glowPx = if (hasGlow) 5.dp.toPx() else 2.dp.toPx()

            onDrawBehind {
                clipRect(left = 0f, top = 0f, right = w, bottom = h) {
                    drawLine(
                        color = trackColor,
                        start = androidx.compose.ui.geometry.Offset(0f, baseY),
                        end = androidx.compose.ui.geometry.Offset(w, baseY),
                        strokeWidth = trackPx,
                        cap = StrokeCap.Round
                    )

                    translate(left = -scrollPhase * periodWidth) {
                        drawIntoCanvas { canvas ->
                            val glowPaint = Paint().apply { isAntiAlias = true }
                            glowPaint.asFrameworkPaint().apply {
                                style = android.graphics.Paint.Style.STROKE
                                strokeWidth = strokePx * 1.45f
                                strokeCap = android.graphics.Paint.Cap.ROUND
                                strokeJoin = android.graphics.Paint.Join.ROUND
                                color = waveColor.copy(alpha = (if (hasGlow) 0.58f else 0.25f) * pulseAlpha).toArgb()
                                maskFilter = BlurMaskFilter(glowPx, BlurMaskFilter.Blur.NORMAL)
                            }
                            canvas.nativeCanvas.drawPath(ecgPath.asAndroidPath(), glowPaint.asFrameworkPaint())
                        }

                        drawPath(
                            path = ecgPath,
                            color = waveColor.copy(alpha = pulseAlpha),
                            style = Stroke(
                                width = strokePx,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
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
    val slotTitleWithTime = if (!preferredTime24.isNullOrBlank()) {
        "${slot.title} (${ReminderScheduler.formatDisplayTime(context, preferredTime24)})"
    } else {
        slot.title
    }
    EmeraldCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
            }

            EmeraldStatusBadge(
                text = "${items.count { it.isTaken }}/${items.size} Taken",
                containerColor = palette.accentSoft,
                contentColor = palette.accent,
                borderColor = palette.cardBorder
            )
        }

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
                DoseStatusChip(status = item.status)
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

    val (bgColor, textColor, label) = when (status) {
        DoseStatus.ON_TIME -> Triple(palette.takenBadgeBg, palette.takenBadgeText, "On Time")
        DoseStatus.SLIGHTLY_LATE -> Triple(palette.refillWarningBg, palette.refillWarningText, "Late")
        DoseStatus.VERY_LATE -> Triple(errorBg, errorText, "Very Late")
        DoseStatus.PENDING -> Triple(palette.accentSoft, palette.accent2, "Pending")
        DoseStatus.MISSED -> Triple(errorBg, errorText, "Missed")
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
                    Text(
                        text = "Taken at ${record.takenTime} (${record.slot})",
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
    HOME, HISTORY, MEDICINES, WELLNESS, PROFILE
}

@Composable
fun MedMateBottomNavigation(
    selectedTab: BottomNavTab,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit
) {
    EmeraldBottomBar(
        items = listOf(
            EmeraldNavItem(
                label = "Home",
                icon = Icons.Default.Home,
                selected = selectedTab == BottomNavTab.HOME,
                onClick = onNavigateToHome
            ),
            EmeraldNavItem(
                label = "History",
                icon = Icons.Default.History,
                selected = selectedTab == BottomNavTab.HISTORY,
                onClick = onNavigateToHistory
            ),
            EmeraldNavItem(
                label = "Meds",
                icon = Icons.Default.Medication,
                selected = selectedTab == BottomNavTab.MEDICINES,
                onClick = onNavigateToMedicines
            ),
            EmeraldNavItem(
                label = "Care",
                icon = Icons.Default.Favorite,
                selected = selectedTab == BottomNavTab.WELLNESS,
                onClick = onNavigateToWellness
            ),
            EmeraldNavItem(
                label = "Profile",
                icon = Icons.Default.Person,
                selected = selectedTab == BottomNavTab.PROFILE,
                onClick = onNavigateToProfile
            )
        )
    )
}
