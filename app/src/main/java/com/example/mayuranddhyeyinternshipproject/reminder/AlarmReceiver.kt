package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

/**
 * Triggered by AlarmManager when a medicine reminder alarm fires.
 * Automatically reschedules tomorrow's dose for recurring daily slots and launches
 * ReminderAlarmService to play Medusa phonk continuously and show the English pop-up alert.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
        } catch (ignored: Exception) {}

        val medicineId = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_ID) ?: return
        val medicineName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent.getStringExtra(NotificationHelper.EXTRA_DOSAGE) ?: "1 dose"
        val slotName = intent.getStringExtra(NotificationHelper.EXTRA_SLOT_NAME) ?: "Daily"
        val scheduledTime = intent.getStringExtra(NotificationHelper.EXTRA_SCHEDULED_TIME) ?: ""
        val isOneShot = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false)
        val isWellnessReminder = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_WELLNESS_REMINDER, false)
        val intentStockCount = intent.getIntExtra(NotificationHelper.EXTRA_STOCK_COUNT, 1)

        val currentUser = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
        val rawUserId = intent.getStringExtra(NotificationHelper.EXTRA_USER_ID) ?: ""

        // Never fire or reschedule reminders when logged out or when the alarm belongs to a different user
        if (currentUser == null || (rawUserId.isNotBlank() && rawUserId != currentUser.uid)) {
            ReminderScheduler(context).cancelAlarmByDetails(
                medicineId = medicineId,
                slotName = slotName,
                isOneShot = isOneShot,
                isWellnessReminder = isWellnessReminder
            )
            return
        }

        val userId = rawUserId.ifBlank { currentUser.uid }

        // If medicine stock is 0, do NOT ring the alarm; notify the user in English to update stock first.
        val resolvedStockCount = if (!isWellnessReminder && !medicineId.startsWith("test_")) {
            com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
                .getMedicineStock(context, medicineId, intentStockCount)
        } else {
            intentStockCount
        }

        if (!isWellnessReminder && !medicineId.startsWith("test_") && resolvedStockCount <= 0) {
            if (!isOneShot && scheduledTime.contains(":")) {
                AlarmStateManager.markFiredToday(context, medicineId, slotName)
                val slot = TimeSlot.fromString(slotName)
                val outOfStockMed = Medicine(
                    id = medicineId,
                    userId = userId,
                    name = medicineName,
                    dosage = dosage,
                    stockCount = 0,
                    reminderTimes = mapOf(slot.name to scheduledTime)
                )
                ReminderScheduler(context).scheduleExactSlotAlarm(
                    medicine = outOfStockMed,
                    slot = slot,
                    timeStr = scheduledTime,
                    forceTomorrow = true
                )
            }
            NotificationHelper(context).showUpdateStockReminderNotification(
                medicineId = medicineId,
                medicineName = medicineName
            )
            return
        }

        val notificationId = ((medicineId.hashCode().toLong() * 31 + slotName.hashCode()) and 0x7FFFFFFF).toInt()
            .let { if (it == 0) 7701 else it }

        // Mark fired today and reschedule next day's alarm automatically for recurring slots
        if (!isOneShot && !medicineId.startsWith("test_") && scheduledTime.contains(":")) {
            AlarmStateManager.markFiredToday(context, medicineId, slotName)
            if (isWellnessReminder) {
                ReminderScheduler(context).scheduleWellnessReminder(
                    userId = userId,
                    wellnessId = medicineId,
                    title = medicineName,
                    subtitle = dosage,
                    slotName = slotName,
                    timeStr = scheduledTime,
                    forceTomorrow = true
                )
            } else {
                val slot = TimeSlot.fromString(slotName)
                val medicine = Medicine(
                    id = medicineId,
                    userId = userId,
                    name = medicineName,
                    dosage = dosage,
                    stockCount = resolvedStockCount,
                    reminderTimes = mapOf(slot.name to scheduledTime)
                )
                ReminderScheduler(context).scheduleExactSlotAlarm(
                    medicine = medicine,
                    slot = slot,
                    timeStr = scheduledTime,
                    forceTomorrow = true
                )
            }
        }

        // Save to in-app Notifications tab
        NotificationHelper(context).recordInAppNotification(
            medicineName = medicineName,
            dosage = dosage,
            slotName = slotName,
            scheduledTime = scheduledTime
        )

        val alarm = ActiveMedicineAlarm(
            notificationId = notificationId,
            userId = userId,
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            slotName = slotName,
            scheduledTime = scheduledTime,
            isOneShot = isOneShot,
            isWellnessReminder = isWellnessReminder
        )

        // Start foreground alarm service (plays Medusa phonk continuously & opens English pop-up)
        val serviceIntent = Intent(context, ReminderAlarmService::class.java).apply {
            action = ReminderAlarmService.ACTION_START_ALARM
            ReminderAlarmService.putAlarmExtras(this, alarm)
        }

        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (e: Exception) {
            // Fallback notification if foreground service launch is blocked
            NotificationHelper(context).showReminderNotification(
                notificationId = notificationId,
                userId = userId,
                medicineId = medicineId,
                medicineName = medicineName,
                dosage = dosage,
                slotName = slotName,
                scheduledTime = scheduledTime,
                isOneShot = isOneShot
            )
        }
    }
}
