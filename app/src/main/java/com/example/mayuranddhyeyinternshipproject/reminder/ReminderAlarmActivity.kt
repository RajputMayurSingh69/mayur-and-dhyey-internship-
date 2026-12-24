package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mayuranddhyeyinternshipproject.data.model.TimeSlot
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.data.repository.LocalAppLanguage
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.example.mayuranddhyeyinternshipproject.data.repository.tr
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldCard
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldPrimaryButton
import com.example.mayuranddhyeyinternshipproject.ui.components.EmeraldStatusBadge
import com.example.mayuranddhyeyinternshipproject.ui.components.EyeComfortWarmFilterOverlay
import com.example.mayuranddhyeyinternshipproject.ui.motion.bouncyPress
import com.example.mayuranddhyeyinternshipproject.ui.theme.LocalReducedMotion
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateColors
import com.example.mayuranddhyeyinternshipproject.ui.theme.MedMateTheme
import com.example.mayuranddhyeyinternshipproject.ui.theme.PlusJakartaSansFamily

/**
 * Full-screen Medicine Reminder Alarm pop-up displayed over the lock screen or any app.
 * Plays the configured alarm tone continuously via ReminderAlarmService until the user confirms
 * "I Have Taken My Medicine" or taps "Snooze (15 min)".
 */
class ReminderAlarmActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        val securityPreferences = SecurityPreferences(this)
        val initialAlarm = extractAlarmFromIntent(intent) ?: AlarmStateManager.activeAlarm.value

        setContent {
            val activeAlarmState by AlarmStateManager.activeAlarm.collectAsState()
            val currentAlarm = activeAlarmState ?: initialAlarm

            val selectedLang = AppLanguageManager.init(this)
            CompositionLocalProvider(LocalAppLanguage provides selectedLang) {
                MedMateTheme(darkTheme = securityPreferences.isDarkMode) {
                    // Prevent accidental back press from dismissing without tapping a button
                    BackHandler(enabled = true) { }

                    if (currentAlarm == null) {
                        finish()
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            MedicineAlarmPopupContent(
                                alarm = currentAlarm,
                                onMarkTaken = {
                                    AlarmActionHandler.confirmMedicineTaken(this@ReminderAlarmActivity, currentAlarm)
                                    Toast.makeText(
                                        this@ReminderAlarmActivity,
                                        AppLanguageManager.tr(
                                            "Great! ${currentAlarm.medicineName} marked as taken.",
                                            "बहुत अच्छा! ${currentAlarm.medicineName} ली गई चिह्नित की गई।"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    finish()
                                },
                                onSnooze = {
                                    AlarmActionHandler.snoozeMedicineAlarm(this@ReminderAlarmActivity, currentAlarm, 15)
                                    Toast.makeText(
                                        this@ReminderAlarmActivity,
                                        AppLanguageManager.tr(
                                            "Reminder snoozed for 15 minutes.",
                                            "रिमाइंडर 15 मिनट के लिए स्नूज़ किया गया।"
                                        ),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    finish()
                                }
                            )
                            EyeComfortWarmFilterOverlay(enabled = securityPreferences.isEyeComfortWarmFilterEnabled)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractAlarmFromIntent(intent)?.let {
            AlarmStateManager.setActiveAlarm(it)
        }
    }

    override fun onStart() {
        super.onStart()
        AlarmStateManager.isAlarmActivityVisible = true
    }

    override fun onStop() {
        super.onStop()
        AlarmStateManager.isAlarmActivityVisible = false
    }

    private fun extractAlarmFromIntent(intent: Intent?): ActiveMedicineAlarm? {
        if (intent == null) return null
        val medicineId = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_ID) ?: return null
        return ActiveMedicineAlarm(
            notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 7701),
            userId = intent.getStringExtra(NotificationHelper.EXTRA_USER_ID) ?: "",
            medicineId = medicineId,
            medicineName = intent.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME)
                ?: AppLanguageManager.tr("Medicine", "दवाई"),
            dosage = intent.getStringExtra(NotificationHelper.EXTRA_DOSAGE)
                ?: AppLanguageManager.tr("1 dose", "1 खुराक"),
            slotName = intent.getStringExtra(NotificationHelper.EXTRA_SLOT_NAME)
                ?: AppLanguageManager.tr("Daily", "दैनिक"),
            scheduledTime = intent.getStringExtra(NotificationHelper.EXTRA_SCHEDULED_TIME) ?: "",
            isOneShot = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false),
            isWellnessReminder = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_WELLNESS_REMINDER, false)
        )
    }
}

@Composable
fun MedicineAlarmPopupContent(
    alarm: ActiveMedicineAlarm,
    onMarkTaken: () -> Unit,
    onSnooze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = MedMateColors.current
    val displayTime = if (alarm.scheduledTime.contains(":")) {
        ReminderScheduler.formatDisplayTime(context, alarm.scheduledTime)
    } else {
        alarm.scheduledTime.ifBlank { tr("Now", "अभी") }
    }
    val localizedSlotName = TimeSlot.entries.firstOrNull {
        it.name.equals(alarm.slotName, ignoreCase = true) ||
            it.title.equals(alarm.slotName, ignoreCase = true)
    }?.localizedTitle() ?: alarm.slotName

    val reducedMotion = LocalReducedMotion.current
    val pulseScaleState = if (!reducedMotion) {
        val infiniteTransition = rememberInfiniteTransition(label = "alarm_pulse")
        infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        EmeraldCard(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            elevated = true,
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Alarm Badge
                EmeraldStatusBadge(
                    text = if (alarm.isWellnessReminder) {
                        tr("WELLNESS REMINDER", "स्वास्थ्य रिमाइंडर")
                    } else {
                        tr("MEDICINE REMINDER", "दवा रिमाइंडर")
                    },
                    leadingIcon = Icons.Default.Alarm,
                    containerColor = palette.accentSoft,
                    contentColor = palette.accent,
                    borderColor = palette.cardBorder
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Pulsing Medication Icon with Bioluminescent Glow
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .graphicsLayer {
                            val s = pulseScaleState?.value ?: 1f
                            scaleX = s
                            scaleY = s
                        }
                        .background(palette.accentSoft, CircleShape)
                        .border(1.dp, palette.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(palette.primaryButtonBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Medication,
                            contentDescription = tr("Medicine Reminder", "दवा रिमाइंडर"),
                            tint = palette.primaryButtonText,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (alarm.isWellnessReminder) alarm.medicineName else tr("Time to Take Your Medicine!", "अपनी दवा लेने का समय हो गया है!"),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Medicine Details Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.inputBackground,
                    border = BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (alarm.isWellnessReminder) localizedSlotName else alarm.medicineName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = palette.accent,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (alarm.isWellnessReminder) {
                                "${alarm.dosage} • $displayTime"
                            } else {
                                "${alarm.dosage} • $localizedSlotName • $displayTime"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (alarm.isWellnessReminder) {
                        tr(
                            "Your daily wellness routine is scheduled now. Tap Done once completed.",
                            "आपकी दैनिक स्वास्थ्य दिनचर्या का समय हो गया है। पूरा होने पर 'पूर्ण चिह्नित करें' पर टैप करें।"
                        )
                    } else {
                        tr(
                            "Please take your ${alarm.medicineName} (${alarm.dosage}) now. Tap the button below once you have taken your medicine.",
                            "कृपया अभी अपनी ${alarm.medicineName} (${alarm.dosage}) लें। दवा लेने के बाद नीचे दिए गए बटन पर टैप करें।"
                        )
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Primary Confirm Button
                EmeraldPrimaryButton(
                    text = if (alarm.isWellnessReminder) {
                        tr("Mark Routine Done", "पूर्ण चिह्नित करें")
                    } else {
                        tr("I Have Taken My Medicine", "मैंने अपनी दवा ले ली है")
                    },
                    leadingIcon = Icons.Default.CheckCircle,
                    onClick = onMarkTaken,
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp,
                    cornerRadius = 16.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary Snooze Button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .bouncyPress(pressedScale = 0.96f, onClick = onSnooze),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.inputBackground,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tr("Snooze (15 min)", "15 मिनट के लिए स्नूज़ करें"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
