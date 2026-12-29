package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "jobs",
    indices = [
        Index(value = ["isSaved", "savedAt"]),
        Index(value = ["title"]),
        Index(value = ["company"]),
    ],
)
data class JobEntity(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val location: String?,
    val description: String,
    val sourceUrl: String?,
    val salaryText: String?,
    val employmentType: String?,
    val postedAt: Long?,
    val fetchedAt: Long,
    val isSaved: Boolean,
    val savedAt: Long?,
)
