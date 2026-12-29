package com.shifthealth.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DisciplineStreakDao {

    @Query("SELECT * FROM discipline_streaks ORDER BY startTimeMillis DESC")
    fun observeAll(): Flow<List<DisciplineStreakEntity>>

    @Query("SELECT * FROM discipline_streaks ORDER BY startTimeMillis DESC")
    suspend fun getAll(): List<DisciplineStreakEntity>

    @Query("SELECT COUNT(*) FROM discipline_streaks")
    suspend fun count(): Int

    @Query(
        "SELECT * FROM discipline_streaks WHERE startTimeMillis = :startTimeMillis AND endTimeMillis = :endTimeMillis LIMIT 1"
    )
    suspend fun findExact(startTimeMillis: Long, endTimeMillis: Long): DisciplineStreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DisciplineStreakEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DisciplineStreakEntity>)

    @Update
    suspend fun update(entity: DisciplineStreakEntity)

    @Delete
    suspend fun delete(entity: DisciplineStreakEntity)

    @Query("DELETE FROM discipline_streaks")
    suspend fun deleteAll()
}
