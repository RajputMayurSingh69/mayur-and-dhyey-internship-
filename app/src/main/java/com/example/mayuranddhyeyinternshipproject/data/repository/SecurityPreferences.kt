package com.example.mayuranddhyeyinternshipproject.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.util.Locale

/**
 * Handles encrypted local preferences storage according to Android security guidelines.
 * Sensitive data such as tokens and user preferences are encrypted at rest using AES-256 GCM.
 */
class SecurityPreferences(context: Context) {

    private val prefs: SharedPreferences = getSharedPrefs(context.applicationContext)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var isEyeComfortWarmFilterEnabled: Boolean
        get() = prefs.getBoolean(KEY_EYE_COMFORT_FILTER, false)
        set(value) = prefs.edit().putBoolean(KEY_EYE_COMFORT_FILTER, value).apply()

    var isScreenPrivacyEnabled: Boolean
        get() = prefs.getBoolean(KEY_SCREEN_PRIVACY, false)
        set(value) = prefs.edit().putBoolean(KEY_SCREEN_PRIVACY, value).apply()

    var appLanguageCode: String
        get() = prefs.getString(KEY_APP_LANGUAGE, "en") ?: "en"
        set(value) = prefs.edit().putString(KEY_APP_LANGUAGE, value).apply()

    var cachedUserId: String?
        get() = prefs.getString(KEY_CACHED_USER_ID, null)
        set(value) = prefs.edit().putString(KEY_CACHED_USER_ID, value).apply()

    var cachedUserName: String?
        get() = prefs.getString(KEY_CACHED_USER_NAME, null)
        set(value) = prefs.edit().putString(KEY_CACHED_USER_NAME, value).apply()

    fun isOnboardingCompleted(uid: String): Boolean {
        if (uid.isBlank()) return false
        return prefs.getBoolean("${KEY_ONBOARDING_DONE_PREFIX}$uid", false)
    }

    fun setOnboardingCompleted(uid: String, completed: Boolean) {
        if (uid.isBlank()) return
        prefs.edit().putBoolean("${KEY_ONBOARDING_DONE_PREFIX}$uid", completed).apply()
    }

    fun getRecoveryCleanStartDate(uid: String): Long {
        if (uid.isBlank()) return 0L
        return prefs.getLong("${KEY_RECOVERY_START_PREFIX}$uid", 0L)
    }

    fun setRecoveryCleanStartDate(uid: String, epochMillis: Long) {
        if (uid.isBlank()) return
        prefs.edit().putLong("${KEY_RECOVERY_START_PREFIX}$uid", epochMillis).apply()
    }

    fun getPasswordResetUsage(email: String): PasswordResetUsageRecord {
        val keySuffix = emailQuotaKeySuffix(email)
        if (keySuffix.isEmpty()) return PasswordResetUsageRecord()
        return PasswordResetUsageRecord(
            monthKey = prefs.getString("${KEY_PWD_RESET_MONTH_PREFIX}$keySuffix", "") ?: "",
            monthlyCount = prefs.getInt("${KEY_PWD_RESET_COUNT_PREFIX}$keySuffix", 0),
            lastResetMillis = prefs.getLong("${KEY_PWD_RESET_LAST_TS_PREFIX}$keySuffix", 0L),
            lastResetDayKey = prefs.getString("${KEY_PWD_RESET_LAST_DAY_PREFIX}$keySuffix", "") ?: ""
        )
    }

    fun savePasswordResetUsage(email: String, record: PasswordResetUsageRecord) {
        val keySuffix = emailQuotaKeySuffix(email)
        if (keySuffix.isEmpty()) return
        prefs.edit()
            .putString("${KEY_PWD_RESET_MONTH_PREFIX}$keySuffix", record.monthKey)
            .putInt("${KEY_PWD_RESET_COUNT_PREFIX}$keySuffix", record.monthlyCount)
            .putLong("${KEY_PWD_RESET_LAST_TS_PREFIX}$keySuffix", record.lastResetMillis)
            .putString("${KEY_PWD_RESET_LAST_DAY_PREFIX}$keySuffix", record.lastResetDayKey)
            .apply()
    }

    fun getAiDailyUsage(userId: String): AiDailyUsageRecord {
        val suffix = emailQuotaKeySuffix(userId.ifBlank { "guest" })
        return AiDailyUsageRecord(
            dayKey = prefs.getString("${KEY_AI_DAY_PREFIX}$suffix", "") ?: "",
            requestsUsed = prefs.getInt("${KEY_AI_REQ_PREFIX}$suffix", 0),
            tokensUsed = prefs.getInt("${KEY_AI_TOK_PREFIX}$suffix", 0),
            lowWarningShownForDay = prefs.getBoolean("${KEY_AI_WARN_PREFIX}$suffix", false)
        )
    }

    fun saveAiDailyUsage(userId: String, record: AiDailyUsageRecord) {
        val suffix = emailQuotaKeySuffix(userId.ifBlank { "guest" })
        prefs.edit()
            .putString("${KEY_AI_DAY_PREFIX}$suffix", record.dayKey)
            .putInt("${KEY_AI_REQ_PREFIX}$suffix", record.requestsUsed)
            .putInt("${KEY_AI_TOK_PREFIX}$suffix", record.tokensUsed)
            .putBoolean("${KEY_AI_WARN_PREFIX}$suffix", record.lowWarningShownForDay)
            .apply()
    }

    private fun emailQuotaKeySuffix(email: String): String {
        val normalized = email.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(Locale.ROOT, it) }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        @Volatile
        private var cachedPrefs: SharedPreferences? = null

        private fun getSharedPrefs(appContext: Context): SharedPreferences {
            cachedPrefs?.let { return it }
            return synchronized(this) {
                cachedPrefs ?: try {
                    val masterKey = MasterKey.Builder(appContext)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build()
                    EncryptedSharedPreferences.create(
                        appContext,
                        "medmate_secure_prefs",
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                    )
                } catch (_: Exception) {
                    appContext.getSharedPreferences("medmate_fallback_prefs", Context.MODE_PRIVATE)
                }.also { cachedPrefs = it }
            }
        }

        private const val KEY_DARK_MODE = "pref_dark_mode"
        private const val KEY_EYE_COMFORT_FILTER = "pref_eye_comfort_filter"
        private const val KEY_SCREEN_PRIVACY = "pref_screen_privacy"
        private const val KEY_APP_LANGUAGE = "pref_app_language"
        private const val KEY_CACHED_USER_ID = "pref_cached_user_id"
        private const val KEY_CACHED_USER_NAME = "pref_cached_user_name"
        private const val KEY_ONBOARDING_DONE_PREFIX = "pref_onboarding_done_"
        private const val KEY_RECOVERY_START_PREFIX = "pref_recovery_start_"
        private const val KEY_PWD_RESET_MONTH_PREFIX = "pref_pwd_reset_month_"
        private const val KEY_PWD_RESET_COUNT_PREFIX = "pref_pwd_reset_count_"
        private const val KEY_PWD_RESET_LAST_TS_PREFIX = "pref_pwd_reset_last_ts_"
        private const val KEY_PWD_RESET_LAST_DAY_PREFIX = "pref_pwd_reset_last_day_"
        private const val KEY_AI_DAY_PREFIX = "pref_ai_day_"
        private const val KEY_AI_REQ_PREFIX = "pref_ai_req_"
        private const val KEY_AI_TOK_PREFIX = "pref_ai_tok_"
        private const val KEY_AI_WARN_PREFIX = "pref_ai_warn_"
    }
}
