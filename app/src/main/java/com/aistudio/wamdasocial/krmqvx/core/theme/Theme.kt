package com.aistudio.wamdasocial.krmqvx.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WamdaDarkColors = darkColorScheme(
    primary = RoyalIndigo,
    onPrimary = PureWhite,
    secondary = SunsetCoralAmber,
    onSecondary = OffWhite,
    background = Obsidian,
    onBackground = OffWhite,
    surface = ElevatedGlass,
    onSurface = OffWhite,
    surfaceVariant = ElevatedGlass,
    onSurfaceVariant = MutedSlate,
    outline = MutedSlate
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
    outline = CoolBorder
)

@Composable
fun WamdaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WamdaDarkColors else WamdaLightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WamdaTypography,
        content = content
    )
}
