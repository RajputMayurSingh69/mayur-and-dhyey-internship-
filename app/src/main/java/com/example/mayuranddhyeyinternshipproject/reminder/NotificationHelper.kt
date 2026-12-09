package com.example.mayuranddhyeyinternshipproject.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles creation of the Medicine Reminder Alarm Notification Channel and builds
 * high-priority full-screen alarm notifications with English instructions and interactive actions.
 * Audio playback (Medusa Phonk) is handled continuously by ReminderAlarmService until dismissed.
 */
class NotificationHelper(private val context: Context) {

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val localizedCtx = AppLanguageManager.wrapContext(context)
            val name = localizedCtx.getString(R.string.notification_channel_name)
            val descriptionText = localizedCtx.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                // Sound is played continuously by ReminderAlarmService (MediaPlayer loop)
                setSound(null, null)
                enableVibration(false)
                enableLights(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }

            val notificationManager: NotificationManager? =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun buildAlarmNotification(alarm: ActiveMedicineAlarm): Notification {
        val safeNotificationId = alarm.notificationId and 0x7FFFFFFF
        val displayTime = if (alarm.scheduledTime.contains(":")) {
            ReminderScheduler.formatDisplayTime(context, alarm.scheduledTime)
        } else {
            alarm.scheduledTime.ifBlank { AppLanguageManager.tr("Now", "अभी") }
        }
        val localizedSlotName = TimeSlot.entries.firstOrNull {
            it.name.equals(alarm.slotName, ignoreCase = true) ||
                it.title.equals(alarm.slotName, ignoreCase = true)
        }?.localizedTitle() ?: alarm.slotName

        val alarmActivityIntent = Intent(context, ReminderAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            ReminderAlarmService.putAlarmExtras(this, alarm)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            safeNotificationId,
            alarmActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val reqTaken = ((safeNotificationId.toLong() * 31 + 1) and 0x7FFFFFFF).toInt()
        val reqSnooze = ((safeNotificationId.toLong() * 31 + 2) and 0x7FFFFFFF).toInt()

        val takenIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_MARK_TAKEN
            ReminderAlarmService.putAlarmExtras(this, alarm)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context,
            reqTaken,
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            ReminderAlarmService.putAlarmExtras(this, alarm)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            reqSnooze,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val titleText = if (alarm.isWellnessReminder) {
            AppLanguageManager.tr("MedMate Wellness: ${alarm.medicineName}", "MedMate स्वास्थ्य: ${alarm.medicineName}")
        } else {
            AppLanguageManager.tr("Time to Take Your Medicine: ${alarm.medicineName}", "दवा लेने का समय: ${alarm.medicineName}")
        }
        val bodyText = if (alarm.isWellnessReminder) {
            "${alarm.dosage} ($displayTime)"
        } else {
            AppLanguageManager.tr("Dose: ${alarm.dosage} ($localizedSlotName • $displayTime)", "खुराक: ${alarm.dosage} ($localizedSlotName • $displayTime)")
        }
        val bigBodyText = if (alarm.isWellnessReminder) {
            "${alarm.dosage} ($localizedSlotName • $displayTime)."
        } else {
            AppLanguageManager.tr(
                "Please take your ${alarm.medicineName} (${alarm.dosage}) scheduled for $localizedSlotName at $displayTime.\nTap 'I Have Taken It' once you take your medicine.",
                "कृपया $localizedSlotName ($displayTime) के लिए निर्धारित ${alarm.medicineName} (${alarm.dosage}) लें।\nदवा लेने के बाद 'मैंने ले ली है' पर टैप करें।"
            )
        }
        val actionLabel = if (alarm.isWellnessReminder) {
            AppLanguageManager.tr("Done", "पूर्ण")
        } else {
            AppLanguageManager.tr("I Have Taken It", "मैंने ले ली है")
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titleText)
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigBodyText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(android.R.drawable.ic_menu_agenda, actionLabel, takenPendingIntent)
            .addAction(android.R.drawable.ic_popup_sync, AppLanguageManager.tr("Snooze 15m", "15 मिनट स्नूज़"), snoozePendingIntent)
            .build()
    }

    fun showReminderNotification(
        notificationId: Int,
        userId: String,
        medicineId: String,
        medicineName: String,
        dosage: String,
        slotName: String,
        scheduledTime: String,
        isOneShot: Boolean = false
    ) {
        val alarm = ActiveMedicineAlarm(
            notificationId = notificationId and 0x7FFFFFFF,
            userId = userId,
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            slotName = slotName,
            scheduledTime = scheduledTime,
            isOneShot = isOneShot
        )
        try {
            NotificationManagerCompat.from(context).notify(alarm.notificationId, buildAlarmNotification(alarm))
        } catch (ignored: SecurityException) {
        } catch (ignored: Exception) {}

        recordInAppNotification(medicineName, dosage, slotName, scheduledTime)
    }

    /**
     * Shows a local refill alert notification on the existing MedMate notification channel.
     */
    fun showLowStockNotification(
        medicineId: String,
        medicineName: String,
        stockCount: Int
    ) {
        val alertText = if (stockCount == 1) {
            AppLanguageManager.tr(
                "Only 1 unit left of $medicineName! Please order a refill soon.",
                "$medicineName की केवल 1 इकाई बची है! कृपया जल्द ही रिफिल ऑर्डर करें।"
            )
        } else {
            AppLanguageManager.tr(
                "Only $stockCount left of $medicineName! Please order a refill soon.",
                "$medicineName की केवल $stockCount इकाइयां बची हैं! कृपया जल्द ही रिफिल ऑर्डर करें।"
            )
        }
        val safeId = ("low_stock_$medicineId".hashCode() and 0x7FFFFFFF).let {
            if (it == 0) 8801 else it
        }

        val launchIntent = Intent(context, com.example.mayuranddhyeyinternshipproject.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            safeId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(AppLanguageManager.tr("Low Stock Refill Alert", "कम स्टॉक रिफिल अलर्ट"))
            .setContentText(alertText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alertText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(safeId, notification)
        } catch (ignored: SecurityException) {
        } catch (ignored: Exception) {}
    }

    /**
     * Shown at scheduled reminder time when a medicine's stock is 0 instead of ringing the alarm.
     */
    fun showUpdateStockReminderNotification(
        medicineId: String,
        medicineName: String
    ) {
        val alertText = AppLanguageManager.tr(
            "Please update the stock details for $medicineName. Stock is 0, so the reminder alarm is paused until you refill it.",
            "कृपया $medicineName का स्टॉक विवरण अपडेट करें। स्टॉक 0 है, इसलिए रिफिल होने तक रिमाइंडर अलार्म रुका रहेगा।"
        )
        val safeId = ("out_of_stock_$medicineId".hashCode() and 0x7FFFFFFF).let {
            if (it == 0) 8802 else it
        }

        val launchIntent = Intent(context, com.example.mayuranddhyeyinternshipproject.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            safeId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stockUpdateTitle = AppLanguageManager.tr("Update Stock for $medicineName", "$medicineName का स्टॉक अपडेट करें")
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(stockUpdateTitle)
            .setContentText(alertText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alertText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(safeId, notification)
        } catch (ignored: SecurityException) {
        } catch (ignored: Exception) {}

        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
                CoroutineScope(Dispatchers.IO).launch {
                    com.example.mayuranddhyeyinternshipproject.data.repository.NotificationRepository(context)
                        .addNotification(
                            title = stockUpdateTitle,
                            message = alertText,
                            medicineName = medicineName,
                            dosage = AppLanguageManager.tr("Stock: 0", "स्टॉक: 0"),
                            slotName = AppLanguageManager.tr("Stock Update", "स्टॉक अपडेट"),
                            scheduledTime = ""
                        )
                }
            }
        } catch (ignored: Exception) {}
    }

    fun recordInAppNotification(
        medicineName: String,
        dosage: String,
        slotName: String,
        scheduledTime: String
    ) {
        try {
            if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null) {
                return
            }
            val displayTime = if (scheduledTime.contains(":")) {
                ReminderScheduler.formatDisplayTime(context, scheduledTime)
            } else {
                scheduledTime.ifBlank { AppLanguageManager.tr("Now", "अभी") }
            }
            val localizedSlotName = TimeSlot.entries.firstOrNull {
                it.name.equals(slotName, ignoreCase = true) ||
                    it.title.equals(slotName, ignoreCase = true)
            }?.localizedTitle() ?: slotName
            CoroutineScope(Dispatchers.IO).launch {
                com.example.mayuranddhyeyinternshipproject.data.repository.NotificationRepository(context).addNotification(
                    title = AppLanguageManager.tr("Time for $medicineName", "$medicineName लेने का समय"),
                    message = AppLanguageManager.tr(
                        "Please take your $medicineName ($dosage) scheduled for $localizedSlotName at $displayTime.",
                        "कृपया $localizedSlotName ($displayTime) के लिए निर्धारित $medicineName ($dosage) लें।"
                    ),
                    medicineName = medicineName,
                    dosage = dosage,
                    slotName = localizedSlotName,
                    scheduledTime = scheduledTime
                )
            }
        } catch (ignored: Exception) {}
    }

    companion object {
        const val CHANNEL_ID = "medmate_alarms_v4"
        const val ACTION_MARK_TAKEN = "com.example.mayuranddhyeyinternshipproject.ACTION_MARK_TAKEN"
        const val ACTION_SNOOZE = "com.example.mayuranddhyeyinternshipproject.ACTION_SNOOZE"

        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_MEDICINE_ID = "extra_medicine_id"
        const val EXTRA_MEDICINE_NAME = "extra_medicine_name"
        const val EXTRA_DOSAGE = "extra_dosage"
        const val EXTRA_SLOT_NAME = "extra_slot_name"
        const val EXTRA_SCHEDULED_TIME = "extra_scheduled_time"
        const val EXTRA_IS_ONE_SHOT = "extra_is_one_shot"
        const val EXTRA_IS_WELLNESS_REMINDER = "extra_is_wellness_reminder"
        const val EXTRA_STOCK_COUNT = "extra_stock_count"
    }
}
