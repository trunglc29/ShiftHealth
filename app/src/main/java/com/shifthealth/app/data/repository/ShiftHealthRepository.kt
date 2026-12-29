package com.shifthealth.app.data.repository

import com.shifthealth.app.data.local.DailyStepsDao
import com.shifthealth.app.data.local.DailyStepsEntity
import com.shifthealth.app.data.local.ShiftScheduleDao
import com.shifthealth.app.data.local.ShiftScheduleEntity
import com.shifthealth.app.data.local.SleepSessionDao
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.data.preferences.UserPreferencesRepository
import com.shifthealth.app.domain.ShiftRotationCalculator
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class ShiftHealthRepository(
    private val dailyStepsDao: DailyStepsDao,
    private val sleepSessionDao: SleepSessionDao,
    private val shiftScheduleDao: ShiftScheduleDao,
    val preferences: UserPreferencesRepository
) {

    val userSettingsFlow: Flow<UserSettings> = preferences.userSettingsFlow

    val allManualShiftsFlow: Flow<Map<String, ShiftType>> = shiftScheduleDao.observeAll().map { list ->
        list.associate { it.date to ShiftType.fromCode(it.shiftType) }
    }

    val allSleepSessionsFlow: Flow<List<SleepSessionEntity>> = sleepSessionDao.observeAll()

    val latestSleepSessionFlow: Flow<SleepSessionEntity?> = sleepSessionDao.observeLatest()

    fun observeStepsForDate(date: LocalDate): Flow<DailyStepsEntity?> {
        return dailyStepsDao.observeByDate(date.toString())
    }

    fun observeStepsFromDate(startDate: LocalDate): Flow<List<DailyStepsEntity>> {
        return dailyStepsDao.observeFromDate(startDate.toString())
    }

    suspend fun getStepsForDate(date: LocalDate): DailyStepsEntity? {
        return dailyStepsDao.getByDate(date.toString())
    }

    suspend fun saveStepsForDate(date: LocalDate, steps: Int, goal: Int) {
        val safeSteps = steps.coerceAtLeast(0)
        dailyStepsDao.upsert(
            DailyStepsEntity(
                date = date.toString(),
                steps = safeSteps,
                goal = goal,
                lastUpdatedMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun getResolvedShiftForDate(date: LocalDate): ShiftType {
        val settings = preferences.getUserSettings()
        val manual = shiftScheduleDao.getByDate(date.toString())
        val map = if (manual != null) {
            mapOf(manual.date to ShiftType.fromCode(manual.shiftType))
        } else {
            emptyMap()
        }
        return ShiftRotationCalculator.resolveShift(date, map, settings)
    }

    suspend fun setManualShift(date: LocalDate, shift: ShiftType) {
        shiftScheduleDao.upsert(
            ShiftScheduleEntity(
                date = date.toString(),
                shiftType = shift.code
            )
        )
    }

    suspend fun clearManualShiftsFrom(fromDate: LocalDate) {
        shiftScheduleDao.deleteFromDate(fromDate.toString())
    }

    suspend fun addSleepSession(session: SleepSessionEntity): Long {
        return sleepSessionDao.insert(session)
    }

    suspend fun updateSleepSession(session: SleepSessionEntity) {
        sleepSessionDao.update(session)
    }

    suspend fun deleteSleepSession(session: SleepSessionEntity) {
        sleepSessionDao.delete(session)
    }

    suspend fun hasOverlappingSleep(startMillis: Long, endMillis: Long): Boolean {
        return sleepSessionDao.findOverlapping(startMillis, endMillis).isNotEmpty()
    }

    suspend fun updateStepGoal(goal: Int) {
        preferences.updateStepGoal(goal)
        val today = LocalDate.now()
        val existing = dailyStepsDao.getByDate(today.toString())
        if (existing != null) {
            dailyStepsDao.upsert(existing.copy(goal = goal))
        }
    }

    suspend fun updateSleepThresholdMinutes(minutes: Int) {
        preferences.updateSleepThresholdMinutes(minutes)
    }

    suspend fun updateAutoRotation(
        enabled: Boolean,
        anchorDate: LocalDate,
        anchorShift: ShiftType,
        daysPerShift: Int = 3
    ) {
        preferences.updateAutoRotation(
            enabled = enabled,
            anchorDate = anchorDate.toString(),
            anchorShift = anchorShift,
            daysPerShift = daysPerShift
        )
        if (enabled) {
            // Clear future manual overrides from anchorDate onward so auto-rotation applies cleanly
            shiftScheduleDao.deleteFromDate(anchorDate.toString())
        }
    }

    suspend fun updateBedtime(shift: ShiftType, config: BedtimeConfig) {
        preferences.updateBedtime(shift, config)
    }
}
