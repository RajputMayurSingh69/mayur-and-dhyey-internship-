package com.example.mayuranddhyeyinternshipproject.data.repository

import android.util.Log
import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.TimeZone

/**
 * Persists per-email password reset link quota in Cloud Firestore under
 * `password_reset_quota/{sha256}` using server-assigned `updatedAt` timestamps
 * (`FieldValue.serverTimestamp()`) so uninstalling/reinstalling the app, clearing
 * app data, switching devices, or changing the phone clock cannot reset the
 * 5/month or 1/day (24-hour) password reset quota.
 */
class PasswordResetQuotaRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "PwdResetQuotaRepo"
        const val COLLECTION_PASSWORD_RESET_QUOTA = "password_reset_quota"
        private const val FIELD_MONTHLY_COUNT = "monthlyCount"
        private const val FIELD_UPDATED_AT = "updatedAt"
        private const val SERVER_TIMEOUT_MS = 12_000L

        val UTC: TimeZone = TimeZone.getTimeZone("UTC")
    }

    private fun docRefFor(emailHash: String) =
        firestore.collection(COLLECTION_PASSWORD_RESET_QUOTA).document(emailHash)

    private fun mapSnapshot(snapshot: DocumentSnapshot): PasswordResetUsageRecord? {
        if (!snapshot.exists()) return null
        val serverMillis = snapshot.getTimestamp(FIELD_UPDATED_AT)?.toDate()?.time ?: 0L
        val monthlyCount = snapshot.getLong(FIELD_MONTHLY_COUNT)
            ?.toInt()
            ?.coerceIn(0, PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH)
            ?: 0
        if (serverMillis <= 0L) return null
        return PasswordResetUsageRecord(
            monthKey = PasswordResetQuotaPolicy.monthKeyFor(serverMillis, UTC),
            monthlyCount = monthlyCount,
            lastResetMillis = serverMillis,
            lastResetDayKey = PasswordResetQuotaPolicy.dayKeyFor(serverMillis, UTC)
        )
    }

    /**
     * Fetches the authoritative password reset usage record directly from Firestore server.
     * Returns null inside Result.success if no reset has ever been recorded for this email.
     */
    suspend fun fetchServerUsage(email: String): Result<PasswordResetUsageRecord?> {
        val emailHash = AuthRepository.hashEmailForIndex(email)
        return try {
            val snapshot = withTimeout(SERVER_TIMEOUT_MS) {
                docRefFor(emailHash).get(Source.SERVER).await()
            }
            Result.success(mapSnapshot(snapshot))
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "fetchServerUsage failed: ${e::class.java.simpleName}: ${e.message}")
            }
            Result.failure(e)
        }
    }

    /**
     * Atomically records one password reset link sent on the Firestore server inside
     * NonCancellable so navigating away or closing the app cannot skip the quota write.
     * Uses `FieldValue.serverTimestamp()` so the server enforces the exact UTC month and
     * 24-hour cooldown window.
     */
    suspend fun commitResetSent(
        email: String,
        localFallback: PasswordResetUsageRecord = PasswordResetUsageRecord()
    ): Result<PasswordResetUsageRecord> = withContext(NonCancellable) {
        val emailHash = AuthRepository.hashEmailForIndex(email)
        val docRef = docRefFor(emailHash)
        try {
            val updated = withTimeout(SERVER_TIMEOUT_MS) {
                firestore.runTransaction { transaction ->
                    val remote = mapSnapshot(transaction.get(docRef))
                    val nowMillis = System.currentTimeMillis()
                    val currentMonthKey = PasswordResetQuotaPolicy.monthKeyFor(nowMillis, UTC)
                    val remoteCountThisMonth = if (remote != null && remote.monthKey == currentMonthKey) {
                        remote.monthlyCount.coerceIn(0, PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH)
                    } else {
                        0
                    }
                    val nextCount = if (remote == null || remote.monthKey != currentMonthKey) {
                        1
                    } else {
                        (remoteCountThisMonth + 1).coerceAtMost(PasswordResetQuotaPolicy.MAX_RESETS_PER_MONTH)
                    }
                    transaction.set(
                        docRef,
                        mapOf(
                            FIELD_MONTHLY_COUNT to nextCount,
                            FIELD_UPDATED_AT to FieldValue.serverTimestamp()
                        )
                    )
                    PasswordResetUsageRecord(
                        monthKey = currentMonthKey,
                        monthlyCount = nextCount,
                        lastResetMillis = nowMillis,
                        lastResetDayKey = PasswordResetQuotaPolicy.dayKeyFor(nowMillis, UTC)
                    )
                }.await()
            }
            Result.success(updated)
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "commitResetSent failed: ${e::class.java.simpleName}: ${e.message}")
            }
            // Do not pretend server persistence succeeded; return failure so caller can surface accurately.
            val fallback = PasswordResetQuotaPolicy.recordResetSent(
                record = localFallback,
                nowMillis = System.currentTimeMillis(),
                timeZone = UTC
            )
            Result.failure(PasswordResetQuotaCommitException(fallback, e))
        }
    }
}

class PasswordResetQuotaCommitException(
    val localUpdatedRecord: PasswordResetUsageRecord,
    cause: Throwable
) : RuntimeException("Failed to persist password reset quota on server.", cause)
