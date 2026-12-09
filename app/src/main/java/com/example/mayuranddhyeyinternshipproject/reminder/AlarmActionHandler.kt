package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Shared handler for confirming a dose taken or snoozing an active medicine alarm.
 * Stops the continuous Medusa phonk service and updates Firestore/alarm state cleanly.
 */
object AlarmActionHandler {

    private val actionScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun stopAlarmServiceAndClear(context: Context, notificationId: Int) {
        AlarmStateManager.clearActiveAlarm()
        try {
            NotificationManagerCompat.from(context).cancel(notificationId and 0x7FFFFFFF)
        } catch (ignored: Exception) {}

        try {
            val stopIntent = Intent(context, ReminderAlarmService::class.java).apply {
                action = ReminderAlarmService.ACTION_STOP_ALARM
            }
            context.startService(stopIntent)
        } catch (ignored: Exception) {}
    }

    fun confirmMedicineTaken(context: Context, alarm: ActiveMedicineAlarm, onFinished: (() -> Unit)? = null) {
        stopAlarmServiceAndClear(context, alarm.notificationId)

        if (!alarm.isOneShot && alarm.medicineId.isNotBlank() && !alarm.medicineId.startsWith("test_")) {
            AlarmStateManager.markFiredToday(context, alarm.medicineId, alarm.slotName)
        }

        val appContext = context.applicationContext
        actionScope.launch {
            try {
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    FirebaseApp.initializeApp(appContext)
                }
                val resolvedUid = alarm.userId.ifBlank {
                    SecurityPreferences(appContext).cachedUserId
                        ?: FirebaseAuth.getInstance().currentUser?.uid
                        ?: ""
                }

                if (resolvedUid.isNotBlank() &&
                    alarm.medicineId.isNotBlank() &&
                    !alarm.medicineId.startsWith("test_")
                ) {
                    if (alarm.isWellnessReminder) {
                        val category = if (alarm.medicineId.contains("meditation", ignoreCase = true)) {
                            "MEDITATION"
                        } else {
                            "SLEEP"
                        }
                        com.example.mayuranddhyeyinternshipproject.data.repository.WellnessRepository().addWellnessLog(
                            userId = resolvedUid,
                            category = category,
                            title = alarm.medicineName,
                            value = AppLanguageManager.tr("Completed", "पूर्ण"),
                            notes = AppLanguageManager.tr(
                                "Scheduled routine completed at ${alarm.scheduledTime}",
                                "${alarm.scheduledTime} की निर्धारित दिनचर्या पूरी हुई"
                            )
                        )
                    } else {
                        val slot = TimeSlot.fromString(alarm.slotName)
                        val medicine = Medicine(
                            id = alarm.medicineId,
                            userId = resolvedUid,
                            name = alarm.medicineName,
                            dosage = alarm.dosage
                        )
                        val result = HistoryRepository().recordDoseTakenWithStock(
                            userId = resolvedUid,
                            medicine = medicine,
                            slot = slot,
                            scheduledTime = alarm.scheduledTime
                        )
                        result.onSuccess { doseResult ->
                            if (doseResult.medicineExists) {
                                com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
                                    .setMedicineStock(appContext, alarm.medicineId, doseResult.updatedStockCount)
                                com.example.mayuranddhyeyinternshipproject.data.repository.LowStockAlertPreferences(appContext)
                                    .notifyIfLowStock(
                                        medicineId = alarm.medicineId,
                                        medicineName = alarm.medicineName,
                                        stockCount = doseResult.updatedStockCount,
                                        refillAt = doseResult.refillAt
                                    )
                            }
                            val todayKey = com.example.mayuranddhyeyinternshipproject.widget.WidgetCacheSyncHelper.currentDateKey()
                            val roomDoseId = com.example.mayuranddhyeyinternshipproject.data.local.TodayDose.buildId(
                                todayKey,
                                alarm.medicineId,
                                slot.name
                            )
                            com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
                                .getInstance(appContext)
                                .widgetDao()
                                .markDoseStatus(
                                    roomDoseId,
                                    com.example.mayuranddhyeyinternshipproject.data.local.TodayDose.STATUS_TAKEN
                                )
                            com.example.mayuranddhyeyinternshipproject.widget.WidgetCacheSyncHelper.refreshWidgetOnly(appContext)
                        }
                    }
                }
            } catch (ignored: Exception) {
            } finally {
                onFinished?.invoke()
            }
        }
    }

    fun snoozeMedicineAlarm(context: Context, alarm: ActiveMedicineAlarm, snoozeMinutes: Int = 15) {
        stopAlarmServiceAndClear(context, alarm.notificationId)
        val appContext = context.applicationContext
        val resolvedUid = alarm.userId.ifBlank {
            try {
                SecurityPreferences(appContext).cachedUserId
                    ?: FirebaseAuth.getInstance().currentUser?.uid
                    ?: ""
            } catch (e: Exception) {
                ""
            }
        }
        ReminderScheduler(appContext).scheduleSnoozeAlarm(
            userId = resolvedUid,
            medicineId = alarm.medicineId,
            medicineName = alarm.medicineName,
            dosage = alarm.dosage,
            slotName = alarm.slotName,
            scheduledTime = alarm.scheduledTime,
            snoozeMinutes = snoozeMinutes
        )
    }
}
