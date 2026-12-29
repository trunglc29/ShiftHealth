package com.shifthealth.app.domain

import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.ShiftType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

sealed interface SleepEvaluationResult {
    data object Invalid : SleepEvaluationResult
    data class TooShort(val durationMinutes: Int) : SleepEvaluationResult
    data class ExcludedDuringWorkShift(
        val durationMinutes: Int,
        val overlapMinutes: Int,
        val shiftType: ShiftType
    ) : SleepEvaluationResult
    data class Recorded(val session: SleepSessionEntity) : SleepEvaluationResult
}

class SleepAnalyzer(
    private val repository: ShiftHealthRepository
) {
    companion object {
        private const val MAX_AUTO_SLEEP_MINUTES = 20 * 60
        private const val WORK_OVERLAP_EXCLUSION_RATIO = 0.40
    }

    suspend fun evaluateIdleWindow(
        startMillis: Long,
        endMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SleepEvaluationResult {
        if (startMillis <= 0L || endMillis <= startMillis) {
            return SleepEvaluationResult.Invalid
        }

        val durationMillis = endMillis - startMillis
        val durationMinutes = (durationMillis / 60_000L).toInt()
        val settings = repository.preferences.getUserSettings()
        val thresholdMinutes = settings.sleepThresholdMinutes

        if (durationMinutes < thresholdMinutes) {
            return SleepEvaluationResult.TooShort(durationMinutes)
        }

        if (durationMinutes > MAX_AUTO_SLEEP_MINUTES) {
            return SleepEvaluationResult.Invalid
        }

        val startZdt = Instant.ofEpochMilli(startMillis).atZone(zoneId)
        val endZdt = Instant.ofEpochMilli(endMillis).atZone(zoneId)
        val startDate = startZdt.toLocalDate()
        val endDate = endZdt.toLocalDate()

        // Check work shifts from (startDate - 1) through endDate to capture K3 spanning midnight
        var totalOverlapMillis = 0L
        var primaryOverlapShift: ShiftType? = null
        var maxSingleShiftOverlap = 0L

        var cursorDate = startDate.minusDays(1)
        while (!cursorDate.isAfter(endDate)) {
            val shift = repository.getResolvedShiftForDate(cursorDate)
            val workInterval = ShiftRotationCalculator.workIntervalFor(cursorDate, shift, zoneId)
            if (workInterval != null) {
                val overlapStart = maxOf(startMillis, workInterval.first)
                val overlapEnd = minOf(endMillis, workInterval.second)
                if (overlapEnd > overlapStart) {
                    val overlap = overlapEnd - overlapStart
                    totalOverlapMillis += overlap
                    if (overlap > maxSingleShiftOverlap) {
                        maxSingleShiftOverlap = overlap
                        primaryOverlapShift = shift
                    }
                }
            }
            cursorDate = cursorDate.plusDays(1)
        }

        val overlapRatio = totalOverlapMillis.toDouble() / durationMillis.toDouble()
        val nonWorkMinutes = ((durationMillis - totalOverlapMillis) / 60_000L).toInt()

        if (overlapRatio >= WORK_OVERLAP_EXCLUSION_RATIO || nonWorkMinutes < thresholdMinutes) {
            return SleepEvaluationResult.ExcludedDuringWorkShift(
                durationMinutes = durationMinutes,
                overlapMinutes = (totalOverlapMillis / 60_000L).toInt(),
                shiftType = primaryOverlapShift ?: ShiftType.K1
            )
        }

        // Prevent duplicate overlap if already saved
        if (repository.hasOverlappingSleep(startMillis, endMillis)) {
            return SleepEvaluationResult.Invalid
        }

        val shiftContext = inferShiftContext(startDate, startZdt.toLocalTime())
        val session = SleepSessionEntity(
            startTimeMillis = startMillis,
            endTimeMillis = endMillis,
            durationMinutes = durationMinutes,
            isManual = false,
            shiftContext = shiftContext.code,
            note = ""
        )
        val insertedId = repository.addSleepSession(session)
        return SleepEvaluationResult.Recorded(session.copy(id = insertedId))
    }

    private suspend fun inferShiftContext(startDate: LocalDate, startTime: LocalTime): ShiftType {
        // Daytime sleep after finishing K3 (23:30 prev day -> 07:30 today)
        val yesterdayShift = repository.getResolvedShiftForDate(startDate.minusDays(1))
        if (yesterdayShift == ShiftType.K3 && startTime.hour in 7..16) {
            return ShiftType.K3
        }
        // Sleep shortly after midnight finishing K2
        if (yesterdayShift == ShiftType.K2 && startTime.hour in 0..4) {
            return ShiftType.K2
        }
        // Sleep in evening preparing for tomorrow's K1
        val tomorrowShift = repository.getResolvedShiftForDate(startDate.plusDays(1))
        if (tomorrowShift == ShiftType.K1 && startTime.hour >= 20) {
            return ShiftType.K1
        }
        return repository.getResolvedShiftForDate(startDate)
    }
}
