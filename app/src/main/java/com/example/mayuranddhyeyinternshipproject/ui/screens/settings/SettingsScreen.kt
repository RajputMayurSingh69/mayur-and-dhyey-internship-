package com.example.mayuranddhyeyinternshipproject.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.AppSwitch
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldIconBox
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.ScreenRevealItem
import com.example.mayuranddhyeyinternshipproject.ui.motion.RadarPulseRings
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily
import com.example.mayuranddhyeyinternshipproject.ui.theme.StatusError

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isEyeComfortEnabled: Boolean = false,
    onToggleEyeComfort: (Boolean) -> Unit = {},
    isScreenPrivacy: Boolean = false,
    onToggleScreenPrivacy: (Boolean) -> Unit = {},
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val palette = MedMateColors.current
    val displayName = remember {
        SecurityPreferences(context).cachedUserName?.takeIf { it.isNotBlank() }
            ?: AppLanguageManager.tr("MedMate User", "MedMate उपयोगकर्ता")
    }
    val initials = remember(displayName) {
        displayName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "MM" }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = {
                Text(
                    text = tr("Languages", "भाषाएं"),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        AppLanguage.ENGLISH to "English",
                        AppLanguage.HINDI to "हिन्दी"
                    ).forEach { (lang, label) ->
                        val isSelected = currentLanguage == lang
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) palette.accentSoft else Color.Transparent)
                                .clickable {
                                    showLanguageDialog = false
                                    onSelectLanguage(lang)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) palette.accent else palette.textPrimary
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { showLanguageDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Close", "बंद करें"), color = palette.textPrimary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = tr("Sign Out", "साइन आउट"),
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = tr(
                        "Are you sure you want to sign out from MedMate?",
                        "क्या आप वाकई MedMate से साइन आउट करना चाहते हैं?"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(tr("Sign Out", "साइन आउट"), color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = palette.elevatedCard,
            tonalElevation = 0.dp
        )
    }

    EmeraldScreenBackground {
        Scaffold(
            topBar = {
                MedMateTopAppBar(
                    title = tr("Settings", "सेटिंग्स"),
                    subtitle = tr("Appearance, policies & account", "दिखावट, नीतियां और खाता"),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    useLargeTitle = true,
                    showNotificationIcon = true,
                    onNotificationClick = onNavigateToNotifications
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
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Profile & Active Theme Header Card
                    ScreenRevealItem(index = 0) {
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.primaryButtonBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = palette.primaryButtonText
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${tr("Emerald Bioluminescent", "एमराल्ड बायोल्यूमिनेसेंट")} • ${
                                        if (isDarkMode) tr("Dark Mode", "डार्क मोड") else tr("Light Mode", "लाइट मोड")
                                    }",
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // 1. Display & Eye Care Section
                    ScreenRevealItem(index = 1) {
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text(
                            text = tr("DISPLAY & EYE CARE", "दिखावट और आंखों की देखभाल"),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = palette.textMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        SettingsSwitchRow(
                            title = tr("Dark Mode", "डार्क मोड"),
                            subtitle = tr("Switch current style Dark / Light", "डार्क और लाइट थीम बदलें"),
                            checked = isDarkMode,
                            onCheckedChange = onToggleDarkMode
                        )

                        HorizontalDivider(
                            color = palette.cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        SettingsSwitchRow(
                            title = tr("Eye-Comfort Warm Filter", "आंख-आराम वार्म फ़िल्टर"),
                            subtitle = tr("Soft amber tint reduces blue glare", "हल्का पीला रंग नीली चमक कम करता है"),
                            checked = isEyeComfortEnabled,
                            onCheckedChange = { enabled ->
                                onToggleEyeComfort(enabled)
                                Toast.makeText(
                                    context,
                                    if (enabled) {
                                        AppLanguageManager.tr("Eye-Comfort Warm Filter ON", "आंख-आराम वार्म फ़िल्टर चालू")
                                    } else {
                                        AppLanguageManager.tr("Eye-Comfort Warm Filter OFF", "आंख-आराम वार्म फ़िल्टर बंद")
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 1B. Languages Section (Only English & Hindi)
                    ScreenRevealItem(index = 2) {
                    Column {
                    Text(
                        text = tr("Languages", "भाषाएं"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        SettingsRow(
                            icon = Icons.Default.Language,
                            title = tr("Languages", "भाषाएं"),
                            subtitle = if (currentLanguage == AppLanguage.HINDI) {
                                "हिन्दी"
                            } else {
                                "English"
                            },
                            onClick = { showLanguageDialog = true }
                        )
                    }
                    }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. Reminders & Sound Test Card
                    var testAlarmSecondsLeft by remember { androidx.compose.runtime.mutableIntStateOf(-1) }
                    androidx.compose.runtime.LaunchedEffect(testAlarmSecondsLeft) {
                        if (testAlarmSecondsLeft > 0) {
                            kotlinx.coroutines.delay(1000L)
                            testAlarmSecondsLeft -= 1
                        }
                    }
                    Text(
                        text = tr("Reminders & Sound", "रिमाइंडर और ध्वनि"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        SettingsRow(
                            icon = Icons.Default.Alarm,
                            title = tr("Test Medicine Alarm (5s)", "दवाई अलार्म परीक्षण (5 सेकंड)"),
                            subtitle = tr(
                                "Plays alarm sound & opens reminder pop-up in 5s",
                                "अलार्म ध्वनि बजाता है और 5 सेकंड में रिमाइंडर खोलता है"
                            ),
                            onClick = {
                                testAlarmSecondsLeft = 5
                                ReminderScheduler(context).scheduleTestAlarm(
                                    medicineName = AppLanguageManager.tr("Paracetamol", "पैरासिटामोल"),
                                    dosage = AppLanguageManager.tr("500 mg", "500 मिग्रा"),
                                    seconds = 5
                                )
                                Toast.makeText(
                                    context,
                                    AppLanguageManager.tr(
                                        "Test medicine reminder scheduled for 5 seconds from now.",
                                        "परीक्षण दवाई रिमाइंडर 5 सेकंड के लिए सेट हो गया है।"
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                        androidx.compose.animation.AnimatedVisibility(visible = testAlarmSecondsLeft >= 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier.size(136.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RadarPulseRings(
                                        active = testAlarmSecondsLeft > 0,
                                        color = Color(0xFF14B8A6),
                                        durationMs = 1400,
                                        offsetMs = 700,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(palette.primaryButtonBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (testAlarmSecondsLeft > 0) "$testAlarmSecondsLeft" else "✓",
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = PlusJakartaSansFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (testAlarmSecondsLeft > 0) {
                                        tr("Alarm test running...", "अलार्म परीक्षण चल रहा है...")
                                    } else {
                                        tr("Reminder pop-up triggered", "रिमाइंडर पॉप-अप चालू हो गया")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. Legal & Policies Card
                    Text(
                        text = tr("Legal", "कानूनी जानकारी"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EmeraldCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        SettingsRow(
                            icon = Icons.Default.Description,
                            title = tr("Terms & Conditions", "नियम और शर्तें"),
                            subtitle = tr(
                                "Usage rules, user responsibilities & medical disclaimers",
                                "उपयोग नियम, ज़िम्मेदारियां और चिकित्सीय अस्वीकरण"
                            ),
                            onClick = onNavigateToTerms
                        )

                        HorizontalDivider(
                            color = palette.cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        SettingsRow(
                            icon = Icons.Default.PrivacyTip,
                            title = tr("Privacy Policy", "गोपनीयता नीति"),
                            subtitle = tr(
                                "How personal health data is protected and encrypted",
                                "आपका व्यक्तिगत स्वास्थ्य डेटा कैसे सुरक्षित रखा जाता है"
                            ),
                            onClick = onNavigateToPrivacy
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Version Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = tr("MedMate Version 1.0.0 • Build 2026", "MedMate संस्करण 1.0.0 • बिल्ड 2026"),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                            color = palette.textMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Logout Button at the very bottom
                val logoutColor = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                Column(modifier = Modifier.padding(bottom = 28.dp)) {
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = logoutColor,
                            containerColor = logoutColor.copy(alpha = 0.08f)
                        ),
                        border = BorderStroke(1.dp, logoutColor.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = logoutColor
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("Log Out", "लॉग आउट"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Bold,
                                color = logoutColor
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = MedMateColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = palette.textSecondary
            )
        }

        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = MedMateColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(
                icon = icon,
                size = 42.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    color = palette.textSecondary
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}
