package com.example.mayuranddhyeyinternshipproject.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily

@Composable
fun PrivacyPolicyScreen(onNavigateBack: () -> Unit) {
    val palette = MedMateColors.current

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = "Privacy Policy",
                    subtitle = "Health data protection & security standards",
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
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "1. Health Data Protection",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "MedMate treats all medication schedules, intake history, and user health profile details as highly confidential personal health data. Your health records are governed strictly under user-isolated Cloud Firestore Security Rules, ensuring that only you (the authenticated account holder) can read or write your medical records.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }

                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "2. Encryption & Local Security",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Local device preferences are encrypted using Android EncryptedSharedPreferences (AES-256 GCM). All network communication is restricted to HTTPS protocols with cleartext traffic disabled. MedMate never logs sensitive personal identifiers (such as phone numbers, dates of birth, or prescription names) in device diagnostic logs.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }

                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = "3. Location Information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Location access is requested solely to assist in identifying nearby pharmacies and medical facilities. Your real-time location is never sold, shared with third parties, or stored on external servers.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
