package com.example.mayuranddhyeyinternshipproject.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.MedMateApp
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.local.TodayDose
import com.example.mayuranddhyeyinternshipproject.data.model.DoseRecord
import com.example.mayuranddhyeyinternshipproject.data.model.DoseStatus
import com.example.mayuranddhyeyinternshipproject.data.model.Medicine
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.model.UserProfile
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.LowStockAlertPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineStockStatePrefs
import com.example.mayuranddhyeyinternshipproject.data.repository.OutOfStockException
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.widget.WidgetCacheSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Data class representing the UI state of a single scheduled dose on the Home screen.
 */
data class DoseUiState(
    val medicine: Medicine,
    val slot: TimeSlot,
    val scheduledTime: String,
    val isTaken: Boolean,
    val isPendingWrite: Boolean = false,
    val doseRecord: DoseRecord? = null,
    val status: DoseStatus = DoseStatus.PENDING
) {
    val id: String get() = "${medicine.id}_${slot.name}"
}

typealias ScheduledSlotMedicine = DoseUiState

/**
 * One-time UI events emitted by HomeViewModel.
 */
sealed interface HomeUiEvent {
    data class ShowSnackbar(val message: String) : HomeUiEvent
    data class OutOfStockAlert(val medicineName: String) : HomeUiEvent
}

/**
 * Overall UI state for the Home screen.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String = AppLanguageManager.tr("Friend", "मित्र"),
    val userProfile: UserProfile? = null,
    val medicines: List<Medicine> = emptyList(),
    val todayRecords: List<DoseRecord> = emptyList(),
    val slotMedicines: Map<TimeSlot, List<DoseUiState>> = emptyMap(),
    val totalDosesToday: Int = 0,
    val takenDosesToday: Int = 0,
    val pendingDoseIds: Set<String> = emptySet(),
    val lastRecordedStatus: DoseStatus? = null,
    val showFeedbackDialog: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val medicineRepository: MedicineRepository = MedicineRepository(),
    private val historyRepository: HistoryRepository = HistoryRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<HomeUiEvent>()
    val eventFlow: SharedFlow<HomeUiEvent> = _eventFlow.asSharedFlow()

    val currentUserId: String get() = authRepository.getCurrentUserId() ?: ""

    private var loadJob: Job? = null
    private var loadedUid: String? = null
    private var alarmScheduleJob: Job? = null
    private var lastAlarmScheduleKey: Int = 0

    init {
        loadData()
    }

    fun loadData() {
        val uid = currentUserId
        val appContext = MedMateApp.appContext
        if (uid.isEmpty()) {
            loadJob?.cancel()
            loadedUid = null
            _uiState.update { it.copy(isLoading = false) }
            if (appContext != null) {
                viewModelScope.launch {
                    WidgetCacheSyncHelper.clearOnSignOut(appContext)
                }
            }
            return
        }

        // Guard against stacking duplicate Firestore/Room listeners when HomeScreen revisits
        if (loadedUid == uid && loadJob?.isActive == true) {
            return
        }
        loadJob?.cancel()
        loadedUid = uid

        loadJob = viewModelScope.launch {
            val todayForStream = historyRepository.getTodayDateString()
            val widgetTodayFlow = if (appContext != null) {
                MedMateDatabase.getInstance(appContext).widgetDao().observeTodayDoses(todayForStream)
            } else {
                flowOf(emptyList())
            }

            // Observe Firestore profile, medicines, history, plus Room widget cache so offline widget actions reflect immediately in Home
            combine(
                userRepository.getUserProfileStream(uid),
                medicineRepository.getMedicinesStream(uid),
                historyRepository.getHistoryStream(uid),
                widgetTodayFlow
            ) { profile, medicines, historyRecords, cachedWidgetDoses ->
                val name = profile?.fullName?.takeIf { it.isNotBlank() } ?: AppLanguageManager.tr("Friend", "मित्र")

                // Filter today's records in memory for Home
                val today = historyRepository.getTodayDateString()
                val todayRecords = historyRecords.filter { it.date == today }

                val currentPending = _uiState.value.pendingDoseIds

                // Group medicines by time slot
                val slotMap = mutableMapOf<TimeSlot, MutableList<DoseUiState>>()
                TimeSlot.entries.forEach { slotMap[it] = mutableListOf() }

                var totalDoses = 0
                var takenDoses = 0
                val offlineTakenDoseIds = mutableSetOf<String>()

                medicines.forEach { med ->
                    TimeSlot.entries.forEach { slot ->
                        val time = med.getTimeForSlot(slot)
                        if (!time.isNullOrBlank()) {
                            totalDoses++
                            val doseId = "${med.id}_${slot.name}"
                            val roomDoseId = TodayDose.buildId(today, med.id, slot.name)
                            val isPending = currentPending.contains(doseId)

                            // Check if this medicine and slot has been recorded today in Firestore
                            val record = todayRecords.firstOrNull {
                                it.medicineId == med.id && it.slot.equals(slot.name, ignoreCase = true)
                            }
                            val isCachedTaken = cachedWidgetDoses.any {
                                it.id == roomDoseId && it.status == TodayDose.STATUS_TAKEN
                            }
                            if (record == null && isCachedTaken) {
                                offlineTakenDoseIds.add(doseId)
                            }

                            // Consider taken if recorded in Firestore, pending in-app write, or marked taken offline via widget
                            val isTaken = record != null || isPending || isCachedTaken
                            if (isTaken) takenDoses++

                            val status = when {
                                record != null -> DoseStatus.fromString(record.status)
                                isPending -> {
                                    _uiState.value.slotMedicines[slot]
                                        ?.firstOrNull { it.id == doseId }?.status
                                        ?: DoseStatus.ON_TIME
                                }
                                isCachedTaken -> DoseStatus.ON_TIME
                                else -> DoseStatus.PENDING
                            }

                            slotMap[slot]?.add(
                                DoseUiState(
                                    medicine = med,
                                    slot = slot,
                                    scheduledTime = time,
                                    isTaken = isTaken,
                                    isPendingWrite = isPending || (record == null && isCachedTaken),
                                    doseRecord = record,
                                    status = status
                                )
                            )
                        }
                    }
                }

                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        userName = name,
                        userProfile = profile,
                        medicines = medicines,
                        todayRecords = todayRecords,
                        slotMedicines = slotMap,
                        totalDosesToday = totalDoses,
                        takenDosesToday = takenDoses,
                        errorMessage = null
                    )
                }

                if (appContext != null) {
                    MedicineStockStatePrefs.saveMedicineStocks(appContext, medicines)
                    WidgetCacheSyncHelper.syncFromHomeSnapshot(
                        context = appContext,
                        userId = uid,
                        medicines = medicines,
                        todayRecords = todayRecords,
                        optimisticTakenIds = currentPending + offlineTakenDoseIds
                    )
                }
            }.collect()
        }
    }

    /**
     * Marks a dose as taken with immediate optimistic UI update and background Firestore sync.
     * Rolls back safely on failure and emits a one-time snackbar event.
     */
    fun markAsTaken(item: DoseUiState, context: Context? = null) {
        val uid = currentUserId
        if (uid.isEmpty()) return

        val doseId = item.id

        // Prevent duplicate records: if already taken or a write is currently pending, ignore tap
        if (item.isTaken || _uiState.value.pendingDoseIds.contains(doseId)) {
            return
        }

        // Prevent marking a dose as taken when its stock is already 0
        if (item.medicine.stockCount <= 0) {
            viewModelScope.launch {
                _eventFlow.emit(HomeUiEvent.OutOfStockAlert(item.medicine.name))
            }
            return
        }

        // 1. Save previous state of medicines/doses before optimistic update
        val previousSlotMap = _uiState.value.slotMedicines
        val optimisticStock = (item.medicine.stockCount - 1).coerceAtLeast(0)
        val nowTime = historyRepository.getCurrentTimeString()
        val optimisticStatus = historyRepository.evaluateDoseStatus(item.scheduledTime, nowTime)
        val optimisticRecord = DoseRecord(
            id = "temp_$doseId",
            userId = uid,
            medicineId = item.medicine.id,
            medicineName = item.medicine.name,
            dosage = item.medicine.dosage,
            slot = item.slot.name,
            scheduledTime = item.scheduledTime,
            takenTime = nowTime,
            date = historyRepository.getTodayDateString(),
            status = optimisticStatus.name,
            timestamp = System.currentTimeMillis()
        )

        // 2. Update UI state immediately (optimistic update)
        _uiState.update { current ->
            val updatedSlotMap = current.slotMedicines.toMutableMap().mapValues { (_, list) ->
                list.map { slotMed ->
                    when {
                        slotMed.id == doseId -> slotMed.copy(
                            medicine = slotMed.medicine.copy(stockCount = optimisticStock),
                            isTaken = true,
                            isPendingWrite = true,
                            status = optimisticStatus,
                            doseRecord = optimisticRecord
                        )
                        slotMed.medicine.id == item.medicine.id -> slotMed.copy(
                            medicine = slotMed.medicine.copy(stockCount = optimisticStock)
                        )
                        else -> slotMed
                    }
                }
            }
            val newTakenDoses = updatedSlotMap.values.flatten().count { it.isTaken }
            val updatedRecords = listOf(optimisticRecord) + current.todayRecords.filter { it.id != optimisticRecord.id }

            current.copy(
                slotMedicines = updatedSlotMap,
                todayRecords = updatedRecords,
                takenDosesToday = newTakenDoses,
                pendingDoseIds = current.pendingDoseIds + doseId,
                lastRecordedStatus = optimisticStatus,
                showFeedbackDialog = true
            )
        }

        // 3. Atomically write history + decrement stock in Firestore transaction
        viewModelScope.launch {
            val syncContext = (context ?: MedMateApp.appContext)?.applicationContext
            if (syncContext != null) {
                WidgetCacheSyncHelper.syncFromHomeSnapshot(
                    context = syncContext,
                    userId = uid,
                    medicines = _uiState.value.medicines,
                    todayRecords = _uiState.value.todayRecords,
                    optimisticTakenIds = _uiState.value.pendingDoseIds
                )
            }

            val result = historyRepository.recordDoseTakenWithStock(
                userId = uid,
                medicine = item.medicine,
                slot = item.slot,
                scheduledTime = item.scheduledTime
            )

            result.fold(
                onSuccess = { doseResult ->
                    val record = doseResult.record
                    // On success: confirm record and authoritative stockCount; snapshot listener also syncs
                    _uiState.update { current ->
                        val updatedSlotMap = current.slotMedicines.toMutableMap().mapValues { (_, list) ->
                            list.map { slotMed ->
                                when {
                                    slotMed.id == doseId -> slotMed.copy(
                                        medicine = slotMed.medicine.copy(
                                            stockCount = doseResult.updatedStockCount,
                                            refillAt = doseResult.refillAt
                                        ),
                                        isTaken = true,
                                        isPendingWrite = false,
                                        doseRecord = record,
                                        status = DoseStatus.fromString(record.status)
                                    )
                                    slotMed.medicine.id == item.medicine.id -> slotMed.copy(
                                        medicine = slotMed.medicine.copy(
                                            stockCount = doseResult.updatedStockCount,
                                            refillAt = doseResult.refillAt
                                        )
                                    )
                                    else -> slotMed
                                }
                            }
                        }
                        val updatedRecords = listOf(record) + current.todayRecords.filter { it.id != optimisticRecord.id && it.id != record.id }

                        current.copy(
                            slotMedicines = updatedSlotMap,
                            todayRecords = updatedRecords,
                            pendingDoseIds = current.pendingDoseIds - doseId
                        )
                    }

                    if (context != null && doseResult.medicineExists) {
                        LowStockAlertPreferences(context.applicationContext).notifyIfLowStock(
                            medicineId = item.medicine.id,
                            medicineName = item.medicine.name,
                            stockCount = doseResult.updatedStockCount,
                            refillAt = doseResult.refillAt
                        )
                    }
                    if (syncContext != null) {
                        if (doseResult.medicineExists) {
                            MedicineStockStatePrefs.setMedicineStock(
                                syncContext,
                                item.medicine.id,
                                doseResult.updatedStockCount
                            )
                        }
                        WidgetCacheSyncHelper.syncFromHomeSnapshot(
                            context = syncContext,
                            userId = uid,
                            medicines = _uiState.value.medicines,
                            todayRecords = _uiState.value.todayRecords,
                            optimisticTakenIds = _uiState.value.pendingDoseIds
                        )
                    }
                },
                onFailure = { error ->
                    // On failure: restore previous state (both history and stock revert) and emit Snackbar event
                    _uiState.update { current ->
                        val revertedSlotMap = previousSlotMap.mapValues { (_, list) ->
                            list.map { slotMed ->
                                if (slotMed.id == doseId) slotMed.copy(isPendingWrite = false) else slotMed
                            }
                        }
                        val revertedTakenDoses = revertedSlotMap.values.flatten().count { it.isTaken }
                        val revertedRecords = current.todayRecords.filter { it.id != optimisticRecord.id }

                        current.copy(
                            slotMedicines = revertedSlotMap,
                            todayRecords = revertedRecords,
                            takenDosesToday = revertedTakenDoses,
                            pendingDoseIds = current.pendingDoseIds - doseId,
                            showFeedbackDialog = false,
                            lastRecordedStatus = null
                        )
                    }
                    if (syncContext != null) {
                        WidgetCacheSyncHelper.syncFromHomeSnapshot(
                            context = syncContext,
                            userId = uid,
                            medicines = _uiState.value.medicines,
                            todayRecords = _uiState.value.todayRecords,
                            optimisticTakenIds = _uiState.value.pendingDoseIds
                        )
                    }
                    if (error is OutOfStockException) {
                        if (syncContext != null) {
                            MedicineStockStatePrefs.setMedicineStock(syncContext, item.medicine.id, 0)
                        }
                        _eventFlow.emit(HomeUiEvent.OutOfStockAlert(item.medicine.name))
                    } else {
                        val snackbarMsg = if (error.message?.contains("Too many actions", ignoreCase = true) == true ||
                            error.message?.contains("permission", ignoreCase = true) == true ||
                            error.message?.contains("rate", ignoreCase = true) == true
                        ) {
                            AppLanguageManager.tr(
                                "Too many actions today. Please try again later.",
                                "आज बहुत अधिक प्रयास हो चुके हैं। कृपया बाद में पुनः प्रयास करें।"
                            )
                        } else {
                            AppLanguageManager.tr(
                                "Could not save, please try again",
                                "सहेजा नहीं जा सका, कृपया पुनः प्रयास करें"
                            )
                        }
                        _eventFlow.emit(HomeUiEvent.ShowSnackbar(snackbarMsg))
                    }
                }
            )
        }
    }

    fun dismissFeedbackDialog() {
        _uiState.update { it.copy(showFeedbackDialog = false, lastRecordedStatus = null) }
    }

    fun rescheduleAllAlarms(context: Context) {
        val state = _uiState.value
        val appContext = context.applicationContext
        val takenDoseIdsToday = state.slotMedicines.values
            .flatten()
            .filter { it.isTaken }
            .map { it.id }
            .toSet()
        val medicinesSnapshot = state.medicines
        val profileSnapshot = state.userProfile
        val scheduleKey = Triple(
            medicinesSnapshot.map { it.id to it.reminderTimes },
            takenDoseIdsToday,
            profileSnapshot?.defaultTimes
        ).hashCode()
        if (scheduleKey == lastAlarmScheduleKey) return
        lastAlarmScheduleKey = scheduleKey

        alarmScheduleJob?.cancel()
        alarmScheduleJob = viewModelScope.launch(Dispatchers.IO) {
            val scheduler = ReminderScheduler(appContext)
            medicinesSnapshot.forEach { medicine ->
                scheduler.scheduleMedicineReminders(
                    medicine = medicine,
                    takenDoseIdsToday = takenDoseIdsToday,
                    allowImmediateIfCurrentMinute = false
                )
            }
            profileSnapshot?.let { profile ->
                scheduler.scheduleAllWellnessReminders(profile)
            }
        }
    }
}
