package com.shifthealth.app.service

import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.domain.ShiftRotationCalculator
import com.shifthealth.app.domain.SleepAnalyzer
import com.shifthealth.app.domain.SleepEvaluationResult
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.util.NotificationHelper
import com.shifthealth.app.util.PermissionHelper
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate

class ShiftMonitorService : Service(), SensorEventListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var isStepSensorRegistered = false
    private var isReceiverRegistered = false
    private var observerJob: Job? = null

    private var lastObservedDate: LocalDate = LocalDate.now()
    @Volatile
    private var latestRawSteps: Long = -1L

    private val appContainer
        get() = (application as ShiftHealthApplication).container

    private val screenAndDateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    val offTime = System.currentTimeMillis()
                    val stepsSnapshot = latestRawSteps
                    ScreenStateStore.recordScreenOff(context, offTime)
                    serviceScope.launch {
                        val effectiveSteps = if (stepsSnapshot >= 0L) {
                            stepsSnapshot
                        } else {
                            appContainer.preferencesRepository.getStepSensorState().lastRawSensorSteps
                        }
                        appContainer.preferencesRepository.setScreenOffSnapshot(offTime, effectiveSteps)
                    }
                }
                Intent.ACTION_SCREEN_ON -> {
                    ScreenStateStore.recordScreenActive(context)
                }
                Intent.ACTION_USER_PRESENT -> {
                    ScreenStateStore.recordScreenActive(context)
                    val unlockTime = System.currentTimeMillis()
                    val endRawSnapshot = latestRawSteps
                    serviceScope.launch {
                        val snapshot = appContainer.preferencesRepository.getScreenOffSnapshot()
                        appContainer.preferencesRepository.clearScreenOffTimestamp()
                        if (snapshot.screenOffTimestamp > 0L && unlockTime > snapshot.screenOffTimestamp) {
                            val effectiveEndRaw = if (endRawSnapshot >= 0L) {
                                endRawSnapshot
                            } else {
                                appContainer.preferencesRepository.getStepSensorState().lastRawSensorSteps
                            }
                            val result = appContainer.sleepAnalyzer.evaluateIdleWindow(
                                startMillis = snapshot.screenOffTimestamp,
                                endMillis = unlockTime,
                                idleStartRawSteps = snapshot.idleStartRawSteps,
                                endRawSteps = effectiveEndRaw
                            )
                            if (result is SleepEvaluationResult.Recorded && result.isGoodSleep) {
                                val settings = appContainer.preferencesRepository.getUserSettings()
                                if (settings.goodSleepNotificationEnabled) {
                                    val confirmed = appContainer.repository.getAllSleepSessions()
                                        .filter { it.isConfirmed }
                                    val streakStats = SleepAnalyzer.computeSleepStreakStats(confirmed)
                                    NotificationHelper.createChannels(this@ShiftMonitorService)
                                    NotificationHelper.showGoodSleepCongratulationNotification(
                                        context = this@ShiftMonitorService,
                                        durationMinutes = result.session.durationMinutes,
                                        streakCount = streakStats.currentStreak.coerceAtLeast(1)
                                    )
                                }
                            }
                        }
                    }
                }
                Intent.ACTION_DATE_CHANGED,
                Intent.ACTION_TIME_CHANGED -> {
                    handleDateOrSettingsRefresh()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        serviceScope.launch {
            latestRawSteps = appContainer.preferencesRepository.getStepSensorState().lastRawSensorSteps
        }

        registerDynamicReceivers()
        startForegroundSafe(stepsToday = 0, stepGoal = 8000, todayShift = ShiftType.K1)
        registerStepSensorIfPermitted()
        startLiveNotificationObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Re-evaluate foreground type & sensor registration (e.g., right after user grants ACTIVITY_RECOGNITION)
        registerStepSensorIfPermitted()
        serviceScope.launch {
            val today = LocalDate.now()
            val settings = appContainer.preferencesRepository.getUserSettings()
            val steps = appContainer.stepCounterEngine.ensureTodayInitialized(today)
            val shift = appContainer.repository.getResolvedShiftForDate(today)
            startForegroundSafe(steps, settings.stepGoal, shift)
            appContainer.bedtimeScheduler.scheduleNextBedtimeAlarm()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterStepSensor()
        unregisterDynamicReceivers()
        observerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val rawTotal = event.values.firstOrNull() ?: return
        latestRawSteps = rawTotal.toLong().coerceAtLeast(0L)
        serviceScope.launch {
            val today = LocalDate.now()
            if (today != lastObservedDate) {
                lastObservedDate = today
                startLiveNotificationObserver()
                QuoteWidgetUpdater.updateAllWidgets(this@ShiftMonitorService)
            }
            appContainer.stepCounterEngine.onSensorStepEvent(rawTotal, today)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op for hardware step counter
    }

    private fun handleDateOrSettingsRefresh() {
        val today = LocalDate.now()
        lastObservedDate = today
        serviceScope.launch {
            appContainer.stepCounterEngine.ensureTodayInitialized(today)
            appContainer.bedtimeScheduler.scheduleNextBedtimeAlarm()
            QuoteWidgetUpdater.updateAllWidgets(this@ShiftMonitorService)
        }
        startLiveNotificationObserver()
    }

    private fun startLiveNotificationObserver() {
        observerJob?.cancel()
        val observedDate = LocalDate.now()
        lastObservedDate = observedDate
        observerJob = serviceScope.launch {
            combine(
                appContainer.repository.observeStepsForDate(observedDate),
                appContainer.repository.userSettingsFlow,
                appContainer.repository.allManualShiftsFlow
            ) { dailySteps, settings, manualShifts ->
                val steps = dailySteps?.steps ?: 0
                val shift = ShiftRotationCalculator.resolveShift(observedDate, manualShifts, settings)
                Triple(steps, settings.stepGoal, shift)
            }.collect { (steps, goal, shift) ->
                updateNotification(steps, goal, shift)
            }
        }
    }

    private fun startForegroundSafe(stepsToday: Int, stepGoal: Int, todayShift: ShiftType) {
        val notification = NotificationHelper.buildMonitorNotification(
            context = this,
            stepsToday = stepsToday,
            stepGoal = stepGoal,
            todayShift = todayShift
        )
        val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (PermissionHelper.isActivityRecognitionGranted(this)) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            }
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.NOTIFICATION_MONITOR_ID,
                notification,
                foregroundType
            )
        }
    }

    private fun updateNotification(stepsToday: Int, stepGoal: Int, todayShift: ShiftType) {
        val notification = NotificationHelper.buildMonitorNotification(
            context = this,
            stepsToday = stepsToday,
            stepGoal = stepGoal,
            todayShift = todayShift
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching {
            manager.notify(NotificationHelper.NOTIFICATION_MONITOR_ID, notification)
        }
    }

    private fun registerStepSensorIfPermitted() {
        if (isStepSensorRegistered) return
        val sensor = stepSensor ?: return
        if (!PermissionHelper.isActivityRecognitionGranted(this)) return

        val registered = sensorManager?.registerListener(
            this,
            sensor,
            SensorManager.SENSOR_DELAY_NORMAL
        ) ?: false
        isStepSensorRegistered = registered
    }

    private fun unregisterStepSensor() {
        if (isStepSensorRegistered) {
            sensorManager?.unregisterListener(this)
            isStepSensorRegistered = false
        }
    }

    private fun registerDynamicReceivers() {
        if (isReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            screenAndDateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isReceiverRegistered = true
    }

    private fun unregisterDynamicReceivers() {
        if (isReceiverRegistered) {
            runCatching { unregisterReceiver(screenAndDateReceiver) }
            isReceiverRegistered = false
        }
    }

    companion object {
        fun startOrRefresh(context: Context) {
            val intent = Intent(context, ShiftMonitorService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }
}
