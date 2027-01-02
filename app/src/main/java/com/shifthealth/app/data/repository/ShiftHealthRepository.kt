package com.shifthealth.app.data.repository

import com.shifthealth.app.data.local.DailyStepsDao
import com.shifthealth.app.data.local.DailyStepsEntity
import com.shifthealth.app.data.local.DisciplineStreakDao
import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.data.local.ShiftScheduleDao
import com.shifthealth.app.data.local.ShiftScheduleEntity
import com.shifthealth.app.data.local.SleepSessionDao
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.data.preferences.UserPreferencesRepository
import com.shifthealth.app.domain.ShiftRotationCalculator
import com.shifthealth.app.model.BedtimeAntiDisturbMode
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.DailyLogEntry
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.RecoveryQuestState
import com.shifthealth.app.model.RoadmapState
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.model.WidgetBackgroundStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class ShiftHealthRepository(
    private val dailyStepsDao: DailyStepsDao,
    private val sleepSessionDao: SleepSessionDao,
    private val shiftScheduleDao: ShiftScheduleDao,
    private val disciplineStreakDao: DisciplineStreakDao,
    val preferences: UserPreferencesRepository
) {

    val userSettingsFlow: Flow<UserSettings> = preferences.userSettingsFlow

    val allManualShiftsFlow: Flow<Map<String, ShiftType>> = shiftScheduleDao.observeAll().map { list ->
        list.associate { it.date to ShiftType.fromCode(it.shiftType) }
    }

    val allSleepSessionsFlow: Flow<List<SleepSessionEntity>> = sleepSessionDao.observeAll()

    val confirmedSleepSessionsFlow: Flow<List<SleepSessionEntity>> = sleepSessionDao.observeConfirmed()

    val pendingRestSessionsFlow: Flow<List<SleepSessionEntity>> = sleepSessionDao.observePending()

    val latestSleepSessionFlow: Flow<SleepSessionEntity?> = sleepSessionDao.observeLatest()

    val allDisciplineStreaksFlow: Flow<List<DisciplineStreakEntity>> = disciplineStreakDao.observeAll()

    fun observeStepsForDate(date: LocalDate): Flow<DailyStepsEntity?> {
        return dailyStepsDao.observeByDate(date.toString())
    }

    fun observeStepsFromDate(startDate: LocalDate): Flow<List<DailyStepsEntity>> {
        return dailyStepsDao.observeFromDate(startDate.toString())
    }

    suspend fun getStepsForDate(date: LocalDate): DailyStepsEntity? {
        return dailyStepsDao.getByDate(date.toString())
    }

    suspend fun getAllSteps(): List<DailyStepsEntity> = dailyStepsDao.getAll()

    suspend fun getAllSleepSessions(): List<SleepSessionEntity> = sleepSessionDao.getAll()

    suspend fun getAllShiftSchedules(): List<ShiftScheduleEntity> = shiftScheduleDao.getAll()

    suspend fun getAllDisciplineStreaks(): List<DisciplineStreakEntity> = disciplineStreakDao.getAll()

    suspend fun getDisciplineStreakCount(): Int = disciplineStreakDao.count()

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

    suspend fun setManualShift(date: LocalDate, shift: ShiftType, stampUpdated: Boolean = true) {
        shiftScheduleDao.upsert(
            ShiftScheduleEntity(
                date = date.toString(),
                shiftType = shift.code
            )
        )
        if (stampUpdated) {
            preferences.stampShiftsUpdatedAt()
        }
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

    // Discipline streaks CRUD
    suspend fun addDisciplineStreak(streak: DisciplineStreakEntity): Long {
        return disciplineStreakDao.insert(streak)
    }

    suspend fun addDisciplineStreaksIfNotDuplicate(
        streaks: List<DisciplineStreakEntity>
    ): Pair<Int, Int> {
        val existingKeys = disciplineStreakDao.getAll()
            .map { it.startTimeMillis to it.endTimeMillis }
            .toMutableSet()

        val toInsert = mutableListOf<DisciplineStreakEntity>()
        var skipped = 0
        for (item in streaks) {
            val key = item.startTimeMillis to item.endTimeMillis
            if (existingKeys.add(key)) {
                toInsert.add(item)
            } else {
                skipped++
            }
        }
        if (toInsert.isNotEmpty()) {
            disciplineStreakDao.insertAll(toInsert)
        }
        return toInsert.size to skipped
    }

    suspend fun updateDisciplineStreak(streak: DisciplineStreakEntity) {
        disciplineStreakDao.update(streak)
    }

    suspend fun deleteDisciplineStreak(streak: DisciplineStreakEntity) {
        disciplineStreakDao.delete(streak)
    }

    suspend fun updateCurrentStreakStartTime(startTimeMillis: Long) {
        preferences.updateCurrentStreakStartTime(startTimeMillis)
    }

    suspend fun updateWorkoutWeeklyGoal(goal: Int) {
        preferences.updateWorkoutWeeklyGoal(goal)
    }

    suspend fun toggleWorkoutCompleted(date: LocalDate) {
        preferences.toggleWorkoutCompleted(date.toString())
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
            shiftScheduleDao.deleteFromDate(anchorDate.toString())
        }
    }

    suspend fun updateBedtime(shift: ShiftType, config: BedtimeConfig) {
        preferences.updateBedtime(shift, config)
    }

    suspend fun updateBufferK3Bedtime(config: BedtimeConfig) {
        preferences.updateBufferK3Bedtime(config)
    }

    suspend fun updateTightK2ToK1Bedtime(config: BedtimeConfig) {
        preferences.updateTightK2ToK1Bedtime(config)
    }

    suspend fun updateGoodSleepNotificationEnabled(enabled: Boolean) {
        preferences.updateGoodSleepNotificationEnabled(enabled)
    }

    suspend fun updateWidgetStyle(style: WidgetBackgroundStyle) {
        preferences.updateWidgetStyle(style)
    }

    suspend fun updateWidgetOpacityPercent(percent: Int) {
        preferences.updateWidgetOpacityPercent(percent)
    }

    suspend fun updateWidgetShowGardenDays(show: Boolean) {
        preferences.updateWidgetShowGardenDays(show)
    }

    suspend fun updateGardenAnimationsEnabled(enabled: Boolean) {
        preferences.updateGardenAnimationsEnabled(enabled)
    }

    suspend fun updateThemeStyle(themeStyle: ThemeStyle) {
        preferences.updateThemeStyle(themeStyle)
    }

    suspend fun toggleThemeStyle() {
        preferences.toggleThemeStyle()
    }

    suspend fun updateNatureThemeMode(themeMode: ThemeMode) {
        preferences.updateNatureThemeMode(themeMode)
    }

    suspend fun updateWarriorThemeMode(themeMode: ThemeMode) {
        preferences.updateWarriorThemeMode(themeMode)
    }

    suspend fun updateRtocThemeMode(themeMode: ThemeMode) {
        preferences.updateRtocThemeMode(themeMode)
    }

    suspend fun updateCultivationThemeMode(themeMode: ThemeMode) {
        preferences.updateCultivationThemeMode(themeMode)
    }

    suspend fun updateFireThemeMode(themeMode: ThemeMode) {
        preferences.updateFireThemeMode(themeMode)
    }

    suspend fun updateAutoDarkOnK3OrSleep(enabled: Boolean) {
        preferences.updateAutoDarkOnK3OrSleep(enabled)
    }

    suspend fun updateCultivationTrackMode(mode: CultivationTrackMode) {
        preferences.updateCultivationTrackMode(mode)
    }

    suspend fun updateActiveThemeMode(themeMode: ThemeMode) {
        preferences.updateActiveThemeMode(themeMode)
    }

    suspend fun updateBedtimeAntiDisturbMode(mode: BedtimeAntiDisturbMode) {
        preferences.updateBedtimeAntiDisturbMode(mode)
    }

    suspend fun updateBedtimeIdleThresholdMinutes(minutes: Int) {
        preferences.updateBedtimeIdleThresholdMinutes(minutes)
    }

    suspend fun updateBedtimeRespectDnd(respect: Boolean) {
        preferences.updateBedtimeRespectDnd(respect)
    }

    suspend fun updateSkipNextBedtimeReminderUntil(untilMillis: Long) {
        preferences.updateSkipNextBedtimeReminderUntil(untilMillis)
    }

    suspend fun updateQuoteLanguage(mode: QuoteLanguageMode) {
        preferences.updateQuoteLanguage(mode)
    }

    suspend fun updateShowQuoteTranslation(show: Boolean) {
        preferences.updateShowQuoteTranslation(show)
    }

    suspend fun toggleFavoriteQuote(quoteId: String) {
        preferences.toggleFavoriteQuote(quoteId)
    }

    suspend fun activateRecoveryQuest(triggeredAtMillis: Long) {
        preferences.activateRecoveryQuest(triggeredAtMillis)
    }

    suspend fun updateRecoveryQuestStep(stepIndex: Int, done: Boolean) {
        preferences.updateRecoveryQuestStep(stepIndex, done)
    }

    suspend fun dismissRecoveryQuest() {
        preferences.dismissRecoveryQuest()
    }

    suspend fun updateRoadmapStage(stage: Int) = preferences.updateRoadmapStage(stage)
    suspend fun updateDayTypeOverride(override: String?) = preferences.updateDayTypeOverride(override)
    suspend fun toggleRoadmapMilestone(milestoneId: String) = preferences.toggleRoadmapMilestone(milestoneId)
    suspend fun updateRoadmapCollapsed(collapsed: Boolean) = preferences.updateRoadmapCollapsed(collapsed)
    suspend fun applyMergedRoadmap(roadmap: RoadmapState) = preferences.applyMergedRoadmap(roadmap)
    suspend fun toggleDailyTask(dateIso: String, taskId: String, category: ShortcutCategory) =
        preferences.toggleDailyTask(dateIso, taskId, category)
    suspend fun applyMergedDailyLogs(merged: Map<String, DailyLogEntry>) =
        preferences.applyMergedDailyLogs(merged)
    suspend fun saveShortcuts(shortcuts: List<ShortcutItem>) = preferences.saveShortcuts(shortcuts)
    suspend fun updateGistSyncConfig(token: String, gistId: String) =
        preferences.updateGistSyncConfig(token, gistId)
    suspend fun updateGistSyncAfterSuccess(gistId: String, syncedAtMillis: Long) =
        preferences.updateGistSyncAfterSuccess(gistId, syncedAtMillis)
    suspend fun updateGistAutoSyncEnabled(enabled: Boolean) =
        preferences.updateGistAutoSyncEnabled(enabled)
    suspend fun applyMergedQuotes(
        mode: QuoteLanguageMode,
        showTranslation: Boolean,
        favoriteIds: Set<String>,
        updatedAt: Long
    ) = preferences.applyMergedQuotes(mode, showTranslation, favoriteIds, updatedAt)
    suspend fun applyMergedRecoveryQuest(
        quest: RecoveryQuestState,
        updatedAt: Long
    ) = preferences.applyMergedRecoveryQuest(quest, updatedAt)

    suspend fun applyMergedTheme(
        themeStyle: ThemeStyle,
        natureMode: ThemeMode,
        warriorMode: ThemeMode,
        rtocMode: ThemeMode,
        cultivationMode: ThemeMode,
        fireMode: ThemeMode,
        autoDarkOnK3OrSleep: Boolean,
        updatedAt: Long
    ) = preferences.applyMergedTheme(
        themeStyle = themeStyle,
        natureMode = natureMode,
        warriorMode = warriorMode,
        rtocMode = rtocMode,
        cultivationMode = cultivationMode,
        fireMode = fireMode,
        autoDarkOnK3OrSleep = autoDarkOnK3OrSleep,
        updatedAt = updatedAt
    )

    suspend fun replaceAllDataFromBackup(
        settings: UserSettings,
        sleeps: List<SleepSessionEntity>,
        shifts: List<ShiftScheduleEntity>,
        streaks: List<DisciplineStreakEntity>
    ) {
        sleepSessionDao.deleteAll()
        shiftScheduleDao.deleteAll()
        disciplineStreakDao.deleteAll()

        if (sleeps.isNotEmpty()) sleepSessionDao.insertAll(sleeps)
        if (shifts.isNotEmpty()) shiftScheduleDao.insertAll(shifts)
        if (streaks.isNotEmpty()) disciplineStreakDao.insertAll(streaks)

        preferences.restoreAllSettings(settings)
    }
}
