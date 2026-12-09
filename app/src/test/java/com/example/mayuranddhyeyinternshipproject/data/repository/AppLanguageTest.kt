package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AppLanguageTest {

    @Before
    fun setUp() {
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
    }

    @After
    fun tearDown() {
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
    }

    @Test
    fun testOnlyTwoLanguagesSupportedAndFromCodeParsesSafely() {
        assertEquals(2, AppLanguage.entries.size)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("fr"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromCode("hi"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromCode("HI"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromCode("hi-IN"))
    }

    @Test
    fun testLanguageSwitchingSwitchesHelpersBetweenEnglishAndHindi() {
        // Default English
        assertEquals("Home", AppLanguageManager.tr("Home", "होम"))
        assertEquals("Morning", TimeSlot.MORNING.localizedTitle())
        assertEquals("On Time", DoseStatus.ON_TIME.localizedLabel())
        assertEquals("Tablet", MedicineForm.TABLET.localizedDisplayName())
        assertEquals(ValidationUtils.AGE_RESTRICTION_MESSAGE, ValidationUtils.ageRestrictionMessage())
        assertEquals(ValidationUtils.INVALID_PHONE_MESSAGE, ValidationUtils.invalidPhoneMessage())

        // Switch to Hindi
        AppLanguageManager.setLanguageForTest(AppLanguage.HINDI)
        assertTrue(AppLanguageManager.isHindi())
        assertEquals("होम", AppLanguageManager.tr("Home", "होम"))
        assertEquals("सुबह", TimeSlot.MORNING.localizedTitle())
        assertEquals("समय पर", DoseStatus.ON_TIME.localizedLabel())
        assertEquals("गोली", MedicineForm.TABLET.localizedDisplayName())
        assertNotEquals(ValidationUtils.AGE_RESTRICTION_MESSAGE, ValidationUtils.ageRestrictionMessage())
        assertNotEquals(ValidationUtils.INVALID_PHONE_MESSAGE, ValidationUtils.invalidPhoneMessage())

        val bpQuestion = HealthQuestionnaireCatalog.questions.first { it.key == HealthQuestionKeys.BLOOD_PRESSURE }
        assertNotEquals(bpQuestion.title, bpQuestion.localizedTitle())
        assertNotEquals("Normal BP", HealthQuestionnaireCatalog.optionLabel(HealthQuestionKeys.BLOOD_PRESSURE, "bp_normal"))

        // Password reset quota Hindi reason check
        val tz = TimeZone.getTimeZone("UTC")
        var record = PasswordResetUsageRecord()
        val baseCal = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 1, 10, 0, 0) }
        for (i in 0 until 5) {
            baseCal.set(2026, Calendar.DECEMBER, 1 + i, 10, 0, 0)
            record = PasswordResetQuotaPolicy.recordResetSent(record, baseCal.timeInMillis, tz)
        }
        val dec6 = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 6, 10, 0, 0) }.timeInMillis
        val quotaDecision = PasswordResetQuotaPolicy.evaluate(record, dec6, tz)
        assertTrue(!quotaDecision.canRequestReset)
        assertTrue(quotaDecision.blockedReason?.contains("5") == true)

        // Switch back to English cleanly
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
        assertEquals("Home", AppLanguageManager.tr("Home", "होम"))
        assertEquals("Morning", TimeSlot.MORNING.localizedTitle())
        assertEquals("Tablet", MedicineForm.TABLET.localizedDisplayName())
    }
}
