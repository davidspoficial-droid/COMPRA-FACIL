package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.viewmodel.GlowThemePreset

@Composable
fun MarketGlowTheme(
    preset: GlowThemePreset = GlowThemePreset.CYAN,
    content: @Composable () -> Unit
) {
    val dynamicColorScheme = darkColorScheme(
        primary = preset.primaryColor,
        onPrimary = OnPrimaryDark,
        secondary = preset.secondaryColor,
        onSecondary = OnSecondaryDark,
        background = BackgroundDark,
        surface = SurfaceDark,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        error = ErrorDark,
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = dynamicColorScheme,
        typography = Typography,
        content = content
    )
}
