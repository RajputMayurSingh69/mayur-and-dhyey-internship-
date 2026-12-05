package com.example.mayuranddhyeyinternshipproject.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [TodayDose::class, PendingSync::class],
    version = 1,
    exportSchema = false
)
abstract class MedMateDatabase : RoomDatabase() {

    abstract fun widgetDao(): MedMateWidgetDao

    /**
     * Synchronizes today's doses from the Home screen snapshot into Room while preserving any
     * offline-taken statuses still waiting in PendingSync. Returns true if stored rows changed.
     */
    suspend fun syncTodayDosesPreservingPending(
        todayKey: String,
        freshDoses: List<TodayDose>
    ): Boolean {
        return withTransaction {
            val dao = widgetDao()
            dao.deleteDosesFromOtherDates(todayKey)

            val pendingTakenIds = dao.getPendingSyncDoseIds(PendingSync.ACTION_MARK_TAKEN).toSet()
            val mergedDoses = freshDoses.map { dose ->
                if (pendingTakenIds.contains(dose.id)) {
                    dose.copy(status = TodayDose.STATUS_TAKEN)
                } else {
                    dose
                }
            }.sortedBy { it.scheduledTime }

            val existing = dao.getTodayDoses(todayKey).sortedBy { it.scheduledTime }
            if (existing == mergedDoses) {
                return@withTransaction false
            }

            if (mergedDoses.isEmpty()) {
                dao.clearDosesForDate(todayKey)
            } else {
                dao.deleteRemovedDosesForDate(todayKey, mergedDoses.map { it.id })
                dao.upsertTodayDoses(mergedDoses)
            }
            true
        }
    }

    /**
     * Marks a dose as TAKEN locally and queues a PendingSync item inside one atomic transaction.
     */
    suspend fun markDoseTakenOffline(
        doseId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        return withTransaction {
            val dao = widgetDao()
            val current = dao.getDoseById(doseId) ?: return@withTransaction false
            if (current.status == TodayDose.STATUS_TAKEN) {
                return@withTransaction false
            }
            dao.markDoseStatus(doseId, TodayDose.STATUS_TAKEN)
            if (!dao.hasPendingSyncForDose(doseId, PendingSync.ACTION_MARK_TAKEN)) {
                dao.insertPendingSync(
                    PendingSync(
                        doseId = doseId,
                        action = PendingSync.ACTION_MARK_TAKEN,
                        createdAt = nowMillis
                    )
                )
            }
            true
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: MedMateDatabase? = null

        fun getInstance(context: Context): MedMateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedMateDatabase::class.java,
                    "medmate_widget.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
