package com.example.mayuranddhyeyinternshipproject.ui.screens.medicine

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun MedicineDetailsScreen(
    medicineId: String,
    medicineViewModel: MedicineViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by medicineViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    val isNew = medicineId.isBlank() || medicineId == "new"

    var name by rememberSaveable { mutableStateOf("") }
    var dosage by rememberSaveable { mutableStateOf("") }
    var selectedForm by rememberSaveable { mutableStateOf(MedicineForm.TABLET) }
    var notes by rememberSaveable { mutableStateOf("") }

    // Map of Slot -> "HH:mm" (or empty if disabled)
    val slotTimes = remember {
        mutableStateMapOf(
            TimeSlot.MORNING.name to "08:00",
            TimeSlot.AFTERNOON.name to "",
            TimeSlot.EVENING.name to "",
            TimeSlot.NIGHT.name to "21:00"
        )
    }

    var pharmacyName by rememberSaveable { mutableStateOf("") }
    var pharmacyContact by rememberSaveable { mutableStateOf("") }
    var doctorName by rememberSaveable { mutableStateOf("") }
    var doctorContact by rememberSaveable { mutableStateOf("") }

    var showPharmacyPicker by remember { mutableStateOf(false) }

    // Load initial medicine if editing
    LaunchedEffect(medicineId) {
        medicineViewModel.loadMedicine(medicineId)
    }

    // Populate fields when medicine is loaded, or apply user's personalized Q&A default times for new meds
    LaunchedEffect(uiState.currentMedicine, uiState.userDefaultTimes) {
        val med = uiState.currentMedicine
        if (med != null) {
            name = med.name
            dosage = med.dosage
            selectedForm = MedicineForm.fromString(med.form)
            notes = med.notes
            pharmacyName = med.pharmacyName
            pharmacyContact = med.pharmacyContact
            doctorName = med.doctorName
            doctorContact = med.doctorContact

            TimeSlot.entries.forEach { slot ->
                slotTimes[slot.name] = med.reminderTimes[slot.name] ?: ""
            }
        } else if (isNew) {
            uiState.userDefaultTimes[TimeSlot.MORNING.name]?.takeIf { it.isNotBlank() }?.let {
                if (!slotTimes[TimeSlot.MORNING.name].isNullOrBlank()) {
                    slotTimes[TimeSlot.MORNING.name] = it
                }
            }
            uiState.userDefaultTimes[TimeSlot.NIGHT.name]?.takeIf { it.isNotBlank() }?.let {
                if (!slotTimes[TimeSlot.NIGHT.name].isNullOrBlank()) {
                    slotTimes[TimeSlot.NIGHT.name] = it
                }
            }
        }
    }

    // If successfully saved, go back
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            medicineViewModel.resetSaveSuccess()
            onNavigateBack()
        }
    }

    fun openTimePicker(slot: TimeSlot) {
        val currentStr = slotTimes[slot.name]
        val (initHour, initMin) = if (!currentStr.isNullOrBlank() && currentStr.contains(":")) {
            val parts = currentStr.split(":")
            Pair(parts[0].toIntOrNull() ?: slot.defaultHour, parts[1].toIntOrNull() ?: slot.defaultMinute)
        } else {
            Pair(slot.defaultHour, slot.defaultMinute)
        }

        TimePickerDialog(
            context,
            { _, hour, minute ->
                slotTimes[slot.name] = String.format("%02d:%02d", hour, minute)
            },
            initHour,
            initMin,
            android.text.format.DateFormat.is24HourFormat(context)
        ).show()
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

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = if (isNew) "Add Medicine" else "Edit Medicine",
                    subtitle = "Set dosage, timings and doctor info",
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .imePadding()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Error Banner
                    AnimatedVisibility(
                        visible = uiState.errorMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        uiState.errorMessage?.let { error ->
                            val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                            EmeraldCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                containerColor = StatusError.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                borderColor = errorText.copy(alpha = 0.35f),
                                showGlow = false,
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = errorText)
                                )
                            }
                        }
                    }

                    // 1. Basic Info Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Medicine Information",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                medicineViewModel.clearError()
                            },
                            label = { Text("Medicine Name *") },
                            placeholder = { Text("e.g. Paracetamol, Metformin") },
                            leadingIcon = {
                                Icon(Icons.Default.Medication, contentDescription = null, tint = palette.accent)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = dosage,
                            onValueChange = {
                                dosage = it
                                medicineViewModel.clearError()
                            },
                            label = { Text("Dosage *") },
                            placeholder = { Text("e.g. 500 mg, 1 tablet, 5 ml") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Formulation",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MedicineForm.entries.forEach { form ->
                                val selected = selectedForm == form
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedForm = form },
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) palette.accent else palette.cardBorder
                                    ),
                                    label = {
                                        Text(
                                            text = form.displayName,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = palette.inputBackground,
                                        labelColor = palette.textSecondary,
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.primaryButtonText
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes / Instructions") },
                            placeholder = { Text("Take after meals with water") },
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Reminder Time Slots Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Reminder Schedule",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Enable slots and adjust reminder times for this medicine",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        TimeSlot.entries.forEach { slot ->
                            val currentSlotTime = slotTimes[slot.name]
                            val isEnabled = !currentSlotTime.isNullOrBlank()

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = isEnabled,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                slotTimes[slot.name] = uiState.userDefaultTimes[slot.name]?.takeIf { it.isNotBlank() }
                                                    ?: String.format("%02d:%02d", slot.defaultHour, slot.defaultMinute)
                                            } else {
                                                slotTimes[slot.name] = ""
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = palette.accent,
                                            checkmarkColor = palette.primaryButtonText,
                                            uncheckedColor = palette.textMuted
                                        )
                                    )
                                    Column {
                                        Text(
                                            text = slot.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (isEnabled && !currentSlotTime.isNullOrBlank()) {
                                                ReminderScheduler.formatDisplayTime(context, currentSlotTime)
                                            } else {
                                                "Disabled"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                            color = if (isEnabled) palette.accent else palette.textMuted
                                        )
                                    }
                                }

                                if (isEnabled) {
                                    OutlinedButton(
                                        onClick = { openTimePicker(slot) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, palette.cardBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = palette.inputBackground,
                                            contentColor = palette.textPrimary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Change Time", style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Linked Medical Facility & Doctor Info Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Medical Facility & Doctor",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { showPharmacyPicker = !showPharmacyPicker },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.accentSoft,
                                    contentColor = palette.accent
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalPharmacy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = palette.accent
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (showPharmacyPicker) "Hide" else "Pharmacies",
                                    color = palette.accent,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        // Nearby Pharmacy Selection List
                        AnimatedVisibility(visible = showPharmacyPicker) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Tap a pharmacy to link it:",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = palette.textSecondary
                                )
                                uiState.nearbyPharmacies.forEach { p ->
                                    val selected = pharmacyName == p.name
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                pharmacyName = p.name
                                                pharmacyContact = p.phone
                                                showPharmacyPicker = false
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) palette.accentSoft else palette.inputBackground,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) palette.accent else palette.cardBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = p.name,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = palette.textPrimary
                                                )
                                                Text(
                                                    text = "${p.distanceKm} km away • ${p.phone}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                                    color = palette.textSecondary
                                                )
                                            }
                                            if (selected) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = palette.accent)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = pharmacyName,
                            onValueChange = { pharmacyName = it },
                            label = { Text("Pharmacy Name") },
                            leadingIcon = { Icon(Icons.Default.LocalPharmacy, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = pharmacyContact,
                            onValueChange = { pharmacyContact = it },
                            label = { Text("Pharmacy Phone") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = doctorName,
                            onValueChange = { doctorName = it },
                            label = { Text("Prescribing Doctor Name") },
                            placeholder = { Text("Dr. Sharma") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = doctorContact,
                            onValueChange = { doctorContact = it },
                            label = { Text("Doctor Phone / Clinic Contact") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Save Button
                    EmeraldPrimaryButton(
                        text = if (isNew) "Save Medicine" else "Update Medicine",
                        onClick = {
                            val activeTimes = slotTimes.filter { it.value.isNotBlank() }
                            medicineViewModel.saveMedicine(
                                context = context,
                                id = if (isNew) "" else medicineId,
                                name = name,
                                dosage = dosage,
                                form = selectedForm,
                                notes = notes,
                                reminderTimes = activeTimes,
                                pharmacyName = pharmacyName,
                                pharmacyContact = pharmacyContact,
                                doctorName = doctorName,
                                doctorContact = doctorContact
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving
                    )

                    if (!isNew) {
                        val deleteColor = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                medicineViewModel.deleteMedicine(context, medicineId)
                                onNavigateBack()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = deleteColor,
                                containerColor = deleteColor.copy(alpha = 0.08f)
                            ),
                            border = BorderStroke(1.dp, deleteColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete Medicine", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }

                LoadingOverlay(isLoading = uiState.isSaving)
            }
        }
    }
}
