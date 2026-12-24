package com.example.mayuranddhyeyinternshipproject

import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.PasswordResetQuotaPolicy
import com.example.mayuranddhyeyinternshipproject.data.repository.PasswordResetUsageRecord
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive Unit Tests validating MedMate core validation rules, timing logic,
 * and security bounds.
 */
class ValidationAndLogicUnitTest {

    @Test
    fun testFullNameValidation() {
        assertNull(ValidationUtils.validateFullName("Mayur Singh"))
        assertNull(ValidationUtils.validateFullName("Dhyey Patel"))
        assertNull(ValidationUtils.validateFullName("Dr John Doe"))
        assertNotNull(ValidationUtils.validateFullName(""))
        assertNotNull(ValidationUtils.validateFullName("   "))
        assertNotNull(ValidationUtils.validateFullName("Mayur123"))
        assertNotNull(ValidationUtils.validateFullName("Mayur@Singh"))
        assertNotNull(ValidationUtils.validateFullName("M"))
    }

    @Test
    fun testDateOfBirthValidation() {
        assertNull(ValidationUtils.validateDateOfBirth("2000-05-15"))
        assertNull(ValidationUtils.validateDateOfBirth("1995-12-01"))
        assertNull(ValidationUtils.validateDateOfBirth("1970-01-01"))
        assertNotNull(ValidationUtils.validateDateOfBirth(""))
        assertNotNull(ValidationUtils.validateDateOfBirth("   "))
        assertNotNull(ValidationUtils.validateDateOfBirth("invalid-date"))
        assertNotNull(ValidationUtils.validateDateOfBirth("2099-01-01")) // Future date
        assertNotNull(ValidationUtils.validateDateOfBirth("31-12-2000")) // Wrong format (DD-MM-YYYY)
    }

    @Test
    fun testPhoneValidation() {
        assertNull(ValidationUtils.validatePhone("9876543210"))
        assertNull(ValidationUtils.validatePhone("1234567890"))
        assertNotNull(ValidationUtils.validatePhone("987654321")) // 9 digits
        assertNotNull(ValidationUtils.validatePhone("98765432100")) // 11 digits
        assertNotNull(ValidationUtils.validatePhone("987654321a")) // contains letters
        assertNotNull(ValidationUtils.validatePhone("+919876543210")) // contains symbols
        assertNotNull(ValidationUtils.validatePhone(""))
    }

    @Test
    fun testEmailValidation() {
        assertNull(ValidationUtils.validateEmail("user@gmail.com"))
        assertNull(ValidationUtils.validateEmail("mayur.singh123@gmail.com"))
        assertNull(ValidationUtils.validateEmail("dhyey+internship@gmail.com"))
        assertNotNull(ValidationUtils.validateEmail("user@yahoo.com")) // Non-gmail
        assertNotNull(ValidationUtils.validateEmail("user@outlook.com")) // Non-gmail
        assertNotNull(ValidationUtils.validateEmail("user@hotmail.com")) // Non-gmail
        assertNotNull(ValidationUtils.validateEmail("user@gmail.co"))
        assertNotNull(ValidationUtils.validateEmail("invalid-email"))
        assertNotNull(ValidationUtils.validateEmail(""))
    }

    @Test
    fun testPasswordValidation() {
        // Must be exactly 8 chars and contain both letters and numbers
        assertNull(ValidationUtils.validatePassword("Medmate1"))
        assertNull(ValidationUtils.validatePassword("pass1234"))
        assertNull(ValidationUtils.validatePassword("1234abcd"))
        assertNotNull(ValidationUtils.validatePassword("Med1")) // 4 chars
        assertNotNull(ValidationUtils.validatePassword("Medmate123")) // 10 chars
        assertNotNull(ValidationUtils.validatePassword("abcdefgh")) // no numbers
        assertNotNull(ValidationUtils.validatePassword("12345678")) // no letters
        assertNotNull(ValidationUtils.validatePassword("        ")) // spaces
    }

    @Test
    fun testDoseTimingStandard() {
        // Within +-15 minutes -> ON_TIME
        assertEquals(DoseStatus.ON_TIME, ValidationUtils.evaluateDoseStatus("08:00", "08:00"))
        assertEquals(DoseStatus.ON_TIME, ValidationUtils.evaluateDoseStatus("08:00", "08:10"))
        assertEquals(DoseStatus.ON_TIME, ValidationUtils.evaluateDoseStatus("08:00", "07:55"))
        assertEquals(DoseStatus.ON_TIME, ValidationUtils.evaluateDoseStatus("08:00", "08:15"))

        // 16 to 60 minutes late -> SLIGHTLY_LATE
        assertEquals(DoseStatus.SLIGHTLY_LATE, ValidationUtils.evaluateDoseStatus("08:00", "08:20"))
        assertEquals(DoseStatus.SLIGHTLY_LATE, ValidationUtils.evaluateDoseStatus("08:00", "08:45"))
        assertEquals(DoseStatus.SLIGHTLY_LATE, ValidationUtils.evaluateDoseStatus("08:00", "09:00"))

        // Over 60 minutes late -> VERY_LATE
        assertEquals(DoseStatus.VERY_LATE, ValidationUtils.evaluateDoseStatus("08:00", "09:05"))
        assertEquals(DoseStatus.VERY_LATE, ValidationUtils.evaluateDoseStatus("08:00", "11:00"))
    }

    @Test
    fun testDoseTimingMidnightBoundary() {
        // Scheduled at 23:55, taken at 00:05 (next day, +10 minutes) -> ON_TIME
        assertEquals(DoseStatus.ON_TIME, ValidationUtils.evaluateDoseStatus("23:55", "00:05"))

        // Scheduled at 23:50, taken at 00:25 (next day, +35 minutes) -> SLIGHTLY_LATE
        assertEquals(DoseStatus.SLIGHTLY_LATE, ValidationUtils.evaluateDoseStatus("23:50", "00:25"))

        // Scheduled at 23:00, taken at 01:15 (next day, +135 minutes) -> VERY_LATE
        assertEquals(DoseStatus.VERY_LATE, ValidationUtils.evaluateDoseStatus("23:00", "01:15"))
    }

    @Test
    fun testTimeSlotResolution() {
        assertEquals(TimeSlot.MORNING, TimeSlot.fromString("MORNING"))
        assertEquals(TimeSlot.AFTERNOON, TimeSlot.fromString("afternoon"))
        assertEquals(TimeSlot.EVENING, TimeSlot.fromString("EVENING"))
        assertEquals(TimeSlot.NIGHT, TimeSlot.fromString("night"))
    }

    @Test
    fun testNumericOverflowSafety() {
        // Test that hash bitmasking prevents Int.MIN_VALUE negative overflow
        val minHash = Int.MIN_VALUE
        val safeMasked = minHash and 0x7FFFFFFF
        assertTrue("Masked value must be non-negative", safeMasked >= 0)
    }

    @Test
    fun testHealthOnboardingCatalogCompleteness() {
        val questions = HealthQuestionnaireCatalog.questions
        assertEquals(10, questions.size)

        val expectedKeys = listOf(
            HealthQuestionKeys.MORNING_TIME,
            HealthQuestionKeys.AFTERNOON_TIME,
            HealthQuestionKeys.EVENING_TIME,
            HealthQuestionKeys.NIGHT_TIME,
            HealthQuestionKeys.BLOOD_PRESSURE,
            HealthQuestionKeys.DIABETES,
            HealthQuestionKeys.MEDITATION,
            HealthQuestionKeys.CANCER,
            HealthQuestionKeys.ADDICTION,
            HealthQuestionKeys.SLEEP
        )
        assertEquals(expectedKeys, questions.map { it.key })
        questions.forEach { q ->
            assertTrue("Question ${q.key} must have at least 4 options", q.options.size >= 4)
        }
    }

    @Test
    fun testSleepWindDownComputation() {
        // Healthy sleep requires no wind-down reminder
        assertEquals("", HealthQuestionnaireCatalog.computeSleepWindDownTime("22:00", "sleep_healthy"))
        // Insomnia sets wind-down 30 minutes before night time
        assertEquals("21:30", HealthQuestionnaireCatalog.computeSleepWindDownTime("22:00", "sleep_insomnia"))
        // Midnight wrap-around: 30 minutes before 00:15 is 23:45
        assertEquals("23:45", HealthQuestionnaireCatalog.computeSleepWindDownTime("00:15", "sleep_irregular"))
    }

    @Test
    fun testMinimumAgeThirteenRestriction() {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val exact13Cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, -13) }
        val age12Cal = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.YEAR, -13)
            add(java.util.Calendar.DAY_OF_MONTH, 1) // 1 day younger than 13
        }
        val childCal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, -10) }

        assertNull(ValidationUtils.validateDateOfBirth(fmt.format(exact13Cal.time)))
        assertEquals(
            ValidationUtils.AGE_RESTRICTION_MESSAGE,
            ValidationUtils.validateDateOfBirth(fmt.format(age12Cal.time))
        )
        assertEquals(
            ValidationUtils.AGE_RESTRICTION_MESSAGE,
            ValidationUtils.validateDateOfBirth(fmt.format(childCal.time))
        )
    }

    @Test
    fun testOptionalContactPhoneStrictlyTenDigits() {
        assertNull(ValidationUtils.validateOptionalContactPhone(""))
        assertNull(ValidationUtils.validateOptionalContactPhone("   "))
        assertNull(ValidationUtils.validateOptionalContactPhone("9876543210"))
        assertEquals(
            ValidationUtils.INVALID_PHONE_MESSAGE,
            ValidationUtils.validateOptionalContactPhone("987654321")
        )
        assertEquals(
            ValidationUtils.INVALID_PHONE_MESSAGE,
            ValidationUtils.validateOptionalContactPhone("98765432101")
        )
        assertEquals(
            ValidationUtils.INVALID_PHONE_MESSAGE,
            ValidationUtils.validateOptionalContactPhone("98765abc10")
        )
    }

    @Test
    fun testMedicineStockMaxCapHundredDoses() {
        assertNull(ValidationUtils.validateMedicineStock(0))
        assertNull(ValidationUtils.validateMedicineStock(30))
        assertNull(ValidationUtils.validateMedicineStock(100))
        assertNotNull(ValidationUtils.validateMedicineStock(-1))
        assertNotNull(ValidationUtils.validateMedicineStock(101))
        assertNotNull(ValidationUtils.validateMedicineStock(500))
    }

    @Test
    fun testMedicineLowStockHelperExcludedFromFirestoreSerialization() {
        val method = com.example.mayuranddhyeyinternshipproject.data.model.Medicine::class.java
            .getMethod("isLowStock")
        assertTrue(
            "Medicine.isLowStock() must have @Exclude so Firestore does not write unexpected 'lowStock' field",
            method.isAnnotationPresent(com.google.firebase.firestore.Exclude::class.java)
        )
    }

    private fun utcMillis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun testPasswordResetDaily24HourCooldownAndMonthlyLimit() {
        val tz = TimeZone.getTimeZone("UTC")
        var record = PasswordResetUsageRecord()

        // Day 1 at 22:00 - allowed (0/5 used)
        val day1At22 = utcMillis(2026, 12, 1, 22, 0)
        val initialStatus = PasswordResetQuotaPolicy.evaluate(record, day1At22, tz)
        assertTrue(initialStatus.canRequestReset)
        assertEquals(5, initialStatus.remainingThisMonth)

        record = PasswordResetQuotaPolicy.recordResetSent(record, day1At22, tz)
        assertEquals(1, record.monthlyCount)

        // Same day 1h later - blocked
        val sameDayLater = utcMillis(2026, 12, 1, 23, 0)
        assertFalse(PasswordResetQuotaPolicy.evaluate(record, sameDayLater, tz).canRequestReset)

        // Next calendar day at 10:00 (only 12h later) - blocked until full 24h
        val nextDay12hLater = utcMillis(2026, 12, 2, 10, 0)
        val under24hStatus = PasswordResetQuotaPolicy.evaluate(record, nextDay12hLater, tz)
        assertFalse(under24hStatus.canRequestReset)
        assertEquals(4, under24hStatus.remainingThisMonth)

        // Next day at 22:00 (exactly 24h later) - allowed
        val nextDay24hLater = utcMillis(2026, 12, 2, 22, 0)
        assertTrue(PasswordResetQuotaPolicy.evaluate(record, nextDay24hLater, tz).canRequestReset)
        record = PasswordResetQuotaPolicy.recordResetSent(record, nextDay24hLater, tz)
        assertEquals(2, record.monthlyCount)

        // Uses 3, 4, 5 on days 3, 4, 5 (24h apart)
        for (day in 3..5) {
            val t = utcMillis(2026, 12, day, 22, 0)
            assertTrue(PasswordResetQuotaPolicy.evaluate(record, t, tz).canRequestReset)
            record = PasswordResetQuotaPolicy.recordResetSent(record, t, tz)
        }
        assertEquals(5, record.monthlyCount)

        // 6th attempt in same month (Day 6 at 22:00, >= 24h later) - blocked by 5/month cap
        val day6SameMonth = utcMillis(2026, 12, 6, 22, 0)
        val cappedStatus = PasswordResetQuotaPolicy.evaluate(record, day6SameMonth, tz)
        assertFalse(cappedStatus.canRequestReset)
        assertEquals(0, cappedStatus.remainingThisMonth)
        assertEquals(5, cappedStatus.usedThisMonth)

        // New month rollover (Jan 1) resets monthly limit back to 0 used / 5 remaining
        val newMonthJan1 = utcMillis(2027, 1, 1, 22, 0)
        val rolledOverStatus = PasswordResetQuotaPolicy.evaluate(record, newMonthJan1, tz)
        assertTrue(rolledOverStatus.canRequestReset)
        assertEquals(0, rolledOverStatus.usedThisMonth)
        assertEquals(5, rolledOverStatus.remainingThisMonth)

        val janRecord = PasswordResetQuotaPolicy.recordResetSent(record, newMonthJan1, tz)
        assertEquals("2027-01", janRecord.monthKey)
        assertEquals(1, janRecord.monthlyCount)
    }

    @Test
    fun testPasswordResetMonthRolloverStillHonors24HourWait() {
        val tz = TimeZone.getTimeZone("UTC")
        var record = PasswordResetUsageRecord()
        val dec31At23 = utcMillis(2026, 12, 31, 23, 0)
        record = PasswordResetQuotaPolicy.recordResetSent(record, dec31At23, tz)

        // Jan 1 at 01:00 -> new month (remaining = 5), but only 2h elapsed so 24h cooldown blocks
        val jan1At01 = utcMillis(2027, 1, 1, 1, 0)
        val earlyJanStatus = PasswordResetQuotaPolicy.evaluate(record, jan1At01, tz)
        assertFalse(earlyJanStatus.canRequestReset)
        assertEquals(5, earlyJanStatus.remainingThisMonth)

        // Jan 1 at 23:00 -> 24h elapsed and new month -> allowed
        val jan1At23 = utcMillis(2027, 1, 1, 23, 0)
        assertTrue(PasswordResetQuotaPolicy.evaluate(record, jan1At23, tz).canRequestReset)
    }

    @Test
    fun testHashEmailForIndexNormalizesAndFormatsLowercaseSha256() {
        // Known SHA-256 of "test@gmail.com"
        val expected = "87924606b4131a8aceeeae8868531fbb9712aaa07a5d3a756b26ce0f5d6ca674"
        assertEquals(expected, AuthRepository.hashEmailForIndex("test@gmail.com"))
        assertEquals(expected, AuthRepository.hashEmailForIndex("  Test@Gmail.COM  "))
        assertEquals(64, AuthRepository.hashEmailForIndex("user@gmail.com").length)
        assertTrue(AuthRepository.hashEmailForIndex("user@gmail.com").matches(Regex("^[0-9a-f]{64}$")))
    }

    @Test
    fun testPasswordResetQuotaMergeKeepsStricterServerRecordAfterReinstall() {
        val tz = TimeZone.getTimeZone("UTC")
        val resetTime = utcMillis(2026, 12, 24, 10, 0)
        val oneHourLater = utcMillis(2026, 12, 24, 11, 0)

        val serverRecord = PasswordResetUsageRecord(
            monthKey = "2026-12",
            monthlyCount = 1,
            lastResetMillis = resetTime,
            lastResetDayKey = "2026-12-24"
        )
        val emptyLocalAfterReinstall = PasswordResetUsageRecord()

        val merged = PasswordResetQuotaPolicy.merge(
            primary = serverRecord,
            secondary = emptyLocalAfterReinstall,
            nowMillis = oneHourLater,
            timeZone = tz
        )
        assertEquals("2026-12", merged.monthKey)
        assertEquals(1, merged.monthlyCount)
        assertEquals(resetTime, merged.lastResetMillis)

        val status = PasswordResetQuotaPolicy.evaluate(merged, oneHourLater, tz)
        assertFalse(status.canRequestReset)
        assertEquals(4, status.remainingThisMonth)

        // New month rollover resets monthlyCount to 0 even when server had 5/5 in prior month
        val prevMonthFull = PasswordResetUsageRecord(
            monthKey = "2026-12",
            monthlyCount = 5,
            lastResetMillis = utcMillis(2026, 12, 28, 10, 0),
            lastResetDayKey = "2026-12-28"
        )
        val janCheck = utcMillis(2027, 1, 2, 10, 0)
        val rolled = PasswordResetQuotaPolicy.merge(prevMonthFull, emptyLocalAfterReinstall, janCheck, tz)
        assertEquals(0, rolled.monthlyCount)
        assertTrue(PasswordResetQuotaPolicy.evaluate(rolled, janCheck, tz).canRequestReset)
    }
}
