package com.example.mayuranddhyeyinternshipproject.ui.screens.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingAddButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EmptyStateView
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun MedicineListScreen(
    medicineViewModel: MedicineViewModel,
    onNavigateBack: () -> Unit,
    onAddMedicine: () -> Unit,
    onEditMedicine: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToNotifications: () -> Unit = {}
) {
    val uiState by medicineViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    var medicineToDelete by remember { mutableStateOf<Medicine?>(null) }

    if (medicineToDelete != null) {
        AlertDialog(
            onDismissRequest = { medicineToDelete = null },
            title = {
                Text(
                    text = "Delete Medicine",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete ${medicineToDelete?.name}? All scheduled alarms will be cancelled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        medicineToDelete?.id?.let { medicineViewModel.deleteMedicine(context, it) }
                        medicineToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { medicineToDelete = null },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text("Cancel", color = palette.textPrimary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = "Your Medicines",
                    subtitle = "Manage dosage, forms & reminder slots",
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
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
                    selectedTab = BottomNavTab.MEDICINES,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = {},
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToProfile = onNavigateToProfile
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            if (uiState.medicines.isEmpty() && !uiState.isLoading) {
                EmptyStateView(
                    icon = Icons.Default.Medication,
                    title = "No Medicines Added",
                    description = "Tap the + button below to add your first medicine with dosage and reminder times.",
                    actionButtonText = "Add Medicine",
                    onActionClick = onAddMedicine,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        val totalDailySlots = uiState.medicines.sumOf { med ->
                            med.reminderTimes.count { it.value.isNotBlank() }
                        }
                        EmeraldCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = true,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Active Prescriptions (${uiState.medicines.size})",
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
                                    text = "$totalDailySlots daily slots",
                                    containerColor = palette.accentSoft,
                                    contentColor = palette.accent,
                                    borderColor = palette.cardBorder
                                )
                            }
                        }
                    }

                    items(uiState.medicines, key = { it.id }) { medicine ->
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

    EmeraldCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        onClick = onEdit,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmeraldIconBox(
                    size = 46.dp,
                    cornerRadius = 14.dp,
                    containerColor = palette.accentSoft,
                    borderColor = palette.cardBorder
                ) {
                    Icon(
                        imageVector = iconForMedicineForm(medicine.form),
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(23.dp)
                    )
                }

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
                        text = "${medicine.dosage} • ${MedicineForm.fromString(medicine.form).displayName}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val lowStock = medicine.isLowStock()
                    EmeraldStatusBadge(
                        text = "Stock: ${medicine.stockCount}",
                        containerColor = if (lowStock) palette.refillWarningBg else palette.accentSoft,
                        contentColor = if (lowStock) palette.refillWarningText else palette.accent,
                        borderColor = if (lowStock) palette.refillWarningText.copy(alpha = 0.45f) else palette.cardBorder
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = palette.accent
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = deleteTint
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
                    Surface(
                        shape = CircleShape,
                        color = palette.inputBackground,
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Text(
                            text = "$slot: $time",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = palette.textSecondary,
                            maxLines = 1,
                            softWrap = false,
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
                    if (medicine.doctorName.isNotBlank()) "Dr. ${medicine.doctorName}" else null,
                    if (medicine.pharmacyName.isNotBlank()) "Pharmacy: ${medicine.pharmacyName}" else null
                ).joinToString(" • "),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
