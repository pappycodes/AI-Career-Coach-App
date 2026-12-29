package com.aicareercoach.android.core.reminders

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object FollowUpScheduler {
    fun schedule(context: Context, applicationId: String, role: String, company: String) {
        val request = OneTimeWorkRequestBuilder<FollowUpReminderWorker>()
            .setInitialDelay(6, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build(),
            )
            .setInputData(
                workDataOf(
                    FollowUpReminderWorker.KEY_APPLICATION_ID to applicationId,
                    FollowUpReminderWorker.KEY_ROLE to role,
                    FollowUpReminderWorker.KEY_COMPANY to company,
                ),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "application-follow-up-$applicationId",
            ExistingWorkPolicy.KEEP,
            request,
        )
    }
}
