package com.chinoisfacile.mandarin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_study_time")
data class DailyStudyTimeEntity(
    @PrimaryKey val date: String,
    val durationSeconds: Long,
)
