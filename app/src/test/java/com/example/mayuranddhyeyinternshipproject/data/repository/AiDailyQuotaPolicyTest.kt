package com.example.mayuranddhyeyinternshipproject.data.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AiDailyQuotaPolicyTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun utcMillis(year: Int, month1Based: Int, day: Int, hour: Int = 12): Long {
        return Calendar.getInstance(utc).apply {
            set(year, month1Based - 1, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun merge_reinstalledEmptyLocal_preservesCloudUsage() {
        val now = utcMillis(2026, 12, 20)
        val cloud = AiDailyUsageRecord(
            dayKey = "2026-12-20",
            requestsUsed = 7,
            tokensUsed = 12_400,
            lowWarningShownForDay = true
        )
        val emptyLocal = AiDailyUsageRecord()

        val merged = AiDailyQuotaPolicy.merge(cloud, emptyLocal, nowMillis = now, timeZone = utc)

        assertEquals("2026-12-20", merged.dayKey)
        assertEquals(7, merged.requestsUsed)
        assertEquals(12_400, merged.tokensUsed)
        assertTrue(merged.lowWarningShownForDay)
    }

    @Test
    fun merge_takesMaxAcrossBothSourcesForSameDay() {
        val now = utcMillis(2026, 12, 20)
        val local = AiDailyUsageRecord(
            dayKey = "2026-12-20",
            requestsUsed = 10,
            tokensUsed = 9_000,
            lowWarningShownForDay = false
        )
        val cloud = AiDailyUsageRecord(
            dayKey = "2026-12-20",
            requestsUsed = 8,
            tokensUsed = 15_500,
            lowWarningShownForDay = true
        )

        val merged = AiDailyQuotaPolicy.merge(cloud, local, nowMillis = now, timeZone = utc)

        assertEquals(10, merged.requestsUsed)
        assertEquals(15_500, merged.tokensUsed)
        assertTrue(merged.lowWarningShownForDay)
    }

    @Test
    fun merge_ignoresPreviousDayRecordsAfterUtcRollover() {
        val nextDay = utcMillis(2026, 12, 21)
        val yesterdayCloud = AiDailyUsageRecord(
            dayKey = "2026-12-20",
            requestsUsed = 25,
            tokensUsed = 40_000,
            lowWarningShownForDay = true
        )
        val emptyLocal = AiDailyUsageRecord()

        val merged = AiDailyQuotaPolicy.merge(yesterdayCloud, emptyLocal, nowMillis = nextDay, timeZone = utc)

        assertEquals("2026-12-21", merged.dayKey)
        assertEquals(0, merged.requestsUsed)
        assertEquals(0, merged.tokensUsed)
        assertFalse(merged.lowWarningShownForDay)
    }

    @Test
    fun isHigherUsageForToday_detectsPreUpdateLocalUsageOrOfflineDelta() {
        val now = utcMillis(2026, 12, 20)
        val localWithUsage = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 3, tokensUsed = 4_000)
        val emptyLocal = AiDailyUsageRecord()
        val lowerCloud = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 2, tokensUsed = 3_000)
        val higherCloud = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 5, tokensUsed = 9_000)
        val yesterdayLocal = AiDailyUsageRecord(dayKey = "2026-12-19", requestsUsed = 10, tokensUsed = 15_000)

        assertTrue(AiDailyQuotaPolicy.isHigherUsageForToday(localWithUsage, null, nowMillis = now, timeZone = utc))
        assertTrue(AiDailyQuotaPolicy.isHigherUsageForToday(localWithUsage, lowerCloud, nowMillis = now, timeZone = utc))
        assertFalse(AiDailyQuotaPolicy.isHigherUsageForToday(localWithUsage, higherCloud, nowMillis = now, timeZone = utc))
        assertFalse(AiDailyQuotaPolicy.isHigherUsageForToday(emptyLocal, null, nowMillis = now, timeZone = utc))
        assertFalse(AiDailyQuotaPolicy.isHigherUsageForToday(yesterdayLocal, null, nowMillis = now, timeZone = utc))
    }

    @Test
    fun evaluate_exhaustedWhenTokenOrRequestLimitReached() {
        val now = utcMillis(2026, 12, 20)
        val reqExhausted = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 25, tokensUsed = 5_000)
        val tokExhausted = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 4, tokensUsed = 40_500)

        val reqStatus = AiDailyQuotaPolicy.evaluate(reqExhausted, nowMillis = now, timeZone = utc)
        val tokStatus = AiDailyQuotaPolicy.evaluate(tokExhausted, nowMillis = now, timeZone = utc)

        assertFalse(reqStatus.canSend)
        assertEquals(AiQuotaLevel.EXHAUSTED, reqStatus.level)
        assertEquals(0, reqStatus.requestsRemaining)

        assertFalse(tokStatus.canSend)
        assertEquals(AiQuotaLevel.EXHAUSTED, tokStatus.level)
        assertEquals(0, tokStatus.tokensRemaining)
    }

    @Test
    fun markExhausted_neverLowersExistingHigherCounts() {
        val now = utcMillis(2026, 12, 20)
        val alreadyOver = AiDailyUsageRecord(dayKey = "2026-12-20", requestsUsed = 26, tokensUsed = 41_200)

        val result = AiDailyQuotaPolicy.markExhausted(alreadyOver, nowMillis = now, timeZone = utc)

        assertEquals(26, result.requestsUsed)
        assertEquals(41_200, result.tokensUsed)
        assertTrue(result.lowWarningShownForDay)
    }
}
