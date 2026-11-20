package org.bavc.kpm.feature.notifications.data.platform

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission

object AndroidReminderPermissions {
    const val CHANNEL_ID = "tobix_reminders"

    fun getPermission(context: Context): NotificationPermission {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return if (Build.VERSION.SDK_INT >= 33 &&
                !context.getSharedPreferences("tobix_notifications", Context.MODE_PRIVATE).getBoolean("prompted", false) &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) NotificationPermission.NOT_REQUESTED else NotificationPermission.DENIED
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 34 && !manager.canUseFullScreenIntent()) return NotificationPermission.DENIED
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = manager.getNotificationChannel(CHANNEL_ID)
            if (channel != null && channel.importance < NotificationManager.IMPORTANCE_HIGH) return NotificationPermission.DENIED
        }
        return NotificationPermission.GRANTED
    }

    fun settingsIntent(context: Context): Intent {
        val manager = context.getSystemService(NotificationManager::class.java)
        return when {
            !NotificationManagerCompat.from(context).areNotificationsEnabled() && Build.VERSION.SDK_INT >= 26 ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            Build.VERSION.SDK_INT >= 34 && !manager.canUseFullScreenIntent() ->
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:${context.packageName}".toUri())
            Build.VERSION.SDK_INT >= 26 && manager.getNotificationChannel(CHANNEL_ID) != null ->
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL_ID)
            else -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
        }
    }
}
