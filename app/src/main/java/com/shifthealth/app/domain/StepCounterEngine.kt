package com.shifthealth.app.domain

import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.StepSensorState
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

/**
 * Safely computes daily steps from hardware Sensor.TYPE_STEP_COUNTER.
 * Guarantees non-negative counts across midnight rollovers and phone reboots.
 */
class StepCounterEngine(
    private val repository: ShiftHealthRepository
) {
    private val mutex = Mutex()

    suspend fun onSensorStepEvent(rawSensorTotal: Float, today: LocalDate = LocalDate.now()): Int {
        return mutex.withLock {
            val todayKey = today.toString()
            val settings = repository.preferences.getUserSettings()
            val state = repository.preferences.getStepSensorState()
            val existingTodayDb = repository.getStepsForDate(today)

            val updatedState: StepSensorState
            val computedSteps: Int

            when {
                // Case 1: First run ever or date rolled over to a new day
                state.trackedDate != todayKey -> {
                    val alreadySavedToday = existingTodayDb?.steps ?: 0
                    updatedState = StepSensorState(
                        trackedDate = todayKey,
                        baseline = rawSensorTotal,
                        carryOver = alreadySavedToday,
                        lastRawValue = rawSensorTotal,
                        rebootPending = false
                    )
                    computedSteps = alreadySavedToday
                }

                // Case 2: Reboot was flagged by BOOT_COMPLETED on the same day
                state.rebootPending -> {
                    // After reboot, hardware counter starts from 0 and counts steps since boot.
                    // Banked steps from before reboot are safely stored in carryOver.
                    val bankedSteps = maxOf(state.carryOver, existingTodayDb?.steps ?: 0)
                    val sinceBootSteps = rawSensorTotal.toInt().coerceAtLeast(0)
                    updatedState = StepSensorState(
                        trackedDate = todayKey,
                        baseline = 0f,
                        carryOver = bankedSteps,
                        lastRawValue = rawSensorTotal,
                        rebootPending = false
                    )
                    computedSteps = (bankedSteps + sinceBootSteps).coerceAtLeast(0)
                }

                // Case 3: Uninitialized baseline on same day
                state.baseline < 0f -> {
                    val alreadySavedToday = maxOf(state.carryOver, existingTodayDb?.steps ?: 0)
                    updatedState = StepSensorState(
                        trackedDate = todayKey,
                        baseline = rawSensorTotal,
                        carryOver = alreadySavedToday,
                        lastRawValue = rawSensorTotal,
                        rebootPending = false
                    )
                    computedSteps = alreadySavedToday
                }

                // Case 4: Sensor counter dropped below baseline or last reading (missed reboot detection)
                rawSensorTotal < state.baseline || (state.lastRawValue >= 0f && rawSensorTotal < state.lastRawValue) -> {
                    val prevSegmentSteps = if (state.lastRawValue >= state.baseline) {
                        (state.lastRawValue - state.baseline).toInt().coerceAtLeast(0)
                    } else {
                        0
                    }
                    val bankedSteps = maxOf(
                        state.carryOver + prevSegmentSteps,
                        existingTodayDb?.steps ?: 0
                    )
                    val sinceResetSteps = rawSensorTotal.toInt().coerceAtLeast(0)
                    updatedState = StepSensorState(
                        trackedDate = todayKey,
                        baseline = 0f,
                        carryOver = bankedSteps,
                        lastRawValue = rawSensorTotal,
                        rebootPending = false
                    )
                    computedSteps = (bankedSteps + sinceResetSteps).coerceAtLeast(0)
                }

                // Case 5: Normal continuous step increment on the same day
                else -> {
                    val delta = (rawSensorTotal - state.baseline).toInt().coerceAtLeast(0)
                    val total = (state.carryOver + delta).coerceAtLeast(0)
                    updatedState = state.copy(
                        lastRawValue = rawSensorTotal,
                        rebootPending = false
                    )
                    computedSteps = total
                }
            }

            repository.preferences.saveStepSensorState(updatedState)
            repository.saveStepsForDate(today, computedSteps, settings.stepGoal)
            computedSteps
        }
    }

    /**
     * Invoked from BOOT_COMPLETED so pre-reboot steps for today are locked into carryOver
     * before the hardware sensor starts reporting from 0 again.
     */
    suspend fun onDeviceRebooted(today: LocalDate = LocalDate.now()) {
        mutex.withLock {
            val todayKey = today.toString()
            val state = repository.preferences.getStepSensorState()
            val existingTodayDb = repository.getStepsForDate(today)

            if (state.trackedDate == todayKey) {
                val prevSegment = if (state.baseline >= 0f && state.lastRawValue >= state.baseline) {
                    (state.lastRawValue - state.baseline).toInt().coerceAtLeast(0)
                } else {
                    0
                }
                val safeBanked = maxOf(
                    state.carryOver + prevSegment,
                    existingTodayDb?.steps ?: 0
                )
                repository.preferences.saveStepSensorState(
                    StepSensorState(
                        trackedDate = todayKey,
                        baseline = 0f,
                        carryOver = safeBanked,
                        lastRawValue = 0f,
                        rebootPending = true
                    )
                )
            } else {
                // Reboot happened across midnight; next sensor event will initialize today cleanly
                val alreadyToday = existingTodayDb?.steps ?: 0
                repository.preferences.saveStepSensorState(
                    StepSensorState(
                        trackedDate = todayKey,
                        baseline = -1f,
                        carryOver = alreadyToday,
                        lastRawValue = -1f,
                        rebootPending = false
                    )
                )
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
