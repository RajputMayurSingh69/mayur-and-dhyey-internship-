package com.example.mayuranddhyeyinternshipproject.data.model

import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager

/**
 * Status of medicine intake.
 * - ON_TIME: Taken within ±15 minutes of scheduled time
 * - SLIGHTLY_LATE: Taken between 15 and 60 minutes after scheduled time
 * - VERY_LATE: Taken > 60 minutes after scheduled time
 * - PENDING: Not yet taken for the day
 * - MISSED: Slot passed without being taken
 */
enum class DoseStatus(val label: String, val labelHi: String) {
    ON_TIME("On Time", "समय पर"),
    SLIGHTLY_LATE("Slightly Late", "थोड़ी देर"),
    VERY_LATE("Very Late", "काफ़ी देर"),
    PENDING("Pending", "बाकी"),
    MISSED("Missed", "छूट गई");

    fun localizedLabel(): String = AppLanguageManager.tr(label, labelHi)

    companion object {
        fun fromString(value: String): DoseStatus {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
        }
    }
}
