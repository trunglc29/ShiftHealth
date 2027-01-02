package com.shifthealth.app

import android.app.Application
import com.shifthealth.app.data.local.ShiftHealthDatabase
import com.shifthealth.app.data.preferences.UserPreferencesRepository
import com.shifthealth.app.data.repository.ShiftHealthRepository
import com.shifthealth.app.domain.BackupManager
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.domain.GistSyncManager
import com.shifthealth.app.domain.SleepAnalyzer
import com.shifthealth.app.domain.SleepWindowScheduler
import com.shifthealth.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val appContext = application.applicationContext

    private val database: ShiftHealthDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        ShiftHealthDatabase.getInstance(appContext)
    }

    val preferencesRepository: UserPreferencesRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        UserPreferencesRepository(appContext)
    }

    val repository: ShiftHealthRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        ShiftHealthRepository(
            dailyStepsDao = database.dailyStepsDao(),
            sleepSessionDao = database.sleepSessionDao(),
            shiftScheduleDao = database.shiftScheduleDao(),
            disciplineStreakDao = database.disciplineStreakDao(),
            preferences = preferencesRepository
        )
    }

    val sleepAnalyzer: SleepAnalyzer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SleepAnalyzer(repository)
    }
    val bedtimeScheduler: BedtimeScheduler by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BedtimeScheduler(appContext, repository)
    }
    val sleepWindowScheduler: SleepWindowScheduler by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SleepWindowScheduler(appContext, repository)
    }
    val backupManager: BackupManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        BackupManager(repository)
    }
    val gistSyncManager: GistSyncManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        GistSyncManager(repository)
    }
}

class ShiftHealthApplication : Application() {
    val container: AppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        AppContainer(this)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Keep Application.onCreate() ultra-light on Main thread for instant cold start (<1s).
        // Channel registration and storage warmup run asynchronously on Dispatchers.IO.
        appScope.launch {
            runCatching { NotificationHelper.createChannels(this@ShiftHealthApplication) }
        }
    }
}
