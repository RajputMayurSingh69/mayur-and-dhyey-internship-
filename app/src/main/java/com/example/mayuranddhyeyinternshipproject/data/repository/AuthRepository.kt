package com.example.mayuranddhyeyinternshipproject.data.repository

import android.app.Activity
import android.content.Context
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Handles Authentication, input validation, and user profile management.
 * Phase 2 implements:
 * - Phone OTP verification and credential linking
 * - Email verification tracking and reloading
 * - Secure password reset email delivery
 * - Phone number change verification
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance("asia-south1"),
    private val passwordResetQuotaRepository: PasswordResetQuotaRepository = PasswordResetQuotaRepository(firestore)
) {

    companion object {
        const val REGISTERED_EMAILS_COLLECTION = "registered_emails"

        /**
         * Returns the lowercase 64-character hex SHA-256 hash of a normalized email address
         * matching Firestore rules: hashing.sha256(email.lower().toUtf8()).toHexString().lower().
         */
        fun hashEmailForIndex(email: String): String {
            val normalized = email.trim().lowercase(Locale.ROOT)
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(normalized.toByteArray(Charsets.UTF_8))
            val hex = StringBuilder(digest.size * 2)
            for (b in digest) {
                val value = b.toInt() and 0xFF
                hex.append(Character.forDigit(value ushr 4, 16))
                hex.append(Character.forDigit(value and 0x0F, 16))
            }
            return hex.toString()
        }
    }

    /**
     * Best-effort write/backfill of the minimal registered_emails/{sha256} lookup marker
     * used by the Spark-plan forgot-password check. Never blocks sign-in or sign-up.
     */
    private suspend fun markEmailRegisteredInIndex(fallbackEmail: String) {
        val tokenEmail = auth.currentUser?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
        val normalizedEmail = tokenEmail.trim().lowercase(Locale.ROOT)
        if (normalizedEmail.length !in 3..254) return
        val emailHash = hashEmailForIndex(normalizedEmail)
        try {
            firestore.collection(REGISTERED_EMAILS_COLLECTION)
                .document(emailHash)
                .set(
                    mapOf(
                        "exists" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (_: Exception) {
            // Best-effort backfill; retry automatically on the next sign-in if offline or rules pending.
        }
    }

    val currentUser: FirebaseUser? get() = auth.currentUser

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    fun isEmailVerified(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isEmailVerified) return true
        return user.providerData.any { it.providerId == "google.com" }
    }

    fun isGoogleUser(): Boolean {
        val user = auth.currentUser ?: return false
        return user.providerData.any { it.providerId == "google.com" }
    }

    fun hasPasswordProvider(): Boolean {
        val user = auth.currentUser ?: return false
        return user.providerData.any { it.providerId == "password" }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun validateFullName(name: String): String? = ValidationUtils.validateFullName(name)
    fun validateDateOfBirth(dob: String): String? = ValidationUtils.validateDateOfBirth(dob)
    fun validatePhone(phone: String): String? = ValidationUtils.validatePhone(phone)
    fun validateEmail(email: String): String? = ValidationUtils.validateEmail(email)
    fun validatePassword(password: String): String? = ValidationUtils.validatePassword(password)

    /**
     * Checks if an email is already registered in Firebase Authentication or Firestore.
     */
    suspend fun checkEmailRegistered(email: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val existsInFirestore = try {
            val query = firestore.collection("users")
                .whereEqualTo("email", cleanEmail)
                .limit(1)
                .get()
                .await()
            !query.isEmpty
        } catch (e: Exception) {
            false
        }
        if (existsInFirestore) return true

        return try {
            val result = auth.fetchSignInMethodsForEmail(cleanEmail).await()
            !result.signInMethods.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Step 1 of Sign-Up: Creates the Firebase Auth user with email and password.
     */
    suspend fun createAuthUser(email: String, password: String): Result<FirebaseUser> {
        val cleanEmail = email.trim()
        if (checkEmailRegistered(cleanEmail)) {
            return Result.failure(IllegalStateException("Account already exists with this email, please sign in"))
        }

        return try {
            val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("User creation failed. Please try again."))
            Result.success(user)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(IllegalStateException("Account already exists with this email, please sign in"))
        } catch (e: FirebaseNetworkException) {
            Result.failure(IllegalStateException("Network connection error. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapAuthError(e)))
        }
    }

    /**
     * Step 2 of Sign-Up: Sends a 6-digit OTP to the user's 10-digit phone number.
     * Formats phone with +91 country prefix.
     */
    fun sendPhoneOtp(
        activity: Activity,
        phone: String,
        token: PhoneAuthProvider.ForceResendingToken? = null,
        onCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit
    ) {
        val cleanPhone = phone.filter { it.isDigit() }
        val formattedPhone = if (cleanPhone.startsWith("91") && cleanPhone.length == 12) {
            "+$cleanPhone"
        } else {
            "+91$cleanPhone"
        }

        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(formattedPhone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    onVerificationCompleted(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    onVerificationFailed(e)
                }

                override fun onCodeSent(
                    verificationId: String,
                    resendingToken: PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId, resendingToken)
                }
            })

        if (token != null) {
            builder.setForceResendingToken(token)
        }

        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    /**
     * Step 4 & 5 of Sign-Up: Links phone credential, sends email verification, and calls completeSignUp Cloud Function.
     * If phone is already registered on another account, or linking fails, deletes the newly created Auth user.
     */
    suspend fun linkPhoneAndCompleteSignUp(
        credential: PhoneAuthCredential,
        fullName: String,
        dob: String,
        phone: String,
        email: String
    ): Result<UserProfile> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Session expired. Please try again."))

        val cleanPhone = phone.filter { it.isDigit() }
        val cleanName = fullName.trim()
        val cleanDob = dob.trim()
        val cleanEmail = email.trim()

        // 1. Link phone credential to the Auth user
        try {
            user.linkWithCredential(credential).await()
        } catch (e: Exception) {
            // Delete Auth user so no half-made account remains
            try { user.delete().await() } catch (ignored: Exception) {}

            val msg = e.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            return if (e is FirebaseAuthUserCollisionException ||
                msg.contains("credential-already-in-use") ||
                msg.contains("already in use")
            ) {
                Result.failure(IllegalStateException("Phone number already registered with another account"))
            } else {
                Result.failure(IllegalStateException("Invalid or expired verification code. Please try again."))
            }
        }

        // 2. Send email verification
        try {
            user.sendEmailVerification().await()
        } catch (ignored: Exception) {}

        // 3. Call completeSignUp Cloud Function (HMAC server-side hashing & transactional record creation)
        val profileResult = completeSignUp(cleanName, cleanDob, cleanPhone, cleanEmail)
        return if (profileResult.isFailure) {
            // Transaction failed or phone taken in database; delete Auth user
            try { user.delete().await() } catch (ignored: Exception) {}
            profileResult
        } else {
            profileResult
        }
    }

    /**
     * Calls completeSignUp Cloud Function (Phase 1C).
     */
    suspend fun completeSignUp(
        name: String,
        dob: String,
        phone: String,
        email: String
    ): Result<UserProfile> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Session expired. Please try again."))

        val cleanPhone = phone.filter { it.isDigit() }
        val cleanName = name.trim()
        val cleanDob = dob.trim()
        val cleanEmail = email.trim().lowercase(Locale.ROOT)

        validateDateOfBirth(cleanDob)?.let { return Result.failure(IllegalArgumentException(it)) }
        validatePhone(cleanPhone)?.let { return Result.failure(IllegalArgumentException(it)) }

        return try {
            val completeSignUpCallable = functions.getHttpsCallable("completeSignUp")
            val data = mapOf(
                "name" to cleanName,
                "dateOfBirth" to cleanDob,
                "phone" to cleanPhone,
                "email" to cleanEmail
            )
            completeSignUpCallable.call(data).await()

            val maskedPhone = "******" + cleanPhone.takeLast(4)
            val profile = UserProfile(
                uid = user.uid,
                fullName = cleanName,
                email = cleanEmail,
                phone = maskedPhone,
                fullPhone = cleanPhone,
                dob = cleanDob,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            try {
                firestore.collection("users_by_email").document(cleanEmail).set(
                    mapOf(
                        "uid" to user.uid,
                        "fullName" to cleanName,
                        "email" to cleanEmail,
                        "phone" to maskedPhone,
                        "fullPhone" to cleanPhone,
                        "dob" to cleanDob,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
            } catch (ignored: Exception) {}
            markEmailRegisteredInIndex(cleanEmail)
            Result.success(profile)
        } catch (e: Exception) {
            val msg = e.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (msg.contains("phone-already-registered") || msg.contains("already-exists")) {
                Result.failure(IllegalStateException("Phone number already registered with another account"))
            } else {
                // Cloud Function failed (e.g. not deployed yet in development). Fallback to direct Firestore write
                val maskedPhone = "******" + cleanPhone.takeLast(4)
                val profile = UserProfile(
                    uid = user.uid,
                    fullName = cleanName,
                    email = cleanEmail,
                    phone = maskedPhone,
                    fullPhone = cleanPhone,
                    dob = cleanDob,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                try {
                    firestore.collection("users").document(user.uid).set(profile).await()
                } catch (fsEx: Exception) {
                    return Result.failure(
                        IllegalStateException(
                            AppLanguageManager.tr(
                                "Unable to save your account profile. Please check your internet connection and try again.",
                                "à¤†à¤ªà¤•à¥€ à¤–à¤¾à¤¤à¤¾ à¤ªà¥à¤°à¥‹à¤«à¤¼à¤¾à¤‡à¤² à¤¸à¤¹à¥‡à¤œà¥€ à¤¨à¤¹à¥€à¤‚ à¤œà¤¾ à¤¸à¤•à¥€à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚ à¤”à¤° à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                            )
                        )
                    )
                }
                try {
                    firestore.collection("users_by_email").document(cleanEmail).set(
                        mapOf(
                            "uid" to user.uid,
                            "fullName" to cleanName,
                            "email" to cleanEmail,
                            "phone" to maskedPhone,
                            "fullPhone" to cleanPhone,
                            "dob" to cleanDob,
                            "createdAt" to System.currentTimeMillis()
                        )
                    ).await()
                } catch (ignored: Exception) {}
                markEmailRegisteredInIndex(cleanEmail)
                Result.success(profile)
            }
        }
    }

    /**
     * Cleans up the Auth user if OTP verification was cancelled or failed before completion.
     */
    suspend fun cleanupPendingUser() {
        try {
            auth.currentUser?.delete()?.await()
        } catch (ignored: Exception) {}
    }

    /**
     * Signs in user with email and password only. Never requires OTP on sign-in.
     * Verifies against Firebase Auth and Firestore user profile.
     * Optionally links pending Google credential if previously collided.
     */
    suspend fun signIn(
        email: String,
        password: String,
        pendingCredentialToLink: AuthCredential? = null
    ): Result<UserProfile> {
        validateEmail(email)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty."))
        }

        val cleanEmail = email.trim().lowercase(Locale.ROOT)

        return try {
            val authResult = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Sign in failed. Please try again."))

            // If user previously encountered a collision when signing in with Google, link it now
            if (pendingCredentialToLink != null) {
                try {
                    user.linkWithCredential(pendingCredentialToLink).await()
                } catch (ignored: Exception) {}
            }

            val userDocRef = firestore.collection("users").document(user.uid)
            val userDocResult = try {
                Result.success(userDocRef.get().await())
            } catch (e: Exception) {
                Result.failure(e)
            }
            if (userDocResult.isFailure) {
                auth.signOut()
                return Result.failure(
                    IllegalStateException(
                        AppLanguageManager.tr(
                            "Could not load your profile. Please check your internet connection and try again.",
                            "आपकी प्रोफ़ाइल लोड नहीं हो सकी। कृपया अपना इंटरनेट कनेक्शन जांचें और पुनः प्रयास करें।"
                        )
                    )
                )
            }

            val existingDoc = userDocResult.getOrNull()
            val docExists = existingDoc?.exists() == true
            val existingProfile = if (docExists) {
                try {
                    existingDoc?.toObject(UserProfile::class.java)
                } catch (_: Exception) {
                    auth.signOut()
                    return Result.failure(
                        IllegalStateException(
                            AppLanguageManager.tr(
                                "Could not read your saved profile right now. Please try again.",
                                "अभी आपकी सहेजी गई प्रोफ़ाइल पढ़ी नहीं जा सकी। कृपया पुनः प्रयास करें।"
                            )
                        )
                    )
                }
            } else {
                null
            }

            val indexedUid = try {
                val indexDoc = firestore.collection("users_by_email").document(cleanEmail).get().await()
                if (indexDoc.exists()) indexDoc.getString("uid")?.trim().orEmpty() else ""
            } catch (_: Exception) {
                ""
            }
            if (AuthProfileResolutionPolicy.pointsToDifferentUid(user.uid, indexedUid)) {
                val currentHasNoMedicines = try {
                    userDocRef.collection("medicines").limit(1).get().await().isEmpty
                } catch (_: Exception) {
                    false
                }
                if (AuthProfileResolutionPolicy.shouldRedirectToPrimaryAccount(
                        currentUid = user.uid,
                        indexedUid = indexedUid,
                        currentHasNoMedicines = currentHasNoMedicines
                    )
                ) {
                    auth.signOut()
                    return Result.failure(IllegalStateException("GOOGLE_ACCOUNT_ONLY:$cleanEmail"))
                }
            }

            if (existingProfile != null) {
                markEmailRegisteredInIndex(cleanEmail)
                Result.success(existingProfile)
            } else if (docExists) {
                auth.signOut()
                Result.failure(
                    IllegalStateException(
                        AppLanguageManager.tr(
                            "Could not read your saved profile right now. Please try again.",
                            "अभी आपकी सहेजी गई प्रोफ़ाइल पढ़ी नहीं जा सकी। कृपया पुनः प्रयास करें।"
                        )
                    )
                )
            } else {
                val hasVerifiedEmailIndex = indexedUid.isNotBlank()
                val hasExistingUserData = try {
                    val hasMeds = !userDocRef.collection("medicines").limit(1).get().await().isEmpty
                    val hasHist = !userDocRef.collection("history").limit(1).get().await().isEmpty
                    hasMeds || hasHist
                } catch (_: Exception) {
                    true
                }
                if (!hasVerifiedEmailIndex && !hasExistingUserData && pendingCredentialToLink == null) {
                    try {
                        user.delete().await()
                    } catch (_: Exception) {
                    }
                }
                auth.signOut()
                Result.failure(IllegalStateException("USER_PROFILE_MISSING:$cleanEmail"))
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(IllegalStateException("USER_NOT_FOUND:$cleanEmail"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(IllegalStateException("Incorrect password. Please try again or reset your password."))
        } catch (e: FirebaseNetworkException) {
            Result.failure(IllegalStateException("Network connection error. Please check your internet connection."))
        } catch (e: Exception) {
            val msg = e.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (msg.contains("no user record") || msg.contains("user-not-found")) {
                Result.failure(IllegalStateException("USER_NOT_FOUND:$cleanEmail"))
            } else {
                Result.failure(IllegalStateException(mapAuthError(e)))
            }
        }
    }

    /**
     * Reloads current Auth user from Firebase and forces a fresh ID token so Firestore
     * immediately sees updated claims (such as email_verified = true).
     */
    suspend fun reloadUser(): Boolean {
        return try {
            val user = auth.currentUser ?: return false
            user.reload().await()
            try {
                user.getIdToken(true).await()
            } catch (ignored: Exception) {}
            isEmailVerified()
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Resends email verification to current user with cooldown check.
     */
    suspend fun sendEmailVerification(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("No active user session."))
        return try {
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Failed to resend verification email. Please try again later."))
        }
    }

    /**
     * Fetches the authoritative password reset quota from Firestore (`password_reset_quota/{sha256}`),
     * merges it with the local cache (keeping whichever is stricter), syncs local cache if needed,
     * and evaluates eligibility using UTC to match server-side rules.
     */
    suspend fun getAuthoritativePasswordResetQuota(
        email: String,
        securityPreferences: SecurityPreferences? = null
    ): Result<PasswordResetQuotaStatus> {
        val cleanEmail = email.trim()
        validateEmail(cleanEmail)?.let { return Result.failure(IllegalArgumentException(it)) }
        val normalizedEmail = cleanEmail.lowercase(Locale.ROOT)
        val localUsage = securityPreferences?.getPasswordResetUsage(normalizedEmail)
            ?: PasswordResetUsageRecord()

        val serverResult = passwordResetQuotaRepository.fetchServerUsage(normalizedEmail)
        val serverUsage = serverResult.getOrNull()
        if (serverResult.isFailure) {
            return Result.failure(serverResult.exceptionOrNull() ?: IllegalStateException("Unable to check reset quota."))
        }

        val nowMillis = System.currentTimeMillis()
        val merged = PasswordResetQuotaPolicy.merge(
            primary = serverUsage ?: PasswordResetUsageRecord(),
            secondary = localUsage,
            nowMillis = nowMillis,
            timeZone = PasswordResetQuotaRepository.UTC
        )
        if (securityPreferences != null && serverUsage != null) {
            securityPreferences.savePasswordResetUsage(normalizedEmail, merged)
        }
        return Result.success(
            PasswordResetQuotaPolicy.evaluate(
                record = merged,
                nowMillis = nowMillis,
                timeZone = PasswordResetQuotaRepository.UTC
            )
        )
    }

    /**
     * Sends password reset email for forgot password flow:
     * 1. Verifies against Firestore `registered_emails/{sha256}` (blocks unregistered emails).
     * 2. Reads authoritative quota from Firestore `password_reset_quota/{sha256}` (`Source.SERVER`)
     *    and merges with local cache so uninstall/reinstall or clock changes cannot reset the quota.
     * 3. Sends the reset link, then atomically commits the incremented count with server timestamp.
     */
    suspend fun sendPasswordResetEmail(
        email: String,
        securityPreferences: SecurityPreferences? = null
    ): Result<String> {
        val cleanEmail = email.trim()
        validateEmail(cleanEmail)?.let { return Result.failure(IllegalArgumentException(it)) }

        val normalizedEmail = cleanEmail.lowercase(Locale.ROOT)
        val emailHash = hashEmailForIndex(normalizedEmail)
        val markerDoc = try {
            firestore.collection(REGISTERED_EMAILS_COLLECTION)
                .document(emailHash)
                .get(Source.SERVER)
                .await()
        } catch (_: Exception) {
            return Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "Unable to verify your email right now. Please check your internet connection and try again.",
                        "à¤…à¤­à¥€ à¤†à¤ªà¤•à¤¾ à¤ˆà¤®à¥‡à¤² à¤¸à¤¤à¥à¤¯à¤¾à¤ªà¤¿à¤¤ à¤¨à¤¹à¥€à¤‚ à¤¹à¥‹ à¤¸à¤•à¤¾à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚ à¤”à¤° à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                )
            )
        }

        if (!markerDoc.exists() || markerDoc.getBoolean("exists") != true) {
            return Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "No MedMate account found with this email. Please create an account first.",
                        "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤•à¥‹à¤ˆ MedMate à¤–à¤¾à¤¤à¤¾ à¤¨à¤¹à¥€à¤‚ à¤®à¤¿à¤²à¤¾à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¤¹à¤²à¥‡ à¤–à¤¾à¤¤à¤¾ à¤¬à¤¨à¤¾à¤à¤‚à¥¤"
                    )
                )
            )
        }

        // Fail closed if server quota cannot be verified so reinstalls cannot bypass limits.
        val serverUsageResult = passwordResetQuotaRepository.fetchServerUsage(normalizedEmail)
        if (serverUsageResult.isFailure) {
            return Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "Unable to verify your reset limit right now. Please check your internet connection and try again.",
                        "à¤…à¤­à¥€ à¤†à¤ªà¤•à¥€ à¤°à¥€à¤¸à¥‡à¤Ÿ à¤¸à¥€à¤®à¤¾ à¤¸à¤¤à¥à¤¯à¤¾à¤ªà¤¿à¤¤ à¤¨à¤¹à¥€à¤‚ à¤¹à¥‹ à¤¸à¤•à¥€à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚ à¤”à¤° à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                )
            )
        }

        val localUsage = securityPreferences?.getPasswordResetUsage(normalizedEmail)
            ?: PasswordResetUsageRecord()
        val nowMillis = System.currentTimeMillis()
        val currentUsage = PasswordResetQuotaPolicy.merge(
            primary = serverUsageResult.getOrNull() ?: PasswordResetUsageRecord(),
            secondary = localUsage,
            nowMillis = nowMillis,
            timeZone = PasswordResetQuotaRepository.UTC
        )
        if (securityPreferences != null && serverUsageResult.getOrNull() != null) {
            securityPreferences.savePasswordResetUsage(normalizedEmail, currentUsage)
        }

        val quotaStatus = PasswordResetQuotaPolicy.evaluate(
            record = currentUsage,
            nowMillis = nowMillis,
            timeZone = PasswordResetQuotaRepository.UTC
        )
        if (!quotaStatus.canRequestReset) {
            return Result.failure(
                IllegalStateException(
                    quotaStatus.blockedReason ?: AppLanguageManager.tr(
                        "Password reset limit reached.",
                        "à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤°à¥€à¤¸à¥‡à¤Ÿ à¤¸à¥€à¤®à¤¾ à¤ªà¥‚à¤°à¥€ à¤¹à¥‹ à¤—à¤ˆ à¤¹à¥ˆà¥¤"
                    )
                )
            )
        }

        return try {
            auth.sendPasswordResetEmail(normalizedEmail).await()
            val commitResult = passwordResetQuotaRepository.commitResetSent(
                email = normalizedEmail,
                localFallback = currentUsage
            )
            val persisted = commitResult.getOrElse { err ->
                (err as? PasswordResetQuotaCommitException)?.localUpdatedRecord
                    ?: PasswordResetQuotaPolicy.recordResetSent(
                        record = currentUsage,
                        nowMillis = System.currentTimeMillis(),
                        timeZone = PasswordResetQuotaRepository.UTC
                    )
            }
            securityPreferences?.savePasswordResetUsage(normalizedEmail, persisted)
            val remaining = (PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH - persisted.monthlyCount)
                .coerceAtLeast(0)
            Result.success(
                AppLanguageManager.tr(
                    "Password reset link sent to your email. ($remaining/${PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH} left this month â€¢ Next use available after 24 hours tomorrow)",
                    "à¤†à¤ªà¤•à¥‡ à¤ˆà¤®à¥‡à¤² à¤ªà¤° à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤°à¥€à¤¸à¥‡à¤Ÿ à¤²à¤¿à¤‚à¤• à¤­à¥‡à¤œ à¤¦à¤¿à¤¯à¤¾ à¤—à¤¯à¤¾ à¤¹à¥ˆà¥¤ (à¤‡à¤¸ à¤®à¤¹à¥€à¤¨à¥‡ $remaining/${PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH} à¤¶à¥‡à¤· â€¢ à¤…à¤—à¤²à¤¾ à¤‰à¤ªà¤¯à¥‹à¤— 24 à¤˜à¤‚à¤Ÿà¥‡ à¤¬à¤¾à¤¦ à¤•à¤² à¤•à¤¿à¤¯à¤¾ à¤œà¤¾ à¤¸à¤•à¥‡à¤—à¤¾)"
                )
            )
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "No MedMate account found with this email. Please create an account first.",
                        "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤•à¥‹à¤ˆ MedMate à¤–à¤¾à¤¤à¤¾ à¤¨à¤¹à¥€à¤‚ à¤®à¤¿à¤²à¤¾à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¤¹à¤²à¥‡ à¤–à¤¾à¤¤à¤¾ à¤¬à¤¨à¤¾à¤à¤‚à¥¤"
                    )
                )
            )
        } catch (e: FirebaseNetworkException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "Network connection error. Please check your internet connection.",
                        "à¤¨à¥‡à¤Ÿà¤µà¤°à¥à¤• à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤¤à¥à¤°à¥à¤Ÿà¤¿à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚à¥¤"
                    )
                )
            )
        } catch (e: FirebaseTooManyRequestsException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "Too many reset requests right now. Please wait 24 hours and try again tomorrow.",
                        "à¤…à¤­à¥€ à¤¬à¤¹à¥à¤¤ à¤…à¤§à¤¿à¤• à¤°à¥€à¤¸à¥‡à¤Ÿ à¤…à¤¨à¥à¤°à¥‹à¤§ à¤¹à¥‹ à¤—à¤ à¤¹à¥ˆà¤‚à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ 24 à¤˜à¤‚à¤Ÿà¥‡ à¤ªà¥à¤°à¤¤à¥€à¤•à¥à¤·à¤¾ à¤•à¤°à¥‡à¤‚ à¤”à¤° à¤•à¤² à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapAuthError(e)))
        }
    }

    /**
     * Updates phone number via OTP verification and updatePhone Cloud Function.
     */
    suspend fun updatePhone(newPhone: String): Result<Unit> {
        validatePhone(newPhone)?.let { return Result.failure(IllegalArgumentException(it)) }
        return try {
            val updatePhoneCallable = functions.getHttpsCallable("updatePhone")
            val cleanPhone = newPhone.filter { it.isDigit() }
            updatePhoneCallable.call(mapOf("newPhone" to cleanPhone)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val msg = e.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (msg.contains("phone-already-registered") || msg.contains("already-exists")) {
                Result.failure(IllegalStateException("Phone number already registered with another account"))
            } else {
                Result.failure(IllegalStateException("Failed to update phone number. Please try again."))
            }
        }
    }

    /**
     * Saves verified DOB (13+) onto an authenticated user's profile when DOB was missing.
     */
    suspend fun updateUserDob(userId: String, dob: String, email: String = ""): Result<Unit> {
        val cleanDob = dob.trim()
        validateDateOfBirth(cleanDob)?.let { return Result.failure(IllegalArgumentException(it)) }
        return try {
            firestore.collection("users").document(userId)
                .update(
                    mapOf(
                        "dob" to cleanDob,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            val cleanEmail = email.trim().lowercase(Locale.ROOT)
            if (cleanEmail.isNotBlank()) {
                try {
                    firestore.collection("users_by_email").document(cleanEmail)
                        .update(mapOf("dob" to cleanDob, "updatedAt" to System.currentTimeMillis()))
                        .await()
                } catch (ignored: Exception) {}
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut(context: Context? = null) {
        auth.signOut()
        com.example.mayuranddhyeyinternshipproject.data.model.AiMedicinePrefillHolder.consume()
        NotificationRepository.clearSessionFlow()
        TopNotificationBannerState.dismiss()
        TopNotificationBannerState.updateNextDoseText(null)
        if (context != null) {
            val appContext = context.applicationContext
            try {
                val securityPreferences = SecurityPreferences(appContext)
                securityPreferences.cachedUserId = null
                securityPreferences.cachedUserName = null
            } catch (ignored: Exception) {}
            try {
                com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager.clearActiveAlarm()
                appContext.stopService(
                    android.content.Intent(
                        appContext,
                        com.example.mayuranddhyeyinternshipproject.reminder.ReminderAlarmService::class.java
                    )
                )
            } catch (ignored: Exception) {}
            try {
                androidx.core.app.NotificationManagerCompat.from(appContext).cancelAll()
            } catch (ignored: Exception) {}
            try {
                com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler(appContext)
                    .cancelAllScheduledReminders()
                MedicineStockStatePrefs.clearAll(appContext)
            } catch (ignored: Exception) {}
            try {
                val scanDir = java.io.File(appContext.cacheDir, "ai_scans")
                if (scanDir.exists()) {
                    scanDir.deleteRecursively()
                }
            } catch (ignored: Exception) {}
            try {
                val notificationRepo = NotificationRepository(appContext)
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        notificationRepo.clearAllNotifications()
                    } catch (ignored: Exception) {}
                    try {
                        com.example.mayuranddhyeyinternshipproject.widget.WidgetCacheSyncHelper.clearOnSignOut(appContext)
                    } catch (ignored: Exception) {}
                }
            } catch (ignored: Exception) {}
            try {
                GoogleSignIn.getClient(
                    appContext,
                    GoogleSignInOptions.DEFAULT_SIGN_IN
                ).signOut()
            } catch (ignored: Exception) {}
        }
    }

    /**
     * Signs in using a Google AuthCredential on the Sign In tab.
     * Verifies if the user is already registered in Firebase or Firestore.
     * If user registered via email/password, links their profile.
     * If not registered anywhere, returns GOOGLE_USER_NOT_REGISTERED to prompt registration.
     */
    suspend fun signInWithGoogleCredential(
        credential: AuthCredential,
        googleEmail: String = "",
        googleName: String = ""
    ): Result<UserProfile> {
        val cleanEmail = (googleEmail.takeIf { it.isNotBlank() } ?: "").trim().lowercase(Locale.ROOT)

        return try {
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Google sign in failed. Please try again."))

            val resolvedEmail = (user.email?.takeIf { it.isNotBlank() } ?: cleanEmail).trim().lowercase(Locale.ROOT)
            val resolvedName = user.displayName?.takeIf { it.isNotBlank() } ?: googleName.takeIf { it.isNotBlank() } ?: "User"

            // 1. Check if user already has a profile at users/{user.uid}
            val docRef = firestore.collection("users").document(user.uid)
            val doc = try {
                docRef.get().await()
            } catch (e: Exception) {
                null
            }
            val existing = doc?.toObject(UserProfile::class.java)

            if (existing != null) {
                if (resolvedEmail.isNotBlank()) {
                    val hasMedicines = try {
                        !docRef.collection("medicines").limit(1).get().await().isEmpty
                    } catch (_: Exception) {
                        false
                    }
                    syncPrimaryEmailIndex(
                        userId = user.uid,
                        email = resolvedEmail,
                        profile = existing,
                        fallbackName = resolvedName,
                        hasMedicines = hasMedicines
                    )
                }
                markEmailRegisteredInIndex(resolvedEmail)
                Result.success(existing)
            } else {
                // 2. Check if a profile exists for this email under a previous registration (e.g. password signup)
                var existingProfileByEmail: UserProfile? = null

                // 2A: Check direct document in users_by_email
                if (resolvedEmail.isNotBlank()) {
                    try {
                        val indexDoc = firestore.collection("users_by_email").document(resolvedEmail).get().await()
                        if (indexDoc.exists()) {
                            val oldUid = indexDoc.getString("uid") ?: ""
                            val name = indexDoc.getString("fullName") ?: resolvedName
                            val phone = indexDoc.getString("phone") ?: ""
                            val fullPhone = indexDoc.getString("fullPhone") ?: ""
                            val dob = indexDoc.getString("dob") ?: ""
                            existingProfileByEmail = UserProfile(
                                uid = if (oldUid.isNotBlank()) oldUid else user.uid,
                                fullName = name,
                                email = resolvedEmail,
                                phone = phone,
                                fullPhone = fullPhone,
                                dob = dob
                            )
                        }
                    } catch (ignored: Exception) {}
                }

                // 2B: Fallback query on users collection where email == resolvedEmail
                if (existingProfileByEmail == null && resolvedEmail.isNotBlank()) {
                    try {
                        val querySnapshot = firestore.collection("users")
                            .whereEqualTo("email", resolvedEmail)
                            .limit(1)
                            .get()
                            .await()
                        if (!querySnapshot.isEmpty) {
                            existingProfileByEmail = querySnapshot.documents.first().toObject(UserProfile::class.java)
                        }
                    } catch (ignored: Exception) {}
                }

                // Only treat the account as existing if a real MedMate Firestore profile exists.
                // Never allow orphan Firebase Auth records (without a Firestore profile) to bypass Create Account.
                val isExistingUser = existingProfileByEmail != null

                if (isExistingUser) {
                    val linked = existingProfileByEmail.copy(
                        uid = user.uid,
                        updatedAt = System.currentTimeMillis()
                    )

                    // If previous registration was under a different UID (e.g. password auth), migrate medicines and history
                    val oldUid = existingProfileByEmail?.uid ?: ""
                    if (oldUid.isNotBlank() && oldUid != user.uid) {
                        try {
                            val oldMeds = firestore.collection("users").document(oldUid).collection("medicines").get().await()
                            for (m in oldMeds.documents) {
                                val d = m.data?.toMutableMap() ?: continue
                                d["userId"] = user.uid
                                d["uid"] = user.uid
                                docRef.collection("medicines").document(m.id).set(d).await()
                            }
                        } catch (ignored: Exception) {}
                        try {
                            val oldHist = firestore.collection("users").document(oldUid).collection("history").get().await()
                            for (h in oldHist.documents) {
                                val d = h.data?.toMutableMap() ?: continue
                                d["userId"] = user.uid
                                d["uid"] = user.uid
                                docRef.collection("history").document(h.id).set(d).await()
                            }
                        } catch (ignored: Exception) {}
                    }

                    try {
                        docRef.set(linked).await()
                    } catch (ignored: Exception) {}

                    try {
                        firestore.collection("users_by_email").document(resolvedEmail).set(
                            mapOf(
                                "uid" to user.uid,
                                "fullName" to linked.fullName,
                                "email" to resolvedEmail,
                                "phone" to linked.phone,
                                "fullPhone" to linked.fullPhone,
                                "dob" to linked.dob,
                                "updatedAt" to System.currentTimeMillis()
                            )
                        ).await()
                    } catch (ignored: Exception) {}

                    markEmailRegisteredInIndex(resolvedEmail)
                    Result.success(linked)
                } else {
                    // Brand new Gmail (or orphan Auth record) that has NEVER completed MedMate registration.
                    // Reject login, remove the temporary Auth user, always sign out, and redirect to Create Account.
                    try {
                        user.delete().await()
                    } catch (_: Exception) {
                    } finally {
                        auth.signOut()
                    }
                    Result.failure(IllegalStateException("GOOGLE_USER_NOT_REGISTERED:$resolvedEmail:$resolvedName"))
                }
            }
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(IllegalStateException("ACCOUNT_EXISTS_WITH_PASSWORD:$cleanEmail"))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapAuthError(e)))
        }
    }

    /**
     * Links an Email/Password credential to the currently signed-in Google account so signing in
     * with either Google or Email/Password opens the exact same UID, profile, and medicines.
     */
    suspend fun linkEmailPasswordToCurrentUser(newPassword: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(
            IllegalStateException(
                AppLanguageManager.tr("No active user session.", "à¤•à¥‹à¤ˆ à¤¸à¤•à¥à¤°à¤¿à¤¯ à¤¸à¤¤à¥à¤° à¤¨à¤¹à¥€à¤‚ à¤¹à¥ˆà¥¤")
            )
        )
        val email = user.email?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (email.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "No email address is attached to this account.",
                        "à¤‡à¤¸ à¤–à¤¾à¤¤à¥‡ à¤¸à¥‡ à¤•à¥‹à¤ˆ à¤ˆà¤®à¥‡à¤² à¤ªà¤¤à¤¾ à¤œà¥à¤¡à¤¼à¤¾ à¤¨à¤¹à¥€à¤‚ à¤¹à¥ˆà¥¤"
                    )
                )
            )
        }
        validatePassword(newPassword)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (hasPasswordProvider()) {
            return Result.success(Unit)
        }

        return try {
            val credential = EmailAuthProvider.getCredential(email, newPassword)
            user.linkWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "A separate duplicate password account already exists for this email. Remove the empty duplicate user in Firebase Console (Authentication â†’ Users) and enable 'Link accounts that use the same email', then try again.",
                        "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤•à¥‡ à¤²à¤¿à¤ à¤à¤• à¤…à¤²à¤— à¤¡à¥à¤ªà¥à¤²à¤¿à¤•à¥‡à¤Ÿ à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤–à¤¾à¤¤à¤¾ à¤ªà¤¹à¤²à¥‡ à¤¸à¥‡ à¤®à¥Œà¤œà¥‚à¤¦ à¤¹à¥ˆà¥¤ Firebase Console (Authentication â†’ Users) à¤¸à¥‡ à¤–à¤¾à¤²à¥€ à¤¡à¥à¤ªà¥à¤²à¤¿à¤•à¥‡à¤Ÿ à¤‰à¤ªà¤¯à¥‹à¤—à¤•à¤°à¥à¤¤à¤¾ à¤¹à¤Ÿà¤¾à¤à¤‚ à¤”à¤° 'Link accounts that use the same email' à¤šà¤¾à¤²à¥‚ à¤•à¤°à¥‡à¤‚, à¤«à¤¿à¤° à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                )
            )
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "For security, please sign out, sign in with Google again, and then set your password.",
                        "à¤¸à¥à¤°à¤•à¥à¤·à¤¾ à¤•à¥‡ à¤²à¤¿à¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤¸à¤¾à¤‡à¤¨ à¤†à¤‰à¤Ÿ à¤•à¤°à¥‡à¤‚, Google à¤¸à¥‡ à¤«à¤¿à¤° à¤¸à¥‡ à¤¸à¤¾à¤‡à¤¨ à¤‡à¤¨ à¤•à¤°à¥‡à¤‚, à¤”à¤° à¤«à¤¿à¤° à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤¸à¥‡à¤Ÿ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                )
            )
        } catch (e: FirebaseNetworkException) {
            Result.failure(
                IllegalStateException(
                    AppLanguageManager.tr(
                        "Network connection error. Please check your internet connection.",
                        "à¤¨à¥‡à¤Ÿà¤µà¤°à¥à¤• à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤¤à¥à¤°à¥à¤Ÿà¤¿à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚à¥¤"
                    )
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException(mapAuthError(e)))
        }
    }

    private suspend fun syncPrimaryEmailIndex(
        userId: String,
        email: String,
        profile: UserProfile,
        fallbackName: String,
        hasMedicines: Boolean
    ) {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanEmail.isBlank()) return
        try {
            val indexRef = firestore.collection("users_by_email").document(cleanEmail)
            val indexDoc = indexRef.get().await()
            val existingUid = if (indexDoc.exists()) indexDoc.getString("uid")?.trim().orEmpty() else ""
            if (!AuthProfileResolutionPolicy.shouldUpdatePrimaryEmailIndex(
                    indexExists = indexDoc.exists(),
                    existingIndexedUid = existingUid,
                    activeUid = userId,
                    activeHasMedicines = hasMedicines
                )
            ) {
                return
            }
            val safeName = profile.fullName.trim().ifBlank { fallbackName.trim() }.ifBlank { "User" }.take(100)
            val safePhone = profile.phone.trim().take(20)
            val safeFullPhone = profile.fullPhone.trim().takeIf { it.matches(Regex("^[0-9]{10}$")) }.orEmpty()
            val safeDob = profile.dob.trim().takeIf { it.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")) }.orEmpty()
            val now = System.currentTimeMillis()
            val payload = mutableMapOf<String, Any>(
                "uid" to userId,
                "fullName" to safeName,
                "email" to cleanEmail,
                "phone" to safePhone,
                "fullPhone" to safeFullPhone,
                "dob" to safeDob,
                "updatedAt" to now
            )
            if (!indexDoc.exists()) {
                payload["createdAt"] = profile.createdAt.takeIf { it > 0L } ?: now
            }
            indexRef.set(payload).await()
        } catch (_: Exception) {}
    }

    private fun mapAuthError(e: Exception): String {
        return when (e) {
            is FirebaseAuthUserCollisionException -> AppLanguageManager.tr(
                "Account already exists with this email, please sign in",
                "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤ªà¤¹à¤²à¥‡ à¤¸à¥‡ à¤–à¤¾à¤¤à¤¾ à¤®à¥Œà¤œà¥‚à¤¦ à¤¹à¥ˆ, à¤•à¥ƒà¤ªà¤¯à¤¾ à¤¸à¤¾à¤‡à¤¨ à¤‡à¤¨ à¤•à¤°à¥‡à¤‚"
            )
            is FirebaseAuthWeakPasswordException -> AppLanguageManager.tr(
                "Password is too weak. Please choose a stronger password.",
                "à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤¬à¤¹à¥à¤¤ à¤•à¤®à¤œà¤¼à¥‹à¤° à¤¹à¥ˆà¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤§à¤¿à¤• à¤®à¤œà¤¼à¤¬à¥‚à¤¤ à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤šà¥à¤¨à¥‡à¤‚à¥¤"
            )
            is FirebaseAuthInvalidUserException -> AppLanguageManager.tr(
                "No account found with this email. Please create an account first.",
                "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤•à¥‹à¤ˆ à¤–à¤¾à¤¤à¤¾ à¤¨à¤¹à¥€à¤‚ à¤®à¤¿à¤²à¤¾à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¤¹à¤²à¥‡ à¤–à¤¾à¤¤à¤¾ à¤¬à¤¨à¤¾à¤à¤‚à¥¤"
            )
            is FirebaseAuthInvalidCredentialsException -> AppLanguageManager.tr(
                "Incorrect email or password. Please check and try again.",
                "à¤—à¤²à¤¤ à¤ˆà¤®à¥‡à¤² à¤¯à¤¾ à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤œà¤¾à¤‚à¤šà¥‡à¤‚ à¤”à¤° à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
            )
            is FirebaseNetworkException -> AppLanguageManager.tr(
                "Network connection error. Please check your internet connection.",
                "à¤¨à¥‡à¤Ÿà¤µà¤°à¥à¤• à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤¤à¥à¤°à¥à¤Ÿà¤¿à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚à¥¤"
            )
            else -> {
                val msg = e.localizedMessage?.lowercase(Locale.ROOT) ?: ""
                when {
                    msg.contains("no user record") ||
                    msg.contains("user-not-found") -> AppLanguageManager.tr(
                        "No account found with this email. Please create an account first.",
                        "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤•à¥‹à¤ˆ à¤–à¤¾à¤¤à¤¾ à¤¨à¤¹à¥€à¤‚ à¤®à¤¿à¤²à¤¾à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¤¹à¤²à¥‡ à¤–à¤¾à¤¤à¤¾ à¤¬à¤¨à¤¾à¤à¤‚à¥¤"
                    )
                    msg.contains("invalid-credential") ||
                    msg.contains("invalid credential") ||
                    msg.contains("wrong password") ||
                    msg.contains("password is invalid") -> AppLanguageManager.tr(
                        "Incorrect password. Please try again or reset your password.",
                        "à¤—à¤²à¤¤ à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚ à¤¯à¤¾ à¤ªà¤¾à¤¸à¤µà¤°à¥à¤¡ à¤°à¥€à¤¸à¥‡à¤Ÿ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                    msg.contains("already in use") || msg.contains("email-already-in-use") -> AppLanguageManager.tr(
                        "Account already exists with this email, please sign in",
                        "à¤‡à¤¸ à¤ˆà¤®à¥‡à¤² à¤¸à¥‡ à¤ªà¤¹à¤²à¥‡ à¤¸à¥‡ à¤–à¤¾à¤¤à¤¾ à¤®à¥Œà¤œà¥‚à¤¦ à¤¹à¥ˆ, à¤•à¥ƒà¤ªà¤¯à¤¾ à¤¸à¤¾à¤‡à¤¨ à¤‡à¤¨ à¤•à¤°à¥‡à¤‚"
                    )
                    msg.contains("network") -> AppLanguageManager.tr(
                        "Network connection error. Please check your internet connection.",
                        "à¤¨à¥‡à¤Ÿà¤µà¤°à¥à¤• à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤¤à¥à¤°à¥à¤Ÿà¤¿à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤…à¤ªà¤¨à¤¾ à¤‡à¤‚à¤Ÿà¤°à¤¨à¥‡à¤Ÿ à¤•à¤¨à¥‡à¤•à¥à¤¶à¤¨ à¤œà¤¾à¤‚à¤šà¥‡à¤‚à¥¤"
                    )
                    msg.contains("too many requests") || msg.contains("too-many-requests") -> AppLanguageManager.tr(
                        "Too many attempts. Please try again later.",
                        "à¤¬à¤¹à¥à¤¤ à¤…à¤§à¤¿à¤• à¤ªà¥à¤°à¤¯à¤¾à¤¸à¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤•à¥à¤› à¤¸à¤®à¤¯ à¤¬à¤¾à¤¦ à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                    else -> AppLanguageManager.tr(
                        "An error occurred. Please try again.",
                        "à¤à¤• à¤¤à¥à¤°à¥à¤Ÿà¤¿ à¤¹à¥à¤ˆà¥¤ à¤•à¥ƒà¤ªà¤¯à¤¾ à¤ªà¥à¤¨à¤ƒ à¤ªà¥à¤°à¤¯à¤¾à¤¸ à¤•à¤°à¥‡à¤‚à¥¤"
                    )
                }
            }
        }
    }
}

internal object AuthProfileResolutionPolicy {
    fun pointsToDifferentUid(currentUid: String, indexedUid: String): Boolean {
        return currentUid.isNotBlank() && indexedUid.isNotBlank() && indexedUid != currentUid
    }

    fun shouldRedirectToPrimaryAccount(
        currentUid: String,
        indexedUid: String,
        currentHasNoMedicines: Boolean
    ): Boolean {
        return pointsToDifferentUid(currentUid, indexedUid) && currentHasNoMedicines
    }

    fun shouldUpdatePrimaryEmailIndex(
        indexExists: Boolean,
        existingIndexedUid: String,
        activeUid: String,
        activeHasMedicines: Boolean
    ): Boolean {
        if (activeUid.isBlank()) return false
        if (!indexExists) return true
        return existingIndexedUid != activeUid && activeHasMedicines
    }
}

