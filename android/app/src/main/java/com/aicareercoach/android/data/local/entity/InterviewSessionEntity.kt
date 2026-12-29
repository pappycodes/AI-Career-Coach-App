package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "interview_sessions", indices = [Index(value = ["createdAt"])])
data class InterviewSessionEntity(
    @PrimaryKey val id: String,
    val role: String,
    val question: String,
    val transcript: String,
    val durationSeconds: Int,
    val wordsPerMinute: Int,
    val fillerCount: Int,
    val gradeJson: String?,
    val createdAt: Long,
)
