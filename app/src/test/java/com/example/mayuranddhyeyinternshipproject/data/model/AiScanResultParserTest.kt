package com.example.mayuranddhyeyinternshipproject.data.model

import com.example.mayuranddhyeyinternshipproject.data.repository.AiAssistantRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.AiDailyQuotaPolicy
import com.example.mayuranddhyeyinternshipproject.data.repository.AiDailyUsageRecord
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaLevel
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.MedMateAiContextSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class AiScanResultParserTest {

    @Test
    fun parse_extractsMedmateJsonAndStripsFenceFromDisplayText() {
        val raw = """
            This strip shows Paracetamol 500 mg tablets. Please verify with your doctor before taking it.

            ```medmate_json
            {"name":"Paracetamol","dosage":"500 mg","form":"TABLET","slots":["MORNING","NIGHT"],"notes":"After food"}
            ```
        """.trimIndent()

        val parsed = AiScanResultParser.parse(raw)
        assertEquals(
            "This strip shows Paracetamol 500 mg tablets. Please verify with your doctor before taking it.",
            parsed.displayText
        )
        val draft = parsed.scannedDraft
        assertNotNull(draft)
        assertEquals("Paracetamol", draft!!.name)
        assertEquals("500 mg", draft.dosage)
        assertEquals(MedicineForm.TABLET, draft.form)
        assertEquals(listOf(TimeSlot.MORNING, TimeSlot.NIGHT), draft.suggestedSlots)
        assertEquals("After food", draft.notes)
    }

    @Test
    fun parse_plainTextWithoutJson_returnsNullDraft() {
        val raw = "You have 1 dose of Metformin remaining tonight at 9:00 PM."
        val parsed = AiScanResultParser.parse(raw)
        assertEquals(raw, parsed.displayText)
        assertNull(parsed.scannedDraft)
    }

    @Test
    fun parse_blankNameOrMalformedJson_returnsNullDraftSafely() {
        val malformed = """
            Could not read clearly.
            ```medmate_json
            {invalid json
            ```
        """.trimIndent()
        val parsedMalformed = AiScanResultParser.parse(malformed)
        assertNull(parsedMalformed.scannedDraft)

        val blankName = """
            ```medmate_json
            {"name":"  ","dosage":"10 ml","form":"SYRUP","slots":["EVENING"]}
            ```
        """.trimIndent()
        assertNull(AiScanResultParser.parse(blankName).scannedDraft)
    }

    @Test
    fun encodeAndDecodeDraft_roundTripsCleanly() {
        val original = ScannedMedicineDraft(
            name = "Azithromycin",
            dosage = "500 mg",
            form = MedicineForm.CAPSULE,
            suggestedSlots = listOf(TimeSlot.AFTERNOON),
            notes = "Before lunch"
        )
        val json = AiScanResultParser.encodeDraft(original)
        val restored = AiScanResultParser.decodeDraft(json)
        assertEquals(original, restored)
    }

    @Test
    fun prefillHolder_consumesSingleUseDraft() {
        val draft = ScannedMedicineDraft(
            name = "Cetirizine",
            dosage = "10 mg",
            form = MedicineForm.TABLET,
            suggestedSlots = listOf(TimeSlot.NIGHT),
            notes = "At bedtime"
        )
        AiMedicinePrefillHolder.set(draft)
        assertEquals(draft, AiMedicinePrefillHolder.consume())
        assertNull(AiMedicinePrefillHolder.consume())
    }

    @Test
    fun repositoryContextAndSystemPrompt_includeMedicinesAndLanguage() {
        val repo = AiAssistantRepository()
        val snapshot = MedMateAiContextSnapshot(
            userProfile = UserProfile(uid = "u1", fullName = "Dhyey"),
            medicines = listOf(
                Medicine(
                    id = "m1",
                    name = "Metformin",
                    dosage = "500 mg",
                    form = MedicineForm.TABLET.name,
                    reminderTimes = mapOf(TimeSlot.MORNING.name to "08:00"),
                    stockCount = 4,
                    refillAt = 5
                )
            )
        )
        val summary = repo.buildContextSummary(snapshot)
        assertTrue(summary.contains("Dhyey"))
        assertTrue(summary.contains("Metformin"))
        assertTrue(summary.contains("stock: 4"))

        val hindiPrompt = repo.buildSystemPrompt(AppLanguage.HINDI)
        assertTrue(hindiPrompt.contains("Hindi"))
        assertTrue(hindiPrompt.contains("STRICT DOMAIN"))
        assertTrue(hindiPrompt.contains("NEVER VOLUNTEER"))
    }

    @Test
    fun shouldIncludeScheduleContext_onlyTriggersForPersonalOrScheduleQueries() {
        val repo = AiAssistantRepository()
        assertFalse(repo.shouldIncludeScheduleContext("hi"))
        assertFalse(repo.shouldIncludeScheduleContext("What is Paracetamol used for?"))
        assertFalse(repo.shouldIncludeScheduleContext("What is the pharmacology of Paracetamol?"))
        assertFalse(repo.shouldIncludeScheduleContext("Tell me about cardiology"))
        assertFalse(repo.shouldIncludeScheduleContext("Who won the cricket match?"))
        assertTrue(repo.shouldIncludeScheduleContext("Which medicines are left for me today?"))
        assertTrue(repo.shouldIncludeScheduleContext("Check my low stock medicines"))
        assertTrue(repo.shouldIncludeScheduleContext("Aaj meri kaunsi dawai baaki hai?"))
        assertTrue(repo.shouldIncludeScheduleContext("आज मेरी कौनसी दवाइयां लेनी बाकी हैं?"))
        assertTrue(repo.shouldIncludeScheduleContext("मेरी कम स्टॉक वाली दवाइयां चेक करें"))
        assertTrue(repo.shouldIncludeScheduleContext("मेरी मौजूदा दवाइयां और उनका समय समझाएं"))
        assertTrue(repo.shouldIncludeScheduleContext("मेरे हाल के BP और शुगर लॉग का सारांश बताएं"))
        assertFalse(repo.shouldIncludeScheduleContext("नमस्ते"))
        assertFalse(repo.shouldIncludeScheduleContext("पैरासिटामोल किस काम आती है?"))
    }

    @Test
    fun dailyQuotaPolicy_tracksNormalLowExhaustedAndDayReset() {
        val tz = TimeZone.getTimeZone("UTC")
        val day1Millis = 1_765_843_200_000L // 2025-12-16
        val day2Millis = day1Millis + 24L * 60L * 60L * 1000L

        var record = AiDailyUsageRecord()
        val initial = AiDailyQuotaPolicy.evaluate(record, day1Millis, tz)
        assertEquals(AiQuotaLevel.NORMAL, initial.level)
        assertEquals(AiDailyQuotaPolicy.DAILY_REQUEST_LIMIT, initial.requestsRemaining)
        assertTrue(initial.canSend)

        // Consume enough requests to enter LOW threshold (<= 25% remaining)
        repeat(19) {
            record = AiDailyQuotaPolicy.recordSuccess(record, tokensConsumed = 500, nowMillis = day1Millis, timeZone = tz)
        }
        val lowStatus = AiDailyQuotaPolicy.evaluate(record, day1Millis, tz)
        assertEquals(AiQuotaLevel.LOW, lowStatus.level)
        assertTrue(lowStatus.canSend)

        // Exhaust tokens completely
        record = AiDailyQuotaPolicy.recordSuccess(record, tokensConsumed = 35_000, nowMillis = day1Millis, timeZone = tz)
        val exhaustedStatus = AiDailyQuotaPolicy.evaluate(record, day1Millis, tz)
        assertEquals(AiQuotaLevel.EXHAUSTED, exhaustedStatus.level)
        assertFalse(exhaustedStatus.canSend)

        // Next day resets cleanly to NORMAL
        val nextDayStatus = AiDailyQuotaPolicy.evaluate(record, day2Millis, tz)
        assertEquals(AiQuotaLevel.NORMAL, nextDayStatus.level)
        assertEquals(AiDailyQuotaPolicy.DAILY_REQUEST_LIMIT, nextDayStatus.requestsRemaining)
        assertTrue(nextDayStatus.canSend)
    }
}
