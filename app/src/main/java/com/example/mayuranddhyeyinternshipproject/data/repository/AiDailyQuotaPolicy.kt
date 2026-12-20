package com.example.mayuranddhyeyinternshipproject.data.repository

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class AiDailyUsageRecord(
    val dayKey: String = "",
    val requestsUsed: Int = 0,
    val tokensUsed: Int = 0,
    val lowWarningShownForDay: Boolean = false
)

enum class AiQuotaLevel {
    NORMAL,
    LOW,
    EXHAUSTED
}

data class AiQuotaStatus(
    val dayKey: String,
    val requestsUsed: Int,
    val requestLimit: Int,
    val requestsRemaining: Int,
    val tokensUsed: Int,
    val tokenLimit: Int,
    val tokensRemaining: Int,
    val remainingFraction: Float,
    val level: AiQuotaLevel,
    val canSend: Boolean,
    val lowWarningShownForDay: Boolean
)

/**
 * Tracks and enforces a per-user daily AI token and request budget for MedMate AI
 * so users see live remaining quota and receive an automatic warning when quota gets low.
 */
object AiDailyQuotaPolicy {

    const val DAILY_REQUEST_LIMIT = 25
    const val DAILY_TOKEN_LIMIT = 40_000
    const val LOW_QUOTA_THRESHOLD_FRACTION = 0.25f

    /**
     * UTC timezone ensures day rollover matches Firestore server `request.time`
     * so changing the device timezone or date cannot reset the daily quota.
     */
    val UTC_TIME_ZONE: TimeZone
        get() = TimeZone.getTimeZone("UTC")

    fun dayKeyFor(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = timeZone
        return fmt.format(Date(nowMillis))
    }

    /**
     * Merges two usage records (e.g., local cache and Firestore cloud state) by keeping
     * the highest usage counters for the current day so an empty/reinstalled local cache
     * can never overwrite or lower cloud usage.
     */
    fun merge(
        primary: AiDailyUsageRecord,
        secondary: AiDailyUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        val pToday = primary.dayKey == todayKey
        val sToday = secondary.dayKey == todayKey
        val reqUsed = maxOf(
            if (pToday) primary.requestsUsed.coerceAtLeast(0) else 0,
            if (sToday) secondary.requestsUsed.coerceAtLeast(0) else 0
        )
        val tokUsed = maxOf(
            if (pToday) primary.tokensUsed.coerceAtLeast(0) else 0,
            if (sToday) secondary.tokensUsed.coerceAtLeast(0) else 0
        )
        val warned = (pToday && primary.lowWarningShownForDay) ||
            (sToday && secondary.lowWarningShownForDay)
        return AiDailyUsageRecord(
            dayKey = todayKey,
            requestsUsed = reqUsed,
            tokensUsed = tokUsed,
            lowWarningShownForDay = warned
        )
    }

    fun isHigherUsageForToday(
        candidate: AiDailyUsageRecord,
        baseline: AiDailyUsageRecord?,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): Boolean {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        if (candidate.dayKey != todayKey) return false
        val hasAnyUsage = candidate.requestsUsed > 0 ||
            candidate.tokensUsed > 0 ||
            candidate.lowWarningShownForDay
        if (!hasAnyUsage) return false
        if (baseline == null || baseline.dayKey != todayKey) return true
        return candidate.requestsUsed > baseline.requestsUsed ||
            candidate.tokensUsed > baseline.tokensUsed ||
            (candidate.lowWarningShownForDay && !baseline.lowWarningShownForDay)
    }

    fun evaluate(
        record: AiDailyUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): AiQuotaStatus {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        val isToday = record.dayKey == todayKey
        val usedReq = if (isToday) record.requestsUsed.coerceAtLeast(0) else 0
        val usedTok = if (isToday) record.tokensUsed.coerceAtLeast(0) else 0
        val warned = isToday && record.lowWarningShownForDay

        val remReq = (DAILY_REQUEST_LIMIT - usedReq).coerceAtLeast(0)
        val remTok = (DAILY_TOKEN_LIMIT - usedTok).coerceAtLeast(0)

        val reqFrac = remReq.toFloat() / DAILY_REQUEST_LIMIT.toFloat()
        val tokFrac = remTok.toFloat() / DAILY_TOKEN_LIMIT.toFloat()
        val minFrac = minOf(reqFrac, tokFrac).coerceIn(0f, 1f)

        val level = when {
            remReq <= 0 || remTok <= 0 -> AiQuotaLevel.EXHAUSTED
            minFrac <= LOW_QUOTA_THRESHOLD_FRACTION -> AiQuotaLevel.LOW
            else -> AiQuotaLevel.NORMAL
        }

        return AiQuotaStatus(
            dayKey = todayKey,
            requestsUsed = usedReq,
            requestLimit = DAILY_REQUEST_LIMIT,
            requestsRemaining = remReq,
            tokensUsed = usedTok,
            tokenLimit = DAILY_TOKEN_LIMIT,
            tokensRemaining = remTok,
            remainingFraction = minFrac,
            level = level,
            canSend = level != AiQuotaLevel.EXHAUSTED,
            lowWarningShownForDay = warned
        )
    }

    fun recordSuccess(
        record: AiDailyUsageRecord,
        tokensConsumed: Int,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        val baseReq = if (record.dayKey == todayKey) record.requestsUsed.coerceAtLeast(0) else 0
        val baseTok = if (record.dayKey == todayKey) record.tokensUsed.coerceAtLeast(0) else 0
        val baseWarned = (record.dayKey == todayKey) && record.lowWarningShownForDay
        return AiDailyUsageRecord(
            dayKey = todayKey,
            requestsUsed = baseReq + 1,
            tokensUsed = baseTok + tokensConsumed.coerceAtLeast(1),
            lowWarningShownForDay = baseWarned
        )
    }

    fun markExhausted(
        record: AiDailyUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        return AiDailyUsageRecord(
            dayKey = todayKey,
            requestsUsed = maxOf(
                if (record.dayKey == todayKey) record.requestsUsed else 0,
                DAILY_REQUEST_LIMIT
            ),
            tokensUsed = maxOf(
                if (record.dayKey == todayKey) record.tokensUsed else 0,
                DAILY_TOKEN_LIMIT
            ),
            lowWarningShownForDay = true
        )
    }

    fun markLowWarningShown(
        record: AiDailyUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = UTC_TIME_ZONE
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        return if (record.dayKey == todayKey) {
            record.copy(lowWarningShownForDay = true)
        } else {
            AiDailyUsageRecord(dayKey = todayKey, lowWarningShownForDay = true)
        }
    }
}
