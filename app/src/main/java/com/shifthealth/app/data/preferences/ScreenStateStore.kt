package com.shifthealth.app.data.preferences

import android.content.Context

data class IdleSleepSnapshot(
    val idleStartTimeMillis: Long = -1L,
    val wasOfflineAtSleepStart: Boolean = false,
    val wasOfflineAtWake: Boolean = false
)

/**
 * Synchronous SharedPreferences store dedicated to ultra-lightweight screen & offline tracking
 * for automatic sleep detection and smart bedtime reminders.
 * Uses immediate apply() so screen-off/screen-on/offline snapshots survive service restarts
 * with zero sensor polling and zero WakeLock overhead.
 */
object ScreenStateStore {
    private const val PREFS_NAME = "shifthealth_screen_state"
    private const val KEY_LAST_SCREEN_OFF_TS = "last_screen_off_timestamp"
    private const val KEY_IDLE_START_TS = "idle_start_timestamp"
    private const val KEY_OFFLINE_AT_START = "was_offline_at_sleep_start"
    private const val KEY_OFFLINE_AT_WAKE = "was_offline_at_wake"
    private const val KEY_WAKE_CAPTURED = "wake_snapshot_captured"

    fun recordScreenOff(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis(),
        isCompletelyOffline: Boolean
    ) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, timestampMillis)
            .putLong(KEY_IDLE_START_TS, timestampMillis)
            .putBoolean(KEY_OFFLINE_AT_START, isCompletelyOffline)
            .putBoolean(KEY_OFFLINE_AT_WAKE, false)
            .putBoolean(KEY_WAKE_CAPTURED, false)
            .apply()
    }

    /**
     * Captures offline state immediately upon ACTION_SCREEN_ON (before the user unlocks
     * or toggles Wi-Fi/4G back on from the lockscreen quick-settings shade).
     */
    fun recordScreenOn(
        context: Context,
        isCompletelyOffline: Boolean
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val idleStart = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val alreadyCaptured = prefs.getBoolean(KEY_WAKE_CAPTURED, false)
        val editor = prefs.edit().putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
        if (idleStart > 0L && !alreadyCaptured) {
            editor
                .putBoolean(KEY_OFFLINE_AT_WAKE, isCompletelyOffline)
                .putBoolean(KEY_WAKE_CAPTURED, true)
        }
        editor.apply()
    }

    /**
     * Consumes and clears the current idle sleep window on ACTION_USER_PRESENT.
     */
    fun consumeIdleSleepSnapshot(
        context: Context,
        fallbackOfflineNow: Boolean
    ): IdleSleepSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val startTs = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val offlineStart = prefs.getBoolean(KEY_OFFLINE_AT_START, false)
        val wakeCaptured = prefs.getBoolean(KEY_WAKE_CAPTURED, false)
        val offlineWake = if (wakeCaptured) {
            prefs.getBoolean(KEY_OFFLINE_AT_WAKE, false)
        } else {
            fallbackOfflineNow
        }

        prefs.edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
            .putLong(KEY_IDLE_START_TS, -1L)
            .putBoolean(KEY_OFFLINE_AT_START, false)
            .putBoolean(KEY_OFFLINE_AT_WAKE, false)
            .putBoolean(KEY_WAKE_CAPTURED, false)
            .apply()

        return IdleSleepSnapshot(
            idleStartTimeMillis = startTs,
            wasOfflineAtSleepStart = offlineStart,
            wasOfflineAtWake = offlineWake
        )
    }

    fun clearAll(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
            .putLong(KEY_IDLE_START_TS, -1L)
            .putBoolean(KEY_OFFLINE_AT_START, false)
            .putBoolean(KEY_OFFLINE_AT_WAKE, false)
            .putBoolean(KEY_WAKE_CAPTURED, false)
            .apply()
    }

    fun getLastScreenOffTimestamp(context: Context): Long {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SCREEN_OFF_TS, 0L)
    }
}
