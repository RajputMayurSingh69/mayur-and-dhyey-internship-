package com.example.mayuranddhyeyinternshipproject

import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.navigation.MedMateNavGraph
import com.example.mayuranddhyeyinternshipproject.navigation.Screen
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmActionHandler
import com.example.mayuranddhyeyinternshipproject.reminder.AlarmStateManager
import com.example.mayuranddhyeyinternshipproject.reminder.MedicineAlarmPopupContent
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldFloatingNotificationPill
import com.example.mayuranddhyeyinternshipproject.ui.components.EyeComfortWarmFilterOverlay
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTheme

/**
 * Main Activity for MedMate: Medicine Reminder App.
 *
 * Health Data Notice:
 * This application handles personal health schedules and medicine adherence tracking.
 * All data access is governed under strict user isolation and Firestore security rules.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure taking screenshots is explicitly allowed throughout the app
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val securityPreferences = SecurityPreferences(this)

        setContent {
            var isDarkMode by remember {
                mutableStateOf(securityPreferences.isDarkMode)
            }
            var isEyeComfortEnabled by remember {
                mutableStateOf(securityPreferences.isEyeComfortWarmFilterEnabled)
            }
            val activeAlarm by AlarmStateManager.activeAlarm.collectAsState()

            MedMateTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                            onExitApp = {
                                finish()
                            }
                        )

                        // In-app English Medicine Reminder Pop-up whenever an alarm triggers while app is open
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
                                            "Great! ${currentAlarm.medicineName} marked as taken.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onSnooze = {
                                        AlarmActionHandler.snoozeMedicineAlarm(this@MainActivity, currentAlarm, 15)
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Reminder snoozed for 15 minutes.",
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
                    }
                }
            }
        }
    }
}
