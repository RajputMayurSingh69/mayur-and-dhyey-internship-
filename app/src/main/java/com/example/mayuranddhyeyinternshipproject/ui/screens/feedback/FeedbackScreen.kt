package com.example.mayuranddhyeyinternshipproject.ui.screens.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mayuranddhyeyinternshipproject.R
import com.example.mayuranddhyeyinternshipproject.data.repository.FeedbackErrorType
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPillButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun FeedbackScreen(
    onNavigateBack: () -> Unit,
    onFeedbackSubmitted: () -> Unit,
    viewModel: FeedbackViewModel = viewModel()
) {
    val palette = MedMateColors.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissSuccessDialog()
                onFeedbackSubmitted()
            },
            title = {
                Text(
                    text = stringResource(R.string.feedback_card_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.feedback_success_title),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    ),
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissSuccessDialog()
                        onFeedbackSubmitted()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.feedback_ok_button),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            },
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.inputBackground,
        unfocusedContainerColor = palette.inputBackground,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.cardBorder,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedPlaceholderColor = palette.textMuted,
        unfocusedPlaceholderColor = palette.textMuted,
        cursorColor = palette.accent
    )

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = stringResource(R.string.feedback_screen_heading),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevated = true,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.feedback_privacy_note),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 23.sp
                        ),
                        color = palette.textSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.message,
                        onValueChange = { viewModel.onMessageChanged(it) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.feedback_input_placeholder),
                                fontSize = 16.sp
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 23.sp
                        ),
                        minLines = 5,
                        maxLines = 8,
                        enabled = !uiState.isSending,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(
                            R.string.feedback_counter_format,
                            uiState.message.length
                        ),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = palette.textSecondary,
                        modifier = Modifier.align(Alignment.End)
                    )

                    val errorType = uiState.errorType
                    if (errorType != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val errorText = when (errorType) {
                            FeedbackErrorType.EMPTY_MESSAGE ->
                                stringResource(R.string.feedback_empty_error)
                            FeedbackErrorType.DAILY_LIMIT_REACHED ->
                                stringResource(R.string.feedback_daily_limit_error)
                            FeedbackErrorType.SEND_FAILED ->
                                stringResource(R.string.feedback_send_failed_error)
                        }
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    EmeraldPillButton(
                        text = stringResource(R.string.feedback_send_button),
                        onClick = { viewModel.sendFeedback(context) },
                        enabled = uiState.message.isNotEmpty() && !uiState.isSending,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
