package com.shifthealth.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_sessions")
data class SleepSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMinutes: Int,
    val isManual: Boolean = false,
    val shiftContext: String = "K1",
    val note: String = "",
    val isGoodSleep: Boolean = false,
    val isConfirmed: Boolean = true
)
