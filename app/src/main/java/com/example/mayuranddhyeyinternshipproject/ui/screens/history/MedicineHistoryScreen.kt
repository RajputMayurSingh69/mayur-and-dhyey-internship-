package com.example.mayuranddhyeyinternshipproject.ui.screens.history

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.AppDialog
import com.example.mayuranddhyeyinternshipproject.ui.components.BarChart
import com.example.mayuranddhyeyinternshipproject.ui.components.BarChartEntry
import com.example.mayuranddhyeyinternshipproject.ui.components.Chip
import com.example.mayuranddhyeyinternshipproject.ui.components.CountUpText
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldExpandableFeatureCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.ScreenRevealItem
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.DoseStatusChip
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedCounterText
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.shimmerSheen
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTealDark
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class WeeklyAdherenceBar(
    val dateKey: String,
    val label: String,
    val percentage: Int,
    val isToday: Boolean,
    val isFuture: Boolean
)

private data class HistoryInsightsSummary(
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    val weeklyScorePct: Int,
    val weekComparisonLabel: String,
    val weeklyBars: List<WeeklyAdherenceBar>,
    val consistencyTipBody: String
)

private fun computeHistoryInsights(
    allRecords: List<DoseRecord>,
    lang: AppLanguage = AppLanguageManager.currentLanguage
): HistoryInsightsSummary {
    val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("EEE", Locale.forLanguageTag(lang.code))
    val todayCal = Calendar.getInstance()
    val todayKey = dateFmt.format(todayCal.time)

    val byDate = allRecords.groupBy { it.date }
    val distinctExpectedPerDay = allRecords
        .map { "${it.medicineId}_${it.slot}" }
        .distinct()
        .size
        .coerceAtLeast(1)

    // Current week Monday..Sunday
    val weekCal = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    }
    val weeklyBars = List(7) {
        val key = dateFmt.format(weekCal.time)
        val label = dayFmt.format(weekCal.time)
        val isToday = key == todayKey
        val isFuture = key > todayKey
        val count = byDate[key]?.size ?: 0
        val pct = if (isFuture) 0 else ((count * 100) / distinctExpectedPerDay).coerceIn(0, 100)
        weekCal.add(Calendar.DAY_OF_MONTH, 1)
        WeeklyAdherenceBar(
            dateKey = key,
            label = label,
            percentage = pct,
            isToday = isToday,
            isFuture = isFuture
        )
    }

    val elapsedBars = weeklyBars.filter { !it.isFuture }
    val weeklyScorePct = if (elapsedBars.isNotEmpty()) {
        (elapsedBars.sumOf { it.percentage }.toFloat() / elapsedBars.size).toInt()
    } else {
        0
    }

    // Last week comparison
    val prevCal = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        add(Calendar.DAY_OF_MONTH, -7)
    }
    var prevTotalPct = 0
    var prevHasRecords = false
    repeat(7) {
        val key = dateFmt.format(prevCal.time)
        val c = byDate[key]?.size ?: 0
        if (c > 0) prevHasRecords = true
        prevTotalPct += ((c * 100) / distinctExpectedPerDay).coerceIn(0, 100)
        prevCal.add(Calendar.DAY_OF_MONTH, 1)
    }
    val prevScorePct = prevTotalPct / 7
    val delta = weeklyScorePct - prevScorePct
    val weekComparisonLabel = when {
        prevHasRecords && delta > 0 -> AppLanguageManager.tr("+$delta% vs last week", "पिछले सप्ताह से +$delta%")
        prevHasRecords && delta < 0 -> AppLanguageManager.tr("$delta% vs last week", "पिछले सप्ताह से $delta%")
        prevHasRecords -> AppLanguageManager.tr("Same as last week", "पिछले सप्ताह जैसा ही")
        else -> {
            val weekCount = elapsedBars.sumOf { bar -> byDate[bar.dateKey]?.size ?: 0 }
            if (weekCount > 0) {
                AppLanguageManager.tr("$weekCount doses logged this week", "इस सप्ताह $weekCount खुराक दर्ज की गईं")
            } else {
                AppLanguageManager.tr("This week's adherence", "इस सप्ताह का पालन")
            }
        }
    }

    // Streak calculations across active dates
    val activeDates = byDate.keys.filter { it.isNotBlank() }.toSet()
    var currentStreak = 0
    val streakCheck = Calendar.getInstance()
    if (!activeDates.contains(dateFmt.format(streakCheck.time))) {
        streakCheck.add(Calendar.DAY_OF_MONTH, -1)
    }
    while (activeDates.contains(dateFmt.format(streakCheck.time))) {
        currentStreak++
        streakCheck.add(Calendar.DAY_OF_MONTH, -1)
    }

    var bestStreak = currentStreak
    val sortedDates = activeDates.sorted()
    var run = 0
    var prevParsed: Long? = null
    for (d in sortedDates) {
        val parsed = try {
            dateFmt.parse(d)?.time
        } catch (_: Exception) {
            null
        } ?: continue
        if (prevParsed != null) {
            val diffDays = kotlin.math.round((parsed - prevParsed) / 86_400_000.0).toInt()
            run = if (diffDays == 1) run + 1 else 1
        } else {
            run = 1
        }
        if (run > bestStreak) bestStreak = run
        prevParsed = parsed
    }

    val morningRecords = allRecords.filter { it.slot.equals(TimeSlot.MORNING.name, ignoreCase = true) }
    val morningOnTimePct = if (morningRecords.isNotEmpty()) {
        (morningRecords.count { DoseStatus.fromString(it.status) == DoseStatus.ON_TIME } * 100) / morningRecords.size
    } else {
        null
    }
    val tipBody = if (morningOnTimePct != null) {
        AppLanguageManager.tr(
            "You take morning doses $morningOnTimePct% on time. Keeping a gentle chime helps keep evening & night doses just as steady.",
            "आप सुबह की खुराक $morningOnTimePct% समय पर लेते हैं। हल्का अलार्म शाम और रात की खुराक भी नियमित रखने में मदद करता है।"
        )
    } else {
        AppLanguageManager.tr(
            "You build steady adherence by logging doses on time. Keeping gentle reminders active helps stay consistent day and night.",
            "समय पर खुराक दर्ज करके आप नियमितता बनाते हैं। रिमाइंडर चालू रखने से दिन-रात समय का पालन आसान रहता है।"
        )
    }

    return HistoryInsightsSummary(
        currentStreakDays = currentStreak,
        bestStreakDays = bestStreak,
        weeklyScorePct = weeklyScorePct,
        weekComparisonLabel = weekComparisonLabel,
        weeklyBars = weeklyBars,
        consistencyTipBody = tipBody
    )
}

@Composable
fun MedicineHistoryScreen(
    historyViewModel: HistoryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToMediInfo: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by historyViewModel.uiState.collectAsState()
    val palette = MedMateColors.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val confettiController = LocalConfettiController.current

    val currentLang = LocalAppLanguage.current
    val insights = remember(uiState.allRecords, currentLang) { computeHistoryInsights(uiState.allRecords, currentLang) }
    var selectedChartBarKey by rememberSaveable { mutableStateOf<String?>(null) }
    var showConsentDialog by rememberSaveable { mutableStateOf(false) }
    var showRangeDialog by rememberSaveable { mutableStateOf(false) }
    var selectedRangeDays by rememberSaveable { mutableStateOf(7) }
    var expandedToolKey by rememberSaveable { mutableStateOf<String?>(null) }

    fun toggleTool(key: String) {
        expandedToolKey = if (expandedToolKey == key) null else key
    }

    LaunchedEffect(Unit) {
        historyViewModel.loadHistory()
    }

    LaunchedEffect(historyViewModel) {
        historyViewModel.eventFlow.collect { event ->
            when (event) {
                is HistoryUiEvent.ReportSaved -> {
                    confettiController?.burst()
                    val result = snackbarHostState.showSnackbar(
                        message = AppLanguageManager.tr("Report saved successfully", "रिपोर्ट सफलतापूर्वक सहेजी गई"),
                        actionLabel = AppLanguageManager.tr("Open", "खोलें"),
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        val opened = DoctorPdfReportGenerator.openPdfUri(context, event.report.openUri)
                        if (!opened) {
                            snackbarHostState.showSnackbar(
                                AppLanguageManager.tr("No app found to open PDF files.", "PDF फ़ाइल खोलने के लिए कोई ऐप नहीं मिला।")
                            )
                        }
                    }
                }
                is HistoryUiEvent.ReportError -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    EmeraldScreenBackground {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MedMateTopAppBar(
                    title = tr("Medicine History", "दवा इतिहास"),
                    subtitle = tr("Past doses and intake compliance", "पिछली खुराकें और समयपालन रिकॉर्ड"),
                    canNavigateBack = false,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true,
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications
                )
            },
            bottomBar = {
                MedMateBottomNavigation(
                    selectedTab = BottomNavTab.HISTORY,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = {},
                    onNavigateToMedicines = onNavigateToMedicines,
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToMediInfo = onNavigateToMediInfo,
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Insights: Current Streak & Weekly Score 2-Column Cards
                item(key = "history_stats") {
                    StaggeredReveal(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .padding(16.dp)
                        ) {
                            Column {
                            Text(
                                text = tr("CURRENT STREAK", "वर्तमान स्ट्रीक"),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                AnimatedCounterText(
                                    targetValue = insights.currentStreakDays,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = palette.accent
                                )
                                Text(
                                    text = tr("Days", "दिन"),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr("Best: ${insights.bestStreakDays} days", "सर्वश्रेष्ठ: ${insights.bestStreakDays} दिन"),
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .padding(16.dp)
                        ) {
                            Column {
                            Text(
                                text = tr("WEEKLY SCORE", "साप्ताहिक स्कोर"),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            AnimatedCounterText(
                                targetValue = insights.weeklyScorePct,
                                suffix = "%",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = insights.weekComparisonLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            }
                        }
                    }
                    }
                }

                // 2. Insights: 7-Day Adherence Chart & Consistency Tip (SmoothAccordionCard)
                item(key = "history_chart") {
                    StaggeredReveal(index = 1) {
                    val selectedBar = insights.weeklyBars.firstOrNull { it.dateKey == selectedChartBarKey }
                    val chartSummary = if (selectedBar != null) {
                        tr(
                            "${selectedBar.label}: ${selectedBar.percentage}% • Score: ${insights.weeklyScorePct}%",
                            "${selectedBar.label}: ${selectedBar.percentage}% • स्कोर: ${insights.weeklyScorePct}%"
                        )
                    } else {
                        tr(
                            "Weekly score: ${insights.weeklyScorePct}% • ${insights.weekComparisonLabel}",
                            "साप्ताहिक स्कोर: ${insights.weeklyScorePct}% • ${insights.weekComparisonLabel}"
                        )
                    }

                    SmoothAccordionCard(
                        icon = Icons.Default.BarChart,
                        title = tr("7-Day Adherence & Insights", "7-दिन का पालन और जानकारी"),
                        subtitle = chartSummary,
                        expanded = expandedToolKey == "chart",
                        onToggle = { toggleTool("chart") }
                    ) {
                        val chartEntries = remember(insights.weeklyBars, selectedBar) {
                            insights.weeklyBars.map { bar ->
                                val isHighlighted = if (selectedBar != null) {
                                    bar.dateKey == selectedBar.dateKey
                                } else {
                                    bar.isToday
                                }
                                BarChartEntry(
                                    key = bar.dateKey,
                                    label = bar.label,
                                    percentage = bar.percentage,
                                    isHighlighted = isHighlighted,
                                    isToday = bar.isToday
                                )
                            }
                        }
                        HistoryAdherenceBarChart(
                            entries = chartEntries,
                            onSelectEntry = { picked ->
                                selectedChartBarKey = picked.key
                                MedMateToastController.show(
                                    AppLanguageManager.tr(
                                        "${picked.label}: ${picked.percentage}% adherence",
                                        "${picked.label}: ${picked.percentage}% पालन"
                                    )
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            EmeraldIconBox(
                                size = 36.dp,
                                cornerRadius = 11.dp,
                                containerColor = palette.accentSoft,
                                borderColor = palette.cardBorder
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("Evening Consistency", "शाम की नियमितता"),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = insights.consistencyTipBody,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                    }
                }

                // 3. Doctor-ready PDF Adherence Report export & share (SmoothAccordionCard)
                item(key = "history_pdf") {
                    StaggeredReveal(index = 2) {
                    val savedReport = uiState.lastGeneratedReport
                    LaunchedEffect(savedReport?.fileName, uiState.isGeneratingReport) {
                        if (savedReport != null || uiState.isGeneratingReport) {
                            expandedToolKey = "pdf"
                        }
                    }
                    SmoothAccordionCard(
                        icon = Icons.Default.PictureAsPdf,
                        title = tr("Doctor report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                        subtitle = savedReport?.let { tr("Saved: ${it.fileName}", "सहेजी गई: ${it.fileName}") }
                            ?: tr("Export 7 or 30 day adherence summary", "7 या 30 दिनों का दवा पालन सारांश एक्सपोर्ट करें"),
                        expanded = expandedToolKey == "pdf",
                        onToggle = { toggleTool("pdf") }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val pdfBtnEnabled = !uiState.isGeneratingReport
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (pdfBtnEnabled) {
                                            Modifier
                                                .background(palette.primaryButtonBrush, RoundedCornerShape(16.dp))
                                                .shimmerSheen(enabled = true)
                                        } else {
                                            Modifier.background(palette.inputBackground, RoundedCornerShape(16.dp))
                                        }
                                    )
                                    .bouncyPress(
                                        pressedScale = 0.96f,
                                        enabled = pdfBtnEnabled,
                                        onPrimary = pdfBtnEnabled,
                                        onClick = { showConsentDialog = true }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (uiState.isGeneratingReport) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = tr("Generating PDF...", "PDF बन रही है..."),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = tr("Doctor report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            if (savedReport != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val opened = DoctorPdfReportGenerator.openPdfUri(context, savedReport.openUri)
                                            if (!opened) {
                                                MedMateToastController.show(
                                                    AppLanguageManager.tr(
                                                        "No PDF viewer app found on this device.",
                                                        "इस डिवाइस पर कोई PDF व्यूअर ऐप नहीं मिला।"
                                                    )
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.cardBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = palette.textPrimary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = tr("Open PDF", "PDF खोलें"),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            DoctorPdfReportGenerator.sharePdfUri(context, savedReport.shareUri)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = palette.accent
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tr("Share", "साझा करें"),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // 4. Filters section (SmoothAccordionCard + popping chips)
                item(key = "history_filter") {
                    StaggeredReveal(index = 3) {
                    val selectedMedLabel = if (uiState.selectedMedicineFilter == "All") {
                        tr("All", "सभी")
                    } else {
                        uiState.selectedMedicineFilter
                    }
                    SmoothAccordionCard(
                        icon = Icons.Default.FilterList,
                        title = tr("Filter History", "इतिहास फ़िल्टर करें"),
                        subtitle = "${uiState.selectedDateFilter.localizedLabel()} • $selectedMedLabel",
                        expanded = expandedToolKey == "filter",
                        onToggle = { toggleTool("filter") }
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = tr("Timeframe", "समय अवधि"),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HistoryDateFilter.entries.forEach { filter ->
                                    val selected = uiState.selectedDateFilter == filter
                                    HistoryPopChip(
                                        text = filter.localizedLabel(),
                                        selected = selected,
                                        onClick = { historyViewModel.setDateFilter(filter) }
                                    )
                                }
                            }

                            if (uiState.availableMedicines.size > 2) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = tr("Medicine", "दवा"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.availableMedicines.forEach { medName ->
                                        val selected = uiState.selectedMedicineFilter == medName
                                        HistoryPopChip(
                                            text = if (medName == "All") tr("All", "सभी") else medName,
                                            selected = selected,
                                            onClick = { historyViewModel.setMedicineFilter(medName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }
                }

                // 5. History Records List
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = palette.accent,
                                trackColor = palette.ringTrack
                            )
                        }
                    }
                } else if (uiState.filteredRecords.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.History,
                            title = tr("No History Records Found", "कोई इतिहास रिकॉर्ड नहीं मिला"),
                            description = tr(
                                "Take your scheduled medicines on time to build your health log.",
                                "अपना स्वास्थ्य लॉग बनाने के लिए निर्धारित समय पर दवाइयां लें।"
                            )
                        )
                    }
                } else {
                    items(uiState.filteredRecords, key = { it.id }, contentType = { "history_record" }) { record ->
                        Box(modifier = Modifier.animateItem(
                            fadeInSpec = tween(260, easing = MedMateMotionSpecs.SmoothDecel),
                            fadeOutSpec = tween(180)
                        )) {
                            HistoryCard(record = record)
                        }
                    }
                }
            }
        }

        if (showConsentDialog) {
            AnimatedMedMateDialog(onDismissRequest = { showConsentDialog = false }) {
                Text(
                    text = tr("Doctor Report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = tr(
                        "This report contains sensitive health information. Only share it with your doctor or trusted contacts.",
                        "इस रिपोर्ट में संवेदनशील स्वास्थ्य जानकारी शामिल है। इसे केवल अपने डॉक्टर या विश्वसनीय लोगों के साथ साझा करें।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = { showConsentDialog = false }) {
                        Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                    }
                    TextButton(
                        onClick = {
                            showConsentDialog = false
                            selectedRangeDays = 7
                            showRangeDialog = true
                        }
                    ) {
                        Text(tr("Continue", "आगे बढ़ें"), color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showRangeDialog) {
            AnimatedMedMateDialog(onDismissRequest = { showRangeDialog = false }) {
                Text(
                    text = tr("Select Report Range", "रिपोर्ट अवधि चुनें"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        7 to tr("Last 7 days", "पिछले 7 दिन"),
                        30 to tr("Last 30 days", "पिछले 30 दिन")
                    ).forEach { (days, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedRangeDays = days }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedRangeDays == days,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = palette.accent,
                                    unselectedColor = palette.textMuted
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = { showRangeDialog = false }) {
                        Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                    }
                    TextButton(
                        onClick = {
                            showRangeDialog = false
                            historyViewModel.generateDoctorReportPdf(context, selectedRangeDays)
                        }
                    ) {
                        Text(tr("Generate PDF", "PDF बनाएं"), color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(record: DoseRecord) {
    val palette = MedMateColors.current
    val status = DoseStatus.fromString(record.status)
    val errorTint = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
    val errorBg = StatusError.copy(alpha = if (palette.isDark) 0.22f else 0.12f)

    val (icon, iconTint, iconBg) = when (status) {
        DoseStatus.ON_TIME -> Triple(Icons.Default.CheckCircle, palette.takenBadgeText, palette.takenBadgeBg)
        DoseStatus.SLIGHTLY_LATE -> Triple(Icons.Default.Info, palette.refillWarningText, palette.refillWarningBg)
        DoseStatus.VERY_LATE, DoseStatus.MISSED -> Triple(Icons.Default.Warning, errorTint, errorBg)
        else -> Triple(Icons.Default.CheckCircle, palette.accent, palette.accentSoft)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmeraldIconBox(
                    size = 44.dp,
                    cornerRadius = 14.dp,
                    containerColor = iconBg,
                    borderColor = palette.cardBorder
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = record.medicineName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val slotLabel = TimeSlot.entries.firstOrNull {
                        it.name.equals(record.slot, ignoreCase = true) ||
                            it.title.equals(record.slot, ignoreCase = true)
                    }?.localizedTitle() ?: record.slot
                    val ctx = LocalContext.current
                    val takenDisplay = if (record.takenTime.contains(":")) {
                        ReminderScheduler.formatDisplayTime(ctx, record.takenTime)
                    } else {
                        record.takenTime
                    }
                    Text(
                        text = tr(
                            "${record.date} • Taken at $takenDisplay ($slotLabel)",
                            "${record.date} • $takenDisplay पर ली गई ($slotLabel)"
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record.scheduledTime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        val schedDisplay = if (record.scheduledTime.contains(":")) {
                            ReminderScheduler.formatDisplayTime(ctx, record.scheduledTime)
                        } else {
                            record.scheduledTime
                        }
                        Text(
                            text = tr("Scheduled: $schedDisplay", "निर्धारित समय: $schedDisplay"),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            DoseStatusChip(status = status)
        }
    }
}

@Composable
private fun HistoryAdherenceBarChart(
    entries: List<BarChartEntry>,
    onSelectEntry: (BarChartEntry) -> Unit
) {
    val palette = MedMateColors.current
    val reducedMotion = LocalReducedMotion.current
    val overshoot = remember { CubicBezierEasing(0.28f, 1.32f, 0.56f, 1f) }
    val defaultBrush = remember { Brush.verticalGradient(listOf(MedMateTeal, MedMatePrimary)) }
    val todayBrush = remember { Brush.verticalGradient(listOf(MedMatePrimary, MedMateTealDark)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        entries.forEachIndexed { index, entry ->
            val targetRatio = (entry.percentage / 100f).coerceIn(0f, 1f).coerceAtLeast(0.08f)
            val heightAnim = remember(entry.key) { Animatable(if (reducedMotion) targetRatio else 0f) }

            LaunchedEffect(entry.key, targetRatio, reducedMotion) {
                if (reducedMotion) {
                    heightAnim.snapTo(targetRatio)
                } else {
                    delay((index * 75).toLong())
                    heightAnim.animateTo(
                        targetRatio,
                        tween(durationMillis = 850, easing = overshoot)
                    )
                }
            }

            val hasAnyHighlight = entries.any { it.isHighlighted }
            val barDesc = "${entry.label}: ${entry.percentage}%"
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics { contentDescription = barDesc }
                    .clip(RoundedCornerShape(10.dp))
                    .bouncyPress(pressedScale = 0.94f, onClick = { onSelectEntry(entry) }),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "${entry.percentage}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = if (entry.isHighlighted) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = if (entry.isHighlighted) palette.accent else palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .weight(1f)
                        .clip(CircleShape)
                        .background(palette.inputBackground),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val active = if (hasAnyHighlight) entry.isHighlighted else entry.isToday
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(heightAnim.value.coerceIn(0.06f, 1f))
                            .clip(CircleShape)
                            .background(if (active) todayBrush else defaultBrush)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = if (entry.isHighlighted || (!hasAnyHighlight && entry.isToday)) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (entry.isHighlighted || (!hasAnyHighlight && entry.isToday)) palette.accent else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HistoryPopChip(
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
