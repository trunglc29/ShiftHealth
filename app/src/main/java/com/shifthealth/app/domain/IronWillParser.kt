package com.shifthealth.app.domain

import android.content.Context
import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.IronWillImportResult
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class ParsedIronWillData(
    val completedStreaks: List<DisciplineStreakEntity>,
    val activeStreakStartMillis: Long?,
    val invalidLines: Int
)

object IronWillParser {

    private val dateTimeFormatters = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy-M-d H:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-M-d H:mm"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),
        DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy/M/d H:mm"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    )

    private val dateOnlyFormatters = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("yyyy-M-d"),
        DateTimeFormatter.ofPattern("yyyy/M/d"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy")
    )

    private val activeEndKeywords = setOf(
        "", "now", "present", "current", "ongoing", "active",
        "hiện tại", "hien tai", "đang chạy", "dang chay", "现在", "当前", "进行中", "..."
    )

    fun parseText(
        rawText: String,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): ParsedIronWillData {
        val completed = mutableListOf<DisciplineStreakEntity>()
        var activeStartMillis: Long? = null
        var invalidCount = 0

        val cleanedText = rawText.removePrefix("\uFEFF")
        val lines = cleanedText.lineSequence()

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue

            val arrowIndex = when {
                line.contains("->") -> line.indexOf("->")
                line.contains("→") -> line.indexOf("→")
                else -> -1
            }

            if (arrowIndex >= 0) {
                val arrowLen = if (line.startsWith("->", arrowIndex)) 2 else 1
                val leftPart = line.substring(0, arrowIndex).trim()
                val rightAndNote = line.substring(arrowIndex + arrowLen).trim()

                val pipeIndex = rightAndNote.indexOf('|')
                val rightPart: String
                val note: String
                if (pipeIndex >= 0) {
                    rightPart = rightAndNote.substring(0, pipeIndex).trim()
                    note = rightAndNote.substring(pipeIndex + 1).trim()
                } else {
                    rightPart = rightAndNote
                    note = ""
                }

                val startMillis = parseDateTimeMillis(leftPart, zoneId)
                if (startMillis != null && rightPart.lowercase() in activeEndKeywords) {
                    // Open-ended active streak line: e.g. "2026-12-31 17:21 ->" or "-> Now" / "-> Hiện tại"
                    if (activeStartMillis == null || startMillis > activeStartMillis) {
                        activeStartMillis = startMillis
                    }
                    continue
                }

                val endMillis = parseDateTimeMillis(rightPart, zoneId)

                if (startMillis != null && endMillis != null && endMillis >= startMillis) {
                    completed.add(
                        DisciplineStreakEntity(
                            id = 0L,
                            startTimeMillis = startMillis,
                            endTimeMillis = endMillis,
                            durationMillis = endMillis - startMillis,
                            note = note
                        )
                    )
                } else {
                    invalidCount++
                }
            } else {
                // Single timestamp line without arrow -> active running streak start!
                val pipeIndex = line.indexOf('|')
                val datePart = if (pipeIndex >= 0) line.substring(0, pipeIndex).trim() else line
                val startMillis = parseDateTimeMillis(datePart, zoneId)
                if (startMillis != null) {
                    if (activeStartMillis == null || startMillis > activeStartMillis) {
                        activeStartMillis = startMillis
                    }
                } else {
                    invalidCount++
                }
            }
        }

        return ParsedIronWillData(
            completedStreaks = completed,
            activeStreakStartMillis = activeStartMillis,
            invalidLines = invalidCount
        )
    }

    suspend fun importFromText(
        rawText: String,
        repository: ShiftHealthRepository,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): IronWillImportResult {
        val parsed = parseText(rawText, zoneId)
        val (insertedCount, skippedDuplicates) = repository.addDisciplineStreaksIfNotDuplicate(
            parsed.completedStreaks
        )

        // Update journeyStartDate if we found an earlier record than stored default
        val earliestCompleted = parsed.completedStreaks.minOfOrNull { it.startTimeMillis }
        val earliestCandidate = listOfNotNull(earliestCompleted, parsed.activeStreakStartMillis).minOrNull()
        if (earliestCandidate != null) {
            val currentJourney = repository.preferences.getUserSettings().journeyStartDate
            val candidateDate = Instant.ofEpochMilli(earliestCandidate).atZone(zoneId).toLocalDate()
            val storedDate = runCatching { java.time.LocalDate.parse(currentJourney) }.getOrNull()
            if (storedDate == null || candidateDate.isBefore(storedDate)) {
                repository.preferences.updateJourneyStartDate(candidateDate.toString())
            }
        }

        // MANDATORY: When single-timestamp line is present, immediately set currentStreakStartTime.
        // Otherwise, if history was imported without a trailing single-timestamp line, anchor to latest end time.
        val resolvedActiveStart = parsed.activeStreakStartMillis
            ?: parsed.completedStreaks.maxOfOrNull { it.endTimeMillis }
        if (resolvedActiveStart != null) {
            repository.updateCurrentStreakStartTime(resolvedActiveStart)
            repository.preferences.stampGardenUpdatedAt()
        }

        return IronWillImportResult(
            importedCount = insertedCount,
            skippedDuplicates = skippedDuplicates,
            invalidLines = parsed.invalidLines,
            updatedActiveStartMillis = resolvedActiveStart
        )
    }

    /**
     * Checks whether assets/iron_will_history.txt exists on first launch when discipline_streaks is empty.
     * Silently succeeds if the optional seed file is not present.
     */
    suspend fun seedFromAssetsIfEmpty(
        context: Context,
        repository: ShiftHealthRepository
    ) {
        val alreadyChecked = repository.preferences.isDisciplineSeedChecked()
        val count = repository.getDisciplineStreakCount()

        if (!alreadyChecked && count == 0) {
            val seedText = runCatching {
                context.assets.open("iron_will_history.txt").bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
            }.getOrNull()

            if (!seedText.isNullOrBlank()) {
                importFromText(seedText, repository)
            }
            repository.preferences.markDisciplineSeedChecked()
        }

        // Ensure currentStreakStartTime is initialized if still unset after seed check
        val settings = repository.preferences.getUserSettings()
        if (settings.currentStreakStartTimeMillis <= 0L) {
            repository.updateCurrentStreakStartTime(System.currentTimeMillis())
        }
    }

    private fun parseDateTimeMillis(input: String, zoneId: ZoneId): Long? {
        val trimmed = input.trim().replace(Regex("\\s+"), " ")
        if (trimmed.isEmpty()) return null
        for (formatter in dateTimeFormatters) {
            val parsed = runCatching {
                LocalDateTime.parse(trimmed, formatter).atZone(zoneId).toInstant().toEpochMilli()
            }.getOrNull()
            if (parsed != null) return parsed
        }
        for (formatter in dateOnlyFormatters) {
            val parsed = runCatching {
                LocalDate.parse(trimmed, formatter).atStartOfDay(zoneId).toInstant().toEpochMilli()
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
