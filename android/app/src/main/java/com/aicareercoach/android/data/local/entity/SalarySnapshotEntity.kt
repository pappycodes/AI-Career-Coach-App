package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "salary_snapshots", indices = [Index(value = ["createdAt"])])
data class SalarySnapshotEntity(
    @PrimaryKey val id: String,
    val grossKsh: Long,
    val netKsh: Long,
    val nssfKsh: Long,
    val shifKsh: Long,
    val housingLevyKsh: Long,
    val payeKsh: Long,
    val createdAt: Long,
)
