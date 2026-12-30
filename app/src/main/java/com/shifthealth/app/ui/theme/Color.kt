package com.shifthealth.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType

// ==================== Nature Light Mode ("Khu vườn ban mai") ====================
val LightBackground = Color(0xFFF4FAF5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSoftGreen = Color(0xFFEDF7EE)
val LightSurfaceSoftPink = Color(0xFFFFF3F5)
val LightOutline = Color(0xFFDCEBD9)
val LightOutlineVariant = Color(0xFFE5F0E3)

val LightPrimary = Color(0xFF43A062)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD7F2DF)
val LightOnPrimaryContainer = Color(0xFF154728)

val LightSecondary = Color(0xFFEC8FA8)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFE4EC)
val LightOnSecondaryContainer = Color(0xFF69243A)

val LightTertiary = Color(0xFFE57373)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFDE2E2)
val LightOnTertiaryContainer = Color(0xFF6E2020)

val LightOnBackground = Color(0xFF1E2D24)
val LightOnSurfaceVariant = Color(0xFF556B5E)

// ==================== Nature Dark Mode ("Khu vườn đêm trăng") ====================
val DarkBackground = Color(0xFF101914)
val DarkSurface = Color(0xFF19261F)
val DarkSurfaceElevated = Color(0xFF213229)
val DarkSurfaceSoftPink = Color(0xFF261E24)
val DarkOutline = Color(0xFF2C4236)
val DarkOutlineVariant = Color(0xFF23352B)

val DarkPrimary = Color(0xFF7DD39A)
val DarkOnPrimary = Color(0xFF0E331B)
val DarkPrimaryContainer = Color(0xFF214A31)
val DarkOnPrimaryContainer = Color(0xFFC9F2D6)

val DarkSecondary = Color(0xFFF2A7BA)
val DarkOnSecondary = Color(0xFF4D1627)
val DarkSecondaryContainer = Color(0xFF4A2531)
val DarkOnSecondaryContainer = Color(0xFFFFD9E3)

val DarkTertiary = Color(0xFFEF8E8E)
val DarkOnTertiary = Color(0xFF4F1414)
val DarkTertiaryContainer = Color(0xFF4E2323)
val DarkOnTertiaryContainer = Color(0xFFFFDADA)

val DarkOnBackground = Color(0xFFE8F3EB)
val DarkOnSurfaceVariant = Color(0xFF9DB3A5)

// ==================== Warrior Dark Mode ("Đêm Huyết Chiến") ====================
val WarriorDarkBackground = Color(0xFF120B0C)
val WarriorDarkSurface = Color(0xFF1D1214)
val WarriorDarkSurfaceElevated = Color(0xFF28181B)
val WarriorDarkSurfaceQuote = Color(0xFF251416)
val WarriorDarkOutline = Color(0xFF44262A)
val WarriorDarkOutlineVariant = Color(0xFF331B1F)

val WarriorDarkPrimary = Color(0xFFE53935)
val WarriorDarkOnPrimary = Color(0xFFFFFFFF)
val WarriorDarkPrimaryContainer = Color(0xFF4A1416)
val WarriorDarkOnPrimaryContainer = Color(0xFFFFDAD6)

val WarriorDarkSecondary = Color(0xFFE5A94C)
val WarriorDarkOnSecondary = Color(0xFF2C1A00)
val WarriorDarkSecondaryContainer = Color(0xFF473114)
val WarriorDarkOnSecondaryContainer = Color(0xFFFFE2B6)

val WarriorDarkTertiary = Color(0xFFFF7043)
val WarriorDarkOnTertiary = Color(0xFF3A1105)
val WarriorDarkTertiaryContainer = Color(0xFF4E2115)
val WarriorDarkOnTertiaryContainer = Color(0xFFFFDBD1)

val WarriorDarkOnBackground = Color(0xFFF5ECEA)
val WarriorDarkOnSurfaceVariant = Color(0xFFBBA3A1)

// ==================== Warrior Light Mode ("Sa Trường Bình Minh") ====================
val WarriorLightBackground = Color(0xFFFAF3F1)
val WarriorLightSurface = Color(0xFFFFFFFF)
val WarriorLightSurfaceAccent = Color(0xFFF7E8E6)
val WarriorLightSurfaceQuote = Color(0xFFFBF0EC)
val WarriorLightOutline = Color(0xFFE6CECA)
val WarriorLightOutlineVariant = Color(0xFFEFE0DD)

val WarriorLightPrimary = Color(0xFFB71C1C)
val WarriorLightOnPrimary = Color(0xFFFFFFFF)
val WarriorLightPrimaryContainer = Color(0xFFFCDAD7)
val WarriorLightOnPrimaryContainer = Color(0xFF5C0B0B)

val WarriorLightSecondary = Color(0xFFA66E24)
val WarriorLightOnSecondary = Color(0xFFFFFFFF)
val WarriorLightSecondaryContainer = Color(0xFFFCE8C8)
val WarriorLightOnSecondaryContainer = Color(0xFF452A06)

val WarriorLightTertiary = Color(0xFFD84315)
val WarriorLightOnTertiary = Color(0xFFFFFFFF)
val WarriorLightTertiaryContainer = Color(0xFFFBE0D7)
val WarriorLightOnTertiaryContainer = Color(0xFF541806)

val WarriorLightOnBackground = Color(0xFF241414)
val WarriorLightOnSurfaceVariant = Color(0xFF6E5252)

// ==================== Shift Badge Colors (Theme-Aware) ====================
@Composable
fun shiftColor(shift: ShiftType): Color {
    val extended = LocalGardenColors.current
    val isDark = extended.isDark
    if (extended.isWarrior) {
        return when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE5A94C) else Color(0xFFA66E24)
            ShiftType.K2 -> if (isDark) Color(0xFFFF7043) else Color(0xFFD84315)
            ShiftType.K3 -> if (isDark) Color(0xFFE53935) else Color(0xFFB71C1C)
            ShiftType.OFF -> if (isDark) Color(0xFF90CAF9) else Color(0xFF3E6B89)
        }
    }
    return when (shift) {
        ShiftType.K1 -> if (isDark) Color(0xFFF6C85F) else Color(0xFFC97B16)
        ShiftType.K2 -> if (isDark) Color(0xFFEF9A8A) else Color(0xFFD65E5E)
        ShiftType.K3 -> if (isDark) Color(0xFFF2A7BA) else Color(0xFFC85D82)
        ShiftType.OFF -> if (isDark) DarkPrimary else LightPrimary
    }
}
