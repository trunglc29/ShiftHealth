package com.shifthealth.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftScheduleDao {

    @Query("SELECT * FROM shift_schedule ORDER BY date ASC")
    fun observeAll(): Flow<List<ShiftScheduleEntity>>

    @Query("SELECT * FROM shift_schedule ORDER BY date ASC")
    suspend fun getAll(): List<ShiftScheduleEntity>

    @Query("SELECT * FROM shift_schedule WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): ShiftScheduleEntity?

    @Query("SELECT * FROM shift_schedule WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getBetween(startDate: String, endDate: String): List<ShiftScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ShiftScheduleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ShiftScheduleEntity>)

    @Query("DELETE FROM shift_schedule WHERE date = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM shift_schedule WHERE date >= :fromDate")
    suspend fun deleteFromDate(fromDate: String)

    @Query("DELETE FROM shift_schedule")
    suspend fun deleteAll()
}
