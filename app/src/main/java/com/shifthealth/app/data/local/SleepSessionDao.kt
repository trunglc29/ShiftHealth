package com.shifthealth.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepSessionDao {

    @Query("SELECT * FROM sleep_sessions ORDER BY endTimeMillis DESC")
    fun observeAll(): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE isConfirmed = 1 ORDER BY endTimeMillis DESC")
    fun observeConfirmed(): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE isConfirmed = 0 ORDER BY endTimeMillis DESC")
    fun observePending(): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions ORDER BY endTimeMillis DESC")
    suspend fun getAll(): List<SleepSessionEntity>

    @Query("SELECT * FROM sleep_sessions WHERE isConfirmed = 1 ORDER BY endTimeMillis DESC LIMIT 1")
    fun observeLatest(): Flow<SleepSessionEntity?>

    @Query("SELECT * FROM sleep_sessions WHERE endTimeMillis >= :sinceMillis ORDER BY endTimeMillis DESC")
    fun observeSince(sinceMillis: Long): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions WHERE startTimeMillis < :endMillis AND endTimeMillis > :startMillis")
    suspend fun findOverlapping(startMillis: Long, endMillis: Long): List<SleepSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SleepSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<SleepSessionEntity>)

    @Update
    suspend fun update(session: SleepSessionEntity)

    @Delete
    suspend fun delete(session: SleepSessionEntity)

    @Query("DELETE FROM sleep_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sleep_sessions")
    suspend fun deleteAll()
}
