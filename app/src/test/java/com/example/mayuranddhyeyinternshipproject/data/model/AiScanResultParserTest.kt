package com.example.mayuranddhyeyinternshipproject.data.model

import com.example.mayuranddhyeyinternshipproject.data.repository.AiAssistantRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.MedMateAiContextSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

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
    }
}
