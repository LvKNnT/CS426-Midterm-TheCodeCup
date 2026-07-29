package com.LvKNnT.thecodecup

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Lightweight per-app locale switching without pulling in AppCompat. The chosen language is stored
 * in plain SharedPreferences (read synchronously at startup) and applied by wrapping the Activity's
 * base context in [wrap]. Toggling calls [setLanguage] + `Activity.recreate()` so the whole UI
 * re-composes against the new `values-<lang>` resources.
 */
object LocaleManager {
    private const val PREFS = "app_locale_prefs"
    private const val KEY_LANG = "lang"

    const val EN = "en"
    const val VI = "vi"

    fun getLanguage(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LANG, EN) ?: EN

    fun setLanguage(context: Context, lang: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, lang).apply()
    }

    /** Returns a context whose resources resolve against the stored language. */
    fun wrap(context: Context): Context {
        val locale = Locale(getLanguage(context))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
