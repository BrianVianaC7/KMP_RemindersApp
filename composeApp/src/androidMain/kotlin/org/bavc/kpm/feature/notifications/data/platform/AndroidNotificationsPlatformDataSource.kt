package org.bavc.kpm.feature.notifications.data.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.reminder_channel
import kmp.composeapp.generated.resources.reminder_open
import kmp.composeapp.generated.resources.reminder_stop
import org.jetbrains.compose.resources.getString
import org.bavc.kpm.MainActivity
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.data.worker.SummaryCycleWorker
import org.bavc.kpm.feature.notifications.presentation.ReminderActivity

class AndroidNotificationsPlatformDataSource(private val context: Context) : NotificationsPlatformDataSource {
    private val preferences = context.getSharedPreferences("tobix_notifications", Context.MODE_PRIVATE)

    override suspend fun getPermission(): NotificationPermission = AndroidReminderPermissions.getPermission(context)

    override fun markPermissionPrompted() {
        preferences.edit().putBoolean("prompted", true).apply()
    }

    override fun dismiss(summaryId: String) {
        context.getSystemService(NotificationManager::class.java).cancel(summaryId, 1)
    }

    override fun schedule(intervalSeconds: Long) {
        val request = PeriodicWorkRequestBuilder<SummaryCycleWorker>(intervalSeconds, TimeUnit.SECONDS)
            .setInitialDelay(intervalSeconds, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("tobix-summary-cycle", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    override fun cancelSchedule() {
        WorkManager.getInstance(context).cancelUniqueWork("tobix-summary-cycle")
        context.getSystemService(NotificationManager::class.java).cancelAll()
    }

    override suspend fun show(notification: SummaryNotification): Boolean {
        if (getPermission() != NotificationPermission.GRANTED) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        val sound = "android.resource://${context.packageName}/raw/tobix_reminder".toUri()
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                AndroidReminderPermissions.CHANNEL_ID, getString(Res.string.reminder_channel), NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(sound, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 180, 100, 180)
            })
            if (manager.getNotificationChannel(AndroidReminderPermissions.CHANNEL_ID).importance < NotificationManager.IMPORTANCE_HIGH) return false
        }
        val alarmIntent = Intent(context, ReminderActivity::class.java).apply {
            data = "tobix://alarm/${notification.summaryId}".toUri()
            putExtra(SUMMARY_ID_EXTRA, notification.summaryId)
            putExtra(TITLE_EXTRA, notification.title)
        }
        val alarmPending = PendingIntent.getActivity(context, 0, alarmIntent, FLAGS)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            data = "tobix://summary/${notification.summaryId}".toUri()
            putExtra(SUMMARY_ID_EXTRA, notification.summaryId)
        }
        val stopIntent = Intent(context, DismissReminderReceiver::class.java).apply {
            data = "tobix://stop/${notification.summaryId}".toUri()
            putExtra(SUMMARY_ID_EXTRA, notification.summaryId)
        }
        val native = NotificationCompat.Builder(context, AndroidReminderPermissions.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(notification.title)
            .setContentText(notification.body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(alarmPending)
            .setFullScreenIntent(alarmPending, true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSound(sound)
            .setVibrate(longArrayOf(0, 180, 100, 180))
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .addAction(0, getString(Res.string.reminder_open), PendingIntent.getActivity(context, 0, openIntent, FLAGS))
            .addAction(0, getString(Res.string.reminder_stop), PendingIntent.getBroadcast(context, 0, stopIntent, FLAGS))
            .build()
        manager.notify(notification.summaryId, 1, native)
        return true
    }

    companion object {
        const val SUMMARY_ID_EXTRA = "tobix_summary_id"
        const val TITLE_EXTRA = "tobix_reminder_title"
        private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    }
}
