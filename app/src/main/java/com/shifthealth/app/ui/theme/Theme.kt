package com.shifthealth.app.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import java.time.LocalTime

@Immutable
data class GardenExtendedColors(
    val isDark: Boolean,
    val themeStyle: ThemeStyle = ThemeStyle.NATURE,
    val softGreenSurface: Color,
    val softPinkSurface: Color,
    val warning: Color,
    val gold: Color,
    val success: Color,
    val largeAccentSurface: Color
) {
    val isWarrior: Boolean
        get() = themeStyle == ThemeStyle.WARRIOR

    val isRtoc: Boolean
        get() = themeStyle == ThemeStyle.RTOC

    val isCultivation: Boolean
        get() = themeStyle == ThemeStyle.CULTIVATION || themeStyle == ThemeStyle.RTOC

    val isFire: Boolean
        get() = themeStyle == ThemeStyle.FIRE
}

val LightGardenExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.NATURE,
    softGreenSurface = LightSurfaceSoftGreen,
    softPinkSurface = LightSurfaceSoftPink,
    warning = SemanticWarningLight,
    gold = Color(0xFFC88A14),
    success = SemanticSuccessLight,
    largeAccentSurface = LightPrimary
)

val DarkGardenExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.NATURE,
    softGreenSurface = DarkSurfaceElevated,
    softPinkSurface = DarkSurfaceSoftPink,
    warning = SemanticWarningDark,
    gold = DarkSecondary,
    success = SemanticSuccessDark,
    largeAccentSurface = DarkPrimary
)

val WarriorLightExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.WARRIOR,
    softGreenSurface = WarriorLightSurfaceAccent,
    softPinkSurface = WarriorLightSurfaceQuote,
    warning = SemanticWarningLight,
    gold = WarriorLightSecondary,
    success = SemanticSuccessLight,
    largeAccentSurface = WarriorLightPrimary
)

val WarriorDarkExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.WARRIOR,
    softGreenSurface = WarriorDarkSurfaceElevated,
    softPinkSurface = WarriorDarkSurfaceQuote,
    warning = SemanticWarningDark,
    gold = WarriorDarkSecondary,
    success = SemanticSuccessDark,
    largeAccentSurface = WarriorDarkBannerMuted
)

val CultivationLightExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.CULTIVATION,
    softGreenSurface = CultivationLightSurfaceAccent,
    softPinkSurface = CultivationLightSurfaceQuote,
    warning = SemanticWarningLight,
    gold = CultivationLightSecondary,
    success = SemanticSuccessLight,
    largeAccentSurface = CultivationLightPrimary
)

val CultivationDarkExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.CULTIVATION,
    softGreenSurface = CultivationDarkSurfaceElevated,
    softPinkSurface = CultivationDarkSurfaceQuote,
    warning = SemanticWarningDark,
    gold = CultivationDarkSecondary,
    success = SemanticSuccessDark,
    largeAccentSurface = CultivationDarkPrimary
)

val FireLightExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.FIRE,
    softGreenSurface = FireLightSurfaceAccent,
    softPinkSurface = FireLightSurfaceQuote,
    warning = FireWarningLight,
    gold = FireLightTertiary,
    success = SemanticSuccessLight,
    largeAccentSurface = FireLightPrimary
)

val RtocLightExtendedColors = GardenExtendedColors(
    isDark = false,
    themeStyle = ThemeStyle.RTOC,
    softGreenSurface = RtocLightSurfaceAccent,
    softPinkSurface = RtocLightSurfaceQuote,
    warning = SemanticWarningLight,
    gold = RtocLightTertiary,
    success = SemanticSuccessLight,
    largeAccentSurface = RtocLightPrimary
)

val RtocDarkExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.RTOC,
    softGreenSurface = RtocDarkSurfaceElevated,
    softPinkSurface = RtocDarkSurfaceQuote,
    warning = SemanticWarningDark,
    gold = RtocDarkTertiary,
    success = SemanticSuccessDark,
    largeAccentSurface = RtocDarkPrimary
)

val FireDarkExtendedColors = GardenExtendedColors(
    isDark = true,
    themeStyle = ThemeStyle.FIRE,
    softGreenSurface = FireDarkSurfaceElevated,
    softPinkSurface = FireDarkSurfaceQuote,
    warning = FireWarningDark,
    gold = FireDarkTertiary,
    success = FireSuccessDark,
    largeAccentSurface = FireDarkBannerMuted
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
    error = SemanticWarningLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6D6),
    onErrorContainer = Color(0xFF5C2400)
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
    error = SemanticWarningDark,
    onError = Color(0xFF3E1800),
    errorContainer = Color(0xFF4C2512),
    onErrorContainer = Color(0xFFFFDBC7)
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
    error = SemanticWarningLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6D6),
    onErrorContainer = Color(0xFF5C2400)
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
    error = SemanticWarningDark,
    onError = Color(0xFF3E1800),
    errorContainer = Color(0xFF4C2512),
    onErrorContainer = Color(0xFFFFDBC7)
)

private val CultivationLightColorScheme = lightColorScheme(
    primary = CultivationLightPrimary,
    onPrimary = CultivationLightOnPrimary,
    primaryContainer = CultivationLightPrimaryContainer,
    onPrimaryContainer = CultivationLightOnPrimaryContainer,
    secondary = CultivationLightSecondary,
    onSecondary = CultivationLightOnSecondary,
    secondaryContainer = CultivationLightSecondaryContainer,
    onSecondaryContainer = CultivationLightOnSecondaryContainer,
    tertiary = CultivationLightTertiary,
    onTertiary = CultivationLightOnTertiary,
    tertiaryContainer = CultivationLightTertiaryContainer,
    onTertiaryContainer = CultivationLightOnTertiaryContainer,
    background = CultivationLightBackground,
    onBackground = CultivationLightOnBackground,
    surface = CultivationLightSurface,
    onSurface = CultivationLightOnBackground,
    surfaceVariant = CultivationLightSurfaceAccent,
    onSurfaceVariant = CultivationLightOnSurfaceVariant,
    outline = CultivationLightOutline,
    outlineVariant = CultivationLightOutlineVariant,
    error = SemanticWarningLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6D6),
    onErrorContainer = Color(0xFF5C2400)
)

private val CultivationDarkColorScheme = darkColorScheme(
    primary = CultivationDarkPrimary,
    onPrimary = CultivationDarkOnPrimary,
    primaryContainer = CultivationDarkPrimaryContainer,
    onPrimaryContainer = CultivationDarkOnPrimaryContainer,
    secondary = CultivationDarkSecondary,
    onSecondary = CultivationDarkOnSecondary,
    secondaryContainer = CultivationDarkSecondaryContainer,
    onSecondaryContainer = CultivationDarkOnSecondaryContainer,
    tertiary = CultivationDarkTertiary,
    onTertiary = CultivationDarkOnTertiary,
    tertiaryContainer = CultivationDarkTertiaryContainer,
    onTertiaryContainer = CultivationDarkOnTertiaryContainer,
    background = CultivationDarkBackground,
    onBackground = CultivationDarkOnBackground,
    surface = CultivationDarkSurface,
    onSurface = CultivationDarkOnBackground,
    surfaceVariant = CultivationDarkSurfaceElevated,
    onSurfaceVariant = CultivationDarkOnSurfaceVariant,
    outline = CultivationDarkOutline,
    outlineVariant = CultivationDarkOutlineVariant,
    error = SemanticWarningDark,
    onError = Color(0xFF3E1800),
    errorContainer = Color(0xFF4C2512),
    onErrorContainer = Color(0xFFFFDBC7)
)

private val FireLightColorScheme = lightColorScheme(
    primary = FireLightPrimary,
    onPrimary = FireLightOnPrimary,
    primaryContainer = FireLightPrimaryContainer,
    onPrimaryContainer = FireLightOnPrimaryContainer,
    secondary = FireLightSecondary,
    onSecondary = FireLightOnSecondary,
    secondaryContainer = FireLightSecondaryContainer,
    onSecondaryContainer = FireLightOnSecondaryContainer,
    tertiary = FireLightTertiary,
    onTertiary = FireLightOnTertiary,
    tertiaryContainer = FireLightTertiaryContainer,
    onTertiaryContainer = FireLightOnTertiaryContainer,
    background = FireLightBackground,
    onBackground = FireLightOnBackground,
    surface = FireLightSurface,
    onSurface = FireLightOnBackground,
    surfaceVariant = FireLightSurfaceAccent,
    onSurfaceVariant = FireLightOnSurfaceVariant,
    outline = FireLightOutline,
    outlineVariant = FireLightOutlineVariant,
    error = FireWarningLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6CC),
    onErrorContainer = Color(0xFF5A2E00)
)

private val RtocLightColorScheme = lightColorScheme(
    primary = RtocLightPrimary,
    onPrimary = RtocLightOnPrimary,
    primaryContainer = RtocLightPrimaryContainer,
    onPrimaryContainer = RtocLightOnPrimaryContainer,
    secondary = RtocLightSecondary,
    onSecondary = RtocLightOnSecondary,
    secondaryContainer = RtocLightSecondaryContainer,
    onSecondaryContainer = RtocLightOnSecondaryContainer,
    tertiary = RtocLightTertiary,
    onTertiary = RtocLightOnTertiary,
    tertiaryContainer = RtocLightTertiaryContainer,
    onTertiaryContainer = RtocLightOnTertiaryContainer,
    background = RtocLightBackground,
    onBackground = RtocLightOnBackground,
    surface = RtocLightSurface,
    onSurface = RtocLightOnBackground,
    surfaceVariant = RtocLightSurfaceAccent,
    onSurfaceVariant = RtocLightOnSurfaceVariant,
    outline = RtocLightOutline,
    outlineVariant = RtocLightOutlineVariant,
    error = SemanticWarningLight,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6D6),
    onErrorContainer = Color(0xFF5C2400)
)

private val RtocDarkColorScheme = darkColorScheme(
    primary = RtocDarkPrimary,
    onPrimary = RtocDarkOnPrimary,
    primaryContainer = RtocDarkPrimaryContainer,
    onPrimaryContainer = RtocDarkOnPrimaryContainer,
    secondary = RtocDarkSecondary,
    onSecondary = RtocDarkOnSecondary,
    secondaryContainer = RtocDarkSecondaryContainer,
    onSecondaryContainer = RtocDarkOnSecondaryContainer,
    tertiary = RtocDarkTertiary,
    onTertiary = RtocDarkOnTertiary,
    tertiaryContainer = RtocDarkTertiaryContainer,
    onTertiaryContainer = RtocDarkOnTertiaryContainer,
    background = RtocDarkBackground,
    onBackground = RtocDarkOnBackground,
    surface = RtocDarkSurface,
    onSurface = RtocDarkOnBackground,
    surfaceVariant = RtocDarkSurfaceElevated,
    onSurfaceVariant = RtocDarkOnSurfaceVariant,
    outline = RtocDarkOutline,
    outlineVariant = RtocDarkOutlineVariant,
    error = SemanticWarningDark,
    onError = Color(0xFF3E1800),
    errorContainer = Color(0xFF4C2512),
    onErrorContainer = Color(0xFFFFDBC7)
)

private val FireDarkColorScheme = darkColorScheme(
    primary = FireDarkPrimary,
    onPrimary = FireDarkOnPrimary,
    primaryContainer = FireDarkPrimaryContainer,
    onPrimaryContainer = FireDarkOnPrimaryContainer,
    secondary = FireDarkSecondary,
    onSecondary = FireDarkOnSecondary,
    secondaryContainer = FireDarkSecondaryContainer,
    onSecondaryContainer = FireDarkOnSecondaryContainer,
    tertiary = FireDarkTertiary,
    onTertiary = FireDarkOnTertiary,
    tertiaryContainer = FireDarkTertiaryContainer,
    onTertiaryContainer = FireDarkOnTertiaryContainer,
    background = FireDarkBackground,
    onBackground = FireDarkOnBackground,
    surface = FireDarkSurface,
    onSurface = FireDarkOnBackground,
    surfaceVariant = FireDarkSurfaceElevated,
    onSurfaceVariant = FireDarkOnSurfaceVariant,
    outline = FireDarkOutline,
    outlineVariant = FireDarkOutlineVariant,
    error = FireWarningDark,
    onError = Color(0xFF3E2200),
    errorContainer = Color(0xFF543310),
    onErrorContainer = Color(0xFFFFE2BA)
)

fun shouldForceNightDark(
    autoDarkOnK3OrSleep: Boolean,
    todayShift: ShiftType,
    hourOfDay: Int = LocalTime.now().hour
): Boolean {
    if (!autoDarkOnK3OrSleep) return false
    return todayShift == ShiftType.K3 || hourOfDay >= 22 || hourOfDay < 6
}

@Composable
fun resolveIsDarkTheme(
    themeMode: ThemeMode,
    autoDarkOnK3OrSleep: Boolean = false,
    todayShift: ShiftType = ShiftType.K1
): Boolean {
    if (shouldForceNightDark(autoDarkOnK3OrSleep, todayShift)) return true
    return when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
}

fun resolveIsDarkNonCompose(
    context: Context,
    themeMode: ThemeMode,
    autoDarkOnK3OrSleep: Boolean = false,
    todayShift: ShiftType = ShiftType.K1
): Boolean {
    if (shouldForceNightDark(autoDarkOnK3OrSleep, todayShift)) return true
    return when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> {
            val nightMask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightMask == Configuration.UI_MODE_NIGHT_YES
        }
    }
}

@Composable
fun ShiftHealthTheme(
    themeStyle: ThemeStyle = ThemeStyle.NATURE,
    natureThemeMode: ThemeMode = ThemeMode.LIGHT,
    warriorThemeMode: ThemeMode = ThemeMode.DARK,
    rtocThemeMode: ThemeMode = ThemeMode.LIGHT,
    cultivationThemeMode: ThemeMode = ThemeMode.DARK,
    fireThemeMode: ThemeMode = ThemeMode.DARK,
    autoDarkOnK3OrSleep: Boolean = false,
    todayShift: ShiftType = ShiftType.K1,
    content: @Composable () -> Unit
) {
    val activeMode = when (themeStyle) {
        ThemeStyle.NATURE -> natureThemeMode
        ThemeStyle.WARRIOR -> warriorThemeMode
        ThemeStyle.RTOC -> rtocThemeMode
        ThemeStyle.CULTIVATION -> cultivationThemeMode
        ThemeStyle.FIRE -> fireThemeMode
    }
    val isDark = resolveIsDarkTheme(
        themeMode = activeMode,
        autoDarkOnK3OrSleep = autoDarkOnK3OrSleep,
        todayShift = todayShift
    )
    val colorScheme = when (themeStyle) {
        ThemeStyle.NATURE -> if (isDark) NatureDarkColorScheme else NatureLightColorScheme
        ThemeStyle.WARRIOR -> if (isDark) WarriorDarkColorScheme else WarriorLightColorScheme
        ThemeStyle.RTOC -> if (isDark) RtocDarkColorScheme else RtocLightColorScheme
        ThemeStyle.CULTIVATION -> if (isDark) CultivationDarkColorScheme else CultivationLightColorScheme
        ThemeStyle.FIRE -> if (isDark) FireDarkColorScheme else FireLightColorScheme
    }
    val gardenColors = when (themeStyle) {
        ThemeStyle.NATURE -> if (isDark) DarkGardenExtendedColors else LightGardenExtendedColors
        ThemeStyle.WARRIOR -> if (isDark) WarriorDarkExtendedColors else WarriorLightExtendedColors
        ThemeStyle.RTOC -> if (isDark) RtocDarkExtendedColors else RtocLightExtendedColors
        ThemeStyle.CULTIVATION -> if (isDark) CultivationDarkExtendedColors else CultivationLightExtendedColors
        ThemeStyle.FIRE -> if (isDark) FireDarkExtendedColors else FireLightExtendedColors
    }

    CompositionLocalProvider(LocalGardenColors provides gardenColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShiftHealthTypography,
            content = content
        )
    }
}
