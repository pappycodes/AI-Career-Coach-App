package com.aicareercoach.android.di

import com.aicareercoach.android.data.repository.OfflineJobRepository
import com.aicareercoach.android.domain.repository.JobRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindJobRepository(repository: OfflineJobRepository): JobRepository
}
