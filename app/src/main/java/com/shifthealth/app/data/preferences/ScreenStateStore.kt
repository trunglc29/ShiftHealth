package com.shifthealth.app.data.preferences

import android.content.Context

/**
 * Synchronous SharedPreferences store dedicated to screen-off tracking for smart bedtime reminders.
 * Uses immediate apply() so the timestamp survives service restarts and is readable instantly
 * inside BedtimeAlarmReceiver without interfering with SleepAnalyzer's unlock-based tracking.
 */
object ScreenStateStore {
    private const val PREFS_NAME = "shifthealth_screen_state"
    private const val KEY_LAST_SCREEN_OFF_TS = "last_screen_off_timestamp"

    fun recordScreenOff(context: Context, timestampMillis: Long = System.currentTimeMillis()) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, timestampMillis)
            .apply()
    }

    fun recordScreenActive(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
            .apply()
    }

    fun getLastScreenOffTimestamp(context: Context): Long {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SCREEN_OFF_TS, 0L)
    }
}
