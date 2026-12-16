package com.example.mayuranddhyeyinternshipproject.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity storing local MedMate AI Health Assistant & Scanner conversation history per user.
 */
@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: String,
    val role: String,
    val text: String,
    val scannedMedicineJson: String? = null,
    val hasImageAttachment: Boolean = false,
    val isError: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_USER = "USER"
        const val ROLE_ASSISTANT = "ASSISTANT"
    }
}
