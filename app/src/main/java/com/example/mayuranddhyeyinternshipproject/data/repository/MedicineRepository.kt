package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Locale

/**
 * Handles Firestore persistence for user's medicines under "users/{userId}/medicines".
 */
class MedicineRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun getMedicinesCollection(userId: String) =
        firestore.collection("users").document(userId).collection("medicines")

    /**
     * Refreshes the Firebase Auth ID token and ensures the parent users/{userId} document exists
     * so Firestore security rules (token.email_verified and rateLimitedUntil checks) succeed cleanly.
     */
    private suspend fun refreshSessionAndEnsureProfile(userId: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            try {
                currentUser.reload().await()
            } catch (ignored: Exception) {}
            try {
                currentUser.getIdToken(true).await()
            } catch (ignored: Exception) {}

            try {
                val userDocRef = firestore.collection("users").document(userId)
                val snapshot = userDocRef.get().await()
                if (!snapshot.exists()) {
                    val email = (currentUser.email ?: "").trim().lowercase(Locale.ROOT)
                    val fallbackName = currentUser.displayName?.takeIf { it.isNotBlank() }
                        ?: email.substringBefore("@").ifBlank { "MedMate User" }
                    val profile = UserProfile(
                        uid = userId,
                        fullName = fallbackName,
                        email = email,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    userDocRef.set(profile).await()
                }
            } catch (ignored: Exception) {}
        }
    }

    private suspend fun isUserActuallyRateLimited(userId: String): Boolean {
        return try {
            val doc = firestore.collection("users").document(userId).get().await()
            val rateLimitedUntil = doc.getTimestamp("rateLimitedUntil") ?: return false
            rateLimitedUntil.toDate().time > System.currentTimeMillis()
        } catch (ignored: Exception) {
            false
        }
    }

    private suspend fun mapWriteError(userId: String, e: Exception): Exception {
        val isPermissionDenied = (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            (e.localizedMessage?.lowercase(Locale.ROOT)?.contains("permission") == true)

        if (isPermissionDenied) {
            if (isUserActuallyRateLimited(userId)) {
                return IllegalStateException(
                    AppLanguageManager.tr(
                        "Too many actions today. Please try again later.",
                        "आज बहुत अधिक प्रयास हो चुके हैं। कृपया बाद में पुनः प्रयास करें।"
                    )
                )
            }
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null && !currentUser.isEmailVerified &&
                currentUser.providerData.none { it.providerId == "google.com" }
            ) {
                return IllegalStateException(
                    AppLanguageManager.tr(
                        "Please verify your email address first before saving medicines.",
                        "दवाइयां सहेजने से पहले कृपया अपना ईमेल पता सत्यापित करें।"
                    )
                )
            }
            return IllegalStateException(
                AppLanguageManager.tr(
                    "Permission denied by database rules. Please check your verification or publish latest Firestore rules.",
                    "डेटाबेस नियमों द्वारा अनुमति अस्वीकृत। कृपया अपना सत्यापन जांचें या नवीनतम Firestore नियम प्रकाशित करें।"
                )
            )
        }
        return e
    }

    /**
     * Real-time stream of all medicines for a user.
     */
    fun getMedicinesStream(userId: String): Flow<List<Medicine>> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = getMedicinesCollection(userId)
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toObject(Medicine::class.java) } ?: emptyList()
                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Fetches a single medicine by id.
     */
    suspend fun getMedicine(userId: String, medicineId: String): Medicine? {
        return try {
            val doc = getMedicinesCollection(userId).document(medicineId).get().await()
            doc.toObject(Medicine::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Adds a new medicine with an auto-generated id.
     */
    suspend fun addMedicine(userId: String, medicine: Medicine): Result<String> {
        val docRef = getMedicinesCollection(userId).document()
        val newMedicine = medicine.copy(
            id = docRef.id,
            userId = userId,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return try {
            docRef.set(newMedicine).await()
            Result.success(docRef.id)
        } catch (firstError: Exception) {
            val firstMsg = firstError.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (firstMsg.contains("permission") ||
                (firstError as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            ) {
                refreshSessionAndEnsureProfile(userId)
                try {
                    docRef.set(newMedicine).await()
                    return Result.success(docRef.id)
                } catch (retryError: Exception) {
                    return Result.failure(mapWriteError(userId, retryError))
                }
            }
            Result.failure(mapWriteError(userId, firstError))
        }
    }

    /**
     * Updates an existing medicine.
     */
    suspend fun updateMedicine(userId: String, medicine: Medicine): Result<Unit> {
        val updated = medicine.copy(
            userId = userId,
            updatedAt = System.currentTimeMillis()
        )
        return try {
            getMedicinesCollection(userId).document(medicine.id).set(updated).await()
            Result.success(Unit)
        } catch (firstError: Exception) {
            val firstMsg = firstError.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (firstMsg.contains("permission") ||
                (firstError as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            ) {
                refreshSessionAndEnsureProfile(userId)
                try {
                    getMedicinesCollection(userId).document(medicine.id).set(updated).await()
                    return Result.success(Unit)
                } catch (retryError: Exception) {
                    return Result.failure(mapWriteError(userId, retryError))
                }
            }
            Result.failure(mapWriteError(userId, firstError))
        }
    }

    /**
     * Deletes a medicine.
     */
    suspend fun deleteMedicine(userId: String, medicineId: String): Result<Unit> {
        return try {
            getMedicinesCollection(userId).document(medicineId).delete().await()
            Result.success(Unit)
        } catch (firstError: Exception) {
            val firstMsg = firstError.localizedMessage?.lowercase(Locale.ROOT) ?: ""
            if (firstMsg.contains("permission") ||
                (firstError as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            ) {
                refreshSessionAndEnsureProfile(userId)
                try {
                    getMedicinesCollection(userId).document(medicineId).delete().await()
                    return Result.success(Unit)
                } catch (retryError: Exception) {
                    return Result.failure(mapWriteError(userId, retryError))
                }
            }
            Result.failure(mapWriteError(userId, firstError))
        }
    }
}
