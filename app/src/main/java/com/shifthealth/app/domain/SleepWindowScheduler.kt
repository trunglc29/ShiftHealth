package com.shifthealth.app.domain

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.receiver.SleepWindowAlarmReceiver
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.util.NotificationHelper
import com.shifthealth.app.widget.QuoteWidgetUpdater
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Zero-Foreground-Service, event-driven Sleep Window Monitor.
 * Schedules lightweight exact alarms ONLY inside the active shift's Potential Sleep Window
 * (every 30 min while asleep/waiting), and stops immediately once sleep is recorded or the window ends.
 * Zero continuous background service, zero WakeLock, zero sensor polling.
 */
class SleepWindowScheduler(
    private val context: Context,
    private val repository: ShiftHealthRepository
) {
    private data class WindowSpan(val startMillis: Long, val endMillis: Long)

    suspend fun scheduleNextSleepCheck(
        nowMillis: Long = System.currentTimeMillis(),
        skipCurrentWindow: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelExistingAlarm(alarmManager)

        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val windows = mutableListOf<WindowSpan>()

        val shiftCache = mutableMapOf<LocalDate, ShiftType>()
        suspend fun shiftOn(d: LocalDate): ShiftType {
            return shiftCache.getOrPut(d) { repository.getResolvedShiftForDate(d) }
        }

        for (offset in -1L..2L) {
            val anchor = today.plusDays(offset)
            val sToday = shiftOn(anchor)
            val sTomorrow = shiftOn(anchor.plusDays(1))
            windows += windowsForPair(anchor, sToday, sTomorrow, zone)
        }

        val sorted = windows.sortedBy { it.startMillis }
        var targetTrigger: Long? = null

        for (w in sorted) {
            if (nowMillis in w.startMillis until w.endMillis) {
                if (!skipCurrentWindow) {
                    val nextStep = minOf(nowMillis + CHECK_INTERVAL_MILLIS, w.endMillis)
                    targetTrigger = maxOf(nextStep, nowMillis + 60_000L)
                    break
                }
            } else if (w.startMillis > nowMillis) {
                targetTrigger = w.startMillis
                break
            }
        }

        if (targetTrigger == null) return

        val pendingIntent = createPendingIntent(PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetTrigger,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetTrigger,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                targetTrigger,
                pendingIntent
            )
        }
    }

    private fun windowsForPair(
        anchor: LocalDate,
        todayShift: ShiftType,
        tomorrowShift: ShiftType,
        zone: ZoneId
    ): List<WindowSpan> {
        fun ep(d: LocalDate, h: Int, m: Int): Long =
            d.atTime(LocalTime.of(h, m)).atZone(zone).toInstant().toEpochMilli()

        val list = mutableListOf<WindowSpan>()
        when (todayShift) {
            ShiftType.K1, ShiftType.OFF -> when (tomorrowShift) {
                ShiftType.K1, ShiftType.OFF -> list += WindowSpan(ep(anchor, 20, 30), ep(anchor.plusDays(1), 9, 30))
                ShiftType.K2 -> list += WindowSpan(ep(anchor, 21, 0), ep(anchor.plusDays(1), 12, 30))
                ShiftType.K3 -> list += WindowSpan(ep(anchor, 16, 0), ep(anchor, 23, 15))
            }
            ShiftType.K2 -> when (tomorrowShift) {
                ShiftType.K1 -> list += WindowSpan(ep(anchor, 23, 35), ep(anchor.plusDays(1), 7, 15))
                ShiftType.K2, ShiftType.OFF -> list += WindowSpan(ep(anchor, 23, 35), ep(anchor.plusDays(1), 12, 30))
                ShiftType.K3 -> Unit
            }
            ShiftType.K3 -> {
                list += WindowSpan(ep(anchor, 7, 45), ep(anchor, 18, 0))
                when (tomorrowShift) {
                    ShiftType.K1, ShiftType.OFF -> list += WindowSpan(ep(anchor, 20, 30), ep(anchor.plusDays(1), 9, 30))
                    ShiftType.K2 -> list += WindowSpan(ep(anchor, 21, 0), ep(anchor.plusDays(1), 12, 30))
                    ShiftType.K3 -> Unit
                }
            }
        }
        return list
    }

    private fun cancelExistingAlarm(alarmManager: AlarmManager) {
        val existing = createPendingIntent(PendingIntent.FLAG_NO_CREATE)
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    private fun createPendingIntent(extraFlags: Int): PendingIntent? {
        val intent = Intent(context, SleepWindowAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_SLEEP_WINDOW,
            intent,
            extraFlags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val REQUEST_CODE_SLEEP_WINDOW = 2002
        private const val CHECK_INTERVAL_MILLIS = 20L * 60_000L
        private const val RECENT_HEARTBEAT_GRACE_MILLIS = 45L * 60_000L
        private const val HEARTBEAT_END_PADDING_MILLIS = 10L * 60_000L
        private val evalLock = Any()

        /**
         * Evaluates any pending overnight screen-off sleep snapshot when the device is awake & unlocked.
         * Returns true if an official or pending sleep session was recorded.
         */
        suspend fun evaluatePendingSleepIfUnlocked(
            context: Context,
            fromRecovery: Boolean = true
        ): Boolean {
            val appContext = context.applicationContext
            val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val keyguardManager = appContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            val isUnlockedAndAwake = (powerManager?.isInteractive == true) &&
                (keyguardManager?.isKeyguardLocked != true)
            if (!isUnlockedAndAwake) return false

            val app = appContext as? ShiftHealthApplication ?: return false
            val now = System.currentTimeMillis()
            val snapshot = synchronized(evalLock) {
                val peek = ScreenStateStore.peekIdleSleepSnapshot(appContext)
                if (peek.idleStartTimeMillis <= 0L) {
                    null
                } else {
                    val fallbackOfflineNow = NetworkUtils.isCompletelyOffline(appContext)
                    ScreenStateStore.consumeIdleSleepSnapshot(
                        context = appContext,
                        fallbackOfflineNow = fallbackOfflineNow
                    )
                }
            } ?: return false

            val hasVerifiedOfflineHeartbeats = snapshot.offlineAsleepCheckCount >= 2 &&
                snapshot.lastVerifiedOfflineAsleepMillis > snapshot.idleStartTimeMillis

            val effectiveEnd = when {
                snapshot.firstWakeTimeMillis > snapshot.idleStartTimeMillis &&
                    (now - snapshot.firstWakeTimeMillis) <= RECENT_HEARTBEAT_GRACE_MILLIS ->
                    snapshot.firstWakeTimeMillis
                snapshot.lastVerifiedOfflineAsleepMillis > snapshot.idleStartTimeMillis &&
                    (now - snapshot.lastVerifiedOfflineAsleepMillis) <= RECENT_HEARTBEAT_GRACE_MILLIS ->
                    now
                snapshot.lastVerifiedOfflineAsleepMillis > snapshot.idleStartTimeMillis ->
                    minOf(now, snapshot.lastVerifiedOfflineAsleepMillis + HEARTBEAT_END_PADDING_MILLIS)
                else -> now
            }

            if (effectiveEnd <= snapshot.idleStartTimeMillis) return false

            val effectiveOfflineAtWake = snapshot.wasOfflineAtWake || (
                hasVerifiedOfflineHeartbeats &&
                    (effectiveEnd - snapshot.lastVerifiedOfflineAsleepMillis) <= RECENT_HEARTBEAT_GRACE_MILLIS
                )

            val container = app.container
            val result = container.sleepAnalyzer.evaluateIdleWindow(
                startMillis = snapshot.idleStartTimeMillis,
                endMillis = effectiveEnd,
                wasOfflineAtStart = snapshot.wasOfflineAtSleepStart,
                wasOfflineAtWake = effectiveOfflineAtWake
            )

            val modeTag = if (fromRecovery) "window/resume" else "unlock"
            val offlineTag = "off=${snapshot.wasOfflineAtSleepStart}/$effectiveOfflineAtWake(hb=${snapshot.offlineAsleepCheckCount})"

            return when (result) {
                is SleepEvaluationResult.Recorded -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "RECORDED",
                        detail = "${result.session.durationMinutes}m ($modeTag, $offlineTag)"
                    )
                    if (result.isGoodSleep) {
                        val settings = container.preferencesRepository.getUserSettings()
                        if (settings.goodSleepNotificationEnabled) {
                            val confirmed = container.repository.getAllSleepSessions()
                                .filter { it.isConfirmed }
                            val streakStats = SleepAnalyzer.computeSleepStreakStats(confirmed)
                            NotificationHelper.createChannels(appContext)
                            NotificationHelper.showGoodSleepCongratulationNotification(
                                context = appContext,
                                durationMinutes = result.session.durationMinutes,
                                streakCount = streakStats.currentStreak.coerceAtLeast(1)
                            )
                        }
                    }
                    QuoteWidgetUpdater.updateAllWidgets(appContext)
                    true
                }
                is SleepEvaluationResult.PendingConfirmation -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "PENDING",
                        detail = "${result.session.durationMinutes}m ($modeTag, $offlineTag)"
                    )
                    true
                }
                is SleepEvaluationResult.TooShort -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "TOO_SHORT",
                        detail = "${result.durationMinutes}m ($modeTag)"
                    )
                    false
                }
                is SleepEvaluationResult.ExcludedOnline -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "ONLINE",
                        detail = "${result.durationMinutes}m ($offlineTag)"
                    )
                    false
                }
                is SleepEvaluationResult.ExcludedDuringWorkShift -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "SHIFT_OVERLAP",
                        detail = "${result.durationMinutes}m / ${result.shiftType.code}"
                    )
                    false
                }
                SleepEvaluationResult.Invalid -> {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = appContext,
                        code = "INVALID",
                        detail = modeTag
                    )
                    false
                }
            }
        }
    }
}
