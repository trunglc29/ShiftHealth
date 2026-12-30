package com.shifthealth.app.domain

import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.UserSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object ShiftRotationCalculator {

    fun resolveShift(
        date: LocalDate,
        manualOverrides: Map<String, ShiftType>,
        settings: UserSettings
    ): ShiftType {
        val manual = manualOverrides[date.toString()]
        if (manual != null) return manual

        if (!settings.autoRotateEnabled) {
            return ShiftType.K1
        }

        val anchorDate = runCatching { LocalDate.parse(settings.rotationAnchorDate) }
            .getOrElse { LocalDate.now() }
        val daysPerShift = settings.rotationDaysPerShift.coerceIn(1, 14).toLong()
        val daysBetween = ChronoUnit.DAYS.between(anchorDate, date)
        val blockOffset = Math.floorDiv(daysBetween, daysPerShift)
        val order = ShiftType.rotatingOrder
        val anchorIndex = order.indexOf(settings.rotationAnchorShift).coerceAtLeast(0).toLong()
        val resolvedIndex = Math.floorMod(anchorIndex + blockOffset, order.size.toLong()).toInt()
        return order[resolvedIndex]
    }

    /**
     * Returns [startMillis, endMillis] of active work hours for a shift assigned to payroll [date].
     * Convention:
     * - k1 on day D: 07:30..15:30 on D
     * - k2 on day D: 15:30..23:30 on D
     * - k3 on day D: 23:30 on D-1..07:30 on D (counted to the morning day D)
     * - OFF on day D: null
     */
    fun workIntervalFor(
        date: LocalDate,
        shift: ShiftType,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long>? {
        return when (shift) {
            ShiftType.K1 -> {
                val start = date.atTime(LocalTime.of(7, 30)).atZone(zoneId).toInstant().toEpochMilli()
                val end = date.atTime(LocalTime.of(15, 30)).atZone(zoneId).toInstant().toEpochMilli()
                start to end
            }
            ShiftType.K2 -> {
                val start = date.atTime(LocalTime.of(15, 30)).atZone(zoneId).toInstant().toEpochMilli()
                val end = date.atTime(LocalTime.of(23, 30)).atZone(zoneId).toInstant().toEpochMilli()
                start to end
            }
            ShiftType.K3 -> {
                val start = date.minusDays(1).atTime(LocalTime.of(23, 30)).atZone(zoneId).toInstant().toEpochMilli()
                val end = date.atTime(LocalTime.of(7, 30)).atZone(zoneId).toInstant().toEpochMilli()
                start to end
            }
            ShiftType.OFF -> null
        }
    }
}
