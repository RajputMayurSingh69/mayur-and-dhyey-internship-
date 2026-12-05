package com.example.mayuranddhyeyinternshipproject.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mayuranddhyeyinternshipproject.data.repository.AuthRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.MedicineRepository
import com.example.mayuranddhyeyinternshipproject.data.repository.SecurityPreferences
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * Reschedules all active medicine reminders upon device reboot (BOOT_COMPLETED).
 * Safe, idempotent, and non-blocking using goAsync() and Dispatchers.IO.
 */
class BootReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        try {
            // Check that intent.action is one of the expected actions. If not, return immediately.
            val action = intent.action ?: return
            if (action != Intent.ACTION_BOOT_COMPLETED &&
                action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
                action != "android.intent.action.QUICKBOOT_POWERON"
            ) {
                return
            }

            // Do the rescheduling work on a background coroutine using goAsync()
            val pendingResult = goAsync()
            scope.launch(Dispatchers.IO) {
                try {
                    if (FirebaseApp.getApps(context).isEmpty()) {
                        FirebaseApp.initializeApp(context)
                    }

                    // Only reschedule alarms on boot when a Firebase Auth session is actively logged in
                    val securityPreferences = SecurityPreferences(context)
                    val userId = AuthRepository().getCurrentUserId()

                    if (!userId.isNullOrBlank()) {
                        val medicineRepo = MedicineRepository()
                        val userRepo = com.example.mayuranddhyeyinternshipproject.data.repository.UserRepository()
                        val scheduler = ReminderScheduler(context)
                        val medicines = medicineRepo.getMedicinesStream(userId).firstOrNull() ?: emptyList()

                        // Rescheduling is idempotent: creates/updates alarms with same request code and FLAG_UPDATE_CURRENT
                        medicines.forEach { medicine ->
                            scheduler.scheduleMedicineReminders(medicine)
                        }
                        val profile = userRepo.getUserProfile(userId)
                        if (profile != null) {
                            scheduler.scheduleAllWellnessReminders(profile)
                        }
                    } else {
                        securityPreferences.cachedUserId = null
                        securityPreferences.cachedUserName = null
                        ReminderScheduler(context).cancelAllScheduledReminders()
                    }
                } catch (e: Exception) {
                    // Suppress and protect from crash
                } finally {
                    // Finish the broadcast transaction
                    pendingResult.finish()
                }
            }
        } catch (e: Exception) {
            // Failure must never crash the app
        }
    }
}
