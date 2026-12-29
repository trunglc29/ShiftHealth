package com.shifthealth.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BedtimeAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val shiftCode = intent.getStringExtra(BedtimeScheduler.EXTRA_SHIFT_CODE)
        val shift = ShiftType.fromCode(shiftCode)

        NotificationHelper.createChannels(context)
        NotificationHelper.showBedtimeReminderNotification(
            context = context,
            shiftType = shift
        )

        val app = context.applicationContext as? ShiftHealthApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.bedtimeScheduler.scheduleNextBedtimeAlarm()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
