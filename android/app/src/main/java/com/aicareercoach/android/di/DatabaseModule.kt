package com.aicareercoach.android.di

import android.content.Context
import androidx.room.Room
import com.aicareercoach.android.data.local.CareerCoachDatabase
import com.aicareercoach.android.data.local.dao.ApplicationDao
import com.aicareercoach.android.data.local.dao.CreditTransactionDao
import com.aicareercoach.android.data.local.dao.JobDao
import com.aicareercoach.android.data.local.dao.ScamCheckDao
import com.aicareercoach.android.data.local.dao.TailoredCvDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideCareerCoachDatabase(
        @ApplicationContext context: Context,
    ): CareerCoachDatabase =
        Room.databaseBuilder(
            context,
            CareerCoachDatabase::class.java,
            CareerCoachDatabase.DATABASE_NAME,
        ).build()

    @Provides
    fun provideJobDao(database: CareerCoachDatabase): JobDao = database.jobDao()

    @Provides
    fun provideTailoredCvDao(database: CareerCoachDatabase): TailoredCvDao = database.tailoredCvDao()

    @Provides
    fun provideApplicationDao(database: CareerCoachDatabase): ApplicationDao =
        database.applicationDao()

    @Provides
    fun provideScamCheckDao(database: CareerCoachDatabase): ScamCheckDao = database.scamCheckDao()

    @Provides
    fun provideCreditTransactionDao(database: CareerCoachDatabase): CreditTransactionDao =
        database.creditTransactionDao()
}
