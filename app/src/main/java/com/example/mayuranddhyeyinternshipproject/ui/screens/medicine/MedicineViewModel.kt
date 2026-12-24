package com.example.mayuranddhyeyinternshipproject.ui.screens.medicine

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.MedicineForm
import com.example.mayuranddhyeyinternshipproject.data.model.PharmacyInfo
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.ValidationUtils
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicineUiState(
    val isLoading: Boolean = false,
    val medicines: List<Medicine> = emptyList(),
    val currentMedicine: Medicine? = null,
    val userProfile: UserProfile? = null,
    val userDefaultTimes: Map<String, String> = mapOf(
        TimeSlot.MORNING.name to "08:00",
        TimeSlot.AFTERNOON.name to "13:00",
        TimeSlot.EVENING.name to "18:00",
        TimeSlot.NIGHT.name to "21:00"
    ),
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val nearbyPharmacies: List<PharmacyInfo> = listOf(
        PharmacyInfo("1", "Apollo Pharmacy 24/7", "+91 9876543210", "Main Street, Central Block", 0.8, true),
        PharmacyInfo("2", "MedPlus Chemist & Druggist", "+91 9876543211", "Park View Avenue, Sector 4", 1.2, false),
        PharmacyInfo("3", "Wellness Forever Day & Night", "+91 9876543212", "Ring Road, Near City Mall", 2.1, true),
        PharmacyInfo("4", "Care Pharmacy & Surgical", "+91 9876543213", "Civil Lines, Hospital Road", 3.0, false),
        PharmacyInfo("5", "City Health Medical Store", "+91 9876543214", "Station Road, Market Yard", 3.8, false)
    )
)

class MedicineViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val medicineRepository: MedicineRepository = MedicineRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicineUiState())
    val uiState: StateFlow<MedicineUiState> = _uiState.asStateFlow()

    val currentUserId: String get() = authRepository.getCurrentUserId() ?: ""

    private var medicinesLoadJob: Job? = null
    private var loadedUid: String? = null

    init {
        loadMedicines()
        loadUserDefaultTimes()
    }

    private fun loadUserDefaultTimes() {
        val uid = currentUserId
        if (uid.isEmpty()) return
        viewModelScope.launch {
            val profile = userRepository.getUserProfile(uid)
            if (profile != null) {
                _uiState.update {
                    it.copy(
                        userProfile = profile,
                        userDefaultTimes = if (profile.defaultTimes.isNotEmpty()) {
                            profile.defaultTimes
                        } else {
                            it.userDefaultTimes
                        }
                    )
                }
            }
        }
    }

    fun loadMedicines() {
        val uid = currentUserId
        if (uid.isEmpty()) {
            medicinesLoadJob?.cancel()
            loadedUid = null
            return
        }
        if (loadedUid == uid && medicinesLoadJob?.isActive == true) {
            return
        }
        medicinesLoadJob?.cancel()
        loadedUid = uid

        _uiState.update { it.copy(isLoading = true) }
        medicinesLoadJob = viewModelScope.launch {
            medicineRepository.getMedicinesStream(uid).collect { list ->
                _uiState.update { it.copy(isLoading = false, medicines = list) }
            }
        }
    }

    fun loadMedicine(medicineId: String) {
        val uid = currentUserId
        if (medicineId.isBlank() || medicineId == "new") {
            _uiState.update { it.copy(currentMedicine = null, saveSuccess = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val med = medicineRepository.getMedicine(uid, medicineId)
            _uiState.update { it.copy(isLoading = false, currentMedicine = med, saveSuccess = false) }
        }
    }

    fun saveMedicine(
        context: Context,
        id: String,
        name: String,
        dosage: String,
        form: MedicineForm,
        notes: String,
        reminderTimes: Map<String, String>,
        stockCount: Int = 0,
        refillAt: Int = 5,
        pharmacyName: String,
        pharmacyContact: String,
        doctorName: String,
        doctorContact: String
    ) {
        val uid = currentUserId
        if (uid.isEmpty()) return

        if (name.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = AppLanguageManager.tr("Medicine name is required.", "दवा का नाम आवश्यक है।"))
            }
            return
        }
        if (dosage.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = AppLanguageManager.tr(
                        "Dosage is required (e.g., 500 mg, 1 tablet).",
                        "खुराक आवश्यक है (उदा., 500 mg, 1 गोली)।"
                    )
                )
            }
            return
        }
        if (stockCount !in 0..100) {
            _uiState.update {
                it.copy(
                    errorMessage = AppLanguageManager.tr(
                        "Current stock must be between 0 and 100 doses.",
                        "वर्तमान स्टॉक 0 से 100 खुराक के बीच होना चाहिए।"
                    )
                )
            }
            return
        }
        if (refillAt !in 0..100) {
            _uiState.update {
                it.copy(
                    errorMessage = AppLanguageManager.tr(
                        "Refill alert threshold must be between 0 and 100 doses.",
                        "रिफिल अलर्ट सीमा 0 से 100 खुराक के बीच होनी चाहिए।"
                    )
                )
            }
            return
        }
        if (reminderTimes.values.none { it.isNotBlank() }) {
            _uiState.update {
                it.copy(
                    errorMessage = AppLanguageManager.tr(
                        "Please enable at least one reminder time slot.",
                        "कृपया कम से कम एक रिमाइंडर समय स्लॉट चुनें।"
                    )
                )
            }
            return
        }
        ValidationUtils.validateOptionalContactPhone(pharmacyContact)?.let { err ->
            _uiState.update { it.copy(errorMessage = err) }
            return
        }
        ValidationUtils.validateOptionalContactPhone(doctorContact)?.let { err ->
            _uiState.update { it.copy(errorMessage = err) }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val scheduler = ReminderScheduler(context)

            val existingCreatedAt = _uiState.value.currentMedicine
                ?.takeIf { it.id == id }
                ?.createdAt
                ?: System.currentTimeMillis()

            val medicineToSave = Medicine(
                id = id,
                userId = uid,
                name = name.trim(),
                dosage = dosage.trim(),
                form = form.name,
                notes = notes.trim(),
                reminderTimes = reminderTimes,
                stockCount = stockCount,
                refillAt = refillAt,
                pharmacyName = pharmacyName.trim(),
                pharmacyContact = pharmacyContact.trim(),
                doctorName = doctorName.trim(),
                doctorContact = doctorContact.trim(),
                createdAt = existingCreatedAt,
                updatedAt = System.currentTimeMillis()
            )

            val result = if (id.isBlank() || id == "new") {
                medicineRepository.addMedicine(uid, medicineToSave)
            } else {
                medicineRepository.updateMedicine(uid, medicineToSave).map { id }
            }

            result.fold(
                onSuccess = { savedId ->
                    val fullMedicine = medicineToSave.copy(id = savedId)
                    com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
                        .setMedicineStock(context, savedId, stockCount)
                    scheduler.scheduleMedicineReminders(
                        medicine = fullMedicine,
                        allowImmediateIfCurrentMinute = true,
                        clearFiredFlags = true
                    )
                    _uiState.update { it.copy(isSaving = false, saveSuccess = true, errorMessage = null) }
                },
                onFailure = { error ->
                    val msg = error.localizedMessage ?: AppLanguageManager.tr("Failed to save medicine.", "दवा सहेजने में विफल रहा।")
                    _uiState.update { it.copy(isSaving = false, errorMessage = msg) }
                }
            )
        }
    }

    private val pendingDeleteIds = MutableStateFlow<Set<String>>(emptySet())
    private val pendingDeleteJobs = mutableMapOf<String, kotlinx.coroutines.Job>()

    fun scheduleDeleteWithUndo(
        context: Context,
        medicineId: String,
        delayMs: Long = 4200L
    ) {
        val uid = currentUserId
        if (uid.isEmpty() || medicineId.isBlank()) return
        if (pendingDeleteJobs.containsKey(medicineId)) return
        val appContext = context.applicationContext
        val job = viewModelScope.launch {
            kotlinx.coroutines.delay(delayMs)
            pendingDeleteJobs.remove(medicineId)
            val scheduler = ReminderScheduler(appContext)
            scheduler.cancelMedicineReminders(medicineId)
            com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
                .removeMedicine(appContext, medicineId)
            medicineRepository.deleteMedicine(uid, medicineId)
        }
        pendingDeleteJobs[medicineId] = job
    }

    fun cancelScheduledDelete(medicineId: String) {
        pendingDeleteJobs.remove(medicineId)?.cancel()
    }

    fun deleteMedicine(context: Context, medicineId: String) {
        val uid = currentUserId
        if (uid.isEmpty() || medicineId.isBlank()) return
        pendingDeleteJobs.remove(medicineId)?.cancel()

        viewModelScope.launch {
            val scheduler = ReminderScheduler(context)
            scheduler.cancelMedicineReminders(medicineId)
            com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
                .removeMedicine(context, medicineId)

            medicineRepository.deleteMedicine(uid, medicineId)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}
