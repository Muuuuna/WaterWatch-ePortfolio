package com.example.a206714_yurunhe_rimaniza_project2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Cyan,
    onPrimary = Color.White,
    primaryContainer = CyanLight,
    onPrimaryContainer = Color(0xFF00363D),
    secondary = Amber,
    onSecondary = Color(0xFF3E2723),
    secondaryContainer = AmberLight,
    onSecondaryContainer = Color(0xFF3E2723),
    tertiary = TealAccent,
    onTertiary = Color.White,
    tertiaryContainer = CyanLight,
    onTertiaryContainer = Color(0xFF00363D),
    background = PageBg,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = Color(0xFF006064),
    outline = Color(0xFF90A4AE),
    error = PoorRed,
    onError = Color.White,
    errorContainer = PoorContainer,
    onErrorContainer = Color(0xFF7F0000)
)

@Composable
fun WaterWatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = WaterTypography,
        content = content
    )
}
