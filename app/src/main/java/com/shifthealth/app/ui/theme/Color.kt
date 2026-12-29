package com.shifthealth.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType

// ==================== Light Mode ("Khu vườn ban mai") ====================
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

// ==================== Dark Mode ("Khu vườn đêm trăng") ====================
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

// ==================== Shift Badge Colors (Theme-Aware) ====================
@Composable
fun shiftColor(shift: ShiftType): Color {
    val isDark = LocalGardenColors.current.isDark
    return when (shift) {
        ShiftType.K1 -> if (isDark) Color(0xFFF6C85F) else Color(0xFFC97B16)
        ShiftType.K2 -> if (isDark) Color(0xFFEF9A8A) else Color(0xFFD65E5E)
        ShiftType.K3 -> if (isDark) Color(0xFFF2A7BA) else Color(0xFFC85D82)
        ShiftType.OFF -> if (isDark) DarkPrimary else LightPrimary
    }
}
