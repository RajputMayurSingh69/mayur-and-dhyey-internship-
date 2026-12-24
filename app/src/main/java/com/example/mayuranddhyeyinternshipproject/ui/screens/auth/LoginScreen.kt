package com.example.mayuranddhyeyinternshipproject.ui.screens.auth

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.horizontalShake
import com.example.mayuranddhyeyinternshipproject.ui.motion.shimmerSheen
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalAnimationsActive
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateGlow
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMatePrimary
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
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
    var pendingVerifyDob by rememberSaveable { mutableStateOf("") }

    // Reusable Popup Dialog (Age Restriction / Invalid Contact Number)
    var popupTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var popupMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var activeDatePickerTarget by rememberSaveable { mutableStateOf<String?>(null) } // "SIGN_UP" | "PENDING_AGE"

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
    val confettiController = LocalConfettiController.current
    LaunchedEffect(uiState.isSuccess, uiState.isEmailVerificationPending) {
        if (uiState.isEmailVerificationPending) {
            confettiController?.burst()
            authViewModel.clearEmailVerificationPending()
            onNavigateToVerifyEmail()
        } else if (uiState.isSuccess) {
            confettiController?.burst()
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
                authViewModel.setErrorMessage(
                    AppLanguageManager.tr(
                        "Please fill in all details first to create an account.",
                        "खाता बनाने के लिए कृपया पहले सभी विवरण भरें।"
                    )
                )
            } else {
                // On Sign In tab, sign in with Google credential
                if (idToken != null) {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    authViewModel.signInWithGoogle(
                        credential = credential,
                        googleEmail = email,
                        googleName = name,
                        context = context
                    )
                } else {
                    account?.email?.let { unverifiedEmail ->
                        authViewModel.setErrorMessage(
                            AppLanguageManager.tr(
                                "Google account ($unverifiedEmail) selected. Please ensure Google Provider & Web Client ID are enabled in Firebase Console.",
                                "Google खाता ($unverifiedEmail) चुना गया है। कृपया जांचें कि Firebase Console में Google Provider और Web Client ID चालू हैं।"
                            )
                        )
                    } ?: run {
                        authViewModel.setErrorMessage(
                            AppLanguageManager.tr(
                                "Google Sign-In requires SHA-1 fingerprint configured in Firebase Console.",
                                "Google साइन-इन के लिए Firebase Console में SHA-1 फ़िंगरप्रिंट सेट होना आवश्यक है।"
                            )
                        )
                    }
                }
            }
        } catch (e: ApiException) {
            val msg = when (e.statusCode) {
                10 -> AppLanguageManager.tr(
                    "Google Sign-In error (code 10: Developer Error). Please ensure the device SHA-1 fingerprint is added in Firebase Console.",
                    "Google साइन-इन त्रुटि (कोड 10: डेवलपर त्रुटि)। कृपया Firebase Console में डिवाइस का SHA-1 फ़िंगरप्रिंट जोड़ें।"
                )
                12500 -> AppLanguageManager.tr(
                    "Google Sign-In error (code 12500). Please check Google Play Services on this device.",
                    "Google साइन-इन त्रुटि (कोड 12500)। कृपया इस डिवाइस पर Google Play Services जांचें।"
                )
                else -> e.localizedMessage ?: AppLanguageManager.tr(
                    "Google sign in failed (code ${e.statusCode}).",
                    "Google साइन-इन विफल रहा (कोड ${e.statusCode})।"
                )
            }
            authViewModel.setErrorMessage(msg)
        } catch (e: Exception) {
            authViewModel.setErrorMessage(
                e.localizedMessage ?: AppLanguageManager.tr(
                    "Google sign in was cancelled or failed.",
                    "Google साइन-इन रद्द कर दिया गया या विफल रहा।"
                )
            )
        }
    }

    fun startGoogleSignIn() {
        authViewModel.clearError()
        authViewModel.clearInfo()
        try {
            val webClientId = resolveGoogleWebClientId(context)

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
            authViewModel.setErrorMessage(
                AppLanguageManager.tr(
                    "Google Sign-In is unavailable on this device.",
                    "इस डिवाइस पर Google साइन-इन उपलब्ध नहीं है।"
                )
            )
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

    // DatePicker Dialog for DOB (Create Account or Pending Age Verification)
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
                            "PENDING_AGE" -> {
                                pendingVerifyDob = formattedDob
                            }
                            else -> {
                                signUpDob = formattedDob
                                dobError = dobErr
                                if (dobErr != null) {
                                    popupTitle = AppLanguageManager.tr("Age Restriction", "आयु सीमा")
                                    popupMessage = dobErr
                                }
                            }
                        }
                    }
                    showDatePicker = false
                    activeDatePickerTarget = null
                }) {
                    Text(tr("OK", "ठीक है"), color = palette.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    activeDatePickerTarget = null
                }) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Pop-up AlertDialog for Age Restriction (min age 13) or Invalid 10-digit Contact Number
    val activePopupMessage = uiState.ageRestrictionPopupMessage ?: popupMessage
    val activePopupTitle = if (uiState.ageRestrictionPopupMessage != null) {
        tr("Age Restriction (13+ Required)", "आयु सीमा (न्यूनतम 13 वर्ष आवश्यक)")
    } else {
        popupTitle ?: tr("Notice", "सूचना")
    }
    if (activePopupMessage != null) {
        AnimatedMedMateDialog(
            onDismissRequest = {
                popupTitle = null
                popupMessage = null
                authViewModel.dismissAgeRestrictionPopup()
            }
        ) {
            Text(
                text = activePopupTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = activePopupMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                EmeraldPrimaryButton(
                    text = tr("OK", "ठीक है"),
                    onClick = {
                        popupTitle = null
                        popupMessage = null
                        authViewModel.dismissAgeRestrictionPopup()
                    },
                    height = 42.dp,
                    cornerRadius = 12.dp
                )
            }
        }
    }

    // Age Verification Dialog when a Google/legacy account has no DOB saved yet
    if (uiState.pendingAgeVerificationProfile != null) {
        AnimatedMedMateDialog(
            onDismissRequest = {
                pendingVerifyDob = ""
                authViewModel.cancelPendingAgeVerification(context)
            }
        ) {
            Text(
                text = tr("Verify Your Age (13+)", "अपनी आयु सत्यापित करें (13+)"),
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
                        "You must be at least 13 years old to use MedMate. Please select your Date of Birth:",
                        "MedMate ऐप उपयोग करने के लिए आपकी उम्र कम से कम 13 वर्ष होनी चाहिए। कृपया अपनी जन्म तिथि चुनें:"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = pendingVerifyDob,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.dob_hint)) },
                        placeholder = { Text("YYYY-MM-DD") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                        trailingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = tr("Pick Date", "तारीख चुनें"), tint = palette.accent)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeDatePickerTarget = "PENDING_AGE" }
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    pendingVerifyDob = ""
                    authViewModel.cancelPendingAgeVerification(context)
                }) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                }
                EmeraldPrimaryButton(
                    text = tr("Continue", "आगे बढ़ें"),
                    onClick = {
                        if (pendingVerifyDob.isBlank()) {
                            popupTitle = AppLanguageManager.tr("Age Restriction", "आयु सीमा")
                            popupMessage = ValidationUtils.ageRestrictionMessage()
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
            }
        }
    }

    // 2C: Forgot Password Dialog
    if (showForgotPasswordDialog) {
        val normalizedForgotEmail = forgotEmail.trim().lowercase(java.util.Locale.ROOT)
        val isForgotEmailValid = ValidationUtils.validateEmail(forgotEmail.trim()) == null
        LaunchedEffect(showForgotPasswordDialog, normalizedForgotEmail) {
            if (isForgotEmailValid) {
                kotlinx.coroutines.delay(350L)
                authViewModel.syncPasswordResetQuota(forgotEmail, context)
            } else {
                authViewModel.syncPasswordResetQuota("", context)
            }
        }
        val quotaStatus = if (
            isForgotEmailValid &&
            uiState.forgotPasswordQuotaEmail == normalizedForgotEmail
        ) {
            uiState.forgotPasswordQuotaStatus
        } else {
            null
        }
        AnimatedMedMateDialog(
            onDismissRequest = {
                showForgotPasswordDialog = false
                authViewModel.clearForgotPasswordMessage()
            }
        ) {
            Text(
                text = tr("Reset Password", "पासवर्ड रीसेट करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column {
                Text(
                    text = tr(
                        "Enter your registered email address to receive a password reset link (1 use per 24 hours, max 5 per month).",
                        "पासवर्ड रीसेट लिंक पाने के लिए अपना पंजीकृत ईमेल पता दर्ज करें (24 घंटे में 1 बार, महीने में अधिकतम 5 बार)।"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = forgotEmail,
                    onValueChange = {
                        forgotEmail = it
                        if (uiState.forgotPasswordMessage != null || uiState.forgotPasswordError != null) {
                            authViewModel.clearForgotPasswordMessage()
                        }
                    },
                    label = { Text(tr("Email Address", "ईमेल पता")) },
                    placeholder = { Text("example@gmail.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isForgotEmailValid && (uiState.isCheckingForgotPasswordQuota || quotaStatus == null)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tr(
                            "Checking reset limit...",
                            "रीसेट सीमा जांची जा रही है..."
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                } else if (quotaStatus != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tr(
                            "Monthly resets left: ${quotaStatus.remainingThisMonth}/5 (resets to 0 on ${quotaStatus.nextResetMonthLabel})",
                            "इस महीने शेष रीसेट: ${quotaStatus.remainingThisMonth}/5 (${quotaStatus.nextResetMonthLabel} को 0 पर रीसेट होगा)"
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            color = if (quotaStatus.remainingThisMonth > 0) palette.textSecondary else errorText,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                val activeError = uiState.forgotPasswordError
                    ?: quotaStatus?.takeIf { !it.canRequestReset && uiState.forgotPasswordMessage == null }?.blockedReason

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

                activeError?.let { err ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            color = errorText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        showForgotPasswordDialog = false
                        authViewModel.clearForgotPasswordMessage()
                    }
                ) {
                    Text(tr("Close", "बंद करें"), color = palette.textSecondary)
                }
                EmeraldPrimaryButton(
                    text = tr("Send Reset Link", "रीसेट लिंक भेजें"),
                    onClick = {
                        if (forgotEmail.isNotBlank()) {
                            authViewModel.sendPasswordResetEmail(forgotEmail, context)
                        }
                    },
                    enabled = forgotEmail.isNotBlank() &&
                        !uiState.isForgotPasswordLoading &&
                        !uiState.isCheckingForgotPasswordQuota &&
                        (quotaStatus?.canRequestReset != false),
                    height = 44.dp,
                    cornerRadius = 12.dp
                )
            }
        }
    }

    // 2A: Phone OTP Verification Dialog
    if (uiState.isOtpPending) {
        AnimatedMedMateDialog(
            onDismissRequest = {
                authViewModel.cancelPhoneOtp()
                enteredOtpCode = ""
            }
        ) {
            Text(
                text = tr("Verify Phone Number", "फ़ोन नंबर सत्यापित करें"),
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
                        "Enter the 6-digit verification code sent to your phone number.",
                        "अपने फ़ोन नंबर पर भेजा गया 6 अंकों का सत्यापन कोड दर्ज करें।"
                    ),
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
                    label = { Text(tr("6-Digit Code", "6 अंकों का कोड")) },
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
                        text = if (otpResendCooldown > 0) {
                            tr("Resend code in ${otpResendCooldown}s", "${otpResendCooldown} सेकंड में कोड पुनः भेजें")
                        } else {
                            tr("Didn't receive code?", "कोड नहीं मिला?")
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary
                    )
                    if (otpResendCooldown == 0 && activity != null) {
                        TextButton(onClick = {
                            otpResendCooldown = 60
                            authViewModel.resendPhoneOtp(activity)
                        }) {
                            Text(tr("Resend", "पुनः भेजें"), fontWeight = FontWeight.Bold, color = palette.accent)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    authViewModel.cancelPhoneOtp()
                    enteredOtpCode = ""
                }) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textSecondary)
                }
                EmeraldPrimaryButton(
                    text = tr("Verify & Complete", "सत्यापित करें और पूरा करें"),
                    onClick = {
                        authViewModel.submitPhoneOtp(enteredOtpCode)
                    },
                    enabled = enteredOtpCode.length == 6 && !uiState.isLoading,
                    height = 44.dp,
                    cornerRadius = 12.dp
                )
            }
        }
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
            Spacer(modifier = Modifier.height(26.dp))

            // 1. Floating MedMate App Logo (84dp rounded 24dp inside 88dp frosted badge) + Breathing Emerald Aura
            val animateAmbient = LocalAnimationsActive.current && !LocalReducedMotion.current
            val auraScaleState = if (animateAmbient) {
                val auraInf = rememberInfiniteTransition(label = "loginAuraBreath")
                auraInf.animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.16f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3200, easing = EaseInOut),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "auraScale"
                )
            } else {
                remember { mutableStateOf(1f) }
            }
            val auraAlphaState = if (animateAmbient) {
                val auraAlphaInf = rememberInfiniteTransition(label = "loginAuraAlpha")
                auraAlphaInf.animateFloat(
                    initialValue = 0.65f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3200, easing = EaseInOut),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "auraAlpha"
                )
            } else {
                remember { mutableStateOf(0.8f) }
            }
            val floatYState = if (animateAmbient) {
                val floatInf = rememberInfiniteTransition(label = "loginLogoFloat")
                floatInf.animateFloat(
                    initialValue = 0f,
                    targetValue = -7f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3600, easing = EaseInOut),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "logoFloatY"
                )
            } else {
                remember { mutableStateOf(0f) }
            }
            val logoBadgeBrush = remember(palette.isDark) {
                Brush.linearGradient(
                    colors = if (palette.isDark) {
                        listOf(Color(0x4D0F766E), Color(0x2614B8A6))
                    } else {
                        listOf(Color(0xE6FFFFFF), Color(0xCCF0FDF9))
                    }
                )
            }

            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft radial emerald breathing aura (3200ms, graphicsLayer ONLY)
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            val s = auraScaleState.value
                            scaleX = s
                            scaleY = s
                            alpha = auraAlphaState.value
                        }
                        .drawWithCache {
                            val auraBrush = Brush.radialGradient(
                                colors = listOf(
                                    MedMateTeal.copy(alpha = if (palette.isDark) 0.34f else 0.30f),
                                    MedMateGlow.copy(alpha = if (palette.isDark) 0.16f else 0.18f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.minDimension / 2f
                            )
                            onDrawBehind { drawCircle(brush = auraBrush) }
                        }
                )

                // Floating frosted 88dp badge (26dp radius, 1.5dp #14B8A6 border) containing real 84dp logo
                Surface(
                    modifier = Modifier
                        .size(88.dp)
                        .graphicsLayer {
                            translationY = floatYState.value.dp.toPx()
                        },
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = 8.dp,
                    tonalElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(logoBadgeBrush, RoundedCornerShape(26.dp))
                            .border(1.5.dp, MedMateTeal, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.medmate_header_logo),
                            contentDescription = "MedMate",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Title & Subtitle with StaggeredReveal
            StaggeredReveal(index = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MedMate",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tr("Your daily medicine & wellness companion", "आपका दैनिक दवाई और स्वास्थ्य साथी"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Elastic Sliding Emerald Pill Segmented Toggle: [ Sign In ] [ Create Account ]
            StaggeredReveal(index = 1) {
                AuthSegmentedToggle(
                    options = listOf(
                        stringResource(R.string.sign_in),
                        tr("Create Account", "खाता बनाएं")
                    ),
                    selectedIndex = if (selectedTab == AuthTab.SIGN_IN) 0 else 1,
                    onSelect = { idx ->
                        selectedTab = if (idx == 0) AuthTab.SIGN_IN else AuthTab.CREATE_ACCOUNT
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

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

            var signInShakeTrigger by remember { mutableIntStateOf(0) }
            var signUpShakeTrigger by remember { mutableIntStateOf(0) }
            LaunchedEffect(uiState.errorMessage) {
                if (uiState.errorMessage != null) {
                    if (selectedTab == AuthTab.SIGN_IN) signInShakeTrigger += 1 else signUpShakeTrigger += 1
                }
            }

            val formSlidePx = with(LocalDensity.current) { 10.dp.roundToPx() }
            // Smooth AnimatedContent switch between Sign In and Create Account forms (fade + 10dp vertical slide)
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    (fadeIn(tween(260, easing = MedMateMotionSpecs.SmoothDecel)) +
                        slideInVertically(tween(280, easing = MedMateMotionSpecs.SmoothDecel)) { formSlidePx }) togetherWith
                        (fadeOut(tween(180)) +
                            slideOutVertically(tween(200)) { -formSlidePx })
                },
                label = "authFormSwitch"
            ) { activeTab ->
            Column(modifier = Modifier.fillMaxWidth()) {
            if (activeTab == AuthTab.SIGN_IN) {
                // ==================== SIGN IN FORM ====================
                val emailInteraction = remember { MutableInteractionSource() }
                val emailFocused by emailInteraction.collectIsFocusedAsState()
                val emailIconScale = rememberAuthIconScaleState(emailFocused)
                val passInteraction = remember { MutableInteractionSource() }
                val passFocused by passInteraction.collectIsFocusedAsState()
                val passIconScale = rememberAuthIconScaleState(passFocused)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalShake(signInShakeTrigger)
                ) {
                    OutlinedTextField(
                        value = signInEmail,
                        onValueChange = {
                            signInEmail = it
                            authViewModel.clearError()
                            authViewModel.clearInfo()
                        },
                        interactionSource = emailInteraction,
                        label = { Text(stringResource(R.string.email_hint)) },
                        placeholder = { Text("example@gmail.com") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.graphicsLayer {
                                    val s = emailIconScale.value
                                    scaleX = s
                                    scaleY = s
                                }
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        shape = RoundedCornerShape(18.dp),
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
                        interactionSource = passInteraction,
                        label = { Text(tr("Password", "पासवर्ड")) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.graphicsLayer {
                                    val s = passIconScale.value
                                    scaleX = s
                                    scaleY = s
                                }
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { signInPasswordVisible = !signInPasswordVisible }) {
                                Icon(
                                    imageVector = if (signInPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (signInPasswordVisible) {
                                        tr("Hide password", "पासवर्ड छुपाएं")
                                    } else {
                                        tr("Show password", "पासवर्ड दिखाएं")
                                    },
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
                                if (signInEmail.isNotBlank() && signInPassword.isNotBlank()) {
                                    authViewModel.signIn(signInEmail, signInPassword, context = context)
                                } else {
                                    signInShakeTrigger += 1
                                    MedMateToastController.show(
                                        AppLanguageManager.tr(
                                            "Please enter your email and password.",
                                            "कृपया अपना ईमेल और पासवर्ड दर्ज करें।"
                                        )
                                    )
                                }
                            }
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 2C: Forgot Password Link with subtle press scale + emerald tap glow
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = tr("Forgot password?", "पासवर्ड भूल गए?"),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.5.sp,
                            color = palette.accent,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .bouncyPress(pressedScale = 0.94f) {
                                forgotEmail = signInEmail
                                showForgotPasswordDialog = true
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                AuthPrimaryGradientButton(
                    text = stringResource(R.string.sign_in),
                    onClick = {
                        focusManager.clearFocus()
                        if (signInEmail.isBlank() || signInPassword.isBlank()) {
                            signInShakeTrigger += 1
                            MedMateToastController.show(
                                AppLanguageManager.tr(
                                    "Please enter your email and password.",
                                    "कृपया अपना ईमेल और पासवर्ड दर्ज करें।"
                                )
                            )
                        } else {
                            authViewModel.signIn(signInEmail, signInPassword, context = context)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading
                )
            } else {
                // ==================== CREATE ACCOUNT FORM ====================
                val nameInteraction = remember { MutableInteractionSource() }
                val nameFocused by nameInteraction.collectIsFocusedAsState()
                val nameIconScale = rememberAuthIconScaleState(nameFocused)
                val phoneInteraction = remember { MutableInteractionSource() }
                val phoneFocused by phoneInteraction.collectIsFocusedAsState()
                val phoneIconScale = rememberAuthIconScaleState(phoneFocused)
                val signUpEmailInteraction = remember { MutableInteractionSource() }
                val signUpEmailFocused by signUpEmailInteraction.collectIsFocusedAsState()
                val signUpEmailIconScale = rememberAuthIconScaleState(signUpEmailFocused)
                val signUpPassInteraction = remember { MutableInteractionSource() }
                val signUpPassFocused by signUpPassInteraction.collectIsFocusedAsState()
                val signUpPassIconScale = rememberAuthIconScaleState(signUpPassFocused)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalShake(signUpShakeTrigger)
                ) {
                // Full Name
                OutlinedTextField(
                    value = signUpFullName,
                    onValueChange = {
                        signUpFullName = it
                        nameError = null
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    interactionSource = nameInteraction,
                    label = { Text(stringResource(R.string.full_name_hint)) },
                    placeholder = { Text(tr("e.g. John Doe", "जैसे राहुल शर्मा")) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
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
                    supportingText = nameError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Date of Birth (Box overlay ensures tapping anywhere on the field opens DatePicker)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = signUpDob,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.dob_hint)) },
                        placeholder = { Text("YYYY-MM-DD") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.accent) },
                        trailingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = tr("Pick Date", "तारीख चुनें"), tint = palette.accent)
                        },
                        isError = dobError != null,
                        supportingText = dobError?.let { { Text(it, color = errorText) } },
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { activeDatePickerTarget = "SIGN_UP" }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Phone Number (strictly 10 digits)
                OutlinedTextField(
                    value = signUpPhone,
                    onValueChange = { rawInput ->
                        val digitsOnly = rawInput.filter { char -> char.isDigit() }
                        if (digitsOnly.length > 10) {
                            signUpPhone = digitsOnly.take(10)
                            phoneError = ValidationUtils.invalidPhoneMessage()
                            popupTitle = AppLanguageManager.tr("Invalid Number", "अमान्य नंबर")
                            popupMessage = ValidationUtils.invalidPhoneMessage()
                        } else {
                            signUpPhone = digitsOnly
                            phoneError = if (digitsOnly.length in 1..9) {
                                AppLanguageManager.tr(
                                    "Phone number must be 10 digits (${digitsOnly.length}/10)",
                                    "फ़ोन नंबर 10 अंकों का होना चाहिए (${digitsOnly.length}/10)"
                                )
                            } else {
                                null
                            }
                        }
                        authViewModel.clearError()
                        authViewModel.clearInfo()
                    },
                    interactionSource = phoneInteraction,
                    label = { Text(stringResource(R.string.phone_hint)) },
                    placeholder = { Text(tr("10 digit mobile number", "10 अंकों का मोबाइल नंबर")) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Phone,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.graphicsLayer {
                                val s = phoneIconScale.value
                                scaleX = s
                                scaleY = s
                            }
                        )
                    },
                    isError = phoneError != null,
                    supportingText = phoneError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(18.dp),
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
                    interactionSource = signUpEmailInteraction,
                    label = { Text(stringResource(R.string.email_hint)) },
                    placeholder = { Text("username@gmail.com") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.graphicsLayer {
                                val s = signUpEmailIconScale.value
                                scaleX = s
                                scaleY = s
                            }
                        )
                    },
                    isError = emailError != null,
                    supportingText = emailError?.let { { Text(it, color = errorText) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    shape = RoundedCornerShape(18.dp),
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
                    interactionSource = signUpPassInteraction,
                    label = { Text(stringResource(R.string.password_hint)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.graphicsLayer {
                                val s = signUpPassIconScale.value
                                scaleX = s
                                scaleY = s
                            }
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { signUpPasswordVisible = !signUpPasswordVisible }) {
                            Icon(
                                imageVector = if (signUpPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (signUpPasswordVisible) {
                                    tr("Hide password", "पासवर्ड छुपाएं")
                                } else {
                                    tr("Show password", "पासवर्ड दिखाएं")
                                },
                                tint = palette.textSecondary
                            )
                        }
                    },
                    visualTransformation = if (signUpPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError != null,
                    supportingText = {
                        Text(
                            text = passwordError ?: tr(
                                "Exactly 8 characters with letters & numbers",
                                "अक्षर और अंकों सहित ठीक 8 अक्षर"
                            ),
                            color = if (passwordError != null) errorText else palette.textSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Phase 2A: Button starts Phone OTP verification
                AuthPrimaryGradientButton(
                    text = tr("Verify Phone & Create Account", "फ़ोन सत्यापित करें और खाता बनाएं"),
                    onClick = {
                        focusManager.clearFocus()
                        var valid = true
                        if (signUpFullName.isBlank() || !signUpFullName.matches(Regex("^[a-zA-Z\\s]+$"))) {
                            nameError = AppLanguageManager.tr("Letters and spaces only.", "केवल अक्षर और स्पेस मान्य हैं।")
                            valid = false
                        }
                        val dobValidationErr = ValidationUtils.validateDateOfBirth(signUpDob)
                        if (dobValidationErr != null) {
                            dobError = dobValidationErr
                            popupTitle = AppLanguageManager.tr("Age Restriction", "आयु सीमा")
                            popupMessage = dobValidationErr
                            valid = false
                        }
                        val phoneValidationErr = ValidationUtils.validatePhone(signUpPhone)
                        if (phoneValidationErr != null) {
                            phoneError = phoneValidationErr
                            if (popupMessage == null) {
                                popupTitle = AppLanguageManager.tr("Invalid Number", "अमान्य नंबर")
                                popupMessage = phoneValidationErr
                            }
                            valid = false
                        }
                        if (!signUpEmail.matches(Regex("^[a-zA-Z0-9._%+-]+@gmail\\.com$"))) {
                            emailError = AppLanguageManager.tr("Must be a valid @gmail.com email.", "मान्य @gmail.com ईमेल होना आवश्यक है।")
                            valid = false
                        }
                        if (signUpPassword.length != 8 || !signUpPassword.any { it.isLetter() } || !signUpPassword.any { it.isDigit() }) {
                            passwordError = AppLanguageManager.tr(
                                "Exactly 8 chars containing letters and numbers.",
                                "अक्षर और अंकों सहित ठीक 8 अक्षर होने चाहिए।"
                            )
                            valid = false
                        }

                        if (!valid) {
                            signUpShakeTrigger += 1
                            MedMateToastController.show(
                                AppLanguageManager.tr(
                                    "Please check the highlighted fields.",
                                    "कृपया हाइलाइट की गई जानकारी जांचें।"
                                )
                            )
                        } else if (activity != null) {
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
            }
            }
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
                        text = tr("  OR  ", "  या  "),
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
                AuthGoogleButton(
                    text = tr("Continue with Google", "Google के साथ जारी रखें"),
                    onClick = { startGoogleSignIn() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        LoadingOverlay(isLoading = uiState.isLoading)
    }
}

@Composable
private fun rememberAuthIconScaleState(focused: Boolean) = animateFloatAsState(
    targetValue = if (focused && !LocalReducedMotion.current) 1.12f else 1f,
    animationSpec = tween(durationMillis = 280, easing = MedMateMotionSpecs.SmoothDecel),
    label = "authIconPop"
)

@Composable
private fun AuthSegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val palette = MedMateColors.current
    val pillBrush = remember { Brush.linearGradient(listOf(MedMatePrimary, MedMateTeal)) }
    val containerColor = if (palette.isDark) palette.card else Color.White
    val reducedMotion = LocalReducedMotion.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(1.dp, palette.cardBorder, CircleShape)
            .padding(5.dp)
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = if (reducedMotion) {
                tween(120)
            } else {
                tween(durationMillis = 420, easing = MedMateMotionSpecs.WaveOvershootEasing)
            },
            label = "authSegIndicator"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .background(pillBrush, CircleShape)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val active = index == selectedIndex
                val labelColor by animateColorAsState(
                    targetValue = if (active) Color.White else palette.textPrimary,
                    animationSpec = tween(durationMillis = 240, easing = MedMateMotionSpecs.SmoothDecel),
                    label = "authSegLabel_$index"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .bouncyPress(pressedScale = 0.96f, onPrimary = active, haptic = true) {
                            onSelect(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        ),
                        color = labelColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthPrimaryGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = MedMateColors.current
    val shape = remember { RoundedCornerShape(18.dp) }
    val brush = remember { Brush.linearGradient(listOf(MedMatePrimary, MedMateTeal)) }

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier
                        .background(brush, shape)
                        .shimmerSheen(enabled = true)
                } else {
                    Modifier.background(palette.inputBackground, shape)
                }
            )
            .bouncyPress(pressedScale = 0.96f, enabled = enabled, onPrimary = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
            ),
            color = if (enabled) Color.White else palette.textMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun AuthGoogleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MedMateColors.current
    val shape = remember { RoundedCornerShape(18.dp) }
    val containerColor = if (palette.isDark) palette.card else Color.White

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .bouncyPress(pressedScale = 0.96f, onPrimary = false, onClick = onClick),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, palette.cardBorder),
        shadowElevation = 1.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = "Google",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = palette.textPrimary,
                maxLines = 1
            )
        }
    }
}

private fun resolveGoogleWebClientId(context: Context): String {
    val appCtx = context.applicationContext
    return try {
        val resId = appCtx.resources.getIdentifier("default_web_client_id", "string", appCtx.packageName)
        if (resId != 0) appCtx.getString(resId) else null
    } catch (_: Exception) {
        null
    } ?: "93847664545-d6vj2485tfiiio2g8dqbapqatt09im73.apps.googleusercontent.com"
}
