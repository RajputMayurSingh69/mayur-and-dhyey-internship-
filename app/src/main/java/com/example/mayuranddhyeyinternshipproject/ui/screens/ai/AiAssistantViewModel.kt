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
import com.example.mayuranddhyeyinternshipproject.data.repository.AiDailyQuotaPolicy
import com.example.mayuranddhyeyinternshipproject.data.repository.AiDailyQuotaRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.AiDailyUsageRecord
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaCommitResult
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaLevel
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaStatus
import com.example.mayuranddhyeyinternshipproject.data.repository.AiQuotaSyncError
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.HistoryRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedMateAiContextSnapshot
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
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
    val isSyncingQuota: Boolean = false,
    val quotaSyncError: AiQuotaSyncError? = null,
    val pendingScanBitmap: Bitmap? = null,
    val isDecodingImage: Boolean = false,
    val errorMessage: String? = null,
    val quotaStatus: AiQuotaStatus = AiDailyQuotaPolicy.evaluate(AiDailyUsageRecord())
)

class AiAssistantViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val medicineRepository: MedicineRepository = MedicineRepository(),
    private val historyRepository: HistoryRepository = HistoryRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val wellnessRepository: WellnessRepository = WellnessRepository(),
    private val aiRepository: AiAssistantRepository = AiAssistantRepository(),
    private val aiQuotaRepository: AiDailyQuotaRepository = AiDailyQuotaRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private val currentUserId: String
        get() = authRepository.getCurrentUserId()?.takeIf { it.isNotBlank() } ?: "guest"

    private val aiChatDao: AiChatDao? by lazy {
        MedMateApp.appContext?.let { MedMateDatabase.getInstance(it).aiChatDao() }
    }

    private val securityPreferences: SecurityPreferences? by lazy {
        MedMateApp.appContext?.let { SecurityPreferences(it) }
    }

    private var contextSnapshot = MedMateAiContextSnapshot()

    init {
        refreshQuotaStatus()
        syncAndObserveCloudQuota()
        observeChatHistory()
        observeUserContext()
    }

    private fun refreshQuotaStatus() {
        val record = securityPreferences?.getAiDailyUsage(currentUserId) ?: AiDailyUsageRecord()
        _uiState.update { it.copy(quotaStatus = AiDailyQuotaPolicy.evaluate(record)) }
    }

    private fun syncAndObserveCloudQuota() {
        val uid = authRepository.getCurrentUserId()?.takeIf { it.isNotBlank() } ?: return
        val localRecord = securityPreferences?.getAiDailyUsage(uid) ?: AiDailyUsageRecord()
        val todayKey = AiDailyQuotaPolicy.dayKeyFor()
        if (localRecord.dayKey != todayKey) {
            _uiState.update { it.copy(isSyncingQuota = true) }
        }

        viewModelScope.launch {
            try {
                syncQuotaWithServer(uid)
            } finally {
                _uiState.update { it.copy(isSyncingQuota = false) }
            }
        }

        viewModelScope.launch {
            aiQuotaRepository.observeQuota(uid)
                .catch { }
                .collect { remote ->
                    if (remote != null) {
                        val latestLocal = securityPreferences?.getAiDailyUsage(uid) ?: AiDailyUsageRecord()
                        val merged = AiDailyQuotaPolicy.merge(remote, latestLocal)
                        securityPreferences?.saveAiDailyUsage(uid, merged)
                        _uiState.update {
                            it.copy(
                                quotaStatus = AiDailyQuotaPolicy.evaluate(merged),
                                isSyncingQuota = false,
                                quotaSyncError = null
                            )
                        }
                    }
                }
        }
    }

    private suspend fun syncQuotaWithServer(uid: String): AiDailyUsageRecord {
        val localRecord = securityPreferences?.getAiDailyUsage(uid) ?: AiDailyUsageRecord()
        if (uid.isBlank() || uid == "guest") return localRecord
        val serverResult = aiQuotaRepository.fetchServerQuota(uid)
        val remote = serverResult.getOrNull()
        val merged = if (serverResult.isSuccess) {
            val combined = AiDailyQuotaPolicy.merge(remote ?: AiDailyUsageRecord(), localRecord)
            securityPreferences?.saveAiDailyUsage(uid, combined)
            var pushError: AiQuotaSyncError? = null
            if (AiDailyQuotaPolicy.isHigherUsageForToday(localRecord, remote)) {
                val pushResult = aiQuotaRepository.pushLocalIfHigher(uid, localRecord)
                if (pushResult.isFailure) {
                    pushError = AiDailyQuotaRepository.classifyError(pushResult.exceptionOrNull())
                }
            }
            _uiState.update {
                it.copy(
                    quotaStatus = AiDailyQuotaPolicy.evaluate(combined),
                    quotaSyncError = pushError
                )
            }
            combined
        } else {
            val err = AiDailyQuotaRepository.classifyError(serverResult.exceptionOrNull())
            _uiState.update { it.copy(quotaSyncError = err) }
            localRecord
        }
        return merged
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
        val appContext = context.applicationContext
        viewModelScope.launch {
            val decoded = decodeBitmapSafely(appContext, uri)
            cleanupTempScanCache(appContext)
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

    fun updatePendingImage(editedBitmap: Bitmap) {
        _uiState.update { it.copy(pendingScanBitmap = editedBitmap) }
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
        if (currentState.isSending || currentState.isSyncingQuota) return

        val attachedBitmap = currentState.pendingScanBitmap
        val trimmedPrompt = rawPrompt.trim()
        if (trimmedPrompt.isBlank() && attachedBitmap == null) return

        val uid = currentUserId
        val dao = aiChatDao
        val language = AppLanguageManager.currentLanguage
        val displayUserText = if (trimmedPrompt.isNotBlank()) {
            trimmedPrompt
        } else {
            AppLanguageManager.tr(
                "Scan this medicine strip or prescription",
                "इस दवाई की स्ट्रिप या प्रिस्क्रिप्शन को स्कैन करें"
            )
        }

        _uiState.update {
            it.copy(
                isSending = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                // Always verify authoritative cloud quota on the server before calling Gemini
                // so uninstall/reinstall or cleared app data cannot bypass the daily limit.
                val currentRecord = syncQuotaWithServer(uid)
                val preflightQuota = AiDailyQuotaPolicy.evaluate(currentRecord)
                if (!preflightQuota.canSend) {
                    val exhaustedMsg = AppLanguageManager.tr(
                        "Daily AI quota reached (${preflightQuota.requestLimit} requests / ${preflightQuota.tokenLimit} tokens used today). Your quota resets tomorrow.",
                        "आज की दैनिक AI सीमा पूरी हो गई है (${preflightQuota.requestLimit} प्रश्न / ${preflightQuota.tokenLimit} टोकन)। आपका कोटा कल रीसेट होगा।"
                    )
                    _uiState.update { it.copy(quotaStatus = preflightQuota, errorMessage = exhaustedMsg) }
                    dao?.insertMessage(
                        AiChatMessageEntity(
                            userId = uid,
                            role = AiChatMessageEntity.ROLE_ASSISTANT,
                            text = exhaustedMsg,
                            isError = true,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                    return@launch
                }

                _uiState.update { it.copy(pendingScanBitmap = null) }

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

                        val commitOutcome = aiQuotaRepository.commitUsageSuccess(
                            userId = uid,
                            localFallback = currentRecord,
                            tokensConsumed = parsed.tokensUsed
                        )
                        val commitSyncError = if (commitOutcome.isFailure) {
                            AiDailyQuotaRepository.classifyError(commitOutcome.exceptionOrNull())
                        } else {
                            null
                        }
                        val commitResult = commitOutcome.getOrElse {
                            var localNext = AiDailyQuotaPolicy.recordSuccess(
                                record = currentRecord,
                                tokensConsumed = parsed.tokensUsed
                            )
                            val localStatus = AiDailyQuotaPolicy.evaluate(localNext)
                            val warn = (localStatus.level == AiQuotaLevel.LOW || localStatus.level == AiQuotaLevel.EXHAUSTED) &&
                                !localNext.lowWarningShownForDay
                            if (warn) {
                                localNext = AiDailyQuotaPolicy.markLowWarningShown(localNext)
                            }
                            AiQuotaCommitResult(
                                record = localNext,
                                shouldShowLowWarning = warn
                            )
                        }

                        val updatedRecord = commitResult.record
                        val updatedQuota = AiDailyQuotaPolicy.evaluate(updatedRecord)
                        if (commitResult.shouldShowLowWarning) {
                            val warningMsg = if (updatedQuota.level == AiQuotaLevel.EXHAUSTED) {
                                if (language == AppLanguage.HINDI) {
                                    "⚠️ आज की दैनिक AI टोकन सीमा समाप्त हो गई है। अब आप कल फिर से AI का उपयोग कर पाएंगे।"
                                } else {
                                    "⚠️ Daily AI token limit reached for today. Your quota will reset tomorrow."
                                }
                            } else {
                                if (language == AppLanguage.HINDI) {
                                    "⚠️ कम AI कोटा चेतावनी: आज के लिए केवल ${updatedQuota.requestsRemaining}/${updatedQuota.requestLimit} प्रश्न (${updatedQuota.tokensRemaining} टोकन) शेष हैं। कृपया ज़रूरी दवा/स्कैन सवाल ही पूछें।"
                                } else {
                                    "⚠️ Low Daily AI Quota Warning: Only ${updatedQuota.requestsRemaining}/${updatedQuota.requestLimit} requests (${updatedQuota.tokensRemaining} tokens) left today. Please use remaining quota carefully."
                                }
                            }
                            dao?.insertMessage(
                                AiChatMessageEntity(
                                    userId = uid,
                                    role = AiChatMessageEntity.ROLE_ASSISTANT,
                                    text = warningMsg,
                                    createdAt = System.currentTimeMillis() + 1L
                                )
                            )
                        }
                        securityPreferences?.saveAiDailyUsage(uid, updatedRecord)
                        _uiState.update {
                            it.copy(
                                quotaStatus = updatedQuota,
                                quotaSyncError = commitSyncError
                            )
                        }
                    },
                    onFailure = { error ->
                        val msgLower = (error.message ?: "").lowercase()
                        if (msgLower.contains("rate limit") || msgLower.contains("quota") || msgLower.contains("429")) {
                            val exhaustedOutcome = aiQuotaRepository.commitExhausted(uid, currentRecord)
                            val exhaustedSyncError = if (exhaustedOutcome.isFailure) {
                                AiDailyQuotaRepository.classifyError(exhaustedOutcome.exceptionOrNull())
                            } else {
                                null
                            }
                            val exhaustedRecord = exhaustedOutcome
                                .getOrElse { AiDailyQuotaPolicy.markExhausted(currentRecord) }
                            securityPreferences?.saveAiDailyUsage(uid, exhaustedRecord)
                            _uiState.update {
                                it.copy(
                                    quotaStatus = AiDailyQuotaPolicy.evaluate(exhaustedRecord),
                                    quotaSyncError = exhaustedSyncError
                                )
                            }
                        }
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

    private suspend fun cleanupTempScanCache(context: Context) = withContext(Dispatchers.IO) {
        try {
            val dir = java.io.File(context.cacheDir, "ai_scans")
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) {}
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
