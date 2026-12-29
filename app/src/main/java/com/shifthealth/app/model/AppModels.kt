package com.shifthealth.app.model

import java.time.LocalDate
import java.time.ZonedDateTime

enum class ThemeMode(val code: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromCode(code: String?): ThemeMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
        }
    }
}

enum class BedtimeAntiDisturbMode(val code: String) {
    SMART_IDLE("SMART_IDLE"),
    ONLY_WHEN_SCREEN_ON("ONLY_WHEN_SCREEN_ON"),
    ALWAYS("ALWAYS");

    companion object {
        fun fromCode(code: String?): BedtimeAntiDisturbMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SMART_IDLE
        }
    }
}

data class BedtimeConfig(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

data class UserSettings(
    val stepGoal: Int = 8000,
    val sleepThresholdMinutes: Int = 180,
    val autoRotateEnabled: Boolean = false,
    val rotationAnchorDate: String = LocalDate.now().toString(),
    val rotationAnchorShift: ShiftType = ShiftType.K1,
    val rotationDaysPerShift: Int = 3,
    val k1Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 22, minute = 30),
    val k2Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 0, minute = 30),
    val k3Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 8, minute = 45),
    val offBedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 23, minute = 0),
    val currentStreakStartTimeMillis: Long = -1L,
    val journeyStartDate: String = "2023-04-18",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val bedtimeAntiDisturbMode: BedtimeAntiDisturbMode = BedtimeAntiDisturbMode.SMART_IDLE,
    val bedtimeIdleThresholdMinutes: Int = 15,
    val bedtimeRespectDnd: Boolean = true,
    val skipNextBedtimeReminderUntil: Long = 0L
) {
    fun bedtimeFor(shift: ShiftType): BedtimeConfig = when (shift) {
        ShiftType.K1 -> k1Bedtime
        ShiftType.K2 -> k2Bedtime
        ShiftType.K3 -> k3Bedtime
        ShiftType.OFF -> offBedtime
    }
}

data class StepSensorState(
    val trackedDate: String = "",
    val baseline: Float = -1f,
    val carryOver: Int = 0,
    val lastRawValue: Float = -1f,
    val rebootPending: Boolean = false
)

data class NextBedtimeInfo(
    val triggerAt: ZonedDateTime,
    val shiftType: ShiftType,
    val reason: String
)

data class DayStepStat(
    val date: LocalDate,
    val steps: Int,
    val goal: Int
)

data class DaySleepStat(
    val date: LocalDate,
    val totalMinutes: Int
)

data class PermissionCheckState(
    val activityRecognitionGranted: Boolean = false,
    val postNotificationsGranted: Boolean = false,
    val exactAlarmGranted: Boolean = false,
    val ignoringBatteryOptimizations: Boolean = false,
    val hasStepCounterSensor: Boolean = true
) {
    val allCorePermissionsGranted: Boolean
        get() = activityRecognitionGranted &&
            postNotificationsGranted &&
            exactAlarmGranted &&
            ignoringBatteryOptimizations
}

data class IronWillImportResult(
    val importedCount: Int,
    val skippedDuplicates: Int,
    val invalidLines: Int,
    val updatedActiveStartMillis: Long?
)

data class BackupRestoreSummary(
    val stepDaysCount: Int,
    val sleepSessionsCount: Int,
    val disciplineStreaksCount: Int
)
