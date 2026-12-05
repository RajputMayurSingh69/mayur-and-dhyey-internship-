package com.example.mayuranddhyeyinternshipproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity caching today's scheduled medicine doses for instant offline Home & Widget display.
 */
@Entity(tableName = "today_doses")
data class TodayDose(
    @PrimaryKey
    val id: String,
    val medicineId: String,
    val medicineName: String,
    val scheduledTime: Long,
    val status: String,
    val dateKey: String,
    val slotName: String = "",
    val dosage: String = "",
    val scheduledTimeText: String = "",
    val userId: String = ""
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_TAKEN = "TAKEN"
        const val STATUS_MISSED = "MISSED"

        fun buildId(dateKey: String, medicineId: String, slotName: String): String {
            return "${dateKey}_${medicineId}_${slotName}".take(100)
        }
    }
}
