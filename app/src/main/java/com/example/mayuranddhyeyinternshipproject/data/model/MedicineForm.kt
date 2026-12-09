package com.example.mayuranddhyeyinternshipproject.data.model

import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager

/**
 * Common medicine physical formulations.
 */
enum class MedicineForm(val displayName: String, val displayNameHi: String) {
    TABLET("Tablet", "गोली"),
    CAPSULE("Capsule", "कैप्सूल"),
    SYRUP("Syrup", "सिरप"),
    INJECTION("Injection", "इंजेक्शन"),
    DROPS("Drops", "ड्रॉप्स"),
    INHALER("Inhaler", "इनहेलर"),
    OINTMENT("Ointment", "मलहम"),
    OTHER("Other", "अन्य");

    fun localizedDisplayName(): String = AppLanguageManager.tr(displayName, displayNameHi)

    companion object {
        fun fromString(value: String): MedicineForm {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) } ?: TABLET
        }
    }
}
