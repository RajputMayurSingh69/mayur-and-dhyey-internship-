package com.example.mayuranddhyeyinternshipproject.data.model

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.util.Locale

@JsonClass(generateAdapter = true)
data class ScannedMedicinePayload(
    val name: String = "",
    val dosage: String = "",
    val form: String = MedicineForm.TABLET.name,
    val slots: List<String> = emptyList(),
    val notes: String = ""
)

data class ScannedMedicineDraft(
    val name: String,
    val dosage: String,
    val form: MedicineForm,
    val suggestedSlots: List<TimeSlot>,
    val notes: String
) {
    fun toPayload(): ScannedMedicinePayload {
        return ScannedMedicinePayload(
            name = name,
            dosage = dosage,
            form = form.name,
            slots = suggestedSlots.map { it.name },
            notes = notes
        )
    }
}

/**
 * Holds a single-use scanned medicine draft when navigating from AI Assistant to MedicineDetailsScreen.
 */
object AiMedicinePrefillHolder {
    @Volatile
    private var pendingDraft: ScannedMedicineDraft? = null

    fun set(draft: ScannedMedicineDraft) {
        pendingDraft = draft
    }

    fun consume(): ScannedMedicineDraft? {
        val current = pendingDraft
        pendingDraft = null
        return current
    }
}

data class ParsedAiReply(
    val displayText: String,
    val scannedDraft: ScannedMedicineDraft?,
    val tokensUsed: Int = 0
)

/**
 * Pure Kotlin parser/serializer for extracting structured medicine fields from Gemini scan replies.
 */
object AiScanResultParser {

    private val moshi: Moshi = Moshi.Builder().build()
    private val payloadAdapter = moshi.adapter(ScannedMedicinePayload::class.java)

    private val fencedJsonRegex = Regex(
        pattern = "```(?:medmate_json|json)?\\s*\\n?(\\{[\\s\\S]*?\\})\\s*```",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    fun parse(rawResponse: String): ParsedAiReply {
        val trimmed = rawResponse.trim()
        if (trimmed.isEmpty()) {
            return ParsedAiReply(displayText = "", scannedDraft = null)
        }

        val match = fencedJsonRegex.find(trimmed)
        if (match == null) {
            return ParsedAiReply(displayText = trimmed, scannedDraft = null)
        }

        val jsonBlock = match.groupValues[1].trim()
        val draft = decodeDraft(jsonBlock)
        val cleanedText = trimmed
            .replace(match.value, "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()

        return ParsedAiReply(
            displayText = cleanedText,
            scannedDraft = draft
        )
    }

    fun encodeDraft(draft: ScannedMedicineDraft?): String? {
        if (draft == null) return null
        return try {
            payloadAdapter.toJson(draft.toPayload())
        } catch (_: Exception) {
            null
        }
    }

    fun decodeDraft(json: String?): ScannedMedicineDraft? {
        if (json.isNullOrBlank()) return null
        return try {
            val payload = payloadAdapter.fromJson(json) ?: return null
            val cleanName = payload.name.trim()
            if (cleanName.isBlank()) return null

            val mappedSlots = payload.slots
                .mapNotNull { rawSlot ->
                    val normalized = rawSlot.trim().uppercase(Locale.ROOT)
                    TimeSlot.entries.firstOrNull {
                        it.name == normalized || it.title.equals(normalized, ignoreCase = true)
                    }
                }
                .distinct()
                .ifEmpty { listOf(TimeSlot.MORNING) }

            ScannedMedicineDraft(
                name = cleanName,
                dosage = payload.dosage.trim().ifBlank { "1 dose" },
                form = MedicineForm.fromString(payload.form.trim()),
                suggestedSlots = mappedSlots,
                notes = payload.notes.trim()
            )
        } catch (_: Exception) {
            null
        }
    }
}
