package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

/**
 * Handles actions from the alarm notification:
 * - "I Have Taken It": stops Medusa phonk and records dose intake directly into Firestore
 * - "Snooze 15m": stops Medusa phonk and reschedules the alarm for 15 minutes later
 */
class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
        } catch (ignored: Exception) {}

        val currentUser = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 7701)
        if (currentUser == null) {
            AlarmActionHandler.stopAlarmServiceAndClear(context, notificationId)
            return
        }
        val rawUserId = intent.getStringExtra(NotificationHelper.EXTRA_USER_ID) ?: ""
        val userId = rawUserId.ifBlank { currentUser.uid }
        val medicineId = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_ID) ?: ""
        val medicineName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent.getStringExtra(NotificationHelper.EXTRA_DOSAGE) ?: ""
        val slotName = intent.getStringExtra(NotificationHelper.EXTRA_SLOT_NAME) ?: ""
        val scheduledTime = intent.getStringExtra(NotificationHelper.EXTRA_SCHEDULED_TIME) ?: ""
        val isOneShot = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false)

        val alarm = ActiveMedicineAlarm(
            notificationId = notificationId,
            userId = userId,
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            slotName = slotName,
            scheduledTime = scheduledTime,
            isOneShot = isOneShot
        )

        when (intent.action) {
            NotificationHelper.ACTION_MARK_TAKEN -> {
                val pendingResult = goAsync()
                AlarmActionHandler.confirmMedicineTaken(context, alarm) {
                    pendingResult.finish()
                }
                Toast.makeText(
                    context,
                    AppLanguageManager.tr(
                        "Great! $medicineName marked as taken.",
                        "बहुत अच्छा! $medicineName ली गई चिह्नित की गई।"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }

            NotificationHelper.ACTION_SNOOZE -> {
                AlarmActionHandler.snoozeMedicineAlarm(context, alarm, snoozeMinutes = 15)
                Toast.makeText(
                    context,
                    AppLanguageManager.tr(
                        "Reminder snoozed for 15 minutes.",
                        "रिमाइंडर 15 मिनट के लिए स्नूज़ किया गया।"
                    ),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
