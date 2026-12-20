package com.example.mayuranddhyeyinternshipproject.data.repository

import android.util.Log
import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class AiQuotaCommitResult(
    val record: AiDailyUsageRecord,
    val shouldShowLowWarning: Boolean
)

enum class AiQuotaSyncError {
    PERMISSION_DENIED,
    NETWORK_OR_TIMEOUT,
    UNKNOWN
}

/**
 * Syncs per-user daily AI quota in Cloud Firestore under
 * `users/{userId}/ai_quota/daily` using server-assigned `updatedAt` timestamps
 * (`FieldValue.serverTimestamp()`) so uninstalling/reinstalling the app, clearing
 * app data, switching devices, or changing the phone clock cannot reset the quota.
 */
class AiDailyQuotaRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "AiDailyQuotaRepo"
        private const val SUBCOLLECTION_AI_QUOTA = "ai_quota"
        private const val DOC_DAILY = "daily"
        private const val FIELD_DAY_KEY = "dayKey"
        private const val FIELD_REQUESTS_USED = "requestsUsed"
        private const val FIELD_TOKENS_USED = "tokensUsed"
        private const val FIELD_LOW_WARNING_SHOWN = "lowWarningShownForDay"
        private const val FIELD_UPDATED_AT = "updatedAt"

        private const val SERVER_TIMEOUT_MS = 12_000L
        private const val MAX_REQUESTS_SCHEMA_CAP = 100
        private const val MAX_TOKENS_SCHEMA_CAP = 500_000

        fun classifyError(error: Throwable?): AiQuotaSyncError {
            val fsEx = error as? FirebaseFirestoreException
            val msg = (error?.message ?: "").lowercase()
            return when {
                fsEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    msg.contains("permission_denied") ||
                    msg.contains("permission denied") -> AiQuotaSyncError.PERMISSION_DENIED
                fsEx?.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                    fsEx?.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
                    msg.contains("timeout") ||
                    msg.contains("timed out") ||
                    msg.contains("unavailable") ||
                    msg.contains("offline") ||
                    msg.contains("unable to resolve host") -> AiQuotaSyncError.NETWORK_OR_TIMEOUT
                else -> AiQuotaSyncError.UNKNOWN
            }
        }
    }

    private fun quotaDocRef(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection(SUBCOLLECTION_AI_QUOTA)
            .document(DOC_DAILY)

    private fun isGuestOrBlank(userId: String): Boolean =
        userId.isBlank() || userId == "guest"

    private fun mapSnapshot(snapshot: DocumentSnapshot): AiDailyUsageRecord? {
        if (!snapshot.exists()) return null
        val serverDayKey = snapshot.getTimestamp(FIELD_UPDATED_AT)
            ?.toDate()
            ?.let { AiDailyQuotaPolicy.dayKeyFor(it.time) }
            .orEmpty()
        val fallbackDayKey = snapshot.getString(FIELD_DAY_KEY).orEmpty()
        val dayKey = serverDayKey.ifBlank { fallbackDayKey }
        return AiDailyUsageRecord(
            dayKey = dayKey,
            requestsUsed = snapshot.getLong(FIELD_REQUESTS_USED)?.toInt()?.coerceAtLeast(0) ?: 0,
            tokensUsed = snapshot.getLong(FIELD_TOKENS_USED)?.toInt()?.coerceAtLeast(0) ?: 0,
            lowWarningShownForDay = snapshot.getBoolean(FIELD_LOW_WARNING_SHOWN) ?: false
        )
    }

    /**
     * Writes strictly the 4 schema fields validated by `firestore.rules`.
     * Day tracking uses server-assigned `updatedAt` (`request.time`) rather than a
     * client-generated date string so device clock skew cannot cause write denials.
     */
    private fun toWriteMap(record: AiDailyUsageRecord): Map<String, Any> = mapOf(
        FIELD_REQUESTS_USED to record.requestsUsed.coerceIn(0, MAX_REQUESTS_SCHEMA_CAP),
        FIELD_TOKENS_USED to record.tokensUsed.coerceIn(0, MAX_TOKENS_SCHEMA_CAP),
        FIELD_LOW_WARNING_SHOWN to record.lowWarningShownForDay,
        FIELD_UPDATED_AT to FieldValue.serverTimestamp()
    )

    private suspend fun refreshAuthTokenIfPermissionDenied(error: Throwable): Boolean {
        if (classifyError(error) != AiQuotaSyncError.PERMISSION_DENIED) return false
        return try {
            FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Fetches the authoritative daily AI quota directly from the Firestore server.
     * Retries once after forcing an Auth ID token refresh if PERMISSION_DENIED occurs.
     */
    suspend fun fetchServerQuota(userId: String): Result<AiDailyUsageRecord?> {
        if (isGuestOrBlank(userId)) return Result.success(null)
        return try {
            val doc = withTimeout(SERVER_TIMEOUT_MS) {
                quotaDocRef(userId).get(Source.SERVER).await()
            }
            Result.success(mapSnapshot(doc))
        } catch (firstError: Exception) {
            if (refreshAuthTokenIfPermissionDenied(firstError)) {
                try {
                    val doc = withTimeout(SERVER_TIMEOUT_MS) {
                        quotaDocRef(userId).get(Source.SERVER).await()
                    }
                    return Result.success(mapSnapshot(doc))
                } catch (retryError: Exception) {
                    if (BuildConfig.DEBUG) {
                        Log.w(TAG, "fetchServerQuota retry failed: ${retryError::class.java.simpleName}: ${retryError.message}")
                    }
                    return Result.failure(retryError)
                }
            }
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "fetchServerQuota failed: ${firstError::class.java.simpleName}: ${firstError.message}")
            }
            Result.failure(firstError)
        }
    }

    /**
     * Streams live updates to the user's daily AI quota document so multiple devices
     * remain aligned in real time.
     */
    fun observeQuota(userId: String): Flow<AiDailyUsageRecord?> = callbackFlow {
        if (isGuestOrBlank(userId)) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = quotaDocRef(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                if (BuildConfig.DEBUG) {
                    Log.w(TAG, "observeQuota error: ${error.code}: ${error.message}")
                }
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(mapSnapshot(snapshot))
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Backs up local usage to Firestore only if today's local counters exceed the
     * remote document (e.g., after upgrading from a local-only build or recovering
     * from a temporary offline write). Never lowers or resets remote counters.
     */
    suspend fun pushLocalIfHigher(
        userId: String,
        localRecord: AiDailyUsageRecord
    ): Result<AiDailyUsageRecord> = withContext(NonCancellable) {
        if (isGuestOrBlank(userId)) return@withContext Result.success(localRecord)
        runQuotaTransactionWithRetry(userId) { docRef ->
            firestore.runTransaction { transaction ->
                val remote = mapSnapshot(transaction.get(docRef))
                if (AiDailyQuotaPolicy.isHigherUsageForToday(localRecord, remote)) {
                    val merged = AiDailyQuotaPolicy.merge(
                        primary = remote ?: AiDailyUsageRecord(),
                        secondary = localRecord
                    )
                    transaction.set(docRef, toWriteMap(merged))
                    merged
                } else {
                    remote ?: localRecord
                }
            }.await()
        }
    }

    /**
     * Atomically merges local and remote counters, increments usage for one successful
     * AI generation, marks low-quota warning when threshold is crossed, and persists
     * the authoritative record to Firestore inside NonCancellable so navigating away
     * cannot drop the write.
     */
    suspend fun commitUsageSuccess(
        userId: String,
        localFallback: AiDailyUsageRecord,
        tokensConsumed: Int
    ): Result<AiQuotaCommitResult> = withContext(NonCancellable) {
        if (isGuestOrBlank(userId)) {
            var next = AiDailyQuotaPolicy.recordSuccess(localFallback, tokensConsumed)
            val status = AiDailyQuotaPolicy.evaluate(next)
            val warn = (status.level == AiQuotaLevel.LOW || status.level == AiQuotaLevel.EXHAUSTED) &&
                !next.lowWarningShownForDay
            if (warn) {
                next = AiDailyQuotaPolicy.markLowWarningShown(next)
            }
            return@withContext Result.success(AiQuotaCommitResult(next, warn))
        }

        runQuotaTransactionWithRetry(userId) { docRef ->
            firestore.runTransaction { transaction ->
                val remote = mapSnapshot(transaction.get(docRef)) ?: AiDailyUsageRecord()
                val base = AiDailyQuotaPolicy.merge(remote, localFallback)
                var next = AiDailyQuotaPolicy.recordSuccess(base, tokensConsumed)
                val nextStatus = AiDailyQuotaPolicy.evaluate(next)
                val shouldWarn = (nextStatus.level == AiQuotaLevel.LOW || nextStatus.level == AiQuotaLevel.EXHAUSTED) &&
                    !next.lowWarningShownForDay
                if (shouldWarn) {
                    next = AiDailyQuotaPolicy.markLowWarningShown(next)
                }
                transaction.set(docRef, toWriteMap(next))
                AiQuotaCommitResult(record = next, shouldShowLowWarning = shouldWarn)
            }.await()
        }
    }

    /**
     * Atomically marks today's quota as exhausted in Firestore when the upstream AI
     * service reports a rate-limit / quota exhaustion error.
     */
    suspend fun commitExhausted(
        userId: String,
        localFallback: AiDailyUsageRecord
    ): Result<AiDailyUsageRecord> = withContext(NonCancellable) {
        if (isGuestOrBlank(userId)) {
            return@withContext Result.success(AiDailyQuotaPolicy.markExhausted(localFallback))
        }
        runQuotaTransactionWithRetry(userId) { docRef ->
            firestore.runTransaction { transaction ->
                val remote = mapSnapshot(transaction.get(docRef)) ?: AiDailyUsageRecord()
                val base = AiDailyQuotaPolicy.merge(remote, localFallback)
                val exhausted = AiDailyQuotaPolicy.markExhausted(base)
                transaction.set(docRef, toWriteMap(exhausted))
                exhausted
            }.await()
        }
    }

    private suspend fun <T> runQuotaTransactionWithRetry(
        userId: String,
        block: suspend (com.google.firebase.firestore.DocumentReference) -> T
    ): Result<T> {
        val docRef = quotaDocRef(userId)
        return try {
            val value = withTimeout(SERVER_TIMEOUT_MS) { block(docRef) }
            Result.success(value)
        } catch (firstError: Exception) {
            if (refreshAuthTokenIfPermissionDenied(firstError)) {
                try {
                    val value = withTimeout(SERVER_TIMEOUT_MS) { block(docRef) }
                    return Result.success(value)
                } catch (retryError: Exception) {
                    if (BuildConfig.DEBUG) {
                        Log.w(TAG, "quota transaction retry failed: ${retryError::class.java.simpleName}: ${retryError.message}")
                    }
                    return Result.failure(retryError)
                }
            }
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "quota transaction failed: ${firstError::class.java.simpleName}: ${firstError.message}")
            }
            Result.failure(firstError)
        }
    }
}
