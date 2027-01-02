package com.shifthealth.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shifthealth.app.AppContainer
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.domain.GistSyncResult
import com.shifthealth.app.domain.IronWillParser
import com.shifthealth.app.domain.ShiftRotationCalculator
import com.shifthealth.app.domain.SleepAnalyzer
import com.shifthealth.app.model.BackupRestoreSummary
import com.shifthealth.app.model.BedtimeAntiDisturbMode
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.CleanRateStats
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.DaySleepStat
import com.shifthealth.app.model.DayWorkoutStat
import com.shifthealth.app.model.HomeWorkoutType
import com.shifthealth.app.model.IronWillImportResult
import com.shifthealth.app.model.NextBedtimeInfo
import com.shifthealth.app.model.PermissionCheckState
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.SleepStreakStats
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.model.WidgetBackgroundStyle
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.util.NotificationHelper
import com.shifthealth.app.util.PermissionHelper
import com.shifthealth.app.util.ShortcutLauncher
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class ShiftHealthUiState(
    val todayDate: LocalDate = LocalDate.now(),
    val settings: UserSettings = UserSettings(),
    val todayShift: ShiftType = ShiftType.K1,
    val tomorrowShift: ShiftType = ShiftType.K1,
    val yesterdayShift: ShiftType = ShiftType.K1,
    val todayIsManual: Boolean = false,
    val tomorrowIsManual: Boolean = false,
    val upcoming7DayShifts: List<Pair<LocalDate, ShiftType>> = emptyList(),
    val latestSleep: SleepSessionEntity? = null,
    val nextBedtime: NextBedtimeInfo? = null,
    val isWorkoutDoneToday: Boolean = false,
    val weeklyWorkoutsDone: Int = 0,
    val last7DayWorkouts: List<DayWorkoutStat> = emptyList(),
    val todayRecommendedWorkout: HomeWorkoutType = HomeWorkoutType.PUSH_PULL,
    val last7DaySleep: List<DaySleepStat> = emptyList(),
    val sleepHistory: List<SleepSessionEntity> = emptyList(),
    val pendingRestSessions: List<SleepSessionEntity> = emptyList(),
    val sleepStreakStats: SleepStreakStats = SleepStreakStats(),
    val hasGoodK3Sleep: Boolean = false,
    val disciplineStreaks: List<DisciplineStreakEntity> = emptyList(),
    val currentStreakStartMillis: Long = System.currentTimeMillis(),
    val bestHistoricalStreakMillis: Long = 0L,
    val averageHistoricalStreakMillis: Long = 0L,
    val latestResetEndMillis: Long? = null,
    val cleanRateStats: CleanRateStats = CleanRateStats(),
    val permissions: PermissionCheckState = PermissionCheckState()
)

class ShiftHealthViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val repository = container.repository
    private val bedtimeScheduler = container.bedtimeScheduler
    private val sleepWindowScheduler = container.sleepWindowScheduler
    private val backupManager = container.backupManager
    private val gistSyncManager = container.gistSyncManager

    private val permissionFlow = MutableStateFlow(PermissionCheckState())
    private val refreshTickFlow = MutableStateFlow(0L)
    private val _isInitialDataLoaded = MutableStateFlow(false)
    val isInitialDataLoaded: StateFlow<Boolean> = _isInitialDataLoaded.asStateFlow()
    private var autoSyncDebounceJob: Job? = null
    private var lastAutoSyncMillis: Long = 0L

    private val coreDataFlow = combine(
        repository.userSettingsFlow,
        repository.allManualShiftsFlow
    ) { settings, manualShifts ->
        Pair(settings, manualShifts)
    }

    private val auxDataFlow = combine(
        repository.allSleepSessionsFlow,
        repository.allDisciplineStreaksFlow,
        permissionFlow,
        refreshTickFlow
    ) { sleepSessions, disciplineStreaks, permissions, _ ->
        Triple(sleepSessions, disciplineStreaks, permissions)
    }

    val uiState: StateFlow<ShiftHealthUiState> = combine(
        coreDataFlow,
        auxDataFlow
    ) { (settings, manualShifts), (sleepSessions, disciplineStreaks, permissions) ->
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val yesterday = today.minusDays(1)
        val zone = ZoneId.systemDefault()

        val todayShift = ShiftRotationCalculator.resolveShift(today, manualShifts, settings)
        val tomorrowShift = ShiftRotationCalculator.resolveShift(tomorrow, manualShifts, settings)
        val yesterdayShift = ShiftRotationCalculator.resolveShift(yesterday, manualShifts, settings)

        val last7Days = (6L downTo 0L).map { today.minusDays(it) }
        val completedWorkouts = settings.completedWorkoutDates
        val workoutStats = last7Days.map { date ->
            DayWorkoutStat(
                date = date,
                completed = date.toString() in completedWorkouts
            )
        }
        val mondayOfWeek = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val weeklyWorkoutsDone = (0L..6L).count { offset ->
            mondayOfWeek.plusDays(offset).toString() in completedWorkouts
        }
        val isWorkoutDoneToday = today.toString() in completedWorkouts
        val todayRecommendedWorkout = HomeWorkoutType.recommendedFor(today, todayShift)

        val confirmedSleeps = sleepSessions.filter { it.isConfirmed }
        val pendingSleeps = sleepSessions.filter { !it.isConfirmed }
        val sleepStreakStats = SleepAnalyzer.computeSleepStreakStats(confirmedSleeps)
        val hasGoodK3Sleep = confirmedSleeps.any {
            it.isGoodSleep && it.shiftContext.equals(ShiftType.K3.code, ignoreCase = true)
        }

        val sleepByWakeDate = confirmedSleeps.groupBy { session ->
            Instant.ofEpochMilli(session.endTimeMillis).atZone(zone).toLocalDate()
        }
        val sleepStats = last7Days.map { date ->
            val totalMins = sleepByWakeDate[date]?.sumOf { it.durationMinutes } ?: 0
            DaySleepStat(date = date, totalMinutes = totalMins)
        }

        val upcomingShifts = (0L..6L).map { offset ->
            val d = today.plusDays(offset)
            d to ShiftRotationCalculator.resolveShift(d, manualShifts, settings)
        }

        val nextBedtime = BedtimeScheduler.computeNextFromSnapshot(
            now = ZonedDateTime.now(zone),
            settings = settings,
            manualShifts = manualShifts
        )

        val bestHistoricalMillis = disciplineStreaks.maxOfOrNull { it.durationMillis } ?: 0L
        val avgHistoricalMillis = if (disciplineStreaks.isNotEmpty()) {
            disciplineStreaks.sumOf { it.durationMillis } / disciplineStreaks.size
        } else {
            0L
        }
        val activeStart = if (settings.currentStreakStartTimeMillis > 0L) {
            settings.currentStreakStartTimeMillis
        } else {
            System.currentTimeMillis()
        }

        val latestResetEndMillis = disciplineStreaks.maxOfOrNull { it.endTimeMillis }
        val cleanRateStats = computeCleanRateStats(
            streaks = disciplineStreaks,
            journeyStartIso = settings.journeyStartDate,
            today = today,
            zone = zone
        )

        ShiftHealthUiState(
            todayDate = today,
            settings = settings,
            todayShift = todayShift,
            tomorrowShift = tomorrowShift,
            yesterdayShift = yesterdayShift,
            todayIsManual = manualShifts.containsKey(today.toString()),
            tomorrowIsManual = manualShifts.containsKey(tomorrow.toString()),
            upcoming7DayShifts = upcomingShifts,
            latestSleep = confirmedSleeps.firstOrNull(),
            nextBedtime = nextBedtime,
            isWorkoutDoneToday = isWorkoutDoneToday,
            weeklyWorkoutsDone = weeklyWorkoutsDone,
            last7DayWorkouts = workoutStats,
            todayRecommendedWorkout = todayRecommendedWorkout,
            last7DaySleep = sleepStats,
            sleepHistory = confirmedSleeps,
            pendingRestSessions = pendingSleeps,
            sleepStreakStats = sleepStreakStats,
            hasGoodK3Sleep = hasGoodK3Sleep,
            disciplineStreaks = disciplineStreaks,
            currentStreakStartMillis = activeStart,
            bestHistoricalStreakMillis = bestHistoricalMillis,
            averageHistoricalStreakMillis = avgHistoricalMillis,
            latestResetEndMillis = latestResetEndMillis,
            cleanRateStats = cleanRateStats,
            permissions = permissions
        )
    }
        .flowOn(Dispatchers.Default)
        .onEach {
            if (!_isInitialDataLoaded.value) {
                _isInitialDataLoaded.value = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ShiftHealthUiState()
        )

    init {
        // Hydrate permissions asynchronously without blocking Main thread; defer heavy seeding/scheduling
        // until after the first real DataStore + Room frame has hydrated so cold start stays < 1s.
        viewModelScope.launch(Dispatchers.IO) {
            val appContext = getApplication<Application>()
            permissionFlow.value = PermissionHelper.checkAll(appContext)
            _isInitialDataLoaded.first { it }
            IronWillParser.seedFromAssetsIfEmpty(appContext, repository)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            sleepWindowScheduler.scheduleNextSleepCheck()
        }
    }

    fun refreshPermissionsAndSchedule() {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            _isInitialDataLoaded.first { it }
            NotificationHelper.createChannels(context)
            permissionFlow.value = PermissionHelper.checkAll(context)
            refreshTickFlow.value = System.currentTimeMillis()
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            sleepWindowScheduler.scheduleNextSleepCheck()
            QuoteWidgetUpdater.updateAllWidgets(context)
        }
    }

    fun selectShiftForDate(date: LocalDate, shift: ShiftType) {
        viewModelScope.launch {
            repository.setManualShift(date, shift)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            sleepWindowScheduler.scheduleNextSleepCheck()
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            refreshTickFlow.value = System.currentTimeMillis()
            triggerDebouncedAutoSync()
        }
    }

    fun toggleWorkoutForDate(date: LocalDate) {
        viewModelScope.launch {
            repository.toggleWorkoutCompleted(date)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateWorkoutWeeklyGoal(goal: Int) {
        viewModelScope.launch {
            repository.updateWorkoutWeeklyGoal(goal)
        }
    }

    fun updateSleepThresholdMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateSleepThresholdMinutes(minutes)
        }
    }

    fun updateAutoRotation(
        enabled: Boolean,
        anchorDate: LocalDate,
        anchorShift: ShiftType,
        daysPerShift: Int = 3
    ) {
        viewModelScope.launch {
            repository.updateAutoRotation(enabled, anchorDate, anchorShift, daysPerShift)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun updateBedtime(shift: ShiftType, config: BedtimeConfig) {
        viewModelScope.launch {
            repository.updateBedtime(shift, config)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun updateBufferK3Bedtime(config: BedtimeConfig) {
        viewModelScope.launch {
            repository.updateBufferK3Bedtime(config)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun updateTightK2ToK1Bedtime(config: BedtimeConfig) {
        viewModelScope.launch {
            repository.updateTightK2ToK1Bedtime(config)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun updateGoodSleepNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateGoodSleepNotificationEnabled(enabled)
        }
    }

    fun updateWidgetStyle(style: WidgetBackgroundStyle) {
        viewModelScope.launch {
            repository.updateWidgetStyle(style)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun updateWidgetOpacityPercent(percent: Int) {
        viewModelScope.launch {
            repository.updateWidgetOpacityPercent(percent)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun updateWidgetShowGardenDays(show: Boolean) {
        viewModelScope.launch {
            repository.updateWidgetShowGardenDays(show)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun updateGardenAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateGardenAnimationsEnabled(enabled)
        }
    }

    fun updateThemeStyle(themeStyle: ThemeStyle) {
        viewModelScope.launch {
            repository.updateThemeStyle(themeStyle)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun toggleThemeStyle() {
        viewModelScope.launch {
            repository.toggleThemeStyle()
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateNatureThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            repository.updateNatureThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateWarriorThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            repository.updateWarriorThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateRtocThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateRtocThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateCultivationThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCultivationThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateFireThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateFireThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateAutoDarkOnK3OrSleep(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAutoDarkOnK3OrSleep(enabled)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateCultivationTrackMode(mode: CultivationTrackMode) {
        viewModelScope.launch {
            repository.updateCultivationTrackMode(mode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateActiveThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            repository.updateActiveThemeMode(themeMode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateBedtimeAntiDisturbMode(mode: BedtimeAntiDisturbMode) {
        viewModelScope.launch {
            repository.updateBedtimeAntiDisturbMode(mode)
        }
    }

    fun updateBedtimeIdleThresholdMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateBedtimeIdleThresholdMinutes(minutes)
        }
    }

    fun updateBedtimeRespectDnd(respect: Boolean) {
        viewModelScope.launch {
            repository.updateBedtimeRespectDnd(respect)
        }
    }

    fun skipNextBedtimeFor6Hours() {
        viewModelScope.launch {
            val untilMillis = System.currentTimeMillis() + 6L * 3_600_000L
            repository.updateSkipNextBedtimeReminderUntil(untilMillis)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun saveSleepSession(
        existingId: Long?,
        startMillis: Long,
        endMillis: Long,
        shiftContext: ShiftType,
        note: String
    ) {
        if (endMillis <= startMillis) return
        val durationMinutes = ((endMillis - startMillis) / 60_000L).toInt().coerceAtLeast(1)
        viewModelScope.launch {
            val isGood = container.sleepAnalyzer.evaluateGoodSleepForInterval(startMillis, endMillis)
            val entity = SleepSessionEntity(
                id = existingId ?: 0L,
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                durationMinutes = durationMinutes,
                isManual = true,
                shiftContext = shiftContext.code,
                note = note.trim(),
                isGoodSleep = isGood,
                isConfirmed = true
            )
            if (existingId != null && existingId > 0L) {
                repository.updateSleepSession(entity)
            } else {
                repository.addSleepSession(entity)
            }
        }
    }

    fun confirmPendingSleep(session: SleepSessionEntity) {
        viewModelScope.launch {
            val isGood = container.sleepAnalyzer.evaluateGoodSleepForInterval(
                startMillis = session.startTimeMillis,
                endMillis = session.endTimeMillis
            )
            repository.updateSleepSession(
                session.copy(
                    isConfirmed = true,
                    isGoodSleep = isGood
                )
            )
        }
    }

    fun dismissPendingSleep(session: SleepSessionEntity) {
        viewModelScope.launch {
            repository.deleteSleepSession(session)
        }
    }

    fun deleteSleepSession(session: SleepSessionEntity) {
        viewModelScope.launch {
            repository.deleteSleepSession(session)
        }
    }

    // ==================== Discipline Actions ====================

    fun resetCurrentStreak(resetTimeMillis: Long, note: String) {
        viewModelScope.launch {
            val currentStart = repository.preferences.getUserSettings().currentStreakStartTimeMillis
            val validStart = if (currentStart > 0L && currentStart < resetTimeMillis) {
                currentStart
            } else {
                resetTimeMillis
            }
            if (resetTimeMillis > validStart) {
                repository.addDisciplineStreak(
                    DisciplineStreakEntity(
                        id = 0L,
                        startTimeMillis = validStart,
                        endTimeMillis = resetTimeMillis,
                        durationMillis = resetTimeMillis - validStart,
                        note = note.trim()
                    )
                )
            }
            repository.updateCurrentStreakStartTime(resetTimeMillis)
            repository.preferences.stampGardenUpdatedAt()
            repository.activateRecoveryQuest(resetTimeMillis)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            refreshTickFlow.value = System.currentTimeMillis()
            triggerDebouncedAutoSync()
        }
    }

    fun updateQuoteLanguage(mode: QuoteLanguageMode) {
        viewModelScope.launch {
            repository.updateQuoteLanguage(mode)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun updateShowQuoteTranslation(show: Boolean) {
        viewModelScope.launch {
            repository.updateShowQuoteTranslation(show)
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            triggerDebouncedAutoSync()
        }
    }

    fun toggleFavoriteQuote(quoteId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteQuote(quoteId)
            triggerDebouncedAutoSync()
        }
    }

    fun updateRecoveryQuestStep(stepIndex: Int, done: Boolean) {
        viewModelScope.launch {
            repository.updateRecoveryQuestStep(stepIndex, done)
            triggerDebouncedAutoSync()
        }
    }

    fun dismissRecoveryQuest() {
        viewModelScope.launch {
            repository.dismissRecoveryQuest()
            triggerDebouncedAutoSync()
        }
    }

    private fun computeCleanRateStats(
        streaks: List<DisciplineStreakEntity>,
        journeyStartIso: String,
        today: LocalDate,
        zone: ZoneId
    ): CleanRateStats {
        val resetDates = streaks.map { streak ->
            Instant.ofEpochMilli(streak.endTimeMillis).atZone(zone).toLocalDate()
        }.toSet()

        val total30 = 30
        val resetsIn30 = (0L until total30.toLong()).count { offset ->
            today.minusDays(offset) in resetDates
        }
        val clean30 = (total30 - resetsIn30).coerceIn(0, total30)
        val pct30 = ((clean30 * 100.0) / total30.toDouble()).roundToInt().coerceIn(0, 100)

        val journeyStart = runCatching { LocalDate.parse(journeyStartIso) }.getOrElse {
            LocalDate.of(2023, 4, 18)
        }
        val effectiveStart = if (journeyStart.isAfter(today)) today else journeyStart
        val totalAll = (ChronoUnit.DAYS.between(effectiveStart, today) + 1L).coerceAtLeast(1L)
        val resetsAll = resetDates.count { !it.isBefore(effectiveStart) && !it.isAfter(today) }.toLong()
        val cleanAll = (totalAll - resetsAll).coerceAtLeast(0L)
        val pctAll = ((cleanAll * 100.0) / totalAll.toDouble()).roundToInt().coerceIn(0, 100)

        return CleanRateStats(
            cleanDays30 = clean30,
            totalDays30 = total30,
            cleanRate30Percent = pct30,
            cleanDaysAllTime = cleanAll,
            totalDaysAllTime = totalAll,
            cleanRateAllTimePercent = pctAll
        )
    }

    fun editCurrentStreakStartTime(newStartMillis: Long) {
        viewModelScope.launch {
            repository.updateCurrentStreakStartTime(newStartMillis)
            repository.preferences.stampGardenUpdatedAt()
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            refreshTickFlow.value = System.currentTimeMillis()
            triggerDebouncedAutoSync()
        }
    }

    fun saveDisciplineStreak(
        existingId: Long?,
        startMillis: Long,
        endMillis: Long,
        note: String
    ) {
        if (endMillis <= startMillis) return
        viewModelScope.launch {
            val entity = DisciplineStreakEntity(
                id = existingId ?: 0L,
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                durationMillis = endMillis - startMillis,
                note = note.trim()
            )
            if (existingId != null && existingId > 0L) {
                repository.updateDisciplineStreak(entity)
            } else {
                repository.addDisciplineStreak(entity)
            }
            repository.preferences.stampGardenUpdatedAt()
            triggerDebouncedAutoSync()
        }
    }

    fun deleteDisciplineStreak(streak: DisciplineStreakEntity) {
        viewModelScope.launch {
            repository.deleteDisciplineStreak(streak)
            repository.preferences.stampGardenUpdatedAt()
            triggerDebouncedAutoSync()
        }
    }

    fun bulkImportIronWill(
        rawText: String,
        onComplete: (IronWillImportResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                IronWillParser.importFromText(rawText, repository)
            }
            QuoteWidgetUpdater.updateAllWidgets(getApplication())
            refreshTickFlow.value = System.currentTimeMillis()
            triggerDebouncedAutoSync()
            onComplete(result)
        }
    }

    // ==================== Backup & Restore JSON ====================

    fun exportBackupJson(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { backupManager.exportToJsonString() }
            }
            onResult(result)
        }
    }

    fun importBackupJson(
        jsonText: String,
        onResult: (Result<BackupRestoreSummary>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    backupManager.importFromJsonString(jsonText)
                }
            }
            if (result.isSuccess) {
                bedtimeScheduler.scheduleNextBedtimeAlarm()
                sleepWindowScheduler.scheduleNextSleepCheck()
                QuoteWidgetUpdater.updateAllWidgets(getApplication())
                refreshTickFlow.value = System.currentTimeMillis()
            }
            onResult(result)
        }
    }

    // ==================== IELTS 6.5 Roadmap, Shortcuts & Private Gist Sync ====================

    fun updateRoadmapStage(stage: Int) {
        viewModelScope.launch {
            repository.updateRoadmapStage(stage)
            triggerDebouncedAutoSync()
        }
    }

    fun updateDayTypeOverride(override: String?) {
        viewModelScope.launch {
            repository.updateDayTypeOverride(override)
            triggerDebouncedAutoSync()
        }
    }

    fun toggleRoadmapMilestone(milestoneId: String) {
        viewModelScope.launch {
            repository.toggleRoadmapMilestone(milestoneId)
            triggerDebouncedAutoSync()
        }
    }

    fun updateRoadmapCollapsed(collapsed: Boolean) {
        viewModelScope.launch {
            repository.updateRoadmapCollapsed(collapsed)
        }
    }

    fun toggleDailyTask(date: LocalDate, taskId: String, category: ShortcutCategory) {
        viewModelScope.launch {
            repository.toggleDailyTask(date.toString(), taskId, category)
            triggerDebouncedAutoSync()
        }
    }

    fun upsertShortcut(item: ShortcutItem) {
        viewModelScope.launch {
            val current = repository.preferences.getUserSettings().shortcuts.toMutableList()
            val idx = current.indexOfFirst { it.id == item.id }
            if (idx >= 0) {
                current[idx] = item
            } else {
                val maxOrder = current.filter { it.category == item.category }.maxOfOrNull { it.sortOrder } ?: -1
                current.add(item.copy(sortOrder = maxOrder + 1))
            }
            repository.saveShortcuts(current)
        }
    }

    fun deleteShortcut(shortcutId: String) {
        viewModelScope.launch {
            val current = repository.preferences.getUserSettings().shortcuts
            val target = current.firstOrNull { it.id == shortcutId }
            if (target != null && target.copiedInternalPath.isNotBlank()) {
                ShortcutLauncher.deleteInternalPdfCopy(target.copiedInternalPath)
            }
            repository.saveShortcuts(current.filterNot { it.id == shortcutId })
        }
    }

    fun moveShortcut(shortcutId: String, moveUp: Boolean) {
        viewModelScope.launch {
            val all = repository.preferences.getUserSettings().shortcuts
            val target = all.firstOrNull { it.id == shortcutId } ?: return@launch
            val sameCat = all.filter { it.category == target.category }.sortedBy { it.sortOrder }.toMutableList()
            val idx = sameCat.indexOfFirst { it.id == shortcutId }
            val swapIdx = if (moveUp) idx - 1 else idx + 1
            if (idx < 0 || swapIdx !in sameCat.indices) return@launch
            val tmp = sameCat[idx]
            sameCat[idx] = sameCat[swapIdx]
            sameCat[swapIdx] = tmp
            val reindexed = sameCat.mapIndexed { i, it -> it.copy(sortOrder = i) }
            val otherCat = all.filter { it.category != target.category }
            repository.saveShortcuts(otherCat + reindexed)
        }
    }

    fun updateGistSyncConfig(token: String, gistId: String) {
        viewModelScope.launch {
            repository.updateGistSyncConfig(token, gistId)
        }
    }

    fun updateGistAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateGistAutoSyncEnabled(enabled)
        }
    }

    /**
     * Event-driven, zero-background-drain auto-sync:
     * Waits 2.5s after user edits (coalescing rapid clicks into 1 request) and skips silently if offline.
     */
    private fun triggerDebouncedAutoSync() {
        autoSyncDebounceJob?.cancel()
        autoSyncDebounceJob = viewModelScope.launch {
            delay(2_500L)
            runSilentAutoSyncIfReady()
        }
    }

    /**
     * Called on MainActivity.onResume: pulls latest changes from PC Web if >= 45s since last sync.
     * Runs only while app is in foreground and online — zero background battery drain.
     */
    fun syncOnAppResumeIfNeeded() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (now - lastAutoSyncMillis < 45_000L) return@launch
            runSilentAutoSyncIfReady()
        }
    }

    private suspend fun runSilentAutoSyncIfReady() {
        val app = getApplication<Application>()
        if (NetworkUtils.isCompletelyOffline(app)) return
        val cfg = repository.preferences.getUserSettings().gistSync
        if (!cfg.isConfigured || !cfg.autoSyncEnabled || cfg.gistId.isBlank()) return
        lastAutoSyncMillis = System.currentTimeMillis()
        val res = withContext(Dispatchers.IO) {
            runCatching { gistSyncManager.syncNow() }
        }
        if (res.isSuccess) {
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            sleepWindowScheduler.scheduleNextSleepCheck()
            QuoteWidgetUpdater.updateAllWidgets(app)
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun syncWithGistNow(onResult: (Result<GistSyncResult>) -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { gistSyncManager.syncNow() }
            }
            if (result.isSuccess) {
                bedtimeScheduler.scheduleNextBedtimeAlarm()
                sleepWindowScheduler.scheduleNextSleepCheck()
                QuoteWidgetUpdater.updateAllWidgets(getApplication())
                refreshTickFlow.value = System.currentTimeMillis()
            }
            onResult(result)
        }
    }

    companion object {
        fun provideFactory(application: ShiftHealthApplication): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ShiftHealthViewModel(application, application.container) as T
                }
            }
        }
    }
}
