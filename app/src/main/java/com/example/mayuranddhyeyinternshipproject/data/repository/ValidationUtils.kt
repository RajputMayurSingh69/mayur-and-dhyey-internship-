package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Pure Kotlin utilities for input validation and dose status timing logic.
 * Independent of Android/Firebase SDK to ensure instant, deterministic unit testing.
 */
object ValidationUtils {

    const val MINIMUM_AGE_YEARS = 13
    const val MAX_MEDICINE_STOCK_DOSES = 100
    const val AGE_RESTRICTION_MESSAGE = "You must be at least 13 years old to use this app."
    const val INVALID_PHONE_MESSAGE = "Invalid number! Contact number must be strictly 10 digits."

    fun ageRestrictionMessage(): String = AppLanguageManager.tr(
        AGE_RESTRICTION_MESSAGE,
        "इस ऐप का उपयोग करने के लिए न्यूनतम आयु 13 वर्ष होनी चाहिए।"
    )

    fun invalidPhoneMessage(): String = AppLanguageManager.tr(
        INVALID_PHONE_MESSAGE,
        "अमान्य नंबर! संपर्क नंबर ठीक 10 अंकों का होना चाहिए।"
    )

    /**
     * Validates medicine stock / refill threshold: must be between 0 and 100 doses.
     */
    fun validateMedicineStock(count: Int): String? {
        return if (count !in 0..MAX_MEDICINE_STOCK_DOSES) {
            AppLanguageManager.tr(
                "Stock must be between 0 and $MAX_MEDICINE_STOCK_DOSES doses.",
                "स्टॉक 0 से $MAX_MEDICINE_STOCK_DOSES खुराक के बीच होना चाहिए।"
            )
        } else {
            null
        }
    }

    /**
     * Validates full name: required, letters and spaces only.
     */
    fun validateFullName(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return AppLanguageManager.tr("Full name is required.", "पूरा नाम आवश्यक है।")
        }
        if (!trimmed.matches(Regex("^[a-zA-Z\\s]+$"))) {
            return AppLanguageManager.tr(
                "Name must contain letters and spaces only.",
                "नाम में केवल अक्षर और स्पेस होने चाहिए।"
            )
        }
        if (trimmed.length < 2) {
            return AppLanguageManager.tr("Name is too short.", "नाम बहुत छोटा है।")
        }
        return null
    }

    /**
     * Calculates age in completed years from YYYY-MM-DD, or null if invalid/future.
     */
    fun calculateAgeYears(dob: String, today: Calendar = Calendar.getInstance()): Int? {
        val trimmed = dob.trim()
        if (trimmed.isEmpty()) return null
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = try {
            sdf.parse(trimmed)
        } catch (_: Exception) {
            return null
        } ?: return null

        val dobCal = Calendar.getInstance().apply { time = date }
        if (dobCal.after(today)) return null

        var age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
        val todayMonth = today.get(Calendar.MONTH)
        val dobMonth = dobCal.get(Calendar.MONTH)
        if (todayMonth < dobMonth ||
            (todayMonth == dobMonth && today.get(Calendar.DAY_OF_MONTH) < dobCal.get(Calendar.DAY_OF_MONTH))
        ) {
            age--
        }
        return age
    }

    /**
     * Validates date of birth: required, valid past date (YYYY-MM-DD), user must be at least 13 years old.
     */
    fun validateDateOfBirth(dob: String): String? {
        val trimmed = dob.trim()
        if (trimmed.isEmpty()) {
            return AppLanguageManager.tr("Date of birth is required.", "जन्म तिथि आवश्यक है।")
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = try {
            sdf.parse(trimmed)
        } catch (e: Exception) {
            return AppLanguageManager.tr(
                "Invalid date format. Please select a valid date.",
                "अमान्य तिथि प्रारूप। कृपया एक मान्य तिथि चुनें।"
            )
        } ?: return AppLanguageManager.tr("Invalid date.", "अमान्य तिथि।")

        val dobCal = Calendar.getInstance().apply { time = date }
        val today = Calendar.getInstance()

        if (dobCal.after(today)) {
            return AppLanguageManager.tr(
                "Date of birth cannot be in the future.",
                "जन्म तिथि भविष्य की नहीं हो सकती।"
            )
        }

        val age = calculateAgeYears(trimmed, today)
            ?: return AppLanguageManager.tr("Invalid date.", "अमान्य तिथि।")
        if (age < MINIMUM_AGE_YEARS) {
            return ageRestrictionMessage()
        }
        return null
    }

    /**
     * Validates phone: strictly 10 digits, digits only. Reject letters, symbols, < 10, or > 10 digits.
     */
    fun validatePhone(phone: String): String? {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) {
            return AppLanguageManager.tr("Phone number is required.", "फ़ोन नंबर आवश्यक है।")
        }
        if (!trimmed.matches(Regex("^[0-9]{10}$"))) {
            return invalidPhoneMessage()
        }
        return null
    }

    /**
     * Validates optional contact phone fields: allows blank, otherwise must be strictly 10 digits.
     */
    fun validateOptionalContactPhone(phone: String): String? {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.matches(Regex("^[0-9]{10}$"))) {
            return invalidPhoneMessage()
        }
        return null
    }

    /**
     * Validates email: must end with "@gmail.com" and have a valid format.
     */
    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) {
            return AppLanguageManager.tr("Email address is required.", "ईमेल पता आवश्यक है।")
        }
        if (!trimmed.matches(Regex("^[a-zA-Z0-9._%+-]+@gmail\\.com$"))) {
            return AppLanguageManager.tr(
                "Email must be a valid @gmail.com address.",
                "ईमेल एक मान्य @gmail.com पता होना चाहिए।"
            )
        }
        return null
    }

    /**
     * Validates password: exactly 8 characters, must contain both letters and numbers.
     */
    fun validatePassword(password: String): String? {
        if (password.length != 8) {
            return AppLanguageManager.tr(
                "Password must be exactly 8 characters.",
                "पासवर्ड ठीक 8 अक्षरों का होना चाहिए।"
            )
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            return AppLanguageManager.tr(
                "Password must contain both letters and numbers.",
                "पासवर्ड में अक्षर और अंक दोनों होने चाहिए।"
            )
        }
        return null
    }

    /**
     * Evaluates dose status according to scheduled time and actual intake time.
     * - Handles midnight wrap-around safely (e.g. scheduled at 23:55, taken at 00:05).
     * - ON_TIME: within ±15 minutes
     * - SLIGHTLY_LATE: 16–60 minutes late
     * - VERY_LATE: > 60 minutes late
     */
    fun evaluateDoseStatus(scheduledTime: String, takenTime: String): DoseStatus {
        val sdf = SimpleDateFormat("HH:mm", Locale.US).apply { isLenient = false }
        return try {
            val schedDate = sdf.parse(scheduledTime) ?: return DoseStatus.ON_TIME
            val takenDate = sdf.parse(takenTime) ?: return DoseStatus.ON_TIME

            var diffMinutes = (takenDate.time - schedDate.time) / (1000 * 60)

            // Normalize midnight wrap-around:
            // If taken after midnight for a late night dose (e.g. scheduled 23:55, taken 00:05 -> diff is -1430 -> +10)
            if (diffMinutes < -720) {
                diffMinutes += 1440
            } else if (diffMinutes > 720) {
                diffMinutes -= 1440
            }

            when {
                diffMinutes in -15..15 -> DoseStatus.ON_TIME
                diffMinutes in 16..60 -> DoseStatus.SLIGHTLY_LATE
                diffMinutes > 60 -> DoseStatus.VERY_LATE
                else -> DoseStatus.ON_TIME // Taken safely ahead of time
            }
        } catch (e: Exception) {
            DoseStatus.ON_TIME
        }
    }
}
