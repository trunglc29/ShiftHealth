package com.shifthealth.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shifthealth.app.domain.IeltsRoadmapEngine
import com.shifthealth.app.model.BedtimeAntiDisturbMode
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.DailyLogEntry
import com.shifthealth.app.model.GistSyncConfig
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.RecoveryQuestState
import com.shifthealth.app.model.RoadmapState
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ShortcutType
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.model.WidgetBackgroundStyle
import com.shifthealth.app.model.WidgetSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

private val Context.shiftHealthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shifthealth_preferences"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SLEEP_THRESHOLD_MINUTES = intPreferencesKey("sleep_threshold_minutes")
        val WORKOUT_WEEKLY_GOAL = intPreferencesKey("workout_weekly_goal")
        val COMPLETED_WORKOUT_DATES = stringSetPreferencesKey("completed_workout_dates")

        val AUTO_ROTATE_ENABLED = booleanPreferencesKey("auto_rotate_enabled")
        val ROTATION_ANCHOR_DATE = stringPreferencesKey("rotation_anchor_date")
        val ROTATION_ANCHOR_SHIFT = stringPreferencesKey("rotation_anchor_shift")
        val ROTATION_DAYS_PER_SHIFT = intPreferencesKey("rotation_days_per_shift")

        val K1_BEDTIME_ENABLED = booleanPreferencesKey("k1_bedtime_enabled")
        val K1_BEDTIME_HOUR = intPreferencesKey("k1_bedtime_hour")
        val K1_BEDTIME_MINUTE = intPreferencesKey("k1_bedtime_minute")

        val K2_BEDTIME_ENABLED = booleanPreferencesKey("k2_bedtime_enabled")
        val K2_BEDTIME_HOUR = intPreferencesKey("k2_bedtime_hour")
        val K2_BEDTIME_MINUTE = intPreferencesKey("k2_bedtime_minute")

        val K3_BEDTIME_ENABLED = booleanPreferencesKey("k3_bedtime_enabled")
        val K3_BEDTIME_HOUR = intPreferencesKey("k3_bedtime_hour")
        val K3_BEDTIME_MINUTE = intPreferencesKey("k3_bedtime_minute")

        val OFF_BEDTIME_ENABLED = booleanPreferencesKey("off_bedtime_enabled")
        val OFF_BEDTIME_HOUR = intPreferencesKey("off_bedtime_hour")
        val OFF_BEDTIME_MINUTE = intPreferencesKey("off_bedtime_minute")

        val BUFFER_K3_BEDTIME_ENABLED = booleanPreferencesKey("buffer_k3_bedtime_enabled")
        val BUFFER_K3_BEDTIME_HOUR = intPreferencesKey("buffer_k3_bedtime_hour")
        val BUFFER_K3_BEDTIME_MINUTE = intPreferencesKey("buffer_k3_bedtime_minute")

        val TIGHT_K2_K1_BEDTIME_ENABLED = booleanPreferencesKey("tight_k2_k1_bedtime_enabled")
        val TIGHT_K2_K1_BEDTIME_HOUR = intPreferencesKey("tight_k2_k1_bedtime_hour")
        val TIGHT_K2_K1_BEDTIME_MINUTE = intPreferencesKey("tight_k2_k1_bedtime_minute")

        val GOOD_SLEEP_NOTIF_ENABLED = booleanPreferencesKey("good_sleep_notif_enabled")

        val CURRENT_STREAK_START_TIME = longPreferencesKey("current_streak_start_time")
        val JOURNEY_START_DATE = stringPreferencesKey("journey_start_date")
        val DISCIPLINE_SEED_CHECKED = booleanPreferencesKey("discipline_seed_checked")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val NATURE_THEME_MODE = stringPreferencesKey("nature_theme_mode")
        val WARRIOR_THEME_MODE = stringPreferencesKey("warrior_theme_mode")
        val RTOC_THEME_MODE = stringPreferencesKey("rtoc_theme_mode")
        val CULTIVATION_THEME_MODE = stringPreferencesKey("cultivation_theme_mode")
        val FIRE_THEME_MODE = stringPreferencesKey("fire_theme_mode")
        val AUTO_DARK_K3_SLEEP = booleanPreferencesKey("auto_dark_k3_sleep")
        val CULTIVATION_TRACK_MODE = stringPreferencesKey("cultivation_track_mode")

        val BEDTIME_ANTI_DISTURB_MODE = stringPreferencesKey("bedtime_anti_disturb_mode")
        val BEDTIME_IDLE_THRESHOLD_MINUTES = intPreferencesKey("bedtime_idle_threshold_minutes")
        val BEDTIME_RESPECT_DND = booleanPreferencesKey("bedtime_respect_dnd")
        val SKIP_NEXT_BEDTIME_UNTIL = longPreferencesKey("skip_next_bedtime_reminder_until")

        val QUOTE_LANGUAGE = stringPreferencesKey("quote_language")
        val SHOW_QUOTE_TRANSLATION = booleanPreferencesKey("show_quote_translation")
        val FAVORITE_QUOTE_IDS = stringSetPreferencesKey("favorite_quote_ids")

        val RECOVERY_QUEST_ACTIVE = booleanPreferencesKey("recovery_quest_active")
        val RECOVERY_QUEST_STEP1 = booleanPreferencesKey("recovery_quest_step1")
        val RECOVERY_QUEST_STEP2 = booleanPreferencesKey("recovery_quest_step2")
        val RECOVERY_QUEST_STEP3 = booleanPreferencesKey("recovery_quest_step3")
        val RECOVERY_QUEST_TRIGGERED_AT = longPreferencesKey("recovery_quest_triggered_at")

        val WIDGET_STYLE = stringPreferencesKey("widget_style")
        val WIDGET_OPACITY_PERCENT = intPreferencesKey("widget_opacity_percent")
        val WIDGET_SHOW_GARDEN_DAYS = booleanPreferencesKey("widget_show_garden_days")
        val WIDGET_CURRENT_QUOTE_ID = stringPreferencesKey("widget_current_quote_id")
        val WIDGET_CURRENT_QUOTE_DATE = stringPreferencesKey("widget_current_quote_date")

        val GARDEN_ANIMATIONS_ENABLED = booleanPreferencesKey("garden_animations_enabled")

        // Pure IELTS 6.5 Roadmap, Separate English/Workout Shortcuts, Daily Logs & Private Gist Sync
        val ROADMAP_CURRENT_STAGE = intPreferencesKey("roadmap_current_stage")
        val ROADMAP_DAY_TYPE_OVERRIDE = stringPreferencesKey("roadmap_day_type_override")
        val ROADMAP_CHECKED_MILESTONES = stringSetPreferencesKey("roadmap_checked_milestones")
        val ROADMAP_UPDATED_AT = longPreferencesKey("roadmap_updated_at")
        val ROADMAP_COLLAPSED = booleanPreferencesKey("roadmap_collapsed")
        val DAILY_LOGS_JSON = stringPreferencesKey("healthy_daily_logs_json")
        val SHORTCUTS_JSON = stringPreferencesKey("healthy_shortcuts_json")
        val GIST_SYNC_TOKEN = stringPreferencesKey("gist_sync_token")
        val GIST_SYNC_ID = stringPreferencesKey("gist_sync_id")
        val GIST_LAST_SYNC_MILLIS = longPreferencesKey("gist_last_sync_millis")
        val GIST_AUTO_SYNC_ENABLED = booleanPreferencesKey("gist_auto_sync_enabled")
        val QUOTES_UPDATED_AT = longPreferencesKey("quotes_updated_at")
        val GARDEN_UPDATED_AT = longPreferencesKey("garden_updated_at")
        val THEME_UPDATED_AT = longPreferencesKey("theme_updated_at")
        val SHIFTS_UPDATED_AT = longPreferencesKey("shifts_updated_at")
    }

    val userSettingsFlow: Flow<UserSettings> = context.shiftHealthDataStore.data.map { prefs ->
        UserSettings(
            sleepThresholdMinutes = prefs[Keys.SLEEP_THRESHOLD_MINUTES] ?: 180,
            workoutWeeklyGoal = (prefs[Keys.WORKOUT_WEEKLY_GOAL] ?: 4).coerceIn(1, 7),
            completedWorkoutDates = prefs[Keys.COMPLETED_WORKOUT_DATES] ?: emptySet(),
            autoRotateEnabled = prefs[Keys.AUTO_ROTATE_ENABLED] ?: false,
            rotationAnchorDate = prefs[Keys.ROTATION_ANCHOR_DATE] ?: LocalDate.now().toString(),
            rotationAnchorShift = ShiftType.fromCode(prefs[Keys.ROTATION_ANCHOR_SHIFT]),
            rotationDaysPerShift = prefs[Keys.ROTATION_DAYS_PER_SHIFT] ?: 3,
            k1Bedtime = BedtimeConfig(
                enabled = prefs[Keys.K1_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.K1_BEDTIME_HOUR] ?: 22,
                minute = prefs[Keys.K1_BEDTIME_MINUTE] ?: 30
            ),
            k2Bedtime = BedtimeConfig(
                enabled = prefs[Keys.K2_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.K2_BEDTIME_HOUR] ?: 0,
                minute = prefs[Keys.K2_BEDTIME_MINUTE] ?: 30
            ),
            k3Bedtime = BedtimeConfig(
                enabled = prefs[Keys.K3_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.K3_BEDTIME_HOUR] ?: 8,
                minute = prefs[Keys.K3_BEDTIME_MINUTE] ?: 45
            ),
            offBedtime = BedtimeConfig(
                enabled = prefs[Keys.OFF_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.OFF_BEDTIME_HOUR] ?: 23,
                minute = prefs[Keys.OFF_BEDTIME_MINUTE] ?: 0
            ),
            bufferK3Bedtime = BedtimeConfig(
                enabled = prefs[Keys.BUFFER_K3_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.BUFFER_K3_BEDTIME_HOUR] ?: 18,
                minute = prefs[Keys.BUFFER_K3_BEDTIME_MINUTE] ?: 0
            ),
            tightK2ToK1Bedtime = BedtimeConfig(
                enabled = prefs[Keys.TIGHT_K2_K1_BEDTIME_ENABLED] ?: true,
                hour = prefs[Keys.TIGHT_K2_K1_BEDTIME_HOUR] ?: 0,
                minute = prefs[Keys.TIGHT_K2_K1_BEDTIME_MINUTE] ?: 5
            ),
            goodSleepNotificationEnabled = prefs[Keys.GOOD_SLEEP_NOTIF_ENABLED] ?: true,
            currentStreakStartTimeMillis = prefs[Keys.CURRENT_STREAK_START_TIME] ?: -1L,
            journeyStartDate = prefs[Keys.JOURNEY_START_DATE] ?: "2023-04-18",
            themeStyle = ThemeStyle.fromCode(prefs[Keys.THEME_STYLE]),
            natureThemeMode = prefs[Keys.NATURE_THEME_MODE]?.let { ThemeMode.fromCode(it, ThemeMode.LIGHT) }
                ?: ThemeMode.fromCode(prefs[Keys.THEME_MODE], ThemeMode.LIGHT),
            warriorThemeMode = prefs[Keys.WARRIOR_THEME_MODE]?.let { ThemeMode.fromCode(it, ThemeMode.DARK) }
                ?: ThemeMode.DARK,
            rtocThemeMode = prefs[Keys.RTOC_THEME_MODE]?.let { ThemeMode.fromCode(it, ThemeMode.LIGHT) }
                ?: ThemeMode.LIGHT,
            cultivationThemeMode = prefs[Keys.CULTIVATION_THEME_MODE]?.let { ThemeMode.fromCode(it, ThemeMode.DARK) }
                ?: ThemeMode.DARK,
            fireThemeMode = prefs[Keys.FIRE_THEME_MODE]?.let { ThemeMode.fromCode(it, ThemeMode.DARK) }
                ?: ThemeMode.DARK,
            autoDarkOnK3OrSleep = prefs[Keys.AUTO_DARK_K3_SLEEP] ?: false,
            cultivationTrackMode = CultivationTrackMode.fromCode(prefs[Keys.CULTIVATION_TRACK_MODE]),
            bedtimeAntiDisturbMode = BedtimeAntiDisturbMode.fromCode(prefs[Keys.BEDTIME_ANTI_DISTURB_MODE]),
            bedtimeIdleThresholdMinutes = prefs[Keys.BEDTIME_IDLE_THRESHOLD_MINUTES] ?: 15,
            bedtimeRespectDnd = prefs[Keys.BEDTIME_RESPECT_DND] ?: true,
            skipNextBedtimeReminderUntil = prefs[Keys.SKIP_NEXT_BEDTIME_UNTIL] ?: 0L,
            quoteLanguage = QuoteLanguageMode.fromCode(prefs[Keys.QUOTE_LANGUAGE]),
            showQuoteTranslation = prefs[Keys.SHOW_QUOTE_TRANSLATION] ?: true,
            favoriteQuoteIds = prefs[Keys.FAVORITE_QUOTE_IDS] ?: emptySet(),
            recoveryQuest = RecoveryQuestState(
                isActive = prefs[Keys.RECOVERY_QUEST_ACTIVE] ?: false,
                step1BodyDone = prefs[Keys.RECOVERY_QUEST_STEP1] ?: false,
                step2EnvDone = prefs[Keys.RECOVERY_QUEST_STEP2] ?: false,
                step3EnergyDone = prefs[Keys.RECOVERY_QUEST_STEP3] ?: false,
                triggeredAtMillis = prefs[Keys.RECOVERY_QUEST_TRIGGERED_AT] ?: 0L
            ),
            widgetSettings = WidgetSettings(
                style = WidgetBackgroundStyle.fromCode(prefs[Keys.WIDGET_STYLE], WidgetBackgroundStyle.AUTO_THEME),
                opacityPercent = (prefs[Keys.WIDGET_OPACITY_PERCENT] ?: 65).coerceIn(0, 80),
                showGardenDays = prefs[Keys.WIDGET_SHOW_GARDEN_DAYS] ?: false
            ),
            gardenAnimationsEnabled = prefs[Keys.GARDEN_ANIMATIONS_ENABLED] ?: true,
            roadmap = RoadmapState(
                currentStage = (prefs[Keys.ROADMAP_CURRENT_STAGE] ?: 1).coerceIn(1, 3),
                dayTypeOverride = prefs[Keys.ROADMAP_DAY_TYPE_OVERRIDE]?.takeIf { it == "A" || it == "B" },
                checkedMilestones = prefs[Keys.ROADMAP_CHECKED_MILESTONES] ?: emptySet(),
                updatedAt = prefs[Keys.ROADMAP_UPDATED_AT] ?: 0L,
                isCollapsed = prefs[Keys.ROADMAP_COLLAPSED] ?: false
            ),
            dailyLogs = decodeDailyLogs(prefs[Keys.DAILY_LOGS_JSON]),
            shortcuts = decodeShortcuts(prefs[Keys.SHORTCUTS_JSON]),
            gistSync = GistSyncConfig(
                token = prefs[Keys.GIST_SYNC_TOKEN] ?: "",
                gistId = prefs[Keys.GIST_SYNC_ID] ?: "",
                lastSyncMillis = prefs[Keys.GIST_LAST_SYNC_MILLIS] ?: 0L,
                autoSyncEnabled = prefs[Keys.GIST_AUTO_SYNC_ENABLED] ?: true
            )
        )
    }

    suspend fun getUserSettings(): UserSettings = userSettingsFlow.first()

    suspend fun updateSleepThresholdMinutes(minutes: Int) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SLEEP_THRESHOLD_MINUTES] = minutes.coerceIn(120, 300)
        }
    }

    suspend fun updateWorkoutWeeklyGoal(goal: Int) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WORKOUT_WEEKLY_GOAL] = goal.coerceIn(1, 7)
        }
    }

    suspend fun toggleWorkoutCompleted(dateIso: String) {
        context.shiftHealthDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_WORKOUT_DATES] ?: emptySet()
            val markingDone = dateIso !in current
            prefs[Keys.COMPLETED_WORKOUT_DATES] = if (markingDone) {
                current + dateIso
            } else {
                current - dateIso
            }
            // Keep dailyLogs[dateIso].workoutDoneIds synchronized for Study & Fit tab and Gist 2-way sync
            val map = decodeDailyLogs(prefs[Keys.DAILY_LOGS_JSON]).toMutableMap()
            val prev = map[dateIso] ?: DailyLogEntry(dateIso = dateIso)
            val now = System.currentTimeMillis()
            val nextWoIds = if (markingDone) {
                prev.workoutDoneIds.ifEmpty { setOf("wo-band-1", "wo-band-2", "wo-band-3") }
            } else {
                emptySet()
            }
            map[dateIso] = prev.copy(workoutDoneIds = nextWoIds, updatedAt = now)
            prefs[Keys.DAILY_LOGS_JSON] = encodeDailyLogs(pruneOldDailyLogs(map))
        }
    }

    suspend fun updateAutoRotation(
        enabled: Boolean,
        anchorDate: String,
        anchorShift: ShiftType,
        daysPerShift: Int = 3
    ) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.AUTO_ROTATE_ENABLED] = enabled
            prefs[Keys.ROTATION_ANCHOR_DATE] = anchorDate
            prefs[Keys.ROTATION_ANCHOR_SHIFT] = anchorShift.code
            prefs[Keys.ROTATION_DAYS_PER_SHIFT] = daysPerShift.coerceIn(1, 14)
            prefs[Keys.SHIFTS_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateBedtime(shift: ShiftType, config: BedtimeConfig) {
        context.shiftHealthDataStore.edit { prefs ->
            when (shift) {
                ShiftType.K1 -> {
                    prefs[Keys.K1_BEDTIME_ENABLED] = config.enabled
                    prefs[Keys.K1_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
                    prefs[Keys.K1_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
                }
                ShiftType.K2 -> {
                    prefs[Keys.K2_BEDTIME_ENABLED] = config.enabled
                    prefs[Keys.K2_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
                    prefs[Keys.K2_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
                }
                ShiftType.K3 -> {
                    prefs[Keys.K3_BEDTIME_ENABLED] = config.enabled
                    prefs[Keys.K3_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
                    prefs[Keys.K3_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
                }
                ShiftType.OFF -> {
                    prefs[Keys.OFF_BEDTIME_ENABLED] = config.enabled
                    prefs[Keys.OFF_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
                    prefs[Keys.OFF_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
                }
            }
            prefs[Keys.SKIP_NEXT_BEDTIME_UNTIL] = 0L
        }
    }

    suspend fun updateCurrentStreakStartTime(startTimeMillis: Long) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.CURRENT_STREAK_START_TIME] = startTimeMillis
            prefs[Keys.GARDEN_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateJourneyStartDate(dateIso: String) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.JOURNEY_START_DATE] = dateIso
        }
    }

    suspend fun updateThemeStyle(themeStyle: ThemeStyle) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.THEME_STYLE] = themeStyle.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun toggleThemeStyle() {
        context.shiftHealthDataStore.edit { prefs ->
            val current = ThemeStyle.fromCode(prefs[Keys.THEME_STYLE])
            val next = current.next()
            prefs[Keys.THEME_STYLE] = next.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateNatureThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.NATURE_THEME_MODE] = themeMode.code
            prefs[Keys.THEME_MODE] = themeMode.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateWarriorThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WARRIOR_THEME_MODE] = themeMode.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateRtocThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.RTOC_THEME_MODE] = themeMode.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateCultivationThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.CULTIVATION_THEME_MODE] = themeMode.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateFireThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.FIRE_THEME_MODE] = themeMode.code
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateAutoDarkOnK3OrSleep(enabled: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.AUTO_DARK_K3_SLEEP] = enabled
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateCultivationTrackMode(mode: CultivationTrackMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.CULTIVATION_TRACK_MODE] = mode.code
            prefs[Keys.GARDEN_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateActiveThemeMode(themeMode: ThemeMode) {
        context.shiftHealthDataStore.edit { prefs ->
            when (ThemeStyle.fromCode(prefs[Keys.THEME_STYLE])) {
                ThemeStyle.NATURE -> {
                    prefs[Keys.NATURE_THEME_MODE] = themeMode.code
                    prefs[Keys.THEME_MODE] = themeMode.code
                }
                ThemeStyle.WARRIOR -> {
                    prefs[Keys.WARRIOR_THEME_MODE] = themeMode.code
                }
                ThemeStyle.RTOC -> {
                    prefs[Keys.RTOC_THEME_MODE] = themeMode.code
                }
                ThemeStyle.CULTIVATION -> {
                    prefs[Keys.CULTIVATION_THEME_MODE] = themeMode.code
                }
                ThemeStyle.FIRE -> {
                    prefs[Keys.FIRE_THEME_MODE] = themeMode.code
                }
            }
            prefs[Keys.THEME_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateBedtimeAntiDisturbMode(mode: BedtimeAntiDisturbMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.BEDTIME_ANTI_DISTURB_MODE] = mode.code
        }
    }

    suspend fun updateBedtimeIdleThresholdMinutes(minutes: Int) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.BEDTIME_IDLE_THRESHOLD_MINUTES] = minutes.coerceIn(5, 120)
        }
    }

    suspend fun updateBedtimeRespectDnd(respect: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.BEDTIME_RESPECT_DND] = respect
        }
    }

    suspend fun updateSkipNextBedtimeReminderUntil(untilMillis: Long) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SKIP_NEXT_BEDTIME_UNTIL] = untilMillis.coerceAtLeast(0L)
        }
    }

    suspend fun updateQuoteLanguage(mode: QuoteLanguageMode) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.QUOTE_LANGUAGE] = mode.code
            prefs[Keys.QUOTES_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateShowQuoteTranslation(show: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SHOW_QUOTE_TRANSLATION] = show
            prefs[Keys.QUOTES_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun toggleFavoriteQuote(quoteId: String) {
        context.shiftHealthDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_QUOTE_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_QUOTE_IDS] = if (quoteId in current) {
                current - quoteId
            } else {
                current + quoteId
            }
            prefs[Keys.QUOTES_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun activateRecoveryQuest(triggeredAtMillis: Long) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.RECOVERY_QUEST_ACTIVE] = true
            prefs[Keys.RECOVERY_QUEST_STEP1] = false
            prefs[Keys.RECOVERY_QUEST_STEP2] = false
            prefs[Keys.RECOVERY_QUEST_STEP3] = false
            prefs[Keys.RECOVERY_QUEST_TRIGGERED_AT] = triggeredAtMillis
            prefs[Keys.GARDEN_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateRecoveryQuestStep(stepIndex: Int, done: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            when (stepIndex) {
                1 -> prefs[Keys.RECOVERY_QUEST_STEP1] = done
                2 -> prefs[Keys.RECOVERY_QUEST_STEP2] = done
                3 -> prefs[Keys.RECOVERY_QUEST_STEP3] = done
            }
            prefs[Keys.GARDEN_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun dismissRecoveryQuest() {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.RECOVERY_QUEST_ACTIVE] = false
            prefs[Keys.GARDEN_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun isDisciplineSeedChecked(): Boolean {
        val prefs = context.shiftHealthDataStore.data.first()
        return prefs[Keys.DISCIPLINE_SEED_CHECKED] ?: false
    }

    suspend fun markDisciplineSeedChecked() {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.DISCIPLINE_SEED_CHECKED] = true
        }
    }

    suspend fun updateBufferK3Bedtime(config: BedtimeConfig) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.BUFFER_K3_BEDTIME_ENABLED] = config.enabled
            prefs[Keys.BUFFER_K3_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
            prefs[Keys.BUFFER_K3_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
            prefs[Keys.SKIP_NEXT_BEDTIME_UNTIL] = 0L
        }
    }

    suspend fun updateTightK2ToK1Bedtime(config: BedtimeConfig) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.TIGHT_K2_K1_BEDTIME_ENABLED] = config.enabled
            prefs[Keys.TIGHT_K2_K1_BEDTIME_HOUR] = config.hour.coerceIn(0, 23)
            prefs[Keys.TIGHT_K2_K1_BEDTIME_MINUTE] = config.minute.coerceIn(0, 59)
            prefs[Keys.SKIP_NEXT_BEDTIME_UNTIL] = 0L
        }
    }

    suspend fun updateGoodSleepNotificationEnabled(enabled: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.GOOD_SLEEP_NOTIF_ENABLED] = enabled
        }
    }

    suspend fun updateWidgetStyle(style: WidgetBackgroundStyle) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WIDGET_STYLE] = style.code
        }
    }

    suspend fun updateWidgetOpacityPercent(percent: Int) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WIDGET_OPACITY_PERCENT] = percent.coerceIn(0, 80)
        }
    }

    suspend fun updateWidgetShowGardenDays(show: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WIDGET_SHOW_GARDEN_DAYS] = show
        }
    }

    suspend fun updateGardenAnimationsEnabled(enabled: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.GARDEN_ANIMATIONS_ENABLED] = enabled
        }
    }

    suspend fun getWidgetQuoteState(): Pair<String, String> {
        val prefs = context.shiftHealthDataStore.data.first()
        return (prefs[Keys.WIDGET_CURRENT_QUOTE_ID] ?: "") to
            (prefs[Keys.WIDGET_CURRENT_QUOTE_DATE] ?: "")
    }

    suspend fun saveWidgetQuoteState(quoteId: String, dateIso: String) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.WIDGET_CURRENT_QUOTE_ID] = quoteId
            prefs[Keys.WIDGET_CURRENT_QUOTE_DATE] = dateIso
        }
    }

    suspend fun restoreAllSettings(settings: UserSettings) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SLEEP_THRESHOLD_MINUTES] = settings.sleepThresholdMinutes.coerceIn(120, 300)
            prefs[Keys.WORKOUT_WEEKLY_GOAL] = settings.workoutWeeklyGoal.coerceIn(1, 7)
            prefs[Keys.COMPLETED_WORKOUT_DATES] = settings.completedWorkoutDates
            prefs[Keys.AUTO_ROTATE_ENABLED] = settings.autoRotateEnabled
            prefs[Keys.ROTATION_ANCHOR_DATE] = settings.rotationAnchorDate
            prefs[Keys.ROTATION_ANCHOR_SHIFT] = settings.rotationAnchorShift.code
            prefs[Keys.ROTATION_DAYS_PER_SHIFT] = settings.rotationDaysPerShift.coerceIn(1, 14)

            prefs[Keys.K1_BEDTIME_ENABLED] = settings.k1Bedtime.enabled
            prefs[Keys.K1_BEDTIME_HOUR] = settings.k1Bedtime.hour.coerceIn(0, 23)
            prefs[Keys.K1_BEDTIME_MINUTE] = settings.k1Bedtime.minute.coerceIn(0, 59)

            prefs[Keys.K2_BEDTIME_ENABLED] = settings.k2Bedtime.enabled
            prefs[Keys.K2_BEDTIME_HOUR] = settings.k2Bedtime.hour.coerceIn(0, 23)
            prefs[Keys.K2_BEDTIME_MINUTE] = settings.k2Bedtime.minute.coerceIn(0, 59)

            prefs[Keys.K3_BEDTIME_ENABLED] = settings.k3Bedtime.enabled
            prefs[Keys.K3_BEDTIME_HOUR] = settings.k3Bedtime.hour.coerceIn(0, 23)
            prefs[Keys.K3_BEDTIME_MINUTE] = settings.k3Bedtime.minute.coerceIn(0, 59)

            prefs[Keys.OFF_BEDTIME_ENABLED] = settings.offBedtime.enabled
            prefs[Keys.OFF_BEDTIME_HOUR] = settings.offBedtime.hour.coerceIn(0, 23)
            prefs[Keys.OFF_BEDTIME_MINUTE] = settings.offBedtime.minute.coerceIn(0, 59)

            prefs[Keys.BUFFER_K3_BEDTIME_ENABLED] = settings.bufferK3Bedtime.enabled
            prefs[Keys.BUFFER_K3_BEDTIME_HOUR] = settings.bufferK3Bedtime.hour.coerceIn(0, 23)
            prefs[Keys.BUFFER_K3_BEDTIME_MINUTE] = settings.bufferK3Bedtime.minute.coerceIn(0, 59)

            prefs[Keys.TIGHT_K2_K1_BEDTIME_ENABLED] = settings.tightK2ToK1Bedtime.enabled
            prefs[Keys.TIGHT_K2_K1_BEDTIME_HOUR] = settings.tightK2ToK1Bedtime.hour.coerceIn(0, 23)
            prefs[Keys.TIGHT_K2_K1_BEDTIME_MINUTE] = settings.tightK2ToK1Bedtime.minute.coerceIn(0, 59)

            prefs[Keys.GOOD_SLEEP_NOTIF_ENABLED] = settings.goodSleepNotificationEnabled

            if (settings.currentStreakStartTimeMillis > 0L) {
                prefs[Keys.CURRENT_STREAK_START_TIME] = settings.currentStreakStartTimeMillis
            }
            prefs[Keys.JOURNEY_START_DATE] = settings.journeyStartDate

            prefs[Keys.THEME_STYLE] = settings.themeStyle.code
            prefs[Keys.NATURE_THEME_MODE] = settings.natureThemeMode.code
            prefs[Keys.WARRIOR_THEME_MODE] = settings.warriorThemeMode.code
            prefs[Keys.RTOC_THEME_MODE] = settings.rtocThemeMode.code
            prefs[Keys.CULTIVATION_THEME_MODE] = settings.cultivationThemeMode.code
            prefs[Keys.FIRE_THEME_MODE] = settings.fireThemeMode.code
            prefs[Keys.AUTO_DARK_K3_SLEEP] = settings.autoDarkOnK3OrSleep
            prefs[Keys.CULTIVATION_TRACK_MODE] = settings.cultivationTrackMode.code
            prefs[Keys.THEME_MODE] = settings.natureThemeMode.code

            prefs[Keys.QUOTE_LANGUAGE] = settings.quoteLanguage.code
            prefs[Keys.SHOW_QUOTE_TRANSLATION] = settings.showQuoteTranslation
            prefs[Keys.FAVORITE_QUOTE_IDS] = settings.favoriteQuoteIds
            prefs[Keys.RECOVERY_QUEST_ACTIVE] = settings.recoveryQuest.isActive
            prefs[Keys.RECOVERY_QUEST_STEP1] = settings.recoveryQuest.step1BodyDone
            prefs[Keys.RECOVERY_QUEST_STEP2] = settings.recoveryQuest.step2EnvDone
            prefs[Keys.RECOVERY_QUEST_STEP3] = settings.recoveryQuest.step3EnergyDone
            prefs[Keys.RECOVERY_QUEST_TRIGGERED_AT] = settings.recoveryQuest.triggeredAtMillis

            prefs[Keys.WIDGET_STYLE] = settings.widgetSettings.style.code
            prefs[Keys.WIDGET_OPACITY_PERCENT] = settings.widgetSettings.opacityPercent.coerceIn(0, 80)
            prefs[Keys.WIDGET_SHOW_GARDEN_DAYS] = settings.widgetSettings.showGardenDays
            prefs[Keys.GARDEN_ANIMATIONS_ENABLED] = settings.gardenAnimationsEnabled

            prefs[Keys.ROADMAP_CURRENT_STAGE] = settings.roadmap.currentStage.coerceIn(1, 3)
            if (settings.roadmap.dayTypeOverride != null) {
                prefs[Keys.ROADMAP_DAY_TYPE_OVERRIDE] = settings.roadmap.dayTypeOverride
            } else {
                prefs.remove(Keys.ROADMAP_DAY_TYPE_OVERRIDE)
            }
            prefs[Keys.ROADMAP_CHECKED_MILESTONES] = settings.roadmap.checkedMilestones
            prefs[Keys.ROADMAP_UPDATED_AT] = settings.roadmap.updatedAt
            prefs[Keys.DAILY_LOGS_JSON] = encodeDailyLogs(settings.dailyLogs)
            if (settings.shortcuts.isNotEmpty()) {
                prefs[Keys.SHORTCUTS_JSON] = encodeShortcuts(settings.shortcuts)
            }
            if (settings.gistSync.gistId.isNotBlank()) {
                prefs[Keys.GIST_SYNC_ID] = settings.gistSync.gistId
            }
        }
    }

    // ==================== Roadmap, Daily Logs, Shortcuts & Gist Sync ====================

    suspend fun updateRoadmapStage(stage: Int) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.ROADMAP_CURRENT_STAGE] = stage.coerceIn(1, 3)
            prefs[Keys.ROADMAP_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateDayTypeOverride(override: String?) {
        context.shiftHealthDataStore.edit { prefs ->
            if (override == "A" || override == "B") {
                prefs[Keys.ROADMAP_DAY_TYPE_OVERRIDE] = override
            } else {
                prefs.remove(Keys.ROADMAP_DAY_TYPE_OVERRIDE)
            }
            prefs[Keys.ROADMAP_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun toggleRoadmapMilestone(milestoneId: String) {
        context.shiftHealthDataStore.edit { prefs ->
            val current = prefs[Keys.ROADMAP_CHECKED_MILESTONES] ?: emptySet()
            prefs[Keys.ROADMAP_CHECKED_MILESTONES] = if (milestoneId in current) {
                current - milestoneId
            } else {
                current + milestoneId
            }
            prefs[Keys.ROADMAP_UPDATED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateRoadmapCollapsed(collapsed: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.ROADMAP_COLLAPSED] = collapsed
        }
    }

    suspend fun applyMergedRoadmap(roadmap: RoadmapState) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.ROADMAP_CURRENT_STAGE] = roadmap.currentStage.coerceIn(1, 3)
            if (roadmap.dayTypeOverride == "A" || roadmap.dayTypeOverride == "B") {
                prefs[Keys.ROADMAP_DAY_TYPE_OVERRIDE] = roadmap.dayTypeOverride
            } else {
                prefs.remove(Keys.ROADMAP_DAY_TYPE_OVERRIDE)
            }
            prefs[Keys.ROADMAP_CHECKED_MILESTONES] = roadmap.checkedMilestones
            prefs[Keys.ROADMAP_UPDATED_AT] = roadmap.updatedAt
        }
    }

    suspend fun toggleDailyTask(
        dateIso: String,
        taskId: String,
        category: ShortcutCategory
    ) {
        context.shiftHealthDataStore.edit { prefs ->
            val map = decodeDailyLogs(prefs[Keys.DAILY_LOGS_JSON]).toMutableMap()
            val prev = map[dateIso] ?: DailyLogEntry(dateIso = dateIso)
            val now = System.currentTimeMillis()
            val updated = if (category == ShortcutCategory.ENGLISH) {
                val nextIds = if (taskId in prev.englishDoneIds) prev.englishDoneIds - taskId else prev.englishDoneIds + taskId
                prev.copy(englishDoneIds = nextIds, updatedAt = now)
            } else {
                val nextIds = if (taskId in prev.workoutDoneIds) prev.workoutDoneIds - taskId else prev.workoutDoneIds + taskId
                prev.copy(workoutDoneIds = nextIds, updatedAt = now)
            }
            map[dateIso] = updated
            prefs[Keys.DAILY_LOGS_JSON] = encodeDailyLogs(pruneOldDailyLogs(map))
            if (category == ShortcutCategory.WORKOUT) {
                val completedWorkouts = prefs[Keys.COMPLETED_WORKOUT_DATES] ?: emptySet()
                prefs[Keys.COMPLETED_WORKOUT_DATES] = if (updated.workoutDoneIds.isNotEmpty()) {
                    completedWorkouts + dateIso
                } else {
                    completedWorkouts - dateIso
                }
            }
        }
    }

    suspend fun applyMergedDailyLogs(merged: Map<String, DailyLogEntry>) {
        context.shiftHealthDataStore.edit { prefs ->
            val pruned = pruneOldDailyLogs(merged)
            prefs[Keys.DAILY_LOGS_JSON] = encodeDailyLogs(pruned)
            val existingWorkouts = (prefs[Keys.COMPLETED_WORKOUT_DATES] ?: emptySet()).toMutableSet()
            pruned.forEach { (dateIso, entry) ->
                if (entry.workoutDoneIds.isNotEmpty()) {
                    existingWorkouts.add(dateIso)
                } else if (entry.updatedAt > 0L) {
                    existingWorkouts.remove(dateIso)
                }
            }
            prefs[Keys.COMPLETED_WORKOUT_DATES] = existingWorkouts
        }
    }

    suspend fun saveShortcuts(shortcuts: List<ShortcutItem>) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SHORTCUTS_JSON] = encodeShortcuts(shortcuts)
        }
    }

    suspend fun updateGistSyncConfig(token: String, gistId: String) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.GIST_SYNC_TOKEN] = token.trim()
            prefs[Keys.GIST_SYNC_ID] = gistId.trim()
        }
    }

    suspend fun updateGistSyncAfterSuccess(gistId: String, syncedAtMillis: Long) {
        context.shiftHealthDataStore.edit { prefs ->
            if (gistId.isNotBlank()) {
                prefs[Keys.GIST_SYNC_ID] = gistId.trim()
            }
            prefs[Keys.GIST_LAST_SYNC_MILLIS] = syncedAtMillis
        }
    }

    suspend fun updateGistAutoSyncEnabled(enabled: Boolean) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.GIST_AUTO_SYNC_ENABLED] = enabled
        }
    }

    suspend fun getQuotesUpdatedAt(): Long {
        val prefs = context.shiftHealthDataStore.data.first()
        return prefs[Keys.QUOTES_UPDATED_AT] ?: 0L
    }

    suspend fun getGardenUpdatedAt(): Long {
        val prefs = context.shiftHealthDataStore.data.first()
        return prefs[Keys.GARDEN_UPDATED_AT] ?: 0L
    }

    suspend fun getThemeUpdatedAt(): Long {
        val prefs = context.shiftHealthDataStore.data.first()
        return prefs[Keys.THEME_UPDATED_AT] ?: 0L
    }

    suspend fun getShiftsUpdatedAt(): Long {
        val prefs = context.shiftHealthDataStore.data.first()
        return prefs[Keys.SHIFTS_UPDATED_AT] ?: 0L
    }

    suspend fun stampShiftsUpdatedAt(ts: Long = System.currentTimeMillis()) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.SHIFTS_UPDATED_AT] = ts
        }
    }

    suspend fun applyMergedTheme(
        themeStyle: ThemeStyle,
        natureMode: ThemeMode,
        warriorMode: ThemeMode,
        rtocMode: ThemeMode,
        cultivationMode: ThemeMode,
        fireMode: ThemeMode,
        autoDarkOnK3OrSleep: Boolean,
        updatedAt: Long
    ) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.THEME_STYLE] = themeStyle.code
            prefs[Keys.NATURE_THEME_MODE] = natureMode.code
            prefs[Keys.THEME_MODE] = natureMode.code
            prefs[Keys.WARRIOR_THEME_MODE] = warriorMode.code
            prefs[Keys.RTOC_THEME_MODE] = rtocMode.code
            prefs[Keys.CULTIVATION_THEME_MODE] = cultivationMode.code
            prefs[Keys.FIRE_THEME_MODE] = fireMode.code
            prefs[Keys.AUTO_DARK_K3_SLEEP] = autoDarkOnK3OrSleep
            prefs[Keys.THEME_UPDATED_AT] = updatedAt
        }
    }

    suspend fun stampQuotesUpdatedAt(ts: Long = System.currentTimeMillis()) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.QUOTES_UPDATED_AT] = ts
        }
    }

    suspend fun stampGardenUpdatedAt(ts: Long = System.currentTimeMillis()) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.GARDEN_UPDATED_AT] = ts
        }
    }

    suspend fun applyMergedQuotes(
        mode: QuoteLanguageMode,
        showTranslation: Boolean,
        favoriteIds: Set<String>,
        updatedAt: Long
    ) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.QUOTE_LANGUAGE] = mode.code
            prefs[Keys.SHOW_QUOTE_TRANSLATION] = showTranslation
            prefs[Keys.FAVORITE_QUOTE_IDS] = favoriteIds
            prefs[Keys.QUOTES_UPDATED_AT] = updatedAt
        }
    }

    suspend fun applyMergedRecoveryQuest(
        quest: RecoveryQuestState,
        updatedAt: Long
    ) {
        context.shiftHealthDataStore.edit { prefs ->
            prefs[Keys.RECOVERY_QUEST_ACTIVE] = quest.isActive
            prefs[Keys.RECOVERY_QUEST_STEP1] = quest.step1BodyDone
            prefs[Keys.RECOVERY_QUEST_STEP2] = quest.step2EnvDone
            prefs[Keys.RECOVERY_QUEST_STEP3] = quest.step3EnergyDone
            prefs[Keys.RECOVERY_QUEST_TRIGGERED_AT] = quest.triggeredAtMillis
            prefs[Keys.GARDEN_UPDATED_AT] = updatedAt
        }
    }

    private fun pruneOldDailyLogs(map: Map<String, DailyLogEntry>): Map<String, DailyLogEntry> {
        if (map.size <= 90) return map
        return map.entries.sortedByDescending { it.key }.take(90).associate { it.key to it.value }
    }

    private fun encodeDailyLogs(map: Map<String, DailyLogEntry>): String {
        val root = JSONObject()
        map.forEach { (dateIso, entry) ->
            root.put(dateIso, JSONObject().apply {
                put("englishDoneIds", JSONArray().apply { entry.englishDoneIds.sorted().forEach { put(it) } })
                put("workoutDoneIds", JSONArray().apply { entry.workoutDoneIds.sorted().forEach { put(it) } })
                put("sleepMinutes", entry.sleepMinutes)
                put("sleepStatus", entry.sleepStatus)
                put("updatedAt", entry.updatedAt)
            })
        }
        return root.toString()
    }

    private fun decodeDailyLogs(raw: String?): Map<String, DailyLogEntry> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, DailyLogEntry>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val dateIso = keys.next()
                val obj = root.optJSONObject(dateIso) ?: continue
                val eng = mutableSetOf<String>()
                obj.optJSONArray("englishDoneIds")?.let { arr ->
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { eng.add(it) }
                }
                val wo = mutableSetOf<String>()
                obj.optJSONArray("workoutDoneIds")?.let { arr ->
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { wo.add(it) }
                }
                result[dateIso] = DailyLogEntry(
                    dateIso = dateIso,
                    englishDoneIds = eng,
                    workoutDoneIds = wo,
                    sleepMinutes = obj.optInt("sleepMinutes", 0),
                    sleepStatus = obj.optString("sleepStatus", "NONE"),
                    updatedAt = obj.optLong("updatedAt", 0L)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeShortcuts(list: List<ShortcutItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("category", item.category.code)
                put("title", item.title)
                put("type", item.type.code)
                put("targetValue", item.targetValue)
                put("sortOrder", item.sortOrder)
                put("copiedInternalPath", item.copiedInternalPath)
            })
        }
        return arr.toString()
    }

    private fun decodeShortcuts(raw: String?): List<ShortcutItem> {
        if (raw.isNullOrBlank()) return IeltsRoadmapEngine.defaultShortcuts()
        return runCatching {
            val arr = JSONArray(raw)
            val parsed = mutableListOf<ShortcutItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim()
                // Built-in PDF slots (eng-egu-pdf, wo-band-pdf) intentionally keep title == ""
                // so IeltsRoadmapEngine.resolveDisplayTitle localizes them dynamically across VI/EN/ZH!
                if (id.isNotBlank()) {
                    parsed.add(
                        ShortcutItem(
                            id = id,
                            category = ShortcutCategory.fromCode(obj.optString("category")),
                            title = title,
                            type = ShortcutType.fromCode(obj.optString("type")),
                            targetValue = obj.optString("targetValue", ""),
                            sortOrder = obj.optInt("sortOrder", i),
                            copiedInternalPath = obj.optString("copiedInternalPath", "")
                        )
                    )
                }
            }
            if (parsed.isEmpty()) {
                IeltsRoadmapEngine.defaultShortcuts()
            } else {
                if (parsed.none { it.category == ShortcutCategory.WORKOUT }) {
                    parsed.addAll(
                        IeltsRoadmapEngine.defaultShortcuts().filter { it.category == ShortcutCategory.WORKOUT }
                    )
                }
                parsed
            }
        }.getOrElse { IeltsRoadmapEngine.defaultShortcuts() }
    }
}
