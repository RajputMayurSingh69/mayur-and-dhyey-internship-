package com.example.mayuranddhyeyinternshipproject.widget

import com.example.mayuranddhyeyinternshipproject.data.local.TodayDose
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WidgetCacheSyncHelperTest {

    @Test
    fun `buildTodayDoses maps pending, taken, missed and matches document ID rule`() {
        val med = Medicine(
            id = "med_123",
            name = "Aspirin",
            dosage = "75mg",
            stockCount = 5,
            reminderTimes = mapOf(
                TimeSlot.MORNING.name to "08:00",
                TimeSlot.EVENING.name to "18:30",
                TimeSlot.NIGHT.name to "21:00"
            )
        )
        val dateKey = "2026-12-05"
        val records = listOf(
            DoseRecord(
                id = "${dateKey}_med_123_MORNING",
                medicineId = "med_123",
                medicineName = "Aspirin",
                slot = TimeSlot.MORNING.name,
                date = dateKey,
                status = DoseStatus.ON_TIME.name
            ),
            DoseRecord(
                id = "${dateKey}_med_123_EVENING",
                medicineId = "med_123",
                medicineName = "Aspirin",
                slot = TimeSlot.EVENING.name,
                date = dateKey,
                status = DoseStatus.MISSED.name
            )
        )

        val result = WidgetCacheSyncHelper.buildTodayDoses(
            userId = "u1",
            dateKey = dateKey,
            medicines = listOf(med),
            todayRecords = records
        )

        assertEquals(3, result.size)
        assertEquals(TodayDose.STATUS_TAKEN, result[0].status)
        assertEquals("2026-12-05_med_123_MORNING", result[0].id)
        assertEquals(TodayDose.STATUS_MISSED, result[1].status)
        assertEquals(TodayDose.STATUS_PENDING, result[2].status)
        assertTrue(result[0].scheduledTime < result[1].scheduledTime)
        assertTrue(result[1].scheduledTime < result[2].scheduledTime)
    }

    @Test
    fun `selectNextPendingDose picks upcoming pending first then earliest overdue or null`() {
        val t8 = WidgetCacheSyncHelper.parseScheduledTimeMillis("2026-12-05", "08:00")
        val t14 = WidgetCacheSyncHelper.parseScheduledTimeMillis("2026-12-05", "14:00")
        val t21 = WidgetCacheSyncHelper.parseScheduledTimeMillis("2026-12-05", "21:00")

        val doses = listOf(
            TodayDose("1", "m1", "Med A", t8, TodayDose.STATUS_PENDING, "2026-12-05"),
            TodayDose("2", "m2", "Med B", t14, TodayDose.STATUS_PENDING, "2026-12-05"),
            TodayDose("3", "m3", "Med C", t21, TodayDose.STATUS_PENDING, "2026-12-05")
        )

        val noonCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 5, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lateNightCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 5, 23, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("2", MedMateWidget.selectNextPendingDose(doses, noonCal)?.id)
        assertEquals("1", MedMateWidget.selectNextPendingDose(doses, lateNightCal)?.id)
        assertNull(MedMateWidget.selectNextPendingDose(emptyList(), noonCal))
    }

    @Test
    fun `buildTodayDoses excludes zero stock doses from pending reminders`() {
        val outOfStockMed = Medicine(
            id = "med_zero",
            name = "ZeroStockMed",
            dosage = "1 tab",
            stockCount = 0,
            reminderTimes = mapOf(TimeSlot.MORNING.name to "08:00")
        )
        val result = WidgetCacheSyncHelper.buildTodayDoses(
            userId = "u1",
            dateKey = "2026-12-07",
            medicines = listOf(outOfStockMed),
            todayRecords = emptyList()
        )
        assertEquals(1, result.size)
        assertEquals(TodayDose.STATUS_MISSED, result[0].status)
    }
}
