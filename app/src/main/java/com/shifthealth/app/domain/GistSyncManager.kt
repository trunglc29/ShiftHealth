package com.shifthealth.app.domain

import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.DailyLogEntry
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.RecoveryQuestState
import com.shifthealth.app.model.RoadmapState
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class GistSyncResult(
    val gistId: String,
    val syncedAtMillis: Long,
    val createdNewGist: Boolean,
    val mergedDaysCount: Int
)

/**
 * Event-driven, zero-background-drain 2-way sync between Healthy Android & PC Web App (/docs)
 * via a single Private (Secret) GitHub Gist file: `healthy-sync.json`.
 * Syncs Shifts, Pure IELTS 6.5 Roadmap, Daily Logs (English/Workout/Sleep), Full Garden & Streak
 * (live start time, recovery quest, history, clean rates, sleep allies), and Quotes state (favorites & language).
 * Uses standard HttpURLConnection on Dispatchers.IO; never hardcodes any GitHub token.
 */
class GistSyncManager(
    private val repository: ShiftHealthRepository
) {
    companion object {
        const val SYNC_FILE_NAME = "healthy-sync.json"
        private const val SCHEMA_VERSION = 1
        private const val API_BASE = "https://api.github.com/gists"
        private const val TIMEOUT_MS = 12_000
    }

    suspend fun syncNow(): GistSyncResult {
        val settings = repository.preferences.getUserSettings()
        val token = settings.gistSync.token.trim()
        if (token.isBlank()) {
            throw IllegalStateException("Chưa nhập GitHub Token (quyền gist)")
        }

        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        var gistId = settings.gistSync.gistId.trim()
        var remoteJson: JSONObject? = null
        var createdNew = false

        if (gistId.isNotBlank()) {
            remoteJson = fetchRemoteSyncJson(token, gistId)
        }

        // Gather authoritative local state
        val manualShifts = repository.getAllShiftSchedules()
            .associate { it.date to ShiftType.fromCode(it.shiftType) }
            .toMutableMap()
        val confirmedSleeps = repository.getAllSleepSessions().filter { it.isConfirmed }
        var streaks = repository.getAllDisciplineStreaks()

        // 1. Merge calendar overrides (remote manual overrides + local Room manual shifts via latest updatedAt)
        val localShiftsUpdated = repository.preferences.getShiftsUpdatedAt()
        val remoteShiftsObj = remoteJson?.optJSONObject("shifts")
        val remoteShiftsUpdated = remoteShiftsObj?.optLong("updatedAt", 0L) ?: 0L
        val remoteShiftsNewer = remoteShiftsUpdated > localShiftsUpdated
        var effectiveShiftsUpdatedAt = localShiftsUpdated.takeIf { it > 0L } ?: now

        remoteShiftsObj?.optJSONObject("calendarOverrides")?.let { remoteOverrides ->
            val keys = remoteOverrides.keys()
            while (keys.hasNext()) {
                val dateIso = keys.next()
                val remoteCode = remoteOverrides.optString(dateIso, "")
                val remoteShift = ShiftType.fromCode(remoteCode)
                if (!manualShifts.containsKey(dateIso) || (remoteShiftsNewer && manualShifts[dateIso] != remoteShift)) {
                    runCatching { LocalDate.parse(dateIso) }.onSuccess { parsedDate ->
                        repository.setManualShift(parsedDate, remoteShift, stampUpdated = false)
                        manualShifts[dateIso] = remoteShift
                    }
                }
            }
        }
        if (remoteShiftsNewer) {
            repository.preferences.stampShiftsUpdatedAt(remoteShiftsUpdated)
            effectiveShiftsUpdatedAt = remoteShiftsUpdated
        }

        // 2. Merge Roadmap (latest updatedAt wins)
        val localRoadmap = settings.roadmap
        val mergedRoadmap = remoteJson?.optJSONObject("roadmap")?.let { rObj ->
            val rUpdated = rObj.optLong("updatedAt", 0L)
            if (rUpdated > localRoadmap.updatedAt) {
                val rOverride = rObj.optString("dayTypeOverride", "").takeIf { it == "A" || it == "B" }
                val rMilestones = mutableSetOf<String>()
                rObj.optJSONArray("checkedMilestones")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf { it.isNotBlank() }?.let { rMilestones.add(it) }
                    }
                }
                RoadmapState(
                    currentStage = rObj.optInt("currentStage", localRoadmap.currentStage).coerceIn(1, 3),
                    dayTypeOverride = rOverride,
                    checkedMilestones = rMilestones,
                    updatedAt = rUpdated,
                    isCollapsed = localRoadmap.isCollapsed
                )
            } else {
                localRoadmap
            }
        } ?: localRoadmap
        if (mergedRoadmap != localRoadmap) {
            repository.applyMergedRoadmap(mergedRoadmap)
        }

        // 3. Merge DailyLogs (per-date latest updatedAt for checklists, Android sleep authoritative)
        val sleepByDate = confirmedSleeps.groupBy { session ->
            Instant.ofEpochMilli(session.endTimeMillis).atZone(zone).toLocalDate().toString()
        }
        val mergedLogs = settings.dailyLogs.toMutableMap()

        for (offset in 0L..13L) {
            val dIso = today.minusDays(offset).toString()
            val daySleeps = sleepByDate[dIso].orEmpty()
            val sleepMins = daySleeps.sumOf { it.durationMinutes }
            val sleepStatus = when {
                daySleeps.any { it.isGoodSleep } || sleepMins >= 420 -> "ENOUGH"
                sleepMins > 0 -> "SHORT"
                else -> "NONE"
            }
            val existing = mergedLogs[dIso]
            if (existing != null || sleepMins > 0 || dIso in settings.completedWorkoutDates) {
                // CRITICAL: Keep updatedAt = 0L when creating a sleep-only wrapper so remote checklist
                // ticks from PC Web (with rUpdated > 0L) are NEVER overwritten by Android sleep sync!
                val base = existing ?: DailyLogEntry(dateIso = dIso, updatedAt = 0L)
                mergedLogs[dIso] = base.copy(
                    sleepMinutes = maxOf(base.sleepMinutes, sleepMins),
                    sleepStatus = if (sleepMins > 0) sleepStatus else base.sleepStatus
                )
            }
        }

        remoteJson?.optJSONObject("dailyLogs")?.let { rLogs ->
            val keys = rLogs.keys()
            while (keys.hasNext()) {
                val dateIso = keys.next()
                val rObj = rLogs.optJSONObject(dateIso) ?: continue
                val rUpdated = rObj.optLong("updatedAt", 0L)
                val rEng = jsonArrayToSet(rObj.optJSONArray("englishDoneIds"))
                val rWo = jsonArrayToSet(rObj.optJSONArray("workoutDoneIds"))
                val rSleepMins = rObj.optInt("sleepMinutes", 0)
                val rSleepStatus = rObj.optString("sleepStatus", "NONE")

                val local = mergedLogs[dateIso]
                if (local == null || rUpdated > local.updatedAt) {
                    val keepSleepMins = maxOf(local?.sleepMinutes ?: 0, rSleepMins)
                    val keepSleepStatus = if ((local?.sleepMinutes ?: 0) >= rSleepMins && (local?.sleepMinutes ?: 0) > 0) {
                        local?.sleepStatus ?: rSleepStatus
                    } else {
                        rSleepStatus
                    }
                    mergedLogs[dateIso] = DailyLogEntry(
                        dateIso = dateIso,
                        englishDoneIds = rEng,
                        workoutDoneIds = rWo,
                        sleepMinutes = keepSleepMins,
                        sleepStatus = keepSleepStatus,
                        updatedAt = maxOf(rUpdated, local?.updatedAt ?: 0L)
                    )
                }
            }
        }
        repository.applyMergedDailyLogs(mergedLogs)

        // 4. Merge Quotes state (favorites, languageMode, showTranslation)
        val localQuotesUpdated = repository.preferences.getQuotesUpdatedAt()
        var effectiveQuoteLang = settings.quoteLanguage
        var effectiveShowTrans = settings.showQuoteTranslation
        var effectiveFavorites = settings.favoriteQuoteIds
        var effectiveQuotesUpdatedAt = localQuotesUpdated.takeIf { it > 0L } ?: now

        remoteJson?.optJSONObject("quotes")?.let { rQuotes ->
            val rUpdated = rQuotes.optLong("updatedAt", 0L)
            if (rUpdated > localQuotesUpdated) {
                effectiveQuoteLang = QuoteLanguageMode.fromCode(rQuotes.optString("languageMode", settings.quoteLanguage.code))
                effectiveShowTrans = rQuotes.optBoolean("showTranslation", settings.showQuoteTranslation)
                effectiveFavorites = jsonArrayToSet(rQuotes.optJSONArray("favoriteIds"))
                effectiveQuotesUpdatedAt = rUpdated
                repository.applyMergedQuotes(
                    mode = effectiveQuoteLang,
                    showTranslation = effectiveShowTrans,
                    favoriteIds = effectiveFavorites,
                    updatedAt = rUpdated
                )
            }
        }

        // 5. Merge Garden & Streak state (live startMillis, recovery quest, history, cultivation track)
        val localGardenUpdated = repository.preferences.getGardenUpdatedAt()
        var effectiveStartMillis = if (settings.currentStreakStartTimeMillis > 0L) {
            settings.currentStreakStartTimeMillis
        } else {
            now
        }
        var effectiveRecoveryQuest = settings.recoveryQuest
        var effectiveCultivationTrack = settings.cultivationTrackMode
        var effectiveGardenUpdatedAt = localGardenUpdated.takeIf { it > 0L } ?: now

        // Merge any new historical streaks recorded on Web PC (deduplicated by start+end)
        remoteJson?.optJSONObject("garden")?.optJSONArray("streaksHistory")?.let { rHist ->
            val incoming = mutableListOf<DisciplineStreakEntity>()
            for (i in 0 until rHist.length()) {
                val item = rHist.optJSONObject(i) ?: continue
                val s = item.optLong("s", 0L)
                val e = item.optLong("e", 0L)
                val n = item.optString("n", "")
                if (s > 0L && e > s) {
                    incoming.add(
                        DisciplineStreakEntity(
                            id = 0L,
                            startTimeMillis = s,
                            endTimeMillis = e,
                            durationMillis = e - s,
                            note = n
                        )
                    )
                }
            }
            if (incoming.isNotEmpty()) {
                val (added, _) = repository.addDisciplineStreaksIfNotDuplicate(incoming)
                if (added > 0) {
                    streaks = repository.getAllDisciplineStreaks()
                }
            }
        }

        val remoteGardenObj = remoteJson?.optJSONObject("garden")
        val remoteStreakObj = remoteJson?.optJSONObject("streak")
        val remoteGardenUpdated = maxOf(
            remoteGardenObj?.optLong("updatedAt", 0L) ?: 0L,
            remoteStreakObj?.optLong("updatedAt", 0L) ?: 0L
        )
        if (remoteGardenUpdated > localGardenUpdated) {
            val rStartMillis = remoteStreakObj?.optLong("currentStartMillis", 0L) ?: 0L
            if (rStartMillis > 0L && rStartMillis != effectiveStartMillis) {
                effectiveStartMillis = rStartMillis
                repository.updateCurrentStreakStartTime(rStartMillis)
            }
            remoteGardenObj?.optJSONObject("recoveryQuest")?.let { rq ->
                effectiveRecoveryQuest = RecoveryQuestState(
                    isActive = rq.optBoolean("isActive", false),
                    step1BodyDone = rq.optBoolean("step1BodyDone", false),
                    step2EnvDone = rq.optBoolean("step2EnvDone", false),
                    step3EnergyDone = rq.optBoolean("step3EnergyDone", false),
                    triggeredAtMillis = rq.optLong("triggeredAtMillis", 0L)
                )
                repository.applyMergedRecoveryQuest(effectiveRecoveryQuest, remoteGardenUpdated)
            }
            remoteGardenObj?.optString("cultivationTrackMode", "")?.takeIf { it.isNotBlank() }?.let { code ->
                effectiveCultivationTrack = CultivationTrackMode.fromCode(code)
                repository.updateCultivationTrackMode(effectiveCultivationTrack)
            }
            // CRITICAL: Always persist the remote garden timestamp so Android's next sync
            // never treats localGardenUpdated == 0 as "now" and clobbers Web's imported start time!
            repository.preferences.stampGardenUpdatedAt(remoteGardenUpdated)
            effectiveGardenUpdatedAt = remoteGardenUpdated
        }

        // 5B. Merge Theme state (5-Skin style + per-skin Light/Dark/System + autoDarkOnK3OrSleep)
        val localThemeUpdated = repository.preferences.getThemeUpdatedAt()
        var effectiveThemeStyle = settings.themeStyle
        var effectiveNatureMode = settings.natureThemeMode
        var effectiveWarriorMode = settings.warriorThemeMode
        var effectiveRtocMode = settings.rtocThemeMode
        var effectiveCultivationMode = settings.cultivationThemeMode
        var effectiveFireMode = settings.fireThemeMode
        var effectiveAutoDarkK3 = settings.autoDarkOnK3OrSleep
        var effectiveThemeUpdatedAt = localThemeUpdated.takeIf { it > 0L } ?: now

        remoteJson?.optJSONObject("theme")?.let { rTheme ->
            val rUpdated = rTheme.optLong("updatedAt", 0L)
            if (rUpdated > localThemeUpdated) {
                effectiveThemeStyle = ThemeStyle.fromCode(rTheme.optString("themeStyle", settings.themeStyle.code))
                effectiveNatureMode = ThemeMode.fromCode(rTheme.optString("natureThemeMode", settings.natureThemeMode.code))
                effectiveWarriorMode = ThemeMode.fromCode(rTheme.optString("warriorThemeMode", settings.warriorThemeMode.code))
                effectiveRtocMode = ThemeMode.fromCode(rTheme.optString("rtocThemeMode", settings.rtocThemeMode.code), ThemeMode.LIGHT)
                effectiveCultivationMode = ThemeMode.fromCode(rTheme.optString("cultivationThemeMode", settings.cultivationThemeMode.code))
                effectiveFireMode = ThemeMode.fromCode(rTheme.optString("fireThemeMode", settings.fireThemeMode.code))
                effectiveAutoDarkK3 = rTheme.optBoolean("autoDarkOnK3OrSleep", settings.autoDarkOnK3OrSleep)
                effectiveThemeUpdatedAt = rUpdated
                repository.applyMergedTheme(
                    themeStyle = effectiveThemeStyle,
                    natureMode = effectiveNatureMode,
                    warriorMode = effectiveWarriorMode,
                    rtocMode = effectiveRtocMode,
                    cultivationMode = effectiveCultivationMode,
                    fireMode = effectiveFireMode,
                    autoDarkOnK3OrSleep = effectiveAutoDarkK3,
                    updatedAt = rUpdated
                )
            }
        }

        // 6. Compute authoritative Garden / Streak / Sleep stats for Web PC
        val todayShift = ShiftRotationCalculator.resolveShift(today, manualShifts, settings)
        val tomorrowShift = ShiftRotationCalculator.resolveShift(today.plusDays(1), manualShifts, settings)
        val yesterdayShift = ShiftRotationCalculator.resolveShift(today.minusDays(1), manualShifts, settings)

        val currentDays = ((now - effectiveStartMillis).coerceAtLeast(0L) / 86_400_000L).toInt()
        val bestHistDays = ((streaks.maxOfOrNull { it.durationMillis } ?: 0L) / 86_400_000L).toInt()
        val longestDays = maxOf(currentDays, bestHistDays)

        val resetDates = streaks.map {
            Instant.ofEpochMilli(it.endTimeMillis).atZone(zone).toLocalDate()
        }.toSet()
        val resetsIn30 = (0L until 30L).count { offset -> today.minusDays(offset) in resetDates }
        val cleanDays30 = (30 - resetsIn30).coerceIn(0, 30)
        val cleanRate30Pct = ((cleanDays30 * 100.0) / 30.0).roundToInt().coerceIn(0, 100)

        val journeyStart = runCatching { LocalDate.parse(settings.journeyStartDate) }.getOrElse {
            LocalDate.of(2023, 4, 18)
        }
        val effJourneyStart = if (journeyStart.isAfter(today)) today else journeyStart
        val totalAllDays = (ChronoUnit.DAYS.between(effJourneyStart, today) + 1L).coerceAtLeast(1L)
        val resetsAll = resetDates.count { !it.isBefore(effJourneyStart) && !it.isAfter(today) }.toLong()
        val cleanAllPct = (((totalAllDays - resetsAll).coerceAtLeast(0L) * 100.0) / totalAllDays.toDouble())
            .roundToInt().coerceIn(0, 100)

        val sleepStats = SleepAnalyzer.computeSleepStreakStats(confirmedSleeps)
        val hasGoodK3Sleep = confirmedSleeps.any { it.isGoodSleep && it.shiftContext.equals(ShiftType.K3.code, ignoreCase = true) }

        val payload = JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("updatedAt", now)

            put("shifts", JSONObject().apply {
                put("todayDate", today.toString())
                put("todayShift", todayShift.code)
                put("tomorrowShift", tomorrowShift.code)
                put("yesterdayShift", yesterdayShift.code)
                put("updatedAt", effectiveShiftsUpdatedAt)
                put("calendarOverrides", JSONObject().apply {
                    manualShifts.entries
                        .filter { it.key >= today.minusDays(7).toString() }
                        .sortedBy { it.key }
                        .forEach { (dateIso, st) -> put(dateIso, st.code) }
                })
            })

            put("roadmap", JSONObject().apply {
                put("currentStage", mergedRoadmap.currentStage)
                if (mergedRoadmap.dayTypeOverride != null) {
                    put("dayTypeOverride", mergedRoadmap.dayTypeOverride)
                } else {
                    put("dayTypeOverride", JSONObject.NULL)
                }
                put("checkedMilestones", JSONArray().apply {
                    mergedRoadmap.checkedMilestones.sorted().forEach { put(it) }
                })
                put("updatedAt", mergedRoadmap.updatedAt.takeIf { it > 0L } ?: now)
            })

            put("dailyLogs", JSONObject().apply {
                mergedLogs.entries
                    .sortedByDescending { it.key }
                    .take(45)
                    .forEach { (dateIso, entry) ->
                        put(dateIso, JSONObject().apply {
                            put("englishDoneIds", JSONArray().apply { entry.englishDoneIds.sorted().forEach { put(it) } })
                            put("workoutDoneIds", JSONArray().apply { entry.workoutDoneIds.sorted().forEach { put(it) } })
                            put("sleepMinutes", entry.sleepMinutes)
                            put("sleepStatus", entry.sleepStatus)
                            put("updatedAt", entry.updatedAt.takeIf { it > 0L } ?: now)
                        })
                    }
            })

            put("streak", JSONObject().apply {
                put("startDate", settings.journeyStartDate)
                put("currentStartMillis", effectiveStartMillis)
                put("currentDays", currentDays)
                put("longestDays", longestDays)
                put("cleanRate30Percent", cleanRate30Pct)
                put("cleanDays30", cleanDays30)
                put("totalDays30", 30)
                put("cleanRateAllPercent", cleanAllPct)
                put("updatedAt", effectiveGardenUpdatedAt)
            })

            put("garden", JSONObject().apply {
                put("themeStyle", effectiveThemeStyle.code)
                put("cultivationTrackMode", effectiveCultivationTrack.code)
                put("goodSleepStreak", sleepStats.currentStreak)
                put("totalGoodSleeps", sleepStats.totalGoodSleeps)
                put("hasGoodK3Sleep", hasGoodK3Sleep)
                put("recoveryQuest", JSONObject().apply {
                    put("isActive", effectiveRecoveryQuest.isActive)
                    put("step1BodyDone", effectiveRecoveryQuest.step1BodyDone)
                    put("step2EnvDone", effectiveRecoveryQuest.step2EnvDone)
                    put("step3EnergyDone", effectiveRecoveryQuest.step3EnergyDone)
                    put("triggeredAtMillis", effectiveRecoveryQuest.triggeredAtMillis)
                })
                put("streaksHistory", JSONArray().apply {
                    streaks.sortedByDescending { it.endTimeMillis }.forEach { st ->
                        put(JSONObject().apply {
                            put("s", st.startTimeMillis)
                            put("e", st.endTimeMillis)
                            if (st.note.isNotBlank()) put("n", st.note)
                        })
                    }
                })
                put("updatedAt", effectiveGardenUpdatedAt)
            })

            put("quotes", JSONObject().apply {
                put("languageMode", effectiveQuoteLang.code)
                put("showTranslation", effectiveShowTrans)
                put("favoriteIds", JSONArray().apply {
                    effectiveFavorites.sorted().forEach { put(it) }
                })
                put("updatedAt", effectiveQuotesUpdatedAt)
            })

            put("theme", JSONObject().apply {
                put("themeStyle", effectiveThemeStyle.code)
                put("natureThemeMode", effectiveNatureMode.code)
                put("warriorThemeMode", effectiveWarriorMode.code)
                put("rtocThemeMode", effectiveRtocMode.code)
                put("cultivationThemeMode", effectiveCultivationMode.code)
                put("fireThemeMode", effectiveFireMode.code)
                put("autoDarkOnK3OrSleep", effectiveAutoDarkK3)
                put("updatedAt", effectiveThemeUpdatedAt)
            })
        }

        val jsonContent = payload.toString()
        if (gistId.isBlank()) {
            gistId = createPrivateGist(token, jsonContent)
            createdNew = true
        } else {
            patchGist(token, gistId, jsonContent)
        }

        repository.updateGistSyncAfterSuccess(gistId = gistId, syncedAtMillis = now)
        return GistSyncResult(
            gistId = gistId,
            syncedAtMillis = now,
            createdNewGist = createdNew,
            mergedDaysCount = mergedLogs.size
        )
    }

    private fun fetchRemoteSyncJson(token: String, gistId: String): JSONObject? {
        val conn = (URL("$API_BASE/$gistId").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            val code = conn.responseCode
            if (code == 404) {
                throw IllegalStateException("Không tìm thấy Gist ID ($gistId). Hãy kiểm tra lại hoặc xóa trống để tự tạo mới.")
            }
            if (code !in 200..299) {
                throw IllegalStateException("GitHub API lỗi HTTP $code khi tải Gist")
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val gistObj = JSONObject(body)
            val fileObj = gistObj.optJSONObject("files")?.optJSONObject(SYNC_FILE_NAME) ?: return null
            val content = fileObj.optString("content", "")
            return if (content.isNotBlank()) JSONObject(content) else null
        } finally {
            conn.disconnect()
        }
    }

    private fun createPrivateGist(token: String, content: String): String {
        val reqBody = JSONObject().apply {
            put("description", "Healthy — Private Sync State (Android & PC)")
            put("public", false)
            put("files", JSONObject().apply {
                put(SYNC_FILE_NAME, JSONObject().apply {
                    put("content", content)
                })
            })
        }.toString()

        val conn = (URL(API_BASE).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(reqBody) }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Không thể tạo Secret Gist (HTTP $code). Kiểm tra quyền 'gist' của Token.")
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val resp = JSONObject(body)
            return resp.getString("id")
        } finally {
            conn.disconnect()
        }
    }

    private fun patchGist(token: String, gistId: String, content: String) {
        val reqBody = JSONObject().apply {
            put("files", JSONObject().apply {
                put(SYNC_FILE_NAME, JSONObject().apply {
                    put("content", content)
                })
            })
        }.toString()

        val conn = (URL("$API_BASE/$gistId").openConnection() as HttpURLConnection).apply {
            requestMethod = "PATCH"
            doOutput = true
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(reqBody) }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Không thể cập nhật Gist (HTTP $code)")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun jsonArrayToSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        val out = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            arr.optString(i).takeIf { it.isNotBlank() }?.let { out.add(it) }
        }
        return out
    }
}
