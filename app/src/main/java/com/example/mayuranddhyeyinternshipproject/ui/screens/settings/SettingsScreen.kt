package com.example.mayuranddhyeyinternshipproject.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.BuildConfig
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import kotlinx.coroutines.launch
import com.example.mayuranddhyeyinternshipproject.reminder.ReminderScheduler
import com.example.mayuranddhyeyinternshipproject.ui.components.AppSwitch
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldScreenBackground
import com.example.mayuranddhyeyinternshipproject.ui.components.IconTile
import com.example.mayuranddhyeyinternshipproject.ui.components.MedMateTopAppBar
import com.example.mayuranddhyeyinternshipproject.ui.motion.AnimatedMedMateDialog
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMotionSpecs
import com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateToastController
import com.example.mayuranddhyeyinternshipproject.ui.motion.RadarPulseRings
import com.example.mayuranddhyeyinternshipproject.ui.motion.SmoothAccordionCard
import com.example.mayuranddhyeyinternshipproject.ui.motion.StaggeredReveal
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.motion.emeraldGlassCard
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTeal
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
    var languageExpanded by rememberSaveable { mutableStateOf(false) }
    var legalExpanded by rememberSaveable { mutableStateOf(true) }
    val authRepository = remember { AuthRepository() }
    val isGoogleUser = remember { authRepository.isGoogleUser() }
    var hasPasswordLinked by remember { mutableStateOf(authRepository.hasPasswordProvider()) }
    var showLinkPasswordDialog by remember { mutableStateOf(false) }
    var linkPassword by remember { mutableStateOf("") }
    var linkConfirmPassword by remember { mutableStateOf("") }
    var linkPasswordVisible by remember { mutableStateOf(false) }
    var linkPasswordError by remember { mutableStateOf<String?>(null) }
    var isLinkingPassword by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val palette = MedMateColors.current
    val displayName = remember(context, currentLanguage) {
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

    if (showLinkPasswordDialog) {
        AnimatedMedMateDialog(
            onDismissRequest = {
                if (!isLinkingPassword) {
                    showLinkPasswordDialog = false
                    linkPasswordError = null
                }
            }
        ) {
            Text(
                text = tr("Set Email Sign-In Password", "ईमेल साइन-इन पासवर्ड सेट करें"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = tr(
                    "Link an 8-character password (letters + numbers) so signing in with email opens this same main profile and medicines.",
                    "8 अक्षरों का पासवर्ड (अक्षर + अंक) लिंक करें ताकि ईमेल से साइन-इन करने पर भी यही मुख्य प्रोफ़ाइल और दवाइयां खुलें।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.inputBackground,
                unfocusedContainerColor = palette.inputBackground,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.cardBorder,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary
            )
            OutlinedTextField(
                value = linkPassword,
                onValueChange = {
                    if (it.length <= 8) {
                        linkPassword = it
                        linkPasswordError = null
                    }
                },
                label = { Text(tr("Password (8 chars)", "पासवर्ड (8 अक्षर)")) },
                singleLine = true,
                visualTransformation = if (linkPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { linkPasswordVisible = !linkPasswordVisible }) {
                        Icon(
                            imageVector = if (linkPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = palette.textSecondary
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = linkConfirmPassword,
                onValueChange = {
                    if (it.length <= 8) {
                        linkConfirmPassword = it
                        linkPasswordError = null
                    }
                },
                label = { Text(tr("Confirm Password", "पासवर्ड की पुष्टि करें")) },
                singleLine = true,
                visualTransformation = if (linkPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            if (linkPasswordError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = linkPasswordError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (palette.isDark) Color(0xFFFCA5A5) else StatusError
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                OutlinedButton(
                    onClick = {
                        showLinkPasswordDialog = false
                        linkPasswordError = null
                    },
                    enabled = !isLinkingPassword,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
                Button(
                    onClick = {
                        val err = authRepository.validatePassword(linkPassword)
                        if (err != null) {
                            linkPasswordError = err
                            return@Button
                        }
                        if (linkPassword != linkConfirmPassword) {
                            linkPasswordError = AppLanguageManager.tr(
                                "Passwords do not match.",
                                "पासवर्ड मेल नहीं खाते।"
                            )
                            return@Button
                        }
                        isLinkingPassword = true
                        linkPasswordError = null
                        coroutineScope.launch {
                            val res = authRepository.linkEmailPasswordToCurrentUser(linkPassword)
                            isLinkingPassword = false
                            res.fold(
                                onSuccess = {
                                    hasPasswordLinked = true
                                    linkPassword = ""
                                    linkConfirmPassword = ""
                                    showLinkPasswordDialog = false
                                    Toast.makeText(
                                        context,
                                        AppLanguageManager.tr(
                                            "Password linked! Email Sign-In will now open this same main profile.",
                                            "पासवर्ड लिंक हो गया! अब ईमेल साइन-इन से यही मुख्य प्रोफ़ाइल खुलेगी।"
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                onFailure = { error ->
                                    linkPasswordError = error.localizedMessage ?: AppLanguageManager.tr(
                                        "Failed to link password.",
                                        "पासवर्ड लिंक करने में विफल रहा।"
                                    )
                                }
                            )
                        }
                    },
                    enabled = !isLinkingPassword,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isLinkingPassword) tr("Saving...", "सहेजा जा रहा है...") else tr("Save Password", "पासवर्ड सहेजें"),
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AnimatedMedMateDialog(onDismissRequest = { showLogoutDialog = false }) {
            Text(
                text = tr("Sign Out", "साइन आउट"),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr(
                    "Are you sure you want to sign out from MedMate?",
                    "क्या आप वाकई MedMate से साइन आउट करना चाहते हैं?"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Text(tr("Cancel", "रद्द करें"), color = palette.textPrimary)
                }
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(tr("Sign Out", "साइन आउट"), color = Color.White)
                }
            }
        }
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
                    StaggeredReveal(index = 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .padding(16.dp),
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

                    Spacer(modifier = Modifier.height(22.dp))

                    // 1. Display & Eye Care Section
                    StaggeredReveal(index = 1) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .padding(vertical = 12.dp)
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
                                    MedMateToastController.show(
                                        if (enabled) {
                                            AppLanguageManager.tr("Eye-Comfort Warm Filter ON", "आंख-आराम वार्म फ़िल्टर चालू")
                                        } else {
                                            AppLanguageManager.tr("Eye-Comfort Warm Filter OFF", "आंख-आराम वार्म फ़िल्टर बंद")
                                        }
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1B. Languages SmoothAccordionCard (Only English & Hindi)
                    StaggeredReveal(index = 2) {
                        SmoothAccordionCard(
                            title = tr("Languages", "भाषाएं"),
                            subtitle = if (currentLanguage == AppLanguage.HINDI) "हिन्दी" else "English",
                            expanded = languageExpanded,
                            onToggle = { languageExpanded = !languageExpanded },
                            icon = Icons.Default.Language
                        ) {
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
                                            .background(if (isSelected) palette.accentSoft else palette.inputBackground)
                                            .bouncyPress(
                                                pressedScale = 0.97f,
                                                onClick = {
                                                    languageExpanded = false
                                                    onSelectLanguage(lang)
                                                }
                                            )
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
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Reminders & Sound Test Card
                    var testAlarmSecondsLeft by remember { mutableIntStateOf(-1) }
                    val countdownScale = remember { Animatable(1f) }
                    LaunchedEffect(testAlarmSecondsLeft) {
                        if (testAlarmSecondsLeft >= 0) {
                            countdownScale.snapTo(0.82f)
                            countdownScale.animateTo(1f, animationSpec = MedMateMotionSpecs.OvershootSpring)
                        }
                        if (testAlarmSecondsLeft > 0) {
                            kotlinx.coroutines.delay(1000L)
                            testAlarmSecondsLeft -= 1
                        }
                    }
                    StaggeredReveal(index = 3) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                .padding(vertical = 4.dp)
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
                                        modifier = Modifier
                                            .size(168.dp)
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RadarPulseRings(
                                            active = testAlarmSecondsLeft > 0,
                                            color = MedMateTeal,
                                            durationMs = 1400,
                                            offsetMs = 700,
                                            modifier = Modifier.size(110.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(92.dp)
                                                .graphicsLayer {
                                                    val s = countdownScale.value
                                                    scaleX = s
                                                    scaleY = s
                                                }
                                                .clip(CircleShape)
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
                    }

                    if (isGoogleUser) {
                        Spacer(modifier = Modifier.height(16.dp))
                        StaggeredReveal(index = 3) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .emeraldGlassCard(isDark = palette.isDark, cornerRadius = 24.dp)
                                    .padding(vertical = 4.dp)
                            ) {
                                SettingsRow(
                                    icon = if (hasPasswordLinked) Icons.Default.VerifiedUser else Icons.Default.Lock,
                                    title = if (hasPasswordLinked) {
                                        tr("Email & Google Sign-In Linked", "ईमेल और Google साइन-इन लिंक हैं")
                                    } else {
                                        tr("Set Password for Email Sign-In", "ईमेल साइन-इन के लिए पासवर्ड सेट करें")
                                    },
                                    subtitle = if (hasPasswordLinked) {
                                        tr(
                                            "Both sign-in methods open this same profile & medicines",
                                            "दोनों साइन-इन तरीकों से यही प्रोफ़ाइल और दवाइयां खुलेंगी"
                                        )
                                    } else {
                                        tr(
                                            "Link a password so email sign-in opens this main profile",
                                            "पासवर्ड लिंक करें ताकि ईमेल साइन-इन से यही मुख्य प्रोफ़ाइल खुले"
                                        )
                                    },
                                    onClick = {
                                        if (!hasPasswordLinked) {
                                            linkPassword = ""
                                            linkConfirmPassword = ""
                                            linkPasswordError = null
                                            showLinkPasswordDialog = true
                                        } else {
                                            Toast.makeText(
                                                context,
                                                AppLanguageManager.tr(
                                                    "Your email password is already linked to this Google account.",
                                                    "आपका ईमेल पासवर्ड पहले से इस Google खाते से लिंक है।"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Legal & Policies SmoothAccordionCard
                    StaggeredReveal(index = 4) {
                        SmoothAccordionCard(
                            title = tr("Terms & Privacy Policy", "नियम और गोपनीयता नीति"),
                            subtitle = tr("Usage rules, disclaimers & data protection", "उपयोग नियम, अस्वीकरण और डेटा सुरक्षा"),
                            expanded = legalExpanded,
                            onToggle = { legalExpanded = !legalExpanded },
                            icon = Icons.Default.Description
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
                                modifier = Modifier.padding(horizontal = 4.dp)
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
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Version Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = tr(
                                "MedMate Version ${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
                                "MedMate संस्करण ${BuildConfig.VERSION_NAME} • बिल्ड ${BuildConfig.VERSION_CODE}"
                            ),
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
            .bouncyPress(pressedScale = 0.98f, onClick = onClick)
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
