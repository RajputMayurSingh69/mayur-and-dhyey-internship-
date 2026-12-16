package com.example.mayuranddhyeyinternshipproject.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.local.TodayDose
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Coordinates synchronizing Home's medicines/history into Room's TodayDose cache and
 * refreshing the Glance home-screen widget.
 */
object WidgetCacheSyncHelper {

    fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }

    fun parseScheduledTimeMillis(dateKey: String, timeString: String): Long {
        val baseCal = Calendar.getInstance()
        try {
            val dateParsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
            if (dateParsed != null) {
                baseCal.time = dateParsed
            }
        } catch (_: Exception) {
        }

        val trimmed = timeString.trim()
        var hour = 8
        var minute = 0

        if (trimmed.contains("AM", ignoreCase = true) || trimmed.contains("PM", ignoreCase = true)) {
            try {
                val parsed = SimpleDateFormat("h:mm a", Locale.US).parse(trimmed)
                if (parsed != null) {
                    val tCal = Calendar.getInstance().apply { time = parsed }
                    hour = tCal.get(Calendar.HOUR_OF_DAY)
                    minute = tCal.get(Calendar.MINUTE)
                }
            } catch (_: Exception) {
            }
        } else {
            val parts = trimmed.split(":")
            hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
            minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        }

        baseCal.set(Calendar.HOUR_OF_DAY, hour)
        baseCal.set(Calendar.MINUTE, minute)
        baseCal.set(Calendar.SECOND, 0)
        baseCal.set(Calendar.MILLISECOND, 0)
        return baseCal.timeInMillis
    }

    fun buildTodayDoses(
        userId: String,
        dateKey: String,
        medicines: List<Medicine>,
        todayRecords: List<DoseRecord>,
        optimisticTakenIds: Set<String> = emptySet()
    ): List<TodayDose> {
        val doses = mutableListOf<TodayDose>()
        medicines.forEach { med ->
            TimeSlot.entries.forEach { slot ->
                val scheduledText = med.getTimeForSlot(slot)
                if (!scheduledText.isNullOrBlank()) {
                    val id = TodayDose.buildId(dateKey, med.id, slot.name)
                    val record = todayRecords.firstOrNull {
                        it.medicineId == med.id && it.slot.equals(slot.name, ignoreCase = true)
                    }
                    val status = when {
                        record != null -> {
                            if (DoseStatus.fromString(record.status) == DoseStatus.MISSED) {
                                TodayDose.STATUS_MISSED
                            } else {
                                TodayDose.STATUS_TAKEN
                            }
                        }
                        optimisticTakenIds.contains("${med.id}_${slot.name}") ||
                            optimisticTakenIds.contains(id) -> TodayDose.STATUS_TAKEN
                        med.stockCount <= 0 -> TodayDose.STATUS_MISSED
                        else -> TodayDose.STATUS_PENDING
                    }

                    doses.add(
                        TodayDose(
                            id = id,
                            medicineId = med.id,
                            medicineName = med.name,
                            scheduledTime = parseScheduledTimeMillis(dateKey, scheduledText),
                            status = status,
                            dateKey = dateKey,
                            slotName = slot.name,
                            dosage = med.dosage,
                            scheduledTimeText = scheduledText,
                            userId = userId
                        )
                    )
                }
            }
        }
        return doses.sortedBy { it.scheduledTime }
    }

    suspend fun syncFromHomeSnapshot(
        context: Context,
        userId: String,
        medicines: List<Medicine>,
        todayRecords: List<DoseRecord>,
        optimisticTakenIds: Set<String> = emptySet()
    ) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val todayKey = currentDateKey()
        val db = MedMateDatabase.getInstance(appContext)
        val freshDoses = buildTodayDoses(
            userId = userId,
            dateKey = todayKey,
            medicines = medicines,
            todayRecords = todayRecords,
            optimisticTakenIds = optimisticTakenIds
        )
        val changed = db.syncTodayDosesPreservingPending(todayKey, freshDoses)
        val hasPendingSyncs = db.widgetDao().getAllPendingSyncs().isNotEmpty()
        if (hasPendingSyncs) {
            WidgetSyncScheduler.enqueueSync(appContext)
        }
        if (changed) {
            try {
                MedMateWidget().updateAll(appContext)
            } catch (_: Exception) {
            }
        }
    }

    suspend fun refreshWidgetOnly(context: Context) {
        try {
            MedMateWidget().updateAll(context.applicationContext)
        } catch (_: Exception) {
        }
    }

    suspend fun clearOnSignOut(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val db = MedMateDatabase.getInstance(appContext)
        val dao = db.widgetDao()
        dao.clearAllTodayDoses()
        dao.clearAllPendingSyncs()
        db.aiChatDao().clearAllMessages()
        try {
            MedMateWidget().updateAll(appContext)
        } catch (_: Exception) {
        }
    }
}
