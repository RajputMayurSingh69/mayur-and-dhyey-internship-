package com.example.mayuranddhyeyinternshipproject.ui.screens.medicine

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.AiMedicinePrefillHolder
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.AppCheckbox
import com.example.mayuranddhyeyinternshipproject.ui.components.Chip
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateShareHelper
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.medMateFieldColors
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldFocusHalo
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.horizontalShake
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberFocusedIconScaleState
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class StockSupplyType(val label: String, val labelHi: String) {
    DAYS_15_TO_30("15–30 Days", "15–30 दिन"),
    MONTHS_2_TO_3("2–3 Months", "2–3 महीने");

    fun localizedLabel(): String = AppLanguageManager.tr(label, labelHi)
}

@Composable
fun MedicineDetailsScreen(
    medicineId: String,
    medicineViewModel: MedicineViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by medicineViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    fun validateStockInput(raw: String): String? {
        val parsed = raw.toIntOrNull()
        return when {
            raw.isBlank() -> AppLanguageManager.tr("Enter a number from 0 to 100", "0 से 100 के बीच संख्या दर्ज करें")
            parsed == null || parsed < 0 || parsed > 100 -> AppLanguageManager.tr(
                "Maximum stock limit is 100 doses (0–100)",
                "अधिकतम स्टॉक सीमा 100 खुराक (0–100) है"
            )
            else -> null
        }
    }

    val isNew = medicineId.isBlank() || medicineId == "new"

    var name by rememberSaveable { mutableStateOf("") }
    var dosage by rememberSaveable { mutableStateOf("") }
    var selectedForm by rememberSaveable { mutableStateOf(MedicineForm.TABLET) }
    var stockCountText by rememberSaveable { mutableStateOf("0") }
    var refillAtText by rememberSaveable { mutableStateOf("5") }
    var selectedStockTypeName by rememberSaveable { mutableStateOf<String?>(null) }
    var stockError by rememberSaveable { mutableStateOf<String?>(null) }
    var refillError by rememberSaveable { mutableStateOf<String?>(null) }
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
    var pharmacyPhoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var doctorName by rememberSaveable { mutableStateOf("") }
    var doctorContact by rememberSaveable { mutableStateOf("") }
    var doctorPhoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var invalidPhonePopupMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var showPharmacyPicker by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var dosageError by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedMedSection by rememberSaveable { mutableStateOf<String?>(null) }
    var hasAppliedAiPrefill by rememberSaveable { mutableStateOf(false) }

    fun toggleMedSection(key: String) {
        expandedMedSection = if (expandedMedSection == key) null else key
    }

    // Load initial medicine if editing, or apply AI scanned prefill if adding new
    LaunchedEffect(medicineId) {
        medicineViewModel.loadMedicine(medicineId)
        if (isNew && !hasAppliedAiPrefill) {
            AiMedicinePrefillHolder.consume()?.let { draft ->
                hasAppliedAiPrefill = true
                name = draft.name
                dosage = draft.dosage
                selectedForm = draft.form
                notes = draft.notes
                TimeSlot.entries.forEach { slot ->
                    if (draft.suggestedSlots.contains(slot)) {
                        val defaultTime = uiState.userDefaultTimes[slot.name]?.takeIf { it.isNotBlank() }
                            ?: String.format(java.util.Locale.US, "%02d:%02d", slot.defaultHour, slot.defaultMinute)
                        slotTimes[slot.name] = defaultTime
                    } else {
                        slotTimes[slot.name] = ""
                    }
                }
            }
        }
    }

    // Populate fields when medicine is loaded, or apply user's personalized Q&A default times for new meds
    LaunchedEffect(uiState.currentMedicine, uiState.userDefaultTimes) {
        val med = uiState.currentMedicine
        if (med != null) {
            name = med.name
            dosage = med.dosage
            selectedForm = MedicineForm.fromString(med.form)
            stockCountText = med.stockCount.coerceIn(0, 100).toString()
            refillAtText = med.refillAt.coerceIn(0, 100).toString()
            selectedStockTypeName = when {
                med.stockCount in 15..59 -> StockSupplyType.DAYS_15_TO_30.name
                med.stockCount >= 60 -> StockSupplyType.MONTHS_2_TO_3.name
                else -> null
            }
            stockError = null
            refillError = null
            notes = med.notes
            pharmacyName = med.pharmacyName
            pharmacyContact = med.pharmacyContact.filter { it.isDigit() }.let {
                if (it.length == 12 && it.startsWith("91")) it.takeLast(10) else it
            }
            doctorName = med.doctorName
            doctorContact = med.doctorContact.filter { it.isDigit() }.let {
                if (it.length == 12 && it.startsWith("91")) it.takeLast(10) else it
            }
            pharmacyPhoneError = null
            doctorPhoneError = null

            TimeSlot.entries.forEach { slot ->
                slotTimes[slot.name] = med.reminderTimes[slot.name] ?: ""
            }
        } else if (isNew) {
            TimeSlot.entries.forEach { slot ->
                if (!slotTimes[slot.name].isNullOrBlank()) {
                    uiState.userDefaultTimes[slot.name]?.takeIf { it.isNotBlank() }?.let {
                        slotTimes[slot.name] = it
                    }
                }
            }
        }
    }

    val confettiController = LocalConfettiController.current
    var nameShakeTrigger by remember { mutableStateOf(0) }
    var doseShakeTrigger by remember { mutableStateOf(0) }
    val reducedMotion = LocalReducedMotion.current
    val nameInteraction = remember { MutableInteractionSource() }
    val nameFocused by nameInteraction.collectIsFocusedAsState()
    val nameIconScale = rememberFocusedIconScaleState(nameFocused)
    val doseInteraction = remember { MutableInteractionSource() }
    val doseFocused by doseInteraction.collectIsFocusedAsState()
    val stockInteraction = remember { MutableInteractionSource() }
    val stockFocused by stockInteraction.collectIsFocusedAsState()

    // If successfully saved, trigger confetti celebration then go back
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            confettiController?.burst()
            if (!reducedMotion) {
                delay(550L)
            }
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
                slotTimes[slot.name] = String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
            },
            initHour,
            initMin,
            android.text.format.DateFormat.is24HourFormat(context)
        ).show()
    }

    val fieldColors = medMateFieldColors()

    Box(modifier = Modifier.fillMaxSize()) {
    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = if (isNew) tr("Add Medicine", "दवा जोड़ें") else tr("Edit Medicine", "दवा संपादित करें"),
                    subtitle = tr("Set dosage, timings and doctor info", "खुराक, समय और डॉक्टर की जानकारी सेट करें"),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true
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
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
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
                    StaggeredReveal(index = 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 22.dp)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = tr("Medicine Information", "दवा की जानकारी"),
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
                                nameError = null
                                medicineViewModel.clearError()
                            },
                            label = { Text(tr("Medicine Name *", "दवा का नाम *")) },
                            placeholder = { Text(tr("e.g. Paracetamol, Metformin", "उदा. पैरासिटामोल, मेटफॉर्मिन")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Medication,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.graphicsLayer {
                                        val s = nameIconScale.value
                                        scaleX = s
                                        scaleY = s
                                    }
                                )
                            },
                            isError = nameError != null,
                            supportingText = nameError?.let { { Text(it, color = palette.dangerColor) } },
                            interactionSource = nameInteraction,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalShake(nameShakeTrigger)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = dosage,
                            onValueChange = {
                                dosage = it
                                dosageError = null
                                medicineViewModel.clearError()
                            },
                            label = { Text(tr("Dosage *", "खुराक *")) },
                            placeholder = { Text(tr("e.g. 500 mg, 1 tablet, 5 ml", "उदा. 500 mg, 1 गोली, 5 ml")) },
                            isError = dosageError != null,
                            supportingText = dosageError?.let { { Text(it, color = palette.dangerColor) } },
                            interactionSource = doseInteraction,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalShake(doseShakeTrigger)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = tr("Stock Supply Plan (Max 100 doses)", "स्टॉक सप्लाई योजना (अधिकतम 100 खुराक)"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val activeSlotCount = slotTimes.values.count { it.isNotBlank() }.coerceAtLeast(1)
                            StockSupplyType.entries.forEach { supplyType ->
                                val selected = selectedStockTypeName == supplyType.name
                                Chip(
                                    text = supplyType.localizedLabel(),
                                    selected = selected,
                                    onClick = {
                                        selectedStockTypeName = supplyType.name
                                        val suggestedStock = when (supplyType) {
                                            StockSupplyType.DAYS_15_TO_30 -> (30 * activeSlotCount).coerceIn(15, 100)
                                            StockSupplyType.MONTHS_2_TO_3 -> (90 * activeSlotCount).coerceIn(60, 100)
                                        }
                                        stockCountText = suggestedStock.toString()
                                        stockError = validateStockInput(stockCountText)
                                        medicineViewModel.clearError()
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = stockCountText,
                            onValueChange = { input ->
                                val digitsOnly = input.filter { it.isDigit() }
                                stockCountText = digitsOnly
                                stockError = validateStockInput(digitsOnly)
                                val parsed = digitsOnly.toIntOrNull()
                                selectedStockTypeName = when {
                                    parsed != null && parsed in 15..59 -> StockSupplyType.DAYS_15_TO_30.name
                                    parsed != null && parsed in 60..100 -> StockSupplyType.MONTHS_2_TO_3.name
                                    else -> null
                                }
                                medicineViewModel.clearError()
                            },
                            label = { Text(tr("Current stock (Max 100 doses)", "वर्तमान स्टॉक (अधिकतम 100 खुराक)")) },
                            placeholder = { Text("0 - 100") },
                            singleLine = true,
                            isError = stockError != null,
                            supportingText = {
                                Text(
                                    text = stockError ?: tr(
                                        "15–30 Days or 2–3 Months supply (Max 100 doses)",
                                        "15–30 दिन या 2–3 महीने की सप्लाई (अधिकतम 100 खुराक)"
                                    ),
                                    color = if (stockError != null) {
                                        if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                                    } else {
                                        palette.textSecondary
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            interactionSource = stockInteraction,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                    }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Optional Details Card (Refill Alert, Formulation & Notes)
                    StaggeredReveal(index = 1) {
                    SmoothAccordionCard(
                        icon = Icons.Default.Medication,
                        title = tr("Refill Alert, Form & Notes", "रिफिल अलर्ट, प्रकार और नोट्स"),
                        subtitle = tr(
                            "${selectedForm.localizedDisplayName()} • Refill alert at ${refillAtText.ifBlank { "5" }}",
                            "${selectedForm.localizedDisplayName()} • ${refillAtText.ifBlank { "5" }} पर रिफिल अलर्ट"
                        ),
                        expanded = expandedMedSection == "options" || refillError != null,
                        onToggle = { toggleMedSection("options") }
                    ) {
                        OutlinedTextField(
                            value = refillAtText,
                            onValueChange = { input ->
                                val digitsOnly = input.filter { it.isDigit() }
                                refillAtText = digitsOnly
                                refillError = validateStockInput(digitsOnly)
                                medicineViewModel.clearError()
                            },
                            label = { Text(tr("Refill alert at", "रिफिल अलर्ट सीमा")) },
                            placeholder = { Text("5") },
                            singleLine = true,
                            isError = refillError != null,
                            supportingText = refillError?.let { err ->
                                {
                                    Text(
                                        text = err,
                                        color = if (palette.isDark) Color(0xFFFCA5A5) else StatusError,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = tr("Formulation", "दवा का प्रकार"),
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
                                Chip(
                                    text = form.localizedDisplayName(),
                                    selected = selectedForm == form,
                                    onClick = { selectedForm = form }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(tr("Notes / Instructions", "नोट्स / निर्देश")) },
                            placeholder = { Text(tr("Take after meals with water", "भोजन के बाद पानी के साथ लें")) },
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Reminder Time Slots Card (1-tap expandable box)
                    val activeSlotCountSummary = slotTimes.values.count { it.isNotBlank() }
                    StaggeredReveal(index = 2) {
                    SmoothAccordionCard(
                        icon = Icons.Default.AccessTime,
                        title = tr("Reminder Schedule", "रिमाइंडर समय-सारणी"),
                        subtitle = tr("$activeSlotCountSummary reminder slot(s) enabled", "$activeSlotCountSummary रिमाइंडर स्लॉट चालू"),
                        expanded = expandedMedSection == "schedule",
                        onToggle = { toggleMedSection("schedule") }
                    ) {
                        Text(
                            text = tr(
                                "Enable slots and adjust reminder times for this medicine",
                                "इस दवा के लिए स्लॉट चुनें और रिमाइंडर समय बदलें"
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                ) {
                                    AppCheckbox(
                                        checked = isEnabled,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                slotTimes[slot.name] = uiState.userDefaultTimes[slot.name]?.takeIf { it.isNotBlank() }
                                                    ?: String.format(java.util.Locale.US, "%02d:%02d", slot.defaultHour, slot.defaultMinute)
                                            } else {
                                                slotTimes[slot.name] = ""
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = slot.localizedTitle(),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (isEnabled && !currentSlotTime.isNullOrBlank()) {
                                                ReminderScheduler.formatDisplayTime(context, currentSlotTime)
                                            } else {
                                                tr("Disabled", "बंद")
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
                                        Text(tr("Change Time", "समय बदलें"), style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp))
                                    }
                                }
                            }
                        }
                    }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Linked Medical Facility & Doctor Info Card (1-tap expandable box)
                    StaggeredReveal(index = 3) {
                    SmoothAccordionCard(
                        icon = Icons.Default.LocalPharmacy,
                        title = tr("Pharmacy & Doctor Info", "फ़ार्मेसी और डॉक्टर की जानकारी"),
                        subtitle = pharmacyName.ifBlank {
                            doctorName.ifBlank {
                                tr(
                                    "Optional pharmacy, WhatsApp & doctor contact",
                                    "वैकल्पिक फ़ार्मेसी, WhatsApp और डॉक्टर संपर्क"
                                )
                            }
                        },
                        expanded = expandedMedSection == "facility" ||
                            pharmacyPhoneError != null ||
                            doctorPhoneError != null,
                        onToggle = { toggleMedSection("facility") }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("Nearby Pharmacies", "नज़दीकी फ़ार्मेसी"),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textSecondary,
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
                                    text = if (showPharmacyPicker) tr("Hide", "छुपाएं") else tr("Pharmacies", "फ़ार्मेसी"),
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
                                    text = tr("Tap a pharmacy to link it:", "लिंक करने के लिए किसी फ़ार्मेसी पर टैप करें:"),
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
                                                pharmacyContact = p.phone.filter { it.isDigit() }.takeLast(10)
                                                pharmacyPhoneError = null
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
                                                    text = tr("${p.distanceKm} km away • ${p.phone}", "${p.distanceKm} किमी दूर • ${p.phone}"),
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
                            label = { Text(tr("Pharmacy Name", "फ़ार्मेसी का नाम")) },
                            leadingIcon = { Icon(Icons.Default.LocalPharmacy, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val medPhoneErrText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                        OutlinedTextField(
                            value = pharmacyContact,
                            onValueChange = { raw ->
                                val digitsOnly = raw.filter { it.isDigit() }
                                if (digitsOnly.length > 10) {
                                    pharmacyContact = digitsOnly.take(10)
                                    pharmacyPhoneError = ValidationUtils.invalidPhoneMessage()
                                } else {
                                    pharmacyContact = digitsOnly
                                    pharmacyPhoneError = if (digitsOnly.length in 1..9) {
                                        AppLanguageManager.tr(
                                            "Must be 10 digits (${digitsOnly.length}/10)",
                                            "10 अंक होने चाहिए (${digitsOnly.length}/10)"
                                        )
                                    } else {
                                        null
                                    }
                                }
                            },
                            label = {
                                Text(
                                    tr("Pharmacy Phone (10 digits)", "फ़ार्मेसी फ़ोन (10 अंक)"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            isError = pharmacyPhoneError != null,
                            supportingText = pharmacyPhoneError?.let { { Text(it, color = medPhoneErrText) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val effectivePharmacyPhone = pharmacyContact
                            .takeIf { it.isNotBlank() }
                            ?: uiState.userProfile?.pharmacyContact.orEmpty()
                        val normalizedWhatsAppNumber = MedMateShareHelper.normalizePharmacyPhone(effectivePharmacyPhone)
                        OutlinedButton(
                            onClick = {
                                if (normalizedWhatsAppNumber != null) {
                                    val opened = MedMateShareHelper.openWhatsAppOrder(
                                        context = context,
                                        normalizedPhone = normalizedWhatsAppNumber,
                                        medicineName = name
                                    )
                                    if (!opened) {
                                        com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController.show(
                                            AppLanguageManager.tr(
                                                "Unable to open WhatsApp on this device.",
                                                "इस डिवाइस पर WhatsApp नहीं खुल सका।"
                                            )
                                        )
                                    }
                                }
                            },
                            enabled = normalizedWhatsAppNumber != null,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (normalizedWhatsAppNumber != null) palette.accent.copy(alpha = 0.65f) else palette.cardBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (normalizedWhatsAppNumber != null) palette.accentSoft else palette.inputBackground,
                                contentColor = if (normalizedWhatsAppNumber != null) palette.accent else palette.textMuted,
                                disabledContainerColor = palette.inputBackground,
                                disabledContentColor = palette.textMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(
                                text = tr("Order on WhatsApp", "WhatsApp पर ऑर्डर करें"),
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (normalizedWhatsAppNumber == null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr("Add pharmacy phone number", "फ़ार्मेसी का फ़ोन नंबर जोड़ें"),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = doctorName,
                            onValueChange = { doctorName = it },
                            label = { Text(tr("Prescribing Doctor Name", "डॉक्टर का नाम")) },
                            placeholder = { Text(tr("Dr. Sharma", "डॉ. शर्मा")) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = doctorContact,
                            onValueChange = { raw ->
                                val digitsOnly = raw.filter { it.isDigit() }
                                if (digitsOnly.length > 10) {
                                    doctorContact = digitsOnly.take(10)
                                    doctorPhoneError = ValidationUtils.invalidPhoneMessage()
                                } else {
                                    doctorContact = digitsOnly
                                    doctorPhoneError = if (digitsOnly.length in 1..9) {
                                        AppLanguageManager.tr(
                                            "Must be 10 digits (${digitsOnly.length}/10)",
                                            "10 अंक होने चाहिए (${digitsOnly.length}/10)"
                                        )
                                    } else {
                                        null
                                    }
                                }
                            },
                            label = {
                                Text(
                                    tr("Doctor Phone (10 digits)", "डॉक्टर का फ़ोन (10 अंक)"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            isError = doctorPhoneError != null,
                            supportingText = doctorPhoneError?.let { { Text(it, color = medPhoneErrText) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Save Button
                    EmeraldPrimaryButton(
                        text = if (isNew) tr("Save Medicine", "दवा सहेजें") else tr("Update Medicine", "दवा अपडेट करें"),
                        onClick = {
                            if (name.isBlank()) {
                                nameError = AppLanguageManager.tr("Medicine name is required.", "दवा का नाम आवश्यक है।")
                                nameShakeTrigger += 1
                            }
                            if (dosage.isBlank()) {
                                dosageError = AppLanguageManager.tr("Dosage is required.", "खुराक आवश्यक है।")
                                doseShakeTrigger += 1
                            }
                            if (name.isBlank() || dosage.isBlank()) {
                                com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController.show(
                                    AppLanguageManager.tr("Please fill in the required fields.", "कृपया आवश्यक विवरण भरें।")
                                )
                                return@EmeraldPrimaryButton
                            }
                            stockError = validateStockInput(stockCountText)
                            refillError = validateStockInput(refillAtText)
                            pharmacyPhoneError = ValidationUtils.validateOptionalContactPhone(pharmacyContact)
                            doctorPhoneError = ValidationUtils.validateOptionalContactPhone(doctorContact)
                            val firstPhoneErr = pharmacyPhoneError ?: doctorPhoneError
                            if (firstPhoneErr != null) {
                                invalidPhonePopupMessage = firstPhoneErr
                                return@EmeraldPrimaryButton
                            }
                            val parsedStock = stockCountText.toIntOrNull()
                            val parsedRefill = refillAtText.toIntOrNull()
                            if (stockError == null && refillError == null && parsedStock != null && parsedRefill != null) {
                                val activeTimes = slotTimes.filter { it.value.isNotBlank() }
                                medicineViewModel.saveMedicine(
                                    context = context,
                                    id = if (isNew) "" else medicineId,
                                    name = name,
                                    dosage = dosage,
                                    form = selectedForm,
                                    notes = notes,
                                    reminderTimes = activeTimes,
                                    stockCount = parsedStock,
                                    refillAt = parsedRefill,
                                    pharmacyName = pharmacyName,
                                    pharmacyContact = pharmacyContact,
                                    doctorName = doctorName,
                                    doctorContact = doctorContact
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving
                    )

                    if (!isNew) {
                        val deleteColor = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showDeleteConfirmDialog = true },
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
                            Text(tr("Delete Medicine", "दवा हटाएं"), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }

                LoadingOverlay(isLoading = uiState.isSaving || uiState.isLoading)

                if (showDeleteConfirmDialog) {
                    AnimatedMedMateDialog(onDismissRequest = { showDeleteConfirmDialog = false }) {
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
                                "Are you sure you want to delete ${name.ifBlank { "this medicine" }}? All scheduled alarms will be cancelled.",
                                "क्या आप वाकई ${name.ifBlank { "इस दवा" }} को हटाना चाहते हैं? इसके सभी अलार्म रद्द कर दिए जाएंगे।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                        ) {
                            OutlinedButton(
                                onClick = { showDeleteConfirmDialog = false },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.cardBorder)
                            ) {
                                Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                            }
                            androidx.compose.material3.Button(
                                onClick = {
                                    showDeleteConfirmDialog = false
                                    medicineViewModel.deleteMedicine(context, medicineId)
                                    onNavigateBack()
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

                if (invalidPhonePopupMessage != null) {
                    AnimatedMedMateDialog(
                        onDismissRequest = { invalidPhonePopupMessage = null }
                    ) {
                        Text(
                            text = tr("Invalid Number", "अमान्य नंबर"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = invalidPhonePopupMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            EmeraldPrimaryButton(
                                text = tr("OK", "ठीक है"),
                                onClick = { invalidPhonePopupMessage = null },
                                height = 42.dp,
                                cornerRadius = 12.dp
                            )
                        }
                    }
                }
            }
        }
    }
    }
}
