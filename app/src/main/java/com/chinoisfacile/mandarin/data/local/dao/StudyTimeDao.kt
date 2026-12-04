package com.chinoisfacile.mandarin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.chinoisfacile.mandarin.data.local.entity.DailyStudyTimeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyTimeDao {

    @Query("SELECT * FROM daily_study_time ORDER BY date ASC")
    fun observeAll(): Flow<List<DailyStudyTimeEntity>>

    @Query("SELECT * FROM daily_study_time ORDER BY date ASC")
    suspend fun getAllOnce(): List<DailyStudyTimeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: DailyStudyTimeEntity): Long

    @Query("UPDATE daily_study_time SET durationSeconds = durationSeconds + :deltaSeconds WHERE date = :date")
    suspend fun addDuration(date: String, deltaSeconds: Long)

    @Transaction
    suspend fun recordDuration(date: String, deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        val insertedRowId = insertIgnore(DailyStudyTimeEntity(date = date, durationSeconds = deltaSeconds))
        if (insertedRowId == -1L) {
            addDuration(date = date, deltaSeconds = deltaSeconds)
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<DailyStudyTimeEntity>)

    @Query("DELETE FROM daily_study_time")
    suspend fun clearAll()
}
