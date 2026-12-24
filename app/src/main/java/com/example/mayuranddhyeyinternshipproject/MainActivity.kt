package com.example.mayuranddhyeyinternshipproject

import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.navigation.MedMateNavGraph
import com.example.mayuranddhyeyinternshipproject.navigation.Screen
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmActionHandler
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager
import com.example.mayuranddhyeyinternshipproject.reminder.MedicineAlarmPopupContent
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingNotificationPill
import com.example.mayuranddhyeyinternshipproject.ui.components.EyeComfortWarmFilterOverlay
import com.example.mayuranddhyeyinternshipproject.ui.components.TopNotificationBannerState
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTheme
import com.example.mayuranddhyeyinternshipproject.widget.MedMateWidget
import kotlinx.coroutines.launch

/**
 * Main Activity for MedMate: Medicine Reminder App.
 *
 * Health Data Notice:
 * This application handles personal health schedules and medicine adherence tracking.
 * All data access is governed under strict user isolation and Firestore security rules.
 */
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure taking screenshots is explicitly allowed throughout the app
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val securityPreferences = SecurityPreferences(this)
        val initialLanguage = AppLanguageManager.init(this)

        setContent {
            var isDarkMode by remember {
                mutableStateOf(securityPreferences.isDarkMode)
            }
            var isEyeComfortEnabled by remember {
                mutableStateOf(securityPreferences.isEyeComfortWarmFilterEnabled)
            }
            var selectedLanguage by remember {
                mutableStateOf(initialLanguage)
            }
            var showColdLaunchSplash by remember {
                mutableStateOf(true)
            }
            val activeAlarm by AlarmStateManager.activeAlarm.collectAsState()

            val rootConfettiController = remember {
                com.example.mayuranddhyeyinternshipproject.ui.components.ConfettiController()
            }

            CompositionLocalProvider(
                LocalAppLanguage provides selectedLanguage,
                com.example.mayuranddhyeyinternshipproject.ui.motion.LocalConfettiController provides rootConfettiController
            ) {
                MedMateTheme(darkTheme = isDarkMode) {
                    Surface(modifier = Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Transparent) {
                        com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateMeshBackground(modifier = Modifier.fillMaxSize()) {
                            val navController = rememberNavController()

                            MedMateNavGraph(
                                navController = navController,
                                isDarkMode = isDarkMode,
                                onToggleDarkMode = { enabled ->
                                    isDarkMode = enabled
                                    securityPreferences.isDarkMode = enabled
                                },
                                isEyeComfortEnabled = isEyeComfortEnabled,
                                onToggleEyeComfort = { enabled ->
                                    isEyeComfortEnabled = enabled
                                    securityPreferences.isEyeComfortWarmFilterEnabled = enabled
                                },
                                currentLanguage = selectedLanguage,
                                onSelectLanguage = { newLang ->
                                    if (newLang != selectedLanguage) {
                                        selectedLanguage = newLang
                                        AppLanguageManager.setLanguage(this@MainActivity, newLang)
                                        TopNotificationBannerState.refreshForLanguage()
                                        lifecycleScope.launch {
                                            try {
                                                MedMateWidget().updateAll(applicationContext)
                                            } catch (_: Exception) {}
                                        }
                                        recreate()
                                    }
                                },
                                onExitApp = {
                                    finish()
                                }
                            )

                            // In-app Medicine Reminder Pop-up whenever an alarm triggers while app is open
                            val currentAlarm = activeAlarm
                            if (currentAlarm != null && !AlarmStateManager.isAlarmActivityVisible) {
                                Dialog(
                                    onDismissRequest = { /* Keep open until user taps Taken or Snooze */ },
                                    properties = DialogProperties(
                                        dismissOnBackPress = false,
                                        dismissOnClickOutside = false,
                                        usePlatformDefaultWidth = false
                                    )
                                ) {
                                    MedicineAlarmPopupContent(
                                        alarm = currentAlarm,
                                        onMarkTaken = {
                                            AlarmActionHandler.confirmMedicineTaken(this@MainActivity, currentAlarm)
                                            Toast.makeText(
                                                this@MainActivity,
                                                AppLanguageManager.tr(
                                                    "Great! ${currentAlarm.medicineName} marked as taken.",
                                                    "बहुत अच्छा! ${currentAlarm.medicineName} ली गई चिह्नित की गई।"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onSnooze = {
                                            AlarmActionHandler.snoozeMedicineAlarm(this@MainActivity, currentAlarm, 15)
                                            Toast.makeText(
                                                this@MainActivity,
                                                AppLanguageManager.tr(
                                                    "Reminder snoozed for 15 minutes.",
                                                    "रिमाइंडर 15 मिनट के लिए स्नूज़ किया गया।"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                }
                            }

                            // Floating Top Notification Pill triggered when tapping the bell icon
                            EmeraldFloatingNotificationPill(
                                onOpenAllNotifications = {
                                    navController.navigate(Screen.Notification.route) {
                                        launchSingleTop = true
                                    }
                                }
                            )

                            // Eye-Comfort Warm Filter overlay above all screen content (non-blocking)
                            EyeComfortWarmFilterOverlay(enabled = isEyeComfortEnabled)

                            // Global Floating Toast Pill above bottom nav
                            com.example.mayuranddhyeyinternshipproject.ui.motion.MedMateFloatingToastHost(
                                modifier = Modifier
                                    .align(androidx.compose.ui.Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 96.dp)
                            )

                            // Global non-blocking Confetti overlay triggered via LocalConfettiController
                            com.example.mayuranddhyeyinternshipproject.ui.motion.ConfettiOverlay(
                                controller = rootConfettiController,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Cinematic cold-launch splash overlay (dissolves smoothly after 1150ms)
                            if (showColdLaunchSplash) {
                                com.example.mayuranddhyeyinternshipproject.ui.motion.CinematicSplashOverlay(
                                    onFinished = { showColdLaunchSplash = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
