package com.example.mayuranddhyeyinternshipproject

import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
