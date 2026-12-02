package com.example.mayuranddhyeyinternshipproject.reminder

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.ServiceCompat
import com.example.mayuranddhyeyinternshipproject.R

/**
 * Foreground Service that continuously loops the Medusa phonk alarm audio
 * and displays the full-screen Medicine Reminder pop-up until the user taps
 * "I Have Taken My Medicine" or "Snooze".
 */
class ReminderAlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var currentNotificationId: Int = DEFAULT_NOTIFICATION_ID

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopAlarmPlayback()
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notificationId = (intent?.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, DEFAULT_NOTIFICATION_ID)
            ?: DEFAULT_NOTIFICATION_ID) and 0x7FFFFFFF
        val safeNotifId = if (notificationId == 0) DEFAULT_NOTIFICATION_ID else notificationId
        currentNotificationId = safeNotifId

        val userId = intent?.getStringExtra(NotificationHelper.EXTRA_USER_ID) ?: ""
        val medicineId = intent?.getStringExtra(NotificationHelper.EXTRA_MEDICINE_ID) ?: "unknown"
        val medicineName = intent?.getStringExtra(NotificationHelper.EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent?.getStringExtra(NotificationHelper.EXTRA_DOSAGE) ?: "1 dose"
        val slotName = intent?.getStringExtra(NotificationHelper.EXTRA_SLOT_NAME) ?: "Daily"
        val scheduledTime = intent?.getStringExtra(NotificationHelper.EXTRA_SCHEDULED_TIME) ?: ""
        val isOneShot = intent?.getBooleanExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, false) ?: false
        val isWellnessReminder = intent?.getBooleanExtra(NotificationHelper.EXTRA_IS_WELLNESS_REMINDER, false) ?: false

        val alarm = ActiveMedicineAlarm(
            notificationId = safeNotifId,
            userId = userId,
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            slotName = slotName,
            scheduledTime = scheduledTime,
            isOneShot = isOneShot,
            isWellnessReminder = isWellnessReminder
        )

        AlarmStateManager.setActiveAlarm(alarm)

        val notificationHelper = NotificationHelper(this)
        val notification = notificationHelper.buildAlarmNotification(alarm)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                safeNotifId,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(safeNotifId, notification)
        }

        acquireWakeLock()
        if (isWellnessReminder) {
            playGentleNotificationTone()
        } else {
            startMedusaPhonkLoop()
        }
        startAlarmVibration()
        launchAlarmPopupActivity(alarm)

        return START_REDELIVER_INTENT
    }

    private fun acquireWakeLock() {
        try {
            if (wakeLock?.isHeld == true) return
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            wakeLock = pm?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "MedMate:MedicineReminderWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(10 * 60 * 1000L) // Max 10 minutes safety timeout
            }
        } catch (ignored: Exception) {}
    }

    private fun playGentleNotificationTone() {
        stopMediaPlayerOnly()
        try {
            val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@ReminderAlarmService, uri)
                isLooping = false
                prepare()
                start()
            }
            mediaPlayer = player
        } catch (ignored: Exception) {}
    }

    private fun startMedusaPhonkLoop() {
        stopMediaPlayerOnly()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                val afd = resources.openRawResourceFd(R.raw.medusa_phonk)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(1.0f, 1.0f)
                prepare()
                start()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            // Fallback to MediaPlayer.create if AssetFileDescriptor fails
            try {
                val fallbackPlayer = MediaPlayer.create(this, R.raw.medusa_phonk)?.apply {
                    isLooping = true
                    setVolume(1.0f, 1.0f)
                    start()
                }
                mediaPlayer = fallbackPlayer
            } catch (ignored: Exception) {}
        }
    }

    @Suppress("DEPRECATION")
    private fun startAlarmVibration() {
        try {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator = vib
            val pattern = longArrayOf(0, 600, 400, 600, 800)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                vib?.vibrate(pattern, 0)
            }
        } catch (ignored: Exception) {}
    }

    private fun launchAlarmPopupActivity(alarm: ActiveMedicineAlarm) {
        try {
            val activityIntent = Intent(this, ReminderAlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                putAlarmExtras(this, alarm)
            }
            startActivity(activityIntent)
        } catch (ignored: Exception) {
            // On locked screens or strict OEMs, Notification's setFullScreenIntent handles launching ReminderAlarmActivity,
            // and in-app MainActivity also observes AlarmStateManager.activeAlarm.
        }
    }

    private fun stopMediaPlayerOnly() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (ignored: Exception) {}
        mediaPlayer = null
    }

    private fun stopAlarmPlayback() {
        stopMediaPlayerOnly()
        try {
            vibrator?.cancel()
        } catch (ignored: Exception) {}
        vibrator = null
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (ignored: Exception) {}
        wakeLock = null
        AlarmStateManager.clearActiveAlarm()
    }

    override fun onDestroy() {
        stopAlarmPlayback()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ALARM = "com.example.mayuranddhyeyinternshipproject.ACTION_START_ALARM"
        const val ACTION_STOP_ALARM = "com.example.mayuranddhyeyinternshipproject.ACTION_STOP_ALARM"
        private const val DEFAULT_NOTIFICATION_ID = 7701

        fun putAlarmExtras(intent: Intent, alarm: ActiveMedicineAlarm) {
            intent.putExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, alarm.notificationId)
            intent.putExtra(NotificationHelper.EXTRA_USER_ID, alarm.userId)
            intent.putExtra(NotificationHelper.EXTRA_MEDICINE_ID, alarm.medicineId)
            intent.putExtra(NotificationHelper.EXTRA_MEDICINE_NAME, alarm.medicineName)
            intent.putExtra(NotificationHelper.EXTRA_DOSAGE, alarm.dosage)
            intent.putExtra(NotificationHelper.EXTRA_SLOT_NAME, alarm.slotName)
            intent.putExtra(NotificationHelper.EXTRA_SCHEDULED_TIME, alarm.scheduledTime)
            intent.putExtra(NotificationHelper.EXTRA_IS_ONE_SHOT, alarm.isOneShot)
            intent.putExtra(NotificationHelper.EXTRA_IS_WELLNESS_REMINDER, alarm.isWellnessReminder)
        }
    }
}
