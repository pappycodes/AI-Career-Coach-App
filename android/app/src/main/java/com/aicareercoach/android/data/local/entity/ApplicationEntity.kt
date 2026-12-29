package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aicareercoach.android.data.local.entity.ApplicationStatus.APPLIED

@Entity(
    tableName = "applications",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["id"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["jobId"]),
        Index(value = ["status", "updatedAt"]),
        Index(value = ["followUpAt"]),
    ],
)
data class ApplicationEntity(
    @PrimaryKey val id: String,
    val jobId: String?,
    val roleTitle: String,
    val company: String,
    val status: ApplicationStatus = APPLIED,
    val appliedAt: Long,
    val followUpAt: Long?,
    val followUpMessage: String?,
    val notes: String?,
    val updatedAt: Long,
)

enum class ApplicationStatus {
    SAVED,
    APPLIED,
    INTERVIEW,
    OFFER,
    GHOSTED,
}
