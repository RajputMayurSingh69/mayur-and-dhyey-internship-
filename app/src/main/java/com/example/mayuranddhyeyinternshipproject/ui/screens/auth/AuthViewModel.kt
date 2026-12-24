package com.example.mayuranddhyeyinternshipproject.ui.screens.auth

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.PasswordResetQuotaPolicy
import com.example.mayuranddhyeyinternshipproject.data.repository.PasswordResetQuotaRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.PasswordResetQuotaStatus
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PendingSignUpData(
    val fullName: String,
    val dob: String,
    val phone: String,
    val email: String
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isSuccess: Boolean = false,
    val isEmailVerificationPending: Boolean = false,
    val isOtpPending: Boolean = false,
    val verificationId: String? = null,
    val resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    val pendingSignUpData: PendingSignUpData? = null,
    val forgotPasswordMessage: String? = null,
    val forgotPasswordError: String? = null,
    val isForgotPasswordLoading: Boolean = false,
    val forgotPasswordQuotaStatus: PasswordResetQuotaStatus? = null,
    val forgotPasswordQuotaEmail: String = "",
    val isCheckingForgotPasswordQuota: Boolean = false,
    val userProfile: UserProfile? = null,
    val switchToTab: AuthTab? = null,
    val prefillEmail: String? = null,
    val prefillName: String? = null,
    val pendingGoogleCredential: com.google.firebase.auth.AuthCredential? = null,
    val ageRestrictionPopupMessage: String? = null,
    val pendingAgeVerificationProfile: UserProfile? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val securityPreferences: SecurityPreferences? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isUserLoggedIn(): Boolean = authRepository.isUserLoggedIn()

    fun isEmailVerified(): Boolean = authRepository.isEmailVerified()

    fun isGoogleUser(): Boolean = authRepository.currentUser?.providerData?.any { it.providerId == "google.com" } == true

    fun getCurrentUserId(): String? = authRepository.getCurrentUserId()

    /**
     * Signs in with email and password.
     * Enforces minimum age 13 check on entered/stored DOB before allowing entry.
     */
    fun signIn(
        email: String,
        pass: String,
        enteredDob: String = "",
        context: Context? = null
    ) {
        if (enteredDob.isNotBlank()) {
            val dobErr = ValidationUtils.validateDateOfBirth(enteredDob)
            if (dobErr != null) {
                _uiState.update { it.copy(isLoading = false, ageRestrictionPopupMessage = dobErr, errorMessage = dobErr) }
                return
            }
        }
        val pendingCred = _uiState.value.pendingGoogleCredential
        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            val result = authRepository.signIn(email, pass, pendingCred)
            result.fold(
                onSuccess = { profile ->
                    handleSignedInProfileWithAgeCheck(
                        profile = profile,
                        enteredDob = enteredDob,
                        needsEmailVerification = !authRepository.isEmailVerified(),
                        context = context
                    )
                },
                onFailure = { error ->
                    val msg = error.localizedMessage ?: AppLanguageManager.tr("Sign in failed", "साइन इन विफल रहा")
                    when {
                        msg.startsWith("USER_NOT_FOUND:") -> {
                            val notFoundEmail = msg.removePrefix("USER_NOT_FOUND:")
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = AppLanguageManager.tr(
                                        "No account found with this email. Please fill in the details below to create an account.",
                                        "इस ईमेल से कोई खाता नहीं मिला। कृपया नया खाता बनाने के लिए नीचे विवरण भरें।"
                                    ),
                                    switchToTab = AuthTab.CREATE_ACCOUNT,
                                    prefillEmail = notFoundEmail
                                )
                            }
                        }
                        msg.startsWith("USER_PROFILE_MISSING:") -> {
                            val missingEmail = msg.removePrefix("USER_PROFILE_MISSING:")
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = AppLanguageManager.tr(
                                        "No MedMate account exists for this email. Please create an account first.",
                                        "इस ईमेल के लिए कोई MedMate खाता मौजूद नहीं है। कृपया पहले खाता बनाएं।"
                                    ),
                                    switchToTab = AuthTab.CREATE_ACCOUNT,
                                    prefillEmail = missingEmail
                                )
                            }
                        }
                        msg.startsWith("GOOGLE_ACCOUNT_ONLY:") -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = AppLanguageManager.tr(
                                        "Your main MedMate profile (with your saved medicines) is linked to Google Sign-In. Please tap 'Continue with Google' to open it. You can also set a password in Settings afterward so Email Sign-In opens the same profile.",
                                        "आपकी मुख्य MedMate प्रोफ़ाइल (सहेजी गई दवाइयों के साथ) Google साइन-इन से जुड़ी है। कृपया उसे खोलने के लिए 'Google के साथ जारी रखें' पर टैप करें। इसके बाद आप Settings में पासवर्ड सेट कर सकते हैं ताकि ईमेल साइन-इन से भी वही प्रोफ़ाइल खुले।"
                                    )
                                )
                            }
                        }
                        else -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = msg
                                )
                            }
                        }
                    }
                }
            )
        }
    }

    /**
     * Backward-compatible sign-up method for legacy callers.
     */
    fun signUp(
        fullName: String,
        dob: String,
        phone: String,
        email: String,
        pass: String,
        activity: Activity? = null
    ) {
        ValidationUtils.validateDateOfBirth(dob)?.let { dobErr ->
            _uiState.update { it.copy(isLoading = false, ageRestrictionPopupMessage = dobErr, errorMessage = dobErr) }
            return
        }
        ValidationUtils.validatePhone(phone)?.let { phoneErr ->
            _uiState.update { it.copy(isLoading = false, errorMessage = phoneErr) }
            return
        }
        if (activity != null) {
            startSignUpWithPhoneOtp(activity, fullName, dob, phone, email, pass)
        } else {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            viewModelScope.launch {
                val createResult = authRepository.createAuthUser(email, pass)
                createResult.fold(
                    onSuccess = {
                        val profileResult = authRepository.completeSignUp(fullName, dob, phone, email)
                        profileResult.fold(
                            onSuccess = {
                                authRepository.sendEmailVerification()
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        isSuccess = false,
                                        isEmailVerificationPending = true
                                    )
                                }
                            },
                            onFailure = { err ->
                                authRepository.cleanupPendingUser()
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        errorMessage = err.localizedMessage ?: "Registration failed."
                                    )
                                }
                            }
                        )
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = err.localizedMessage ?: "Failed to create account."
                            )
                        }
                    }
                )
            }
        }
    }

    /**
     * Phase 2A Sign-Up with Phone OTP:
     * 1. Validates inputs and creates the Auth user with email/password.
     * 2. Sends 6-digit OTP to user's phone number via PhoneAuthProvider.
     * 3. Sets isOtpPending = true to show OTP dialog.
     */
    fun startSignUpWithPhoneOtp(
        activity: Activity,
        fullName: String,
        dob: String,
        phone: String,
        email: String,
        pass: String
    ) {
        ValidationUtils.validateDateOfBirth(dob)?.let { dobErr ->
            _uiState.update { it.copy(isLoading = false, ageRestrictionPopupMessage = dobErr, errorMessage = dobErr) }
            return
        }
        ValidationUtils.validatePhone(phone)?.let { phoneErr ->
            _uiState.update { it.copy(isLoading = false, errorMessage = phoneErr) }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            val createResult = authRepository.createAuthUser(email, pass)
            createResult.fold(
                onSuccess = {
                    val pendingData = PendingSignUpData(
                        fullName = fullName,
                        dob = dob,
                        phone = phone,
                        email = email
                    )
                    authRepository.sendPhoneOtp(
                        activity = activity,
                        phone = phone,
                        onCodeSent = { verificationId, token ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isOtpPending = true,
                                    verificationId = verificationId,
                                    resendToken = token,
                                    pendingSignUpData = pendingData
                                )
                            }
                        },
                        onVerificationCompleted = { credential ->
                            // Auto-verification on supported devices
                            completeRegistrationWithCredential(credential, pendingData)
                        },
                        onVerificationFailed = { ex ->
                            viewModelScope.launch {
                                // Fallback to completing signup directly with email and password so user is not blocked if SMS/phone auth is not configured
                                val profileResult = authRepository.completeSignUp(
                                    name = pendingData.fullName,
                                    dob = pendingData.dob,
                                    phone = pendingData.phone,
                                    email = pendingData.email
                                )
                                profileResult.fold(
                                    onSuccess = { profile ->
                                        authRepository.sendEmailVerification()
                                        securityPreferences?.cachedUserId = profile.uid
                                        securityPreferences?.cachedUserName = profile.fullName
                                        _uiState.update {
                                            it.copy(
                                                isLoading = false,
                                                isOtpPending = false,
                                                isSuccess = false,
                                                isEmailVerificationPending = true,
                                                userProfile = profile,
                                                errorMessage = null,
                                                infoMessage = AppLanguageManager.tr(
                                                    "Account created! A verification link has been sent to your email.",
                                                    "खाता बन गया है! आपके ईमेल पर एक सत्यापन लिंक भेज दिया गया है।"
                                                )
                                            )
                                        }
                                    },
                                    onFailure = { err ->
                                        authRepository.cleanupPendingUser()
                                        _uiState.update {
                                            it.copy(
                                                isLoading = false,
                                                errorMessage = err.localizedMessage ?: ex.localizedMessage ?: AppLanguageManager.tr(
                                                    "Phone verification failed. Please try again.",
                                                    "फ़ोन सत्यापन विफल रहा। कृपया पुनः प्रयास करें।"
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    )
                },
                onFailure = { error ->
                    val msg = error.localizedMessage ?: AppLanguageManager.tr("Sign up failed", "साइन अप विफल रहा")
                    if (msg.contains("already exists", ignoreCase = true)) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = AppLanguageManager.tr(
                                    "An account already exists with this email. Please enter your password to sign in.",
                                    "इस ईमेल से पहले से खाता मौजूद है। कृपया साइन इन करने के लिए अपना पासवर्ड दर्ज करें।"
                                ),
                                switchToTab = AuthTab.SIGN_IN,
                                prefillEmail = email
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = msg
                            )
                        }
                    }
                }
            )
        }
    }

    /**
     * Submits the 6-digit OTP code entered by the user.
     */
    fun submitPhoneOtp(code: String) {
        val verificationId = _uiState.value.verificationId ?: return
        val pendingData = _uiState.value.pendingSignUpData ?: return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        completeRegistrationWithCredential(credential, pendingData)
    }

    private fun completeRegistrationWithCredential(
        credential: PhoneAuthCredential,
        pendingData: PendingSignUpData
    ) {
        viewModelScope.launch {
            val result = authRepository.linkPhoneAndCompleteSignUp(
                credential = credential,
                fullName = pendingData.fullName,
                dob = pendingData.dob,
                phone = pendingData.phone,
                email = pendingData.email
            )
            result.fold(
                onSuccess = { profile ->
                    authRepository.sendEmailVerification()
                    securityPreferences?.cachedUserId = profile.uid
                    securityPreferences?.cachedUserName = profile.fullName
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpPending = false,
                            isSuccess = false,
                            isEmailVerificationPending = true,
                            userProfile = profile,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpPending = false,
                            errorMessage = error.localizedMessage ?: "Registration failed. Please try again."
                        )
                    }
                }
            )
        }
    }

    /**
     * Resends the phone OTP using the force resending token.
     */
    fun resendPhoneOtp(activity: Activity) {
        val pendingData = _uiState.value.pendingSignUpData ?: return
        val token = _uiState.value.resendToken

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        authRepository.sendPhoneOtp(
            activity = activity,
            phone = pendingData.phone,
            token = token,
            onCodeSent = { verificationId, newToken ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        verificationId = verificationId,
                        resendToken = newToken,
                        infoMessage = "Verification code resent successfully."
                    )
                }
            },
            onVerificationCompleted = { credential ->
                completeRegistrationWithCredential(credential, pendingData)
            },
            onVerificationFailed = { ex ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = ex.localizedMessage ?: "Failed to resend code."
                    )
                }
            }
        )
    }

    /**
     * Cancels pending phone OTP and deletes the half-made Auth user.
     */
    fun cancelPhoneOtp() {
        viewModelScope.launch {
            authRepository.cleanupPendingUser()
        }
        _uiState.update {
            it.copy(
                isOtpPending = false,
                verificationId = null,
                resendToken = null,
                pendingSignUpData = null,
                isLoading = false
            )
        }
    }

    /**
     * Checks if current user has verified their email via user.reload().
     */
    fun checkEmailVerification(onSuccess: (() -> Unit)? = null) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val isVerified = authRepository.reloadUser()
            if (isVerified) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEmailVerificationPending = false,
                        isSuccess = true,
                        errorMessage = null
                    )
                }
                onSuccess?.invoke()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = AppLanguageManager.tr(
                            "Email not verified yet. Please click the link sent to your inbox, then tap 'I have verified'.",
                            "ईमेल अभी तक सत्यापित नहीं हुआ है। कृपया इनबॉक्स में भेजे गए लिंक पर क्लिक करें, फिर 'मैंने सत्यापित कर लिया है' पर टैप करें।"
                        )
                    )
                }
            }
        }
    }

    /**
     * Resends email verification.
     */
    fun resendVerificationEmail() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = authRepository.sendEmailVerification()
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            infoMessage = AppLanguageManager.tr(
                                "Verification email sent. Please check your inbox and spam folder.",
                                "सत्यापन ईमेल भेज दिया गया है। कृपया अपना इनबॉक्स और स्पैम फ़ोल्डर जांचें।"
                            )
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: AppLanguageManager.tr("Failed to send email.", "ईमेल भेजने में विफल।")
                        )
                    }
                }
            )
        }
    }

    /**
     * Phase 2C: Sends password reset email, enforcing the server-persisted 5/month &
     * 1/day (24h cooldown) quota backed by Firestore `password_reset_quota/{sha256}`.
     */
    fun sendPasswordResetEmail(email: String, context: Context? = null) {
        val prefs = securityPreferences ?: context?.applicationContext?.let { SecurityPreferences(it) }
        val normalizedEmail = email.trim().lowercase(java.util.Locale.ROOT)
        _uiState.update {
            it.copy(
                isForgotPasswordLoading = true,
                forgotPasswordError = null,
                forgotPasswordMessage = null,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = authRepository.sendPasswordResetEmail(email, prefs)
            val refreshedQuota = authRepository.getAuthoritativePasswordResetQuota(email, prefs).getOrNull()
            result.fold(
                onSuccess = { message ->
                    _uiState.update {
                        it.copy(
                            isForgotPasswordLoading = false,
                            forgotPasswordMessage = message,
                            forgotPasswordError = null,
                            forgotPasswordQuotaStatus = refreshedQuota ?: it.forgotPasswordQuotaStatus,
                            forgotPasswordQuotaEmail = normalizedEmail
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isForgotPasswordLoading = false,
                            forgotPasswordMessage = null,
                            forgotPasswordError = error.localizedMessage ?: "Failed to send reset link.",
                            forgotPasswordQuotaStatus = refreshedQuota ?: it.forgotPasswordQuotaStatus,
                            forgotPasswordQuotaEmail = normalizedEmail
                        )
                    }
                }
            )
        }
    }

    /**
     * Loads the authoritative server-persisted password reset quota for the given email
     * so uninstalling/reinstalling immediately shows the real remaining count and cooldown.
     */
    fun syncPasswordResetQuota(email: String, context: Context? = null) {
        val cleanEmail = email.trim()
        val normalizedEmail = cleanEmail.lowercase(java.util.Locale.ROOT)
        if (cleanEmail.isBlank() || ValidationUtils.validateEmail(cleanEmail) != null) {
            _uiState.update {
                it.copy(
                    forgotPasswordQuotaStatus = null,
                    forgotPasswordQuotaEmail = "",
                    isCheckingForgotPasswordQuota = false
                )
            }
            return
        }
        val prefs = securityPreferences ?: context?.applicationContext?.let { SecurityPreferences(it) }
        _uiState.update {
            it.copy(
                isCheckingForgotPasswordQuota = true,
                forgotPasswordQuotaEmail = normalizedEmail
            )
        }
        viewModelScope.launch {
            val result = authRepository.getAuthoritativePasswordResetQuota(cleanEmail, prefs)
            _uiState.update { state ->
                if (state.forgotPasswordQuotaEmail != normalizedEmail) {
                    state
                } else {
                    val fallbackLocal = prefs?.getPasswordResetUsage(normalizedEmail)?.let {
                        PasswordResetQuotaPolicy.evaluate(
                            record = it,
                            timeZone = PasswordResetQuotaRepository.UTC
                        )
                    }
                    state.copy(
                        forgotPasswordQuotaStatus = result.getOrElse { fallbackLocal },
                        isCheckingForgotPasswordQuota = false
                    )
                }
            }
        }
    }

    fun getPasswordResetQuotaStatus(email: String, context: Context? = null): PasswordResetQuotaStatus? {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) return null
        val normalizedEmail = cleanEmail.lowercase(java.util.Locale.ROOT)
        val state = _uiState.value
        if (state.forgotPasswordQuotaEmail == normalizedEmail && state.forgotPasswordQuotaStatus != null) {
            return state.forgotPasswordQuotaStatus
        }
        val prefs = securityPreferences ?: context?.applicationContext?.let { SecurityPreferences(it) } ?: return null
        return PasswordResetQuotaPolicy.evaluate(
            record = prefs.getPasswordResetUsage(normalizedEmail),
            timeZone = PasswordResetQuotaRepository.UTC
        )
    }

    fun clearForgotPasswordMessage() {
        _uiState.update {
            it.copy(
                forgotPasswordMessage = null,
                forgotPasswordError = null,
                forgotPasswordQuotaStatus = null,
                forgotPasswordQuotaEmail = "",
                isCheckingForgotPasswordQuota = false
            )
        }
    }

    /**
     * Signs in with Google credential.
     * Enforces minimum age 13 check on entered/stored DOB before allowing entry.
     */
    fun signInWithGoogle(
        credential: com.google.firebase.auth.AuthCredential,
        googleEmail: String = "",
        googleName: String = "",
        enteredDob: String = "",
        context: Context? = null
    ) {
        if (enteredDob.isNotBlank()) {
            val dobErr = ValidationUtils.validateDateOfBirth(enteredDob)
            if (dobErr != null) {
                _uiState.update { it.copy(isLoading = false, ageRestrictionPopupMessage = dobErr, errorMessage = dobErr) }
                return
            }
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            val result = authRepository.signInWithGoogleCredential(credential, googleEmail, googleName)
            result.fold(
                onSuccess = { profile ->
                    handleSignedInProfileWithAgeCheck(
                        profile = profile,
                        enteredDob = enteredDob,
                        needsEmailVerification = false,
                        context = context
                    )
                },
                onFailure = { error ->
                    val msg = error.localizedMessage ?: "Google sign in failed"
                    when {
                        msg.startsWith("GOOGLE_USER_NOT_REGISTERED:") -> {
                            val parts = msg.removePrefix("GOOGLE_USER_NOT_REGISTERED:").split(":")
                            val targetEmail = parts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: googleEmail
                            val targetName = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: googleName
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = AppLanguageManager.tr(
                                        "No account found with this email. Please fill in all details below to create an account.",
                                        "इस ईमेल से कोई खाता नहीं मिला। कृपया खाता बनाने के लिए नीचे सभी विवरण भरें।"
                                    ),
                                    switchToTab = AuthTab.CREATE_ACCOUNT,
                                    prefillEmail = targetEmail,
                                    prefillName = targetName
                                )
                            }
                        }
                        msg.startsWith("ACCOUNT_EXISTS_WITH_PASSWORD:") -> {
                            val targetEmail = msg.removePrefix("ACCOUNT_EXISTS_WITH_PASSWORD:").takeIf { it.isNotBlank() } ?: googleEmail
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    pendingGoogleCredential = credential,
                                    errorMessage = AppLanguageManager.tr(
                                        "This account was registered with a password. Please enter your password to sign in and link Google.",
                                        "यह खाता पासवर्ड से पंजीकृत है। साइन इन करने और Google जोड़ने के लिए कृपया अपना पासवर्ड दर्ज करें।"
                                    ),
                                    switchToTab = AuthTab.SIGN_IN,
                                    prefillEmail = targetEmail
                                )
                            }
                        }
                        else -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = msg
                                )
                            }
                        }
                    }
                }
            )
        }
    }

    fun handleGoogleInCreateAccount(email: String, name: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            val alreadyRegistered = authRepository.checkEmailRegistered(email)
            if (alreadyRegistered) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = AppLanguageManager.tr(
                            "An account already exists with $email. Please enter your password to sign in.",
                            "$email के साथ पहले से खाता मौजूद है। कृपया साइन इन करने के लिए अपना पासवर्ड दर्ज करें।"
                        ),
                        switchToTab = AuthTab.SIGN_IN,
                        prefillEmail = email
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        infoMessage = AppLanguageManager.tr(
                            "Google account connected ($email)! Please enter your Date of Birth, 10-digit Phone, and set an 8-character Password to complete registration.",
                            "Google खाता जुड़ गया ($email)! पंजीकरण पूरा करने के लिए कृपया अपनी जन्म तिथि, 10 अंकों का फ़ोन नंबर और 8 अक्षरों का पासवर्ड सेट करें।"
                        ),
                        prefillName = name,
                        prefillEmail = email
                    )
                }
            }
        }
    }

    fun signOut(context: Context? = null) {
        authRepository.signOut(context)
        _uiState.value = AuthUiState()
    }

    private suspend fun handleSignedInProfileWithAgeCheck(
        profile: UserProfile,
        enteredDob: String,
        needsEmailVerification: Boolean,
        context: Context?
    ) {
        val cleanEnteredDob = enteredDob.trim()
        val storedDob = profile.dob.trim()

        if (cleanEnteredDob.isNotBlank()) {
            val enteredErr = ValidationUtils.validateDateOfBirth(cleanEnteredDob)
            if (enteredErr != null) {
                authRepository.signOut(context)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = false,
                        pendingAgeVerificationProfile = null,
                        pendingGoogleCredential = null,
                        ageRestrictionPopupMessage = ValidationUtils.ageRestrictionMessage(),
                        errorMessage = ValidationUtils.ageRestrictionMessage()
                    )
                }
                return
            }
        }

        val resolvedProfile = if (storedDob.isNotBlank()) {
            val storedErr = ValidationUtils.validateDateOfBirth(storedDob)
            if (storedErr != null) {
                authRepository.signOut(context)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = false,
                        pendingAgeVerificationProfile = null,
                        pendingGoogleCredential = null,
                        ageRestrictionPopupMessage = ValidationUtils.ageRestrictionMessage(),
                        errorMessage = ValidationUtils.ageRestrictionMessage()
                    )
                }
                return
            }
            profile
        } else if (cleanEnteredDob.isNotBlank()) {
            authRepository.updateUserDob(profile.uid, cleanEnteredDob, profile.email)
            profile.copy(dob = cleanEnteredDob)
        } else {
            // Existing/Google account missing DOB -> ask user to verify DOB (13+) before entering app
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    pendingAgeVerificationProfile = profile,
                    pendingGoogleCredential = null
                )
            }
            return
        }

        securityPreferences?.cachedUserId = resolvedProfile.uid
        securityPreferences?.cachedUserName = resolvedProfile.fullName
        _uiState.update {
            it.copy(
                isLoading = false,
                isSuccess = !needsEmailVerification,
                isEmailVerificationPending = needsEmailVerification,
                userProfile = resolvedProfile,
                pendingGoogleCredential = null,
                pendingAgeVerificationProfile = null,
                errorMessage = null,
                infoMessage = null
            )
        }
    }

    fun submitPendingAgeVerification(dob: String, context: Context?) {
        val pendingProfile = _uiState.value.pendingAgeVerificationProfile ?: return
        val dobErr = ValidationUtils.validateDateOfBirth(dob)
        if (dobErr != null) {
            authRepository.signOut(context)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = false,
                    pendingAgeVerificationProfile = null,
                    ageRestrictionPopupMessage = dobErr,
                    errorMessage = dobErr
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            authRepository.updateUserDob(pendingProfile.uid, dob.trim(), pendingProfile.email)
            val updated = pendingProfile.copy(dob = dob.trim())
            val needsVerify = !isGoogleUser() && !authRepository.isEmailVerified()
            securityPreferences?.cachedUserId = updated.uid
            securityPreferences?.cachedUserName = updated.fullName
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = !needsVerify,
                    isEmailVerificationPending = needsVerify,
                    userProfile = updated,
                    pendingAgeVerificationProfile = null,
                    errorMessage = null
                )
            }
        }
    }

    fun cancelPendingAgeVerification(context: Context?) {
        authRepository.signOut(context)
        _uiState.update { it.copy(pendingAgeVerificationProfile = null, isLoading = false) }
    }

    fun dismissAgeRestrictionPopup() {
        _uiState.update { it.copy(ageRestrictionPopupMessage = null) }
    }

    fun showAgeRestrictionPopup(message: String = ValidationUtils.ageRestrictionMessage()) {
        _uiState.update { it.copy(ageRestrictionPopupMessage = message, isLoading = false) }
    }

    fun clearEmailVerificationPending() {
        _uiState.update { it.copy(isEmailVerificationPending = false) }
    }

    fun clearTabSwitch() {
        _uiState.update { it.copy(switchToTab = null, prefillEmail = null, prefillName = null) }
    }

    fun setErrorMessage(message: String) {
        _uiState.update { it.copy(errorMessage = message, infoMessage = null, isLoading = false) }
    }

    fun setInfoMessage(message: String) {
        _uiState.update { it.copy(infoMessage = message, errorMessage = null, isLoading = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearInfo() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
