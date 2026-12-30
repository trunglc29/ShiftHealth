package com.shifthealth.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.service.ShiftMonitorService
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val app = context.applicationContext as? ShiftHealthApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        val container = app.container
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    "android.intent.action.QUICKBOOT_POWERON",
                    "com.htc.intent.action.QUICKBOOT_POWERON" -> {
                        // Lock pre-reboot steps safely into carryOver before hardware counter resets to 0
                        container.stepCounterEngine.onDeviceRebooted()
                        container.preferencesRepository.clearScreenOffTimestamp()
                        ScreenStateStore.recordScreenActive(context)
                    }
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> {
                        container.stepCounterEngine.ensureTodayInitialized()
                    }
                }
                container.bedtimeScheduler.scheduleNextBedtimeAlarm()
                ShiftMonitorService.startOrRefresh(context.applicationContext)
                QuoteWidgetUpdater.updateAllWidgets(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
