package com.example.mayuranddhyeyinternshipproject.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.text.format.DateFormat
import com.example.mayuranddhyeyinternshipproject.MainActivity
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

/**
 * Manages scheduling and cancelling exact alarms using Android AlarmManager.
 * Syncs with the phone's exact local clock and timezone, using setAlarmClock for
 * reliable Doze bypass and exact delivery.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    private val trackedAlarmsPrefs by lazy {
        context.applicationContext.getSharedPreferences(TRACKED_ALARMS_PREFS, Context.MODE_PRIVATE)
    }

    private fun hasLoggedInUser(): Boolean {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseAuth.getInstance().currentUser != null
        } catch (e: Exception) {
            false
        }
    }

    private fun trackRequestCode(requestCode: Int) {
        val current = trackedAlarmsPrefs.getStringSet(KEY_REQUEST_CODES, emptySet())?.toMutableSet()
            ?: mutableSetOf()
        if (current.add(requestCode.toString())) {
            trackedAlarmsPrefs.edit().putStringSet(KEY_REQUEST_CODES, current).apply()
        }
    }

    private fun untrackRequestCode(requestCode: Int) {
        val current = trackedAlarmsPrefs.getStringSet(KEY_REQUEST_CODES, emptySet()) ?: return
        val key = requestCode.toString()
        if (key in current) {
            val updated = current.toMutableSet().apply { remove(key) }
            trackedAlarmsPrefs.edit().putStringSet(KEY_REQUEST_CODES, updated).apply()
        }
    }

    /**
     * Schedules daily reminders for all active slots of a medicine.
     */
    fun scheduleMedicineReminders(
        medicine: Medicine,
        takenDoseIdsToday: Set<String> = emptySet(),
        allowImmediateIfCurrentMinute: Boolean = false,
        clearFiredFlags: Boolean = false
    ) {
        if (!hasLoggedInUser()) return
        com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs.setMedicineStock(
            context,
            medicine.id,
            medicine.stockCount
        )
        medicine.reminderTimes.forEach { (slotName, timeStr) ->
            if (timeStr.isNotBlank()) {
                val slot = TimeSlot.fromString(slotName)
                if (clearFiredFlags) {
                    AlarmStateManager.clearFiredToday(context, medicine.id, slot.name)
                }
                val doseId = "${medicine.id}_${slot.name}"
                val isAlreadyTakenToday = takenDoseIdsToday.contains(doseId)
                val wasFiredToday = AlarmStateManager.wasFiredToday(context, medicine.id, slot.name)
                scheduleExactSlotAlarm(
                    medicine = medicine,
                    slot = slot,
                    timeStr = timeStr,
                    forceTomorrow = isAlreadyTakenToday || wasFiredToday,
                    allowImmediateIfCurrentMinute = allowImmediateIfCurrentMinute
                )
            }
        }
    }

    /**
     * Schedules an exact alarm for a specific medicine slot according to the phone's local time.
     */
    fun scheduleExactSlotAlarm(
        medicine: Medicine,
        slot: TimeSlot,
        timeStr: String,
        forceTomorrow: Boolean = false,
        allowImmediateIfCurrentMinute: Boolean = false
    ) {
        if (alarmManager == null || !hasLoggedInUser()) return
        val parts = timeStr.trim().split(":")
        if (parts.size != 2) return
        val hour = parts[0].toIntOrNull() ?: slot.defaultHour
        val minute = parts[1].toIntOrNull() ?: slot.defaultMinute

        val now = Calendar.getInstance()
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (forceTomorrow) {
            // Ensure it lands strictly on tomorrow (even if somehow still <= now)
            if (targetCal.timeInMillis <= now.timeInMillis) {
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
            } else {
                // Already scheduled for today's time, push to tomorrow since today is done/fired
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
            }
        } else if (targetCal.timeInMillis <= now.timeInMillis) {
            val passedMillis = now.timeInMillis - targetCal.timeInMillis
            if (allowImmediateIfCurrentMinute && passedMillis <= 59_999L) {
                // User just saved a reminder for the current minute on their phone clock
                targetCal.timeInMillis = now.timeInMillis + 2_000L
            } else {
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val requestCode = generateRequestCode(medicine.id, slot)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(NotificationHelper.EXTRA_USER_ID, medicine.userId)
            putExtra(NotificationHelper.EXTRA_MEDICINE_ID, medicine.id)
            putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, medicine.name)
            putExtra(NotificationHelper.EXTRA_DOSAGE, medicine.dosage)
            putExtra(NotificationHelper.EXTRA_SLOT_NAME, slot.name)
            putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, timeStr)
            putExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false)
            putExtra(NotificationHelper.EXTRA_STOCK_COUNT, medicine.stockCount)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        trackRequestCode(requestCode)
        scheduleExactWithFallback(targetCal.timeInMillis, pendingIntent)
    }

    /**
     * Schedules all personalized Wellness reminders (Meditation & Sleep Wind-Down)
     * derived from the user's 10-question onboarding profile.
     */
    fun scheduleAllWellnessReminders(profile: UserProfile, clearFiredFlags: Boolean = false) {
        if (!hasLoggedInUser()) return
        if (profile.meditationTime.isNotBlank()) {
            if (clearFiredFlags) {
                AlarmStateManager.clearFiredToday(context, "wellness_meditation", "Meditation")
            }
            scheduleWellnessReminder(
                userId = profile.uid,
                wellnessId = "wellness_meditation",
                title = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Daily Meditation Time",
                    "दैनिक ध्यान का समय"
                ),
                subtitle = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Take 5–10 minutes for calm breathing & mindfulness.",
                    "शांत श्वास और ध्यान के लिए 5–10 मिनट निकालें।"
                ),
                slotName = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Meditation",
                    "ध्यान"
                ),
                timeStr = profile.meditationTime,
                forceTomorrow = AlarmStateManager.wasFiredToday(context, "wellness_meditation", "Meditation")
            )
        } else {
            cancelWellnessReminder("wellness_meditation")
        }

        if (profile.sleepReminderTime.isNotBlank()) {
            if (clearFiredFlags) {
                AlarmStateManager.clearFiredToday(context, "wellness_sleep", "Bedtime Wind-Down")
            }
            scheduleWellnessReminder(
                userId = profile.uid,
                wellnessId = "wellness_sleep",
                title = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Bedtime Wind-Down",
                    "सोने से पहले आराम का समय"
                ),
                subtitle = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Dim screens and prepare for restful sleep.",
                    "स्क्रीन की रोशनी कम करें और अच्छी नींद की तैयारी करें।"
                ),
                slotName = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Sleep Care",
                    "नींद की देखभाल"
                ),
                timeStr = profile.sleepReminderTime,
                forceTomorrow = AlarmStateManager.wasFiredToday(context, "wellness_sleep", "Sleep Care")
            )
        } else {
            cancelWellnessReminder("wellness_sleep")
        }
    }

    fun scheduleWellnessReminder(
        userId: String,
        wellnessId: String,
        title: String,
        subtitle: String,
        slotName: String,
        timeStr: String,
        forceTomorrow: Boolean = false
    ) {
        if (alarmManager == null || !hasLoggedInUser()) return
        val parts = timeStr.trim().split(":")
        if (parts.size != 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return

        val now = Calendar.getInstance()
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (forceTomorrow || targetCal.timeInMillis <= now.timeInMillis) {
            targetCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val requestCode = 2000000 + ((wellnessId.hashCode() and 0x7FFFFFFF) % 500000)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(NotificationHelper.EXTRA_USER_ID, userId)
            putExtra(NotificationHelper.EXTRA_MEDICINE_ID, wellnessId)
            putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, title)
            putExtra(NotificationHelper.EXTRA_DOSAGE, subtitle)
            putExtra(NotificationHelper.EXTRA_SLOT_NAME, slotName)
            putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, timeStr)
            putExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false)
            putExtra(NotificationHelper.EXTRA_IS_WELLNESS_REMINDER, true)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        trackRequestCode(requestCode)
        scheduleExactWithFallback(targetCal.timeInMillis, pendingIntent)
    }

    fun cancelWellnessReminder(wellnessId: String) {
        if (alarmManager == null) return
        val requestCode = 2000000 + ((wellnessId.hashCode() and 0x7FFFFFFF) % 500000)
        cancelAlarmByRequestCode(requestCode)
    }

    /**
     * Schedules an immediate test alarm to ring in `seconds` seconds with Medusa phonk & pop-up.
     */
    fun scheduleTestAlarm(medicineName: String = "Paracetamol", dosage: String = "500 mg", seconds: Int = 5) {
        if (alarmManager == null || !hasLoggedInUser()) return
        val triggerAtMillis = System.currentTimeMillis() + (seconds * 1000L)

        val now = Calendar.getInstance()
        val timeNowStr = String.format("%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(NotificationHelper.EXTRA_USER_ID, "")
            putExtra(NotificationHelper.EXTRA_MEDICINE_ID, "test_${System.currentTimeMillis()}")
            putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, medicineName)
            putExtra(NotificationHelper.EXTRA_DOSAGE, dosage)
            putExtra(
                NotificationHelper.EXTRA_SLOT_NAME,
                com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                    "Reminder Test",
                    "रिमाइंडर परीक्षण"
                )
            )
            putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, timeNowStr)
            putExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            TEST_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        trackRequestCode(TEST_ALARM_REQUEST_CODE)
        scheduleExactWithFallback(triggerAtMillis, pendingIntent)
    }

    /**
     * Schedules a one-shot snooze alarm (15 minutes from now).
     */
    fun scheduleSnoozeAlarm(
        userId: String,
        medicineId: String,
        medicineName: String,
        dosage: String,
        slotName: String,
        scheduledTime: String,
        snoozeMinutes: Int = 15
    ) {
        if (alarmManager == null || !hasLoggedInUser()) return
        val triggerAtMillis = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        val slot = TimeSlot.fromString(slotName)
        val requestCode = generateSnoozeRequestCode(medicineId, slot)

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(NotificationHelper.EXTRA_USER_ID, userId)
            putExtra(NotificationHelper.EXTRA_MEDICINE_ID, medicineId)
            putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, medicineName)
            putExtra(NotificationHelper.EXTRA_DOSAGE, dosage)
            putExtra(NotificationHelper.EXTRA_SLOT_NAME, slotName)
            putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, true)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        trackRequestCode(requestCode)
        scheduleExactWithFallback(triggerAtMillis, pendingIntent)
    }

    private fun scheduleExactWithFallback(triggerAtMillis: Long, broadcastPendingIntent: PendingIntent) {
        val am = alarmManager ?: return
        try {
            // AlarmClockInfo requires an Activity PendingIntent for showIntent on strict OEMs
            val showIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
            am.setAlarmClock(clockInfo, broadcastPendingIntent)
        } catch (e: Exception) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (am.canScheduleExactAlarms()) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, broadcastPendingIntent)
                    } else {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, broadcastPendingIntent)
                    }
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, broadcastPendingIntent)
                }
            } catch (fallbackEx: Exception) {
                try {
                    am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, broadcastPendingIntent)
                } catch (ignored: Exception) {}
            }
        }
    }

    /**
     * Cancels reminders for all slots of a medicine (both recurring and snooze).
     */
    fun cancelMedicineReminders(medicineId: String) {
        if (alarmManager == null) return
        TimeSlot.entries.forEach { slot ->
            cancelAlarmByRequestCode(generateRequestCode(medicineId, slot))
            cancelAlarmByRequestCode(generateSnoozeRequestCode(medicineId, slot))
            AlarmStateManager.clearFiredToday(context, medicineId, slot.name)
        }
    }

    fun cancelAlarmByRequestCode(requestCode: Int) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let {
            alarmManager?.cancel(it)
            it.cancel()
        }
        untrackRequestCode(requestCode)
    }

    fun cancelAlarmByDetails(
        medicineId: String,
        slotName: String,
        isOneShot: Boolean,
        isWellnessReminder: Boolean
    ) {
        val requestCode = when {
            medicineId.startsWith("test_") -> TEST_ALARM_REQUEST_CODE
            isWellnessReminder -> 2000000 + ((medicineId.hashCode() and 0x7FFFFFFF) % 500000)
            isOneShot -> generateSnoozeRequestCode(medicineId, TimeSlot.fromString(slotName))
            else -> generateRequestCode(medicineId, TimeSlot.fromString(slotName))
        }
        cancelAlarmByRequestCode(requestCode)
    }

    /**
     * Cancels every tracked medicine, wellness, snooze, and test alarm on logout.
     */
    fun cancelAllScheduledReminders() {
        val codes = trackedAlarmsPrefs.getStringSet(KEY_REQUEST_CODES, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?: emptyList()
        codes.forEach { cancelAlarmByRequestCode(it) }

        // Ensure fixed wellness & test request codes are cancelled even if scheduled prior to tracking
        cancelWellnessReminder("wellness_meditation")
        cancelWellnessReminder("wellness_sleep")
        cancelAlarmByRequestCode(TEST_ALARM_REQUEST_CODE)

        trackedAlarmsPrefs.edit().clear().apply()
        AlarmStateManager.clearAll(context)
    }

    private fun generateRequestCode(medicineId: String, slot: TimeSlot): Int {
        return (((medicineId.hashCode().toLong() * 31 + slot.ordinal) and 0x7FFFFFFF) % 1000000).toInt()
    }

    private fun generateSnoozeRequestCode(medicineId: String, slot: TimeSlot): Int {
        return generateRequestCode(medicineId, slot) + 1000000
    }

    companion object {
        const val ACTION_REMINDER = "com.example.mayuranddhyeyinternshipproject.ACTION_REMINDER"
        private const val TRACKED_ALARMS_PREFS = "medmate_scheduled_alarms"
        private const val KEY_REQUEST_CODES = "request_codes"
        private const val TEST_ALARM_REQUEST_CODE = 999999

        /**
         * Formats stored "HH:mm" time according to the phone's 12-hour or 24-hour clock setting.
         */
        fun formatDisplayTime(context: Context, time24: String): String {
            val parts = time24.trim().split(":")
            if (parts.size != 2) return time24
            val hour = parts[0].toIntOrNull() ?: return time24
            val minute = parts[1].toIntOrNull() ?: return time24

            if (DateFormat.is24HourFormat(context)) {
                return String.format("%02d:%02d", hour, minute)
            }
            val amPm = if (hour >= 12) "PM" else "AM"
            val hour12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            return String.format("%d:%02d %s", hour12, minute, amPm)
        }
    }
}
