package com.example.mayuranddhyeyinternshipproject.ui.screens.history

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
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
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldExpandableFeatureCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.bioluminescentGlow
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.DoseStatusChip
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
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
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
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
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmeraldCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Text(
                                text = tr("CURRENT STREAK", "वर्तमान स्ट्रीक"),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${insights.currentStreakDays}",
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

                        EmeraldCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Text(
                                text = tr("WEEKLY SCORE", "साप्ताहिक स्कोर"),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${insights.weeklyScorePct}%",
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

                // 2. Insights: 7-Day Adherence Chart & Consistency Tip (1-tap expandable box)
                item {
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

                    EmeraldExpandableFeatureCard(
                        icon = Icons.Default.BarChart,
                        title = tr("7-Day Adherence & Insights", "7-दिन का पालन और जानकारी"),
                        subtitle = chartSummary,
                        expanded = expandedToolKey == "chart",
                        onToggle = { toggleTool("chart") }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(142.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            insights.weeklyBars.forEach { bar ->
                                val isHighlighted = if (selectedBar != null) {
                                    bar.dateKey == selectedBar.dateKey
                                } else {
                                    bar.isToday
                                }
                                val targetRatio = (bar.percentage / 100f).coerceAtLeast(0.12f)
                                val animatedRatio by animateFloatAsState(
                                    targetValue = targetRatio,
                                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                                    label = "bar_${bar.dateKey}"
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { selectedChartBarKey = bar.dateKey },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height(112.dp)
                                            .clip(CircleShape)
                                            .background(palette.ringTrack)
                                            .padding(2.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(animatedRatio)
                                                .then(
                                                    if (isHighlighted) {
                                                        Modifier.bioluminescentGlow(
                                                            glowColor = palette.buttonGlow,
                                                            cornerRadius = 13.dp,
                                                            blurRadius = 10.dp
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .clip(CircleShape)
                                                .background(
                                                    if (isHighlighted) {
                                                        palette.accent
                                                    } else {
                                                        palette.accent2.copy(alpha = 0.72f)
                                                    }
                                                )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = bar.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isHighlighted) palette.accent else palette.textSecondary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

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

                // 3. Doctor-ready PDF Adherence Report export & share (1-tap expandable box)
                item {
                    val savedReport = uiState.lastGeneratedReport
                    EmeraldExpandableFeatureCard(
                        icon = Icons.Default.PictureAsPdf,
                        title = tr("Doctor report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                        subtitle = savedReport?.let { tr("Saved: ${it.fileName}", "सहेजी गई: ${it.fileName}") }
                            ?: tr("Export 7 or 30 day adherence summary", "7 या 30 दिनों का दवा पालन सारांश एक्सपोर्ट करें"),
                        expanded = expandedToolKey == "pdf" || savedReport != null || uiState.isGeneratingReport,
                        onToggle = { toggleTool("pdf") }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showConsentDialog = true },
                                enabled = !uiState.isGeneratingReport,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.primaryButtonText,
                                    disabledContainerColor = palette.accent.copy(alpha = 0.5f),
                                    disabledContentColor = palette.primaryButtonText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isGeneratingReport) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = palette.primaryButtonText
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = tr("Generating PDF...", "PDF बन रही है..."),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tr("Doctor report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            if (savedReport != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            DoctorPdfReportGenerator.openPdfUri(context, savedReport.openUri)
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

                // 4. Filters section (1-tap expandable box)
                item {
                    val selectedMedLabel = if (uiState.selectedMedicineFilter == "All") {
                        tr("All", "सभी")
                    } else {
                        uiState.selectedMedicineFilter
                    }
                    EmeraldExpandableFeatureCard(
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
                                    FilterChip(
                                        selected = selected,
                                        onClick = { historyViewModel.setDateFilter(filter) },
                                        shape = CircleShape,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) palette.accent else palette.cardBorder
                                        ),
                                        label = {
                                            Text(
                                                text = filter.localizedLabel(),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = palette.card,
                                            labelColor = palette.textSecondary,
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.primaryButtonText
                                        )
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
                                        FilterChip(
                                            selected = selected,
                                            onClick = { historyViewModel.setMedicineFilter(medName) },
                                            shape = CircleShape,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) palette.accent else palette.cardBorder
                                            ),
                                            label = {
                                                Text(
                                                    text = if (medName == "All") tr("All", "सभी") else medName,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontSize = 13.sp,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = palette.card,
                                                labelColor = palette.textSecondary,
                                                selectedContainerColor = palette.accent,
                                                selectedLabelColor = palette.primaryButtonText
                                            )
                                        )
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
                    items(uiState.filteredRecords, key = { it.id }) { record ->
                        HistoryCard(record = record)
                    }
                }
            }
        }

        if (showConsentDialog) {
            AlertDialog(
                onDismissRequest = { showConsentDialog = false },
                containerColor = palette.elevatedCard,
                titleContentColor = palette.textPrimary,
                textContentColor = palette.textSecondary,
                title = {
                    Text(
                        text = tr("Doctor Report (PDF)", "डॉक्टर रिपोर्ट (PDF)"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Text(
                        text = tr(
                            "This report contains sensitive health information. Only share it with your doctor or trusted contacts.",
                            "इस रिपोर्ट में संवेदनशील स्वास्थ्य जानकारी शामिल है। इसे केवल अपने डॉक्टर या विश्वसनीय लोगों के साथ साझा करें।"
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showConsentDialog = false
                            selectedRangeDays = 7
                            showRangeDialog = true
                        }
                    ) {
                        Text(tr("Continue", "आगे बढ़ें"), color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConsentDialog = false }) {
                        Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                    }
                }
            )
        }

        if (showRangeDialog) {
            AlertDialog(
                onDismissRequest = { showRangeDialog = false },
                containerColor = palette.elevatedCard,
                titleContentColor = palette.textPrimary,
                textContentColor = palette.textPrimary,
                title = {
                    Text(
                        text = tr("Select Report Range", "रिपोर्ट अवधि चुनें"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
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
                                    onClick = { selectedRangeDays = days },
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
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showRangeDialog = false
                            historyViewModel.generateDoctorReportPdf(context, selectedRangeDays)
                        }
                    ) {
                        Text(tr("Generate PDF", "PDF बनाएं"), color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRangeDialog = false }) {
                        Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                    }
                }
            )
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

    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp)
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
                    Text(
                        text = tr(
                            "${record.date} • Taken at ${record.takenTime} ($slotLabel)",
                            "${record.date} • ${record.takenTime} पर ली गई ($slotLabel)"
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record.scheduledTime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tr("Scheduled: ${record.scheduledTime}", "निर्धारित समय: ${record.scheduledTime}"),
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
