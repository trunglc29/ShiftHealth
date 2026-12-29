package com.shifthealth.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ThemeMode

@Immutable
data class GardenExtendedColors(
    val isDark: Boolean,
    val softGreenSurface: Color,
    val softPinkSurface: Color,
    val warning: Color,
    val gold: Color,
    val success: Color
)

val LightGardenExtendedColors = GardenExtendedColors(
    isDark = false,
    softGreenSurface = LightSurfaceSoftGreen,
    softPinkSurface = LightSurfaceSoftPink,
    warning = Color(0xFFC97B16),
    gold = Color(0xFFC88A14),
    success = LightPrimary
)

val DarkGardenExtendedColors = GardenExtendedColors(
    isDark = true,
    softGreenSurface = DarkSurfaceElevated,
    softPinkSurface = DarkSurfaceSoftPink,
    warning = Color(0xFFF6C85F),
    gold = Color(0xFFF6C85F),
    success = DarkPrimary
)

val LocalGardenColors = staticCompositionLocalOf { LightGardenExtendedColors }

private val ShiftHealthLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceSoftGreen,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightTertiary,
    onError = LightOnTertiary,
    errorContainer = LightTertiaryContainer,
    onErrorContainer = LightOnTertiaryContainer
)

private val ShiftHealthDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkTertiary,
    onError = DarkOnTertiary,
    errorContainer = DarkTertiaryContainer,
    onErrorContainer = DarkOnTertiaryContainer
)

@Composable
fun resolveIsDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

@Composable
fun ShiftHealthTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(themeMode)
    val colorScheme = if (isDark) ShiftHealthDarkColorScheme else ShiftHealthLightColorScheme
    val gardenColors = if (isDark) DarkGardenExtendedColors else LightGardenExtendedColors

    CompositionLocalProvider(LocalGardenColors provides gardenColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShiftHealthTypography,
            content = content
        )
    }
}
