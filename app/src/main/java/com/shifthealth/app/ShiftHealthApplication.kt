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

class AppContainer(application: Application) {
    private val database: ShiftHealthDatabase = ShiftHealthDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)

    val repository: ShiftHealthRepository = ShiftHealthRepository(
        dailyStepsDao = database.dailyStepsDao(),
        sleepSessionDao = database.sleepSessionDao(),
        shiftScheduleDao = database.shiftScheduleDao(),
        disciplineStreakDao = database.disciplineStreakDao(),
        preferences = preferencesRepository
    )

    val sleepAnalyzer: SleepAnalyzer = SleepAnalyzer(repository)
    val bedtimeScheduler: BedtimeScheduler = BedtimeScheduler(application, repository)
    val sleepWindowScheduler: SleepWindowScheduler = SleepWindowScheduler(application, repository)
    val backupManager: BackupManager = BackupManager(repository)
    val gistSyncManager: GistSyncManager = GistSyncManager(repository)
}

class ShiftHealthApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        container = AppContainer(this)
    }
}
