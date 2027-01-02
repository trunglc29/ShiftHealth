package com.shifthealth.app.domain

import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.data.local.ShiftScheduleEntity
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.BackupRestoreSummary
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
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class BackupManager(
    private val repository: ShiftHealthRepository
) {
    companion object {
        private const val SCHEMA_VERSION = 2
    }

    suspend fun exportToJsonString(): String {
        val settings = repository.preferences.getUserSettings()
        val sleeps = repository.getAllSleepSessions()
        val shifts = repository.getAllShiftSchedules()
        val streaks = repository.getAllDisciplineStreaks()

        val root = JSONObject().apply {
            put("app", "ShiftHealth")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAtMillis", System.currentTimeMillis())

            put("settings", JSONObject().apply {
                put("sleepThresholdMinutes", settings.sleepThresholdMinutes)
                put("workoutWeeklyGoal", settings.workoutWeeklyGoal)
                put("completedWorkoutDates", JSONArray().apply {
                    settings.completedWorkoutDates.sorted().forEach { put(it) }
                })
                put("autoRotateEnabled", settings.autoRotateEnabled)
                put("rotationAnchorDate", settings.rotationAnchorDate)
                put("rotationAnchorShift", settings.rotationAnchorShift.code)
                put("rotationDaysPerShift", settings.rotationDaysPerShift)
                put("k1Bedtime", bedtimeToJson(settings.k1Bedtime))
                put("k2Bedtime", bedtimeToJson(settings.k2Bedtime))
                put("k3Bedtime", bedtimeToJson(settings.k3Bedtime))
                put("offBedtime", bedtimeToJson(settings.offBedtime))
                put("bufferK3Bedtime", bedtimeToJson(settings.bufferK3Bedtime))
                put("tightK2ToK1Bedtime", bedtimeToJson(settings.tightK2ToK1Bedtime))
                put("goodSleepNotificationEnabled", settings.goodSleepNotificationEnabled)
                put("currentStreakStartTimeMillis", settings.currentStreakStartTimeMillis)
                put("journeyStartDate", settings.journeyStartDate)
                put("themeStyle", settings.themeStyle.code)
                put("natureThemeMode", settings.natureThemeMode.code)
                put("warriorThemeMode", settings.warriorThemeMode.code)
                put("rtocThemeMode", settings.rtocThemeMode.code)
                put("cultivationThemeMode", settings.cultivationThemeMode.code)
                put("fireThemeMode", settings.fireThemeMode.code)
                put("autoDarkOnK3OrSleep", settings.autoDarkOnK3OrSleep)
                put("cultivationTrackMode", settings.cultivationTrackMode.code)
                put("themeMode", settings.natureThemeMode.code)
                put("quoteLanguage", settings.quoteLanguage.code)
                put("showQuoteTranslation", settings.showQuoteTranslation)
                put("favoriteQuoteIds", JSONArray().apply {
                    settings.favoriteQuoteIds.sorted().forEach { put(it) }
                })
                put("recoveryQuest", JSONObject().apply {
                    put("isActive", settings.recoveryQuest.isActive)
                    put("step1BodyDone", settings.recoveryQuest.step1BodyDone)
                    put("step2EnvDone", settings.recoveryQuest.step2EnvDone)
                    put("step3EnergyDone", settings.recoveryQuest.step3EnergyDone)
                    put("triggeredAtMillis", settings.recoveryQuest.triggeredAtMillis)
                })
                put("widgetSettings", JSONObject().apply {
                    put("style", settings.widgetSettings.style.code)
                    put("opacityPercent", settings.widgetSettings.opacityPercent)
                    put("showGardenDays", settings.widgetSettings.showGardenDays)
                })
                put("gardenAnimationsEnabled", settings.gardenAnimationsEnabled)
                put("roadmap", JSONObject().apply {
                    put("currentStage", settings.roadmap.currentStage)
                    if (settings.roadmap.dayTypeOverride != null) {
                        put("dayTypeOverride", settings.roadmap.dayTypeOverride)
                    }
                    put("checkedMilestones", JSONArray().apply {
                        settings.roadmap.checkedMilestones.sorted().forEach { put(it) }
                    })
                    put("updatedAt", settings.roadmap.updatedAt)
                })
                put("dailyLogs", JSONObject().apply {
                    settings.dailyLogs.forEach { (dateIso, entry) ->
                        put(dateIso, JSONObject().apply {
                            put("englishDoneIds", JSONArray().apply { entry.englishDoneIds.sorted().forEach { put(it) } })
                            put("workoutDoneIds", JSONArray().apply { entry.workoutDoneIds.sorted().forEach { put(it) } })
                            put("sleepMinutes", entry.sleepMinutes)
                            put("sleepStatus", entry.sleepStatus)
                            put("updatedAt", entry.updatedAt)
                        })
                    }
                })
                put("shortcuts", JSONArray().apply {
                    settings.shortcuts.forEach { item ->
                        put(JSONObject().apply {
                            put("id", item.id)
                            put("category", item.category.code)
                            put("title", item.title)
                            put("type", item.type.code)
                            put("targetValue", item.targetValue)
                            put("sortOrder", item.sortOrder)
                            if (item.copiedInternalPath.isNotBlank()) {
                                put("copiedInternalPath", item.copiedInternalPath)
                            }
                        })
                    }
                })
                // Never export GitHub token in plain JSON backup for security; only optional gistId
                if (settings.gistSync.gistId.isNotBlank()) {
                    put("gistId", settings.gistSync.gistId)
                }
            })

            put("sleepSessions", JSONArray().apply {
                sleeps.forEach { item ->
                    put(JSONObject().apply {
                        put("startTimeMillis", item.startTimeMillis)
                        put("endTimeMillis", item.endTimeMillis)
                        put("durationMinutes", item.durationMinutes)
                        put("isManual", item.isManual)
                        put("shiftContext", item.shiftContext)
                        put("note", item.note)
                        put("isGoodSleep", item.isGoodSleep)
                        put("isConfirmed", item.isConfirmed)
                    })
                }
            })

            put("shiftSchedules", JSONArray().apply {
                shifts.forEach { item ->
                    put(JSONObject().apply {
                        put("date", item.date)
                        put("shiftType", item.shiftType)
                    })
                }
            })

            put("disciplineStreaks", JSONArray().apply {
                streaks.forEach { item ->
                    put(JSONObject().apply {
                        put("startTimeMillis", item.startTimeMillis)
                        put("endTimeMillis", item.endTimeMillis)
                        put("durationMillis", item.durationMillis)
                        put("note", item.note)
                    })
                }
            })
        }

        return root.toString(2)
    }

    /**
     * Backward-compatible JSON restore: safely ignores legacy `dailySteps` / `stepGoal` fields
     * from older backups while restoring all sleep, shift, workout, theme, quote & discipline data.
     */
    suspend fun importFromJsonString(jsonText: String): BackupRestoreSummary {
        val root = JSONObject(jsonText)
        val appTag = root.optString("app")
        if (appTag != "ShiftHealth" && appTag != "Healthy") {
            throw IllegalArgumentException("Not a valid Healthy / ShiftHealth backup file")
        }

        val currentDefaults = UserSettings()
        val settingsObj = root.optJSONObject("settings")
        val restoredSettings = if (settingsObj != null) {
            val restoredThemeStyle = if (settingsObj.has("themeStyle")) {
                ThemeStyle.fromCode(settingsObj.optString("themeStyle", ThemeStyle.NATURE.code))
            } else {
                ThemeStyle.NATURE
            }
            val restoredNatureThemeMode = when {
                settingsObj.has("natureThemeMode") -> ThemeMode.fromCode(
                    settingsObj.optString("natureThemeMode", ThemeMode.LIGHT.code),
                    ThemeMode.LIGHT
                )
                settingsObj.has("themeMode") -> ThemeMode.fromCode(
                    settingsObj.optString("themeMode", ThemeMode.LIGHT.code),
                    ThemeMode.LIGHT
                )
                else -> ThemeMode.LIGHT
            }
            val restoredWarriorThemeMode = if (settingsObj.has("warriorThemeMode")) {
                ThemeMode.fromCode(
                    settingsObj.optString("warriorThemeMode", ThemeMode.DARK.code),
                    ThemeMode.DARK
                )
            } else {
                ThemeMode.DARK
            }
            val restoredRtocThemeMode = if (settingsObj.has("rtocThemeMode")) {
                ThemeMode.fromCode(
                    settingsObj.optString("rtocThemeMode", ThemeMode.LIGHT.code),
                    ThemeMode.LIGHT
                )
            } else {
                ThemeMode.LIGHT
            }
            val restoredCultivationThemeMode = if (settingsObj.has("cultivationThemeMode")) {
                ThemeMode.fromCode(
                    settingsObj.optString("cultivationThemeMode", ThemeMode.DARK.code),
                    ThemeMode.DARK
                )
            } else {
                ThemeMode.DARK
            }
            val restoredFireThemeMode = if (settingsObj.has("fireThemeMode")) {
                ThemeMode.fromCode(
                    settingsObj.optString("fireThemeMode", ThemeMode.DARK.code),
                    ThemeMode.DARK
                )
            } else {
                ThemeMode.DARK
            }
            val restoredAutoDarkOnK3OrSleep = settingsObj.optBoolean("autoDarkOnK3OrSleep", false)
            val restoredCultivationTrackMode = CultivationTrackMode.fromCode(
                settingsObj.optString("cultivationTrackMode", CultivationTrackMode.MARTIAL_HEART.code)
            )

            UserSettings(
                sleepThresholdMinutes = settingsObj.optInt(
                    "sleepThresholdMinutes",
                    currentDefaults.sleepThresholdMinutes
                ),
                workoutWeeklyGoal = settingsObj.optInt(
                    "workoutWeeklyGoal",
                    currentDefaults.workoutWeeklyGoal
                ).coerceIn(1, 7),
                completedWorkoutDates = jsonToStringSet(settingsObj.optJSONArray("completedWorkoutDates")),
                autoRotateEnabled = settingsObj.optBoolean("autoRotateEnabled", false),
                rotationAnchorDate = settingsObj.optString("rotationAnchorDate", LocalDate.now().toString()),
                rotationAnchorShift = ShiftType.fromCode(settingsObj.optString("rotationAnchorShift", "K1")),
                rotationDaysPerShift = settingsObj.optInt("rotationDaysPerShift", 3),
                k1Bedtime = jsonToBedtime(settingsObj.optJSONObject("k1Bedtime"), currentDefaults.k1Bedtime),
                k2Bedtime = jsonToBedtime(settingsObj.optJSONObject("k2Bedtime"), currentDefaults.k2Bedtime),
                k3Bedtime = jsonToBedtime(settingsObj.optJSONObject("k3Bedtime"), currentDefaults.k3Bedtime),
                offBedtime = jsonToBedtime(settingsObj.optJSONObject("offBedtime"), currentDefaults.offBedtime),
                bufferK3Bedtime = jsonToBedtime(
                    settingsObj.optJSONObject("bufferK3Bedtime"),
                    currentDefaults.bufferK3Bedtime
                ),
                tightK2ToK1Bedtime = jsonToBedtime(
                    settingsObj.optJSONObject("tightK2ToK1Bedtime"),
                    currentDefaults.tightK2ToK1Bedtime
                ),
                goodSleepNotificationEnabled = settingsObj.optBoolean("goodSleepNotificationEnabled", true),
                currentStreakStartTimeMillis = settingsObj.optLong("currentStreakStartTimeMillis", -1L),
                journeyStartDate = settingsObj.optString("journeyStartDate", "2023-04-18"),
                themeStyle = restoredThemeStyle,
                natureThemeMode = restoredNatureThemeMode,
                warriorThemeMode = restoredWarriorThemeMode,
                rtocThemeMode = restoredRtocThemeMode,
                cultivationThemeMode = restoredCultivationThemeMode,
                fireThemeMode = restoredFireThemeMode,
                autoDarkOnK3OrSleep = restoredAutoDarkOnK3OrSleep,
                cultivationTrackMode = restoredCultivationTrackMode,
                quoteLanguage = QuoteLanguageMode.fromCode(
                    settingsObj.optString("quoteLanguage", QuoteLanguageMode.FOLLOW_APP.code)
                ),
                showQuoteTranslation = settingsObj.optBoolean("showQuoteTranslation", true),
                favoriteQuoteIds = jsonToStringSet(settingsObj.optJSONArray("favoriteQuoteIds")),
                recoveryQuest = jsonToRecoveryQuest(settingsObj.optJSONObject("recoveryQuest")),
                widgetSettings = jsonToWidgetSettings(settingsObj.optJSONObject("widgetSettings")),
                gardenAnimationsEnabled = settingsObj.optBoolean("gardenAnimationsEnabled", true),
                roadmap = jsonToRoadmap(settingsObj.optJSONObject("roadmap")),
                dailyLogs = jsonToDailyLogs(settingsObj.optJSONObject("dailyLogs")),
                shortcuts = jsonToShortcuts(settingsObj.optJSONArray("shortcuts")),
                gistSync = GistSyncConfig(
                    token = "",
                    gistId = settingsObj.optString("gistId", "")
                )
            )
        } else {
            currentDefaults
        }

        val sleepsList = mutableListOf<SleepSessionEntity>()
        val sleepsArray = root.optJSONArray("sleepSessions")
        if (sleepsArray != null) {
            for (i in 0 until sleepsArray.length()) {
                val obj = sleepsArray.getJSONObject(i)
                val start = obj.getLong("startTimeMillis")
                val end = obj.getLong("endTimeMillis")
                if (end > start) {
                    sleepsList.add(
                        SleepSessionEntity(
                            id = 0L,
                            startTimeMillis = start,
                            endTimeMillis = end,
                            durationMinutes = obj.optInt(
                                "durationMinutes",
                                ((end - start) / 60_000L).toInt().coerceAtLeast(1)
                            ),
                            isManual = obj.optBoolean("isManual", false),
                            shiftContext = obj.optString("shiftContext", "K1"),
                            note = obj.optString("note", ""),
                            isGoodSleep = obj.optBoolean("isGoodSleep", false),
                            isConfirmed = obj.optBoolean("isConfirmed", true)
                        )
                    )
                }
            }
        }

        val shiftsList = mutableListOf<ShiftScheduleEntity>()
        val shiftsArray = root.optJSONArray("shiftSchedules")
        if (shiftsArray != null) {
            for (i in 0 until shiftsArray.length()) {
                val obj = shiftsArray.getJSONObject(i)
                shiftsList.add(
                    ShiftScheduleEntity(
                        date = obj.getString("date"),
                        shiftType = ShiftType.fromCode(obj.optString("shiftType", "K1")).code
                    )
                )
            }
        }

        val streaksList = mutableListOf<DisciplineStreakEntity>()
        val streaksArray = root.optJSONArray("disciplineStreaks")
        if (streaksArray != null) {
            for (i in 0 until streaksArray.length()) {
                val obj = streaksArray.getJSONObject(i)
                val start = obj.getLong("startTimeMillis")
                val end = obj.getLong("endTimeMillis")
                if (end >= start) {
                    streaksList.add(
                        DisciplineStreakEntity(
                            id = 0L,
                            startTimeMillis = start,
                            endTimeMillis = end,
                            durationMillis = obj.optLong("durationMillis", end - start).coerceAtLeast(0L),
                            note = obj.optString("note", "")
                        )
                    )
                }
            }
        }

        repository.replaceAllDataFromBackup(
            settings = restoredSettings,
            sleeps = sleepsList,
            shifts = shiftsList,
            streaks = streaksList
        )

        return BackupRestoreSummary(
            workoutDaysCount = restoredSettings.completedWorkoutDates.size,
            sleepSessionsCount = sleepsList.size,
            disciplineStreaksCount = streaksList.size
        )
    }

    private fun bedtimeToJson(config: BedtimeConfig): JSONObject {
        return JSONObject().apply {
            put("enabled", config.enabled)
            put("hour", config.hour)
            put("minute", config.minute)
        }
    }

    private fun jsonToBedtime(obj: JSONObject?, fallback: BedtimeConfig): BedtimeConfig {
        if (obj == null) return fallback
        return BedtimeConfig(
            enabled = obj.optBoolean("enabled", fallback.enabled),
            hour = obj.optInt("hour", fallback.hour),
            minute = obj.optInt("minute", fallback.minute)
        )
    }

    private fun jsonToStringSet(array: JSONArray?): Set<String> {
        if (array == null) return emptySet()
        val result = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val value = array.optString(i, "").trim()
            if (value.isNotEmpty()) result.add(value)
        }
        return result
    }

    private fun jsonToRecoveryQuest(obj: JSONObject?): RecoveryQuestState {
        if (obj == null) return RecoveryQuestState()
        return RecoveryQuestState(
            isActive = obj.optBoolean("isActive", false),
            step1BodyDone = obj.optBoolean("step1BodyDone", false),
            step2EnvDone = obj.optBoolean("step2EnvDone", false),
            step3EnergyDone = obj.optBoolean("step3EnergyDone", false),
            triggeredAtMillis = obj.optLong("triggeredAtMillis", 0L)
        )
    }

    private fun jsonToWidgetSettings(obj: JSONObject?): WidgetSettings {
        if (obj == null) return WidgetSettings()
        return WidgetSettings(
            style = WidgetBackgroundStyle.fromCode(
                obj.optString("style", WidgetBackgroundStyle.AUTO_THEME.code),
                WidgetBackgroundStyle.AUTO_THEME
            ),
            opacityPercent = obj.optInt("opacityPercent", 65).coerceIn(0, 80),
            showGardenDays = obj.optBoolean("showGardenDays", false)
        )
    }

    private fun jsonToRoadmap(obj: JSONObject?): RoadmapState {
        if (obj == null) return RoadmapState()
        val rawOverride = obj.optString("dayTypeOverride", "")
        return RoadmapState(
            currentStage = obj.optInt("currentStage", 1).coerceIn(1, 3),
            dayTypeOverride = rawOverride.takeIf { it == "A" || it == "B" },
            checkedMilestones = jsonToStringSet(obj.optJSONArray("checkedMilestones")),
            updatedAt = obj.optLong("updatedAt", 0L)
        )
    }

    private fun jsonToDailyLogs(obj: JSONObject?): Map<String, DailyLogEntry> {
        if (obj == null) return emptyMap()
        val result = mutableMapOf<String, DailyLogEntry>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val dateIso = keys.next()
            val entryObj = obj.optJSONObject(dateIso) ?: continue
            result[dateIso] = DailyLogEntry(
                dateIso = dateIso,
                englishDoneIds = jsonToStringSet(entryObj.optJSONArray("englishDoneIds")),
                workoutDoneIds = jsonToStringSet(entryObj.optJSONArray("workoutDoneIds")),
                sleepMinutes = entryObj.optInt("sleepMinutes", 0),
                sleepStatus = entryObj.optString("sleepStatus", "NONE"),
                updatedAt = entryObj.optLong("updatedAt", 0L)
            )
        }
        return result
    }

    private fun jsonToShortcuts(array: JSONArray?): List<ShortcutItem> {
        if (array == null || array.length() == 0) return IeltsRoadmapEngine.defaultShortcuts()
        val list = mutableListOf<ShortcutItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val title = obj.optString("title").trim()
            if (id.isNotBlank()) {
                list.add(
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
        return if (list.isEmpty()) IeltsRoadmapEngine.defaultShortcuts() else list
    }
}
