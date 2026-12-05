package com.example.mayuranddhyeyinternshipproject.ui.screens.history

import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DoctorPdfReportGeneratorTest {

    private fun dateKeyDaysAgo(todayMillis: Long, daysAgo: Int): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = todayMillis
            add(Calendar.DAY_OF_MONTH, -daysAgo)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    @Test
    fun `empty doctor fields default to Not provided and zero records gives 0 percent`() {
        val profile = UserProfile(
            fullName = "Aarav Sharma",
            dob = "1992-04-15",
            doctorName = "",
            doctorContact = "   "
        )
        val data = DoctorPdfReportGenerator.buildReportData(
            userProfile = profile,
            medicines = emptyList(),
            records = emptyList(),
            rangeDays = 7
        )

        assertEquals("Aarav Sharma", data.patientName)
        assertEquals("1992-04-15", data.patientDob)
        assertEquals("Not provided", data.doctorName)
        assertEquals("Not provided", data.doctorContact)
        assertEquals(0, data.totalScheduled)
        assertEquals(0, data.percentageTaken)
        assertEquals(7, data.dailyPoints.size)
    }

    @Test
    fun `7 day report computes scheduled onTime late missed and matches home percentage`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 5, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayMillis = cal.timeInMillis
        val todayKey = dateKeyDaysAgo(todayMillis, 0)
        val yesterdayKey = dateKeyDaysAgo(todayMillis, 1)
        val medCreatedMillis = Calendar.getInstance().apply {
            timeInMillis = todayMillis
            add(Calendar.DAY_OF_MONTH, -1)
        }.timeInMillis

        val medicine = Medicine(
            id = "med1",
            name = "Metformin",
            reminderTimes = mapOf("MORNING" to "08:00 AM", "NIGHT" to "08:00 PM"),
            createdAt = medCreatedMillis
        )

        // 2 days * 2 slots = 4 scheduled doses; 2 on-time, 1 late, 1 unrecorded/missed => 3/4 = 75%
        val records = listOf(
            DoseRecord(id = "r1", medicineId = "med1", medicineName = "Metformin", slot = "MORNING", date = yesterdayKey, status = DoseStatus.ON_TIME.name),
            DoseRecord(id = "r2", medicineId = "med1", medicineName = "Metformin", slot = "NIGHT", date = yesterdayKey, status = DoseStatus.SLIGHTLY_LATE.name),
            DoseRecord(id = "r3", medicineId = "med1", medicineName = "Metformin", slot = "MORNING", date = todayKey, status = DoseStatus.ON_TIME.name)
        )

        val data = DoctorPdfReportGenerator.buildReportData(
            userProfile = UserProfile(fullName = "Riya", dob = "1990-01-01", doctorName = "Dr. Mehta", doctorContact = "9876543210"),
            medicines = listOf(medicine),
            records = records,
            rangeDays = 7,
            todayMillis = todayMillis
        )

        assertEquals(4, data.totalScheduled)
        assertEquals(2, data.takenOnTime)
        assertEquals(1, data.takenLate)
        assertEquals(1, data.missed)
        assertEquals(75, data.percentageTaken)
        assertEquals(7, data.dailyPoints.size)
        assertEquals(1, data.medicineSummaries.size)
        assertEquals(4, data.medicineSummaries[0].scheduled)
        assertEquals(3, data.medicineSummaries[0].taken)
        assertEquals(1, data.medicineSummaries[0].missed)
    }

    @Test
    fun `30 day range builds 30 daily points`() {
        val data = DoctorPdfReportGenerator.buildReportData(
            userProfile = null,
            medicines = emptyList(),
            records = emptyList(),
            rangeDays = 30
        )

        assertEquals(30, data.rangeDays)
        assertEquals(30, data.dailyPoints.size)
        assertEquals("Not provided", data.doctorName)
        assertEquals("Not provided", data.doctorContact)
    }
}
