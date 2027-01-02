package com.shifthealth.app.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.model.BedtimeAntiDisturbMode
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BedtimeAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val shiftCode = intent.getStringExtra(BedtimeScheduler.EXTRA_SHIFT_CODE)
        val reason = intent.getStringExtra(BedtimeScheduler.EXTRA_BEDTIME_REASON) ?: (shiftCode ?: ShiftType.K1.code)
        val shift = ShiftType.fromCode(shiftCode)

        val app = context.applicationContext as? ShiftHealthApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        val container = app.container
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val nowMillis = System.currentTimeMillis()
                val settings = container.preferencesRepository.getUserSettings()
                val lastScreenOffMillis = ScreenStateStore.getLastScreenOffTimestamp(context)
                val idleSnapshot = ScreenStateStore.peekIdleSleepSnapshot(context)
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val isCompletelyOffline = NetworkUtils.isCompletelyOffline(context)

                // If screen is already off at bedtime, seed start anchor and schedule sleep-window checks (zero FGS)
                if (!powerManager.isInteractive) {
                    if (isCompletelyOffline) {
                        ScreenStateStore.recordOfflineAsleepHeartbeat(
                            context = context,
                            timestampMillis = nowMillis
                        )
                    } else {
                        ScreenStateStore.seedScreenOffIfMissing(
                            context = context,
                            timestampMillis = nowMillis,
                            isCompletelyOffline = false
                        )
                    }
                }
                container.sleepWindowScheduler.scheduleNextSleepCheck()

                val skipReason = bedtimeSkipReason(
                    nowMillis = nowMillis,
                    settings = settings,
                    isInteractive = powerManager.isInteractive,
                    isCompletelyOffline = isCompletelyOffline,
                    lastScreenOffMillis = lastScreenOffMillis,
                    hasVerifiedOfflineSleep = idleSnapshot.offlineAsleepCheckCount >= 1,
                    interruptionFilter = notificationManager.currentInterruptionFilter
                )

                if (skipReason == null) {
                    NotificationHelper.createChannels(context)
                    NotificationHelper.showBedtimeReminderNotification(
                        context = context,
                        shiftType = shift,
                        reason = reason
                    )
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "BEDTIME_FIRED",
                        detail = "${shift.code}/$reason",
                        timestampMillis = nowMillis
                    )
                } else {
                    ScreenStateStore.recordEvaluationOutcome(
                        context = context,
                        code = "BEDTIME_SKIPPED",
                        detail = "$skipReason (${shift.code}/$reason)",
                        timestampMillis = nowMillis
                    )
                }
            } finally {
                // ALWAYS reschedule the next shift's bedtime alarm regardless of whether today's was skipped
                runCatching {
                    container.bedtimeScheduler.scheduleNextBedtimeAlarm()
                }
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun bedtimeSkipReason(
            nowMillis: Long,
            settings: UserSettings,
            isInteractive: Boolean,
            isCompletelyOffline: Boolean,
            lastScreenOffMillis: Long,
            hasVerifiedOfflineSleep: Boolean = false,
            interruptionFilter: Int
        ): String? {
            // 1. Respect "Sleep now / Skip next reminder"
            if (settings.skipNextBedtimeReminderUntil > 0L && nowMillis < settings.skipNextBedtimeReminderUntil) {
                return "SKIP_6H"
            }

            // 2. Smart Offline Sleep Guard: if screen is OFF AND both Wi-Fi & 4G are OFF,
            // the user has already gone to bed -> skip bedtime alert immediately!
            if (!isInteractive && isCompletelyOffline) {
                return "OFFLINE_ASLEEP"
            }

            // 3. Respect Do Not Disturb (DND) when enabled
            val isDndActive = interruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                interruptionFilter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
            if (settings.bedtimeRespectDnd && isDndActive) {
                return "DND_ACTIVE"
            }

            // 4. Respect Screen & Smart Idle mode (never falsely suppress from stale timestamps when online!)
            return when (settings.bedtimeAntiDisturbMode) {
                BedtimeAntiDisturbMode.ONLY_WHEN_SCREEN_ON -> if (isInteractive) null else "SCREEN_OFF"
                BedtimeAntiDisturbMode.SMART_IDLE -> {
                    val thresholdMillis = settings.bedtimeIdleThresholdMinutes.coerceIn(5, 120) * 60_000L
                    val elapsed = nowMillis - lastScreenOffMillis
                    val isVerifiedAsleep = !isInteractive &&
                        hasVerifiedOfflineSleep &&
                        lastScreenOffMillis > 0L &&
                        elapsed in thresholdMillis..(10L * 3_600_000L)
                    if (isVerifiedAsleep) "SMART_IDLE_ASLEEP" else null
                }
                BedtimeAntiDisturbMode.ALWAYS -> null
            }
        }

        fun shouldSendBedtimeNotification(
            nowMillis: Long,
            settings: UserSettings,
            isInteractive: Boolean,
            isCompletelyOffline: Boolean,
            lastScreenOffMillis: Long,
            interruptionFilter: Int
        ): Boolean = bedtimeSkipReason(
            nowMillis = nowMillis,
            settings = settings,
            isInteractive = isInteractive,
            isCompletelyOffline = isCompletelyOffline,
            lastScreenOffMillis = lastScreenOffMillis,
            hasVerifiedOfflineSleep = false,
            interruptionFilter = interruptionFilter
        ) == null
    }
}
