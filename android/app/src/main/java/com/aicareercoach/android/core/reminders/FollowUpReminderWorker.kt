package com.aicareercoach.android.core.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.room.Room
import com.aicareercoach.android.data.local.CareerCoachDatabase
import com.aicareercoach.android.data.local.entity.ApplicationStatus

class FollowUpReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val role = inputData.getString(KEY_ROLE) ?: return Result.failure()
        val company = inputData.getString(KEY_COMPANY) ?: return Result.failure()
        val applicationId = inputData.getString(KEY_APPLICATION_ID) ?: return Result.failure()
        val database = Room.databaseBuilder(
            applicationContext,
            CareerCoachDatabase::class.java,
            CareerCoachDatabase.DATABASE_NAME,
        ).addMigrations(CareerCoachDatabase.MIGRATION_1_2).build()
        val application = try {
            database.applicationDao().getById(applicationId)
        } finally {
            database.close()
        }
        if (application?.status != ApplicationStatus.APPLIED) return Result.success()
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Application reminders", NotificationManager.IMPORTANCE_LOW),
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time for a gentle follow-up?")
            .setContentText("Check in about your $role application at $company.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "You applied for $role at $company six days ago. Open your tracker for a draft follow-up message.",
                ),
            )
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext)
            .notify(applicationId.hashCode(), notification)
        return Result.success()
    }

    companion object {
        const val KEY_APPLICATION_ID = "application_id"
        const val KEY_ROLE = "role"
        const val KEY_COMPANY = "company"
        private const val CHANNEL_ID = "application_follow_ups"
    }
}
