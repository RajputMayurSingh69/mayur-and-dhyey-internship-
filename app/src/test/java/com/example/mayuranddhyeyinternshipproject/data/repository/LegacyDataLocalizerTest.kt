package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.MedMateNotification
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LegacyDataLocalizerTest {

    @Before
    fun setUp() {
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
        TopNotificationBannerState.dismiss()
        TopNotificationBannerState.updateNextDoseText(null)
    }

    @After
    fun tearDown() {
        TopNotificationBannerState.dismiss()
        TopNotificationBannerState.updateNextDoseText(null)
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
    }

    @Test
    fun localizeWellnessLogTranslatesEnglishCheckInToHindiAndBack() {
        val englishLog = WellnessLog(
            id = "log1",
            userId = "u1",
            category = "MEDITATION",
            title = "Daily Meditation Time",
            value = "Completed",
            notes = "Scheduled routine completed at 07:00",
            date = "2026-12-04"
        )

        val hindiLog = LegacyDataLocalizer.localizeWellnessLog(englishLog, isHindi = true)
        assertEquals("दैनिक ध्यान का समय", hindiLog.title)
        assertEquals("पूर्ण", hindiLog.value)
        assertEquals("07:00 की निर्धारित दिनचर्या पूरी हुई", hindiLog.notes)

        val roundTrippedEn = LegacyDataLocalizer.localizeWellnessLog(hindiLog, isHindi = false)
        assertEquals("Daily Meditation Time", roundTrippedEn.title)
        assertEquals("Completed", roundTrippedEn.value)
        assertEquals("Scheduled routine completed at 07:00", roundTrippedEn.notes)
    }

    @Test
    fun localizeWellnessLogTranslatesBPLogAndSleepLog() {
        val bpLog = WellnessLog(
            title = "Blood Pressure Check",
            value = "Normal BP",
            notes = ""
        )
        val hindiBp = LegacyDataLocalizer.localizeWellnessLog(bpLog, isHindi = true)
        assertEquals("ब्लड प्रेशर जांच", hindiBp.title)
        assertEquals("सामान्य बीपी", hindiBp.value)

        val sleepLog = WellnessLog(
            title = "Sleep Log",
            value = "7.5 hrs (Rested)",
            notes = "Sleep pattern recorded"
        )
        val hindiSleep = LegacyDataLocalizer.localizeWellnessLog(sleepLog, isHindi = true)
        assertEquals("नींद लॉग", hindiSleep.title)
        assertEquals("7.5 घंटे (ताज़गी भरी)", hindiSleep.value)
        assertEquals("नींद का पैटर्न दर्ज किया गया", hindiSleep.notes)
    }

    @Test
    fun localizeNotificationTranslatesStoredDoseAndStockAlerts() {
        val doseNotif = MedMateNotification(
            id = "n1",
            title = "Time for Paracetamol",
            message = "Please take your Paracetamol (500 mg) scheduled for Morning at 08:00 AM.",
            medicineName = "Paracetamol",
            dosage = "500 mg",
            slotName = "Morning",
            scheduledTime = "08:00 AM"
        )
        val hindiDose = LegacyDataLocalizer.localizeNotification(doseNotif, isHindi = true)
        assertEquals("Paracetamol लेने का समय", hindiDose.title)
        assertTrue(hindiDose.message.contains("कृपया"))
        assertEquals("सुबह", hindiDose.slotName)

        val roundTrippedDose = LegacyDataLocalizer.localizeNotification(hindiDose, isHindi = false)
        assertEquals(doseNotif.title, roundTrippedDose.title)
        assertEquals(doseNotif.message, roundTrippedDose.message)
        assertEquals("Morning", roundTrippedDose.slotName)

        val stockNotif = MedMateNotification(
            id = "n2",
            title = "Update Stock for Paracetamol",
            message = "Please update the stock details for Paracetamol. Stock is 0, so the reminder alarm is paused until you refill it.",
            medicineName = "Paracetamol",
            dosage = "Stock: 0",
            slotName = "Stock Update"
        )
        val hindiStock = LegacyDataLocalizer.localizeNotification(stockNotif, isHindi = true)
        assertEquals("Paracetamol का स्टॉक अपडेट करें", hindiStock.title)
        assertEquals("स्टॉक: 0", hindiStock.dosage)
        assertEquals("स्टॉक अपडेट", hindiStock.slotName)
        assertTrue(hindiStock.message.contains("स्टॉक 0 है"))
    }

    @Test
    fun localizeDosageFormTranslatesOpenFdaForms() {
        assertEquals("टैबलेट", LegacyDataLocalizer.localizeDosageForm("TABLET", isHindi = true))
        assertEquals("कैप्सूल", LegacyDataLocalizer.localizeDosageForm("CAPSULE", isHindi = true))
        assertEquals("टैबलेट", LegacyDataLocalizer.localizeDosageForm("TABLET, FILM COATED", isHindi = true))
        assertEquals("Tablet", LegacyDataLocalizer.localizeDosageForm("टैबलेट", isHindi = false))
    }

    @Test
    fun topNotificationBannerStateUpdatesDynamicallyAcrossLanguageSwitch() {
        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
        TopNotificationBannerState.updateNextDose("Paracetamol", "12:57 PM")
        assertEquals("Next: Paracetamol at 12:57 PM", TopNotificationBannerState.bannerText.value)

        AppLanguageManager.setLanguageForTest(AppLanguage.HINDI)
        TopNotificationBannerState.refreshForLanguage()
        assertEquals("अगली खुराक: Paracetamol (12:57 PM)", TopNotificationBannerState.bannerText.value)

        TopNotificationBannerState.updateAllCompleted(3)
        assertEquals("आज की सभी 3 खुराकें पूरी हो गईं", TopNotificationBannerState.bannerText.value)

        AppLanguageManager.setLanguageForTest(AppLanguage.ENGLISH)
        TopNotificationBannerState.onBellClicked {}
        assertEquals("All 3 doses completed today", TopNotificationBannerState.bannerText.value)
    }
}
