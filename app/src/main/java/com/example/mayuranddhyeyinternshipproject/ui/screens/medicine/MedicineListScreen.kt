package com.example.mayuranddhyeyinternshipproject.ui.screens.medicine

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingAddButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MedicineListScreen(
    medicineViewModel: MedicineViewModel,
    onNavigateBack: () -> Unit,
    onAddMedicine: () -> Unit,
    onEditMedicine: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToMediInfo: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by medicineViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    var medicineToDelete by remember { mutableStateOf<Medicine?>(null) }
    val deletingIds = remember { mutableStateListOf<String>() }
    val pendingDeleteJobs = remember { mutableStateMapOf<String, Job>() }
    val coroutineScope = rememberCoroutineScope()

    if (medicineToDelete != null) {
        val pendingMed = medicineToDelete
        AnimatedMedMateDialog(onDismissRequest = { medicineToDelete = null }) {
            Text(
                text = tr("Delete Medicine", "दवा हटाएं"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "Are you sure you want to delete ${pendingMed?.name}? All scheduled alarms will be cancelled.",
                    "क्या आप वाकई ${pendingMed?.name} को हटाना चाहते हैं? इसके सभी निर्धारित अलार्म रद्द कर दिए जाएंगे।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                OutlinedButton(
                    onClick = { medicineToDelete = null },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
                Button(
                    onClick = {
                        val id = pendingMed?.id
                        val medName = pendingMed?.name.orEmpty()
                        medicineToDelete = null
                        if (id != null && !deletingIds.contains(id)) {
                            deletingIds.add(id)
                            medicineViewModel.scheduleDeleteWithUndo(context, id, 4200L)
                            MedMateToastController.show(
                                msg = AppLanguageManager.tr("$medName deleted", "$medName हटाई गई"),
                                actionLabel = AppLanguageManager.tr("Undo", "वापस लें"),
                                onAction = {
                                    medicineViewModel.cancelScheduledDelete(id)
                                    deletingIds.remove(id)
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(tr("Delete", "हटाएं"), color = Color.White)
                }
            }
        }
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Your Medicines", "आपकी दवाइयां"),
                    subtitle = tr("Manage dosage, forms & reminder slots", "खुराक, प्रकार और रिमाइंडर स्लॉट प्रबंधित करें"),
                    canNavigateBack = false,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true,
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications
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
                    selectedTab = BottomNavTab.MEDICINES,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = {},
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToMediInfo = onNavigateToMediInfo,
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            if (uiState.isLoading && uiState.medicines.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    com.example.mayuranddhyeyinternshipproject.ui.components.Skeleton(height = 68.dp, cornerRadius = 24.dp)
                    com.example.mayuranddhyeyinternshipproject.ui.components.Skeleton(height = 124.dp, cornerRadius = 22.dp)
                    com.example.mayuranddhyeyinternshipproject.ui.components.Skeleton(height = 124.dp, cornerRadius = 22.dp)
                }
            } else if (uiState.medicines.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.Medication,
                    title = tr("No Medicines Added", "कोई दवा नहीं जोड़ी गई"),
                    description = tr(
                        "Tap the + button below to add your first medicine with dosage and reminder times.",
                        "खुराक और रिमाइंडर समय के साथ अपनी पहली दवा जोड़ने के लिए नीचे + बटन दबाएं।"
                    ),
                    actionButtonText = tr("Add Medicine", "दवा जोड़ें"),
                    onActionClick = onAddMedicine,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else {
                val deleteSlidePx = with(LocalDensity.current) { 64.dp.roundToPx() }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "meds_header") {
                        StaggeredReveal(index = 0) {
                            val visibleMeds = uiState.medicines.filterNot { deletingIds.contains(it.id) }
                            val totalDailySlots = visibleMeds.sumOf { med ->
                                med.reminderTimes.count { it.value.isNotBlank() }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tr("Active Prescriptions (${visibleMeds.size})", "सक्रिय दवाइयां (${visibleMeds.size})"),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.textPrimary,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    EmeraldStatusBadge(
                                        text = tr("$totalDailySlots daily slots", "$totalDailySlots दैनिक स्लॉट"),
                                        containerColor = palette.accentSoft,
                                        contentColor = palette.accent,
                                        borderColor = palette.cardBorder
                                    )
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = uiState.medicines,
                        key = { _, med -> med.id },
                        contentType = { _, _ -> "medicine_card" }
                    ) { index, medicine ->
                        val isDeleting = deletingIds.contains(medicine.id)
                        AnimatedVisibility(
                            visible = !isDeleting,
                            exit = slideOutHorizontally(tween(380, easing = MedMateMotionSpecs.SmoothDecel)) { deleteSlidePx } +
                                fadeOut(tween(340)) +
                                shrinkVertically(tween(380, easing = MedMateMotionSpecs.SmoothDecel)),
                            modifier = Modifier.animateItem()
                        ) {
                            StaggeredReveal(index = (index + 1).coerceAtMost(10)) {
                                MedicineCard(
                                    medicine = medicine,
                                    onEdit = { onEditMedicine(medicine.id) },
                                    onDelete = { medicineToDelete = medicine }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun iconForMedicineForm(form: String): ImageVector {
    return when (form.uppercase()) {
        MedicineForm.SYRUP.name -> Icons.Default.LocalDrink
        MedicineForm.INJECTION.name -> Icons.Default.Vaccines
        MedicineForm.OINTMENT.name -> Icons.Default.MedicalServices
        else -> Icons.Default.Medication
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MedicineCard(
    medicine: Medicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = MedMateColors.current
    val deleteTint = if (palette.isDark) Color(0xFFFCA5A5) else StatusError

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
            .bouncyPress(pressedScale = 0.985f, onClick = onEdit)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconTile(
                    icon = iconForMedicineForm(medicine.form),
                    size = 46.dp,
                    cornerRadius = 16.dp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = medicine.name,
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
                        text = "${medicine.dosage} • ${MedicineForm.fromString(medicine.form).localizedDisplayName()}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val stockIsZero = medicine.stockCount <= 0
                    val stockIsLow = medicine.stockCount <= medicine.refillAt
                    val stockColor = when {
                        stockIsZero -> palette.dangerColor
                        stockIsLow -> palette.refillWarningText
                        else -> palette.accent
                    }
                    val stockBg = when {
                        stockIsZero -> palette.dangerBg
                        stockIsLow -> palette.refillWarningBg
                        else -> palette.accentSoft
                    }
                    EmeraldStatusBadge(
                        text = tr("Stock: ${medicine.stockCount}", "स्टॉक: ${medicine.stockCount}"),
                        containerColor = stockBg,
                        contentColor = stockColor,
                        borderColor = if (stockIsZero || stockIsLow) stockColor.copy(alpha = 0.35f) else palette.cardBorder
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .bouncyPress(pressedScale = 0.90f, onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = tr("Edit", "संपादित करें"),
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .bouncyPress(pressedScale = 0.90f, onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = tr("Delete", "हटाएं"),
                        tint = deleteTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Reminder time pills (wrapped cleanly for small phones)
        val activeTimes = medicine.reminderTimes.filter { it.value.isNotBlank() }
        if (activeTimes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeTimes.forEach { (slot, time) ->
                    val slotLabel = TimeSlot.entries.firstOrNull {
                        it.name.equals(slot, ignoreCase = true) ||
                            it.title.equals(slot, ignoreCase = true)
                    }?.localizedTitle() ?: slot
                    val displayTime = if (time.contains(":")) {
                        ReminderScheduler.formatDisplayTime(LocalContext.current, time)
                    } else {
                        time
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.inputBackground,
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Text(
                            text = "$slotLabel: $displayTime",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Doctor / Prescriber info
        if (medicine.doctorName.isNotBlank() || medicine.pharmacyName.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = listOfNotNull(
                    if (medicine.doctorName.isNotBlank()) tr("Dr. ${medicine.doctorName}", "डॉ. ${medicine.doctorName}") else null,
                    if (medicine.pharmacyName.isNotBlank()) tr("Pharmacy: ${medicine.pharmacyName}", "फ़ार्मेसी: ${medicine.pharmacyName}") else null
                ).joinToString(" • "),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.accent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        }
    }
}
