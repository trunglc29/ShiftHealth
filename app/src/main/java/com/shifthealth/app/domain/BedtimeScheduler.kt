package com.shifthealth.app.domain

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.shifthealth.app.MainActivity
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
        val today = now.toLocalDate()

        val shiftCache = mutableMapOf<LocalDate, ShiftType>()
        suspend fun shiftOn(date: LocalDate): ShiftType {
            return shiftCache.getOrPut(date) { repository.getResolvedShiftForDate(date) }
        }

        val resolvedMap = mutableMapOf<LocalDate, ShiftType>()
        for (offset in -2L..6L) {
            val d = today.plusDays(offset)
            resolvedMap[d] = shiftOn(d)
        }

        return computeNextFromResolved(
            now = now,
            settings = settings,
            shiftResolver = { d -> resolvedMap[d] ?: ShiftType.K1 }
        )
    }

    suspend fun scheduleNextBedtimeAlarm(): NextBedtimeInfo? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val next = computeNextBedtime()

        val existingIntent = createPendingIntent(ShiftType.K1, ShiftType.K1.code, PendingIntent.FLAG_NO_CREATE)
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
            reason = next.reason,
            extraFlags = PendingIntent.FLAG_UPDATE_CURRENT
        ) ?: return next

        val canUseExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        val showAppIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_SHOW_APP,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canUseExact) {
                // setAlarmClock is exempt from Android Doze & OEM (HyperOS/OneUI) throttling
                // so bedtime reminders fire at the exact scheduled minute reliably.
                val clockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showAppIntent)
                alarmManager.setAlarmClock(clockInfo, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        }

        return next
    }

    private fun createPendingIntent(
        shift: ShiftType,
        reason: String,
        extraFlags: Int
    ): PendingIntent? {
        val intent = Intent(context, BedtimeAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SHIFT_CODE, shift.code)
            putExtra(EXTRA_BEDTIME_REASON, reason)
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
        private const val REQUEST_CODE_SHOW_APP = 2002
        const val EXTRA_SHIFT_CODE = "extra_shift_code"
        const val EXTRA_BEDTIME_REASON = "extra_bedtime_reason"

        const val REASON_BUFFER_K3 = "BUFFER_K3"
        const val REASON_TIGHT_K2_K1 = "TIGHT_K2_K1"

        fun computeNextFromSnapshot(
            now: ZonedDateTime,
            settings: UserSettings,
            manualShifts: Map<String, ShiftType>
        ): NextBedtimeInfo? {
            return computeNextFromResolved(
                now = now,
                settings = settings,
                shiftResolver = { date ->
                    ShiftRotationCalculator.resolveShift(date, manualShifts, settings)
                }
            )
        }

        private fun computeNextFromResolved(
            now: ZonedDateTime,
            settings: UserSettings,
            shiftResolver: (LocalDate) -> ShiftType
        ): NextBedtimeInfo? {
            val zone: ZoneId = now.zone
            val today = now.toLocalDate()
            val candidates = mutableListOf<NextBedtimeInfo>()
            val minAllowedMillis = maxOf(
                now.plusSeconds(15).toInstant().toEpochMilli(),
                settings.skipNextBedtimeReminderUntil
            )

            fun consider(trigger: ZonedDateTime?, shiftType: ShiftType, reason: String) {
                if (trigger != null && trigger.toInstant().toEpochMilli() > minAllowedMillis) {
                    candidates.add(
                        NextBedtimeInfo(
                            triggerAt = trigger,
                            shiftType = shiftType,
                            reason = reason
                        )
                    )
                }
            }

            for (offset in -1L..5L) {
                val date = today.plusDays(offset)
                val shift = shiftResolver(date)
                val prevShift = shiftResolver(date.minusDays(1))
                val nextShift = shiftResolver(date.plusDays(1))

                when (shift) {
                    ShiftType.K1 -> {
                        // Normal pre-K1 bedtime on evening of D-1 unless D-1 was K2 (tight transition handles that)
                        if (prevShift != ShiftType.K2 && settings.k1Bedtime.enabled) {
                            val targetDate = if (settings.k1Bedtime.hour >= 12) date.minusDays(1) else date
                            consider(
                                trigger = targetDate.atTime(
                                    LocalTime.of(settings.k1Bedtime.hour, settings.k1Bedtime.minute)
                                ).atZone(zone),
                                shiftType = ShiftType.K1,
                                reason = ShiftType.K1.code
                            )
                        }
                        // Transition K1 (today) -> K3 (tomorrow, starts 23:30 tonight): early buffer nap reminder
                        if (nextShift == ShiftType.K3 && settings.bufferK3Bedtime.enabled) {
                            consider(
                                trigger = date.atTime(
                                    LocalTime.of(settings.bufferK3Bedtime.hour, settings.bufferK3Bedtime.minute)
                                ).atZone(zone),
                                shiftType = ShiftType.K3,
                                reason = REASON_BUFFER_K3
                            )
                        }
                    }

                    ShiftType.K2 -> {
                        if (nextShift == ShiftType.K1) {
                            // Tight transition K2 -> K1: pull bedtime earlier (e.g. 00:05)
                            if (settings.tightK2ToK1Bedtime.enabled) {
                                val targetDate = if (settings.tightK2ToK1Bedtime.hour < 12) {
                                    date.plusDays(1)
                                } else {
                                    date
                                }
                                consider(
                                    trigger = targetDate.atTime(
                                        LocalTime.of(
                                            settings.tightK2ToK1Bedtime.hour,
                                            settings.tightK2ToK1Bedtime.minute
                                        )
                                    ).atZone(zone),
                                    shiftType = ShiftType.K2,
                                    reason = REASON_TIGHT_K2_K1
                                )
                            }
                        } else if (settings.k2Bedtime.enabled) {
                            val targetDate = if (settings.k2Bedtime.hour < 12) date.plusDays(1) else date
                            consider(
                                trigger = targetDate.atTime(
                                    LocalTime.of(settings.k2Bedtime.hour, settings.k2Bedtime.minute)
                                ).atZone(zone),
                                shiftType = ShiftType.K2,
                                reason = ShiftType.K2.code
                            )
                        }
                    }

                    ShiftType.K3 -> {
                        // Payroll convention: k3 on day D worked (D-1) 23:30 -> D 07:30.
                        // Daytime recovery bedtime (e.g. 08:45) occurs on day D!
                        if (settings.k3Bedtime.enabled) {
                            consider(
                                trigger = date.atTime(
                                    LocalTime.of(settings.k3Bedtime.hour, settings.k3Bedtime.minute)
                                ).atZone(zone),
                                shiftType = ShiftType.K3,
                                reason = ShiftType.K3.code
                            )
                        }
                        // Evening bedtime on day D after finishing K3 when tomorrow is K2 or OFF
                        // (Tomorrow K1 already schedules pre-K1 bedtime on evening of D; tomorrow K3 works at 23:30)
                        if ((nextShift == ShiftType.K2 || nextShift == ShiftType.OFF) && settings.offBedtime.enabled) {
                            val targetDate = if (settings.offBedtime.hour >= 12) date else date.plusDays(1)
                            consider(
                                trigger = targetDate.atTime(
                                    LocalTime.of(settings.offBedtime.hour, settings.offBedtime.minute)
                                ).atZone(zone),
                                shiftType = ShiftType.OFF,
                                reason = ShiftType.OFF.code
                            )
                        }
                    }

                    ShiftType.OFF -> {
                        if (nextShift == ShiftType.K3) {
                            // OFF -> K3 (starts 23:30 tonight): buffer nap reminder instead of normal OFF evening
                            if (settings.bufferK3Bedtime.enabled) {
                                consider(
                                    trigger = date.atTime(
                                        LocalTime.of(
                                            settings.bufferK3Bedtime.hour,
                                            settings.bufferK3Bedtime.minute
                                        )
                                    ).atZone(zone),
                                    shiftType = ShiftType.K3,
                                    reason = REASON_BUFFER_K3
                                )
                            }
                        } else if (settings.offBedtime.enabled) {
                            val nextDayK1Config = settings.bedtimeFor(ShiftType.K1)
                            val skipForTomorrowK1 = nextShift == ShiftType.K1 &&
                                nextDayK1Config.enabled &&
                                nextDayK1Config.hour >= 12
                            if (!skipForTomorrowK1) {
                                val targetDate = if (settings.offBedtime.hour >= 12) date else date.plusDays(1)
                                consider(
                                    trigger = targetDate.atTime(
                                        LocalTime.of(settings.offBedtime.hour, settings.offBedtime.minute)
                                    ).atZone(zone),
                                    shiftType = ShiftType.OFF,
                                    reason = ShiftType.OFF.code
                                )
                            }
                        }
                    }
                }
            }

            return candidates.minByOrNull { it.triggerAt.toInstant().toEpochMilli() }
        }
    }
}
