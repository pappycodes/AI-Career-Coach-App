package com.aicareercoach.android.di

import android.content.Context
import androidx.room.Room
import com.aicareercoach.android.data.local.CareerCoachDatabase
import com.aicareercoach.android.data.local.dao.ApplicationDao
import com.aicareercoach.android.data.local.dao.CreditTransactionDao
import com.aicareercoach.android.data.local.dao.JobDao
import com.aicareercoach.android.data.local.dao.ScamCheckDao
import com.aicareercoach.android.data.local.dao.TailoredCvDao
import com.aicareercoach.android.data.local.dao.InterviewSessionDao
import com.aicareercoach.android.data.local.dao.PortfolioCaseStudyDao
import com.aicareercoach.android.data.local.dao.SalarySnapshotDao
import com.aicareercoach.android.data.local.dao.VaultDocumentDao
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
        ).addMigrations(CareerCoachDatabase.MIGRATION_1_2).build()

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

    @Provides
    fun provideInterviewSessionDao(database: CareerCoachDatabase): InterviewSessionDao =
        database.interviewSessionDao()

    @Provides
    fun providePortfolioCaseStudyDao(database: CareerCoachDatabase): PortfolioCaseStudyDao =
        database.portfolioCaseStudyDao()

    @Provides
    fun provideSalarySnapshotDao(database: CareerCoachDatabase): SalarySnapshotDao =
        database.salarySnapshotDao()

    @Provides
    fun provideVaultDocumentDao(database: CareerCoachDatabase): VaultDocumentDao =
        database.vaultDocumentDao()
}
