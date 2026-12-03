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
fun TermsScreen(onNavigateBack: () -> Unit) {
    val palette = MedMateColors.current

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = "Terms & Conditions",
                    subtitle = "Usage rules and medical disclaimer",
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
                        text = "1. Medical Advice Disclaimer",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "MedMate is an informational reminder and adherence tracking application designed to help you organize your medicine schedule. MedMate does not provide professional medical advice, clinical diagnosis, or personalized treatment recommendations. Always consult your qualified healthcare provider or doctor regarding medication adjustments, adverse reactions, or clinical queries.",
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
                        text = "2. User Responsibility",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You are responsible for entering accurate medicine names, dosages, and reminder times in accordance with your physician's prescriptions. While MedMate delivers timely exact alarms and notifications, device power states (e.g. Doze mode, manufacturer battery optimizations) may influence notification delivery if permissions are revoked.",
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
                        text = "3. Emergency Situations",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "In the event of a medical emergency, acute symptoms, or accidental overdose, immediately contact local emergency services or visit the nearest emergency medical facility.",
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
