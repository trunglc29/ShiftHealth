package com.shifthealth.app.util

import android.content.Context
import com.shifthealth.app.R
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
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val dateTimeDisplayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun formatNumber(value: Int): String {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)
    }

    fun formatClock(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    fun formatDuration(context: Context, minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        val hUnit = context.getString(R.string.unit_hour_short)
        val mUnit = context.getString(R.string.unit_minute_short)
        return when {
            hours == 0 -> "$mins$mUnit"
            mins == 0 -> "$hours$hUnit"
            else -> "$hours$hUnit $mins$mUnit"
        }
    }

    fun formatDurationMillisShort(context: Context, millis: Long): String {
        val safe = millis.coerceAtLeast(0L)
        val days = safe / 86_400_000L
        val hours = (safe % 86_400_000L) / 3_600_000L
        val mins = (safe % 3_600_000L) / 60_000L
        return when {
            days > 0L -> context.getString(R.string.discipline_days_hours_value, days.toInt(), hours.toInt())
            else -> formatDuration(context, (hours * 60 + mins).toInt())
        }
    }

    fun formatTimeMillis(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(timeFormatter)
    }

    fun formatDateShort(date: LocalDate): String = date.format(dateShortFormatter)

    fun formatDateFull(date: LocalDate): String = date.format(dateFullFormatter)

    fun formatDateTimeDisplay(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(dateTimeDisplayFormatter)
    }

    fun formatDateTimeIso(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).format(dateTimeFormatter)
    }

    fun formatDateMillis(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().format(dateShortFormatter)
    }

    fun formatRelativeDayLabel(
        context: Context,
        target: ZonedDateTime,
        today: LocalDate = LocalDate.now()
    ): String {
        val targetDate = target.toLocalDate()
        val time = target.format(timeFormatter)
        return when (targetDate) {
            today -> context.getString(R.string.relative_today_at, time)
            today.plusDays(1) -> context.getString(R.string.relative_tomorrow_at, time)
            today.minusDays(1) -> context.getString(R.string.relative_yesterday_at, time)
            else -> context.getString(
                R.string.relative_date_at,
                shortDayOfWeek(context, targetDate),
                formatDateShort(targetDate),
                time
            )
        }
    }

    fun shortDayOfWeek(context: Context, date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> context.getString(R.string.day_mon)
        DayOfWeek.TUESDAY -> context.getString(R.string.day_tue)
        DayOfWeek.WEDNESDAY -> context.getString(R.string.day_wed)
        DayOfWeek.THURSDAY -> context.getString(R.string.day_thu)
        DayOfWeek.FRIDAY -> context.getString(R.string.day_fri)
        DayOfWeek.SATURDAY -> context.getString(R.string.day_sat)
        DayOfWeek.SUNDAY -> context.getString(R.string.day_sun)
    }
}
