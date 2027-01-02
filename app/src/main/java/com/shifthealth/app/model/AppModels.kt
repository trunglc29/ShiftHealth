package com.shifthealth.app.model

import androidx.annotation.StringRes
import com.shifthealth.app.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime

enum class ThemeStyle(val code: String) {
    NATURE("NATURE"),
    WARRIOR("WARRIOR"),
    RTOC("RTOC"),
    CULTIVATION("CULTIVATION"),
    FIRE("FIRE");

    val isAnyCultivation: Boolean
        get() = this == RTOC || this == CULTIVATION

    fun next(): ThemeStyle = when (this) {
        NATURE -> WARRIOR
        WARRIOR -> RTOC
        RTOC -> CULTIVATION
        CULTIVATION -> FIRE
        FIRE -> NATURE
    }

    companion object {
        fun fromCode(code: String?): ThemeStyle {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NATURE
        }
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromCode(code: String?, default: ThemeMode = SYSTEM): ThemeMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: default
        }
    }
}

enum class CultivationTrackMode(val code: String) {
    MARTIAL_HEART("MARTIAL_HEART"),
    IMMORTAL_DAO("IMMORTAL_DAO");

    companion object {
        fun fromCode(code: String?): CultivationTrackMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MARTIAL_HEART
        }
    }
}

enum class HomeWorkoutType(
    val code: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    @StringRes val exercisesRes: Int,
    val defaultMinutes: Int
) {
    PUSH_PULL(
        code = "PUSH_PULL",
        titleRes = R.string.workout_type_upper_title,
        descRes = R.string.workout_type_upper_desc,
        exercisesRes = R.string.workout_type_upper_exercises,
        defaultMinutes = 15
    ),
    LEGS_CORE(
        code = "LEGS_CORE",
        titleRes = R.string.workout_type_lower_title,
        descRes = R.string.workout_type_lower_desc,
        exercisesRes = R.string.workout_type_lower_exercises,
        defaultMinutes = 15
    ),
    STRETCH_MOBILITY(
        code = "STRETCH_MOBILITY",
        titleRes = R.string.workout_type_stretch_title,
        descRes = R.string.workout_type_stretch_desc,
        exercisesRes = R.string.workout_type_stretch_exercises,
        defaultMinutes = 10
    ),
    CARDIO_BRISK(
        code = "CARDIO_BRISK",
        titleRes = R.string.workout_type_cardio_title,
        descRes = R.string.workout_type_cardio_desc,
        exercisesRes = R.string.workout_type_cardio_exercises,
        defaultMinutes = 15
    );

    companion object {
        fun recommendedFor(date: LocalDate, shift: ShiftType): HomeWorkoutType {
            if (shift == ShiftType.K3) return STRETCH_MOBILITY
            return when (date.dayOfWeek) {
                DayOfWeek.MONDAY, DayOfWeek.THURSDAY -> PUSH_PULL
                DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> LEGS_CORE
                DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY -> STRETCH_MOBILITY
                DayOfWeek.SUNDAY -> CARDIO_BRISK
            }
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

enum class QuoteLanguageMode(val code: String, val pillLabel: String) {
    FOLLOW_APP("FOLLOW_APP", "Auto"),
    VI("VI", "VI"),
    EN("EN", "EN"),
    ZH("ZH", "中文");

    companion object {
        fun fromCode(code: String?): QuoteLanguageMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FOLLOW_APP
        }
    }
}

data class RecoveryQuestState(
    val isActive: Boolean = false,
    val step1BodyDone: Boolean = false,
    val step2EnvDone: Boolean = false,
    val step3EnergyDone: Boolean = false,
    val triggeredAtMillis: Long = 0L
) {
    val completedCount: Int
        get() = (if (step1BodyDone) 1 else 0) +
            (if (step2EnvDone) 1 else 0) +
            (if (step3EnergyDone) 1 else 0)

    val isAllCompleted: Boolean
        get() = step1BodyDone && step2EnvDone && step3EnergyDone
}

data class CleanRateStats(
    val cleanDays30: Int = 30,
    val totalDays30: Int = 30,
    val cleanRate30Percent: Int = 100,
    val cleanDaysAllTime: Long = 1L,
    val totalDaysAllTime: Long = 1L,
    val cleanRateAllTimePercent: Int = 100
)

enum class WidgetBackgroundStyle(val code: String) {
    AUTO_THEME("AUTO_THEME"),
    DARK_GLASS("DARK_GLASS"),
    TRANSPARENT("TRANSPARENT"),
    LIGHT_GARDEN("LIGHT_GARDEN"),
    WARRIOR_RED("WARRIOR_RED"),
    RTOC_INK("RTOC_INK"),
    CULTIVATION_STAR("CULTIVATION_STAR"),
    FIRE_FLAME("FIRE_FLAME");

    companion object {
        fun fromCode(code: String?, default: WidgetBackgroundStyle = AUTO_THEME): WidgetBackgroundStyle {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: default
        }
    }
}

data class WidgetSettings(
    val style: WidgetBackgroundStyle = WidgetBackgroundStyle.AUTO_THEME,
    val opacityPercent: Int = 65,
    val showGardenDays: Boolean = false
)

data class SleepStreakStats(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalGoodSleeps: Int = 0
)

data class BedtimeConfig(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

data class UserSettings(
    val sleepThresholdMinutes: Int = 180,
    val workoutWeeklyGoal: Int = 4,
    val completedWorkoutDates: Set<String> = emptySet(),
    val autoRotateEnabled: Boolean = false,
    val rotationAnchorDate: String = LocalDate.now().toString(),
    val rotationAnchorShift: ShiftType = ShiftType.K1,
    val rotationDaysPerShift: Int = 3,
    val k1Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 22, minute = 30),
    val k2Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 0, minute = 30),
    val k3Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 8, minute = 45),
    val offBedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 23, minute = 0),
    val bufferK3Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 18, minute = 0),
    val tightK2ToK1Bedtime: BedtimeConfig = BedtimeConfig(enabled = true, hour = 0, minute = 5),
    val goodSleepNotificationEnabled: Boolean = true,
    val currentStreakStartTimeMillis: Long = -1L,
    val journeyStartDate: String = "2023-04-18",
    val themeStyle: ThemeStyle = ThemeStyle.NATURE,
    val natureThemeMode: ThemeMode = ThemeMode.LIGHT,
    val warriorThemeMode: ThemeMode = ThemeMode.DARK,
    val rtocThemeMode: ThemeMode = ThemeMode.LIGHT,
    val cultivationThemeMode: ThemeMode = ThemeMode.DARK,
    val fireThemeMode: ThemeMode = ThemeMode.DARK,
    val autoDarkOnK3OrSleep: Boolean = false,
    val cultivationTrackMode: CultivationTrackMode = CultivationTrackMode.MARTIAL_HEART,
    val bedtimeAntiDisturbMode: BedtimeAntiDisturbMode = BedtimeAntiDisturbMode.SMART_IDLE,
    val bedtimeIdleThresholdMinutes: Int = 15,
    val bedtimeRespectDnd: Boolean = true,
    val skipNextBedtimeReminderUntil: Long = 0L,
    val quoteLanguage: QuoteLanguageMode = QuoteLanguageMode.FOLLOW_APP,
    val showQuoteTranslation: Boolean = true,
    val favoriteQuoteIds: Set<String> = emptySet(),
    val recoveryQuest: RecoveryQuestState = RecoveryQuestState(),
    val widgetSettings: WidgetSettings = WidgetSettings(),
    val gardenAnimationsEnabled: Boolean = true,
    val roadmap: RoadmapState = RoadmapState(),
    val dailyLogs: Map<String, DailyLogEntry> = emptyMap(),
    val shortcuts: List<ShortcutItem> = emptyList(),
    val gistSync: GistSyncConfig = GistSyncConfig()
) {
    val activeThemeMode: ThemeMode
        get() = when (themeStyle) {
            ThemeStyle.NATURE -> natureThemeMode
            ThemeStyle.WARRIOR -> warriorThemeMode
            ThemeStyle.RTOC -> rtocThemeMode
            ThemeStyle.CULTIVATION -> cultivationThemeMode
            ThemeStyle.FIRE -> fireThemeMode
        }

    fun bedtimeFor(shift: ShiftType): BedtimeConfig = when (shift) {
        ShiftType.K1 -> k1Bedtime
        ShiftType.K2 -> k2Bedtime
        ShiftType.K3 -> k3Bedtime
        ShiftType.OFF -> offBedtime
    }
}

data class NextBedtimeInfo(
    val triggerAt: ZonedDateTime,
    val shiftType: ShiftType,
    val reason: String
)

data class DayWorkoutStat(
    val date: LocalDate,
    val completed: Boolean
)

data class DaySleepStat(
    val date: LocalDate,
    val totalMinutes: Int
)

data class PermissionCheckState(
    val postNotificationsGranted: Boolean = false,
    val exactAlarmGranted: Boolean = false,
    val ignoringBatteryOptimizations: Boolean = false
) {
    val allCorePermissionsGranted: Boolean
        get() = postNotificationsGranted &&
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
    val workoutDaysCount: Int,
    val sleepSessionsCount: Int,
    val disciplineStreaksCount: Int
)
