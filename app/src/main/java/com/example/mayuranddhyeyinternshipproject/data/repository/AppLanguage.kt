package com.example.mayuranddhyeyinternshipproject.data.repository

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    HINDI("hi");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            val normalized = code?.trim()?.lowercase(Locale.ROOT).orEmpty()
            return if (normalized == "hi" || normalized.startsWith("hi-") || normalized.startsWith("hi_")) {
                HINDI
            } else {
                ENGLISH
            }
        }
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

/**
 * Manages the user's selected in-app language (strictly English or Hindi).
 * Syncs Locale configuration for XML string resources and provides reactive Compose helpers.
 */
object AppLanguageManager {

    @Volatile
    var currentLanguage: AppLanguage = AppLanguage.ENGLISH
        private set

    fun isHindi(): Boolean = currentLanguage == AppLanguage.HINDI

    fun tr(en: String, hi: String): String = if (currentLanguage == AppLanguage.HINDI) hi else en

    fun init(context: Context): AppLanguage {
        val saved = try {
            AppLanguage.fromCode(SecurityPreferences(context.applicationContext).appLanguageCode)
        } catch (_: Exception) {
            AppLanguage.ENGLISH
        }
        currentLanguage = saved
        applyLocale(saved)
        return saved
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        currentLanguage = language
        applyLocale(language)
        try {
            SecurityPreferences(context.applicationContext).appLanguageCode = language.code
        } catch (_: Exception) {}
    }

    fun setLanguageForTest(language: AppLanguage) {
        currentLanguage = language
        applyLocale(language)
    }

    fun wrapContext(base: Context): Context {
        val language = init(base)
        val locale = Locale.forLanguageTag(language.code)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    private fun applyLocale(language: AppLanguage) {
        Locale.setDefault(Locale.forLanguageTag(language.code))
    }
}

@Composable
fun tr(en: String, hi: String): String {
    return if (LocalAppLanguage.current == AppLanguage.HINDI) hi else en
}
