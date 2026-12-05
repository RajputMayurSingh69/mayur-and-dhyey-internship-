package com.example.mayuranddhyeyinternshipproject.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.lowStockAlertDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "medmate_low_stock_alerts"
)

/**
 * Persists the last local date ("yyyy-MM-dd") each medicine triggered a low-stock alert
 * so at most one local refill notification is shown per medicine per day.
 */
class LowStockAlertPreferences(private val context: Context) {

    private val dataStore = context.applicationContext.lowStockAlertDataStore

    private fun keyForMedicine(medicineId: String): Preferences.Key<String> {
        return stringPreferencesKey("last_low_stock_alert_$medicineId")
    }

    fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    suspend fun shouldSendAlertToday(medicineId: String, dateStr: String = todayDateString()): Boolean {
        if (medicineId.isBlank()) return false
        val prefs = dataStore.data.first()
        return prefs[keyForMedicine(medicineId)] != dateStr
    }

    suspend fun markAlertSentToday(medicineId: String, dateStr: String = todayDateString()) {
        if (medicineId.isBlank()) return
        dataStore.edit { prefs ->
            prefs[keyForMedicine(medicineId)] = dateStr
        }
    }

    suspend fun notifyIfLowStock(
        medicineId: String,
        medicineName: String,
        stockCount: Int,
        refillAt: Int
    ) {
        if (stockCount > refillAt || medicineId.isBlank() || medicineName.isBlank()) return
        val today = todayDateString()
        if (shouldSendAlertToday(medicineId, today)) {
            com.example.mayuranddhyeyinternshipproject.reminder.NotificationHelper(context)
                .showLowStockNotification(
                    medicineId = medicineId,
                    medicineName = medicineName,
                    stockCount = stockCount
                )
            markAlertSentToday(medicineId, today)
        }
    }
}
