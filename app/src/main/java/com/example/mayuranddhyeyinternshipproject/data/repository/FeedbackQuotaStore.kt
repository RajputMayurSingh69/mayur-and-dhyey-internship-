package com.example.mayuranddhyeyinternshipproject.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.feedbackQuotaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "medmate_feedback_quota"
)

data class FeedbackQuotaRecord(
    val dateKey: String = "",
    val count: Int = 0
)

/**
 * Pure Kotlin validation and daily feedback limit rules (up to 5 feedbacks per day).
 */
object FeedbackQuotaPolicy {
    const val MAX_FEEDBACK_CHARS = 1000
    const val MAX_FEEDBACKS_PER_DAY = 5

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun effectiveCountForDate(record: FeedbackQuotaRecord, dateKey: String): Int {
        return if (record.dateKey == dateKey) record.count.coerceAtLeast(0) else 0
    }

    fun canSendToday(record: FeedbackQuotaRecord, dateKey: String = todayDateKey()): Boolean {
        return effectiveCountForDate(record, dateKey) < MAX_FEEDBACKS_PER_DAY
    }

    fun recordSentToday(record: FeedbackQuotaRecord, dateKey: String = todayDateKey()): FeedbackQuotaRecord {
        val nextCount = effectiveCountForDate(record, dateKey) + 1
        return FeedbackQuotaRecord(
            dateKey = dateKey,
            count = nextCount
        )
    }

    fun isValidMessage(rawText: String): Boolean {
        val trimmed = rawText.trim()
        return trimmed.isNotEmpty() && trimmed.length <= MAX_FEEDBACK_CHARS
    }
}

/**
 * Stores daily feedback submission count and date in Jetpack DataStore.
 */
class FeedbackQuotaStore(context: Context) {

    private val dataStore = context.applicationContext.feedbackQuotaDataStore

    private fun dateKeyPref(userId: String) =
        stringPreferencesKey("feedback_date_${userId.ifBlank { "default" }}")

    private fun countKeyPref(userId: String) =
        intPreferencesKey("feedback_count_${userId.ifBlank { "default" }}")

    suspend fun getQuotaRecord(userId: String): FeedbackQuotaRecord {
        val prefs = dataStore.data.first()
        return FeedbackQuotaRecord(
            dateKey = prefs[dateKeyPref(userId)].orEmpty(),
            count = prefs[countKeyPref(userId)] ?: 0
        )
    }

    suspend fun recordFeedbackSent(userId: String, dateKey: String = FeedbackQuotaPolicy.todayDateKey()) {
        dataStore.edit { prefs ->
            val current = FeedbackQuotaRecord(
                dateKey = prefs[dateKeyPref(userId)].orEmpty(),
                count = prefs[countKeyPref(userId)] ?: 0
            )
            val updated = FeedbackQuotaPolicy.recordSentToday(current, dateKey)
            prefs[dateKeyPref(userId)] = updated.dateKey
            prefs[countKeyPref(userId)] = updated.count
        }
    }
}
