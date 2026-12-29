package com.shifthealth.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discipline_streaks")
data class DisciplineStreakEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMillis: Long,
    val note: String = ""
) {
    val completeDays: Long
        get() = durationMillis.coerceAtLeast(0L) / 86_400_000L
}
