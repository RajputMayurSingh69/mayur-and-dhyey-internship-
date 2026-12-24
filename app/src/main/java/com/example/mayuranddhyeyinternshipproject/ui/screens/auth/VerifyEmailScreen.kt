package com.example.mayuranddhyeyinternshipproject.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.LoadingOverlay
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError
import kotlinx.coroutines.delay

/**
 * Screen presented to users whose email address has not yet been verified.
 */
@Composable
fun VerifyEmailScreen(
    authViewModel: AuthViewModel,
    onVerified: () -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    var resendCooldown by remember { mutableIntStateOf(0) }
    val palette = MedMateColors.current

    LaunchedEffect(resendCooldown) {
        if (resendCooldown > 0) {
            delay(1000L)
            resendCooldown -= 1
        }
    }

    LaunchedEffect(uiState.infoMessage) {
        if (uiState.infoMessage != null && resendCooldown == 0) {
            resendCooldown = 60
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess && authViewModel.isEmailVerified()) {
            authViewModel.resetState()
            onVerified()
        }
    }

    EmeraldScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EmeraldIconBox(
                size = 90.dp,
                cornerRadius = 26.dp,
                containerColor = palette.accentSoft,
                borderColor = palette.cardBorder,
                glowColor = palette.buttonGlow.copy(alpha = 0.45f)
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailUnread,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = tr("Verify Your Email", "अपना ईमेल सत्यापित करें"),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tr(
                    "A verification link has been sent to your email address. Please click the link in your email inbox or spam folder, then tap below.",
                    "आपके ईमेल पते पर एक सत्यापन लिंक भेजा गया है। कृपया अपने इनबॉक्स या स्पैम फ़ोल्डर में लिंक पर क्लिक करें, फिर नीचे टैप करें।"
                ),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = palette.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Error banner
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                uiState.errorMessage?.let { error ->
                    val errorText = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                    EmeraldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        containerColor = StatusError.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                        borderColor = errorText.copy(alpha = 0.35f),
                        showGlow = false,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium.copy(color = errorText)
                        )
                    }
                }
            }

            // Info banner
            AnimatedVisibility(visible = uiState.infoMessage != null) {
                uiState.infoMessage?.let { info ->
                    EmeraldCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        containerColor = palette.accentSoft,
                        borderColor = palette.cardBorder,
                        showGlow = false,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // "I have verified" button (navigation handled once by LaunchedEffect on uiState.isSuccess)
            EmeraldPrimaryButton(
                text = tr("I have verified", "मैंने सत्यापित कर लिया है"),
                onClick = {
                    authViewModel.checkEmailVerification()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            // "Resend email" button (cooldown starts only once send succeeds via infoMessage)
            val resendEnabled = resendCooldown == 0 && !uiState.isLoading
            androidx.compose.material3.Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .bouncyPress(
                        pressedScale = 0.96f,
                        enabled = resendEnabled,
                        onClick = { authViewModel.resendVerificationEmail() }
                    ),
                shape = RoundedCornerShape(18.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.cardBorder),
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (resendCooldown > 0) {
                            tr("Resend email in ${resendCooldown}s", "${resendCooldown} सेकंड में ईमेल पुनः भेजें")
                        } else {
                            tr("Resend verification email", "सत्यापन ईमेल पुनः भेजें")
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (resendEnabled) palette.textPrimary else palette.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // "Sign out" button
            TextButton(
                onClick = {
                    authViewModel.signOut()
                    onSignOut()
                }
            ) {
                Text(
                    text = tr("Sign out", "साइन आउट"),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        LoadingOverlay(isLoading = uiState.isLoading)
    }
}
