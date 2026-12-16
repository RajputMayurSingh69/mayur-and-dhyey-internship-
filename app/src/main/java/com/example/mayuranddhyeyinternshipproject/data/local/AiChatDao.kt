package com.example.mayuranddhyeyinternshipproject.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AiChatDao {

    @Query("SELECT * FROM ai_chat_messages WHERE userId = :userId ORDER BY createdAt ASC, id ASC")
    fun observeMessages(userId: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages WHERE userId = :userId AND isError = 0 ORDER BY createdAt DESC, id DESC LIMIT :limit")
    suspend fun getRecentMessages(userId: String, limit: Int = 12): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiChatMessageEntity): Long

    @Query("DELETE FROM ai_chat_messages WHERE userId = :userId")
    suspend fun clearMessages(userId: String)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAllMessages()
}
