package com.example.mayuranddhyeyinternshipproject.data.repository

import com.example.mayuranddhyeyinternshipproject.data.model.MedMateNotification
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import java.util.Locale

/**
 * Bidirectional runtime localizer for persisted records (Firestore wellness logs,
 * encrypted local notifications, openFDA dosage forms, and cached banner strings)
 * so previously saved English or Hindi records always display in the user's active language.
 */
object LegacyDataLocalizer {

    private val wellnessTitlePairs = listOf(
        "Daily Meditation Time" to "दैनिक ध्यान का समय",
        "Bedtime Wind-Down" to "सोने से पहले आराम का समय",
        "Blood Pressure Check" to "ब्लड प्रेशर जांच",
        "Mindfulness & Breathing" to "ध्यान और श्वास अभ्यास",
        "Hydration Check-in" to "हाइड्रेशन चेक-इन",
        "Care & Symptom Note" to "देखभाल और लक्षण नोट",
        "Craving Overcome" to "लालसा पर काबू पाया",
        "Sleep Log" to "नींद लॉग",
        "Blood Glucose (Fasting)" to "ब्लड ग्लूकोज़ (खाली पेट)",
        "Blood Glucose (Post-Meal)" to "ब्लड ग्लूकोज़ (भोजन के बाद)"
    )

    private val wellnessExactPairs = listOf(
        "Completed" to "पूर्ण",
        "+1 Glass Water" to "+1 गिलास पानी",
        "Logged" to "दर्ज",
        "Stayed Clean" to "संयम बनाए रखा",
        "Calm breathing session finished" to "शांत श्वास सत्र पूरा हुआ",
        "Staying hydrated supports recovery & medication tolerance" to "हाइड्रेटेड रहने से रिकवरी और दवा सहनशीलता में मदद मिलती है",
        "Completed mindful pause instead of habit trigger" to "आदत के ट्रिगर के बजाय शांत विराम पूरा किया",
        "Sleep pattern recorded" to "नींद का पैटर्न दर्ज किया गया",
        "Hypertensive Crisis — Seek medical care" to "हाइपरटेंसिव क्राइसिस — तुरंत चिकित्सकीय सलाह लें",
        "High BP (Stage 2)" to "उच्च बीपी (स्टेज 2)",
        "High BP (Stage 1)" to "उच्च बीपी (स्टेज 1)",
        "Elevated BP" to "बढ़ा हुआ बीपी",
        "Low BP (Hypotension)" to "कम बीपी (हाइपोटेंशन)",
        "Normal BP" to "सामान्य बीपी"
    )

    private val mealTimingPairs = listOf(
        "Fasting" to "खाली पेट",
        "Post-Meal" to "भोजन के बाद"
    )

    private val glucoseSuffixPairs = listOf(
        "Low (Hypoglycemia alert)" to "कम (हाइपोग्लाइसीमिया अलर्ट)",
        "High range" to "उच्च स्तर",
        "Borderline" to "सीमा रेखा (बॉर्डरलाइन)",
        "Tracked" to "दर्ज किया गया"
    )

    private val sleepQualityPairs = listOf(
        "Rested" to "ताज़गी भरी",
        "Light" to "हल्की",
        "Interrupted" to "टूटती हुई"
    )

    private val scheduledRoutineEnRegex = Regex("^Scheduled routine completed at (.+)$")
    private val scheduledRoutineHiRegex = Regex("^(.+) की निर्धारित दिनचर्या पूरी हुई$")
    private val minutesEnRegex = Regex("^(\\d+) min completed$")
    private val minutesHiRegex = Regex("^(\\d+) मिनट पूरे$")
    private val sleepHrsEnRegex = Regex("^(.+) hrs \\((.+)\\)$")
    private val sleepHrsHiRegex = Regex("^(.+) घंटे \\((.+)\\)$")

    private val notifTimeForEnRegex = Regex("^Time for (.+)$")
    private val notifTimeForHiRegex = Regex("^(.+) लेने का समय$")
    private val notifStockEnRegex = Regex("^Update Stock for (.+)$")
    private val notifStockHiRegex = Regex("^(.+) का स्टॉक अपडेट करें$")
    private val notifTakeMsgEnRegex = Regex("^Please take your (.+) \\((.+)\\) scheduled for (.+) at (.+)\\.$")
    private val notifTakeMsgHiRegex = Regex("^कृपया (.+) \\((.+)\\) के लिए निर्धारित (.+) \\((.+)\\) लें।$")
    private val notifStockMsgEnRegex = Regex("^Please update the stock details for (.+)\\. Stock is 0, so the reminder alarm is paused until you refill it\\.$")
    private val notifStockMsgHiRegex = Regex("^कृपया (.+) का स्टॉक विवरण अपडेट करें। स्टॉक 0 है, इसलिए रिफिल होने तक रिमाइंडर अलार्म रुका रहेगा।$")

    private val dosageFormMap = mapOf(
        "TABLET" to ("Tablet" to "टैबलेट"),
        "CAPSULE" to ("Capsule" to "कैप्सूल"),
        "SYRUP" to ("Syrup" to "सिरप"),
        "SOLUTION" to ("Solution" to "घोल"),
        "SUSPENSION" to ("Suspension" to "सस्पेंशन"),
        "LIQUID" to ("Liquid" to "तरल"),
        "ORAL" to ("Oral" to "मौखिक"),
        "INJECTION" to ("Injection" to "इंजेक्शन"),
        "CREAM" to ("Cream" to "क्रीम"),
        "GEL" to ("Gel" to "जेल"),
        "OINTMENT" to ("Ointment" to "मलहम"),
        "DROPS" to ("Drops" to "ड्रॉप्स"),
        "SPRAY" to ("Spray" to "स्प्रे"),
        "AEROSOL" to ("Inhaler / Aerosol" to "इनहेलर / स्प्रे"),
        "INHALER" to ("Inhaler" to "इनहेलर"),
        "POWDER" to ("Powder" to "पाउडर"),
        "LOZENGE" to ("Lozenge" to "चूसने की गोली"),
        "CAPLET" to ("Caplet" to "कैपलेट"),
        "PATCH" to ("Patch" to "पैच"),
        "SUPPOSITORY" to ("Suppository" to "सपोज़िटरी"),
        "DRUG LABEL" to ("Drug label" to "दवा लेबल")
    )

    private fun mapPair(text: String, pairs: List<Pair<String, String>>, isHindi: Boolean): String? {
        for ((en, hi) in pairs) {
            if (text == en || text == hi) {
                return if (isHindi) hi else en
            }
        }
        return null
    }

    private fun translateSlotName(rawSlot: String, isHindi: Boolean): String {
        val matched = TimeSlot.entries.firstOrNull {
            it.name.equals(rawSlot.trim(), ignoreCase = true) ||
                it.title.equals(rawSlot.trim(), ignoreCase = true) ||
                it.titleHi == rawSlot.trim()
        }
        return if (matched != null) {
            if (isHindi) matched.titleHi else matched.title
        } else {
            rawSlot
        }
    }

    fun localizeWellnessLog(log: WellnessLog, isHindi: Boolean): WellnessLog {
        val localizedTitle = mapPair(log.title.trim(), wellnessTitlePairs, isHindi) ?: log.title

        val rawVal = log.value.trim()
        val localizedValue = mapPair(rawVal, wellnessExactPairs, isHindi)
            ?: minutesEnRegex.matchEntire(rawVal)?.let {
                val n = it.groupValues[1]
                if (isHindi) "$n मिनट पूरे" else "$n min completed"
            }
            ?: minutesHiRegex.matchEntire(rawVal)?.let {
                val n = it.groupValues[1]
                if (isHindi) "$n मिनट पूरे" else "$n min completed"
            }
            ?: sleepHrsEnRegex.matchEntire(rawVal)?.let {
                val h = it.groupValues[1]
                val q = mapPair(it.groupValues[2], sleepQualityPairs, isHindi) ?: it.groupValues[2]
                if (isHindi) "$h घंटे ($q)" else "$h hrs ($q)"
            }
            ?: sleepHrsHiRegex.matchEntire(rawVal)?.let {
                val h = it.groupValues[1]
                val q = mapPair(it.groupValues[2], sleepQualityPairs, isHindi) ?: it.groupValues[2]
                if (isHindi) "$h घंटे ($q)" else "$h hrs ($q)"
            }
            ?: rawVal

        val rawNote = log.notes.trim()
        val localizedNotes = mapPair(rawNote, wellnessExactPairs, isHindi)
            ?: scheduledRoutineEnRegex.matchEntire(rawNote)?.let {
                val time = it.groupValues[1]
                if (isHindi) "$time की निर्धारित दिनचर्या पूरी हुई" else "Scheduled routine completed at $time"
            }
            ?: scheduledRoutineHiRegex.matchEntire(rawNote)?.let {
                val time = it.groupValues[1]
                if (isHindi) "$time की निर्धारित दिनचर्या पूरी हुई" else "Scheduled routine completed at $time"
            }
            ?: localizeSugarNote(rawNote, isHindi)
            ?: rawNote

        return log.copy(
            title = localizedTitle,
            value = localizedValue,
            notes = localizedNotes
        )
    }

    private fun localizeSugarNote(note: String, isHindi: Boolean): String? {
        val parts = note.split(" — ")
        if (parts.size != 2) return null
        val timing = mapPair(parts[0].trim(), mealTimingPairs, isHindi) ?: return null
        val status = mapPair(parts[1].trim(), glucoseSuffixPairs, isHindi) ?: parts[1].trim()
        return "$timing — $status"
    }

    fun localizeNotification(notification: MedMateNotification, isHindi: Boolean): MedMateNotification {
        val title = notification.title.trim()
        val localizedTitle = notifTimeForEnRegex.matchEntire(title)?.let {
            val med = it.groupValues[1]
            if (isHindi) "$med लेने का समय" else "Time for $med"
        } ?: notifTimeForHiRegex.matchEntire(title)?.let {
            val med = it.groupValues[1]
            if (isHindi) "$med लेने का समय" else "Time for $med"
        } ?: notifStockEnRegex.matchEntire(title)?.let {
            val med = it.groupValues[1]
            if (isHindi) "$med का स्टॉक अपडेट करें" else "Update Stock for $med"
        } ?: notifStockHiRegex.matchEntire(title)?.let {
            val med = it.groupValues[1]
            if (isHindi) "$med का स्टॉक अपडेट करें" else "Update Stock for $med"
        } ?: title

        val msg = notification.message.trim()
        val localizedMessage = notifTakeMsgEnRegex.matchEntire(msg)?.let {
            val med = it.groupValues[1]
            val dose = it.groupValues[2]
            val slot = translateSlotName(it.groupValues[3], isHindi)
            val time = it.groupValues[4]
            if (isHindi) {
                "कृपया $slot ($time) के लिए निर्धारित $med ($dose) लें।"
            } else {
                "Please take your $med ($dose) scheduled for $slot at $time."
            }
        } ?: notifTakeMsgHiRegex.matchEntire(msg)?.let {
            val slot = translateSlotName(it.groupValues[1], isHindi)
            val time = it.groupValues[2]
            val med = it.groupValues[3]
            val dose = it.groupValues[4]
            if (isHindi) {
                "कृपया $slot ($time) के लिए निर्धारित $med ($dose) लें।"
            } else {
                "Please take your $med ($dose) scheduled for $slot at $time."
            }
        } ?: notifStockMsgEnRegex.matchEntire(msg)?.let {
            val med = it.groupValues[1]
            if (isHindi) {
                "कृपया $med का स्टॉक विवरण अपडेट करें। स्टॉक 0 है, इसलिए रिफिल होने तक रिमाइंडर अलार्म रुका रहेगा।"
            } else {
                "Please update the stock details for $med. Stock is 0, so the reminder alarm is paused until you refill it."
            }
        } ?: notifStockMsgHiRegex.matchEntire(msg)?.let {
            val med = it.groupValues[1]
            if (isHindi) {
                "कृपया $med का स्टॉक विवरण अपडेट करें। स्टॉक 0 है, इसलिए रिफिल होने तक रिमाइंडर अलार्म रुका रहेगा।"
            } else {
                "Please update the stock details for $med. Stock is 0, so the reminder alarm is paused until you refill it."
            }
        } ?: msg

        val localizedDosage = when (notification.dosage.trim()) {
            "Stock: 0", "स्टॉक: 0" -> if (isHindi) "स्टॉक: 0" else "Stock: 0"
            else -> notification.dosage
        }
        val localizedSlot = when (notification.slotName.trim()) {
            "Stock Update", "स्टॉक अपडेट" -> if (isHindi) "स्टॉक अपडेट" else "Stock Update"
            else -> translateSlotName(notification.slotName, isHindi)
        }

        return notification.copy(
            title = localizedTitle,
            message = localizedMessage,
            dosage = localizedDosage,
            slotName = localizedSlot
        )
    }

    fun localizeDosageForm(rawForm: String, isHindi: Boolean): String {
        val clean = rawForm.trim()
        if (clean.isEmpty()) return clean
        val upper = clean.uppercase(Locale.ROOT)

        dosageFormMap[upper]?.let { (en, hi) ->
            return if (isHindi) hi else en
        }

        // Reverse check if already Hindi
        for ((_, pair) in dosageFormMap) {
            if (clean == pair.first || clean == pair.second) {
                return if (isHindi) pair.second else pair.first
            }
        }

        if (!isHindi) return clean
        // Map compound openFDA values like "TABLET, FILM COATED" cleanly
        return when {
            upper.contains("TABLET") -> "टैबलेट"
            upper.contains("CAPSULE") -> "कैप्सूल"
            upper.contains("SYRUP") -> "सिरप"
            upper.contains("SUSPENSION") -> "सस्पेंशन"
            upper.contains("SOLUTION") -> "घोल"
            upper.contains("INJECTION") -> "इंजेक्शन"
            upper.contains("INHAL") || upper.contains("AEROSOL") -> "इनहेलर"
            upper.contains("CREAM") -> "क्रीम"
            upper.contains("GEL") -> "जेल"
            upper.contains("OINTMENT") -> "मलहम"
            upper.contains("DROP") -> "ड्रॉप्स"
            upper.contains("SPRAY") -> "स्प्रे"
            upper.contains("POWDER") -> "पाउडर"
            upper.contains("ORAL") -> "मौखिक"
            else -> clean
        }
    }
}
