package com.shifthealth.app.domain

import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.SleepStreakStats
import com.shifthealth.app.model.UserSettings
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

sealed interface SleepEvaluationResult {
    data object Invalid : SleepEvaluationResult
    data class TooShort(val durationMinutes: Int) : SleepEvaluationResult
    data class ExcludedOnline(val durationMinutes: Int) : SleepEvaluationResult
    data class ExcludedDuringWorkShift(
        val durationMinutes: Int,
        val overlapMinutes: Int,
        val shiftType: ShiftType
    ) : SleepEvaluationResult
    data class PendingConfirmation(val session: SleepSessionEntity) : SleepEvaluationResult
    data class Recorded(val session: SleepSessionEntity, val isGoodSleep: Boolean) : SleepEvaluationResult
}

private data class PotentialSleepWindow(
    val startMillis: Long,
    val endMillis: Long,
    val shiftContext: ShiftType,
    val minDurationMinutes: Int,
    val goodSleepMinMinutes: Int,
    val targetBedtimeMillis: Long
)

class SleepAnalyzer(
    private val repository: ShiftHealthRepository
) {
    companion object {
        private const val MAX_AUTO_SLEEP_MINUTES = 20 * 60
        private const val WORK_OVERLAP_EXCLUSION_RATIO = 0.20
        private const val GOOD_SLEEP_LATE_GRACE_MILLIS = 15L * 60_000L
        private const val GOOD_SLEEP_EARLY_WINDOW_MILLIS = 4L * 3_600_000L
        private const val BUFFER_NAP_MIN_MINUTES = 120

        fun computeSleepStreakStats(confirmedSessions: List<SleepSessionEntity>): SleepStreakStats {
            if (confirmedSessions.isEmpty()) return SleepStreakStats()

            val totalGood = confirmedSessions.count { it.isGoodSleep }
            val sortedAsc = confirmedSessions.sortedBy { it.endTimeMillis }

            var best = 0
            var running = 0
            for (session in sortedAsc) {
                if (session.isGoodSleep) {
                    running++
                    if (running > best) best = running
                } else {
                    running = 0
                }
            }

            var current = 0
            for (session in sortedAsc.asReversed()) {
                if (session.isGoodSleep) {
                    current++
                } else {
                    break
                }
            }

            return SleepStreakStats(
                currentStreak = current,
                bestStreak = best,
                totalGoodSleeps = totalGood
            )
        }
    }

    suspend fun evaluateIdleWindow(
        startMillis: Long,
        endMillis: Long,
        wasOfflineAtStart: Boolean,
        wasOfflineAtWake: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SleepEvaluationResult {
        if (startMillis <= 0L || endMillis <= startMillis) {
            return SleepEvaluationResult.Invalid
        }

        // Full duration from exact ACTION_SCREEN_OFF to ACTION_USER_PRESENT (never subtract threshold)
        val durationMillis = endMillis - startMillis
        val durationMinutes = (durationMillis / 60_000L).toInt()
        val settings = repository.preferences.getUserSettings()
        val baseThresholdMinutes = settings.sleepThresholdMinutes

        // Quick reject below absolute minimum (2h buffer nap floor)
        val absoluteFloor = minOf(baseThresholdMinutes, BUFFER_NAP_MIN_MINUTES)
        if (durationMinutes < absoluteFloor) {
            return SleepEvaluationResult.TooShort(durationMinutes)
        }

        if (durationMinutes > MAX_AUTO_SLEEP_MINUTES) {
            return SleepEvaluationResult.Invalid
        }

        val isConfirmedOffline = wasOfflineAtStart && wasOfflineAtWake

        val startZdt = Instant.ofEpochMilli(startMillis).atZone(zoneId)
        val endZdt = Instant.ofEpochMilli(endMillis).atZone(zoneId)
        val startDate = startZdt.toLocalDate()
        val endDate = endZdt.toLocalDate()

        val shiftCache = mutableMapOf<LocalDate, ShiftType>()
        suspend fun shiftOn(date: LocalDate): ShiftType {
            return shiftCache.getOrPut(date) { repository.getResolvedShiftForDate(date) }
        }

        // Condition 3: Work shift exclusion (check D-1 through endDate+1 to capture k3 = D-1 23:30..D 07:30)
        var totalOverlapMillis = 0L
        var primaryOverlapShift: ShiftType? = null
        var maxSingleShiftOverlap = 0L

        var cursorDate = startDate.minusDays(1)
        val lastWorkCheckDate = endDate.plusDays(1)
        while (!cursorDate.isAfter(lastWorkCheckDate)) {
            val shift = shiftOn(cursorDate)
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
        if (overlapRatio > WORK_OVERLAP_EXCLUSION_RATIO) {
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

        // Condition 4: Match against Potential Sleep Windows for (anchorDate -> anchorDate+1) pairs
        val candidateWindows = mutableListOf<PotentialSleepWindow>()
        var anchor = startDate.minusDays(1)
        while (!anchor.isAfter(endDate)) {
            val dayShift = shiftOn(anchor)
            val nextShift = shiftOn(anchor.plusDays(1))
            candidateWindows += buildPotentialWindowsForPair(
                anchorDate = anchor,
                todayShift = dayShift,
                tomorrowShift = nextShift,
                settings = settings,
                zoneId = zoneId
            )
            anchor = anchor.plusDays(1)
        }

        val midpointMillis = startMillis + (durationMillis / 2L)
        val matchedWindow = candidateWindows
            .map { window ->
                val overlap = (minOf(endMillis, window.endMillis) - maxOf(startMillis, window.startMillis))
                    .coerceAtLeast(0L)
                val ratio = overlap.toDouble() / durationMillis.toDouble()
                val midInside = midpointMillis in window.startMillis..window.endMillis
                Triple(window, ratio, midInside)
            }
            .filter { (_, ratio, midInside) ->
                ratio >= 0.60 || (midInside && ratio >= 0.45)
            }
            .maxByOrNull { (_, ratio, _) -> ratio }
            ?.first

        if (matchedWindow != null) {
            if (durationMinutes < matchedWindow.minDurationMinutes) {
                return SleepEvaluationResult.TooShort(durationMinutes)
            }

            // Condition 2: Must be completely offline (Wi-Fi & 4G off) at BOTH screen-off and wake
            // to auto-confirm as Official Sleep; otherwise keep as optional PendingConfirmation
            if (!isConfirmedOffline) {
                val pendingSession = SleepSessionEntity(
                    startTimeMillis = startMillis,
                    endTimeMillis = endMillis,
                    durationMinutes = durationMinutes,
                    isManual = false,
                    shiftContext = matchedWindow.shiftContext.code,
                    note = "",
                    isGoodSleep = false,
                    isConfirmed = false
                )
                val insertedId = repository.addSleepSession(pendingSession)
                return SleepEvaluationResult.PendingConfirmation(pendingSession.copy(id = insertedId))
            }

            val isGoodSleep = evaluateGoodSleepForWindow(
                startMillis = startMillis,
                durationMinutes = durationMinutes,
                window = matchedWindow
            )

            val session = SleepSessionEntity(
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                durationMinutes = durationMinutes,
                isManual = false,
                shiftContext = matchedWindow.shiftContext.code,
                note = "",
                isGoodSleep = isGoodSleep,
                isConfirmed = true
            )
            val insertedId = repository.addSleepSession(session)
            return SleepEvaluationResult.Recorded(
                session = session.copy(id = insertedId),
                isGoodSleep = isGoodSleep
            )
        }

        // Outside potential sleep windows:
        // If Wi-Fi/4G was still ON, ignore cleanly (e.g., phone resting on desk).
        // If completely offline and >= threshold (e.g., daytime nap in airplane mode), offer PendingConfirmation.
        if (!isConfirmedOffline) {
            return SleepEvaluationResult.ExcludedOnline(durationMinutes)
        }
        if (durationMinutes < baseThresholdMinutes) {
            return SleepEvaluationResult.TooShort(durationMinutes)
        }

        val fallbackContext = shiftOn(startDate)
        val pendingSession = SleepSessionEntity(
            startTimeMillis = startMillis,
            endTimeMillis = endMillis,
            durationMinutes = durationMinutes,
            isManual = false,
            shiftContext = fallbackContext.code,
            note = "",
            isGoodSleep = false,
            isConfirmed = false
        )
        val insertedId = repository.addSleepSession(pendingSession)
        return SleepEvaluationResult.PendingConfirmation(pendingSession.copy(id = insertedId))
    }

    /**
     * Evaluates whether a manually entered or newly confirmed sleep session qualifies as Good Sleep.
     */
    suspend fun evaluateGoodSleepForInterval(
        startMillis: Long,
        endMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        if (endMillis <= startMillis) return false
        val durationMillis = endMillis - startMillis
        val durationMinutes = (durationMillis / 60_000L).toInt()
        val settings = repository.preferences.getUserSettings()
        val startDate = Instant.ofEpochMilli(startMillis).atZone(zoneId).toLocalDate()
        val endDate = Instant.ofEpochMilli(endMillis).atZone(zoneId).toLocalDate()

        val windows = mutableListOf<PotentialSleepWindow>()
        var anchor = startDate.minusDays(1)
        while (!anchor.isAfter(endDate)) {
            windows += buildPotentialWindowsForPair(
                anchorDate = anchor,
                todayShift = repository.getResolvedShiftForDate(anchor),
                tomorrowShift = repository.getResolvedShiftForDate(anchor.plusDays(1)),
                settings = settings,
                zoneId = zoneId
            )
            anchor = anchor.plusDays(1)
        }

        val matched = windows
            .map { w ->
                val overlap = (minOf(endMillis, w.endMillis) - maxOf(startMillis, w.startMillis))
                    .coerceAtLeast(0L)
                w to (overlap.toDouble() / durationMillis.toDouble())
            }
            .filter { (_, ratio) -> ratio >= 0.45 }
            .maxByOrNull { (_, ratio) -> ratio }
            ?.first

        return if (matched != null) {
            evaluateGoodSleepForWindow(startMillis, durationMinutes, matched)
        } else {
            durationMinutes >= 420
        }
    }

    private fun evaluateGoodSleepForWindow(
        startMillis: Long,
        durationMinutes: Int,
        window: PotentialSleepWindow
    ): Boolean {
        if (durationMinutes < window.goodSleepMinMinutes) return false
        val latestAllowedStart = window.targetBedtimeMillis + GOOD_SLEEP_LATE_GRACE_MILLIS
        val earliestReasonableStart = window.targetBedtimeMillis - GOOD_SLEEP_EARLY_WINDOW_MILLIS
        return startMillis in earliestReasonableStart..latestAllowedStart
    }

    private fun buildPotentialWindowsForPair(
        anchorDate: LocalDate,
        todayShift: ShiftType,
        tomorrowShift: ShiftType,
        settings: UserSettings,
        zoneId: ZoneId
    ): List<PotentialSleepWindow> {
        val baseMin = settings.sleepThresholdMinutes
        val bufferMin = minOf(baseMin, BUFFER_NAP_MIN_MINUTES)

        fun epoch(date: LocalDate, hour: Int, minute: Int): Long {
            return date.atTime(LocalTime.of(hour, minute)).atZone(zoneId).toInstant().toEpochMilli()
        }

        fun bedtimeEpochEvening(date: LocalDate, config: BedtimeConfig): Long {
            val targetDate = if (config.hour >= 12) date else date.plusDays(1)
            return epoch(targetDate, config.hour, config.minute)
        }

        fun bedtimeEpochMorning(date: LocalDate, config: BedtimeConfig): Long {
            return epoch(date, config.hour, config.minute)
        }

        val list = mutableListOf<PotentialSleepWindow>()

        when (todayShift) {
            ShiftType.K1, ShiftType.OFF -> {
                when (tomorrowShift) {
                    ShiftType.K1, ShiftType.OFF -> {
                        val targetConfig = if (tomorrowShift == ShiftType.K1) {
                            settings.k1Bedtime
                        } else {
                            settings.offBedtime
                        }
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 20, 30),
                            endMillis = epoch(anchorDate.plusDays(1), 9, 30),
                            shiftContext = if (tomorrowShift == ShiftType.K1) ShiftType.K1 else todayShift,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 420,
                            targetBedtimeMillis = bedtimeEpochEvening(anchorDate, targetConfig)
                        )
                    }
                    ShiftType.K2 -> {
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 21, 0),
                            endMillis = epoch(anchorDate.plusDays(1), 12, 30),
                            shiftContext = todayShift,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 420,
                            targetBedtimeMillis = bedtimeEpochEvening(anchorDate, settings.offBedtime)
                        )
                    }
                    ShiftType.K3 -> {
                        // Pre-night-shift buffer nap: 16:00 - 23:15 (min 2h, good sleep >= 3h)
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 16, 0),
                            endMillis = epoch(anchorDate, 23, 15),
                            shiftContext = ShiftType.K3,
                            minDurationMinutes = bufferMin,
                            goodSleepMinMinutes = 180,
                            targetBedtimeMillis = epoch(
                                anchorDate,
                                settings.bufferK3Bedtime.hour,
                                settings.bufferK3Bedtime.minute
                            )
                        )
                    }
                }
            }

            ShiftType.K2 -> {
                when (tomorrowShift) {
                    ShiftType.K1 -> {
                        // Tight turnaround k2 -> k1: 23:35 - 07:15 (good sleep >= 6h)
                        val tightTargetDate = if (settings.tightK2ToK1Bedtime.hour < 12) {
                            anchorDate.plusDays(1)
                        } else {
                            anchorDate
                        }
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 23, 35),
                            endMillis = epoch(anchorDate.plusDays(1), 7, 15),
                            shiftContext = ShiftType.K2,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 360,
                            targetBedtimeMillis = epoch(
                                tightTargetDate,
                                settings.tightK2ToK1Bedtime.hour,
                                settings.tightK2ToK1Bedtime.minute
                            )
                        )
                    }
                    ShiftType.K2, ShiftType.OFF -> {
                        val k2TargetDate = if (settings.k2Bedtime.hour < 12) {
                            anchorDate.plusDays(1)
                        } else {
                            anchorDate
                        }
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 23, 35),
                            endMillis = epoch(anchorDate.plusDays(1), 12, 30),
                            shiftContext = ShiftType.K2,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 420,
                            targetBedtimeMillis = epoch(
                                k2TargetDate,
                                settings.k2Bedtime.hour,
                                settings.k2Bedtime.minute
                            )
                        )
                    }
                    ShiftType.K3 -> {
                        // Edge case: k2 on D ends 23:30, k3 on D+1 starts 23:30 on D -> no gap
                    }
                }
            }

            ShiftType.K3 -> {
                // k3 on anchorDate worked from (anchorDate-1) 23:30 to anchorDate 07:30
                // Daytime recovery sleep: 07:45 - 18:00
                list += PotentialSleepWindow(
                    startMillis = epoch(anchorDate, 7, 45),
                    endMillis = epoch(anchorDate, 18, 0),
                    shiftContext = ShiftType.K3,
                    minDurationMinutes = baseMin,
                    goodSleepMinMinutes = 420,
                    targetBedtimeMillis = bedtimeEpochMorning(anchorDate, settings.k3Bedtime)
                )

                // Plus evening sleep window if next day is OFF, K1, or K2
                when (tomorrowShift) {
                    ShiftType.OFF, ShiftType.K1 -> {
                        val targetConfig = if (tomorrowShift == ShiftType.K1) {
                            settings.k1Bedtime
                        } else {
                            settings.offBedtime
                        }
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 20, 30),
                            endMillis = epoch(anchorDate.plusDays(1), 9, 30),
                            shiftContext = if (tomorrowShift == ShiftType.K1) ShiftType.K1 else ShiftType.OFF,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 420,
                            targetBedtimeMillis = bedtimeEpochEvening(anchorDate, targetConfig)
                        )
                    }
                    ShiftType.K2 -> {
                        list += PotentialSleepWindow(
                            startMillis = epoch(anchorDate, 21, 0),
                            endMillis = epoch(anchorDate.plusDays(1), 12, 30),
                            shiftContext = ShiftType.OFF,
                            minDurationMinutes = baseMin,
                            goodSleepMinMinutes = 420,
                            targetBedtimeMillis = bedtimeEpochEvening(anchorDate, settings.offBedtime)
                        )
                    }
                    ShiftType.K3 -> Unit
                }
            }
        }

        return list
    }
}
