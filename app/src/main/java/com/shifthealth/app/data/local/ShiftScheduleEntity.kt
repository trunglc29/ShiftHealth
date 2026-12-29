package com.shifthealth.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shift_schedule")
data class ShiftScheduleEntity(
    @PrimaryKey
    val date: String,
    val shiftType: String
)
