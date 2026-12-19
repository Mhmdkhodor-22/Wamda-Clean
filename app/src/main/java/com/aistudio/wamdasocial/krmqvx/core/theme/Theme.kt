package com.aistudio.wamdasocial.krmqvx.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat

private val WamdaDarkColors = darkColorScheme(
    primary = Color(0xFF6366F1),
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = OffWhite,
    secondary = Color(0xFFFBBF24),
    onSecondary = Obsidian,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = OffWhite,
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    surfaceContainer = Color(0xFF1E293B),
    outlineVariant = Color(0xFF334155)
)

private val WamdaLightColors = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = PureWhite,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = RoyalIndigo,
    secondary = SunsetCoralAmber,
    onSecondary = DeepCharcoalSlate,
    secondaryContainer = Color(0xFFFFFBEB),
    onSecondaryContainer = DeepCharcoalSlate,
    background = PearlAlabaster,
    onBackground = DeepCharcoalSlate,
    surface = PureWhite,
    onSurface = DeepCharcoalSlate,
    surfaceVariant = PureWhite,
    onSurfaceVariant = MutedCoolGray,
    outline = Color(0xFFE5E7EB),
    surfaceContainer = PureWhite,
    outlineVariant = Color(0xFFE5E7EB)
)

@Composable
fun WamdaTheme(
    darkTheme: Boolean = false,
    fullScreenMedia: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WamdaDarkColors else WamdaLightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowInsetsControllerCompat(window, view).apply {
                isAppearanceLightStatusBars = if (fullScreenMedia) false else !darkTheme
                isAppearanceLightNavigationBars = if (fullScreenMedia) false else !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WamdaTypography,
        content = content
    )
}
