package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Result of atomically recording a dose intake and decrementing medicine stock.
 */
data class DoseTakenResult(
    val record: DoseRecord,
    val updatedStockCount: Int,
    val refillAt: Int,
    val medicineExists: Boolean
)

class OutOfStockException(val medicineName: String) :
    IllegalStateException("Please update the stock details for $medicineName. Stock is 0.")

/**
 * Handles dose intake records, dose evaluation (On Time, Slightly Late, Very Late),
 * and history queries with filters.
 */
class HistoryRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun getHistoryCollection(userId: String) =
        firestore.collection("users").document(userId).collection("history")

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun getCurrentTimeString(): String {
        return SimpleDateFormat("HH:mm", Locale.US).format(Date())
    }

    fun buildHistoryDocumentId(dateKey: String, medicineId: String, slotName: String): String {
        return "${dateKey}_${medicineId}_${slotName}".take(100)
    }

    /**
     * Real-time stream of all history records for a user ordered by timestamp descending.
     */
    fun getHistoryStream(userId: String): Flow<List<DoseRecord>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getHistoryCollection(userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toObject(DoseRecord::class.java) } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Determines dose status according to the app rules:
     * - On time: within ±15 minutes of scheduled time
     * - Slightly late: 15–60 minutes late
     * - Very late: > 60 minutes late
     */
    fun evaluateDoseStatus(scheduledTime: String, takenTime: String): DoseStatus =
        ValidationUtils.evaluateDoseStatus(scheduledTime, takenTime)

    /**
     * Marks a dose as taken inside a Firestore transaction that atomically reads the medicine,
     * decrements stockCount by 1 (never below 0), writes the history record, and updates stockCount.
     * Uses deterministic document IDs so retries or widget-to-app overlap never create duplicates.
     */
    suspend fun recordDoseTakenWithStock(
        userId: String,
        medicine: Medicine,
        slot: TimeSlot,
        scheduledTime: String,
        documentId: String? = null,
        takenAtMillis: Long? = null
    ): Result<DoseTakenResult> {
        return try {
            val nowMillis = takenAtMillis ?: System.currentTimeMillis()
            val actionDate = Date(nowMillis)
            val nowTime = SimpleDateFormat("HH:mm", Locale.US).format(actionDate)
            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(actionDate)
            val status = evaluateDoseStatus(scheduledTime, nowTime)

            val resolvedDocId = (documentId ?: buildHistoryDocumentId(todayDate, medicine.id, slot.name)).take(100)
            val historyDocRef = getHistoryCollection(userId).document(resolvedDocId)
            val medicineDocRef = firestore.collection("users")
                .document(userId)
                .collection("medicines")
                .document(medicine.id)

            val record = DoseRecord(
                id = historyDocRef.id,
                userId = userId,
                medicineId = medicine.id,
                medicineName = medicine.name,
                dosage = medicine.dosage,
                slot = slot.name,
                scheduledTime = scheduledTime,
                takenTime = nowTime,
                date = todayDate,
                status = status.name,
                timestamp = nowMillis
            )

            suspend fun executeTransaction(): DoseTakenResult {
                return firestore.runTransaction { transaction ->
                    val existingHistorySnap = transaction.get(historyDocRef)
                    val medSnapshot = transaction.get(medicineDocRef)
                    val medicineExists = medSnapshot.exists()
                    val currentStock = (medSnapshot.getLong("stockCount")?.toInt() ?: medicine.stockCount)
                        .coerceIn(0, 10000)
                    val refillAt = (medSnapshot.getLong("refillAt")?.toInt() ?: medicine.refillAt)
                        .coerceIn(0, 10000)

                    if (existingHistorySnap.exists()) {
                        val existingRecord = existingHistorySnap.toObject(DoseRecord::class.java) ?: record
                        return@runTransaction DoseTakenResult(
                            record = existingRecord,
                            updatedStockCount = currentStock,
                            refillAt = refillAt,
                            medicineExists = medicineExists
                        )
                    }

                    if (medicineExists && currentStock <= 0) {
                        throw OutOfStockException(medicine.name)
                    }

                    val newStock = (currentStock - 1).coerceAtLeast(0)

                    transaction.set(historyDocRef, record)
                    if (medicineExists) {
                        val updates = mutableMapOf<String, Any>(
                            "stockCount" to newStock,
                            "updatedAt" to nowMillis
                        )
                        if (!medSnapshot.contains("createdAt")) {
                            updates["createdAt"] = nowMillis
                        }
                        transaction.update(medicineDocRef, updates)
                    }

                    DoseTakenResult(
                        record = record,
                        updatedStockCount = newStock,
                        refillAt = refillAt,
                        medicineExists = medicineExists
                    )
                }.await()
            }

            try {
                Result.success(executeTransaction())
            } catch (firstError: Exception) {
                val firstMsg = firstError.localizedMessage?.lowercase(Locale.ROOT) ?: ""
                if (firstMsg.contains("permission")) {
                    try {
                        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.reload()?.await()
                        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()
                    } catch (ignored: Exception) {}
                    try {
                        return Result.success(executeTransaction())
                    } catch (retryError: Exception) {
                        return Result.failure(retryError)
                    }
                }
                Result.failure(firstError)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marks a dose as taken and logs it in Firestore history.
     */
    suspend fun recordDoseTaken(
        userId: String,
        medicine: Medicine,
        slot: TimeSlot,
        scheduledTime: String
    ): Result<DoseRecord> {
        return recordDoseTakenWithStock(
            userId = userId,
            medicine = medicine,
            slot = slot,
            scheduledTime = scheduledTime
        ).map { it.record }
    }
}
