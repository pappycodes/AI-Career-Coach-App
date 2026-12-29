package com.aicareercoach.android.data.local

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aicareercoach.android.data.local.dao.ApplicationDao
import com.aicareercoach.android.data.local.dao.CreditTransactionDao
import com.aicareercoach.android.data.local.dao.JobDao
import com.aicareercoach.android.data.local.dao.ScamCheckDao
import com.aicareercoach.android.data.local.dao.TailoredCvDao
import com.aicareercoach.android.data.local.entity.ApplicationEntity
import com.aicareercoach.android.data.local.entity.CreditTransactionEntity
import com.aicareercoach.android.data.local.entity.JobEntity
import com.aicareercoach.android.data.local.entity.ScamCheckEntity
import com.aicareercoach.android.data.local.entity.TailoredCvEntity
import com.aicareercoach.android.data.local.entity.InterviewSessionEntity
import com.aicareercoach.android.data.local.entity.PortfolioCaseStudyEntity
import com.aicareercoach.android.data.local.entity.SalarySnapshotEntity
import com.aicareercoach.android.data.local.entity.VaultDocumentEntity
import com.aicareercoach.android.data.local.dao.InterviewSessionDao
import com.aicareercoach.android.data.local.dao.PortfolioCaseStudyDao
import com.aicareercoach.android.data.local.dao.SalarySnapshotDao
import com.aicareercoach.android.data.local.dao.VaultDocumentDao

@Database(
    entities = [
        JobEntity::class,
        TailoredCvEntity::class,
        ApplicationEntity::class,
        ScamCheckEntity::class,
        CreditTransactionEntity::class,
        InterviewSessionEntity::class,
        PortfolioCaseStudyEntity::class,
        SalarySnapshotEntity::class,
        VaultDocumentEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class CareerCoachDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun tailoredCvDao(): TailoredCvDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun scamCheckDao(): ScamCheckDao
    abstract fun creditTransactionDao(): CreditTransactionDao
    abstract fun interviewSessionDao(): InterviewSessionDao
    abstract fun portfolioCaseStudyDao(): PortfolioCaseStudyDao
    abstract fun salarySnapshotDao(): SalarySnapshotDao
    abstract fun vaultDocumentDao(): VaultDocumentDao

    companion object {
        const val DATABASE_NAME = "career_coach.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `interview_sessions` (
                        `id` TEXT NOT NULL, `role` TEXT NOT NULL, `question` TEXT NOT NULL,
                        `transcript` TEXT NOT NULL, `durationSeconds` INTEGER NOT NULL,
                        `wordsPerMinute` INTEGER NOT NULL, `fillerCount` INTEGER NOT NULL,
                        `gradeJson` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))""",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_interview_sessions_createdAt` ON `interview_sessions` (`createdAt`)")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `portfolio_case_studies` (
                        `id` TEXT NOT NULL, `title` TEXT NOT NULL, `problem` TEXT NOT NULL,
                        `action` TEXT NOT NULL, `result` TEXT NOT NULL, `evidenceLink` TEXT,
                        `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))""",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_portfolio_case_studies_updatedAt` ON `portfolio_case_studies` (`updatedAt`)")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `salary_snapshots` (
                        `id` TEXT NOT NULL, `grossKsh` INTEGER NOT NULL, `netKsh` INTEGER NOT NULL,
                        `nssfKsh` INTEGER NOT NULL, `shifKsh` INTEGER NOT NULL,
                        `housingLevyKsh` INTEGER NOT NULL, `payeKsh` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))""",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_salary_snapshots_createdAt` ON `salary_snapshots` (`createdAt`)")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `vault_documents` (
                        `id` TEXT NOT NULL, `encryptedTitle` BLOB NOT NULL,
                        `encryptedFileName` BLOB NOT NULL, `mimeType` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))""",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vault_documents_createdAt` ON `vault_documents` (`createdAt`)")
            }
        }
    }
}
