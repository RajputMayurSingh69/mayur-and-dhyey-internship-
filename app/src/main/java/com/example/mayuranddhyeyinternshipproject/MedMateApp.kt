package com.example.mayuranddhyeyinternshipproject

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.mayuranddhyeyinternshipproject.data.local.MedMateDatabase
import com.example.mayuranddhyeyinternshipproject.data.repository.AppLanguageManager
import com.example.mayuranddhyeyinternshipproject.reminder.NotificationHelper
import com.example.mayuranddhyeyinternshipproject.widget.WidgetSyncScheduler
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class for MedMate.
 * Configures Firebase App Check, offline Firestore caching, notification channels, and global safety defaults.
 */
class MedMateApp : Application() {

    companion object {
        @Volatile
        var appContext: Context? = null
            private set
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
        AppLanguageManager.init(applicationContext)

        // 1. Initialize Firebase & App Check (Phase 3)
        try {
            FirebaseApp.initializeApp(this)
            initAppCheck()
        } catch (ignored: Exception) {}

        // 2. Enable persistent offline Firestore caching (must be configured before first Firestore read)
        try {
            val firestore = FirebaseFirestore.getInstance()
            val cacheSettings = com.google.firebase.firestore.PersistentCacheSettings.newBuilder().build()
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(cacheSettings)
                .build()
            firestore.firestoreSettings = settings
        } catch (_: Exception) {}

        // 3. Initialize notification channels & resume pending offline widget syncs off the main thread
        appScope.launch {
            try {
                NotificationHelper(applicationContext)
            } catch (_: Exception) {}
            try {
                if (MedMateDatabase.getInstance(applicationContext).widgetDao().getAllPendingSyncs().isNotEmpty()) {
                    WidgetSyncScheduler.enqueueSync(applicationContext)
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Initializes Firebase App Check:
     * - Debug build: DebugAppCheckProviderFactory (generates debug token for testing in Logcat)
     * - Release build: PlayIntegrityAppCheckProviderFactory (attestation via Google Play Integrity)
     */
    private fun initAppCheck() {
        try {
            val appCheck = FirebaseAppCheck.getInstance()
            val isDebug = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

            if (isDebug) {
                // Load DebugAppCheckProviderFactory dynamically to allow debugImplementation in Gradle
                try {
                    val debugFactoryClass = Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
                    val getInstanceMethod = debugFactoryClass.getMethod("getInstance")
                    val factory = getInstanceMethod.invoke(null) as AppCheckProviderFactory
                    appCheck.installAppCheckProviderFactory(factory)
                } catch (e: Exception) {
                    appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
                }
            } else {
                appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
            }
        } catch (ignored: Exception) {}
    }
}
