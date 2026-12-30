package com.shifthealth.app.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shifthealth.app.MainActivity
import com.shifthealth.app.R
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.model.ShiftType

object NotificationHelper {

    const val CHANNEL_MONITOR_ID = "shifthealth_monitor_channel"
    const val CHANNEL_BEDTIME_ID = "shifthealth_bedtime_channel"
    const val CHANNEL_GOOD_SLEEP_ID = "shifthealth_good_sleep_channel"

    const val NOTIFICATION_MONITOR_ID = 1001
    const val NOTIFICATION_BEDTIME_ID = 1002
    const val NOTIFICATION_GOOD_SLEEP_ID = 1003

    fun createChannels(context: Context) {
        val loc = LocaleHelper.localizedContext(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val monitorChannel = NotificationChannel(
            CHANNEL_MONITOR_ID,
            loc.getString(R.string.notif_monitor_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = loc.getString(R.string.notif_monitor_channel_desc)
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }

        val bedtimeChannel = NotificationChannel(
            CHANNEL_BEDTIME_ID,
            loc.getString(R.string.notif_bedtime_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = loc.getString(R.string.notif_bedtime_channel_desc)
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 400L, 250L, 400L)
        }

        val goodSleepChannel = NotificationChannel(
            CHANNEL_GOOD_SLEEP_ID,
            loc.getString(R.string.notif_good_sleep_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = loc.getString(R.string.notif_good_sleep_channel_desc)
            enableVibration(false)
        }

        manager.createNotificationChannel(monitorChannel)
        manager.createNotificationChannel(bedtimeChannel)
        manager.createNotificationChannel(goodSleepChannel)
    }

    fun buildMonitorNotification(
        context: Context,
        stepsToday: Int,
        stepGoal: Int,
        todayShift: ShiftType
    ): Notification {
        val loc = LocaleHelper.localizedContext(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stepsFormatted = TimeFormatters.formatNumber(stepsToday)
        val goalFormatted = TimeFormatters.formatNumber(stepGoal)
        val shiftTitle = "${loc.getString(todayShift.fullLabelRes)} (${loc.getString(todayShift.timeRangeRes)})"

        return NotificationCompat.Builder(context, CHANNEL_MONITOR_ID)
            .setSmallIcon(R.drawable.ic_stat_shifthealth)
            .setContentTitle(shiftTitle)
            .setContentText(loc.getString(R.string.notif_monitor_steps, stepsFormatted, goalFormatted))
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun showBedtimeReminderNotification(
        context: Context,
        shiftType: ShiftType,
        reason: String = shiftType.code
    ) {
        if (!PermissionHelper.isPostNotificationsGranted(context)) {
            return
        }

        val loc = LocaleHelper.localizedContext(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            101,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val reasonText = loc.getString(shiftType.bedtimeDescRes)
        val bodyText = when (reason) {
            BedtimeScheduler.REASON_BUFFER_K3 -> loc.getString(R.string.notif_bedtime_body_buffer_k3)
            BedtimeScheduler.REASON_TIGHT_K2_K1 -> loc.getString(R.string.notif_bedtime_body_tight_k2_k1)
            else -> when (shiftType) {
                ShiftType.K1 -> loc.getString(R.string.notif_bedtime_body_k1, reasonText)
                ShiftType.K2 -> loc.getString(R.string.notif_bedtime_body_k2, reasonText)
                ShiftType.K3 -> loc.getString(R.string.notif_bedtime_body_k3, reasonText)
                ShiftType.OFF -> loc.getString(R.string.notif_bedtime_body_off, reasonText)
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_BEDTIME_ID)
            .setSmallIcon(R.drawable.ic_stat_shifthealth)
            .setContentTitle(
                loc.getString(R.string.notif_bedtime_title, loc.getString(shiftType.shortLabelRes))
            )
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_BEDTIME_ID, notification)
        }
    }

    fun showGoodSleepCongratulationNotification(
        context: Context,
        durationMinutes: Int,
        streakCount: Int
    ) {
        if (!PermissionHelper.isPostNotificationsGranted(context)) {
            return
        }

        val loc = LocaleHelper.localizedContext(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            102,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val durationFormatted = TimeFormatters.formatDuration(loc, durationMinutes)
        val bodyText = loc.getString(
            R.string.notif_good_sleep_body,
            durationFormatted,
            streakCount.coerceAtLeast(1)
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_GOOD_SLEEP_ID)
            .setSmallIcon(R.drawable.ic_stat_shifthealth)
            .setContentTitle(loc.getString(R.string.notif_good_sleep_title))
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_GOOD_SLEEP_ID, notification)
        }
    }
}
