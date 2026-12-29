package com.aicareercoach.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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

@Database(
    entities = [
        JobEntity::class,
        TailoredCvEntity::class,
        ApplicationEntity::class,
        ScamCheckEntity::class,
        CreditTransactionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class CareerCoachDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun tailoredCvDao(): TailoredCvDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun scamCheckDao(): ScamCheckDao
    abstract fun creditTransactionDao(): CreditTransactionDao

    companion object {
        const val DATABASE_NAME = "career_coach.db"
    }
}
