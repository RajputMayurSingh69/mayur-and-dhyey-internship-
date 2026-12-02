package com.example.mayuranddhyeyinternshipproject.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Structured keys for the 10-question post-login Health & Schedule Q&A.
 */
object HealthQuestionKeys {
    const val MORNING_TIME = "morning_time"
    const val AFTERNOON_TIME = "afternoon_time"
    const val EVENING_TIME = "evening_time"
    const val NIGHT_TIME = "night_time"
    const val BLOOD_PRESSURE = "blood_pressure"
    const val DIABETES = "diabetes"
    const val MEDITATION = "meditation"
    const val CANCER = "cancer"
    const val ADDICTION = "addiction"
    const val SLEEP = "sleep"
}

data class HealthQuestionOption(
    val id: String,
    val label: String,
    val subtitle: String = "",
    val timeValue24: String? = null, // Used for schedule/time picker options
    val requiresCustomTime: Boolean = false
)

enum class QuestionKind {
    TIME_SCHEDULE,
    SINGLE_CHOICE
}

data class HealthQuestionItem(
    val number: Int,
    val key: String,
    val title: String,
    val description: String,
    val kind: QuestionKind,
    val slot: TimeSlot? = null,
    val options: List<HealthQuestionOption>
)

@Keep
@IgnoreExtraProperties
data class WellnessLog(
    val id: String = "",
    val userId: String = "",
    val category: String = "", // BP, SUGAR, MEDITATION, RECOVERY, SLEEP
    val title: String = "",
    val value: String = "",
    val notes: String = "",
    val date: String = "", // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Clinically grounded 10-question catalog based on AHA BP categories, CDC diabetes types,
 * oncology supportive care, WHO/NIDA/AUDIT-C substance screening, and sleep disorder guidelines.
 */
object HealthQuestionnaireCatalog {

    val questions: List<HealthQuestionItem> = listOf(
        // 1. Morning Time
        HealthQuestionItem(
            number = 1,
            key = HealthQuestionKeys.MORNING_TIME,
            title = "What is your Morning Medicine Time?",
            description = "Choose when you usually wake up or take morning doses.",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.MORNING,
            options = listOf(
                HealthQuestionOption("early", "Early Morning (6:00 AM)", "Ideal for empty-stomach thyroid or acidity meds", timeValue24 = "06:00"),
                HealthQuestionOption("standard", "Standard Morning (8:00 AM)", "Recommended after breakfast for daily vitamins & BP meds", timeValue24 = "08:00"),
                HealthQuestionOption("late", "Late Morning (9:30 AM)", "Best if you start your day later", timeValue24 = "09:30"),
                HealthQuestionOption("custom", "Pick Custom Morning Time", "Select exact hour & minute on your clock", requiresCustomTime = true)
            )
        ),
        // 2. Afternoon Time
        HealthQuestionItem(
            number = 2,
            key = HealthQuestionKeys.AFTERNOON_TIME,
            title = "What is your Afternoon Medicine Time?",
            description = "Set your midday or lunch-time reminder schedule.",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.AFTERNOON,
            options = listOf(
                HealthQuestionOption("early", "Noon / Early Lunch (12:00 PM)", "Before or with an early lunch", timeValue24 = "12:00"),
                HealthQuestionOption("standard", "Standard Afternoon (1:00 PM)", "Right around typical lunch hours", timeValue24 = "13:00"),
                HealthQuestionOption("mid", "Mid-Afternoon (2:30 PM)", "After lunch / post-meal dose timing", timeValue24 = "14:30"),
                HealthQuestionOption("custom", "Pick Custom Afternoon Time", "Select exact hour & minute on your clock", requiresCustomTime = true)
            )
        ),
        // 3. Evening Time
        HealthQuestionItem(
            number = 3,
            key = HealthQuestionKeys.EVENING_TIME,
            title = "What is your Evening Medicine Time?",
            description = "Choose when you prefer evening doses or snacks.",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.EVENING,
            options = listOf(
                HealthQuestionOption("early", "Early Evening (5:00 PM)", "Great for pre-dinner or tea-time medications", timeValue24 = "17:00"),
                HealthQuestionOption("standard", "Standard Evening (6:00 PM)", "Balanced evening medication window", timeValue24 = "18:00"),
                HealthQuestionOption("late", "Pre-Dinner (7:30 PM)", "Ideal before evening meal", timeValue24 = "19:30"),
                HealthQuestionOption("custom", "Pick Custom Evening Time", "Select exact hour & minute on your clock", requiresCustomTime = true)
            )
        ),
        // 4. Night Time
        HealthQuestionItem(
            number = 4,
            key = HealthQuestionKeys.NIGHT_TIME,
            title = "What is your Night / Bedtime Medicine Time?",
            description = "Set when you take dinner or bedtime medicines.",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.NIGHT,
            options = listOf(
                HealthQuestionOption("early", "Early Bedtime (9:00 PM)", "Recommended after dinner & before rest", timeValue24 = "21:00"),
                HealthQuestionOption("standard", "Standard Night (10:00 PM)", "Consistent pre-sleep schedule", timeValue24 = "22:00"),
                HealthQuestionOption("late", "Late Night (11:00 PM)", "For late sleepers & night routines", timeValue24 = "23:00"),
                HealthQuestionOption("custom", "Pick Custom Night Time", "Select exact hour & minute on your clock", requiresCustomTime = true)
            )
        ),
        // 5. Blood Pressure (AHA/ACC Categories)
        HealthQuestionItem(
            number = 5,
            key = HealthQuestionKeys.BLOOD_PRESSURE,
            title = "Do you have any Blood Pressure (BP) concerns?",
            description = "Based on AHA/ACC guidelines — helps personalize BP tracking & check-in alerts.",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("bp_normal", "Normal / No BP Problem (< 120/80 mmHg)", "No blood pressure diagnosis or symptoms"),
                HealthQuestionOption("bp_elevated", "Elevated / Borderline BP (120–129 / < 80 mmHg)", "Slightly above normal; needs lifestyle & routine checks"),
                HealthQuestionOption("bp_high", "High BP / Hypertension (130/80 mmHg or higher)", "Stage 1 or Stage 2 hypertension or taking BP meds"),
                HealthQuestionOption("bp_low", "Low BP / Hypotension (< 90/60 mmHg)", "Frequent dizziness, fatigue, or low readings"),
                HealthQuestionOption("bp_unsure", "Not Sure / Monitoring Periodically", "Keep regular check-in prompts active")
            )
        ),
        // 6. Diabetes (CDC Categories)
        HealthQuestionItem(
            number = 6,
            key = HealthQuestionKeys.DIABETES,
            title = "Do you have any Diabetes or Blood Sugar condition?",
            description = "Based on CDC classifications — tailors glucose logging & meal-time tips.",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("diab_none", "No Diabetes", "Blood sugar levels are within normal range"),
                HealthQuestionOption("diab_pre", "Prediabetes (Borderline High Sugar)", "Elevated sugar levels; focus on diet & exercise"),
                HealthQuestionOption("diab_type1", "Type 1 Diabetes", "Autoimmune / insulin-dependent daily management"),
                HealthQuestionOption("diab_type2", "Type 2 Diabetes", "Managed with oral meds, insulin, or lifestyle"),
                HealthQuestionOption("diab_gestational", "Gestational Diabetes", "Pregnancy-related blood sugar monitoring")
            )
        ),
        // 7. Meditation Time Reminder
        HealthQuestionItem(
            number = 7,
            key = HealthQuestionKeys.MEDITATION,
            title = "When would you like your daily Meditation Reminder?",
            description = "Daily mindfulness reduces stress and improves sleep & BP control.",
            kind = QuestionKind.TIME_SCHEDULE,
            options = listOf(
                HealthQuestionOption("med_morning", "Morning Calm (7:00 AM)", "Start your day centered with 10-min breathwork", timeValue24 = "07:00"),
                HealthQuestionOption("med_afternoon", "Afternoon Reset (4:00 PM)", "Beat afternoon stress & fatigue", timeValue24 = "16:00"),
                HealthQuestionOption("med_night", "Bedtime Mindfulness (9:30 PM)", "Relax your nervous system before sleep", timeValue24 = "21:30"),
                HealthQuestionOption("custom", "Pick Custom Meditation Time", "Choose your preferred daily mindfulness time", requiresCustomTime = true),
                HealthQuestionOption("med_none", "No Meditation Reminder Needed", "Skip daily meditation alerts for now", timeValue24 = "")
            )
        ),
        // 8. Cancer Care & Oncology Support
        HealthQuestionItem(
            number = 8,
            key = HealthQuestionKeys.CANCER,
            title = "Are you managing any Cancer-related care or history?",
            description = "Helps tailor supportive care reminders, hydration alerts & gentle symptom tracking.",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("cancer_none", "No History of Cancer", "No oncology treatment or follow-up needed"),
                HealthQuestionOption("cancer_active", "Currently Under Treatment (Chemo / Radiation / Immunotherapy)", "Focus on timely meds, hydration & nausea/fatigue tracking"),
                HealthQuestionOption("cancer_recovery", "Post-Treatment Recovery / Oral Maintenance Meds", "Support steady daily oral therapy & nutrition"),
                HealthQuestionOption("cancer_remission", "In Remission / Routine Follow-Ups", "Track periodic checkups & wellness habits"),
                HealthQuestionOption("cancer_private", "Prefer Not to Say", "Keep profile private")
            )
        ),
        // 9. Addiction / Substance Habit Support (WHO ASSIST / NIDA / AUDIT-C)
        HealthQuestionItem(
            number = 9,
            key = HealthQuestionKeys.ADDICTION,
            title = "Do you face any Smoking, Alcohol, or Substance habit challenges?",
            description = "Completely confidential — unlocks supportive habit recovery & craving-control tools.",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("addict_none", "None (No Smoking, Alcohol, or Substance Use)", "No habit recovery support needed"),
                HealthQuestionOption("addict_smoking", "Smoking / Tobacco / Vaping", "Includes cigarettes, e-cigarettes, or smokeless tobacco"),
                HealthQuestionOption("addict_alcohol", "Alcohol Use", "Track alcohol-free days & liver-safe medication timing"),
                HealthQuestionOption("addict_substance", "Drugs / Non-Medical Prescription Use", "Private recovery streak & craving-relief exercises"),
                HealthQuestionOption("addict_multiple", "Multiple Habits — Want Quit & Recovery Support", "Daily streak counter, breathing resets & trigger logs")
            )
        ),
        // 10. Sleeping Related Problem
        HealthQuestionItem(
            number = 10,
            key = HealthQuestionKeys.SLEEP,
            title = "Do you experience any Sleeping Problems?",
            description = "Activates a customized bedtime wind-down alert & sleep hygiene checklist.",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("sleep_healthy", "Healthy Sleep (7–8 Hours, Rested)", "Consistent sleep without major trouble"),
                HealthQuestionOption("sleep_insomnia", "Trouble Falling or Staying Asleep (Insomnia)", "Difficulty falling asleep or waking up too early"),
                HealthQuestionOption("sleep_apnea", "Loud Snoring / Gasping / Suspected Sleep Apnea", "Interrupted breathing or unrefreshing sleep"),
                HealthQuestionOption("sleep_irregular", "Irregular Sleep Schedule / Late Nights / Shift Work", "Inconsistent bedtime affecting medication timing"),
                HealthQuestionOption("sleep_fatigue", "Daytime Fatigue or Restless Sleep", "Feeling tired despite spending enough hours in bed")
            )
        )
    )

    fun optionLabel(key: String, optionId: String?): String {
        if (optionId.isNullOrBlank()) return "Not specified"
        val q = questions.firstOrNull { it.key == key } ?: return optionId
        return q.options.firstOrNull { it.id == optionId }?.label ?: optionId
    }

    /**
     * Computes recommended bedtime wind-down reminder ("HH:mm", 30 min before Night time)
     * when the user reports any sleep challenge.
     */
    fun computeSleepWindDownTime(nightTime24: String, sleepOptionId: String?): String {
        if (sleepOptionId.isNullOrBlank() || sleepOptionId == "sleep_healthy") return ""
        val parts = nightTime24.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 21
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        var totalMins = h * 60 + m - 30
        if (totalMins < 0) totalMins += 1440
        val resH = totalMins / 60
        val resM = totalMins % 60
        return String.format("%02d:%02d", resH, resM)
    }
}
