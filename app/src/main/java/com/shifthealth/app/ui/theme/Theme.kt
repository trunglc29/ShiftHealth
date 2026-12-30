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
import com.shifthealth.app.model.ThemeStyle

@Immutable
data class GardenExtendedColors(
    val isDark: Boolean,
    val themeStyle: ThemeStyle = ThemeStyle.NATURE,
    val softGreenSurface: Color,
    val softPinkSurface: Color,
    val warning: Color,
    val gold: Color,
    val success: Color
) {
    val isWarrior: Boolean
        get() = themeStyle == ThemeStyle.WARRIOR
}

val LightGardenExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.NATURE,
    softGreenSurface = LightSurfaceSoftGreen,
    softPinkSurface = LightSurfaceSoftPink,
    warning = Color(0xFFC97B16),
    gold = Color(0xFFC88A14),
    success = LightPrimary
)

val DarkGardenExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.NATURE,
    softGreenSurface = DarkSurfaceElevated,
    softPinkSurface = DarkSurfaceSoftPink,
    warning = Color(0xFFF6C85F),
    gold = Color(0xFFF6C85F),
    success = DarkPrimary
)

val WarriorLightExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.WARRIOR,
    softGreenSurface = WarriorLightSurfaceAccent,
    softPinkSurface = WarriorLightSurfaceQuote,
    warning = WarriorLightTertiary,
    gold = WarriorLightSecondary,
    success = WarriorLightPrimary
)

val WarriorDarkExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.WARRIOR,
    softGreenSurface = WarriorDarkSurfaceElevated,
    softPinkSurface = WarriorDarkSurfaceQuote,
    warning = WarriorDarkTertiary,
    gold = WarriorDarkSecondary,
    success = WarriorDarkSecondary
)

val LocalGardenColors = staticCompositionLocalOf { LightGardenExtendedColors }

private val NatureLightColorScheme = lightColorScheme(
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

private val NatureDarkColorScheme = darkColorScheme(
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

private val WarriorLightColorScheme = lightColorScheme(
    primary = WarriorLightPrimary,
    onPrimary = WarriorLightOnPrimary,
    primaryContainer = WarriorLightPrimaryContainer,
    onPrimaryContainer = WarriorLightOnPrimaryContainer,
    secondary = WarriorLightSecondary,
    onSecondary = WarriorLightOnSecondary,
    secondaryContainer = WarriorLightSecondaryContainer,
    onSecondaryContainer = WarriorLightOnSecondaryContainer,
    tertiary = WarriorLightTertiary,
    onTertiary = WarriorLightOnTertiary,
    tertiaryContainer = WarriorLightTertiaryContainer,
    onTertiaryContainer = WarriorLightOnTertiaryContainer,
    background = WarriorLightBackground,
    onBackground = WarriorLightOnBackground,
    surface = WarriorLightSurface,
    onSurface = WarriorLightOnBackground,
    surfaceVariant = WarriorLightSurfaceAccent,
    onSurfaceVariant = WarriorLightOnSurfaceVariant,
    outline = WarriorLightOutline,
    outlineVariant = WarriorLightOutlineVariant,
    error = WarriorLightTertiary,
    onError = WarriorLightOnTertiary,
    errorContainer = WarriorLightTertiaryContainer,
    onErrorContainer = WarriorLightOnTertiaryContainer
)

private val WarriorDarkColorScheme = darkColorScheme(
    primary = WarriorDarkPrimary,
    onPrimary = WarriorDarkOnPrimary,
    primaryContainer = WarriorDarkPrimaryContainer,
    onPrimaryContainer = WarriorDarkOnPrimaryContainer,
    secondary = WarriorDarkSecondary,
    onSecondary = WarriorDarkOnSecondary,
    secondaryContainer = WarriorDarkSecondaryContainer,
    onSecondaryContainer = WarriorDarkOnSecondaryContainer,
    tertiary = WarriorDarkTertiary,
    onTertiary = WarriorDarkOnTertiary,
    tertiaryContainer = WarriorDarkTertiaryContainer,
    onTertiaryContainer = WarriorDarkOnTertiaryContainer,
    background = WarriorDarkBackground,
    onBackground = WarriorDarkOnBackground,
    surface = WarriorDarkSurface,
    onSurface = WarriorDarkOnBackground,
    surfaceVariant = WarriorDarkSurfaceElevated,
    onSurfaceVariant = WarriorDarkOnSurfaceVariant,
    outline = WarriorDarkOutline,
    outlineVariant = WarriorDarkOutlineVariant,
    error = WarriorDarkTertiary,
    onError = WarriorDarkOnTertiary,
    errorContainer = WarriorDarkTertiaryContainer,
    onErrorContainer = WarriorDarkOnTertiaryContainer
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
    themeStyle: ThemeStyle = ThemeStyle.NATURE,
    natureThemeMode: ThemeMode = ThemeMode.SYSTEM,
    warriorThemeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val activeMode = when (themeStyle) {
        ThemeStyle.NATURE -> natureThemeMode
        ThemeStyle.WARRIOR -> warriorThemeMode
    }
    val isDark = resolveIsDarkTheme(activeMode)
    val colorScheme = when (themeStyle) {
        ThemeStyle.NATURE -> if (isDark) NatureDarkColorScheme else NatureLightColorScheme
        ThemeStyle.WARRIOR -> if (isDark) WarriorDarkColorScheme else WarriorLightColorScheme
    }
    val gardenColors = when (themeStyle) {
        ThemeStyle.NATURE -> if (isDark) DarkGardenExtendedColors else LightGardenExtendedColors
        ThemeStyle.WARRIOR -> if (isDark) WarriorDarkExtendedColors else WarriorLightExtendedColors
    }

    CompositionLocalProvider(LocalGardenColors provides gardenColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShiftHealthTypography,
            content = content
        )
    }
}
