package com.shifthealth.app.util

import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatters {

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateShortFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")
    private val dateFullFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val numberFormatter: NumberFormat = NumberFormat.getIntegerInstance(Locale("vi", "VN"))

    fun formatNumber(value: Int): String = numberFormatter.format(value)

    fun formatClock(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    fun formatDuration(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when {
            hours == 0 -> "${mins}p"
            mins == 0 -> "${hours}g"
            else -> "${hours}g ${mins}p"
        }
    }

    fun formatTimeMillis(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(timeFormatter)
    }

    fun formatDateShort(date: LocalDate): String = date.format(dateShortFormatter)

    fun formatDateFull(date: LocalDate): String = date.format(dateFullFormatter)

    fun formatDateMillis(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().format(dateShortFormatter)
    }

    fun formatRelativeDayLabel(target: ZonedDateTime, today: LocalDate = LocalDate.now()): String {
        val targetDate = target.toLocalDate()
        val time = target.format(timeFormatter)
        return when (targetDate) {
            today -> "Hôm nay lúc $time"
            today.plusDays(1) -> "Ngày mai lúc $time"
            today.minusDays(1) -> "Hôm qua lúc $time"
            else -> "${shortDayOfWeek(targetDate)} ${formatDateShort(targetDate)} lúc $time"
        }
    }

    fun shortDayOfWeek(date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "T2"
        DayOfWeek.TUESDAY -> "T3"
        DayOfWeek.WEDNESDAY -> "T4"
        DayOfWeek.THURSDAY -> "T5"
        DayOfWeek.FRIDAY -> "T6"
        DayOfWeek.SATURDAY -> "T7"
        DayOfWeek.SUNDAY -> "CN"
    }
}
