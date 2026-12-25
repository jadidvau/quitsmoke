package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppLanguage
import com.example.data.local.HealthTipCatalog
import com.example.data.local.UserPreferences
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val kind = inputData.getString(KEY_KIND) ?: KIND_MORNING
        val prefs = UserPreferences(applicationContext).snapshot()
        if (!prefs.remindersEnabled) return Result.success()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val isBn = prefs.language == AppLanguage.BN
        val tip = HealthTipCatalog.tipForDayOffset(0)
        val title = when {
            kind == KIND_MORNING && isBn -> "আজকের অনুপ্রেরণা"
            kind == KIND_MORNING -> "Morning Smoke-Free Check"
            isBn -> "সন্ধ্যার হিসাব"
            else -> "Evening Check-In"
        }
        val body = when {
            kind == KIND_MORNING && isBn -> tip.titleBn
            kind == KIND_MORNING -> tip.titleEn
            isBn -> "আজকের অগ্রগতি দেখুন ও শান্ত থাকুন।"
            else -> "Take a calm moment to review your savings and stay grounded tonight."
        }

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            kind.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(
                if (kind == KIND_MORNING) NOTIF_ID_MORNING else NOTIF_ID_EVENING,
                notification
            )
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "quitsmoke_reminders"
        private const val WORK_MORNING = "quitsmoke_morning_reminder"
        private const val WORK_EVENING = "quitsmoke_evening_reminder"
        private const val KEY_KIND = "reminder_kind"
        private const val KIND_MORNING = "morning"
        private const val KIND_EVENING = "evening"
        private const val NOTIF_ID_MORNING = 1001
        private const val NOTIF_ID_EVENING = 1002

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle morning motivation and evening check-in reminders."
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            }
        }

        fun scheduleDailyReminders(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.enqueueUniquePeriodicWork(
                WORK_MORNING,
                ExistingPeriodicWorkPolicy.UPDATE,
                buildDailyRequest(hour = 8, minute = 30, kind = KIND_MORNING)
            )
            wm.enqueueUniquePeriodicWork(
                WORK_EVENING,
                ExistingPeriodicWorkPolicy.UPDATE,
                buildDailyRequest(hour = 21, minute = 0, kind = KIND_EVENING)
            )
        }

        fun cancelReminders(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork(WORK_MORNING)
            wm.cancelUniqueWork(WORK_EVENING)
        }

        private fun buildDailyRequest(hour: Int, minute: Int, kind: String) =
            PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(millisUntilNext(hour, minute), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf(KEY_KIND to kind))
                .build()

        private fun millisUntilNext(hour: Int, minute: Int): Long {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            return (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
        }
    }
}
