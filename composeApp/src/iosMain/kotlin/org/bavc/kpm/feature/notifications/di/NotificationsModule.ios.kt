package org.bavc.kpm.feature.notifications.di

import org.bavc.kpm.feature.notifications.data.platform.IosNotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.local.IosReminderSettingsLocalDataSource
import org.bavc.kpm.feature.notifications.data.local.source.ReminderSettingsLocalDataSource
import org.koin.dsl.module

val iosNotificationsModule = module {
    single<ReminderSettingsLocalDataSource> { IosReminderSettingsLocalDataSource() }
    single { IosNotificationsPlatformDataSource(get()) }
    single<NotificationsPlatformDataSource> { get<IosNotificationsPlatformDataSource>() }
}
