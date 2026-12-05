package com.example.mayuranddhyeyinternshipproject.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedMateWidgetDao {

    @Query("SELECT * FROM today_doses WHERE dateKey = :dateKey ORDER BY scheduledTime ASC")
    fun observeTodayDoses(dateKey: String): Flow<List<TodayDose>>

    @Query("SELECT * FROM today_doses WHERE dateKey = :dateKey ORDER BY scheduledTime ASC")
    suspend fun getTodayDoses(dateKey: String): List<TodayDose>

    @Query("SELECT * FROM today_doses WHERE dateKey = :dateKey AND status = 'PENDING' ORDER BY scheduledTime ASC")
    suspend fun getPendingDoses(dateKey: String): List<TodayDose>

    @Query("SELECT * FROM today_doses WHERE id = :doseId LIMIT 1")
    suspend fun getDoseById(doseId: String): TodayDose?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTodayDoses(doses: List<TodayDose>)

    @Query("UPDATE today_doses SET status = :status WHERE id = :doseId")
    suspend fun markDoseStatus(doseId: String, status: String)

    @Query("DELETE FROM today_doses WHERE dateKey != :currentDateKey")
    suspend fun deleteDosesFromOtherDates(currentDateKey: String)

    @Query("DELETE FROM today_doses WHERE dateKey = :dateKey AND id NOT IN (:activeIds)")
    suspend fun deleteRemovedDosesForDate(dateKey: String, activeIds: List<String>)

    @Query("DELETE FROM today_doses WHERE dateKey = :dateKey")
    suspend fun clearDosesForDate(dateKey: String)

    @Query("DELETE FROM today_doses")
    suspend fun clearAllTodayDoses()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingSync(pendingSync: PendingSync): Long

    @Query("SELECT * FROM pending_sync ORDER BY createdAt ASC")
    suspend fun getAllPendingSyncs(): List<PendingSync>

    @Query("SELECT doseId FROM pending_sync WHERE action = :action")
    suspend fun getPendingSyncDoseIds(action: String = PendingSync.ACTION_MARK_TAKEN): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM pending_sync WHERE doseId = :doseId AND action = :action)")
    suspend fun hasPendingSyncForDose(doseId: String, action: String = PendingSync.ACTION_MARK_TAKEN): Boolean

    @Query("DELETE FROM pending_sync WHERE id = :id")
    suspend fun deletePendingSyncById(id: Long)

    @Query("DELETE FROM pending_sync")
    suspend fun clearAllPendingSyncs()
}
