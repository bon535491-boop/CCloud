package com.movietime.app.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

/**
 * Persists the app language. Only two languages are supported, by design:
 * Persian ("fa", the default) and English ("en").
 *
 * The language is applied without adding a new dependency: the saved locale
 * is installed in [applyLanguage], which [MainActivity.attachBaseContext]
 * uses, so Android picks the matching values-fa / values resources and the
 * correct layout direction for every activity.
 */
object LanguageManager {
    const val PERSIAN = "fa"
    const val ENGLISH = "en"
    const val DEFAULT_LANGUAGE = PERSIAN

    /** The only languages offered anywhere in the UI. */
    val SUPPORTED_LANGUAGES = listOf(PERSIAN, ENGLISH)

    private const val PREFS_NAME = "language_prefs"
    private const val KEY_LANGUAGE = "language"

    fun loadLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
        return if (saved in SUPPORTED_LANGUAGES) saved else DEFAULT_LANGUAGE
    }

    fun saveLanguage(context: Context, language: String) {
        val code = if (language in SUPPORTED_LANGUAGES) language else DEFAULT_LANGUAGE
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, code)
            .apply()
    }

    fun isPersian(context: Context): Boolean = loadLanguage(context) == PERSIAN

    fun isPersian(language: String): Boolean = language == PERSIAN

    fun layoutDirection(language: String): LayoutDirection =
        if (language == PERSIAN) LayoutDirection.Rtl else LayoutDirection.Ltr

    /**
     * Returns a context whose resources use [language]. Callers must use the
     * returned context (e.g. as the base context of an activity) for the
     * matching string resources to be loaded.
     */
    fun applyLanguage(context: Context, language: String = loadLanguage(context)): Context {
        val code = if (language in SUPPORTED_LANGUAGES) language else DEFAULT_LANGUAGE
        val locale = Locale(code)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLayoutDirection(locale)
        }
        return context.createConfigurationContext(config)
    }
}
