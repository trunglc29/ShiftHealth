package com.shifthealth.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ShiftHealthDarkColorScheme = darkColorScheme(
    primary = SkyPrimary,
    onPrimary = OnSkyPrimary,
    primaryContainer = SkyContainer,
    onPrimaryContainer = TextPrimary,
    secondary = IndigoSleep,
    onSecondary = MidnightBg,
    secondaryContainer = IndigoSleepContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = MidnightBg,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1F2D47),
    error = RoseError,
    onError = MidnightBg
)

@Composable
fun ShiftHealthTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShiftHealthDarkColorScheme,
        typography = ShiftHealthTypography,
        content = content
    )
}
