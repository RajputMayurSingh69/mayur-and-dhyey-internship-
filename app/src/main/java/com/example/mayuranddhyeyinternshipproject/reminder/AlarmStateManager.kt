package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ActiveMedicineAlarm(
    val notificationId: Int,
    val userId: String,
    val medicineId: String,
    val medicineName: String,
    val dosage: String,
    val slotName: String,
    val scheduledTime: String,
    val isOneShot: Boolean = false,
    val isWellnessReminder: Boolean = false,
    val triggeredAtMillis: Long = System.currentTimeMillis()
)

/**
 * Shared state holder for an actively ringing medicine reminder alarm.
 * Allows both ReminderAlarmActivity and in-app MainActivity dialogs to stay synchronized.
 */
object AlarmStateManager {
    private const val PREFS_NAME = "medmate_alarm_prefs"
    private const val KEY_FIRED_PREFIX = "fired_"

    private val _activeAlarm = MutableStateFlow<ActiveMedicineAlarm?>(null)
    val activeAlarm: StateFlow<ActiveMedicineAlarm?> = _activeAlarm.asStateFlow()

    @Volatile
    var isAlarmActivityVisible: Boolean = false

    fun setActiveAlarm(alarm: ActiveMedicineAlarm) {
        _activeAlarm.value = alarm
    }

    fun clearActiveAlarm() {
        _activeAlarm.value = null
    }

    private fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun markFiredToday(context: Context, medicineId: String, slotName: String) {
        if (medicineId.isBlank() || slotName.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("${KEY_FIRED_PREFIX}${medicineId}_${slotName}", todayDateString()).apply()
    }

    fun wasFiredToday(context: Context, medicineId: String, slotName: String): Boolean {
        if (medicineId.isBlank() || slotName.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString("${KEY_FIRED_PREFIX}${medicineId}_${slotName}", null) == todayDateString()
    }

    fun clearFiredToday(context: Context, medicineId: String, slotName: String) {
        if (medicineId.isBlank() || slotName.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove("${KEY_FIRED_PREFIX}${medicineId}_${slotName}").apply()
    }

    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
