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
fun PrivacyPolicyScreen(onNavigateBack: () -> Unit) {
    val palette = MedMateColors.current

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Privacy Policy", "गोपनीयता नीति"),
                    subtitle = tr("Health data protection & security standards", "स्वास्थ्य डेटा सुरक्षा और गोपनीयता मानक"),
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
                        text = tr("1. Health Data Protection", "1. स्वास्थ्य डेटा सुरक्षा"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "MedMate treats all medication schedules, intake history, and user health profile details as highly confidential personal health data. Your health records are governed strictly under user-isolated Cloud Firestore Security Rules, ensuring that only you (the authenticated account holder) can read or write your medical records.",
                            "MedMate आपकी सभी दवाइयों की समय-सारिणी, इतिहास और स्वास्थ्य प्रोफ़ाइल विवरण को अत्यंत गोपनीय व्यक्तिगत स्वास्थ्य डेटा मानता है। आपका डेटा सख्त सुरक्षा नियमों के तहत केवल आपके खाते के लिए सुरक्षित रहता है।"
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
                        text = tr("2. Encryption & Local Security", "2. एन्क्रिप्शन और स्थानीय सुरक्षा"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "Local device preferences are encrypted using Android EncryptedSharedPreferences (AES-256 GCM). All network communication is restricted to HTTPS protocols with cleartext traffic disabled. MedMate never logs sensitive personal identifiers (such as phone numbers, dates of birth, or prescription names) in device diagnostic logs.",
                            "फ़ोन की स्थानीय सेटिंग्स सुरक्षित रूप से एन्क्रिप्टेड रहती हैं। सभी नेटवर्क संचार केवल सुरक्षित HTTPS के माध्यम से होता है और कोई भी संवेदनशील व्यक्तिगत विवरण लॉग नहीं किया जाता।"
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
                        text = tr("3. Location Information", "3. स्थान (लोकेशन) जानकारी"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            "Location access is requested solely to assist in identifying nearby pharmacies and medical facilities. Your real-time location is never sold, shared with third parties, or stored on external servers.",
                            "स्थान की अनुमति केवल नज़दीकी मेडिकल स्टोर और स्वास्थ्य केंद्र खोजने के लिए मांगी जाती है। आपका स्थान कभी भी किसी तीसरे पक्ष के साथ साझा नहीं किया जाता।"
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
