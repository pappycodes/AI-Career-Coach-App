package com.aicareercoach.android.data.repository

import com.aicareercoach.android.data.local.dao.JobDao
import com.aicareercoach.android.data.local.entity.JobEntity
import com.aicareercoach.android.domain.model.Job
import com.aicareercoach.android.domain.repository.JobRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineJobRepository @Inject constructor(
    private val jobDao: JobDao,
) : JobRepository {
    override fun observeSavedJobs(): Flow<List<Job>> =
        jobDao.observeSavedJobs().map { jobs -> jobs.map { it.toDomain() } }

    override suspend fun saveJob(job: Job) {
        val now = System.currentTimeMillis()
        val cachedJob = jobDao.getById(job.id)
        if (cachedJob != null) {
            jobDao.upsert(cachedJob.copy(isSaved = true, savedAt = job.savedAt ?: now))
        } else {
            jobDao.upsert(
                JobEntity(
                    id = job.id,
                    title = job.title,
                    company = job.company,
                    location = job.location,
                    description = job.description,
                    sourceUrl = job.sourceUrl,
                    salaryText = null,
                    employmentType = null,
                    postedAt = null,
                    fetchedAt = now,
                    isSaved = true,
                    savedAt = job.savedAt ?: now,
                ),
            )
        }
    }

    override suspend fun removeSavedJob(jobId: String) {
        jobDao.markUnsaved(jobId)
    }
}

private fun JobEntity.toDomain() = Job(
    id = id,
    title = title,
    company = company,
    location = location,
    description = description,
    sourceUrl = sourceUrl,
    savedAt = savedAt,
)
