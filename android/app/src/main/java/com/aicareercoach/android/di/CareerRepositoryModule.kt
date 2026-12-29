package com.aicareercoach.android.di

import com.aicareercoach.android.data.repository.OfflineCareerRepository
import com.aicareercoach.android.domain.repository.CareerRepository
import com.aicareercoach.android.data.repository.OfflineUserSettingsRepository
import com.aicareercoach.android.domain.repository.UserSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CareerRepositoryModule {
    @Binds
    abstract fun bindCareerRepository(repository: OfflineCareerRepository): CareerRepository

    @Binds
    abstract fun bindUserSettingsRepository(
        repository: OfflineUserSettingsRepository,
    ): UserSettingsRepository
}
