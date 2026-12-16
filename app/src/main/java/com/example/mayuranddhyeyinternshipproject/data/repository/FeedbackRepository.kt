package com.example.mayuranddhyeyinternshipproject.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class FeedbackErrorType {
    EMPTY_MESSAGE,
    DAILY_LIMIT_REACHED,
    SEND_FAILED
}

sealed interface FeedbackSubmitResult {
    data object Success : FeedbackSubmitResult
    data class ValidationOrSendError(val type: FeedbackErrorType) : FeedbackSubmitResult
}

/**
 * Anonymous/minimal-metadata repository saving user feedback to Firestore "feedback"
 * with a 5-per-day DataStore UX quota. Never logs feedback text.
 */
class FeedbackRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend fun submitFeedback(
        context: Context,
        rawMessage: String
    ): FeedbackSubmitResult = withContext(ioDispatcher) {
        val trimmedMessage = rawMessage.trim().take(FeedbackQuotaPolicy.MAX_FEEDBACK_CHARS)
        if (trimmedMessage.isEmpty()) {
            return@withContext FeedbackSubmitResult.ValidationOrSendError(FeedbackErrorType.EMPTY_MESSAGE)
        }

        val uid = auth.currentUser?.uid.orEmpty()
        if (uid.isBlank()) {
            return@withContext FeedbackSubmitResult.ValidationOrSendError(FeedbackErrorType.SEND_FAILED)
        }

        val quotaStore = FeedbackQuotaStore(context)
        val today = FeedbackQuotaPolicy.todayDateKey()
        val currentQuota = quotaStore.getQuotaRecord(uid)
        if (!FeedbackQuotaPolicy.canSendToday(currentQuota, today)) {
            return@withContext FeedbackSubmitResult.ValidationOrSendError(FeedbackErrorType.DAILY_LIMIT_REACHED)
        }

        val payload = hashMapOf<String, Any>(
            "userId" to uid,
            "message" to trimmedMessage,
            "appVersion" to BuildConfig.VERSION_NAME,
            "createdAt" to FieldValue.serverTimestamp()
        )

        return@withContext try {
            val addTask = firestore.collection(COLLECTION_FEEDBACK).add(payload)
            if (!isNetworkAvailable(context)) {
                quotaStore.recordFeedbackSent(uid, today)
                FeedbackSubmitResult.Success
            } else {
                val completed = withTimeoutOrNull(ONLINE_COMMIT_TIMEOUT_MS) {
                    addTask.await()
                    true
                }
                if (completed == true || !addTask.isComplete) {
                    quotaStore.recordFeedbackSent(uid, today)
                    FeedbackSubmitResult.Success
                } else {
                    FeedbackSubmitResult.ValidationOrSendError(FeedbackErrorType.SEND_FAILED)
                }
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            FeedbackSubmitResult.ValidationOrSendError(FeedbackErrorType.SEND_FAILED)
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        const val COLLECTION_FEEDBACK = "feedback"
        private const val ONLINE_COMMIT_TIMEOUT_MS = 4_000L
    }
}
