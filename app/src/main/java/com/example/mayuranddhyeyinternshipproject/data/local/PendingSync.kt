package com.example.mayuranddhyeyinternshipproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room queue of offline widget dose actions waiting to be synced to Cloud Firestore.
 */
@Entity(tableName = "pending_sync")
data class PendingSync(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val doseId: String,
    val action: String,
    val createdAt: Long
) {
    companion object {
        const val ACTION_MARK_TAKEN = "MARK_TAKEN"
    }
}
