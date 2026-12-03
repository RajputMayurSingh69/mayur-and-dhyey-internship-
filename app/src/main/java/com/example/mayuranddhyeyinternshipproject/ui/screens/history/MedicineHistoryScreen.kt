package com.example.mayuranddhyeyinternshipproject.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.DoseStatusChip
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun MedicineHistoryScreen(
    historyViewModel: HistoryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by historyViewModel.uiState.collectAsState()
    val palette = MedMateColors.current

    LaunchedEffect(Unit) {
        historyViewModel.loadHistory()
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = "Medicine History",
                    subtitle = "Past doses and intake compliance",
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
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Summary Metric Cards + Filters section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    val totalCount = uiState.filteredRecords.size
                    val onTimeCount = uiState.filteredRecords.count {
                        DoseStatus.fromString(it.status) == DoseStatus.ON_TIME
                    }
                    val onTimeRate = if (totalCount > 0) (onTimeCount * 100) / totalCount else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmeraldCard(
                            modifier = Modifier.weight(1f),
                            elevated = true,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "DOSES LOGGED",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$totalCount",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.accent
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "On time: $onTimeCount",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        EmeraldCard(
                            modifier = Modifier.weight(1f),
                            elevated = true,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "ADHERENCE RATE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = palette.textMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$onTimeRate%",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.selectedDateFilter.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                color = palette.takenBadgeText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Date Range filter chips
                    Text(
                        text = "Timeframe",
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
                                        text = filter.label,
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

                    // Medicine Name filter chips
                    if (uiState.availableMedicines.size > 2) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Medicine",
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
                                            text = medName,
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

                Spacer(modifier = Modifier.height(6.dp))

                // History Records List
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            trackColor = palette.ringTrack
                        )
                    }
                } else if (uiState.filteredRecords.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Default.History,
                        title = "No History Records Found",
                        description = "Take your scheduled medicines on time to build your health log."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.filteredRecords, key = { it.id }) { record ->
                            HistoryCard(record = record)
                        }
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
                    Text(
                        text = "${record.date} • Taken at ${record.takenTime} (${record.slot})",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (record.scheduledTime.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Scheduled: ${record.scheduledTime}",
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
