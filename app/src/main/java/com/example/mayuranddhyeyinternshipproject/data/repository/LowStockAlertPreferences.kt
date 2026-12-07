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

/**
 * Synchronous SharedPreferences cache storing each medicine's latest stockCount so AlarmReceiver
 * can instantly skip alarm ringing when stock is 0 and instead show an English update-stock message.
 */
object MedicineStockStatePrefs {

    private const val PREFS_NAME = "medmate_medicine_stock_cache"
    private const val KEY_PREFIX = "stock_"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun setMedicineStock(context: Context, medicineId: String, stockCount: Int) {
        if (medicineId.isBlank()) return
        prefs(context).edit().putInt(KEY_PREFIX + medicineId, stockCount.coerceAtLeast(0)).apply()
    }

    fun saveMedicineStocks(
        context: Context,
        medicines: List<com.example.mayuranddhyeyinternshipproject.data.model.Medicine>
    ) {
        val editor = prefs(context).edit()
        medicines.forEach { med ->
            if (med.id.isNotBlank()) {
                editor.putInt(KEY_PREFIX + med.id, med.stockCount.coerceAtLeast(0))
            }
        }
        editor.apply()
    }

    fun getMedicineStock(context: Context, medicineId: String, fallback: Int): Int {
        if (medicineId.isBlank()) return fallback
        val p = prefs(context)
        val key = KEY_PREFIX + medicineId
        return if (p.contains(key)) p.getInt(key, fallback) else fallback
    }

    fun removeMedicine(context: Context, medicineId: String) {
        if (medicineId.isBlank()) return
        prefs(context).edit().remove(KEY_PREFIX + medicineId).apply()
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
