package com.example.mayuranddhyeyinternshipproject.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.example.mayuranddhyeyinternshipproject.data.local.AiChatMessageEntity
import com.example.mayuranddhyeyinternshipproject.data.model.AiScanResultParser
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.ParsedAiReply
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.Locale

data class MedMateAiContextSnapshot(
    val userProfile: UserProfile? = null,
    val medicines: List<Medicine> = emptyList(),
    val todayRecords: List<DoseRecord> = emptyList(),
    val wellnessLogs: List<WellnessLog> = emptyList()
)

/**
 * Handles MedMate AI Health Assistant chat & Prescription/Medicine Strip scanning
 * using Firebase AI Logic (Gemini Developer API on Spark free tier).
 */
class AiAssistantRepository {

    companion object {
        private const val TAG = "MedMateAI"
        private val SUPPORTED_MODEL_CANDIDATES = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.8-flash",
            "gemini-4-hydrogen"
        )
        private const val MAX_SCAN_DIMENSION_PX = 1280
        private const val TEXT_TIMEOUT_MS = 20_000L
        private const val SCAN_TIMEOUT_MS = 30_000L
    }

    private fun createModel(modelName: String, language: AppLanguage) =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(buildSystemPrompt(language))
            }
        )

    fun buildSystemPrompt(language: AppLanguage): String {
        val langRule = if (language == AppLanguage.HINDI) {
            "Respond in clear, simple Hindi (Devanagari script or easy everyday Hindi terms for medical words)."
        } else {
            "Respond in clear, concise, patient-friendly English."
        }
        return """
            You are MedMate AI, a supportive, safe medication & wellness assistant inside the MedMate Android app.
            $langRule

            Core Rules:
            1. Help the user understand their current medicine schedule, today's pending/taken doses, low-stock alerts, wellness readings (BP, blood sugar, sleep), and general medicine info.
            2. NEVER diagnose diseases, prescribe new medicines, or instruct the user to increase/stop a doctor-prescribed dose.
            3. Always advise consulting a qualified doctor or pharmacist for dosage changes, drug interactions, side effects, or urgent symptoms.
            4. Keep responses concise, structured with short bullet points, and easy for patients and seniors to read.
            5. Only state medicine names, doses, and stock numbers that are actually present in the provided user context or clearly readable in the attached photo. If unclear, say so honestly.
        """.trimIndent()
    }

    fun buildContextSummary(snapshot: MedMateAiContextSnapshot): String {
        val userName = snapshot.userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "User"
        val sb = StringBuilder()
        sb.appendLine("User: $userName")

        if (snapshot.medicines.isEmpty()) {
            sb.appendLine("Medicines: None added yet.")
        } else {
            sb.appendLine("Medicines (${snapshot.medicines.size}):")
            val takenKeys = snapshot.todayRecords.map { "${it.medicineId}_${it.slot}" }.toSet()
            snapshot.medicines.take(20).forEach { med ->
                val slotsStr = TimeSlot.entries
                    .filter { med.hasSlot(it) }
                    .joinToString(", ") { slot ->
                        val t = med.getTimeForSlot(slot).orEmpty()
                        val takenMark = if (takenKeys.contains("${med.id}_${slot.name}")) "Taken today" else "Pending today"
                        "${slot.title} $t ($takenMark)"
                    }
                sb.appendLine(
                    "- ${med.name} | dosage: ${med.dosage} | form: ${med.form} | stock: ${med.stockCount} (refill alert <= ${med.refillAt}) | schedule: [$slotsStr]" +
                        if (med.notes.isNotBlank()) " | notes: ${med.notes}" else ""
                )
            }
        }

        if (snapshot.wellnessLogs.isNotEmpty()) {
            sb.appendLine("Recent Wellness Logs:")
            snapshot.wellnessLogs.take(5).forEach { log ->
                sb.appendLine("- ${log.category} (${log.date}): ${log.value}" + if (log.notes.isNotBlank()) " (${log.notes})" else "")
            }
        }
        return sb.toString().trim()
    }

    suspend fun sendTextMessage(
        userPrompt: String,
        snapshot: MedMateAiContextSnapshot,
        recentHistory: List<AiChatMessageEntity>,
        language: AppLanguage
    ): Result<ParsedAiReply> = withContext(Dispatchers.IO) {
        val chatHistory: List<Content> = recentHistory
            .filter { it.text.isNotBlank() && !it.isError }
            .takeLast(10)
            .map { msg ->
                val role = if (msg.role == AiChatMessageEntity.ROLE_USER) "user" else "model"
                content(role = role) { text(msg.text) }
            }

        val contextBlock = buildContextSummary(snapshot)
        val augmentedPrompt = """
            [Current MedMate App Data]
            $contextBlock

            [User Question]
            $userPrompt
        """.trimIndent()

        executeWithModelFallback(language = language, timeoutMs = TEXT_TIMEOUT_MS) { modelName ->
            val model = createModel(modelName, language)
            val chat = model.startChat(history = chatHistory)
            val response = chat.sendMessage(augmentedPrompt)
            response.text?.trim().orEmpty()
        }
    }

    suspend fun scanMedicineOrPrescription(
        bitmap: Bitmap,
        userPrompt: String,
        snapshot: MedMateAiContextSnapshot,
        language: AppLanguage
    ): Result<ParsedAiReply> = withContext(Dispatchers.IO) {
        val scaledBitmap = scaleBitmapDown(bitmap, MAX_SCAN_DIMENSION_PX)
        val contextBlock = buildContextSummary(snapshot)
        val langInstruction = if (language == AppLanguage.HINDI) {
            "Explain in simple Hindi."
        } else {
            "Explain in simple English."
        }

        val scanInstruction = """
            Analyze this medicine strip, bottle, or doctor prescription image carefully.
            $langInstruction
            1. Identify the medicine name, strength/dosage, form (Tablet/Capsule/Syrup/etc.), and any visible usage/timing instructions.
            2. If any text is blurry or unreadable, clearly mention what cannot be read instead of guessing.
            3. Include a brief reminder to confirm with a doctor or pharmacist before adding or taking the medicine.
            4. If a medicine name is clearly visible, append EXACTLY ONE fenced JSON block at the very end using this exact format (in English enum values for form and slots):
            ```medmate_json
            {"name":"Paracetamol","dosage":"500 mg","form":"TABLET","slots":["MORNING","NIGHT"],"notes":"Take after food"}
            ```
            Allowed form values: TABLET, CAPSULE, SYRUP, INJECTION, DROPS, INHALER, OINTMENT, OTHER.
            Allowed slots values: MORNING, AFTERNOON, EVENING, NIGHT.

            [Current MedMate App Data]
            $contextBlock

            [User Note]
            ${userPrompt.ifBlank { "Please scan and explain this medicine or prescription." }}
        """.trimIndent()

        val promptContent = content {
            image(scaledBitmap)
            text(scanInstruction)
        }

        executeWithModelFallback(language = language, timeoutMs = SCAN_TIMEOUT_MS) { modelName ->
            val model = createModel(modelName, language)
            val response = model.generateContent(promptContent)
            response.text?.trim().orEmpty()
        }
    }

    private suspend fun executeWithModelFallback(
        language: AppLanguage,
        timeoutMs: Long,
        block: suspend (String) -> String
    ): Result<ParsedAiReply> {
        var lastError: Exception? = null
        for ((index, modelName) in SUPPORTED_MODEL_CANDIDATES.withIndex()) {
            try {
                val rawText = withTimeout(timeoutMs) {
                    block(modelName)
                }
                if (rawText.isBlank()) {
                    return Result.failure(
                        IllegalStateException(
                            AppLanguageManager.tr(
                                "No response received from AI. Please try again.",
                                "AI से कोई उत्तर प्राप्त नहीं हुआ। कृपया पुनः प्रयास करें।"
                            )
                        )
                    )
                }
                return Result.success(AiScanResultParser.parse(rawText))
            } catch (t: TimeoutCancellationException) {
                lastError = IllegalStateException("Request timed out after ${timeoutMs / 1000}s for $modelName", t)
                Log.w(TAG, "Gemini call timed out for $modelName after ${timeoutMs}ms")
                if (index >= SUPPORTED_MODEL_CANDIDATES.lastIndex) {
                    break
                }
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Gemini call failed for $modelName: ${e::class.java.simpleName}: ${e.message}", e)
                val shouldRetryNext = isModelNotFoundError(e) || isTimeoutException(e)
                val hasNext = index < SUPPORTED_MODEL_CANDIDATES.lastIndex
                if (!shouldRetryNext || !hasNext) {
                    break
                }
            }
        }
        val finalErr = lastError ?: IllegalStateException("Unknown AI error")
        return Result.failure(IllegalStateException(mapFriendlyError(finalErr, language), finalErr))
    }

    private fun isTimeoutException(e: Exception): Boolean {
        val raw = (e.localizedMessage ?: e.message ?: "").lowercase(Locale.ROOT)
        return raw.contains("timed out") || raw.contains("timeout") || e.cause is TimeoutCancellationException
    }

    private fun isModelNotFoundError(e: Exception): Boolean {
        val raw = (e.localizedMessage ?: e.message ?: "").lowercase(Locale.ROOT)
        return raw.contains("404") ||
            raw.contains("not found") ||
            raw.contains("not_found") ||
            raw.contains("unsupported model") ||
            raw.contains("deprecated")
    }

    private fun scaleBitmapDown(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) return source
        val ratio = maxDimension.toFloat() / maxOf(width, height).toFloat()
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    private fun mapFriendlyError(e: Exception, language: AppLanguage): String {
        val detail = (e.localizedMessage ?: e.message ?: "").trim()
        val raw = detail.lowercase(Locale.ROOT)
        val isHindi = language == AppLanguage.HINDI
        val base = when {
            raw.contains("unable to resolve host") || raw.contains("network") || raw.contains("timeout") || raw.contains("connect") -> {
                if (isHindi) "इंटरनेट कनेक्शन नहीं है। कृपया नेटवर्क जांचें और पुनः प्रयास करें।"
                else "No internet connection. Please check your network and try again."
            }
            raw.contains("quota") || raw.contains("resource_exhausted") || raw.contains("429") -> {
                if (isHindi) "अभी बहुत अधिक अनुरोध हो गए हैं। कृपया कुछ देर बाद पुनः प्रयास करें।"
                else "AI rate limit reached right now. Please wait a moment and try again."
            }
            raw.contains("permission") || raw.contains("app check") || raw.contains("403") || raw.contains("api key") || raw.contains("api_key") -> {
                if (isHindi) "AI सेवा सत्यापन त्रुटि। कृपया Firebase AI Logic और App Check सेटिंग्स जांचें।"
                else "AI authorization check failed. Please verify Firebase AI Logic and App Check configuration."
            }
            else -> {
                if (isHindi) "AI उत्तर लाने में समस्या आई। कृपया पुनः प्रयास करें।"
                else "Could not get an AI response right now. Please try again."
            }
        }
        return if (BuildConfig.DEBUG && detail.isNotBlank()) {
            "$base\n\n[Debug: ${detail.take(220)}]"
        } else {
            base
        }
    }
}
