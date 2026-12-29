package com.aicareercoach.android.domain.repository

import com.aicareercoach.android.domain.model.Job
import kotlinx.coroutines.flow.Flow

interface JobRepository {
    fun observeSavedJobs(): Flow<List<Job>>
    suspend fun saveJob(job: Job)
    suspend fun removeSavedJob(jobId: String)
}
