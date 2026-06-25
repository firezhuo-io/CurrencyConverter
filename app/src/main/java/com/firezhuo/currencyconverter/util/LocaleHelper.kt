package com.firezhuo.currencyconverter.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {

    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LANGUAGE = "language_code"

    val supportedLocales = mapOf(
        "en" to "English",
        "zh" to "中文",
        "ja" to "日本語",
        "ko" to "한국어"
    )

    fun applySavedLocale(context: Context) {
        val savedLang = getSavedLanguage(context)
        if (savedLang.isNotEmpty()) {
            setLocale(context, savedLang)
        }
    }

    fun setLocale(context: Context, languageCode: String) {
        saveLanguage(context, languageCode)
        val locale = Locale.forLanguageTag(languageCode)
        Locale.setDefault(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ per-app language
            val localeManager = context.getSystemService(android.app.LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList(locale)
        } else {
            // Pre-Android 13: update configuration
            @Suppress("deprecation")
            val resources = context.resources
            val config = resources.configuration
            config.setLocale(locale)
            @Suppress("deprecation")
            resources.updateConfiguration(config, resources.displayMetrics)
        }
    }

    fun getCurrentLanguage(context: Context): String {
        val saved = getSavedLanguage(context)
        if (saved.isNotEmpty()) return saved

        // Fall back to system language if available in supported set
        val systemLang = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0].language
        } else {
            @Suppress("deprecation")
            context.resources.configuration.locale.language
        }
        return if (systemLang in supportedLocales) systemLang else "en"
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun saveLanguage(context: Context, languageCode: String) {
        getPrefs(context).edit().putString(KEY_LANGUAGE, languageCode).apply()
    }

    private fun getSavedLanguage(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE, "") ?: ""
    }
}
