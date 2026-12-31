package com.shifthealth.app.service

import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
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
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.util.NotificationHelper
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Ultra-lightweight event-driven Foreground Service.
 * Zero sensors, zero WakeLocks, zero polling loops — listens exclusively to system
 * screen-off/screen-on/unlock & date-change broadcasts to record offline sleep accurately.
 */
class ShiftMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var isReceiverRegistered = false
    private var observerJob: Job? = null

    private val appContainer
        get() = (application as ShiftHealthApplication).container

    private val screenAndDateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    val offTime = System.currentTimeMillis()
                    val offlineAtStart = NetworkUtils.isCompletelyOffline(context)
                    ScreenStateStore.recordScreenOff(
                        context = context,
                        timestampMillis = offTime,
                        isCompletelyOffline = offlineAtStart
                    )
                }
                Intent.ACTION_SCREEN_ON -> {
                    val offlineAtWake = NetworkUtils.isCompletelyOffline(context)
                    ScreenStateStore.recordScreenOn(
                        context = context,
                        isCompletelyOffline = offlineAtWake
                    )
                }
                Intent.ACTION_USER_PRESENT -> {
                    val unlockTime = System.currentTimeMillis()
                    val fallbackOfflineNow = NetworkUtils.isCompletelyOffline(context)
                    val snapshot = ScreenStateStore.consumeIdleSleepSnapshot(
                        context = context,
                        fallbackOfflineNow = fallbackOfflineNow
                    )
                    if (snapshot.idleStartTimeMillis > 0L && unlockTime > snapshot.idleStartTimeMillis) {
                        serviceScope.launch {
                            val result = appContainer.sleepAnalyzer.evaluateIdleWindow(
                                startMillis = snapshot.idleStartTimeMillis,
                                endMillis = unlockTime,
                                wasOfflineAtStart = snapshot.wasOfflineAtSleepStart,
                                wasOfflineAtWake = snapshot.wasOfflineAtWake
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
        registerDynamicReceivers()
        startForegroundSafe(todayShift = ShiftType.K1)
        startShiftNotificationObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceScope.launch {
            val today = LocalDate.now()
            val shift = appContainer.repository.getResolvedShiftForDate(today)
            startForegroundSafe(todayShift = shift)
            appContainer.bedtimeScheduler.scheduleNextBedtimeAlarm()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterDynamicReceivers()
        observerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun handleDateOrSettingsRefresh() {
        serviceScope.launch {
            appContainer.bedtimeScheduler.scheduleNextBedtimeAlarm()
            QuoteWidgetUpdater.updateAllWidgets(this@ShiftMonitorService)
        }
        startShiftNotificationObserver()
    }

    private fun startShiftNotificationObserver() {
        observerJob?.cancel()
        val observedDate = LocalDate.now()
        observerJob = serviceScope.launch {
            combine(
                appContainer.repository.userSettingsFlow,
                appContainer.repository.allManualShiftsFlow
            ) { settings, manualShifts ->
                ShiftRotationCalculator.resolveShift(observedDate, manualShifts, settings)
            }
                .distinctUntilChanged()
                .collect { shift ->
                    updateNotification(shift)
                }
        }
    }

    private fun startForegroundSafe(todayShift: ShiftType) {
        val notification = NotificationHelper.buildMonitorNotification(
            context = this,
            todayShift = todayShift
        )
        val foregroundType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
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

    private fun updateNotification(todayShift: ShiftType) {
        val notification = NotificationHelper.buildMonitorNotification(
            context = this,
            todayShift = todayShift
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching {
            manager.notify(NotificationHelper.NOTIFICATION_MONITOR_ID, notification)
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
