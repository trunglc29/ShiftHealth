package com.shifthealth.app.receiver

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.domain.SleepWindowScheduler
import com.shifthealth.app.util.NetworkUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Lightweight, zero-WakeLock BroadcastReceiver triggered ONLY inside the active shift's
 * Potential Sleep Window via AlarmManager. Replaces any continuous Foreground Service.
 */
class SleepWindowAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as? ShiftHealthApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        val appContext = context.applicationContext
        val container = app.container

        CoroutineScope(Dispatchers.IO).launch {
            var sleepCompletedThisWindow = false
            try {
                val now = System.currentTimeMillis()
                ScreenStateStore.markServiceAlive(appContext, now)

                val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val keyguardManager = appContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                val isInteractive = powerManager?.isInteractive == true
                val isLocked = keyguardManager?.isKeyguardLocked == true
                val isOffline = NetworkUtils.isCompletelyOffline(appContext)

                if (!isInteractive) {
                    if (isOffline) {
                        // Screen OFF + completely offline inside sleep window -> record verified overnight heartbeat
                        ScreenStateStore.recordOfflineAsleepHeartbeat(
                            context = appContext,
                            timestampMillis = now
                        )
                    } else {
                        // Screen OFF while still online -> only seed passive anchor, never mark offline
                        ScreenStateStore.seedScreenOffIfMissing(
                            context = appContext,
                            timestampMillis = now,
                            isCompletelyOffline = false
                        )
                    }
                } else if (!isLocked) {
                    // Device is awake & unlocked -> evaluate any accumulated overnight sleep right away
                    // Do NOT overwrite wake offline status with false if user just re-enabled Wi-Fi after waking
                    val peek = ScreenStateStore.peekIdleSleepSnapshot(appContext)
                    if (peek.idleStartTimeMillis > 0L) {
                        sleepCompletedThisWindow = SleepWindowScheduler.evaluatePendingSleepIfUnlocked(
                            context = appContext,
                            fromRecovery = true
                        )
                    }
                }
            } finally {
                runCatching {
                    container.sleepWindowScheduler.scheduleNextSleepCheck(
                        skipCurrentWindow = sleepCompletedThisWindow
                    )
                }
                pendingResult.finish()
            }
        }
    }
}
