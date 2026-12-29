package com.shifthealth.app.domain

import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.StepSensorState
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Safely computes daily steps from hardware Sensor.TYPE_STEP_COUNTER using a Delta anchor.
 *
 * - Default anchor is -1L (uninitialized), NEVER 0L.
 * - First event after fresh install, backup restore, or manual edit ONLY anchors lastRawSensorSteps
 *   and adds 0 steps, preventing hardware boot-cumulative spikes (e.g. +62,000 steps).
 * - Handles midnight rollovers and device reboots (currentRaw < lastRawSensorSteps) under a Mutex.
 */
class StepCounterEngine(
    private val repository: ShiftHealthRepository
) {
    private val mutex = Mutex()

    companion object {
        private const val MAX_MIDNIGHT_CARRY_DELTA = 2000L
    }

    suspend fun onSensorStepEvent(rawSensorTotal: Float, today: LocalDate = LocalDate.now()): Int {
        val currentRaw = rawSensorTotal.toLong().coerceAtLeast(0L)
        return mutex.withLock {
            val todayKey = today.toString()
            val settings = repository.preferences.getUserSettings()
            val state = repository.preferences.getStepSensorState()
            val existingTodaySteps = repository.getStepsForDate(today)?.steps ?: 0

            val computedTodaySteps: Int = when {
                // Case 1: Uninitialized anchor (-1L) -> first read after install, restore, or manual edit.
                // Anchor to currentRaw and add 0 steps!
                state.lastRawSensorSteps < 0L -> {
                    existingTodaySteps
                }

                // Case 2: Date rolled over to a new day (today != lastSensorDate)
                state.lastSensorDate != todayKey -> {
                    val prevDate = runCatching { LocalDate.parse(state.lastSensorDate) }.getOrNull()
                    val daysBetween = if (prevDate != null) {
                        ChronoUnit.DAYS.between(prevDate, today)
                    } else {
                        Long.MAX_VALUE
                    }
                    val delta = currentRaw - state.lastRawSensorSteps
                    if (daysBetween == 1L && currentRaw >= state.lastRawSensorSteps && delta in 1L until MAX_MIDNIGHT_CARRY_DELTA) {
                        (existingTodaySteps + delta.toInt()).coerceAtLeast(0)
                    } else {
                        // Multiple days elapsed or abnormal jump: simply re-anchor with 0 added
                        existingTodaySteps
                    }
                }

                // Case 3a: Same day, normal forward step increment
                currentRaw >= state.lastRawSensorSteps -> {
                    val delta = (currentRaw - state.lastRawSensorSteps).toInt().coerceAtLeast(0)
                    (existingTodaySteps + delta).coerceAtLeast(0)
                }

                // Case 3b: Same day, hardware counter dropped below lastRawSensorSteps (phone just rebooted to 0)
                else -> {
                    val delta = currentRaw.toInt().coerceAtLeast(0)
                    (existingTodaySteps + delta).coerceAtLeast(0)
                }
            }

            repository.preferences.saveStepSensorState(
                StepSensorState(
                    lastSensorDate = todayKey,
                    lastRawSensorSteps = currentRaw
                )
            )
            repository.saveStepsForDate(today, computedTodaySteps, settings.stepGoal)
            computedTodaySteps
        }
    }

    /**
     * Allows user to manually correct or reset today's step count and re-anchor the sensor to -1L
     * so subsequent hardware steps count cleanly forward from the new value.
     */
    suspend fun setManualStepsForToday(newSteps: Int, today: LocalDate = LocalDate.now()) {
        mutex.withLock {
            val safeSteps = newSteps.coerceIn(0, 200_000)
            val settings = repository.preferences.getUserSettings()
            repository.saveStepsForDate(today, safeSteps, settings.stepGoal)
            repository.preferences.resetStepSensorAnchor()
        }
    }

    /**
     * Resets the hardware sensor anchor to -1L under lock (e.g. right after JSON Backup Restore).
     */
    suspend fun resetAnchorForRestore() {
        mutex.withLock {
            repository.preferences.resetStepSensorAnchor()
        }
    }

    /**
     * Invoked on BOOT_COMPLETED. Never sets anchor to 0L (which could falsely add boot-cumulative steps
     * on quickboot/false broadcasts). Instead, if reboot crossed midnight, resets anchor to -1L;
     * if same day, preserves pre-reboot lastRawSensorSteps so Case 3b naturally detects reset-to-0.
     */
    suspend fun onDeviceRebooted(today: LocalDate = LocalDate.now()) {
        mutex.withLock {
            val todayKey = today.toString()
            val settings = repository.preferences.getUserSettings()
            val existing = repository.getStepsForDate(today)
            if (existing == null) {
                repository.saveStepsForDate(today, 0, settings.stepGoal)
            }
            val state = repository.preferences.getStepSensorState()
            if (state.lastSensorDate != todayKey) {
                repository.preferences.resetStepSensorAnchor()
            }
        }
    }

    /**
     * Ensures today's record exists at midnight rollover even when user is stationary.
     */
    suspend fun ensureTodayInitialized(today: LocalDate = LocalDate.now()): Int {
        return mutex.withLock {
            val settings = repository.preferences.getUserSettings()
            val existing = repository.getStepsForDate(today)
            if (existing == null) {
                repository.saveStepsForDate(today, 0, settings.stepGoal)
                0
            } else {
                existing.steps
            }
        }
    }
}
