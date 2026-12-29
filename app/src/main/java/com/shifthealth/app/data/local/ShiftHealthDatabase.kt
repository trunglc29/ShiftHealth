package com.shifthealth.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyStepsEntity::class,
        SleepSessionEntity::class,
        ShiftScheduleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShiftHealthDatabase : RoomDatabase() {
    abstract fun dailyStepsDao(): DailyStepsDao
    abstract fun sleepSessionDao(): SleepSessionDao
    abstract fun shiftScheduleDao(): ShiftScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: ShiftHealthDatabase? = null

        fun getInstance(context: Context): ShiftHealthDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShiftHealthDatabase::class.java,
                    "shifthealth.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
