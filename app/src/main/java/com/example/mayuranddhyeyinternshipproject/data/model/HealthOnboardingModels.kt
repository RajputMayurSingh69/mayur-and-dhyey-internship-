package com.example.mayuranddhyeyinternshipproject.data.model

import androidx.annotation.Keep
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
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
    val requiresCustomTime: Boolean = false,
    val labelHi: String = label,
    val subtitleHi: String = subtitle
) {
    fun localizedLabel(): String = AppLanguageManager.tr(label, labelHi)
    fun localizedSubtitle(): String = AppLanguageManager.tr(subtitle, subtitleHi)
}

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
    val options: List<HealthQuestionOption>,
    val titleHi: String = title,
    val descriptionHi: String = description
) {
    fun localizedTitle(): String = AppLanguageManager.tr(title, titleHi)
    fun localizedDescription(): String = AppLanguageManager.tr(description, descriptionHi)
}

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
            titleHi = "आपकी सुबह की दवाई का समय क्या है?",
            description = "Choose when you usually wake up or take morning doses.",
            descriptionHi = "चुनें कि आप आमतौर पर कब जागते हैं या सुबह की खुराक लेते हैं।",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.MORNING,
            options = listOf(
                HealthQuestionOption("early", "Early Morning (6:00 AM)", "Ideal for empty-stomach thyroid or acidity meds", timeValue24 = "06:00", labelHi = "सुबह जल्दी (6:00 AM)", subtitleHi = "खाली पेट थायराइड या एसिडिटी की दवाइयों के लिए उपयुक्त"),
                HealthQuestionOption("standard", "Standard Morning (8:00 AM)", "Recommended after breakfast for daily vitamins & BP meds", timeValue24 = "08:00", labelHi = "सामान्य सुबह (8:00 AM)", subtitleHi = "नाश्ते के बाद दैनिक विटामिन और बीपी की दवाइयों के लिए"),
                HealthQuestionOption("late", "Late Morning (9:30 AM)", "Best if you start your day later", timeValue24 = "09:30", labelHi = "देर सुबह (9:30 AM)", subtitleHi = "यदि आप अपना दिन देर से शुरू करते हैं"),
                HealthQuestionOption("custom", "Pick Custom Morning Time", "Select exact hour & minute on your clock", requiresCustomTime = true, labelHi = "सुबह का कस्टम समय चुनें", subtitleHi = "अपनी घड़ी पर सटीक घंटा और मिनट चुनें")
            )
        ),
        // 2. Afternoon Time
        HealthQuestionItem(
            number = 2,
            key = HealthQuestionKeys.AFTERNOON_TIME,
            title = "What is your Afternoon Medicine Time?",
            titleHi = "आपकी दोपहर की दवाई का समय क्या है?",
            description = "Set your midday or lunch-time reminder schedule.",
            descriptionHi = "दोपहर या लंच के समय का रिमाइंडर शेड्यूल सेट करें।",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.AFTERNOON,
            options = listOf(
                HealthQuestionOption("early", "Noon / Early Lunch (12:00 PM)", "Before or with an early lunch", timeValue24 = "12:00", labelHi = "दोपहर / जल्दी लंच (12:00 PM)", subtitleHi = "जल्दी दोपहर के भोजन से पहले या साथ"),
                HealthQuestionOption("standard", "Standard Afternoon (1:00 PM)", "Right around typical lunch hours", timeValue24 = "13:00", labelHi = "सामान्य दोपहर (1:00 PM)", subtitleHi = "आमतौर पर दोपहर के भोजन के आसपास"),
                HealthQuestionOption("mid", "Mid-Afternoon (2:30 PM)", "After lunch / post-meal dose timing", timeValue24 = "14:30", labelHi = "मध्य दोपहर (2:30 PM)", subtitleHi = "दोपहर के भोजन के बाद की खुराक का समय"),
                HealthQuestionOption("custom", "Pick Custom Afternoon Time", "Select exact hour & minute on your clock", requiresCustomTime = true, labelHi = "दोपहर का कस्टम समय चुनें", subtitleHi = "अपनी घड़ी पर सटीक घंटा और मिनट चुनें")
            )
        ),
        // 3. Evening Time
        HealthQuestionItem(
            number = 3,
            key = HealthQuestionKeys.EVENING_TIME,
            title = "What is your Evening Medicine Time?",
            titleHi = "आपकी शाम की दवाई का समय क्या है?",
            description = "Choose when you prefer evening doses or snacks.",
            descriptionHi = "चुनें कि आप शाम की खुराक कब लेना पसंद करते हैं।",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.EVENING,
            options = listOf(
                HealthQuestionOption("early", "Early Evening (5:00 PM)", "Great for pre-dinner or tea-time medications", timeValue24 = "17:00", labelHi = "शाम जल्दी (5:00 PM)", subtitleHi = "चाय या रात के खाने से पहले की दवाइयों के लिए"),
                HealthQuestionOption("standard", "Standard Evening (6:00 PM)", "Balanced evening medication window", timeValue24 = "18:00", labelHi = "सामान्य शाम (6:00 PM)", subtitleHi = "संतुलित शाम की दवाई का समय"),
                HealthQuestionOption("late", "Pre-Dinner (7:30 PM)", "Ideal before evening meal", timeValue24 = "19:30", labelHi = "रात्रि भोजन से पहले (7:30 PM)", subtitleHi = "रात के खाने से पहले के लिए उपयुक्त"),
                HealthQuestionOption("custom", "Pick Custom Evening Time", "Select exact hour & minute on your clock", requiresCustomTime = true, labelHi = "शाम का कस्टम समय चुनें", subtitleHi = "अपनी घड़ी पर सटीक घंटा और मिनट चुनें")
            )
        ),
        // 4. Night Time
        HealthQuestionItem(
            number = 4,
            key = HealthQuestionKeys.NIGHT_TIME,
            title = "What is your Night / Bedtime Medicine Time?",
            titleHi = "आपकी रात / सोने से पहले की दवाई का समय क्या है?",
            description = "Set when you take dinner or bedtime medicines.",
            descriptionHi = "रात के खाने या सोने से पहले की दवाइयों का समय सेट करें।",
            kind = QuestionKind.TIME_SCHEDULE,
            slot = TimeSlot.NIGHT,
            options = listOf(
                HealthQuestionOption("early", "Early Bedtime (9:00 PM)", "Recommended after dinner & before rest", timeValue24 = "21:00", labelHi = "जल्दी सोने का समय (9:00 PM)", subtitleHi = "रात के खाने के बाद और आराम से पहले"),
                HealthQuestionOption("standard", "Standard Night (10:00 PM)", "Consistent pre-sleep schedule", timeValue24 = "22:00", labelHi = "सामान्य रात (10:00 PM)", subtitleHi = "सोने से पहले का नियमित समय"),
                HealthQuestionOption("late", "Late Night (11:00 PM)", "For late sleepers & night routines", timeValue24 = "23:00", labelHi = "देर रात (11:00 PM)", subtitleHi = "देर से सोने वालों के लिए"),
                HealthQuestionOption("custom", "Pick Custom Night Time", "Select exact hour & minute on your clock", requiresCustomTime = true, labelHi = "रात का कस्टम समय चुनें", subtitleHi = "अपनी घड़ी पर सटीक घंटा और मिनट चुनें")
            )
        ),
        // 5. Blood Pressure (AHA/ACC Categories)
        HealthQuestionItem(
            number = 5,
            key = HealthQuestionKeys.BLOOD_PRESSURE,
            title = "Do you have any Blood Pressure (BP) concerns?",
            titleHi = "क्या आपको ब्लड प्रेशर (BP) से संबंधित कोई समस्या है?",
            description = "Based on AHA/ACC guidelines — helps personalize BP tracking & check-in alerts.",
            descriptionHi = "BP ट्रैकिंग और नियमित जांच अलर्ट को व्यक्तिगत बनाने में मदद करता है।",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("bp_normal", "Normal / No BP Problem (< 120/80 mmHg)", "No blood pressure diagnosis or symptoms", labelHi = "सामान्य / कोई BP समस्या नहीं (< 120/80 mmHg)", subtitleHi = "कोई उच्च या निम्न रक्तचाप लक्षण नहीं"),
                HealthQuestionOption("bp_elevated", "Elevated / Borderline BP (120–129 / < 80 mmHg)", "Slightly above normal; needs lifestyle & routine checks", labelHi = "हल्का बढ़ा हुआ / बॉर्डरलाइन BP (120–129 / < 80 mmHg)", subtitleHi = "सामान्य से थोड़ा ऊपर; नियमित जांच और जीवनशैली पर ध्यान"),
                HealthQuestionOption("bp_high", "High BP / Hypertension (130/80 mmHg or higher)", "Stage 1 or Stage 2 hypertension or taking BP meds", labelHi = "उच्च रक्तचाप / हाई BP (130/80 mmHg या अधिक)", subtitleHi = "उच्च BP या BP की दवाई ले रहे हैं"),
                HealthQuestionOption("bp_low", "Low BP / Hypotension (< 90/60 mmHg)", "Frequent dizziness, fatigue, or low readings", labelHi = "कम रक्तचाप / लो BP (< 90/60 mmHg)", subtitleHi = "बार-बार चक्कर आना, थकान या कम रीडिंग"),
                HealthQuestionOption("bp_unsure", "Not Sure / Monitoring Periodically", "Keep regular check-in prompts active", labelHi = "निश्चित नहीं / समय-समय पर जांच", subtitleHi = "नियमित जांच रिमाइंडर सक्रिय रखें")
            )
        ),
        // 6. Diabetes (CDC Categories)
        HealthQuestionItem(
            number = 6,
            key = HealthQuestionKeys.DIABETES,
            title = "Do you have any Diabetes or Blood Sugar condition?",
            titleHi = "क्या आपको मधुमेह (डायबिटीज़) या ब्लड शुगर की समस्या है?",
            description = "Based on CDC classifications — tailors glucose logging & meal-time tips.",
            descriptionHi = "शुगर लॉगिंग और भोजन समय सुझावों को अनुकूलित करता है।",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("diab_none", "No Diabetes", "Blood sugar levels are within normal range", labelHi = "मधुमेह नहीं है", subtitleHi = "ब्लड शुगर स्तर सामान्य सीमा में है"),
                HealthQuestionOption("diab_pre", "Prediabetes (Borderline High Sugar)", "Elevated sugar levels; focus on diet & exercise", labelHi = "प्री-डायबिटीज़ (बॉर्डरलाइन शुगर)", subtitleHi = "शुगर थोड़ा बढ़ा हुआ; आहार और व्यायाम पर ध्यान"),
                HealthQuestionOption("diab_type1", "Type 1 Diabetes", "Autoimmune / insulin-dependent daily management", labelHi = "टाइप 1 डायबिटीज़", subtitleHi = "दैनिक इंसुलिन आधारित प्रबंधन"),
                HealthQuestionOption("diab_type2", "Type 2 Diabetes", "Managed with oral meds, insulin, or lifestyle", labelHi = "टाइप 2 डायबिटीज़", subtitleHi = "गोलियों, इंसुलिन या जीवनशैली द्वारा नियंत्रित"),
                HealthQuestionOption("diab_gestational", "Gestational Diabetes", "Pregnancy-related blood sugar monitoring", labelHi = "गर्भकालीन मधुमेह", subtitleHi = "गर्भावस्था के दौरान ब्लड शुगर निगरानी")
            )
        ),
        // 7. Meditation Time Reminder
        HealthQuestionItem(
            number = 7,
            key = HealthQuestionKeys.MEDITATION,
            title = "When would you like your daily Meditation Reminder?",
            titleHi = "आप अपना दैनिक ध्यान (मेडिटेशन) रिमाइंडर कब चाहेंगे?",
            description = "Daily mindfulness reduces stress and improves sleep & BP control.",
            descriptionHi = "दैनिक ध्यान तनाव कम करता है और नींद व BP नियंत्रण में सुधार करता है।",
            kind = QuestionKind.TIME_SCHEDULE,
            options = listOf(
                HealthQuestionOption("med_morning", "Morning Calm (7:00 AM)", "Start your day centered with 10-min breathwork", timeValue24 = "07:00", labelHi = "सुबह की शांति (7:00 AM)", subtitleHi = "10 मिनट श्वास अभ्यास के साथ दिन की शांत शुरुआत"),
                HealthQuestionOption("med_afternoon", "Afternoon Reset (4:00 PM)", "Beat afternoon stress & fatigue", timeValue24 = "16:00", labelHi = "दोपहर रीसेट (4:00 PM)", subtitleHi = "दोपहर के तनाव और थकान को दूर करें"),
                HealthQuestionOption("med_night", "Bedtime Mindfulness (9:30 PM)", "Relax your nervous system before sleep", timeValue24 = "21:30", labelHi = "सोने से पहले ध्यान (9:30 PM)", subtitleHi = "नींद से पहले मन को शांत करें"),
                HealthQuestionOption("custom", "Pick Custom Meditation Time", "Choose your preferred daily mindfulness time", requiresCustomTime = true, labelHi = "कस्टम ध्यान समय चुनें", subtitleHi = "अपना पसंदीदा दैनिक ध्यान समय चुनें"),
                HealthQuestionOption("med_none", "No Meditation Reminder Needed", "Skip daily meditation alerts for now", timeValue24 = "", labelHi = "ध्यान रिमाइंडर की आवश्यकता नहीं", subtitleHi = "अभी दैनिक ध्यान अलर्ट छोड़ें")
            )
        ),
        // 8. Cancer Care & Oncology Support
        HealthQuestionItem(
            number = 8,
            key = HealthQuestionKeys.CANCER,
            title = "Are you managing any Cancer-related care or history?",
            titleHi = "क्या आप कैंसर से संबंधित किसी देखभाल या इतिहास का प्रबंधन कर रहे हैं?",
            description = "Helps tailor supportive care reminders, hydration alerts & gentle symptom tracking.",
            descriptionHi = "सहायक देखभाल रिमाइंडर, पानी पीने के अलर्ट और लक्षण ट्रैकिंग में मदद करता है।",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("cancer_none", "No History of Cancer", "No oncology treatment or follow-up needed", labelHi = "कैंसर का कोई इतिहास नहीं", subtitleHi = "कोई ऑन्कोलॉजी उपचार या फ़ॉलो-अप आवश्यक नहीं"),
                HealthQuestionOption("cancer_active", "Currently Under Treatment (Chemo / Radiation / Immunotherapy)", "Focus on timely meds, hydration & nausea/fatigue tracking", labelHi = "वर्तमान में उपचार जारी (कीमो / रेडिएशन / इम्यूनोथेरेपी)", subtitleHi = "समय पर दवाइयों, पानी और लक्षणों की ट्रैकिंग पर ध्यान"),
                HealthQuestionOption("cancer_recovery", "Post-Treatment Recovery / Oral Maintenance Meds", "Support steady daily oral therapy & nutrition", labelHi = "उपचार के बाद रिकवरी / ओरल मेंटेनेंस दवाइयां", subtitleHi = "नियमित दैनिक उपचार और पोषण में सहायता"),
                HealthQuestionOption("cancer_remission", "In Remission / Routine Follow-Ups", "Track periodic checkups & wellness habits", labelHi = "सुधार अवस्था / नियमित फ़ॉलो-अप", subtitleHi = "नियमित जांच और स्वास्थ्य आदतों की ट्रैकिंग"),
                HealthQuestionOption("cancer_private", "Prefer Not to Say", "Keep profile private", labelHi = "बताना नहीं चाहते", subtitleHi = "प्रोफ़ाइल गोपनीय रखें")
            )
        ),
        // 9. Addiction / Substance Habit Support (WHO ASSIST / NIDA / AUDIT-C)
        HealthQuestionItem(
            number = 9,
            key = HealthQuestionKeys.ADDICTION,
            title = "Do you face any Smoking, Alcohol, or Substance habit challenges?",
            titleHi = "क्या आपको धूम्रपान, शराब या किसी अन्य आदत की चुनौती है?",
            description = "Completely confidential — unlocks supportive habit recovery & craving-control tools.",
            descriptionHi = "पूरी तरह गोपनीय — आदत सुधार और क्रेविंग नियंत्रण टूल अनलॉक करता है।",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("addict_none", "None (No Smoking, Alcohol, or Substance Use)", "No habit recovery support needed", labelHi = "कोई नहीं (धूम्रपान, शराब या नशे का उपयोग नहीं)", subtitleHi = "किसी आदत सुधार सहायता की आवश्यकता नहीं"),
                HealthQuestionOption("addict_smoking", "Smoking / Tobacco / Vaping", "Includes cigarettes, e-cigarettes, or smokeless tobacco", labelHi = "धूम्रपान / तंबाकू", subtitleHi = "सिगरेट या किसी भी तंबाकू उत्पाद का उपयोग"),
                HealthQuestionOption("addict_alcohol", "Alcohol Use", "Track alcohol-free days & liver-safe medication timing", labelHi = "शराब का सेवन", subtitleHi = "शराब-मुक्त दिनों और सुरक्षित दवाई समय को ट्रैक करें"),
                HealthQuestionOption("addict_substance", "Drugs / Non-Medical Prescription Use", "Private recovery streak & craving-relief exercises", labelHi = "नशीले पदार्थ / गैर-चिकित्सीय उपयोग", subtitleHi = "गोपनीय रिकवरी स्ट्रीक और नियंत्रण अभ्यास"),
                HealthQuestionOption("addict_multiple", "Multiple Habits — Want Quit & Recovery Support", "Daily streak counter, breathing resets & trigger logs", labelHi = "एक से अधिक आदतें — छोड़ने और सुधार में सहायता", subtitleHi = "दैनिक स्ट्रीक काउंटर और श्वास अभ्यास")
            )
        ),
        // 10. Sleeping Related Problem
        HealthQuestionItem(
            number = 10,
            key = HealthQuestionKeys.SLEEP,
            title = "Do you experience any Sleeping Problems?",
            titleHi = "क्या आपको नींद से जुड़ी कोई समस्या है?",
            description = "Activates a customized bedtime wind-down alert & sleep hygiene checklist.",
            descriptionHi = "सोने से पहले का आराम अलर्ट और अच्छी नींद की चेकलिस्ट सक्रिय करता है।",
            kind = QuestionKind.SINGLE_CHOICE,
            options = listOf(
                HealthQuestionOption("sleep_healthy", "Healthy Sleep (7–8 Hours, Rested)", "Consistent sleep without major trouble", labelHi = "स्वस्थ नींद (7–8 घंटे, तरोताज़ा)", subtitleHi = "बिना किसी बड़ी परेशानी के नियमित नींद"),
                HealthQuestionOption("sleep_insomnia", "Trouble Falling or Staying Asleep (Insomnia)", "Difficulty falling asleep or waking up too early", labelHi = "नींद न आना या टूट-टूट कर आना (अनिद्रा)", subtitleHi = "सोने में कठिनाई या बहुत जल्दी आंख खुलना"),
                HealthQuestionOption("sleep_apnea", "Loud Snoring / Gasping / Suspected Sleep Apnea", "Interrupted breathing or unrefreshing sleep", labelHi = "तेज़ खर्राटे / सांस रुकना / स्लीप एपनिया संदेह", subtitleHi = "नींद में सांस की रुकावट या थकान भरी नींद"),
                HealthQuestionOption("sleep_irregular", "Irregular Sleep Schedule / Late Nights / Shift Work", "Inconsistent bedtime affecting medication timing", labelHi = "अनियमित नींद का समय / देर रात / शिफ्ट कार्य", subtitleHi = "सोने का असमान समय जो दवाइयों को प्रभावित करता है"),
                HealthQuestionOption("sleep_fatigue", "Daytime Fatigue or Restless Sleep", "Feeling tired despite spending enough hours in bed", labelHi = "दिन में थकान या बेचैन नींद", subtitleHi = "पर्याप्त समय सोने के बावजूद थकान महसूस होना")
            )
        )
    )

    fun optionLabel(key: String, optionId: String?): String {
        if (optionId.isNullOrBlank()) return AppLanguageManager.tr("Not specified", "निर्दिष्ट नहीं")
        val q = questions.firstOrNull { it.key == key } ?: return optionId
        return q.options.firstOrNull { it.id == optionId }?.localizedLabel() ?: optionId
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
