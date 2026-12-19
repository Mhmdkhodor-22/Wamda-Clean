package com.aistudio.wamdasocial.krmqvx.core.preferences

import android.content.Context

class WamdaPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("wamda_preferences", Context.MODE_PRIVATE)

    var themeMode: String
        get() = preferences.getString(KEY_THEME, "system") ?: "system"
        set(value) = preferences.edit().putString(KEY_THEME, value).apply()

    var language: String
        get() = preferences.getString(KEY_LANGUAGE, "ar") ?: "ar"
        set(value) = preferences.edit().putString(KEY_LANGUAGE, value).apply()

    fun registerListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener) {
        preferences.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: android.content.SharedPreferences.OnSharedPreferenceChangeListener) {
        preferences.unregisterOnSharedPreferenceChangeListener(listener)
    }

    companion object {
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANGUAGE = "app_language"
    }
}
