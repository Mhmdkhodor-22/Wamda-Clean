package com.aistudio.wamdasocial.krmqvx

import android.os.Bundle
import android.graphics.Color
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.aistudio.wamdasocial.krmqvx.presentation.navigation.AppNavigation
import com.aistudio.wamdasocial.krmqvx.core.theme.WamdaTheme
import com.aistudio.wamdasocial.krmqvx.core.preferences.WamdaPreferences
import com.aistudio.wamdasocial.krmqvx.core.localization.LocalAppStrings
import com.aistudio.wamdasocial.krmqvx.core.localization.ArabicAppStrings
import com.aistudio.wamdasocial.krmqvx.core.localization.EnglishAppStrings

class MainActivity : ComponentActivity() {
    private lateinit var preferences: WamdaPreferences
    private val preferenceListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        when (key) {
            "theme_mode" -> themeMode = preferences.themeMode
            "app_language" -> language = preferences.language
        }
    }
    private var themeMode by mutableStateOf("system")
    private var language by mutableStateOf("ar")

    override fun onCreate(savedInstanceState: Bundle?) {
        preferences = WamdaPreferences(this)
        themeMode = preferences.themeMode
        language = preferences.language
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        // Keep edge-to-edge layout enabled; individual Compose screens handle system-bar and IME insets.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val darkTheme = themeMode == "dark" ||
                (themeMode == "system" && (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
            WamdaTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(
                    LocalAppStrings provides if (language == "ar") ArabicAppStrings else EnglishAppStrings,
                    LocalLayoutDirection provides if (language == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
                ) { AppNavigation() }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        preferences.registerListener(preferenceListener)
    }

    override fun onStop() {
        preferences.unregisterListener(preferenceListener)
        super.onStop()
    }
}
