package com.aicareercoach.android.data.local

import androidx.room.TypeConverter
import com.aicareercoach.android.data.local.entity.ApplicationStatus
import com.aicareercoach.android.data.local.entity.CreditProvider
import com.aicareercoach.android.data.local.entity.CreditTransactionStatus
import com.aicareercoach.android.data.local.entity.CreditTransactionType
import com.aicareercoach.android.data.local.entity.ScamCheckSource
import com.aicareercoach.android.data.local.entity.ScamRiskLevel

class Converters {
    @TypeConverter
    fun applicationStatusToString(value: ApplicationStatus): String = value.name

    @TypeConverter
    fun stringToApplicationStatus(value: String): ApplicationStatus = ApplicationStatus.valueOf(value)

    @TypeConverter
    fun scamCheckSourceToString(value: ScamCheckSource): String = value.name

    @TypeConverter
    fun stringToScamCheckSource(value: String): ScamCheckSource = ScamCheckSource.valueOf(value)

    @TypeConverter
    fun scamRiskLevelToString(value: ScamRiskLevel): String = value.name

    @TypeConverter
    fun stringToScamRiskLevel(value: String): ScamRiskLevel = ScamRiskLevel.valueOf(value)

    @TypeConverter
    fun creditTransactionTypeToString(value: CreditTransactionType): String = value.name

    @TypeConverter
    fun stringToCreditTransactionType(value: String): CreditTransactionType =
        CreditTransactionType.valueOf(value)

    @TypeConverter
    fun creditProviderToString(value: CreditProvider): String = value.name

    @TypeConverter
    fun stringToCreditProvider(value: String): CreditProvider = CreditProvider.valueOf(value)

    @TypeConverter
    fun creditTransactionStatusToString(value: CreditTransactionStatus): String = value.name

    @TypeConverter
    fun stringToCreditTransactionStatus(value: String): CreditTransactionStatus =
        CreditTransactionStatus.valueOf(value)
}
