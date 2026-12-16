package com.example.mayuranddhyeyinternshipproject.ui.screens.feedback

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackErrorType
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackQuotaPolicy
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackSubmitResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedbackUiState(
    val message: String = "",
    val isSending: Boolean = false,
    val showSuccessDialog: Boolean = false,
    val errorType: FeedbackErrorType? = null
)

class FeedbackViewModel(
    private val repository: FeedbackRepository = FeedbackRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    fun onMessageChanged(newValue: String) {
        val bounded = if (newValue.length <= FeedbackQuotaPolicy.MAX_FEEDBACK_CHARS) {
            newValue
        } else {
            newValue.take(FeedbackQuotaPolicy.MAX_FEEDBACK_CHARS)
        }
        _uiState.update {
            it.copy(
                message = bounded,
                errorType = null
            )
        }
    }

    fun sendFeedback(context: Context) {
        val current = _uiState.value
        if (current.isSending) return
        if (current.message.trim().isEmpty()) {
            _uiState.update { it.copy(errorType = FeedbackErrorType.EMPTY_MESSAGE) }
            return
        }

        _uiState.update { it.copy(isSending = true, errorType = null) }
        val appContext = context.applicationContext

        viewModelScope.launch {
            when (val result = repository.submitFeedback(appContext, current.message)) {
                is FeedbackSubmitResult.Success -> {
                    _uiState.update {
                        it.copy(
                            message = "",
                            isSending = false,
                            showSuccessDialog = true,
                            errorType = null
                        )
                    }
                }
                is FeedbackSubmitResult.ValidationOrSendError -> {
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            errorType = result.type
                        )
                    }
                }
            }
        }
    }

    fun dismissSuccessDialog() {
        _uiState.update { it.copy(showSuccessDialog = false) }
    }
}
