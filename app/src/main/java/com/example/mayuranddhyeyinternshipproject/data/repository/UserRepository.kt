package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Handles user profile fetching and updating in Cloud Firestore.
 */
class UserRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun getUsersCollection() = firestore.collection("users")

    fun getUserProfileStream(userId: String): Flow<UserProfile?> = callbackFlow {
        if (userId.isEmpty()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = getUsersCollection().document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val profile = snapshot?.toObject(UserProfile::class.java)
                trySend(profile)
            }

        awaitClose { listener.remove() }
    }

    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            val doc = getUsersCollection().document(userId).get().await()
            doc.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Fetches the latest user profile directly from Firestore server so onboarding status
     * reflects real-time database state rather than stale local preferences or cache.
     * Falls back to default cache only if server fetch fails (e.g., offline).
     */
    suspend fun fetchUserProfileFromServer(userId: String): Result<UserProfile?> {
        if (userId.isBlank()) return Result.success(null)
        return try {
            val doc = getUsersCollection().document(userId).get(Source.SERVER).await()
            Result.success(doc.toObject(UserProfile::class.java))
        } catch (serverEx: Exception) {
            try {
                val cachedDoc = getUsersCollection().document(userId).get().await()
                Result.success(cachedDoc.toObject(UserProfile::class.java))
            } catch (cacheEx: Exception) {
                Result.failure(serverEx)
            }
        }
    }

    suspend fun updateProfile(profile: UserProfile): Result<Unit> {
        return try {
            val updated = profile.copy(updatedAt = System.currentTimeMillis())
            getUsersCollection().document(profile.uid).set(updated).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
