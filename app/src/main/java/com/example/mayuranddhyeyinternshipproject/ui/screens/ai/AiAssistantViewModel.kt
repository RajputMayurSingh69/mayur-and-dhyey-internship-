package com.example.mayuranddhyeyinternshipproject.ui.screens.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.MedMateApp
import com.example.mayuranddhyeyinternshipproject.data.local.AiChatDao
import com.example.mayuranddhyeyinternshipproject.data.local.AiChatMessageEntity
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.model.AiScanResultParser
import com.example.mayuranddhyeyinternshipproject.data.model.ScannedMedicineDraft
import com.example.mayuranddhyeyinternshipproject.data.repository.AiAssistantRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedMateAiContextSnapshot
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.WellnessRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AiChatMessageUi(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val scannedDraft: ScannedMedicineDraft? = null,
    val hasImageAttachment: Boolean = false,
    val isError: Boolean = false,
    val createdAt: Long = 0L
)

data class AiAssistantUiState(
    val messages: List<AiChatMessageUi> = emptyList(),
    val isSending: Boolean = false,
    val pendingScanBitmap: Bitmap? = null,
    val isDecodingImage: Boolean = false,
    val errorMessage: String? = null
)

class AiAssistantViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val medicineRepository: MedicineRepository = MedicineRepository(),
    private val historyRepository: HistoryRepository = HistoryRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val wellnessRepository: WellnessRepository = WellnessRepository(),
    private val aiRepository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private val currentUserId: String
        get() = authRepository.getCurrentUserId()?.takeIf { it.isNotBlank() } ?: "guest"

    private val aiChatDao: AiChatDao? by lazy {
        MedMateApp.appContext?.let { MedMateDatabase.getInstance(it).aiChatDao() }
    }

    private var contextSnapshot = MedMateAiContextSnapshot()

    init {
        observeChatHistory()
        observeUserContext()
    }

    private fun observeChatHistory() {
        val dao = aiChatDao ?: return
        val uid = currentUserId
        viewModelScope.launch {
            dao.observeMessages(uid)
                .catch { /* Keep UI stable if DB read fails */ }
                .collect { entities ->
                    val mapped = entities.map { entity ->
                        AiChatMessageUi(
                            id = entity.id,
                            isUser = entity.role == AiChatMessageEntity.ROLE_USER,
                            text = entity.text,
                            scannedDraft = AiScanResultParser.decodeDraft(entity.scannedMedicineJson),
                            hasImageAttachment = entity.hasImageAttachment,
                            isError = entity.isError,
                            createdAt = entity.createdAt
                        )
                    }
                    _uiState.update { it.copy(messages = mapped) }
                }
        }
    }

    private fun observeUserContext() {
        val uid = authRepository.getCurrentUserId().orEmpty()
        if (uid.isBlank()) return

        viewModelScope.launch {
            userRepository.getUserProfileStream(uid)
                .catch { }
                .collect { profile ->
                    contextSnapshot = contextSnapshot.copy(userProfile = profile)
                }
        }
        viewModelScope.launch {
            medicineRepository.getMedicinesStream(uid)
                .catch { }
                .collect { meds ->
                    contextSnapshot = contextSnapshot.copy(medicines = meds)
                }
        }
        viewModelScope.launch {
            historyRepository.getHistoryStream(uid)
                .catch { }
                .collect { records ->
                    val today = historyRepository.getTodayDateString()
                    contextSnapshot = contextSnapshot.copy(
                        todayRecords = records.filter { it.date == today }
                    )
                }
        }
        viewModelScope.launch {
            wellnessRepository.getWellnessLogsStream(uid)
                .catch { }
                .collect { logs ->
                    contextSnapshot = contextSnapshot.copy(wellnessLogs = logs)
                }
        }
    }

    fun attachImageFromUri(context: Context, uri: Uri) {
        _uiState.update { it.copy(isDecodingImage = true, errorMessage = null) }
        viewModelScope.launch {
            val decoded = decodeBitmapSafely(context.applicationContext, uri)
            if (decoded != null) {
                _uiState.update {
                    it.copy(
                        pendingScanBitmap = decoded,
                        isDecodingImage = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isDecodingImage = false,
                        errorMessage = AppLanguageManager.tr(
                            "Could not load the selected image. Please try another photo.",
                            "चयनित फोटो लोड नहीं हो सकी। कृपया दूसरी फोटो चुनें।"
                        )
                    )
                }
            }
        }
    }

    fun clearPendingImage() {
        _uiState.update { it.copy(pendingScanBitmap = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun reportError(message: String) {
        if (message.isBlank()) return
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun sendMessage(rawPrompt: String) {
        val currentState = _uiState.value
        if (currentState.isSending) return

        val attachedBitmap = currentState.pendingScanBitmap
        val trimmedPrompt = rawPrompt.trim()
        if (trimmedPrompt.isBlank() && attachedBitmap == null) return

        val language = AppLanguageManager.currentLanguage
        val displayUserText = if (trimmedPrompt.isNotBlank()) {
            trimmedPrompt
        } else {
            AppLanguageManager.tr(
                "Scan this medicine strip or prescription",
                "इस दवाई की स्ट्रिप या प्रिस्क्रिप्शन को स्कैन करें"
            )
        }

        val uid = currentUserId
        val dao = aiChatDao

        _uiState.update {
            it.copy(
                isSending = true,
                pendingScanBitmap = null,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val recentHistory = dao?.getRecentMessages(uid, limit = 10)?.reversed().orEmpty()

                dao?.insertMessage(
                    AiChatMessageEntity(
                        userId = uid,
                        role = AiChatMessageEntity.ROLE_USER,
                        text = displayUserText,
                        hasImageAttachment = attachedBitmap != null,
                        createdAt = System.currentTimeMillis()
                    )
                )

                val result = if (attachedBitmap != null) {
                    aiRepository.scanMedicineOrPrescription(
                        bitmap = attachedBitmap,
                        userPrompt = trimmedPrompt,
                        snapshot = contextSnapshot,
                        language = language
                    )
                } else {
                    aiRepository.sendTextMessage(
                        userPrompt = trimmedPrompt,
                        snapshot = contextSnapshot,
                        recentHistory = recentHistory,
                        language = language
                    )
                }

                result.fold(
                    onSuccess = { parsed ->
                        val encodedDraft = AiScanResultParser.encodeDraft(parsed.scannedDraft)
                        val replyText = parsed.displayText.ifBlank {
                            AppLanguageManager.tr(
                                "Medicine details extracted. Review the card below to add it.",
                                "दवाई की जानकारी निकाल ली गई है। जोड़ने के लिए नीचे दिया गया कार्ड देखें।"
                            )
                        }
                        dao?.insertMessage(
                            AiChatMessageEntity(
                                userId = uid,
                                role = AiChatMessageEntity.ROLE_ASSISTANT,
                                text = replyText,
                                scannedMedicineJson = encodedDraft,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                    },
                    onFailure = { error ->
                        val friendlyMsg = error.message ?: AppLanguageManager.tr(
                            "Unable to reach MedMate AI right now.",
                            "अभी MedMate AI से संपर्क नहीं हो पा रहा है।"
                        )
                        dao?.insertMessage(
                            AiChatMessageEntity(
                                userId = uid,
                                role = AiChatMessageEntity.ROLE_ASSISTANT,
                                text = friendlyMsg,
                                isError = true,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        _uiState.update { it.copy(errorMessage = friendlyMsg) }
                    }
                )
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    fun clearChatHistory() {
        val dao = aiChatDao ?: return
        val uid = currentUserId
        viewModelScope.launch {
            dao.clearMessages(uid)
        }
    }

    private suspend fun decodeBitmapSafely(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val maxEdge = maxOf(info.size.width, info.size.height)
                    if (maxEdge > 1440) {
                        val scale = 1440f / maxEdge.toFloat()
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                var sampleSize = 1
                val maxEdge = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                while (maxEdge / sampleSize > 1440) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
