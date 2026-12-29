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
import com.shifthealth.app.model.ShiftType

object NotificationHelper {

    const val CHANNEL_MONITOR_ID = "shifthealth_monitor_channel"
    const val CHANNEL_BEDTIME_ID = "shifthealth_bedtime_channel"

    const val NOTIFICATION_MONITOR_ID = 1001
    const val NOTIFICATION_BEDTIME_ID = 1002

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val monitorChannel = NotificationChannel(
            CHANNEL_MONITOR_ID,
            "Theo dõi bước chân & giấc ngủ",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Thông báo cố định hiển thị số bước hôm nay và ca làm việc (không đổ chuông)"
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }

        val bedtimeChannel = NotificationChannel(
            CHANNEL_BEDTIME_ID,
            "Nhắc nhở đi ngủ theo ca",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Nhắc nhở đi ngủ đúng giờ tương ứng với từng ca k1, k2, k3 và ngày nghỉ"
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 400L, 250L, 400L)
        }

        manager.createNotificationChannel(monitorChannel)
        manager.createNotificationChannel(bedtimeChannel)
    }

    fun buildMonitorNotification(
        context: Context,
        stepsToday: Int,
        stepGoal: Int,
        todayShift: ShiftType
    ): Notification {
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

        return NotificationCompat.Builder(context, CHANNEL_MONITOR_ID)
            .setSmallIcon(R.drawable.ic_stat_shifthealth)
            .setContentTitle("${todayShift.fullLabel} (${todayShift.timeRange})")
            .setContentText("$stepsFormatted / $goalFormatted bước hôm nay")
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
        reason: String
    ) {
        if (!PermissionHelper.isPostNotificationsGranted(context)) {
            return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            101,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = when (shiftType) {
            ShiftType.K1 -> "$reason. Đi ngủ sớm để đủ sức cho ca sáng 07:30 ngày mai."
            ShiftType.K2 -> "$reason. Thư giãn, tránh dùng điện thoại và nghỉ ngơi sớm."
            ShiftType.K3 -> "$reason. Kéo rèm tối, tắt chuông điện thoại và ngủ bù sâu giấc."
            ShiftType.OFF -> "$reason. Ngủ đủ giấc để cơ thể phục hồi nhịp sinh học."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_BEDTIME_ID)
            .setSmallIcon(R.drawable.ic_stat_shifthealth)
            .setContentTitle("Đã đến giờ đi ngủ • ${shiftType.shortLabel}")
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
}
