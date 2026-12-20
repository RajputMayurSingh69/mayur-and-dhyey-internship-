package com.example.mayuranddhyeyinternshipproject.ui.screens.wellness

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.model.WellnessLog
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.WellnessRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class WellnessUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val logs: List<WellnessLog> = emptyList(),
    val recoveryDaysClean: Long = 0L,
    val feedbackMessage: String? = null
) {
    val bpStatus: String get() = profile?.healthOnboarding?.get(HealthQuestionKeys.BLOOD_PRESSURE) ?: "bp_normal"
    val diabetesStatus: String get() = profile?.healthOnboarding?.get(HealthQuestionKeys.DIABETES) ?: "diab_none"
    val cancerStatus: String get() = profile?.healthOnboarding?.get(HealthQuestionKeys.CANCER) ?: "cancer_none"
    val addictionStatus: String get() = profile?.healthOnboarding?.get(HealthQuestionKeys.ADDICTION) ?: "addict_none"
    val sleepStatus: String get() = profile?.healthOnboarding?.get(HealthQuestionKeys.SLEEP) ?: "sleep_healthy"

    val hasBpConcern: Boolean get() = bpStatus != "bp_normal"
    val hasDiabetesConcern: Boolean get() = diabetesStatus != "diab_none"
    val hasCancerSupport: Boolean get() = cancerStatus != "cancer_none" && cancerStatus != "cancer_private"
    val hasAddictionSupport: Boolean get() = addictionStatus != "addict_none"
    val hasSleepConcern: Boolean get() = sleepStatus != "sleep_healthy"
}

class WellnessViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val wellnessRepository: WellnessRepository = WellnessRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WellnessUiState())
    val uiState: StateFlow<WellnessUiState> = _uiState.asStateFlow()

    val currentUserId: String get() = authRepository.getCurrentUserId() ?: ""

    private var loadJob: Job? = null
    private var loadedUid: String? = null

    fun loadWellness(context: Context) {
        val uid = currentUserId
        if (uid.isBlank()) {
            loadJob?.cancel()
            loadedUid = null
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        if (loadedUid == uid && loadJob?.isActive == true) {
            return
        }
        loadJob?.cancel()
        loadedUid = uid
        val appContext = context.applicationContext

        loadJob = viewModelScope.launch {
            val daysClean = withContext(Dispatchers.IO) {
                val prefs = SecurityPreferences(appContext)
                val startEpoch = prefs.getRecoveryCleanStartDate(uid)
                if (startEpoch > 0L) {
                    TimeUnit.MILLISECONDS.toDays((System.currentTimeMillis() - startEpoch).coerceAtLeast(0L))
                } else 0L
            }
            combine(
                userRepository.getUserProfileStream(uid),
                wellnessRepository.getWellnessLogsStream(uid)
            ) { profile, logs ->
                Pair(profile, logs)
            }.collect { (profile, logs) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profile = profile,
                        logs = logs,
                        recoveryDaysClean = daysClean
                    )
                }
            }
        }
    }

    fun logBloodPressure(systolicStr: String, diastolicStr: String) {
        val sys = systolicStr.toIntOrNull()
        val dia = diastolicStr.toIntOrNull()
        if (sys == null || dia == null || sys !in 50..260 || dia !in 30..160) {
            _uiState.update {
                it.copy(
                    feedbackMessage = AppLanguageManager.tr(
                        "Enter valid Systolic (50–260) and Diastolic (30–160) values.",
                        "मान्य सिस्टोलिक (50–260) और डायस्टोलिक (30–160) मान दर्ज करें।"
                    )
                )
            }
            return
        }
        val category = when {
            sys > 180 || dia > 120 -> AppLanguageManager.tr("Hypertensive Crisis — Seek medical care", "हाइपरटेंसिव क्राइसिस — तुरंत चिकित्सकीय सलाह लें")
            sys >= 140 || dia >= 90 -> AppLanguageManager.tr("High BP (Stage 2)", "उच्च बीपी (स्टेज 2)")
            sys in 130..139 || dia in 80..89 -> AppLanguageManager.tr("High BP (Stage 1)", "उच्च बीपी (स्टेज 1)")
            sys in 120..129 && dia < 80 -> AppLanguageManager.tr("Elevated BP", "बढ़ा हुआ बीपी")
            sys < 90 || dia < 60 -> AppLanguageManager.tr("Low BP (Hypotension)", "कम बीपी (हाइपोटेंशन)")
            else -> AppLanguageManager.tr("Normal BP", "सामान्य बीपी")
        }
        saveLog("BP", AppLanguageManager.tr("Blood Pressure Check", "ब्लड प्रेशर जांच"), "$sys/$dia mmHg", category)
    }

    fun logBloodSugar(glucoseStr: String, mealTiming: String) {
        val glucose = glucoseStr.toIntOrNull()
        if (glucose == null || glucose !in 20..600) {
            _uiState.update {
                it.copy(
                    feedbackMessage = AppLanguageManager.tr(
                        "Enter a valid blood sugar value (20–600 mg/dL).",
                        "मान्य ब्लड शुगर मान (20–600 mg/dL) दर्ज करें।"
                    )
                )
            }
            return
        }
        val timingLabel = when (mealTiming) {
            "Fasting" -> AppLanguageManager.tr("Fasting", "खाली पेट")
            "Post-Meal" -> AppLanguageManager.tr("Post-Meal", "भोजन के बाद")
            else -> mealTiming
        }
        val statusNote = when {
            glucose < 70 -> AppLanguageManager.tr("$timingLabel — Low (Hypoglycemia alert)", "$timingLabel — कम (हाइपोग्लाइसीमिया अलर्ट)")
            mealTiming == "Fasting" && glucose >= 126 -> AppLanguageManager.tr("$timingLabel — High range", "$timingLabel — उच्च स्तर")
            mealTiming == "Fasting" && glucose in 100..125 -> AppLanguageManager.tr("$timingLabel — Borderline", "$timingLabel — सीमा रेखा (बॉर्डरलाइन)")
            mealTiming == "Post-Meal" && glucose >= 200 -> AppLanguageManager.tr("$timingLabel — High range", "$timingLabel — उच्च स्तर")
            else -> AppLanguageManager.tr("$timingLabel — Tracked", "$timingLabel — दर्ज किया गया")
        }
        saveLog(
            "SUGAR",
            AppLanguageManager.tr("Blood Glucose ($timingLabel)", "ब्लड ग्लूकोज़ ($timingLabel)"),
            "$glucose mg/dL",
            statusNote
        )
    }

    fun logMeditationSession(minutes: Int) {
        saveLog(
            "MEDITATION",
            AppLanguageManager.tr("Mindfulness & Breathing", "ध्यान और श्वास अभ्यास"),
            AppLanguageManager.tr("$minutes min completed", "$minutes मिनट पूरे"),
            AppLanguageManager.tr("Calm breathing session finished", "शांत श्वास सत्र पूरा हुआ")
        )
    }

    fun logHydrationGlass() {
        saveLog(
            "ONCOLOGY",
            AppLanguageManager.tr("Hydration Check-in", "हाइड्रेशन चेक-इन"),
            AppLanguageManager.tr("+1 Glass Water", "+1 गिलास पानी"),
            AppLanguageManager.tr("Staying hydrated supports recovery & medication tolerance", "हाइड्रेटेड रहने से रिकवरी और दवा सहनशीलता में मदद मिलती है")
        )
    }

    fun logOncologyNote(note: String) {
        if (note.isBlank()) return
        saveLog("ONCOLOGY", AppLanguageManager.tr("Care & Symptom Note", "देखभाल और लक्षण नोट"), AppLanguageManager.tr("Logged", "दर्ज"), note.trim())
    }

    fun logCravingBeaten() {
        saveLog(
            "RECOVERY",
            AppLanguageManager.tr("Craving Overcome", "लालसा पर काबू पाया"),
            AppLanguageManager.tr("Stayed Clean", "संयम बनाए रखा"),
            AppLanguageManager.tr("Completed mindful pause instead of habit trigger", "आदत के ट्रिगर के बजाय शांत विराम पूरा किया")
        )
    }

    fun resetRecoveryStreak(context: Context) {
        val uid = currentUserId
        if (uid.isBlank()) return
        SecurityPreferences(context).setRecoveryCleanStartDate(uid, System.currentTimeMillis())
        _uiState.update {
            it.copy(
                recoveryDaysClean = 0L,
                feedbackMessage = AppLanguageManager.tr(
                    "Recovery streak reset to Day 0. Every fresh start counts!",
                    "रिकवरी स्ट्रीक दिन 0 पर रीसेट हो गई। हर नई शुरुआत मायने रखती है!"
                )
            )
        }
    }

    fun logSleepQuality(hoursStr: String, quality: String) {
        val hrs = hoursStr.toFloatOrNull()
        if (hrs == null || hrs <= 0f || hrs > 24f) {
            _uiState.update {
                it.copy(
                    feedbackMessage = AppLanguageManager.tr(
                        "Enter valid sleep hours (e.g. 7.5).",
                        "नींद के मान्य घंटे दर्ज करें (उदा. 7.5)।"
                    )
                )
            }
            return
        }
        val qualityLabel = when (quality) {
            "Rested" -> AppLanguageManager.tr("Rested", "ताज़गी भरी")
            "Light" -> AppLanguageManager.tr("Light", "हल्की")
            "Interrupted" -> AppLanguageManager.tr("Interrupted", "टूटती हुई")
            else -> quality
        }
        saveLog(
            "SLEEP",
            AppLanguageManager.tr("Sleep Log", "नींद लॉग"),
            AppLanguageManager.tr("$hoursStr hrs ($qualityLabel)", "$hoursStr घंटे ($qualityLabel)"),
            AppLanguageManager.tr("Sleep pattern recorded", "नींद का पैटर्न दर्ज किया गया")
        )
    }

    private fun saveLog(category: String, title: String, value: String, notes: String) {
        val uid = currentUserId
        if (uid.isBlank()) return
        viewModelScope.launch {
            val result = wellnessRepository.addWellnessLog(uid, category, title, value, notes)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            feedbackMessage = AppLanguageManager.tr(
                                "$title saved ($value).",
                                "$title सहेजा गया ($value)।"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            feedbackMessage = err.localizedMessage
                                ?: AppLanguageManager.tr("Failed to save log.", "लॉग सहेजने में विफल रहा।")
                        )
                    }
                }
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
