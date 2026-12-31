package com.shifthealth.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeStyle

// ==================== Shared Semantic Status Colors ====================
val SemanticSuccessLight = Color(0xFF2E8B57)
val SemanticSuccessDark = Color(0xFF52B788)
val SemanticWarningLight = Color(0xFFD95F02)
val SemanticWarningDark = Color(0xFFFF8A50)

// ==================== Nature Light Mode ("Khu vườn ban mai") ====================
val LightBackground = Color(0xFFF4F9F5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSoftGreen = Color(0xFFEAF5EE)
val LightSurfaceSoftPink = Color(0xFFFDF2F5)
val LightOutline = Color(0xFFD4E7DA)
val LightOutlineVariant = Color(0xFFE1EFE6)

val LightPrimary = Color(0xFF2E7D56)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFD8F1E2)
val LightOnPrimaryContainer = Color(0xFF0F3B24)

val LightSecondary = Color(0xFFE8829E)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFCE8EE)
val LightOnSecondaryContainer = Color(0xFF651E34)

val LightTertiary = Color(0xFFEF8585)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFDE4E4)
val LightOnTertiaryContainer = Color(0xFF691F1F)

val LightOnBackground = Color(0xFF1C2B22)
val LightOnSurfaceVariant = Color(0xFF556B5E)

// ==================== Nature Dark Mode ("Khu vườn đêm trăng") ====================
val DarkBackground = Color(0xFF0E1914)
val DarkSurface = Color(0xFF16261F)
val DarkSurfaceElevated = Color(0xFF1D3228)
val DarkSurfaceSoftPink = Color(0xFF1E2924)
val DarkOutline = Color(0xFF294437)
val DarkOutlineVariant = Color(0xFF20362C)

val DarkPrimary = Color(0xFF6CC497)
val DarkOnPrimary = Color(0xFF0A2E1B)
val DarkPrimaryContainer = Color(0xFF1C3A2C)
val DarkOnPrimaryContainer = Color(0xFFC8F2DC)

val DarkSecondary = Color(0xFFE5C16C)
val DarkOnSecondary = Color(0xFF382A08)
val DarkSecondaryContainer = Color(0xFF382F18)
val DarkOnSecondaryContainer = Color(0xFFFBE8B6)

val DarkTertiary = Color(0xFF80CBC4)
val DarkOnTertiary = Color(0xFF0B3430)
val DarkTertiaryContainer = Color(0xFF1A3C38)
val DarkOnTertiaryContainer = Color(0xFFC7F2EE)

val DarkOnBackground = Color(0xFFE6EFE9)
val DarkOnSurfaceVariant = Color(0xFF95AEA0)

// ==================== Warrior Dark Mode ("Đêm Huyết Chiến") ====================
val WarriorDarkBackground = Color(0xFF120B0C)
val WarriorDarkSurface = Color(0xFF1D1214)
val WarriorDarkSurfaceElevated = Color(0xFF28181B)
val WarriorDarkSurfaceQuote = Color(0xFF251416)
val WarriorDarkOutline = Color(0xFF44262A)
val WarriorDarkOutlineVariant = Color(0xFF331B1F)

val WarriorDarkPrimary = Color(0xFFE53935)
val WarriorDarkBannerMuted = Color(0xFFC64848)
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

// ==================== Cultivation Light Mode ("Thanh Vân — RTOC") ====================
val CultivationLightBackground = Color(0xFFEFF4F2)
val CultivationLightSurface = Color(0xFFFFFFFF)
val CultivationLightSurfaceAccent = Color(0xFFE7F0ED)
val CultivationLightSurfaceQuote = Color(0xFFF5F8F6)
val CultivationLightOutline = Color(0xFFD2E1DC)
val CultivationLightOutlineVariant = Color(0xFFDEEAE6)

val CultivationLightPrimary = Color(0xFF1F7A6E)
val CultivationLightOnPrimary = Color(0xFFFFFFFF)
val CultivationLightPrimaryContainer = Color(0xFFD7EFEA)
val CultivationLightOnPrimaryContainer = Color(0xFF0C3D36)

val CultivationLightSecondary = Color(0xFFC98E2B)
val CultivationLightOnSecondary = Color(0xFFFFFFFF)
val CultivationLightSecondaryContainer = Color(0xFFFBF0D9)
val CultivationLightOnSecondaryContainer = Color(0xFF4C3207)

val CultivationLightTertiary = Color(0xFF6E5A9E)
val CultivationLightOnTertiary = Color(0xFFFFFFFF)
val CultivationLightTertiaryContainer = Color(0xFFEAE4F8)
val CultivationLightOnTertiaryContainer = Color(0xFF2E2052)

val CultivationLightOnBackground = Color(0xFF1A2624)
val CultivationLightOnSurfaceVariant = Color(0xFF586B68)

// ==================== Cultivation Dark Mode ("Tinh Hà — RTOC") ====================
val CultivationDarkBackground = Color(0xFF0E131D)
val CultivationDarkSurface = Color(0xFF161E2C)
val CultivationDarkSurfaceElevated = Color(0xFF1E283A)
val CultivationDarkSurfaceQuote = Color(0xFF192233)
val CultivationDarkOutline = Color(0xFF2A3852)
val CultivationDarkOutlineVariant = Color(0xFF222E44)

val CultivationDarkPrimary = Color(0xFF6897D4)
val CultivationDarkOnPrimary = Color(0xFF0A1D36)
val CultivationDarkPrimaryContainer = Color(0xFF1C2E4A)
val CultivationDarkOnPrimaryContainer = Color(0xFFD5E6FC)

val CultivationDarkSecondary = Color(0xFFD4AE6A)
val CultivationDarkOnSecondary = Color(0xFF332408)
val CultivationDarkSecondaryContainer = Color(0xFF382E1A)
val CultivationDarkOnSecondaryContainer = Color(0xFFF7E5C0)

val CultivationDarkTertiary = Color(0xFF9683C9)
val CultivationDarkOnTertiary = Color(0xFF221642)
val CultivationDarkTertiaryContainer = Color(0xFF2D2448)
val CultivationDarkOnTertiaryContainer = Color(0xFFE4DCFA)

val CultivationDarkOnBackground = Color(0xFFE5E7EB)
val CultivationDarkOnSurfaceVariant = Color(0xFF93A1B8)

// ==================== Shift Badge Colors (Theme-Aware across Tri-Skin) ====================
@Composable
fun shiftColor(shift: ShiftType): Color {
    val extended = LocalGardenColors.current
    val isDark = extended.isDark
    return when (extended.themeStyle) {
        ThemeStyle.WARRIOR -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE5A94C) else Color(0xFFA66E24)
            ShiftType.K2 -> if (isDark) Color(0xFFFF7043) else Color(0xFFD84315)
            ShiftType.K3 -> if (isDark) Color(0xFFE53935) else Color(0xFFB71C1C)
            ShiftType.OFF -> if (isDark) Color(0xFF90CAF9) else Color(0xFF3E6B89)
        }
        ThemeStyle.CULTIVATION -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFD4AE6A) else Color(0xFFC98E2B)
            ShiftType.K2 -> if (isDark) Color(0xFF9683C9) else Color(0xFF6E5A9E)
            ShiftType.K3 -> if (isDark) Color(0xFF6897D4) else Color(0xFF2F5E9A)
            ShiftType.OFF -> if (isDark) SemanticSuccessDark else CultivationLightPrimary
        }
        ThemeStyle.NATURE -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE5C16C) else Color(0xFFC97B16)
            ShiftType.K2 -> if (isDark) Color(0xFFEF9A8A) else Color(0xFFD65E5E)
            ShiftType.K3 -> if (isDark) Color(0xFF80CBC4) else Color(0xFFC85D82)
            ShiftType.OFF -> if (isDark) DarkPrimary else LightPrimary
        }
    }
}
