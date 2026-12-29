package com.shifthealth.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.shifthealth.app.model.ShiftType

val MidnightBg = Color(0xFF0B1120)
val SurfaceDark = Color(0xFF131C31)
val SurfaceElevated = Color(0xFF1B2740)
val OutlineDark = Color(0xFF2B3B5B)

val SkyPrimary = Color(0xFF38BDF8)
val OnSkyPrimary = Color(0xFF042030)
val SkyContainer = Color(0xFF0E3A54)

val IndigoSleep = Color(0xFF818CF8)
val IndigoSleepContainer = Color(0xFF242958)

val EmeraldSuccess = Color(0xFF34D399)
val AmberWarning = Color(0xFFFBBF24)
val RoseError = Color(0xFFF87171)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

val ShiftK1Color = Color(0xFFF59E0B)
val ShiftK2Color = Color(0xFFFB923C)
val ShiftK3Color = Color(0xFFA78BFA)
val ShiftOffColor = Color(0xFF34D399)

fun shiftColor(shift: ShiftType): Color = when (shift) {
    ShiftType.K1 -> ShiftK1Color
    ShiftType.K2 -> ShiftK2Color
    ShiftType.K3 -> ShiftK3Color
    ShiftType.OFF -> ShiftOffColor
}
