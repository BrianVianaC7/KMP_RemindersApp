package org.bavc.kpm.feature.splash.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import org.bavc.kpm.feature.notifications.data.platform.AndroidReminderPermissions

@Composable
actual fun rememberNotificationSettingsOpener(): () -> Unit {
    val context = LocalContext.current
    return { context.startActivity(AndroidReminderPermissions.settingsIntent(context)) }
}
