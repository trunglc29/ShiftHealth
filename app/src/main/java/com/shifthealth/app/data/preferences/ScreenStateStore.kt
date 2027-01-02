package com.shifthealth.app.data.preferences

import android.content.Context

data class IdleSleepSnapshot(
    val idleStartTimeMillis: Long = -1L,
    val wasOfflineAtSleepStart: Boolean = false,
    val wasOfflineAtWake: Boolean = false,
    val wakeSnapshotCaptured: Boolean = false,
    val firstWakeTimeMillis: Long = 0L,
    val lastVerifiedOfflineAsleepMillis: Long = 0L,
    val offlineAsleepCheckCount: Int = 0
)

data class SleepDiagnosticInfo(
    val lastScreenOffMillis: Long = 0L,
    val activeIdleStartMillis: Long = -1L,
    val wasOfflineAtStart: Boolean = false,
    val lastEvalMillis: Long = 0L,
    val lastEvalCode: String = "",
    val lastEvalDetail: String = "",
    val serviceLastAliveMillis: Long = 0L
)

/**
 * Synchronous SharedPreferences store dedicated to ultra-lightweight screen & offline tracking
 * for automatic sleep detection and smart bedtime reminders.
 *
 * Key reliability guarantees:
 * 1. Protects an ongoing overnight sleep anchor (elapsed >= 20 min without unlock) against
 *    accidental overwrites from brief lockscreen wakes (e.g., alarm snooze, Raise-to-Wake, checking time).
 * 2. Preserves exact wake timestamp & offline status on first ACTION_SCREEN_ON.
 * 3. Allows orphan sleep recovery on app launch / service restart if the OS killed the service overnight.
 */
object ScreenStateStore {
    private const val PREFS_NAME = "shifthealth_screen_state"
    private const val KEY_LAST_SCREEN_OFF_TS = "last_screen_off_timestamp"
    private const val KEY_IDLE_START_TS = "idle_start_timestamp"
    private const val KEY_OFFLINE_AT_START = "was_offline_at_sleep_start"
    private const val KEY_OFFLINE_AT_WAKE = "was_offline_at_wake"
    private const val KEY_WAKE_CAPTURED = "wake_snapshot_captured"
    private const val KEY_FIRST_WAKE_TS = "first_wake_timestamp"
    private const val KEY_LAST_OFFLINE_ASLEEP_TS = "last_offline_asleep_timestamp"
    private const val KEY_OFFLINE_ASLEEP_COUNT = "offline_asleep_check_count"
    private const val KEY_LAST_EVAL_TS = "last_eval_timestamp"
    private const val KEY_LAST_EVAL_CODE = "last_eval_code"
    private const val KEY_LAST_EVAL_DETAIL = "last_eval_detail"
    private const val KEY_SERVICE_ALIVE_TS = "service_alive_timestamp"

    // If the phone was already locked for >= 20 min without unlocking, a brief screen wake
    // (alarm snooze / checking lockscreen clock) followed by screen-off must NOT wipe the sleep start!
    private const val PROTECT_EXISTING_IDLE_THRESHOLD_MILLIS = 20L * 60_000L

    fun recordScreenOff(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis(),
        isCompletelyOffline: Boolean
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingStart = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val elapsedSinceExisting = if (existingStart > 0L) timestampMillis - existingStart else -1L

        val editor = prefs.edit().putLong(KEY_LAST_SCREEN_OFF_TS, timestampMillis)

        if (existingStart > 0L && elapsedSinceExisting >= PROTECT_EXISTING_IDLE_THRESHOLD_MILLIS) {
            // Preserve the original sleep-start anchor (e.g. 22:30) across alarm snooze / brief lockscreen glance!
            val existingOfflineStart = prefs.getBoolean(KEY_OFFLINE_AT_START, false)
            if (!existingOfflineStart && isCompletelyOffline) {
                editor.putBoolean(KEY_OFFLINE_AT_START, true)
            }
            val existingOfflineWake = prefs.getBoolean(KEY_OFFLINE_AT_WAKE, false)
            if (isCompletelyOffline && !existingOfflineWake) {
                editor.putBoolean(KEY_OFFLINE_AT_WAKE, true)
            }
        } else {
            editor
                .putLong(KEY_IDLE_START_TS, timestampMillis)
                .putBoolean(KEY_OFFLINE_AT_START, isCompletelyOffline)
                .putBoolean(KEY_OFFLINE_AT_WAKE, false)
                .putBoolean(KEY_WAKE_CAPTURED, false)
                .putLong(KEY_FIRST_WAKE_TS, 0L)
                .putLong(KEY_LAST_OFFLINE_ASLEEP_TS, if (isCompletelyOffline) timestampMillis else 0L)
                .putInt(KEY_OFFLINE_ASLEEP_COUNT, if (isCompletelyOffline) 1 else 0)
        }
        editor.apply()
    }

    /**
     * Records a verified offline + screen-off heartbeat from SleepWindowAlarmReceiver or BedtimeAlarmReceiver.
     * Tracks overnight offline continuity so sleep still auto-confirms cleanly even when HyperOS kills
     * the app process overnight and the user turns Wi-Fi/4G back ON immediately upon waking.
     */
    fun recordOfflineAsleepHeartbeat(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingStart = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val editor = prefs.edit().putLong(KEY_LAST_SCREEN_OFF_TS, timestampMillis)

        if (existingStart <= 0L) {
            editor
                .putLong(KEY_IDLE_START_TS, timestampMillis)
                .putBoolean(KEY_OFFLINE_AT_START, true)
                .putBoolean(KEY_OFFLINE_AT_WAKE, false)
                .putBoolean(KEY_WAKE_CAPTURED, false)
                .putLong(KEY_FIRST_WAKE_TS, 0L)
                .putLong(KEY_LAST_OFFLINE_ASLEEP_TS, timestampMillis)
                .putInt(KEY_OFFLINE_ASLEEP_COUNT, 1)
        } else {
            val prevCount = prefs.getInt(KEY_OFFLINE_ASLEEP_COUNT, 0)
            val elapsedSinceStart = timestampMillis - existingStart
            // If user locked screen first and toggled Airplane/Wi-Fi off shortly after (<= 25 min), promote offline-at-start
            if (!prefs.getBoolean(KEY_OFFLINE_AT_START, false) && elapsedSinceStart <= 25L * 60_000L) {
                editor.putBoolean(KEY_OFFLINE_AT_START, true)
            }
            editor
                .putLong(KEY_LAST_OFFLINE_ASLEEP_TS, timestampMillis)
                .putInt(KEY_OFFLINE_ASLEEP_COUNT, prevCount + 1)
        }
        editor.apply()
    }

    /**
     * Seeds an idle anchor only if none is currently active (e.g. when BedtimeAlarmReceiver wakes
     * and sees the screen is already off because HyperOS killed ShiftMonitorService earlier).
     */
    fun seedScreenOffIfMissing(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis(),
        isCompletelyOffline: Boolean
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingStart = prefs.getLong(KEY_IDLE_START_TS, -1L)
        if (existingStart <= 0L) {
            recordScreenOff(context, timestampMillis, isCompletelyOffline)
        }
    }

    /**
     * Captures offline state immediately upon ACTION_SCREEN_ON (before the user unlocks
     * or toggles Wi-Fi/4G back on from the lockscreen quick-settings shade).
     */
    fun recordScreenOn(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis(),
        isCompletelyOffline: Boolean
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val idleStart = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val alreadyCaptured = prefs.getBoolean(KEY_WAKE_CAPTURED, false)
        val editor = prefs.edit().putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
        if (idleStart > 0L) {
            if (!alreadyCaptured) {
                editor
                    .putBoolean(KEY_OFFLINE_AT_WAKE, isCompletelyOffline)
                    .putBoolean(KEY_WAKE_CAPTURED, true)
                    .putLong(KEY_FIRST_WAKE_TS, timestampMillis)
            } else {
                // Keep earliest offline=true if user snoozed offline, update wake time only if still offline
                val prevWakeOffline = prefs.getBoolean(KEY_OFFLINE_AT_WAKE, false)
                if (!prevWakeOffline && isCompletelyOffline) {
                    editor.putBoolean(KEY_OFFLINE_AT_WAKE, true)
                }
            }
        }
        editor.apply()
    }

    fun peekIdleSleepSnapshot(context: Context): IdleSleepSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return IdleSleepSnapshot(
            idleStartTimeMillis = prefs.getLong(KEY_IDLE_START_TS, -1L),
            wasOfflineAtSleepStart = prefs.getBoolean(KEY_OFFLINE_AT_START, false),
            wasOfflineAtWake = prefs.getBoolean(KEY_OFFLINE_AT_WAKE, false),
            wakeSnapshotCaptured = prefs.getBoolean(KEY_WAKE_CAPTURED, false),
            firstWakeTimeMillis = prefs.getLong(KEY_FIRST_WAKE_TS, 0L),
            lastVerifiedOfflineAsleepMillis = prefs.getLong(KEY_LAST_OFFLINE_ASLEEP_TS, 0L),
            offlineAsleepCheckCount = prefs.getInt(KEY_OFFLINE_ASLEEP_COUNT, 0)
        )
    }

    /**
     * Consumes and clears the current idle sleep window on ACTION_USER_PRESENT
     * or during orphan sleep recovery on app launch / service restart.
     */
    fun consumeIdleSleepSnapshot(
        context: Context,
        fallbackOfflineNow: Boolean
    ): IdleSleepSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val startTs = prefs.getLong(KEY_IDLE_START_TS, -1L)
        val offlineStart = prefs.getBoolean(KEY_OFFLINE_AT_START, false)
        val wakeCaptured = prefs.getBoolean(KEY_WAKE_CAPTURED, false)
        val firstWakeTs = prefs.getLong(KEY_FIRST_WAKE_TS, 0L)
        val lastOfflineAsleepTs = prefs.getLong(KEY_LAST_OFFLINE_ASLEEP_TS, 0L)
        val offlineAsleepCount = prefs.getInt(KEY_OFFLINE_ASLEEP_COUNT, 0)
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
            .putLong(KEY_FIRST_WAKE_TS, 0L)
            .putLong(KEY_LAST_OFFLINE_ASLEEP_TS, 0L)
            .putInt(KEY_OFFLINE_ASLEEP_COUNT, 0)
            .apply()

        return IdleSleepSnapshot(
            idleStartTimeMillis = startTs,
            wasOfflineAtSleepStart = offlineStart,
            wasOfflineAtWake = offlineWake,
            wakeSnapshotCaptured = wakeCaptured,
            firstWakeTimeMillis = firstWakeTs,
            lastVerifiedOfflineAsleepMillis = lastOfflineAsleepTs,
            offlineAsleepCheckCount = offlineAsleepCount
        )
    }

    fun recordEvaluationOutcome(
        context: Context,
        code: String,
        detail: String,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_EVAL_TS, timestampMillis)
            .putString(KEY_LAST_EVAL_CODE, code)
            .putString(KEY_LAST_EVAL_DETAIL, detail)
            .apply()
    }

    fun markServiceAlive(
        context: Context,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_SERVICE_ALIVE_TS, timestampMillis)
            .apply()
    }

    fun getDiagnosticInfo(context: Context): SleepDiagnosticInfo {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return SleepDiagnosticInfo(
            lastScreenOffMillis = prefs.getLong(KEY_LAST_SCREEN_OFF_TS, 0L),
            activeIdleStartMillis = prefs.getLong(KEY_IDLE_START_TS, -1L),
            wasOfflineAtStart = prefs.getBoolean(KEY_OFFLINE_AT_START, false),
            lastEvalMillis = prefs.getLong(KEY_LAST_EVAL_TS, 0L),
            lastEvalCode = prefs.getString(KEY_LAST_EVAL_CODE, "") ?: "",
            lastEvalDetail = prefs.getString(KEY_LAST_EVAL_DETAIL, "") ?: "",
            serviceLastAliveMillis = prefs.getLong(KEY_SERVICE_ALIVE_TS, 0L)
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
            .putLong(KEY_FIRST_WAKE_TS, 0L)
            .putLong(KEY_LAST_OFFLINE_ASLEEP_TS, 0L)
            .putInt(KEY_OFFLINE_ASLEEP_COUNT, 0)
            .apply()
    }

    fun getLastScreenOffTimestamp(context: Context): Long {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SCREEN_OFF_TS, 0L)
    }

    fun clearStaleScreenOff(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SCREEN_OFF_TS, 0L)
            .apply()
    }
}
