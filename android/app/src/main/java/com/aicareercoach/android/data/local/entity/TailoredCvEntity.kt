package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tailored_cvs",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["id"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index(value = ["jobId"]), Index(value = ["updatedAt"])],
)
data class TailoredCvEntity(
    @PrimaryKey val id: String,
    val jobId: String?,
    val title: String,
    val targetRole: String,
    val cvContent: String,
    val emailBody: String?,
    val whatsappIntro: String?,
    val pdfPath: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
