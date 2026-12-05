package com.example.mayuranddhyeyinternshipproject.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.screens.home.DoseUiState
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure utility helpers for WhatsApp pharmacy refill ordering and sharing today's dose summary.
 */
object MedMateShareHelper {

    /**
     * Normalizes a pharmacy phone number to digits only:
     * - 10 digits -> prefixes "91" (12 digits total)
     * - 12 digits -> returned as-is
     * - Otherwise -> null (invalid / missing)
     */
    fun normalizePharmacyPhone(rawPhone: String?): String? {
        if (rawPhone.isNullOrBlank()) return null
        val digits = rawPhone.filter { it.isDigit() }
        return when (digits.length) {
            10 -> "91$digits"
            12 -> digits
            else -> null
        }
    }

    fun buildWhatsAppOrderUri(normalizedPhone: String, medicineName: String): Uri {
        val cleanName = medicineName.trim().ifBlank { "medicine" }
        val message = "Namaste, mujhe $cleanName ki refill chahiye. Dhanyavaad."
        val encoded = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        return Uri.parse("https://wa.me/$normalizedPhone?text=$encoded")
    }

    fun openWhatsAppOrder(context: Context, normalizedPhone: String, medicineName: String): Boolean {
        return try {
            val uri = buildWhatsAppOrderUri(normalizedPhone, medicineName)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun buildDailySummaryText(
        context: Context,
        slotMedicines: Map<TimeSlot, List<DoseUiState>>,
        dateStr: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    ): String {
        val orderedDoses = TimeSlot.entries.flatMap { slot ->
            slotMedicines[slot].orEmpty()
        }

        val lines = orderedDoses.map { dose ->
            val displayTime = ReminderScheduler.formatDisplayTime(context, dose.scheduledTime)
            val statusLabel = when {
                dose.status == DoseStatus.MISSED -> "Missed"
                dose.isTaken ||
                    dose.status == DoseStatus.ON_TIME ||
                    dose.status == DoseStatus.SLIGHTLY_LATE ||
                    dose.status == DoseStatus.VERY_LATE -> "Taken"
                else -> "Pending"
            }
            Triple(displayTime, dose.medicine.name, statusLabel)
        }

        val total = lines.size
        val taken = lines.count { it.third == "Taken" }
        val missed = lines.count { it.third == "Missed" }

        return buildString {
            appendLine("MedMate - Aaj ka summary ($dateStr)")
            appendLine("Total: $total | Taken: $taken | Missed: $missed")
            if (lines.isNotEmpty()) {
                appendLine()
                lines.forEach { (time, medName, status) ->
                    appendLine("$time - $medName - $status")
                }
            }
        }.trimEnd()
    }

    fun launchPlainTextShareChooser(context: Context, summaryText: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share summary")
        try {
            context.startActivity(chooser)
        } catch (_: Exception) {}
    }
}
