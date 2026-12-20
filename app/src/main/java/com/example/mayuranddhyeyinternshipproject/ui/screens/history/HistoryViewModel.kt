package com.example.mayuranddhyeyinternshipproject.ui.screens.history

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class HistoryDateFilter(val label: String, val labelHi: String) {
    ALL("All Time", "सभी समय"),
    TODAY("Today", "आज"),
    LAST_7_DAYS("Last 7 Days", "पिछले 7 दिन"),
    LAST_30_DAYS("Last 30 Days", "पिछले 30 दिन");

    fun localizedLabel(): String = AppLanguageManager.tr(label, labelHi)
}

sealed interface HistoryUiEvent {
    data class ReportSaved(val report: SavedPdfReport) : HistoryUiEvent
    data class ReportError(val message: String) : HistoryUiEvent
}

data class HistoryUiState(
    val isLoading: Boolean = true,
    val allRecords: List<DoseRecord> = emptyList(),
    val filteredRecords: List<DoseRecord> = emptyList(),
    val availableMedicines: List<String> = emptyList(),
    val selectedMedicineFilter: String = "All",
    val selectedDateFilter: HistoryDateFilter = HistoryDateFilter.ALL,
    val isGeneratingReport: Boolean = false,
    val lastGeneratedReport: SavedPdfReport? = null
)

class HistoryViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val historyRepository: HistoryRepository = HistoryRepository(),
    private val medicineRepository: MedicineRepository = MedicineRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<HistoryUiEvent>()
    val eventFlow: SharedFlow<HistoryUiEvent> = _eventFlow.asSharedFlow()

    private var loadJob: Job? = null
    private var loadedUid: String? = null

    init {
        loadHistory()
    }

    fun loadHistory() {
        val uid = authRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            loadJob?.cancel()
            loadedUid = null
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        // Prevent cancelling & re-attaching Firestore listener mid-transition on tab revisit
        if (loadedUid == uid && loadJob?.isActive == true) {
            return
        }
        loadJob?.cancel()
        loadedUid = uid
        loadJob = viewModelScope.launch {
            historyRepository.getHistoryStream(uid).collect { records ->
                val medNames = listOf("All") + records.map { it.medicineName }.distinct().sorted()
                _uiState.update { state ->
                    val filtered = applyFilters(records, state.selectedMedicineFilter, state.selectedDateFilter)
                    state.copy(
                        isLoading = false,
                        allRecords = records,
                        filteredRecords = filtered,
                        availableMedicines = medNames
                    )
                }
            }
        }
    }

    fun generateDoctorReportPdf(context: Context, rangeDays: Int) {
        if (_uiState.value.isGeneratingReport) return
        val uid = authRepository.getCurrentUserId()
        if (uid.isNullOrBlank()) {
            viewModelScope.launch {
                _eventFlow.emit(
                    HistoryUiEvent.ReportError(
                        AppLanguageManager.tr(
                            "Please sign in to export your report.",
                            "अपनी रिपोर्ट एक्सपोर्ट करने के लिए कृपया साइन इन करें।"
                        )
                    )
                )
            }
            return
        }

        val appContext = context.applicationContext
        _uiState.update { it.copy(isGeneratingReport = true) }

        viewModelScope.launch {
            try {
                val saved = withContext(Dispatchers.IO) {
                    val userProfile = userRepository.getUserProfile(uid)
                    val medicines = medicineRepository.getMedicinesStream(uid).first()
                    val records = _uiState.value.allRecords.ifEmpty {
                        historyRepository.getHistoryStream(uid).first()
                    }
                    val reportData = DoctorPdfReportGenerator.buildReportData(
                        userProfile = userProfile,
                        medicines = medicines,
                        records = records,
                        rangeDays = rangeDays
                    )
                    DoctorPdfReportGenerator.generateAndSaveReport(appContext, reportData)
                }
                _uiState.update { it.copy(isGeneratingReport = false, lastGeneratedReport = saved) }
                _eventFlow.emit(HistoryUiEvent.ReportSaved(saved))
            } catch (_: Exception) {
                _uiState.update { it.copy(isGeneratingReport = false) }
                _eventFlow.emit(
                    HistoryUiEvent.ReportError(
                        AppLanguageManager.tr(
                            "Failed to generate report. Please try again.",
                            "रिपोर्ट बनाने में विफल रहा। कृपया पुनः प्रयास करें।"
                        )
                    )
                )
            }
        }
    }

    fun setMedicineFilter(medicine: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.allRecords, medicine, state.selectedDateFilter)
            state.copy(
                selectedMedicineFilter = medicine,
                filteredRecords = filtered
            )
        }
    }

    fun setDateFilter(filter: HistoryDateFilter) {
        _uiState.update { state ->
            val filtered = applyFilters(state.allRecords, state.selectedMedicineFilter, filter)
            state.copy(
                selectedDateFilter = filter,
                filteredRecords = filtered
            )
        }
    }

    private fun applyFilters(
        records: List<DoseRecord>,
        medicineFilter: String,
        dateFilter: HistoryDateFilter
    ): List<DoseRecord> {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val cal = Calendar.getInstance()

        return records.filter { record ->
            val matchesMed = medicineFilter == "All" || record.medicineName.equals(medicineFilter, ignoreCase = true)
            val matchesDate = when (dateFilter) {
                HistoryDateFilter.ALL -> true
                HistoryDateFilter.TODAY -> record.date == todayStr
                HistoryDateFilter.LAST_7_DAYS -> {
                    val daysAgo7 = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
                    record.timestamp >= daysAgo7.timeInMillis
                }
                HistoryDateFilter.LAST_30_DAYS -> {
                    val daysAgo30 = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -30) }
                    record.timestamp >= daysAgo30.timeInMillis
                }
            }
            matchesMed && matchesDate
        }
    }
}
