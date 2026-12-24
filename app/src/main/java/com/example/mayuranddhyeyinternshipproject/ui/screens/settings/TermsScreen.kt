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
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily

@Composable
fun TermsScreen(onNavigateBack: () -> Unit) {
    val palette = MedMateColors.current

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Terms & Conditions", "नियम और शर्तें"),
                    subtitle = tr("Usage rules and medical disclaimer", "उपयोग नियम और चिकित्सीय अस्वीकरण"),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true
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
                StaggeredReveal(index = 0) {
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = tr("1. Medical Advice Disclaimer", "1. चिकित्सीय सलाह अस्वीकरण"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "MedMate is an informational reminder and adherence tracking application designed to help you organize your medicine schedule. MedMate does not provide professional medical advice, clinical diagnosis, or personalized treatment recommendations. Always consult your qualified healthcare provider or doctor regarding medication adjustments, adverse reactions, or clinical queries.",
                            "MedMate एक सूचनात्मक रिमाइंडर और दवाई समय-सारिणी ट्रैकिंग ऐप है जो आपकी दवाइयों को व्यवस्थित रखने में मदद करता है। MedMate पेशेवर चिकित्सीय सलाह, निदान या व्यक्तिगत उपचार सुझाव नहीं देता। दवाइयों में बदलाव, दुष्प्रभाव या किसी भी चिकित्सीय प्रश्न के लिए हमेशा अपने योग्य डॉक्टर से सलाह लें।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }
                }

                StaggeredReveal(index = 1) {
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = tr("2. User Responsibility", "2. उपयोगकर्ता की ज़िम्मेदारी"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "You are responsible for entering accurate medicine names, dosages, and reminder times in accordance with your physician's prescriptions. While MedMate delivers timely exact alarms and notifications, device power states (e.g. Doze mode, manufacturer battery optimizations) may influence notification delivery if permissions are revoked.",
                            "अपने डॉक्टर के पर्चे के अनुसार सही दवाई का नाम, खुराक और रिमाइंडर समय दर्ज करने की ज़िम्मेदारी आपकी है। यद्यपि MedMate समय पर अलार्म और सूचनाएं देता है, यदि अनुमतियां बंद हों तो फ़ोन की बैटरी सेटिंग्स सूचना डिलीवरी को प्रभावित कर सकती हैं।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }
                }

                StaggeredReveal(index = 2) {
                EmeraldCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = tr("3. Emergency Situations", "3. आपातकालीन स्थितियां"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "In the event of a medical emergency, acute symptoms, or accidental overdose, immediately contact local emergency services or visit the nearest emergency medical facility.",
                            "किसी भी चिकित्सीय आपात स्थिति, गंभीर लक्षण या गलती से अधिक खुराक लेने पर तुरंत स्थानीय आपातकालीन सेवाओं से संपर्क करें या नज़दीकी अस्पताल जाएं।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = palette.textPrimary
                    )
                }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
