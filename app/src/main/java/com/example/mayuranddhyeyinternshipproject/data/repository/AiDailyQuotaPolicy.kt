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

    fun dayKeyFor(nowMillis: Long = System.currentTimeMillis(), timeZone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = timeZone
        return fmt.format(Date(nowMillis))
    }

    fun evaluate(
        record: AiDailyUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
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
        timeZone: TimeZone = TimeZone.getDefault()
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
        timeZone: TimeZone = TimeZone.getDefault()
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        return AiDailyUsageRecord(
            dayKey = todayKey,
            requestsUsed = DAILY_REQUEST_LIMIT,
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
        timeZone: TimeZone = TimeZone.getDefault()
    ): AiDailyUsageRecord {
        val todayKey = dayKeyFor(nowMillis, timeZone)
        return if (record.dayKey == todayKey) {
            record.copy(lowWarningShownForDay = true)
        } else {
            AiDailyUsageRecord(dayKey = todayKey, lowWarningShownForDay = true)
        }
    }
}
