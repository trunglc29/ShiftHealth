package com.shifthealth.app.domain

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.model.NextBedtimeInfo
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.UserSettings
import com.shifthealth.app.receiver.BedtimeAlarmReceiver
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class BedtimeScheduler(
    private val context: Context,
    private val repository: ShiftHealthRepository
) {
    suspend fun computeNextBedtime(
        now: ZonedDateTime = ZonedDateTime.now()
    ): NextBedtimeInfo? {
        val settings = repository.preferences.getUserSettings()
        val zone = now.zone
        val today = now.toLocalDate()

        val shiftCache = mutableMapOf<LocalDate, ShiftType>()
        suspend fun shiftOn(date: LocalDate): ShiftType {
            return shiftCache.getOrPut(date) { repository.getResolvedShiftForDate(date) }
        }

        val candidates = mutableListOf<NextBedtimeInfo>()

        for (offset in -1L..5L) {
            val date = today.plusDays(offset)
            val shift = shiftOn(date)
            val config = settings.bedtimeFor(shift)
            if (!config.enabled) continue

            val triggerDateTime: ZonedDateTime? = when (shift) {
                ShiftType.K1 -> {
                    val targetDate = if (config.hour >= 12) date.minusDays(1) else date
                    targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                }
                ShiftType.K2 -> {
                    val targetDate = if (config.hour < 12) date.plusDays(1) else date
                    targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                }
                ShiftType.K3 -> {
                    date.plusDays(1).atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                }
                ShiftType.OFF -> {
                    val nextDayShift = shiftOn(date.plusDays(1))
                    val nextDayK1Config = settings.bedtimeFor(ShiftType.K1)
                    if (nextDayShift == ShiftType.K1 && nextDayK1Config.enabled && nextDayK1Config.hour >= 12) {
                        null
                    } else {
                        val targetDate = if (config.hour >= 12) date else date.plusDays(1)
                        targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                    }
                }
            }

            val minAllowedMillis = maxOf(
                now.plusSeconds(15).toInstant().toEpochMilli(),
                settings.skipNextBedtimeReminderUntil
            )
            if (triggerDateTime != null && triggerDateTime.toInstant().toEpochMilli() > minAllowedMillis) {
                candidates.add(
                    NextBedtimeInfo(
                        triggerAt = triggerDateTime,
                        shiftType = shift,
                        reason = shift.code
                    )
                )
            }
        }

        return candidates.minByOrNull { it.triggerAt.toInstant().toEpochMilli() }
    }

    suspend fun scheduleNextBedtimeAlarm(): NextBedtimeInfo? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val next = computeNextBedtime()

        val existingIntent = createPendingIntent(ShiftType.K1, PendingIntent.FLAG_NO_CREATE)
        if (existingIntent != null) {
            alarmManager.cancel(existingIntent)
            existingIntent.cancel()
        }

        if (next == null) {
            return null
        }

        val triggerMillis = next.triggerAt.toInstant().toEpochMilli()
        val pendingIntent = createPendingIntent(
            shift = next.shiftType,
            extraFlags = PendingIntent.FLAG_UPDATE_CURRENT
        ) ?: return next

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        try {
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }

        return next
    }

    private fun createPendingIntent(
        shift: ShiftType,
        extraFlags: Int
    ): PendingIntent? {
        val intent = Intent(context, BedtimeAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SHIFT_CODE, shift.code)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BEDTIME,
            intent,
            extraFlags or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val REQUEST_CODE_BEDTIME = 2001
        const val EXTRA_SHIFT_CODE = "extra_shift_code"

        fun computeNextFromSnapshot(
            now: ZonedDateTime,
            settings: UserSettings,
            manualShifts: Map<String, ShiftType>
        ): NextBedtimeInfo? {
            val zone: ZoneId = now.zone
            val today = now.toLocalDate()
            val candidates = mutableListOf<NextBedtimeInfo>()

            fun shiftOn(date: LocalDate): ShiftType {
                return ShiftRotationCalculator.resolveShift(date, manualShifts, settings)
            }

            for (offset in -1L..5L) {
                val date = today.plusDays(offset)
                val shift = shiftOn(date)
                val config = settings.bedtimeFor(shift)
                if (!config.enabled) continue

                val triggerDateTime: ZonedDateTime? = when (shift) {
                    ShiftType.K1 -> {
                        val targetDate = if (config.hour >= 12) date.minusDays(1) else date
                        targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                    }
                    ShiftType.K2 -> {
                        val targetDate = if (config.hour < 12) date.plusDays(1) else date
                        targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                    }
                    ShiftType.K3 -> {
                        date.plusDays(1).atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                    }
                    ShiftType.OFF -> {
                        val nextDayShift = shiftOn(date.plusDays(1))
                        val nextDayK1Config = settings.bedtimeFor(ShiftType.K1)
                        if (nextDayShift == ShiftType.K1 && nextDayK1Config.enabled && nextDayK1Config.hour >= 12) {
                            null
                        } else {
                            val targetDate = if (config.hour >= 12) date else date.plusDays(1)
                            targetDate.atTime(LocalTime.of(config.hour, config.minute)).atZone(zone)
                        }
                    }
                }

                val minAllowedMillis = maxOf(
                    now.plusSeconds(15).toInstant().toEpochMilli(),
                    settings.skipNextBedtimeReminderUntil
                )
                if (triggerDateTime != null && triggerDateTime.toInstant().toEpochMilli() > minAllowedMillis) {
                    candidates.add(
                        NextBedtimeInfo(
                            triggerAt = triggerDateTime,
                            shiftType = shift,
                            reason = shift.code
                        )
                    )
                }
            }

            return candidates.minByOrNull { it.triggerAt.toInstant().toEpochMilli() }
        }
    }
}
