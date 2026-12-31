package com.shifthealth.app.service

import android.app.KeyguardManager
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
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
 * Ultra-lightweight event-driven Foreground Service (`specialUse` — no 6-hour Android 14/15 timeout).
 * Zero sensors, zero WakeLocks, zero polling loops — listens exclusively to system
 * screen-off/screen-on/unlock & date-change broadcasts to record offline sleep accurately,
 * plus automatically recovers orphan overnight sleep snapshots if the OS killed the process.
 */
class ShiftMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var isReceiverRegistered = false
    private var observerJob: Job? = null

    private val appContainer
        get() = (application as ShiftHealthApplication).container

    private val screenAndDateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            ScreenStateStore.markServiceAlive(context)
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
                    val onTime = System.currentTimeMillis()
                    val offlineAtWake = NetworkUtils.isCompletelyOffline(context)
                    ScreenStateStore.recordScreenOn(
                        context = context,
                        timestampMillis = onTime,
                        isCompletelyOffline = offlineAtWake
                    )
                }
                Intent.ACTION_USER_PRESENT -> {
                    val unlockTime = System.currentTimeMillis()
                    serviceScope.launch {
                        evaluateConsumedSleepSnapshot(
                            context = this@ShiftMonitorService,
                            endMillis = unlockTime,
                            fromRecovery = false
                        )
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
        ScreenStateStore.markServiceAlive(this)
        NotificationHelper.createChannels(this)
        registerDynamicReceivers()
        startForegroundSafe(todayShift = ShiftType.K1)
        startShiftNotificationObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ScreenStateStore.markServiceAlive(this)
        serviceScope.launch {
            val today = LocalDate.now()
            val shift = appContainer.repository.getResolvedShiftForDate(today)
            startForegroundSafe(todayShift = shift)
            appContainer.bedtimeScheduler.scheduleNextBedtimeAlarm()
            recoverOrphanSleepIfUnlocked(this@ShiftMonitorService)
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
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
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
        private val recoveryLock = Any()

        fun startOrRefresh(context: Context) {
            val intent = Intent(context, ShiftMonitorService::class.java)
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        /**
         * Orphan Sleep Recovery: if HyperOS / Battery Saver killed the service overnight so
         * ACTION_USER_PRESENT was missed when the user woke up, evaluate the stored SCREEN_OFF
         * snapshot immediately as soon as the device is unlocked (on app launch or service restart).
         */
        suspend fun recoverOrphanSleepIfUnlocked(context: Context) {
            val appContext = context.applicationContext
            val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val keyguardManager = appContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            val isUnlockedAndAwake = (powerManager?.isInteractive == true) &&
                (keyguardManager?.isKeyguardLocked != true)
            if (!isUnlockedAndAwake) return

            val peek = ScreenStateStore.peekIdleSleepSnapshot(appContext)
            if (peek.idleStartTimeMillis <= 0L) return

            val now = System.currentTimeMillis()
            val effectiveEnd = if (peek.firstWakeTimeMillis > peek.idleStartTimeMillis) {
                // If ACTION_SCREEN_ON was captured before unlock/app open, prefer the accurate wake time
                // unless the user snoozed for > 45 minutes after first wake.
                if (now - peek.firstWakeTimeMillis <= 45L * 60_000L) {
                    peek.firstWakeTimeMillis
                } else {
                    now
                }
            } else {
                now
            }

            evaluateConsumedSleepSnapshot(
                context = appContext,
                endMillis = effectiveEnd,
                fromRecovery = true
            )
        }

        private suspend fun evaluateConsumedSleepSnapshot(
            context: Context,
            endMillis: Long,
            fromRecovery: Boolean
        ) {
            val app = context.applicationContext as? ShiftHealthApplication ?: return
            val snapshot = synchronized(recoveryLock) {
                val peek = ScreenStateStore.peekIdleSleepSnapshot(context)
                if (peek.idleStartTimeMillis <= 0L) {
                    null
                } else {
                    val fallbackOfflineNow = NetworkUtils.isCompletelyOffline(context)
                    ScreenStateStore.consumeIdleSleepSnapshot(
                        context = context,
                        fallbackOfflineNow = fallbackOfflineNow
                    )
                }
            } ?: return

            if (snapshot.idleStartTimeMillis <= 0L || endMillis <= snapshot.idleStartTimeMillis) {
                return
            }

            val container = app.container
            val result = container.sleepAnalyzer.evaluateIdleWindow(
                startMillis = snapshot.idleStartTimeMillis,
                endMillis = endMillis,
                wasOfflineAtStart = snapshot.wasOfflineAtSleepStart,
                wasOfflineAtWake = snapshot.wasOfflineAtWake
            )

            val modeTag = if (fromRecovery) "recovery" else "unlock"
            val offlineTag = "off=${snapshot.wasOfflineAtSleepStart}/${snapshot.wasOfflineAtWake}"
            when (result) {
                is SleepEvaluationResult.Recorded -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "RECORDED",
                        detail = "${result.session.durationMinutes}m ($modeTag, $offlineTag)"
                    )
                    if (result.isGoodSleep) {
                        val settings = container.preferencesRepository.getUserSettings()
                        if (settings.goodSleepNotificationEnabled) {
                            val confirmed = container.repository.getAllSleepSessions()
                                .filter { it.isConfirmed }
                            val streakStats = SleepAnalyzer.computeSleepStreakStats(confirmed)
                            NotificationHelper.createChannels(context)
                            NotificationHelper.showGoodSleepCongratulationNotification(
                                context = context,
                                durationMinutes = result.session.durationMinutes,
                                streakCount = streakStats.currentStreak.coerceAtLeast(1)
                            )
                        }
                    }
                    QuoteWidgetUpdater.updateAllWidgets(context)
                }
                is SleepEvaluationResult.PendingConfirmation -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "PENDING",
                        detail = "${result.session.durationMinutes}m ($modeTag, $offlineTag)"
                    )
                }
                is SleepEvaluationResult.TooShort -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "TOO_SHORT",
                        detail = "${result.durationMinutes}m ($modeTag)"
                    )
                }
                is SleepEvaluationResult.ExcludedOnline -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "ONLINE",
                        detail = "${result.durationMinutes}m ($offlineTag)"
                    )
                }
                is SleepEvaluationResult.ExcludedDuringWorkShift -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "SHIFT_OVERLAP",
                        detail = "${result.durationMinutes}m / ${result.shiftType.code}"
                    )
                }
                SleepEvaluationResult.Invalid -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "INVALID",
                        detail = "$modeTag"
                    )
                }
            }
        }
    }
}
