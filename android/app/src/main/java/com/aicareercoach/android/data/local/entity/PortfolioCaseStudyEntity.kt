package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio_case_studies", indices = [Index(value = ["updatedAt"])])
data class PortfolioCaseStudyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val problem: String,
    val action: String,
    val result: String,
    val evidenceLink: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
