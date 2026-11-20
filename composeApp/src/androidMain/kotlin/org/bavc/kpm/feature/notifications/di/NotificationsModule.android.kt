package org.bavc.kpm.feature.notifications.di

import org.bavc.kpm.feature.notifications.data.platform.AndroidNotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.local.AndroidReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.koin.dsl.module

val androidNotificationsModule = module {
    single<ReminderSettingsLocalDataSource> { AndroidReminderSettingsLocalDataSource(get()) }
    single<NotificationsPlatformDataSource> { AndroidNotificationsPlatformDataSource(get()) }
}
