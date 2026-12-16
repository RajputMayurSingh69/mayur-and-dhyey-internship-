package com.example.mayuranddhyeyinternshipproject.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackQuotaPolicyTest {

    @Test
    fun isValidMessage_rejectsEmptyAndSpaces_allowsOneToThousandChars() {
        assertFalse(FeedbackQuotaPolicy.isValidMessage(""))
        assertFalse(FeedbackQuotaPolicy.isValidMessage("   \n\t  "))
        assertTrue(FeedbackQuotaPolicy.isValidMessage("Great app"))
        assertTrue(FeedbackQuotaPolicy.isValidMessage("a".repeat(1000)))
        assertFalse(FeedbackQuotaPolicy.isValidMessage("a".repeat(1001)))
    }

    @Test
    fun dailyLimit_allowsFivePerDay_blocksSixth_andResetsNextDay() {
        val day1 = "2026-12-16"
        val day2 = "2026-12-17"

        var record = FeedbackQuotaRecord()
        repeat(5) {
            assertTrue(FeedbackQuotaPolicy.canSendToday(record, day1))
            record = FeedbackQuotaPolicy.recordSentToday(record, day1)
        }

        assertEquals(day1, record.dateKey)
        assertEquals(5, record.count)
        assertFalse(FeedbackQuotaPolicy.canSendToday(record, day1))

        // Resets on the next calendar day
        assertTrue(FeedbackQuotaPolicy.canSendToday(record, day2))
        val nextDayRecord = FeedbackQuotaPolicy.recordSentToday(record, day2)
        assertEquals(day2, nextDayRecord.dateKey)
        assertEquals(1, nextDayRecord.count)
    }
}
