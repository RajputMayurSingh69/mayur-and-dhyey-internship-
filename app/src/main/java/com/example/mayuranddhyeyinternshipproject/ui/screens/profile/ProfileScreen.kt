package com.example.mayuranddhyeyinternshipproject.ui.screens.profile

import android.app.Activity
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.bounceOnTrigger
import com.example.mayuranddhyeyinternshipproject.ui.components.rememberBounceController
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.components.Toast as MedMateToast
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.rememberEmeraldTapGlow
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.BottomNavTab
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.MedMateBottomNavigation
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onRetakeQuestionnaire: () -> Unit = {},
    onNavigateToHome: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToMediInfo: () -> Unit = {}
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var dob by rememberSaveable { mutableStateOf("") }

    val defaultTimes = rememberSaveable(
        saver = androidx.compose.runtime.saveable.mapSaver(
            save = { it.toMap() },
            restore = { restored ->
                mutableStateMapOf<String, String>().apply {
                    restored.forEach { (k, v) -> put(k, v as? String ?: "") }
                }
            }
        )
    ) {
        mutableStateMapOf(
            TimeSlot.MORNING.name to "08:00",
            TimeSlot.AFTERNOON.name to "13:00",
            TimeSlot.EVENING.name to "18:00",
            TimeSlot.NIGHT.name to "21:00"
        )
    }

    var showSuccessToast by remember { mutableStateOf(false) }
    val confettiController = LocalConfettiController.current
    var enteredPhoneOtp by rememberSaveable { mutableStateOf("") }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var invalidPhonePopupMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedProfileSection by rememberSaveable { mutableStateOf<String?>(null) }

    fun toggleProfileSection(key: String) {
        expandedProfileSection = if (expandedProfileSection == key) null else key
    }

    LaunchedEffect(uiState.profile) {
        uiState.profile?.let { prof ->
            fullName = prof.fullName
            email = prof.email
            phone = prof.fullPhone.ifBlank { prof.phone }
            dob = prof.dob
            phoneError = null

            TimeSlot.entries.forEach { slot ->
                prof.defaultTimes[slot.name]?.let { defaultTimes[slot.name] = it }
            }
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            showSuccessToast = true
            confettiController?.burst()
            profileViewModel.resetSaveSuccess()
        }
    }

    fun openTimePicker(slot: TimeSlot) {
        val currentStr = defaultTimes[slot.name] ?: ""
        val (initH, initM) = if (currentStr.contains(":")) {
            val parts = currentStr.split(":")
            Pair(parts[0].toIntOrNull() ?: slot.defaultHour, parts[1].toIntOrNull() ?: slot.defaultMinute)
        } else Pair(slot.defaultHour, slot.defaultMinute)

        TimePickerDialog(context, { _, h, m ->
            defaultTimes[slot.name] = String.format("%02d:%02d", h, m)
        }, initH, initM, android.text.format.DateFormat.is24HourFormat(context)).show()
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
        cursorColor = palette.accent
    )

    Box(modifier = Modifier.fillMaxSize()) {
    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Profile & Preferences", "प्रोफ़ाइल और प्राथमिकताएं"),
                    subtitle = tr("Manage personal info & app reminder times", "व्यक्तिगत जानकारी और रिमाइंडर समय प्रबंधित करें"),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true,
                    showSettings = true,
                    onSettingsClick = onNavigateToSettings
                )
            },
            bottomBar = {
                MedMateBottomNavigation(
                    selectedTab = BottomNavTab.PROFILE,
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToHistory = onNavigateToHistory,
                    onNavigateToMedicines = onNavigateToMedicines,
                    onNavigateToWellness = onNavigateToWellness,
                    onNavigateToMediInfo = onNavigateToMediInfo,
                    onNavigateToProfile = {}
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
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .imePadding()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Soft teal Avatar header (.avatar: 104dp, 32dp radius, inset white ring) with -6deg press micro-tilt
                    StaggeredReveal(index = 0) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val avatarInteraction = remember { MutableInteractionSource() }
                        val avatarPressed by avatarInteraction.collectIsPressedAsState()
                        val avatarTiltState = animateFloatAsState(
                            targetValue = if (avatarPressed) -6f else 0f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
                            label = "profileAvatarTilt"
                        )
                        val avatarBrush = remember {
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(Color(0x400F766E), Color(0x1F14B8A6))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .graphicsLayer { rotationZ = avatarTiltState.value }
                                .clip(RoundedCornerShape(32.dp))
                                .background(avatarBrush, RoundedCornerShape(32.dp))
                                .border(1.dp, palette.cardBorder, RoundedCornerShape(32.dp))
                                .padding(6.dp)
                                .border(6.dp, Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.40f), RoundedCornerShape(26.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = fullName.ifBlank { tr("User", "उपयोगकर्ता") },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                    }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Success Message Banner
                    AnimatedVisibility(visible = showSuccessToast) {
                        EmeraldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            containerColor = palette.takenBadgeBg,
                            borderColor = palette.accent.copy(alpha = 0.35f),
                            showGlow = false,
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = tr(
                                    "Profile and reminder preferences saved successfully!",
                                    "प्रोफ़ाइल और रिमाइंडर प्राथमिकताएं सफलतापूर्वक सहेजी गईं!"
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = palette.takenBadgeText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }

                    // Error Banner
                    AnimatedVisibility(visible = uiState.errorMessage != null) {
                        uiState.errorMessage?.let { error ->
                            val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                            EmeraldCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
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

                    // 1. Personal Details Card (1-tap expandable box)
                    val profileErrorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                    val nameInteraction = remember { MutableInteractionSource() }
                    val nameFocused by nameInteraction.collectIsFocusedAsState()
                    val phoneInteraction = remember { MutableInteractionSource() }
                    val phoneFocused by phoneInteraction.collectIsFocusedAsState()
                    StaggeredReveal(index = 1) {
                    SmoothAccordionCard(
                        icon = Icons.Default.Person,
                        title = tr("Personal Details", "व्यक्तिगत विवरण"),
                        subtitle = "${fullName.ifBlank { tr("User", "उपयोगकर्ता") }} • ${phone.ifBlank { tr("Add phone number", "फ़ोन नंबर जोड़ें") }}",
                        expanded = expandedProfileSection == "personal" || phoneError != null,
                        onToggle = { toggleProfileSection("personal") }
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(tr("Full Name", "पूरा नाम")) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.accent) },
                            interactionSource = nameInteraction,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val readOnlyFieldColors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.inputBackground.copy(alpha = 0.55f),
                            unfocusedContainerColor = palette.inputBackground.copy(alpha = 0.55f),
                            focusedBorderColor = palette.cardBorder,
                            unfocusedBorderColor = palette.cardBorder.copy(alpha = 0.65f),
                            focusedTextColor = palette.textSecondary,
                            unfocusedTextColor = palette.textSecondary,
                            focusedLabelColor = palette.textMuted,
                            unfocusedLabelColor = palette.textMuted,
                            cursorColor = Color.Transparent
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr("Email (Account ID)", "ईमेल (खाता आईडी)")) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = palette.textMuted) },
                            shape = RoundedCornerShape(14.dp),
                            colors = readOnlyFieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { raw ->
                                val digitsOnly = raw.filter { it.isDigit() }
                                if (digitsOnly.length > 10) {
                                    phone = digitsOnly.take(10)
                                    phoneError = ValidationUtils.invalidPhoneMessage()
                                    invalidPhonePopupMessage = ValidationUtils.invalidPhoneMessage()
                                } else {
                                    phone = digitsOnly
                                    phoneError = if (digitsOnly.length in 1..9) {
                                        AppLanguageManager.tr(
                                            "Phone must be 10 digits (${digitsOnly.length}/10)",
                                            "फ़ोन नंबर 10 अंकों का होना चाहिए (${digitsOnly.length}/10)"
                                        )
                                    } else {
                                        null
                                    }
                                }
                            },
                            label = { Text(tr("Phone Number (10 digits)", "फ़ोन नंबर (10 अंक)")) },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            isError = phoneError != null,
                            supportingText = phoneError?.let { { Text(it, color = profileErrorText) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            interactionSource = phoneInteraction,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = dob,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr("Date of Birth", "जन्म तिथि")) },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.textMuted) },
                            shape = RoundedCornerShape(14.dp),
                            colors = readOnlyFieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Default App Reminder Times Card (1-tap expandable box)
                    StaggeredReveal(index = 2) {
                    SmoothAccordionCard(
                        icon = Icons.Default.AccessTime,
                        title = tr("Default Reminder Times", "डिफ़ॉल्ट रिमाइंडर समय"),
                        subtitle = tr("Global notification hours for 4 daily slots", "4 दैनिक स्लॉट के लिए मुख्य रिमाइंडर समय"),
                        expanded = expandedProfileSection == "times",
                        onToggle = { toggleProfileSection("times") }
                    ) {
                        TimeSlot.entries.forEach { slot ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slot.localizedTitle(),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.inputBackground, RoundedCornerShape(12.dp))
                                        .border(1.dp, palette.cardBorder, RoundedCornerShape(12.dp))
                                        .bouncyPress(pressedScale = 0.94f, onClick = { openTimePicker(slot) })
                                        .padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    val savedTime = defaultTimes[slot.name]
                                    Text(
                                        text = if (!savedTime.isNullOrBlank()) {
                                            ReminderScheduler.formatDisplayTime(context, savedTime)
                                        } else {
                                            slot.formatDefaultTime()
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Save Changes Button with celebratory bounce matching reference HTML saveProfile()
                    val saveBounce = rememberBounceController()
                    LaunchedEffect(showSuccessToast) {
                        if (showSuccessToast) {
                            saveBounce.trigger()
                        }
                    }
                    StaggeredReveal(index = 3) {
                    EmeraldPrimaryButton(
                        text = if (showSuccessToast) {
                            tr("Saved ✓", "सहेजा गया ✓")
                        } else {
                            tr("Save Profile & Preferences", "प्रोफ़ाइल और प्राथमिकताएं सहेजें")
                        },
                        onClick = {
                            val currentProf = uiState.profile
                            val isUntouchedMasked = currentProf != null &&
                                phone == currentProf.phone &&
                                currentProf.phone.startsWith("******") &&
                                currentProf.fullPhone.isBlank()
                            val phoneCheck = if (isUntouchedMasked) null else ValidationUtils.validatePhone(phone)
                            if (phoneCheck != null) {
                                phoneError = phoneCheck
                                invalidPhonePopupMessage = phoneCheck
                            } else {
                                phoneError = null
                                profileViewModel.updateProfile(
                                    activity = context as? Activity,
                                    fullName = fullName,
                                    dob = dob,
                                    phone = phone,
                                    defaultTimes = defaultTimes.toMap()
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceOnTrigger(saveBounce),
                        enabled = !uiState.isSaving
                    )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }

                // Invalid 10-digit Contact Number Popup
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

                // Phone Change OTP Verification Dialog
                if (uiState.isPhoneOtpPending) {
                    AnimatedMedMateDialog(
                        onDismissRequest = {
                            profileViewModel.cancelPhoneOtp()
                            enteredPhoneOtp = ""
                        }
                    ) {
                        Text(
                            text = tr("Verify New Phone Number", "नया फ़ोन नंबर सत्यापित करें"),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = tr(
                                    "Enter the 6-digit verification code sent to your new phone number to confirm the update.",
                                    "अपडेट की पुष्टि करने के लिए अपने नए फ़ोन नंबर पर भेजा गया 6-अंकों का सत्यापन कोड दर्ज करें।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedTextField(
                                value = enteredPhoneOtp,
                                onValueChange = {
                                    if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                        enteredPhoneOtp = it
                                    }
                                },
                                label = { Text(tr("6-Digit OTP Code", "6-अंकों का OTP कोड")) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            uiState.errorMessage?.let { otpErr ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = otpErr,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.dangerColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    profileViewModel.cancelPhoneOtp()
                                    enteredPhoneOtp = ""
                                }
                            ) {
                                Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                            }
                            EmeraldPrimaryButton(
                                text = tr("Confirm & Update", "पुष्टि करें और अपडेट करें"),
                                onClick = {
                                    if (enteredPhoneOtp.length == 6) {
                                        profileViewModel.submitPhoneChangeOtp(enteredPhoneOtp)
                                    }
                                },
                                enabled = enteredPhoneOtp.length == 6 && !uiState.isSaving,
                                height = 44.dp,
                                cornerRadius = 12.dp
                            )
                        }
                    }
                }

                LoadingOverlay(isLoading = uiState.isSaving)
            }
        }
    }
    MedMateToast(
        visible = showSuccessToast,
        message = tr("Profile saved!", "प्रोफ़ाइल सहेजी गई!"),
        onDismiss = { showSuccessToast = false },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 102.dp)
    )
    }
}
