package com.example.mayuranddhyeyinternshipproject.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.local.PendingSync
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.LowStockAlertPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
import com.example.mayuranddhyeyinternshipproject.data.repository.OutOfStockException
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager
import com.example.mayuranddhyeyinternshipproject.reminder.NotificationHelper
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object WidgetSyncScheduler {
    private const val UNIQUE_SYNC_WORK_NAME = "medmate_widget_pending_sync"

    fun enqueueSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<WidgetSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            UNIQUE_SYNC_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }
}

/**
 * Background WorkManager worker that drains Room's PendingSync queue into Cloud Firestore
 * using HistoryRepository.recordDoseTakenWithStock (reusing app history + stock transaction logic).
 */
class WidgetSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        try {
            if (FirebaseApp.getApps(applicationContext).isEmpty()) {
                FirebaseApp.initializeApp(applicationContext)
            }
        } catch (_: Exception) {
        }

        val db = MedMateDatabase.getInstance(applicationContext)
        val dao = db.widgetDao()
        val pendingRows = dao.getAllPendingSyncs()
        if (pendingRows.isEmpty()) {
            return Result.success()
        }

        val authUser = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
        val userId = authUser?.uid
            ?: SecurityPreferences(applicationContext).cachedUserId.orEmpty()

        if (userId.isBlank() || authUser == null) {
            // Keep pending rows intact if auth token isn't ready yet; retry cleanly once signed in
            return Result.retry()
        }

        val historyRepository = HistoryRepository()
        val lowStockPrefs = LowStockAlertPreferences(applicationContext)
        var anyFailure = false

        for (syncRow in pendingRows) {
            if (syncRow.action != PendingSync.ACTION_MARK_TAKEN) {
                dao.deletePendingSyncById(syncRow.id)
                continue
            }

            val dose = dao.getDoseById(syncRow.doseId)
            if (dose == null) {
                dao.deletePendingSyncById(syncRow.id)
                continue
            }

            val effectiveDateKey = dose.dateKey.ifBlank {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(syncRow.createdAt))
            }
            val slot = TimeSlot.fromString(dose.slotName)
            val scheduledTimeText = dose.scheduledTimeText.ifBlank {
                SimpleDateFormat("HH:mm", Locale.US).format(Date(dose.scheduledTime))
            }
            val docId = historyRepository.buildHistoryDocumentId(
                dateKey = effectiveDateKey,
                medicineId = dose.medicineId,
                slotName = slot.name
            )

            val medicineStub = Medicine(
                id = dose.medicineId,
                userId = userId,
                name = dose.medicineName,
                dosage = dose.dosage
            )

            val writeResult = historyRepository.recordDoseTakenWithStock(
                userId = userId,
                medicine = medicineStub,
                slot = slot,
                scheduledTime = scheduledTimeText,
                documentId = docId,
                takenAtMillis = syncRow.createdAt
            )

            writeResult.fold(
                onSuccess = { doseResult ->
                    dao.deletePendingSyncById(syncRow.id)
                    if (dose.medicineId.isNotBlank() && dose.slotName.isNotBlank()) {
                        AlarmStateManager.markFiredToday(
                            applicationContext,
                            dose.medicineId,
                            dose.slotName
                        )
                    }
                    if (doseResult.medicineExists) {
                        MedicineStockStatePrefs.setMedicineStock(
                            applicationContext,
                            dose.medicineId,
                            doseResult.updatedStockCount
                        )
                        lowStockPrefs.notifyIfLowStock(
                            medicineId = dose.medicineId,
                            medicineName = dose.medicineName,
                            stockCount = doseResult.updatedStockCount,
                            refillAt = doseResult.refillAt
                        )
                    }
                },
                onFailure = { error ->
                    if (error is OutOfStockException) {
                        dao.deletePendingSyncById(syncRow.id)
                        MedicineStockStatePrefs.setMedicineStock(applicationContext, dose.medicineId, 0)
                        NotificationHelper(applicationContext).showUpdateStockReminderNotification(
                            medicineId = dose.medicineId,
                            medicineName = dose.medicineName
                        )
                    } else {
                        // Keep the row queued so WorkManager retries with exponential backoff
                        anyFailure = true
                    }
                }
            )
        }

        try {
            MedMateWidget().updateAll(applicationContext)
        } catch (_: Exception) {
        }

        return if (anyFailure) Result.retry() else Result.success()
    }
}
