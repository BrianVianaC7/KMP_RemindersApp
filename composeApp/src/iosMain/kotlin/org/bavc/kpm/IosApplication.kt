package org.bavc.kpm

import org.bavc.kpm.di.initKoin
import org.bavc.kpm.feature.notifications.data.platform.IosNotificationsPlatformDataSource
import org.koin.mp.KoinPlatform

private var initialized = false

fun initializeIosApplication() {
    if (initialized) return
    initKoin()
    KoinPlatform.getKoin().get<IosNotificationsPlatformDataSource>().initialize()
    initialized = true
}
