package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Handles Firestore persistence for user wellness logs (BP readings, Blood Sugar readings,
 * Meditation sessions, Sleep check-ins, Oncology/Recovery notes) under "users/{userId}/wellness_logs".
 */
class WellnessRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun getLogsCollection(userId: String) =
        firestore.collection("users").document(userId).collection("wellness_logs")

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun getWellnessLogsStream(userId: String): Flow<List<WellnessLog>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getLogsCollection(userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toObject(WellnessLog::class.java) } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    suspend fun addWellnessLog(
        userId: String,
        category: String,
        title: String,
        value: String,
        notes: String = ""
    ): Result<WellnessLog> {
        if (userId.isBlank()) {
            return Result.failure(
                IllegalStateException(AppLanguageManager.tr("User not signed in.", "उपयोगकर्ता साइन इन नहीं है।"))
            )
        }
        val docRef = getLogsCollection(userId).document()
        val log = WellnessLog(
            id = docRef.id,
            userId = userId,
            category = category,
            title = title,
            value = value,
            notes = notes,
            date = getTodayDateString(),
            timestamp = System.currentTimeMillis()
        )
        return try {
            docRef.set(log).await()
            Result.success(log)
        } catch (firstError: Exception) {
            val msg = firstError.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (msg.contains("permission")) {
                try {
                    FirebaseAuth.getInstance().currentUser?.reload()?.await()
                    FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()
                    docRef.set(log).await()
                    return Result.success(log)
                } catch (retryError: Exception) {
                    return Result.failure(retryError)
                }
            }
            Result.failure(firstError)
        }
    }
}
