package com.shifthealth.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_steps")
data class DailyStepsEntity(
    @PrimaryKey
    val date: String,
    val steps: Int,
    val goal: Int,
    val lastUpdatedMillis: Long
)
