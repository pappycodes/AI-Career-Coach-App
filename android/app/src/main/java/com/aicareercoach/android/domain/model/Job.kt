package com.aicareercoach.android.domain.model

data class Job(
    val id: String,
    val title: String,
    val company: String,
    val location: String?,
    val description: String,
    val sourceUrl: String?,
    val savedAt: Long?,
)
