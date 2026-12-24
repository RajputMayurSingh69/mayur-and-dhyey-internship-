package com.example.mayuranddhyeyinternshipproject.data.repository

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Persisted usage record for password reset link requests per email.
 */
data class PasswordResetUsageRecord(
    val monthKey: String = "",
    val monthlyCount: Int = 0,
    val lastResetMillis: Long = 0L,
    val lastResetDayKey: String = ""
)

/**
 * Snapshot of a user's current password reset eligibility and monthly quota.
 */
data class PasswordResetQuotaStatus(
    val canRequestReset: Boolean,
    val usedThisMonth: Int,
    val remainingThisMonth: Int,
    val waitMillisRemaining: Long,
    val blockedReason: String?,
    val nextResetMonthLabel: String
)

/**
 * Enforces password reset link quota:
 * - Up to 5 reset link requests per calendar month (automatically resets to 0 on a new month).
 * - At most 1 request per calendar day, with a full 24-hour wait before the next request.
 */
object PasswordResetQuotaPolicy {

    const val MAX_RESETS_PER_MONTH = 5
    const val RESET_COOLDOWN_MILLIS = 24L * 60L * 60L * 1000L

    fun evaluate(
        record: PasswordResetUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): PasswordResetQuotaStatus {
        val currentMonthKey = monthKeyFor(nowMillis, timeZone)
        val currentDayKey = dayKeyFor(nowMillis, timeZone)
        val nextMonthLabel = nextMonthLabelFor(nowMillis, timeZone)

        val effectiveMonthlyCount = if (record.monthKey == currentMonthKey) {
            record.monthlyCount.coerceIn(0, MAX_RESETS_PER_MONTH)
        } else {
            0
        }
        val remainingThisMonth = (MAX_RESETS_PER_MONTH - effectiveMonthlyCount).coerceAtLeast(0)

        if (effectiveMonthlyCount >= MAX_RESETS_PER_MONTH) {
            val nextMonthMillis = nextMonthStartMillisFor(nowMillis, timeZone)
            val waitMillis = (nextMonthMillis - nowMillis).coerceAtLeast(0L)
            return PasswordResetQuotaStatus(
                canRequestReset = false,
                usedThisMonth = effectiveMonthlyCount,
                remainingThisMonth = 0,
                waitMillisRemaining = waitMillis,
                blockedReason = AppLanguageManager.tr(
                    "Monthly limit reached ($MAX_RESETS_PER_MONTH/$MAX_RESETS_PER_MONTH reset links used). Limit resets to 0 on $nextMonthLabel.",
                    "मासिक सीमा पूरी हो गई है ($MAX_RESETS_PER_MONTH/$MAX_RESETS_PER_MONTH रीसेट लिंक उपयोग हो चुके हैं)। $nextMonthLabel को सीमा 0 पर रीसेट होगी।"
                ),
                nextResetMonthLabel = nextMonthLabel
            )
        }

        if (record.lastResetMillis > 0L) {
            val nextAllowedBy24h = record.lastResetMillis + RESET_COOLDOWN_MILLIS
            val nextAllowedByDay = if (record.lastResetDayKey == currentDayKey) {
                nextDayStartMillisFor(nowMillis, timeZone)
            } else {
                0L
            }
            val nextAllowedMillis = maxOf(nextAllowedBy24h, nextAllowedByDay)
            if (nowMillis < nextAllowedMillis) {
                val waitMillis = nextAllowedMillis - nowMillis
                val waitText = formatRemainingWait(waitMillis)
                return PasswordResetQuotaStatus(
                    canRequestReset = false,
                    usedThisMonth = effectiveMonthlyCount,
                    remainingThisMonth = remainingThisMonth,
                    waitMillisRemaining = waitMillis,
                    blockedReason = AppLanguageManager.tr(
                        "Only 1 password reset allowed per day. Please wait $waitText (24 hours) for your next reset. ($remainingThisMonth/$MAX_RESETS_PER_MONTH left this month)",
                        "प्रतिदिन केवल 1 पासवर्ड रीसेट की अनुमति है। अगले रीसेट के लिए कृपया $waitText (24 घंटे) प्रतीक्षा करें। (इस महीने $remainingThisMonth/$MAX_RESETS_PER_MONTH शेष)"
                    ),
                    nextResetMonthLabel = nextMonthLabel
                )
            }
        }

        return PasswordResetQuotaStatus(
            canRequestReset = true,
            usedThisMonth = effectiveMonthlyCount,
            remainingThisMonth = remainingThisMonth,
            waitMillisRemaining = 0L,
            blockedReason = null,
            nextResetMonthLabel = nextMonthLabel
        )
    }

    fun recordResetSent(
        record: PasswordResetUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): PasswordResetUsageRecord {
        val currentMonthKey = monthKeyFor(nowMillis, timeZone)
        val currentDayKey = dayKeyFor(nowMillis, timeZone)
        val baseCount = if (record.monthKey == currentMonthKey) {
            record.monthlyCount.coerceAtLeast(0)
        } else {
            0
        }
        return PasswordResetUsageRecord(
            monthKey = currentMonthKey,
            monthlyCount = (baseCount + 1).coerceAtMost(MAX_RESETS_PER_MONTH),
            lastResetMillis = nowMillis,
            lastResetDayKey = currentDayKey
        )
    }

    /**
     * Merges two password reset usage records (e.g., Firestore server record and local cache)
     * keeping the stricter limits for the current month and latest reset timestamp so stale
     * local state or reinstalls can never lower server-recorded usage.
     */
    fun merge(
        primary: PasswordResetUsageRecord,
        secondary: PasswordResetUsageRecord,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getTimeZone("UTC")
    ): PasswordResetUsageRecord {
        val currentMonthKey = monthKeyFor(nowMillis, timeZone)
        val pCount = if (primary.monthKey == currentMonthKey) primary.monthlyCount.coerceIn(0, MAX_RESETS_PER_MONTH) else 0
        val sCount = if (secondary.monthKey == currentMonthKey) secondary.monthlyCount.coerceIn(0, MAX_RESETS_PER_MONTH) else 0
        val mergedCount = maxOf(pCount, sCount)

        val latest = if (secondary.lastResetMillis > primary.lastResetMillis) secondary else primary
        val mergedLastMillis = maxOf(primary.lastResetMillis, secondary.lastResetMillis)
        val mergedLastDayKey = if (mergedLastMillis > 0L) {
            latest.lastResetDayKey.ifBlank { dayKeyFor(mergedLastMillis, timeZone) }
        } else {
            ""
        }
        val mergedMonthKey = if (mergedCount > 0) currentMonthKey else latest.monthKey
        return PasswordResetUsageRecord(
            monthKey = mergedMonthKey,
            monthlyCount = mergedCount,
            lastResetMillis = mergedLastMillis,
            lastResetDayKey = mergedLastDayKey
        )
    }

    fun formatRemainingWait(waitMillis: Long): String {
        val clamped = waitMillis.coerceAtLeast(0L)
        val totalMinutes = (clamped + 59_999L) / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            else -> "1m"
        }
    }

    fun monthKeyFor(epochMillis: Long, timeZone: TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return "%04d-%02d".format(Locale.US, year, month)
    }

    fun dayKeyFor(epochMillis: Long, timeZone: TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(Locale.US, year, month, day)
    }

    private fun nextDayStartMillisFor(epochMillis: Long, timeZone: TimeZone): Long {
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
    }

    private fun nextMonthStartMillisFor(epochMillis: Long, timeZone: TimeZone): Long {
        return Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, 1)
        }.timeInMillis
    }

    private fun nextMonthLabelFor(epochMillis: Long, timeZone: TimeZone): String {
        val nextMonthStart = nextMonthStartMillisFor(epochMillis, timeZone)
        val formatter = SimpleDateFormat(
            "MMM d, yyyy",
            Locale.forLanguageTag(AppLanguageManager.currentLanguage.code)
        ).apply {
            this.timeZone = timeZone
        }
        return formatter.format(nextMonthStart)
    }
}
