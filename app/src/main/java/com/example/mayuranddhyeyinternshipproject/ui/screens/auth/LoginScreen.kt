package com.example.mayuranddhyeyinternshipproject.ui.screens.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AuthTab {
    SIGN_IN,
    CREATE_ACCOUNT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    initialTab: AuthTab = AuthTab.SIGN_IN,
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToVerifyEmail: () -> Unit = {},
    onNavigateToHome: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val activity = context as? Activity

    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }

    // Sign In Fields
    var signInEmail by rememberSaveable { mutableStateOf("") }
    var signInPassword by rememberSaveable { mutableStateOf("") }
    var signInPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var signInDob by rememberSaveable { mutableStateOf("") }
    var signInDobError by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingVerifyDob by rememberSaveable { mutableStateOf("") }

    // Reusable Popup Dialog (Age Restriction / Invalid Contact Number)
    var popupTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var popupMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var activeDatePickerTarget by rememberSaveable { mutableStateOf<String?>(null) } // "SIGN_IN" | "SIGN_UP" | "PENDING_AGE"

    // Forgot Password Dialog State (Phase 2C)
    var showForgotPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var forgotEmail by rememberSaveable { mutableStateOf("") }

    // Phone OTP Dialog State (Phase 2A)
    var enteredOtpCode by rememberSaveable { mutableStateOf("") }
    var otpResendCooldown by remember { mutableIntStateOf(60) }

    // Sign Up Fields
    var signUpFullName by rememberSaveable { mutableStateOf("") }
    var signUpDob by rememberSaveable { mutableStateOf("") }
    var signUpPhone by rememberSaveable { mutableStateOf("") }
    var signUpEmail by rememberSaveable { mutableStateOf("") }
    var signUpPassword by rememberSaveable { mutableStateOf("") }
    var signUpPasswordVisible by rememberSaveable { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // Sign Up Validation Errors
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var dobError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }

    // OTP Resend Cooldown Countdown
    LaunchedEffect(uiState.isOtpPending, otpResendCooldown) {
        if (uiState.isOtpPending && otpResendCooldown > 0) {
            delay(1000L)
            otpResendCooldown -= 1
        }
    }

    // Automatic tab switching and field pre-filling based on ViewModel state
    LaunchedEffect(uiState.switchToTab, uiState.prefillEmail, uiState.prefillName) {
        uiState.switchToTab?.let { targetTab ->
            selectedTab = targetTab
            uiState.prefillEmail?.let { email ->
                if (targetTab == AuthTab.SIGN_IN) {
                    signInEmail = email
                } else {
                    signUpEmail = email
                    emailError = null
                }
            }
            uiState.prefillName?.let { name ->
                if (name.isNotBlank()) {
                    signUpFullName = name
                    nameError = null
                }
            }
            authViewModel.clearTabSwitch()
        }
    }

    // Navigation on Success or Email Verification Required
    LaunchedEffect(uiState.isSuccess, uiState.isEmailVerificationPending) {
        if (uiState.isEmailVerificationPending) {
            onNavigateToVerifyEmail()
        } else if (uiState.isSuccess) {
            authViewModel.resetState()
            onNavigateToHome()
        }
    }

    // Google Sign-In Activity Result Launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            val email = account?.email ?: ""
            val name = account?.displayName ?: ""

            if (selectedTab == AuthTab.CREATE_ACCOUNT) {
                // On Create Account tab, direct Google login is NOT allowed.
                // Prefill email and name if available, and prompt user to fill all required details first.
                if (email.isNotBlank()) {
                    signUpEmail = email
                    emailError = null
                }
                if (name.isNotBlank()) {
                    signUpFullName = name
                    nameError = null
                }
                authViewModel.setErrorMessage("Please fill in all details first to create an account.")
            } else {
                // On Sign In tab, sign in with Google credential
                if (idToken != null) {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    authViewModel.signInWithGoogle(
                        credential = credential,
                        googleEmail = email,
                        googleName = name,
                        enteredDob = signInDob,
                        context = context
                    )
                } else {
                    account?.email?.let { unverifiedEmail ->
                        authViewModel.setErrorMessage("Google account ($unverifiedEmail) selected. Please ensure Google Provider & Web Client ID are enabled in Firebase Console.")
                    } ?: run {
                        authViewModel.setErrorMessage("Google Sign-In requires SHA-1 fingerprint configured in Firebase Console.")
                    }
                }
            }
        } catch (e: ApiException) {
            val msg = when (e.statusCode) {
                10 -> "Google Sign-In error (code 10: Developer Error). Please ensure the device SHA-1 fingerprint is added in Firebase Console."
                12500 -> "Google Sign-In error (code 12500). Please check Google Play Services on this device."
                else -> e.localizedMessage ?: "Google sign in failed (code ${e.statusCode})."
            }
            authViewModel.setErrorMessage(msg)
        } catch (e: Exception) {
            authViewModel.setErrorMessage(e.localizedMessage ?: "Google sign in was cancelled or failed.")
        }
    }

    fun startGoogleSignIn() {
        authViewModel.clearError()
        authViewModel.clearInfo()
        if (signInDob.isNotBlank()) {
            val dobCheck = ValidationUtils.validateDateOfBirth(signInDob)
            if (dobCheck != null) {
                signInDobError = dobCheck
                popupTitle = "Age Restriction"
                popupMessage = ValidationUtils.AGE_RESTRICTION_MESSAGE
                return
            }
        }
        try {
            val webClientId = try {
                val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
                if (resId != 0) context.getString(resId) else null
            } catch (e: Exception) {
                null
            } ?: "93847664545-d6vj2485tfiiio2g8dqbapqatt09im73.apps.googleusercontent.com"

            val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()

            if (!webClientId.isNullOrBlank()) {
                gsoBuilder.requestIdToken(webClientId)
            }

            val client = GoogleSignIn.getClient(context, gsoBuilder.build())
            client.signOut().addOnCompleteListener {
                googleSignInLauncher.launch(client.signInIntent)
            }
        } catch (e: Exception) {
            authViewModel.setErrorMessage("Google Sign-In is unavailable on this device.")
        }
    }

    val palette = MedMateColors.current
    val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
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

    // DatePicker Dialog for DOB (Sign In, Create Account, or Pending Age Verification)
    if (showDatePicker || activeDatePickerTarget != null) {
        val target = activeDatePickerTarget ?: "SIGN_UP"
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
                activeDatePickerTarget = null
            },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val formattedDob = sdf.format(Date(millis))
                        val dobErr = ValidationUtils.validateDateOfBirth(formattedDob)
                        when (target) {
                            "SIGN_IN" -> {
                                signInDob = formattedDob
                                signInDobError = dobErr
                                if (dobErr != null) {
                                    popupTitle = "Age Restriction"
                                    popupMessage = dobErr
                                }
                            }
                            "PENDING_AGE" -> {
                                pendingVerifyDob = formattedDob
                            }
                            else -> {
                                signUpDob = formattedDob
                                dobError = dobErr
                                if (dobErr != null) {
                                    popupTitle = "Age Restriction"
                                    popupMessage = dobErr
                                }
                            }
                        }
                    }
                    showDatePicker = false
                    activeDatePickerTarget = null
                }) {
                    Text("OK", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    activeDatePickerTarget = null
                }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Pop-up AlertDialog for Age Restriction (min age 13) or Invalid 10-digit Contact Number
    val activePopupMessage = uiState.ageRestrictionPopupMessage ?: popupMessage
    val activePopupTitle = if (uiState.ageRestrictionPopupMessage != null) {
        "Age Restriction (13+ Required)"
    } else {
        popupTitle ?: "Notice"
    }
    if (activePopupMessage != null) {
        AlertDialog(
            onDismissRequest = {
                popupTitle = null
                popupMessage = null
                authViewModel.dismissAgeRestrictionPopup()
            },
            title = {
                Text(
                    text = activePopupTitle,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = activePopupMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                EmeraldPrimaryButton(
                    text = "OK",
                    onClick = {
                        popupTitle = null
                        popupMessage = null
                        authViewModel.dismissAgeRestrictionPopup()
                    },
                    height = 42.dp,
                    cornerRadius = 12.dp
                )
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    // Age Verification Dialog when a Google/legacy account has no DOB saved yet
    if (uiState.pendingAgeVerificationProfile != null) {
        AlertDialog(
            onDismissRequest = {
                pendingVerifyDob = ""
                authViewModel.cancelPendingAgeVerification(context)
            },
            title = {
                Text(
                    text = "Verify Your Age (13+)",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "MedMate app use karne ke liye minimum age 13 honi chahiye. Kripya apni Date of Birth select karein:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pendingVerifyDob,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.dob_hint)) },
                        placeholder = { Text("YYYY-MM-DD") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                        trailingIcon = {
                            IconButton(onClick = { activeDatePickerTarget = "PENDING_AGE" }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date", tint = palette.accent)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeDatePickerTarget = "PENDING_AGE" }
                    )
                }
            },
            confirmButton = {
                EmeraldPrimaryButton(
                    text = "Continue",
                    onClick = {
                        if (pendingVerifyDob.isBlank()) {
                            popupTitle = "Age Restriction"
                            popupMessage = ValidationUtils.AGE_RESTRICTION_MESSAGE
                        } else {
                            val dobToCheck = pendingVerifyDob
                            pendingVerifyDob = ""
                            authViewModel.submitPendingAgeVerification(dobToCheck, context)
                        }
                    },
                    enabled = !uiState.isLoading,
                    height = 44.dp,
                    cornerRadius = 12.dp
                )
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingVerifyDob = ""
                    authViewModel.cancelPendingAgeVerification(context)
                }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    // 2C: Forgot Password Dialog
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                authViewModel.clearForgotPasswordMessage()
            },
            title = {
                Text(
                    text = "Reset Password",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter your registered email address to receive a password reset link.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("example@gmail.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    uiState.forgotPasswordMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            },
            confirmButton = {
                EmeraldPrimaryButton(
                    text = "Send Reset Link",
                    onClick = {
                        if (forgotEmail.isNotBlank()) {
                            authViewModel.sendPasswordResetEmail(forgotEmail)
                        }
                    },
                    enabled = forgotEmail.isNotBlank() && !uiState.isForgotPasswordLoading,
                    height = 44.dp,
                    cornerRadius = 12.dp
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        authViewModel.clearForgotPasswordMessage()
                    }
                ) {
                    Text("Close", color = palette.textSecondary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    // 2A: Phone OTP Verification Dialog
    if (uiState.isOtpPending) {
        AlertDialog(
            onDismissRequest = {
                authViewModel.cancelPhoneOtp()
                enteredOtpCode = ""
            },
            title = {
                Text(
                    text = "Verify Phone Number",
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Enter the 6-digit verification code sent to your phone number.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = enteredOtpCode,
                        onValueChange = {
                            if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                enteredOtpCode = it
                            }
                        },
                        label = { Text("6-Digit Code") },
                        placeholder = { Text("123456") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (otpResendCooldown > 0) "Resend code in ${otpResendCooldown}s" else "Didn't receive code?",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textSecondary
                        )
                        if (otpResendCooldown == 0 && activity != null) {
                            TextButton(onClick = {
                                otpResendCooldown = 60
                                authViewModel.resendPhoneOtp(activity)
                            }) {
                                Text("Resend", fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                EmeraldPrimaryButton(
                    text = "Verify & Complete",
                    onClick = {
                        authViewModel.submitPhoneOtp(enteredOtpCode)
                    },
                    enabled = enteredOtpCode.length == 6 && !uiState.isLoading,
                    height = 44.dp,
                    cornerRadius = 12.dp
                )
            },
            dismissButton = {
                TextButton(onClick = {
                    authViewModel.cancelPhoneOtp()
                    enteredOtpCode = ""
                }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    EmeraldScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // MedMate Logo Header
            EmeraldIconBox(
                size = 72.dp,
                cornerRadius = 22.dp,
                containerColor = palette.accentSoft,
                borderColor = palette.cardBorder,
                glowColor = palette.buttonGlow.copy(alpha = 0.45f)
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "MedMate",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = palette.textPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Your daily medicine & wellness companion",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Tab-like Segmented Bar: [ Sign In ] [ Create Account ]
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Sign In Tab
                    val signInSelected = selectedTab == AuthTab.SIGN_IN
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (signInSelected) {
                                    Modifier.background(palette.primaryButtonBrush)
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            )
                            .clickable {
                                selectedTab = AuthTab.SIGN_IN
                                authViewModel.clearError()
                                authViewModel.clearInfo()
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (signInSelected) palette.primaryButtonText else palette.textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Create Account Tab
                    val createSelected = selectedTab == AuthTab.CREATE_ACCOUNT
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (createSelected) {
                                    Modifier.background(palette.primaryButtonBrush)
                                } else {
                                    Modifier.background(Color.Transparent)
                                }
                            )
                            .clickable {
                                selectedTab = AuthTab.CREATE_ACCOUNT
                                authViewModel.clearError()
                                authViewModel.clearInfo()
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Create Account",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (createSelected) palette.primaryButtonText else palette.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Error Banner (Red)
            AnimatedVisibility(
                visible = uiState.errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.errorMessage?.let { error ->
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

            // Info / Guidance Banner
            AnimatedVisibility(
                visible = uiState.infoMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.infoMessage?.let { info ->
                    EmeraldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        containerColor = palette.accentSoft,
                        borderColor = palette.cardBorder,
                        showGlow = false,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // FORM CONTENT BASED ON SELECTED TAB
            if (selectedTab == AuthTab.SIGN_IN) {
                // ==================== SIGN IN FORM ====================
                OutlinedTextField(
                    value = signInEmail,
                    onValueChange = {
                        signInEmail = it
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text(stringResource(R.string.email_hint)) },
                    placeholder = { Text("example@gmail.com") },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null, tint = palette.accent)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = signInPassword,
                    onValueChange = {
                        signInPassword = it
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = palette.accent)
                    },
                    trailingIcon = {
                        IconButton(onClick = { signInPasswordVisible = !signInPasswordVisible }) {
                            Icon(
                                imageVector = if (signInPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (signInPasswordVisible) "Hide password" else "Show password",
                                tint = palette.textSecondary
                            )
                        }
                    },
                    visualTransformation = if (signInPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            val dobCheck = ValidationUtils.validateDateOfBirth(signInDob)
                            if (signInDob.isBlank() || dobCheck != null) {
                                signInDobError = dobCheck ?: "Please select your Date of Birth (minimum age 13)."
                                popupTitle = "Age Restriction"
                                popupMessage = ValidationUtils.AGE_RESTRICTION_MESSAGE
                            } else if (signInEmail.isNotBlank() && signInPassword.isNotBlank()) {
                                authViewModel.signIn(signInEmail, signInPassword, enteredDob = signInDob, context = context)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Date of Birth (Age verification >= 13 required at login)
                OutlinedTextField(
                    value = signInDob,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.dob_hint)) },
                    placeholder = { Text("Select DOB (Minimum age 13)") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                    trailingIcon = {
                        IconButton(onClick = { activeDatePickerTarget = "SIGN_IN" }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date", tint = palette.accent)
                        }
                    },
                    isError = signInDobError != null,
                    supportingText = signInDobError?.let { { Text(it, color = errorText) } },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeDatePickerTarget = "SIGN_IN" }
                )

                // 2C: Forgot Password Link
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        forgotEmail = signInEmail
                        showForgotPasswordDialog = true
                    }) {
                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                EmeraldPrimaryButton(
                    text = stringResource(R.string.sign_in),
                    onClick = {
                        focusManager.clearFocus()
                        val dobCheck = ValidationUtils.validateDateOfBirth(signInDob)
                        if (signInDob.isBlank() || dobCheck != null) {
                            signInDobError = dobCheck ?: "Please select your Date of Birth (minimum age 13)."
                            popupTitle = "Age Restriction"
                            popupMessage = ValidationUtils.AGE_RESTRICTION_MESSAGE
                        } else {
                            signInDobError = null
                            authViewModel.signIn(signInEmail, signInPassword, enteredDob = signInDob, context = context)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = signInEmail.isNotBlank() && signInPassword.isNotBlank() && !uiState.isLoading
                )
            } else {
                // ==================== CREATE ACCOUNT FORM ====================
                // Full Name
                OutlinedTextField(
                    value = signUpFullName,
                    onValueChange = {
                        signUpFullName = it
                        nameError = null
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text(stringResource(R.string.full_name_hint)) },
                    placeholder = { Text("e.g. John Doe") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = palette.accent) },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Date of Birth
                OutlinedTextField(
                    value = signUpDob,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.dob_hint)) },
                    placeholder = { Text("YYYY-MM-DD") },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                    trailingIcon = {
                        IconButton(onClick = { activeDatePickerTarget = "SIGN_UP" }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date", tint = palette.accent)
                        }
                    },
                    isError = dobError != null,
                    supportingText = dobError?.let { { Text(it, color = errorText) } },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeDatePickerTarget = "SIGN_UP" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Phone Number (strictly 10 digits)
                OutlinedTextField(
                    value = signUpPhone,
                    onValueChange = { rawInput ->
                        val digitsOnly = rawInput.filter { char -> char.isDigit() }
                        if (digitsOnly.length > 10) {
                            signUpPhone = digitsOnly.take(10)
                            phoneError = ValidationUtils.INVALID_PHONE_MESSAGE
                            popupTitle = "Invalid Number"
                            popupMessage = ValidationUtils.INVALID_PHONE_MESSAGE
                        } else {
                            signUpPhone = digitsOnly
                            phoneError = if (digitsOnly.length in 1..9) {
                                "Phone number must be 10 digits (${digitsOnly.length}/10)"
                            } else {
                                null
                            }
                        }
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text(stringResource(R.string.phone_hint)) },
                    placeholder = { Text("10 digit mobile number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = palette.accent) },
                    isError = phoneError != null,
                    supportingText = phoneError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Email
                OutlinedTextField(
                    value = signUpEmail,
                    onValueChange = {
                        signUpEmail = it
                        emailError = null
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text(stringResource(R.string.email_hint)) },
                    placeholder = { Text("username@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = palette.accent) },
                    isError = emailError != null,
                    supportingText = emailError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Password
                OutlinedTextField(
                    value = signUpPassword,
                    onValueChange = {
                        signUpPassword = it
                        passwordError = null
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    label = { Text(stringResource(R.string.password_hint)) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = palette.accent) },
                    trailingIcon = {
                        IconButton(onClick = { signUpPasswordVisible = !signUpPasswordVisible }) {
                            Icon(
                                imageVector = if (signUpPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (signUpPasswordVisible) "Hide password" else "Show password",
                                tint = palette.textSecondary
                            )
                        }
                    },
                    visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError != null,
                    supportingText = {
                        Text(
                            text = passwordError ?: "Exactly 8 characters with letters & numbers",
                            color = if (passwordError != null) errorText else palette.textSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Phase 2A: Button starts Phone OTP verification
                EmeraldPrimaryButton(
                    text = "Verify Phone & Create Account",
                    onClick = {
                        focusManager.clearFocus()
                        var valid = true
                        if (signUpFullName.isBlank() || !signUpFullName.matches(Regex("^[a-zA-Z\\s]+$"))) {
                            nameError = "Letters and spaces only."
                            valid = false
                        }
                        val dobValidationErr = ValidationUtils.validateDateOfBirth(signUpDob)
                        if (dobValidationErr != null) {
                            dobError = dobValidationErr
                            popupTitle = "Age Restriction"
                            popupMessage = dobValidationErr
                            valid = false
                        }
                        val phoneValidationErr = ValidationUtils.validatePhone(signUpPhone)
                        if (phoneValidationErr != null) {
                            phoneError = phoneValidationErr
                            if (popupMessage == null) {
                                popupTitle = "Invalid Number"
                                popupMessage = phoneValidationErr
                            }
                            valid = false
                        }
                        if (!signUpEmail.matches(Regex("^[a-zA-Z0-9._%+-]+@gmail\\.com$"))) {
                            emailError = "Must be a valid @gmail.com email."
                            valid = false
                        }
                        if (signUpPassword.length != 8 || !signUpPassword.any { it.isLetter() } || !signUpPassword.any { it.isDigit() }) {
                            passwordError = "Exactly 8 chars containing letters and numbers."
                            valid = false
                        }

                        if (valid && activity != null) {
                            otpResendCooldown = 60
                            authViewModel.startSignUpWithPhoneOtp(
                                activity = activity,
                                fullName = signUpFullName,
                                dob = signUpDob,
                                phone = signUpPhone,
                                email = signUpEmail,
                                pass = signUpPassword
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                )
            }

            // Google Sign-In is only available on the Sign In tab
            if (selectedTab == AuthTab.SIGN_IN) {
                // ==================== "OR" DIVIDER ====================
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = palette.cardBorder)
                    Text(
                        text = "  OR  ",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.textMuted
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = palette.cardBorder)
                }
                Spacer(modifier = Modifier.height(18.dp))

                // ==================== CONTINUE WITH GOOGLE BUTTON ====================
                OutlinedButton(
                    onClick = { startGoogleSignIn() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.card
                    ),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_google_logo),
                        contentDescription = "Google Logo",
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        LoadingOverlay(isLoading = uiState.isLoading)
    }
}
