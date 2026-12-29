package com.shifthealth.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shifthealth.app.AppContainer
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.domain.ShiftRotationCalculator
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.DaySleepStat
import com.shifthealth.app.model.DayStepStat
import com.shifthealth.app.model.NextBedtimeInfo
import com.shifthealth.app.model.PermissionCheckState
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.service.ShiftMonitorService
import com.shifthealth.app.util.PermissionHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class ShiftHealthUiState(
    val todayDate: LocalDate = LocalDate.now(),
    val todaySteps: Int = 0,
    val settings: UserSettings = UserSettings(),
    val todayShift: ShiftType = ShiftType.K1,
    val tomorrowShift: ShiftType = ShiftType.K1,
    val todayIsManual: Boolean = false,
    val tomorrowIsManual: Boolean = false,
    val upcoming7DayShifts: List<Pair<LocalDate, ShiftType>> = emptyList(),
    val latestSleep: SleepSessionEntity? = null,
    val nextBedtime: NextBedtimeInfo? = null,
    val last7DaySteps: List<DayStepStat> = emptyList(),
    val last7DaySleep: List<DaySleepStat> = emptyList(),
    val sleepHistory: List<SleepSessionEntity> = emptyList(),
    val permissions: PermissionCheckState = PermissionCheckState()
)

class ShiftHealthViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val repository = container.repository
    private val bedtimeScheduler = container.bedtimeScheduler

    private val permissionFlow = MutableStateFlow(PermissionHelper.checkAll(application))
    private val refreshTickFlow = MutableStateFlow(0L)

    private val todayStart = LocalDate.now()
    private val sevenDaysAgo = todayStart.minusDays(6)

    private val coreDataFlow = combine(
        repository.userSettingsFlow,
        repository.allManualShiftsFlow,
        repository.observeStepsFromDate(sevenDaysAgo)
    ) { settings, manualShifts, stepEntities ->
        Triple(settings, manualShifts, stepEntities)
    }

    private val auxDataFlow = combine(
        repository.allSleepSessionsFlow,
        permissionFlow,
        refreshTickFlow
    ) { sleepSessions, permissions, _ ->
        Pair(sleepSessions, permissions)
    }

    val uiState: StateFlow<ShiftHealthUiState> = combine(
        coreDataFlow,
        auxDataFlow
    ) { (settings, manualShifts, stepEntities), (sleepSessions, permissions) ->

        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val zone = ZoneId.systemDefault()

        val todayShift = ShiftRotationCalculator.resolveShift(today, manualShifts, settings)
        val tomorrowShift = ShiftRotationCalculator.resolveShift(tomorrow, manualShifts, settings)

        val stepMap = stepEntities.associateBy { it.date }
        val todaySteps = stepMap[today.toString()]?.steps ?: 0

        val last7Days = (6L downTo 0L).map { today.minusDays(it) }
        val stepStats = last7Days.map { date ->
            val entity = stepMap[date.toString()]
            DayStepStat(
                date = date,
                steps = entity?.steps ?: 0,
                goal = entity?.goal ?: settings.stepGoal
            )
        }

        // Group sleep minutes by wake-up date (endTimeMillis local date)
        val sleepByWakeDate = sleepSessions.groupBy { session ->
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

        ShiftHealthUiState(
            todayDate = today,
            todaySteps = todaySteps,
            settings = settings,
            todayShift = todayShift,
            tomorrowShift = tomorrowShift,
            todayIsManual = manualShifts.containsKey(today.toString()),
            tomorrowIsManual = manualShifts.containsKey(tomorrow.toString()),
            upcoming7DayShifts = upcomingShifts,
            latestSleep = sleepSessions.firstOrNull(),
            nextBedtime = nextBedtime,
            last7DaySteps = stepStats,
            last7DaySleep = sleepStats,
            sleepHistory = sleepSessions,
            permissions = permissions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShiftHealthUiState(permissions = PermissionHelper.checkAll(application))
    )

    init {
        viewModelScope.launch {
            container.stepCounterEngine.ensureTodayInitialized()
            bedtimeScheduler.scheduleNextBedtimeAlarm()
        }
    }

    fun refreshPermissionsAndSchedule() {
        val context = getApplication<Application>()
        permissionFlow.value = PermissionHelper.checkAll(context)
        refreshTickFlow.value = System.currentTimeMillis()
        ShiftMonitorService.startOrRefresh(context)
        viewModelScope.launch {
            bedtimeScheduler.scheduleNextBedtimeAlarm()
        }
    }

    fun selectShiftForDate(date: LocalDate, shift: ShiftType) {
        viewModelScope.launch {
            repository.setManualShift(date, shift)
            bedtimeScheduler.scheduleNextBedtimeAlarm()
            refreshTickFlow.value = System.currentTimeMillis()
        }
    }

    fun updateStepGoal(goal: Int) {
        viewModelScope.launch {
            repository.updateStepGoal(goal)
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
            val entity = SleepSessionEntity(
                id = existingId ?: 0L,
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                durationMinutes = durationMinutes,
                isManual = true,
                shiftContext = shiftContext.code,
                note = note.trim()
            )
            if (existingId != null && existingId > 0L) {
                repository.updateSleepSession(entity)
            } else {
                repository.addSleepSession(entity)
            }
        }
    }

    fun deleteSleepSession(session: SleepSessionEntity) {
        viewModelScope.launch {
            repository.deleteSleepSession(session)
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
