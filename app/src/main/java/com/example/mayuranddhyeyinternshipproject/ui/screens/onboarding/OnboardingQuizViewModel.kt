package com.example.mayuranddhyeyinternshipproject.ui.screens.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionKeys
import com.example.mayuranddhyeyinternshipproject.data.model.HealthQuestionnaireCatalog
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class OnboardingQuizUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val currentIndex: Int = 0,
    val selectedOptions: Map<String, String> = mapOf(
        HealthQuestionKeys.MORNING_TIME to "standard",
        HealthQuestionKeys.AFTERNOON_TIME to "standard",
        HealthQuestionKeys.EVENING_TIME to "standard",
        HealthQuestionKeys.NIGHT_TIME to "early",
        HealthQuestionKeys.BLOOD_PRESSURE to "bp_normal",
        HealthQuestionKeys.DIABETES to "diab_none",
        HealthQuestionKeys.MEDITATION to "med_morning",
        HealthQuestionKeys.CANCER to "cancer_none",
        HealthQuestionKeys.ADDICTION to "addict_none",
        HealthQuestionKeys.SLEEP to "sleep_healthy"
    ),
    val customTimes24: Map<String, String> = mapOf(
        HealthQuestionKeys.MORNING_TIME to "08:00",
        HealthQuestionKeys.AFTERNOON_TIME to "13:00",
        HealthQuestionKeys.EVENING_TIME to "18:00",
        HealthQuestionKeys.NIGHT_TIME to "21:00",
        HealthQuestionKeys.MEDITATION to "07:00"
    ),
    val existingProfile: UserProfile? = null,
    val isCompleted: Boolean = false,
    val errorMessage: String? = null
)

class OnboardingQuizViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingQuizUiState())
    val uiState: StateFlow<OnboardingQuizUiState> = _uiState.asStateFlow()

    private val questions = HealthQuestionnaireCatalog.questions

    init {
        loadExistingProfile()
    }

    private fun loadExistingProfile() {
        val uid = authRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        viewModelScope.launch {
            val profile = userRepository.getUserProfile(uid)
            if (profile != null) {
                val mergedOptions = _uiState.value.selectedOptions.toMutableMap()
                profile.healthOnboarding.forEach { (k, v) ->
                    if (v.isNotBlank()) mergedOptions[k] = v
                }

                val mergedTimes = _uiState.value.customTimes24.toMutableMap()
                profile.defaultTimes[TimeSlot.MORNING.name]?.takeIf { it.isNotBlank() }?.let {
                    mergedTimes[HealthQuestionKeys.MORNING_TIME] = it
                    matchTimeOption(HealthQuestionKeys.MORNING_TIME, it)?.let { opt ->
                        mergedOptions[HealthQuestionKeys.MORNING_TIME] = opt
                    }
                }
                profile.defaultTimes[TimeSlot.AFTERNOON.name]?.takeIf { it.isNotBlank() }?.let {
                    mergedTimes[HealthQuestionKeys.AFTERNOON_TIME] = it
                    matchTimeOption(HealthQuestionKeys.AFTERNOON_TIME, it)?.let { opt ->
                        mergedOptions[HealthQuestionKeys.AFTERNOON_TIME] = opt
                    }
                }
                profile.defaultTimes[TimeSlot.EVENING.name]?.takeIf { it.isNotBlank() }?.let {
                    mergedTimes[HealthQuestionKeys.EVENING_TIME] = it
                    matchTimeOption(HealthQuestionKeys.EVENING_TIME, it)?.let { opt ->
                        mergedOptions[HealthQuestionKeys.EVENING_TIME] = opt
                    }
                }
                profile.defaultTimes[TimeSlot.NIGHT.name]?.takeIf { it.isNotBlank() }?.let {
                    mergedTimes[HealthQuestionKeys.NIGHT_TIME] = it
                    matchTimeOption(HealthQuestionKeys.NIGHT_TIME, it)?.let { opt ->
                        mergedOptions[HealthQuestionKeys.NIGHT_TIME] = opt
                    }
                }
                if (profile.meditationTime.isNotBlank()) {
                    mergedTimes[HealthQuestionKeys.MEDITATION] = profile.meditationTime
                    matchTimeOption(HealthQuestionKeys.MEDITATION, profile.meditationTime)?.let { opt ->
                        mergedOptions[HealthQuestionKeys.MEDITATION] = opt
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        existingProfile = profile,
                        selectedOptions = mergedOptions,
                        customTimes24 = mergedTimes
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun matchTimeOption(key: String, time24: String): String? {
        val question = questions.firstOrNull { it.key == key } ?: return null
        val matched = question.options.firstOrNull { it.timeValue24 == time24 }
        return matched?.id ?: "custom"
    }

    fun selectOption(questionKey: String, optionId: String, fixedTime24: String? = null) {
        _uiState.update { current ->
            val updatedOptions = current.selectedOptions.toMutableMap().apply {
                this[questionKey] = optionId
            }
            val updatedTimes = current.customTimes24.toMutableMap()
            if (fixedTime24 != null) {
                updatedTimes[questionKey] = fixedTime24
            }
            current.copy(
                selectedOptions = updatedOptions,
                customTimes24 = updatedTimes,
                errorMessage = null
            )
        }
    }

    fun setCustomTime(questionKey: String, time24: String) {
        _uiState.update { current ->
            val updatedOptions = current.selectedOptions.toMutableMap().apply {
                this[questionKey] = "custom"
            }
            val updatedTimes = current.customTimes24.toMutableMap().apply {
                this[questionKey] = time24
            }
            current.copy(
                selectedOptions = updatedOptions,
                customTimes24 = updatedTimes,
                errorMessage = null
            )
        }
    }

    fun nextQuestion() {
        _uiState.update { current ->
            if (current.currentIndex < questions.lastIndex) {
                current.copy(currentIndex = current.currentIndex + 1, errorMessage = null)
            } else {
                current
            }
        }
    }

    fun previousQuestion() {
        _uiState.update { current ->
            if (current.currentIndex > 0) {
                current.copy(currentIndex = current.currentIndex - 1, errorMessage = null)
            } else {
                current
            }
        }
    }

    fun completeOnboarding(context: Context) {
        val uid = authRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                        "Session expired. Please sign in again.",
                        "सत्र समाप्त हो गया है। कृपया पुनः साइन इन करें।"
                    )
                )
            }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        val state = _uiState.value
        val options = state.selectedOptions
        val times = state.customTimes24

        val morningTime = times[HealthQuestionKeys.MORNING_TIME]?.takeIf { it.isNotBlank() } ?: "08:00"
        val afternoonTime = times[HealthQuestionKeys.AFTERNOON_TIME]?.takeIf { it.isNotBlank() } ?: "13:00"
        val eveningTime = times[HealthQuestionKeys.EVENING_TIME]?.takeIf { it.isNotBlank() } ?: "18:00"
        val nightTime = times[HealthQuestionKeys.NIGHT_TIME]?.takeIf { it.isNotBlank() } ?: "21:00"

        val meditationChoice = options[HealthQuestionKeys.MEDITATION] ?: "med_none"
        val meditationTime = if (meditationChoice == "med_none") {
            ""
        } else {
            times[HealthQuestionKeys.MEDITATION]?.takeIf { it.isNotBlank() } ?: "07:00"
        }

        val sleepOption = options[HealthQuestionKeys.SLEEP] ?: "sleep_healthy"
        val sleepWindDown = HealthQuestionnaireCatalog.computeSleepWindDownTime(nightTime, sleepOption)

        val currentUser = FirebaseAuth.getInstance().currentUser
        val existing = state.existingProfile
        val fallbackEmail = (currentUser?.email ?: existing?.email ?: "").trim().lowercase(Locale.ROOT)
        val fallbackName = (existing?.fullName?.takeIf { it.isNotBlank() }
            ?: currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: fallbackEmail.substringBefore("@").ifBlank { "MedMate User" })

        val healthMap = mapOf(
            HealthQuestionKeys.MORNING_TIME to (options[HealthQuestionKeys.MORNING_TIME] ?: "standard"),
            HealthQuestionKeys.AFTERNOON_TIME to (options[HealthQuestionKeys.AFTERNOON_TIME] ?: "standard"),
            HealthQuestionKeys.EVENING_TIME to (options[HealthQuestionKeys.EVENING_TIME] ?: "standard"),
            HealthQuestionKeys.NIGHT_TIME to (options[HealthQuestionKeys.NIGHT_TIME] ?: "early"),
            HealthQuestionKeys.BLOOD_PRESSURE to (options[HealthQuestionKeys.BLOOD_PRESSURE] ?: "bp_normal"),
            HealthQuestionKeys.DIABETES to (options[HealthQuestionKeys.DIABETES] ?: "diab_none"),
            HealthQuestionKeys.MEDITATION to meditationChoice,
            HealthQuestionKeys.CANCER to (options[HealthQuestionKeys.CANCER] ?: "cancer_none"),
            HealthQuestionKeys.ADDICTION to (options[HealthQuestionKeys.ADDICTION] ?: "addict_none"),
            HealthQuestionKeys.SLEEP to sleepOption
        )

        val updatedProfile = (existing ?: UserProfile(
            uid = uid,
            fullName = fallbackName,
            email = fallbackEmail,
            createdAt = System.currentTimeMillis()
        )).copy(
            uid = uid,
            fullName = fallbackName,
            email = fallbackEmail,
            defaultTimes = mapOf(
                TimeSlot.MORNING.name to morningTime,
                TimeSlot.AFTERNOON.name to afternoonTime,
                TimeSlot.EVENING.name to eveningTime,
                TimeSlot.NIGHT.name to nightTime
            ),
            onboardingCompleted = true,
            meditationTime = meditationTime,
            sleepReminderTime = sleepWindDown,
            healthOnboarding = healthMap,
            updatedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val result = userRepository.updateProfile(updatedProfile)
            result.fold(
                onSuccess = {
                    val prefs = SecurityPreferences(context)
                    prefs.setOnboardingCompleted(uid, true)

                    val addictionChoice = healthMap[HealthQuestionKeys.ADDICTION]
                    if (!addictionChoice.isNullOrBlank() && addictionChoice != "addict_none") {
                        if (prefs.getRecoveryCleanStartDate(uid) == 0L) {
                            prefs.setRecoveryCleanStartDate(uid, System.currentTimeMillis())
                        }
                    }

                    ReminderScheduler(context).scheduleAllWellnessReminders(
                        profile = updatedProfile,
                        clearFiredFlags = true
                    )

                    _uiState.update { it.copy(isSaving = false, isCompleted = true, errorMessage = null) }
                },
                onFailure = { error ->
                    // Persist locally as well so user isn't trapped in an infinite loop on poor network,
                    // while surfacing clear error if write rules fail.
                    val msg = error.localizedMessage
                        ?: com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager.tr(
                            "Failed to save health profile. Please try again.",
                            "स्वास्थ्य प्रोफ़ाइल सहेजने में विफल रहा। कृपया पुनः प्रयास करें।"
                        )
                    _uiState.update { it.copy(isSaving = false, errorMessage = msg) }
                }
            )
        }
    }
}
