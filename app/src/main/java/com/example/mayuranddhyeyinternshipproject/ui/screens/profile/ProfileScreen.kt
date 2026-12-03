package com.example.mayuranddhyeyinternshipproject.ui.screens.profile

import android.app.Activity
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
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
    onNavigateToWellness: () -> Unit = {}
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val palette = MedMateColors.current

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var dob by rememberSaveable { mutableStateOf("") }

    val defaultTimes = remember {
        mutableStateMapOf(
            TimeSlot.MORNING.name to "08:00",
            TimeSlot.AFTERNOON.name to "13:00",
            TimeSlot.EVENING.name to "18:00",
            TimeSlot.NIGHT.name to "21:00"
        )
    }

    var showSuccessToast by remember { mutableStateOf(false) }
    var enteredPhoneOtp by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.profile) {
        uiState.profile?.let { prof ->
            fullName = prof.fullName
            email = prof.email
            phone = prof.phone
            dob = prof.dob

            TimeSlot.entries.forEach { slot ->
                prof.defaultTimes[slot.name]?.let { defaultTimes[slot.name] = it }
            }
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            showSuccessToast = true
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

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = "Profile & Preferences",
                    subtitle = "Manage personal info & app reminder times",
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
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

                    // Avatar header
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EmeraldIconBox(
                            size = 80.dp,
                            cornerRadius = 24.dp,
                            containerColor = palette.accentSoft,
                            borderColor = palette.cardBorder,
                            glowColor = if (palette.isDark) palette.buttonGlow.copy(alpha = 0.45f) else palette.buttonGlow
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = fullName.ifBlank { "User" },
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
                                text = "Profile and reminder preferences saved successfully!",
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

                    // 1. Personal Details Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Personal Details",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.accent) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Email (Account ID)") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = palette.accent) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phone = it },
                            label = { Text("Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = dob,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Date of Birth") },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Default App Reminder Times Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "Default Reminder Times",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Global default notification hours for medicine slots",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        TimeSlot.entries.forEach { slot ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slot.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )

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

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Health Q&A Assessment Card
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Text(
                            text = "10-Question Health & Care Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Update your answers for schedule times, BP, diabetes, meditation, cancer support, habit recovery, or sleep.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onRetakeQuestionnaire,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = palette.accentSoft,
                                contentColor = palette.accent
                            )
                        ) {
                            Text(
                                text = "Update 10-Question Care Plan",
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Save Changes Button
                    EmeraldPrimaryButton(
                        text = "Save Profile & Preferences",
                        onClick = {
                            profileViewModel.updateProfile(
                                activity = context as? Activity,
                                fullName = fullName,
                                dob = dob,
                                phone = phone,
                                defaultTimes = defaultTimes.toMap()
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isSaving
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }

                // Phone Change OTP Verification Dialog
                if (uiState.isPhoneOtpPending) {
                    AlertDialog(
                        onDismissRequest = {
                            profileViewModel.cancelPhoneOtp()
                            enteredPhoneOtp = ""
                        },
                        title = {
                            Text(
                                text = "Verify New Phone Number",
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        },
                        text = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Enter the 6-digit verification code sent to your new phone number to confirm the update.",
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
                                    label = { Text("6-Digit OTP Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.NumberPassword,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        confirmButton = {
                            EmeraldPrimaryButton(
                                text = "Confirm & Update",
                                onClick = {
                                    if (enteredPhoneOtp.length == 6) {
                                        profileViewModel.submitPhoneChangeOtp(enteredPhoneOtp)
                                    }
                                },
                                enabled = enteredPhoneOtp.length == 6 && !uiState.isSaving,
                                height = 44.dp,
                                cornerRadius = 12.dp
                            )
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    profileViewModel.cancelPhoneOtp()
                                    enteredPhoneOtp = ""
                                }
                            ) {
                                Text("Cancel", color = palette.textSecondary)
                            }
                        },
                        shape = RoundedCornerShape(22.dp),
                        containerColor = palette.elevatedCard,
                        tonalElevation = 0.dp
                    )
                }

                LoadingOverlay(isLoading = uiState.isSaving)
            }
        }
    }
}
