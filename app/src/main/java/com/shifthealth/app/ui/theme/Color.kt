package com.shifthealth.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeStyle

// ==================== Shared Semantic Status Colors ====================
val SemanticSuccessLight = Color(0xFF2E8B57)
val SemanticSuccessDark = Color(0xFF5EC28E)
val SemanticWarningLight = Color(0xFFD95F02)
val SemanticWarningDark = Color(0xFFFF8A50)

// ==================== 1. Nature Light ("Khu Vườn Ban Mai") ====================
val LightBackground = Color(0xFFF4F7F0)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSoftGreen = Color(0xFFEBF3E8)
val LightSurfaceSoftPink = Color(0xFFFDF2F5)
val LightOutline = Color(0xFFD5E4CE)
val LightOutlineVariant = Color(0xFFE3EFE0)

val LightPrimary = Color(0xFF2E7D52)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDAF0E2)
val LightOnPrimaryContainer = Color(0xFF103B24)

val LightSecondary = Color(0xFFE27D98)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFCE8EE)
val LightOnSecondaryContainer = Color(0xFF661E33)

val LightTertiary = Color(0xFFE58A65)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFCE9E1)
val LightOnTertiaryContainer = Color(0xFF612B14)

val LightOnBackground = Color(0xFF223026)
val LightOnSurfaceVariant = Color(0xFF586B5D)

// ==================== 2. Nature Dark ("Rừng Rêu Đêm") ====================
val DarkBackground = Color(0xFF182920)
val DarkSurface = Color(0xFF21362B)
val DarkSurfaceElevated = Color(0xFF294235)
val DarkSurfaceSoftPink = Color(0xFF27352D)
val DarkOutline = Color(0xFF385747)
val DarkOutlineVariant = Color(0xFF2D473A)

val DarkPrimary = Color(0xFF72C496)
val DarkOnPrimary = Color(0xFF0E301E)
val DarkPrimaryContainer = Color(0xFF254736)
val DarkOnPrimaryContainer = Color(0xFFD3F3DF)

val DarkSecondary = Color(0xFFE5BE67)
val DarkOnSecondary = Color(0xFF3A2D0B)
val DarkSecondaryContainer = Color(0xFF453A1E)
val DarkOnSecondaryContainer = Color(0xFFFBE9BA)

val DarkTertiary = Color(0xFFE598A8)
val DarkOnTertiary = Color(0xFF4D1B27)
val DarkTertiaryContainer = Color(0xFF492931)
val DarkOnTertiaryContainer = Color(0xFFFFDCE4)

val DarkOnBackground = Color(0xFFEDF3EB)
val DarkOnSurfaceVariant = Color(0xFFA7C0B0)

// ==================== 3. Warrior Light ("Sa Trường Bình Minh") ====================
val WarriorLightBackground = Color(0xFFFAF3EF)
val WarriorLightSurface = Color(0xFFFFFFFF)
val WarriorLightSurfaceAccent = Color(0xFFF6E9E4)
val WarriorLightSurfaceQuote = Color(0xFFFBF0EC)
val WarriorLightOutline = Color(0xFFE5CFC9)
val WarriorLightOutlineVariant = Color(0xFFEFE0DA)

val WarriorLightPrimary = Color(0xFFB71C1C)
val WarriorLightOnPrimary = Color(0xFFFFFFFF)
val WarriorLightPrimaryContainer = Color(0xFFFCDAD7)
val WarriorLightOnPrimaryContainer = Color(0xFF5C0B0B)

val WarriorLightSecondary = Color(0xFFA86F24)
val WarriorLightOnSecondary = Color(0xFFFFFFFF)
val WarriorLightSecondaryContainer = Color(0xFFFCE8C8)
val WarriorLightOnSecondaryContainer = Color(0xFF452A06)

val WarriorLightTertiary = Color(0xFFD84315)
val WarriorLightOnTertiary = Color(0xFFFFFFFF)
val WarriorLightTertiaryContainer = Color(0xFFFBE0D7)
val WarriorLightOnTertiaryContainer = Color(0xFF541806)

val WarriorLightOnBackground = Color(0xFF2C1919)
val WarriorLightOnSurfaceVariant = Color(0xFF6E5252)

// ==================== 4. Warrior Dark ("Đêm Huyết Chiến") ====================
val WarriorDarkBackground = Color(0xFF241416)
val WarriorDarkSurface = Color(0xFF301B1E)
val WarriorDarkSurfaceElevated = Color(0xFF3B2226)
val WarriorDarkSurfaceQuote = Color(0xFF361E22)
val WarriorDarkOutline = Color(0xFF573338)
val WarriorDarkOutlineVariant = Color(0xFF45272C)

val WarriorDarkPrimary = Color(0xFFE04844)
val WarriorDarkBannerMuted = Color(0xFFC64848)
val WarriorDarkOnPrimary = Color(0xFFFFFFFF)
val WarriorDarkPrimaryContainer = Color(0xFF591D20)
val WarriorDarkOnPrimaryContainer = Color(0xFFFFDAD6)

val WarriorDarkSecondary = Color(0xFFE5A94C)
val WarriorDarkOnSecondary = Color(0xFF2E1B02)
val WarriorDarkSecondaryContainer = Color(0xFF4F3818)
val WarriorDarkOnSecondaryContainer = Color(0xFFFFE2B6)

val WarriorDarkTertiary = Color(0xFFFF784E)
val WarriorDarkOnTertiary = Color(0xFF3B1206)
val WarriorDarkTertiaryContainer = Color(0xFF542519)
val WarriorDarkOnTertiaryContainer = Color(0xFFFFDBD1)

val WarriorDarkOnBackground = Color(0xFFF6ECEA)
val WarriorDarkOnSurfaceVariant = Color(0xFFC4AAA7)

// ==================== 5. Cultivation Light ("Thanh Vân Ngọc Giản") ====================
val CultivationLightBackground = Color(0xFFF5F2E9)
val CultivationLightSurface = Color(0xFFFFFFFF)
val CultivationLightSurfaceAccent = Color(0xFFEDF2EC)
val CultivationLightSurfaceQuote = Color(0xFFF8F4EA)
val CultivationLightOutline = Color(0xFFDCD8C8)
val CultivationLightOutlineVariant = Color(0xFFE8E4D6)

val CultivationLightPrimary = Color(0xFF2C7A5B)
val CultivationLightOnPrimary = Color(0xFFFFFFFF)
val CultivationLightPrimaryContainer = Color(0xFFDCF0E6)
val CultivationLightOnPrimaryContainer = Color(0xFF103C2B)

val CultivationLightSecondary = Color(0xFFC68B2C)
val CultivationLightOnSecondary = Color(0xFFFFFFFF)
val CultivationLightSecondaryContainer = Color(0xFFFBF0D9)
val CultivationLightOnSecondaryContainer = Color(0xFF4C3207)

val CultivationLightTertiary = Color(0xFF8A568C)
val CultivationLightOnTertiary = Color(0xFFFFFFFF)
val CultivationLightTertiaryContainer = Color(0xFFF2E5F3)
val CultivationLightOnTertiaryContainer = Color(0xFF3E1E40)

val CultivationLightOnBackground = Color(0xFF26241E)
val CultivationLightOnSurfaceVariant = Color(0xFF635E52)

// ==================== 6. Cultivation Dark ("Tử Khí Tu Di") ====================
val CultivationDarkBackground = Color(0xFF231A29)
val CultivationDarkSurface = Color(0xFF2E2336)
val CultivationDarkSurfaceElevated = Color(0xFF392C42)
val CultivationDarkSurfaceQuote = Color(0xFF34273D)
val CultivationDarkOutline = Color(0xFF503F5C)
val CultivationDarkOutlineVariant = Color(0xFF41324B)

val CultivationDarkPrimary = Color(0xFFD6A85C)
val CultivationDarkOnPrimary = Color(0xFF332308)
val CultivationDarkPrimaryContainer = Color(0xFF4A3B22)
val CultivationDarkOnPrimaryContainer = Color(0xFFFBE7C0)

val CultivationDarkSecondary = Color(0xFF66B58B)
val CultivationDarkOnSecondary = Color(0xFF0E3021)
val CultivationDarkSecondaryContainer = Color(0xFF234034)
val CultivationDarkOnSecondaryContainer = Color(0xFFD1F2E0)

val CultivationDarkTertiary = Color(0xFFB984C4)
val CultivationDarkOnTertiary = Color(0xFF33183A)
val CultivationDarkTertiaryContainer = Color(0xFF472F4E)
val CultivationDarkOnTertiaryContainer = Color(0xFFF2DEF6)

val CultivationDarkOnBackground = Color(0xFFF2EDE6)
val CultivationDarkOnSurfaceVariant = Color(0xFFB8ACBF)

// ==================== 7. Fire Light ("Ráng Chiều Hồng Hỏa") ====================
val FireWarningLight = Color(0xFFC96A00)
val FireWarningDark = Color(0xFFFFB347)

val FireLightBackground = Color(0xFFFFF5F2)
val FireLightSurface = Color(0xFFFFFFFF)
val FireLightSurfaceAccent = Color(0xFFFDEAE4)
val FireLightSurfaceQuote = Color(0xFFFFF0EB)
val FireLightOutline = Color(0xFFF2CFC6)
val FireLightOutlineVariant = Color(0xFFF7DFD8)

val FireLightPrimary = Color(0xFFD9483B)
val FireLightOnPrimary = Color(0xFFFFFFFF)
val FireLightPrimaryContainer = Color(0xFFFFDCD6)
val FireLightOnPrimaryContainer = Color(0xFF5A1610)

val FireLightSecondary = Color(0xFFE86F82)
val FireLightOnSecondary = Color(0xFFFFFFFF)
val FireLightSecondaryContainer = Color(0xFFFFE3E8)
val FireLightOnSecondaryContainer = Color(0xFF621B28)

val FireLightTertiary = Color(0xFFF08A3C)
val FireLightOnTertiary = Color(0xFFFFFFFF)
val FireLightTertiaryContainer = Color(0xFFFFE6D1)
val FireLightOnTertiaryContainer = Color(0xFF5C2B07)

val FireLightOnBackground = Color(0xFF331B19)
val FireLightOnSurfaceVariant = Color(0xFF78524E)

// ==================== 8. Fire Dark ("Hoàng Hôn Hồng Tím" — Rose Twilight, zero brown) ====================
val FireDarkBackground = Color(0xFF241D24)
val FireDarkSurface = Color(0xFF312731)
val FireDarkSurfaceElevated = Color(0xFF3F323F)
val FireDarkSurfaceQuote = Color(0xFF382C38)
val FireDarkOutline = Color(0xFF634E61)
val FireDarkOutlineVariant = Color(0xFF4F3E4E)

val FireDarkPrimary = Color(0xFFFF7268)
val FireDarkBannerMuted = Color(0xFFE05D58)
val FireDarkOnPrimary = Color(0xFF331113)
val FireDarkPrimaryContainer = Color(0xFF592D3A)
val FireDarkOnPrimaryContainer = Color(0xFFFFE0E3)

val FireDarkSecondary = Color(0xFFFF9BB0)
val FireDarkOnSecondary = Color(0xFF3D1420)
val FireDarkSecondaryContainer = Color(0xFF523041)
val FireDarkOnSecondaryContainer = Color(0xFFFFE3EA)

val FireDarkTertiary = Color(0xFFFFB35C)
val FireDarkOnTertiary = Color(0xFF3B2004)
val FireDarkTertiaryContainer = Color(0xFF573E2A)
val FireDarkOnTertiaryContainer = Color(0xFFFFE7C8)

val FireDarkOnBackground = Color(0xFFFFF5F7)
val FireDarkOnSurfaceVariant = Color(0xFFDFC8D2)

val FireSuccessDark = Color(0xFF68CE96)

// ==================== 9. RTOC Light ("Giấy Dó Thủy Mặc" — Hanji Sumi-e) ====================
val RtocLightBackground = Color(0xFFF6F2E8)
val RtocLightSurface = Color(0xFFFFFDF8)
val RtocLightSurfaceAccent = Color(0xFFECEAE0)
val RtocLightSurfaceQuote = Color(0xFFF2EFE4)
val RtocLightOutline = Color(0xFFD5D2C4)
val RtocLightOutlineVariant = Color(0xFFE5E2D5)

val RtocLightPrimary = Color(0xFF3B6E57)
val RtocLightOnPrimary = Color(0xFFFFFFFF)
val RtocLightPrimaryContainer = Color(0xFFDCECE0)
val RtocLightOnPrimaryContainer = Color(0xFF173829)

val RtocLightSecondary = Color(0xFFB3534A)
val RtocLightOnSecondary = Color(0xFFFFFFFF)
val RtocLightSecondaryContainer = Color(0xFFF7DFDC)
val RtocLightOnSecondaryContainer = Color(0xFF541C17)

val RtocLightTertiary = Color(0xFFB88832)
val RtocLightOnTertiary = Color(0xFFFFFFFF)
val RtocLightTertiaryContainer = Color(0xFFF6EAD0)
val RtocLightOnTertiaryContainer = Color(0xFF4D350A)

val RtocLightOnBackground = Color(0xFF262420)
val RtocLightOnSurfaceVariant = Color(0xFF5E5A51)

// ==================== 10. RTOC Dark ("Mặc Đêm Tử Khí" — Twilight Ink-Plum) ====================
val RtocDarkBackground = Color(0xFF221E26)
val RtocDarkSurface = Color(0xFF2D2833)
val RtocDarkSurfaceElevated = Color(0xFF393241)
val RtocDarkSurfaceQuote = Color(0xFF332D3A)
val RtocDarkOutline = Color(0xFF5A5066)
val RtocDarkOutlineVariant = Color(0xFF463E50)

val RtocDarkPrimary = Color(0xFF8CC4A3)
val RtocDarkOnPrimary = Color(0xFF132E20)
val RtocDarkPrimaryContainer = Color(0xFF2A4738)
val RtocDarkOnPrimaryContainer = Color(0xFFD9F0E2)

val RtocDarkSecondary = Color(0xFFE0857C)
val RtocDarkOnSecondary = Color(0xFF3E1512)
val RtocDarkSecondaryContainer = Color(0xFF542C2B)
val RtocDarkOnSecondaryContainer = Color(0xFFFFDFDC)

val RtocDarkTertiary = Color(0xFFE0BA6E)
val RtocDarkOnTertiary = Color(0xFF3B2A07)
val RtocDarkTertiaryContainer = Color(0xFF4D3E1F)
val RtocDarkOnTertiaryContainer = Color(0xFFFFEBC2)

val RtocDarkOnBackground = Color(0xFFF4EFE6)
val RtocDarkOnSurfaceVariant = Color(0xFFC5BCC9)

// ==================== Shift Badge Colors (Zero Blue/Cyan across 5 Skins) ====================
@Composable
fun shiftColor(shift: ShiftType): Color {
    val extended = LocalGardenColors.current
    val isDark = extended.isDark
    return when (extended.themeStyle) {
        ThemeStyle.WARRIOR -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE5A94C) else Color(0xFFA86F24)
            ShiftType.K2 -> if (isDark) Color(0xFFFF784E) else Color(0xFFD84315)
            ShiftType.K3 -> if (isDark) Color(0xFFE04844) else Color(0xFFB71C1C)
            ShiftType.OFF -> if (isDark) SemanticSuccessDark else SemanticSuccessLight
        }
        ThemeStyle.RTOC -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE0BA6E) else Color(0xFFB88832)
            ShiftType.K2 -> if (isDark) Color(0xFFC796D1) else Color(0xFF7D5382)
            ShiftType.K3 -> if (isDark) Color(0xFFE0857C) else Color(0xFFB3534A)
            ShiftType.OFF -> if (isDark) Color(0xFF8CC4A3) else Color(0xFF3B6E57)
        }
        ThemeStyle.CULTIVATION -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFD6A85C) else Color(0xFFC68B2C)
            ShiftType.K2 -> if (isDark) Color(0xFFB984C4) else Color(0xFF8A568C)
            ShiftType.K3 -> if (isDark) Color(0xFFE0916A) else Color(0xFFB35D38)
            ShiftType.OFF -> if (isDark) Color(0xFF66B58B) else Color(0xFF2C7A5B)
        }
        ThemeStyle.FIRE -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFFFB35C) else Color(0xFFC96A00)
            ShiftType.K2 -> if (isDark) Color(0xFFFF9BB0) else Color(0xFFE86F82)
            ShiftType.K3 -> if (isDark) Color(0xFFFF7268) else Color(0xFFD9483B)
            ShiftType.OFF -> if (isDark) FireSuccessDark else SemanticSuccessLight
        }
        ThemeStyle.NATURE -> when (shift) {
            ShiftType.K1 -> if (isDark) Color(0xFFE5BE67) else Color(0xFFC47D1A)
            ShiftType.K2 -> if (isDark) Color(0xFFE598A8) else Color(0xFFD46A7E)
            ShiftType.K3 -> if (isDark) Color(0xFFE8A47C) else Color(0xFFC96844)
            ShiftType.OFF -> if (isDark) DarkPrimary else LightPrimary
        }
    }
}
