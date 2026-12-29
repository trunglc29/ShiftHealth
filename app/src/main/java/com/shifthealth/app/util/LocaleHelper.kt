package com.shifthealth.app.util

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

enum class AppLanguage(val tag: String, val nativeName: String) {
    VI("vi", "Tiếng Việt"),
    EN("en", "English"),
    ZH("zh-CN", "中文 (简体)")
}

object LocaleHelper {

    fun setAppLanguage(language: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(language.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun getCurrentLanguage(context: Context): AppLanguage {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val locale = if (!appLocales.isEmpty) {
            appLocales[0]
        } else {
            context.resources.configuration.locales[0]
        } ?: Locale.getDefault()

        return when (locale.language.lowercase(Locale.ROOT)) {
            "en" -> AppLanguage.EN
            "zh" -> AppLanguage.ZH
            else -> AppLanguage.VI
        }
    }

    /**
     * Ensures background Service / BroadcastReceiver notifications honor AppCompat per-app locale
     * on Android 8-12 as well as Android 13+.
     */
    fun localizedContext(context: Context): Context {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val targetLocale = if (!appLocales.isEmpty) appLocales[0] else null
        if (targetLocale == null) return context
        val config = Configuration(context.resources.configuration)
        config.setLocale(targetLocale)
        return context.createConfigurationContext(config)
    }
}
