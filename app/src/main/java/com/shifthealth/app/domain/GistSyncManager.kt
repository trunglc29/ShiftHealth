package com.shifthealth.app.domain

import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.DailyLogEntry
import com.shifthealth.app.model.RoadmapState
import com.shifthealth.app.model.ShiftType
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

data class GistSyncResult(
    val gistId: String,
    val syncedAtMillis: Long,
    val createdNewGist: Boolean,
    val mergedDaysCount: Int
)

/**
 * Event-driven, zero-background-drain 2-way sync between Healthy Android & PC Web App (/docs)
 * via a single Private (Secret) GitHub Gist file: `healthy-sync.json` (< 50 KB).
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
        val streaks = repository.getAllDisciplineStreaks()

        // 1. Merge calendar overrides (remote future/manual overrides + local Room manual shifts)
        remoteJson?.optJSONObject("shifts")?.optJSONObject("calendarOverrides")?.let { remoteOverrides ->
            val keys = remoteOverrides.keys()
            while (keys.hasNext()) {
                val dateIso = keys.next()
                val remoteCode = remoteOverrides.optString(dateIso, "")
                val remoteShift = ShiftType.fromCode(remoteCode)
                if (!manualShifts.containsKey(dateIso)) {
                    runCatching { LocalDate.parse(dateIso) }.onSuccess { parsedDate ->
                        repository.setManualShift(parsedDate, remoteShift)
                        manualShifts[dateIso] = remoteShift
                    }
                }
            }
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
                    updatedAt = rUpdated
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

        // Ensure recent sleep & workout dates are reflected into dailyLogs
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
                val base = existing ?: DailyLogEntry(dateIso = dIso, updatedAt = now)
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

        // 4. Build final unified healthy-sync.json payload
        val todayShift = ShiftRotationCalculator.resolveShift(today, manualShifts, settings)
        val tomorrowShift = ShiftRotationCalculator.resolveShift(today.plusDays(1), manualShifts, settings)
        val yesterdayShift = ShiftRotationCalculator.resolveShift(today.minusDays(1), manualShifts, settings)

        val currentStartMillis = if (settings.currentStreakStartTimeMillis > 0L) {
            settings.currentStreakStartTimeMillis
        } else {
            now
        }
        val currentDays = ((now - currentStartMillis).coerceAtLeast(0L) / 86_400_000L).toInt()
        val bestHistDays = ((streaks.maxOfOrNull { it.durationMillis } ?: 0L) / 86_400_000L).toInt()
        val longestDays = maxOf(currentDays, bestHistDays)

        val payload = JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("updatedAt", now)

            put("shifts", JSONObject().apply {
                put("todayDate", today.toString())
                put("todayShift", todayShift.code)
                put("tomorrowShift", tomorrowShift.code)
                put("yesterdayShift", yesterdayShift.code)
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
                put("currentDays", currentDays)
                put("longestDays", longestDays)
                put("updatedAt", now)
            })
        }

        val jsonContent = payload.toString(2)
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
